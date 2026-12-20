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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.content.AquaStrings
import com.example.data.local.entity.QuizResultEntity
import com.example.domain.LocalDateHelper
import com.example.ui.QuizSessionState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
import com.example.ui.components.QuizCompleteBadge
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaLightBlue
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.WarmGoldBg

@Composable
fun HealthQuizScreen(
    title: String,
    session: QuizSessionState,
    onBackClick: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = session.questions.getOrNull(session.currentIndex)
    val selectedOption = session.selectedOptionByQuestionIndex[session.currentIndex]
    val total = session.questions.size.coerceAtLeast(1)
    val progress = (session.currentIndex + 1).toFloat() / total.toFloat()

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            AquaTopBar(title = title, onBackClick = onBackClick)

            if (question != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AquaPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AquaIcons.QuestionMark,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = "Test Your Knowledge!",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Answer the questions and learn more about hydration.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBody,
                        textAlign = TextAlign.Center
                    )

                    // Question Counter & Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${session.currentIndex + 1} / $total",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = AquaPrimary,
                            trackColor = Color(0xFFD7E8FA)
                        )
                    }

                    // Question Card
                    AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp)
                        )
                    }

                    // Four Answer Options (do not reveal answer before submission)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        question.options.forEachIndexed { idx, optionText ->
                            val isSelected = selectedOption == idx
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSelectOption(idx) }
                                    .minimumInteractiveComponentSize()
                                    .testTag("quiz_option_$idx"),
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) AquaPrimary else AquaLightBlue.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AquaPrimary else AquaCardBorder
                                )
                            ) {
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) Color.White else NavyHeading,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val isLast = session.currentIndex == session.questions.lastIndex
                    Button(
                        onClick = onNextQuestion,
                        enabled = selectedOption != null,
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AquaPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = AquaPrimary.copy(alpha = 0.35f),
                            disabledContentColor = Color.White.copy(alpha = 0.8f)
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            text = if (isLast) "Finish Quiz" else "Next Question",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun QuizCompleteScreen(
    strings: AquaStrings,
    session: QuizSessionState,
    quizHistory: List<QuizResultEntity>,
    onBackToHome: () -> Unit,
    onRetakeQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showReview by remember { mutableStateOf(false) }

    val (headline, encouragement) = when {
        session.lastScorePercent >= 80 -> "Great Job!" to "You have a strong grasp of healthy hydration habits!"
        session.lastScorePercent >= 50 -> "Nice Effort!" to "You learned something new today — keep building your knowledge!"
        else -> "Good Start!" to "Review the Health Tips and try again to boost your score!"
    }

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            QuizCompleteBadge(size = 142.dp)

            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = NavyHeading,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Your Score",
                style = MaterialTheme.typography.titleMedium,
                color = SlateBody
            )

            Text(
                text = "${session.lastScorePercent}%",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = NavyHeading,
                modifier = Modifier.testTag("quiz_final_score")
            )

            Text(
                text = "${session.lastCorrectCount} of ${session.lastTotalCount} Correct Answers",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AquaPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = WarmGoldBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = encouragement,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBody,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = onBackToHome,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_back_home_button")
            ) {
                Text(
                    text = strings.backToHome,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            OutlinedButton(
                onClick = onRetakeQuiz,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.5.dp, AquaPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AquaPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_retake_button")
            ) {
                Text(
                    text = strings.retakeQuiz,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            TextButton(onClick = { showReview = !showReview }) {
                Text(
                    text = if (showReview) "Hide Answer Review" else "Review Answers",
                    color = AquaPrimary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (showReview) {
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        session.questions.forEachIndexed { idx, q ->
                            val chosen = session.selectedOptionByQuestionIndex[idx]
                            val isCorrect = chosen == q.correctIndex
                            if (idx > 0) HorizontalDivider(color = AquaCardBorder)
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) MintSuccess else ErrorRed,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "${idx + 1}. ${q.question}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NavyHeading
                                    )
                                    Text(
                                        text = "Answer: ${q.options[q.correctIndex]}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = AquaPrimary
                                    )
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateBody
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (quizHistory.isNotEmpty()) {
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Recent Quiz History",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        quizHistory.take(5).forEach { result ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${result.correctAnswers}/${result.totalQuestions} correct",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateBody
                                )
                                Surface(
                                    color = AquaSoftSurface,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${result.scorePercent}% • ${LocalDateHelper.formatTime(result.completedAt)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = AquaPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
