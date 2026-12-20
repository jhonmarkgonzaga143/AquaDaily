package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "water_entries")
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "amount_ml") val amountMl: Int,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "local_date") val localDate: String
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "daily_goal_ml") val dailyGoalMl: Int = 2000,
    @ColumnInfo(name = "serving_size_ml") val servingSizeMl: Int = 250,
    @ColumnInfo(name = "measurement_unit") val measurementUnit: String = "ml",
    @ColumnInfo(name = "language") val language: String = "en",
    @ColumnInfo(name = "reminder_enabled") val reminderEnabled: Boolean = false,
    @ColumnInfo(name = "reminder_interval_minutes") val reminderIntervalMinutes: Int = 120,
    @ColumnInfo(name = "reminder_start_minutes") val reminderStartMinutes: Int = 8 * 60,
    @ColumnInfo(name = "reminder_end_minutes") val reminderEndMinutes: Int = 21 * 60,
    @ColumnInfo(name = "onboarding_completed") val onboardingCompleted: Boolean = false
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "score_percent") val scorePercent: Int,
    @ColumnInfo(name = "correct_answers") val correctAnswers: Int,
    @ColumnInfo(name = "total_questions") val totalQuestions: Int,
    @ColumnInfo(name = "completed_at") val completedAt: Long
)

@Entity(tableName = "plant_settings")
data class PlantSettingsEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "selected_plant") val selectedPlant: String = "little_sprout",
    @ColumnInfo(name = "plant_name") val plantName: String = "Dewdrop",
    @ColumnInfo(name = "pot_color") val potColor: String = "classic_blue",
    @ColumnInfo(name = "background_style") val backgroundStyle: String = "sky_breeze"
)

@Entity(
    tableName = "plant_history",
    indices = [Index(value = ["local_date"], unique = true)]
)
data class PlantHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "local_date") val localDate: String,
    @ColumnInfo(name = "daily_intake_ml") val dailyIntakeMl: Int,
    @ColumnInfo(name = "daily_goal_ml") val dailyGoalMl: Int,
    @ColumnInfo(name = "growth_stage") val growthStage: Int,
    @ColumnInfo(name = "goal_completed") val goalCompleted: Boolean
)

@Entity(
    tableName = "plant_unlocks",
    indices = [Index(value = ["plant_id"], unique = true)]
)
data class PlantUnlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "plant_id") val plantId: String,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Long
)

@Entity(tableName = "streak_records")
data class StreakRecordEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "current_streak") val currentStreak: Int = 0,
    @ColumnInfo(name = "best_streak") val bestStreak: Int = 0,
    @ColumnInfo(name = "last_completed_date") val lastCompletedDate: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = 0L
)

@Entity(
    tableName = "daily_challenge_records",
    indices = [Index(value = ["local_date"], unique = true)]
)
data class DailyChallengeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "local_date") val localDate: String,
    @ColumnInfo(name = "question_id") val questionId: String,
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "selected_option") val selectedOption: Int,
    @ColumnInfo(name = "is_correct") val isCorrect: Boolean,
    @ColumnInfo(name = "score") val score: Int,
    @ColumnInfo(name = "completed_at") val completedAt: Long
)

@Entity(
    tableName = "weekly_challenge_progress",
    indices = [Index(value = ["week_start_date", "challenge_id"], unique = true)]
)
data class WeeklyChallengeProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "week_start_date") val weekStartDate: String,
    @ColumnInfo(name = "challenge_id") val challengeId: String,
    @ColumnInfo(name = "current_count") val currentCount: Int,
    @ColumnInfo(name = "target_count") val targetCount: Int,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null
)

@Entity(
    tableName = "achievement_unlocks",
    indices = [Index(value = ["achievement_id"], unique = true)]
)
data class AchievementUnlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "achievement_id") val achievementId: String,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Long
)
