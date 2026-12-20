package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AquaDailyApplication
import com.example.data.content.AquaStrings
import com.example.data.content.HydrationContent
import com.example.data.content.HydrationTip
import com.example.data.content.LocalizationProvider
import com.example.data.content.QuizQuestion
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
import com.example.data.repository.AquaDailyRepository
import com.example.domain.AchievementItemState
import com.example.domain.DailyChallengeSnapshot
import com.example.domain.EngagementCalculator
import com.example.domain.HydrationCalculator
import com.example.domain.HydrationStats
import com.example.domain.LocalDateHelper
import com.example.domain.PlantGrowthCalculator
import com.example.domain.PlantProgressSnapshot
import com.example.domain.WeeklyChallengeItemState
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionByQuestionIndex: Map<Int, Int> = emptyMap(),
    val isCompleted: Boolean = false,
    val lastScorePercent: Int = 0,
    val lastCorrectCount: Int = 0,
    val lastTotalCount: Int = 10
)

data class AquaUiState(
    val isLoaded: Boolean = false,
    val todayDate: String = LocalDateHelper.todayDateString(),
    val settings: UserSettingsEntity = UserSettingsEntity(),
    val strings: AquaStrings = LocalizationProvider.stringsFor("en"),
    val todayEntries: List<WaterEntryEntity> = emptyList(),
    val todayIntakeMl: Int = 0,
    val progressPercent: Int = 0,
    val progressFraction: Float = 0f,
    val remainingMl: Int = 2000,
    val stats: HydrationStats = HydrationCalculator.computeStats(emptyList(), 2000, LocalDateHelper.todayDateString()),
    val quizResults: List<QuizResultEntity> = emptyList(),
    val currentTip: HydrationTip = HydrationContent.tips.first(),
    val quizSession: QuizSessionState = QuizSessionState(),
    val plantSettings: PlantSettingsEntity = PlantSettingsEntity(),
    val plantProgress: PlantProgressSnapshot = PlantGrowthCalculator.evaluateGrowth(0, 2000),
    val plantHistory: List<PlantHistoryEntity> = emptyList(),
    val unlockedPlantIds: Set<String> = setOf("little_sprout"),
    val dailyChallenge: DailyChallengeSnapshot = EngagementCalculator.selectDailyChallenge(
        LocalDateHelper.todayDateString(),
        emptyList()
    ),
    val dailyChallengeHistory: List<DailyChallengeRecordEntity> = emptyList(),
    val weeklyChallenges: List<WeeklyChallengeItemState> = emptyList(),
    val achievements: List<AchievementItemState> = EngagementCalculator.buildAchievementStates(
        emptyList(),
        emptySet()
    )
)

private data class EngagementBundle(
    val streakRecord: StreakRecordEntity,
    val dailyChallengeRecords: List<DailyChallengeRecordEntity>,
    val weeklyProgressRows: List<WeeklyChallengeProgressEntity>,
    val achievementUnlocks: List<AchievementUnlockEntity>
)

