package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.DailyBarPoint
import com.example.domain.HydrationCalculator
import com.example.domain.LocalDateHelper
import com.example.ui.AquaUiState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
import com.example.ui.components.GrowingStreakCard
import com.example.ui.components.MiniSproutIcon
import com.example.ui.components.WeeklyChallengeRowCard
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaLightBlue
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaPrimaryDark
import com.example.ui.theme.AquaSky
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.WarmGoldAccent
import kotlin.math.max

@Composable
fun ProgressScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    onOpenAchievements: () -> Unit = {},
    onHistoryReviewed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stats = uiState.stats
    val settings = uiState.settings
    val unit = settings.measurementUnit

    LaunchedEffect(uiState.todayDate) {
        onHistoryReviewed()
    }

    val motivationalMessage = when {
        uiState.progressPercent >= 100 && stats.currentStreakDays >= 3 ->
            "Keep growing your healthy habits! ${stats.currentStreakDays}-day streak blooming."
        uiState.progressPercent >= 100 ->
            "Awesome! You completed today's hydration goal!"
        uiState.todayIntakeMl > 0 ->
            "You're doing great! Keep sipping toward today's goal!"
        stats.weeklyTotalMl > 0 ->
            "Welcome back! Every glass adds up to steady wellness."
        else ->
            "Ready to begin? Log your first glass on Home to track your progress."
    }

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AquaTopBar(title = uiState.strings.myProgress, onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // A. Growing Streak Card (green sprout icon + weekly sprout indicator)
                GrowingStreakCard(
                    currentStreakDays = stats.currentStreakDays,
                    bestStreakDays = stats.bestStreakDays,
                    completedGoalDays = stats.completedGoalDays,
                    weeklyPoints = stats.weeklyPoints,
                    todayIntakeMl = uiState.todayIntakeMl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_growing_streak_card")
                )

                // B. Weekly Overview Chart
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weekly Overview",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Text(
                                text = "Goal: ${HydrationCalculator.formatVolume(settings.dailyGoalMl, unit)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AquaPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        WeeklyBarChart(
                            points = stats.weeklyPoints,
                            dailyGoalMl = settings.dailyGoalMl,
                            servingSizeMl = settings.servingSizeMl
                        )
                        if (stats.weeklyTotalMl == 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No water logged yet this week. Your daily bars update automatically as you log water.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBody,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // C. Your Stats
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Your Stats",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )

                        val weekGlasses = HydrationCalculator.formatGlassesCount(stats.weeklyTotalMl, settings.servingSizeMl)
                        StatRowItem(
                            icon = AquaIcons.WaterDrop,
                            iconTint = AquaPrimary,
                            title = "Total This Week",
                            value = "$weekGlasses Glasses (${HydrationCalculator.formatVolume(stats.weeklyTotalMl, unit)})",
                            subtitle = "Daily average: ${HydrationCalculator.formatVolume(stats.weeklyAverageMl, unit)}"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        val bestDayLabel = if (stats.bestDayDate != null) {
                            val g = HydrationCalculator.formatGlassesCount(stats.bestDayMl, settings.servingSizeMl)
                            "$g Glasses (${HydrationCalculator.formatVolume(stats.bestDayMl, unit)}) • ${LocalDateHelper.formatShortDate(stats.bestDayDate)}"
                        } else {
                            "No recorded days yet"
                        }
                        StatRowItem(
                            icon = Icons.Filled.Star,
                            iconTint = WarmGoldAccent,
                            title = "Best Recorded Day",
                            value = bestDayLabel
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        StatRowItem(
                            icon = AquaIcons.CalendarMonth,
                            iconTint = AquaSky,
                            title = "Monthly Overview",
                            value = "${HydrationCalculator.formatVolume(stats.monthlyTotalMl, unit)} (${stats.monthlyCompletedDays} goals met)",
                            subtitle = "Active days: ${stats.monthlyActiveDays} • Daily avg: ${HydrationCalculator.formatVolume(stats.monthlyAverageMl, unit)}"
                        )
                        HorizontalDivider(color = AquaCardBorder)

                        val unlockedBadges = uiState.achievements.count { it.isUnlocked }
                        StatRowItem(
                            icon = AquaIcons.EmojiEvents,
                            iconTint = MintSuccess,
                            title = "Challenges & Badges",
                            value = "${uiState.dailyChallengeHistory.size} Daily Challenges • $unlockedBadges/${uiState.achievements.size} Badges",
                            subtitle = "${stats.completedGoalDays} goals completed • ${uiState.quizResults.size} quizzes taken"
                        )
                    }
                }

                // C2. Weekly Challenges Card
                if (uiState.weeklyChallenges.isNotEmpty()) {
                    AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Weekly Challenges",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NavyHeading
                                )
                                val doneCount = uiState.weeklyChallenges.count { it.isCompleted }
                                Text(
                                    text = "$doneCount / ${uiState.weeklyChallenges.size} done",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MintSuccess
                                )
                            }
                            uiState.weeklyChallenges.forEach { item ->
                                WeeklyChallengeRowCard(item = item)
                            }
                        }
                    }
                }

                // C3. Achievements Preview Shortcut
                val unlockedCount = uiState.achievements.count { it.isUnlocked }
                AquaWhiteCard(
                    onClick = onOpenAchievements,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_achievements_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MintSuccessBg),
                            contentAlignment = Alignment.Center
                        ) {
                            MiniSproutIcon(size = 24.dp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Achievement Badges",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Text(
                                text = "$unlockedCount of ${uiState.achievements.size} unlocked from your real activity",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBody
                            )
                        }
                        TextButton(onClick = onOpenAchievements) {
                            Text("View", fontWeight = FontWeight.Bold, color = AquaPrimary)
                        }
                    }
                }

                // D. Motivational Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AquaLightBlue.copy(alpha = 0.78f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AquaIcons.EmojiEvents,
                                contentDescription = null,
                                tint = WarmGoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = motivationalMessage,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NavyHeading
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(
    points: List<DailyBarPoint>,
    dailyGoalMl: Int,
    servingSizeMl: Int
) {
    val maxData = points.maxOfOrNull { it.intakeMl } ?: 0
    val chartMax = max(dailyGoalMl, maxData).coerceAtLeast(500)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val goalRatio = (dailyGoalMl.toFloat() / chartMax.toFloat()).coerceIn(0f, 1f)
                val goalY = h * (1f - goalRatio)

                // Subtle horizontal goal reference line
                drawLine(
                    color = AquaPrimary.copy(alpha = 0.35f),
                    start = Offset(0f, goalY),
                    end = Offset(w, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                val count = points.size.coerceAtLeast(1)
                val slotWidth = w / count
                val barWidth = (slotWidth * 0.54f).coerceAtMost(28.dp.toPx())

                points.forEachIndexed { idx, point ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                    // Background track bar
                    drawRoundRect(
                        color = Color(0xFFEDF4FD),
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, h),
                        cornerRadius = corner
                    )

                    if (point.intakeMl > 0) {
                        val ratio = (point.intakeMl.toFloat() / chartMax.toFloat()).coerceIn(0.06f, 1f)
                        val barHeight = h * ratio
                        val topY = h - barHeight
                        val brush = when {
                            point.isToday -> Brush.verticalGradient(listOf(AquaSky, AquaPrimary))
                            point.goalReached -> Brush.verticalGradient(listOf(Color(0xFF4ADE80), MintSuccess))
                            else -> Brush.verticalGradient(listOf(Color(0xFF60A5FA), AquaPrimaryDark))
                        }
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(left, topY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = point.dayShortLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (point.isToday) AquaPrimary else SlateBody
                    )
                    Text(
                        text = if (point.intakeMl > 0) {
                            "${HydrationCalculator.formatGlassesCount(point.intakeMl, servingSizeMl)}g"
                        } else {
                            "0"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (point.isToday) NavyHeading else Color(0xFF8AA0B8)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRowItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = SlateBody
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NavyHeading
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBody
                )
            }
        }
    }
}
