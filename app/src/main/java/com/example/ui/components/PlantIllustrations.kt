package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import com.example.domain.PlantBackdropStyle
import com.example.domain.PlantCatalog
import com.example.domain.PlantGrowthStage
import com.example.domain.PotColorOption
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun WaterPlantIllustration(
    varietyId: String,
    stage: PlantGrowthStage,
    potColorId: String,
    backdropStyleId: String? = null,
    showDroplets: Boolean = true,
    showCelebration: Boolean = stage == PlantGrowthStage.BLOOMING_PLANT,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val potColor: PotColorOption = remember(potColorId) { PlantCatalog.potColorById(potColorId) }
    val backdrop: PlantBackdropStyle? = remember(backdropStyleId) {
        backdropStyleId?.let { PlantCatalog.backdropById(it) }
    }

    val stageTarget = stage.stageNumber.toFloat()
    val animatedStage by animateFloatAsState(
        targetValue = stageTarget,
        animationSpec = if (reducedMotion) tween(0) else tween(550, easing = FastOutSlowInEasing),
        label = "plantStageScale"
    )
    val bloomReveal by animateFloatAsState(
        targetValue = if (stage == PlantGrowthStage.BLOOMING_PLANT) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(650, easing = FastOutSlowInEasing),
        label = "bloomReveal"
    )

    val swayAngle: Float
    val dropletCycle: Float
    if (reducedMotion) {
        swayAngle = 0f
        dropletCycle = 0.35f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "plantGentleMotion")
        val sway by infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sway"
        )
        val drop by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "droplet"
        )
        swayAngle = sway * 2.2f
        dropletCycle = drop
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Optional serene framed backdrop inside canvas
            if (backdrop != null) {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(backdrop.topColor, backdrop.bottomColor)),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                // Soft sun/glow halo behind foliage
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.78f),
                            backdrop.accentColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = w * 0.44f
                    ),
                    radius = w * 0.44f,
                    center = Offset(w * 0.5f, h * 0.42f)
                )
            }

            // Consistent Pot Proportions & Anchor
            val potCenterX = w * 0.50f
            val potTopY = h * 0.65f
            val potBottomY = h * 0.90f
            val potTopHalfW = w * 0.19f
            val potBottomHalfW = w * 0.135f
            val soilPivot = Offset(potCenterX, potTopY + h * 0.015f)

            // Subtle celebration aura ring at Blooming stage
            if (showCelebration && bloomReveal > 0.05f) {
                drawBloomCelebration(
                    center = Offset(potCenterX, h * 0.40f),
                    radius = w * 0.36f,
                    alpha = bloomReveal * 0.85f,
                    accent = backdrop?.accentColor ?: Color(0xFF39A7FF)
                )
            }

            // Plant foliage layer anchored at soil pivot with gentle sway
            val stageBreath = 0.96f + 0.04f * (animatedStage / 4f)
            rotate(degrees = swayAngle, pivot = soilPivot) {
                when (stage) {
                    PlantGrowthStage.LITTLE_SPROUT -> drawStage1Sprout(
                        cx = potCenterX,
                        soilY = soilPivot.y,
                        scaleUnit = w * stageBreath
                    )
                    PlantGrowthStage.GROWING_PLANT -> drawStage2Growing(
                        cx = potCenterX,
                        soilY = soilPivot.y,
                        scaleUnit = w * stageBreath,
                        varietyId = varietyId
                    )
                    PlantGrowthStage.HEALTHY_PLANT -> drawStage3Healthy(
                        cx = potCenterX,
                        soilY = soilPivot.y,
                        scaleUnit = w * stageBreath,
                        varietyId = varietyId
                    )
                    PlantGrowthStage.BLOOMING_PLANT -> drawStage4Blooming(
                        cx = potCenterX,
                        soilY = soilPivot.y,
                        scaleUnit = w * stageBreath,
                        varietyId = varietyId,
                        bloomProgress = bloomReveal.coerceAtLeast(0.8f)
                    )
                }
            }

            // Consistent Ceramic Pot (drawn after foliage stem base so stems emerge cleanly from soil)
            drawConsistentPot(
                cx = potCenterX,
                topY = potTopY,
                bottomY = potBottomY,
                topHalfW = potTopHalfW,
                bottomHalfW = potBottomHalfW,
                potColor = potColor
            )

            // Gentle lightweight water droplets
            if (showDroplets) {
                drawFloatingDroplets(
                    cx = potCenterX,
                    topY = h * 0.20f,
                    bottomY = potTopY - h * 0.03f,
                    spreadW = w * 0.28f,
                    cycle = dropletCycle
                )
            }
        }
    }
}

