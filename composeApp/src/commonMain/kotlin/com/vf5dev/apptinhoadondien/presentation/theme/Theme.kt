package com.vf5dev.apptinhoadondien.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

enum class ThemeMode(val title: String) {
    SYSTEM("Tự động"),
    LIGHT("Sáng"),
    DARK("Tối")
}

data class ThemeController(
    val currentMode: ThemeMode = ThemeMode.LIGHT,
    val isLargeFont: Boolean = true,
    val onToggleMode: () -> Unit = {},
    val onSetMode: (ThemeMode) -> Unit = {},
    val onToggleLargeFont: () -> Unit = {}
)

val LocalThemeController = compositionLocalOf { ThemeController() }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6366F1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFA5B4FC),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF0369A1).copy(alpha = 0.35f),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF0F172A),
    tertiaryContainer = Color(0xFF78350F).copy(alpha = 0.35f),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = DarkBg,
    onBackground = TextPrimaryDark,
    surface = DarkCard,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = TextMutedDark,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF92400E),
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightCard,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightCardElevated,
    onSurfaceVariant = TextMutedLight,
    outline = LightBorder
)

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    isLargeFont: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val baseDensity = LocalDensity.current
    val adjustedDensity = remember(baseDensity, isLargeFont) {
        Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * (if (isLargeFont) 1.12f else 1.0f)
        )
    }

    CompositionLocalProvider(LocalDensity provides adjustedDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
