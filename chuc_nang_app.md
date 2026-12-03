# Tài Liệu Mô Tả Chức Năng Ứng Dụng — App Tính Thu Tiền Điện EVN

## 1. Tổng Quan Dự Án

- **Tên ứng dụng**: App Tính Thu Tiền Điện EVN (`AppTinhThuTienDien`)
- **Package ID**: `com.vf5dev.apptinhoadondien`
- **Đơn vị phát triển**: VF5Dev
- **Mục tiêu**: Hỗ trợ hộ gia đình, người thuê trọ, chủ nhà trọ và hộ kinh doanh chủ động tính toán, đối chiếu hóa đơn tiền điện chuẩn quy định EVN, nhận tư vấn tiết kiệm điện từ trợ lý AI cục bộ và quản lý ghi chỉ số — thu tiền phòng trọ.

---

## 2. Công Nghệ & Kiến Trúc Hệ Thống

### 2.1. Nền tảng công nghệ (Tech Stack)
- **Ngôn ngữ & Framework**: Kotlin Multiplatform (`2.1.0`) & Compose Multiplatform (`1.7.3`) với Material Design 3.
- **Đa nền tảng (Targets)**:
  - **Android** (`minSdk 24`, `targetSdk 35`)
  - **Desktop JVM** (Windows `.msi`, macOS `.dmg`, Linux `.deb` — cửa sổ mặc định `460x820 dp`)
  - **iOS** (`iosX64`, `iosArm64`, `iosSimulatorArm64`)
- **Thư viện chính**:
  - `kotlinx-serialization-json`: Tuần tự hóa dữ liệu mô hình sang JSON.
  - `multiplatform-settings`: Lưu trữ dữ liệu cục bộ bền vững đa nền tảng (Key-Value).
  - `kotlinx-datetime`: Xử lý ngày tháng và nội suy chu kỳ đổi giá.
  - `koin-core` & `koin-compose`: Khai báo sẵn cho Dependency Injection.

### 2.2. Cấu trúc phân tầng (`composeApp/src/commonMain`)
Dự án được tổ chức theo mô hình phân lớp rõ ràng:
- **`data/repository/`**: Quản lý đọc/ghi dữ liệu cục bộ (`MeterTrackingRepository.kt`).
- **`domain/model/`**: Định nghĩa các thực thể nghiệp vụ (`BacThang`, `ChiSo`, `KetQuaTinh`, `KhachHang`, `MeterGroup`, `Room`, `MonthlyReading`, `ChatMessage`, `AiAnalysisResult`).
- **`domain/calculation/`**: Bộ máy tính tiền điện EVN (`ElectricityCalculator`, `TariffManager`, `SplitPeriodCalculator`).
- **`domain/ai/`**: Bộ máy phân tích hóa đơn và Chatbot hỏi đáp cục bộ (`EnergyAiAdvisor`, `ElectricityChatEngine`).
- **`presentation/`**: Quản lý điều hướng (`App.kt`), hệ thống giao diện Sáng/Tối (`theme/`), các thành phần dùng chung (`components/`), màn hình chức năng (`screens/`) và giao diện mẫu (`dashboard/`).

---

## 3. Chi Tiết Các Chức Năng Hiện Có

### 3.1. Màn Hình Trang Chủ & Điều Hướng Chung (`HomeScreen`, `AppTopBar`)
- **Banner thông báo biểu giá mới**: Giới thiệu nhanh Biểu giá bán lẻ điện sinh hoạt 5 bậc mới (QĐ 2892/QĐ-BCT), chạm để mở Trợ lý AI giải thích chi tiết.
- **Menu lưới 2 cột chia theo 3 nhóm nghiệp vụ**:
  1. *Tính tiền điện*: Điện sinh hoạt, Điện nhà trọ, Điện kinh doanh.
  2. *Tiện ích & Trợ lý AI*: Ghi chỉ số & Quản lý điện, Trợ lý AI & Tiết kiệm điện, So sánh loại khách hàng, Lịch sử tính toán, Giao diện mẫu Data Territory.
  3. *Thông tin & Biểu giá*: Bảng giá bán lẻ điện EVN, Về chúng tôi / Thông tin ứng dụng.
