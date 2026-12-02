package com.vf5dev.apptinhoadondien.domain.calculation

import com.vf5dev.apptinhoadondien.domain.model.BacThang
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia

object TariffManager {

    /**
     * Biểu giá bán lẻ điện sinh hoạt 5 BẬC MỚI theo Quyết định 2892/QĐ-BCT của Bộ Công Thương.
     * Áp dụng từ chu kỳ điều chỉnh cơ cấu giá điện mới.
     */
    val TARIFF_5_BAC = listOf(
        BacThang("SHBT_5BAC", 1, 1901.0, 100, "0 - 100 kWh", "5B01"),
        BacThang("SHBT_5BAC", 2, 2289.0, 100, "101 - 200 kWh", "5B02"),
        BacThang("SHBT_5BAC", 3, 2894.0, 200, "201 - 400 kWh", "5B03"),
        BacThang("SHBT_5BAC", 4, 3456.0, 300, "401 - 700 kWh", "5B04"),
        BacThang("SHBT_5BAC", 5, 3844.0, 0, "Từ 701 kWh trở lên", "5B05")
    )

    /**
     * Biểu giá bán lẻ điện sinh hoạt 6 BẬC theo Quyết định 2699/QĐ-BCT.
     * Dùng cho đối chiếu lịch sử hoặc chu kỳ áp giá cũ.
     */
    val TARIFF_6_BAC = listOf(
        BacThang("SHBT_6BAC", 1, 1984.0, 50, "0 - 50 kWh", "1528"),
        BacThang("SHBT_6BAC", 2, 2050.0, 50, "51 - 100 kWh", "1529"),
        BacThang("SHBT_6BAC", 3, 2380.0, 100, "101 - 200 kWh", "1530"),
        BacThang("SHBT_6BAC", 4, 2998.0, 100, "201 - 300 kWh", "1531"),
        BacThang("SHBT_6BAC", 5, 3350.0, 100, "301 - 400 kWh", "1532"),
        BacThang("SHBT_6BAC", 6, 3460.0, 0, "Từ 401 kWh trở lên", "1533")
    )

    /**
     * Biểu giá bán lẻ điện sinh hoạt 6 BẬC cũ thời kỳ trước 11/10/2024 (tham khảo).
     */
    val TARIFF_6_BAC_CU = listOf(
        BacThang("SHBT_6BAC_OLD", 1, 1806.0, 50, "0 - 50 kWh", "1528_O"),
        BacThang("SHBT_6BAC_OLD", 2, 1866.0, 50, "51 - 100 kWh", "1529_O"),
        BacThang("SHBT_6BAC_OLD", 3, 2167.0, 100, "101 - 200 kWh", "1530_O"),
        BacThang("SHBT_6BAC_OLD", 4, 2729.0, 100, "201 - 300 kWh", "1531_O"),
        BacThang("SHBT_6BAC_OLD", 5, 3050.0, 100, "301 - 400 kWh", "1532_O"),
        BacThang("SHBT_6BAC_OLD", 6, 3151.0, 0, "Từ 401 kWh trở lên", "1533_O")
    )

    /**
     * Giá điện nhà trọ sinh viên, công nhân (khi chủ nhà áp giá cố định bậc 3 quy định EVN):
     * - Với biểu giá 5 bậc mới: Bậc 3 là 2.894 đ/kWh.
     * - Với biểu giá 6 bậc: Bậc 3 là 2.380 đ/kWh.
     */
    fun getGiaNhaTroCoDinh(heThongGia: HeThongGia = HeThongGia.EVN_5_BAC): Double {
        return if (heThongGia == HeThongGia.EVN_5_BAC) 2894.0 else 2380.0
    }

    /**
     * Đơn giá điện kinh doanh dịch vụ bình thường (cấp điện áp dưới 6kV):
     * Mặc định tham chiếu 3.152 đ/kWh (hoặc 3.200 đ/kWh).
     */
    const val GIA_KINH_DOANH_MAC_DINH = 3152.0
    const val GIA_KINH_DOANH_CAO_DIEM = 4937.0
    const val GIA_KINH_DOANH_THAP_DIEM = 1822.0

    /**
     * Lấy danh sách bậc thang theo hệ thống giá được chọn.
     */
    fun getTariff(heThongGia: HeThongGia): List<BacThang> {
        return when (heThongGia) {
            HeThongGia.EVN_5_BAC -> TARIFF_5_BAC
            HeThongGia.EVN_6_BAC -> TARIFF_6_BAC
        }
    }
}
