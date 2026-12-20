package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.PlantCatalog
import com.example.domain.PlantGrowthStage
import com.example.ui.AquaUiState
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaScreenBackground
import com.example.ui.components.AquaTopBar
import com.example.ui.components.AquaWhiteCard
import com.example.ui.components.WaterPlantIllustration
import com.example.ui.theme.AquaLightBlue
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody

@Composable
fun PlantCollectionScreen(
    uiState: AquaUiState,
    onBackClick: () -> Unit,
    onSelectVariety: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedIds = uiState.unlockedPlantIds
    val selectedId = uiState.plantSettings.selectedPlant

    AquaScreenBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            AquaTopBar(title = "Plant Collection", onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AquaLightBlue.copy(alpha = 0.72f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${unlockedIds.size} of ${PlantCatalog.varieties.size} Varieties Unlocked",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyHeading
                        )
                        Text(
                            text = "Unlock decorative plants through steady daily hydration habits and educational quizzes — never by overdrinking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateBody
                        )
                    }
                }

                PlantCatalog.varieties.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { variety ->
                            val isUnlocked = unlockedIds.contains(variety.id)
                            val isSelected = selectedId == variety.id

                            AquaWhiteCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("collection_card_${variety.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(132.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(AquaSoftSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        WaterPlantIllustration(
                                            varietyId = variety.id,
                                            stage = PlantGrowthStage.BLOOMING_PLANT,
                                            potColorId = uiState.plantSettings.potColor,
                                            backdropStyleId = uiState.plantSettings.backgroundStyle,
                                            showDroplets = false,
                                            showCelebration = false,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .alpha(if (isUnlocked) 1f else 0.38f)
                                        )
                                        if (!isUnlocked) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.92f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = AquaIcons.Lock,
                                                    contentDescription = "Locked",
                                                    tint = MutedLabel,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = variety.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NavyHeading,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = variety.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateBody,
                                        textAlign = TextAlign.Center,
                                        minLines = 2,
                                        maxLines = 2
                                    )

                                    Surface(
                                        color = if (isUnlocked) MintSuccessBg else AquaSoftSurface,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isUnlocked) "Unlocked" else variety.unlockRequirementText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUnlocked) MintSuccess else SlateBody,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                            minLines = 2,
                                            maxLines = 2
                                        )
                                    }

                                    if (isSelected) {
                                        Button(
                                            onClick = {},
                                            enabled = false,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                disabledContainerColor = MintSuccessBg,
                                                disabledContentColor = MintSuccess
                                            ),
                                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Selected", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        }
                                    } else if (isUnlocked) {
                                        OutlinedButton(
                                            onClick = { onSelectVariety(variety.id) },
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, AquaPrimary),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AquaPrimary),
                                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("select_variety_${variety.id}")
                                        ) {
                                            Text("Select", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {},
                                            enabled = false,
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Locked", style = MaterialTheme.typography.labelMedium)
                                        }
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
}