@OptIn(ExperimentalCoroutinesApi::class)
class AquaDailyViewModel(
    application: Application,
    private val repository: AquaDailyRepository
) : AndroidViewModel(application) {

    private val todayDateFlow = MutableStateFlow(LocalDateHelper.todayDateString())
    private val tipIndexFlow = MutableStateFlow(
        (System.currentTimeMillis() / (1000 * 60 * 60)).toInt().mod(HydrationContent.tips.size)
    )
    private val quizSessionFlow = MutableStateFlow(buildNewQuizSession())
    private val initializedFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureDefaultSettings()
            repository.syncPlantHistoryForDate(LocalDateHelper.todayDateString())
            initializedFlow.value = true
        }
    }

    private val todayEntriesFlow = todayDateFlow.flatMapLatest { date ->
        repository.observeEntriesForDate(date)
    }

    private val plantBundleFlow = combine(
        repository.plantSettings,
        repository.plantHistory,
        repository.plantUnlocks
    ) { plantSettings, plantHistory, plantUnlocks ->
        Triple(plantSettings, plantHistory, plantUnlocks)
    }

    private val weeklyProgressFlow = todayDateFlow.flatMapLatest { date ->
        val weekStart = LocalDateHelper.currentWeekDates(date).firstOrNull() ?: date
        repository.observeWeeklyChallengeProgress(weekStart)
    }

    private val engagementBundleFlow = combine(
        repository.streakRecord,
        repository.dailyChallengeRecords,
        weeklyProgressFlow,
        repository.achievementUnlocks
    ) { streakRecord, dailyRecords, weeklyRows, achievementUnlocks ->
        EngagementBundle(
            streakRecord = streakRecord,
            dailyChallengeRecords = dailyRecords,
            weeklyProgressRows = weeklyRows,
            achievementUnlocks = achievementUnlocks
        )
    }

    val uiState: StateFlow<AquaUiState> = combine(
        initializedFlow,
        todayDateFlow,
        repository.settings,
        repository.allEntries,
        todayEntriesFlow,
        repository.quizResults,
        tipIndexFlow,
        quizSessionFlow,
        plantBundleFlow,
        engagementBundleFlow
    ) { values ->
        val initialized = values[0] as Boolean
        val todayDate = values[1] as String
        val settings = values[2] as UserSettingsEntity
        @Suppress("UNCHECKED_CAST")
        val allEntries = values[3] as List<WaterEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val todayEntries = values[4] as List<WaterEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val quizResults = values[5] as List<QuizResultEntity>
        val tipIndex = values[6] as Int
        val quizSession = values[7] as QuizSessionState
        @Suppress("UNCHECKED_CAST")
        val plantBundle = values[8] as Triple<PlantSettingsEntity, List<PlantHistoryEntity>, List<PlantUnlockEntity>>
        val engagement = values[9] as EngagementBundle

        val todayIntake = todayEntries.sumOf { it.amountMl.coerceAtLeast(0) }
        val progressPct = HydrationCalculator.calculateProgressPercent(todayIntake, settings.dailyGoalMl)
        val progressFrac = HydrationCalculator.calculateProgressFraction(todayIntake, settings.dailyGoalMl)
        val remaining = HydrationCalculator.calculateRemainingMl(todayIntake, settings.dailyGoalMl)
        val rawStats = HydrationCalculator.computeStats(allEntries, settings.dailyGoalMl, todayDate)
        val persistedBest = maxOf(rawStats.bestStreakDays, engagement.streakRecord.bestStreak)
        val stats = rawStats.copy(bestStreakDays = persistedBest)
        val tip = HydrationContent.tips[tipIndex.mod(HydrationContent.tips.size)]

        // Sync streak record when changed
        val lastCompletedDate = allEntries
            .groupBy { it.localDate }
            .filterValues { list -> list.sumOf { it.amountMl.coerceAtLeast(0) } >= settings.dailyGoalMl.coerceAtLeast(1) }
            .keys
            .maxOrNull()
        if (initialized && (
                engagement.streakRecord.currentStreak != stats.currentStreakDays ||
                    engagement.streakRecord.bestStreak != stats.bestStreakDays ||
                    engagement.streakRecord.lastCompletedDate != lastCompletedDate
                )
        ) {
            viewModelScope.launch {
                repository.syncStreakRecord(
                    currentStreak = stats.currentStreakDays,
                    computedBestStreak = rawStats.bestStreakDays,
                    lastCompletedDate = lastCompletedDate
                )
            }
        }

        // Plant progress & unlocks
        val plantProgress = PlantGrowthCalculator.evaluateGrowth(todayIntake, settings.dailyGoalMl)
        val eligibleUnlocks = PlantGrowthCalculator.computeEligibleUnlockIds(
            completedGoalDays = stats.completedGoalDays,
            bestStreakDays = stats.bestStreakDays,
            completedQuizCount = quizResults.size
        )
        val persistedIds = plantBundle.third.map { it.plantId }.toSet()
        val newlyUnlocked = eligibleUnlocks - persistedIds
        if (initialized && newlyUnlocked.isNotEmpty()) {
            viewModelScope.launch {
                repository.persistPlantUnlocks(newlyUnlocked)
            }
        }
        val mergedUnlocks = PlantGrowthCalculator.mergeUnlockedIds(plantBundle.third, eligibleUnlocks)

        // Daily Challenge (deterministic, avoids repeating recent questions)
        val dailyChallenge = EngagementCalculator.selectDailyChallenge(
            todayDate = todayDate,
            history = engagement.dailyChallengeRecords
        )

        // Weekly Challenges
        val weekStart = LocalDateHelper.currentWeekDates(todayDate).firstOrNull() ?: todayDate
        val weeklyChallenges = EngagementCalculator.evaluateWeeklyChallenges(
            todayDate = todayDate,
            allEntries = allEntries,
            dailyGoalMl = settings.dailyGoalMl,
            challengeHistory = engagement.dailyChallengeRecords,
            persistedWeeklyRows = engagement.weeklyProgressRows
        )
        val persistedWeeklyMap = engagement.weeklyProgressRows.associateBy { it.challengeId }
        val weeklyNeedsSync = weeklyChallenges.any { item ->
            val row = persistedWeeklyMap[item.definition.id]
            row == null || row.currentCount != item.currentCount || row.isCompleted != item.isCompleted
        }
        if (initialized && weeklyNeedsSync && (allEntries.isNotEmpty() || engagement.dailyChallengeRecords.isNotEmpty() || engagement.weeklyProgressRows.isNotEmpty())) {
            viewModelScope.launch {
                repository.syncWeeklyChallenges(weekStart, weeklyChallenges)
            }
        }

        // Achievements
        val completedWeeklyCount = weeklyChallenges.count { it.isCompleted }
        val eligibleAchievements = EngagementCalculator.computeEligibleAchievementIds(
            totalWaterEntriesCount = allEntries.size,
            bestStreakDays = stats.bestStreakDays,
            completedGoalDays = stats.completedGoalDays,
            completedDailyChallengeCount = engagement.dailyChallengeRecords.size,
            quizResults = quizResults,
            completedWeeklyChallengesThisWeek = completedWeeklyCount
        )
        val persistedAchIds = engagement.achievementUnlocks.map { it.achievementId }.toSet()
        val newAchievements = eligibleAchievements - persistedAchIds
        if (initialized && newAchievements.isNotEmpty()) {
            viewModelScope.launch {
                repository.persistAchievementUnlocks(newAchievements)
            }
        }
        val achievementStates = EngagementCalculator.buildAchievementStates(
            persistedUnlocks = engagement.achievementUnlocks,
            eligibleIds = eligibleAchievements
        )

        AquaUiState(
            isLoaded = initialized,
            todayDate = todayDate,
            settings = settings,
            strings = LocalizationProvider.stringsFor(settings.language),
            todayEntries = todayEntries,
            todayIntakeMl = todayIntake,
            progressPercent = progressPct,
            progressFraction = progressFrac,
            remainingMl = remaining,
            stats = stats,
            quizResults = quizResults,
            currentTip = tip,
            quizSession = quizSession,
            plantSettings = plantBundle.first,
            plantProgress = plantProgress,
            plantHistory = plantBundle.second,
            unlockedPlantIds = mergedUnlocks,
            dailyChallenge = dailyChallenge,
            dailyChallengeHistory = engagement.dailyChallengeRecords,
            weeklyChallenges = weeklyChallenges,
            achievements = achievementStates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AquaUiState()
    )

    fun refreshTodayDate() {
        val current = LocalDateHelper.todayDateString()
        if (todayDateFlow.value != current) {
            todayDateFlow.value = current
            viewModelScope.launch {
                repository.syncPlantHistoryForDate(current)
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(onboardingCompleted = true) }
        }
    }

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        refreshTodayDate()
        viewModelScope.launch {
            repository.addWaterEntry(amountMl)
        }
    }

    fun updateWaterEntry(entry: WaterEntryEntity, newAmountMl: Int) {
        if (newAmountMl <= 0) return
        viewModelScope.launch {
            repository.updateWaterEntry(entry, newAmountMl)
        }
    }

    fun deleteWaterEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteWaterEntry(entryId)
        }
    }

    fun undoLastWaterEntry(onResult: (WaterEntryEntity?) -> Unit = {}) {
        val date = LocalDateHelper.todayDateString()
        todayDateFlow.value = date
        viewModelScope.launch {
            val removed = repository.undoLastEntryForDate(date)
            onResult(removed)
        }
    }

    fun cycleHealthTip() {
        tipIndexFlow.update { (it + 1) % HydrationContent.tips.size }
    }

    fun updateGoalAndServing(dailyGoalMl: Int, servingSizeMl: Int, unit: String) {
        val safeGoal = dailyGoalMl.coerceIn(500, 8000)
        val safeServing = servingSizeMl.coerceIn(50, 1500)
        val safeUnit = if (unit == "oz") "oz" else "ml"
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    dailyGoalMl = safeGoal,
                    servingSizeMl = safeServing,
                    measurementUnit = safeUnit
                )
            }
        }
    }

    fun selectPlantVariety(plantId: String) {
        viewModelScope.launch {
            repository.updatePlantSettings { it.copy(selectedPlant = plantId) }
        }
    }

    fun updatePlantCustomization(
        plantName: String,
        potColorId: String,
        backgroundStyleId: String
    ) {
        val cleanName = plantName.trim().ifEmpty { "Dewdrop" }.take(24)
        viewModelScope.launch {
            repository.updatePlantSettings {
                it.copy(
                    plantName = cleanName,
                    potColor = potColorId,
                    backgroundStyle = backgroundStyleId
                )
            }
        }
    }

    fun updateLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(language = languageCode) }
        }
    }

    fun updateReminderSettings(
        enabled: Boolean,
        intervalMinutes: Int,
        startMinutes: Int,
        endMinutes: Int
    ) {
        viewModelScope.launch {
            val updated = repository.updateSettings {
                it.copy(
                    reminderEnabled = enabled,
                    reminderIntervalMinutes = intervalMinutes.coerceIn(30, 480),
                    reminderStartMinutes = startMinutes.coerceIn(0, 23 * 60 + 30),
                    reminderEndMinutes = endMinutes.coerceIn(startMinutes + 30, 23 * 60 + 59)
                )
            }
            val appContext = getApplication<Application>()
            if (updated.reminderEnabled) {
                ReminderScheduler.scheduleReminders(appContext, updated)
            } else {
                ReminderScheduler.cancelReminders(appContext)
            }
        }
    }

    fun sendSampleNotification() {
        ReminderScheduler.showHydrationNotification(
            context = getApplication(),
            title = "AquaDaily Reminder Active",
            message = "You're all set to receive gentle daytime hydration reminders!"
        )
    }

    fun startNewQuiz() {
        quizSessionFlow.value = buildNewQuizSession()
    }

    fun selectQuizOption(optionIndex: Int) {
        quizSessionFlow.update { session ->
            if (session.isCompleted) return@update session
            val updatedMap = session.selectedOptionByQuestionIndex.toMutableMap()
            updatedMap[session.currentIndex] = optionIndex
            session.copy(selectedOptionByQuestionIndex = updatedMap)
        }
    }

    fun advanceQuiz(onQuizFinished: () -> Unit) {
        val current = quizSessionFlow.value
        if (current.isCompleted || current.questions.isEmpty()) return
        val selected = current.selectedOptionByQuestionIndex[current.currentIndex] ?: return

        if (current.currentIndex < current.questions.lastIndex) {
            quizSessionFlow.value = current.copy(currentIndex = current.currentIndex + 1)
        } else {
            var correctCount = 0
            current.questions.forEachIndexed { idx, q ->
                val ans = if (idx == current.currentIndex) selected else current.selectedOptionByQuestionIndex[idx]
                if (ans == q.correctIndex) correctCount++
            }
            val total = current.questions.size
            val percent = ((correctCount.toDouble() / total.toDouble()) * 100.0).toInt()
            quizSessionFlow.value = current.copy(
                isCompleted = true,
                lastCorrectCount = correctCount,
                lastTotalCount = total,
                lastScorePercent = percent
            )
            viewModelScope.launch {
                repository.saveQuizResult(correctCount, total)
            }
            onQuizFinished()
        }
    }

    fun submitDailyChallengeAnswer(selectedOption: Int) {
        val currentState = uiState.value
        val snapshot = currentState.dailyChallenge
        if (snapshot.isCompleted) return
        if (selectedOption !in snapshot.question.options.indices) return
        viewModelScope.launch {
            repository.submitDailyChallengeAnswer(
                localDate = snapshot.localDate,
                question = snapshot.question,
                selectedOption = selectedOption
            )
        }
    }

    fun markWeeklyHistoryReviewed() {
        val date = LocalDateHelper.todayDateString()
        val weekStart = LocalDateHelper.currentWeekDates(date).firstOrNull() ?: date
        viewModelScope.launch {
            repository.markWeeklyHistoryReviewed(weekStart)
        }
    }

    fun resetProgress(resetSettingsToDefaults: Boolean) {
        viewModelScope.launch {
            repository.resetProgress(resetSettingsToDefaults)
            if (resetSettingsToDefaults) {
                ReminderScheduler.cancelReminders(getApplication())
            }
        }
    }

    private fun buildNewQuizSession(): QuizSessionState {
        val picked = HydrationContent.quizBank.shuffled().take(10)
        return QuizSessionState(
            questions = picked,
            currentIndex = 0,
            selectedOptionByQuestionIndex = emptyMap(),
            isCompleted = false,
            lastTotalCount = picked.size
        )
    }

    companion object {
        fun factory(application: AquaDailyApplication): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AquaDailyViewModel(application, application.repository) as T
                }
            }
        }
    }
}