private fun DrawScope.drawConsistentPot(
    cx: Float,
    topY: Float,
    bottomY: Float,
    topHalfW: Float,
    bottomHalfW: Float,
    potColor: PotColorOption
) {
    val potHeight = bottomY - topY
    val rimH = potHeight * 0.19f

    // Ground shadow
    drawOval(
        color = Color(0xFF8DB5DC).copy(alpha = 0.28f),
        topLeft = Offset(cx - bottomHalfW * 1.25f, bottomY - potHeight * 0.05f),
        size = Size(bottomHalfW * 2.5f, potHeight * 0.14f)
    )

    // Soil oval visible at pot top
    drawOval(
        color = Color(0xFF5D4437),
        topLeft = Offset(cx - topHalfW * 0.94f, topY - rimH * 0.28f),
        size = Size(topHalfW * 1.88f, rimH * 0.72f)
    )

    // Pot body trapezoid with rounded bottom corners
    val bodyPath = Path().apply {
        moveTo(cx - topHalfW * 0.92f, topY + rimH * 0.55f)
        lineTo(cx + topHalfW * 0.92f, topY + rimH * 0.55f)
        lineTo(cx + bottomHalfW, bottomY - potHeight * 0.08f)
        quadraticTo(cx + bottomHalfW, bottomY, cx + bottomHalfW * 0.85f, bottomY)
        lineTo(cx - bottomHalfW * 0.85f, bottomY)
        quadraticTo(cx - bottomHalfW, bottomY, cx - bottomHalfW, bottomY - potHeight * 0.08f)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(
            colors = listOf(potColor.rimColor, potColor.bodyColor, potColor.shadeColor),
            startX = cx - topHalfW,
            endX = cx + topHalfW
        )
    )

    // Pot lip / rim
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(potColor.rimColor, potColor.bodyColor, potColor.shadeColor),
            startX = cx - topHalfW * 1.06f,
            endX = cx + topHalfW * 1.06f
        ),
        topLeft = Offset(cx - topHalfW * 1.06f, topY),
        size = Size(topHalfW * 2.12f, rimH),
        cornerRadius = CornerRadius(rimH * 0.45f, rimH * 0.45f)
    )

    // Soft ceramic highlight stripe
    drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(cx - topHalfW * 0.62f, topY + rimH * 1.25f),
        end = Offset(cx - bottomHalfW * 0.58f, bottomY - potHeight * 0.14f),
        strokeWidth = topHalfW * 0.10f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStage1Sprout(
    cx: Float,
    soilY: Float,
    scaleUnit: Float
) {
    val stemTopY = soilY - scaleUnit * 0.14f
    val stemPath = Path().apply {
        moveTo(cx, soilY)
        quadraticTo(cx - scaleUnit * 0.02f, soilY - scaleUnit * 0.07f, cx, stemTopY)
    }
    drawPath(
        path = stemPath,
        color = Color(0xFF43A047),
        style = Stroke(width = scaleUnit * 0.026f, cap = StrokeCap.Round)
    )

    // Two tiny baby leaves
    drawBotanicalLeaf(
        base = Offset(cx, stemTopY + scaleUnit * 0.01f),
        tip = Offset(cx - scaleUnit * 0.11f, stemTopY - scaleUnit * 0.055f),
        width = scaleUnit * 0.055f,
        color = Color(0xFF66BB6A),
        veinColor = Color(0xFFA5D6A7)
    )
    drawBotanicalLeaf(
        base = Offset(cx, stemTopY + scaleUnit * 0.01f),
        tip = Offset(cx + scaleUnit * 0.10f, stemTopY - scaleUnit * 0.07f),
        width = scaleUnit * 0.050f,
        color = Color(0xFF4CAF50),
        veinColor = Color(0xFFA5D6A7)
    )
}

