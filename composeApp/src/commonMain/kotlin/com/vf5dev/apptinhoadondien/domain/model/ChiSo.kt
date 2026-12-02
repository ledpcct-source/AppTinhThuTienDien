package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ChiSo(
    val stt: Int,
    val khoangKwh: String = "",
    val sLuongBac: Double = 0.0,
    val donGia: Double = 0.0,
    val thanhTien: Double = 0.0,
    val dinhMucApDung: Double = 0.0,
    val moTa: String = ""
)
