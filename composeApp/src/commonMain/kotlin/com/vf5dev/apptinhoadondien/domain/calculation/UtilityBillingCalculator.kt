package com.vf5dev.apptinhoadondien.domain.calculation

import com.vf5dev.apptinhoadondien.domain.model.CycleBillingSummary
import com.vf5dev.apptinhoadondien.domain.model.MeterGroup
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.PaymentFilter
import com.vf5dev.apptinhoadondien.domain.model.Room
import com.vf5dev.apptinhoadondien.domain.model.WaterBillingMode
import com.vf5dev.apptinhoadondien.domain.model.WifiBillingMode
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToLong

object UtilityBillingCalculator {

    /**
     * Tính số lượng tiêu thụ = Chỉ số mới - Chỉ số cũ (không âm)
     */
    fun calculateConsumption(oldIndex: Double, newIndex: Double): Double {
        val raw = (newIndex - oldIndex).coerceAtLeast(0.0)
        return round(raw * 100.0) / 100.0
    }

    /**
     * Tính thành tiền cố định = Đơn giá × Số lượng
     */
    fun calculateUtilityAmount(consumption: Double, unitPrice: Double): Double {
        return round(consumption.coerceAtLeast(0.0) * unitPrice.coerceAtLeast(0.0))
    }

    /**
     * Tính thành tiền theo số lượng người ở = Số người × Đơn giá/người
     */
    fun calculatePerPersonAmount(occupantCount: Int, unitPricePerPerson: Double): Double {
        return round(occupantCount.coerceAtLeast(1) * unitPricePerPerson.coerceAtLeast(0.0))
    }

    /**
     * Tạo bản ghi chốt hóa đơn phòng trọ hàng tháng đầy đủ Điện + Nước + Tiền phòng + Dịch vụ
     */
    fun createMonthlyReading(
        id: String,
        roomId: String,
        month: Int,
        year: Int,
        occupantCount: Int,
        electricOldIndex: Double,
        electricNewIndex: Double,
        electricUnitPrice: Double,
        waterOldIndex: Double,
        waterNewIndex: Double,
        waterUnitPrice: Double,
        waterBillingMode: WaterBillingMode = WaterBillingMode.BY_METER,
        waterPricePerPerson: Double = 0.0,
        roomRent: Double = 0.0,
        wifiFee: Double = 0.0,
        wifiBillingMode: WifiBillingMode = WifiBillingMode.FIXED_PER_ROOM,
        wifiUnitPrice: Double = 0.0,
        trashFee: Double = 0.0,
        otherFee: Double = 0.0,
        isPaid: Boolean = false,
        paidAt: Long? = null,
        recordedAt: Long = 0L,
        note: String = ""
    ): MonthlyReading {
        val safeOccupants = occupantCount.coerceAtLeast(1)
        val electricQty = calculateConsumption(electricOldIndex, electricNewIndex)
        val electricMoney = calculateUtilityAmount(electricQty, electricUnitPrice)

        val waterQty: Double
        val resolvedWaterUnitPrice: Double
        val waterMoney: Double
        if (waterBillingMode == WaterBillingMode.PER_PERSON) {
            waterQty = 0.0
            resolvedWaterUnitPrice = waterPricePerPerson.coerceAtLeast(0.0)
            waterMoney = calculatePerPersonAmount(safeOccupants, resolvedWaterUnitPrice)
        } else {
            waterQty = calculateConsumption(waterOldIndex, waterNewIndex)
            resolvedWaterUnitPrice = waterUnitPrice.coerceAtLeast(0.0)
            waterMoney = calculateUtilityAmount(waterQty, resolvedWaterUnitPrice)
        }

        val safeRent = round(roomRent.coerceAtLeast(0.0))
        val safeWifi = if (wifiBillingMode == WifiBillingMode.PER_PERSON && wifiFee <= 0.0 && wifiUnitPrice > 0.0) {
            calculatePerPersonAmount(safeOccupants, wifiUnitPrice)
        } else {
            round(wifiFee.coerceAtLeast(0.0))
        }
        val safeTrash = round(trashFee.coerceAtLeast(0.0))
        val safeOther = round(otherFee.coerceAtLeast(0.0))

        val totalMoney = electricMoney + waterMoney + safeRent + safeWifi + safeTrash + safeOther

        return MonthlyReading(
            id = id,
            roomId = roomId,
            month = month,
            year = year,
            occupantCount = safeOccupants,
            oldIndex = electricOldIndex,
            newIndex = electricNewIndex,
            consumptionKwh = electricQty,
            unitPrice = electricUnitPrice,
            electricAmount = electricMoney,
            waterBillingMode = waterBillingMode,
            waterOldIndex = waterOldIndex,
            waterNewIndex = if (waterBillingMode == WaterBillingMode.PER_PERSON) waterOldIndex else waterNewIndex,
            waterConsumptionM3 = waterQty,
            waterUnitPrice = resolvedWaterUnitPrice,
            waterAmount = waterMoney,
            roomRent = safeRent,
            wifiBillingMode = wifiBillingMode,
            wifiUnitPrice = if (wifiBillingMode == WifiBillingMode.PER_PERSON) wifiUnitPrice.coerceAtLeast(0.0) else 0.0,
            wifiFee = safeWifi,
            trashFee = safeTrash,
            otherFee = safeOther,
            totalAmount = totalMoney,
            isPaid = isPaid,
            paidAt = if (isPaid) paidAt else null,
            recordedAt = recordedAt,
            note = note.trim()
        )
    }

