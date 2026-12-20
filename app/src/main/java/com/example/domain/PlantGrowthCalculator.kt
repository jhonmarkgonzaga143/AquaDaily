package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.data.local.entity.PlantUnlockEntity
import kotlin.math.roundToInt

enum class PlantGrowthStage(
    val stageNumber: Int,
    val title: String,
    val bannerSubtitle: String,
    val encouragingMessage: String
) {
    LITTLE_SPROUT(
        stageNumber = 1,
        title = "Little Sprout",
        bannerSubtitle = "Ready to grow with your first sips!",
        encouragingMessage = "Every healthy habit begins with a small step. Enjoy a glass of water!"
    ),
    GROWING_PLANT(
        stageNumber = 2,
        title = "Growing Plant",
        bannerSubtitle = "Your little plant is growing!",
        encouragingMessage = "You're off to a steady start. Keep sipping throughout the day!"
    ),
    HEALTHY_PLANT(
        stageNumber = 3,
        title = "Healthy Plant",
        bannerSubtitle = "Your little plant is thriving!",
        encouragingMessage = "You're making progress. Keep building healthy habits!"
    ),
    BLOOMING_PLANT(
        stageNumber = 4,
        title = "Blooming Plant",
        bannerSubtitle = "Your plant is in full bloom!",
        encouragingMessage = "Daily goal complete! Your consistent care brought your plant into bloom."
    );

    companion object {
        fun fromStageNumber(stageNumber: Int): PlantGrowthStage {
            return entries.firstOrNull { it.stageNumber == stageNumber } ?: LITTLE_SPROUT
        }
    }
}

data class PlantVariety(
    val id: String,
    val name: String,
    val tagline: String,
    val unlockRequirementText: String
)

data class PotColorOption(
    val id: String,
    val label: String,
    val bodyColor: Color,
    val rimColor: Color,
    val shadeColor: Color
)

data class PlantBackdropStyle(
    val id: String,
    val label: String,
    val topColor: Color,
    val bottomColor: Color,
    val accentColor: Color
)

object PlantCatalog {
    val varieties: List<PlantVariety> = listOf(
        PlantVariety(
            id = "little_sprout",
            name = "Little Sprout",
            tagline = "Fresh everyday hydration companion",
            unlockRequirementText = "Unlocked from the start"
        ),
        PlantVariety(
            id = "sunny_daisy",
            name = "Sunny Daisy",
            tagline = "Bright white petals with a warm golden center",
            unlockRequirementText = "Complete 1 daily hydration goal"
        ),
        PlantVariety(
            id = "bluebell",
            name = "Bluebell Plant",
            tagline = "Delicate sky-blue bell blossoms",
            unlockRequirementText = "Complete 1 Hydration Quiz"
        ),
        PlantVariety(
            id = "peace_lily",
            name = "Peace Lily",
            tagline = "Calm, graceful white botanical blooms",
            unlockRequirementText = "Maintain a 3-day hydration streak"
        ),
        PlantVariety(
            id = "mini_monstera",
            name = "Mini Monstera",
            tagline = "Lush sculpted tropical foliage",
            unlockRequirementText = "Complete 5 daily hydration goals"
        ),
        PlantVariety(
            id = "lavender",
            name = "Lavender Plant",
            tagline = "Soothing violet botanical spikes",
            unlockRequirementText = "Complete 7 daily goals or 2 Hydration Quizzes"
        )
    )

    val potColors: List<PotColorOption> = listOf(
        PotColorOption(
            id = "classic_blue",
            label = "Ocean Blue",
            bodyColor = Color(0xFF4BA3F7),
            rimColor = Color(0xFF6AB8FF),
            shadeColor = Color(0xFF2B80D6)
        ),
        PotColorOption(
            id = "sage_mint",
            label = "Sage Mint",
            bodyColor = Color(0xFF67C4A7),
            rimColor = Color(0xFF83D6BC),
            shadeColor = Color(0xFF4AA589)
        ),
        PotColorOption(
            id = "terracotta",
            label = "Warm Clay",
            bodyColor = Color(0xFFE08B67),
            rimColor = Color(0xFFEEA382),
            shadeColor = Color(0xFFC46E4B)
        ),
        PotColorOption(
            id = "cream_ceramic",
            label = "Porcelain",
            bodyColor = Color(0xFFF2ECE1),
            rimColor = Color(0xFFFAF6EE),
            shadeColor = Color(0xFFDCD3C4)
        ),
        PotColorOption(
            id = "soft_lavender",
            label = "Iris Mist",
            bodyColor = Color(0xFF9F94E8),
            rimColor = Color(0xFFB5ACF2),
            shadeColor = Color(0xFF8175CF)
        )
    )

