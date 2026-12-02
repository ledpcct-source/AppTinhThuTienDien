package com.vf5dev.apptinhoadondien.domain.calculation

import com.vf5dev.apptinhoadondien.domain.model.BacThang
import com.vf5dev.apptinhoadondien.domain.model.ChiSo
import com.vf5dev.apptinhoadondien.domain.model.HeThongGia
import com.vf5dev.apptinhoadondien.domain.model.KetQuaTinh
import com.vf5dev.apptinhoadondien.domain.model.LoaiKhachHang
import kotlinx.datetime.LocalDate
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt

object ElectricityCalculator {

    /**
     * Tính sản lượng điện tiêu thụ từ Chỉ số cũ và Chỉ số mới.
     * Xử lý trường hợp hệ số nhân (HSN) và trường hợp công tơ quay vòng (CSC > CSM).
     */
    fun tinhSanLuong(csc: Double, csm: Double, hsNhan: Int = 1): Int {
        val hsn = hsNhan.coerceAtLeast(1)
        val sl: Double = if (csc > csm) {
            val cscIntStr = csc.toInt().toString()
            val base = 10.0.pow(cscIntStr.length)
            (base - csc + csm) * hsn
        } else {
            (csm - csc) * hsn
        }
        return sl.roundToInt().coerceAtLeast(0)
    }

    /**
     * Tính định mức của một bậc thang dựa theo số hộ và số ngày sử dụng thực tế.
     * Công thức chuẩn EVN: (Định mức gốc * Số hộ / Số ngày chuẩn trong tháng) * Số ngày dùng thực tế.
     */
    fun tinhDinhMucBac(dinhMucGoc: Int, soHo: Double, soNgaySd: Int, ngayChuan: Int = 30): Double {
        if (dinhMucGoc <= 0) return 0.0 // Bậc vô cùng
        val ho = soHo.coerceAtLeast(1.0)
        return if (soNgaySd > 0 && ngayChuan > 0 && soNgaySd != ngayChuan) {
            round(((dinhMucGoc * ho) / ngayChuan) * soNgaySd)
        } else {
            dinhMucGoc * ho
        }
    }

    /**
     * Tính tiền điện sinh hoạt theo bậc thang (hỗ trợ cả 5 bậc mới và 6 bậc cũ).
     */
    fun tinhSinhHoatBacThang(
        sanLuong: Int,
        soHo: Double = 1.0,
        soNgaySd: Int = 30,
        ngayTrongThang: Int = 30,
        heThongGia: HeThongGia = HeThongGia.EVN_5_BAC,
        vatRate: Double = 0.08
    ): KetQuaTinh {
        val tariffs = TariffManager.getTariff(heThongGia)
        val chiTietList = mutableListOf<ChiSo>()
        
        var slConLai = sanLuong.toDouble()
        var tongTienChuaThue = 0.0

        for ((index, bt) in tariffs.withIndex()) {
            val isBacCuoi = (index == tariffs.size - 1) || (bt.dinhMuc <= 0)
            val dinhMucApDung = if (isBacCuoi) {
                0.0
            } else {
                tinhDinhMucBac(bt.dinhMuc, soHo, soNgaySd, ngayTrongThang)
            }

            if (slConLai <= 0) {
                // Các bậc cao hơn không dùng đến, ghi nhận sản lượng = 0
                chiTietList.add(
                    ChiSo(
                        stt = bt.stt,
                        khoangKwh = bt.moTa,
                        sLuongBac = 0.0,
                        donGia = bt.donGia,
                        thanhTien = 0.0,
                        dinhMucApDung = dinhMucApDung,
                        moTa = "Bậc ${bt.stt}: ${bt.moTa}"
                    )
                )
                continue
            }

            val slBac: Double = if (isBacCuoi) {
                slConLai
            } else {
                if (slConLai >= dinhMucApDung) dinhMucApDung else slConLai
            }

            val thanhTien = round(slBac * bt.donGia)
            tongTienChuaThue += thanhTien
            slConLai -= slBac

            chiTietList.add(
                ChiSo(
                    stt = bt.stt,
                    khoangKwh = bt.moTa,
                    sLuongBac = slBac,
                    donGia = bt.donGia,
                    thanhTien = thanhTien,
                    dinhMucApDung = dinhMucApDung,
                    moTa = "Bậc ${bt.stt}: ${bt.moTa}"
                )
            )
        }

        val tienThue = round(tongTienChuaThue * vatRate)
        val tongTienCoThue = tongTienChuaThue + tienThue

        return KetQuaTinh(
            loaiKhachHang = LoaiKhachHang.SHBT,
            heThongGia = heThongGia,
            sanLuongTong = sanLuong,
            soHo = soHo,
            soNgaySd = soNgaySd,
            tienChuaThue = tongTienChuaThue,
            thueVat = tienThue,
            vatRate = vatRate,
            tongTienCoThue = tongTienCoThue,
            chiTietBacThang = chiTietList,
            tieuDe = "Tiền điện sinh hoạt (${heThongGia.tenHienThi})"
        )
    }

