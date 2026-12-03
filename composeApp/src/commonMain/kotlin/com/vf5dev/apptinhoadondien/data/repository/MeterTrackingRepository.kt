package com.vf5dev.apptinhoadondien.data.repository

import com.russhwolf.settings.Settings
import com.vf5dev.apptinhoadondien.domain.calculation.UtilityBillingCalculator
import com.vf5dev.apptinhoadondien.domain.model.ComparisonMetric
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.MeterGroupType
import com.vf5dev.apptinhoadondien.domain.model.MonthlyComparisonItem
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.Room
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MeterTrackingRepository(
    private val settings: Settings = Settings()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val KEY_METER_GROUP = "meter_group_data"
    private val KEY_ROOMS = "meter_rooms_data"
    private val KEY_READINGS = "meter_readings_data"
    private val KEY_INITIALIZED_V2 = "meter_seed_initialized_v2"
    private val CHUNK_SIZE = 4000

    /**
     * Lưu chuỗi JSON lớn an toàn trên mọi nền tảng (vượt giới hạn 8192 ký tự của Java Preferences trên Desktop)
     */
    private fun putLargeString(baseKey: String, value: String) {
        val oldCount = settings.getIntOrNull("${baseKey}_chunks") ?: 0
        val chunks = if (value.isEmpty()) listOf("") else value.chunked(CHUNK_SIZE)
        settings.putInt("${baseKey}_chunks", chunks.size)
        chunks.forEachIndexed { index, part ->
            settings.putString("${baseKey}_c_$index", part)
        }
        if (oldCount > chunks.size) {
            for (i in chunks.size until oldCount) {
                settings.remove("${baseKey}_c_$i")
            }
        }
        settings.remove(baseKey)
    }

    private fun getLargeString(baseKey: String): String? {
        val count = settings.getIntOrNull("${baseKey}_chunks")
        if (count != null && count > 0) {
            val sb = StringBuilder(count * CHUNK_SIZE)
            for (i in 0 until count) {
                sb.append(settings.getString("${baseKey}_c_$i", ""))
            }
            return sb.toString()
        }
        return settings.getStringOrNull(baseKey)
    }

    init {
        if (!settings.getBoolean(KEY_INITIALIZED_V2, false)) {
            val existingReadings = getAllReadings()
            val hasCustomData = existingReadings.any { it.waterNewIndex > 0.0 || it.roomRent > 0.0 }
            if (!hasCustomData) {
                seedInitialDataV2()
            }
            settings.putBoolean(KEY_INITIALIZED_V2, true)
        }
    }

    private fun seedInitialDataV2() {
        val defaultGroup = MeterGroup(
            id = "rental_group_1",
            name = "Nhà trọ Hạnh Phúc",
            type = MeterGroupType.RENTAL,
            defaultUnitPrice = 3500.0,
            defaultWaterPrice = 15000.0,
            defaultRoomRent = 2200000.0,
            defaultWifiFee = 50000.0,
            defaultTrashFee = 30000.0,
            billingDay = 15,
            bankName = "Vietcombank",
            bankAccountNumber = "1029384756",
            bankAccountHolder = "NGUYEN CHU TRO",
            landlordPhone = "0909123456"
        )
        saveMeterGroup(defaultGroup)

        val rooms = listOf(
            Room(
                id = "room_101",
                groupId = defaultGroup.id,
                roomNumber = "Phòng 101",
                tenantName = "Nguyễn Văn An",
                phoneNumber = "0912345678",
                occupantCount = 2,
                initialMeterValue = 980.0,
                initialWaterMeterValue = 30.0,
                defaultRoomRent = 2200000.0,
                defaultWifiFee = 50000.0,
                defaultTrashFee = 30000.0
            ),
            Room(
                id = "room_102",
                groupId = defaultGroup.id,
                roomNumber = "Phòng 102",
                tenantName = "Trần Thị Bình",
                phoneNumber = "0987654321",
                occupantCount = 1,
                initialMeterValue = 740.0,
                initialWaterMeterValue = 22.0,
                defaultRoomRent = 2000000.0,
                defaultWifiFee = 50000.0,
                defaultTrashFee = 30000.0
            ),
            Room(
                id = "room_201",
                groupId = defaultGroup.id,
                roomNumber = "Phòng 201",
                tenantName = "Lê Hoàng Long",
                phoneNumber = "0903112233",
                occupantCount = 3,
                initialMeterValue = 1420.0,
                initialWaterMeterValue = 45.0,
                defaultRoomRent = 2500000.0,
                defaultWifiFee = 50000.0,
                defaultTrashFee = 30000.0
            ),
            Room(
                id = "room_202",
                groupId = defaultGroup.id,
                roomNumber = "Phòng 202",
                tenantName = "Phạm Quỳnh Như",
                phoneNumber = "0934556677",
                occupantCount = 2,
                customPrice = 3800.0,
                initialMeterValue = 410.0,
                initialWaterMeterValue = 18.0,
                defaultRoomRent = 2600000.0,
                defaultWifiFee = 50000.0,
                defaultTrashFee = 30000.0
            )
        )
        saveRooms(rooms)

        // Seed 5 tháng lịch sử liên tiếp (Tháng 8, 9, 10, 11, 12/2026) để xem biểu đồ so sánh nhiều tháng ngay
        val seedReadings = mutableListOf<MonthlyReading>()

        data class MonthDelta(
            val month: Int,
            val eDeltas: List<Double>,
            val wDeltas: List<Double>,
            val paidFlags: List<Boolean>,
            val notes: List<String>,
            val skipLastRoom: Boolean = false
        )

        val plans = listOf(
            MonthDelta(8, listOf(125.0, 85.0, 190.0, 150.0), listOf(6.0, 4.0, 10.0, 7.0), listOf(true, true, true, true), listOf("Đã thu đủ", "Đã thu đủ", "Đã thu đủ", "Đã thu đủ")),
            MonthDelta(9, listOf(140.0, 95.0, 210.0, 175.0), listOf(7.0, 4.0, 11.0, 8.0), listOf(true, true, true, true), listOf("Đã thu CK", "Đã thu tiền mặt", "Đã thu đủ", "Đã thu đủ")),
            MonthDelta(10, listOf(155.0, 90.0, 235.0, 185.0), listOf(7.0, 5.0, 12.0, 8.0), listOf(true, true, true, true), listOf("Đã thu đủ", "Đã thu đủ", "Đã thu đủ", "Đã thu đủ")),
            MonthDelta(11, listOf(160.0, 100.0, 250.0, 195.0), listOf(8.0, 5.0, 13.0, 9.0), listOf(true, true, false, true), listOf("Đã thu đủ", "Đã thu đủ", "Còn nợ kỳ T11", "Đã thu đủ")),
            MonthDelta(12, listOf(170.0, 105.0, 265.0, 0.0), listOf(8.0, 5.0, 14.0, 0.0), listOf(false, true, false, false), listOf("Chờ chuyển khoản", "Đã thu tiền mặt", "Nhắc thu tiền", ""), skipLastRoom = true)
        )

        val curElectric = rooms.map { it.initialMeterValue }.toMutableList()
        val curWater = rooms.map { it.initialWaterMeterValue }.toMutableList()

        for (plan in plans) {
            for (idx in rooms.indices) {
                if (plan.skipLastRoom && idx == rooms.lastIndex) continue
                val room = rooms[idx]
                val oldE = curElectric[idx]
                val newE = oldE + plan.eDeltas[idx]
                val oldW = curWater[idx]
                val newW = oldW + plan.wDeltas[idx]
                curElectric[idx] = newE
                curWater[idx] = newW

                val isPaid = plan.paidFlags[idx]
                seedReadings.add(
                    UtilityBillingCalculator.createMonthlyReading(
                        id = "read_${room.id}_${plan.month}_2026",
                        roomId = room.id,
                        month = plan.month,
                        year = 2026,
                        occupantCount = room.occupantCount,
                        electricOldIndex = oldE,
                        electricNewIndex = newE,
                        electricUnitPrice = room.getEffectivePrice(defaultGroup.defaultUnitPrice),
                        waterOldIndex = oldW,
                        waterNewIndex = newW,
                        waterUnitPrice = room.getEffectiveWaterPrice(defaultGroup.defaultWaterPrice),
                        roomRent = room.defaultRoomRent,
                        wifiFee = room.defaultWifiFee,
                        trashFee = room.defaultTrashFee,
                        otherFee = 0.0,
                        isPaid = isPaid,
                        paidAt = if (isPaid) 1764500000000L else null,
                        recordedAt = 1764400000000L,
                        note = plan.notes[idx]
                    )
                )
            }
        }

        saveAllReadings(seedReadings)
    }

    // --- METER GROUP ---
    fun getMeterGroup(): MeterGroup {
        val str = getLargeString(KEY_METER_GROUP) ?: return MeterGroup()
        return try {
            json.decodeFromString<MeterGroup>(str)
        } catch (e: Exception) {
            MeterGroup()
        }
    }

    fun saveMeterGroup(group: MeterGroup) {
        putLargeString(KEY_METER_GROUP, json.encodeToString(group))
    }

    // --- ROOMS ---
    fun getAllRoomsIncludingInactive(): List<Room> {
        val str = getLargeString(KEY_ROOMS) ?: return emptyList()
        return try {
            json.decodeFromString<List<Room>>(str)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getRooms(): List<Room> {
        return getAllRoomsIncludingInactive().filter { it.isActive }
    }

    fun saveRoom(room: Room) {
        val current = getAllRoomsIncludingInactive().toMutableList()
        val index = current.indexOfFirst { it.id == room.id }
        if (index >= 0) {
            current[index] = room
        } else {
            current.add(room)
        }
        saveRooms(current)
    }

    fun deleteRoom(roomId: String) {
        val current = getAllRoomsIncludingInactive().map {
            if (it.id == roomId) it.copy(isActive = false) else it
        }
        saveRooms(current)
    }

    private fun saveRooms(rooms: List<Room>) {
        putLargeString(KEY_ROOMS, json.encodeToString(rooms))
    }

    // --- READINGS & HISTORY ---
    fun getAllReadings(): List<MonthlyReading> {
        val str = getLargeString(KEY_READINGS) ?: return emptyList()
        return try {
            json.decodeFromString<List<MonthlyReading>>(str)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getReadingsForCycle(month: Int, year: Int): List<MonthlyReading> {
        return getAllReadings().filter { it.month == month && it.year == year }
    }

    fun getReadingForRoom(roomId: String, month: Int, year: Int): MonthlyReading? {
        return getAllReadings().find { it.roomId == roomId && it.month == month && it.year == year }
    }

    /**
     * Lấy lịch sử hóa đơn nhiều tháng (cho toàn khu hoặc 1 phòng), sắp xếp mới nhất lên đầu
     */
    fun getReadingHistory(roomId: String? = null): List<MonthlyReading> {
        val activeIds = getRooms().map { it.id }.toSet()
        return getAllReadings()
            .filter { it.roomId in activeIds }
            .filter { roomId == null || it.roomId == roomId }
            .sortedWith(
                compareByDescending<MonthlyReading> { it.year }
                    .thenByDescending { it.month }
                    .thenBy { it.roomId }
            )
    }

    /**
     * Lấy danh sách tất cả các hóa đơn CHƯA THU TIỀN từ các tháng trước kỳ đang xem
     */
    fun getOverdueUnpaidReadings(beforeMonth: Int, beforeYear: Int): List<MonthlyReading> {
        val activeIds = getRooms().map { it.id }.toSet()
        return getAllReadings()
            .filter { it.roomId in activeIds && !it.isPaid }
            .filter { (it.year < beforeYear) || (it.year == beforeYear && it.month < beforeMonth) }
            .sortedWith(compareByDescending<MonthlyReading> { it.year }.thenByDescending { it.month })
    }

    /**
     * Tìm bản ghi của kỳ trước gần nhất để tự động điền "Chỉ số điện cũ" và "Chỉ số nước cũ"
     */
    fun getLatestPreviousReading(roomId: String, currentMonth: Int, currentYear: Int): MonthlyReading? {
        return getAllReadings()
            .filter { it.roomId == roomId }
            .filter { (it.year < currentYear) || (it.year == currentYear && it.month < currentMonth) }
            .sortedWith(compareByDescending<MonthlyReading> { it.year }.thenByDescending { it.month })
            .firstOrNull()
    }

    fun saveReading(reading: MonthlyReading) {
        val current = getAllReadings().toMutableList()
        val index = current.indexOfFirst {
            it.id == reading.id || (it.roomId == reading.roomId && it.month == reading.month && it.year == reading.year)
        }
        if (index >= 0) {
            current[index] = reading
        } else {
            current.add(reading)
        }
        saveAllReadings(current)
    }

    fun deleteReading(readingId: String) {
        val current = getAllReadings().filterNot { it.id == readingId }
        saveAllReadings(current)
    }

    fun togglePaidStatus(readingId: String) {
        val nowMillis = Clock.System.now().toEpochMilliseconds()
        val current = getAllReadings().map {
            if (it.id == readingId) {
                val nextPaid = !it.isPaid
                it.copy(isPaid = nextPaid, paidAt = if (nextPaid) nowMillis else null)
            } else {
                it
            }
        }
        saveAllReadings(current)
    }

    fun setPaidStatus(readingId: String, isPaid: Boolean) {
        val nowMillis = Clock.System.now().toEpochMilliseconds()
        val current = getAllReadings().map {
            if (it.id == readingId) {
                it.copy(isPaid = isPaid, paidAt = if (isPaid) nowMillis else null)
            } else {
                it
            }
        }
        saveAllReadings(current)
    }

    private fun saveAllReadings(readings: List<MonthlyReading>) {
        putLargeString(KEY_READINGS, json.encodeToString(readings))
    }

    /**
     * Tính toán số liệu biểu đồ cột so sánh nhiều tháng (cho cả khu trọ hoặc 1 phòng cụ thể)
     */
    fun getComparisonData(
        roomId: String? = null,
        monthsCount: Int = 6,
        metric: ComparisonMetric = ComparisonMetric.TOTAL_MONEY
    ): List<MonthlyComparisonItem> {
        val activeIds = getRooms().map { it.id }.toSet()
        val all = getAllReadings().filter { it.roomId in activeIds }
        val filtered = if (roomId != null) all.filter { it.roomId == roomId } else all

        val grouped = filtered.groupBy { "${it.year}-${it.month.toString().padStart(2, '0')}" }
            .entries
            .sortedBy { it.key }

        val rawList = grouped.takeLast(monthsCount).map { entry ->
            val readingsInMonth = entry.value
            val first = readingsInMonth.first()
            val totalKwh = readingsInMonth.sumOf { it.consumptionKwh }
            val totalWater = readingsInMonth.sumOf { it.waterConsumptionM3 }
            val electricMoney = readingsInMonth.sumOf { it.resolvedElectricAmount }
            val waterMoney = readingsInMonth.sumOf { it.waterAmount }
            val fixedServiceMoney = readingsInMonth.sumOf { it.fixedAndServiceAmount }
            val totalMoney = readingsInMonth.sumOf { it.totalAmount }

            MonthlyComparisonItem(
                month = first.month,
                year = first.year,
                label = "T${first.month}",
                consumptionKwh = totalKwh,
                waterConsumptionM3 = totalWater,
                electricAmount = electricMoney,
                waterAmount = waterMoney,
                roomAndServiceAmount = fixedServiceMoney,
                totalAmount = totalMoney
            )
        }

        if (rawList.isEmpty()) return emptyList()

        fun metricValue(item: MonthlyComparisonItem): Double = when (metric) {
            ComparisonMetric.TOTAL_MONEY -> item.totalAmount
            ComparisonMetric.ELECTRIC_MONEY -> item.electricAmount
            ComparisonMetric.WATER_MONEY -> item.waterAmount
            ComparisonMetric.ELECTRIC_KWH -> item.consumptionKwh
            ComparisonMetric.WATER_M3 -> item.waterConsumptionM3
        }

        val maxMetricVal = rawList.maxOfOrNull { metricValue(it) } ?: 1.0

        return rawList.mapIndexed { index, item ->
            val prev = if (index > 0) rawList[index - 1] else item

            val diffMoney = item.totalAmount - prev.totalAmount
            val diffPercentMoney = if (index > 0 && prev.totalAmount > 0) (diffMoney / prev.totalAmount) * 100.0 else 0.0

            val diffKwh = item.consumptionKwh - prev.consumptionKwh
            val diffPercentKwh = if (index > 0 && prev.consumptionKwh > 0) (diffKwh / prev.consumptionKwh) * 100.0 else 0.0

            val diffWater = item.waterConsumptionM3 - prev.waterConsumptionM3
            val diffPercentWater = if (index > 0 && prev.waterConsumptionM3 > 0) (diffWater / prev.waterConsumptionM3) * 100.0 else 0.0

            val curVal = metricValue(item)
            item.copy(
                diffAmountFromPrevious = diffMoney,
                diffPercentAmountFromPrevious = diffPercentMoney,
                diffKwhFromPrevious = diffKwh,
                diffPercentFromPrevious = diffPercentKwh,
                diffWaterFromPrevious = diffWater,
                diffPercentWaterFromPrevious = diffPercentWater,
                isHighest = curVal == maxMetricVal && maxMetricVal > 0
            )
        }
    }
}
