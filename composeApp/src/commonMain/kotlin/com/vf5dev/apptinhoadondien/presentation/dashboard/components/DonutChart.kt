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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.presentation.dashboard.theme.DashboardColors

data class DonutSegment(
    val label: String,
    val percentage: Float, // 0..100
    val color: Color
)

@Composable
fun MerchantDonutCard(
    title: String = "Merchant",
    unitText: String = "Unit: PCS",
    centerGrowth: String = "3.65%",
    centerValue: String = "+1092",
    centerLabel: String = "Strength",
    modifier: Modifier = Modifier
) {
    val segments = listOf(
        DonutSegment("Ordinary", 45.02f, DashboardColors.ChartBlue),
        DonutSegment("Strength", 31.13f, DashboardColors.ChartGreen),
        DonutSegment("Entering", 6.24f, DashboardColors.ChartRed),
        DonutSegment("Experience", 17.61f, DashboardColors.ChartOrange)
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
            // Header: • Merchant and Unit: PCS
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
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashboardColors.TextNavy
                    )
                }

                Text(
                    text = unitText,
                    fontSize = 11.sp,
                    color = DashboardColors.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Donut Chart Canvas with Center Text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentAlignment = Alignment.Center
            ) {
                DonutChartCanvas(
                    segments = segments,
                    strokeWidth = 14.dp,
                    modifier = Modifier.size(170.dp)
                )

                // Nội dung chính giữa Donut Chart
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Growth pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(DashboardColors.GreenIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = null,
                                tint = DashboardColors.GreenIcon,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = centerGrowth,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DashboardColors.GreenIcon
                        )
                    }

                    // Value lớn
                    Text(
                        text = centerValue,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DashboardColors.TextNavy,
                        lineHeight = 28.sp
                    )

                    // Subtitle
                    Text(
                        text = centerLabel,
                        fontSize = 12.sp,
                        color = DashboardColors.TextMuted,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Legend 4 items (2 hàng x 2 cột)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                segments.forEach { segment ->
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(segment.color)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = segment.label,
                                fontSize = 11.sp,
                                color = DashboardColors.TextMuted,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${segment.percentage}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DashboardColors.TextNavy,
                            modifier = Modifier.padding(start = 13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChartCanvas(
    segments: List<DonutSegment>,
    strokeWidth: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val total = segments.sumOf { it.percentage.toDouble() }.toFloat()
        var currentStartAngle = 45f // Bắt đầu từ góc ~45 độ tương tự ảnh mẫu

        val strokePx = strokeWidth.toPx()
        val diameter = size.minDimension - strokePx
        val radius = diameter / 2f
        val centerOffset = center

        // Khoảng cách góc nhỏ giữa các arc để tách rời tinh tế
        val gapAngle = 3f

        segments.forEach { segment ->
            val sweep = (segment.percentage / total) * 360f - gapAngle

            drawArc(
                color = segment.color,
                startAngle = currentStartAngle + (gapAngle / 2f),
                sweepAngle = sweep.coerceAtLeast(1f),
                useCenter = false,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round
                )
            )

            currentStartAngle += sweep + gapAngle
        }
    }
}