private fun DrawScope.drawStage2Growing(
    cx: Float,
    soilY: Float,
    scaleUnit: Float,
    varietyId: String
) {
    val stemColor = Color(0xFF388E3C)
    val leafLight = if (varietyId == "lavender") Color(0xFF6BA87D) else Color(0xFF66BB6A)
    val leafRich = if (varietyId == "lavender") Color(0xFF4D8C63) else Color(0xFF43A047)

    // Taller graceful stem
    val topY = soilY - scaleUnit * 0.28f
    val mainStem = Path().apply {
        moveTo(cx, soilY)
        cubicTo(
            cx - scaleUnit * 0.03f, soilY - scaleUnit * 0.10f,
            cx + scaleUnit * 0.03f, soilY - scaleUnit * 0.20f,
            cx, topY
        )
    }
    drawPath(
        path = mainStem,
        color = stemColor,
        style = Stroke(width = scaleUnit * 0.028f, cap = StrokeCap.Round)
    )

    // Lower pair of fuller leaves
    drawBotanicalLeaf(
        base = Offset(cx - scaleUnit * 0.005f, soilY - scaleUnit * 0.11f),
        tip = Offset(cx - scaleUnit * 0.16f, soilY - scaleUnit * 0.19f),
        width = scaleUnit * 0.07f,
        color = leafRich,
        veinColor = Color(0xFFA5D6A7)
    )
    drawBotanicalLeaf(
        base = Offset(cx + scaleUnit * 0.005f, soilY - scaleUnit * 0.13f),
        tip = Offset(cx + scaleUnit * 0.17f, soilY - scaleUnit * 0.22f),
        width = scaleUnit * 0.072f,
        color = leafLight,
        veinColor = Color(0xFFC8E6C9)
    )

    // Upper pair of leaves
    drawBotanicalLeaf(
        base = Offset(cx, soilY - scaleUnit * 0.22f),
        tip = Offset(cx - scaleUnit * 0.13f, soilY - scaleUnit * 0.33f),
        width = scaleUnit * 0.06f,
        color = leafLight,
        veinColor = Color(0xFFC8E6C9)
    )
    drawBotanicalLeaf(
        base = Offset(cx, soilY - scaleUnit * 0.25f),
        tip = Offset(cx + scaleUnit * 0.12f, soilY - scaleUnit * 0.35f),
        width = scaleUnit * 0.058f,
        color = leafRich,
        veinColor = Color(0xFFA5D6A7)
    )
    // Crown shoot leaf
    drawBotanicalLeaf(
        base = Offset(cx, topY),
        tip = Offset(cx + scaleUnit * 0.01f, topY - scaleUnit * 0.10f),
        width = scaleUnit * 0.045f,
        color = Color(0xFF81C784),
        veinColor = Color.White.copy(alpha = 0.55f)
    )
}

