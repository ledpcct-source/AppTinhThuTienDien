package com.vf5dev.apptinhoadondien.presentation.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

@Composable
fun SmartDeviceSection(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header: • Smart device
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(DashboardColors.PrimaryBlue)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Smart device",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardColors.TextNavy
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Zhi Xiaomi
            SmartDeviceCard(
                title = "Zhi Xiaomi",
                subtitle = "Smart cash register",
                percentage = 68.24f,
                accentColor = DashboardColors.PrimaryBlue,
                modifier = Modifier.weight(1f)
            )

            // Card 2: Dragonfly
            SmartDeviceCard(
                title = "Dragonfly",
                subtitle = "Smart cash register",
                percentage = 44.06f,
                accentColor = DashboardColors.ChartGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SmartDeviceCard(
    title: String,
    subtitle: String,
    percentage: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Gauge Ring
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(72.dp)) {
                    val strokePx = 6.dp.toPx()
                    // Track mờ
                    drawCircle(
                        color = accentColor.copy(alpha = 0.15f),
                        style = Stroke(width = strokePx)
                    )
                    // Arc tiến độ
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = (percentage / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Text(
                    text = "${percentage}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DashboardColors.TextNavy
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardColors.TextNavy
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = DashboardColors.TextMuted,
                maxLines = 1
            )
        }
    }
}
