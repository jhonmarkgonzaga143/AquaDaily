package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AquaLightColorScheme = lightColorScheme(
    primary = AquaPrimary,
    onPrimary = Color.White,
    primaryContainer = AquaLightBlue,
    onPrimaryContainer = NavyHeading,
    secondary = AquaSky,
    onSecondary = Color.White,
    secondaryContainer = AquaSoftSurface,
    onSecondaryContainer = NavyHeading,
    tertiary = WarmGoldAccent,
    onTertiary = Color.White,
    tertiaryContainer = WarmGoldBg,
    onTertiaryContainer = NavyHeading,
    background = AquaBgTop,
    onBackground = NavyHeading,
    surface = Color.White,
    onSurface = NavyHeading,
    surfaceVariant = AquaSoftSurface,
    onSurfaceVariant = SlateBody,
    outline = AquaCardBorder,
    error = ErrorRed,
    onError = Color.White
)

val AquaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AquaDailyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AquaLightColorScheme,
        typography = AquaTypography,
        shapes = AquaShapes,
        content = content
    )
}
