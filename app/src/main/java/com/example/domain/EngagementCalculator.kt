package com.example.domain

import com.example.data.content.AchievementDefinition
import com.example.data.content.DailyChallengeContent
import com.example.data.content.DailyChallengeQuestion
import com.example.data.content.WeeklyChallengeDefinition
import com.example.data.local.entity.AchievementUnlockEntity
import com.example.data.local.entity.DailyChallengeRecordEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.WaterEntryEntity
import com.example.data.local.entity.WeeklyChallengeProgressEntity
import kotlin.math.abs

data class DailyChallengeSnapshot(
    val localDate: String,
    val question: DailyChallengeQuestion,
    val completedRecord: DailyChallengeRecordEntity?
) {
    val isCompleted: Boolean get() = completedRecord != null
    val isCorrect: Boolean get() = completedRecord?.isCorrect == true
    val selectedOption: Int? get() = completedRecord?.selectedOption
}

data class WeeklyChallengeItemState(
    val definition: WeeklyChallengeDefinition,
    val currentCount: Int,
    val isCompleted: Boolean
) {
    val progressFraction: Float
        get() = if (definition.targetCount <= 0) 0f
        else (currentCount.toFloat() / definition.targetCount.toFloat()).coerceIn(0f, 1f)
}

data class AchievementItemState(
    val definition: AchievementDefinition,
    val isUnlocked: Boolean,
    val unlockedAt: Long?
)

object EngagementCalculator {

    /**
     * Picks today's Daily Challenge question deterministically for [todayDate] while avoiding
     * recently completed questions.
     *
     * Rules:
     * 1. If today already has a completed record in SQLite, always return that exact question.
     * 2. Exclude questions answered in the most recent `min(28, bank.size - 1)` records so
     *    questions rotate across almost the entire 32-question bank before repeating.
     * 3. Among eligible candidates, select deterministically using [todayDate] so reopening
     *    the app on the same date always shows the same challenge.
     */
    fun selectDailyChallenge(
        todayDate: String,
        history: List<DailyChallengeRecordEntity>,
        bank: List<DailyChallengeQuestion> = DailyChallengeContent.questionBank
    ): DailyChallengeSnapshot {
        require(bank.isNotEmpty()) { "Daily challenge question bank must not be empty." }

        val todayRecord = history.firstOrNull { it.localDate == todayDate }
        if (todayRecord != null) {
            val matched = bank.firstOrNull { it.id == todayRecord.questionId } ?: bank.first()
            return DailyChallengeSnapshot(
                localDate = todayDate,
                question = matched,
                completedRecord = todayRecord
            )
        }

        val recentWindowSize = (bank.size - 1).coerceAtMost(28).coerceAtLeast(0)
        val recentIds = history
            .sortedByDescending { it.localDate }
            .take(recentWindowSize)
            .map { it.questionId }
            .toHashSet()

        val eligible = bank.filterNot { it.id in recentIds }.ifEmpty { bank }
        val dateSeed = stableDateIndex(todayDate)
        val picked = eligible[dateSeed % eligible.size]

        return DailyChallengeSnapshot(
            localDate = todayDate,
            question = picked,
            completedRecord = null
        )
    }

