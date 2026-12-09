package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VibnessDarkColorScheme = darkColorScheme(
    primary = AuroraCyan,
    onPrimary = Color.White,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = IceBlueTint,
    secondary = OceanCobalt,
    onSecondary = ObsidianVoid,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = IceBlueTint,
    tertiary = MintTeal,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = SlateHighlight,
    outline = SlateBorder,
    outlineVariant = SlateBorder.copy(alpha = 0.5f),
    error = RoseError,
    onError = Color.White
)

val VibnessShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VibnessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VibnessDarkColorScheme,
        typography = VibnessTypography,
        shapes = VibnessShapes,
        content = content
    )
}
