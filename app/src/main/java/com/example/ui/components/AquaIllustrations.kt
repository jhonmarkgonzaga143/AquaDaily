package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSky
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.WarmGoldAccent
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AquaDropletLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    val iconShape = RoundedCornerShape(percent = 24)
    Image(
        painter = painterResource(id = R.drawable.aquadaily_launcher_droplet_1796376137283),
        contentDescription = "AquaDaily app icon",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = iconShape, clip = false)
            .clip(iconShape)
            .border(width = 1.dp, color = AquaCardBorder, shape = iconShape)
    )
}

@Composable
fun WaterGlassIllustration(
    fillFraction: Float,
    modifier: Modifier = Modifier,
    animateWave: Boolean = true,
    showBubbles: Boolean = true
) {
    val clampedFill = fillFraction.coerceIn(0.04f, 1.0f)
    val animatedFill by animateFloatAsState(
        targetValue = clampedFill,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "waterFill"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "waveTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val topLeftX = w * 0.14f
        val topRightX = w * 0.86f
        val bottomLeftX = w * 0.24f
        val bottomRightX = w * 0.76f
        val topY = h * 0.08f
        val bottomY = h * 0.90f
        val glassHeight = bottomY - topY

        val glassPath = Path().apply {
            moveTo(topLeftX, topY)
            lineTo(topRightX, topY)
            lineTo(bottomRightX, bottomY - h * 0.03f)
            quadraticTo(bottomRightX, bottomY, bottomRightX - w * 0.04f, bottomY)
            lineTo(bottomLeftX + w * 0.04f, bottomY)
            quadraticTo(bottomLeftX, bottomY, bottomLeftX, bottomY - h * 0.03f)
            close()
        }

        // Soft shadow ellipse under glass
        drawOval(
            color = Color(0xFF9AC5F4).copy(alpha = 0.30f),
            topLeft = Offset(w * 0.18f, bottomY - h * 0.01f),
            size = Size(w * 0.64f, h * 0.09f)
        )

        // Subtle glass interior backdrop
        drawPath(
            path = glassPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.72f),
                    Color(0xFFE7F3FF).copy(alpha = 0.80f)
                )
            )
        )

        // Clipped water fill inside glass
        clipPath(glassPath) {
            val waterTopY = bottomY - (glassHeight * 0.86f * animatedFill)
            val amplitude = if (animateWave) h * 0.018f else h * 0.01f
            val phase = if (animateWave) wavePhase else 0f

            val waterPath = Path().apply {
                moveTo(0f, bottomY)
                lineTo(0f, waterTopY)
                val steps = 28
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = w * t
                    val yOffset = sin(t * 2.4f * PI.toFloat() + phase) * amplitude
                    lineTo(x, waterTopY + yOffset)
                }
                lineTo(w, bottomY)
                close()
            }

            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF56C2FF),
                        Color(0xFF2188F6),
                        Color(0xFF146AD9)
                    ),
                    startY = waterTopY,
                    endY = bottomY
                )
            )

            // Back crest wave highlight
            val highlightWave = Path().apply {
                moveTo(0f, waterTopY + h * 0.02f)
                val steps = 24
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = w * t
                    val yOffset = cos(t * 2.2f * PI.toFloat() + phase) * (amplitude * 0.7f)
                    lineTo(x, waterTopY + yOffset + h * 0.014f)
                }
            }
            drawPath(
                path = highlightWave,
                color = Color.White.copy(alpha = 0.35f),
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
            )

            // Sparkling water bubbles
            if (showBubbles && animatedFill > 0.2f) {
                val bubblePositions = listOf(
                    Triple(0.38f, 0.74f, 0.022f),
                    Triple(0.56f, 0.65f, 0.028f),
                    Triple(0.45f, 0.54f, 0.018f),
                    Triple(0.62f, 0.78f, 0.016f),
                    Triple(0.51f, 0.44f, 0.015f)
                )
                bubblePositions.forEach { (bx, by, br) ->
                    val actualY = h * by
                    if (actualY > waterTopY + h * 0.05f) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.48f),
                            radius = w * br,
                            center = Offset(w * bx, actualY)
                        )
                    }
                }
            }

            // Glass side shine reflections
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(topLeftX + w * 0.06f, topY + h * 0.08f),
                end = Offset(bottomLeftX + w * 0.05f, bottomY - h * 0.08f),
                strokeWidth = w * 0.025f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.30f),
                start = Offset(topRightX - w * 0.06f, topY + h * 0.12f),
                end = Offset(bottomRightX - w * 0.05f, bottomY - h * 0.12f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )
        }

        // Crisp glass outline & rim
        drawPath(
            path = glassPath,
            color = Color(0xFF84B8EE),
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )
        drawOval(
            color = Color(0xFF9AC8F6),
            topLeft = Offset(topLeftX, topY - h * 0.022f),
            size = Size(topRightX - topLeftX, h * 0.044f),
            style = Stroke(width = w * 0.018f)
        )
    }
}

