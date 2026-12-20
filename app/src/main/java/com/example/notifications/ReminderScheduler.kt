package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.entity.UserSettingsEntity
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "aquadaily_hydration_reminders"
    private const val CHANNEL_NAME = "Hydration Reminders"
    private const val CHANNEL_DESC = "Gentle daytime reminders to drink water"
    private const val REQUEST_CODE = 1042
    const val NOTIFICATION_ID = 4201

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = CHANNEL_DESC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleReminders(context: Context, settings: UserSettingsEntity) {
        ensureNotificationChannel(context)
        cancelReminders(context)
        if (!settings.reminderEnabled) return

        val triggerAtMillis = computeNextTriggerTimeMillis(
            nowMillis = System.currentTimeMillis(),
            startMinutes = settings.reminderStartMinutes,
            endMinutes = settings.reminderEndMinutes,
            intervalMinutes = settings.reminderIntervalMinutes
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val existingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, HydrationReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existingIntent != null) {
            alarmManager.cancel(existingIntent)
            existingIntent.cancel()
        }
    }

    fun showHydrationNotification(context: Context, title: String, message: String) {
        if (!hasNotificationPermission(context)) return
        ensureNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(contentPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun computeNextTriggerTimeMillis(
        nowMillis: Long,
        startMinutes: Int,
        endMinutes: Int,
        intervalMinutes: Int
    ): Long {
        val safeInterval = intervalMinutes.coerceIn(30, 480)
        val safeStart = startMinutes.coerceIn(0, 23 * 60 + 45)
        val safeEnd = endMinutes.coerceIn(safeStart + 30, 23 * 60 + 59)

        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMinutesOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)

        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (nowMinutesOfDay < safeStart) {
            targetCal.set(Calendar.HOUR_OF_DAY, safeStart / 60)
            targetCal.set(Calendar.MINUTE, safeStart % 60)
        } else {
            val nextCandidateMinutes = nowMinutesOfDay + safeInterval
            if (nextCandidateMinutes <= safeEnd) {
                targetCal.add(Calendar.MINUTE, safeInterval)
            } else {
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
                targetCal.set(Calendar.HOUR_OF_DAY, safeStart / 60)
                targetCal.set(Calendar.MINUTE, safeStart % 60)
            }
        }
        return targetCal.timeInMillis
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, HydrationReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
