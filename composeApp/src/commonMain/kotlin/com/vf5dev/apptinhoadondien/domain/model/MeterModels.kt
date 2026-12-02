package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

enum class MeterGroupType(val title: String) {
    HOUSEHOLD("Hộ gia đình"),
    RENTAL("Nhà trọ / Cho thuê")
}

@Serializable
data class MeterGroup(
    val id: String = "default_group",
    val name: String = "Khu trọ An Bình",
    val type: MeterGroupType = MeterGroupType.RENTAL,
    val defaultUnitPrice: Double = 3500.0, // Đơn giá điện chủ trọ định giá (đ/kWh)
    val billingDay: Int = 15 // Ngày chốt số điện hàng tháng
)

@Serializable
data class Room(
    val id: String,
    val groupId: String,
    val roomNumber: String, // Ví dụ: "Phòng 101", "Phòng 102"
    val tenantName: String = "", // Tên người thuê
    val phoneNumber: String = "",
    val customPrice: Double? = null, // null = dùng defaultUnitPrice của MeterGroup
    val initialMeterValue: Double = 0.0, // Chỉ số công tơ lúc bắt đầu nhận phòng
    val isActive: Boolean = true
) {
    fun getEffectivePrice(groupDefaultPrice: Double): Double {
        return customPrice ?: groupDefaultPrice
    }
}

@Serializable
data class MonthlyReading(
    val id: String,
    val roomId: String,
    val month: Int, // 1..12
    val year: Int,  // Ví dụ 2026
    val oldIndex: Double, // Chỉ số cũ (lấy từ newIndex của kỳ trước)
    val newIndex: Double, // Chỉ số mới ghi
    val consumptionKwh: Double, // = newIndex - oldIndex
    val unitPrice: Double, // Đơn giá tại thời điểm ghi
    val totalAmount: Double, // = consumptionKwh * unitPrice (hoặc tính theo bậc thang nếu là gia đình)
    val isPaid: Boolean = false, // Đã thanh toán tiền điện chưa
    val recordedAt: Long = 0L,
    val note: String = ""
)

data class MonthlyComparisonItem(
    val month: Int,
    val year: Int,
    val label: String, // "T9", "T10", "T11"
    val consumptionKwh: Double,
    val totalAmount: Double,
    val diffKwhFromPrevious: Double = 0.0,
    val diffPercentFromPrevious: Double = 0.0,
    val isHighest: Boolean = false
)