private fun DrawScope.drawStage3Healthy(
    cx: Float,
    soilY: Float,
    scaleUnit: Float,
    varietyId: String
) {
    val stemColor = Color(0xFF2E7D32)
    val leafDark = when (varietyId) {
        "mini_monstera" -> Color(0xFF237A4B)
        "lavender" -> Color(0xFF4F8E6F)
        else -> Color(0xFF2E8B44)
    }
    val leafMid = when (varietyId) {
        "mini_monstera" -> Color(0xFF349D64)
        "lavender" -> Color(0xFF69A889)
        else -> Color(0xFF4CAF50)
    }
    val leafBright = Color(0xFF7AD07E)

    // Multiple arching branches
    val branches = listOf(
        Triple(Offset(cx, soilY), Offset(cx - scaleUnit * 0.13f, soilY - scaleUnit * 0.30f), Offset(cx - scaleUnit * 0.08f, soilY - scaleUnit * 0.16f)),
        Triple(Offset(cx, soilY), Offset(cx + scaleUnit * 0.14f, soilY - scaleUnit * 0.32f), Offset(cx + scaleUnit * 0.08f, soilY - scaleUnit * 0.17f)),
        Triple(Offset(cx, soilY), Offset(cx, soilY - scaleUnit * 0.40f), Offset(cx - scaleUnit * 0.02f, soilY - scaleUnit * 0.22f))
    )
    branches.forEach { (start, end, ctrl) ->
        val p = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
        }
        drawPath(
            path = p,
            color = stemColor,
            style = Stroke(width = scaleUnit * 0.025f, cap = StrokeCap.Round)
        )
    }

    if (varietyId == "mini_monstera") {
        // Sculpted broad Monstera leaves with decorative leaf notches
        drawMonsteraLeaf(Offset(cx - scaleUnit * 0.03f, soilY - scaleUnit * 0.18f), Offset(cx - scaleUnit * 0.24f, soilY - scaleUnit * 0.30f), scaleUnit * 0.12f, leafDark)
        drawMonsteraLeaf(Offset(cx + scaleUnit * 0.03f, soilY - scaleUnit * 0.20f), Offset(cx + scaleUnit * 0.24f, soilY - scaleUnit * 0.33f), scaleUnit * 0.12f, leafMid)
        drawMonsteraLeaf(Offset(cx, soilY - scaleUnit * 0.30f), Offset(cx, soilY - scaleUnit * 0.48f), scaleUnit * 0.13f, leafMid)
    } else {
        val leafW = if (varietyId == "lavender" || varietyId == "bluebell") scaleUnit * 0.055f else scaleUnit * 0.085f
        drawBotanicalLeaf(Offset(cx - scaleUnit * 0.02f, soilY - scaleUnit * 0.12f), Offset(cx - scaleUnit * 0.22f, soilY - scaleUnit * 0.22f), leafW, leafDark, Color(0xFFA5D6A7))
        drawBotanicalLeaf(Offset(cx + scaleUnit * 0.02f, soilY - scaleUnit * 0.13f), Offset(cx + scaleUnit * 0.23f, soilY - scaleUnit * 0.23f), leafW, leafMid, Color(0xFFC8E6C9))
        drawBotanicalLeaf(Offset(cx - scaleUnit * 0.08f, soilY - scaleUnit * 0.22f), Offset(cx - scaleUnit * 0.23f, soilY - scaleUnit * 0.38f), leafW * 0.92f, leafMid, Color(0xFFC8E6C9))
        drawBotanicalLeaf(Offset(cx + scaleUnit * 0.08f, soilY - scaleUnit * 0.24f), Offset(cx + scaleUnit * 0.22f, soilY - scaleUnit * 0.40f), leafW * 0.92f, leafDark, Color(0xFFA5D6A7))
        drawBotanicalLeaf(Offset(cx, soilY - scaleUnit * 0.29f), Offset(cx - scaleUnit * 0.10f, soilY - scaleUnit * 0.47f), leafW * 0.85f, leafBright, Color.White.copy(alpha = 0.5f))
        drawBotanicalLeaf(Offset(cx, soilY - scaleUnit * 0.30f), Offset(cx + scaleUnit * 0.11f, soilY - scaleUnit * 0.46f), leafW * 0.85f, leafBright, Color.White.copy(alpha = 0.5f))
        drawBotanicalLeaf(Offset(cx, soilY - scaleUnit * 0.34f), Offset(cx, soilY - scaleUnit * 0.51f), leafW * 0.78f, leafMid, Color.White.copy(alpha = 0.5f))
    }
}