- **Chuyển đổi chế độ giao diện (Theme Toggle)**: Hỗ trợ 3 chế độ **Sáng (Light)**, **Tối (Dark)** và **Tự động theo hệ thống (System)** ngay trên thanh tiêu đề.
- **Nút hành động nổi (FAB)**: Truy cập nhanh màn hình Trợ lý AI từ bất kỳ vị trí nào trên Trang chủ.
- **Hộp thoại tra cứu nhanh**: Xem trực tiếp bảng giá 5 bậc mới và 6 bậc cũ hoặc thông tin phiên bản, tuyên bố miễn trừ trách nhiệm.

---

### 3.2. Tính Tiền Điện Đa Đối Tượng (`CalculateScreen` & `ElectricityCalculator`)
Hỗ trợ tính toán chính xác theo quy định của Bộ Công Thương và Tập đoàn Điện lực Việt Nam (EVN):

#### a) Đối tượng khách hàng hỗ trợ
1. **Điện sinh hoạt bậc thang (`SHBT`)**:
   - Chuyển đổi linh hoạt giữa **Biểu giá 5 bậc mới (QĐ 2892/QĐ-BCT)**:
     - Bậc 1 (0 – 100 kWh): `1.901 đ/kWh`
     - Bậc 2 (101 – 200 kWh): `2.289 đ/kWh`
     - Bậc 3 (201 – 400 kWh): `2.894 đ/kWh`
     - Bậc 4 (401 – 700 kWh): `3.456 đ/kWh`
     - Bậc 5 (Từ 701 kWh trở lên): `3.844 đ/kWh`
   - Và **Biểu giá 6 bậc cũ (QĐ 2699/QĐ-BCT)**: `1.984` / `2.050` / `2.380` / `2.998` / `3.350` / `3.460 đ/kWh`.
   - Tự động **nhân định mức theo số hộ dùng chung công tơ** và **co giãn định mức theo số ngày sử dụng thực tế** (chuẩn công thức EVN khi kỳ ghi điện không tròn 30 ngày).
2. **Điện nhà trọ (`NHATRO`)**:
   - Khi số hộ `= 1`: Áp dụng đơn giá cố định bậc 3 EVN (`2.894 đ/kWh` với biểu giá 5 bậc hoặc `2.380 đ/kWh` với biểu giá 6 bậc).
   - Khi đăng ký nhiều hộ định mức (`soHo > 1`): Tự động chuyển sang chia định mức lũy tiến bậc thang theo số hộ để tối ưu chi phí cho người thuê.
3. **Điện kinh doanh dịch vụ (`KINHDOANH`)**:
   - Tính theo đơn giá kinh doanh mặc định (`3.152 đ/kWh`, kèm dữ liệu tham chiếu khung giờ cao điểm `4.937 đ/kWh` và thấp điểm `1.822 đ/kWh`).

#### b) Phương thức nhập liệu & Tham số tính
- **Hai chế độ nhập**:
  - *Nhập chỉ số cũ / chỉ số mới*: Tự động tính sản lượng, hỗ trợ **hệ số nhân công tơ** và tự động xử lý trường hợp **công tơ quay vòng** (`Chỉ số cũ > Chỉ số mới`).
  - *Nhập thẳng sản lượng (kWh)*: Ước tính nhanh từ tổng số điện tiêu thụ.
- **Thuế GTGT (VAT)**: Chọn nhanh mức thuế **8%** hoặc **10%**.
- **Bảng kê chi tiết bậc thang (`TierBreakdownCard`)**: Hiển thị trực quan màu sắc theo từng bậc (từ Xanh lá bậc 1 đến Đỏ bậc 5), sản lượng từng bậc, đơn giá, thành tiền từng bậc, tiền trước thuế, thuế VAT và tổng thanh toán cuối cùng.

#### c) Các thuật toán chuyên sâu trong tầng Domain
- **Tính theo chuỗi giá hỗn hợp EVN (`tinhTheoChuoiGia`)**: Hỗ trợ bóc tách chuỗi tỷ lệ nhiều mục đích sử dụng trên cùng một công tơ (ví dụ: `KT: 70%*SHBT-A + 30%*3152-KDDV-A`).
- **Tính đổi giá trong kỳ (`SplitPeriodCalculator` & `tinhDoiGiaTrongKy`)**: Nội suy phân tách số ngày và sản lượng trước/sau mốc ngày điều chỉnh giá điện để áp đúng biểu giá cho từng giai đoạn.