    val backdropStyles: List<PlantBackdropStyle> = listOf(
        PlantBackdropStyle(
            id = "sky_breeze",
            label = "Sky Breeze",
            topColor = Color(0xFFF3F9FF),
            bottomColor = Color(0xFFD8ECFE),
            accentColor = Color(0xFF39A7FF)
        ),
        PlantBackdropStyle(
            id = "morning_dew",
            label = "Morning Dew",
            topColor = Color(0xFFF3FCF8),
            bottomColor = Color(0xFFD8F3E8),
            accentColor = Color(0xFF34C18B)
        ),
        PlantBackdropStyle(
            id = "sunlit_meadow",
            label = "Sunlit Glow",
            topColor = Color(0xFFFFFCF2),
            bottomColor = Color(0xFFFFF0C8),
            accentColor = Color(0xFFF59E0B)
        ),
        PlantBackdropStyle(
            id = "tranquil_mist",
            label = "Tranquil Mist",
            topColor = Color(0xFFF7F5FF),
            bottomColor = Color(0xFFE7E2FC),
            accentColor = Color(0xFF8B7CE8)
        )
    )

    fun varietyById(id: String): PlantVariety =
        varieties.firstOrNull { it.id == id } ?: varieties.first()

    fun potColorById(id: String): PotColorOption =
        potColors.firstOrNull { it.id == id } ?: potColors.first()

    fun backdropById(id: String): PlantBackdropStyle =
        backdropStyles.firstOrNull { it.id == id } ?: backdropStyles.first()
}

data class PlantProgressSnapshot(
    val hasConfiguredGoal: Boolean,
    val rawPercent: Int,
    val cappedPercent: Int,
    val stage: PlantGrowthStage,
    val isBlooming: Boolean
)

object PlantGrowthCalculator {
    fun evaluateGrowth(dailyIntakeMl: Int, dailyGoalMl: Int): PlantProgressSnapshot {
        if (dailyGoalMl <= 0) {
            return PlantProgressSnapshot(
                hasConfiguredGoal = false,
                rawPercent = 0,
                cappedPercent = 0,
                stage = PlantGrowthStage.LITTLE_SPROUT,
                isBlooming = false
            )
        }
        val safeIntake = dailyIntakeMl.coerceAtLeast(0)
        val rawPercent = ((safeIntake.toDouble() / dailyGoalMl.toDouble()) * 100.0).roundToInt()
        val cappedPercent = rawPercent.coerceIn(0, 100)

        val stage = when {
            safeIntake >= dailyGoalMl || cappedPercent >= 100 -> PlantGrowthStage.BLOOMING_PLANT
            cappedPercent >= 50 -> PlantGrowthStage.HEALTHY_PLANT
            cappedPercent >= 25 -> PlantGrowthStage.GROWING_PLANT
            else -> PlantGrowthStage.LITTLE_SPROUT
        }

        return PlantProgressSnapshot(
            hasConfiguredGoal = true,
            rawPercent = rawPercent,
            cappedPercent = cappedPercent,
            stage = stage,
            isBlooming = stage == PlantGrowthStage.BLOOMING_PLANT
        )
    }

    fun computeEligibleUnlockIds(
        completedGoalDays: Int,
        bestStreakDays: Int,
        completedQuizCount: Int
    ): Set<String> {
        val eligible = linkedSetOf("little_sprout")
        if (completedGoalDays >= 1) {
            eligible.add("sunny_daisy")
        }
        if (completedQuizCount >= 1) {
            eligible.add("bluebell")
        }
        if (bestStreakDays >= 3) {
            eligible.add("peace_lily")
        }
        if (completedGoalDays >= 5) {
            eligible.add("mini_monstera")
        }
        if (completedGoalDays >= 7 || completedQuizCount >= 2) {
            eligible.add("lavender")
        }
        return eligible
    }

    fun mergeUnlockedIds(
        persistedUnlocks: List<PlantUnlockEntity>,
        eligibleIds: Set<String>
    ): Set<String> {
        val merged = linkedSetOf("little_sprout")
        persistedUnlocks.forEach { merged.add(it.plantId) }
        merged.addAll(eligibleIds)
        return merged
    }
}