    /**
     * Tính tiền điện Nhà Trọ (sinh viên, công nhân).
     * - Nếu có đăng ký định mức số hộ: Tính theo biểu giá sinh hoạt bậc thang tương ứng.
     * - Nếu áp đơn giá cố định: Áp dụng đơn giá bậc 3 quy định EVN.
     */
    fun tinhNhaTro(
        sanLuong: Int,
        soHo: Double = 1.0,
        dungDonGiaCoDinh: Boolean = true,
        heThongGia: HeThongGia = HeThongGia.EVN_5_BAC,
        vatRate: Double = 0.08
    ): KetQuaTinh {
        if (!dungDonGiaCoDinh && soHo > 1.0) {
            // Tính theo số hộ định mức
            val kq = tinhSinhHoatBacThang(sanLuong, soHo = soHo, heThongGia = heThongGia, vatRate = vatRate)
            return kq.copy(loaiKhachHang = LoaiKhachHang.NHATRO, tieuDe = "Tiền điện nhà trọ (theo ${soHo.toInt()} hộ định mức)")
        }

        // Tính theo đơn giá cố định bậc 3
        val donGia = TariffManager.getGiaNhaTroCoDinh(heThongGia)
        val tienChuaThue = round(sanLuong.toDouble() * donGia)
        val tienThue = round(tienChuaThue * vatRate)
        val tongTien = tienChuaThue + tienThue

        val chiTiet = listOf(
            ChiSo(
                stt = 1,
                khoangKwh = "Đơn giá cố định bậc 3",
                sLuongBac = sanLuong.toDouble(),
                donGia = donGia,
                thanhTien = tienChuaThue,
                dinhMucApDung = sanLuong.toDouble(),
                moTa = "Nhà trọ áp giá bậc 3 EVN"
            )
        )

        return KetQuaTinh(
            loaiKhachHang = LoaiKhachHang.NHATRO,
            heThongGia = heThongGia,
            sanLuongTong = sanLuong,
            soHo = soHo,
            tienChuaThue = tienChuaThue,
            thueVat = tienThue,
            vatRate = vatRate,
            tongTienCoThue = tongTien,
            chiTietBacThang = chiTiet,
            tieuDe = "Tiền điện nhà trọ (áp giá bậc 3: ${donGia.toInt()} đ/kWh)"
        )
    }

    /**
     * Tính tiền điện Kinh Doanh dịch vụ.
     */
    fun tinhKinhDoanh(
        sanLuong: Int,
        donGia: Double = TariffManager.GIA_KINH_DOANH_MAC_DINH,
        vatRate: Double = 0.08
    ): KetQuaTinh {
        val tienChuaThue = round(sanLuong.toDouble() * donGia)
        val tienThue = round(tienChuaThue * vatRate)
        val tongTien = tienChuaThue + tienThue

        val chiTiet = listOf(
            ChiSo(
                stt = 1,
                khoangKwh = "Kinh doanh dịch vụ",
                sLuongBac = sanLuong.toDouble(),
                donGia = donGia,
                thanhTien = tienChuaThue,
                dinhMucApDung = sanLuong.toDouble(),
                moTa = "Giá điện kinh doanh dịch vụ"
            )
        )

        return KetQuaTinh(
            loaiKhachHang = LoaiKhachHang.KINHDOANH,
            sanLuongTong = sanLuong,
            tienChuaThue = tienChuaThue,
            thueVat = tienThue,
            vatRate = vatRate,
            tongTienCoThue = tongTien,
            chiTietBacThang = chiTiet,
            tieuDe = "Tiền điện kinh doanh dịch vụ"
        )
    }