---

### 3.3. Phân Tích Chỉ Số & Khuyến Nghị AI (`AnalysisScreen` & `EnergyAiAdvisor`)
Từ kết quả tính tiền điện, hệ thống phân tích chuyên sâu hành vi tiêu thụ:
- **Chỉ số bình quân**: Điện tiêu thụ trung bình/ngày (`kWh/ngày`), chi phí trung bình/ngày (`đ/ngày`) và đơn giá bình quân thực tế trên mỗi kWh (`đ/kWh`).
- **Dự báo chuẩn hóa 30 ngày**: Quy đổi sản lượng và thành tiền dự kiến cho chu kỳ tròn 30 ngày.
- **Nhận diện bậc thang cao nhất & Tiềm năng tiết kiệm**:
  - Chỉ rõ bậc thang cao nhất đang chạm tới, lượng kWh và số tiền phát sinh riêng ở bậc cao nhất.
  - Ước tính số tiền tiết kiệm được mỗi tháng nếu cắt giảm 20% sản lượng ở bậc giá cao.
  - Đưa ra danh sách khuyến nghị sử dụng thiết bị điện tương ứng với mức tiêu thụ và kết nối sang Chatbot AI để hỏi chi tiết cách giảm điện ở bậc đó.

---

### 3.4. Trợ Lý AI Tiết Kiệm Điện Cục Bộ (`ChatbotScreen` & `ElectricityChatEngine`)
- Hoạt động **100% offline** trên thiết bị thông qua bộ xử lý ngôn ngữ tự nhiên tiếng Việt dựa trên tập luật (có chuẩn hóa chữ thường và khử dấu tiếng Việt).
- Giải đáp tức thì **17 nhóm chủ đề**:
  - Chi tiết bảng giá 5 bậc mới (QĐ 2892) và 6 bậc cũ, so sánh lợi ích giữa 2 biểu giá.
  - Quy định pháp luật về giá điện nhà trọ (cách tính 4 người = 1 hộ, mức phạt thu quá giá theo Nghị định 17/2022/NĐ-CP).
  - Thủ tục ghép định mức nhiều hộ dùng chung công tơ, công thức tính định mức co giãn theo số ngày, thuế VAT 8% vs 10%, khung giờ cao điểm/thấp điểm kinh doanh.
  - Mẹo tiết kiệm điện thực tế cho máy lạnh, tủ lạnh, bình nước nóng, giảm điện năng chờ (standby) và cách tự kiểm tra rò rỉ điện / công tơ chạy nhanh.
- Hỗ trợ thanh **gợi ý câu hỏi thông minh (Quick Suggestions)** ngữ cảnh hóa sau mỗi câu trả lời.

---

### 3.5. So Sánh Loại Khách Hàng (`ComparisonScreen`)
- Cho phép nhập một mức sản lượng tiêu thụ bất kỳ (ví dụ `350 kWh`) để đặt cạnh nhau chi phí của 3 nhóm:
  1. **Sinh hoạt bậc thang (5 bậc mới)** — mốc chuẩn đối chiếu (100%).
  2. **Khách thuê phòng trọ (áp bậc 3)**.
  3. **Kinh doanh dịch vụ (< 6kV)**.
- Biểu diễn bằng thanh tiến trình tỷ lệ (`LinearProgressIndicator`), tính toán số tiền và phần trăm chênh lệch tuyệt đối so với điện sinh hoạt, kèm thẻ lưu ý pháp lý bảo vệ quyền lợi người thuê trọ.

---

### 3.6. Quản Lý Phòng Trọ, Ghi Chỉ Số Điện Nước, Thu Tiền & Gửi Bill (`MeterTrackerScreen`, `UtilityBillingCalculator`, `MeterTrackingRepository`)
Đây là phân hệ quản lý thu tiền nhà trọ chuyên nghiệp lưu trữ dữ liệu bền vững trên thiết bị (`multiplatform-settings`):
- **Thiết lập giá cố định & Thông tin nhà trọ (`FixedPriceSettingsDialog`)**:
  - Nút **Thiết lập giá** ngay trên thanh công cụ cho phép cài đặt **Đơn giá điện cố định** (`đ/kWh`) và **Đơn giá nước cố định** (`đ/m³`), áp dụng chuẩn công thức `Thành tiền = Đơn giá × (Chỉ số mới - Chỉ số cũ)`.
  - Thiết lập mức mặc định tùy chọn cho **Tiền phòng**, **Phí Wifi**, **Phí rác/vệ sinh** và thông tin **Ngân hàng / Số tài khoản / Chủ tài khoản** để in tự động lên phiếu thu.
