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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

data class LeaderboardEntry(
    val rank: Int,
    val rankBadgeColor: Color,
    val avatarEmoji: String,
    val avatarBgColor: Color,
    val title: String,
    val subtitle: String,
    val amount: String,
    val amountColor: Color
)

@Composable
fun LeaderboardCard(
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        LeaderboardEntry(
            rank = 1,
            rankBadgeColor = DashboardColors.ValueRed,
            avatarEmoji = "👩",
            avatarBgColor = Color(0xFFFFE4E6),
            title = "Honey purchase official ...",
            subtitle = "A total of 89",
            amount = "+$182.2",
            amountColor = DashboardColors.ValueRed
        ),
        LeaderboardEntry(
            rank = 2,
            rankBadgeColor = DashboardColors.ValueOrange,
            avatarEmoji = "😎",
            avatarBgColor = Color(0xFFFEF3C7),
            title = "Eat one daily",
            subtitle = "A total of 89",
            amount = "+$162.6",
            amountColor = DashboardColors.ValueOrange
        ),
        LeaderboardEntry(
            rank = 3,
            rankBadgeColor = Color(0xFF64748B),
            avatarEmoji = "🧢",
            avatarBgColor = Color(0xFFE2E8F0),
            title = "Clear Valley Cafeteria",
            subtitle = "A total of 89",
            amount = "+$98.6",
            amountColor = DashboardColors.TextSecondary
        )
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
            // Header: • Leaderboard & More >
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
                        text = "Leaderboard",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.TextNavy
                    )
                }

                Text(
                    text = "More >",
                    fontSize = 11.sp,
                    color = DashboardColors.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Danh sách các Rank
            entries.forEachIndexed { index, entry ->
                LeaderboardRow(entry = entry)
                if (index < entries.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun LeaderboardRow(entry: LeaderboardEntry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Avatar có huy hiệu rank ở góc
            Box(modifier = Modifier.size(42.dp)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(entry.avatarBgColor)
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = entry.avatarEmoji, fontSize = 20.sp)
                }

                // Rank Badge 1, 2, 3
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(entry.rankBadgeColor)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.rank.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = entry.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DashboardColors.TextNavy,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.subtitle,
                    fontSize = 10.sp,
                    color = DashboardColors.TextMuted
                )
            }
        }

        Text(
            text = entry.amount,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = entry.amountColor
        )
    }
}
