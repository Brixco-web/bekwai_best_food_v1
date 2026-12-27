package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenDeep,
    secondary = TurmericGold,
    onSecondary = InkDark,
    secondaryContainer = TurmericGoldSoft,
    onSecondaryContainer = TurmericGoldDark,
    tertiary = ChiliRed,
    onTertiary = Color.White,
    tertiaryContainer = ChiliRedSoft,
    onTertiaryContainer = ChiliRedDeep,
    background = CanvasCream,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF6F7F3),
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = SurfaceAlt,
    surfaceContainerHighest = Color(0xFFE6EAE4),
    outline = Color(0xFFC7CEC6),
    outlineVariant = DividerLight,
    error = ChiliRed,
    onError = Color.White,
    errorContainer = ChiliRedSoft,
    onErrorContainer = ChiliRedDeep,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandGreenLight,
    onPrimary = Color(0xFF04210D),
    primaryContainer = BrandGreenContainerDark,
    onPrimaryContainer = BrandGreenSoft,
    secondary = TurmericGold,
    onSecondary = InkDark,
    secondaryContainer = Color(0xFF473300),
    onSecondaryContainer = TurmericGoldSoft,
    tertiary = Color(0xFFFF6B6B),
    onTertiary = Color(0xFF3E0000),
    tertiaryContainer = Color(0xFF5E1414),
    onTertiaryContainer = ChiliRedSoft,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = Color(0xFF3A4B3F),
    outlineVariant = DarkDivider,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3E0000),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BekwaiBestFoodTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