    /**
     * TÍNH TOÁN THEO CHUỖI GIÁ (OPTIMIZED CHAIN-BASED ENGINE).
     * Bóc tách các chuỗi giá phức tạp EVN:
     * Ví dụ:
     * - "KT: 100%*SHBT-A"
     * - "KT: 70%*SHBT-A + 30%*3152-KDDV-A"
     * - "BT: 100%*SHBT-A; CD: 100%*SHBT-A"
     * - "KT: 100%*2894-NHATRO"
     */
    data class ChainSegment(
        val percentage: Double,
        val priceOrTariffCode: String,
        val isTiered: Boolean,
        val directPrice: Double = 0.0
    )

    fun parsePriceChain(rawChain: String): List<ChainSegment> {
        if (rawChain.isBlank()) return emptyList()

        // Chuẩn hóa chuỗi: bỏ khoảng trắng thừa, đồng nhất ký tự phân tách
        val cleaned = rawChain
            .replace(" ", "")
            .replace("+", ";")
            .replace("KT:", "")
            .replace("BT:", "")
            .replace("CD:", "")
            .replace("TD:", "")
            .replace("SG:", "")

        val segments = mutableListOf<ChainSegment>()
        val parts = cleaned.split(";").filter { it.isNotBlank() }

        for (part in parts) {
            // Cú pháp chuẩn dạng: 70%*SHBT-A hoặc 30%*3152-KDDV-A hoặc 100%*2894
            val percentIndex = part.indexOf("%")
            val percentage = if (percentIndex > 0) {
                part.substring(0, percentIndex).toDoubleOrNull() ?: 100.0
            } else {
                100.0
            }

            val afterPercent = if (percentIndex >= 0 && percentIndex + 2 <= part.length) {
                part.substring(percentIndex + 1).removePrefix("*")
            } else {
                part
            }

            // Kiểm tra xem là bậc thang (SHBT) hay đơn giá cố định
            val isTiered = afterPercent.contains("SHBT", ignoreCase = true) || afterPercent.startsWith("0-")
            val directPrice = if (!isTiered) {
                // Cắt số ra: ví dụ "3152-KDDV-A" -> 3152
                val dashIndex = afterPercent.indexOf("-")
                val priceStr = if (dashIndex > 0) afterPercent.substring(0, dashIndex) else afterPercent
                priceStr.toDoubleOrNull() ?: TariffManager.GIA_KINH_DOANH_MAC_DINH
            } else {
                0.0
            }

            segments.add(
                ChainSegment(
                    percentage = percentage,
                    priceOrTariffCode = afterPercent,
                    isTiered = isTiered,
                    directPrice = directPrice
                )
            )
        }

        return segments
    }

    /**
     * Tính toán tổng hợp từ Chuỗi Giá EVN.
     */
    fun tinhTheoChuoiGia(
        chuoiGia: String,
        sanLuongTong: Int,
        soHo: Double = 1.0,
        soNgaySd: Int = 30,
        heThongGia: HeThongGia = HeThongGia.EVN_5_BAC,
        vatRate: Double = 0.08
    ): KetQuaTinh {
        val segments = parsePriceChain(chuoiGia)
        if (segments.isEmpty() || (segments.size == 1 && segments[0].isTiered)) {
            // Mặc định tính sinh hoạt bậc thang
            return tinhSinhHoatBacThang(
                sanLuong = sanLuongTong,
                soHo = soHo,
                soNgaySd = soNgaySd,
                heThongGia = heThongGia,
                vatRate = vatRate
            )
        }

        var tongTienChuaThue = 0.0
        val allChiTiet = mutableListOf<ChiSo>()
        var stt = 1

        for (segment in segments) {
            val slSegment = round((sanLuongTong.toDouble() * segment.percentage) / 100.0).toInt()
            if (slSegment <= 0) continue

            if (segment.isTiered) {
                val kqBac = tinhSinhHoatBacThang(
                    sanLuong = slSegment,
                    soHo = soHo,
                    soNgaySd = soNgaySd,
                    heThongGia = heThongGia,
                    vatRate = 0.0
                )
                tongTienChuaThue += kqBac.tienChuaThue
                for (cs in kqBac.chiTietBacThang) {
                    if (cs.sLuongBac > 0) {
                        allChiTiet.add(cs.copy(stt = stt++, moTa = "${segment.percentage.toInt()}% SHBT - ${cs.moTa}"))
                    }
                }
            } else {
                val tienSegment = round(slSegment.toDouble() * segment.directPrice)
                tongTienChuaThue += tienSegment
                allChiTiet.add(
                    ChiSo(
                        stt = stt++,
                        khoangKwh = "${segment.percentage.toInt()}% (${segment.priceOrTariffCode})",
                        sLuongBac = slSegment.toDouble(),
                        donGia = segment.directPrice,
                        thanhTien = tienSegment,
                        dinhMucApDung = slSegment.toDouble(),
                        moTa = "Phần ${segment.percentage.toInt()}% giá cố định"
                    )
                )
            }
        }

        val tienThue = round(tongTienChuaThue * vatRate)
        val tongTienCoThue = tongTienChuaThue + tienThue

        return KetQuaTinh(
            loaiKhachHang = LoaiKhachHang.SHBT,
            heThongGia = heThongGia,
            sanLuongTong = sanLuongTong,
            soHo = soHo,
            soNgaySd = soNgaySd,
            tienChuaThue = tongTienChuaThue,
            thueVat = tienThue,
            vatRate = vatRate,
            tongTienCoThue = tongTienCoThue,
            chiTietBacThang = allChiTiet,
            tieuDe = "Tiền điện tính theo chuỗi mục đích sử dụng"
        )
    }

