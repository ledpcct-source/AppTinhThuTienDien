package com.vf5dev.apptinhoadondien.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class LoaiKhachHang(val code: String, val ten: String, val moTa: String) {
    SHBT("SHBT", "Điện sinh hoạt", "Hộ gia đình sử dụng điện sinh hoạt bậc thang"),
    NHATRO("NHATRO", "Điện nhà trọ", "Người thuê nhà, công nhân, sinh viên"),
    KINHDOANH("KINHDOANH", "Điện kinh doanh", "Kinh doanh dịch vụ, cửa hàng, văn phòng");

    companion object {
        fun fromCode(code: String): LoaiKhachHang {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: SHBT
        }
    }
}

@Serializable
data class KetQuaTinh(
    val loaiKhachHang: LoaiKhachHang = LoaiKhachHang.SHBT,
    val heThongGia: HeThongGia = HeThongGia.EVN_5_BAC,
    val sanLuongTong: Int = 0,
    val soHo: Double = 1.0,
    val hsNhan: Int = 1,
    val soNgaySd: Int = 30,
    val tienChuaThue: Double = 0.0,
    val thueVat: Double = 0.0,
    val vatRate: Double = 0.08, // Mặc định 8%
    val tongTienCoThue: Double = 0.0,
    val chiTietBacThang: List<ChiSo> = emptyList(),
    
    // Trường hợp đổi giá trong kỳ (Split Period)
    val isDoiGia: Boolean = false,
    val ngayFrom: String = "",
    val ngayTo: String = "",
    val ngayDoiGia: String = "",
    val soNgayKy1: Int = 0,
    val soNgayKy2: Int = 0,
    val sanLuongKy1: Double = 0.0,
    val sanLuongKy2: Double = 0.0,
    val tienKy1ChuaThue: Double = 0.0,
    val tienKy2ChuaThue: Double = 0.0,
    val chiTietKy1: List<ChiSo> = emptyList(),
    val chiTietKy2: List<ChiSo> = emptyList(),
    
    val tieuDe: String = "Tổng tiền tạm tính có thuế",
    val canhBao: String = ""
)
