package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.WaterEntryEntity
import com.example.domain.HydrationCalculator
import com.example.domain.LocalDateHelper
import com.example.ui.AquaUiState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaWhiteCard
import com.example.ui.components.CircularHydrationRing
import com.example.ui.components.DailyChallengeHomeCard
import com.example.ui.components.GrowingStreakCard
import com.example.ui.components.SunGreetingIllustration
import com.example.ui.components.WaterGlassIllustration
import com.example.ui.components.WaterPlantIllustration
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaLightBlue
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import com.example.ui.theme.WarmGoldAccent
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: AquaUiState,
    onOpenMenu: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenPlant: () -> Unit,
    onOpenTips: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddWater: (Int) -> Unit,
    onUpdateEntry: (WaterEntryEntity, Int) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onUndoLast: () -> Unit,
    onCycleTip: () -> Unit,
    onUpdateGoal: (Int, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val strings = uiState.strings
    val scrollState = rememberScrollState()

    var showCustomDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<WaterEntryEntity?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning!"
            hour < 17 -> "Good Afternoon!"
            else -> "Good Evening!"
        }
    }

    val currentGlassesText = HydrationCalculator.formatGlassesCount(
        uiState.todayIntakeMl,
        settings.servingSizeMl
    )
    val goalGlassesText = HydrationCalculator.formatGlassesCount(
        settings.dailyGoalMl,
        settings.servingSizeMl
    )
    val intakeFormatted = HydrationCalculator.formatVolume(uiState.todayIntakeMl, settings.measurementUnit)
    val goalFormatted = HydrationCalculator.formatVolume(settings.dailyGoalMl, settings.measurementUnit)
    val remainingFormatted = HydrationCalculator.formatVolume(uiState.remainingMl, settings.measurementUnit)

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Open navigation menu",
                        tint = AquaPrimary
                    )
                }

                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = AquaPrimary
                )

                IconButton(
                    onClick = onOpenProgress,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_progress_shortcut")
                ) {
                    Icon(
                        imageVector = AquaIcons.BarChart,
                        contentDescription = "My Progress",
                        tint = AquaPrimary
                    )
                }
            }

            // Greeting Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SunGreetingIllustration(size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading
                    )
                    Text(
                        text = strings.stayHydratedToday,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBody
                    )
                }
            }

            // 2. Growing Streak Card (front-and-center with green sprout icon)
            GrowingStreakCard(
                currentStreakDays = uiState.stats.currentStreakDays,
                bestStreakDays = uiState.stats.bestStreakDays,
                completedGoalDays = uiState.stats.completedGoalDays,
                weeklyPoints = uiState.stats.weeklyPoints,
                todayIntakeMl = uiState.todayIntakeMl,
                onClick = onOpenProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_growing_streak_card")
            )

            // 3. Daily Challenge Card (front-and-center)
            DailyChallengeHomeCard(
                snapshot = uiState.dailyChallenge,
                completedWeeklyCount = uiState.weeklyChallenges.count { it.isCompleted },
                totalWeeklyCount = uiState.weeklyChallenges.size,
                onStartChallenge = onOpenDailyChallenge,
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Main Water Intake Progress Card
            AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularHydrationRing(
                        progressFraction = uiState.progressFraction,
                        strokeWidth = 14.dp,
                        modifier = Modifier.size(196.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            WaterGlassIllustration(
                                fillFraction = uiState.progressFraction,
                                animateWave = true,
                                showBubbles = false,
                                modifier = Modifier.size(width = 56.dp, height = 64.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$currentGlassesText / $goalGlassesText",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Text(
                                text = "Glasses",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = SlateBody
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Real ml / % / remaining status
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = if (uiState.progressPercent >= 100) MintSuccessBg else AquaSoftSurface,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${uiState.progressPercent}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.progressPercent >= 100) MintSuccess else AquaPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "$intakeFormatted / $goalFormatted",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val remainingLabel = if (uiState.remainingMl > 0) {
                        "$remainingFormatted remaining today"
                    } else {
                        val extra = uiState.todayIntakeMl - settings.dailyGoalMl
                        if (extra > 0) {
                            "Daily goal complete! +${HydrationCalculator.formatVolume(extra, settings.measurementUnit)} extra"
                        } else {
                            "Daily goal complete!"
                        }
                    }
                    Text(
                        text = remainingLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (uiState.remainingMl == 0) MintSuccess else SlateBody,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Configurable Daily Goal pill
                    Surface(
                        color = AquaSoftSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showGoalDialog = true }
                            .testTag("edit_goal_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.yourDailyGoal,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateBody
                                )
                                Text(
                                    text = "$goalGlassesText Glasses (≈ ${HydrationCalculator.formatLitersApprox(settings.dailyGoalMl)})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyHeading
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Customize goal",
                                tint = AquaPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick Water Add Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100, 200, 250, 500).forEach { amount ->
                            QuickAddChip(
                                label = "+${amount} ml",
                                onClick = { onAddWater(amount) },
                                modifier = Modifier.testTag("quick_add_$amount")
                            )
                        }
                        QuickAddChip(
                            label = "Custom",
                            isPrimary = true,
                            onClick = { showCustomDialog = true },
                            modifier = Modifier.testTag("quick_add_custom")
                        )
                    }

                    if (uiState.todayEntries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = onUndoLast,
                            modifier = Modifier.testTag("undo_last_button")
                        ) {
                            Icon(
                                imageVector = AquaIcons.Undo,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AquaPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Undo last (${HydrationCalculator.formatVolume(uiState.todayEntries.first().amountMl, settings.measurementUnit)})",
                                style = MaterialTheme.typography.labelLarge,
                                color = AquaPrimary
                            )
                        }
                    }
                }
            }

            // 5. Compact My Water Plant Preview Card
            AquaWhiteCard(
                onClick = onOpenPlant,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_water_plant_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaterPlantIllustration(
                        varietyId = uiState.plantSettings.selectedPlant,
                        stage = uiState.plantProgress.stage,
                        potColorId = uiState.plantSettings.potColor,
                        backdropStyleId = uiState.plantSettings.backgroundStyle,
                        showDroplets = false,
                        showCelebration = false,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Water Plant • ${uiState.plantSettings.plantName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.plantProgress.stage.title} • ${uiState.plantProgress.cappedPercent}% today",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.plantProgress.isBlooming) MintSuccess else SlateBody
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpenPlant,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("home_view_plant_button")
                    ) {
                        Text(
                            text = "View My Plant",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // 6. Health Tips Rotating Card & Shortcuts
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCycleTip() }
                    .testTag("home_tip_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AquaLightBlue.copy(alpha = 0.72f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AquaIcons.Lightbulb,
                            contentDescription = null,
                            tint = WarmGoldAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Health Tip • Tap for next",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.currentTip.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                    }
                }
            }

            // Achievements Quick Banner
            val unlockedBadgeCount = uiState.achievements.count { it.isUnlocked }
            AquaWhiteCard(
                onClick = onOpenAchievements,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_achievements")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MintSuccessBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AquaIcons.EmojiEvents,
                            contentDescription = null,
                            tint = MintSuccess,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "$unlockedBadgeCount of ${uiState.achievements.size} wellness badges unlocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody
                        )
                    }
                }
            }

            // 2x2 Shortcut Grid matching reference
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShortcutTile(
                    title = strings.myProgress,
                    icon = AquaIcons.BarChart,
                    onClick = onOpenProgress,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_progress")
                )
                ShortcutTile(
                    title = strings.healthTips,
                    icon = AquaIcons.MenuBook,
                    onClick = onOpenTips,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_tips")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShortcutTile(
                    title = strings.faq,
                    icon = AquaIcons.HelpOutline,
                    onClick = onOpenFaq,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_faq")
                )
                ShortcutTile(
                    title = strings.settings,
                    icon = Icons.Filled.Settings,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_settings")
                )
            }

            // Quiz Shortcut Banner
            AquaWhiteCard(
                onClick = onOpenQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_quiz")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AquaSoftSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AquaIcons.Quiz,
                            contentDescription = null,
                            tint = AquaPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.healthQuiz,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "Test your hydration knowledge in 10 quick questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody
                        )
                    }
                }
            }

            // Today's Water Entries (edit / delete)
            AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Entries",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "${uiState.todayEntries.size} logged",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedLabel
                        )
                    }

                    if (uiState.todayEntries.isEmpty()) {
                        Text(
                            text = "No drinks logged yet today. Tap a quick add button above to record your first glass!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBody
                        )
                    } else {
                        uiState.todayEntries.forEachIndexed { index, entry ->
                            if (index > 0) {
                                HorizontalDivider(color = AquaCardBorder.copy(alpha = 0.7f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = AquaIcons.WaterDrop,
                                    contentDescription = null,
                                    tint = AquaPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = HydrationCalculator.formatVolume(entry.amountMl, settings.measurementUnit),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NavyHeading
                                    )
                                    Text(
                                        text = LocalDateHelper.formatTime(entry.timestamp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedLabel
                                    )
                                }
                                IconButton(
                                    onClick = { editingEntry = entry },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("edit_entry_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit entry",
                                        tint = AquaPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteEntry(entry.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_entry_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = AquaIcons.DeleteOutline,
                                        contentDescription = "Delete entry",
                                        tint = MutedLabel,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showCustomDialog) {
        WaterAmountDialog(
            title = "Add Custom Amount",
            initialMl = settings.servingSizeMl,
            confirmLabel = "Add Water",
            onDismiss = { showCustomDialog = false },
            onConfirm = { amount ->
                onAddWater(amount)
                showCustomDialog = false
            }
        )
    }

    editingEntry?.let { entry ->
        WaterAmountDialog(
            title = "Edit Entry",
            initialMl = entry.amountMl,
            confirmLabel = "Save",
            onDismiss = { editingEntry = null },
            onConfirm = { newAmount ->
                onUpdateEntry(entry, newAmount)
                editingEntry = null
            }
        )
    }

    if (showGoalDialog) {
        GoalAndServingDialog(
            currentGoalMl = settings.dailyGoalMl,
            currentServingMl = settings.servingSizeMl,
            currentUnit = settings.measurementUnit,
            onDismiss = { showGoalDialog = false },
            onSave = { goal, serving, unit ->
                onUpdateGoal(goal, serving, unit)
                showGoalDialog = false
            }
        )
    }
}

@Composable
private fun QuickAddChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(16.dp),
        color = if (isPrimary) AquaPrimary else AquaSoftSurface,
        border = if (isPrimary) null else BorderStroke(1.dp, AquaCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPrimary) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isPrimary) Color.White else AquaPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AquaWhiteCard(
        onClick = onClick,
        modifier = modifier.height(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AquaPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NavyHeading,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WaterAmountDialog(
    title: String,
    initialMl: Int,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var inputText by remember { mutableStateOf(initialMl.toString()) }
    val parsed = inputText.trim().toIntOrNull()
    val isValid = parsed != null && parsed in 1..5000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = NavyHeading) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter amount in milliliters (1 – 5,000 ml).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateBody
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 4) {
                            inputText = value
                        }
                    },
                    singleLine = true,
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = inputText.isNotEmpty() && !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("water_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null && isValid) onConfirm(parsed) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun GoalAndServingDialog(
    currentGoalMl: Int,
    currentServingMl: Int,
    currentUnit: String,
    onDismiss: () -> Unit,
    onSave: (goalMl: Int, servingMl: Int, unit: String) -> Unit
) {
    var goalText by remember { mutableStateOf(currentGoalMl.toString()) }
    var servingText by remember { mutableStateOf(currentServingMl.toString()) }
    var selectedUnit by remember { mutableStateOf(currentUnit) }

    val parsedGoal = goalText.trim().toIntOrNull()
    val parsedServing = servingText.trim().toIntOrNull()
    val valid = parsedGoal != null && parsedGoal in 500..8000 &&
        parsedServing != null && parsedServing in 50..1500

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Hydration Goal", fontWeight = FontWeight.Bold, color = NavyHeading) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { v -> if (v.all { it.isDigit() } && v.length <= 4) goalText = v },
                    label = { Text("Daily Goal (ml)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = servingText,
                    onValueChange = { v -> if (v.all { it.isDigit() } && v.length <= 4) servingText = v },
                    label = { Text("Glass Serving Size (ml)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ml" to "Milliliters (ml)", "oz" to "Fluid oz").forEach { (code, label) ->
                        val active = selectedUnit == code
                        OutlinedButton(
                            onClick = { selectedUnit = code },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) AquaSoftSurface else Color.White,
                                contentColor = if (active) AquaPrimary else SlateBody
                            ),
                            border = BorderStroke(1.dp, if (active) AquaPrimary else AquaCardBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (valid && parsedGoal != null && parsedServing != null) onSave(parsedGoal, parsedServing, selectedUnit) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
