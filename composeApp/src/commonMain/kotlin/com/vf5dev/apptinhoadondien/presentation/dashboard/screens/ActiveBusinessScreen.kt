package com.vf5dev.apptinhoadondien.presentation.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.ActiveBusinessCard
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardBottomNav
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.DashboardTab
import com.vf5dev.apptinhoadondien.presentation.dashboard.components.LeaderboardCard
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard

@Composable
fun ActiveBusinessScreen(
    currentTab: DashboardTab = DashboardTab.MIND,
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
            Spacer(modifier = Modifier.height(14.dp))

            // 2 Top chips "Smart cash register"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TopFilterChip(text = "Smart cash register", modifier = Modifier.weight(1f))
                TopFilterChip(text = "Smart cash register", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Thẻ Active business với biểu đồ cột
            ActiveBusinessCard()

            Spacer(modifier = Modifier.height(18.dp))

            // Thẻ Leaderboard
            LeaderboardCard()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TopFilterChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface == DarkCard
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDark) Color.White else DashboardColors.TextMuted,
            maxLines = 1
        )
    }
}
