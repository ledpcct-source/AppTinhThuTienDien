package com.vf5dev.apptinhoadondien.presentation.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardBottomNav
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardTab
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DataTerritoryHeader
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.MerchantDonutCard
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.TopMetricPairCards
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

@Composable
fun DataTerritoryScreen(
    currentTab: DashboardTab = DashboardTab.NOW,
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
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Header màu xanh với dải chọn ngày
            DataTerritoryHeader(title = "Data territory")

            // Vùng nội dung bên dưới (gối nhẹ lên header tạo hiệu ứng floating card)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-18).dp)
                ) {
                    // 2 Thẻ metric trên cùng (+340 và +6092 Amount)
                    TopMetricPairCards()

                    Spacer(modifier = Modifier.height(16.dp))

                    // Thẻ biểu đồ tròn Merchant Donut Chart
                    MerchantDonutCard()

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
