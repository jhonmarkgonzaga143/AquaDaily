package com.example.domain

import com.example.data.local.entity.WaterEntryEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class DailyBarPoint(
    val localDate: String,
    val dayShortLabel: String,
    val intakeMl: Int,
    val goalMl: Int,
    val isToday: Boolean,
    val goalReached: Boolean
)

data class HydrationStats(
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val completedGoalDays: Int,
    val weeklyTotalMl: Int,
    val weeklyAverageMl: Int,
    val bestDayDate: String?,
    val bestDayMl: Int,
    val monthlyTotalMl: Int,
    val monthlyAverageMl: Int,
    val monthlyCompletedDays: Int,
    val monthlyActiveDays: Int,
    val weeklyPoints: List<DailyBarPoint>
)

object LocalDateHelper {
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val displayDateFormatter = SimpleDateFormat("MMM d", Locale.getDefault())

    fun todayDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(nowMillis))
    }

    fun formatTime(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        return formatter.format(Date(timestampMillis))
    }

    fun formatShortDate(localDate: String): String {
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(localDate)
            if (parsed != null) SimpleDateFormat("MMM d", Locale.getDefault()).format(parsed) else localDate
        } catch (_: Exception) {
            localDate
        }
    }

    fun parseDateToCalendar(localDate: String): Calendar {
        val cal = Calendar.getInstance()
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(localDate)
            if (parsed != null) {
                cal.time = parsed
            }
        } catch (_: Exception) {
        }
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    fun addDays(localDate: String, deltaDays: Int): String {
        val cal = parseDateToCalendar(localDate)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun currentWeekDates(todayDate: String): List<String> {
        val cal = parseDateToCalendar(todayDate)
        cal.firstDayOfWeek = Calendar.MONDAY
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val offsetFromMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, -offsetFromMonday)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0 until 7).map { i ->
            val d = formatter.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            d
        }
    }

    fun currentYearMonthPrefix(todayDate: String): String {
        return if (todayDate.length >= 7) todayDate.substring(0, 7) else todayDate
    }

    fun dayOfMonthNumber(todayDate: String): Int {
        return try {
            todayDate.substring(8, 10).toInt().coerceAtLeast(1)
        } catch (_: Exception) {
            1
        }
    }
}

object HydrationCalculator {
    private const val ML_PER_FL_OZ = 29.5735

    fun calculateProgressPercent(currentIntakeMl: Int, dailyGoalMl: Int): Int {
        if (dailyGoalMl <= 0 || currentIntakeMl <= 0) return 0
        return ((currentIntakeMl.toDouble() / dailyGoalMl.toDouble()) * 100.0).roundToInt()
    }

    fun calculateProgressFraction(currentIntakeMl: Int, dailyGoalMl: Int): Float {
        if (dailyGoalMl <= 0 || currentIntakeMl <= 0) return 0f
        return (currentIntakeMl.toFloat() / dailyGoalMl.toFloat()).coerceIn(0f, 1f)
    }

    fun calculateRemainingMl(currentIntakeMl: Int, dailyGoalMl: Int): Int {
        if (dailyGoalMl <= 0) return 0
        return max(0, dailyGoalMl - max(0, currentIntakeMl))
    }

    fun calculateGlasses(amountMl: Int, servingSizeMl: Int): Double {
        if (servingSizeMl <= 0 || amountMl <= 0) return 0.0
        return amountMl.toDouble() / servingSizeMl.toDouble()
    }

    fun formatGlassesCount(amountMl: Int, servingSizeMl: Int): String {
        val glasses = calculateGlasses(amountMl, servingSizeMl)
        val roundedInt = glasses.roundToInt()
        return if (kotlin.math.abs(glasses - roundedInt) < 0.05) {
            roundedInt.toString()
        } else {
            String.format(Locale.getDefault(), "%.1f", glasses)
        }
    }

    fun formatVolume(amountMl: Int, unit: String): String {
        val safeMl = max(0, amountMl)
        return if (unit == "oz") {
            val oz = safeMl / ML_PER_FL_OZ
            String.format(Locale.getDefault(), "%.1f fl oz", oz)
        } else {
            String.format(Locale.getDefault(), "%,d ml", safeMl)
        }
    }