private fun DrawScope.drawStage4Blooming(
    cx: Float,
    soilY: Float,
    scaleUnit: Float,
    varietyId: String,
    bloomProgress: Float
) {
    // Rich Stage 3 foliage base + blooming flower stems & blossoms
    drawStage3Healthy(cx = cx, soilY = soilY, scaleUnit = scaleUnit, varietyId = varietyId)

    val flowerStem = Path().apply {
        moveTo(cx, soilY - scaleUnit * 0.26f)
        quadraticTo(cx - scaleUnit * 0.02f, soilY - scaleUnit * 0.39f, cx, soilY - scaleUnit * 0.50f)
    }
    drawPath(
        path = flowerStem,
        color = Color(0xFF2E7D32),
        style = Stroke(width = scaleUnit * 0.020f, cap = StrokeCap.Round)
    )

    when (varietyId) {
        "sunny_daisy" -> {
            drawDaisyFlower(Offset(cx, soilY - scaleUnit * 0.50f), scaleUnit * 0.085f * bloomProgress)
            drawDaisyFlower(Offset(cx - scaleUnit * 0.14f, soilY - scaleUnit * 0.37f), scaleUnit * 0.068f * bloomProgress)
            drawDaisyFlower(Offset(cx + scaleUnit * 0.15f, soilY - scaleUnit * 0.39f), scaleUnit * 0.068f * bloomProgress)
        }
        "bluebell" -> {
            drawBluebellCluster(cx, soilY, scaleUnit, bloomProgress)
        }
        "peace_lily" -> {
            drawPeaceLilyBloom(Offset(cx, soilY - scaleUnit * 0.51f), scaleUnit * 0.095f * bloomProgress)
            drawPeaceLilyBloom(Offset(cx + scaleUnit * 0.13f, soilY - scaleUnit * 0.41f), scaleUnit * 0.072f * bloomProgress)
        }
        "mini_monstera" -> {
            drawPeaceLilyBloom(Offset(cx - scaleUnit * 0.02f, soilY - scaleUnit * 0.50f), scaleUnit * 0.085f * bloomProgress)
            drawDaisyFlower(
                center = Offset(cx + scaleUnit * 0.14f, soilY - scaleUnit * 0.38f),
                radius = scaleUnit * 0.055f * bloomProgress,
                petalColor = Color(0xFFE0F2FE),
                coreColor = Color(0xFF38BDF8)
            )
        }
        "lavender" -> {
            drawLavenderSpike(Offset(cx, soilY - scaleUnit * 0.54f), scaleUnit * bloomProgress)
            drawLavenderSpike(Offset(cx - scaleUnit * 0.12f, soilY - scaleUnit * 0.44f), scaleUnit * 0.82f * bloomProgress)
            drawLavenderSpike(Offset(cx + scaleUnit * 0.12f, soilY - scaleUnit * 0.45f), scaleUnit * 0.82f * bloomProgress)
        }
        else -> {
            // Little Sprout default cheerful aqua-white & gold blossoms
            drawDaisyFlower(
                center = Offset(cx, soilY - scaleUnit * 0.50f),
                radius = scaleUnit * 0.082f * bloomProgress,
                petalColor = Color.White,
                coreColor = Color(0xFFFFC107)
            )
            drawDaisyFlower(
                center = Offset(cx - scaleUnit * 0.14f, soilY - scaleUnit * 0.38f),
                radius = scaleUnit * 0.062f * bloomProgress,
                petalColor = Color(0xFFE3F2FD),
                coreColor = Color(0xFF39A7FF)
            )
            drawDaisyFlower(
                center = Offset(cx + scaleUnit * 0.14f, soilY - scaleUnit * 0.39f),
                radius = scaleUnit * 0.062f * bloomProgress,
                petalColor = Color.White,
                coreColor = Color(0xFFFFC107)
            )
        }
    }
}

