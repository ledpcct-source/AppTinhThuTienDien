package com.vf5dev.apptinhoadondien.presentation.util

import kotlin.math.roundToLong

object NumberFormatUtils {

    /**
     * Định dạng số tiền VNĐ có dấu phân cách hàng nghìn chấm (.)
     * Ví dụ: 1234567.0 -> "1.234.567"
     */
    fun formatVnd(amount: Double): String {
        val longVal = amount.roundToLong()
        return formatNumberWithDot(longVal)
    }

    /**
     * Định dạng số thực có 1 chữ số thập phân nếu cần
     * Ví dụ: 12.34 -> "12.3"
     */
    fun formatDecimal(value: Double, decimalPlaces: Int = 1): String {
        val factor = when (decimalPlaces) {
            1 -> 10.0
            2 -> 100.0
            else -> 10.0
        }
        val rounded = kotlin.math.round(value * factor) / factor
        val wholePart = rounded.toLong()
        val remainder = kotlin.math.abs(rounded - wholePart)
        val remainderLong = kotlin.math.round(remainder * factor).toLong()

        return if (remainderLong > 0) {
            "${formatNumberWithDot(wholePart)},$remainderLong"
        } else {
            formatNumberWithDot(wholePart)
        }
    }

    private fun formatNumberWithDot(number: Long): String {
        val isNegative = number < 0
        val s = kotlin.math.abs(number).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            sb.append(s[i])
            count++
            if (count % 3 == 0 && i > 0) {
                sb.append('.')
            }
        }
        if (isNegative) sb.append('-')
        return sb.reverse().toString()
    }
}