- **Quản lý danh sách phòng & người ở (`Room` & `RoomFormDialog`)**:
  - Thêm mới, chỉnh sửa và xóa phòng theo: **Số phòng**, **Họ tên người ở**, **Số lượng người ở**, **Số điện thoại**, chỉ số đồng hồ điện/nước ban đầu, tiền phòng & phí dịch vụ cố định hoặc đơn giá điện/nước riêng từng phòng.
- **Ghi chỉ số Điện & Nước + Gộp Tiền phòng/Dịch vụ (`RecordUtilityDialog`)**:
  - Chuyển đổi kỳ hóa đơn **Tháng / Năm** linh hoạt (`◀ Tháng MM/YYYY ▶`).
  - Tự động điền **chỉ số điện cũ** và **chỉ số nước cũ** từ chỉ số mới của kỳ liền trước, kiểm tra lỗi tức thời nếu `Chỉ số mới < Chỉ số cũ`.
  - Hỗ trợ bật/tắt gộp chung **Tiền phòng, Phí Wifi, Phí rác, Phí khác** vào một lần thu tiền duy nhất kèm xem trước tổng tiền trực tiếp (`Live Preview`).
- **Check thu tiền & Quản lý người chưa thu tiền**:
  - Checkbox trạng thái **`☑ ĐÃ THU` / `☐ CHƯA THU`** trực quan trên từng thẻ phòng (lưu mốc thời gian thanh toán `paidAt`).
  - Thẻ tổng kết thu tiền đầu trang tách rõ tổng tiền **Đã thu** và số tiền **Chưa thu**, kèm cảnh báo nhắc nợ nếu còn hóa đơn chưa thu từ các tháng trước.
  - Bộ lọc nhanh (`Tất cả`, `Chưa thu`, `Đã thu`, `Chưa ghi số`) kết hợp ô tìm kiếm không dấu theo số phòng, họ tên người ở hoặc SĐT.
- **Lưu lịch sử vào máy & So sánh nhiều tháng (`MonthlyComparisonBarChart`)**:
  - Lưu trữ toàn bộ lịch sử hóa đơn nhiều tháng trên máy, hỗ trợ lọc xem **Toàn khu trọ** hoặc **Từng phòng riêng lẻ** trong `6 tháng` / `12 tháng` theo 5 tiêu chí (*Tổng tiền*, *Tiền điện*, *Tiền nước*, *Sản lượng điện kWh*, *Sản lượng nước m³*).
- **Thiết kế Bill điện tử & Chia sẻ qua Zalo / Ứng dụng khác (`BillReceiptDialog` & `PlatformShareManager`)**:
  - Xuất giao diện **Phiếu Báo Tiền Phòng** đẹp mắt thành ảnh PNG sắc nét ngay trong ứng dụng (`GraphicsLayer`).
  - Hỗ trợ gửi ảnh & tin nhắn Bill trực tiếp qua **Zalo, Messenger, SMS...** (Share Sheet `FileProvider` trên Android; Copy ảnh dán `Ctrl+V` thẳng vào Zalo PC, lưu file `.png` và copy văn bản trên Desktop).

---

### 3.7. Lịch Sử Tính Toán & Giao Diện Mẫu Tài Chính
- **Lịch sử tính toán (`HistoryScreen`)**: Hiển thị danh sách các kỳ hóa đơn mẫu đã lưu, bấm vào để mở lại màn hình Phân tích AI hoặc xóa bản ghi.
- **Giao diện mẫu Data Territory (`DashboardMasterScreen`)**: Bộ 3 màn hình trình diễn UI tài chính hiện đại (*Overview*, *Merchant & Smart Device*, *Active Business & Leaderboard*) với các thành phần đồ họa tự vẽ bằng Compose (`DonutChart`, `BarChart`, `SemiCircleGauge`, `DateStrip`).