    /**
     * TÍNH TOÁN ĐỔI GIÁ TRONG KỲ (SPLIT PERIOD).
     * Khi chu kỳ ghi chỉ số vắt qua ngày đổi giá:
     * Kỳ 1: áp dụng biểu giá cũ với sản lượng tương ứng số ngày trước ngày đổi giá.
     * Kỳ 2: áp dụng biểu giá mới với sản lượng tương ứng số ngày sau ngày đổi giá.
     */
    fun tinhDoiGiaTrongKy(
        startDate: LocalDate,
        endDate: LocalDate,
        changeDate: LocalDate,
        sanLuongTong: Int,
        soHo: Double = 1.0,
        heThongGiaKy1: HeThongGia = HeThongGia.EVN_6_BAC,
        heThongGiaKy2: HeThongGia = HeThongGia.EVN_5_BAC,
        vatRate: Double = 0.08
    ): KetQuaTinh {
        val split = SplitPeriodCalculator.splitConsumption(
            startDate = startDate,
            endDate = endDate,
            changeDate = changeDate,
            totalKwh = sanLuongTong
        )

        val kqKy1 = tinhSinhHoatBacThang(
            sanLuong = split.kwhPeriod1,
            soHo = soHo,
            soNgaySd = split.daysPeriod1,
            ngayTrongThang = split.totalDays,
            heThongGia = heThongGiaKy1,
            vatRate = 0.0 // Thuế tính gộp ở cuối
        )

        val kqKy2 = tinhSinhHoatBacThang(
            sanLuong = split.kwhPeriod2,
            soHo = soHo,
            soNgaySd = split.daysPeriod2,
            ngayTrongThang = split.totalDays,
            heThongGia = heThongGiaKy2,
            vatRate = 0.0
        )

        val tongTienChuaThue = kqKy1.tienChuaThue + kqKy2.tienChuaThue
        val tienThue = round(tongTienChuaThue * vatRate)
        val tongTienCoThue = tongTienChuaThue + tienThue

        return KetQuaTinh(
            loaiKhachHang = LoaiKhachHang.SHBT,
            heThongGia = heThongGiaKy2,
            sanLuongTong = sanLuongTong,
            soHo = soHo,
            soNgaySd = split.totalDays,
            tienChuaThue = tongTienChuaThue,
            thueVat = tienThue,
            vatRate = vatRate,
            tongTienCoThue = tongTienCoThue,
            chiTietBacThang = kqKy2.chiTietBacThang, // Chi tiết mặc định hiển thị kỳ mới
            
            isDoiGia = true,
            ngayFrom = startDate.toString(),
            ngayTo = endDate.toString(),
            ngayDoiGia = changeDate.toString(),
            soNgayKy1 = split.daysPeriod1,
            soNgayKy2 = split.daysPeriod2,
            sanLuongKy1 = split.kwhPeriod1.toDouble(),
            sanLuongKy2 = split.kwhPeriod2.toDouble(),
            tienKy1ChuaThue = kqKy1.tienChuaThue,
            tienKy2ChuaThue = kqKy2.tienChuaThue,
            chiTietKy1 = kqKy1.chiTietBacThang,
            chiTietKy2 = kqKy2.chiTietBacThang,
            tieuDe = "Tiền điện đổi giá trong kỳ (Split Period)"
        )
    }
}
