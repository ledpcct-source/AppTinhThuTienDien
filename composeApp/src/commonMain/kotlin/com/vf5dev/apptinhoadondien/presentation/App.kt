package com.vf5dev.apptinhoadondien.presentation

import androidx.compose.animation.Crossfade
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
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }

    val themeController = remember(themeMode) {
        ThemeController(
            currentMode = themeMode,
            onToggleMode = {
                themeMode = when (themeMode) {
                    ThemeMode.LIGHT -> ThemeMode.DARK
                    ThemeMode.DARK -> ThemeMode.LIGHT
                    ThemeMode.SYSTEM -> ThemeMode.DARK
                }
            },
            onSetMode = { newMode -> themeMode = newMode }
        )
    }

    CompositionLocalProvider(LocalThemeController provides themeController) {
        AppTheme(themeMode = themeMode) {
            val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
            val currentScreen = backStack.lastOrNull() ?: Screen.Home

            fun navigateTo(screen: Screen) {
                backStack.add(screen)
            }

            fun navigateBack() {
                if (backStack.size > 1) {
                    backStack.removeAt(backStack.size - 1)
                }
            }

            Surface(modifier = Modifier.fillMaxSize()) {
                Crossfade(targetState = currentScreen) { screen ->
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
                                    val kq = ElectricityCalculator.tinhSinhHoatBacThang(
                                        sanLuong = kh.sanLuong,
                                        soHo = kh.soHo,
                                        soNgaySd = kh.soNgay,
                                        heThongGia = HeThongGia.EVN_5_BAC,
                                        vatRate = kh.vatRate
                                    )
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
