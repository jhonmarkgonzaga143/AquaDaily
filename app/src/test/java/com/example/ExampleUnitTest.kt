package com.example

import com.example.data.content.ChallengeCategory
import com.example.data.content.DailyChallengeContent
import com.example.data.content.HydrationContent
import com.example.data.local.entity.AchievementUnlockEntity
import com.example.data.local.entity.DailyChallengeRecordEntity
import com.example.data.local.entity.PlantUnlockEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.WaterEntryEntity
import com.example.data.local.entity.WeeklyChallengeProgressEntity
import com.example.domain.EngagementCalculator
import com.example.domain.HydrationCalculator
import com.example.domain.LocalDateHelper
import com.example.domain.PlantCatalog
import com.example.domain.PlantGrowthCalculator
import com.example.domain.PlantGrowthStage
import com.example.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {
    @Test
    fun hydrationCalculationsHandleNormalAndOverflowGoals() {
        assertEquals(38, HydrationCalculator.calculateProgressPercent(750, 2000))
        assertEquals(1250, HydrationCalculator.calculateRemainingMl(750, 2000))
        assertEquals(125, HydrationCalculator.calculateProgressPercent(2500, 2000))
        assertEquals(0, HydrationCalculator.calculateRemainingMl(2500, 2000))
        assertEquals("3", HydrationCalculator.formatGlassesCount(750, 250))
        assertEquals("8", HydrationCalculator.formatGlassesCount(2000, 250))
    }

    @Test
    fun streakAndWeeklyOverviewCalculateAccurately() {
        val entries = listOf(
            WaterEntryEntity(1, 2000, 1L, "2026-12-01"),
            WaterEntryEntity(2, 500, 2L, "2026-12-02"),
            WaterEntryEntity(3, 2100, 3L, "2026-12-03"),
            WaterEntryEntity(4, 2400, 4L, "2026-12-04")
        )
        val stats = HydrationCalculator.computeStats(
            entries = entries,
            dailyGoalMl = 2000,
            todayDate = "2026-12-04"
        )
        assertEquals(2, stats.currentStreakDays)
        assertEquals(2, stats.bestStreakDays)
        assertEquals(3, stats.completedGoalDays)
        assertEquals("2026-12-04", stats.bestDayDate)
        assertEquals(2400, stats.bestDayMl)
        assertEquals(7, stats.weeklyPoints.size)
    }

    @Test
    fun plantGrowthThresholdsAndSafetyRulesWorkProperly() {
        // Zero / invalid goal safety
        val noGoal = PlantGrowthCalculator.evaluateGrowth(500, 0)
        assertFalse(noGoal.hasConfiguredGoal)
        assertEquals(PlantGrowthStage.LITTLE_SPROUT, noGoal.stage)
        assertEquals(0, noGoal.cappedPercent)

        // Stage 1: 0-24%
        assertEquals(PlantGrowthStage.LITTLE_SPROUT, PlantGrowthCalculator.evaluateGrowth(0, 2000).stage)
        assertEquals(PlantGrowthStage.LITTLE_SPROUT, PlantGrowthCalculator.evaluateGrowth(480, 2000).stage)

        // Stage 2: 25-49%
        assertEquals(PlantGrowthStage.GROWING_PLANT, PlantGrowthCalculator.evaluateGrowth(500, 2000).stage)
        assertEquals(PlantGrowthStage.GROWING_PLANT, PlantGrowthCalculator.evaluateGrowth(980, 2000).stage)

        // Stage 3: 50-99%
        assertEquals(PlantGrowthStage.HEALTHY_PLANT, PlantGrowthCalculator.evaluateGrowth(1000, 2000).stage)
        assertEquals(PlantGrowthStage.HEALTHY_PLANT, PlantGrowthCalculator.evaluateGrowth(1960, 2000).stage)

        // Stage 4: 100%+ capped at 100% for blooming
        val bloom = PlantGrowthCalculator.evaluateGrowth(2000, 2000)
        assertEquals(PlantGrowthStage.BLOOMING_PLANT, bloom.stage)
        assertTrue(bloom.isBlooming)
        assertEquals(100, bloom.cappedPercent)

        val excess = PlantGrowthCalculator.evaluateGrowth(3500, 2000)
        assertEquals(PlantGrowthStage.BLOOMING_PLANT, excess.stage)
        assertEquals(100, excess.cappedPercent)
    }

    @Test
    fun plantCollectionCatalogAndHealthyUnlocksVerifyCorrectly() {
        assertEquals(6, PlantCatalog.varieties.size)
        assertEquals(5, PlantCatalog.potColors.size)
        assertEquals(4, PlantCatalog.backdropStyles.size)

        val starter = PlantGrowthCalculator.computeEligibleUnlockIds(0, 0, 0)
        assertEquals(setOf("little_sprout"), starter)

        val allHealthy = PlantGrowthCalculator.computeEligibleUnlockIds(
            completedGoalDays = 7,
            bestStreakDays = 3,
            completedQuizCount = 1
        )
        assertEquals(6, allHealthy.size)

        // Persisted unlocks stay preserved even if current streak resets
        val merged = PlantGrowthCalculator.mergeUnlockedIds(
            persistedUnlocks = listOf(PlantUnlockEntity(1, "peace_lily", 123L)),
            eligibleIds = setOf("little_sprout")
        )
        assertTrue(merged.contains("peace_lily"))
    }

    @Test
    fun educationalContentMeetsRequirements() {
        assertEquals(4, HydrationContent.articles.size)
        assertTrue(HydrationContent.tips.size >= 15)
        assertTrue(HydrationContent.quizBank.size >= 10)
        assertEquals(10, HydrationContent.faqs.size)
    }

    @Test
    fun reminderSchedulerRespectsActiveWindow() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 6, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val next = ReminderScheduler.computeNextTriggerTimeMillis(
            nowMillis = cal.timeInMillis,
            startMinutes = 8 * 60,
            endMinutes = 21 * 60,
            intervalMinutes = 120
        )
        val resultCal = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(8, resultCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, resultCal.get(Calendar.MINUTE))
    }

    @Test
    fun dailyChallengeBankHasAtLeast30ValidOriginalQuestionsAcrossAllCategories() {
        val bank = DailyChallengeContent.questionBank
        assertTrue("Expected at least 30 questions, got ${bank.size}", bank.size >= 30)
        assertEquals(bank.size, bank.map { it.id }.distinct().size)
        assertEquals(ChallengeCategory.entries.toSet(), bank.map { it.category }.toSet())
        bank.forEach { q ->
            assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
            assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in 0..3)
            assertTrue("Question ${q.id} must have explanation", q.explanation.isNotBlank())
        }
    }

    @Test
    fun dailyChallengeSelectionIsDeterministicAndAvoidsRecentRepeats() {
        val history = mutableListOf<DailyChallengeRecordEntity>()
        val seenIds = mutableSetOf<String>()

        // Simulate 28 consecutive days of completing daily challenges — none should repeat
        var date = "2026-12-01"
        repeat(28) { idx ->
            val firstPick = EngagementCalculator.selectDailyChallenge(date, history)
            val secondPick = EngagementCalculator.selectDailyChallenge(date, history)
            assertEquals("Same date must pick same question", firstPick.question.id, secondPick.question.id)
            assertFalse("Question ${firstPick.question.id} repeated on day $idx", firstPick.question.id in seenIds)
            seenIds.add(firstPick.question.id)

            history.add(
                DailyChallengeRecordEntity(
                    id = idx.toLong() + 1,
                    localDate = date,
                    questionId = firstPick.question.id,
                    category = firstPick.question.category.name,
                    selectedOption = firstPick.question.correctIndex,
                    isCorrect = true,
                    score = 100,
                    completedAt = idx.toLong() * 1000L
                )
            )

            // Once completed, reopening on same date returns the completed record
            val completedSnapshot = EngagementCalculator.selectDailyChallenge(date, history)
            assertTrue(completedSnapshot.isCompleted)
            assertEquals(firstPick.question.id, completedSnapshot.question.id)

            date = LocalDateHelper.addDays(date, 1)
        }

        // Different dates without history still rotate
        val d1 = EngagementCalculator.selectDailyChallenge("2026-12-06", emptyList())
        val d2 = EngagementCalculator.selectDailyChallenge("2026-12-07", emptyList())
        assertNotEquals(d1.question.id, d2.question.id)
    }

    @Test
    fun weeklyChallengesCalculateFromRealRecordsWithoutRewardingExcess() {
        // Week of 2026-11-30 (Mon) to 2026-12-06 (Sun)
        val entries = listOf(
            // Excess drinking on Monday (10,000 ml) must count as ONLY 1 day & 1 goal!
            WaterEntryEntity(1, 10000, 1L, "2026-11-30"),
            WaterEntryEntity(2, 2000, 2L, "2026-12-01"),
            WaterEntryEntity(3, 500, 3L, "2026-12-02"), // tracked, goal not met
            WaterEntryEntity(4, 2100, 4L, "2026-12-03"),
            WaterEntryEntity(5, 2000, 5L, "2026-12-04"),
            // Prior week entry should NOT be counted
            WaterEntryEntity(6, 2000, 6L, "2026-11-29")
        )
        val challenges = listOf(
            DailyChallengeRecordEntity(1, "2026-11-30", "hk_01", "HYDRATION_KNOWLEDGE", 2, true, 100, 1L),
            DailyChallengeRecordEntity(2, "2026-12-01", "hh_01", "HEALTHY_HABITS", 1, true, 100, 2L),
            // Duplicate date entry should only count once
            DailyChallengeRecordEntity(3, "2026-12-01", "hh_01", "HEALTHY_HABITS", 1, true, 100, 3L),
            DailyChallengeRecordEntity(4, "2026-12-03", "cs_01", "CONSISTENCY", 1, false, 0, 4L)
        )
        val persistedWeekly = listOf(
            WeeklyChallengeProgressEntity(1, "2026-11-30", DailyChallengeContent.WEEKLY_REVIEW_HISTORY, 1, 1, true, 10L)
        )

        val result = EngagementCalculator.evaluateWeeklyChallenges(
            todayDate = "2026-12-06",
            allEntries = entries,
            dailyGoalMl = 2000,
            challengeHistory = challenges,
            persistedWeeklyRows = persistedWeekly
        ).associateBy { it.definition.id }

        assertEquals(5, result[DailyChallengeContent.WEEKLY_TRACK_5_DAYS]?.currentCount)
        assertTrue(result[DailyChallengeContent.WEEKLY_TRACK_5_DAYS]?.isCompleted == true)

        assertEquals(3, result[DailyChallengeContent.WEEKLY_3_CHALLENGES]?.currentCount)
        assertTrue(result[DailyChallengeContent.WEEKLY_3_CHALLENGES]?.isCompleted == true)

        assertTrue(result[DailyChallengeContent.WEEKLY_REVIEW_HISTORY]?.isCompleted == true)

        assertEquals(4, result[DailyChallengeContent.WEEKLY_GOAL_ROUTINE]?.currentCount)
        assertTrue(result[DailyChallengeContent.WEEKLY_GOAL_ROUTINE]?.isCompleted == true)
    }

    @Test
    fun achievementsUnlockFromRealActivityAndStayPreserved() {
        assertEquals(6, DailyChallengeContent.achievements.size)

        val none = EngagementCalculator.computeEligibleAchievementIds(0, 0, 0, 0, emptyList(), 0)
        assertTrue(none.isEmpty())

        val all = EngagementCalculator.computeEligibleAchievementIds(
            totalWaterEntriesCount = 1,
            bestStreakDays = 7,
            completedGoalDays = 10,
            completedDailyChallengeCount = 3,
            quizResults = listOf(QuizResultEntity(1, 80, 8, 10, 1L)),
            completedWeeklyChallengesThisWeek = 4
        )
        assertEquals(6, all.size)

        // Persisted unlock stays unlocked with no duplicates
        val built = EngagementCalculator.buildAchievementStates(
            persistedUnlocks = listOf(AchievementUnlockEntity(1, DailyChallengeContent.ACH_FIRST_DROP, 999L)),
            eligibleIds = setOf(DailyChallengeContent.ACH_FIRST_DROP, DailyChallengeContent.ACH_GROWING_HABIT)
        )
        assertEquals(6, built.size)
        assertEquals(2, built.count { it.isUnlocked })
    }
}
