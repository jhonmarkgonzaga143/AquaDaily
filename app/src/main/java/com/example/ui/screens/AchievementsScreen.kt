package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.ui.AquaUiState
import com.example.ui.components.AchievementBadgeTile
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.GrowingSproutIllustration
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.SproutCardBg
import com.example.ui.theme.SproutCardBorder
import com.example.ui.theme.SproutDarkGreen

@Composable
fun AchievementsScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badges = uiState.achievements
    val unlockedCount = badges.count { it.isUnlocked }
    val fraction = if (badges.isEmpty()) 0f else unlockedCount.toFloat() / badges.size.toFloat()

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AquaTopBar(
                title = "Achievements",
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header card featuring green sprout illustration
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SproutCardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GrowingSproutIllustration(
                                    size = 54.dp,
                                    active = unlockedCount > 0 || uiState.stats.currentStreakDays > 0
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Wellness Milestones",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NavyHeading
                                    )
                                    Text(
                                        text = "$unlockedCount of ${badges.size} badges unlocked",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = SproutDarkGreen
                                    )
                                    Text(
                                        text = "Earned naturally through steady hydration and learning.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateBody
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = MintSuccess,
                                trackColor = Color(0xFFDCECE2),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                // All 6 Achievement Badges
                badges.forEach { badge ->
                    AchievementBadgeTile(
                        item = badge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievement_${badge.definition.id}")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
