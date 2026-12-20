package com.example.data.repository

import com.example.data.content.DailyChallengeContent
import com.example.data.content.DailyChallengeQuestion
import com.example.data.local.dao.EngagementDao
import com.example.data.local.dao.PlantDao
import com.example.data.local.dao.QuizResultDao
import com.example.data.local.dao.UserSettingsDao
import com.example.data.local.dao.WaterEntryDao
import com.example.data.local.entity.AchievementUnlockEntity
import com.example.data.local.entity.DailyChallengeRecordEntity
import com.example.data.local.entity.PlantHistoryEntity
import com.example.data.local.entity.PlantSettingsEntity
import com.example.data.local.entity.PlantUnlockEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.StreakRecordEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.entity.WaterEntryEntity
import com.example.data.local.entity.WeeklyChallengeProgressEntity
import com.example.domain.LocalDateHelper
import com.example.domain.PlantGrowthCalculator
import com.example.domain.WeeklyChallengeItemState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AquaDailyRepository(
    private val waterEntryDao: WaterEntryDao,
    private val userSettingsDao: UserSettingsDao,
    private val quizResultDao: QuizResultDao,
    private val plantDao: PlantDao,
    private val engagementDao: EngagementDao
) {
    val allEntries: Flow<List<WaterEntryEntity>> = waterEntryDao.observeAllEntries()

    val settings: Flow<UserSettingsEntity> = userSettingsDao.observeSettings()
        .map { it ?: UserSettingsEntity() }

    val quizResults: Flow<List<QuizResultEntity>> = quizResultDao.observeAllResults()

    val plantSettings: Flow<PlantSettingsEntity> = plantDao.observePlantSettings()
        .map { it ?: PlantSettingsEntity() }

    val plantHistory: Flow<List<PlantHistoryEntity>> = plantDao.observePlantHistory()

    val plantUnlocks: Flow<List<PlantUnlockEntity>> = plantDao.observePlantUnlocks()

    val streakRecord: Flow<StreakRecordEntity> = engagementDao.observeStreakRecord()
        .map { it ?: StreakRecordEntity() }

    val dailyChallengeRecords: Flow<List<DailyChallengeRecordEntity>> =
        engagementDao.observeAllDailyChallenges()

    val achievementUnlocks: Flow<List<AchievementUnlockEntity>> =
        engagementDao.observeAchievementUnlocks()

    fun observeWeeklyChallengeProgress(weekStartDate: String): Flow<List<WeeklyChallengeProgressEntity>> =
        engagementDao.observeWeeklyProgress(weekStartDate)

    fun observeEntriesForDate(localDate: String): Flow<List<WaterEntryEntity>> =
        waterEntryDao.observeEntriesByDate(localDate)

    suspend fun ensureDefaultSettings(): UserSettingsEntity {
        ensureDefaultPlantData()
        val existing = userSettingsDao.getSettingsOnce()
        if (existing != null) return existing
        val defaults = UserSettingsEntity()
        userSettingsDao.upsertSettings(defaults)
        return defaults
    }

    suspend fun ensureDefaultPlantData(): PlantSettingsEntity {
        plantDao.insertPlantUnlock(
            PlantUnlockEntity(
                plantId = "little_sprout",
                unlockedAt = System.currentTimeMillis()
            )
        )
        val existing = plantDao.getPlantSettingsOnce()
        if (existing != null) return existing
        val defaults = PlantSettingsEntity()
        plantDao.upsertPlantSettings(defaults)
        return defaults
    }

    suspend fun addWaterEntry(amountMl: Int, timestamp: Long = System.currentTimeMillis()): Long? {
        if (amountMl <= 0) return null
        val localDate = LocalDateHelper.todayDateString(timestamp)
        val insertedId = waterEntryDao.insertEntry(
            WaterEntryEntity(
                amountMl = amountMl,
                timestamp = timestamp,
                localDate = localDate
            )
        )
        syncPlantHistoryForDate(localDate)
        return insertedId
    }

    suspend fun updateWaterEntry(entry: WaterEntryEntity, newAmountMl: Int): Boolean {
        if (newAmountMl <= 0) return false
        waterEntryDao.updateEntry(entry.copy(amountMl = newAmountMl))
        syncPlantHistoryForDate(entry.localDate)
        return true
    }

    suspend fun deleteWaterEntry(entryId: Long) {
        waterEntryDao.deleteEntryById(entryId)
        syncPlantHistoryForDate(LocalDateHelper.todayDateString())
    }

    suspend fun undoLastEntryForDate(localDate: String): WaterEntryEntity? {
        val latest = waterEntryDao.getLatestEntryForDate(localDate) ?: return null
        waterEntryDao.deleteEntryById(latest.id)
        syncPlantHistoryForDate(localDate)
        return latest
    }

    suspend fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity): UserSettingsEntity {
        val current = ensureDefaultSettings()
        val updated = transform(current)
        userSettingsDao.upsertSettings(updated)
        syncPlantHistoryForDate(LocalDateHelper.todayDateString())
        return updated
    }

    suspend fun updatePlantSettings(transform: (PlantSettingsEntity) -> PlantSettingsEntity): PlantSettingsEntity {
        val current = ensureDefaultPlantData()
        val updated = transform(current)
        plantDao.upsertPlantSettings(updated)
        return updated
    }

    suspend fun syncPlantHistoryForDate(localDate: String) {
        val settings = userSettingsDao.getSettingsOnce() ?: UserSettingsEntity()
        val intake = waterEntryDao.getTotalForDate(localDate)
        val snapshot = PlantGrowthCalculator.evaluateGrowth(intake, settings.dailyGoalMl)
        val existing = plantDao.getHistoryForDate(localDate)
        val historyRow = PlantHistoryEntity(
            id = existing?.id ?: 0,
            localDate = localDate,
            dailyIntakeMl = intake,
            dailyGoalMl = settings.dailyGoalMl,
            growthStage = snapshot.stage.stageNumber,
            goalCompleted = snapshot.isBlooming
        )
        plantDao.upsertPlantHistory(historyRow)
    }

    suspend fun persistPlantUnlocks(unlockIds: Set<String>) {
        val existing = plantDao.getUnlockedPlantIdsOnce().toHashSet()
        val now = System.currentTimeMillis()
        unlockIds.forEach { plantId ->
            if (!existing.contains(plantId)) {
                plantDao.insertPlantUnlock(
                    PlantUnlockEntity(
                        plantId = plantId,
                        unlockedAt = now
                    )
                )
            }
        }
    }

    suspend fun saveQuizResult(correctAnswers: Int, totalQuestions: Int) {
        if (totalQuestions <= 0) return
        val scorePercent = ((correctAnswers.toDouble() / totalQuestions.toDouble()) * 100.0).toInt()
        quizResultDao.insertResult(
            QuizResultEntity(
                scorePercent = scorePercent,
                correctAnswers = correctAnswers,
                totalQuestions = totalQuestions,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun syncStreakRecord(
        currentStreak: Int,
        computedBestStreak: Int,
        lastCompletedDate: String?
    ) {
        val existing = engagementDao.getStreakRecordOnce()
        val best = maxOf(computedBestStreak, existing?.bestStreak ?: 0)
        if (existing != null &&
            existing.currentStreak == currentStreak &&
            existing.bestStreak == best &&
            existing.lastCompletedDate == lastCompletedDate
        ) {
            return
        }
        engagementDao.upsertStreakRecord(
            StreakRecordEntity(
                id = 1,
                currentStreak = currentStreak,
                bestStreak = best,
                lastCompletedDate = lastCompletedDate,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    /**
     * Saves today's daily challenge result once per localDate. Returns true if newly recorded.
     */
    suspend fun submitDailyChallengeAnswer(
        localDate: String,
        question: DailyChallengeQuestion,
        selectedOption: Int
    ): Boolean {
        val existing = engagementDao.getDailyChallengeForDate(localDate)
        if (existing != null) return false
        val isCorrect = selectedOption == question.correctIndex
        val score = if (isCorrect) 100 else 0
        val rowId = engagementDao.insertDailyChallenge(
            DailyChallengeRecordEntity(
                localDate = localDate,
                questionId = question.id,
                category = question.category.name,
                selectedOption = selectedOption,
                isCorrect = isCorrect,
                score = score,
                completedAt = System.currentTimeMillis()
            )
        )
        return rowId != -1L
    }

    suspend fun markWeeklyHistoryReviewed(weekStartDate: String) {
        val existing = engagementDao.getWeeklyProgressOnce(
            weekStartDate = weekStartDate,
            challengeId = DailyChallengeContent.WEEKLY_REVIEW_HISTORY
        )
        if (existing?.isCompleted == true) return
        engagementDao.upsertWeeklyProgress(
            WeeklyChallengeProgressEntity(
                id = existing?.id ?: 0,
                weekStartDate = weekStartDate,
                challengeId = DailyChallengeContent.WEEKLY_REVIEW_HISTORY,
                currentCount = 1,
                targetCount = 1,
                isCompleted = true,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun syncWeeklyChallenges(
        weekStartDate: String,
        items: List<WeeklyChallengeItemState>
    ) {
        val now = System.currentTimeMillis()
        items.forEach { item ->
            val existing = engagementDao.getWeeklyProgressOnce(weekStartDate, item.definition.id)
            if (existing != null &&
                existing.currentCount == item.currentCount &&
                existing.isCompleted == item.isCompleted
            ) {
                return@forEach
            }
            engagementDao.upsertWeeklyProgress(
                WeeklyChallengeProgressEntity(
                    id = existing?.id ?: 0,
                    weekStartDate = weekStartDate,
                    challengeId = item.definition.id,
                    currentCount = item.currentCount,
                    targetCount = item.definition.targetCount,
                    isCompleted = item.isCompleted,
                    completedAt = when {
                        existing?.completedAt != null -> existing.completedAt
                        item.isCompleted -> now
                        else -> null
                    }
                )
            )
        }
    }

    suspend fun persistAchievementUnlocks(eligibleIds: Set<String>) {
        if (eligibleIds.isEmpty()) return
        val existing = engagementDao.getUnlockedAchievementIdsOnce().toHashSet()
        val now = System.currentTimeMillis()
        eligibleIds.forEach { id ->
            if (id !in existing) {
                engagementDao.insertAchievementUnlock(
                    AchievementUnlockEntity(
                        achievementId = id,
                        unlockedAt = now
                    )
                )
            }
        }
    }

    suspend fun resetProgress(resetSettingsToDefaults: Boolean) {
        waterEntryDao.deleteAllEntries()
        quizResultDao.deleteAllResults()
        plantDao.deleteAllPlantHistory()
        engagementDao.deleteStreakRecords()
        engagementDao.deleteAllDailyChallenges()
        engagementDao.deleteAllWeeklyProgress()
        engagementDao.deleteAllAchievementUnlocks()
        if (resetSettingsToDefaults) {
            userSettingsDao.upsertSettings(UserSettingsEntity(onboardingCompleted = true))
            plantDao.upsertPlantSettings(PlantSettingsEntity())
            plantDao.resetNonDefaultUnlocks()
        }
    }
}