    /**
     * Tổng hợp số liệu thu tiền của một kỳ Tháng/Năm
     */
    fun summarizeCycle(
        rooms: List<Room>,
        readingsInCycle: List<MonthlyReading>,
        month: Int,
        year: Int
    ): CycleBillingSummary {
        val activeRoomIds = rooms.map { it.id }.toSet()
        val validReadings = readingsInCycle.filter { it.roomId in activeRoomIds }

        val recordedCount = validReadings.size
        val unrecordedCount = (rooms.size - recordedCount).coerceAtLeast(0)
        val paidCount = validReadings.count { it.isPaid }
        val unpaidCount = validReadings.count { !it.isPaid }

        val totalKwh = validReadings.sumOf { it.consumptionKwh }
        val totalM3 = validReadings.sumOf { it.waterConsumptionM3 }
        val totalElectricMoney = validReadings.sumOf { it.resolvedElectricAmount }
        val totalWaterMoney = validReadings.sumOf { it.waterAmount }
        val totalFixedService = validReadings.sumOf { it.fixedAndServiceAmount }
        val totalBilled = validReadings.sumOf { it.totalAmount }
        val paidMoney = validReadings.filter { it.isPaid }.sumOf { it.totalAmount }
        val unpaidMoney = validReadings.filter { !it.isPaid }.sumOf { it.totalAmount }

        return CycleBillingSummary(
            month = month,
            year = year,
            totalRooms = rooms.size,
            recordedRoomsCount = recordedCount,
            unrecordedRoomsCount = unrecordedCount,
            paidRoomsCount = paidCount,
            unpaidRoomsCount = unpaidCount,
            totalOccupants = rooms.sumOf { it.occupantCount },
            totalElectricKwh = totalKwh,
            totalWaterM3 = totalM3,
            totalElectricAmount = totalElectricMoney,
            totalWaterAmount = totalWaterMoney,
            totalRoomAndServiceAmount = totalFixedService,
            totalBilledAmount = totalBilled,
            paidAmount = paidMoney,
            unpaidAmount = unpaidMoney
        )
    }

    /**
     * Lọc danh sách phòng theo từ khóa (số phòng, họ tên, SĐT) và trạng thái thu tiền
     */
    fun filterRooms(
        rooms: List<Room>,
        readingsInCycle: List<MonthlyReading>,
        filter: PaymentFilter,
        searchQuery: String = ""
    ): List<Room> {
        val readingByRoom = readingsInCycle.associateBy { it.roomId }
        val normalizedQuery = removeVietnameseAccents(searchQuery.trim().lowercase())

        return rooms.filter { room ->
            val matchesQuery = if (normalizedQuery.isBlank()) {
                true
            } else {
                val roomTarget = removeVietnameseAccents(
                    "${room.roomNumber} ${room.tenantName} ${room.phoneNumber}".lowercase()
                )
                roomTarget.contains(normalizedQuery)
            }

            if (!matchesQuery) return@filter false

            val reading = readingByRoom[room.id]
            when (filter) {
                PaymentFilter.ALL -> true
                PaymentFilter.UNPAID -> reading != null && !reading.isPaid
                PaymentFilter.PAID -> reading != null && reading.isPaid
                PaymentFilter.UNRECORDED -> reading == null
            }
        }
    }

