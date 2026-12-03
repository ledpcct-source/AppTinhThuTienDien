package com.vf5dev.apptinhoadondien

import com.russhwolf.settings.Settings
import com.vf5dev.apptinhoadondien.data.repository.CalculationHistoryRepository
import com.vf5dev.apptinhoadondien.data.repository.MeterTrackingRepository
import com.vf5dev.apptinhoadondien.domain.ai.ElectricityChatEngine
import com.vf5dev.apptinhoadondien.domain.calculation.UtilityBillingCalculator
import com.vf5dev.apptinhoadondien.domain.model.ComparisonMetric
import com.vf5dev.apptinhoadondien.domain.model.KhachHang
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.PaymentFilter
import com.vf5dev.apptinhoadondien.domain.model.Room
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class InMemoryTestSettings : Settings {
    private val map = mutableMapOf<String, Any>()
    override val keys: Set<String> get() = map.keys
    override val size: Int get() = map.size
    override fun clear() = map.clear()
    override fun remove(key: String) { map.remove(key) }
    override fun hasKey(key: String): Boolean = map.containsKey(key)

    override fun putInt(key: String, value: Int) { map[key] = value }
    override fun getInt(key: String, defaultValue: Int): Int = (map[key] as? Int) ?: defaultValue
    override fun getIntOrNull(key: String): Int? = map[key] as? Int

    override fun putLong(key: String, value: Long) { map[key] = value }
    override fun getLong(key: String, defaultValue: Long): Long = (map[key] as? Long) ?: defaultValue
    override fun getLongOrNull(key: String): Long? = map[key] as? Long

    override fun putString(key: String, value: String) { map[key] = value }
    override fun getString(key: String, defaultValue: String): String = (map[key] as? String) ?: defaultValue
    override fun getStringOrNull(key: String): String? = map[key] as? String

    override fun putFloat(key: String, value: Float) { map[key] = value }
    override fun getFloat(key: String, defaultValue: Float): Float = (map[key] as? Float) ?: defaultValue
    override fun getFloatOrNull(key: String): Float? = map[key] as? Float

    override fun putDouble(key: String, value: Double) { map[key] = value }
    override fun getDouble(key: String, defaultValue: Double): Double = (map[key] as? Double) ?: defaultValue
    override fun getDoubleOrNull(key: String): Double? = map[key] as? Double

    override fun putBoolean(key: String, value: Boolean) { map[key] = value }
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = (map[key] as? Boolean) ?: defaultValue
    override fun getBooleanOrNull(key: String): Boolean? = map[key] as? Boolean
}

class UtilityBillingCalculatorTest {

    @Test
    fun testFixedPriceElectricWaterAndOptionalFeesCalculation() {
        // Điện: (1350 - 1200) = 150 kWh * 3.500đ = 525.000đ
        // Nước: (48 - 40) = 8 m³ * 15.000đ = 120.000đ
        // Tiền phòng: 2.200.000đ + Wifi: 50.000đ + Rác: 30.000đ = 2.280.000đ
        // Tổng phải thu: 525.000 + 120.000 + 2.280.000 = 2.925.000đ
        val reading = UtilityBillingCalculator.createMonthlyReading(
            id = "read_101_12_2026",
            roomId = "room_101",
            month = 12,
            year = 2026,
            occupantCount = 2,
            electricOldIndex = 1200.0,
            electricNewIndex = 1350.0,
            electricUnitPrice = 3500.0,
            waterOldIndex = 40.0,
            waterNewIndex = 48.0,
            waterUnitPrice = 15000.0,
            roomRent = 2200000.0,
            wifiFee = 50000.0,
            trashFee = 30000.0,
            otherFee = 0.0,
            isPaid = false
        )

        assertEquals(150.0, reading.consumptionKwh)
        assertEquals(525000.0, reading.electricAmount)
        assertEquals(8.0, reading.waterConsumptionM3)
        assertEquals(120000.0, reading.waterAmount)
        assertEquals(2280000.0, reading.fixedAndServiceAmount)
        assertEquals(2925000.0, reading.totalAmount)
        assertFalse(reading.isPaid)
    }

