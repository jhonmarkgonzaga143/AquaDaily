package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AquaDailyDatabase
import com.example.data.repository.AquaDailyRepository
import com.example.domain.HydrationCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AquaDailyDatabase
    private lateinit var repository: AquaDailyRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AquaDailyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AquaDailyRepository(
            waterEntryDao = database.waterEntryDao(),
            userSettingsDao = database.userSettingsDao(),
            quizResultDao = database.quizResultDao(),
            plantDao = database.plantDao(),
            engagementDao = database.engagementDao()
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `app name is AquaDaily`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AquaDaily", appName)
    }

    @Test
    fun `repository add edit undo delete and reset persist properly`() = runTest {
        val id1 = repository.addWaterEntry(250, timestamp = 1_700_000_000_000L)
        val id2 = repository.addWaterEntry(500, timestamp = 1_700_000_060_000L)
        assertNotNull(id1)
        assertNotNull(id2)

        // Invalid non-positive amounts are rejected
        assertNull(repository.addWaterEntry(0))
        assertNull(repository.addWaterEntry(-150))

        var entries = repository.allEntries.first()
        assertEquals(2, entries.size)
        assertEquals(750, entries.sumOf { it.amountMl })

        // Edit first entry
        val latest = entries.first()
        repository.updateWaterEntry(latest, 350)
        entries = repository.allEntries.first()
        assertEquals(600, entries.sumOf { it.amountMl })

        // Undo most recent for that date
        val undone = repository.undoLastEntryForDate(latest.localDate)
        assertNotNull(undone)
        entries = repository.allEntries.first()
        assertEquals(1, entries.size)

        // Save quiz result & verify reset clears both entries and quiz results
        repository.saveQuizResult(9, 10)
        assertEquals(1, repository.quizResults.first().size)

        repository.resetProgress(resetSettingsToDefaults = false)
        assertEquals(0, repository.allEntries.first().size)
        assertEquals(0, repository.quizResults.first().size)
    }

    @Test
    fun `streak and weekly overview calculate accurately from real entries`() = runTest {
        // Test HydrationCalculator with multi-day entries
        val entries = listOf(
            com.example.data.local.entity.WaterEntryEntity(1, 2000, 1L, "2026-12-01"),
            com.example.data.local.entity.WaterEntryEntity(2, 500, 2L, "2026-12-02"), // missed goal
            com.example.data.local.entity.WaterEntryEntity(3, 2100, 3L, "2026-12-03"),
            com.example.data.local.entity.WaterEntryEntity(4, 2400, 4L, "2026-12-04")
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
}
