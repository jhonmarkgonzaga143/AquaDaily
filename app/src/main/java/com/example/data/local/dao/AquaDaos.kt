package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.PlantHistoryEntity
import com.example.data.local.entity.PlantSettingsEntity
import com.example.data.local.entity.PlantUnlockEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.local.entity.WaterEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterEntryDao {
    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun observeAllEntries(): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries WHERE local_date = :localDate ORDER BY timestamp DESC")
    fun observeEntriesByDate(localDate: String): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries WHERE local_date = :localDate ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestEntryForDate(localDate: String): WaterEntryEntity?

    @Query("SELECT COALESCE(SUM(amount_ml), 0) FROM water_entries WHERE local_date = :localDate")
    suspend fun getTotalForDate(localDate: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: WaterEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: WaterEntryEntity)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM water_entries")
    suspend fun deleteAllEntries()
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)
}

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY completed_at DESC")
    fun observeAllResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: QuizResultEntity): Long

    @Query("DELETE FROM quiz_results")
    suspend fun deleteAllResults()
}

@Dao
interface PlantDao {
    @Query("SELECT * FROM plant_settings WHERE id = 1")
    fun observePlantSettings(): Flow<PlantSettingsEntity?>

    @Query("SELECT * FROM plant_settings WHERE id = 1")
    suspend fun getPlantSettingsOnce(): PlantSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlantSettings(settings: PlantSettingsEntity)

    @Query("SELECT * FROM plant_history ORDER BY local_date DESC")
    fun observePlantHistory(): Flow<List<PlantHistoryEntity>>

    @Query("SELECT * FROM plant_history WHERE local_date = :localDate LIMIT 1")
    suspend fun getHistoryForDate(localDate: String): PlantHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlantHistory(history: PlantHistoryEntity)

    @Query("DELETE FROM plant_history")
    suspend fun deleteAllPlantHistory()

    @Query("SELECT * FROM plant_unlocks ORDER BY unlocked_at ASC")
    fun observePlantUnlocks(): Flow<List<PlantUnlockEntity>>

    @Query("SELECT plant_id FROM plant_unlocks")
    suspend fun getUnlockedPlantIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlantUnlock(unlock: PlantUnlockEntity)

    @Query("DELETE FROM plant_unlocks WHERE plant_id != 'little_sprout'")
    suspend fun resetNonDefaultUnlocks()
}

@Dao
interface EngagementDao {
    // Streak metadata
    @Query("SELECT * FROM streak_records WHERE id = 1")
    fun observeStreakRecord(): Flow<com.example.data.local.entity.StreakRecordEntity?>

    @Query("SELECT * FROM streak_records WHERE id = 1")
    suspend fun getStreakRecordOnce(): com.example.data.local.entity.StreakRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakRecord(record: com.example.data.local.entity.StreakRecordEntity)

    @Query("DELETE FROM streak_records")
    suspend fun deleteStreakRecords()

    // Daily challenges (unique per local_date -> IGNORE prevents duplicate submissions/rewards)
    @Query("SELECT * FROM daily_challenge_records ORDER BY local_date DESC")
    fun observeAllDailyChallenges(): Flow<List<com.example.data.local.entity.DailyChallengeRecordEntity>>

    @Query("SELECT * FROM daily_challenge_records WHERE local_date = :localDate LIMIT 1")
    suspend fun getDailyChallengeForDate(localDate: String): com.example.data.local.entity.DailyChallengeRecordEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDailyChallenge(record: com.example.data.local.entity.DailyChallengeRecordEntity): Long

    @Query("DELETE FROM daily_challenge_records")
    suspend fun deleteAllDailyChallenges()

    // Weekly challenges
    @Query("SELECT * FROM weekly_challenge_progress WHERE week_start_date = :weekStartDate ORDER BY challenge_id ASC")
    fun observeWeeklyProgress(weekStartDate: String): Flow<List<com.example.data.local.entity.WeeklyChallengeProgressEntity>>

    @Query("SELECT * FROM weekly_challenge_progress WHERE week_start_date = :weekStartDate AND challenge_id = :challengeId LIMIT 1")
    suspend fun getWeeklyProgressOnce(
        weekStartDate: String,
        challengeId: String
    ): com.example.data.local.entity.WeeklyChallengeProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyProgress(progress: com.example.data.local.entity.WeeklyChallengeProgressEntity)

    @Query("DELETE FROM weekly_challenge_progress")
    suspend fun deleteAllWeeklyProgress()

    // Achievements (unique per achievement_id -> IGNORE prevents duplicate unlocks)
    @Query("SELECT * FROM achievement_unlocks ORDER BY unlocked_at ASC")
    fun observeAchievementUnlocks(): Flow<List<com.example.data.local.entity.AchievementUnlockEntity>>

    @Query("SELECT achievement_id FROM achievement_unlocks")
    suspend fun getUnlockedAchievementIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementUnlock(unlock: com.example.data.local.entity.AchievementUnlockEntity): Long

    @Query("DELETE FROM achievement_unlocks")
    suspend fun deleteAllAchievementUnlocks()
}