    @Test
    fun testCycleSummaryAndUnpaidTenantFiltering() {
        val rooms = listOf(
            Room("r1", "g1", "Phòng 101", "Nguyễn Văn An", "0911", occupantCount = 2),
            Room("r2", "g1", "Phòng 102", "Trần Thị Bình", "0922", occupantCount = 1),
            Room("r3", "g1", "Phòng 103", "Lê Hoàng Long", "0933", occupantCount = 3)
        )

        val r1Bill = UtilityBillingCalculator.createMonthlyReading(
            id = "b1", roomId = "r1", month = 12, year = 2026, occupantCount = 2,
            electricOldIndex = 100.0, electricNewIndex = 200.0, electricUnitPrice = 3500.0,
            waterOldIndex = 10.0, waterNewIndex = 15.0, waterUnitPrice = 15000.0,
            isPaid = true
        ) // 350.000 + 75.000 = 425.000 (Đã thu)

        val r2Bill = UtilityBillingCalculator.createMonthlyReading(
            id = "b2", roomId = "r2", month = 12, year = 2026, occupantCount = 1,
            electricOldIndex = 50.0, electricNewIndex = 130.0, electricUnitPrice = 3500.0,
            waterOldIndex = 5.0, waterNewIndex = 9.0, waterUnitPrice = 15000.0,
            isPaid = false
        ) // 280.000 + 60.000 = 340.000 (Chưa thu)

        // Phòng 103 chưa ghi số
        val cycleReadings = listOf(r1Bill, r2Bill)
        val summary = UtilityBillingCalculator.summarizeCycle(rooms, cycleReadings, 12, 2026)

        assertEquals(3, summary.totalRooms)
        assertEquals(6, summary.totalOccupants)
        assertEquals(2, summary.recordedRoomsCount)
        assertEquals(1, summary.unrecordedRoomsCount)
        assertEquals(1, summary.paidRoomsCount)
        assertEquals(1, summary.unpaidRoomsCount)
        assertEquals(425000.0, summary.paidAmount)
        assertEquals(340000.0, summary.unpaidAmount)
        assertEquals(765000.0, summary.totalBilledAmount)

        // Lọc những người CHƯA THU TIỀN
        val unpaidRooms = UtilityBillingCalculator.filterRooms(rooms, cycleReadings, PaymentFilter.UNPAID)
        assertEquals(1, unpaidRooms.size)
        assertEquals("Phòng 102", unpaidRooms.first().roomNumber)

        // Lọc phòng CHƯA GHI SỐ
        val unrecordedRooms = UtilityBillingCalculator.filterRooms(rooms, cycleReadings, PaymentFilter.UNRECORDED)
        assertEquals(1, unrecordedRooms.size)
        assertEquals("Phòng 103", unrecordedRooms.first().roomNumber)

        // Tìm kiếm không dấu theo họ tên
        val searched = UtilityBillingCalculator.filterRooms(rooms, cycleReadings, PaymentFilter.ALL, "tran thi binh")
        assertEquals(1, searched.size)
        assertEquals("r2", searched.first().id)
    }

    @Test
    fun testPersistentHistoryAndShareableBillText() {
        val repo = MeterTrackingRepository(settings = InMemoryTestSettings())
        val rooms = repo.getRooms()
        assertTrue(rooms.isNotEmpty())

        // Dữ liệu mẫu khởi tạo sẵn 5 tháng lịch sử trên thiết bị
        val comparison = repo.getComparisonData(roomId = "room_101", monthsCount = 6, metric = ComparisonMetric.TOTAL_MONEY)
        assertEquals(5, comparison.size)

        // Kiểm tra check thu tiền cập nhật bền vững
        val unpaidBefore = repo.getReadingsForCycle(12, 2026).filter { !it.isPaid }
        assertTrue(unpaidBefore.isNotEmpty())
        val targetId = unpaidBefore.first().id
        repo.togglePaidStatus(targetId)
        val updated = repo.getAllReadings().first { it.id == targetId }
        assertTrue(updated.isPaid)
        assertTrue(updated.paidAt != null)

        // Kiểm tra nội dung Bill xuất chia sẻ Zalo
        val group: MeterGroup = repo.getMeterGroup()
        val room = rooms.first { it.id == updated.roomId }
        val shareText = UtilityBillingCalculator.formatShareableBillText(group, room, updated)
        assertTrue(shareText.contains(room.roomNumber))
        assertTrue(shareText.contains("TIỀN ĐIỆN"))
        assertTrue(shareText.contains("TIỀN NƯỚC"))
        assertTrue(shareText.contains("TỔNG CỘNG"))
    }

    @Test
    fun testChatbotFriendlyVietnameseAndCalculationHistoryPersistence() {
        val prompts = listOf(
            "",
            "Cách ghi điện nước & gửi Zalo",
            "Bảng giá 5 bậc mới",
            "Cách tính theo số ngày",
            "Thuế VAT là bao nhiêu?",
            "Cách tính chỉ số cũ mới",
            "Mẹo giảm tiền máy lạnh"
        )
        for (p in prompts) {
            val reply = ElectricityChatEngine.processQuery(p)
            assertFalse(reply.text.contains("**"), "Không được chứa ký tự ** thô trong câu trả lời: $p")
            assertFalse(reply.text.contains("$$"), "Không được chứa mã LaTeX $$ thô trong câu trả lời: $p")
            assertFalse(reply.text.contains("\\frac"), "Không được chứa mã \\frac trong câu trả lời: $p")
        }

        val calcRepo = CalculationHistoryRepository(settings = InMemoryTestSettings())
        val initialCount = calcRepo.getAll().size
        calcRepo.addRecord(
            KhachHang(
                tenKhachHang = "Điện nhà tháng 12",
                loaiKhang = LoaiKhachHang.SHBT.code,
                sanLuong = 220,
                tongTien = 520000.0
            )
        )
        val afterAdd = calcRepo.getAll()
        assertEquals(initialCount + 1, afterAdd.size)
        assertEquals("Điện nhà tháng 12", afterAdd.first().tenKhachHang)
    }
}
