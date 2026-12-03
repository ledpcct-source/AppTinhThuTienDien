package com.vf5dev.apptinhoadondien.domain.ai

import com.vf5dev.apptinhoadondien.domain.model.ChatMessage

object ElectricityChatEngine {

    fun processQuery(query: String?): ChatMessage {
        if (query.isNullOrBlank()) {
            return ChatMessage(
                id = generateId(),
                text = "Xin chào cô chú và anh chị! 👋\nTôi là Trợ lý Tư vấn Điện & Nước thông minh.\n\nTôi có thể giải đáp dễ hiểu về:\n• Bảng giá điện 5 bậc mới (QĐ 2892) và 6 bậc cũ\n• Cách ghi chỉ số điện, nước và gửi hóa đơn (Bill) phòng trọ qua Zalo\n• Quy định giá điện nhà trọ & cách ghép định mức nhiều hộ\n• Mẹo dùng máy lạnh, tủ lạnh, bình nóng lạnh tiết kiệm tiền điện.",
                isFromBot = true,
                suggestions = getInitialSuggestions()
            )
        }

        val normalized = removeAccent(query.lowercase().trim())
        val nextSuggestions = mutableListOf<String>()

        // 0. Hướng dẫn quản lý phòng trọ, ghi điện nước & gửi Bill Zalo
        if (normalized.contains("gui bill") || normalized.contains("zalo") || normalized.contains("tien nuoc") || normalized.contains("chi so nuoc") || normalized.contains("quan ly phong") || normalized.contains("chua thu")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Quy định điện nhà trọ")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "🏠 HƯỚNG DẪN QUẢN LÝ PHÒNG TRỌ & GỬI HÓA ĐƠN ZALO:\n\n" +
                    "Bước 1 - Cài đặt giá cố định:\n" +
                    "• Vào mục 'Quản lý phòng & Điện nước trọ', bấm nút 'Cài đặt giá' để nhập đơn giá điện (đ/kWh), đơn giá nước (đ/m³), tiền phòng, phí rác/wifi và số tài khoản ngân hàng.\n\n" +
                    "Bước 2 - Ghi chỉ số hàng tháng:\n" +
                    "• Bấm vào từng phòng rồi chọn 'Ghi Điện Nước'. Chỉ số cũ tháng trước sẽ tự động điền sẵn, cô chú chỉ cần nhập chỉ số mới là máy tự tính thành tiền.\n\n" +
                    "Bước 3 - Gửi hóa đơn & Theo dõi thu tiền:\n" +
                    "• Bấm 'Gửi Bill Zalo' để gửi phiếu báo tiền rõ đẹp cho khách thuê.\n" +
                    "• Phòng nào đóng tiền xong, bấm vào ô 'ĐÃ THU'. Bấm tab lọc 'Chưa thu' để xem ngay danh sách những phòng còn nợ tiền.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 1. Chào hỏi / Giới thiệu tính năng
        if (normalized.matches(Regex(".*(chao|hello|hi|alo|ban la ai|tro ly|tinh nang|chuc nang|app co gi).*"))) {
            nextSuggestions.add("Cách ghi điện nước & gửi Zalo")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Quy định điện nhà trọ")
            return ChatMessage(
                id = generateId(),
                text = "👋 Chào cô chú và anh chị! Ứng dụng có các chức năng chính rất dễ dùng:\n\n" +
                    "1. Quản lý phòng trọ & Điện nước: Ghi số điện, số nước, cộng tiền phòng/rác/wifi, lọc người chưa đóng tiền và gửi phiếu báo qua Zalo.\n" +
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
            nextSuggestions.add("Cách ghi điện nước & gửi Zalo")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "🏠 QUY ĐỊNH VỀ TIỀN ĐIỆN NHÀ TRỌ:\n\n" +
                    "1. Nếu người thuê có đăng ký tạm trú / hợp đồng từ 12 tháng:\n" +
                    "   • Cứ 4 người thuê được tính là 1 hộ gia đình để hưởng giá điện bậc thang từ Bậc 1.\n\n" +
                    "2. Nếu khách thuê ngắn hạn không xác định rõ số hộ:\n" +
                    "   • Theo quy định EVN, áp dụng mức giá cố định Bậc 3 (2.894 đ/kWh chưa thuế VAT).\n\n" +
                    "💡 Mẹo cho chủ nhà trọ: Cô chú có thể vào mục 'Quản lý phòng & Điện nước trọ' ngay ngoài trang chủ để cài đặt đơn giá điện, nước cố định, ghi chỉ số từng phòng và gửi phiếu thu qua Zalo rất tiện lợi!",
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
            nextSuggestions.add("Cách ghi điện nước & gửi Zalo")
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
            "Cách ghi điện nước & gửi Zalo",
            "Bảng giá 5 bậc mới",
            "Quy định điện nhà trọ",
            "Mẹo giảm tiền máy lạnh",
            "Cách tính chỉ số cũ mới",
            "Làm sao biết có bị rò điện?"
        )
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
