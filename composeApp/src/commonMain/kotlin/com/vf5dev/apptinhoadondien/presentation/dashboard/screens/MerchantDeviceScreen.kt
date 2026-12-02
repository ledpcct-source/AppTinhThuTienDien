package com.vf5dev.apptinhoadondien.presentation.dashboard.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardBottomNav
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardTab
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.MerchantDonutCard
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.SmartDeviceSection
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.TrendMetricsRow
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

@Composable
fun MerchantDeviceScreen(
    currentTab: DashboardTab = DashboardTab.STATISTICS,
    onTabSelected: (DashboardTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        bottomBar = {
            DashboardBottomNav(
                selectedTab = currentTab,
                onTabSelected = onTabSelected
            )
        },
        containerColor = DashboardColors.ScreenBg,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Thẻ Merchant Donut Chart
            MerchantDonutCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Hàng 3 thẻ chỉ số xu hướng (Cross-border, Handling fee, Advertisement)
            TrendMetricsRow()

            Spacer(modifier = Modifier.height(20.dp))

            // Khu vực thiết bị thông minh (Zhi Xiaomi, Dragonfly)
            SmartDeviceSection()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
