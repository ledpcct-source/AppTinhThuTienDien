package com.vf5dev.apptinhoadondien

import com.vf5dev.apptinhoadondien.domain.calculation.ElectricityCalculator
import com.vf5dev.apptinhoadondien.domain.calculation.SplitPeriodCalculator
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ElectricityCalculatorTest {

    @Test
    fun testTinhSanLuong() {
        // Trường hợp bình thường
        val sl1 = ElectricityCalculator.tinhSanLuong(csc = 1000.0, csm = 1250.0, hsNhan = 1)
        assertEquals(250, sl1)

        // Trường hợp hệ số nhân = 5
        val sl2 = ElectricityCalculator.tinhSanLuong(csc = 100.0, csm = 150.0, hsNhan = 5)
        assertEquals(250, sl2)

        // Trường hợp công tơ quay vòng (CSC > CSM)
        val sl3 = ElectricityCalculator.tinhSanLuong(csc = 9980.0, csm = 50.0, hsNhan = 1)
        assertEquals(70, sl3)
    }

    @Test
    fun testTinh5BacMoi_MucTieuThuThap() {
        // 50 kWh: Thuộc toàn bộ Bậc 1 (0 - 100 kWh): 50 * 1.901 = 95.050đ
        val kq = ElectricityCalculator.tinhSinhHoatBacThang(
            sanLuong = 50,
            heThongGia = HeThongGia.EVN_5_BAC,
            vatRate = 0.08
        )
        assertEquals(95050.0, kq.tienChuaThue)
        assertEquals(1, kq.chiTietBacThang.filter { it.sLuongBac > 0 }.size)
        assertEquals(50.0, kq.chiTietBacThang[0].sLuongBac)
    }

    @Test
    fun testTinh5BacMoi_MucTieuThuTrungBinh() {
        // 150 kWh:
        // Bậc 1: 100 kWh * 1.901 = 190.100đ
        // Bậc 2: 50 kWh * 2.289 = 114.450đ
        // Tổng chưa thuế: 190.100 + 114.450 = 304.550đ
        val kq = ElectricityCalculator.tinhSinhHoatBacThang(
            sanLuong = 150,
            heThongGia = HeThongGia.EVN_5_BAC,
            vatRate = 0.08
        )
        assertEquals(304550.0, kq.tienChuaThue)
        assertEquals(2, kq.chiTietBacThang.filter { it.sLuongBac > 0 }.size)
    }

    @Test
    fun testTinh5BacMoi_VuotToiBacCaoNhat() {
        // 800 kWh:
        // Bậc 1: 100 kWh * 1.901 = 190.100đ
        // Bậc 2: 100 kWh * 2.289 = 228.900đ
        // Bậc 3: 200 kWh * 2.894 = 578.800đ
        // Bậc 4: 300 kWh * 3.456 = 1.036.800đ
        // Bậc 5: 100 kWh * 3.844 = 384.400đ
        // Tổng chưa thuế: 190.100 + 228.900 + 578.800 + 1.036.800 + 384.400 = 2.419.000đ
        val kq = ElectricityCalculator.tinhSinhHoatBacThang(
            sanLuong = 800,
            heThongGia = HeThongGia.EVN_5_BAC,
            vatRate = 0.08
        )
        assertEquals(2419000.0, kq.tienChuaThue)
        val vatExpected = kotlin.math.round(2419000.0 * 0.08)
        assertEquals(vatExpected, kq.thueVat)
        assertEquals(2419000.0 + vatExpected, kq.tongTienCoThue)
        assertEquals(5, kq.chiTietBacThang.filter { it.sLuongBac > 0 }.size)
    }

    @Test
    fun testSoSanh5BacMoiVa6BacCu() {
        // So sánh ở mức 300 kWh:
        // 5 bậc:
        // Bậc 1 (100 * 1.901) = 190.100
        // Bậc 2 (100 * 2.289) = 228.900
        // Bậc 3 (100 * 2.894) = 289.400
        // Tổng 5 bậc chưa thuế: 708.400đ
        val kq5 = ElectricityCalculator.tinhSinhHoatBacThang(sanLuong = 300, heThongGia = HeThongGia.EVN_5_BAC, vatRate = 0.0)
        assertEquals(708400.0, kq5.tienChuaThue)

        // 6 bậc (QĐ 2699):
        // Bậc 1: 50 * 1.984 = 99.200
        // Bậc 2: 50 * 2.050 = 102.500
        // Bậc 3: 100 * 2.380 = 238.000
        // Bậc 4: 100 * 2.998 = 299.800
        // Tổng 6 bậc chưa thuế: 99.200 + 102.500 + 238.000 + 299.800 = 739.500đ
        val kq6 = ElectricityCalculator.tinhSinhHoatBacThang(sanLuong = 300, heThongGia = HeThongGia.EVN_6_BAC, vatRate = 0.0)
        assertEquals(739500.0, kq6.tienChuaThue)

        // Với 300 kWh, biểu giá 5 bậc mới tiết kiệm hơn biểu giá 6 bậc: 739.500 - 708.400 = 31.100đ
        assertTrue(kq5.tienChuaThue < kq6.tienChuaThue)
    }

    @Test
    fun testTinhNhiemHo() {
        // 2 hộ gia đình: Định mức Bậc 1 là 200 kWh thay vì 100 kWh
        val kq = ElectricityCalculator.tinhSinhHoatBacThang(
            sanLuong = 200,
            soHo = 2.0,
            heThongGia = HeThongGia.EVN_5_BAC,
            vatRate = 0.0
        )
        // 200 kWh với 2 hộ sẽ trọn vẹn trong Bậc 1 (200 * 1.901 = 380.200đ)
        assertEquals(380200.0, kq.tienChuaThue)
        assertEquals(1, kq.chiTietBacThang.filter { it.sLuongBac > 0 }.size)
    }

    @Test
    fun testTinhChuoiGiaPhucTap() {
        // Chuỗi giá hỗn hợp: 70% Sinh hoạt + 30% Kinh doanh dịch vụ (3.152đ)
        val chuoiGia = "KT: 70%*SHBT-A + 30%*3152-KDDV-A"
        val kq = ElectricityCalculator.tinhTheoChuoiGia(
            chuoiGia = chuoiGia,
            sanLuongTong = 1000,
            heThongGia = HeThongGia.EVN_5_BAC,
            vatRate = 0.08
        )
        // 700 kWh SHBT + 300 kWh KDDV (300 * 3.152 = 945.600đ)
        assertTrue(kq.tienChuaThue > 0)
        assertTrue(kq.chiTietBacThang.isNotEmpty())
    }

    @Test
    fun testSplitPeriodCalculator() {
        val start = LocalDate(2026, 10, 1)
        val end = LocalDate(2026, 10, 31)
        val change = LocalDate(2026, 10, 11)

        val split = SplitPeriodCalculator.splitConsumption(
            startDate = start,
            endDate = end,
            changeDate = change,
            totalKwh = 300
        )

        assertEquals(30, split.totalDays)
        assertEquals(10, split.daysPeriod1)
        assertEquals(20, split.daysPeriod2)
        assertEquals(100, split.kwhPeriod1)
        assertEquals(200, split.kwhPeriod2)
    }
}
