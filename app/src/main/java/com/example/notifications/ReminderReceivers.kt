package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AquaDailyDatabase
import com.example.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class HydrationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AquaDailyDatabase.getInstance(context.applicationContext)
                val settings = db.userSettingsDao().getSettingsOnce() ?: UserSettingsEntity()
                if (settings.reminderEnabled) {
                    val cal = Calendar.getInstance()
                    val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    if (currentMinutes in settings.reminderStartMinutes..settings.reminderEndMinutes) {
                        ReminderScheduler.showHydrationNotification(
                            context = context.applicationContext,
                            title = "Time for a glass of water",
                            message = "Stay hydrated today — tap to log your next sip in AquaDaily."
                        )
                    }
                    ReminderScheduler.scheduleReminders(context.applicationContext, settings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AquaDailyDatabase.getInstance(context.applicationContext)
                    val settings = db.userSettingsDao().getSettingsOnce() ?: UserSettingsEntity()
                    if (settings.reminderEnabled) {
                        ReminderScheduler.scheduleReminders(context.applicationContext, settings)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
