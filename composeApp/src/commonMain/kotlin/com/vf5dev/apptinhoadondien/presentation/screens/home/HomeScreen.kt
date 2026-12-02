package com.vf5dev.apptinhoadondien.presentation.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import apptinhthutiendien.composeapp.generated.resources.Res
import apptinhthutiendien.composeapp.generated.resources.ic_history
import apptinhthutiendien.composeapp.generated.resources.ic_info_96
import apptinhthutiendien.composeapp.generated.resources.ic_light_96
import apptinhthutiendien.composeapp.generated.resources.ic_motel_96
import apptinhthutiendien.composeapp.generated.resources.ic_shop
import apptinhthutiendien.composeapp.generated.resources.ic_sosanh_96
import apptinhthutiendien.composeapp.generated.resources.icon_ai
import apptinhthutiendien.composeapp.generated.resources.icon_info_money_96
import apptinhthutiendien.composeapp.generated.resources.icon_tinhtien_96
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricBlue
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricCyan
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricIndigo
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

data class HomeMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val drawableRes: DrawableResource,
    val group: String,
    val badge: String? = null,
    val loaiKhachHang: LoaiKhachHang? = null
)

@Composable
fun HomeScreen(
    onNavigateToCalculate: (LoaiKhachHang) -> Unit,
    onNavigateToChatbot: (initialPrompt: String) -> Unit,
    onNavigateToComparison: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDashboardDemo: () -> Unit = {},
    onNavigateToMeterTracker: () -> Unit = {}
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    var showTariffDialog by remember { mutableStateOf(false) }

    val menuItems = listOf(
        // Nhóm 1: TÍNH TIỀN ĐIỆN (Theo từng loại khách hàng)
        HomeMenuItem(
            id = "TINH_SHBT",
            title = "Tính tiền điện\nsinh hoạt",
            subtitle = "5 Bậc mới & 6 Bậc cũ",
            drawableRes = Res.drawable.ic_light_96,
            group = "TÍNH TIỀN ĐIỆN",
            badge = "5 Bậc mới",
            loaiKhachHang = LoaiKhachHang.SHBT
        ),
        HomeMenuItem(
            id = "TINH_NHATRO",
            title = "Tính tiền điện\nnhà trọ",
            subtitle = "Sinh viên & công nhân",
            drawableRes = Res.drawable.ic_motel_96,
            group = "TÍNH TIỀN ĐIỆN",
            badge = "Bậc 3 / Định mức",
            loaiKhachHang = LoaiKhachHang.NHATRO
        ),
        HomeMenuItem(
            id = "TINH_KINHDOANH",
            title = "Tính tiền điện\nkinh doanh",
            subtitle = "Dịch vụ thương mại",
            drawableRes = Res.drawable.ic_shop,
            group = "TÍNH TIỀN ĐIỆN",
            loaiKhachHang = LoaiKhachHang.KINHDOANH
        ),

        // Nhóm 2: TIỆN ÍCH & TRỢ LÝ AI
        HomeMenuItem(
            id = "GHI_CHI_SO",
            title = "Ghi chỉ số &\nQuản lý điện",
            subtitle = "Nhà trọ & Gia đình",
            drawableRes = Res.drawable.icon_tinhtien_96,
            group = "TIỆN ÍCH & TRỢ LÝ AI",
            badge = "Mới"
        ),
        HomeMenuItem(
            id = "AI_CHATBOT",
            title = "Trợ lý AI &\nTiết kiệm điện",
            subtitle = "Hỏi đáp & tối ưu hóa đơn",
            drawableRes = Res.drawable.icon_ai,
            group = "TIỆN ÍCH & TRỢ LÝ AI",
            badge = "AI Cục bộ"
        ),
        HomeMenuItem(
            id = "SO_SANH",
            title = "So sánh loại\nkhách hàng",
            subtitle = "Sinh hoạt vs KD vs Trọ",
            drawableRes = Res.drawable.ic_sosanh_96,
            group = "TIỆN ÍCH & TRỢ LÝ AI"
        ),
        HomeMenuItem(
            id = "LICH_SU",
            title = "Lịch sử\ntính toán",
            subtitle = "Tra cứu hóa đơn đã lưu",
            drawableRes = Res.drawable.ic_history,
            group = "TIỆN ÍCH & TRỢ LÝ AI"
        ),
        HomeMenuItem(
            id = "DASHBOARD_DEMO",
            title = "Giao diện mẫu\nData territory",
            subtitle = "3 Màn hình tài chính",
            drawableRes = Res.drawable.icon_tinhtien_96,
            group = "TIỆN ÍCH & TRỢ LÝ AI",
            badge = "Mới"
        ),

        // Nhóm 3: THÔNG TIN & BIỂU GIÁ
        HomeMenuItem(
            id = "THONG_TIN_GIA",
            title = "Thông tin\ngiá bán điện",
            subtitle = "Biểu giá EVN 2892 & 1488",
            drawableRes = Res.drawable.icon_info_money_96,
            group = "THÔNG TIN & BIỂU GIÁ"
        ),
        HomeMenuItem(
            id = "ABOUT",
            title = "Về chúng tôi\nThông tin app",
            subtitle = "Phiên bản & Hướng dẫn",
            drawableRes = Res.drawable.ic_info_96,
            group = "THÔNG TIN & BIỂU GIÁ"
        )
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Thu Tính Tiền Điện EVN",
                canNavigateBack = false,
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF2563EB))
                            .clickable { onNavigateToDashboardDemo() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "📊 Giao diện mẫu",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToChatbot("") },
                containerColor = ElectricIndigo,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Image(
                    painter = painterResource(Res.drawable.icon_ai),
                    contentDescription = "Trợ lý AI",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    ) { paddingValues ->
        val groups = menuItems.groupBy { it.group }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + 80.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Banner: Giới thiệu biểu giá 5 bậc mới (QĐ 2892)
            item(span = { GridItemSpan(2) }) {
                NewTariffBannerCard(onLearnMore = {
                    onNavigateToChatbot("Bảng giá 5 bậc mới")
                })
            }

            // Từng nhóm tính năng
            groups.forEach { (groupTitle, items) ->
                item(span = { GridItemSpan(2) }) {
                    SectionHeader(title = groupTitle)
                }

                items(items) { item ->
                    MenuCard(
                        item = item,
                        onClick = {
                            when (item.id) {
                                "TINH_SHBT" -> onNavigateToCalculate(LoaiKhachHang.SHBT)
                                "TINH_NHATRO" -> onNavigateToCalculate(LoaiKhachHang.NHATRO)
                                "TINH_KINHDOANH" -> onNavigateToCalculate(LoaiKhachHang.KINHDOANH)
                                "GHI_CHI_SO" -> onNavigateToMeterTracker()
                                "AI_CHATBOT" -> onNavigateToChatbot("")
                                "SO_SANH" -> onNavigateToComparison()
                                "LICH_SU" -> onNavigateToHistory()
                                "DASHBOARD_DEMO" -> onNavigateToDashboardDemo()
                                "THONG_TIN_GIA" -> showTariffDialog = true
                                "ABOUT" -> showAboutDialog = true
                            }
                        }
                    )
                }
            }
        }
    }

    // Dialog: Về chúng tôi (About)
    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }

    // Dialog: Bảng giá điện tham khảo
    if (showTariffDialog) {
        TariffInfoDialog(
            onDismiss = { showTariffDialog = false },
            onAskAi = { query ->
                showTariffDialog = false
                onNavigateToChatbot(query)
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp, start = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(ElectricIndigo, ElectricCyan)
                    )
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 0.5.sp,
            fontSize = 13.sp
        )
    }
}

