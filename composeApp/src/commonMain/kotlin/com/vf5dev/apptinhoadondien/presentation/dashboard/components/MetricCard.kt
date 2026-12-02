package com.vf5dev.apptinhoadondien.presentation.dashboard.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

@Composable
fun TopMetricPairCards(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Card: +340 Number of pens
        Card(
            modifier = Modifier
                .weight(1f)
                .height(130.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                // Green chart icon
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DashboardColors.GreenIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "📊", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "+340",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DashboardColors.ValueBlue
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Number of pens",
                    fontSize = 11.sp,
                    color = DashboardColors.TextMuted
                )
            }
        }

        // Right Card (Floating/Elevated prominent shadow): +6092 Amount
        Card(
            modifier = Modifier
                .weight(1.1f)
                .height(140.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(22.dp),
                    spotColor = Color(0x332563EB)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Gold coin icon with ¥
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DashboardColors.GoldIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "¥",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DashboardColors.GoldIcon
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "+6092",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DashboardColors.ValueRed
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Amount",
                    fontSize = 11.sp,
                    color = DashboardColors.TextMuted
                )
            }
        }
    }
}

@Composable
fun TrendMetricsRow(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Card 1: +$102 Cross-border
        SmallTrendCard(
            iconBg = DashboardColors.GreenIconBg,
            iconTint = DashboardColors.GreenIcon,
            isUp = true,
            value = "+$102",
            label = "Cross-border",
            modifier = Modifier.weight(1f)
        )

        // Card 2: +$92 Handling fee
        SmallTrendCard(
            iconBg = DashboardColors.OrangeIconBg,
            iconTint = DashboardColors.OrangeIcon,
            isUp = false,
            value = "+$92",
            label = "Handling fee",
            modifier = Modifier.weight(1f)
        )

        // Card 3 (Floating shadow on right): +$1092 Advertisement
        Card(
            modifier = Modifier
                .weight(1.15f)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(18.dp), spotColor = Color(0x222563EB)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(DashboardColors.GreenIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = DashboardColors.GreenIcon,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "+$1092",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DashboardColors.TextNavy
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Advertisement",
                    fontSize = 10.sp,
                    color = DashboardColors.TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SmallTrendCard(
    iconBg: Color,
    iconTint: Color,
    isUp: Boolean,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DashboardColors.CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUp) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardColors.TextNavy
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = label,
                fontSize = 10.sp,
                color = DashboardColors.TextMuted,
                maxLines = 1
            )
        }
    }
}
