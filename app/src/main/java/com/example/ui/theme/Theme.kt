package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = OnGoldDark,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = OnGoldContainerDark,
    secondary = SteelSecondary,
    onSecondary = MidnightBg,
    secondaryContainer = SteelContainerDark,
    onSecondaryContainer = TextDarkPrimary,
    background = MidnightBg,
    onBackground = TextDarkPrimary,
    surface = MidnightSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = TextDarkMuted,
    surfaceContainerLowest = Color(0xFF0A0F16),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = Color(0xFF17202D),
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF253042),
    outline = MidnightOutline,
    outlineVariant = Color(0xFF212B3B),
    error = ErrorDark,
    onError = Color(0xFF3E0806),
)

private val LightColorScheme = lightColorScheme(
    primary = GoldDeep,
    onPrimary = Color.White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = OnGoldContainerLight,
    secondary = NavySecondary,
    onSecondary = Color.White,
    secondaryContainer = NavyContainerLight,
    onSecondaryContainer = NavySecondary,
    background = AlabasterBg,
    onBackground = TextLightPrimary,
    surface = AlabasterSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = TextLightMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFBF7),
    surfaceContainer = Color(0xFFF3EFE6),
    surfaceContainerHigh = AlabasterSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE5DFD2),
    outline = AlabasterOutline,
    outlineVariant = Color(0xFFE6DFD1),
    error = ErrorLight,
    onError = Color.White,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun IraqiKnightTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
