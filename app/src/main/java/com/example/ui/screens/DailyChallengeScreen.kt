package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.DailyChallengeContent
import com.example.domain.LocalDateHelper
import com.example.ui.AquaUiState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
import com.example.ui.components.MiniSproutIcon
import com.example.ui.components.WeeklyChallengeRowCard
import com.example.ui.components.categoryBgColor
import com.example.ui.components.categoryTintColor
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.SproutCardBg
import com.example.ui.theme.SproutCardBorder
import com.example.ui.theme.SproutDarkGreen

@Composable
fun DailyChallengeScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenFullQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.dailyChallenge
    val question = snapshot.question
    val isSubmitted = snapshot.isCompleted

    var pendingSelection by remember(snapshot.localDate, question.id) {
        mutableStateOf<Int?>(null)
    }
    val activeSelection = if (isSubmitted) snapshot.selectedOption else pendingSelection

    val optionLetters = listOf("A", "B", "C", "D")
    val totalCompleted = uiState.dailyChallengeHistory.size
    val totalCorrect = uiState.dailyChallengeHistory.count { it.isCorrect }

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AquaTopBar(
                title = "Daily Challenge",
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary Strip (real local records)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AquaCardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$totalCompleted",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = AquaPrimary
                            )
                            Text(
                                text = "Completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateBody
                            )
                        }
                    }
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SproutCardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$totalCorrect",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = SproutDarkGreen
                            )
                            Text(
                                text = "Correct Answers",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateBody
                            )
                        }
                    }
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AquaCardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${DailyChallengeContent.questionBank.size}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Text(
                                text = "Offline Bank",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateBody
                            )
                        }
                    }
                }

                // Today's Question Card
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                            Text(
                                text = LocalDateHelper.formatShortDate(snapshot.localDate),
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedLabel
                            )
                        }

                        Text(
                            text = question.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )

                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = NavyHeading
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // 4 answer options
                        question.options.forEachIndexed { idx, optionText ->
                            val isSelected = activeSelection == idx
                            val isCorrectOption = idx == question.correctIndex

                            val bgColor = when {
                                !isSubmitted && isSelected -> AquaSoftSurface
                                !isSubmitted -> Color.White
                                isCorrectOption -> MintSuccessBg
                                isSelected && !isCorrectOption -> Color(0xFFFEE2E2)
                                else -> Color(0xFFF8FAFC)
                            }
                            val borderColor = when {
                                !isSubmitted && isSelected -> AquaPrimary
                                !isSubmitted -> AquaCardBorder
                                isCorrectOption -> MintSuccess
                                isSelected && !isCorrectOption -> ErrorRed
                                else -> AquaCardBorder.copy(alpha = 0.7f)
                            }
                            val badgeBg = when {
                                !isSubmitted && isSelected -> AquaPrimary
                                !isSubmitted -> AquaSoftSurface
                                isCorrectOption -> MintSuccess
                                isSelected && !isCorrectOption -> ErrorRed
                                else -> Color(0xFFE2E8F0)
                            }
                            val badgeTextColor = when {
                                (!isSubmitted && isSelected) || (isSubmitted && (isCorrectOption || isSelected)) -> Color.White
                                else -> NavyHeading
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isSubmitted) {
                                        pendingSelection = idx
                                    }
                                    .minimumInteractiveComponentSize()
                                    .testTag("challenge_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(if (isSelected || (isSubmitted && isCorrectOption)) 1.5.dp else 1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(badgeBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            isSubmitted && isCorrectOption -> {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "Correct option",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            isSubmitted && isSelected && !isCorrectOption -> {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Incorrect selection",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            else -> {
                                                Text(
                                                    text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = badgeTextColor
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected || (isSubmitted && isCorrectOption)) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = NavyHeading,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (!isSubmitted) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { pendingSelection?.let(onSubmitAnswer) },
                                enabled = pendingSelection != null,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_daily_challenge_button")
                            ) {
                                Text(
                                    text = "Submit Answer",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        } else {
                            // Explanation & saved status panel
                            Surface(
                                color = if (snapshot.isCorrect) SproutCardBg else AquaSoftSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (snapshot.isCorrect) SproutCardBorder else AquaCardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily_challenge_explanation")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (snapshot.isCorrect) {
                                            MiniSproutIcon(size = 20.dp)
                                        } else {
                                            Icon(
                                                imageVector = AquaIcons.Lightbulb,
                                                contentDescription = null,
                                                tint = AquaPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = if (snapshot.isCorrect) {
                                                "Great job! That's correct."
                                            } else {
                                                "Good try! Here's what to know:"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (snapshot.isCorrect) SproutDarkGreen else NavyHeading
                                        )
                                    }
                                    if (!snapshot.isCorrect) {
                                        val letter = optionLetters.getOrElse(question.correctIndex) { "" }
                                        Text(
                                            text = "Correct answer: $letter. ${question.options[question.correctIndex]}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = SproutDarkGreen
                                        )
                                    }
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateBody
                                    )
                                    Text(
                                        text = "Result saved locally • Come back tomorrow for a fresh question.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedLabel
                                    )
                                }
                            }
                        }
                    }
                }

                // Weekly Challenges Section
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
                                    color = SproutDarkGreen
                                )
                            }
                            Text(
                                text = "Optional weekly activities focused on steady, healthy routines.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBody
                            )
                            uiState.weeklyChallenges.forEach { item ->
                                WeeklyChallengeRowCard(item = item)
                            }
                        }
                    }
                }

                // Quick links to Full Quiz & Achievements
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenAchievements() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = AquaIcons.EmojiEvents,
                                contentDescription = null,
                                tint = MintSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "View Achievement Badges",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyHeading
                                )
                                val unlocked = uiState.achievements.count { it.isUnlocked }
                                Text(
                                    text = "$unlocked of ${uiState.achievements.size} unlocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBody
                                )
                            }
                            TextButton(onClick = onOpenAchievements) {
                                Text("Open", fontWeight = FontWeight.Bold, color = AquaPrimary)
                            }
                        }
                        HorizontalDivider(color = AquaCardBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFullQuiz() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = AquaIcons.Quiz,
                                contentDescription = null,
                                tint = AquaPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "10-Question Health Quiz",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyHeading
                                )
                                Text(
                                    text = "Practice anytime to earn Quiz Master",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBody
                                )
                            }
                            TextButton(onClick = onOpenFullQuiz) {
                                Text("Start", fontWeight = FontWeight.Bold, color = AquaPrimary)
                            }
                        }
                    }
                }

                // Recent Challenge History
                if (uiState.dailyChallengeHistory.isNotEmpty()) {
                    AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Recent Challenge History",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            uiState.dailyChallengeHistory.take(7).forEachIndexed { idx, rec ->
                                if (idx > 0) HorizontalDivider(color = AquaCardBorder.copy(alpha = 0.7f))
                                val qTitle = DailyChallengeContent.questionById(rec.questionId)?.title
                                    ?: "Hydration Challenge"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = qTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = NavyHeading
                                        )
                                        Text(
                                            text = LocalDateHelper.formatShortDate(rec.localDate),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedLabel
                                        )
                                    }
                                    Surface(
                                        color = if (rec.isCorrect) MintSuccessBg else AquaSoftSurface,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (rec.isCorrect) "Correct" else "Reviewed",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (rec.isCorrect) SproutDarkGreen else AquaPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
