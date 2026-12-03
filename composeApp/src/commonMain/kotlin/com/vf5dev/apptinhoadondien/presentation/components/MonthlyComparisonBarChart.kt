package com.vf5dev.apptinhoadondien.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.domain.model.ComparisonMetric
import com.vf5dev.apptinhoadondien.domain.model.MonthlyComparisonItem
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier3Amber
import com.vf5dev.apptinhoadondien.presentation.theme.Tier5Red
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import kotlin.math.roundToLong

@Composable
fun MonthlyComparisonBarChart(
    items: List<MonthlyComparisonItem>,
    title: String = "Biểu đồ so sánh nhiều tháng",
    metric: ComparisonMetric = ComparisonMetric.TOTAL_MONEY,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    var selectedItem by remember(items, metric) { mutableStateOf(items.lastOrNull()) }

    fun extractValue(item: MonthlyComparisonItem): Double = when (metric) {
        ComparisonMetric.TOTAL_MONEY -> item.totalAmount
        ComparisonMetric.ELECTRIC_MONEY -> item.electricAmount
        ComparisonMetric.WATER_MONEY -> item.waterAmount
        ComparisonMetric.ELECTRIC_KWH -> item.consumptionKwh
        ComparisonMetric.WATER_M3 -> item.waterConsumptionM3
    }

    fun formatCompactTopLabel(value: Double): String {
        return when (metric) {
            ComparisonMetric.TOTAL_MONEY,
            ComparisonMetric.ELECTRIC_MONEY,
            ComparisonMetric.WATER_MONEY -> {
                when {
                    value >= 1_000_000.0 -> "${NumberFormatUtils.formatDecimal(value / 1_000_000.0, 1)}tr"
                    value >= 1_000.0 -> "${(value / 1_000.0).roundToLong()}k"
                    else -> value.roundToLong().toString()
                }
            }
            ComparisonMetric.ELECTRIC_KWH,
            ComparisonMetric.WATER_M3 -> NumberFormatUtils.formatDecimal(value, 1)
        }
    }

    val maxVal = items.maxOfOrNull { extractValue(it) }?.coerceAtLeast(1.0) ?: 1.0

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header tiêu đề & tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${items.size} tháng",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tooltip chi tiết của tháng đang được chọn
            selectedItem?.let { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kỳ tháng ${item.month}/${item.year}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "⚡ ${NumberFormatUtils.formatDecimal(item.consumptionKwh, 1)} kWh (${NumberFormatUtils.formatVnd(item.electricAmount)} đ) • 💧 ${NumberFormatUtils.formatDecimal(item.waterConsumptionM3, 1)} m³ (${NumberFormatUtils.formatVnd(item.waterAmount)} đ)",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.roomAndServiceAmount > 0) {
                                Text(
                                    text = "🏠 Tiền phòng & DV: ${NumberFormatUtils.formatVnd(item.roomAndServiceAmount)} đ",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${NumberFormatUtils.formatVnd(item.totalAmount)} đ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val diffPercent = when (metric) {
                                ComparisonMetric.ELECTRIC_KWH -> item.diffPercentFromPrevious
                                ComparisonMetric.WATER_M3 -> item.diffPercentWaterFromPrevious
                                else -> item.diffPercentAmountFromPrevious
                            }
                            if (diffPercent != 0.0) {
                                val isIncrease = diffPercent > 0
                                val sign = if (isIncrease) "+" else ""
                                Text(
                                    text = "$sign${diffPercent.toInt()}% so với kỳ trước",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncrease) Tier5Red else Tier1Green
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Khu vực vẽ các cột
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                items.forEach { item ->
                    val isSelected = selectedItem == item
                    val rawVal = extractValue(item)
                    val heightFraction = (rawVal / maxVal).toFloat().coerceIn(0.10f, 1f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedItem = item }
                    ) {
                        Text(
                            text = formatCompactTopLabel(rawVal),
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 26.dp else 20.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            )

                            val barBrush = if (item.isHighest) {
                                Brush.verticalGradient(listOf(Tier5Red, Tier3Amber))
                            } else if (isSelected) {
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 26.dp else 20.dp)
                                    .fillMaxHeight(heightFraction)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(barBrush)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "💡 Chạm vào từng cột tháng để đối chiếu tiền điện, tiền nước và mức chênh lệch.",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
