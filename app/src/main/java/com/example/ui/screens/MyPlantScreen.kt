package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.HydrationCalculator
import com.example.domain.LocalDateHelper
import com.example.domain.PlantCatalog
import com.example.domain.PlantGrowthStage
import com.example.ui.AquaUiState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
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

@Composable
fun MyPlantScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    onOpenCollection: () -> Unit,
    onUpdatePlantCustomization: (String, String, String) -> Unit,
    onUpdateGoal: (Int, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val plantSettings = uiState.plantSettings
    val plantProgress = uiState.plantProgress
    val settings = uiState.settings
    val variety = remember(plantSettings.selectedPlant) {
        PlantCatalog.varietyById(plantSettings.selectedPlant)
    }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            AquaTopBar(
                title = "My Plant",
                onBackClick = onBackClick,
                trailingAction = {
                    IconButton(
                        onClick = { showCustomizeDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("plant_customize_icon")
                    ) {
                        Icon(
                            imageVector = AquaIcons.Palette,
                            contentDescription = "Customize plant",
                            tint = AquaPrimary
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Tagline
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MY WATER PLANT",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = AquaPrimary
                    )
                    Text(
                        text = plantProgress.stage.bannerSubtitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NavyHeading,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Grow a little every day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateBody
                    )
                }

                // Main Illustrated Plant Card
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WaterPlantIllustration(
                            varietyId = plantSettings.selectedPlant,
                            stage = plantProgress.stage,
                            potColorId = plantSettings.potColor,
                            backdropStyleId = plantSettings.backgroundStyle,
                            showDroplets = uiState.todayIntakeMl > 0,
                            showCelebration = plantProgress.isBlooming,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(248.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .testTag("my_plant_illustration")
                        )

                        // Plant Name + Variety + Stage Badge
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = plantSettings.plantName,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyHeading
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = AquaSoftSurface,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = variety.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = AquaPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = if (plantProgress.isBlooming) MintSuccessBg else AquaLightBlue.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = plantProgress.stage.title,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (plantProgress.isBlooming) MintSuccess else NavyHeading,
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .testTag("plant_stage_label")
                                    )
                                }
                            }
                        }

                        if (!plantProgress.hasConfiguredGoal) {
                            Surface(
                                color = AquaSoftSurface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Set a personal daily goal to guide your plant's growth.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NavyHeading,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { showGoalDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary)
                                    ) {
                                        Text("Set Daily Goal")
                                    }
                                }
                            }
                        } else {
                            // Daily Progress & Intake vs Goal
                            Text(
                                text = "Today's Progress: ${plantProgress.cappedPercent}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (plantProgress.isBlooming) MintSuccess else AquaPrimary,
                                modifier = Modifier.testTag("plant_progress_percent")
                            )

                            Text(
                                text = "${HydrationCalculator.formatVolume(uiState.todayIntakeMl, settings.measurementUnit)} / ${HydrationCalculator.formatVolume(settings.dailyGoalMl, settings.measurementUnit)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = NavyHeading
                            )

                            // Smooth Stage Progress Indicator
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { plantProgress.cappedPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = if (plantProgress.isBlooming) MintSuccess else AquaPrimary,
                                    trackColor = Color(0xFFE1EEFC)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf(
                                        "Sprout\n0%",
                                        "Growing\n25%",
                                        "Healthy\n50%",
                                        "Bloom\n100%"
                                    ).forEachIndexed { idx, label ->
                                        val stageActive = plantProgress.stage.stageNumber >= (idx + 1)
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (stageActive) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (stageActive) AquaPrimary else MutedLabel,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Encouraging Wellness Message
                        Surface(
                            color = AquaSoftSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "\"${plantProgress.stage.encouragingMessage}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateBody,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                // Collection & Customize Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onOpenCollection,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("plant_collection_button")
                    ) {
                        Icon(
                            imageVector = AquaIcons.LocalFlorist,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Collection (${uiState.unlockedPlantIds.size}/${PlantCatalog.varieties.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { showCustomizeDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, AquaPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AquaPrimary),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("plant_customize_button")
                    ) {
                        Icon(
                            imageVector = AquaIcons.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }

                // Plant History Section
                AquaWhiteCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Plant History",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "Each new day begins a fresh growth cycle while preserving past records and unlocked varieties.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody
                        )

                        if (uiState.plantHistory.isEmpty()) {
                            Text(
                                text = "Log water on the Home Dashboard to watch today's plant history appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateBody
                            )
                        } else {
                            uiState.plantHistory.take(14).forEachIndexed { idx, record ->
                                if (idx > 0) HorizontalDivider(color = AquaCardBorder.copy(alpha = 0.7f))
                                val stage = PlantGrowthStage.fromStageNumber(record.growthStage)
                                val pct = HydrationCalculator.calculateProgressPercent(record.dailyIntakeMl, record.dailyGoalMl)
                                    .coerceAtMost(100)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (record.goalCompleted) MintSuccessBg else AquaSoftSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (record.goalCompleted) Icons.Filled.CheckCircle else AquaIcons.LocalFlorist,
                                            contentDescription = null,
                                            tint = if (record.goalCompleted) MintSuccess else AquaPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (record.localDate == uiState.todayDate) {
                                                "Today • ${stage.title}"
                                            } else {
                                                "${LocalDateHelper.formatShortDate(record.localDate)} • ${stage.title}"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = NavyHeading
                                        )
                                        Text(
                                            text = "${HydrationCalculator.formatVolume(record.dailyIntakeMl, settings.measurementUnit)} / ${HydrationCalculator.formatVolume(record.dailyGoalMl, settings.measurementUnit)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateBody
                                        )
                                    }
                                    Surface(
                                        color = if (record.goalCompleted) MintSuccessBg else AquaSoftSurface,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (record.goalCompleted) MintSuccess else AquaPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showCustomizeDialog) {
        PlantCustomizeDialog(
            currentName = plantSettings.plantName,
            currentPotColorId = plantSettings.potColor,
            currentBackdropId = plantSettings.backgroundStyle,
            selectedPlantId = plantSettings.selectedPlant,
            onOpenCollection = {
                showCustomizeDialog = false
                onOpenCollection()
            },
            onDismiss = { showCustomizeDialog = false },
            onSave = { name, potId, backdropId ->
                onUpdatePlantCustomization(name, potId, backdropId)
                showCustomizeDialog = false
            }
        )
    }

    if (showGoalDialog) {
        GoalAndServingDialog(
            currentGoalMl = settings.dailyGoalMl.coerceAtLeast(2000),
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
private fun PlantCustomizeDialog(
    currentName: String,
    currentPotColorId: String,
    currentBackdropId: String,
    selectedPlantId: String,
    onOpenCollection: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var chosenPot by remember { mutableStateOf(currentPotColorId) }
    var chosenBackdrop by remember { mutableStateOf(currentBackdropId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize My Plant", fontWeight = FontWeight.Bold, color = NavyHeading) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Mini Preview
                WaterPlantIllustration(
                    varietyId = selectedPlantId,
                    stage = PlantGrowthStage.BLOOMING_PLANT,
                    potColorId = chosenPot,
                    backdropStyleId = chosenBackdrop,
                    showDroplets = false,
                    showCelebration = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text("Plant Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plant_name_input")
                )

                Text("Pot Color", style = MaterialTheme.typography.labelLarge, color = NavyHeading)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PlantCatalog.potColors.forEach { pot ->
                        val selected = chosenPot == pot.id
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(pot.bodyColor)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) NavyHeading else AquaCardBorder,
                                    shape = CircleShape
                                )
                                .clickable { chosenPot = pot.id }
                                .testTag("pot_color_${pot.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = pot.label,
                                    tint = if (pot.id == "cream_ceramic") NavyHeading else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text("Background Style", style = MaterialTheme.typography.labelLarge, color = NavyHeading)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlantCatalog.backdropStyles.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { bg ->
                                val active = chosenBackdrop == bg.id
                                Surface(
                                    onClick = { chosenBackdrop = bg.id },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backdrop_${bg.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) AquaSoftSurface else bg.bottomColor.copy(alpha = 0.6f),
                                    border = BorderStroke(
                                        width = if (active) 2.dp else 1.dp,
                                        color = if (active) AquaPrimary else AquaCardBorder
                                    )
                                ) {
                                    Text(
                                        text = bg.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = NavyHeading,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onOpenCollection,
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Text("Change Plant Variety ->", color = AquaPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nameInput, chosenPot, chosenBackdrop) },
                colors = ButtonDefaults.buttonColors(containerColor = AquaPrimary),
                modifier = Modifier.testTag("save_plant_customization")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
