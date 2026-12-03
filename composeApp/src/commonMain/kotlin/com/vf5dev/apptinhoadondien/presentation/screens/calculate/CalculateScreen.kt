package com.vf5dev.apptinhoadondien.presentation.screens.calculate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.vf5dev.apptinhoadondien.data.repository.CalculationHistoryRepository
import com.vf5dev.apptinhoadondien.domain.calculation.ElectricityCalculator
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.domain.model.KetQuaTinh
import com.vf5dev.apptinhoadondien.domain.model.KhachHang
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.components.TierBreakdownCard
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier5Red
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import org.jetbrains.compose.resources.painterResource

@Composable
fun CalculateScreen(
    initialLoaiKhachHang: LoaiKhachHang = LoaiKhachHang.SHBT,
    onNavigateBack: () -> Unit,
    onNavigateToAnalysis: (KetQuaTinh) -> Unit
) {
    val historyRepository = remember { CalculationHistoryRepository() }

    var loaiKhachHang by remember { mutableStateOf(initialLoaiKhachHang) }
    var heThongGia by remember { mutableStateOf(HeThongGia.EVN_5_BAC) }

    // Chế độ nhập: 0 = Nhập chỉ số cũ/mới, 1 = Nhập thẳng số kWh
    var inputMode by remember { mutableStateOf(0) }

    // Điền sẵn ví dụ đồng bộ 1200 -> 1350 = 150 kWh để người lớn tuổi nhìn hiểu ngay
    var cscText by remember { mutableStateOf("1200") }
    var csmText by remember { mutableStateOf("1350") }
    var allowMeterRollover by remember { mutableStateOf(false) }
    var sanLuongText by remember { mutableStateOf("150") }

    var soHoText by remember { mutableStateOf("1") }
    var soNgaySdText by remember { mutableStateOf("30") }
    var vatRate by remember { mutableStateOf(0.08) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var savedBannerMessage by remember { mutableStateOf<String?>(null) }

    fun tinhKetQuaHienTai(
        targetLoai: LoaiKhachHang = loaiKhachHang,
        targetGia: HeThongGia = heThongGia,
        targetMode: Int = inputMode,
        targetCsc: String = cscText,
        targetCsm: String = csmText,
        targetRollover: Boolean = allowMeterRollover,
        targetSl: String = sanLuongText,
        targetSoHo: String = soHoText,
        targetSoNgay: String = soNgaySdText,
        targetVat: Double = vatRate
    ): Pair<KetQuaTinh?, String?> {
        val sl: Int = if (targetMode == 0) {
            val csc = targetCsc.toDoubleOrNull()
            val csm = targetCsm.toDoubleOrNull()
            if (csc == null || csm == null) {
                return null to "Vui lòng nhập đầy đủ cả Chỉ số cũ và Chỉ số mới."
            }
            if (csm < csc && !targetRollover) {
                return null to "⚠️ Chỉ số mới (${targetCsm}) đang nhỏ hơn chỉ số cũ (${targetCsc}). Vui lòng kiểm tra lại số gõ!"
            }
            ElectricityCalculator.tinhSanLuong(csc, csm, hsNhan = 1)
        } else {
            val direct = targetSl.toIntOrNull()
            if (direct == null) {
                return null to "Vui lòng nhập số điện (kWh) cần tính."
            }
            direct.coerceAtLeast(0)
        }

        val soHo = (targetSoHo.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
        val soNgay = (targetSoNgay.toIntOrNull() ?: 30).coerceAtLeast(1)

        val kq = when (targetLoai) {
            LoaiKhachHang.SHBT -> ElectricityCalculator.tinhSinhHoatBacThang(
                sanLuong = sl,
                soHo = soHo,
                soNgaySd = soNgay,
                heThongGia = targetGia,
                vatRate = targetVat
            )
            LoaiKhachHang.NHATRO -> ElectricityCalculator.tinhNhaTro(
                sanLuong = sl,
                soHo = soHo,
                dungDonGiaCoDinh = (soHo <= 1.0),
                heThongGia = targetGia,
                vatRate = targetVat
            )
            LoaiKhachHang.KINHDOANH -> ElectricityCalculator.tinhKinhDoanh(
                sanLuong = sl,
                vatRate = targetVat
            )
        }
        return kq to null
    }

    val (ketQuaTinh, inputWarning) = tinhKetQuaHienTai()

    Scaffold(
        topBar = {
            AppTopBar(
                title = when (loaiKhachHang) {
                    LoaiKhachHang.SHBT -> "Tính Điện Sinh Hoạt"
                    LoaiKhachHang.NHATRO -> "Tính Điện Nhà Trọ"
                    LoaiKhachHang.KINHDOANH -> "Tính Điện Kinh Doanh"
                },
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
                            savedBannerMessage = null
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
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        text = {
                            Text(
                                text = loai.ten,
                                fontWeight = if (loaiKhachHang == loai) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val isDark = MaterialTheme.colorScheme.surface == DarkCard
            val chipColors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
                    if (loaiKhachHang == LoaiKhachHang.SHBT || loaiKhachHang == LoaiKhachHang.NHATRO) {
                        Text(
                            text = "Chọn bảng giá điện EVN:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = heThongGia == HeThongGia.EVN_5_BAC,
                                onClick = { heThongGia = HeThongGia.EVN_5_BAC },
                                label = { Text("5 Bậc mới (QĐ 2892)", fontSize = 13.sp, color = if (isDark || heThongGia == HeThongGia.EVN_5_BAC) Color.White else Color.Unspecified) },
                                colors = chipColors
                            )
                            FilterChip(
                                selected = heThongGia == HeThongGia.EVN_6_BAC,
                                onClick = { heThongGia = HeThongGia.EVN_6_BAC },
                                label = { Text("6 Bậc cũ", fontSize = 13.sp, color = if (isDark || heThongGia == HeThongGia.EVN_6_BAC) Color.White else Color.Unspecified) },
                                colors = chipColors
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cách nhập số điện:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (inputMode == 0 && (cscText.isNotBlank() || csmText.isNotBlank())) {
                            Text(
                                text = "Xóa trắng để nhập mới",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    cscText = ""
                                    csmText = ""
                                    savedBannerMessage = null
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = inputMode == 0,
                            onClick = { inputMode = 0 },
                            label = { Text("Nhập chỉ số cũ / mới", fontSize = 13.sp, color = if (isDark || inputMode == 0) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = inputMode == 1,
                            onClick = { inputMode = 1 },
                            label = { Text("Nhập thẳng số kWh", fontSize = 13.sp, color = if (isDark || inputMode == 1) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (inputMode == 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = cscText,
                                onValueChange = {
                                    cscText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    savedBannerMessage = null
                                },
                                label = { Text("Chỉ số cũ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = csmText,
                                onValueChange = {
                                    csmText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    savedBannerMessage = null
                                },
                                label = { Text("Chỉ số mới") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        val cscVal = cscText.toDoubleOrNull()
                        val csmVal = csmText.toDoubleOrNull()
                        if (cscVal != null && csmVal != null && csmVal < cscVal) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { allowMeterRollover = !allowMeterRollover }
                            ) {
                                Checkbox(
                                    checked = allowMeterRollover,
                                    onCheckedChange = { allowMeterRollover = it }
                                )
                                Text(
                                    text = "Đồng hồ công tơ quay vòng qua mốc 0",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = sanLuongText,
                            onValueChange = {
                                sanLuongText = it.filter { ch -> ch.isDigit() }
                                savedBannerMessage = null
                            },
                            label = { Text("Tổng số điện tiêu thụ (kWh)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (loaiKhachHang != LoaiKhachHang.KINHDOANH) {
                            OutlinedTextField(
                                value = soHoText,
                                onValueChange = { soHoText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Số hộ dùng chung") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = soNgaySdText,
                            onValueChange = { soNgaySdText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Số ngày sử dụng") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Thuế VAT:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FilterChip(
                            selected = vatRate == 0.08,
                            onClick = { vatRate = 0.08 },
                            label = { Text("8%", fontSize = 13.sp, color = if (isDark || vatRate == 0.08) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = vatRate == 0.10,
                            onClick = { vatRate = 0.10 },
                            label = { Text("10%", fontSize = 13.sp, color = if (isDark || vatRate == 0.10) Color.White else Color.Unspecified) },
                            colors = chipColors
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Thông báo hướng dẫn hoặc cảnh báo khi chưa nhập đủ chỉ số
            if (inputWarning != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Tier5Red.copy(alpha = 0.12f))
                        .border(1.dp, Tier5Red.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = inputWarning,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Tier5Red
                    )
                }
            }

            // Thông báo đã lưu thành công
            savedBannerMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Tier1Green.copy(alpha = 0.14f))
                        .border(1.dp, Tier1Green.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Tier1Green, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = msg, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Tier1Green)
                    }
                }
            }

            // Hiển thị kết quả & các nút Lưu lịch sử / Phân tích AI
            ketQuaTinh?.let { kq ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("💾 LƯU HÓA ĐƠN", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { onNavigateToAnalysis(kq) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("LỜI KHUYÊN AI", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                TierBreakdownCard(
                    ketQua = kq,
                    title = "Kết quả chi tiết (${NumberFormatUtils.formatVnd(kq.sanLuongTong.toDouble())} kWh)"
                )
            }
        }
    }

    // Hộp thoại lưu hóa đơn vào Lịch sử máy
    if (showSaveDialog && ketQuaTinh != null) {
        var titleInput by remember {
            mutableStateOf("Tiền điện ${loaiKhachHang.ten.lowercase()} (${ketQuaTinh.sanLuongTong} kWh)")
        }
        var noteInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Lưu Hóa Đơn Vào Máy", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Tên hóa đơn gợi nhớ") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Ghi chú (VD: Tháng 12/2026)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val record = KhachHang(
                            tenKhachHang = titleInput.trim().ifBlank { "Hóa đơn ${loaiKhachHang.ten}" },
                            loaiKhang = loaiKhachHang.code,
                            soHo = ketQuaTinh.soHo,
                            chiSoCu = cscText.toDoubleOrNull() ?: 0.0,
                            chiSoMoi = csmText.toDoubleOrNull() ?: 0.0,
                            sanLuong = ketQuaTinh.sanLuongTong,
                            soNgay = ketQuaTinh.soNgaySd,
                            tongTien = ketQuaTinh.tongTienCoThue,
                            thueVat = ketQuaTinh.thueVat,
                            vatRate = ketQuaTinh.vatRate,
                            ghiChu = noteInput.trim()
                        )
                        historyRepository.addRecord(record)
                        showSaveDialog = false
                        savedBannerMessage = "Đã lưu '${record.tenKhachHang}' vào mục Lịch sử!"
                    }
                ) {
                    Text("LƯU LẠI", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("HỦY")
                }
            }
        )
    }
}