@Composable
fun MenuCard(
    item: HomeMenuItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Khung tròn chứa Icon gốc như điện thoại (54x54 dp)
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(item.drawableRes),
                        contentDescription = item.title,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tiêu đề
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Phụ đề
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            // Huy hiệu Badge (nếu có)
            if (item.badge != null) {
                val isDark = MaterialTheme.colorScheme.surface == DarkCard
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isDark) ElectricIndigo.copy(alpha = 0.35f) else ElectricIndigo.copy(alpha = 0.15f))
                        .border(1.dp, if (isDark) ElectricIndigo.copy(alpha = 0.6f) else ElectricIndigo.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.badge,
                        color = if (isDark) Color.White else ElectricIndigo,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun NewTariffBannerCard(onLearnMore: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLearnMore() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF312E81), Color(0xFF1E3A8A))
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFACC15).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "5B",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFACC15),
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BIỂU GIÁ 5 BẬC MỚI",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Tier1Green)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "QĐ 2892",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Áp dụng cơ cấu 5 bậc thang Bộ Công Thương. Nhấp vào đây để xem chi tiết & mẹo tiết kiệm!",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AboutAppDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.ic_info_96),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thông Tin Ứng Dụng", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "App Tính Thu Tiền Điện EVN (Đa Nền Tảng)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Phiên bản: 2.0 CMP (2026)\nPhát triển bởi: VF5Dev",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "• Hỗ trợ đầy đủ biểu giá điện 5 Bậc mới (QĐ 2892/QĐ-BCT) và biểu giá 6 Bậc cũ.\n" +
                            "• Tự động chia định mức theo số hộ, số ngày sử dụng thực tế (Split Period).\n" +
                            "• Tích hợp Trợ lý AI cục bộ giải đáp mọi thắc mắc hóa đơn và mẹo tiết kiệm điện.\n\n" +
                            "*** Tuyên bố miễn trừ trách nhiệm ***\n" +
                            "Ứng dụng tính toán độc lập nhằm mục đích ước tính và kiểm tra chi phí, không thay thế hóa đơn chính thức của EVN.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đã hiểu", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun TariffInfoDialog(
    onDismiss: () -> Unit,
    onAskAi: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.icon_info_money_96),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bảng Giá Bán Lẻ Điện EVN", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "1. Biểu giá 5 Bậc Mới (QĐ 2892/QĐ-BCT):",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
                Text(
                    text = "• Bậc 1 (0 – 100 kWh): 1.901 đ/kWh\n" +
                            "• Bậc 2 (101 – 200 kWh): 2.289 đ/kWh\n" +
                            "• Bậc 3 (201 – 400 kWh): 2.894 đ/kWh\n" +
                            "• Bậc 4 (401 – 700 kWh): 3.456 đ/kWh\n" +
                            "• Bậc 5 (Từ 701 kWh trở lên): 3.844 đ/kWh",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "2. Biểu giá 6 Bậc Cũ (QĐ 1488):",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
                Text(
                    text = "• Bậc 1 (0–50): 1.984 đ | Bậc 2 (51–100): 2.050 đ\n" +
                            "• Bậc 3 (101–200): 2.380 đ | Bậc 4 (201–300): 2.998 đ\n" +
                            "• Bậc 5 (301–400): 3.350 đ | Bậc 6 (>400): 3.460 đ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAskAi("So sánh biểu giá 5 bậc và 6 bậc") }) {
                Text("Hỏi AI chi tiết hơn", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
