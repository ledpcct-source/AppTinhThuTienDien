package com.vf5dev.apptinhoadondien.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.russhwolf.settings.Settings
import com.vf5dev.apptinhoadondien.domain.calculation.ElectricityCalculator
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.domain.model.KetQuaTinh
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.presentation.dashboard.screens.DashboardMasterScreen
import com.vf5dev.apptinhoadondien.presentation.screens.analysis.AnalysisScreen
import com.vf5dev.apptinhoadondien.presentation.screens.calculate.CalculateScreen
import com.vf5dev.apptinhoadondien.presentation.screens.chatbot.ChatbotScreen
import com.vf5dev.apptinhoadondien.presentation.screens.comparison.ComparisonScreen
import com.vf5dev.apptinhoadondien.presentation.screens.history.HistoryScreen
import com.vf5dev.apptinhoadondien.presentation.screens.home.HomeScreen
import com.vf5dev.apptinhoadondien.presentation.screens.meter.MeterTrackerScreen
import com.vf5dev.apptinhoadondien.presentation.theme.AppTheme
import com.vf5dev.apptinhoadondien.presentation.theme.LocalThemeController
import com.vf5dev.apptinhoadondien.presentation.theme.ThemeController
import com.vf5dev.apptinhoadondien.presentation.theme.ThemeMode

sealed class Screen {
    data object Home : Screen()
    data class Calculate(val loaiKhachHang: LoaiKhachHang) : Screen()
    data class Analysis(val ketQua: KetQuaTinh) : Screen()
    data object Comparison : Screen()
    data class Chatbot(val initialPrompt: String = "") : Screen()
    data object History : Screen()
    data object DashboardDemo : Screen()
    data object MeterTracker : Screen()
}

@Composable
fun App() {
    val settings = remember { Settings() }
    var themeMode by remember {
        val saved = settings.getString("ui_theme_mode", ThemeMode.LIGHT.name)
        mutableStateOf(runCatching { ThemeMode.valueOf(saved) }.getOrDefault(ThemeMode.LIGHT))
    }
    var isLargeFont by remember {
        mutableStateOf(settings.getBoolean("ui_large_font_enabled", true))
    }

    val themeController = remember(themeMode, isLargeFont) {
        ThemeController(
            currentMode = themeMode,
            isLargeFont = isLargeFont,
            onToggleMode = {
                val next = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                themeMode = next
                settings.putString("ui_theme_mode", next.name)
            },
            onSetMode = { newMode ->
                themeMode = newMode
                settings.putString("ui_theme_mode", newMode.name)
            },
            onToggleLargeFont = {
                val next = !isLargeFont
                isLargeFont = next
                settings.putBoolean("ui_large_font_enabled", next)
            }
        )
    }

    CompositionLocalProvider(LocalThemeController provides themeController) {
        AppTheme(themeMode = themeMode, isLargeFont = isLargeFont) {
            val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
            val currentScreen = backStack.lastOrNull() ?: Screen.Home
            var isForwardNavigation by remember { mutableStateOf(true) }

            fun navigateTo(screen: Screen) {
                isForwardNavigation = true
                backStack.add(screen)
            }

            fun navigateBack() {
                if (backStack.size > 1) {
                    isForwardNavigation = false
                    backStack.removeAt(backStack.size - 1)
                }
            }

            Surface(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        if (isForwardNavigation) {
                            (slideInHorizontally(animationSpec = tween(280)) { fullWidth -> fullWidth / 3 } +
                                fadeIn(animationSpec = tween(240))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(280)) { fullWidth -> -fullWidth / 4 } +
                                    fadeOut(animationSpec = tween(200)))
                        } else {
                            (slideInHorizontally(animationSpec = tween(260)) { fullWidth -> -fullWidth / 4 } +
                                fadeIn(animationSpec = tween(220))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(260)) { fullWidth -> fullWidth / 2 } +
                                    fadeOut(animationSpec = tween(180)))
                        }
                    },
                    label = "SmartphoneScreenSlideTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Home -> {
                            HomeScreen(
                                onNavigateToCalculate = { loai -> navigateTo(Screen.Calculate(loai)) },
                                onNavigateToChatbot = { prompt -> navigateTo(Screen.Chatbot(prompt)) },
                                onNavigateToComparison = { navigateTo(Screen.Comparison) },
                                onNavigateToHistory = { navigateTo(Screen.History) },
                                onNavigateToDashboardDemo = { navigateTo(Screen.DashboardDemo) },
                                onNavigateToMeterTracker = { navigateTo(Screen.MeterTracker) }
                            )
                        }
                        is Screen.Calculate -> {
                            CalculateScreen(
                                initialLoaiKhachHang = screen.loaiKhachHang,
                                onNavigateBack = { navigateBack() },
                                onNavigateToAnalysis = { kq -> navigateTo(Screen.Analysis(kq)) }
                            )
                        }
                        is Screen.Analysis -> {
                            AnalysisScreen(
                                ketQua = screen.ketQua,
                                onNavigateBack = { navigateBack() },
                                onNavigateToChatbot = { prompt -> navigateTo(Screen.Chatbot(prompt)) }
                            )
                        }
                        is Screen.Comparison -> {
                            ComparisonScreen(
                                onNavigateBack = { navigateBack() }
                            )
                        }
                        is Screen.Chatbot -> {
                            ChatbotScreen(
                                initialPrompt = screen.initialPrompt,
                                onNavigateBack = { navigateBack() }
                            )
                        }
                        is Screen.History -> {
                            HistoryScreen(
                                onNavigateBack = { navigateBack() },
                                onSelectHistoryItem = { kh ->
                                    val loai = LoaiKhachHang.fromCode(kh.loaiKhang)
                                    val kq = when (loai) {
                                        LoaiKhachHang.SHBT -> ElectricityCalculator.tinhSinhHoatBacThang(
                                            sanLuong = kh.sanLuong,
                                            soHo = kh.soHo,
                                            soNgaySd = kh.soNgay,
                                            heThongGia = HeThongGia.EVN_5_BAC,
                                            vatRate = kh.vatRate
                                        )
                                        LoaiKhachHang.NHATRO -> ElectricityCalculator.tinhNhaTro(
                                            sanLuong = kh.sanLuong,
                                            soHo = kh.soHo,
                                            dungDonGiaCoDinh = (kh.soHo <= 1.0),
                                            heThongGia = HeThongGia.EVN_5_BAC,
                                            vatRate = kh.vatRate
                                        )
                                        LoaiKhachHang.KINHDOANH -> ElectricityCalculator.tinhKinhDoanh(
                                            sanLuong = kh.sanLuong,
                                            vatRate = kh.vatRate
                                        )
                                    }
                                    navigateTo(Screen.Analysis(kq))
                                }
                            )
                        }
                        is Screen.DashboardDemo -> {
                            DashboardMasterScreen(
                                onNavigateBack = { navigateBack() }
                            )
                        }
                        is Screen.MeterTracker -> {
                            MeterTrackerScreen(
                                onNavigateBack = { navigateBack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