private fun DrawScope.drawBotanicalLeaf(
    base: Offset,
    tip: Offset,
    width: Float,
    color: Color,
    veinColor: Color
) {
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val midX = (base.x + tip.x) * 0.52f
    val midY = (base.y + tip.y) * 0.52f

    val path = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(midX + nx * width, midY + ny * width, tip.x, tip.y)
        quadraticTo(midX - nx * width, midY - ny * width, base.x, base.y)
        close()
    }
    drawPath(path = path, color = color)
    drawLine(
        color = veinColor,
        start = base,
        end = Offset(base.x + dx * 0.78f, base.y + dy * 0.78f),
        strokeWidth = (width * 0.10f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawMonsteraLeaf(
    base: Offset,
    tip: Offset,
    width: Float,
    color: Color
) {
    drawBotanicalLeaf(base, tip, width, color, Color(0xFF81C784).copy(alpha = 0.65f))
    // Subtle lighter leaf rib accents representing fenestration
    val mid = Offset((base.x + tip.x) * 0.55f, (base.y + tip.y) * 0.55f)
    drawCircle(color = Color(0xFFB9E6C9).copy(alpha = 0.45f), radius = width * 0.12f, center = Offset(mid.x - width * 0.35f, mid.y))
    drawCircle(color = Color(0xFFB9E6C9).copy(alpha = 0.45f), radius = width * 0.12f, center = Offset(mid.x + width * 0.35f, mid.y))
}

private fun DrawScope.drawDaisyFlower(
    center: Offset,
    radius: Float,
    petalColor: Color = Color.White,
    coreColor: Color = Color(0xFFFFCA28)
) {
    val petalCount = 8
    for (i in 0 until petalCount) {
        val angle = (i * (360f / petalCount)) * (PI / 180.0)
        val px = center.x + (cos(angle) * radius * 0.62f).toFloat()
        val py = center.y + (sin(angle) * radius * 0.62f).toFloat()
        drawCircle(
            color = petalColor,
            radius = radius * 0.38f,
            center = Offset(px, py)
        )
    }
    drawCircle(
        color = Color(0xFF64B5F6).copy(alpha = 0.22f),
        radius = radius * 0.42f,
        center = center
    )
    drawCircle(
        color = coreColor,
        radius = radius * 0.36f,
        center = center
    )
}

private fun DrawScope.drawBluebellCluster(
    cx: Float,
    soilY: Float,
    scaleUnit: Float,
    bloomProgress: Float
) {
    val bells = listOf(
        Offset(cx - scaleUnit * 0.10f, soilY - scaleUnit * 0.44f),
        Offset(cx + scaleUnit * 0.02f, soilY - scaleUnit * 0.51f),
        Offset(cx + scaleUnit * 0.13f, soilY - scaleUnit * 0.42f)
    )
    bells.forEach { pos ->
        val r = scaleUnit * 0.055f * bloomProgress
        val bellPath = Path().apply {
            moveTo(pos.x, pos.y - r)
            cubicTo(pos.x - r * 0.9f, pos.y - r * 0.4f, pos.x - r * 1.1f, pos.y + r * 0.7f, pos.x - r, pos.y + r * 0.9f)
            lineTo(pos.x + r, pos.y + r * 0.9f)
            cubicTo(pos.x + r * 1.1f, pos.y + r * 0.7f, pos.x + r * 0.9f, pos.y - r * 0.4f, pos.x, pos.y - r)
            close()
        }
        drawPath(
            path = bellPath,
            brush = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFF1976D2)))
        )
    }
}

