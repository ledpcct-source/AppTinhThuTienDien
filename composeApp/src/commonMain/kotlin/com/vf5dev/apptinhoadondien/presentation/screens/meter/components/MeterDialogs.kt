package com.vf5dev.apptinhoadondien.presentation.screens.meter.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vf5dev.apptinhoadondien.domain.calculation.UtilityBillingCalculator
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.Room
import com.vf5dev.apptinhoadondien.domain.model.WaterBillingMode
import com.vf5dev.apptinhoadondien.domain.model.WifiBillingMode
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier5Red
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import kotlinx.datetime.Clock

/**
 * 1. HỘP THOẠI THIẾT LẬP GIÁ CỐ ĐỊNH ĐIỆN - NƯỚC - DỊCH VỤ & THÔNG TIN CHỦ TRỌ
 */
@Composable
fun FixedPriceSettingsDialog(
    meterGroup: MeterGroup,
    onDismiss: () -> Unit,
    onSave: (MeterGroup) -> Unit
) {
    var nameText by remember { mutableStateOf(meterGroup.name) }
    var electricPriceText by remember { mutableStateOf(meterGroup.defaultUnitPrice.toLong().toString()) }
    var waterBillingMode by remember { mutableStateOf(meterGroup.waterBillingMode) }
    var waterPriceText by remember { mutableStateOf(meterGroup.defaultWaterPrice.toLong().toString()) }
    var waterPerPersonText by remember { mutableStateOf(meterGroup.defaultWaterPricePerPerson.toLong().toString()) }
    var defaultRentText by remember {
        mutableStateOf(if (meterGroup.defaultRoomRent > 0) meterGroup.defaultRoomRent.toLong().toString() else "0")
    }
    var wifiBillingMode by remember { mutableStateOf(meterGroup.wifiBillingMode) }
    var defaultWifiText by remember {
        mutableStateOf(if (meterGroup.defaultWifiFee > 0) meterGroup.defaultWifiFee.toLong().toString() else "0")
    }
    var wifiPerPersonText by remember { mutableStateOf(meterGroup.defaultWifiFeePerPerson.toLong().toString()) }
    var defaultTrashText by remember {
        mutableStateOf(if (meterGroup.defaultTrashFee > 0) meterGroup.defaultTrashFee.toLong().toString() else "0")
    }
    var billingDayText by remember { mutableStateOf(meterGroup.billingDay.toString()) }
    var bankNameText by remember { mutableStateOf(meterGroup.bankName) }
    var bankAccountText by remember { mutableStateOf(meterGroup.bankAccountNumber) }
    var bankHolderText by remember { mutableStateOf(meterGroup.bankAccountHolder) }
    var landlordPhoneText by remember { mutableStateOf(meterGroup.landlordPhone) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Thiết Lập Giá Cố Định & Nhà Trọ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Công thức: Thành tiền = Đơn giá × (Chỉ số mới - Chỉ số cũ)",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val settingsScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .smartphoneSwipeScroll(settingsScrollState)
                        .verticalScroll(settingsScrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Nhóm 1: Giá cố định Điện & Nước
                    SectionLabel("⚡💧 ĐƠN GIÁ ĐIỆN & NƯỚC MẶC ĐỊNH")

                    OutlinedTextField(
                        value = electricPriceText,
                        onValueChange = { electricPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Giá điện (đ/kWh)") },
                        supportingText = { CurrencyHintText(electricPriceText, "đ/kWh") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = "Cách tính tiền nước mặc định:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BillingModeSelector(
                        options = listOf(
                            WaterBillingMode.BY_METER to "Theo đồng hồ (m³)",
                            WaterBillingMode.PER_PERSON to "Theo người ở (đ/người)"
                        ),
                        selected = waterBillingMode,
                        onSelect = { waterBillingMode = it }
                    )

                    if (waterBillingMode == WaterBillingMode.BY_METER) {
                        OutlinedTextField(
                            value = waterPriceText,
                            onValueChange = { waterPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Giá nước theo đồng hồ (đ/m³)") },
                            supportingText = { CurrencyHintText(waterPriceText, "đ/m³") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        OutlinedTextField(
                            value = waterPerPersonText,
                            onValueChange = { waterPerPersonText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Giá nước khoán theo người (đ/người/tháng)") },
                            supportingText = { CurrencyHintText(waterPerPersonText, "đ/người/tháng") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Nhóm 2: Tiền phòng & Phí dịch vụ mặc định (Tùy chọn)
                    SectionLabel("🏠 TIỀN PHÒNG & DỊCH VỤ MẶC ĐỊNH (ĐỂ 0 NẾU KHÔNG THU)")

                    OutlinedTextField(
                        value = defaultRentText,
                        onValueChange = { defaultRentText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Tiền phòng mặc định (đ/tháng)") },
                        supportingText = { CurrencyHintText(defaultRentText, "đồng/tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = "Cách tính phí Wifi mặc định:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BillingModeSelector(
                        options = listOf(
                            WifiBillingMode.FIXED_PER_ROOM to "Cố định theo phòng",
                            WifiBillingMode.PER_PERSON to "Theo người ở (đ/người)"
                        ),
                        selected = wifiBillingMode,
                        onSelect = { wifiBillingMode = it }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (wifiBillingMode == WifiBillingMode.FIXED_PER_ROOM) {
                            OutlinedTextField(
                                value = defaultWifiText,
                                onValueChange = { defaultWifiText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Phí Wifi/phòng (đ)") },
                                supportingText = { CurrencyHintText(defaultWifiText, "đ/phòng") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        } else {
                            OutlinedTextField(
                                value = wifiPerPersonText,
                                onValueChange = { wifiPerPersonText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Phí Wifi/người (đ)") },
                                supportingText = { CurrencyHintText(wifiPerPersonText, "đ/người") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = defaultTrashText,
                            onValueChange = { defaultTrashText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Phí rác/vệ sinh (đ)") },
                            supportingText = { CurrencyHintText(defaultTrashText, "đ/tháng") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Nhóm 3: Thông tin khu trọ & Tài khoản nhận tiền in lên Bill
                    SectionLabel("🏦 THÔNG TIN NHÀ TRỌ & TÀI KHOẢN IN TRÊN BILL")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nameText,
                            onValueChange = { nameText = it },
                            label = { Text("Tên nhà trọ") },
                            modifier = Modifier.weight(1.6f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = billingDayText,
                            onValueChange = { billingDayText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Ngày chốt") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.9f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bankNameText,
                            onValueChange = { bankNameText = it },
                            label = { Text("Ngân hàng (VD: VCB)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = bankAccountText,
                            onValueChange = { bankAccountText = it },
                            label = { Text("Số tài khoản") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bankHolderText,
                            onValueChange = { bankHolderText = it },
                            label = { Text("Chủ tài khoản") },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = landlordPhoneText,
                            onValueChange = { landlordPhoneText = it },
                            label = { Text("SĐT chủ trọ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("HỦY")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val updated = meterGroup.copy(
                                name = nameText.trim().ifBlank { meterGroup.name },
                                defaultUnitPrice = electricPriceText.toDoubleOrNull() ?: meterGroup.defaultUnitPrice,
                                defaultWaterPrice = waterPriceText.toDoubleOrNull() ?: meterGroup.defaultWaterPrice,
                                waterBillingMode = waterBillingMode,
                                defaultWaterPricePerPerson = waterPerPersonText.toDoubleOrNull() ?: meterGroup.defaultWaterPricePerPerson,
                                defaultRoomRent = defaultRentText.toDoubleOrNull() ?: 0.0,
                                defaultWifiFee = defaultWifiText.toDoubleOrNull() ?: 0.0,
                                wifiBillingMode = wifiBillingMode,
                                defaultWifiFeePerPerson = wifiPerPersonText.toDoubleOrNull() ?: meterGroup.defaultWifiFeePerPerson,
                                defaultTrashFee = defaultTrashText.toDoubleOrNull() ?: 0.0,
                                billingDay = (billingDayText.toIntOrNull() ?: meterGroup.billingDay).coerceIn(1, 31),
                                bankName = bankNameText.trim(),
                                bankAccountNumber = bankAccountText.trim(),
                                bankAccountHolder = bankHolderText.trim().uppercase(),
                                landlordPhone = landlordPhoneText.trim()
                            )
                            onSave(updated)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("LƯU THIẾT LẬP GIÁ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * 2. HỘP THOẠI THÊM / SỬA PHÒNG TRỌ & THÔNG TIN NGƯỜI Ở
 */
@Composable
fun RoomFormDialog(
    existingRoom: Room? = null,
    meterGroup: MeterGroup,
    onDismiss: () -> Unit,
    onSave: (Room) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val isEditing = existingRoom != null

    var roomNumberText by remember { mutableStateOf(existingRoom?.roomNumber ?: "") }
    var tenantNameText by remember { mutableStateOf(existingRoom?.tenantName ?: "") }
    var phoneText by remember { mutableStateOf(existingRoom?.phoneNumber ?: "") }
    var occupantCount by remember { mutableStateOf(existingRoom?.occupantCount ?: 1) }

    var initialElectricText by remember {
        mutableStateOf((existingRoom?.initialMeterValue ?: 0.0).let {
            if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
        })
    }
    var initialWaterText by remember {
        mutableStateOf((existingRoom?.initialWaterMeterValue ?: 0.0).let {
            if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
        })
    }

    var roomRentText by remember {
        val initRent = existingRoom?.defaultRoomRent ?: meterGroup.defaultRoomRent
        mutableStateOf(if (initRent > 0) initRent.toLong().toString() else "0")
    }
    var wifiFeeText by remember {
        val initWifi = existingRoom?.defaultWifiFee ?: meterGroup.defaultWifiFee
        mutableStateOf(if (initWifi > 0) initWifi.toLong().toString() else "0")
    }
    var trashFeeText by remember {
        val initTrash = existingRoom?.defaultTrashFee ?: meterGroup.defaultTrashFee
        mutableStateOf(if (initTrash > 0) initTrash.toLong().toString() else "0")
    }

    var customElectricPriceText by remember {
        mutableStateOf(existingRoom?.customPrice?.toLong()?.toString() ?: "")
    }
    var customWaterPriceText by remember {
        mutableStateOf(existingRoom?.customWaterPrice?.toLong()?.toString() ?: "")
    }
    var waterBillingModeOverride by remember { mutableStateOf(existingRoom?.waterBillingMode) }
    var customWaterPerPersonText by remember {
        mutableStateOf(existingRoom?.customWaterPricePerPerson?.toLong()?.toString() ?: "")
    }
    var wifiBillingModeOverride by remember { mutableStateOf(existingRoom?.wifiBillingMode) }
    var customWifiPerPersonText by remember {
        mutableStateOf(existingRoom?.customWifiFeePerPerson?.toLong()?.toString() ?: "")
    }

    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "Chỉnh Sửa Phòng & Người Ở" else "Thêm Phòng Trọ Mới",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val settingsScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .smartphoneSwipeScroll(settingsScrollState)
                        .verticalScroll(settingsScrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel("🚪 THÔNG TIN PHÒNG & NGƯỜI Ở TRỌ")

                    OutlinedTextField(
                        value = roomNumberText,
                        onValueChange = { roomNumberText = it },
                        label = { Text("Số phòng * (VD: Phòng 103)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tenantNameText,
                        onValueChange = { tenantNameText = it },
                        label = { Text("Họ tên người ở đại diện") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = phoneText,
                            onValueChange = { phoneText = it },
                            label = { Text("Số điện thoại") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1.1f),
                            singleLine = true
                        )

                        // Bộ tăng giảm Số lượng người ở
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Số người ở",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StepperCircleButton("-") {
                                    if (occupantCount > 1) occupantCount--
                                }
                                Text(
                                    text = "$occupantCount",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StepperCircleButton("+") {
                                    occupantCount++
                                }
                            }
                        }
                    }

                    SectionLabel("🔢 CHỈ SỐ ĐỒNG HỒ BAN ĐẦU")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = initialElectricText,
                            onValueChange = { initialElectricText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Chỉ số Điện đầu (kWh)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = initialWaterText,
                            onValueChange = { initialWaterText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Chỉ số Nước đầu (m³)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    SectionLabel("🏠 TIỀN PHÒNG & DỊCH VỤ CỐ ĐỊNH PHÒNG (TÙY CHỌN)")

                    OutlinedTextField(
                        value = roomRentText,
                        onValueChange = { roomRentText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Tiền thuê phòng hàng tháng (đ)") },
                        supportingText = { CurrencyHintText(roomRentText, "đồng/tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if ((wifiBillingModeOverride ?: meterGroup.wifiBillingMode) == WifiBillingMode.FIXED_PER_ROOM) {
                            OutlinedTextField(
                                value = wifiFeeText,
                                onValueChange = { wifiFeeText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Phí Wifi/phòng (đ)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        } else {
                            OutlinedTextField(
                                value = customWifiPerPersonText,
                                onValueChange = { customWifiPerPersonText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Wifi/người (${meterGroup.defaultWifiFeePerPerson.toInt()})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = trashFeeText,
                            onValueChange = { trashFeeText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Phí rác (đ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Text(
                        text = "Cách tính Nước riêng cho phòng:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BillingModeSelector(
                        options = listOf(
                            null to "Theo khu trọ",
                            WaterBillingMode.BY_METER to "Đồng hồ (m³)",
                            WaterBillingMode.PER_PERSON to "Theo người"
                        ),
                        selected = waterBillingModeOverride,
                        onSelect = { waterBillingModeOverride = it }
                    )

                    Text(
                        text = "Cách tính Wifi riêng cho phòng:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BillingModeSelector(
                        options = listOf(
                            null to "Theo khu trọ",
                            WifiBillingMode.FIXED_PER_ROOM to "Theo phòng",
                            WifiBillingMode.PER_PERSON to "Theo người"
                        ),
                        selected = wifiBillingModeOverride,
                        onSelect = { wifiBillingModeOverride = it }
                    )

                    SectionLabel("⚙️ ĐƠN GIÁ RIÊNG (ĐỂ TRỐNG NẾU DÙNG GIÁ CHUNG)")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customElectricPriceText,
                            onValueChange = { customElectricPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Giá điện riêng (${meterGroup.defaultUnitPrice.toInt()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        if ((waterBillingModeOverride ?: meterGroup.waterBillingMode) == WaterBillingMode.BY_METER) {
                            OutlinedTextField(
                                value = customWaterPriceText,
                                onValueChange = { customWaterPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Giá nước/m³ (${meterGroup.defaultWaterPrice.toInt()})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        } else {
                            OutlinedTextField(
                                value = customWaterPerPersonText,
                                onValueChange = { customWaterPerPersonText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Nước/người (${meterGroup.defaultWaterPricePerPerson.toInt()})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }

                    if (existingRoom != null && onDelete != null) {
                        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                        if (!confirmDelete) {
                            OutlinedButton(
                                onClick = { confirmDelete = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Tier5Red),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Xóa phòng này khỏi danh sách", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Xác nhận xóa ${existingRoom.roomNumber}?",
                                    color = Tier5Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Row {
                                    TextButton(onClick = { confirmDelete = false }) {
                                        Text("Không")
                                    }
                                    Button(
                                        onClick = { onDelete(existingRoom.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Tier5Red)
                                    ) {
                                        Text("XÓA", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("HỦY")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (roomNumberText.isNotBlank()) {
                                val nowMillis = Clock.System.now().toEpochMilliseconds()
                                val room = Room(
                                    id = existingRoom?.id ?: "room_$nowMillis",
                                    groupId = meterGroup.id,
                                    roomNumber = roomNumberText.trim(),
                                    tenantName = tenantNameText.trim(),
                                    phoneNumber = phoneText.trim(),
                                    occupantCount = occupantCount.coerceAtLeast(1),
                                    customPrice = customElectricPriceText.toDoubleOrNull(),
                                    customWaterPrice = customWaterPriceText.toDoubleOrNull(),
                                    waterBillingMode = waterBillingModeOverride,
                                    customWaterPricePerPerson = customWaterPerPersonText.toDoubleOrNull(),
                                    initialMeterValue = initialElectricText.toDoubleOrNull() ?: 0.0,
                                    initialWaterMeterValue = initialWaterText.toDoubleOrNull() ?: 0.0,
                                    defaultRoomRent = roomRentText.toDoubleOrNull() ?: 0.0,
                                    defaultWifiFee = wifiFeeText.toDoubleOrNull() ?: 0.0,
                                    wifiBillingMode = wifiBillingModeOverride,
                                    customWifiFeePerPerson = customWifiPerPersonText.toDoubleOrNull(),
                                    defaultTrashFee = trashFeeText.toDoubleOrNull() ?: 0.0,
                                    isActive = true
                                )
                                onSave(room)
                            }
                        },
                        enabled = roomNumberText.isNotBlank(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isEditing) "LƯU THAY ĐỔI" else "THÊM PHÒNG", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * 3. HỘP THOẠI GHI CHỈ SỐ ĐIỆN & NƯỚC + TIỀN PHÒNG / PHÍ DỊCH VỤ GỘP CHUNG
 */
@Composable
fun RecordUtilityDialog(
    room: Room,
    meterGroup: MeterGroup,
    month: Int,
    year: Int,
    currentReading: MonthlyReading?,
    previousReading: MonthlyReading?,
    onDismiss: () -> Unit,
    onSave: (reading: MonthlyReading, openBillAfterSave: Boolean) -> Unit
) {
    val effectiveElectricPrice = currentReading?.unitPrice ?: room.getEffectivePrice(meterGroup.defaultUnitPrice)
    val effectiveWaterPrice = if (currentReading != null && currentReading.waterBillingMode == WaterBillingMode.BY_METER && currentReading.waterUnitPrice > 0) {
        currentReading.waterUnitPrice
    } else {
        room.getEffectiveWaterPrice(meterGroup.defaultWaterPrice)
    }

    var waterBillingMode by remember {
        mutableStateOf(currentReading?.waterBillingMode ?: room.getEffectiveWaterBillingMode(meterGroup.waterBillingMode))
    }
    var waterPerPersonText by remember {
        val initWaterPerPerson = if (currentReading != null && currentReading.waterBillingMode == WaterBillingMode.PER_PERSON && currentReading.waterUnitPrice > 0) {
            currentReading.waterUnitPrice
        } else {
            room.getEffectiveWaterPricePerPerson(meterGroup.defaultWaterPricePerPerson)
        }
        mutableStateOf(formatCleanNumber(initWaterPerPerson))
    }

    var wifiBillingMode by remember {
        mutableStateOf(currentReading?.wifiBillingMode ?: room.getEffectiveWifiBillingMode(meterGroup.wifiBillingMode))
    }
    var wifiPerPersonText by remember {
        val initWifiPerPerson = if (currentReading != null && currentReading.wifiBillingMode == WifiBillingMode.PER_PERSON && currentReading.wifiUnitPrice > 0) {
            currentReading.wifiUnitPrice
        } else {
            room.getEffectiveWifiFeePerPerson(meterGroup.defaultWifiFeePerPerson)
        }
        mutableStateOf(formatCleanNumber(initWifiPerPerson))
    }

    val defaultOldElectric = currentReading?.oldIndex ?: previousReading?.newIndex ?: room.initialMeterValue
    val defaultOldWater = currentReading?.waterOldIndex ?: previousReading?.waterNewIndex ?: room.initialWaterMeterValue

    var occupantCount by remember { mutableStateOf(currentReading?.occupantCount ?: room.occupantCount) }

    var electricOldText by remember { mutableStateOf(formatCleanNumber(defaultOldElectric)) }
    var electricNewText by remember {
        mutableStateOf(
            if (currentReading != null) formatCleanNumber(currentReading.newIndex) else ""
        )
    }

    var waterOldText by remember { mutableStateOf(formatCleanNumber(defaultOldWater)) }
    var waterNewText by remember {
        mutableStateOf(
            if (currentReading != null) formatCleanNumber(currentReading.waterNewIndex) else ""
        )
    }

    // Các khoản gộp tùy chọn: Tiền phòng, Wifi, Rác, Khác
    val initRent = currentReading?.roomRent ?: room.getEffectiveRoomRent(meterGroup.defaultRoomRent)
    val initWifi = if (currentReading != null && currentReading.wifiBillingMode == WifiBillingMode.FIXED_PER_ROOM) {
        currentReading.wifiFee
    } else {
        room.getEffectiveWifiFee(meterGroup.defaultWifiFee)
    }
    val initTrash = currentReading?.trashFee ?: room.getEffectiveTrashFee(meterGroup.defaultTrashFee)
    val initOther = currentReading?.otherFee ?: 0.0

    var includeExtraFees by remember {
        mutableStateOf((initRent + initWifi + initTrash + initOther) > 0.0 || wifiBillingMode == WifiBillingMode.PER_PERSON)
    }
    var roomRentText by remember { mutableStateOf(formatCleanNumber(initRent)) }
    var wifiFeeText by remember { mutableStateOf(formatCleanNumber(initWifi)) }
    var trashFeeText by remember { mutableStateOf(formatCleanNumber(initTrash)) }
    var otherFeeText by remember { mutableStateOf(if (initOther > 0) formatCleanNumber(initOther) else "0") }

    var isPaidNow by remember { mutableStateOf(currentReading?.isPaid ?: false) }
    var noteText by remember { mutableStateOf(currentReading?.note ?: "") }

    val eOld = electricOldText.toDoubleOrNull() ?: 0.0
    val eNew = electricNewText.toDoubleOrNull() ?: eOld
    val isElectricError = electricNewText.isNotBlank() && (electricNewText.toDoubleOrNull() ?: 0.0) < eOld
    val eQty = UtilityBillingCalculator.calculateConsumption(eOld, eNew)
    val eMoney = UtilityBillingCalculator.calculateUtilityAmount(eQty, effectiveElectricPrice)

    val wOld = waterOldText.toDoubleOrNull() ?: 0.0
    val wNew = waterNewText.toDoubleOrNull() ?: wOld
    val isWaterError = waterBillingMode == WaterBillingMode.BY_METER &&
        waterNewText.isNotBlank() && (waterNewText.toDoubleOrNull() ?: 0.0) < wOld
    val wQty = if (waterBillingMode == WaterBillingMode.BY_METER) UtilityBillingCalculator.calculateConsumption(wOld, wNew) else 0.0
    val wPerPersonPrice = waterPerPersonText.toDoubleOrNull() ?: 0.0
    val wMoney = if (waterBillingMode == WaterBillingMode.PER_PERSON) {
        UtilityBillingCalculator.calculatePerPersonAmount(occupantCount, wPerPersonPrice)
    } else {
        UtilityBillingCalculator.calculateUtilityAmount(wQty, effectiveWaterPrice)
    }

    val rentVal = if (includeExtraFees) (roomRentText.toDoubleOrNull() ?: 0.0) else 0.0
    val wifiUnitVal = wifiPerPersonText.toDoubleOrNull() ?: 0.0
    val wifiVal = if (!includeExtraFees) {
        0.0
    } else if (wifiBillingMode == WifiBillingMode.PER_PERSON) {
        UtilityBillingCalculator.calculatePerPersonAmount(occupantCount, wifiUnitVal)
    } else {
        wifiFeeText.toDoubleOrNull() ?: 0.0
    }
    val trashVal = if (includeExtraFees) (trashFeeText.toDoubleOrNull() ?: 0.0) else 0.0
    val otherVal = if (includeExtraFees) (otherFeeText.toDoubleOrNull() ?: 0.0) else 0.0

    val grandTotal = eMoney + wMoney + rentVal + wifiVal + trashVal + otherVal
    val canSave = !isElectricError && !isWaterError &&
        (electricNewText.isNotBlank() || waterBillingMode == WaterBillingMode.PER_PERSON || waterNewText.isNotBlank())

    fun buildResultReading(): MonthlyReading {
        val nowMillis = Clock.System.now().toEpochMilliseconds()
        val finalENew = electricNewText.toDoubleOrNull() ?: eOld
        val finalWNew = waterNewText.toDoubleOrNull() ?: wOld
        return UtilityBillingCalculator.createMonthlyReading(
            id = currentReading?.id ?: "read_${room.id}_${month}_$year",
            roomId = room.id,
            month = month,
            year = year,
            occupantCount = occupantCount,
            electricOldIndex = eOld,
            electricNewIndex = finalENew,
            electricUnitPrice = effectiveElectricPrice,
            waterOldIndex = wOld,
            waterNewIndex = finalWNew,
            waterUnitPrice = effectiveWaterPrice,
            waterBillingMode = waterBillingMode,
            waterPricePerPerson = wPerPersonPrice,
            roomRent = rentVal,
            wifiFee = wifiVal,
            wifiBillingMode = wifiBillingMode,
            wifiUnitPrice = wifiUnitVal,
            trashFee = trashVal,
            otherFee = otherVal,
            isPaid = isPaidNow,
            paidAt = if (isPaidNow) (currentReading?.paidAt ?: nowMillis) else null,
            recordedAt = nowMillis,
            note = noteText
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ghi Điện Nước: ${room.roomNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${room.tenantName.ifBlank { "Chưa rõ tên" }} • Kỳ tháng $month/$year",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Số người ở nhanh
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        StepperCircleButton("-") { if (occupantCount > 1) occupantCount-- }
                        Text("👥 $occupantCount", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        StepperCircleButton("+") { occupantCount++ }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val settingsScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .smartphoneSwipeScroll(settingsScrollState)
                        .verticalScroll(settingsScrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // KHỐI 1: ĐIỆN
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "⚡ CHỈ SỐ ĐIỆN (kWh)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Đơn giá: ${NumberFormatUtils.formatVnd(effectiveElectricPrice)} đ/kWh",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = electricOldText,
                                    onValueChange = { electricOldText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Chỉ số cũ") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = electricNewText,
                                    onValueChange = { electricNewText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Chỉ số mới *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    isError = isElectricError,
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            if (isElectricError) {
                                Text(
                                    text = "⚠️ Chỉ số điện mới không được nhỏ hơn chỉ số cũ!",
                                    color = Tier5Red,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "SL: ${NumberFormatUtils.formatDecimal(eQty, 1)} kWh × ${NumberFormatUtils.formatVnd(effectiveElectricPrice)} đ = ${NumberFormatUtils.formatVnd(eMoney)} đ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // KHỐI 2: NƯỚC
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (waterBillingMode == WaterBillingMode.BY_METER) "💧 CHỈ SỐ NƯỚC (m³)" else "💧 TIỀN NƯỚC THEO NGƯỜI",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0284C7)
                                )
                                Text(
                                    text = if (waterBillingMode == WaterBillingMode.BY_METER) {
                                        "Đơn giá: ${NumberFormatUtils.formatVnd(effectiveWaterPrice)} đ/m³"
                                    } else {
                                        "👥 $occupantCount người ở"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            BillingModeSelector(
                                options = listOf(
                                    WaterBillingMode.BY_METER to "Theo đồng hồ (m³)",
                                    WaterBillingMode.PER_PERSON to "Khoán theo người"
                                ),
                                selected = waterBillingMode,
                                onSelect = { waterBillingMode = it }
                            )

                            if (waterBillingMode == WaterBillingMode.BY_METER) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = waterOldText,
                                        onValueChange = { waterOldText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Chỉ số nước cũ") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = waterNewText,
                                        onValueChange = { waterNewText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Chỉ số nước mới *") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = isWaterError,
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }

                                if (isWaterError) {
                                    Text(
                                        text = "⚠️ Chỉ số nước mới không được nhỏ hơn chỉ số cũ!",
                                        color = Tier5Red,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else {
                                    Text(
                                        text = "SL: ${NumberFormatUtils.formatDecimal(wQty, 1)} m³ × ${NumberFormatUtils.formatVnd(effectiveWaterPrice)} đ = ${NumberFormatUtils.formatVnd(wMoney)} đ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = waterPerPersonText,
                                    onValueChange = { waterPerPersonText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Đơn giá nước / người / tháng (đ)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Text(
                                    text = "👥 $occupantCount người × ${NumberFormatUtils.formatVnd(wPerPersonPrice)} đ/người = ${NumberFormatUtils.formatVnd(wMoney)} đ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // KHỐI 3: TÙY CHỌN GỘP TIỀN PHÒNG & PHÍ DỊCH VỤ
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🏠 Gộp Tiền phòng & Dịch vụ (Rác, Wifi)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Thu gộp chung vào 1 lần check thu tiền",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = includeExtraFees,
                                    onCheckedChange = { includeExtraFees = it }
                                )
                            }

                            if (includeExtraFees) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = roomRentText,
                                        onValueChange = { roomRentText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Tiền phòng (đ)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1.2f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = otherFeeText,
                                        onValueChange = { otherFeeText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Phí khác (đ)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }

                                BillingModeSelector(
                                    options = listOf(
                                        WifiBillingMode.FIXED_PER_ROOM to "Wifi theo phòng",
                                        WifiBillingMode.PER_PERSON to "Wifi theo người"
                                    ),
                                    selected = wifiBillingMode,
                                    onSelect = { wifiBillingMode = it }
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (wifiBillingMode == WifiBillingMode.FIXED_PER_ROOM) {
                                        OutlinedTextField(
                                            value = wifiFeeText,
                                            onValueChange = { wifiFeeText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Phí Wifi/phòng (đ)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    } else {
                                        OutlinedTextField(
                                            value = wifiPerPersonText,
                                            onValueChange = { wifiPerPersonText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Wifi/người (đ)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                    OutlinedTextField(
                                        value = trashFeeText,
                                        onValueChange = { trashFeeText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Phí rác (đ)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }

                                if (wifiBillingMode == WifiBillingMode.PER_PERSON) {
                                    Text(
                                        text = "🌐 Wifi: $occupantCount người × ${NumberFormatUtils.formatVnd(wifiUnitVal)} đ/người = ${NumberFormatUtils.formatVnd(wifiVal)} đ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Ghi chú & Check đã thu tiền ngay
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Ghi chú hóa đơn (Tùy chọn)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { isPaidNow = !isPaidNow }
                            .background(if (isPaidNow) Tier1Green.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isPaidNow,
                            onCheckedChange = { isPaidNow = it }
                        )
                        Text(
                            text = if (isPaidNow) "Đã thu đủ tiền kỳ này" else "Đánh dấu Đã thu tiền ngay lúc lưu",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPaidNow) Tier1Green else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // KHỐI TỔNG TIỀN XEM TRƯỚC
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TỔNG CỘNG PHẢI THU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Điện: ${NumberFormatUtils.formatVnd(eMoney)} • Nước: ${NumberFormatUtils.formatVnd(wMoney)}" +
                                    if (includeExtraFees) " • Phòng/DV: ${NumberFormatUtils.formatVnd(rentVal + wifiVal + trashVal + otherVal)}" else "",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${NumberFormatUtils.formatVnd(grandTotal)} đ",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Các nút hành động
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("HỦY")
                    }

                    OutlinedButton(
                        onClick = { onSave(buildResultReading(), false) },
                        enabled = canSave,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("LƯU SỐ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onSave(buildResultReading(), true) },
                        enabled = canSave,
                        modifier = Modifier.weight(1.35f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("LƯU & GỬI BILL", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 0.4.sp
    )
}

@Composable
private fun CurrencyHintText(rawText: String, unit: String) {
    val v = rawText.toDoubleOrNull() ?: 0.0
    if (v > 0) {
        Text(
            text = "= ${NumberFormatUtils.formatVnd(v)} $unit",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun StepperCircleButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun <T> BillingModeSelector(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelect(value) }
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatCleanNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        value.toString()
    }
}
