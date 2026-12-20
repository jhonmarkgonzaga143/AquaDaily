package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        WaterEntryEntity::class,
        UserSettingsEntity::class,
        QuizResultEntity::class,
        PlantSettingsEntity::class,
        PlantHistoryEntity::class,
        PlantUnlockEntity::class,
        StreakRecordEntity::class,
        DailyChallengeRecordEntity::class,
        WeeklyChallengeProgressEntity::class,
        AchievementUnlockEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AquaDailyDatabase : RoomDatabase() {
    abstract fun waterEntryDao(): WaterEntryDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun plantDao(): PlantDao
    abstract fun engagementDao(): EngagementDao

    companion object {
        @Volatile
        private var INSTANCE: AquaDailyDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plant_settings` (
                        `id` INTEGER NOT NULL,
                        `selected_plant` TEXT NOT NULL,
                        `plant_name` TEXT NOT NULL,
                        `pot_color` TEXT NOT NULL,
                        `background_style` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plant_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `local_date` TEXT NOT NULL,
                        `daily_intake_ml` INTEGER NOT NULL,
                        `daily_goal_ml` INTEGER NOT NULL,
                        `growth_stage` INTEGER NOT NULL,
                        `goal_completed` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_plant_history_local_date` ON `plant_history` (`local_date`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plant_unlocks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `plant_id` TEXT NOT NULL,
                        `unlocked_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_plant_unlocks_plant_id` ON `plant_unlocks` (`plant_id`)"
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `plant_settings` (`id`, `selected_plant`, `plant_name`, `pot_color`, `background_style`)
                    VALUES (1, 'little_sprout', 'Dewdrop', 'classic_blue', 'sky_breeze')
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `plant_unlocks` (`plant_id`, `unlocked_at`)
                    VALUES ('little_sprout', ${System.currentTimeMillis()})
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `streak_records` (
                        `id` INTEGER NOT NULL,
                        `current_streak` INTEGER NOT NULL,
                        `best_streak` INTEGER NOT NULL,
                        `last_completed_date` TEXT,
                        `updated_at` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_challenge_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `local_date` TEXT NOT NULL,
                        `question_id` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `selected_option` INTEGER NOT NULL,
                        `is_correct` INTEGER NOT NULL,
                        `score` INTEGER NOT NULL,
                        `completed_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_daily_challenge_records_local_date` ON `daily_challenge_records` (`local_date`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `weekly_challenge_progress` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `week_start_date` TEXT NOT NULL,
                        `challenge_id` TEXT NOT NULL,
                        `current_count` INTEGER NOT NULL,
                        `target_count` INTEGER NOT NULL,
                        `is_completed` INTEGER NOT NULL,
                        `completed_at` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_weekly_challenge_progress_week_start_date_challenge_id` ON `weekly_challenge_progress` (`week_start_date`, `challenge_id`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `achievement_unlocks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `achievement_id` TEXT NOT NULL,
                        `unlocked_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_achievement_unlocks_achievement_id` ON `achievement_unlocks` (`achievement_id`)"
                )
            }
        }

        fun getInstance(context: Context): AquaDailyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): AquaDailyDatabase {
            return Room.databaseBuilder(
                appContext,
                AquaDailyDatabase::class.java,
                "aquadaily_local.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val instance = getInstance(appContext)
                            instance.userSettingsDao().upsertSettings(UserSettingsEntity())
                            instance.plantDao().upsertPlantSettings(PlantSettingsEntity())
                            instance.plantDao().insertPlantUnlock(
                                PlantUnlockEntity(
                                    plantId = "little_sprout",
                                    unlockedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                })
                .build()
        }
    }
}