@Composable
fun WelcomeBackdropArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Soft top-to-bottom sky blue gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF6FAFF), Color(0xFFEAF4FF), Color(0xFFD9ECFE))
            )
        )

        // Subtle curved wave layers at bottom
        val waveBack = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.28f, h * 0.65f, w * 0.68f, h * 0.77f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = waveBack, color = Color(0xFFCDE5FD).copy(alpha = 0.55f))

        val waveFront = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.34f, h * 0.74f, w * 0.65f, h * 0.84f, w, h * 0.77f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = waveFront, color = Color(0xFFB3D8FD).copy(alpha = 0.65f))

        // Decorative green leaves on left & right (matching reference)
        drawLeaf(
            cx = w * 0.11f,
            cy = h * 0.55f,
            length = w * 0.14f,
            angleDeg = -32f,
            color = LeafGreen.copy(alpha = 0.85f)
        )
        drawLeaf(
            cx = w * 0.07f,
            cy = h * 0.61f,
            length = w * 0.10f,
            angleDeg = -60f,
            color = Color(0xFF66BB6A).copy(alpha = 0.8f)
        )
        drawLeaf(
            cx = w * 0.87f,
            cy = h * 0.68f,
            length = w * 0.13f,
            angleDeg = 35f,
            color = LeafGreen.copy(alpha = 0.85f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLeaf(
    cx: Float,
    cy: Float,
    length: Float,
    angleDeg: Float,
    color: Color
) {
    val rad = angleDeg * (PI / 180.0)
    val dx = (cos(rad) * length).toFloat()
    val dy = (sin(rad) * length).toFloat()
    val perpX = (-sin(rad) * length * 0.42f).toFloat()
    val perpY = (cos(rad) * length * 0.42f).toFloat()

    val leafPath = Path().apply {
        moveTo(cx, cy)
        quadraticTo(cx + dx * 0.5f + perpX, cy + dy * 0.5f + perpY, cx + dx, cy + dy)
        quadraticTo(cx + dx * 0.5f - perpX, cy + dy * 0.5f - perpY, cx, cy)
        close()
    }
    drawPath(path = leafPath, color = color)
    drawLine(
        color = Color.White.copy(alpha = 0.45f),
        start = Offset(cx, cy),
        end = Offset(cx + dx * 0.82f, cy + dy * 0.82f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
}

@Composable
fun SunGreetingIllustration(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Canvas(modifier = modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension * 0.25f
        val rayInner = this.size.minDimension * 0.34f
        val rayOuter = this.size.minDimension * 0.46f

        for (i in 0 until 8) {
            val angle = (i * 45.0) * (PI / 180.0)
            val start = Offset(
                c.x + (cos(angle) * rayInner).toFloat(),
                c.y + (sin(angle) * rayInner).toFloat()
            )
            val end = Offset(
                c.x + (cos(angle) * rayOuter).toFloat(),
                c.y + (sin(angle) * rayOuter).toFloat()
            )
            drawLine(
                color = WarmGoldAccent,
                start = start,
                end = end,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE066), WarmGoldAccent, WarmOrange),
                center = c,
                radius = radius * 1.4f
            ),
            radius = radius,
            center = c
        )
    }
}

@Composable
fun GrowingSproutIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    active: Boolean = true
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Soft circular botanical backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (active) {
                    listOf(Color(0xFFFFFFFF), Color(0xFFD6F5E3))
                } else {
                    listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
                },
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.5f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Subtle soil/ground mound matching Water Plant aesthetic
        drawOval(
            color = if (active) Color(0xFF9AD9B4).copy(alpha = 0.55f) else Color(0xFFCBD5E1),
            topLeft = Offset(w * 0.28f, h * 0.74f),
            size = Size(w * 0.44f, h * 0.11f)
        )

        val stemColor = if (active) Color(0xFF1F8A4D) else Color(0xFF94A3B8)
        val stemPath = Path().apply {
            moveTo(w * 0.50f, h * 0.79f)
            cubicTo(w * 0.50f, h * 0.64f, w * 0.49f, h * 0.52f, w * 0.50f, h * 0.40f)
        }
        drawPath(
            path = stemPath,
            color = stemColor,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )

        // Left healthy leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.49f, h * 0.55f)
            cubicTo(w * 0.30f, h * 0.56f, w * 0.19f, h * 0.41f, w * 0.24f, h * 0.28f)
            cubicTo(w * 0.38f, h * 0.25f, w * 0.50f, h * 0.37f, w * 0.49f, h * 0.55f)
            close()
        }
        drawPath(
            path = leftLeaf,
            brush = Brush.linearGradient(
                colors = if (active) {
                    listOf(Color(0xFF6EE7A0), Color(0xFF28B463))
                } else {
                    listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                },
                start = Offset(w * 0.22f, h * 0.26f),
                end = Offset(w * 0.50f, h * 0.56f)
            )
        )

        // Right healthy leaf (slightly taller for natural balance)
        val rightLeaf = Path().apply {
            moveTo(w * 0.51f, h * 0.49f)
            cubicTo(w * 0.51f, h * 0.30f, w * 0.65f, h * 0.19f, w * 0.78f, h * 0.24f)
            cubicTo(w * 0.81f, h * 0.38f, w * 0.69f, h * 0.52f, w * 0.51f, h * 0.49f)
            close()
        }
        drawPath(
            path = rightLeaf,
            brush = Brush.linearGradient(
                colors = if (active) {
                    listOf(Color(0xFF4ADE80), Color(0xFF1E874B))
                } else {
                    listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                },
                start = Offset(w * 0.78f, h * 0.22f),
                end = Offset(w * 0.50f, h * 0.50f)
            )
        )

        // Delicate leaf midrib veins for crisp illustration detail
        val veinColor = Color.White.copy(alpha = if (active) 0.55f else 0.4f)
        drawLine(
            color = veinColor,
            start = Offset(w * 0.46f, h * 0.51f),
            end = Offset(w * 0.29f, h * 0.34f),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = veinColor,
            start = Offset(w * 0.54f, h * 0.45f),
            end = Offset(w * 0.72f, h * 0.30f),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round
        )

        // Tiny subtle dewdrop accent on the right leaf when active
        if (active) {
            drawCircle(
                color = AquaSky.copy(alpha = 0.85f),
                radius = w * 0.036f,
                center = Offset(w * 0.66f, h * 0.27f)
            )
        }
    }
}

