package com.vf5dev.apptinhoadondien.presentation.screens.comparison

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import apptinhthutiendien.composeapp.generated.resources.Res
import apptinhthutiendien.composeapp.generated.resources.ic_light_96
import apptinhthutiendien.composeapp.generated.resources.ic_motel_96
import apptinhthutiendien.composeapp.generated.resources.ic_shop
import com.vf5dev.apptinhoadondien.domain.calculation.ElectricityCalculator
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricBlue
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricIndigo
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier4Orange
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun ComparisonScreen(onNavigateBack: () -> Unit) {
    var sanLuongText by remember { mutableStateOf("350") }
    val sanLuong = sanLuongText.toIntOrNull() ?: 0

    val kqShbt = ElectricityCalculator.tinhSinhHoatBacThang(
        sanLuong = sanLuong,
        heThongGia = HeThongGia.EVN_5_BAC
    )
    val kqNhaTro = ElectricityCalculator.tinhNhaTro(
        sanLuong = sanLuong,
        dungDonGiaCoDinh = true,
        heThongGia = HeThongGia.EVN_5_BAC
    )
    val kqKinhDoanh = ElectricityCalculator.tinhKinhDoanh(
        sanLuong = sanLuong
    )

    val maxMoney = maxOf(kqShbt.tongTienCoThue, kqNhaTro.tongTienCoThue, kqKinhDoanh.tongTienCoThue).coerceAtLeast(1.0)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "So Sánh Loại Khách Hàng",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .smartphoneSwipeScroll(scrollState)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Nhập mức tiêu thụ để so sánh:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sanLuongText,
                        onValueChange = { sanLuongText = it },
                        label = { Text("Sản lượng điện (kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Đang so sánh cùng mức tiêu thụ: $sanLuong kWh (đã bao gồm thuế VAT)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // So sánh 1: Sinh hoạt bậc thang (Chuẩn)
            ComparisonItemCard(
                title = "1. Sinh Hoạt Bậc Thang (5 Bậc)",
                subtitle = "Biểu giá 5 bậc mới nhất (QĐ 2892)",
                drawableRes = Res.drawable.ic_light_96,
                amount = kqShbt.tongTienCoThue,
                progress = (kqShbt.tongTienCoThue / maxMoney).toFloat(),
                barColor = Tier1Green,
                diffLabel = "Mức chuẩn đối chiếu (100%)"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // So sánh 2: Nhà trọ (Áp bậc 3)
            val diffTro = kqNhaTro.tongTienCoThue - kqShbt.tongTienCoThue
            val signTro = if (diffTro >= 0) "+" else ""
            ComparisonItemCard(
                title = "2. Khách Thuê Phòng Trọ",
                subtitle = "Áp đơn giá bậc 3 (2.894 đ/kWh)",
                drawableRes = Res.drawable.ic_motel_96,
                amount = kqNhaTro.tongTienCoThue,
                progress = (kqNhaTro.tongTienCoThue / maxMoney).toFloat(),
                barColor = ElectricBlue,
                diffLabel = "$signTro${NumberFormatUtils.formatVnd(diffTro)} đ ($signTro${((diffTro / kqShbt.tongTienCoThue.coerceAtLeast(1.0)) * 100).toInt()}%) so với SHBT"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // So sánh 3: Kinh doanh
            val diffKd = kqKinhDoanh.tongTienCoThue - kqShbt.tongTienCoThue
            val signKd = if (diffKd >= 0) "+" else ""
            ComparisonItemCard(
                title = "3. Kinh Doanh Dịch Vụ (< 6kV)",
                subtitle = "Đơn giá bình thường 3.152 đ/kWh + VAT",
                drawableRes = Res.drawable.ic_shop,
                amount = kqKinhDoanh.tongTienCoThue,
                progress = (kqKinhDoanh.tongTienCoThue / maxMoney).toFloat(),
                barColor = Tier4Orange,
                diffLabel = "$signKd${NumberFormatUtils.formatVnd(diffKd)} đ ($signKd${((diffKd / kqShbt.tongTienCoThue.coerceAtLeast(1.0)) * 100).toInt()}%) so với SHBT"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card Ghi chú Pháp lý
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💡 Lưu ý quan trọng cho người thuê trọ:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Theo Thông tư của Bộ Công Thương, chủ nhà trọ chỉ được phép thu tiền điện sinh viên, công nhân theo đúng giá bán lẻ bậc 3 (2.894 đ/kWh + VAT) hoặc làm thủ tục đăng ký tạm trú để cấp định mức sinh hoạt bậc thang (cứ 4 người = 1 hộ). Hành vi thu vượt mức quy định có thể bị cơ quan quản lý xử phạt hành chính từ 20 đến 30 triệu đồng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ComparisonItemCard(
    title: String,
    subtitle: String,
    drawableRes: DrawableResource,
    amount: Double,
    progress: Float,
    barColor: Color,
    diffLabel: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(drawableRes),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${NumberFormatUtils.formatVnd(amount)} đ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                drawStopIndicator = {}
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = diffLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
