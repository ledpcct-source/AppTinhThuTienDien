package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

enum class MeterGroupType(val title: String) {
    HOUSEHOLD("Hộ gia đình"),
    RENTAL("Nhà trọ / Cho thuê")
}

enum class PaymentFilter(val label: String) {
    ALL("Tất cả"),
    UNPAID("Chưa thu"),
    PAID("Đã thu"),
    UNRECORDED("Chưa ghi số")
}

enum class ComparisonMetric(val label: String, val unit: String) {
    TOTAL_MONEY("Tổng tiền", "đ"),
    ELECTRIC_MONEY("Tiền điện", "đ"),
    WATER_MONEY("Tiền nước", "đ"),
    ELECTRIC_KWH("Sản lượng điện", "kWh"),
    WATER_M3("Sản lượng nước", "m³")
}

@Serializable
enum class WaterBillingMode(val label: String) {
    BY_METER("Theo đồng hồ (m³)"),
    PER_PERSON("Theo người ở")
}

@Serializable
enum class WifiBillingMode(val label: String) {
    FIXED_PER_ROOM("Cố định theo phòng"),
    PER_PERSON("Theo người ở")
}

@Serializable
data class MeterGroup(
    val id: String = "default_group",
    val name: String = "Nhà trọ Hạnh Phúc",
    val type: MeterGroupType = MeterGroupType.RENTAL,
    val defaultUnitPrice: Double = 3500.0,       // Đơn giá điện cố định (đ/kWh)
    val defaultWaterPrice: Double = 15000.0,     // Đơn giá nước cố định (đ/m³)
    val waterBillingMode: WaterBillingMode = WaterBillingMode.BY_METER, // Hình thức tính tiền nước mặc định
    val defaultWaterPricePerPerson: Double = 70000.0, // Đơn giá nước khoán theo người (đ/người/tháng)
    val defaultRoomRent: Double = 0.0,           // Tiền phòng mặc định toàn khu (tùy chọn)
    val defaultWifiFee: Double = 0.0,            // Phí Wifi mặc định theo phòng (tùy chọn)
    val wifiBillingMode: WifiBillingMode = WifiBillingMode.FIXED_PER_ROOM, // Hình thức tính Wifi mặc định
    val defaultWifiFeePerPerson: Double = 30000.0, // Phí Wifi theo người (đ/người/tháng)
    val defaultTrashFee: Double = 0.0,           // Phí rác / vệ sinh mặc định (tùy chọn)
    val billingDay: Int = 15,                    // Ngày chốt sổ hàng tháng
    val bankName: String = "",                   // Ngân hàng nhận chuyển khoản
    val bankAccountNumber: String = "",          // Số tài khoản ngân hàng
    val bankAccountHolder: String = "",          // Tên chủ tài khoản
    val landlordPhone: String = ""               // Số điện thoại chủ trọ trên Bill
)

@Serializable
data class Room(
    val id: String,
    val groupId: String,
    val roomNumber: String,                      // Ví dụ: "Phòng 101"
    val tenantName: String = "",                 // Họ tên người ở
    val phoneNumber: String = "",                // Số điện thoại liên hệ
    val occupantCount: Int = 1,                  // Số lượng người ở
    val customPrice: Double? = null,             // Đơn giá điện riêng (null = dùng giá cố định chung)
    val customWaterPrice: Double? = null,        // Đơn giá nước theo m³ riêng (null = dùng giá cố định chung)
    val waterBillingMode: WaterBillingMode? = null, // Hình thức tính nước riêng (null = theo khu trọ)
    val customWaterPricePerPerson: Double? = null,  // Đơn giá nước theo người riêng (null = theo khu trọ)
    val initialMeterValue: Double = 0.0,         // Chỉ số công tơ điện ban đầu
    val initialWaterMeterValue: Double = 0.0,    // Chỉ số đồng hồ nước ban đầu
    val defaultRoomRent: Double = 0.0,           // Tiền phòng mặc định của phòng (tùy chọn)
    val defaultWifiFee: Double = 0.0,            // Phí Wifi mặc định của phòng theo phòng (tùy chọn)
    val wifiBillingMode: WifiBillingMode? = null, // Hình thức tính Wifi riêng (null = theo khu trọ)
    val customWifiFeePerPerson: Double? = null,  // Phí Wifi theo người riêng (null = theo khu trọ)
    val defaultTrashFee: Double = 0.0,           // Phí rác mặc định của phòng (tùy chọn)
    val isActive: Boolean = true
) {
    fun getEffectivePrice(groupDefaultPrice: Double): Double {
        return customPrice ?: groupDefaultPrice
    }

    fun getEffectiveWaterPrice(groupDefaultWaterPrice: Double): Double {
        return customWaterPrice ?: groupDefaultWaterPrice
    }

    fun getEffectiveWaterBillingMode(groupDefaultMode: WaterBillingMode): WaterBillingMode {
        return waterBillingMode ?: groupDefaultMode
    }

    fun getEffectiveWaterPricePerPerson(groupDefaultPerPerson: Double): Double {
        return customWaterPricePerPerson ?: groupDefaultPerPerson
    }

    fun getEffectiveRoomRent(groupDefaultRent: Double): Double {
        return if (defaultRoomRent > 0.0) defaultRoomRent else groupDefaultRent
    }

    fun getEffectiveWifiBillingMode(groupDefaultMode: WifiBillingMode): WifiBillingMode {
        return wifiBillingMode ?: groupDefaultMode
    }

    fun getEffectiveWifiFeePerPerson(groupDefaultPerPerson: Double): Double {
        return customWifiFeePerPerson ?: groupDefaultPerPerson
    }

    fun getEffectiveWifiFee(groupDefaultWifi: Double): Double {
        return if (defaultWifiFee > 0.0) defaultWifiFee else groupDefaultWifi
    }

    fun getEffectiveTrashFee(groupDefaultTrash: Double): Double {
        return if (defaultTrashFee > 0.0) defaultTrashFee else groupDefaultTrash
    }
}

