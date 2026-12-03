package com.vf5dev.apptinhoadondien.presentation.screens.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricCyan
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricIndigo
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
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
        // Nhóm 1: TÍNH TIỀN ĐIỆN GIA ĐÌNH & HỘ KINH DOANH
        HomeMenuItem(
            id = "TINH_SHBT",
            title = "Tính điện\nsinh hoạt",
            subtitle = "Gia đình (5 Bậc mới)",
            drawableRes = Res.drawable.ic_light_96,
            group = "TÍNH TIỀN ĐIỆN EVN",
            badge = "Gia đình",
            loaiKhachHang = LoaiKhachHang.SHBT
        ),
        HomeMenuItem(
            id = "TINH_NHATRO",
            title = "Tính điện\nnhà trọ EVN",
            subtitle = "Theo định mức hộ",
            drawableRes = Res.drawable.ic_motel_96,
            group = "TÍNH TIỀN ĐIỆN EVN",
            badge = "Bậc 3",
            loaiKhachHang = LoaiKhachHang.NHATRO
        ),
        HomeMenuItem(
            id = "TINH_KINHDOANH",
            title = "Tính điện\nkinh doanh",
            subtitle = "Cửa hàng & Dịch vụ",
            drawableRes = Res.drawable.ic_shop,
            group = "TÍNH TIỀN ĐIỆN EVN",
            loaiKhachHang = LoaiKhachHang.KINHDOANH
        ),
        HomeMenuItem(
            id = "SO_SANH",
            title = "So sánh giá\ncác loại điện",
            subtitle = "Sinh hoạt • Trọ • KD",
            drawableRes = Res.drawable.ic_sosanh_96,
            group = "TÍNH TIỀN ĐIỆN EVN"
        ),

        // Nhóm 2: TRA CỨU & HỖ TRỢ
        HomeMenuItem(
            id = "LICH_SU",
            title = "Lịch sử\nhóa đơn điện",
            subtitle = "Xem hóa đơn đã lưu",
            drawableRes = Res.drawable.ic_history,
            group = "TRA CỨU & TRỢ GIÚP"
        ),
        HomeMenuItem(
            id = "AI_CHATBOT",
            title = "Hỏi đáp &\nMẹo tiết kiệm",
            subtitle = "Tư vấn dễ hiểu",
            drawableRes = Res.drawable.icon_ai,
            group = "TRA CỨU & TRỢ GIÚP",
            badge = "Trợ lý"
        ),
        HomeMenuItem(
            id = "THONG_TIN_GIA",
            title = "Bảng giá\nđiện Nhà nước",
            subtitle = "Biểu giá 5 bậc mới",
            drawableRes = Res.drawable.icon_info_money_96,
            group = "TRA CỨU & TRỢ GIÚP"
        ),
        HomeMenuItem(
            id = "ABOUT",
            title = "Hướng dẫn &\nThông tin",
            subtitle = "Cách dùng ứng dụng",
            drawableRes = Res.drawable.ic_info_96,
            group = "TRA CỨU & TRỢ GIÚP"
        )
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Tính & Thu Tiền Điện",
                canNavigateBack = false
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNavigateToChatbot("") },
                containerColor = ElectricIndigo,
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                icon = {
                    Image(
                        painter = painterResource(Res.drawable.icon_ai),
                        contentDescription = "Hỏi Trợ lý",
                        modifier = Modifier.size(26.dp)
                    )
                },
                text = {
                    Text("Hỏi Trợ lý", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            )
        }
    ) { paddingValues ->
        val groups = menuItems.groupBy { it.group }
        val gridState = rememberLazyGridState()

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + 88.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .smartphoneSwipeScroll(gridState)
        ) {
            // THẺ LỚN NỔI BẬT SỐ 1 CHO CHỦ NHÀ TRỌ / NGƯỜI LỚN TUỔI
            item(span = { GridItemSpan(2) }) {
                LandlordHeroCard(onClick = onNavigateToMeterTracker)
            }

            // Từng nhóm tính năng gọn gàng, chữ to rõ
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
                                "AI_CHATBOT" -> onNavigateToChatbot("")
                                "SO_SANH" -> onNavigateToComparison()
                                "LICH_SU" -> onNavigateToHistory()
                                "THONG_TIN_GIA" -> showTariffDialog = true
                                "ABOUT" -> showAboutDialog = true
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }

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
fun LandlordHeroCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7))
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.icon_tinhtien_96),
                            contentDescription = "Quản lý phòng trọ",
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Tier1Green)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DÀNH CHO CHỦ NHÀ TRỌ",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sổ Thu Tiền Điện & Nước",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ghi số điện nước • Lọc phòng chưa đóng • Gửi hóa đơn Zalo",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BẤM MỞ SỔ QUẢN LÝ PHÒNG TRỌ  ➔",
                        color = Color(0xFF1E3A8A),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp, start = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(3.dp))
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
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 0.4.sp,
            fontSize = 14.sp
        )
    }
}

