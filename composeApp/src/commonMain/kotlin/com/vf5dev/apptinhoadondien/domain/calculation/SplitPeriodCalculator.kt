package com.vf5dev.apptinhoadondien.domain.calculation

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlin.math.roundToInt

object SplitPeriodCalculator {

    data class SplitResult(
        val totalDays: Int,
        val daysPeriod1: Int,
        val daysPeriod2: Int,
        val kwhPeriod1: Int,
        val kwhPeriod2: Int
    )

    /**
     * Phân tách sản lượng và số ngày cho 2 chu kỳ khi chu kỳ ghi chỉ số vắt qua ngày đổi giá.
     * Thuật toán chuẩn EVN: Nội suy theo tỷ lệ số ngày sử dụng trước và sau ngày đổi giá.
     */
    fun splitConsumption(
        startDate: LocalDate,
        endDate: LocalDate,
        changeDate: LocalDate,
        totalKwh: Int
    ): SplitResult {
        val totalDays = startDate.daysUntil(endDate).coerceAtLeast(1)
        
        // Nếu ngày đổi giá nằm ngoài chu kỳ
        if (changeDate <= startDate) {
            return SplitResult(totalDays, 0, totalDays, 0, totalKwh)
        }
        if (changeDate >= endDate) {
            return SplitResult(totalDays, totalDays, 0, totalKwh, 0)
        }

        val days1 = startDate.daysUntil(changeDate).coerceAtLeast(1)
        val days2 = (totalDays - days1).coerceAtLeast(1)

        val kwh1 = ((totalKwh.toDouble() * days1) / totalDays).roundToInt()
        val kwh2 = (totalKwh - kwh1).coerceAtLeast(0)

        return SplitResult(
            totalDays = totalDays,
            daysPeriod1 = days1,
            daysPeriod2 = days2,
            kwhPeriod1 = kwh1,
            kwhPeriod2 = kwh2
        )
    }

    /**
     * Parse chuỗi ngày YYYY-MM-DD hoặc DD/MM/YYYY thành LocalDate.
     */
    fun parseDate(dateStr: String): LocalDate? {
        return try {
            val trimmed = dateStr.trim()
            if (trimmed.contains("/")) {
                val parts = trimmed.split("/")
                if (parts.size == 3) {
                    val d = parts[0].toInt()
                    val m = parts[1].toInt()
                    val y = parts[2].toInt()
                    LocalDate(y, m, d)
                } else null
            } else if (trimmed.contains("-")) {
                val parts = trimmed.split("-")
                if (parts.size == 3) {
                    if (parts[0].length == 4) {
                        LocalDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
                    } else {
                        LocalDate(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
                    }
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
