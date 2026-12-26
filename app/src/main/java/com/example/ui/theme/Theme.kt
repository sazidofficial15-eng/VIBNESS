package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VibnessLightColorScheme = lightColorScheme(
    primary = AuroraCyan,
    onPrimary = Color.White,
    primaryContainer = IceBlueTint,
    onPrimaryContainer = CrimsonDeep,
    secondary = OceanCobalt,
    onSecondary = Color.White,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SlateSurface,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = SlateHighlight,
    outline = SlateBorder,
    outlineVariant = SlateBorder.copy(alpha = 0.65f),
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
        colorScheme = VibnessLightColorScheme,
        typography = VibnessTypography,
        shapes = VibnessShapes,
        content = content
    )
}
