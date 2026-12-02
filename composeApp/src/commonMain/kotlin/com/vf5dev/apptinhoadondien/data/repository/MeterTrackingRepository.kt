package com.vf5dev.apptinhoadondien.data.repository

import com.russhwolf.settings.Settings
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.MeterGroupType
import com.vf5dev.apptinhoadondien.domain.model.MonthlyComparisonItem
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.Room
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
    private val KEY_INITIALIZED = "meter_seed_initialized_v1"

    init {
        if (!settings.getBoolean(KEY_INITIALIZED, false)) {
            seedInitialData()
            settings.putBoolean(KEY_INITIALIZED, true)
        }
    }

    private fun seedInitialData() {
        val defaultGroup = MeterGroup(
            id = "rental_group_1",
            name = "Nhà trọ Hạnh Phúc (4 Phòng)",
            type = MeterGroupType.RENTAL,
            defaultUnitPrice = 3500.0,
            billingDay = 15
        )
        saveMeterGroup(defaultGroup)

        val rooms = listOf(
            Room("room_101", defaultGroup.id, "Phòng 101", "Nguyễn Văn An", "0912345678", initialMeterValue = 1200.0),
            Room("room_102", defaultGroup.id, "Phòng 102", "Trần Thị Bình", "0987654321", initialMeterValue = 950.0),
            Room("room_201", defaultGroup.id, "Phòng 201", "Lê Hoàng Long", "0903112233", initialMeterValue = 1840.0),
            Room("room_202", defaultGroup.id, "Phòng 202", "Phạm Quỳnh Như", "0934556677", customPrice = 3800.0, initialMeterValue = 600.0) // Phòng máy lạnh
        )
        saveRooms(rooms)

        // Seed dữ liệu 3 tháng gần nhất (Tháng 9, 10, 11/2026) để có biểu đồ so sánh tức thì
        val seedReadings = listOf(
            // Tháng 9/2026
            MonthlyReading("read_101_9", "room_101", 9, 2026, 1200.0, 1340.0, 140.0, 3500.0, 490000.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_102_9", "room_102", 9, 2026, 950.0, 1060.0, 110.0, 3500.0, 385000.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_201_9", "room_201", 9, 2026, 1840.0, 2050.0, 210.0, 3500.0, 735000.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_202_9", "room_202", 9, 2026, 600.0, 785.0, 185.0, 3800.0, 703000.0, true, note = "Đã thu đủ"),

            // Tháng 10/2026
            MonthlyReading("read_101_10", "room_101", 10, 2026, 1340.0, 1495.0, 155.0, 3500.0, 542500.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_102_10", "room_102", 10, 2026, 1060.0, 1155.0, 95.0, 3500.0, 332500.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_201_10", "room_201", 10, 2026, 2050.0, 2290.0, 240.0, 3500.0, 840000.0, true, note = "Đã thu đủ"),
            MonthlyReading("read_202_10", "room_202", 10, 2026, 785.0, 980.0, 195.0, 3800.0, 741000.0, true, note = "Đã thu đủ"),

            // Tháng 11/2026 (Tháng hiện tại - Đang thu)
            MonthlyReading("read_101_11", "room_101", 11, 2026, 1495.0, 1665.0, 170.0, 3500.0, 595000.0, false, note = "Chờ chuyển khoản"),
            MonthlyReading("read_102_11", "room_102", 11, 2026, 1155.0, 1260.0, 105.0, 3500.0, 367500.0, true, note = "Đã thu tiền mặt"),
            MonthlyReading("read_201_11", "room_201", 11, 2026, 2290.0, 2560.0, 270.0, 3500.0, 945000.0, false, note = "Nhắc nợ")
            // Phòng 202 chưa ghi số tháng 11 để demo nút "Nhập số"
        )
        saveAllReadings(seedReadings)
    }

    // --- METER GROUP ---
    fun getMeterGroup(): MeterGroup {
        val str = settings.getStringOrNull(KEY_METER_GROUP) ?: return MeterGroup()
        return try {
            json.decodeFromString<MeterGroup>(str)
        } catch (e: Exception) {
            MeterGroup()
        }
    }

    fun saveMeterGroup(group: MeterGroup) {
        settings.putString(KEY_METER_GROUP, json.encodeToString(group))
    }

    // --- ROOMS ---
    fun getRooms(): List<Room> {
        val str = settings.getStringOrNull(KEY_ROOMS) ?: return emptyList()
        return try {
            json.decodeFromString<List<Room>>(str).filter { it.isActive }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveRoom(room: Room) {
        val current = getRooms().toMutableList()
        val index = current.indexOfFirst { it.id == room.id }
        if (index >= 0) {
            current[index] = room
        } else {
            current.add(room)
        }
        saveRooms(current)
    }

    fun deleteRoom(roomId: String) {
        val current = getRooms().map {
            if (it.id == roomId) it.copy(isActive = false) else it
        }
        saveRooms(current)
    }

    private fun saveRooms(rooms: List<Room>) {
        settings.putString(KEY_ROOMS, json.encodeToString(rooms))
    }

    // --- READINGS ---
    fun getAllReadings(): List<MonthlyReading> {
        val str = settings.getStringOrNull(KEY_READINGS) ?: return emptyList()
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
     * Tìm chỉ số của kỳ trước gần nhất để tự động điền vào "Chỉ số cũ"
     */
    fun getLatestPreviousReading(roomId: String, currentMonth: Int, currentYear: Int): MonthlyReading? {
        val roomReadings = getAllReadings()
            .filter { it.roomId == roomId }
            .filter { (it.year < currentYear) || (it.year == currentYear && it.month < currentMonth) }
            .sortedWith(compareByDescending<MonthlyReading> { it.year }.thenByDescending { it.month })

        return roomReadings.firstOrNull()
    }

    fun saveReading(reading: MonthlyReading) {
        val current = getAllReadings().toMutableList()
        val index = current.indexOfFirst { it.id == reading.id || (it.roomId == reading.roomId && it.month == reading.month && it.year == reading.year) }
        if (index >= 0) {
            current[index] = reading
        } else {
            current.add(reading)
        }
        saveAllReadings(current)
    }

    fun togglePaidStatus(readingId: String) {
        val current = getAllReadings().map {
            if (it.id == readingId) it.copy(isPaid = !it.isPaid) else it
        }
        saveAllReadings(current)
    }

    private fun saveAllReadings(readings: List<MonthlyReading>) {
        settings.putString(KEY_READINGS, json.encodeToString(readings))
    }

    /**
     * Tính toán số liệu biểu đồ cột so sánh qua các tháng (cho cả khu trọ hoặc 1 phòng cụ thể)
     */
    fun getComparisonData(roomId: String? = null, monthsCount: Int = 6): List<MonthlyComparisonItem> {
        val all = getAllReadings()
        val filtered = if (roomId != null) all.filter { it.roomId == roomId } else all

        // Nhóm theo (Năm, Tháng)
        val grouped = filtered.groupBy { "${it.year}-${it.month.toString().padStart(2, '0')}" }
            .toSortedMap()

        val rawList = grouped.entries.toList().takeLast(monthsCount).map { entry ->
            val readingsInMonth = entry.value
            val first = readingsInMonth.first()
            val totalKwh = readingsInMonth.sumOf { it.consumptionKwh }
            val totalMoney = readingsInMonth.sumOf { it.totalAmount }
            MonthlyComparisonItem(
                month = first.month,
                year = first.year,
                label = "T${first.month}",
                consumptionKwh = totalKwh,
                totalAmount = totalMoney
            )
        }

        if (rawList.isEmpty()) return emptyList()

        val maxKwh = rawList.maxOfOrNull { it.consumptionKwh } ?: 1.0

        // Tính % chênh lệch so với tháng trước
        return rawList.mapIndexed { index, item ->
            val prevKwh = if (index > 0) rawList[index - 1].consumptionKwh else item.consumptionKwh
            val diffKwh = item.consumptionKwh - prevKwh
            val diffPercent = if (prevKwh > 0) (diffKwh / prevKwh) * 100.0 else 0.0

            item.copy(
                diffKwhFromPrevious = diffKwh,
                diffPercentFromPrevious = diffPercent,
                isHighest = item.consumptionKwh == maxKwh && maxKwh > 0
            )
        }
    }
}
