package com.vf5dev.apptinhoadondien.data.repository

import com.russhwolf.settings.Settings
import com.vf5dev.apptinhoadondien.domain.model.KhachHang
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CalculationHistoryRepository(
    private val settings: Settings = Settings()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val KEY_CALC_HISTORY = "calc_bill_history_v1"
    private val KEY_CALC_SEEDED = "calc_bill_history_seeded_v1"
    private val CHUNK_SIZE = 4000

    init {
        if (!settings.getBoolean(KEY_CALC_SEEDED, false)) {
            if (getAll().isEmpty()) {
                val samples = listOf(
                    KhachHang(
                        id = 1L,
                        tenKhachHang = "Tiền điện gia đình mẫu (5 Bậc mới)",
                        loaiKhang = LoaiKhachHang.SHBT.code,
                        sanLuong = 250,
                        soHo = 1.0,
                        soNgay = 30,
                        tongTien = 598266.0,
                        vatRate = 0.08,
                        ngayFrom = "Kỳ 30 ngày",
                        ghiChu = "Bấm vào để xem phân tích chi tiết"
                    )
                )
                saveAll(samples)
            }
            settings.putBoolean(KEY_CALC_SEEDED, true)
        }
    }

    fun getAll(): List<KhachHang> {
        val raw = getLargeString(KEY_CALC_HISTORY) ?: return emptyList()
        return try {
            json.decodeFromString<List<KhachHang>>(raw).sortedByDescending { it.id }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addRecord(item: KhachHang) {
        val now = Clock.System.now().toEpochMilliseconds()
        val current = getAll().toMutableList()
        val withId = item.copy(
            id = if (item.id > 0L) item.id else now,
            ngayTao = now
        )
        current.add(0, withId)
        saveAll(current)
    }

    fun deleteById(id: Long) {
        val updated = getAll().filterNot { it.id == id }
        saveAll(updated)
    }

    private fun saveAll(items: List<KhachHang>) {
        putLargeString(KEY_CALC_HISTORY, json.encodeToString(items))
    }

    private fun putLargeString(baseKey: String, value: String) {
        val oldCount = settings.getIntOrNull("${baseKey}_chunks") ?: 0
        val chunks = if (value.isEmpty()) listOf("") else value.chunked(CHUNK_SIZE)
        settings.putInt("${baseKey}_chunks", chunks.size)
        chunks.forEachIndexed { index, part ->
            settings.putString("${baseKey}_c_$index", part)
        }
        if (oldCount > chunks.size) {
            for (i in chunks.size until oldCount) {
                settings.remove("${baseKey}_c_$i")
            }
        }
    }

    private fun getLargeString(baseKey: String): String? {
        val count = settings.getIntOrNull("${baseKey}_chunks")
        if (count != null && count > 0) {
            val sb = StringBuilder(count * CHUNK_SIZE)
            for (i in 0 until count) {
                sb.append(settings.getString("${baseKey}_c_$i", ""))
            }
            return sb.toString()
        }
        return settings.getStringOrNull(baseKey)
    }
}
