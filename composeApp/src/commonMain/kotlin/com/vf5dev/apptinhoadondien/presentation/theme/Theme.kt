package com.vf5dev.apptinhoadondien.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val title: String) {
    SYSTEM("Hệ thống"),
    LIGHT("Giao diện Sáng"),
    DARK("Giao diện Tối")
}

data class ThemeController(
    val currentMode: ThemeMode = ThemeMode.SYSTEM,
    val onToggleMode: () -> Unit = {},
    val onSetMode: (ThemeMode) -> Unit = {}
)

val LocalThemeController = compositionLocalOf { ThemeController() }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6366F1), // Indigo 500 sáng rõ trên nền tối
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFA5B4FC),
    secondary = Color(0xFF38BDF8), // Electric Sky Blue - Điểm nhấn tương phản cao
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF0369A1).copy(alpha = 0.35f),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFF59E0B), // Electric Amber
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
    primary = Color(0xFF1E3A8A), // EVN Deep Navy từ Google Stitch - Uy tín, chuẩn mực
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7), // Electric Cyan từ Google Stitch - Điểm nhấn hiện đại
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
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
