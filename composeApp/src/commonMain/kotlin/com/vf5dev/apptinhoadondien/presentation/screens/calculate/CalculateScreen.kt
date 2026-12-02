package com.vf5dev.apptinhoadondien.presentation.screens.calculate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import apptinhthutiendien.composeapp.generated.resources.Res
import apptinhthutiendien.composeapp.generated.resources.ic_light_96
import apptinhthutiendien.composeapp.generated.resources.ic_motel_96
import apptinhthutiendien.composeapp.generated.resources.ic_shop
import org.jetbrains.compose.resources.painterResource
import com.vf5dev.apptinhoadondien.domain.calculation.ElectricityCalculator
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.domain.model.KetQuaTinh
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.components.TierBreakdownCard
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricIndigo
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricYellow
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculateScreen(
    initialLoaiKhachHang: LoaiKhachHang = LoaiKhachHang.SHBT,
    onNavigateBack: () -> Unit,
    onNavigateToAnalysis: (KetQuaTinh) -> Unit
) {
    var loaiKhachHang by remember { mutableStateOf(initialLoaiKhachHang) }
    var heThongGia by remember { mutableStateOf(HeThongGia.EVN_5_BAC) }

    // Chế độ nhập: 0 = Nhập chỉ số cũ/mới, 1 = Nhập sản lượng trực tiếp
    var inputMode by remember { mutableStateOf(0) }

    var cscText by remember { mutableStateOf("") }
    var csmText by remember { mutableStateOf("") }
    var sanLuongText by remember { mutableStateOf("150") }

    var soHoText by remember { mutableStateOf("1") }
    var hsNhanText by remember { mutableStateOf("1") }
    var soNgaySdText by remember { mutableStateOf("30") }
    var vatRate by remember { mutableStateOf(0.08) } // 8% hoặc 10%

    // Đổi giá trong kỳ
    var isDoiGia by remember { mutableStateOf(false) }

    var ketQuaTinh by remember {
        mutableStateOf<KetQuaTinh?>(
            ElectricityCalculator.tinhSinhHoatBacThang(
                sanLuong = 150,
                heThongGia = HeThongGia.EVN_5_BAC,
                vatRate = 0.08
            )
        )
    }

    fun thucHienTinh() {
        val hsNhan = hsNhanText.toIntOrNull() ?: 1
        val sl: Int = if (inputMode == 0) {
            val csc = cscText.toDoubleOrNull() ?: 0.0
            val csm = csmText.toDoubleOrNull() ?: 0.0
            ElectricityCalculator.tinhSanLuong(csc, csm, hsNhan)
        } else {
            sanLuongText.toIntOrNull() ?: 0
        }

        val soHo = soHoText.toDoubleOrNull() ?: 1.0
        val soNgay = soNgaySdText.toIntOrNull() ?: 30

        val kq = when (loaiKhachHang) {
            LoaiKhachHang.SHBT -> ElectricityCalculator.tinhSinhHoatBacThang(
                sanLuong = sl,
                soHo = soHo,
                soNgaySd = soNgay,
                heThongGia = heThongGia,
                vatRate = vatRate
            )
            LoaiKhachHang.NHATRO -> ElectricityCalculator.tinhNhaTro(
                sanLuong = sl,
                soHo = soHo,
                dungDonGiaCoDinh = (soHo <= 1.0),
                heThongGia = heThongGia,
                vatRate = vatRate
            )
            LoaiKhachHang.KINHDOANH -> ElectricityCalculator.tinhKinhDoanh(
                sanLuong = sl,
                vatRate = vatRate
            )
        }
        ketQuaTinh = kq
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = when (loaiKhachHang) {
                    LoaiKhachHang.SHBT -> "Tính Tiền Điện Sinh Hoạt"
                    LoaiKhachHang.NHATRO -> "Tính Tiền Điện Nhà Trọ"
                    LoaiKhachHang.KINHDOANH -> "Tính Tiền Điện Kinh Doanh"
                },
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Tab chuyển đổi loại khách hàng
            TabRow(
                selectedTabIndex = loaiKhachHang.ordinal,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                LoaiKhachHang.entries.forEach { loai ->
                    Tab(
                        selected = loaiKhachHang == loai,
                        onClick = {
                            loaiKhachHang = loai
                            thucHienTinh()
                        },
                        icon = {
                            val res = when (loai) {
                                LoaiKhachHang.SHBT -> Res.drawable.ic_light_96
                                LoaiKhachHang.NHATRO -> Res.drawable.ic_motel_96
                                LoaiKhachHang.KINHDOANH -> Res.drawable.ic_shop
                            }
                            Image(
                                painter = painterResource(res),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        text = {
                            Text(
                                text = loai.ten,
                                fontWeight = if (loaiKhachHang == loai) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val isDark = MaterialTheme.colorScheme.surface == DarkCard
            val chipColors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                labelColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.White
            )

            // Card Thiết lập tham số
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Chọn biểu giá 5 bậc hay 6 bậc (chỉ cho SHBT và Nhà Trọ)
                    if (loaiKhachHang == LoaiKhachHang.SHBT || loaiKhachHang == LoaiKhachHang.NHATRO) {
                        Text(
                            text = "Hệ thống biểu giá EVN:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = heThongGia == HeThongGia.EVN_5_BAC,
                                onClick = {
                                    heThongGia = HeThongGia.EVN_5_BAC
                                    thucHienTinh()
                                },
                                label = { Text("5 Bậc mới (QĐ 2892)", color = if (isDark) Color.White else Color.Unspecified) },
                                colors = chipColors
                            )
                            FilterChip(
                                selected = heThongGia == HeThongGia.EVN_6_BAC,
                                onClick = {
                                    heThongGia = HeThongGia.EVN_6_BAC
                                    thucHienTinh()
                                },
                                label = { Text("6 Bậc cũ (QĐ 2699)", color = if (isDark) Color.White else Color.Unspecified) },
                                colors = chipColors
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Chế độ nhập: Chỉ số hoặc Sản lượng
                    Text(
                        text = "Phương thức nhập:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = inputMode == 0,
                            onClick = { inputMode = 0 },
                            label = { Text("Nhập chỉ số cũ / mới", color = if (isDark) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = inputMode == 1,
                            onClick = { inputMode = 1 },
                            label = { Text("Nhập thẳng số kWh", color = if (isDark) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (inputMode == 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = cscText,
                                onValueChange = {
                                    cscText = it
                                    thucHienTinh()
                                },
                                label = { Text("Chỉ số cũ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = csmText,
                                onValueChange = {
                                    csmText = it
                                    thucHienTinh()
                                },
                                label = { Text("Chỉ số mới") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = sanLuongText,
                            onValueChange = {
                                sanLuongText = it
                                thucHienTinh()
                            },
                            label = { Text("Sản lượng tiêu thụ (kWh)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Các thông số phụ: Số hộ, Số ngày, Thuế VAT
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (loaiKhachHang != LoaiKhachHang.KINHDOANH) {
                            OutlinedTextField(
                                value = soHoText,
                                onValueChange = {
                                    soHoText = it
                                    thucHienTinh()
                                },
                                label = { Text("Số hộ dùng chung") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = soNgaySdText,
                            onValueChange = {
                                soNgaySdText = it
                                thucHienTinh()
                            },
                            label = { Text("Số ngày sử dụng") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Lựa chọn VAT
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Thuế VAT:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FilterChip(
                            selected = vatRate == 0.08,
                            onClick = {
                                vatRate = 0.08
                                thucHienTinh()
                            },
                            label = { Text("8%", color = if (isDark) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = vatRate == 0.10,
                            onClick = {
                                vatRate = 0.10
                                thucHienTinh()
                            },
                            label = { Text("10%", color = if (isDark) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nút bấm Tính lại & Phân tích
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { thucHienTinh() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("TÍNH LẠI", fontWeight = FontWeight.Bold)
                }

                ketQuaTinh?.let { kq ->
                    OutlinedButton(
                        onClick = { onNavigateToAnalysis(kq) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("PHÂN TÍCH AI", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hiển thị Card chi tiết bậc thang
            ketQuaTinh?.let { kq ->
                TierBreakdownCard(
                    ketQua = kq,
                    title = "Bảng kê chi tiết tiền điện (${kq.sanLuongTong} kWh)"
                )
            }
        }
    }
}
