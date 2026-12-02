package com.vf5dev.apptinhoadondien.presentation.dashboard.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardTab
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard

@Composable
fun DashboardMasterScreen(
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(DashboardTab.NOW) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DashboardColors.ScreenBg)
    ) {
        // Thanh chọn màn hình demo trên cùng
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onNavigateBack != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DashboardColors.ScreenBg)
                        .clickable { onNavigateBack() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "← Trở về",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.PrimaryBlue
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScreenDemoChip(
                    text = "Màn 1: Overview",
                    isSelected = selectedTab == DashboardTab.NOW,
                    onClick = { selectedTab = DashboardTab.NOW }
                )
                ScreenDemoChip(
                    text = "Màn 2: Merchant",
                    isSelected = selectedTab == DashboardTab.STATISTICS,
                    onClick = { selectedTab = DashboardTab.STATISTICS }
                )
                ScreenDemoChip(
                    text = "Màn 3: Active",
                    isSelected = selectedTab == DashboardTab.MIND,
                    onClick = { selectedTab = DashboardTab.MIND }
                )
            }
        }

        // Nội dung hiển thị chuyển đổi mượt mà giữa 3 màn hình
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = selectedTab) { tab ->
                when (tab) {
                    DashboardTab.NOW -> {
                        DataTerritoryScreen(
                            currentTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                    DashboardTab.STATISTICS -> {
                        MerchantDeviceScreen(
                            currentTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                    DashboardTab.MIND -> {
                        ActiveBusinessScreen(
                            currentTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenDemoChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface == DarkCard
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) DashboardColors.PrimaryBlue
                else if (isDark) MaterialTheme.colorScheme.surfaceVariant
                else DashboardColors.ScreenBg
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected || isDark) Color.White else DashboardColors.TextNavy
        )
    }
}
