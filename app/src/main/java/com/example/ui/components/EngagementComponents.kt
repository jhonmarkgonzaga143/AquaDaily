package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.ChallengeCategory
import com.example.data.content.DailyChallengeContent
import com.example.domain.AchievementItemState
import com.example.domain.DailyBarPoint
import com.example.domain.DailyChallengeSnapshot
import com.example.domain.WeeklyChallengeItemState
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaLightBlue
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSky
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.SproutCardBg
import com.example.ui.theme.SproutCardBorder
import com.example.ui.theme.SproutDarkGreen
import com.example.ui.theme.SproutInactiveDot
import com.example.ui.theme.SproutInactiveTrack

@Composable
fun GrowingStreakCard(
    currentStreakDays: Int,
    bestStreakDays: Int,
    completedGoalDays: Int,
    weeklyPoints: List<DailyBarPoint>,
    todayIntakeMl: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val streakSubtitle = when {
        currentStreakDays >= 7 -> "Keep growing your healthy habits! Remarkable consistency."
        currentStreakDays >= 1 -> "Keep growing your healthy habits!"
        todayIntakeMl > 0 -> "Reach today's goal to sprout your streak!"
        else -> "Keep growing your healthy habits! Log water today to begin."
    }

    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, SproutCardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SproutCardBg, Color.White)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GrowingSproutIllustration(
                        size = 56.dp,
                        active = currentStreakDays > 0 || todayIntakeMl > 0
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your Growing Streak",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SproutDarkGreen
                        )
                        val dayWord = if (currentStreakDays == 1) "Day" else "Days"
                        Text(
                            text = "$currentStreakDays $dayWord",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = streakSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Weekly sprout indicator calendar (Mon–Sun)
                WeeklySproutCalendarRow(points = weeklyPoints)

                // Best Streak & Completed Days pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SproutCardBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SproutCardBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniSproutIcon(size = 15.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Best: ${bestStreakDays}d",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        color = AquaSoftSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AquaCardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = AquaIcons.WaterDrop,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Completed: $completedGoalDays",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklySproutCalendarRow(
    points: List<DailyBarPoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AquaCardBorder.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            points.forEach { point ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val circleBg = when {
                        point.goalReached -> MintSuccessBg
                        point.isToday -> AquaSoftSurface
                        else -> SproutInactiveTrack.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        point.goalReached -> MintSuccess.copy(alpha = 0.65f)
                        point.isToday -> AquaPrimary
                        else -> Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .border(
                                width = if (borderColor == Color.Transparent) 0.dp else 1.5.dp,
                                color = borderColor,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (point.goalReached) {
                            MiniSproutIcon(size = 18.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (point.isToday) AquaPrimary.copy(alpha = 0.6f)
                                        else SproutInactiveDot
                                    )
                            )
                        }
                    }

                    Text(
                        text = point.dayShortLabel.take(1),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (point.isToday || point.goalReached) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = when {
                            point.goalReached -> SproutDarkGreen
                            point.isToday -> AquaPrimary
                            else -> MutedLabel
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun DailyChallengeHomeCard(
    snapshot: DailyChallengeSnapshot,
    completedWeeklyCount: Int,
    totalWeeklyCount: Int,
    onStartChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = snapshot.question
    val isDone = snapshot.isCompleted

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onStartChallenge)
            .testTag("home_daily_challenge_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, if (isDone) SproutCardBorder else AquaCardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = if (isDone) {
                            listOf(Color.White, SproutCardBg.copy(alpha = 0.65f))
                        } else {
                            listOf(Color.White, AquaLightBlue.copy(alpha = 0.42f))
                        }
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row: Category pill + Status pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = categoryBgColor(question.category),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = question.category.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = categoryTintColor(question.category),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = if (isDone) MintSuccessBg else AquaSoftSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = SproutDarkGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = if (isDone) {
                                    if (snapshot.isCorrect) "Completed • Correct" else "Completed"
                                } else {
                                    "Daily Challenge"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDone) SproutDarkGreen else AquaPrimary
                            )
                        }
                    }
                }

                // Title & description
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = question.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading
                    )
                    Text(
                        text = question.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBody,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // CTA + weekly summary row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (totalWeeklyCount > 0) {
                            "Weekly: $completedWeeklyCount/$totalWeeklyCount done"
                        } else {
                            "1 quick question today"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateBody
                    )

                    if (isDone) {
                        OutlinedButton(
                            onClick = onStartChallenge,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SproutCardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = SproutDarkGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_start_challenge_button")
                        ) {
                            Text(
                                text = "Review Answer",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Button(
                            onClick = onStartChallenge,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_start_challenge_button")
                        ) {
                            Text(
                                text = "Start Challenge",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyChallengeRowCard(
    item: WeeklyChallengeItemState,
    modifier: Modifier = Modifier
) {
    val done = item.isCompleted
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (done) SproutCardBg.copy(alpha = 0.72f) else AquaSoftSurface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, if (done) SproutCardBorder else AquaCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (done) MintSuccessBg else Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        MiniSproutIcon(size = 20.dp)
                    } else {
                        Icon(
                            imageVector = AquaIcons.WaterDrop,
                            contentDescription = null,
                            tint = AquaPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.definition.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading
                    )
                    Text(
                        text = item.definition.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBody
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (done) MintSuccess else Color.White,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (done) "Done" else "${item.currentCount}/${item.definition.targetCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (done) Color.White else AquaPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { item.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (done) MintSuccess else AquaPrimary,
                trackColor = Color.White,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AchievementBadgeTile(
    item: AchievementItemState,
    modifier: Modifier = Modifier
) {
    val unlocked = item.isUnlocked
    val def = item.definition
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) Color.White else Color(0xFFF6F9FC),
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) SproutCardBorder else AquaCardBorder.copy(alpha = 0.7f)
        ),
        shadowElevation = if (unlocked) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) {
                            when (def.id) {
                                DailyChallengeContent.ACH_GROWING_HABIT,
                                DailyChallengeContent.ACH_SEVEN_DAY_TRACKER -> MintSuccessBg
                                else -> AquaSoftSurface
                            }
                        } else {
                            SproutInactiveTrack.copy(alpha = 0.7f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (def.id) {
                    DailyChallengeContent.ACH_GROWING_HABIT,
                    DailyChallengeContent.ACH_SEVEN_DAY_TRACKER -> {
                        GrowingSproutIllustration(size = 38.dp, active = unlocked)
                    }
                    DailyChallengeContent.ACH_FIRST_DROP -> {
                        Icon(
                            imageVector = AquaIcons.WaterDrop,
                            contentDescription = null,
                            tint = if (unlocked) AquaPrimary else SproutInactiveDot,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    DailyChallengeContent.ACH_KNOWLEDGE_EXPLORER -> {
                        Icon(
                            imageVector = AquaIcons.MenuBook,
                            contentDescription = null,
                            tint = if (unlocked) AquaPrimary else SproutInactiveDot,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    DailyChallengeContent.ACH_QUIZ_MASTER -> {
                        Icon(
                            imageVector = AquaIcons.Quiz,
                            contentDescription = null,
                            tint = if (unlocked) AquaSky else SproutInactiveDot,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = AquaIcons.EmojiEvents,
                            contentDescription = null,
                            tint = if (unlocked) MintSuccess else SproutInactiveDot,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = def.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (unlocked) NavyHeading else SlateBody
                    )
                    if (unlocked) {
                        Surface(
                            color = MintSuccessBg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Unlocked",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SproutDarkGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (unlocked) def.description else def.requirementLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unlocked) SlateBody else MutedLabel
                )
            }
        }
    }
}

fun categoryTintColor(category: ChallengeCategory): Color = when (category) {
    ChallengeCategory.HYDRATION_KNOWLEDGE -> AquaPrimary
    ChallengeCategory.HEALTHY_HABITS -> SproutDarkGreen
    ChallengeCategory.CONSISTENCY -> Color(0xFF0E7490)
    ChallengeCategory.WEEKLY_PROGRESS -> Color(0xFF1D4ED8)
}

fun categoryBgColor(category: ChallengeCategory): Color = when (category) {
    ChallengeCategory.HYDRATION_KNOWLEDGE -> AquaSoftSurface
    ChallengeCategory.HEALTHY_HABITS -> MintSuccessBg
    ChallengeCategory.CONSISTENCY -> Color(0xFFE0F2FE)
    ChallengeCategory.WEEKLY_PROGRESS -> Color(0xFFDBEAFE)
}
