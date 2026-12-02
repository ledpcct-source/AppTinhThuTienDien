package com.vf5dev.apptinhoadondien.domain.ai

import com.vf5dev.apptinhoadondien.domain.model.ChatMessage

object ElectricityChatEngine {

    fun processQuery(query: String?): ChatMessage {
        if (query.isNullOrBlank()) {
            return ChatMessage(
                id = generateId(),
                text = "Xin chào! 👋 Tôi là **Trợ lý AI Tiết Kiệm Điện EVN**.\n\nTôi sẵn sàng giải đáp mọi câu hỏi về:\n• Bảng giá điện 5 bậc mới (QĐ 2892) & 6 bậc cũ\n• Cách tính tiền điện theo chỉ số cũ/mới, số ngày, số hộ\n• Quy định giá điện phòng trọ & kinh doanh 3 giá\n• Mẹo sử dụng điều hòa, tủ lạnh, bình nước nóng tiết kiệm điện\n• Hướng dẫn sử dụng các tính năng trong ứng dụng.",
                isFromBot = true,
                suggestions = getInitialSuggestions()
            )
        }

        val normalized = removeAccent(query.lowercase().trim())
        val nextSuggestions = mutableListOf<String>()

        // 1. Chào hỏi / Giới thiệu tính năng
        if (normalized.matches(Regex(".*(chao|hello|hi|alo|ban la ai|tro ly|tinh nang|chuc nang|app co gi).*"))) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Quy định điện nhà trọ")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "👋 Chào bạn! Tôi là Trợ lý AI Cục bộ của ứng dụng **'Thu Tính Tiền Điện'**.\n\n" +
                        "📱 **Các tính năng ứng dụng có thể giúp bạn:**\n" +
                        "1. **Tính tiền điện sinh hoạt**: Hỗ trợ cả 5 bậc mới và 6 bậc cũ, tính co giãn theo số ngày và số hộ.\n" +
                        "2. **Tính tiền điện nhà trọ**: Tự động tính theo định mức 4 người/hộ hoặc áp giá bậc 3 đúng luật.\n" +
                        "3. **Tính tiền điện kinh doanh**: Tính 3 giá (bình thường, cao điểm, thấp điểm).\n" +
                        "4. **So sánh loại khách hàng**: Đặt cạnh nhau để thấy chênh lệch giữa Sinh hoạt, Trọ và Kinh doanh.\n" +
                        "5. **Phân tích & Cảnh báo hóa đơn**: Biểu đồ trực quan, cảnh báo nguy cơ nhảy bậc giá cao.\n" +
                        "6. **Lịch sử tính toán**: Lưu và theo dõi tiền điện qua các tháng.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 2. Biểu giá 5 bậc mới (QĐ 2892)
        if (normalized.contains("5 bac") || normalized.contains("gia moi") || normalized.contains("2892") || normalized.contains("bieu gia moi")) {
            nextSuggestions.add("So sánh 5 bậc và 6 bậc")
            nextSuggestions.add("Mẹo tránh nhảy bậc 4, 5")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "📊 **Biểu giá bán lẻ điện sinh hoạt 5 BẬC MỚI (QĐ 2892/QĐ-BCT):**\n\n" +
                        "• **Bậc 1 (0 – 100 kWh)**: **1.901 đ/kWh**\n" +
                        "  *(Gộp bậc 1 và 2 cũ, giúp đa số các hộ tiêu thụ thấp được hưởng giá thấp nhất)*\n" +
                        "• **Bậc 2 (101 – 200 kWh)**: **2.289 đ/kWh**\n" +
                        "• **Bậc 3 (201 – 400 kWh)**: **2.894 đ/kWh**\n" +
                        "  *(Dải rộng tới 400 kWh, hạn chế nhảy bậc đắt cho gia đình dùng nhiều thiết bị)*\n" +
                        "• **Bậc 4 (401 – 700 kWh)**: **3.456 đ/kWh**\n" +
                        "• **Bậc 5 (Từ 701 kWh trở lên)**: **3.844 đ/kWh**\n" +
                        "  *(Mức giá cao nhất áp dụng cho các hộ dùng lượng điện rất lớn)*\n\n" +
                        "*(Lưu ý: Đơn giá trên chưa gồm 8% hoặc 10% thuế VAT)*.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 3. Biểu giá 6 bậc cũ (QĐ 1488 / QĐ 2941)
        if (normalized.contains("6 bac") || normalized.contains("gia cu") || normalized.contains("1488")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("So sánh 5 bậc và 6 bậc")
            nextSuggestions.add("Cách tính tiền sinh hoạt")
            return ChatMessage(
                id = generateId(),
                text = "📊 **Biểu giá bán lẻ điện sinh hoạt 6 BẬC CŨ:**\n\n" +
                        "• **Bậc 1 (0 – 50 kWh)**: **1.984 đ/kWh**\n" +
                        "• **Bậc 2 (51 – 100 kWh)**: **2.050 đ/kWh**\n" +
                        "• **Bậc 3 (101 – 200 kWh)**: **2.380 đ/kWh**\n" +
                        "• **Bậc 4 (201 – 300 kWh)**: **2.998 đ/kWh**\n" +
                        "• **Bậc 5 (301 – 400 kWh)**: **3.350 đ/kWh**\n" +
                        "• **Bậc 6 (Trên 400 kWh)**: **3.460 đ/kWh**\n\n" +
                        "💡 **Nhược điểm bậc cũ**: Dải bậc ngắn (mỗi bậc chỉ 50-100 kWh), các hộ dùng trên 200 kWh rất nhanh bị đẩy vào bậc 4, 5, 6 giá cao.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 4. So sánh 5 bậc mới vs 6 bậc cũ
        if (normalized.contains("so sanh") && (normalized.contains("5 bac") || normalized.contains("6 bac") || normalized.contains("cu") || normalized.contains("moi"))) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Cách tính tiền sinh hoạt")
            return ChatMessage(
                id = generateId(),
                text = "⚖️ **So sánh Biểu giá 5 Bậc mới và 6 Bậc cũ:**\n\n" +
                        "1. **Mức dùng dưới 100 kWh**: Bậc mới (1.901đ) rẻ hơn cả bậc 1 (1.984đ) và bậc 2 (2.050đ) của bậc cũ => **Tiết kiệm tiền hơn!**\n" +
                        "2. **Mức dùng 101 – 200 kWh**: Bậc mới 2.289đ so với bậc 3 cũ 2.380đ => **Có lợi hơn!**\n" +
                        "3. **Mức dùng 201 – 400 kWh**: Dải bậc 3 mới kéo dài tới 400 kWh (2.894đ), trong khi biểu giá cũ từ 301 kWh đã bị tính bậc 5 (3.350đ).\n" +
                        "4. **Mức dùng trên 700 kWh**: Bậc 5 mới có giá 3.844đ, cao hơn bậc 6 cũ (3.460đ) nhằm khuyến khích tiết kiệm năng lượng đối với biệt thự, hộ dùng rất lớn.\n\n" +
                        "👉 **Kết luận**: Hơn 85% hộ gia đình Việt Nam dùng dưới 400-500 kWh/tháng sẽ có hóa đơn tiền điện giảm hoặc tương đương!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 5. Nhà trọ / Phòng trọ / Sinh viên / Công nhân
        if (normalized.contains("phong tro") || normalized.contains("nha tro") || normalized.contains("sinh vien") || normalized.contains("cong nhan") || normalized.contains("chu tro")) {
            nextSuggestions.add("Chủ trọ thu 4000đ có đúng không?")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách đăng ký số hộ")
            return ChatMessage(
                id = generateId(),
                text = "🏠 **Quy định của Bộ Công Thương về tiền điện Nhà Trọ:**\n\n" +
                        "1. **Có hợp đồng thuê ≥ 12 tháng & đăng ký tạm trú**:\n" +
                        "   • Cứ **4 người** thuê trọ được tính là **1 hộ gia đình** để cấp định mức sinh hoạt bậc thang từ Bậc 1.\n" +
                        "   • Tiền điện được chia bình quân giúp giảm mạnh chi phí.\n\n" +
                        "2. **Trường hợp không xác định được số người (ngắn hạn)**:\n" +
                        "   • Chủ nhà trọ **phải tính theo giá bán lẻ điện bậc 3** (2.894 đ/kWh theo 5 bậc mới, hoặc 2.380 đ/kWh theo 6 bậc cũ) + VAT 8% hoặc 10%.\n\n" +
                        "⚠️ **Lưu ý Pháp luật**: Chủ trọ tự ý thu 3.500đ – 4.500đ/kWh mà không có thỏa thuận chi phí khác là vi phạm pháp luật, có thể bị xử phạt hành chính từ 20.000.000đ đến 30.000.000đ (Nghị định 17/2022/NĐ-CP).",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 6. Định mức Số Hộ (Dùng chung công tơ)
        if (normalized.contains("so ho") || normalized.contains("chung cong to") || normalized.contains("dinh muc") || normalized.contains("nhan so ho") || normalized.contains("nhieu ho")) {
            nextSuggestions.add("Cách tính theo số ngày")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Thuế VAT là bao nhiêu?")
            return ChatMessage(
                id = generateId(),
                text = "👨‍👩‍👧‍👦 **Quy định Định mức Số Hộ dùng chung công tơ điện:**\n\n" +
                        "• **Nguyên tắc**: Khi nhiều gia đình (có hộ khẩu riêng hoặc thông tin cư trú độc lập trên VNeID) dùng chung 1 công tơ, định mức mỗi bậc sẽ **nhân với số hộ**.\n\n" +
                        "• **Ví dụ với 2 hộ gia đình (5 bậc mới)**:\n" +
                        "  - Bậc 1: Được 200 kWh (100 × 2) giá 1.901đ\n" +
                        "  - Bậc 2: Được 200 kWh (100 × 2) giá 2.289đ\n" +
                        "  - Bậc 3: Được 400 kWh (200 × 2) giá 2.894đ\n\n" +
                        "👉 **Lợi ích**: Gia đình dùng tới 800 kWh vẫn chỉ nằm ở bậc 3, không bị rơi vào bậc 4, 5 giá đắt, tiết kiệm hàng triệu đồng/tháng!\n\n" +
                        "📝 **Hồ sơ đăng ký**: Mang CCCD, xác nhận cư trú (VNeID) của các hộ đến Điện lực (EVN) sở tại để làm thủ tục ghép định mức số hộ.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 7. Tính định mức theo số ngày (Split Period / Ngày đổi giá / Ngày chẵn lẻ)
        if (normalized.contains("so ngay") || normalized.contains("doi gia") || normalized.contains("split") || normalized.contains("chu ky") || normalized.contains("ngay sd")) {
            nextSuggestions.add("Cách tính chỉ số cũ mới")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách tính định mức số hộ")
            return ChatMessage(
                id = generateId(),
                text = "📅 **Công thức tính định mức co giãn theo số ngày sử dụng (EVN):**\n\n" +
                        "Khi kỳ hóa đơn không tròn 30 ngày (ví dụ 15 ngày, 32 ngày), định mức mỗi bậc được tính co giãn theo công thức chuẩn:\n\n" +
                        "$$\\text{Định mức thực tế} = \\text{round}\\left(\\frac{\\text{Định mức chuẩn} \\times \\text{Số hộ}}{\\text{Số ngày trong tháng}} \\times \\text{Số ngày sử dụng}\\right)$$\n\n" +
                        "• **Ví dụ**: Chu kỳ 15 ngày, 1 hộ (tháng 30 ngày):\n" +
                        "  - Bậc 1 chuẩn 100 kWh -> Thực tế được: $(100 / 30) \\times 15 = 50$ kWh.\n\n" +
                        "💡 **Khi có ngày đổi giá giữa kỳ**: App tự động phân tách sản lượng theo tỷ lệ ngày trước và sau ngày đổi giá để áp đúng biểu giá từng thời kỳ!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 8. Điện Kinh Doanh / Khung giờ 3 giá
        if (normalized.contains("kinh doanh") || normalized.contains("gio cao diem") || normalized.contains("thap diem") || normalized.contains("3 gia") || normalized.contains("dich vu")) {
            nextSuggestions.add("Mẹo giảm tiền giờ cao điểm")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("So sánh loại khách hàng")
            return ChatMessage(
                id = generateId(),
                text = "⏰ **Biểu giá điện Kinh Doanh & Dịch Vụ (3 Khung Giờ):**\n\n" +
                        "🔴 **Giờ cao điểm (Giá cao nhất: ~ 4.800đ – 5.000đ/kWh)**:\n" +
                        "• Thứ 2 – Thứ 7: **09h30 – 11h30** và **17h00 – 20h00**\n" +
                        "• Chủ nhật: Không có giờ cao điểm!\n\n" +
                        "🟢 **Giờ thấp điểm (Giá rẻ nhất: ~ 1.400đ – 1.800đ/kWh)**:\n" +
                        "• Tất cả các ngày trong tuần: Từ **22h00 đêm – 04h00 sáng hôm sau**.\n\n" +
                        "🔵 **Giờ bình thường (~ 2.800đ – 3.100đ/kWh)**: Các khung giờ còn lại.\n\n" +
                        "💡 **Mẹo kinh doanh**: Hãy dịch chuyển các hoạt động tiêu thụ điện lớn (giặt sấy, bơm nước, sạc thiết bị, trữ đông) vào giờ thấp điểm để giảm tới 60% tiền điện!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 9. Thuế VAT (8% vs 10%)
        if (normalized.contains("thue") || normalized.contains("vat") || normalized.contains("8%") || normalized.contains("10%")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Cách tính tiền sinh hoạt")
            return ChatMessage(
                id = generateId(),
                text = "🧾 **Về Thuế Giá Trị Gia Tăng (VAT) trên hóa đơn điện:**\n\n" +
                        "• **Mức thuế 8%**: Áp dụng trong các giai đoạn Quốc hội và Chính phủ ban hành chính sách hỗ trợ giảm 2% thuế GTGT.\n" +
                        "• **Mức thuế chuẩn 10%**: Áp dụng khi chính sách giảm thuế hết hiệu lực.\n\n" +
                        "• **Công thức tính**:\n" +
                        "  $$\\text{Tiền thuế VAT} = \\text{Tổng tiền điện trước thuế} \\times \\%\\text{VAT}$$\n" +
                        "  $$\\text{Tổng thanh toán} = \\text{Tiền trước thuế} + \\text{Tiền thuế VAT}$$\n\n" +
                        "💡 Trong app, bạn có thể bấm chọn giữa 8% hoặc 10% để kết quả khớp tuyệt đối 100% với hóa đơn EVN!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 10. Mẹo Máy Lạnh / Điều Hòa
        if (normalized.contains("may lanh") || normalized.contains("dieu hoa") || normalized.contains("nhiet do")) {
            nextSuggestions.add("Mẹo tiết kiệm điện tủ lạnh")
            nextSuggestions.add("Bình nóng lạnh ngốn điện không?")
            nextSuggestions.add("Kiểm tra rò điện thế nào?")
            return ChatMessage(
                id = generateId(),
                text = "❄️ **Bí quyết giảm 30% – 40% tiền điện Máy Lạnh:**\n\n" +
                        "1. **Cài đặt 26°C – 28°C**: Cứ tăng 1°C sẽ tiết kiệm 7% – 10% điện năng.\n" +
                        "2. **Bật thêm quạt gió thoang thoảng**: Giúp khí mát lưu thông đều khắp phòng, cơ thể mát mẻ mà không cần hạ nhiệt độ máy lạnh xuống 20-22°C.\n" +
                        "3. **Hẹn giờ tắt máy lúc 5h sáng**: Phòng vẫn giữ được độ mát cho đến khi bạn thức dậy, tiết kiệm 1-2 tiếng chạy máy mỗi ngày.\n" +
                        "4. **Vệ sinh lưới lọc bụi 2-4 tuần/lần**: Bụi bẩn làm giảm 15% hiệu suất làm lạnh, máy nén phải chạy liên tục ngốn điện.\n" +
                        "5. **Đóng kín khe cửa & che rèm cửa sổ** để tránh thất thoát nhiệt.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 11. Mẹo Tủ Lạnh
        if (normalized.contains("tu lanh") || normalized.contains("ngan da") || normalized.contains("gioang")) {
            nextSuggestions.add("Mẹo tiết kiệm điện máy lạnh")
            nextSuggestions.add("Bình nóng lạnh bật thế nào?")
            return ChatMessage(
                id = generateId(),
                text = "🧊 **Mẹo sử dụng Tủ Lạnh không tốn điện:**\n\n" +
                        "• **Đặt cách tường ít nhất 10cm** để dàn tản nhiệt thoát nhiệt tốt.\n" +
                        "• **Cài đặt nhiệt độ chuẩn**: Ngăn mát 3°C – 5°C, ngăn đông -18°C là chuẩn nhất.\n" +
                        "• **Kiểm tra gioăng cửa tủ bằng tờ giấy A4**: Kẹp tờ giấy vào mép cửa tủ rồi đóng lại. Nếu rút tờ giấy ra quá nhẹ nhàng, gioăng đã hở khiến hơi lạnh bay ra ngoài gây tốn điện!\n" +
                        "• **Không cho thức ăn nóng vào tủ**: Để nguội hẳn trước khi cất.\n" +
                        "• **Chứa đồ vừa phải**: Để khoảng trống cho luồng khí lạnh đối lưu.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 12. Mẹo Bình Nước Nóng
        if (normalized.contains("binh nong lanh") || normalized.contains("nuoc nong") || normalized.contains("tam")) {
            nextSuggestions.add("Mẹo tiết kiệm máy lạnh")
            nextSuggestions.add("Cách kiểm tra rò điện")
            return ChatMessage(
                id = generateId(),
                text = "🚿 **Mẹo dùng Bình Nước Nóng an toàn & tiết kiệm:**\n\n" +
                        "1. **Chỉ bật 15 – 20 phút trước khi tắm**: Sau đó **TẮT HẲN CẦU DAO (APTOMAT)** rồi mới tắm. Vừa triệt tiêu 100% nguy cơ rò điện giật, vừa không bị đun lại nước thừa liên tục.\n" +
                        "2. **Tuyệt đối không bật ngâm 24/24**: Bật cả ngày làm hao thêm 1.5 – 2 kWh/ngày (~ 100.000đ – 150.000đ/tháng tiền điện vô ích).\n" +
                        "3. **Súc rửa thanh magie định kỳ 1 năm/lần** để chống bám cặn vôi, giúp truyền nhiệt nhanh hơn.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 13. Kiểm tra rò điện / Công tơ chạy nhanh
        if (normalized.contains("ro dien") || normalized.contains("chay nhanh") || normalized.contains("cong to") || normalized.contains("dong ho")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "🔍 **Cách kiểm tra công tơ có bị rò điện hay chạy nhanh:**\n\n" +
                        "1. **Rút toàn bộ phích cắm & tắt hết thiết bị trong nhà**:\n" +
                        "   • Quan sát công tơ ngoài cột: Nếu là công tơ cơ, đĩa nhôm phải đứng im hoàn toàn. Nếu là công tơ điện tử, đèn nháy (imp/kWh) phải ngừng chớp.\n" +
                        "   • *Nếu đã tắt hết mà công tơ vẫn quay/nháy*: Hệ thống dây điện âm tường đang bị rò rỉ điện hoặc bị câu trộm điện!\n\n" +
                        "2. **Kiểm tra độ chính xác của công tơ**:\n" +
                        "   • Cắm 1 thiết bị biết rõ công suất (ví dụ ấm đun 1000W) chạy đúng 1 giờ.\n" +
                        "   • Chỉ số trên công tơ phải tăng đúng 1 số điện (1 kWh). Nếu tăng hơn nhiều thì công tơ có sai số lớn, cần báo Điện lực kiểm định lại.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 14. Điện năng tiêu thụ chờ (Standby Power)
        if (normalized.contains("cho") || normalized.contains("standby") || normalized.contains("phantom") || normalized.contains("sac")) {
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            nextSuggestions.add("Bậc thang tính thế nào?")
            return ChatMessage(
                id = generateId(),
                text = "🔌 **Điện Năng Tiêu Thụ Chờ (Ngốn 5% – 10% hóa đơn ngầm):**\n\n" +
                        "• **Củ sạc điện thoại cắm sẵn**: Dù không cắm điện thoại vẫn tiêu hao 0.2 – 0.5W.\n" +
                        "• **Tivi, Android Box, Dàn âm thanh để chế độ Standby**: Vẫn tiêu thụ 3 – 10W để nuôi đèn tín hiệu và bộ nhận remote.\n" +
                        "• **Bộ phát Wifi**: Chạy 24/24 tiêu thụ khoảng 7 – 12W (~ 5 – 8 số điện mỗi tháng).\n\n" +
                        "👉 **Giải pháp**: Dùng ổ cắm có công tắc riêng cho cụm TV/loa, tắt công tắc khi ngủ hoặc ra khỏi nhà!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 15. Hướng dẫn tính năng So Sánh Loại Khách Hàng
        if (normalized.contains("so sanh khach hang") || normalized.contains("so sanh loai") || normalized.contains("shbt vs")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Quy định điện nhà trọ")
            nextSuggestions.add("Điện kinh doanh 3 giá")
            return ChatMessage(
                id = generateId(),
                text = "📊 **Tính năng So Sánh Loại Khách Hàng trong App:**\n\n" +
                        "Tính năng này cho phép bạn nhập vào cùng một sản lượng tiêu thụ (ví dụ 300 kWh) để so sánh song song:\n" +
                        "1. **Hộ Sinh Hoạt (SHBT)**: Tính theo lũy tiến bậc thang 5 bậc hoặc 6 bậc.\n" +
                        "2. **Khách Nhà Trọ**: So sánh giữa định mức hộ vs áp bậc 3.\n" +
                        "3. **Khách Kinh Doanh**: Tính theo khung 3 giá.\n\n" +
                        "💡 Bạn sẽ thấy rõ loại hình nào phải trả nhiều tiền hơn và tại sao việc đăng ký định mức lại quan trọng đến vậy!",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 16. Hướng dẫn tính theo chỉ số cũ/mới vs nhập trực tiếp kWh
        if (normalized.contains("chi so") || normalized.contains("cu moi") || normalized.contains("he so nhan")) {
            nextSuggestions.add("Cách tính theo số ngày")
            nextSuggestions.add("Bảng giá 5 bậc mới")
            return ChatMessage(
                id = generateId(),
                text = "🔢 **Hai cách nhập dữ liệu trong màn hình Tính Tiền Điện:**\n\n" +
                        "1. **Nhập chỉ số cũ & mới**:\n" +
                        "   • Công thức: $$\\text{Sản lượng} = (\\text{Chỉ số mới} - \\text{Chỉ số cũ}) \\times \\text{Hệ số nhân}$$\n" +
                        "   • Phù hợp khi bạn nhìn trực tiếp vào mặt đồng hồ công tơ ngoài cột.\n\n" +
                        "2. **Nhập thẳng số kWh**:\n" +
                        "   • Nhập trực tiếp tổng sản lượng (ví dụ 250 kWh).\n" +
                        "   • Phù hợp khi bạn đã có tin nhắn báo số điện từ Điện lực hoặc muốn ước tính thử chi phí.",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // 17. Giới thiệu ứng dụng & Tuyên bố miễn trừ
        if (normalized.contains("ve app") || normalized.contains("thong tin app") || normalized.contains("about") || normalized.contains("tac gia") || normalized.contains("vf5dev")) {
            nextSuggestions.add("Bảng giá 5 bậc mới")
            nextSuggestions.add("Mẹo giảm tiền máy lạnh")
            return ChatMessage(
                id = generateId(),
                text = "ℹ️ **Về Ứng Dụng 'Thu Tính Tiền Điện EVN':**\n\n" +
                        "• **Nhà phát triển**: VF5Dev\n" +
                        "• **Nền tảng**: Kotlin Compose Multiplatform (Desktop, Android, iOS, Web)\n" +
                        "• **Mục tiêu**: Giúp mọi người dân chủ động tính toán, kiểm tra hóa đơn tiền điện và quản lý tiêu thụ năng lượng thông minh.\n\n" +
                        "⚠️ **Tuyên bố miễn trừ**: Ứng dụng hoạt động độc lập nhằm mục đích tham khảo và lập kế hoạch chi tiêu, không thay thế hóa đơn chính thức của Tập đoàn Điện lực Việt Nam (EVN).",
                isFromBot = true,
                suggestions = nextSuggestions
            )
        }

        // Mặc định: Trả lời chung và đưa ra các câu hỏi gợi ý thông minh
        return ChatMessage(
            id = generateId(),
            text = "Cảm ơn bạn đã hỏi! Tôi có thể tư vấn chi tiết về biểu giá 5 bậc mới, cách tính tiền điện theo chỉ số hoặc các mẹo tiết kiệm điện. Bạn hãy bấm chọn chủ đề nhanh bên dưới nhé:",
            isFromBot = true,
            suggestions = getInitialSuggestions()
        )
    }

    fun getInitialSuggestions(): List<String> {
        return listOf(
            "Bảng giá 5 bậc mới",
            "So sánh 5 bậc và 6 bậc",
            "Mẹo giảm tiền máy lạnh",
            "Quy định điện nhà trọ",
            "Cách tính định mức số hộ",
            "Giờ cao điểm là mấy giờ?",
            "Làm sao biết có bị rò điện?"
        )
    }

    private var idCounter = 0
    private fun generateId(): String {
        return "msg_${++idCounter}"
    }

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
