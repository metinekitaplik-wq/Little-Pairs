package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LittlePairsLightColors = lightColorScheme(
    primary = TangerinePrimary,
    onPrimary = Color.White,
    primaryContainer = TangerineSoft,
    onPrimaryContainer = CocoaInk,
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = MintDeep,
    tertiary = BerryAccent,
    onTertiary = Color.White,
    tertiaryContainer = BerrySoft,
    onTertiaryContainer = BerryDeep,
    background = CreamBackground,
    onBackground = CocoaInk,
    surface = CreamSurface,
    onSurface = CocoaInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = WarmBrownSecondary,
    outline = CreamOutline,
    outlineVariant = CreamSubtleBorder
)

private val LittlePairsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun LittlePairsTheme(
    content: @Composable () -> Unit
) {
    // Always use our bright, warm, storybook cream palette designed for toddlers
    MaterialTheme(
        colorScheme = LittlePairsLightColors,
        typography = LittlePairsTypography,
        shapes = LittlePairsShapes,
        content = content
    )
}