@Composable
fun MiniSproutIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawLine(
            color = Color(0xFF1F8A4D),
            start = Offset(w * 0.5f, h * 0.84f),
            end = Offset(w * 0.5f, h * 0.44f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
        val leftLeaf = Path().apply {
            moveTo(w * 0.49f, h * 0.58f)
            cubicTo(w * 0.24f, h * 0.60f, w * 0.12f, h * 0.40f, w * 0.19f, h * 0.24f)
            cubicTo(w * 0.36f, h * 0.21f, w * 0.50f, h * 0.36f, w * 0.49f, h * 0.58f)
            close()
        }
        drawPath(path = leftLeaf, color = Color(0xFF34C773))

        val rightLeaf = Path().apply {
            moveTo(w * 0.51f, h * 0.51f)
            cubicTo(w * 0.51f, h * 0.28f, w * 0.66f, h * 0.15f, w * 0.83f, h * 0.20f)
            cubicTo(w * 0.87f, h * 0.37f, w * 0.72f, h * 0.54f, w * 0.51f, h * 0.51f)
            close()
        }
        drawPath(path = rightLeaf, color = Color(0xFF1F9D55))
    }
}

@Composable
fun QuizCompleteBadge(modifier: Modifier = Modifier, size: Dp = 148.dp) {
    Box(modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val circleRadius = w * 0.31f

            // Festive subtle confetti accents around checkmark
            val confetti = listOf(
                Triple(Offset(w * 0.16f, h * 0.22f), AquaSky, 6.dp),
                Triple(Offset(w * 0.84f, h * 0.24f), WarmGoldAccent, 6.dp),
                Triple(Offset(w * 0.14f, h * 0.70f), Color(0xFFF43F5E), 5.dp),
                Triple(Offset(w * 0.85f, h * 0.66f), AquaPrimary, 6.dp),
                Triple(Offset(w * 0.26f, h * 0.86f), MintSuccess, 4.dp),
                Triple(Offset(w * 0.74f, h * 0.14f), Color(0xFF8B5CF6), 4.dp)
            )
            confetti.forEach { (pos, col, rad) ->
                drawCircle(color = col.copy(alpha = 0.85f), radius = rad.toPx() * 0.7f, center = pos)
            }

            // Soft outer mint halo
            drawCircle(
                color = MintSuccess.copy(alpha = 0.16f),
                radius = circleRadius * 1.20f,
                center = center
            )

            // Main green circle
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF4ADE80), MintSuccess),
                    start = Offset(center.x - circleRadius, center.y - circleRadius),
                    end = Offset(center.x + circleRadius, center.y + circleRadius)
                ),
                radius = circleRadius,
                center = center
            )

            // Crisp white checkmark
            val checkPath = Path().apply {
                moveTo(center.x - circleRadius * 0.38f, center.y + circleRadius * 0.02f)
                lineTo(center.x - circleRadius * 0.10f, center.y + circleRadius * 0.32f)
                lineTo(center.x + circleRadius * 0.42f, center.y - circleRadius * 0.26f)
            }
            drawPath(
                path = checkPath,
                color = Color.White,
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun CircularHydrationRing(
    progressFraction: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcRect = Rect(
                left = inset,
                top = inset,
                right = size.width - inset,
                bottom = size.height - inset
            )
            // Soft icy blue track
            drawArc(
                color = Color(0xFFDCECFB),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = arcRect.size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Active hydration arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(AquaPrimary, AquaSky, AquaPrimary)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = arcRect.topLeft,
                    size = arcRect.size,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}