    fun formatLitersApprox(amountMl: Int): String {
        val liters = amountMl / 1000.0
        return if (kotlin.math.abs(liters - liters.roundToInt()) < 0.05) {
            "${liters.roundToInt()} Liters"
        } else {
            String.format(Locale.getDefault(), "%.1f Liters", liters)
        }
    }

    fun computeStats(
        entries: List<WaterEntryEntity>,
        dailyGoalMl: Int,
        todayDate: String
    ): HydrationStats {
        val dailyTotals = entries.groupBy { it.localDate }
            .mapValues { (_, list) -> list.sumOf { max(0, it.amountMl) } }

        val safeGoal = dailyGoalMl.coerceAtLeast(1)

        // Completed days across all history
        val completedDates = dailyTotals.filterValues { it >= safeGoal }.keys.sorted()
        val completedCount = completedDates.size

        // Current streak: consecutive completed days ending today, or ending yesterday if today isn't completed yet
        val completedSet = completedDates.toHashSet()
        var currentStreak = 0
        var cursor = if (completedSet.contains(todayDate)) {
            todayDate
        } else {
            LocalDateHelper.addDays(todayDate, -1)
        }
        while (completedSet.contains(cursor)) {
            currentStreak++
            cursor = LocalDateHelper.addDays(cursor, -1)
        }

        // Best streak across all history
        var bestStreak = 0
        if (completedDates.isNotEmpty()) {
            var run = 1
            bestStreak = 1
            for (i in 1 until completedDates.size) {
                val expectedNext = LocalDateHelper.addDays(completedDates[i - 1], 1)
                if (completedDates[i] == expectedNext) {
                    run++
                    if (run > bestStreak) bestStreak = run
                } else {
                    run = 1
                }
            }
        }

        // Weekly overview (Mon..Sun of current week)
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val weekDates = LocalDateHelper.currentWeekDates(todayDate)
        val weeklyPoints = weekDates.mapIndexed { idx, date ->
            val intake = dailyTotals[date] ?: 0
            DailyBarPoint(
                localDate = date,
                dayShortLabel = dayLabels[idx],
                intakeMl = intake,
                goalMl = safeGoal,
                isToday = date == todayDate,
                goalReached = intake >= safeGoal
            )
        }

        val weeklyTotalMl = weeklyPoints.sumOf { it.intakeMl }
        val elapsedDaysInWeek = (weekDates.indexOf(todayDate).takeIf { it >= 0 } ?: 6) + 1
        val weeklyAverageMl = if (elapsedDaysInWeek > 0) weeklyTotalMl / elapsedDaysInWeek else 0

        // Best recorded day overall
        val bestEntry = dailyTotals.maxByOrNull { it.value }
        val bestDayDate = if (bestEntry != null && bestEntry.value > 0) bestEntry.key else null
        val bestDayMl = bestEntry?.value ?: 0

        // Monthly overview (current calendar month)
        val monthPrefix = LocalDateHelper.currentYearMonthPrefix(todayDate)
        val monthEntries = dailyTotals.filterKeys { it.startsWith(monthPrefix) }
        val monthlyTotalMl = monthEntries.values.sum()
        val daysElapsedMonth = LocalDateHelper.dayOfMonthNumber(todayDate)
        val monthlyAverageMl = if (daysElapsedMonth > 0) monthlyTotalMl / daysElapsedMonth else 0
        val monthlyCompletedDays = monthEntries.values.count { it >= safeGoal }
        val monthlyActiveDays = monthEntries.values.count { it > 0 }

        return HydrationStats(
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            completedGoalDays = completedCount,
            weeklyTotalMl = weeklyTotalMl,
            weeklyAverageMl = weeklyAverageMl,
            bestDayDate = bestDayDate,
            bestDayMl = bestDayMl,
            monthlyTotalMl = monthlyTotalMl,
            monthlyAverageMl = monthlyAverageMl,
            monthlyCompletedDays = monthlyCompletedDays,
            monthlyActiveDays = monthlyActiveDays,
            weeklyPoints = weeklyPoints
        )
    }
}