@Composable
fun MenuCard(
    item: HomeMenuItem,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface == DarkCard
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hàng trên cùng cho huy hiệu (co giãn tự nhiên khi bật Chữ To, không cắt chữ)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (item.badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDark) ElectricIndigo.copy(alpha = 0.35f) else ElectricIndigo.copy(alpha = 0.14f))
                            .border(
                                1.dp,
                                if (isDark) ElectricIndigo.copy(alpha = 0.6f) else ElectricIndigo.copy(alpha = 0.4f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.badge,
                            color = if (isDark) Color.White else ElectricIndigo,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(item.drawableRes),
                    contentDescription = item.title,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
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
                Text("Hướng Dẫn & Thông Tin", fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            val aboutScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smartphoneSwipeScroll(aboutScrollState)
                    .verticalScroll(aboutScrollState),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Ứng Dụng Tính & Thu Tiền Điện Nước",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 15.sp
                )
                Text(
                    text = "Phiên bản 2.1 • Thiết kế thân thiện, dễ đọc chữ to (A+)",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text(
                    text = "1. Dành cho chủ nhà trọ:\n" +
                        "• Bấm 'Sổ Thu Tiền Điện & Nước' ở đầu trang chủ để cài giá cố định, thêm phòng, ghi chỉ số hàng tháng, đánh dấu phòng chưa đóng tiền và gửi hóa đơn đẹp qua Zalo.\n\n" +
                        "2. Dành cho hộ gia đình:\n" +
                        "• Bấm 'Tính điện sinh hoạt' để kiểm tra tiền điện theo biểu giá 5 bậc mới (QĐ 2892) và lưu vào lịch sử.\n\n" +
                        "3. Mẹo chỉnh cỡ chữ:\n" +
                        "• Bấm nút 'A+ Chữ to' ở góc trên màn hình để phóng to hoặc thu gọn chữ tùy mắt nhìn.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ĐÓNG", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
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
                Text("Bảng Giá Điện EVN", fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            val tariffScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smartphoneSwipeScroll(tariffScrollState)
                    .verticalScroll(tariffScrollState)
            ) {
                Text(
                    text = "1. Biểu giá 5 Bậc Mới (QĐ 2892/QĐ-BCT):",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Bậc 1 (0 – 100 kWh): 1.901 đ/kWh\n" +
                        "• Bậc 2 (101 – 200 kWh): 2.289 đ/kWh\n" +
                        "• Bậc 3 (201 – 400 kWh): 2.894 đ/kWh\n" +
                        "• Bậc 4 (401 – 700 kWh): 3.456 đ/kWh\n" +
                        "• Bậc 5 (Từ 701 kWh trở lên): 3.844 đ/kWh",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "2. Biểu giá 6 Bậc Cũ:",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Bậc 1 (0–50): 1.984 đ | Bậc 2 (51–100): 2.050 đ\n" +
                        "• Bậc 3 (101–200): 2.380 đ | Bậc 4 (201–300): 2.998 đ\n" +
                        "• Bậc 5 (301–400): 3.350 đ | Bậc 6 (>400): 3.460 đ",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAskAi("So sánh 5 bậc và 6 bậc") }) {
                Text("Hỏi Trợ lý giải thích", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
