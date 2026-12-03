package com.vf5dev.apptinhoadondien.domain.ai

import com.vf5dev.apptinhoadondien.data.repository.MeterTrackingRepository
import com.vf5dev.apptinhoadondien.domain.model.ChatMessage
import com.vf5dev.apptinhoadondien.domain.model.MonthlyReading
import com.vf5dev.apptinhoadondien.domain.model.Room
import com.vf5dev.apptinhoadondien.domain.model.WaterBillingMode
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong

object ElectricityChatEngine {

    fun processQuery(
        query: String?,
        meterRepository: MeterTrackingRepository? = null,
        referenceMonth: Int? = null,
        referenceYear: Int? = null
    ): ChatMessage {
        if (query.isNullOrBlank()) {
            return ChatMessage(
                id = generateId(),
                text = "Xin chào cô chú và anh chị! 👋\nTôi là Trợ lý Tư vấn Điện & Nước thông minh.\n\nTôi có thể giải đáp dễ hiểu về:\n• Tra cứu tiền trọ, tiền điện nước từng phòng (VD: \"Tiền trọ tháng này phòng 101 bao nhiêu?\")\n• Bảng giá điện 5 bậc mới (QĐ 2892) và 6 bậc cũ\n• Cách ghi chỉ số điện, nước và chia sẻ hóa đơn (Bill) phòng trọ\n• Quy định giá điện nhà trọ & mẹo tiết kiệm điện.",
                isFromBot = true,
                suggestions = getInitialSuggestions()
            )
        }

        val normalized = removeAccent(query.lowercase().trim())
        val nextSuggestions = mutableListOf<String>()

        // -1. Tra cứu trực tiếp tiền trọ / điện nước của từng phòng hoặc danh sách chưa thu từ dữ liệu trên máy
        if (meterRepository != null) {
            val roomLookupReply = tryAnswerRoomBillingQuery(
                normalized = normalized,
                meterRepository = meterRepository,
                referenceMonth = referenceMonth,
                referenceYear = referenceYear
            )
            if (roomLookupReply != null) {
                return roomLookupReply
            }
        }

        // 0. Hướng dẫn quản lý phòng trọ, ghi điện nước & gửi Bill
        if (normalized.contains("gui bill") || normalized.contains("zalo") || normalized.contains("hoa don") || normalized.contains("tien nuoc") || normalized.contains("chi so nuoc") || normalized.contains("quan ly phong") || normalized.contains("chua thu")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Quy định điện nhà trọ")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "🏠 HƯỚNG DẪN QUẢN LÝ PHÒNG TRỌ & GỬI HÓA ĐƠN:\n\n" +
                    "Bước 1 - Cài đặt giá cố định:\n" +
                    "• Vào mục 'Sổ Thu Tiền Điện & Nước', bấm nút 'Thiết lập giá' để nhập đơn giá điện (đ/kWh), đơn giá nước (theo m³ hoặc theo người), tiền phòng, phí rác/wifi và số tài khoản ngân hàng.\n\n" +
                    "Bước 2 - Ghi chỉ số hàng tháng:\n" +
                    "• Bấm vào từng phòng rồi chọn 'Ghi Điện Nước'. Chỉ số cũ tháng trước sẽ tự động điền sẵn, cô chú chỉ cần nhập chỉ số mới là máy tự tính thành tiền.\n\n" +
                    "Bước 3 - Gửi hóa đơn & Theo dõi thu tiền:\n" +
                    "• Bấm 'Gửi hóa đơn' để chia sẻ phiếu báo tiền rõ đẹp cho khách thuê qua ứng dụng nhắn tin.\n" +
                    "• Phòng nào đóng tiền xong, bấm vào ô 'ĐÃ THU'. Bấm tab lọc 'Chưa thu' để xem ngay danh sách những phòng còn nợ tiền.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 1. Chào hỏi / Giới thiệu tính năng
        if (normalized.matches(Regex(".*(chao|hello|hi|alo|ban la ai|tro ly|tinh nang|chuc nang|app co gi).*"))) {
            nextSuggestions.add("Cách ghi điện nước & gửi Bill")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Quy định điện nhà trọ")
            return ChatMessage(
                id = generateId(),
                text = "👋 Chào cô chú và anh chị! Ứng dụng có các chức năng chính rất dễ dùng:\n\n" +
                    "1. Quản lý phòng trọ & Điện nước: Ghi số điện, số nước, cộng tiền phòng/rác/wifi, lọc người chưa đóng tiền và chia sẻ phiếu báo.\n" +
                    "2. Tính tiền điện gia đình: Tự tính theo bảng giá 5 bậc mới hoặc 6 bậc cũ.\n" +
                    "3. So sánh giá điện: Đối chiếu giữa điện sinh hoạt, nhà trọ và kinh doanh.\n" +
                    "4. Phân tích & Lịch sử: Lưu lại hóa đơn trên máy để đối chiếu qua nhiều tháng.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 2. Biểu giá 5 bậc mới (QĐ 2892)
        if (normalized.contains("5 bac") || normalized.contains("gia moi") || normalized.contains("2892") || normalized.contains("bieu gia moi")) {
            nextSuggestions.add("So sánh 5 bậc và 6 bậc")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "📊 BẢNG GIÁ ĐIỆN SINH HOẠT 5 BẬC MỚI (QĐ 2892/QĐ-BCT):\n\n" +
                    "• Bậc 1 (từ 0 đến 100 kWh): 1.901 đ/kWh\n" +
                    "• Bậc 2 (từ 101 đến 200 kWh): 2.289 đ/kWh\n" +
                    "• Bậc 3 (từ 201 đến 400 kWh): 2.894 đ/kWh\n" +
                    "• Bậc 4 (từ 401 đến 700 kWh): 3.456 đ/kWh\n" +
                    "• Bậc 5 (từ 701 kWh trở lên): 3.844 đ/kWh\n\n" +
                    "Lưu ý: Đơn giá trên chưa cộng thuế GTGT (VAT 8% hoặc 10%). Đa số các hộ gia đình dùng dưới 400 kWh/tháng sẽ đỡ bị nhảy bậc cao hơn so với trước đây.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 3. Biểu giá 6 bậc cũ
        if (normalized.contains("6 bac") || normalized.contains("gia cu") || normalized.contains("1488") || normalized.contains("2699")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("So sánh 5 bậc và 6 bậc")
            return ChatMessage(
                id = generateId(),
                text = "📊 BẢNG GIÁ ĐIỆN SINH HOẠT 6 BẬC CŨ:\n\n" +
                    "• Bậc 1 (0 – 50 kWh): 1.984 đ/kWh\n" +
                    "• Bậc 2 (51 – 100 kWh): 2.050 đ/kWh\n" +
                    "• Bậc 3 (101 – 200 kWh): 2.380 đ/kWh\n" +
                    "• Bậc 4 (201 – 300 kWh): 2.998 đ/kWh\n" +
                    "• Bậc 5 (301 – 400 kWh): 3.350 đ/kWh\n" +
                    "• Bậc 6 (Trên 400 kWh): 3.460 đ/kWh\n\n" +
                    "Nhược điểm của 6 bậc cũ là mỗi bậc rất ngắn (chỉ 50 đến 100 số điện), nên mùa nắng nóng bật điều hòa rất nhanh bị tính giá cao.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 4. So sánh 5 bậc mới vs 6 bậc cũ
        if (normalized.contains("so sanh") && (normalized.contains("5 bac") || normalized.contains("6 bac") || normalized.contains("cu") || normalized.contains("moi"))) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "⚖️ SO SÁNH BẢNG GIÁ 5 BẬC MỚI VÀ 6 BẬC CŨ:\n\n" +
                    "1. Dùng dưới 100 số điện: Giá mới (1.901 đ) rẻ hơn cả bậc 1 và bậc 2 cũ -> Giảm tiền điện!\n" +
                    "2. Dùng từ 101 đến 200 số điện: Giá mới 2.289 đ rẻ hơn giá cũ 2.380 đ -> Có lợi hơn!\n" +
                    "3. Dùng từ 201 đến 400 số điện: Bậc 3 mới kéo rộng tới tận 400 số (2.894 đ), không bị nhảy sớm lên bậc 4, bậc 5 như trước.\n" +
                    "4. Dùng quá 700 số điện: Bậc 5 mới (3.844 đ) cao hơn nhằm khuyến khích tiết kiệm điện ở các hộ dùng rất nhiều.\n\n" +
                    "👉 Tóm lại: Hầu hết gia đình dùng dưới 500 số điện/tháng đều có hóa đơn nhẹ hơn hoặc tương đương!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 5. Nhà trọ / Phòng trọ
        if (normalized.contains("phong tro") || normalized.contains("nha tro") || normalized.contains("sinh vien") || normalized.contains("cong nhan") || normalized.contains("chu tro")) {
            nextSuggestions.add("Cách ghi điện nước & gửi Bill")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "🏠 QUY ĐỊNH VỀ TIỀN ĐIỆN NHÀ TRỌ:\n\n" +
                    "1. Nếu người thuê có đăng ký tạm trú / hợp đồng từ 12 tháng:\n" +
                    "   • Cứ 4 người thuê được tính là 1 hộ gia đình để hưởng giá điện bậc thang từ Bậc 1.\n\n" +
                    "2. Nếu khách thuê ngắn hạn không xác định rõ số hộ:\n" +
                    "   • Theo quy định hiện hành, áp dụng mức giá cố định Bậc 3 (2.894 đ/kWh chưa thuế VAT).\n\n" +
                    "💡 Mẹo cho chủ nhà trọ: Cô chú có thể vào mục 'Sổ Thu Tiền Điện & Nước' ngay ngoài trang chủ để cài đặt đơn giá điện, nước cố định, ghi chỉ số từng phòng và chia sẻ phiếu thu rất tiện lợi!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 6. Định mức Số Hộ
        if (normalized.contains("so ho") || normalized.contains("chung cong to") || normalized.contains("dinh muc") || normalized.contains("nhan so ho") || normalized.contains("nhieu ho")) {
            nextSuggestions.add("Cách tính theo số ngày")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            return ChatMessage(
                id = generateId(),
                text = "👨‍👩‍👧‍👦 ĐỊNH MỨC NHIỀU HỘ DÙNG CHUNG ĐỒNG HỒ ĐIỆN:\n\n" +
                    "• Khi 2 hay nhiều hộ gia đình ở chung nhà và dùng chung 1 công tơ điện, số điện định mức ở mỗi bậc sẽ được nhân lên theo số hộ.\n\n" +
                    "• Ví dụ nhà có 2 hộ (theo bảng 5 bậc mới):\n" +
                    "  - Bậc 1 được tới 200 số điện (thay vì 100 số) giá rẻ 1.901 đ.\n" +
                    "  - Bậc 2 được tiếp 200 số điện giá 2.289 đ.\n\n" +
                    "• Thủ tục: Mang căn cước công dân và thông tin cư trú (VNeID) ra Điện lực để đăng ký cấp thêm định mức hộ.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 7. Tính định mức theo số ngày
        if (normalized.contains("so ngay") || normalized.contains("doi gia") || normalized.contains("split") || normalized.contains("chu ky") || normalized.contains("ngay sd")) {
            nextSuggestions.add("Cách tính chỉ số cũ mới")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            return ChatMessage(
                id = generateId(),
                text = "📅 CÁCH TÍNH KHI SỐ NGÀY GHI ĐIỆN KHÔNG TRÒN 30 NGÀY:\n\n" +
                    "Khi ngành điện chốt chỉ số sớm hoặc trễ hơn 30 ngày (ví dụ 28 ngày hoặc 32 ngày), định mức mỗi bậc sẽ tăng giảm tương ứng theo công thức:\n\n" +
                    "👉 Định mức thực tế = (Định mức chuẩn × Số hộ ÷ 30 ngày) × Số ngày thực dùng\n\n" +
                    "• Ví dụ dễ hiểu: Nếu chỉ dùng 15 ngày (nửa tháng) cho 1 hộ:\n" +
                    "  Bậc 1 thay vì 100 số điện sẽ được tính là 50 số điện.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 8. Điện Kinh Doanh
        if (normalized.contains("kinh doanh") || normalized.contains("gio cao diem") || normalized.contains("thap diem") || normalized.contains("3 gia") || normalized.contains("dich vu")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "⏰ KHUNG GIỜ ĐIỆN KINH DOANH DỊCH VỤ:\n\n" +
                    "🔴 Giờ cao điểm (giá đắt nhất ~ 4.937 đ/kWh):\n" +
                    "• Thứ 2 đến Thứ 7: từ 9h30 – 11h30 trưa và 17h00 – 20h00 tối.\n" +
                    "• Chủ nhật: Không tính giờ cao điểm.\n\n" +
                    "🟢 Giờ thấp điểm (giá rẻ nhất ~ 1.822 đ/kWh):\n" +
                    "• Từ 22h00 đêm đến 04h00 sáng hôm sau.\n\n" +
                    "🔵 Giờ bình thường (~ 3.152 đ/kWh): Các khung giờ còn lại.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 9. Thuế VAT
        if (normalized.contains("thue") || normalized.contains("vat") || normalized.contains("8%") || normalized.contains("10%")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách tính chỉ số cũ mới")
            return ChatMessage(
                id = generateId(),
                text = "🧾 THUẾ GIÁ TRỊ GIA TĂNG (VAT) TRÊN HÓA ĐƠN ĐIỆN:\n\n" +
                    "• Mức 8%: Áp dụng trong thời gian Nhà nước hỗ trợ giảm 2% thuế GTGT.\n" +
                    "• Mức 10%: Mức thuế chuẩn thông thường.\n\n" +
                    "• Cách tính rất đơn giản:\n" +
                    "  Tiền thuế = Tiền điện chưa thuế × 8% (hoặc 10%)\n" +
                    "  Tổng phải đóng = Tiền điện chưa thuế + Tiền thuế.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 10. Mẹo Máy Lạnh
        if (normalized.contains("may lanh") || normalized.contains("dieu hoa") || normalized.contains("nhiet do") || normalized.contains("giam tien")) {
            nextSuggestions.add("Mẹo tiết kiệm điện tủ lạnh")
            nextSuggestions.add("Bình nóng lạnh dùng sao tiết kiệm?")
            nextSuggestions.add("Làm sao biết có bị rò điện?")
            return ChatMessage(
                id = generateId(),
                text = "❄️ 4 MẸO GIẢM 30% TIỀN ĐIỆN MÁY LẠNH DỄ LÀM NHẤT:\n\n" +
                    "1. Để nhiệt độ từ 26°C đến 28°C và bật thêm 1 chiếc quạt quay nhẹ: Vừa mát đều khắp phòng, người lớn tuổi không bị lạnh buốt cổ họng, vừa giảm mạnh tiền điện.\n" +
                    "2. Hẹn giờ tắt máy lạnh lúc 4h - 5h sáng: Phòng vẫn giữ hơi mát đến sáng.\n" +
                    "3. Rửa lưới lọc bụi máy lạnh mỗi tháng 1 lần để hơi mát thổi ra nhẹ nhàng.\n" +
                    "4. Khép kín cửa phòng và kéo rèm che nắng hướng Tây.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 11. Mẹo Tủ Lạnh
        if (normalized.contains("tu lanh") || normalized.contains("ngan da") || normalized.contains("gioang")) {
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Bình nóng lạnh dùng sao tiết kiệm?")
            return ChatMessage(
                id = generateId(),
                text = "🧊 MẸO DÙNG TỦ LẠNH BỀN VÀ ÍT TỐN ĐIỆN:\n\n" +
                    "• Kê tủ lạnh cách tường khoảng 10 phân (10cm) để lưng tủ thoát hơi nóng.\n" +
                    "• Chờ thức ăn, canh nóng nguội hẳn rồi mới cất vào tủ.\n" +
                    "• Kiểm tra viền cao su cửa tủ: Nếu viền chai cứng làm hở hơi lạnh ra ngoài, tủ sẽ chạy suốt ngày đêm rất tốn điện.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 12. Mẹo Bình Nước Nóng
        if (normalized.contains("binh nong lanh") || normalized.contains("nuoc nong") || normalized.contains("tam")) {
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Làm sao biết có bị rò điện?")
            return ChatMessage(
                id = generateId(),
                text = "🚿 DÙNG BÌNH NÓNG LẠNH AN TOÀN CHO NGƯỜI LỚN TUỔI & TRẺ NHỎ:\n\n" +
                    "1. Chỉ bật trước khi tắm khoảng 15 phút, sau đó TẮT CẦU DAO ĐIỆN rồi mới vào tắm: Vừa an toàn tuyệt đối 100%, vừa tiết kiệm hơn 100.000 đ/tháng.\n" +
                    "2. Không nên bật công tắc bình nóng lạnh ngâm suốt 24/24 giờ.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 13. Kiểm tra rò điện
        if (normalized.contains("ro dien") || normalized.contains("chay nhanh") || normalized.contains("cong to") || normalized.contains("dong ho")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "🔍 CÁCH KIỂM TRA NHÀ CÓ BỊ RÒ ĐIỆN HAY KHÔNG:\n\n" +
                    "Bước 1: Tắt hết đèn quạt và rút toàn bộ phích cắm tủ lạnh, tivi trong nhà.\n" +
                    "Bước 2: Ra nhìn đồng hồ điện:\n" +
                    "• Nếu đồng hồ cơ đứng im (hoặc đèn đỏ đồng hồ điện tử ngừng chớp): Đường dây an toàn.\n" +
                    "• Nếu đã rút hết phích cắm mà đồng hồ vẫn quay/chớp đèn: Dây điện âm tường bị ẩm rò điện, cần gọi thợ điện kiểm tra ngay!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 14. Chỉ số cũ / mới
        if (normalized.contains("chi so") || normalized.contains("cu moi") || normalized.contains("he so nhan")) {
            nextSuggestions.add("Cách ghi điện nước & gửi Bill")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            return ChatMessage(
                id = generateId(),
                text = "🔢 CÁCH TÍNH SỐ ĐIỆN & SỐ NƯỚC TỪ ĐỒNG HỒ:\n\n" +
                    "• Công thức chung rất đơn giản:\n" +
                    "  Số lượng tiêu thụ = Chỉ số mới − Chỉ số cũ\n" +
                    "  Thành tiền = Số lượng tiêu thụ × Đơn giá\n\n" +
                    "• Ví dụ: Tháng trước đồng hồ điện là 1.200, tháng này là 1.350 -> Đã dùng: 1.350 − 1.200 = 150 số điện (kWh).",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        return ChatMessage(
            id = generateId(),
            text = "Cô chú và anh chị có thể chạm trực tiếp vào một trong các câu hỏi gợi ý bên dưới để xem hướng dẫn chi tiết nhé:",
            isFromBot = true,
            suggestions = getInitialSuggestions()
        )
    }

    fun getInitialSuggestions(): List<String> {
        return listOf(
            "Tiền trọ tháng này phòng 101",
            "Phòng 101 tháng trước bao nhiêu?",
            "Phòng nào chưa đóng tiền?",
            "Cách ghi điện nước & gửi Bill",
            "Bảng giá 5 bậc mới",
            "Mẹo giảm tiền máy lạnh"
        )
    }

    private fun tryAnswerRoomBillingQuery(
        normalized: String,
        meterRepository: MeterTrackingRepository,
        referenceMonth: Int?,
        referenceYear: Int?
    ): ChatMessage? {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val refMonth = referenceMonth ?: now.monthNumber
        val refYear = referenceYear ?: now.year

        val rooms = meterRepository.getRooms()
        if (rooms.isEmpty()) return null

        val matchedRoom = findMatchingRoom(normalized, rooms)
        val asksAboutBilling = normalized.contains("tien") ||
            normalized.contains("phong") ||
            normalized.contains("thang") ||
            normalized.contains("bao nhieu") ||
            normalized.contains("chua thu") ||
            normalized.contains("chua dong") ||
            normalized.contains("con no") ||
            normalized.contains("hoa don") ||
            normalized.contains("bill")

        if (matchedRoom == null && !asksAboutBilling) return null

        // Trường hợp 1: Hỏi cụ thể 1 phòng (VD: "tiền trọ tháng này của phòng 101 bao nhiêu")
        if (matchedRoom != null) {
            val (prevMonth, prevYear) = previousCycle(refMonth, refYear)
            val asksBoth = (normalized.contains("thang nay") && normalized.contains("thang truoc")) ||
                (normalized.contains("thang nay") && normalized.contains("thang roi"))

            if (asksBoth) {
                val thisReading = meterRepository.getReadingForRoom(matchedRoom.id, refMonth, refYear)
                val prevReading = meterRepository.getReadingForRoom(matchedRoom.id, prevMonth, prevYear)
                val text = buildRoomComparisonReply(matchedRoom, refMonth, refYear, thisReading, prevMonth, prevYear, prevReading)
                return ChatMessage(
                    id = generateId(),
                    text = text,
                    isFromBot = true,
                    suggestions = listOf(
                        "Phòng nào chưa đóng tiền?",
                        "Tiền trọ tháng này phòng 102",
                        "Cách ghi điện nước & gửi Bill"
                    )
                )
            }

            val (targetMonth, targetYear, cycleLabel) = resolveTargetCycle(normalized, refMonth, refYear)
            val reading = meterRepository.getReadingForRoom(matchedRoom.id, targetMonth, targetYear)
            val (compareMonth, compareYear) = if (targetMonth == refMonth && targetYear == refYear) {
                previousCycle(refMonth, refYear)
            } else {
                refMonth to refYear
            }
            val compareReading = meterRepository.getReadingForRoom(matchedRoom.id, compareMonth, compareYear)

            val text = if (reading != null) {
                buildSingleRoomReadingReply(
                    room = matchedRoom,
                    cycleLabel = cycleLabel,
                    reading = reading,
                    compareMonth = compareMonth,
                    compareYear = compareYear,
                    compareReading = compareReading
                )
            } else {
                val latest = meterRepository.getReadingHistory(matchedRoom.id).firstOrNull()
                buildString {
                    appendLine("🏠 ${matchedRoom.roomNumber}${if (matchedRoom.tenantName.isNotBlank()) " (${matchedRoom.tenantName})" else ""}:")
                    appendLine("• Kỳ T${pad2(targetMonth)}/$targetYear ($cycleLabel) chưa được ghi chỉ số.")
                    if (latest != null) {
                        appendLine("\n📌 Kỳ gần nhất đã ghi là T${pad2(latest.month)}/${latest.year}:")
                        appendLine("• Tổng tiền: ${formatMoney(latest.totalAmount)} đ (${if (latest.isPaid) "Đã thu" else "Chưa thu"})")
                    }
                }.trimEnd()
            }

            return ChatMessage(
                id = generateId(),
                text = text,
                isFromBot = true,
                suggestions = listOf(
                    "${matchedRoom.roomNumber} tháng trước bao nhiêu?",
                    "${matchedRoom.roomNumber} tháng này bao nhiêu?",
                    "Phòng nào chưa đóng tiền?"
                )
            )
        }

        // Trường hợp 2: Hỏi chung phòng nào chưa đóng / tổng tiền trọ tháng này
        val asksUnpaid = normalized.contains("chua thu") || normalized.contains("chua dong") || normalized.contains("con no")
        val asksCycleSummary = normalized.contains("tong tien") || normalized.contains("tien tro thang") || normalized.contains("bao nhieu phong")
        if (asksUnpaid || asksCycleSummary) {
            val (targetMonth, targetYear, cycleLabel) = resolveTargetCycle(normalized, refMonth, refYear)
            val readings = meterRepository.getReadingsForCycle(targetMonth, targetYear)
            val readingByRoom = readings.associateBy { it.roomId }
            val unpaidRooms = rooms.filter { r -> readingByRoom[r.id]?.isPaid == false }
            val unrecordedRooms = rooms.filter { r -> readingByRoom[r.id] == null }
            val totalBilled = readings.sumOf { it.totalAmount }
            val totalPaid = readings.filter { it.isPaid }.sumOf { it.totalAmount }
            val totalUnpaid = readings.filter { !it.isPaid }.sumOf { it.totalAmount }

            val text = buildString {
                appendLine("📊 TỔNG HỢP TIỀN TRỌ KỲ T${pad2(targetMonth)}/$targetYear ($cycleLabel):")
                appendLine("• Tổng đã lập phiếu: ${formatMoney(totalBilled)} đ (${readings.size}/${rooms.size} phòng)")
                appendLine("• Đã thu: ${formatMoney(totalPaid)} đ")
                appendLine("• Chưa thu: ${formatMoney(totalUnpaid)} đ")
                if (unpaidRooms.isNotEmpty()) {
                    appendLine("\n⏳ Danh sách chưa đóng tiền:")
                    unpaidRooms.forEach { r ->
                        val amt = readingByRoom[r.id]?.totalAmount ?: 0.0
                        appendLine("   - ${r.roomNumber}: ${formatMoney(amt)} đ")
                    }
                }
                if (unrecordedRooms.isNotEmpty()) {
                    appendLine("\n📝 Chưa ghi chỉ số: ${unrecordedRooms.joinToString(", ") { it.roomNumber }}")
                }
            }.trimEnd()

            return ChatMessage(
                id = generateId(),
                text = text,
                isFromBot = true,
                suggestions = listOf(
                    "Tiền trọ tháng này phòng 101",
                    "Phòng 101 tháng trước bao nhiêu?",
                    "Cách ghi điện nước & gửi Bill"
                )
            )
        }

        return null
    }

    private fun findMatchingRoom(normalized: String, rooms: List<Room>): Room? {
        for (room in rooms) {
            val normRoom = removeAccent(room.roomNumber.lowercase().trim())
            if (normRoom.isNotBlank() && normalized.contains(normRoom)) {
                return room
            }
        }
        for (room in rooms) {
            val normRoom = removeAccent(room.roomNumber.lowercase().trim())
            val codeToken = normRoom.removePrefix("phong").trim()
            if (codeToken.isNotBlank()) {
                val regex = Regex("(^|\\s)${Regex.escape(codeToken)}(\\s|$|\\?|\\.|,)")
                if (regex.containsMatchIn(normalized)) {
                    return room
                }
            }
        }
        return null
    }

    private fun resolveTargetCycle(normalized: String, refMonth: Int, refYear: Int): Triple<Int, Int, String> {
        if (normalized.contains("thang truoc") || normalized.contains("thang roi") || normalized.contains("ky truoc")) {
            val (m, y) = previousCycle(refMonth, refYear)
            return Triple(m, y, "tháng trước")
        }
        val monthMatch = Regex("thang\\s+(\\d{1,2})(?:\\s*/\\s*(\\d{4}))?").find(normalized)
        if (monthMatch != null) {
            val m = monthMatch.groupValues[1].toIntOrNull()?.coerceIn(1, 12) ?: refMonth
            val y = monthMatch.groupValues[2].toIntOrNull() ?: if (m > refMonth) refYear - 1 else refYear
            return Triple(m, y, "tháng $m/$y")
        }
        return Triple(refMonth, refYear, "tháng này")
    }

    private fun previousCycle(month: Int, year: Int): Pair<Int, Int> {
        return if (month <= 1) 12 to (year - 1) else (month - 1) to year
    }

    private fun buildSingleRoomReadingReply(
        room: Room,
        cycleLabel: String,
        reading: MonthlyReading,
        compareMonth: Int,
        compareYear: Int,
        compareReading: MonthlyReading?
    ): String {
        return buildString {
            appendLine("🏠 CHI TIẾT TIỀN TRỌ ${room.roomNumber.uppercase()} - T${pad2(reading.month)}/${reading.year} ($cycleLabel):")
            if (room.tenantName.isNotBlank()) {
                appendLine("👤 Người thuê: ${room.tenantName} (${reading.occupantCount} người)")
            }
            appendLine("⚡ Tiền điện: ${formatMoney(reading.resolvedElectricAmount)} đ (${formatDecimal1(reading.consumptionKwh)} kWh)")
            if (reading.waterBillingMode == WaterBillingMode.PER_PERSON) {
                appendLine("💧 Tiền nước: ${formatMoney(reading.waterAmount)} đ (${reading.occupantCount} người × ${formatMoney(reading.waterUnitPrice)} đ)")
            } else {
                appendLine("💧 Tiền nước: ${formatMoney(reading.waterAmount)} đ (${formatDecimal1(reading.waterConsumptionM3)} m³)")
            }
            if (reading.roomRent > 0) appendLine("🛏️ Tiền phòng: ${formatMoney(reading.roomRent)} đ")
            if (reading.wifiFee > 0) appendLine("🌐 Wifi: ${formatMoney(reading.wifiFee)} đ")
            if (reading.trashFee > 0) appendLine("🗑️ Rác/vệ sinh: ${formatMoney(reading.trashFee)} đ")
            if (reading.otherFee > 0) appendLine("➕ Phí khác: ${formatMoney(reading.otherFee)} đ")
            appendLine("━━━━━━━━━━━━━━━━")
            appendLine("💰 TỔNG CỘNG: ${formatMoney(reading.totalAmount)} đ")
            appendLine("📌 Trạng thái: ${if (reading.isPaid) "✅ ĐÃ THU TIỀN" else "⏳ CHƯA THU TIỀN"}")

            if (compareReading != null) {
                val diff = reading.totalAmount - compareReading.totalAmount
                val diffText = when {
                    diff > 0 -> "tăng ${formatMoney(diff)} đ"
                    diff < 0 -> "giảm ${formatMoney(abs(diff))} đ"
                    else -> "bằng đúng"
                }
                appendLine("\n📈 So với kỳ T${pad2(compareMonth)}/$compareYear (${formatMoney(compareReading.totalAmount)} đ): $diffText.")
            }
        }.trimEnd()
    }

    private fun buildRoomComparisonReply(
        room: Room,
        thisMonth: Int,
        thisYear: Int,
        thisReading: MonthlyReading?,
        prevMonth: Int,
        prevYear: Int,
        prevReading: MonthlyReading?
    ): String {
        return buildString {
            appendLine("🏠 ĐỐI CHIẾU TIỀN TRỌ ${room.roomNumber.uppercase()}:")
            if (thisReading != null) {
                appendLine("• Tháng này (T${pad2(thisMonth)}/$thisYear): ${formatMoney(thisReading.totalAmount)} đ (${if (thisReading.isPaid) "Đã thu" else "Chưa thu"})")
            } else {
                appendLine("• Tháng này (T${pad2(thisMonth)}/$thisYear): Chưa ghi chỉ số")
            }
            if (prevReading != null) {
                appendLine("• Tháng trước (T${pad2(prevMonth)}/$prevYear): ${formatMoney(prevReading.totalAmount)} đ (${if (prevReading.isPaid) "Đã thu" else "Chưa thu"})")
            } else {
                appendLine("• Tháng trước (T${pad2(prevMonth)}/$prevYear): Chưa có dữ liệu")
            }
            if (thisReading != null && prevReading != null) {
                val diff = thisReading.totalAmount - prevReading.totalAmount
                val diffText = when {
                    diff > 0 -> "Tăng ${formatMoney(diff)} đ"
                    diff < 0 -> "Giảm ${formatMoney(abs(diff))} đ"
                    else -> "Không đổi"
                }
                appendLine("• Chênh lệch: $diffText")
            }
        }.trimEnd()
    }

    private fun pad2(v: Int): String = v.toString().padStart(2, '0')

    private fun formatMoney(amount: Double): String {
        val number = amount.roundToLong()
        val s = abs(number).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            sb.append(s[i])
            count++
            if (count % 3 == 0 && i > 0) sb.append('.')
        }
        return if (number < 0) "-${sb.reverse()}" else sb.reverse().toString()
    }

    private fun formatDecimal1(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        val whole = rounded.toLong()
        val rem = kotlin.math.round(abs(rounded - whole) * 10.0).toLong()
        return if (rem > 0) "${formatMoney(whole.toDouble())},$rem" else formatMoney(whole.toDouble())
    }

    private var idCounter = 0
    private fun generateId(): String = "msg_${++idCounter}"

    private fun removeAccent(s: String?): String {
        if (s == null) return ""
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
        val sb = StringBuilder()
        for (ch in s) {
            sb.append(accents[ch] ?: ch)
        }
        return sb.toString()
    }
}
