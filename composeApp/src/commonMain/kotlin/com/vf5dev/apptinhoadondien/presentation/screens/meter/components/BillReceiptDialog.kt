package com.vf5dev.apptinhoadondien.presentation.screens.meter.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import com.vf5dev.apptinhoadondien.presentation.util.rememberBillShareController
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import kotlinx.coroutines.launch

// Receipt palette (Material 3 neutral print surface)
private val ReceiptPaperBg = Color(0xFFFFFFFF)
private val ReceiptNavy = Color(0xFF0F172A)
private val ReceiptMuted = Color(0xFF475569)
private val ReceiptSoftSurface = Color(0xFFF8FAFC)
private val ReceiptBorder = Color(0xFFE2E8F0)
private val PaidStampGreen = Color(0xFF15803D)
private val UnpaidStampRed = Color(0xFFDC2626)

@Composable
fun BillReceiptDialog(
    group: MeterGroup,
    room: Room,
    reading: MonthlyReading,
    previousReading: MonthlyReading? = null,
    onTogglePaid: () -> Unit,
    onDismiss: () -> Unit
) {
    val graphicsLayer = rememberGraphicsLayer()
    val shareController = rememberBillShareController()
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var statusMessage by remember { mutableStateOf<String?>(null) }

    val billText = remember(group, room, reading) {
        UtilityBillingCalculator.formatShareableBillText(group, room, reading)
    }
    val fileBaseName = remember(room, reading) {
        "Bill_${room.roomNumber.replace(" ", "_")}_T${reading.month}_${reading.year}"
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Thanh tiêu đề hộp thoại
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Phiếu Báo Tiền & Gửi Bill",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Thiết kế sẵn sàng chia sẻ qua ứng dụng",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Vùng xem trước tờ Bill (chụp toàn bộ bằng GraphicsLayer)
                val billScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .smartphoneSwipeScroll(billScrollState)
                        .verticalScroll(billScrollState)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawWithContent {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(graphicsLayer)
                            }
                    ) {
                        PrintableBillCard(
                            group = group,
                            room = room,
                            reading = reading,
                            previousReading = previousReading
                        )
                    }
                }

                // Thông báo kết quả thao tác chia sẻ / copy
                statusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PaidStampGreen.copy(alpha = 0.12f))
                            .border(1.dp, PaidStampGreen.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "✅ $msg",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PaidStampGreen,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Nút chính: Chia sẻ Ảnh Bill qua ứng dụng hệ điều hành
                Button(
                    onClick = {
                        scope.launch {
                            val bitmap = runCatching { graphicsLayer.toImageBitmap() }.getOrNull()
                            statusMessage = shareController.shareBillImageAndText(
                                imageBitmap = bitmap,
                                billText = billText,
                                fileName = fileBaseName
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (shareController.isDesktopPlatform) {
                            "SAO CHÉP ẢNH HÓA ĐƠN"
                        } else {
                            "GỬI ẢNH HÓA ĐƠN"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Hàng nút phụ: Copy Ảnh / Lưu Ảnh PNG / Copy Tin nhắn / Check thu tiền
                if (shareController.isDesktopPlatform) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val bitmap = runCatching { graphicsLayer.toImageBitmap() }.getOrNull()
                                    if (bitmap != null) {
                                        statusMessage = shareController.exportOrCopyImage(
                                            imageBitmap = bitmap,
                                            fileName = fileBaseName,
                                            saveAsFile = false
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("🖼️ Copy Ảnh", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val bitmap = runCatching { graphicsLayer.toImageBitmap() }.getOrNull()
                                    if (bitmap != null) {
                                        statusMessage = shareController.exportOrCopyImage(
                                            imageBitmap = bitmap,
                                            fileName = fileBaseName,
                                            saveAsFile = true
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("💾 Lưu PNG", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(billText))
                                statusMessage = "Đã sao chép văn bản Bill vào bộ nhớ tạm!"
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("📋 Copy Chữ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                statusMessage = shareController.shareBillTextOnly(billText)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("💬 Gửi Dạng Chữ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(billText))
                                statusMessage = "Đã sao chép nội dung tin nhắn Bill!"
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("📋 Copy Tin Nhắn", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Thanh xác nhận trạng thái thu tiền nhanh ngay trên phiếu
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTogglePaid() },
                    color = if (reading.isPaid) PaidStampGreen.copy(alpha = 0.12f) else UnpaidStampRed.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (reading.isPaid) PaidStampGreen else UnpaidStampRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (reading.isPaid) {
                                "Trạng thái: ĐÃ THU TIỀN (Chạm để hoàn tác)"
                            } else {
                                "Trạng thái: CHƯA THU TIỀN (Chạm để đánh dấu Đã Thu)"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (reading.isPaid) PaidStampGreen else UnpaidStampRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrintableBillCard(
    group: MeterGroup,
    room: Room,
    reading: MonthlyReading,
    previousReading: MonthlyReading? = null
) {
    val monthStr = reading.month.toString().padStart(2, '0')
    val electricAmount = reading.resolvedElectricAmount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ReceiptPaperBg)
            .border(1.dp, ReceiptBorder, RoundedCornerShape(16.dp))
    ) {
        // 1. HEADER GRADIENT SANG TRỌNG
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF0284C7))
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group.name.uppercase(),
                            color = Color(0xFFBAE6FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "PHIẾU BÁO TIỀN PHÒNG",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Kỳ thanh toán: Tháng $monthStr/${reading.year}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Con dấu trạng thái
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (reading.isPaid) Color(0xFF22C55E) else Color(0xFFF59E0B)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (reading.isPaid) "✓ ĐÃ THU" else "⏳ CHƯA THU",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 2. THÔNG TIN PHÒNG & NGƯỜI THUÊ
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ReceiptSoftSurface)
                    .border(1.dp, ReceiptBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = room.roomNumber,
                            color = Color(0xFF1D4ED8),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDBEAFE))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "👥 ${reading.occupantCount} người ở",
                                color = Color(0xFF1E40AF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Họ tên: ${room.tenantName.ifBlank { "Khách thuê phòng" }}",
                            color = ReceiptNavy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (room.phoneNumber.isNotBlank()) {
                            Text(
                                text = "SĐT: ${room.phoneNumber}",
                                color = ReceiptMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Đường cắt biên lai đứt nét
        ReceiptDashedDivider()

        // 3. BẢNG KÊ CHI TIẾT CÁC KHOẢN THU
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CHI TIẾT KHOẢN THU",
                    color = ReceiptMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "THÀNH TIỀN",
                    color = ReceiptMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            // Khoản 1: Tiền điện
            BillLineItem(
                iconText = "⚡",
                iconBg = Color(0xFFFEF3C7),
                title = "Tiền điện sinh hoạt",
                detailLine1 = "Chỉ số: ${NumberFormatUtils.formatDecimal(reading.oldIndex, 1)} ➔ ${NumberFormatUtils.formatDecimal(reading.newIndex, 1)}",
                detailLine2 = "${NumberFormatUtils.formatDecimal(reading.consumptionKwh, 1)} kWh × ${NumberFormatUtils.formatVnd(reading.unitPrice)} đ",
                amount = electricAmount
            )

            HorizontalDivider(color = ReceiptBorder, thickness = 0.8.dp)

            // Khoản 2: Tiền nước
            if (reading.waterBillingMode == WaterBillingMode.PER_PERSON) {
                BillLineItem(
                    iconText = "💧",
                    iconBg = Color(0xFFE0F2FE),
                    title = "Tiền nước sinh hoạt",
                    detailLine1 = "Khoán theo số người ở (${reading.occupantCount} người)",
                    detailLine2 = "${reading.occupantCount} người × ${NumberFormatUtils.formatVnd(reading.waterUnitPrice)} đ/người",
                    amount = reading.waterAmount
                )
            } else {
                BillLineItem(
                    iconText = "💧",
                    iconBg = Color(0xFFE0F2FE),
                    title = "Tiền nước sinh hoạt",
                    detailLine1 = "Chỉ số: ${NumberFormatUtils.formatDecimal(reading.waterOldIndex, 1)} ➔ ${NumberFormatUtils.formatDecimal(reading.waterNewIndex, 1)}",
                    detailLine2 = "${NumberFormatUtils.formatDecimal(reading.waterConsumptionM3, 1)} m³ × ${NumberFormatUtils.formatVnd(reading.waterUnitPrice)} đ",
                    amount = reading.waterAmount
                )
            }

            // Khoản 3: Tiền phòng (nếu có)
            if (reading.roomRent > 0) {
                HorizontalDivider(color = ReceiptBorder, thickness = 0.8.dp)
                BillLineItem(
                    iconText = "🏠",
                    iconBg = Color(0xFFEDE9FE),
                    title = "Tiền thuê phòng",
                    detailLine1 = "Tiền phòng cố định tháng $monthStr/${reading.year}",
                    detailLine2 = null,
                    amount = reading.roomRent
                )
            }

            // Khoản 4: Wifi (nếu có)
            if (reading.wifiFee > 0) {
                HorizontalDivider(color = ReceiptBorder, thickness = 0.8.dp)
                val wifiDetail = if (reading.wifiBillingMode == WifiBillingMode.PER_PERSON && reading.wifiUnitPrice > 0) {
                    "Tính theo người (${reading.occupantCount} người × ${NumberFormatUtils.formatVnd(reading.wifiUnitPrice)} đ/người)"
                } else {
                    "Cước Wifi hàng tháng"
                }
                BillLineItem(
                    iconText = "🌐",
                    iconBg = Color(0xFFDCFCE7),
                    title = "Phí Internet / Wifi",
                    detailLine1 = wifiDetail,
                    detailLine2 = null,
                    amount = reading.wifiFee
                )
            }

            // Khoản 5: Rác / Vệ sinh (nếu có)
            if (reading.trashFee > 0) {
                HorizontalDivider(color = ReceiptBorder, thickness = 0.8.dp)
                BillLineItem(
                    iconText = "🗑️",
                    iconBg = Color(0xFFF1F5F9),
                    title = "Phí rác & Vệ sinh chung",
                    detailLine1 = "Thu gom rác & vệ sinh hành lang",
                    detailLine2 = null,
                    amount = reading.trashFee
                )
            }

            // Khoản 6: Phí khác (nếu có)
            if (reading.otherFee > 0) {
                HorizontalDivider(color = ReceiptBorder, thickness = 0.8.dp)
                BillLineItem(
                    iconText = "➕",
                    iconBg = Color(0xFFFFEDD5),
                    title = "Phí dịch vụ khác",
                    detailLine1 = "Phụ phí phát sinh trong kỳ",
                    detailLine2 = null,
                    amount = reading.otherFee
                )
            }
        }

        ReceiptDashedDivider()

        // 4. KHỐI TỔNG CỘNG THANH TOÁN
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEFF6FF))
                    .border(1.5.dp, Color(0xFF93C5FD), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TỔNG CỘNG PHẢI THU",
                            color = Color(0xFF1E3A8A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (previousReading != null && previousReading.totalAmount > 0) {
                            val diff = reading.totalAmount - previousReading.totalAmount
                            val sign = if (diff >= 0) "+" else ""
                            Text(
                                text = "So với kỳ trước: $sign${NumberFormatUtils.formatVnd(diff)} đ",
                                color = ReceiptMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Text(
                        text = "${NumberFormatUtils.formatVnd(reading.totalAmount)} đ",
                        color = Color(0xFF1D4ED8),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // 5. THÔNG TIN CHUYỂN KHOẢN NGÂN HÀNG (NẾU CÓ)
            if (group.bankAccountNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ReceiptSoftSurface)
                        .border(1.dp, ReceiptBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "🏦 THÔNG TIN CHUYỂN KHOẢN",
                            color = ReceiptNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${group.bankName.ifBlank { "Ngân hàng" }} • STK: ${group.bankAccountNumber}",
                            color = Color(0xFF1D4ED8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (group.bankAccountHolder.isNotBlank()) {
                            Text(
                                text = "Chủ TK: ${group.bankAccountHolder}",
                                color = ReceiptNavy,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "Nội dung CK: ${room.roomNumber} T$monthStr/${reading.year}",
                            color = ReceiptMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Ghi chú & Chân trang
            if (reading.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "📝 Ghi chú: ${reading.note}",
                    color = ReceiptNavy,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (group.landlordPhone.isNotBlank()) {
                    "Quý khách vui lòng kiểm tra chỉ số & thanh toán đúng hạn • LH: ${group.landlordPhone}"
                } else {
                    "Quý khách vui lòng kiểm tra chỉ số & thanh toán đúng hạn. Xin cảm ơn!"
                },
                color = ReceiptMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BillLineItem(
    iconText: String,
    iconBg: Color,
    title: String,
    detailLine1: String,
    detailLine2: String?,
    amount: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = iconText, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = ReceiptNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = detailLine1,
                    color = ReceiptMuted,
                    fontSize = 11.sp
                )
                if (detailLine2 != null) {
                    Text(
                        text = detailLine2,
                        color = Color(0xFF0369A1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${NumberFormatUtils.formatVnd(amount)} đ",
            color = ReceiptNavy,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun ReceiptDashedDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val centerY = size.height / 2f
        // Hai khuyết tròn hai bên mép như biên lai giấy
        drawCircle(
            color = ReceiptBorder,
            radius = 7.dp.toPx(),
            center = Offset(0f, centerY)
        )
        drawCircle(
            color = ReceiptBorder,
            radius = 7.dp.toPx(),
            center = Offset(size.width, centerY)
        )
        drawLine(
            color = ReceiptBorder,
            start = Offset(12.dp.toPx(), centerY),
            end = Offset(size.width - 12.dp.toPx(), centerY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    }
}