    /**
     * Tạo văn bản Phiếu Báo Tiền Phòng Trọ đẹp mắt để gửi qua Zalo, Messenger, SMS
     */
    fun formatShareableBillText(
        group: MeterGroup,
        room: Room,
        reading: MonthlyReading
    ): String {
        val monthStr = reading.month.toString().padStart(2, '0')
        val sb = StringBuilder()
        sb.appendLine("🧾 PHIẾU BÁO TIỀN PHÒNG - T$monthStr/${reading.year}")
        sb.appendLine("🏠 ${group.name}")
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("🚪 Phòng: ${room.roomNumber}")
        if (room.tenantName.isNotBlank()) {
            sb.appendLine("👤 Người thuê: ${room.tenantName} (${reading.occupantCount} người)")
        } else {
            sb.appendLine("👥 Số người ở: ${reading.occupantCount} người")
        }
        if (room.phoneNumber.isNotBlank()) {
            sb.appendLine("📞 SĐT: ${room.phoneNumber}")
        }
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")

        // 1. Tiền điện
        sb.appendLine("⚡ 1. TIỀN ĐIỆN:")
        sb.appendLine("   • Chỉ số: ${formatIndex(reading.oldIndex)} ➔ ${formatIndex(reading.newIndex)}")
        sb.appendLine("   • Sử dụng: ${formatIndex(reading.consumptionKwh)} kWh × ${formatCurrency(reading.unitPrice)} đ")
        sb.appendLine("   • Thành tiền: ${formatCurrency(reading.resolvedElectricAmount)} đ")

        // 2. Tiền nước
        sb.appendLine("💧 2. TIỀN NƯỚC:")
        if (reading.waterBillingMode == WaterBillingMode.PER_PERSON) {
            sb.appendLine("   • Khoán theo người: ${reading.occupantCount} người × ${formatCurrency(reading.waterUnitPrice)} đ/người")
        } else {
            sb.appendLine("   • Chỉ số: ${formatIndex(reading.waterOldIndex)} ➔ ${formatIndex(reading.waterNewIndex)}")
            sb.appendLine("   • Sử dụng: ${formatIndex(reading.waterConsumptionM3)} m³ × ${formatCurrency(reading.waterUnitPrice)} đ")
        }
        sb.appendLine("   • Thành tiền: ${formatCurrency(reading.waterAmount)} đ")

        // 3. Các khoản tùy chọn (Tiền phòng, Wifi, Rác, Khác)
        var itemIdx = 3
        if (reading.roomRent > 0) {
            sb.appendLine("🛏️ ${itemIdx++}. TIỀN PHÒNG: ${formatCurrency(reading.roomRent)} đ")
        }
        if (reading.wifiFee > 0) {
            if (reading.wifiBillingMode == WifiBillingMode.PER_PERSON && reading.wifiUnitPrice > 0) {
                sb.appendLine("🌐 ${itemIdx++}. PHÍ WIFI: ${formatCurrency(reading.wifiFee)} đ (${reading.occupantCount} người × ${formatCurrency(reading.wifiUnitPrice)} đ)")
            } else {
                sb.appendLine("🌐 ${itemIdx++}. PHÍ WIFI: ${formatCurrency(reading.wifiFee)} đ")
            }
        }
        if (reading.trashFee > 0) {
            sb.appendLine("🗑️ ${itemIdx++}. PHÍ RÁC / VỆ SINH: ${formatCurrency(reading.trashFee)} đ")
        }
        if (reading.otherFee > 0) {
            sb.appendLine("➕ ${itemIdx}. PHÍ DỊCH VỤ KHÁC: ${formatCurrency(reading.otherFee)} đ")
        }

        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("💰 TỔNG CỘNG: ${formatCurrency(reading.totalAmount)} đ")
        sb.appendLine("📌 Trạng thái: ${if (reading.isPaid) "✅ ĐÃ THU TIỀN" else "⏳ CHƯA THU TIỀN"}")

        if (group.bankAccountNumber.isNotBlank()) {
            sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
            sb.appendLine("🏦 THÔNG TIN CHUYỂN KHOẢN:")
            if (group.bankName.isNotBlank()) {
                sb.appendLine("   • Ngân hàng: ${group.bankName}")
            }
            sb.appendLine("   • STK: ${group.bankAccountNumber}")
            if (group.bankAccountHolder.isNotBlank()) {
                sb.appendLine("   • Chủ TK: ${group.bankAccountHolder}")
            }
            sb.appendLine("   • Nội dung: ${room.roomNumber} T$monthStr/${reading.year}")
        }

        if (reading.note.isNotBlank()) {
            sb.appendLine("📝 Ghi chú: ${reading.note}")
        }
        if (group.landlordPhone.isNotBlank()) {
            sb.appendLine("☎️ Liên hệ chủ trọ: ${group.landlordPhone}")
        }

        return sb.toString().trimEnd()
    }

