package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class KhachHang(
    val id: Long = 0,
    val maKhachHang: String = "",
    val tenKhachHang: String = "",
    val diaChi: String = "",
    val loaiKhang: String = LoaiKhachHang.SHBT.code,
    val soHo: Double = 1.0,
    val hsNhan: Int = 1,
    val chiSoCu: Double = 0.0,
    val chiSoMoi: Double = 0.0,
    val sanLuong: Int = 0,
    val soNgay: Int = 30,
    val ngayFrom: String = "",
    val ngayTo: String = "",
    val tongTien: Double = 0.0,
    val thueVat: Double = 0.0,
    val vatRate: Double = 0.08,
    val chuoiGia: String = "",
    val ngayTao: Long = 0,
    val ghiChu: String = ""
)

@Serializable
data class ChatMessage(
    val id: String = "",
    val text: String,
    val isFromBot: Boolean,
    val suggestions: List<String> = emptyList(),
    val timestamp: Long = 0
)

@Serializable
data class AiAnalysisResult(
    val totalKwh: Int = 0,
    val totalMoney: Double = 0.0,
    val avgKwhPerDay: Double = 0.0,
    val avgMoneyPerDay: Double = 0.0,
    val avgPricePerKwh: Double = 0.0,
    val projected30DaysKwh: Double = 0.0,
    val projected30DaysMoney: Double = 0.0,
    val highestTier: Int = 1,
    val kwhInHighestTier: Double = 0.0,
    val moneyInHighestTier: Double = 0.0,
    val potentialSavingsMoney: Double = 0.0,
    val adviceList: List<String> = emptyList(),
    val summary: String = ""
)
