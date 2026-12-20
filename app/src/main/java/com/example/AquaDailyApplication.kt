package com.example

import android.app.Application
import com.example.data.local.AquaDailyDatabase
import com.example.data.repository.AquaDailyRepository
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AquaDailyApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AquaDailyDatabase by lazy {
        AquaDailyDatabase.getInstance(this)
    }

    val repository: AquaDailyRepository by lazy {
        AquaDailyRepository(
            waterEntryDao = database.waterEntryDao(),
            userSettingsDao = database.userSettingsDao(),
            quizResultDao = database.quizResultDao(),
            plantDao = database.plantDao(),
            engagementDao = database.engagementDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannel(this)
        appScope.launch {
            val settings = repository.ensureDefaultSettings()
            if (settings.reminderEnabled) {
                ReminderScheduler.scheduleReminders(this@AquaDailyApplication, settings)
            }
        }
    }
}