    private fun stableDateIndex(localDate: String): Int {
        // Parse yyyy-MM-dd into a smooth increasing day count so consecutive dates rotate cleanly
        val parts = localDate.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                return abs(y * 372 + m * 31 + d)
            }
        }
        return abs(localDate.hashCode())
    }

    /**
     * Evaluates the 4 optional weekly challenges from actual SQLite records for the Mon-Sun week
     * containing [todayDate]. Never rewards excessive water intake.
     */
    fun evaluateWeeklyChallenges(
        todayDate: String,
        allEntries: List<WaterEntryEntity>,
        dailyGoalMl: Int,
        challengeHistory: List<DailyChallengeRecordEntity>,
        persistedWeeklyRows: List<WeeklyChallengeProgressEntity>
    ): List<WeeklyChallengeItemState> {
        val weekDates = LocalDateHelper.currentWeekDates(todayDate).toHashSet()
        val safeGoal = dailyGoalMl.coerceAtLeast(1)

        val weekDailyTotals = allEntries
            .asSequence()
            .filter { it.localDate in weekDates }
            .groupBy { it.localDate }
            .mapValues { (_, list) -> list.sumOf { it.amountMl.coerceAtLeast(0) } }

        val activeTrackedDays = weekDailyTotals.values.count { it > 0 }
        val goalCompletedDaysThisWeek = weekDailyTotals.values.count { it >= safeGoal }
        val challengesDoneThisWeek = challengeHistory
            .asSequence()
            .filter { it.localDate in weekDates }
            .map { it.localDate }
            .distinct()
            .count()

        val persistedById = persistedWeeklyRows.associateBy { it.challengeId }
        val historyReviewed = persistedById[DailyChallengeContent.WEEKLY_REVIEW_HISTORY]
            ?.let { it.isCompleted || it.currentCount >= 1 } == true

        return DailyChallengeContent.weeklyChallenges.map { def ->
            val rawCount = when (def.id) {
                DailyChallengeContent.WEEKLY_TRACK_5_DAYS -> activeTrackedDays
                DailyChallengeContent.WEEKLY_3_CHALLENGES -> challengesDoneThisWeek
                DailyChallengeContent.WEEKLY_REVIEW_HISTORY -> if (historyReviewed) 1 else 0
                DailyChallengeContent.WEEKLY_GOAL_ROUTINE -> goalCompletedDaysThisWeek
                else -> 0
            }
            val wasCompleted = persistedById[def.id]?.isCompleted == true
            val capped = rawCount.coerceIn(0, def.targetCount)
            val completed = wasCompleted || capped >= def.targetCount
            WeeklyChallengeItemState(
                definition = def,
                currentCount = if (completed) def.targetCount else capped,
                isCompleted = completed
            )
        }
    }

    /**
     * Computes eligible achievement IDs strictly from real user activity.
     */
    fun computeEligibleAchievementIds(
        totalWaterEntriesCount: Int,
        bestStreakDays: Int,
        completedGoalDays: Int,
        completedDailyChallengeCount: Int,
        quizResults: List<QuizResultEntity>,
        completedWeeklyChallengesThisWeek: Int
    ): Set<String> {
        val eligible = linkedSetOf<String>()
        if (totalWaterEntriesCount >= 1) {
            eligible.add(DailyChallengeContent.ACH_FIRST_DROP)
        }
        if (bestStreakDays >= 3) {
            eligible.add(DailyChallengeContent.ACH_GROWING_HABIT)
        }
        if (bestStreakDays >= 7) {
            eligible.add(DailyChallengeContent.ACH_SEVEN_DAY_TRACKER)
        }
        if (completedDailyChallengeCount >= 3) {
            eligible.add(DailyChallengeContent.ACH_KNOWLEDGE_EXPLORER)
        }
        if (quizResults.any { it.scorePercent >= 80 }) {
            eligible.add(DailyChallengeContent.ACH_QUIZ_MASTER)
        }
        if (completedGoalDays >= 10 || completedWeeklyChallengesThisWeek >= DailyChallengeContent.weeklyChallenges.size) {
            eligible.add(DailyChallengeContent.ACH_PROGRESS_CHAMPION)
        }
        return eligible
    }

    fun buildAchievementStates(
        persistedUnlocks: List<AchievementUnlockEntity>,
        eligibleIds: Set<String>
    ): List<AchievementItemState> {
        val persistedMap = persistedUnlocks.associateBy { it.achievementId }
        return DailyChallengeContent.achievements.map { def ->
            val persisted = persistedMap[def.id]
            AchievementItemState(
                definition = def,
                isUnlocked = persisted != null || def.id in eligibleIds,
                unlockedAt = persisted?.unlockedAt
            )
        }
    }
}
