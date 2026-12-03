package com.vf5dev.apptinhoadondien.presentation.screens.meter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vf5dev.apptinhoadondien.data.repository.MeterTrackingRepository
import com.vf5dev.apptinhoadondien.domain.calculation.UtilityBillingCalculator
import com.vf5dev.apptinhoadondien.domain.model.ComparisonMetric
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.PaymentFilter
import com.vf5dev.apptinhoadondien.domain.model.Room
import com.vf5dev.apptinhoadondien.domain.model.WaterBillingMode
import com.vf5dev.apptinhoadondien.domain.model.WifiBillingMode
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.components.MonthlyComparisonBarChart
import com.vf5dev.apptinhoadondien.presentation.screens.meter.components.BillReceiptDialog
import com.vf5dev.apptinhoadondien.presentation.screens.meter.components.FixedPriceSettingsDialog
import com.vf5dev.apptinhoadondien.presentation.screens.meter.components.RecordUtilityDialog
import com.vf5dev.apptinhoadondien.presentation.screens.meter.components.RoomFormDialog
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import com.vf5dev.apptinhoadondien.presentation.theme.Tier1Green
import com.vf5dev.apptinhoadondien.presentation.theme.Tier3Amber
import com.vf5dev.apptinhoadondien.presentation.theme.Tier5Red
import com.vf5dev.apptinhoadondien.presentation.util.NumberFormatUtils
import com.vf5dev.apptinhoadondien.presentation.util.smartphonePagerSwipe
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun MeterTrackerScreen(
    onNavigateBack: () -> Unit
) {
    val repository = remember { MeterTrackingRepository() }

    val nowLocal = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    }

    // Trạng thái dữ liệu lưu trên máy
    var meterGroup by remember { mutableStateOf(repository.getMeterGroup()) }
    var rooms by remember { mutableStateOf(repository.getRooms()) }
    var allReadings by remember { mutableStateOf(repository.getAllReadings()) }

    // Kỳ Tháng / Năm đang quản lý
    var selectedMonth by remember { mutableStateOf(nowLocal.monthNumber) }
    var selectedYear by remember { mutableStateOf(nowLocal.year) }

    // Tab có thể vuốt ngang qua lại như smartphone: 0 = Thu Tiền Phòng, 1 = Lịch Sử & So Sánh Tháng
    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    // Bộ lọc tìm kiếm & thu tiền ở Tab 0
    var paymentFilter by remember { mutableStateOf(PaymentFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    // Bộ lọc so sánh lịch sử ở Tab 1
    var selectedHistoryRoomId by remember { mutableStateOf<String?>(null) }
    var comparisonMetric by remember { mutableStateOf(ComparisonMetric.TOTAL_MONEY) }
    var comparisonMonthsCount by remember { mutableStateOf(6) }

    // Quản lý các Hộp thoại
    var showPriceSettingsDialog by remember { mutableStateOf(false) }
    var showAddRoomDialog by remember { mutableStateOf(false) }
    var roomToEdit by remember { mutableStateOf<Room?>(null) }
    var roomToRecordUtility by remember { mutableStateOf<Room?>(null) }
    var billDialogTarget by remember { mutableStateOf<Pair<Room, MonthlyReading>?>(null) }

    fun refreshData() {
        meterGroup = repository.getMeterGroup()
        rooms = repository.getRooms()
        allReadings = repository.getAllReadings()
    }

    fun stepMonth(delta: Int) {
        var m = selectedMonth + delta
        var y = selectedYear
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        selectedMonth = m
        selectedYear = y
    }

    val readingsThisCycle = remember(allReadings, selectedMonth, selectedYear) {
        allReadings.filter { it.month == selectedMonth && it.year == selectedYear }
    }

    val summary = remember(rooms, readingsThisCycle, selectedMonth, selectedYear) {
        UtilityBillingCalculator.summarizeCycle(rooms, readingsThisCycle, selectedMonth, selectedYear)
    }

    val filteredRooms = remember(rooms, readingsThisCycle, paymentFilter, searchQuery) {
        UtilityBillingCalculator.filterRooms(rooms, readingsThisCycle, paymentFilter, searchQuery)
    }

    val overdueUnpaidReadings = remember(allReadings, rooms, selectedMonth, selectedYear) {
        repository.getOverdueUnpaidReadings(selectedMonth, selectedYear)
    }

    val isDark = MaterialTheme.colorScheme.surface == DarkCard

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Sổ Thu Tiền Trọ",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (pagerState.currentPage == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showAddRoomDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(24.dp),
                    icon = {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm phòng mới")
                    },
                    text = {
                        Text("Thêm phòng mới", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. THANH THÔNG TIN KHU TRỌ, ĐƠN GIÁ CỐ ĐỊNH & CHỌN KỲ THÁNG/NĂM
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meterGroup.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "🚪 ${rooms.size} phòng • 👥 ${summary.totalOccupants} người ở",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Bộ chuyển kỳ Tháng/Năm linh hoạt
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { stepMonth(-1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Tháng trước"
                                )
                            }
                            Text(
                                text = "Tháng ${selectedMonth.toString().padStart(2, '0')}/$selectedYear",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { stepMonth(1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Tháng sau"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nút lớn Thiết lập giá cố định rõ ràng cho người lớn tuổi (không bị rớt chữ khi bật A+)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .clickable { showPriceSettingsDialog = true }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val waterRateText = if (meterGroup.waterBillingMode == WaterBillingMode.PER_PERSON) {
                            "💧 ${NumberFormatUtils.formatVnd(meterGroup.defaultWaterPricePerPerson)} đ/người"
                        } else {
                            "💧 ${NumberFormatUtils.formatVnd(meterGroup.defaultWaterPrice)} đ/m³"
                        }
                        Text(
                            text = "⚡ ${NumberFormatUtils.formatVnd(meterGroup.defaultUnitPrice)} đ/kWh  •  $waterRateText",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Cài giá",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 2. TAB CHUYỂN ĐỔI (Bấm hoặc vuốt ngang đều mượt)
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(0) }
                    },
                    text = {
                        Text(
                            text = "Thu Tiền Phòng (${rooms.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
                Tab(
                    selected = pagerState.currentPage == 1,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(1) }
                    },
                    text = {
                        Text(
                            text = "Lịch Sử & So Sánh Tháng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
            }

            // 3. NỘI DUNG THEO TAB (Vuốt trái/phải & cuộn mượt như smartphone)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .smartphonePagerSwipe(pagerState)
            ) { page ->
                if (page == 0) {
                    val roomListState = rememberLazyListState()
                    val filterRowState = rememberLazyListState()

                    LazyColumn(
                        state = roomListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .smartphoneSwipeScroll(roomListState),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    // Thẻ tổng kết thu tiền & công nợ tháng đang chọn
                    item {
                        CycleSummaryHeroCard(
                            summary = summary,
                            onFilterPaid = { paymentFilter = PaymentFilter.PAID },
                            onFilterUnpaid = { paymentFilter = PaymentFilter.UNPAID }
                        )
                    }

                    // Cảnh báo nợ tồn từ các tháng trước (nếu có người chưa đóng tiền kỳ cũ)
                    if (overdueUnpaidReadings.isNotEmpty()) {
                        item {
                            OverdueDebtBanner(
                                overdueReadings = overdueUnpaidReadings,
                                rooms = rooms,
                                onJumpToCycle = { m, y ->
                                    selectedMonth = m
                                    selectedYear = y
                                    paymentFilter = PaymentFilter.UNPAID
                                },
                                onQuickMarkPaid = { readingId ->
                                    repository.setPaidStatus(readingId, true)
                                    refreshData()
                                }
                            )
                        }
                    }

                    // Thanh tìm kiếm & Bộ lọc Check Thu Tiền
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        "Tìm theo số phòng, họ tên người ở, SĐT...",
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Xóa tìm kiếm", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            LazyRow(
                                state = filterRowState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.smartphoneSwipeScroll(filterRowState, orientation = Orientation.Horizontal)
                            ) {
                                val chipItems = listOf(
                                    PaymentFilter.ALL to "Tất cả (${rooms.size})",
                                    PaymentFilter.UNPAID to "Chưa thu (${summary.unpaidRoomsCount})",
                                    PaymentFilter.PAID to "Đã thu (${summary.paidRoomsCount})",
                                    PaymentFilter.UNRECORDED to "Chưa ghi số (${summary.unrecordedRoomsCount})"
                                )
                                items(chipItems) { (filterType, label) ->
                                    val selected = paymentFilter == filterType
                                    FilterChip(
                                        selected = selected,
                                        onClick = { paymentFilter = filterType },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else if (isDark) Color.White else Color.Unspecified
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = when (filterType) {
                                                PaymentFilter.UNPAID -> Tier5Red
                                                PaymentFilter.PAID -> Tier1Green
                                                else -> MaterialTheme.colorScheme.primary
                                            },
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredRooms.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (paymentFilter) {
                                        PaymentFilter.UNPAID -> "🎉 Tuyệt vời! Không còn phòng nào nợ tiền trong kỳ này."
                                        PaymentFilter.UNRECORDED -> "✅ Tất cả các phòng đều đã được ghi chỉ số tháng này."
                                        else -> "Không tìm thấy phòng phù hợp."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(filteredRooms, key = { it.id }) { room ->
                            val reading = readingsThisCycle.find { it.roomId == room.id }
                            val prevReading = repository.getLatestPreviousReading(room.id, selectedMonth, selectedYear)

                            RoomUtilityCard(
                                room = room,
                                reading = reading,
                                previousReading = prevReading,
                                onEditRoomClick = { roomToEdit = room },
                                onRecordUtilityClick = { roomToRecordUtility = room },
                                onTogglePaid = { readingId ->
                                    repository.togglePaidStatus(readingId)
                                    refreshData()
                                },
                                onOpenBillClick = { targetReading ->
                                    billDialogTarget = room to targetReading
                                }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(104.dp))
                    }
                }
            } else {
                // TAB 1: LỊCH SỬ LƯU TRÊN MÁY & BIỂU ĐỒ SO SÁNH NHIỀU THÁNG
                val comparisonData = remember(allReadings, rooms, selectedHistoryRoomId, comparisonMonthsCount, comparisonMetric) {
                    repository.getComparisonData(
                        roomId = selectedHistoryRoomId,
                        monthsCount = comparisonMonthsCount,
                        metric = comparisonMetric
                    )
                }
                val historyReadings = remember(allReadings, rooms, selectedHistoryRoomId) {
                    repository.getReadingHistory(roomId = selectedHistoryRoomId)
                }
                val roomMap = remember(rooms) { rooms.associateBy { it.id } }
                val historyListState = rememberLazyListState()
                val historyRoomsRowState = rememberLazyListState()
                val metricRowState = rememberLazyListState()

                LazyColumn(
                    state = historyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .smartphoneSwipeScroll(historyListState),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chọn phòng để xem lịch sử & so sánh nhiều tháng
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Phạm vi đối chiếu nhiều tháng:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(6, 12).forEach { count ->
                                        val isSel = comparisonMonthsCount == count
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .clickable { comparisonMonthsCount = count }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "$count tháng",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            LazyRow(
                                state = historyRoomsRowState,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.smartphoneSwipeScroll(historyRoomsRowState, orientation = Orientation.Horizontal)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedHistoryRoomId == null,
                                        onClick = { selectedHistoryRoomId = null },
                                        label = { Text("Toàn khu trọ", fontSize = 11.sp) }
                                    )
                                }
                                items(rooms) { rm ->
                                    FilterChip(
                                        selected = selectedHistoryRoomId == rm.id,
                                        onClick = { selectedHistoryRoomId = rm.id },
                                        label = { Text(rm.roomNumber, fontSize = 11.sp) }
                                    )
                                }
                            }

                            // Chọn tiêu chí biểu đồ
                            LazyRow(
                                state = metricRowState,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.smartphoneSwipeScroll(metricRowState, orientation = Orientation.Horizontal)
                            ) {
                                items(ComparisonMetric.entries) { m ->
                                    val isSel = comparisonMetric == m
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { comparisonMetric = m },
                                        label = {
                                            Text(
                                                text = m.label,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Biểu đồ cột so sánh nhiều tháng
                    item {
                        val scopeTitle = selectedHistoryRoomId?.let { roomMap[it]?.roomNumber } ?: "Toàn khu trọ"
                        MonthlyComparisonBarChart(
                            items = comparisonData,
                            title = "$scopeTitle • ${comparisonMetric.label}",
                            metric = comparisonMetric
                        )
                    }

                    // Danh sách lịch sử đã lưu trên thiết bị
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📂 Lịch sử hóa đơn đã lưu trong máy (${historyReadings.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    items(historyReadings, key = { it.id }) { record ->
                        val rm = roomMap[record.roomId]
                        if (rm != null) {
                            SavedHistoryBillCard(
                                room = rm,
                                reading = record,
                                onTogglePaid = {
                                    repository.togglePaidStatus(record.id)
                                    refreshData()
                                },
                                onOpenBill = {
                                    billDialogTarget = rm to record
                                }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
            }
        }
    }

    // --- HỘP THOẠI 1: THIẾT LẬP GIÁ CỐ ĐỊNH ---
    if (showPriceSettingsDialog) {
        FixedPriceSettingsDialog(
            meterGroup = meterGroup,
            onDismiss = { showPriceSettingsDialog = false },
            onSave = { updatedGroup ->
                repository.saveMeterGroup(updatedGroup)
                refreshData()
                showPriceSettingsDialog = false
            }
        )
    }

    // --- HỘP THOẠI 2: THÊM HOẶC SỬA PHÒNG TRỌ ---
    if (showAddRoomDialog || roomToEdit != null) {
        RoomFormDialog(
            existingRoom = roomToEdit,
            meterGroup = meterGroup,
            onDismiss = {
                showAddRoomDialog = false
                roomToEdit = null
            },
            onSave = { savedRoom ->
                repository.saveRoom(savedRoom)
                refreshData()
                showAddRoomDialog = false
                roomToEdit = null
            },
            onDelete = { roomId ->
                repository.deleteRoom(roomId)
                refreshData()
                roomToEdit = null
            }
        )
    }

    // --- HỘP THOẠI 3: GHI CHỈ SỐ ĐIỆN & NƯỚC + TIỀN PHÒNG / DỊCH VỤ ---
    roomToRecordUtility?.let { targetRoom ->
        val curReading = readingsThisCycle.find { it.roomId == targetRoom.id }
        val prevReading = repository.getLatestPreviousReading(targetRoom.id, selectedMonth, selectedYear)

        RecordUtilityDialog(
            room = targetRoom,
            meterGroup = meterGroup,
            month = selectedMonth,
            year = selectedYear,
            currentReading = curReading,
            previousReading = prevReading,
            onDismiss = { roomToRecordUtility = null },
            onSave = { newReading, openBillAfterSave ->
                // Đồng bộ số người ở của phòng nếu chủ trọ vừa điều chỉnh
                if (newReading.occupantCount != targetRoom.occupantCount) {
                    repository.saveRoom(targetRoom.copy(occupantCount = newReading.occupantCount))
                }
                repository.saveReading(newReading)
                refreshData()
                roomToRecordUtility = null
                if (openBillAfterSave) {
                    val updatedRoom = repository.getRooms().find { it.id == targetRoom.id } ?: targetRoom
                    billDialogTarget = updatedRoom to newReading
                }
            }
        )
    }

    // --- HỘP THOẠI 4: XEM & GỬI BILL THIẾT KẾ ĐẸP QUA ZALO / APP KHÁC ---
    billDialogTarget?.let { (targetRoom, targetReading) ->
        // Luôn lấy bản ghi mới nhất từ state để cập nhật tức thì khi bấm Check thu tiền
        val liveReading = allReadings.find { it.id == targetReading.id } ?: targetReading
        val prevReading = repository.getLatestPreviousReading(targetRoom.id, liveReading.month, liveReading.year)

        BillReceiptDialog(
            group = meterGroup,
            room = targetRoom,
            reading = liveReading,
            previousReading = prevReading,
            onTogglePaid = {
                repository.togglePaidStatus(liveReading.id)
                refreshData()
            },
            onDismiss = { billDialogTarget = null }
        )
    }
}

@Composable
private fun CycleSummaryHeroCard(
    summary: com.vf5dev.apptinhoadondien.domain.model.CycleBillingSummary,
    onFilterPaid: () -> Unit,
    onFilterUnpaid: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TỔNG PHẢI THU THÁNG ${summary.month.toString().padStart(2, '0')}/${summary.year}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${NumberFormatUtils.formatVnd(summary.totalBilledAmount)} đ",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Đã chốt ${summary.recordedRoomsCount}/${summary.totalRooms} phòng",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "⚡ Điện: ${NumberFormatUtils.formatDecimal(summary.totalElectricKwh, 1)} kWh (${NumberFormatUtils.formatVnd(summary.totalElectricAmount)} đ)  •  💧 Nước: ${NumberFormatUtils.formatDecimal(summary.totalWaterM3, 1)} m³ (${NumberFormatUtils.formatVnd(summary.totalWaterAmount)} đ)",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (summary.totalRoomAndServiceAmount > 0) {
                Text(
                    text = "🏠 Tiền phòng & Dịch vụ gộp: ${NumberFormatUtils.formatVnd(summary.totalRoomAndServiceAmount)} đ",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2 Ô trạng thái ĐÃ THU vs CHƯA THU (chạm để lọc nhanh)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Tier1Green.copy(alpha = 0.14f))
                        .border(1.dp, Tier1Green.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .clickable { onFilterPaid() }
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "✓ ĐÃ THU (${summary.paidRoomsCount} phòng)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Tier1Green
                        )
                        Text(
                            text = "${NumberFormatUtils.formatVnd(summary.paidAmount)} đ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Tier1Green
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Tier5Red.copy(alpha = 0.13f))
                        .border(1.dp, Tier5Red.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .clickable { onFilterUnpaid() }
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "⏳ CHƯA THU (${summary.unpaidRoomsCount} phòng)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Tier5Red
                        )
                        Text(
                            text = "${NumberFormatUtils.formatVnd(summary.unpaidAmount)} đ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Tier5Red
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverdueDebtBanner(
    overdueReadings: List<MonthlyReading>,
    rooms: List<Room>,
    onJumpToCycle: (month: Int, year: Int) -> Unit,
    onQuickMarkPaid: (readingId: String) -> Unit
) {
    val roomMap = remember(rooms) { rooms.associateBy { it.id } }
    val totalOverdue = overdueReadings.sumOf { it.totalAmount }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Tier3Amber.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, Tier3Amber.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "⚠️ Nhắc nợ kỳ trước: Còn ${overdueReadings.size} hóa đơn chưa thu (${NumberFormatUtils.formatVnd(totalOverdue)} đ)",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Tier5Red
            )
            overdueReadings.take(3).forEach { item ->
                val rmName = roomMap[item.roomId]?.roomNumber ?: item.roomId
                val tenant = roomMap[item.roomId]?.tenantName?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• $rmName$tenant - T${item.month}/${item.year}: ${NumberFormatUtils.formatVnd(item.totalAmount)} đ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onJumpToCycle(item.month, item.year) }
                    )
                    TextButton(
                        onClick = { onQuickMarkPaid(item.id) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Check đã thu", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Tier1Green)
                    }
                }
            }
        }
    }
}

@Composable
fun RoomUtilityCard(
    room: Room,
    reading: MonthlyReading?,
    previousReading: MonthlyReading?,
    onEditRoomClick: () -> Unit,
    onRecordUtilityClick: () -> Unit,
    onTogglePaid: (String) -> Unit,
    onOpenBillClick: (MonthlyReading) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                reading == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                reading.isPaid -> Tier1Green.copy(alpha = 0.4f)
                else -> Tier5Red.copy(alpha = 0.4f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // HEADER PHÒNG: Số phòng, Họ tên, Số người ở & Nút Check thu tiền
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = room.roomNumber.replace("Phòng", "").trim().take(4),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = room.roomNumber,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "👥 ${reading?.occupantCount ?: room.occupantCount} người",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Text(
                            text = buildString {
                                append(if (room.tenantName.isNotBlank()) room.tenantName else "Chưa cập nhật tên")
                                if (room.phoneNumber.isNotBlank()) append(" • ${room.phoneNumber}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "✎ Sửa thông tin phòng / người ở",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable { onEditRoomClick() }
                        )
                    }
                }

                // Ô CHECK THU TIỀN TRỰC QUAN
                if (reading != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (reading.isPaid) Tier1Green.copy(alpha = 0.14f)
                                else Tier5Red.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (reading.isPaid) Tier1Green.copy(alpha = 0.4f) else Tier5Red.copy(alpha = 0.4f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onTogglePaid(reading.id) }
                            .padding(end = 8.dp)
                    ) {
                        Checkbox(
                            checked = reading.isPaid,
                            onCheckedChange = { onTogglePaid(reading.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Tier1Green,
                                uncheckedColor = Tier5Red
                            ),
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (reading.isPaid) "ĐÃ THU" else "CHƯA THU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (reading.isPaid) Tier1Green else Tier5Red
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )

            if (reading != null) {
                // Dòng 1: Điện
                UtilitySummaryRow(
                    label = "⚡ Điện: ${NumberFormatUtils.formatDecimal(reading.oldIndex, 1)} ➔ ${NumberFormatUtils.formatDecimal(reading.newIndex, 1)}",
                    subDetail = "${NumberFormatUtils.formatDecimal(reading.consumptionKwh, 1)} kWh × ${NumberFormatUtils.formatVnd(reading.unitPrice)} đ",
                    amount = reading.resolvedElectricAmount
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Dòng 2: Nước
                if (reading.waterBillingMode == WaterBillingMode.PER_PERSON) {
                    UtilitySummaryRow(
                        label = "💧 Nước: Khoán theo người",
                        subDetail = "${reading.occupantCount} người × ${NumberFormatUtils.formatVnd(reading.waterUnitPrice)} đ/người",
                        amount = reading.waterAmount
                    )
                } else {
                    UtilitySummaryRow(
                        label = "💧 Nước: ${NumberFormatUtils.formatDecimal(reading.waterOldIndex, 1)} ➔ ${NumberFormatUtils.formatDecimal(reading.waterNewIndex, 1)}",
                        subDetail = "${NumberFormatUtils.formatDecimal(reading.waterConsumptionM3, 1)} m³ × ${NumberFormatUtils.formatVnd(reading.waterUnitPrice)} đ",
                        amount = reading.waterAmount
                    )
                }

                // Dòng 3: Tiền phòng & Phí dịch vụ (nếu có gộp)
                if (reading.fixedAndServiceAmount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val parts = mutableListOf<String>()
                    if (reading.roomRent > 0) parts.add("Phòng ${NumberFormatUtils.formatVnd(reading.roomRent)}")
                    if (reading.wifiFee > 0) {
                        val wifiText = if (reading.wifiBillingMode == WifiBillingMode.PER_PERSON && reading.wifiUnitPrice > 0) {
                            "Wifi ${NumberFormatUtils.formatVnd(reading.wifiFee)} (${reading.occupantCount}ng)"
                        } else {
                            "Wifi ${NumberFormatUtils.formatVnd(reading.wifiFee)}"
                        }
                        parts.add(wifiText)
                    }
                    if (reading.trashFee > 0) parts.add("Rác ${NumberFormatUtils.formatVnd(reading.trashFee)}")
                    if (reading.otherFee > 0) parts.add("Khác ${NumberFormatUtils.formatVnd(reading.otherFee)}")

                    UtilitySummaryRow(
                        label = "🏠 Tiền phòng & Dịch vụ",
                        subDetail = parts.joinToString(" • "),
                        amount = reading.fixedAndServiceAmount
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Khối Tổng cộng + Nút Gửi Bill & Sửa chỉ số
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TỔNG PHẢI THU:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (reading.note.isNotBlank()) {
                            Text(
                                text = "📝 ${reading.note}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "${NumberFormatUtils.formatVnd(reading.totalAmount)} đ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (reading.isPaid) Tier1Green else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onRecordUtilityClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Sửa chỉ số", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onOpenBillClick(reading) },
                        modifier = Modifier.weight(1.25f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Gửi hóa đơn", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                // Chưa ghi chỉ số cho kỳ tháng này
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chưa ghi chỉ số Điện & Nước tháng này",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val oldE = previousReading?.newIndex ?: room.initialMeterValue
                        val oldW = previousReading?.waterNewIndex ?: room.initialWaterMeterValue
                        Text(
                            text = "Số cũ: ⚡ ${NumberFormatUtils.formatDecimal(oldE, 1)} kWh • 💧 ${NumberFormatUtils.formatDecimal(oldW, 1)} m³",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }

                    Button(
                        onClick = onRecordUtilityClick,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("+ GHI ĐIỆN NƯỚC", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilitySummaryRow(
    label: String,
    subDetail: String,
    amount: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subDetail,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "${NumberFormatUtils.formatVnd(amount)} đ",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SavedHistoryBillCard(
    room: Room,
    reading: MonthlyReading,
    onTogglePaid: () -> Unit,
    onOpenBill: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${room.roomNumber} • Tháng ${reading.month.toString().padStart(2, '0')}/${reading.year}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${room.tenantName.ifBlank { "Khách thuê" }} (${reading.occupantCount} người)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (reading.isPaid) Tier1Green.copy(alpha = 0.14f) else Tier5Red.copy(alpha = 0.14f))
                        .clickable { onTogglePaid() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (reading.isPaid) "✓ ĐÃ THU" else "⏳ CHƯA THU",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (reading.isPaid) Tier1Green else Tier5Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "⚡ ${NumberFormatUtils.formatDecimal(reading.consumptionKwh, 1)} kWh (${NumberFormatUtils.formatVnd(reading.resolvedElectricAmount)} đ) • 💧 ${NumberFormatUtils.formatDecimal(reading.waterConsumptionM3, 1)} m³ (${NumberFormatUtils.formatVnd(reading.waterAmount)} đ)" +
                    if (reading.fixedAndServiceAmount > 0) " • 🏠 Phòng/DV: ${NumberFormatUtils.formatVnd(reading.fixedAndServiceAmount)} đ" else "",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng: ${NumberFormatUtils.formatVnd(reading.totalAmount)} đ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                TextButton(
                    onClick = onOpenBill,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xem & Gửi Bill", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
