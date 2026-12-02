package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BacThang(
    val maNhomNN: String,      // Ví dụ: "SHBT_5BAC", "SHBT_6BAC", "NHATRO", "KDDV"
    val stt: Int,              // 1, 2, 3, 4, 5...
    val donGia: Double,        // Đơn giá chưa VAT (đồng/kWh)
    val dinhMuc: Int,          // Số kWh tối đa của bậc (0 nếu là bậc vô cùng)
    val moTa: String = "",      // Ví dụ: "0 - 100 kWh"
    val maGia: String = ""      // Mã nội bộ EVN ví dụ: "4401"
)

enum class HeThongGia(val ma: String, val tenHienThi: String, val soBac: Int) {
    EVN_5_BAC("5_BAC", "Biểu giá 5 bậc mới (QĐ 2892)", 5),
    EVN_6_BAC("6_BAC", "Biểu giá 6 bậc cũ (QĐ 2699)", 6)
}