private fun DrawScope.drawPeaceLilyBloom(
    center: Offset,
    radius: Float
) {
    val spathe = Path().apply {
        moveTo(center.x, center.y - radius * 1.25f)
        cubicTo(
            center.x + radius * 0.95f, center.y - radius * 0.35f,
            center.x + radius * 0.85f, center.y + radius * 0.85f,
            center.x, center.y + radius * 0.95f
        )
        cubicTo(
            center.x - radius * 0.85f, center.y + radius * 0.85f,
            center.x - radius * 0.95f, center.y - radius * 0.35f,
            center.x, center.y - radius * 1.25f
        )
        close()
    }
    drawPath(path = spathe, color = Color(0xFFFAFAFA))
    drawPath(
        path = spathe,
        color = Color(0xFFBBDEFB),
        style = Stroke(width = radius * 0.08f)
    )
    // Cream spadix inside bloom
    drawRoundRect(
        color = Color(0xFFFFD54F),
        topLeft = Offset(center.x - radius * 0.14f, center.y - radius * 0.48f),
        size = Size(radius * 0.28f, radius * 0.95f),
        cornerRadius = CornerRadius(radius * 0.14f, radius * 0.14f)
    )
}

private fun DrawScope.drawLavenderSpike(
    topCenter: Offset,
    scaleUnit: Float
) {
    val florets = 6
    for (i in 0 until florets) {
        val y = topCenter.y + i * scaleUnit * 0.028f
        val r = scaleUnit * (0.022f + (i * 0.002f))
        drawCircle(
            color = if (i % 2 == 0) Color(0xFF8E7CE3) else Color(0xFFA799F2),
            radius = r,
            center = Offset(topCenter.x - r * 0.55f, y)
        )
        drawCircle(
            color = if (i % 2 == 0) Color(0xFFA799F2) else Color(0xFF7B68D6),
            radius = r,
            center = Offset(topCenter.x + r * 0.55f, y)
        )
    }
}

private fun DrawScope.drawFloatingDroplets(
    cx: Float,
    topY: Float,
    bottomY: Float,
    spreadW: Float,
    cycle: Float
) {
    val offsets = listOf(-0.75f, 0.0f, 0.72f)
    offsets.forEachIndexed { idx, xRatio ->
        val localPhase = (cycle + idx * 0.33f) % 1f
        val y = topY + (bottomY - topY) * localPhase
        val alpha = sin(localPhase * PI).toFloat().coerceIn(0f, 1f) * 0.55f
        val x = cx + spreadW * xRatio
        val r = (spreadW * 0.045f)
        val drop = Path().apply {
            moveTo(x, y - r * 1.4f)
            cubicTo(x + r, y - r * 0.2f, x + r, y + r, x, y + r)
            cubicTo(x - r, y + r, x - r, y - r * 0.2f, x, y - r * 1.4f)
            close()
        }
        drawPath(path = drop, color = Color(0xFF39A7FF).copy(alpha = alpha))
    }
}

private fun DrawScope.drawBloomCelebration(
    center: Offset,
    radius: Float,
    alpha: Float,
    accent: Color
) {
    drawCircle(
        color = accent.copy(alpha = alpha * 0.14f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.025f)
    )
    val dotCoords = listOf(
        Offset(center.x - radius * 0.85f, center.y - radius * 0.45f) to Color(0xFFFFCA28),
        Offset(center.x + radius * 0.82f, center.y - radius * 0.42f) to Color(0xFF39A7FF),
        Offset(center.x - radius * 0.70f, center.y + radius * 0.28f) to Color(0xFF66BB6A),
        Offset(center.x + radius * 0.74f, center.y + radius * 0.22f) to Color(0xFFA78BFA),
        Offset(center.x, center.y - radius * 0.92f) to Color(0xFFFFCA28)
    )
    dotCoords.forEach { (pt, col) ->
        drawCircle(
            color = col.copy(alpha = alpha * 0.78f),
            radius = radius * 0.036f,
            center = pt
        )
    }
}
