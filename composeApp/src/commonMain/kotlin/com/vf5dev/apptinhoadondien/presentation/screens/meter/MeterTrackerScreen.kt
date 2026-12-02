package com.vf5dev.apptinhoadondien.presentation.screens.meter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.vf5dev.apptinhoadondien.data.repository.MeterTrackingRepository
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.MeterGroupType
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.Room
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.components.MonthlyComparisonBarChart
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier3Amber
import com.vf5dev.apptinhoadondien.presentation.theme.Tier5Red
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils

@Composable
fun MeterTrackerScreen(
    onNavigateBack: () -> Unit
) {
    val repository = remember { MeterTrackingRepository() }

    // Quản lý trạng thái
    var meterGroup by remember { mutableStateOf(repository.getMeterGroup()) }
    var rooms by remember { mutableStateOf(repository.getRooms()) }
    var selectedMonth by remember { mutableStateOf(11) }
    var selectedYear by remember { mutableStateOf(2026) }
    var allReadings by remember { mutableStateOf(repository.getAllReadings()) }

    // Tabs: 0 = "Danh sách phòng", 1 = "Biểu đồ so sánh"
    var activeTab by remember { mutableStateOf(0) }

    // Dialog ghi số
    var showRecordDialogForRoom by remember { mutableStateOf<Room?>(null) }
    // Dialog cài đặt đơn giá / thêm phòng
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAddRoomDialog by remember { mutableStateOf(false) }

    fun refreshData() {
        meterGroup = repository.getMeterGroup()
        rooms = repository.getRooms()
        allReadings = repository.getAllReadings()
    }

    val readingsThisCycle = allReadings.filter { it.month == selectedMonth && it.year == selectedYear }
    val totalKwhThisCycle = readingsThisCycle.sumOf { it.consumptionKwh }
    val totalMoneyThisCycle = readingsThisCycle.sumOf { it.totalAmount }
    val paidCount = readingsThisCycle.count { it.isPaid }

    val isDark = MaterialTheme.colorScheme.surface == DarkCard

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Ghi Chỉ Số & Quản Lý Điện",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (activeTab == 0 && meterGroup.type == MeterGroupType.RENTAL) {
                FloatingActionButton(
                    onClick = { showAddRoomDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm phòng")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Thanh chuyển đổi Chế độ (Nhà trọ / Gia đình) & Chu kỳ Tháng
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Chuyển đổi mô hình quản lý
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = meterGroup.type == MeterGroupType.RENTAL,
                                onClick = {
                                    val updated = meterGroup.copy(type = MeterGroupType.RENTAL)
                                    repository.saveMeterGroup(updated)
                                    meterGroup = updated
                                },
                                label = {
                                    Text(
                                        "Nhà trọ / Cho thuê",
                                        color = if (isDark) Color.White else Color.Unspecified
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = meterGroup.type == MeterGroupType.HOUSEHOLD,
                                onClick = {
                                    val updated = meterGroup.copy(type = MeterGroupType.HOUSEHOLD)
                                    repository.saveMeterGroup(updated)
                                    meterGroup = updated
                                },
                                label = {
                                    Text(
                                        "Hộ gia đình",
                                        color = if (isDark) Color.White else Color.Unspecified
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        IconButton(onClick = { showSettingsDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Cài đặt đơn giá",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Chọn chu kỳ tháng (T9, T10, T11)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kỳ hóa đơn:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(9, 10, 11).forEach { m ->
                                val isSelected = selectedMonth == m
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { selectedMonth = m }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Tháng $m",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Thẻ Hero Tổng kết chu kỳ tháng
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TỔNG SẢN LƯỢNG THÁNG $selectedMonth",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${NumberFormatUtils.formatDecimal(totalKwhThisCycle, 1)} kWh",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Đơn giá áp dụng: ${NumberFormatUtils.formatVnd(meterGroup.defaultUnitPrice)} đ/kWh",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${NumberFormatUtils.formatVnd(totalMoneyThisCycle)} đ",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (paidCount == rooms.size && rooms.isNotEmpty()) Tier1Green.copy(alpha = 0.15f)
                                    else Tier3Amber.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Đã thu $paidCount/${rooms.size} phòng",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (paidCount == rooms.size && rooms.isNotEmpty()) Tier1Green else Tier3Amber
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tab chuyển đổi: "Danh sách phòng" vs "Biểu đồ so sánh"
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Danh Sách Phòng (${rooms.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Biểu Đồ So Sánh Các Tháng", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nội dung theo Tab
            if (activeTab == 0) {
                // TAB 0: DANH SÁCH PHÒNG
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rooms) { room ->
                        val reading = readingsThisCycle.find { it.roomId == room.id }
                        val prevReading = repository.getLatestPreviousReading(room.id, selectedMonth, selectedYear)
                        val effectivePrice = room.getEffectivePrice(meterGroup.defaultUnitPrice)

                        RoomMeterCard(
                            room = room,
                            reading = reading,
                            previousReading = prevReading,
                            effectivePrice = effectivePrice,
                            onRecordClick = { showRecordDialogForRoom = room },
                            onTogglePaid = { readingId ->
                                repository.togglePaidStatus(readingId)
                                refreshData()
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            } else {
                // TAB 1: BIỂU ĐỒ CỘT SO SÁNH
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    val comparisonData = repository.getComparisonData(roomId = null, monthsCount = 6)
                    MonthlyComparisonBarChart(
                        items = comparisonData,
                        title = "Sản lượng toàn khu qua các tháng"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Gợi ý tóm tắt xu hướng
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "📊 Nhận định biến động tiêu thụ:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Tháng 11 tổng sản lượng đạt ${totalKwhThisCycle.toInt()} kWh (tăng nhẹ so với tháng 10 do nhu cầu sử dụng máy sưởi/bình nóng lạnh).\n• Phòng 201 tiêu thụ cao nhất khu trọ (${readingsThisCycle.find { it.roomId == "room_201" }?.consumptionKwh?.toInt() ?: 0} kWh).\n• Các phòng đều có số liệu đối chiếu tự động, giúp chủ trọ giải thích minh bạch khi xuất hóa đơn.",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG GHI CHỈ SỐ ĐIỆN CHO PHÒNG ---
    showRecordDialogForRoom?.let { room ->
        val currentReading = readingsThisCycle.find { it.roomId == room.id }
        val prevReading = repository.getLatestPreviousReading(room.id, selectedMonth, selectedYear)
        val defaultOld = currentReading?.oldIndex ?: prevReading?.newIndex ?: room.initialMeterValue
        val effectivePrice = room.getEffectivePrice(meterGroup.defaultUnitPrice)

        RecordMeterDialog(
            room = room,
            month = selectedMonth,
            year = selectedYear,
            initialOldIndex = defaultOld,
            initialNewIndex = currentReading?.newIndex ?: defaultOld,
            unitPrice = effectivePrice,
            initialNote = currentReading?.note ?: "",
            onDismiss = { showRecordDialogForRoom = null },
            onSave = { oldIdx, newIdx, note ->
                val consumption = (newIdx - oldIdx).coerceAtLeast(0.0)
                val totalMoney = consumption * effectivePrice
                val newRecord = MonthlyReading(
                    id = currentReading?.id ?: "read_${room.id}_${selectedMonth}_${selectedYear}",
                    roomId = room.id,
                    month = selectedMonth,
                    year = selectedYear,
                    oldIndex = oldIdx,
                    newIndex = newIdx,
                    consumptionKwh = consumption,
                    unitPrice = effectivePrice,
                    totalAmount = totalMoney,
                    isPaid = currentReading?.isPaid ?: false,
                    recordedAt = 0L,
                    note = note
                )
                repository.saveReading(newRecord)
                refreshData()
                showRecordDialogForRoom = null
            }
        )
    }

    // --- DIALOG CÀI ĐẶT ĐƠN GIÁ CHỦ TRỌ ---
    if (showSettingsDialog) {
        var priceText by remember { mutableStateOf(meterGroup.defaultUnitPrice.toInt().toString()) }
        var groupNameText by remember { mutableStateOf(meterGroup.name) }
        var billingDayText by remember { mutableStateOf(meterGroup.billingDay.toString()) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Cài Đặt Đơn Giá & Khu Trọ", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = groupNameText,
                        onValueChange = { groupNameText = it },
                        label = { Text("Tên khu trọ / Hộ gia đình") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Đơn giá điện chung (đ/kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        supportingText = { Text("Ví dụ: 3500 hoặc 4000 đ/kWh do chủ nhà quy định") }
                    )
                    OutlinedTextField(
                        value = billingDayText,
                        onValueChange = { billingDayText = it },
                        label = { Text("Ngày chốt số hàng tháng (1 - 31)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newPrice = priceText.toDoubleOrNull() ?: meterGroup.defaultUnitPrice
                        val newDay = billingDayText.toIntOrNull() ?: meterGroup.billingDay
                        val updated = meterGroup.copy(
                            name = groupNameText.ifBlank { meterGroup.name },
                            defaultUnitPrice = newPrice,
                            billingDay = newDay
                        )
                        repository.saveMeterGroup(updated)
                        refreshData()
                        showSettingsDialog = false
                    }
                ) {
                    Text("LƯU CÀI ĐẶT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("HỦY")
                }
            }
        )
    }

    // --- DIALOG THÊM PHÒNG TRỌ MỚI ---
    if (showAddRoomDialog) {
        var roomNumberText by remember { mutableStateOf("") }
        var tenantNameText by remember { mutableStateOf("") }
        var phoneText by remember { mutableStateOf("") }
        var initialMeterText by remember { mutableStateOf("0") }
        var customPriceText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddRoomDialog = false },
            title = { Text("Thêm Phòng Trọ Mới", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = roomNumberText,
                        onValueChange = { roomNumberText = it },
                        label = { Text("Số phòng (VD: Phòng 103)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tenantNameText,
                        onValueChange = { tenantNameText = it },
                        label = { Text("Tên người thuê") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("Số điện thoại liên hệ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = initialMeterText,
                        onValueChange = { initialMeterText = it },
                        label = { Text("Chỉ số công tơ ban đầu (kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customPriceText,
                        onValueChange = { customPriceText = it },
                        label = { Text("Đơn giá riêng (để trống nếu dùng giá chung)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (roomNumberText.isNotBlank()) {
                            val newRoom = Room(
                                id = "room_${System.currentTimeMillis()}",
                                groupId = meterGroup.id,
                                roomNumber = roomNumberText.trim(),
                                tenantName = tenantNameText.trim(),
                                phoneNumber = phoneText.trim(),
                                initialMeterValue = initialMeterText.toDoubleOrNull() ?: 0.0,
                                customPrice = customPriceText.toDoubleOrNull()
                            )
                            repository.saveRoom(newRoom)
                            refreshData()
                            showAddRoomDialog = false
                        }
                    }
                ) {
                    Text("THÊM PHÒNG")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRoomDialog = false }) {
                    Text("HỦY")
                }
            }
        )
    }
}

@Composable
fun RoomMeterCard(
    room: Room,
    reading: MonthlyReading?,
    previousReading: MonthlyReading?,
    effectivePrice: Double,
    onRecordClick: () -> Unit,
    onTogglePaid: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header phòng: Tên phòng & Trạng thái thanh toán
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = room.roomNumber.replace("Phòng", "").trim().take(3),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = room.roomNumber,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (room.tenantName.isNotBlank()) "Thuê: ${room.tenantName}" else "Chưa có người thuê",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Trạng thái thu tiền
                if (reading != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (reading.isPaid) Tier1Green.copy(alpha = 0.15f)
                                else Tier5Red.copy(alpha = 0.15f)
                            )
                            .clickable { onTogglePaid(reading.id) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (reading.isPaid) Tier1Green else Tier5Red,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (reading.isPaid) "ĐÃ THU" else "CHƯA THU",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (reading.isPaid) Tier1Green else Tier5Red
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )

            // Dữ liệu chỉ số & sản lượng
            if (reading != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Chỉ số: ${reading.oldIndex.toInt()} ➔ ${reading.newIndex.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Đơn giá: ${NumberFormatUtils.formatVnd(reading.unitPrice)} đ/kWh",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${NumberFormatUtils.formatDecimal(reading.consumptionKwh, 1)} kWh",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "= ${NumberFormatUtils.formatVnd(reading.totalAmount)} đ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Đối chiếu với tháng trước
                if (previousReading != null && previousReading.consumptionKwh > 0) {
                    val diff = reading.consumptionKwh - previousReading.consumptionKwh
                    val percent = (diff / previousReading.consumptionKwh) * 100.0
                    val isIncrease = diff > 0
                    val sign = if (isIncrease) "+" else ""

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Đối chiếu kỳ trước: Tháng trước dùng ${previousReading.consumptionKwh.toInt()} kWh ($sign${percent.toInt()}%)",
                            fontSize = 11.sp,
                            color = if (isIncrease) Tier5Red else Tier1Green,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onRecordClick) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SỬA CHỈ SỐ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Chưa ghi số cho kỳ này
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val prevStr = previousReading?.newIndex?.let { "Kỳ trước: ${it.toInt()} kWh" } ?: "Chưa có kỳ trước"
                        Text(
                            text = "Chưa ghi số tháng này",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = prevStr,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    Button(
                        onClick = onRecordClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("NHẬP SỐ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RecordMeterDialog(
    room: Room,
    month: Int,
    year: Int,
    initialOldIndex: Double,
    initialNewIndex: Double,
    unitPrice: Double,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (oldIdx: Double, newIdx: Double, note: String) -> Unit
) {
    var oldIndexText by remember { mutableStateOf(initialOldIndex.toInt().toString()) }
    var newIndexText by remember {
        mutableStateOf(if (initialNewIndex > initialOldIndex) initialNewIndex.toInt().toString() else "")
    }
    var noteText by remember { mutableStateOf(initialNote) }

    val oldVal = oldIndexText.toDoubleOrNull() ?: 0.0
    val newVal = newIndexText.toDoubleOrNull() ?: 0.0
    val consumption = (newVal - oldVal).coerceAtLeast(0.0)
    val totalAmount = consumption * unitPrice
    val isError = newVal > 0 && newVal < oldVal

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Ghi Số Điện: ${room.roomNumber}", fontWeight = FontWeight.Bold)
                Text(
                    text = "Kỳ tháng $month/$year • Đơn giá: ${NumberFormatUtils.formatVnd(unitPrice)} đ/kWh",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Chỉ số cũ (Tự động kế thừa từ số mới tháng trước)
                OutlinedTextField(
                    value = oldIndexText,
                    onValueChange = { oldIndexText = it },
                    label = { Text("Chỉ số cũ (Tự động điền)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Chỉ số mới (Người dùng nhập)
                OutlinedTextField(
                    value = newIndexText,
                    onValueChange = { newIndexText = it },
                    label = { Text("Chỉ số mới trên công tơ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = isError,
                    supportingText = {
                        if (isError) {
                            Text("⚠️ Chỉ số mới không được nhỏ hơn chỉ số cũ!", color = Tier5Red)
                        }
                    }
                )

                // Khối tính toán xem trước tức thời (Live Preview)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sản lượng tiêu thụ:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${NumberFormatUtils.formatDecimal(consumption, 1)} kWh",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Thành tiền điện:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${NumberFormatUtils.formatVnd(totalAmount)} đ",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Ghi chú (Tùy chọn)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newVal >= oldVal) {
                        onSave(oldVal, newVal, noteText.trim())
                    }
                },
                enabled = !isError && newIndexText.isNotBlank()
            ) {
                Text("LƯU KẾT QUẢ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("HỦY")
            }
        }
    )
}