@Serializable
data class MonthlyReading(
    val id: String,
    val roomId: String,
    val month: Int,                              // 1..12
    val year: Int,                               // Ví dụ 2026
    val occupantCount: Int = 1,                  // Số lượng người ở tại thời điểm chốt

    // Điện: Số lượng = newIndex - oldIndex; Thành tiền = consumptionKwh * unitPrice
    val oldIndex: Double = 0.0,
    val newIndex: Double = 0.0,
    val consumptionKwh: Double = 0.0,
    val unitPrice: Double = 0.0,
    val electricAmount: Double = 0.0,

    // Nước: Theo đồng hồ (m³) hoặc Khoán theo người ở
    val waterBillingMode: WaterBillingMode = WaterBillingMode.BY_METER,
    val waterOldIndex: Double = 0.0,
    val waterNewIndex: Double = 0.0,
    val waterConsumptionM3: Double = 0.0,
    val waterUnitPrice: Double = 0.0,            // Đơn giá /m³ hoặc đơn giá /người nếu PER_PERSON
    val waterAmount: Double = 0.0,

    // Các khoản thu gộp tùy chọn (Tiền phòng, Wifi, Rác, Dịch vụ khác)
    val roomRent: Double = 0.0,
    val wifiBillingMode: WifiBillingMode = WifiBillingMode.FIXED_PER_ROOM,
    val wifiUnitPrice: Double = 0.0,             // Đơn giá Wifi /người (nếu tính theo người)
    val wifiFee: Double = 0.0,
    val trashFee: Double = 0.0,
    val otherFee: Double = 0.0,

    // Tổng tiền & trạng thái thanh toán
    val totalAmount: Double = 0.0,
    val isPaid: Boolean = false,
    val paidAt: Long? = null,
    val recordedAt: Long = 0L,
    val note: String = ""
) {
    val resolvedElectricAmount: Double
        get() = if (electricAmount > 0.0 || consumptionKwh == 0.0) electricAmount else (consumptionKwh * unitPrice)

    val serviceTotalAmount: Double
        get() = wifiFee + trashFee + otherFee

    val fixedAndServiceAmount: Double
        get() = roomRent + wifiFee + trashFee + otherFee
}

data class CycleBillingSummary(
    val month: Int,
    val year: Int,
    val totalRooms: Int = 0,
    val recordedRoomsCount: Int = 0,
    val unrecordedRoomsCount: Int = 0,
    val paidRoomsCount: Int = 0,
    val unpaidRoomsCount: Int = 0,
    val totalOccupants: Int = 0,
    val totalElectricKwh: Double = 0.0,
    val totalWaterM3: Double = 0.0,
    val totalElectricAmount: Double = 0.0,
    val totalWaterAmount: Double = 0.0,
    val totalRoomAndServiceAmount: Double = 0.0,
    val totalBilledAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val unpaidAmount: Double = 0.0
)

data class MonthlyComparisonItem(
    val month: Int,
    val year: Int,
    val label: String, // "T7", "T8", "T9"...
    val consumptionKwh: Double,
    val waterConsumptionM3: Double = 0.0,
    val electricAmount: Double = 0.0,
    val waterAmount: Double = 0.0,
    val roomAndServiceAmount: Double = 0.0,
    val totalAmount: Double,
    val diffAmountFromPrevious: Double = 0.0,
    val diffPercentAmountFromPrevious: Double = 0.0,
    val diffKwhFromPrevious: Double = 0.0,
    val diffPercentFromPrevious: Double = 0.0,
    val diffWaterFromPrevious: Double = 0.0,
    val diffPercentWaterFromPrevious: Double = 0.0,
    val isHighest: Boolean = false
)
