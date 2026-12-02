package com.vf5dev.apptinhoadondien.domain.ai

import com.vf5dev.apptinhoadondien.domain.model.AiAnalysisResult
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.domain.model.KetQuaTinh
import kotlin.math.round

object EnergyAiAdvisor {

    fun analyze(ketQua: KetQuaTinh): AiAnalysisResult {
        val totalKwh = ketQua.sanLuongTong
        val totalMoney = ketQua.tongTienCoThue
        val days = if (ketQua.soNgaySd > 0) ketQua.soNgaySd else 30

        val avgKwhPerDay = round((totalKwh.toDouble() / days) * 10.0) / 10.0
        val avgMoneyPerDay = round(totalMoney / days)
        val avgPricePerKwh = if (totalKwh > 0) round(totalMoney / totalKwh) else 0.0

        val projected30DaysKwh = round(avgKwhPerDay * 30.0)
        val projected30DaysMoney = round(avgMoneyPerDay * 30.0)

        // Phân tích bậc thang cao nhất
        var maxTier = 1
        var kwhInMaxTier = 0.0
        var priceInMaxTier = 0.0

        for (cs in ketQua.chiTietBacThang) {
            if (cs.sLuongBac > 0 && cs.stt >= maxTier) {
                maxTier = cs.stt
                kwhInMaxTier = cs.sLuongBac
                priceInMaxTier = cs.donGia
            }
        }

        val moneyInMaxTier = round(kwhInMaxTier * priceInMaxTier * (1 + ketQua.vatRate))
        // Tiềm năng tiết kiệm: Giảm 20% lượng điện ở bậc cao nhất
        val potentialSavingsMoney = round(kwhInMaxTier * 0.2 * priceInMaxTier * (1 + ketQua.vatRate))

        val adviceList = mutableListOf<String>()
        val is5Bac = ketQua.heThongGia == HeThongGia.EVN_5_BAC

        if (is5Bac) {
            when (maxTier) {
                5 -> {
                    adviceList.add("⚠️ Bạn đang tiêu thụ ${kwhInMaxTier.toInt()} kWh ở BẬC 5 (Bậc cao nhất: 3.844 đ/kWh chưa VAT). Đây là mức giá đắt nhất của cơ cấu 5 bậc mới.")
                    adviceList.add("💡 Giảm 50-70 kWh để hạ về Bậc 4 sẽ giúp gia đình bạn tiết kiệm ngay từ 200.000đ - 300.000đ/tháng.")
                    adviceList.add("❄️ Cài đặt điều hòa nhiệt độ từ 26°C - 28°C kết hợp quạt gió nhẹ giúp giảm 15% điện năng tiêu thụ của máy lạnh.")
                }
                4 -> {
                    adviceList.add("⚡ Bạn đang chạm BẬC 4 (401 - 700 kWh) với đơn giá 3.456 đ/kWh.")
                    adviceList.add("💡 Kiểm tra tắt các thiết bị chế độ chờ (standby), rút phích cắm bình nóng lạnh khi không tắm.")
                    adviceList.add("⏰ Chuyển giờ giặt ủi và các thiết bị công suất cao sang khung giờ thấp điểm.")
                }
                3 -> {
                    adviceList.add("✅ Mức tiêu thụ của bạn nằm ở BẬC 3 (201 - 400 kWh: 2.894 đ/kWh), là mức tiêu thụ phổ biến của hộ gia đình Việt Nam.")
                    adviceList.add("💡 Duy trì vệ sinh lưới lọc điều hòa định kỳ 1 tháng/lần để máy làm lạnh nhanh và không tốn điện.")
                }
                else -> {
                    adviceList.add("🎉 Rất tốt! Hộ gia đình bạn đang sử dụng điện ở Bậc thấp (${maxTier}), được hưởng mức giá ưu đãi nhất của EVN.")
                }
            }
        } else {
            // Biểu giá 6 bậc cũ
            when (maxTier) {
                6, 5 -> {
                    adviceList.add("⚠️ Mức dùng đã chạm BẬC ${maxTier} (giá trên 3.350 đ/kWh). Cần hạn chế bật nhiều máy lạnh cùng lúc.")
                    adviceList.add("💡 Tiết kiệm lượng điện ở bậc này mang lại hiệu quả giảm tiền rõ rệt nhất.")
                }
                4 -> {
                    adviceList.add("⚡ Bạn đang ở Bậc 4 (2.998 đ/kWh). Chú ý kiểm tra viền cao su tủ lạnh và bình nóng lạnh.")
                }
                else -> {
                    adviceList.add("✅ Mức tiêu thụ hợp lý ở các bậc thấp.")
                }
            }
        }

        val summary = "Tiêu thụ bình quân: ${avgKwhPerDay} kWh/ngày (~${avgMoneyPerDay.toInt()} đ/ngày). Bậc cao nhất: Bậc $maxTier."

        return AiAnalysisResult(
            totalKwh = totalKwh,
            totalMoney = totalMoney,
            avgKwhPerDay = avgKwhPerDay,
            avgMoneyPerDay = avgMoneyPerDay,
            avgPricePerKwh = avgPricePerKwh,
            projected30DaysKwh = projected30DaysKwh,
            projected30DaysMoney = projected30DaysMoney,
            highestTier = maxTier,
            kwhInHighestTier = kwhInMaxTier,
            moneyInHighestTier = moneyInMaxTier,
            potentialSavingsMoney = potentialSavingsMoney,
            adviceList = adviceList,
            summary = summary
        )
    }
}