    private fun formatCurrency(amount: Double): String {
        val number = amount.roundToLong()
        val isNeg = number < 0
        val s = abs(number).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            sb.append(s[i])
            count++
            if (count % 3 == 0 && i > 0) sb.append('.')
        }
        if (isNeg) sb.append('-')
        return sb.reverse().toString()
    }

    private fun formatIndex(value: Double): String {
        val rounded = round(value * 10.0) / 10.0
        val whole = rounded.toLong()
        val rem = round(abs(rounded - whole) * 10.0).toLong()
        return if (rem > 0) "${formatCurrency(whole.toDouble())},$rem" else formatCurrency(whole.toDouble())
    }

    private fun removeVietnameseAccents(s: String): String {
        val accents = mapOf(
            'à' to 'a', 'á' to 'a', 'ả' to 'a', 'ã' to 'a', 'ạ' to 'a',
            'ă' to 'a', 'ằ' to 'a', 'ắ' to 'a', 'ẳ' to 'a', 'ẵ' to 'a', 'ặ' to 'a',
            'â' to 'a', 'ầ' to 'a', 'ấ' to 'a', 'ẩ' to 'a', 'ẫ' to 'a', 'ậ' to 'a',
            'đ' to 'd',
            'è' to 'e', 'é' to 'e', 'ẻ' to 'e', 'ẽ' to 'e', 'ẹ' to 'e',
            'ê' to 'e', 'ề' to 'e', 'ế' to 'e', 'ể' to 'e', 'ễ' to 'e', 'ệ' to 'e',
            'ì' to 'i', 'í' to 'i', 'ỉ' to 'i', 'ĩ' to 'i', 'ị' to 'i',
            'ò' to 'o', 'ó' to 'o', 'ỏ' to 'o', 'õ' to 'o', 'ọ' to 'o',
            'ô' to 'o', 'ồ' to 'o', 'ố' to 'o', 'ổ' to 'o', 'ỗ' to 'o', 'ộ' to 'o',
            'ơ' to 'o', 'ờ' to 'o', 'ớ' to 'o', 'ở' to 'o', 'ỡ' to 'o', 'ợ' to 'o',
            'ù' to 'u', 'ú' to 'u', 'ủ' to 'u', 'ũ' to 'u', 'ụ' to 'u',
            'ư' to 'u', 'ừ' to 'u', 'ứ' to 'u', 'ử' to 'u', 'ữ' to 'u', 'ự' to 'u',
            'ỳ' to 'y', 'ý' to 'y', 'ỷ' to 'y', 'ỹ' to 'y', 'ỵ' to 'y'
        )
        val sb = StringBuilder(s.length)
        for (ch in s) {
            sb.append(accents[ch] ?: ch)
        }
        return sb.toString()
    }
}
