package com.piggybite.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIsDarkMode = compositionLocalOf { false }

// Chế độ sáng (Nếp iOS Luxury): Nền giấy ấm Alabaster #F6F5F0, thẻ sứ trắng #FFFFFF, viền hairline ấm #E8E6DE, điểm nhấn Ngọc Bích #147D5B
private val ModernLightColorScheme = lightColorScheme(
    primary = PiggyPrimary,
    onPrimary = PureWhite,
    primaryContainer = PiggyPrimarySoftLight,
    onPrimaryContainer = PiggyPrimary,
    secondary = PiggyObsidian,
    onSecondary = PiggyIvory,
    background = PiggyBgLight,
    onBackground = PiggyTextLight,
    surface = PiggySurfaceLight,
    onSurface = PiggyTextLight,
    surfaceVariant = PiggySurfaceSoftLight,
    onSurfaceVariant = PiggyMutedLight,
    outline = PiggyBorderLight,
    error = PiggyRed,
    onError = PureWhite
)

// Chế độ tối OLED (iOS Quiet Luxury Dark): Nền đen Obsidian #0A0A0B, thẻ than chì #151618, điểm nhấn Ngọc sáng #34D399
private val ModernDarkColorScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF062318),
    primaryContainer = PiggyPrimarySoftDark,
    onPrimaryContainer = Color(0xFF34D399),
    secondary = PiggyIvory,
    onSecondary = PiggyObsidian,
    background = PiggyBgDark,
    onBackground = PiggyTextDark,
    surface = PiggySurfaceDark,
    onSurface = PiggyTextDark,
    surfaceVariant = PiggySurfaceSoftDark,
    onSurfaceVariant = PiggyMutedDark,
    outline = PiggyBorderDark,
    error = Color(0xFFF08080),
    onError = Color(0xFF2B0E10)
)

@Composable
fun PiggyBiteTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ModernDarkColorScheme else ModernLightColorScheme

    CompositionLocalProvider(LocalIsDarkMode provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PiggyTypography,
            shapes = PiggyShapes,
            content = content
        )
    }
}
