package com.vf5dev.apptinhoadondien.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

data class BarItemData(
    val label: String,
    val valueFraction: Float, // 0..1
    val isHighlighted: Boolean = false,
    val badgeValue: String? = null
)

@Composable
fun ActiveBusinessCard(
    modifier: Modifier = Modifier
) {
    val barItems = listOf(
        BarItemData("Order", 0.40f),
        BarItemData("envelope", 0.65f),
        BarItemData("QR code", 0.85f, isHighlighted = true, badgeValue = "387"),
        BarItemData("Voucher", 0.52f),
        BarItemData("Write off", 0.35f),
        BarItemData("activity", 0.68f)
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: • Active business & Today v
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(DashboardColors.PrimaryBlue)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Active business",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.TextNavy
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Today",
                        fontSize = 11.sp,
                        color = DashboardColors.TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "⌄",
                        fontSize = 12.sp,
                        color = DashboardColors.TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Stats Numbers Row: 2806 Total, +182 Than yesterday, 344 New
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "2806",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.TextNavy
                    )
                    Text(
                        text = "Total",
                        fontSize = 11.sp,
                        color = DashboardColors.TextMuted
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+182",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.PrimaryBlue
                    )
                    Text(
                        text = "Than yesterday",
                        fontSize = 11.sp,
                        color = DashboardColors.TextMuted
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "344",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.ValueGreen
                    )
                    Text(
                        text = "New",
                        fontSize = 11.sp,
                        color = DashboardColors.TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bar Chart Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                barItems.forEach { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Thanh Bar bo tròn
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(item.valueFraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (item.isHighlighted) DashboardColors.BarHighlight else DashboardColors.BarDefault)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Label
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            color = if (item.isHighlighted) DashboardColors.TextNavy else DashboardColors.TextMuted,
                            fontWeight = if (item.isHighlighted) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )

                        // Badge cam dưới thanh nổi bật (387)
                        if (item.badgeValue != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DashboardColors.BadgeOrange)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.badgeValue,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else {
                            // Giữ khoảng cách cân bằng với cột có badge
                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }
                }
            }
        }
    }
}
