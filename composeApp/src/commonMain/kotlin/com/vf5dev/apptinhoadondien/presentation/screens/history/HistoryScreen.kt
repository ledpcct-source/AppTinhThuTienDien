package com.vf5dev.apptinhoadondien.presentation.screens.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.domain.model.KhachHang
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricYellow
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils

@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    onSelectHistoryItem: (KhachHang) -> Unit
) {
    // Mẫu lịch sử ban đầu (sẽ liên kết với Room KMP Database)
    val historyItems = remember {
        mutableStateListOf(
            KhachHang(
                id = 1,
                tenKhachHang = "Hóa đơn điện gia đình (5 Bậc mới)",
                loaiKhang = LoaiKhachHang.SHBT.code,
                sanLuong = 350,
                tongTien = 884736.0,
                soNgay = 30,
                ngayFrom = "20/09/2026",
                ngayTo = "20/10/2026",
                ghiChu = "Kỳ tính thử nghiệm 5 bậc mới"
            ),
            KhachHang(
                id = 2,
                tenKhachHang = "Phòng trọ số 3 (Công nhân)",
                loaiKhang = LoaiKhachHang.NHATRO.code,
                sanLuong = 180,
                tongTien = 562594.0,
                soNgay = 30,
                ngayFrom = "01/10/2026",
                ngayTo = "31/10/2026",
                ghiChu = "Áp đơn giá bậc 3"
            )
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Lịch Sử Tính Tiền Điện",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        if (historyItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chưa có hóa đơn nào được lưu",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyItems) { item ->
                    HistoryItemCard(
                        item = item,
                        onClick = { onSelectHistoryItem(item) },
                        onDelete = { historyItems.remove(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: KhachHang,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.tenKhachHang.ifBlank { "Hóa đơn tính tiền" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Chu kỳ: ${item.ngayFrom} - ${item.ngayTo} (${item.soNgay} ngày)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Xóa",
                        tint = Color.Red.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${NumberFormatUtils.formatVnd(item.sanLuong.toDouble())} kWh",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "${NumberFormatUtils.formatVnd(item.tongTien)} đ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
