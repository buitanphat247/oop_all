# THIẾT KẾ HỆ THỐNG THÔNG TIN QUẢN LÝ (MIS)
# Đề tài: Quản lý Hệ thống Nhà trọ & Dịch vụ Cư dân

| Thông tin chung | Chi tiết |
|---|---|
| Tên đề tài | Hệ thống Thông tin Quản lý Nhà trọ & Dịch vụ Cư dân (Rental & Resident Service MIS) |
| Quy mô nhóm | 3 thành viên |
| Thành viên 1 | `25110371` – Huỳnh Thị Thùy Trang |
| Thành viên 2 | `25110283` – Lê Thị Tuyết Nhi |
| Thành viên 3 | `25110289` – Bùi Tấn Phát |
| Công nghệ Backend | Java – Spring Boot (RESTful API, Spring Security, JPA/JDBC) |
| Công nghệ Client | C# – WinForms (Desktop Application tiêu thụ REST API) |
| Hệ quản trị CSDL | Microsoft SQL Server |
| Ngày báo cáo | Thứ Ba, 29/12/2026 |
| Phạm vi buổi báo cáo | Báo cáo bản thiết kế MIS và 30 câu truy vấn; **không trình bày mã nguồn** |
| Quy mô thiết kế | 14 thực thể chuẩn hóa, 12 phân hệ nghiệp vụ, 20 đặc tả chức năng (`F01–F20`), 30 truy vấn SQL (`Q01–Q30`) |

---

## 📋 PHẦN 1. TỔNG QUAN ĐỀ TÀI & PHÂN TÍCH NGHIỆP VỤ

### 1.1. Bối cảnh và bài toán thực tế

Tại các khu nhà trọ quy mô vừa và nhỏ (từ một đến nhiều khu trọ, mỗi khu từ vài chục đến hàng trăm phòng), công tác quản lý truyền thống thường dựa trên bảng tính Excel rời rạc, sổ ghi tay và trao đổi qua tin nhắn cá nhân (Zalo, Messenger). Mô hình thủ công này phát sinh nhiều rủi ro nghiêm trọng trong vận hành và ra quyết định quản trị:

1. **Dữ liệu phân tán, thiếu tính nhất quán:** Thông tin phòng, hồ sơ cư dân, hợp đồng và chỉ số điện/nước nằm ở nhiều file hoặc sổ khác nhau. Khi cư dân chuyển phòng, gia hạn hợp đồng hoặc thay đổi đơn giá dịch vụ, việc cập nhật thủ công dễ bỏ sót hoặc ghi đè lịch sử giá cũ.
2. **Sai sót trong tính toán hóa đơn hàng tháng:** Việc nhập chỉ số điện/nước và nhân đơn giá bằng công thức bảng tính dễ gặp lỗi nhầm dòng, âm chỉ số, quên cộng dịch vụ phát sinh (internet, gửi xe, vệ sinh) hoặc áp dụng nhầm đơn giá mới cho kỳ chưa đến hạn.
3. **Khó kiểm soát công nợ và dòng tiền:** Khi cư dân thanh toán nhiều lần (đặt cọc, trả một phần, trả bù), chủ trọ khó đối chiếu ngay số tiền thực thu trong kỳ, số dư nợ còn lại theo từng hóa đơn và danh sách hóa đơn quá hạn.
4. **Chậm phát hiện rủi ro hợp đồng và sự cố:** Hợp đồng sắp hết hạn không có cơ chế cảnh báo sớm (trước 30 ngày), dẫn đến bị động trong tái ký hoặc tìm khách mới. Các phản ánh sự cố (rò rỉ nước, hỏng điện, khóa cửa) dễ bị trôi tin nhắn, không theo dõi được tiến độ và chi phí bảo trì thực tế theo tháng.
5. **Thiếu số liệu tổng hợp phục vụ quản trị (MIS):** Chủ nhà trọ mất nhiều thời gian tổng hợp tỷ lệ lấp đầy theo từng khu, doanh thu thực thu theo tháng/năm, hiệu quả chi phí bảo trì và phân bổ cư dân để đưa ra quyết định điều chỉnh giá thuê hoặc đầu tư sửa chữa.

Hệ thống **MIS Quản lý Nhà trọ & Dịch vụ Cư dân** được thiết kế nhằm tập trung hóa toàn bộ dữ liệu trên **SQL Server**, chuẩn hóa logic nghiệp vụ và kiểm soát truy cập tại tầng **Java Spring Boot REST API**, đồng thời cung cấp ứng dụng **C# WinForms** phục vụ khai thác vận hành, tra cứu và báo cáo quản trị.

### 1.2. Mục tiêu hệ thống

- **Số hóa trọn vẹn vòng đời cho thuê:** Quản lý liên thông từ trạng thái phòng trống, tiếp nhận hồ sơ cư dân, ký hợp đồng thuê, đăng ký dịch vụ, ghi chỉ số định kỳ, lập và phát hành hóa đơn, thu tiền nhiều đợt cho đến thanh lý hợp đồng.
- **Chuẩn hóa cơ chế tính phí và lưu vết lịch sử (Snapshot):** Đảm bảo mọi hóa đơn đã phát hành giữ nguyên đơn giá, sản lượng và tên khoản thu tại thời điểm tính phí, không bị biến dạng khi danh mục dịch vụ hoặc giá phòng thay đổi về sau.
- **Quản trị công nợ và dòng tiền minh bạch:** Phân biệt rõ *doanh thu thực thu* (từ `ThanhToan`), *giá trị phát hành* (từ `HoaDon`) và *tiền cọc* (trên `HopDongThue`); hỗ trợ thanh toán từng phần và xuất biên lai có mã duy nhất.
- **Cảnh báo vận hành kịp thời:** Cung cấp số liệu trực quan về phòng trống, hợp đồng sắp hết hạn (< 30 ngày), hóa đơn quá hạn, sự cố chưa xử lý theo mức độ ưu tiên và thông báo còn hiệu lực.
- **Đảm bảo bảo mật và phân quyền đa lớp (RBAC + Data Scope):** Tách biệt quyền hạn giữa `Admin`, `QuanLy` và `CuDan`; ràng buộc phạm vi dữ liệu theo khu trọ phụ trách (`MaQuanLy`) và hồ sơ cá nhân (`MaNguoiDung`) ngay tại tầng API.

### 1.3. Đối tượng sử dụng và ma trận phân quyền

Hệ thống phục vụ **3 nhóm vai trò** chuẩn hóa trong bảng `VaiTro`:

| Vai trò (`TenVaiTro`) | Mô tả đối tượng | Phạm vi dữ liệu được phép | Quyền hạn nghiệp vụ chính |
|---|---|---|---|
| **Admin** (Chủ hệ thống / Quản trị viên) | Chủ sở hữu chuỗi nhà trọ hoặc quản trị hệ thống | Toàn bộ các khu trọ, phòng, cư dân, tài khoản và báo cáo tổng hợp toàn hệ thống | Quản trị tài khoản và vai trò; CRUD toàn bộ danh mục (Khu trọ, Dịch vụ); phân công `MaQuanLy` cho từng khu; xem/can thiệp mọi nghiệp vụ và xuất báo cáo tổng hợp toàn hệ thống. |
| **QuanLy** (Quản lý khu trọ) | Nhân viên hoặc người được giao vận hành một/nhiều khu trọ | Chỉ các phòng, hợp đồng, chỉ số, hóa đơn, thanh toán, sự cố và thông báo thuộc khu có `KhuTro.MaQuanLy = currentUserId` | Quản lý phòng và cư dân thuê thuộc khu phụ trách; lập/gia hạn/thanh lý hợp đồng; đăng ký dịch vụ; ghi chỉ số điện/nước; lập và phát hành hóa đơn; thu tiền và cấp biên lai; xử lý sự cố; đăng thông báo phạm vi khu/phòng mình quản lý; xem báo cáo khu phụ trách. |
| **CuDan** (Người thuê trọ) | Cư dân đại diện hợp đồng có tài khoản liên kết (`CuDan.MaNguoiDung`) | Chỉ dữ liệu gắn với `MaCuDan` và các `HopDongThue` của chính cư dân đó; thông báo `TatCa` hoặc đúng khu/phòng đang thuê | Tra cứu thông tin cá nhân, hợp đồng thuê, dịch vụ đang đăng ký, chỉ số điện/nước và hóa đơn/lịch sử thanh toán của phòng mình; gửi phiếu phản ánh sự cố cho phòng đang thuê hiệu lực; xem thông báo nội bộ còn hiệu lực. |

> **Nguyên tắc phân quyền bắt buộc:** Mọi kiểm tra vai trò và phạm vi sở hữu dữ liệu phải được thực thi ở tầng **Java Spring Boot API** thông qua JWT và Service Guard trước khi truy xuất SQL Server; ứng dụng C# WinForms chỉ ẩn/khóa thao tác theo quyền để hỗ trợ trải nghiệm, không thay thế kiểm soát bảo mật phía máy chủ.

### 1.4. Phạm vi chức năng – 12 phân hệ chính

| STT | Phân hệ | Thực thể liên quan | Mô tả chi tiết phạm vi nghiệp vụ |
|---:|---|---|---|
| 01 | **Đăng nhập & Phân quyền** | `VaiTro`, `NguoiDung` | Xác thực tên đăng nhập/mật khẩu qua BCrypt, cấp phát JWT token có thời hạn, kiểm tra trạng thái hoạt động tài khoản/vai trò, cấp/thu hồi tài khoản cho quản lý và cư dân. |
| 02 | **Quản lý Khu trọ** | `KhuTro`, `NguoiDung` | Khai báo danh mục khu trọ, địa chỉ, số điện thoại liên hệ, gán người phụ trách (`MaQuanLy` có vai trò hợp lệ) và bật/tắt trạng thái khai thác. |
| 03 | **Quản lý Phòng** | `Phong`, `KhuTro`, `HopDongThue` | Quản lý mã số phòng duy nhất trong từng khu, diện tích ($m^2$), giá niêm yết, sức chứa tối đa và trạng thái vận hành (`SanSang`, `BaoTri`, `Ngung`); tự động suy diễn trạng thái *Đã thuê / Trống* từ hợp đồng hiệu lực. |
| 04 | **Quản lý Cư dân** | `CuDan`, `NguoiDung` | Lưu trữ hồ sơ người thuê (họ tên, CCCD 12 số duy nhất, ngày sinh, giới tính, SĐT, địa chỉ thường trú), che bớt thông tin nhạy cảm theo quyền và liên kết 1:1 tùy chọn với tài khoản `NguoiDung`. |
| 05 | **Quản lý Hợp đồng thuê** | `HopDongThue`, `Phong`, `CuDan` | Lập hợp đồng mới (kiểm tra không chồng thời gian thuê trên cùng phòng), chốt `GiaThue` và `TienCoc` tại thời điểm ký, cảnh báo sắp hết hạn (< 30 ngày), gia hạn ngày kết thúc và thanh lý hợp đồng sau khi đối soát nghĩa vụ. |
| 06 | **Quản lý Dịch vụ** | `DichVu` | Duy trì danh mục dịch vụ chuẩn (`Dien`, `Nuoc`, `CoDinh` như Internet, Vệ sinh, Gửi xe) với đơn vị tính (`kWh`, `m³`, `tháng`, `xe`) và đơn giá mặc định. |
| 07 | **Đăng ký Dịch vụ** | `DangKyDichVu`, `HopDongThue`, `DichVu` | Gắn dịch vụ sử dụng cho từng hợp đồng với khoảng thời gian hiệu lực (`NgayBatDau`, `NgayKetThuc`), số lượng (`SoLuong`) và giá thỏa thuận (`DonGiaApDung`); ngăn chặn đăng ký chồng lặp cùng loại điện/nước. |
| 08 | **Ghi chỉ số Điện/Nước** | `ChiSoDienNuoc`, `Phong`, `NguoiDung` | Ghi nhận chỉ số điện cũ/mới và nước cũ/mới theo từng phòng và kỳ (`Thang`, `Nam`), tự động gợi ý chỉ số mới của kỳ trước làm chỉ số cũ kỳ này, ràng buộc chỉ số mới $\ge$ chỉ số cũ và lưu vết người ghi. |
| 09 | **Lập & Quản lý Hóa đơn** | `HoaDon`, `ChiTietHoaDon`, `HopDongThue`, `DangKyDichVu`, `ChiSoDienNuoc` | Tự động sinh hóa đơn hàng loạt theo kỳ tháng từ giá thuê hợp đồng + sản lượng điện/nước + dịch vụ cố định; kiểm tra đủ điều kiện đầu vào trước khi chuyển trạng thái từ `Nhap` sang `DaPhatHanh` và khóa chỉnh sửa nội dung tính phí. |
| 10 | **Thanh toán & Công nợ** | `ThanhToan`, `HoaDon`, `NguoiDung` | Ghi nhận một hoặc nhiều lần thanh toán (`TienMat` / `ChuyenKhoan`) cho hóa đơn đã phát hành, sinh mã biên lai duy nhất (`MaBienLai`), chặn thu vượt dư nợ và tự động tính công nợ còn lại / trạng thái quá hạn. |
| 11 | **Sự cố & Bảo trì** | `SuCoBaoTri`, `Phong`, `CuDan`, `NguoiDung` | Tiếp nhận phiếu sự cố từ cư dân hoặc quản lý, phân loại mức ưu tiên (`1-Thấp`, `2-Vừa`, `3-Cao`), phân công nhân sự xử lý (`MaNguoiXuLy`), cập nhật vòng đời `Moi → DangXuLy → HoanTat / Huy` và ghi nhận chi phí bảo trì thực tế. |
| 12 | **Thông báo & Báo cáo thống kê** | `ThongBao`, `KhuTro`, `Phong`, và các bảng nghiệp vụ | Phát hành thông báo nội bộ theo 3 phạm vi (`TatCa`, `KhuTro`, `Phong`) trong khoảng hiệu lực xác định; tổng hợp các báo cáo MIS về tỷ lệ lấp đầy, doanh thu thực thu 12 tháng, công nợ cuối kỳ và chi phí bảo trì. |

### 1.5. Quy ước và luật nghiệp vụ cốt lõi

Để hệ thống vận hành nhất quán và không mâu thuẫn dữ liệu giữa các bảng, các luật nghiệp vụ sau được áp dụng xuyên suốt:

1. **Quan hệ phòng – hợp đồng – cư dân:**
   - Mỗi hợp đồng gắn với đúng 1 `Phong` và 1 `CuDan` đại diện ký kết. Một cư dân có thể đứng tên nhiều hợp đồng ở nhiều phòng hoặc nhiều kỳ khác nhau. Hệ thống không tách thực thể *Người ở ghép* để giữ phạm vi đúng 14 thực thể.
   - Tại bất kỳ thời điểm nào, một phòng chỉ được phép có tối đa 1 hợp đồng ở trạng thái `HieuLuc` (không chồng lấn khoảng `[NgayBatDau, NgayKetThuc]`) và trong cùng một kỳ (`Thang/Nam`) chỉ tính phí tối đa 1 hợp đồng.
   - Gia hạn hợp đồng cập nhật `NgayKetThuc` trên hợp đồng hiện tại (nếu chưa chồng hợp đồng kế tiếp); khách thuê lại sau khi đã thanh lý ở kỳ khác sẽ lập hợp đồng mới.
2. **Kỳ tính phí và quy tắc dịch vụ:**
   - Chu kỳ tính tiền thuê theo tháng tròn (`Thang`, `Nam`), chưa chia tỷ lệ theo ngày lẻ. Thời gian nghiệp vụ thống nhất theo múi giờ Việt Nam (`UTC+7`).
   - Nếu hợp đồng áp dụng tính điện/nước theo đồng hồ phòng, hợp đồng phải có đúng 1 đăng ký `Dien` và 1 đăng ký `Nuoc` đang hoạt động tại kỳ lập hóa đơn (với `SoLuong = 1`), đồng thời phòng phải có bản ghi `ChiSoDienNuoc` cho kỳ `Thang/Nam` tương ứng.
   - Mọi thay đổi đơn giá danh mục `DichVu` hoặc điều chỉnh đăng ký dịch vụ áp dụng hiệu lực từ kỳ tháng kế tiếp để tránh sai lệch hóa đơn đã khóa.
3. **Đơn vị tiền tệ, làm tròn và công thức tính tiền:**
   - Toàn bộ giá trị tiền tệ dùng đơn vị VND, kiểu `DECIMAL(18,0)`, làm tròn đến hàng đồng (`ROUND(..., 0)`), tuyệt đối không dùng kiểu số thực dấu phẩy động (`FLOAT`/`REAL`).
   - Công thức từng dòng chi tiết:
     - Tiền phòng: $\text{ThanhTien} = 1 \times \text{HopDongThue.GiaThue}$
     - Tiền điện: $\text{ThanhTien} = (\text{DienMoi} - \text{DienCu}) \times \text{DangKyDichVu.DonGiaApDung}$
     - Tiền nước: $\text{ThanhTien} = (\text{NuocMoi} - \text{NuocCu}) \times \text{DangKyDichVu.DonGiaApDung}$
     - Dịch vụ cố định: $\text{ThanhTien} = \text{DangKyDichVu.SoLuong} \times \text{DangKyDichVu.DonGiaApDung}$
4. **Phân biệt Tiền cọc – Doanh thu – Công nợ:**
   - `TienCoc` được lưu và theo dõi trên `HopDongThue`, **không** hạch toán vào doanh thu thuê phòng (`HoaDon`/`ThanhToan`). Việc hoàn cọc khi thanh lý được đối soát ở quy trình thanh lý, ngoài sổ thu hóa đơn hàng tháng.
   - **Doanh thu trong báo cáo MIS** được ghi nhận theo **thực thu** (`SUM(ThanhToan.SoTien)` thuộc các hóa đơn `DaPhatHanh` trong khoảng thời gian báo cáo), không ghi nhận doanh thu dồn tích từ hóa đơn chưa thu tiền.
   - **Công nợ cuối kỳ** tại mốc thời điểm `DenNgay` được tính bằng tổng `TongTien` của các hóa đơn `DaPhatHanh` lập trước `DenNgay` trừ đi tổng `SoTien` đã thanh toán trước `DenNgay`.
5. **Trạng thái suy diễn vs Trạng thái lưu trữ:**
   - Nhằm tránh dữ liệu dư thừa hoặc mất đồng bộ theo thời gian thực, các trạng thái phụ thuộc ngày hệ thống như *Phòng Trống / Đã thuê*, *Hợp đồng Sắp hết hạn / Hết hạn*, *Hóa đơn Chưa trả / Trả một phần / Đã thanh toán / Quá hạn* được **suy diễn động** bằng truy vấn tại thời điểm xét (`@Ngay`), không lưu cứng vào cột trạng thái.

---

## 🗃️ PHẦN 2. THIẾT KẾ CƠ SỞ DỮ LIỆU – ĐẶC TẢ 14 THỰC THỂ

### 2.1. Quy ước thiết kế lược đồ SQL Server

- **Số lượng thực thể:** Cố định **đúng 14 thực thể**, không tạo thêm bảng phụ cho báo cáo hay log trung gian.
- **Định danh & đặt tên:** Tên bảng và tên cột viết tiếng Việt không dấu theo quy ước `PascalCase`. Mọi bảng đều dùng khóa chính tự tăng `INT IDENTITY(1,1)`.
- **Kiểu dữ liệu chuẩn hóa:**
  - Chuỗi hiển thị tiếng Việt có dấu dùng `NVARCHAR(...)`.
  - Mã định danh nghiệp vụ, tên đăng nhập, số CCCD, số điện thoại, mã trạng thái dùng `VARCHAR(...)` để tối ưu lưu trữ và chỉ mục.
  - Tiền tệ dùng `DECIMAL(18,0)`; diện tích và sản lượng dùng `DECIMAL(6,2)` / `DECIMAL(12,2)`.
  - Dấu thời gian dùng `DATETIME2(0)` theo giờ Việt Nam (`UTC+7`); ngày nghiệp vụ dùng `DATE`.
- **Chiến lược xóa và toàn vẹn:** Toàn bộ khóa ngoại (`FK`) mặc định dùng `ON DELETE NO ACTION`. Hệ thống ưu tiên **ngừng hoạt động / thanh lý / hủy** (`TrangThai = 0` hoặc `'Huy'`) thay cho xóa vật lý nếu bản ghi đã phát sinh giao dịch liên kết.

### 2.2. Thực thể 1: `VaiTro` – Vai trò người dùng

Lưu danh mục các nhóm quyền trong hệ thống (`Admin`, `QuanLy`, `CuDan`).

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaVaiTro` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất của vai trò |
| `TenVaiTro` | `VARCHAR(20)` | `NOT NULL, UNIQUE, CHECK (TenVaiTro IN ('Admin','QuanLy','CuDan'))` | Mã vai trò chuẩn hóa cho phân quyền RBAC |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Diễn giải phạm vi quyền hạn của vai trò |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang kích hoạt; `0`: Tạm khóa vai trò |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm khởi tạo bản ghi |
| `NgayCapNhat` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm cập nhật gần nhất |

### 2.3. Thực thể 2: `NguoiDung` – Tài khoản hệ thống

Lưu thông tin xác thực và danh tính tài khoản đăng nhập cho cả quản trị, quản lý khu trọ và cư dân.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaNguoiDung` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất tài khoản |
| `MaVaiTro` | `INT` | `FK → VaiTro(MaVaiTro), NOT NULL` | Vai trò được gán cho tài khoản |
| `TenDangNhap` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | Tên đăng nhập duy nhất toàn hệ thống |
| `MatKhauHash` | `VARCHAR(100)` | `NOT NULL` | Chuỗi băm BCrypt có salt; không lưu mật khẩu thô |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên hiển thị trên giao diện và biên lai |
| `Email` | `VARCHAR(254)` | `NULL` | Địa chỉ email liên hệ/nhận thông báo |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Số điện thoại liên hệ của tài khoản |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Hoạt động; `0`: Bị khóa đăng nhập |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm tạo tài khoản |

### 2.4. Thực thể 3: `KhuTro` – Khu nhà trọ

Quản lý thông tin các cơ sở/khu nhà trọ và nhân sự chịu trách nhiệm vận hành.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaKhu` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất khu trọ |
| `TenKhu` | `NVARCHAR(100)` | `NOT NULL, UNIQUE` | Tên gọi phân biệt của khu nhà trọ |
| `DiaChi` | `NVARCHAR(250)` | `NOT NULL` | Địa chỉ vật lý của khu trọ |
| `MaQuanLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người phụ trách quản lý khu (kiểm tra vai trò `QuanLy`/`Admin` ở API) |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Số hotline liên hệ của khu trọ |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang khai thác; `0`: Ngừng khai thác |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Ngày đưa khu trọ vào quản lý |

### 2.5. Thực thể 4: `Phong` – Phòng trong khu trọ

Lưu thông số kỹ thuật, giá niêm yết và trạng thái vận hành của từng phòng thuộc một khu trọ.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaPhong` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất của phòng |
| `MaKhu` | `INT` | `FK → KhuTro(MaKhu), NOT NULL` | Khu trọ chứa phòng |
| `SoPhong` | `VARCHAR(20)` | `NOT NULL, UNIQUE (MaKhu, SoPhong)` | Số hiệu phòng (duy nhất trong phạm vi một khu) |
| `DienTich` | `DECIMAL(6,2)` | `NOT NULL, CHECK (DienTich > 0)` | Diện tích phòng tính theo $m^2$ |
| `GiaPhong` | `DECIMAL(18,0)` | `NOT NULL, CHECK (GiaPhong >= 0)` | Giá thuê niêm yết theo tháng (VND) |
| `SucChua` | `SMALLINT` | `NOT NULL, CHECK (SucChua > 0)` | Số người ở tối đa khuyến nghị |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'SanSang', CHECK (TrangThai IN ('SanSang','BaoTri','Ngung'))` | Trạng thái vận hành vật lý của phòng |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Ghi chú tiện nghi (máy lạnh, gác lửng, ban công...) |

> **Ghi chú nghiệp vụ:** Trạng thái *Đã thuê / Trống* không lưu trong `Phong.TrangThai` mà được suy diễn từ sự tồn tại của bản ghi `HopDongThue` đang `HieuLuc`. Một phòng đang `BaoTri` nhưng vẫn còn hợp đồng hiệu lực vẫn được nhận diện rõ trên báo cáo.

### 2.6. Thực thể 5: `CuDan` – Cư dân / Người thuê

Lưu hồ sơ định danh cá nhân của người thuê phòng; có thể gắn với một tài khoản đăng nhập hệ thống.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaCuDan` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất hồ sơ cư dân |
| `MaNguoiDung` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL, UNIQUE WHERE MaNguoiDung IS NOT NULL` | Tài khoản đăng nhập của cư dân (filtered unique index cho phép nhiều giá trị `NULL`) |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên đầy đủ trên giấy tờ tùy thân |
| `CCCD` | `VARCHAR(12)` | `NOT NULL, UNIQUE` | Số Căn cước công dân (12 chữ số, duy nhất) |
| `NgaySinh` | `DATE` | `NOT NULL` | Ngày tháng năm sinh |
| `GioiTinh` | `NVARCHAR(10)` | `NOT NULL, CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác'))` | Giới tính phục vụ thống kê nhân khẩu |
| `SoDienThoai` | `VARCHAR(15)` | `NOT NULL` | Số điện thoại liên hệ chính |
| `DiaChiThuongTru` | `NVARCHAR(250)` | `NULL` | Địa chỉ thường trú phục vụ đăng ký tạm trú |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Hồ sơ đang theo dõi; `0`: Ngừng theo dõi |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Ngày lập hồ sơ cư dân |

### 2.7. Thực thể 6: `HopDongThue` – Hợp đồng thuê phòng

Ghi nhận thỏa thuận thuê phòng giữa chủ trọ và cư dân đại diện, bao gồm thời hạn, đơn giá chốt và tiền đặt cọc.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaHopDong` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất hợp đồng |
| `MaPhong` | `INT` | `FK → Phong(MaPhong), NOT NULL` | Phòng được thuê |
| `MaCuDan` | `INT` | `FK → CuDan(MaCuDan), NOT NULL` | Cư dân đứng tên đại diện hợp đồng |
| `SoHopDong` | `VARCHAR(30)` | `NOT NULL, UNIQUE` | Mã số hợp đồng hiển thị trên chứng từ |
| `NgayLap` | `DATE` | `NOT NULL, DEFAULT CAST(GETDATE() AS DATE)` | Ngày ký kết/lập hợp đồng |
| `NgayBatDau` | `DATE` | `NOT NULL` | Ngày bắt đầu hiệu lực thuê |
| `NgayKetThuc` | `DATE` | `NOT NULL, CHECK (NgayKetThuc >= NgayBatDau)` | Ngày kết thúc dự kiến (tính gồm cả ngày này) |
| `GiaThue` | `DECIMAL(18,0)` | `NOT NULL, CHECK (GiaThue >= 0)` | Đơn giá phòng thỏa thuận tại lúc ký (VND/tháng) |
| `TienCoc` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TienCoc >= 0)` | Số tiền đặt cọc ghi nhận theo hợp đồng (VND) |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'HieuLuc', CHECK (TrangThai IN ('HieuLuc','ThanhLy','Huy'))` | Trạng thái vòng đời hợp đồng |
| `NgayThanhLy` | `DATE` | `NULL` | Ngày kết thúc thực tế khi chuyển sang `ThanhLy` |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Điều khoản bổ sung hoặc lý do thanh lý/hủy |

> **Vòng đời hợp đồng:** `HieuLuc` → `ThanhLy` (khi chấm dứt hợp đồng có đối soát ngày thanh lý và công nợ) hoặc `HieuLuc` → `Huy` (khi hủy hợp đồng sai sót trước khi phát sinh kỳ thu). Nhãn *Sắp hết hạn* (< 30 ngày) và *Hết hạn* được tính động theo ngày hiện tại.

### 2.8. Thực thể 7: `DichVu` – Danh mục dịch vụ

Lưu danh mục các dịch vụ cung cấp cho cư dân cùng đơn giá chuẩn và phương thức tính.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDichVu` | `INT` | `PK, IDENTITY(1,1)` | Định danh dịch vụ |
| `TenDichVu` | `NVARCHAR(100)` | `NOT NULL, UNIQUE` | Tên dịch vụ (Điện sinh hoạt, Nước máy, Internet, Gửi xe, Vệ sinh...) |
| `LoaiDichVu` | `VARCHAR(15)` | `NOT NULL, CHECK (LoaiDichVu IN ('Dien','Nuoc','CoDinh'))` | Nhóm tính phí: theo công tơ điện, theo đồng hồ nước, hoặc cố định theo tháng |
| `DonViTinh` | `NVARCHAR(20)` | `NOT NULL` | Đơn vị tính (`kWh`, `m³`, `Tháng`, `Xe`...) |
| `DonGia` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGia >= 0)` | Đơn giá mặc định hiện hành (VND) |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Cho phép đăng ký mới; `0`: Ngừng cung cấp mới |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Chi tiết quy cách dịch vụ |

### 2.9. Thực thể 8: `DangKyDichVu` – Đăng ký dịch vụ theo hợp đồng

Bảng liên kết giải quyết quan hệ N:N giữa `HopDongThue` và `DichVu`, lưu đơn giá áp dụng thực tế và thời hạn sử dụng.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDangKy` | `INT` | `PK, IDENTITY(1,1)` | Định danh lượt đăng ký dịch vụ |
| `MaHopDong` | `INT` | `FK → HopDongThue(MaHopDong), NOT NULL` | Hợp đồng đăng ký sử dụng |
| `MaDichVu` | `INT` | `FK → DichVu(MaDichVu), NOT NULL` | Dịch vụ được đăng ký |
| `NgayBatDau` | `DATE` | `NOT NULL` | Ngày bắt đầu áp dụng dịch vụ |
| `NgayKetThuc` | `DATE` | `NULL, CHECK (NgayKetThuc IS NULL OR NgayKetThuc >= NgayBatDau)` | Ngày ngừng áp dụng (`NULL` nếu dùng xuyên suốt hợp đồng) |
| `DonGiaApDung` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaApDung >= 0)` | Đơn giá chốt cho hợp đồng tại thời điểm đăng ký |
| `SoLuong` | `INT` | `NOT NULL, DEFAULT 1, CHECK (SoLuong > 0)` | Số lượng sử dụng (ví dụ: 2 xe máy; với Điện/Nước luôn = 1) |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'HoatDong', CHECK (TrangThai IN ('HoatDong','Huy'))` | `HoatDong`: Có hiệu lực theo khoảng ngày; `Huy`: Bị hủy bỏ |

> **Ràng buộc nghiệp vụ:** `UNIQUE(MaHopDong, MaDichVu, NgayBatDau)`. Tầng Service đảm bảo trên cùng một hợp đồng không có hai khoảng hiệu lực chồng nhau cho cùng một dịch vụ hoặc cùng loại `Dien`/`Nuoc`.

### 2.10. Thực thể 9: `ChiSoDienNuoc` – Chỉ số điện nước theo tháng

Lưu chỉ số công tơ điện và đồng hồ nước của từng phòng theo kỳ tháng/năm.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaChiSo` | `INT` | `PK, IDENTITY(1,1)` | Định danh bản ghi chỉ số |
| `MaPhong` | `INT` | `FK → Phong(MaPhong), NOT NULL` | Phòng được ghi chỉ số |
| `Thang` | `TINYINT` | `NOT NULL, CHECK (Thang BETWEEN 1 AND 12)` | Kỳ tháng ghi chỉ số |
| `Nam` | `SMALLINT` | `NOT NULL, CHECK (Nam BETWEEN 2000 AND 2099)` | Năm kỳ ghi chỉ số |
| `DienCu` | `INT` | `NOT NULL, CHECK (DienCu >= 0)` | Chỉ số điện đầu kỳ (kWh) |
| `DienMoi` | `INT` | `NOT NULL, CHECK (DienMoi >= DienCu)` | Chỉ số điện cuối kỳ (kWh) |
| `NuocCu` | `INT` | `NOT NULL, CHECK (NuocCu >= 0)` | Chỉ số nước đầu kỳ ($m^3$) |
| `NuocMoi` | `INT` | `NOT NULL, CHECK (NuocMoi >= NuocCu)` | Chỉ số nước cuối kỳ ($m^3$) |
| `NgayGhi` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm ghi nhận chỉ số |
| `MaNguoiGhi` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Quản lý/Admin thực hiện ghi chỉ số |

> **Ràng buộc duy nhất:** `UNIQUE(MaPhong, Thang, Nam)`. Hệ thống không cho phép sửa chỉ số nếu kỳ đó của phòng đã có `HoaDon` chuyển sang trạng thái `DaPhatHanh`.

### 2.11. Thực thể 10: `HoaDon` – Hóa đơn hàng tháng

Lưu thông tin tổng hợp chứng từ phải thu hàng tháng cho một hợp đồng thuê.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaHoaDon` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất hóa đơn |
| `MaHopDong` | `INT` | `FK → HopDongThue(MaHopDong), NOT NULL` | Hợp đồng phát sinh hóa đơn |
| `Thang` | `TINYINT` | `NOT NULL, CHECK (Thang BETWEEN 1 AND 12)` | Tháng tính phí |
| `Nam` | `SMALLINT` | `NOT NULL, CHECK (Nam BETWEEN 2000 AND 2099)` | Năm tính phí |
| `NgayLap` | `DATE` | `NOT NULL, DEFAULT CAST(GETDATE() AS DATE)` | Ngày lập nháp; khi phát hành cập nhật ngày phát hành chính thức |
| `HanThanhToan` | `DATE` | `NOT NULL, CHECK (HanThanhToan >= NgayLap)` | Ngày đến hạn phải thanh toán |
| `TongTien` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TongTien >= 0)` | Tổng tiền phải thu bằng tổng `ThanhTien` các dòng chi tiết |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaPhatHanh'))` | `Nhap`: Đang kiểm tra; `DaPhatHanh`: Đã khóa nội dung và cho phép thu tiền |
| `MaNguoiLap` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân sự lập hóa đơn |

> **Ràng buộc duy nhất:** `UNIQUE(MaHopDong, Thang, Nam)` đảm bảo mỗi hợp đồng không bị lập trùng hai hóa đơn trong cùng một tháng.

### 2.12. Thực thể 11: `ChiTietHoaDon` – Dòng chi tiết hóa đơn

Phân rã chi tiết từng khoản thu trong một hóa đơn, lưu snapshot tên khoản và đơn giá tại thời điểm tính phí.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaChiTiet` | `INT` | `PK, IDENTITY(1,1)` | Định danh dòng chi tiết |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn cha |
| `MaDangKy` | `INT` | `FK → DangKyDichVu(MaDangKy), NULL` | Tham chiếu đăng ký dịch vụ (bắt buộc với `Dien`, `Nuoc`, `DichVu`; `NULL` với `TienPhong`) |
| `MaChiSo` | `INT` | `FK → ChiSoDienNuoc(MaChiSo), NULL` | Tham chiếu bản ghi chỉ số nguồn (bắt buộc với `Dien`, `Nuoc`) |
| `LoaiKhoan` | `VARCHAR(15)` | `NOT NULL, CHECK (LoaiKhoan IN ('TienPhong','Dien','Nuoc','DichVu'))` | Phân loại khoản thu |
| `TenKhoan` | `NVARCHAR(100)` | `NOT NULL` | Tên khoản thu lưu snapshot (ví dụ: *Tiền phòng P102*, *Điện sinh hoạt*) |
| `SoLuong` | `DECIMAL(12,2)` | `NOT NULL, CHECK (SoLuong >= 0)` | Sản lượng tiêu thụ (`kWh`/`m³`) hoặc số đơn vị (`1` phòng, `2` xe) |
| `DonGia` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGia >= 0)` | Đơn giá áp dụng tại kỳ tính phí (VND) |
| `ThanhTien` | `DECIMAL(18,0)` | `COMPUTED PERSISTED: CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0))` | Cột tính toán tự động và lưu trữ vật lý trên SQL Server |

### 2.13. Thực thể 12: `ThanhToan` – Ghi nhận thanh toán

Lưu lịch sử các giao dịch thực thu cho từng hóa đơn đã phát hành, hỗ trợ thanh toán một phần hoặc toàn phần.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThanhToan` | `INT` | `PK, IDENTITY(1,1)` | Định danh giao dịch thanh toán |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn được thanh toán (phải ở trạng thái `DaPhatHanh`) |
| `MaNguoiThu` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Quản lý/Admin xác nhận thu tiền |
| `MaBienLai` | `VARCHAR(40)` | `NOT NULL, UNIQUE` | Số biên lai duy nhất chống ghi nhận trùng |
| `SoTien` | `DECIMAL(18,0)` | `NOT NULL, CHECK (SoTien > 0)` | Số tiền thực thu trong giao dịch (VND) |
| `PhuongThuc` | `VARCHAR(20)` | `NOT NULL, CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan'))` | Hình thức thanh toán |
| `NgayThanhToan` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm ghi nhận giao dịch thu |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Mã giao dịch ngân hàng hoặc ghi chú đối soát |

> **Tính bất biến giao dịch:** Giao dịch đã ghi vào `ThanhToan` không được sửa/xóa trực tiếp; API khóa bản ghi `HoaDon` trong transaction khi kiểm tra `SoTien <= TongTien - SUM(DaThu)` để ngăn thu vượt dư nợ khi có thao tác đồng thời.

### 2.14. Thực thể 13: `SuCoBaoTri` – Sự cố & Bảo trì

Quản lý quy trình tiếp nhận phản ánh, phân công sửa chữa và thống kê chi phí bảo trì theo phòng.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaSuCo` | `INT` | `PK, IDENTITY(1,1)` | Định danh phiếu sự cố |
| `MaPhong` | `INT` | `FK → Phong(MaPhong), NOT NULL` | Phòng xảy ra sự cố |
| `MaCuDan` | `INT` | `FK → CuDan(MaCuDan), NULL` | Cư dân gửi phản ánh (`NULL` nếu quản lý chủ động lập phiếu bảo trì) |
| `MaNguoiXuLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL` | Nhân viên được phân công xử lý (`NULL` khi mới tiếp nhận) |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tóm tắt ngắn gọn sự cố |
| `MoTa` | `NVARCHAR(1000)` | `NOT NULL` | Mô tả chi tiết hiện trạng, vị trí hư hỏng |
| `MucUuTien` | `TINYINT` | `NOT NULL, DEFAULT 2, CHECK (MucUuTien BETWEEN 1 AND 3)` | `1`: Thấp; `2`: Vừa; `3`: Cao |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Moi', CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy'))` | Trạng thái xử lý phiếu |
| `NgayBao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm tiếp nhận phiếu |
| `NgayHoanTat` | `DATETIME2(0)` | `NULL` | Thời điểm nghiệm thu hoàn tất (bắt buộc có khi `TrangThai = 'HoanTat'`) |
| `ChiPhi` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (ChiPhi >= 0)` | Chi phí sửa chữa thực tế (VND) |

### 2.15. Thực thể 14: `ThongBao` – Thông báo nội bộ

Quản lý thông báo vận hành gửi tới toàn hệ thống, một khu trọ hoặc một phòng cụ thể.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThongBao` | `INT` | `PK, IDENTITY(1,1)` | Định danh thông báo |
| `MaNguoiDang` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người soạn và phát hành thông báo |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tiêu đề thông báo |
| `NoiDung` | `NVARCHAR(2000)` | `NOT NULL` | Nội dung chi tiết thông báo |
| `DoiTuong` | `VARCHAR(15)` | `NOT NULL, CHECK (DoiTuong IN ('TatCa','KhuTro','Phong'))` | Phạm vi đối tượng nhận thông báo |
| `MaKhu` | `INT` | `FK → KhuTro(MaKhu), NULL` | Khu trọ nhận (chỉ có giá trị khi `DoiTuong = 'KhuTro'`) |
| `MaPhong` | `INT` | `FK → Phong(MaPhong), NULL` | Phòng nhận (chỉ có giá trị khi `DoiTuong = 'Phong'`) |
| `NgayBatDau` | `DATE` | `NOT NULL` | Ngày bắt đầu hiển thị |
| `NgayKetThuc` | `DATE` | `NOT NULL, CHECK (NgayKetThuc >= NgayBatDau)` | Ngày cuối hiệu lực hiển thị (tính cả ngày này) |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaDang','Huy'))` | Trạng thái phát hành thông báo |

> **Ràng buộc phạm vi (`CHECK` mức bảng):**
> `(DoiTuong = 'TatCa' AND MaKhu IS NULL AND MaPhong IS NULL) OR (DoiTuong = 'KhuTro' AND MaKhu IS NOT NULL AND MaPhong IS NULL) OR (DoiTuong = 'Phong' AND MaKhu IS NULL AND MaPhong IS NOT NULL)`

### 2.16. Chiến lược chỉ mục (Indexing) và toàn vẹn đồng thời

| Nhóm bảng / Nghiệp vụ | Chỉ mục đề xuất (ngoài PK & UNIQUE) | Mục tiêu hiệu năng & toàn vẹn |
|---|---|---|
| `HopDongThue` | `IX_HopDongThue_Phong_ThoiHan (MaPhong, NgayBatDau, NgayKetThuc) INCLUDE (TrangThai)` | Tăng tốc kiểm tra phòng trống, kiểm tra chồng thời gian ký hợp đồng và lọc hợp đồng sắp hết hạn (Q03, Q06, Q11, Q12). |
| `DangKyDichVu` | `IX_DangKyDichVu_HopDong_HieuLuc (MaHopDong, NgayBatDau, NgayKetThuc) INCLUDE (TrangThai, MaDichVu)` | Tăng tốc truy xuất danh sách dịch vụ hiệu lực khi lập hóa đơn hàng loạt và thống kê dịch vụ theo phòng (Q17, Q20). |
| `HoaDon` | `IX_HoaDon_TrangThai_Han (TrangThai, HanThanhToan) INCLUDE (MaHopDong, TongTien, NgayLap)` | Tối ưu truy vấn hóa đơn chưa thanh toán, hóa đơn quá hạn và tổng hợp công nợ cuối kỳ (Q22, Q23, Q30). |
| `ThanhToan` | `IX_ThanhToan_Ngay_HoaDon (NgayThanhToan, MaHoaDon) INCLUDE (SoTien, PhuongThuc)` | Tối ưu báo cáo doanh thu thực thu theo tháng/năm và theo phương thức thanh toán (Q21, Q25, Q30). |
| `SuCoBaoTri` | `IX_SuCoBaoTri_TrangThai_UuTien (TrangThai, MucUuTien DESC, NgayBao ASC)` | Tối ưu hàng đợi xử lý sự cố ưu tiên cao và thống kê chi phí bảo trì theo tháng hoàn tất (Q27, Q28). |
| `ThongBao` | `IX_ThongBao_TrangThai_HieuLuc (TrangThai, NgayBatDau, NgayKetThuc)` | Tăng tốc lọc thông báo đang còn hiệu lực trong cửa sổ 7 ngày (Q29). |

---

## 🔗 PHẦN 3. LƯỢC ĐỒ THỰC THỂ LIÊN KẾT (ERD) & PHÂN TÍCH QUAN HỆ

### 3.1. Lược đồ Quan hệ (Relational Schema – RR) & Phân loại Thuộc tính

Theo chuẩn thiết kế CSDL quan hệ, mỗi thực thể được chuyển thành một quan hệ (bảng) với **thuộc tính khóa** (`<u>PK</u>`, `FK`, `UK`) và **thuộc tính mô tả** rõ ràng:

1. **VaiTro** (<u>MaVaiTro</u> [PK], TenVaiTro [UK], MoTa, TrangThai, NgayTao, NgayCapNhat)
2. **NguoiDung** (<u>MaNguoiDung</u> [PK], *MaVaiTro* [FK → VaiTro], TenDangNhap [UK], MatKhauHash, HoTen, Email, SoDienThoai, TrangThai, NgayTao)
3. **KhuTro** (<u>MaKhu</u> [PK], *MaQuanLy* [FK → NguoiDung], TenKhu [UK], DiaChi, SoDienThoai, TrangThai, NgayTao)
4. **Phong** (<u>MaPhong</u> [PK], *MaKhu* [FK → KhuTro], SoPhong [UK theo MaKhu], DienTich, GiaPhong, SucChua, TrangThai, MoTa)
5. **CuDan** (<u>MaCuDan</u> [PK], *MaNguoiDung* [FK → NguoiDung, UK có lọc], HoTen, CCCD [UK], NgaySinh, GioiTinh, SoDienThoai, DiaChiThuongTru, TrangThai, NgayTao)
6. **HopDongThue** (<u>MaHopDong</u> [PK], *MaPhong* [FK → Phong], *MaCuDan* [FK → CuDan], SoHopDong [UK], NgayLap, NgayBatDau, NgayKetThuc, GiaThue, TienCoc, TrangThai, NgayThanhLy, GhiChu)
7. **DichVu** (<u>MaDichVu</u> [PK], TenDichVu [UK], LoaiDichVu, DonViTinh, DonGia, TrangThai, MoTa)
8. **DangKyDichVu** (<u>MaDangKy</u> [PK], *MaHopDong* [FK → HopDongThue], *MaDichVu* [FK → DichVu], NgayBatDau, NgayKetThuc, DonGiaApDung, SoLuong, TrangThai)
9. **ChiSoDienNuoc** (<u>MaChiSo</u> [PK], *MaPhong* [FK → Phong], *MaNguoiGhi* [FK → NguoiDung], Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, NgayGhi) — *UK(MaPhong, Thang, Nam)*
10. **HoaDon** (<u>MaHoaDon</u> [PK], *MaHopDong* [FK → HopDongThue], *MaNguoiLap* [FK → NguoiDung], Thang, Nam, NgayLap, HanThanhToan, TongTien, TrangThai) — *UK(MaHopDong, Thang, Nam)*
11. **ChiTietHoaDon** (<u>MaChiTiet</u> [PK], *MaHoaDon* [FK → HoaDon], *MaDangKy* [FK → DangKyDichVu], *MaChiSo* [FK → ChiSoDienNuoc], LoaiKhoan, TenKhoan, SoLuong, DonGia, ThanhTien)
12. **ThanhToan** (<u>MaThanhToan</u> [PK], *MaHoaDon* [FK → HoaDon], *MaNguoiThu* [FK → NguoiDung], MaBienLai [UK], SoTien, PhuongThuc, NgayThanhToan, GhiChu)
13. **SuCoBaoTri** (<u>MaSuCo</u> [PK], *MaPhong* [FK → Phong], *MaCuDan* [FK → CuDan], *MaNguoiXuLy* [FK → NguoiDung], TieuDe, MoTa, MucUuTien, TrangThai, NgayBao, NgayHoanTat, ChiPhi)
14. **ThongBao** (<u>MaThongBao</u> [PK], *MaNguoiDang* [FK → NguoiDung], *MaKhu* [FK → KhuTro], *MaPhong* [FK → Phong], TieuDe, NoiDung, DoiTuong, NgayBatDau, NgayKetThuc, TrangThai)

> **Quy ước ký hiệu:** `<u>Thuộc tính</u> [PK]` = Khóa chính; `*Thuộc tính* [FK]` = Khóa ngoại; `[UK]` = Khóa duy nhất; các thuộc tính còn lại là **thuộc tính mô tả** nghiệp vụ.

### 3.2. Sơ đồ ERD (Mermaid `erDiagram`)

```mermaid
erDiagram
    VaiTro ||--o{ NguoiDung : "phan quyen"
    NguoiDung ||--o| CuDan : "lien ket ho so"
    NguoiDung ||--o{ KhuTro : "quan ly"
    KhuTro ||--o{ Phong : "chua"
    Phong ||--o{ HopDongThue : "duoc thue"
    CuDan ||--o{ HopDongThue : "ky ket"
    HopDongThue ||--o{ DangKyDichVu : "dang ky"
    DichVu ||--o{ DangKyDichVu : "duoc chon"
    Phong ||--o{ ChiSoDienNuoc : "ghi chi so"
    NguoiDung ||--o{ ChiSoDienNuoc : "nhap chi so"
    HopDongThue ||--o{ HoaDon : "phat sinh"
    NguoiDung ||--o{ HoaDon : "lap"
    HoaDon ||--|{ ChiTietHoaDon : "gom"
    DangKyDichVu ||--o{ ChiTietHoaDon : "nguon dich vu"
    ChiSoDienNuoc ||--o{ ChiTietHoaDon : "nguon chi so"
    HoaDon ||--o{ ThanhToan : "thanh toan"
    NguoiDung ||--o{ ThanhToan : "xac nhan thu"
    Phong ||--o{ SuCoBaoTri : "phat sinh"
    CuDan ||--o{ SuCoBaoTri : "phan anh"
    NguoiDung ||--o{ SuCoBaoTri : "xu ly"
    NguoiDung ||--o{ ThongBao : "dang"
    KhuTro ||--o{ ThongBao : "nhan theo khu"
    Phong ||--o{ ThongBao : "nhan theo phong"

    VaiTro {
        int MaVaiTro PK
        varchar TenVaiTro UK
        nvarchar MoTa
        bit TrangThai
    }
    NguoiDung {
        int MaNguoiDung PK
        int MaVaiTro FK
        varchar TenDangNhap UK
        nvarchar HoTen
        bit TrangThai
    }
    KhuTro {
        int MaKhu PK
        int MaQuanLy FK
        nvarchar TenKhu UK
        nvarchar DiaChi
        bit TrangThai
    }
    Phong {
        int MaPhong PK
        int MaKhu FK
        varchar SoPhong
        decimal GiaPhong
        smallint SucChua
        varchar TrangThai
    }
    CuDan {
        int MaCuDan PK
        int MaNguoiDung FK
        nvarchar HoTen
        varchar CCCD UK
        nvarchar GioiTinh
        varchar SoDienThoai
    }
    HopDongThue {
        int MaHopDong PK
        int MaPhong FK
        int MaCuDan FK
        varchar SoHopDong UK
        date NgayBatDau
        date NgayKetThuc
        decimal GiaThue
        decimal TienCoc
        varchar TrangThai
    }
    DichVu {
        int MaDichVu PK
        nvarchar TenDichVu UK
        varchar LoaiDichVu
        decimal DonGia
        bit TrangThai
    }
    DangKyDichVu {
        int MaDangKy PK
        int MaHopDong FK
        int MaDichVu FK
        date NgayBatDau
        date NgayKetThuc
        decimal DonGiaApDung
        int SoLuong
        varchar TrangThai
    }
    ChiSoDienNuoc {
        int MaChiSo PK
        int MaPhong FK
        int MaNguoiGhi FK
        tinyint Thang
        smallint Nam
        int DienMoi
        int NuocMoi
    }
    HoaDon {
        int MaHoaDon PK
        int MaHopDong FK
        int MaNguoiLap FK
        tinyint Thang
        smallint Nam
        decimal TongTien
        date HanThanhToan
        varchar TrangThai
    }
    ChiTietHoaDon {
        int MaChiTiet PK
        int MaHoaDon FK
        int MaDangKy FK
        int MaChiSo FK
        varchar LoaiKhoan
        decimal SoLuong
        decimal DonGia
        decimal ThanhTien
    }
    ThanhToan {
        int MaThanhToan PK
        int MaHoaDon FK
        int MaNguoiThu FK
        varchar MaBienLai UK
        decimal SoTien
        varchar PhuongThuc
    }
    SuCoBaoTri {
        int MaSuCo PK
        int MaPhong FK
        int MaCuDan FK
        int MaNguoiXuLy FK
        nvarchar TieuDe
        tinyint MucUuTien
        varchar TrangThai
        decimal ChiPhi
    }
    ThongBao {
        int MaThongBao PK
        int MaNguoiDang FK
        int MaKhu FK
        int MaPhong FK
        varchar DoiTuong
        nvarchar TieuDe
        varchar TrangThai
    }
```

### 3.3. Giải thích nguồn gốc nghiệp vụ của các mối quan hệ

| Cặp thực thể | Bội số | Nguồn gốc nghiệp vụ và ý nghĩa thiết kế |
|---|---|---|
| `VaiTro` – `NguoiDung` | `1:N` | Chuẩn hóa mô hình phân quyền RBAC; một vai trò áp dụng cho nhiều tài khoản, dễ dàng kiểm soát trạng thái kích hoạt theo vai trò. |
| `NguoiDung` – `CuDan` | `0..1:0..1` | Quan hệ 1:1 tùy chọn hai chiều: tài khoản quản trị/quản lý không có hồ sơ cư dân; ngược lại cư dân có thể được lập hồ sơ thuê phòng trước khi cấp tài khoản tra cứu. |
| `NguoiDung` – `KhuTro` | `1:N` | Một nhân viên quản lý có thể phụ trách nhiều khu trọ khác nhau; mỗi khu trọ chỉ định một quản lý chịu trách nhiệm chính để làm căn cứ lọc quyền dữ liệu. |
| `KhuTro` – `Phong` | `1:N` | Phân cấp không gian vật lý: mỗi phòng thuộc duy nhất một khu trọ; số phòng chỉ cần duy nhất trong phạm vi khu. |
| `Phong` – `HopDongThue` | `1:N` | Bảo toàn lịch sử thuê phòng qua nhiều giai đoạn; ngăn xếp nhiều hợp đồng hiệu lực chồng thời gian tại tầng Service. |
| `CuDan` – `HopDongThue` | `1:N` | Một cư dân đại diện có thể thuê nhiều phòng cùng lúc (ví dụ thuê hộ người thân) hoặc thuê nhiều đợt nối tiếp. |
| `HopDongThue` – `DangKyDichVu` – `DichVu` | `1:N` & `N:1` (Giải quyết `N:N`) | Một hợp đồng dùng nhiều dịch vụ và một dịch vụ được nhiều hợp đồng chọn. Thực thể liên kết `DangKyDichVu` lưu trữ thêm `DonGiaApDung`, `SoLuong` và khoảng thời gian hiệu lực riêng của từng hợp đồng. |
| `Phong` – `ChiSoDienNuoc` | `1:N` | Công tơ điện/nước gắn cố định với từng phòng vật lý và được ghi nhận định kỳ theo cặp `(Thang, Nam)`. |
| `HopDongThue` – `HoaDon` | `1:N` | Mỗi hợp đồng phát sinh tối đa một hóa đơn mỗi kỳ tháng để tránh tính trùng. |
| `HoaDon` – `ChiTietHoaDon` | `1:N` | Tách từng khoản mục (tiền phòng, điện, nước, dịch vụ) thành dòng riêng biệt; một hóa đơn chính thức có ít nhất một dòng chi tiết. |
| `DangKyDichVu` / `ChiSoDienNuoc` – `ChiTietHoaDon` | `0..1:N` | Lưu vết nguồn gốc tính toán: dòng tiền phòng không cần `MaDangKy`/`MaChiSo`; dịch vụ cố định gắn `MaDangKy`; điện/nước gắn cả `MaDangKy` và `MaChiSo` để truy xuất được sản lượng gốc. |
| `HoaDon` – `ThanhToan` | `1:N` | Phản ánh thực tế cư dân có thể trả góp/trả nhiều đợt cho một hóa đơn (tiền mặt hoặc chuyển khoản), mỗi lần có biên lai độc lập. |
| `Phong` – `SuCoBaoTri` | `1:N` | Theo dõi lịch sử hư hỏng và chi phí bảo trì gắn với từng phòng để phục vụ đánh giá khấu hao. |
| `CuDan` – `SuCoBaoTri` | `0..1:N` | Cư dân phản ánh sự cố phòng mình; hoặc `NULL` khi quản lý tự phát hiện khi kiểm tra phòng trống. |
| `NguoiDung` – `ChiSoDienNuoc` / `HoaDon` / `ThanhToan` / `SuCoBaoTri` / `ThongBao` | `1:N` (hoặc `0..1:N`) | Đảm bảo khả năng kiểm toán (Audit Trail): mọi tác vụ vận hành đều ghi nhận rõ người nhập chỉ số, người lập hóa đơn, người thu tiền, người xử lý và người đăng thông báo. |
| `KhuTro` / `Phong` – `ThongBao` | `0..1:N` | Hỗ trợ phát thông báo đa cấp: toàn hệ thống, theo khu cụ thể hoặc đích danh một phòng (ràng buộc loại trừ lẫn nhau qua CHECK). |

### 3.4. Chuẩn hóa dữ liệu và chủ đích lưu Snapshot

Lược đồ đạt **Chuẩn 3 (3NF)** ở hầu hết các thuộc tính danh mục và quan hệ. Một số cột có tính chất tương đồng giữa các bảng (như `Phong.GiaPhong` vs `HopDongThue.GiaThue`, `DichVu.DonGia` vs `DangKyDichVu.DonGiaApDung` vs `ChiTietHoaDon.DonGia`, `HoaDon.TongTien`) **không phải vi phạm chuẩn hóa**, mà là **Snapshot nghiệp vụ có chủ đích**:
- Khi chủ nhà tăng giá phòng niêm yết hoặc tăng giá dịch vụ, các hợp đồng đang chạy hoặc hóa đơn các tháng trước **không bị thay đổi ngược dòng lịch sử**.
- Giá trị `HoaDon.TongTien` được chốt bằng tổng các dòng `ChiTietHoaDon.ThanhTien` trong transaction lập/phát hành để tăng tốc độ truy vấn công nợ hàng loạt mà vẫn đối soát được với chi tiết.

---

## ⚙️ PHẦN 4. ĐẶC TẢ CHỨC NĂNG & LUỒNG NGHIỆP VỤ (F01–F20)

### 4.1. Bảng đặc tả 20 chức năng (`F01–F20`)

| Mã | Chức năng | Input (Đầu vào) | Xử lý (Logic & Kiểm tra nghiệp vụ) | Output (Đầu ra) | Vai trò được phép |
|---|---|---|---|---|---|
| **F01** | Đăng nhập hệ thống | `TenDangNhap`, `MatKhau` | Kiểm tra tài khoản tồn tại, `NguoiDung.TrangThai = 1` và `VaiTro.TrangThai = 1`; đối chiếu BCrypt với `MatKhauHash`; sinh JWT token chứa userId, role và thời hạn. | JWT token, thông tin người dùng, vai trò hoặc thông báo lỗi xác thực chung (`401`). | Tất cả |
| **F02** | Phân quyền & Quản lý tài khoản | `MaVaiTro`, `TenDangNhap`, `MatKhau`, `HoTen`, `Email`, `SoDienThoai`, `TrangThai` | Admin tạo/khóa/mở khóa tài khoản; xác thực trùng `TenDangNhap`; băm mật khẩu bằng BCrypt; mọi endpoint API đều kiểm tra role và phạm vi dữ liệu (`MaQuanLy` / `MaNguoiDung`). | Danh sách/chi tiết tài khoản (ẩn `MatKhauHash`), mã trạng thái `200/403`. | Admin quản trị; mọi vai trò chịu kiểm tra |
| **F03** | CRUD Khu trọ | `TenKhu`, `DiaChi`, `MaQuanLy`, `SoDienThoai`, `TrangThai` | Kiểm tra `TenKhu` duy nhất, `MaQuanLy` có vai trò `QuanLy` hoặc `Admin` đang hoạt động; không cho xóa vật lý nếu khu đã có `Phong`. | Bản ghi `KhuTro` và danh sách khu theo quyền. | Admin CRUD; Quản lý xem khu mình phụ trách |
| **F04** | CRUD Phòng | `MaKhu`, `SoPhong`, `DienTich`, `GiaPhong`, `SucChua`, `TrangThai`, `MoTa` | Kiểm tra quyền quản lý khu, trùng `(MaKhu, SoPhong)`, giá $\ge 0$, diện tích $> 0$, sức chứa $> 0$; tự suy diễn trạng thái thuê từ hợp đồng hiệu lực. | Thông tin phòng kèm trạng thái vận hành & tình trạng thuê. | Admin, Quản lý (theo khu) |
| **F05** | CRUD Cư dân & Liên kết tài khoản | `HoTen`, `CCCD`, `NgaySinh`, `GioiTinh`, `SoDienThoai`, `DiaChiThuongTru`, `MaNguoiDung` | Kiểm tra `CCCD` đúng 12 chữ số và duy nhất; nếu gắn `MaNguoiDung` thì tài khoản phải có vai trò `CuDan` và chưa gắn cho hồ sơ khác; Quản lý chỉ truy cập cư dân thuê phòng thuộc khu mình. | Hồ sơ cư dân (che một phần CCCD/SĐT tùy vai trò). | Admin, Quản lý (theo khu) |
| **F06** | CRUD Dịch vụ | `TenDichVu`, `LoaiDichVu`, `DonViTinh`, `DonGia`, `TrangThai`, `MoTa` | Kiểm tra `TenDichVu` duy nhất, `LoaiDichVu` hợp lệ (`Dien`/`Nuoc`/`CoDinh`), `DonGia >= 0`; ngừng kích hoạt (`TrangThai = 0`) thay cho xóa nếu đã có lịch sử đăng ký. | Danh mục dịch vụ cập nhật. | Admin CRUD; Quản lý xem |
| **F07** | Lập Hợp đồng thuê | `MaPhong`, `MaCuDan`, `SoHopDong`, `NgayBatDau`, `NgayKetThuc`, `GiaThue`, `TienCoc` | Mở transaction khóa phạm vi phòng; kiểm tra `Phong.TrangThai = 'SanSang'`, không giao khoảng thời gian với hợp đồng `HieuLuc` khác; lưu `GiaThue` và `TienCoc`. | Hợp đồng mới trạng thái `HieuLuc`. | Admin, Quản lý (theo khu) |
| **F08** | Gia hạn Hợp đồng | `MaHopDong`, `NgayKetThucMoi`, `GhiChu` | Kiểm tra hợp đồng đang `HieuLuc`, `NgayKetThucMoi > NgayKetThuc` hiện tại, không chồng thời gian với hợp đồng tương lai (nếu có) trên cùng phòng. | Hợp đồng được cập nhật thời hạn mới. | Admin, Quản lý (theo khu) |
| **F09** | Thanh lý Hợp đồng | `MaHopDong`, `NgayThanhLy`, `GhiChu` | Kiểm tra hợp đồng đang `HieuLuc`, `NgayThanhLy >= NgayBatDau`; cảnh báo/đối soát hóa đơn chưa thanh toán hết và tiền cọc; tự động đóng các `DangKyDichVu` đang hoạt động bằng `NgayThanhLy`, chuyển hợp đồng sang `ThanhLy`. | Hợp đồng `ThanhLy`; phòng trở về trạng thái Trống (nếu đang `SanSang`). | Admin, Quản lý (theo khu) |
| **F10** | Đăng ký Dịch vụ theo Hợp đồng | `MaHopDong`, `MaDichVu`, `NgayBatDau`, `NgayKetThuc`, `DonGiaApDung`, `SoLuong` | Kiểm tra hợp đồng `HieuLuc`, dịch vụ đang kích hoạt; với `Dien`/`Nuoc` ép `SoLuong = 1` và cấm chồng lấn khoảng hiệu lực của cùng loại dịch vụ; cho phép chốt `DonGiaApDung`. | Bản ghi `DangKyDichVu` trạng thái `HoatDong`. | Admin, Quản lý (theo khu) |
| **F11** | Ghi chỉ số Điện/Nước | `MaPhong`, `Thang`, `Nam`, `DienCu`, `DienMoi`, `NuocCu`, `NuocMoi` | Gợi ý `DienCu`/`NuocCu` từ kỳ trước; kiểm tra `DienMoi >= DienCu`, `NuocMoi >= NuocCu`; chặn ghi trùng `(MaPhong, Thang, Nam)` hoặc sửa khi phòng đã có hóa đơn `DaPhatHanh` kỳ đó. | Bản ghi `ChiSoDienNuoc` kèm sản lượng tiêu thụ `(kWh, m³)`. | Admin, Quản lý (theo khu) |
| **F12** | Lập Hóa đơn hàng loạt | `MaKhu` (hoặc tất cả), `Thang`, `Nam`, `HanThanhToan` | Quét các `HopDongThue` có hiệu lực giao với kỳ `Thang/Nam`; bỏ qua hợp đồng đã có hóa đơn kỳ này; kiểm tra đủ `ChiSoDienNuoc` nếu có đăng ký điện/nước; sinh `HoaDon` (`Nhap`) + các dòng `ChiTietHoaDon` + cập nhật `TongTien` trong 1 transaction. | Danh sách hóa đơn nháp tạo thành công và danh sách phòng thiếu chỉ số. | Admin, Quản lý (theo khu) |
| **F13** | Chi tiết & Phát hành Hóa đơn | `MaHoaDon`, thao tác phát hành | Kiểm tra tổng `ThanhTien` các dòng chi tiết khớp `TongTien`, đủ dòng bắt buộc; cập nhật `NgayLap` thành ngày phát hành chính thức, chuyển `TrangThai` sang `DaPhatHanh` và khóa chỉnh sửa. | Hóa đơn chính thức sẵn sàng thanh toán / chi tiết breakdown. | Admin, Quản lý phát hành; Cư dân xem hóa đơn của mình |
| **F14** | Ghi nhận Thanh toán | `MaHoaDon`, `SoTien`, `PhuongThuc`, `GhiChu` | Kiểm tra `HoaDon.TrangThai = 'DaPhatHanh'`; khóa dòng hóa đơn trong transaction, tính `ConNo = TongTien - SUM(DaThu)`; kiểm tra `0 < SoTien <= ConNo`; cấp `MaBienLai` duy nhất. | Bản ghi `ThanhToan`, số biên lai, số dư nợ mới của hóa đơn. | Admin, Quản lý (theo khu) |
| **F15** | Tiếp nhận Sự cố | `MaPhong`, `TieuDe`, `MoTa`, `MucUuTien` | Kiểm tra quyền gửi: Cư dân chỉ được gửi cho phòng có hợp đồng `HieuLuc` của mình; Quản lý gửi cho phòng thuộc khu; tạo phiếu trạng thái `Moi`. | Phiếu `SuCoBaoTri` mới. | Admin, Quản lý, Cư dân |
| **F16** | Phân công & Xử lý Sự cố | `MaSuCo`, `MaNguoiXuLy`, `TrangThai`, `ChiPhi`, `NgayHoanTat` | Kiểm tra chuyển trạng thái hợp lệ (`Moi → DangXuLy → HoanTat` hoặc `→ Huy`); khi `HoanTat` bắt buộc có `MaNguoiXuLy`, `NgayHoanTat >= NgayBao` và `ChiPhi >= 0`. | Trạng thái tiến độ và chi phí bảo trì được cập nhật. | Admin, Quản lý (theo khu) |
| **F17** | Đăng Thông báo nội bộ | `TieuDe`, `NoiDung`, `DoiTuong`, `MaKhu`, `MaPhong`, `NgayBatDau`, `NgayKetThuc`, `TrangThai` | Kiểm tra tính nhất quán `DoiTuong` với `MaKhu`/`MaPhong` và `NgayKetThuc >= NgayBatDau`; Quản lý không được đăng phạm vi `TatCa` hoặc khu/phòng ngoài quyền phụ trách. | Thông báo được lưu nháp hoặc phát hành (`DaDang`). | Admin (mọi phạm vi); Quản lý (Khu/Phòng thuộc quyền) |
| **F18** | Xuất Báo cáo Doanh thu & Vận hành | `MaKhu`, `Nam`, `Thang`, định dạng (`PDF`/`Excel`) | Tổng hợp doanh thu thực thu, công nợ cuối kỳ, chi phí bảo trì và tỷ lệ lấp đầy theo phạm vi quyền dữ liệu; trả DTO cho WinForms kết xuất tệp. | Bảng tổng hợp và file báo cáo PDF/Excel. | Admin, Quản lý (theo khu) |
| **F19** | Tra cứu thông tin Cư dân (Self-service) | `MaNguoiDung` từ JWT, bộ lọc kỳ | Lọc chính xác hồ sơ `CuDan` gắn với `MaNguoiDung`, các hợp đồng, hóa đơn `DaPhatHanh`, lịch sử thanh toán, sự cố phòng đang thuê và thông báo còn hiệu lực thuộc phạm vi của cư dân. | Dữ liệu cá nhân chỉ đọc (Read-only). | Cư dân (dữ liệu bản thân); Admin, Quản lý |
| **F20** | Tổng hợp Dashboard & Cảnh báo | `MaKhu`, `Thang`, `Nam` | Tính 4 nhóm chỉ số tức thời: tổng phòng & tỷ lệ lấp đầy, thực thu trong kỳ, số hóa đơn quá hạn kèm tổng dư nợ, danh sách sự cố `Moi`/`DangXuLy` ưu tiên cao và hợp đồng sắp hết hạn `< 30` ngày. | Dữ liệu KPI, chuỗi 12 tháng và danh sách cảnh báo. | Admin, Quản lý (theo khu) |

### 4.2. Chi tiết các luồng nghiệp vụ & Quy trình quản lý (Workflows)

#### Luồng A: Quản lý Khu trọ – Phòng – Cư dân & Phân quyền dữ liệu (`F03`, `F04`, `F05`)

1. **Điều kiện tiên quyết:** Người thực hiện đã xác thực JWT (`Admin` hoặc `QuanLy`). Với `QuanLy`, hệ thống chỉ cho phép thao tác trên các khu có `KhuTro.MaQuanLy = currentUserId`.
2. **Quy trình quản lý Khu trọ (`KhuTro`):**
   - `Admin` tạo khu trọ mới, kiểm tra `TenKhu` không trùng và chỉ định `MaQuanLy` là tài khoản có vai trò `QuanLy` hoặc `Admin` đang hoạt động (`TrangThai = 1`).
   - Khi ngừng khai thác khu (`TrangThai = 0`), hệ thống kiểm tra không còn `HopDongThue` đang `HieuLuc` trong khu đó; không xóa vật lý khu đã có phòng để bảo toàn lịch sử.
3. **Quy trình quản lý Phòng (`Phong`):**
   - Kiểm tra `(MaKhu, SoPhong)` duy nhất trong khu; `DienTich > 0`, `GiaPhong >= 0`, `SucChua > 0`.
   - Khi chuyển phòng sang `BaoTri` hoặc `Ngung`, kiểm tra xem phòng có hợp đồng `HieuLuc` không (cảnh báo nếu đang có khách ở). Tình trạng *Trống / Đã thuê* được suy diễn động từ `HopDongThue`.
4. **Quy trình quản lý Hồ sơ Cư dân (`CuDan`):**
   - Xác thực `CCCD` đúng 12 chữ số và duy nhất toàn hệ thống; che một phần CCCD/SĐT trên danh sách tổng hợp.
   - Nếu liên kết tài khoản đăng nhập (`MaNguoiDung`), kiểm tra tài khoản đó phải có vai trò `CuDan` và chưa gắn với hồ sơ `CuDan` nào khác (tuân thủ Filtered Unique Index).

---

#### Luồng B: Lập, Gia hạn & Đăng ký Dịch vụ Hợp đồng thuê (`F07`, `F08`, `F10`)

```mermaid
flowchart TD
    A["1. Chon Phong (TrangThai = SanSang) & Ho so CuDan"] --> B["2. Khoa dong Phong trong Transaction"]
    B --> C{"Kiem tra trung khoang [NgayBatDau, NgayKetThuc]?"}
    C -->|"Co hop dong HieuLuc chong ky"| E1["Tu choi: Tra ma loi 409 Conflict"]
    C -->|"Khong trung"| D["3. Tao HopDongThue (chot GiaThue, TienCoc, TrangThai = HieuLuc)"]
    D --> E["4. Gan DangKyDichVu (Dien & Nuoc SoLuong=1 + Dich vu co dinh)"]
    E --> F["5. Commit Transaction - Phong hien thi trang thai Da thue"]
```

- **Chi tiết xử lý lập hợp đồng (`F07`):**
  - `NgayKetThuc >= NgayBatDau`; chốt `GiaThue` theo thỏa thuận tại thời điểm ký (không bị ảnh hưởng nếu sau này `Phong.GiaPhong` tăng/giảm).
  - Giao dịch bọc trong `@Transactional` kèm khóa bi quan/phạm vi trên `Phong` để ngăn hai quản lý cùng lập hợp đồng cho một phòng tại cùng thời điểm.
- **Chi tiết xử lý đăng ký / điều chỉnh dịch vụ (`F10`):**
  - Mỗi hợp đồng khi tính điện/nước công tơ phải có tối đa 1 đăng ký `Dien` và 1 đăng ký `Nuoc` đang `HoatDong` trong cùng khoảng ngày (với `SoLuong = 1`).
  - Khi thay đổi đơn giá dịch vụ hoặc thêm/ngừng dịch vụ cố định (Internet, Gửi xe), hệ thống đóng đăng ký cũ (`NgayKetThuc`) và mở đăng ký mới từ đầu kỳ tháng kế tiếp để tránh tính trùng trong cùng một tháng.
- **Chi tiết xử lý gia hạn hợp đồng (`F08`):**
  - Chỉ gia hạn được hợp đồng đang `HieuLuc`; `NgayKetThucMoi` phải lớn hơn `NgayKetThuc` hiện tại và không chồng lấn với hợp đồng tương lai đã đặt trước (nếu có).

---

#### Luồng C: Ghi chỉ số Điện/Nước, Lập Hóa đơn hàng loạt & Thanh toán (`F11` → `F14`)

```mermaid
flowchart TD
    S1["1. Ghi ChiSoDienNuoc (Thang, Nam): Nap so cu ky truoc, kiem tra SoMoi >= SoCu"] --> S2["2. Lap HoaDon hang loat cho cac HopDong giao voi ky (Thang, Nam)"]
    S2 -->|"Thieu chi so dien/nuoc"| E1["Bo qua hop dong & Ghi nhan danh sach canh bao thieu chi so"]
    S2 -->|"Da ton tai HoaDon (MaHopDong, Thang, Nam)"| E2["Bo qua, chong lap trung hoa don"]
    S2 -->|"Du dieu kien"| S3["3. Tao HoaDon (Nhap) + ChiTietHoaDon (TienPhong, Dien, Nuoc, DichVu)"]
    S3 --> S4["4. Doi soat TongTien == SUM(ThanhTien) -> Chuyen DaPhatHanh & Khoa sua"]
    S4 --> S5["5. Ghi nhan ThanhToan (1..N dot): Khoa HoaDon, kiem tra SoTien <= ConNo -> Sinh MaBienLai"]
```

- **Quy tắc ghi chỉ số (`F11`):**
  - Hệ thống tự động nạp `DienMoi`, `NuocMoi` của tháng trước làm `DienCu`, `NuocCu` của tháng này.
  - Nếu có thay công tơ giữa kỳ, quản lý ghi nhận chỉ số quy đổi và ghi chú đối soát trước khi lập hóa đơn. Cấm sửa `ChiSoDienNuoc` nếu kỳ đó của phòng đã có hóa đơn `DaPhatHanh`.
- **Quy tắc lập & phát hành hóa đơn (`F12`, `F13`):**
  - Mỗi dòng `ChiTietHoaDon` lưu snapshot `TenKhoan`, `SoLuong`, `DonGia` và tự tính `ThanhTien = ROUND(SoLuong * DonGia, 0)` (cột `PERSISTED`).
  - Hóa đơn ở trạng thái `Nhap` cho phép tính lại hoặc hủy để điều chỉnh chỉ số; khi chuyển sang `DaPhatHanh`, ngày `NgayLap` được chốt thành ngày phát hành chính thức và khóa toàn bộ chi tiết.
- **Quy tắc thanh toán & kiểm soát công nợ (`F14`):**
  - Hỗ trợ thu nhiều đợt (`TienMat` hoặc `ChuyenKhoan`). Trong transaction thanh toán, API khóa bản ghi `HoaDon`, tính `ConNo = TongTien - SUM(ThanhToan.SoTien)` và từ chối nếu `SoTien <= 0` hoặc `SoTien > ConNo`.
  - Mỗi lần thu sinh một `MaBienLai` duy nhất; giao dịch đã xác nhận mang tính bất biến (không cho sửa/xóa trực tiếp).

**Ví dụ minh họa tính toán hóa đơn (Phòng `P102` – Kỳ `12/2026`):**
- Tiền phòng (theo `HopDongThue.GiaThue`): $1 \times 3.000.000 = 3.000.000\text{ đ}$
- Tiền điện (`DienMoi = 1260`, `DienCu = 1200`, `DonGiaApDung = 3.500`): $60 \times 3.500 = 210.000\text{ đ}$
- Tiền nước (`NuocMoi = 107`, `NuocCu = 100`, `DonGiaApDung = 11.000`): $7 \times 11.000 = 77.000\text{ đ}$
- Internet (`SoLuong = 1`, `DonGiaApDung = 150.000`): $1 \times 150.000 = 150.000\text{ đ}$
- **Tổng tiền (`HoaDon.TongTien`):** $3.437.000\text{ đ}$.
- Thu đợt 1 `2.000.000 đ` (Tiền mặt) → **Đã thu:** `2.000.000 đ`, **Còn nợ:** `1.437.000 đ` (*Trả một phần*, hoặc *Quá hạn* nếu quá `HanThanhToan`).

---

#### Luồng D: Thanh lý Hợp đồng thuê (`F09`)

```mermaid
flowchart TD
    T1["1. Quan ly chon HopDong HieuLuc & Nhap NgayThanhLy >= NgayBatDau"] --> T2["2. Kiem tra hoa don ky cuoi & tong du no con lai"]
    T2 -->|"Con du no chua thu"| T3["Canh bao doi soat cong no / khau tru TienCoc"]
    T2 -->|"Da du dieu kien"| T4["3. Trong Transaction: Cap nhat HopDong = ThanhLy, gan NgayThanhLy"]
    T3 --> T4
    T4 --> T5["4. Dong cac DangKyDichVu HoatDong (NgayKetThuc = NgayThanhLy)"]
    T5 --> T6["5. Doi soat hoan TienCoc ngoai so thu hoa don -> Phong tro ve Trong"]
```

- Thanh lý không xóa hợp đồng mà chốt `TrangThai = 'ThanhLy'` và `NgayThanhLy` để phục vụ tra cứu lịch sử thuê (`Q19`) và báo cáo công nợ quá khứ (`Q30`).

---

#### Luồng E: Tiếp nhận, Phân công & Xử lý Sự cố Bảo trì (`F15`, `F16`)

```mermaid
flowchart TD
    I1["1. CuDan (phong dang thue) hoac QuanLy tao phieu SuCoBaoTri (TrangThai = Moi)"] --> I2["2. Phan loai MucUuTien: 3-Cao, 2-Vua, 1-Thap"]
    I2 --> I3["3. QuanLy phan cong MaNguoiXuLy -> Chuyen trang thai DangXuLy"]
    I3 -->|"Khong hop le / Trung lap"| I4["Chuyen Huy (ChiPhi = 0)"]
    I3 -->|"Sua chua xong"| I5["4. Nghiem thu: Chuyen HoanTat, ghi NgayHoanTat >= NgayBao & ChiPhi >= 0"]
    I5 --> I6["5. Tong hop chi phi bao tri hang thang (Q28) & Bao cao van hanh"]
```

- **Kiểm soát quyền gửi sự cố:** `CuDan` chỉ được gửi phiếu cho `MaPhong` thuộc hợp đồng `HieuLuc` của chính mình; `QuanLy` chỉ xử lý các phiếu thuộc khu trọ mình phụ trách.

---

#### Luồng F: Phát hành Thông báo nội bộ & Tổng hợp Báo cáo MIS (`F17`, `F18`, `F20`)

1. **Quản lý Thông báo (`F17`):**
   - Kiểm tra chặt chẽ `DoiTuong` (`TatCa`, `KhuTro`, `Phong`) tương ứng với `MaKhu`/`MaPhong` và `NgayKetThuc >= NgayBatDau`.
   - `Admin` có quyền đăng mọi phạm vi; `QuanLy` chỉ được đăng ở phạm vi `KhuTro` hoặc `Phong` thuộc quyền phụ trách. Thông báo ở trạng thái `Nhap` chưa hiển thị cho cư dân cho đến khi chuyển sang `DaDang`.
2. **Tổng hợp Báo cáo & Dashboard (`F18`, `F20`):**
   - Dashboard tính toán thời gian thực 4 nhóm KPI: Tỷ lệ lấp đầy (`Q06`), Doanh thu thực thu (`Q21`), Công nợ & Hóa đơn quá hạn (`Q22`, `Q23`), Hàng đợi sự cố ưu tiên (`Q27`) và Hợp đồng sắp hết hạn dưới 30 ngày (`Q12`).
   - Báo cáo tổng hợp tháng (`Q30`) tách biệt hoàn toàn giữa *Doanh thu thực thu*, *Công nợ cuối kỳ* và *Tiền cọc hợp đồng* (`Q13`) để tránh sai lệch dòng tiền.

### 4.2b. Ma trận chuyển đổi trạng thái các thực thể chính

```mermaid
stateDiagram-v2
    [*] --> HopDong_HieuLuc : Lap hop dong (F07)
    HopDong_HieuLuc --> HopDong_HieuLuc : Gia han (F08)
    HopDong_HieuLuc --> HopDong_ThanhLy : Thanh ly (F09)
    HopDong_HieuLuc --> HopDong_Huy : Huy do sai sot
    HopDong_ThanhLy --> [*]
    HopDong_Huy --> [*]
```

| Thực thể | Trạng thái gốc | Chuyển đổi hợp lệ | Điều kiện chuyển đổi bắt buộc |
|---|---|---|---|
| `Phong` | `SanSang` / `BaoTri` / `Ngung` | Chuyển qua lại giữa 3 trạng thái vận hành | Cảnh báo nếu chuyển `BaoTri`/`Ngung` khi đang có hợp đồng `HieuLuc`. |
| `HopDongThue` | `HieuLuc` / `ThanhLy` / `Huy` | `HieuLuc → ThanhLy` hoặc `HieuLuc → Huy` | Không thể chuyển ngược từ `ThanhLy`/`Huy` về `HieuLuc`; `ThanhLy` bắt buộc có `NgayThanhLy`. |
| `HoaDon` | `Nhap` / `DaPhatHanh` | `Nhap → DaPhatHanh` (một chiều) | `TongTien` khớp tổng `ChiTietHoaDon.ThanhTien`; sau khi phát hành không sửa được chi tiết. |
| `SuCoBaoTri` | `Moi` / `DangXuLy` / `HoanTat` / `Huy` | `Moi → DangXuLy → HoanTat` hoặc `Moi/DangXuLy → Huy` | `HoanTat` bắt buộc có `MaNguoiXuLy`, `NgayHoanTat >= NgayBao`, `ChiPhi >= 0`. |
| `ThongBao` | `Nhap` / `DaDang` / `Huy` | `Nhap → DaDang → Huy` hoặc `Nhap → Huy` | `DaDang` yêu cầu hợp lệ phạm vi (`DoiTuong` vs `MaKhu`/`MaPhong`) và ngày hiệu lực. |

### 4.3. Sơ đồ Tuần tự (Sequence Diagram – Mermaid)

#### 4.3.1. Sequence Diagram 1: Đăng nhập & Xác thực JWT (`F01 – F02`)

```mermaid
sequenceDiagram
    actor User as Nguoi dung
    participant Client as C# WinForms
    participant Ctrl as AuthController
    participant Svc as AuthService / BCrypt
    participant DB as SQL Server

    User->>Client: Nhap TenDangNhap, MatKhau
    Client->>Ctrl: POST /api/auth/login
    Ctrl->>Svc: authenticate(req)
    Svc->>DB: SELECT NguoiDung JOIN VaiTro
    DB-->>Svc: Tra MatKhauHash, Role, TrangThai
    alt Sai mat khau hoac tai khoan bi khoa
        Svc-->>Ctrl: Tu choi xac thuc
        Ctrl-->>Client: 401 Unauthorized
    else Hop le
        Svc-->>Ctrl: Sinh JWT (userId, role)
        Ctrl-->>Client: 200 OK (JWT + User)
        Client-->>User: Luu JWT vao phien lam viec
    end
```

#### 4.3.2. Sequence Diagram 2: Lập Hợp đồng thuê & Đăng ký Dịch vụ (`F07`, `F10`)

```mermaid
sequenceDiagram
    actor QuanLy as Quan ly khu tro
    participant Client as C# WinForms
    participant Ctrl as HopDongController
    participant Svc as HopDongService (@Transactional)
    participant DB as SQL Server

    QuanLy->>Client: Chon Phong, CuDan, Thoi han, Gia, Coc
    Client->>Ctrl: POST /api/hop-dong (Bearer JWT)
    Ctrl->>Svc: taoHopDong(dto, currentUser)
    Svc->>DB: Kiem tra quyen KhuTro (MaQuanLy == currentUser)
    Svc->>DB: Khoa dong Phong & Kiem tra chong HopDongThue
    DB-->>Svc: Ket qua kiem tra
    alt Phong dang ban hoac bao tri
        Svc-->>Ctrl: Bao xung dot nghiep vu
        Ctrl-->>Client: 409 Conflict
    else Hop le
        Svc->>DB: INSERT HopDongThue (chot GiaThue, TienCoc)
        Svc->>DB: INSERT DangKyDichVu (Dien, Nuoc, Dich vu)
        DB-->>Svc: Commit Transaction
        Svc-->>Ctrl: Tra du lieu HopDongThue
        Ctrl-->>Client: 201 Created
        Client-->>QuanLy: Hien thi hop dong moi
    end
```

#### 4.3.3. Sequence Diagram 3: Lập Hóa đơn hàng loạt & Ghi nhận Thanh toán (`F12 – F14`)

```mermaid
sequenceDiagram
    actor QuanLy as Quan ly khu tro
    participant Client as C# WinForms
    participant API as Java Spring Boot API
    participant DB as SQL Server

    QuanLy->>Client: Chon ky (Thang/Nam) & Bam lap hoa don
    Client->>API: POST /api/hoa-don/generate-batch (Bearer JWT)
    API->>DB: Lay HopDongThue, DangKyDichVu, ChiSoDienNuoc
    DB-->>API: Tra du lieu ky tinh phi
    API->>DB: INSERT HoaDon (Nhap) & ChiTietHoaDon
    DB-->>API: Commit Transaction
    API-->>Client: 200 OK (Danh sach hoa don nhap)

    QuanLy->>Client: Xac nhan thu tien hoa don
    Client->>API: POST /api/hoa-don/{id}/thanh-toan (Bearer JWT)
    API->>DB: Khoa HoaDon & Tinh ConNo = TongTien - DaThu
    alt SoTien > ConNo
        API-->>Client: 400 Bad Request (Vuot du no)
    else Hop le
        API->>DB: INSERT ThanhToan (Sinh MaBienLai)
        DB-->>API: Commit Transaction
        API-->>Client: 201 Created (Bien lai & Du no moi)
    end
```

---

## 🔍 PHẦN 5. PHÂN CÔNG & ĐẶC TẢ 30 CÂU TRUY VẤN SQL SERVER (Q01–Q30)

### 5.1. Bảng phân công tổng hợp

| MSSV | Thành viên | Nhóm nghiệp vụ phụ trách | Mã truy vấn | Số lượng |
|---|---|---|---|:---:|
| `25110283` | **Lê Thị Tuyết Nhi** | Người dùng, Vai trò, Khu trọ, Phòng, Cư dân | `Q01 – Q10` | 10 |
| `25110289` | **Bùi Tấn Phát** | Hợp đồng thuê, Dịch vụ, Đăng ký dịch vụ | `Q11 – Q20` | 10 |
| `25110371` | **Huỳnh Thị Thùy Trang** | Hóa đơn, Chi tiết hóa đơn, Thanh toán, Sự cố, Thông báo, Báo cáo tổng hợp | `Q21 – Q30` | 10 |
| **Tổng cộng** | **3 thành viên** | **Toàn bộ 14 thực thể** | **`Q01 – Q30`** | **30** |

**Quy ước kỹ thuật cho 30 câu truy vấn SQL Server:**
- Toàn bộ truy vấn sử dụng cú pháp **T-SQL (Microsoft SQL Server)** chuẩn hóa và đối chiếu khớp tuyệt đối với 14 bảng ở Phần 2.
- Tham số đầu vào chuẩn: `@Ngay DATE` (ngày xét nghiệp vụ theo giờ VN, ví dụ `'2026-12-29'`), `@Nam SMALLINT`, `@Thang TINYINT`, `@Gia DECIMAL(18,0)`, `@TuKhoa NVARCHAR(100)`, `@MaHoaDon INT`, `@TuNgay DATE`, `@DenNgay DATE`.
- Các câu truy vấn bên dưới minh họa góc nhìn toàn hệ thống (`Admin`); khi `QuanLy` hoặc `CuDan` gọi qua API, tầng Service bổ sung bộ lọc theo `k.MaQuanLy = @CurrentUserId` hoặc `c.MaNguoiDung = @CurrentUserId`.
- Tuyệt đối không select cột `MatKhauHash` trong bất kỳ truy vấn nào.

---

### 5.2. Nhóm 1: Lê Thị Tuyết Nhi (`Q01 – Q10`)

#### Bảng tổng hợp `Q01 – Q10`

| Mã | Mô tả nghiệp vụ | Bảng liên quan | Kỹ thuật SQL chính |
|---|---|---|---|
| **Q01** | Liệt kê danh sách người dùng kèm tên vai trò và trạng thái hoạt động | `NguoiDung`, `VaiTro` | `INNER JOIN`, `ORDER BY` |
| **Q02** | Đếm tổng số phòng theo từng khu trọ (kể cả khu mới chưa có phòng) | `KhuTro`, `Phong` | `LEFT JOIN`, `COUNT`, `GROUP BY` |
| **Q03** | Tìm các phòng đang trống và sẵn sàng cho thuê tại ngày xét `@Ngay` | `Phong`, `KhuTro`, `HopDongThue` | `JOIN`, `NOT EXISTS`, `BETWEEN` |
| **Q04** | Tìm kiếm cư dân theo số CCCD hoặc họ tên gần đúng | `CuDan` | `LIKE` với chuỗi Unicode `N'%'` |
| **Q05** | Lọc danh sách phòng có giá niêm yết lớn hơn ngưỡng `@Gia` | `Phong`, `KhuTro` | `JOIN`, `WHERE`, `ORDER BY DESC` |
| **Q06** ★ | Thống kê tổng số phòng, số phòng đang thuê và tỷ lệ lấp đầy theo từng khu | `KhuTro`, `Phong`, `HopDongThue` | `CTE`, `LEFT JOIN`, `CASE WHEN`, `CAST` |
| **Q07** | Danh sách khu trọ kèm thông tin người quản lý phụ trách | `KhuTro`, `NguoiDung` | `INNER JOIN` |
| **Q08** | Top 5 phòng có giá thuê niêm yết cao nhất toàn hệ thống | `Phong`, `KhuTro` | `TOP (5)`, `ORDER BY DESC` |
| **Q09** | Lọc danh sách tài khoản có vai trò Quản lý (`QuanLy`) | `NguoiDung`, `VaiTro` | `INNER JOIN`, `WHERE` |
| **Q10** | Thống kê cơ cấu số lượng cư dân theo giới tính | `CuDan` | `GROUP BY`, `COUNT(*)` |

#### Chi tiết SQL Server `Q01 – Q10`

**Q01. Danh sách tài khoản hệ thống kèm tên vai trò**
```sql
SELECT n.MaNguoiDung,
       n.TenDangNhap,
       n.HoTen,
       n.Email,
       n.SoDienThoai,
       v.TenVaiTro,
       n.TrangThai
FROM NguoiDung n
INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
ORDER BY n.MaNguoiDung;
```
*Giải thích:* Kết nối `NguoiDung` và `VaiTro` qua `MaVaiTro`, loại trừ `MatKhauHash` để đảm bảo an toàn dữ liệu.

**Q02. Đếm số lượng phòng theo từng khu trọ**
```sql
SELECT k.MaKhu,
       k.TenKhu,
       COUNT(p.MaPhong) AS SoPhong
FROM KhuTro k
LEFT JOIN Phong p ON p.MaKhu = k.MaKhu
GROUP BY k.MaKhu, k.TenKhu
ORDER BY k.MaKhu;
```
*Giải thích:* Sử dụng `LEFT JOIN` và `COUNT(p.MaPhong)` (đếm cột không NULL) để các khu mới khởi tạo chưa có phòng vẫn hiển thị với `SoPhong = 0`.

**Q03. Danh sách phòng trống sẵn sàng cho thuê tại ngày `@Ngay`**
```sql
SELECT p.MaPhong,
       p.SoPhong,
       k.TenKhu,
       p.DienTich,
       p.GiaPhong,
       p.SucChua
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE p.TrangThai = 'SanSang'
  AND k.TrangThai = 1
  AND NOT EXISTS (
      SELECT 1
      FROM HopDongThue h
      WHERE h.MaPhong = p.MaPhong
        AND h.TrangThai = 'HieuLuc'
        AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
  )
ORDER BY k.TenKhu, p.SoPhong;
```
*Giải thích:* Chỉ lấy phòng thuộc khu đang khai thác (`k.TrangThai = 1`), tình trạng phòng `SanSang` và chưa có hợp đồng `HieuLuc` tại ngày `@Ngay`.

**Q04. Tìm kiếm cư dân theo CCCD hoặc Họ tên**
```sql
SELECT MaCuDan,
       HoTen,
       CCCD,
       NgaySinh,
       GioiTinh,
       SoDienThoai,
       TrangThai
FROM CuDan
WHERE CCCD LIKE '%' + @TuKhoa + '%'
   OR HoTen LIKE N'%' + @TuKhoa + N'%'
ORDER BY HoTen;
```

**Q05. Danh sách phòng có giá niêm yết lớn hơn `@Gia`**
```sql
SELECT p.MaPhong,
       p.SoPhong,
       k.TenKhu,
       p.DienTich,
       p.GiaPhong,
       p.TrangThai
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE p.GiaPhong > @Gia
ORDER BY p.GiaPhong DESC, p.MaPhong;
```

**Q06 ★. Tổng số phòng, số phòng đã thuê và tỷ lệ lấp đầy theo khu trọ**
```sql
;WITH PhongDaThue AS (
    SELECT DISTINCT MaPhong
    FROM HopDongThue
    WHERE TrangThai = 'HieuLuc'
      AND NgayBatDau <= @Ngay
      AND NgayKetThuc >= @Ngay
)
SELECT k.MaKhu,
       k.TenKhu,
       COUNT(p.MaPhong) AS TongPhong,
       SUM(CASE WHEN t.MaPhong IS NOT NULL THEN 1 ELSE 0 END) AS PhongDaThue,
       COUNT(p.MaPhong) - SUM(CASE WHEN t.MaPhong IS NOT NULL THEN 1 ELSE 0 END) AS PhongChuaThue,
       CASE
           WHEN COUNT(p.MaPhong) = 0 THEN CAST(0.00 AS DECIMAL(5,2))
           ELSE CAST(SUM(CASE WHEN t.MaPhong IS NOT NULL THEN 1 ELSE 0 END) * 100.0 / COUNT(p.MaPhong) AS DECIMAL(5,2))
       END AS TyLeLapDayPhanTram
FROM KhuTro k
LEFT JOIN Phong p ON p.MaKhu = k.MaKhu
LEFT JOIN PhongDaThue t ON t.MaPhong = p.MaPhong
GROUP BY k.MaKhu, k.TenKhu
ORDER BY k.MaKhu;
```
*Giải thích:* CTE `PhongDaThue` lấy `DISTINCT MaPhong` đang có hợp đồng hiệu lực tại `@Ngay`, tránh tình trạng nhân bản dòng khi ghép với `Phong`. Xử lý chia cho 0 bằng `CASE WHEN COUNT(p.MaPhong) = 0` cho khu chưa có phòng.

**Q07. Danh sách khu trọ kèm người quản lý phụ trách**
```sql
SELECT k.MaKhu,
       k.TenKhu,
       k.DiaChi,
       k.SoDienThoai AS DienThoaiKhu,
       n.MaNguoiDung AS MaQuanLy,
       n.HoTen AS TenQuanLy,
       n.SoDienThoai AS DienThoaiQuanLy,
       k.TrangThai
FROM KhuTro k
INNER JOIN NguoiDung n ON n.MaNguoiDung = k.MaQuanLy
ORDER BY k.TenKhu;
```

**Q08. Top 5 phòng có giá niêm yết cao nhất**
```sql
SELECT TOP (5)
       p.MaPhong,
       p.SoPhong,
       k.TenKhu,
       p.DienTich,
       p.SucChua,
       p.GiaPhong
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
ORDER BY p.GiaPhong DESC, p.MaPhong;
```

**Q09. Danh sách người dùng có vai trò Quản lý (`QuanLy`)**
```sql
SELECT n.MaNguoiDung,
       n.TenDangNhap,
       n.HoTen,
       n.Email,
       n.SoDienThoai,
       n.TrangThai
FROM NguoiDung n
INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
WHERE v.TenVaiTro = 'QuanLy'
ORDER BY n.HoTen;
```

**Q10. Thống kê số lượng cư dân theo giới tính**
```sql
SELECT GioiTinh,
       COUNT(*) AS SoCuDan
FROM CuDan
WHERE TrangThai = 1
GROUP BY GioiTinh
ORDER BY SoCuDan DESC;
```

---

### 5.3. Nhóm 2: Bùi Tấn Phát (`Q11 – Q20`)

#### Bảng tổng hợp `Q11 – Q20`

| Mã | Mô tả nghiệp vụ | Bảng liên quan | Kỹ thuật SQL chính |
|---|---|---|---|
| **Q11** | Liệt kê các hợp đồng đang còn hiệu lực tại ngày `@Ngay` | `HopDongThue`, `Phong`, `CuDan` | `JOIN`, `BETWEEN` |
| **Q12** ★ | Cảnh báo hợp đồng sắp hết hạn trong vòng dưới 30 ngày (`0–29` ngày) | `HopDongThue`, `Phong`, `CuDan` | `JOIN`, `DATEDIFF`, `DATEADD` |
| **Q13** ★ | Tổng hợp số hợp đồng và tổng tiền cọc thỏa thuận theo tháng lập trong năm `@Nam` | `HopDongThue` | `YEAR`, `MONTH`, `SUM`, `GROUP BY` |
| **Q14** | Danh sách dịch vụ kèm tổng lượt đăng ký không bị hủy (tính cả lịch sử) | `DichVu`, `DangKyDichVu` | `LEFT JOIN`, `COUNT` |
| **Q15** | Tìm kiếm hợp đồng thuê theo tên cư dân đại diện | `HopDongThue`, `CuDan`, `Phong` | `JOIN`, `LIKE` |
| **Q16** | Lọc danh mục dịch vụ đang kích hoạt có đơn giá mặc định lớn hơn `@Gia` | `DichVu` | `WHERE`, `ORDER BY` |
| **Q17** | Thống kê số lượt đăng ký dịch vụ đang hoạt động theo từng loại dịch vụ (`Dien`/`Nuoc`/`CoDinh`) | `DichVu`, `DangKyDichVu`, `HopDongThue` | `JOIN`, `GROUP BY`, điều kiện khoảng ngày |
| **Q18** | Tra cứu thông tin hợp đồng kèm số phòng và tên khu trọ | `HopDongThue`, `Phong`, `KhuTro` | `JOIN` đa bảng |
| **Q19** | Top 5 cư dân thuê nhiều phòng khác nhau nhất trong lịch sử hợp đồng | `CuDan`, `HopDongThue` | `TOP (5)`, `COUNT(DISTINCT ...)`, `GROUP BY` |
| **Q20** | Liệt kê chi tiết các dịch vụ đang hoạt động theo từng phòng tại ngày `@Ngay` | `Phong`, `HopDongThue`, `DangKyDichVu`, `DichVu` | `JOIN` 4 bảng, kiểm tra hiệu lực kép |

#### Chi tiết SQL Server `Q11 – Q20`

**Q11. Danh sách hợp đồng đang còn hiệu lực tại ngày `@Ngay`**
```sql
SELECT h.MaHopDong,
       h.SoHopDong,
       p.SoPhong,
       c.HoTen AS TenCuDan,
       h.NgayBatDau,
       h.NgayKetThuc,
       h.GiaThue,
       h.TienCoc
FROM HopDongThue h
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
WHERE h.TrangThai = 'HieuLuc'
  AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
ORDER BY h.NgayKetThuc, h.MaHopDong;
```

**Q12 ★. Danh sách hợp đồng sắp hết hạn (còn dưới 30 ngày kể từ `@Ngay`)**
```sql
SELECT h.MaHopDong,
       h.SoHopDong,
       p.SoPhong,
       c.HoTen AS TenCuDan,
       c.SoDienThoai,
       h.NgayKetThuc,
       DATEDIFF(DAY, @Ngay, h.NgayKetThuc) AS SoNgayConLai
FROM HopDongThue h
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
WHERE h.TrangThai = 'HieuLuc'
  AND h.NgayBatDau <= @Ngay
  AND h.NgayKetThuc >= @Ngay
  AND h.NgayKetThuc < DATEADD(DAY, 30, @Ngay)
ORDER BY h.NgayKetThuc ASC, h.MaHopDong;
```
*Giải thích:* Bắt đúng ngưỡng `0 <= SoNgayConLai <= 29` (bao gồm hợp đồng hết hạn ngay trong ngày `@Ngay`, loại trừ các hợp đồng đã quá hạn từ trước `@Ngay` hoặc chưa đến ngày hiệu lực).

**Q13 ★. Tổng hợp tiền cọc thỏa thuận theo tháng lập hợp đồng trong năm `@Nam`**
```sql
SELECT YEAR(NgayLap) AS Nam,
       MONTH(NgayLap) AS Thang,
       COUNT(*) AS SoHopDong,
       SUM(TienCoc) AS TongTienCocThoaThuan
FROM HopDongThue
WHERE TrangThai <> 'Huy'
  AND NgayLap >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayLap < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY YEAR(NgayLap), MONTH(NgayLap)
ORDER BY Nam, Thang;
```
*Giải thích:* Dùng khoảng bán mở `[DATEFROMPARTS(@Nam,1,1), DATEFROMPARTS(@Nam+1,1,1))` để có thể tận dụng index trên `NgayLap` (SARGable), loại trừ hợp đồng hủy (`'Huy'`). Tiền cọc được báo cáo riêng, không gộp vào doanh thu thực thu ở `Q21`.

**Q14. Danh sách dịch vụ kèm tổng lượt đăng ký hợp lệ**
```sql
SELECT d.MaDichVu,
       d.TenDichVu,
       d.LoaiDichVu,
       d.DonViTinh,
       COUNT(r.MaDangKy) AS TongLuotDangKy
FROM DichVu d
LEFT JOIN DangKyDichVu r
       ON r.MaDichVu = d.MaDichVu
      AND r.TrangThai <> 'Huy'
GROUP BY d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh
ORDER BY TongLuotDangKy DESC, d.MaDichVu;
```
*Giải thích:* Điều kiện `r.TrangThai <> 'Huy'` được đặt trong mệnh đề `ON` của `LEFT JOIN` (không đặt ở `WHERE`) để không làm mất các dịch vụ chưa có ai đăng ký (`TongLuotDangKy = 0`).

**Q15. Tìm hợp đồng thuê theo tên cư dân**
```sql
SELECT h.MaHopDong,
       h.SoHopDong,
       c.HoTen,
       c.CCCD,
       p.SoPhong,
       h.NgayBatDau,
       h.NgayKetThuc,
       h.TrangThai
FROM HopDongThue h
INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
WHERE c.HoTen LIKE N'%' + @TuKhoa + N'%'
ORDER BY h.NgayBatDau DESC;
```

**Q16. Danh sách dịch vụ đang hoạt động có đơn giá lớn hơn `@Gia`**
```sql
SELECT MaDichVu,
       TenDichVu,
       LoaiDichVu,
       DonViTinh,
       DonGia
FROM DichVu
WHERE TrangThai = 1
  AND DonGia > @Gia
ORDER BY DonGia DESC, MaDichVu;
```

**Q17. Đếm số lượt đăng ký dịch vụ đang sử dụng theo nhóm loại dịch vụ**
```sql
SELECT d.LoaiDichVu,
       COUNT(*) AS SoLuotDangSuDung
FROM DichVu d
INNER JOIN DangKyDichVu r ON r.MaDichVu = d.MaDichVu
INNER JOIN HopDongThue h ON h.MaHopDong = r.MaHopDong
WHERE r.TrangThai = 'HoatDong'
  AND r.NgayBatDau <= @Ngay
  AND (r.NgayKetThuc IS NULL OR r.NgayKetThuc >= @Ngay)
  AND h.TrangThai = 'HieuLuc'
  AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
GROUP BY d.LoaiDichVu
ORDER BY SoLuotDangSuDung DESC;
```

**Q18. Danh sách hợp đồng kèm thông tin phòng và khu trọ**
```sql
SELECT h.MaHopDong,
       h.SoHopDong,
       k.TenKhu,
       p.SoPhong,
       h.GiaThue,
       h.NgayBatDau,
       h.NgayKetThuc,
       h.TrangThai
FROM HopDongThue h
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
ORDER BY k.TenKhu, p.SoPhong, h.NgayBatDau DESC;
```

**Q19. Top 5 cư dân đã/đang thuê nhiều phòng khác nhau nhất**
```sql
SELECT TOP (5)
       c.MaCuDan,
       c.HoTen,
       c.SoDienThoai,
       COUNT(DISTINCT h.MaPhong) AS SoPhongKhacNhau
FROM CuDan c
INNER JOIN HopDongThue h ON h.MaCuDan = c.MaCuDan
WHERE h.TrangThai <> 'Huy'
  AND h.NgayBatDau <= @Ngay
GROUP BY c.MaCuDan, c.HoTen, c.SoDienThoai
ORDER BY SoPhongKhacNhau DESC, c.MaCuDan;
```
*Giải thích:* Dùng `COUNT(DISTINCT h.MaPhong)` để tránh đếm trùng khi một cư dân ký nối tiếp nhiều hợp đồng trên cùng một phòng.

**Q20. Danh sách dịch vụ đang đăng ký hoạt động theo từng phòng tại ngày `@Ngay`**
```sql
SELECT k.TenKhu,
       p.MaPhong,
       p.SoPhong,
       h.SoHopDong,
       d.TenDichVu,
       d.LoaiDichVu,
       r.DonGiaApDung,
       r.SoLuong
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
INNER JOIN HopDongThue h ON h.MaPhong = p.MaPhong
INNER JOIN DangKyDichVu r ON r.MaHopDong = h.MaHopDong
INNER JOIN DichVu d ON d.MaDichVu = r.MaDichVu
WHERE h.TrangThai = 'HieuLuc'
  AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
  AND r.TrangThai = 'HoatDong'
  AND r.NgayBatDau <= @Ngay
  AND (r.NgayKetThuc IS NULL OR r.NgayKetThuc >= @Ngay)
ORDER BY k.TenKhu, p.SoPhong, d.TenDichVu;
```

---

### 5.4. Nhóm 3: Huỳnh Thị Thùy Trang (`Q21 – Q30`)

#### Bảng tổng hợp `Q21 – Q30`

| Mã | Mô tả nghiệp vụ | Bảng liên quan | Kỹ thuật SQL chính |
|---|---|---|---|
| **Q21** ★ | Doanh thu thực thu đủ 12 tháng trong năm `@Nam` (tháng không thu hiển thị `0`) | `ThanhToan`, `HoaDon` | `CTE (VALUES 1..12)`, `LEFT JOIN`, `COALESCE`, `SUM` |
| **Q22** | Danh sách hóa đơn đã phát hành nhưng chưa thanh toán hết (gồm trả một phần) | `HoaDon`, `ThanhToan` | `LEFT JOIN`, `GROUP BY`, `HAVING` |
| **Q23** | Danh sách hóa đơn đã quá hạn thanh toán tại ngày `@Ngay` và vẫn còn dư nợ | `HoaDon`, `ThanhToan` | `WHERE HanThanhToan < @Ngay`, `HAVING` |
| **Q24** | Chi tiết các khoản thu của một hóa đơn kèm số hợp đồng (JOIN 3 bảng) | `HoaDon`, `ChiTietHoaDon`, `HopDongThue` | `INNER JOIN` 3 bảng |
| **Q25** | Tổng hợp tiền thực thu theo phương thức thanh toán (`TienMat` / `ChuyenKhoan`) trong tháng | `ThanhToan`, `HoaDon` | `JOIN`, `DATEFROMPARTS`, `GROUP BY` |
| **Q26** | Top 5 phòng có tổng giá trị hóa đơn phát hành cao nhất trong năm `@Nam` | `HoaDon`, `HopDongThue`, `Phong` | `TOP (5)`, `JOIN` 3 bảng, `SUM` |
| **Q27** ★ | Danh sách sự cố chưa hoàn tất, sắp xếp theo mức độ ưu tiên giảm dần và độ trễ | `SuCoBaoTri`, `Phong`, `KhuTro` | `JOIN`, `CASE WHEN`, `ORDER BY` đa cột |
| **Q28** | Thống kê tổng chi phí bảo trì đã hoàn tất theo từng tháng trong năm `@Nam` | `SuCoBaoTri` | `MONTH`, `SUM`, `GROUP BY` |
| **Q29** | Danh sách thông báo đã đăng có hiệu lực giao với cửa sổ 7 ngày tới tính từ `@Ngay` | `ThongBao` | `DATEADD`, kiểm tra giao khoảng ngày |
| **Q30** ★ | Báo cáo MIS tổng hợp tháng: Doanh thu thực thu + Công nợ cuối kỳ + Số sự cố phát sinh | `HoaDon`, `ThanhToan`, `SuCoBaoTri` | Đa `CTE` độc lập, `CROSS JOIN` |

#### Chi tiết SQL Server `Q21 – Q30`

**Q21 ★. Báo cáo doanh thu thực thu đủ 12 tháng trong năm `@Nam`**
```sql
;WITH ThangTrongNam AS (
    SELECT v.Thang
    FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12)) v(Thang)
),
ThuTheoThang AS (
    SELECT MONTH(t.NgayThanhToan) AS Thang,
           SUM(t.SoTien) AS DoanhThu
    FROM ThanhToan t
    INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, 1, 1)
      AND t.NgayThanhToan < DATEFROMPARTS(@Nam + 1, 1, 1)
    GROUP BY MONTH(t.NgayThanhToan)
)
SELECT @Nam AS Nam,
       m.Thang,
       COALESCE(a.DoanhThu, 0) AS DoanhThuThucThu
FROM ThangTrongNam m
LEFT JOIN ThuTheoThang a ON a.Thang = m.Thang
ORDER BY m.Thang;
```
*Giải thích:* Bảng ảo `VALUES (1)..(12)` đảm bảo biểu đồ báo cáo năm luôn xuất đủ 12 tháng kể cả tháng chưa phát sinh giao dịch thu tiền (`0`). Doanh thu được tính theo `ThanhToan.NgayThanhToan` (dòng tiền thực thu).

**Q22. Danh sách hóa đơn đã phát hành còn dư nợ**
```sql
SELECT h.MaHoaDon,
       h.MaHopDong,
       h.Thang,
       h.Nam,
       h.TongTien,
       COALESCE(SUM(t.SoTien), 0) AS DaThu,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
GROUP BY h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.Nam, h.Thang, h.MaHoaDon;
```

**Q23. Danh sách hóa đơn quá hạn thanh toán tại ngày `@Ngay`**
```sql
SELECT h.MaHoaDon,
       h.MaHopDong,
       h.Thang,
       h.Nam,
       h.HanThanhToan,
       DATEDIFF(DAY, h.HanThanhToan, @Ngay) AS SoNgayQuaHan,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
  AND h.HanThanhToan < @Ngay
GROUP BY h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.HanThanhToan ASC, h.MaHoaDon;
```

**Q24. Xem chi tiết các khoản thu của một hóa đơn (JOIN 3 bảng)**
```sql
SELECT h.MaHoaDon,
       hd.SoHopDong,
       h.Thang,
       h.Nam,
       c.LoaiKhoan,
       c.TenKhoan,
       c.SoLuong,
       c.DonGia,
       c.ThanhTien
FROM HoaDon h
INNER JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
WHERE h.MaHoaDon = @MaHoaDon
ORDER BY c.MaChiTiet;
```

**Q25. Tổng hợp số tiền thanh toán theo phương thức trong tháng `@Thang/@Nam`**
```sql
SELECT t.PhuongThuc,
       COUNT(*) AS SoGiaoDich,
       SUM(t.SoTien) AS TongThu
FROM ThanhToan t
INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
  AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, @Thang, 1)
  AND t.NgayThanhToan < DATEADD(MONTH, 1, DATEFROMPARTS(@Nam, @Thang, 1))
GROUP BY t.PhuongThuc
ORDER BY TongThu DESC;
```

**Q26. Top 5 phòng có tổng giá trị hóa đơn phát hành cao nhất năm `@Nam`**
```sql
SELECT TOP (5)
       p.MaPhong,
       p.SoPhong,
       COUNT(h.MaHoaDon) AS SoHoaDon,
       SUM(h.TongTien) AS TongGiaTriHoaDon
FROM HoaDon h
INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
WHERE h.TrangThai = 'DaPhatHanh'
  AND h.Nam = @Nam
GROUP BY p.MaPhong, p.SoPhong
ORDER BY TongGiaTriHoaDon DESC, p.MaPhong;
```

**Q27 ★. Danh sách sự cố chưa xử lý xong theo mức độ ưu tiên**
```sql
SELECT s.MaSuCo,
       k.TenKhu,
       p.SoPhong,
       s.TieuDe,
       s.NgayBao,
       s.MucUuTien,
       CASE s.MucUuTien
           WHEN 3 THEN N'Cao'
           WHEN 2 THEN N'Vừa'
           ELSE N'Thấp'
       END AS TenMucUuTien,
       s.TrangThai
FROM SuCoBaoTri s
INNER JOIN Phong p ON p.MaPhong = s.MaPhong
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE s.TrangThai IN ('Moi', 'DangXuLy')
ORDER BY s.MucUuTien DESC, s.NgayBao ASC, s.MaSuCo;
```
*Giải thích:* Sự cố có `MucUuTien` cao (`3 - Cao`) được đẩy lên đầu hàng đợi; nếu cùng mức ưu tiên thì sắp xếp theo `NgayBao ASC` để ưu tiên xử lý phiếu tồn đọng lâu hơn trước.

**Q28. Thống kê tổng chi phí bảo trì đã hoàn tất theo từng tháng trong năm `@Nam`**
```sql
SELECT MONTH(NgayHoanTat) AS Thang,
       COUNT(*) AS SoPhieuHoanTat,
       SUM(ChiPhi) AS TongChiPhiBaoTri
FROM SuCoBaoTri
WHERE TrangThai = 'HoanTat'
  AND NgayHoanTat >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayHoanTat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayHoanTat)
ORDER BY Thang;
```

**Q29. Thông báo đã đăng còn hiệu lực hoặc sắp hiệu lực trong 7 ngày tới**
```sql
SELECT MaThongBao,
       TieuDe,
       DoiTuong,
       MaKhu,
       MaPhong,
       NgayBatDau,
       NgayKetThuc
FROM ThongBao
WHERE TrangThai = 'DaDang'
  AND NgayKetThuc >= @Ngay
  AND NgayBatDau < DATEADD(DAY, 7, @Ngay)
ORDER BY NgayBatDau ASC, MaThongBao;
```
*Giải thích:* Kiểm tra giao giữa hai khoảng thời gian: khoảng hiệu lực `[NgayBatDau, NgayKetThuc]` của thông báo và cửa sổ 7 ngày `[@Ngay, @Ngay + 6 ngày]`.

**Q30 ★. Báo cáo tổng hợp MIS theo tháng: Doanh thu thực thu + Công nợ cuối kỳ + Số sự cố**
```sql
;WITH ThuTrongKy AS (
    SELECT COALESCE(SUM(t.SoTien), 0) AS DoanhThu
    FROM ThanhToan t
    INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND t.NgayThanhToan >= @TuNgay
      AND t.NgayThanhToan < @DenNgay
),
ThuLuyKe AS (
    SELECT MaHoaDon,
           SUM(SoTien) AS DaThu
    FROM ThanhToan
    WHERE NgayThanhToan < @DenNgay
    GROUP BY MaHoaDon
),
NoCuoiKy AS (
    SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
    FROM HoaDon h
    LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND h.NgayLap < @DenNgay
),
SuCoTrongKy AS (
    SELECT COUNT(*) AS SoSuCo
    FROM SuCoBaoTri
    WHERE NgayBao >= @TuNgay
      AND NgayBao < @DenNgay
)
SELECT YEAR(@TuNgay) AS Nam,
       MONTH(@TuNgay) AS Thang,
       a.DoanhThu AS DoanhThuThucThu,
       b.CongNo AS CongNoCuoiKy,
       c.SoSuCo AS SoSuCoPhatSinh
FROM ThuTrongKy a
CROSS JOIN NoCuoiKy b
CROSS JOIN SuCoTrongKy c;
```
*Giải thích:* Với kỳ báo cáo tháng 12/2026, tham số truyền vào là `@TuNgay = '2026-12-01'`, `@DenNgay = '2027-01-01'`. Việc tách 3 nhánh tổng hợp thành các CTE độc lập trước khi `CROSS JOIN` giúp loại bỏ hoàn toàn lỗi **tích Đề-các (Cartesian product / fan-trap)** khi JOIN trực tiếp giữa `HoaDon`, `ThanhToan` và `SuCoBaoTri`. Nhờ tính chất bất biến của `ThanhToan` và khóa `HoaDon` sau phát hành, số liệu công nợ cuối kỳ quá khứ luôn truy xuất chính xác tại mọi thời điểm.

### 5.5. Kịch bản kiểm thử logic truy vấn dự kiến

| Kịch bản kiểm thử (Edge Case) | Truy vấn liên quan | Kết quả thiết kế kỳ vọng |
|---|---|---|
| Khu trọ mới tạo chưa có phòng nào | `Q02`, `Q06` | Khu vẫn xuất hiện với `TongPhong = 0`, `TyLeLapDayPhanTram = 0.00` (không chia cho 0). |
| Một phòng có nhiều hợp đồng cũ đã thanh lý và 1 hợp đồng hiệu lực | `Q03`, `Q06`, `Q19` | `Q06` chỉ đếm 1 lần phòng đang thuê; `Q19` đếm `DISTINCT MaPhong` không cộng trùng hợp đồng cũ trên cùng phòng. |
| Hợp đồng hết hạn đúng hôm nay (`0` ngày) vs đúng `30` ngày nữa | `Q12` | Nhận hợp đồng còn `0..29` ngày; loại hợp đồng còn `>= 30` ngày hoặc đã quá hạn từ hôm qua. |
| Dịch vụ mới thêm chưa ai đăng ký | `Q14` | Vẫn liệt kê dịch vụ đó với `TongLuotDangKy = 0`. |
| Hóa đơn ở trạng thái `Nhap` hoặc trả nhiều lần | `Q21`, `Q22`, `Q23` | Bỏ qua hoàn toàn hóa đơn `Nhap`; hóa đơn trả một phần có `ConNo = TongTien - SUM(SoTien)`. |
| Hóa đơn lập tháng 11, trả tiền vào tháng 12 | `Q21`, `Q30` | Báo cáo tháng 11 ghi nhận công nợ cuối kỳ; báo cáo tháng 12 ghi nhận doanh thu thực thu. |
| Tháng chưa có giao dịch thu tiền nào | `Q21`, `Q30` | `Q21` vẫn trả đủ 12 dòng với tháng đó bằng `0`; `Q30` trả `DoanhThuThucThu = 0`. |
| Sự cố cùng mức ưu tiên cao nhưng báo vào các ngày khác nhau | `Q27` | Xếp mức ưu tiên `3` trước, sau đó phiếu có `NgayBao` cũ hơn lên trước. |

### 5.6. Script SQL Server: DDL Tạo 14 Bảng & Dữ liệu Mẫu (`Schema.sql`)

#### 5.6.1. Script tạo cấu trúc 14 bảng (`CREATE TABLE`)

```sql
-- ============================================================
-- HỆ THỐNG MIS: QUẢN LÝ NHÀ TRỌ & DỊCH VỤ CƯ DÂN (SQL SERVER)
-- 14 THỰC THỂ CHUẨN HÓA + RÀNG BUỘC TOÀN VẸN + CHỈ MỤC
-- ============================================================

-- 1. VaiTro
CREATE TABLE VaiTro (
    MaVaiTro    INT IDENTITY(1,1) PRIMARY KEY,
    TenVaiTro   VARCHAR(20)   NOT NULL UNIQUE CHECK (TenVaiTro IN ('Admin','QuanLy','CuDan')),
    MoTa        NVARCHAR(255) NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    NgayCapNhat DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 2. NguoiDung
CREATE TABLE NguoiDung (
    MaNguoiDung INT IDENTITY(1,1) PRIMARY KEY,
    MaVaiTro    INT           NOT NULL REFERENCES VaiTro(MaVaiTro),
    TenDangNhap VARCHAR(50)   NOT NULL UNIQUE,
    MatKhauHash VARCHAR(100)  NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    Email       VARCHAR(254)  NULL,
    SoDienThoai VARCHAR(15)   NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 3. KhuTro
CREATE TABLE KhuTro (
    MaKhu       INT IDENTITY(1,1) PRIMARY KEY,
    TenKhu      NVARCHAR(100) NOT NULL UNIQUE,
    DiaChi      NVARCHAR(250) NOT NULL,
    MaQuanLy    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    SoDienThoai VARCHAR(15)   NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 4. Phong
CREATE TABLE Phong (
    MaPhong     INT IDENTITY(1,1) PRIMARY KEY,
    MaKhu       INT           NOT NULL REFERENCES KhuTro(MaKhu),
    SoPhong     VARCHAR(20)   NOT NULL,
    DienTich    DECIMAL(6,2)  NOT NULL CHECK (DienTich > 0),
    GiaPhong    DECIMAL(18,0) NOT NULL CHECK (GiaPhong >= 0),
    SucChua     SMALLINT      NOT NULL CHECK (SucChua > 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'SanSang' CHECK (TrangThai IN ('SanSang','BaoTri','Ngung')),
    MoTa        NVARCHAR(255) NULL,
    CONSTRAINT UQ_Phong_Khu_SoPhong UNIQUE (MaKhu, SoPhong)
);

-- 5. CuDan
CREATE TABLE CuDan (
    MaCuDan         INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDung     INT           NULL REFERENCES NguoiDung(MaNguoiDung),
    HoTen           NVARCHAR(100) NOT NULL,
    CCCD            VARCHAR(12)   NOT NULL UNIQUE,
    NgaySinh        DATE          NOT NULL,
    GioiTinh        NVARCHAR(10)  NOT NULL CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác')),
    SoDienThoai     VARCHAR(15)   NOT NULL,
    DiaChiThuongTru NVARCHAR(250) NULL,
    TrangThai       BIT           NOT NULL DEFAULT 1,
    NgayTao         DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);
CREATE UNIQUE INDEX UQ_CuDan_MaNguoiDung ON CuDan(MaNguoiDung) WHERE MaNguoiDung IS NOT NULL;

-- 6. HopDongThue
CREATE TABLE HopDongThue (
    MaHopDong   INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT           NOT NULL REFERENCES Phong(MaPhong),
    MaCuDan     INT           NOT NULL REFERENCES CuDan(MaCuDan),
    SoHopDong   VARCHAR(30)   NOT NULL UNIQUE,
    NgayLap     DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    NgayBatDau  DATE          NOT NULL,
    NgayKetThuc DATE          NOT NULL,
    GiaThue     DECIMAL(18,0) NOT NULL CHECK (GiaThue >= 0),
    TienCoc     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TienCoc >= 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'HieuLuc' CHECK (TrangThai IN ('HieuLuc','ThanhLy','Huy')),
    NgayThanhLy DATE          NULL,
    GhiChu      NVARCHAR(255) NULL,
    CONSTRAINT CK_HopDong_Ngay CHECK (NgayKetThuc >= NgayBatDau)
);

-- 7. DichVu
CREATE TABLE DichVu (
    MaDichVu    INT IDENTITY(1,1) PRIMARY KEY,
    TenDichVu   NVARCHAR(100) NOT NULL UNIQUE,
    LoaiDichVu  VARCHAR(15)   NOT NULL CHECK (LoaiDichVu IN ('Dien','Nuoc','CoDinh')),
    DonViTinh   NVARCHAR(20)  NOT NULL,
    DonGia      DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    TrangThai   BIT           NOT NULL DEFAULT 1,
    MoTa        NVARCHAR(255) NULL
);

-- 8. DangKyDichVu
CREATE TABLE DangKyDichVu (
    MaDangKy     INT IDENTITY(1,1) PRIMARY KEY,
    MaHopDong    INT           NOT NULL REFERENCES HopDongThue(MaHopDong),
    MaDichVu     INT           NOT NULL REFERENCES DichVu(MaDichVu),
    NgayBatDau   DATE          NOT NULL,
    NgayKetThuc  DATE          NULL,
    DonGiaApDung DECIMAL(18,0) NOT NULL CHECK (DonGiaApDung >= 0),
    SoLuong      INT           NOT NULL DEFAULT 1 CHECK (SoLuong > 0),
    TrangThai    VARCHAR(15)   NOT NULL DEFAULT 'HoatDong' CHECK (TrangThai IN ('HoatDong','Huy')),
    CONSTRAINT UQ_DangKyDichVu UNIQUE (MaHopDong, MaDichVu, NgayBatDau),
    CONSTRAINT CK_DangKy_Ngay CHECK (NgayKetThuc IS NULL OR NgayKetThuc >= NgayBatDau)
);

-- 9. ChiSoDienNuoc
CREATE TABLE ChiSoDienNuoc (
    MaChiSo     INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT          NOT NULL REFERENCES Phong(MaPhong),
    Thang       TINYINT      NOT NULL CHECK (Thang BETWEEN 1 AND 12),
    Nam         SMALLINT     NOT NULL CHECK (Nam BETWEEN 2000 AND 2099),
    DienCu      INT          NOT NULL CHECK (DienCu >= 0),
    DienMoi     INT          NOT NULL,
    NuocCu      INT          NOT NULL CHECK (NuocCu >= 0),
    NuocMoi     INT          NOT NULL,
    NgayGhi     DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    MaNguoiGhi  INT          NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    CONSTRAINT UQ_ChiSo_Phong_Ky UNIQUE (MaPhong, Thang, Nam),
    CONSTRAINT CK_ChiSo_Dien CHECK (DienMoi >= DienCu),
    CONSTRAINT CK_ChiSo_Nuoc CHECK (NuocMoi >= NuocCu)
);

-- 10. HoaDon
CREATE TABLE HoaDon (
    MaHoaDon     INT IDENTITY(1,1) PRIMARY KEY,
    MaHopDong    INT           NOT NULL REFERENCES HopDongThue(MaHopDong),
    Thang        TINYINT       NOT NULL CHECK (Thang BETWEEN 1 AND 12),
    Nam          SMALLINT      NOT NULL CHECK (Nam BETWEEN 2000 AND 2099),
    NgayLap      DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    HanThanhToan DATE          NOT NULL,
    TongTien     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai    VARCHAR(20)   NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaPhatHanh')),
    MaNguoiLap   INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    CONSTRAINT UQ_HoaDon_HD_Ky UNIQUE (MaHopDong, Thang, Nam),
    CONSTRAINT CK_HoaDon_Han CHECK (HanThanhToan >= NgayLap)
);

-- 11. ChiTietHoaDon
CREATE TABLE ChiTietHoaDon (
    MaChiTiet   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon    INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaDangKy    INT           NULL REFERENCES DangKyDichVu(MaDangKy),
    MaChiSo     INT           NULL REFERENCES ChiSoDienNuoc(MaChiSo),
    LoaiKhoan   VARCHAR(15)   NOT NULL CHECK (LoaiKhoan IN ('TienPhong','Dien','Nuoc','DichVu')),
    TenKhoan    NVARCHAR(100) NOT NULL,
    SoLuong     DECIMAL(12,2) NOT NULL CHECK (SoLuong >= 0),
    DonGia      DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    ThanhTien   AS CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0)) PERSISTED
);

-- 12. ThanhToan
CREATE TABLE ThanhToan (
    MaThanhToan   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon      INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaNguoiThu    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaBienLai     VARCHAR(40)   NOT NULL UNIQUE,
    SoTien        DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
    PhuongThuc    VARCHAR(20)   NOT NULL CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan')),
    NgayThanhToan DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu        NVARCHAR(255) NULL
);

-- 13. SuCoBaoTri
CREATE TABLE SuCoBaoTri (
    MaSuCo      INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT            NOT NULL REFERENCES Phong(MaPhong),
    MaCuDan     INT            NULL REFERENCES CuDan(MaCuDan),
    MaNguoiXuLy INT            NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    MoTa        NVARCHAR(1000) NOT NULL,
    MucUuTien   TINYINT        NOT NULL DEFAULT 2 CHECK (MucUuTien BETWEEN 1 AND 3),
    TrangThai   VARCHAR(20)    NOT NULL DEFAULT 'Moi' CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy')),
    NgayBao     DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    NgayHoanTat DATETIME2(0)   NULL,
    ChiPhi      DECIMAL(18,0)  NOT NULL DEFAULT 0 CHECK (ChiPhi >= 0)
);

-- 14. ThongBao
CREATE TABLE ThongBao (
    MaThongBao  INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDang INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    NoiDung     NVARCHAR(2000) NOT NULL,
    DoiTuong    VARCHAR(15)    NOT NULL CHECK (DoiTuong IN ('TatCa','KhuTro','Phong')),
    MaKhu       INT            NULL REFERENCES KhuTro(MaKhu),
    MaPhong     INT            NULL REFERENCES Phong(MaPhong),
    NgayBatDau  DATE           NOT NULL,
    NgayKetThuc DATE           NOT NULL,
    TrangThai   VARCHAR(15)    NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaDang','Huy')),
    CONSTRAINT CK_ThongBao_Ngay CHECK (NgayKetThuc >= NgayBatDau),
    CONSTRAINT CK_ThongBao_PhamVi CHECK (
        (DoiTuong = 'TatCa'  AND MaKhu IS NULL     AND MaPhong IS NULL) OR
        (DoiTuong = 'KhuTro' AND MaKhu IS NOT NULL AND MaPhong IS NULL) OR
        (DoiTuong = 'Phong'  AND MaKhu IS NULL     AND MaPhong IS NOT NULL)
    )
);
```

#### 5.6.2. Script tạo dữ liệu mẫu (`INSERT INTO` cho 14 thực thể)

```sql
-- 1. VaiTro
INSERT INTO VaiTro (TenVaiTro, MoTa) VALUES
('Admin',  N'Quản trị toàn hệ thống'),
('QuanLy', N'Quản lý khu trọ được phân công'),
('CuDan',  N'Cư dân tra cứu hóa đơn và báo sự cố');

-- 2. NguoiDung (MatKhauHash minh họa chuỗi BCrypt)
INSERT INTO NguoiDung (MaVaiTro, TenDangNhap, MatKhauHash, HoTen, Email, SoDienThoai) VALUES
(1, 'admin',    '$2a$10$demoHashAdmin0000000000000000000000000000000', N'Huỳnh Thị Thùy Trang', 'trang@nhatro.vn', '0901000001'),
(2, 'ql_khua',  '$2a$10$demoHashQLA000000000000000000000000000000000', N'Lê Thị Tuyết Nhi',    'nhi@nhatro.vn',   '0901000002'),
(2, 'ql_khub',  '$2a$10$demoHashQLB000000000000000000000000000000000', N'Bùi Tấn Phát',         'phat@nhatro.vn',  '0901000003'),
(3, 'cd_an',    '$2a$10$demoHashCD1000000000000000000000000000000000', N'Nguyễn Văn An',        'an@gmail.com',    '0912000001'),
(3, 'cd_binh',  '$2a$10$demoHashCD2000000000000000000000000000000000', N'Trần Thị Bình',        'binh@gmail.com',  '0912000002');

-- 3. KhuTro
INSERT INTO KhuTro (TenKhu, DiaChi, MaQuanLy, SoDienThoai) VALUES
(N'Khu A – Thủ Đức',   N'12 Võ Văn Ngân, TP. Thủ Đức, TP.HCM', 2, '0283800001'),
(N'Khu B – Bình Thạnh', N'45 Điện Biên Phủ, Bình Thạnh, TP.HCM', 3, '0283800002');

-- 4. Phong
INSERT INTO Phong (MaKhu, SoPhong, DienTich, GiaPhong, SucChua, TrangThai, MoTa) VALUES
(1, 'P101', 25.00, 2500000, 2, 'SanSang', N'Có gác lửng, máy lạnh'),
(1, 'P102', 30.00, 3000000, 3, 'SanSang', N'Ban công thoáng, máy nước nóng'),
(2, 'P201', 22.00, 2800000, 2, 'SanSang', N'Gần mặt tiền, nội thất cơ bản'),
(2, 'P202', 28.00, 3200000, 3, 'BaoTri',  N'Đang sửa hệ thống ống nước');

-- 5. CuDan
INSERT INTO CuDan (MaNguoiDung, HoTen, CCCD, NgaySinh, GioiTinh, SoDienThoai, DiaChiThuongTru) VALUES
(4,    N'Nguyễn Văn An', '079099001122', '1999-05-14', N'Nam', '0912000001', N'TP. Biên Hòa, Đồng Nai'),
(5,    N'Trần Thị Bình', '079198003344', '1998-11-20', N'Nữ',  '0912000002', N'TP. Mỹ Tho, Tiền Giang'),
(NULL, N'Lê Minh Cường', '079095005566', '1995-03-08', N'Nam', '0912000003', N'Quận Hải Châu, Đà Nẵng');

-- 6. HopDongThue
INSERT INTO HopDongThue (MaPhong, MaCuDan, SoHopDong, NgayLap, NgayBatDau, NgayKetThuc, GiaThue, TienCoc, TrangThai) VALUES
(2, 1, 'HD-2026-001', '2026-06-25', '2026-07-01', '2027-06-30', 3000000, 3000000, 'HieuLuc'),
(3, 2, 'HD-2026-002', '2026-01-10', '2026-01-15', '2027-01-15', 2800000, 2800000, 'HieuLuc');

-- 7. DichVu
INSERT INTO DichVu (TenDichVu, LoaiDichVu, DonViTinh, DonGia, MoTa) VALUES
(N'Điện sinh hoạt', 'Dien',   N'kWh',   3500,   N'Tính theo công tơ phòng'),
(N'Nước máy',       'Nuoc',   N'm³',    11000,  N'Tính theo đồng hồ nước phòng'),
(N'Internet Wi-Fi', 'CoDinh', N'Tháng', 150000, N'Cáp quang tốc độ cao'),
(N'Gửi xe máy',     'CoDinh', N'Xe',    100000, N'Giữ xe có thẻ từ');

-- 8. DangKyDichVu
INSERT INTO DangKyDichVu (MaHopDong, MaDichVu, NgayBatDau, NgayKetThuc, DonGiaApDung, SoLuong, TrangThai) VALUES
(1, 1, '2026-07-01', NULL, 3500,   1, 'HoatDong'),
(1, 2, '2026-07-01', NULL, 11000,  1, 'HoatDong'),
(1, 3, '2026-07-01', NULL, 150000, 1, 'HoatDong'),
(2, 1, '2026-01-15', NULL, 3500,   1, 'HoatDong'),
(2, 2, '2026-01-15', NULL, 11000,  1, 'HoatDong'),
(2, 4, '2026-01-15', NULL, 100000, 2, 'HoatDong');

-- 9. ChiSoDienNuoc (Tháng 12/2026)
INSERT INTO ChiSoDienNuoc (MaPhong, Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, MaNguoiGhi) VALUES
(2, 12, 2026, 1200, 1260, 100, 107, 2),
(3, 12, 2026, 800,  850,  70,  75,  3);

-- 10. HoaDon (Tháng 12/2026)
INSERT INTO HoaDon (MaHopDong, Thang, Nam, NgayLap, HanThanhToan, TongTien, TrangThai, MaNguoiLap) VALUES
(1, 12, 2026, '2026-12-05', '2026-12-15', 3437000, 'DaPhatHanh', 2),
(2, 12, 2026, '2026-12-05', '2026-12-15', 3230000, 'DaPhatHanh', 3);

-- 11. ChiTietHoaDon (Hóa đơn 1: 3.000.000 + 210.000 + 77.000 + 150.000 = 3.437.000)
INSERT INTO ChiTietHoaDon (MaHoaDon, MaDangKy, MaChiSo, LoaiKhoan, TenKhoan, SoLuong, DonGia) VALUES
(1, NULL, NULL, 'TienPhong', N'Tiền phòng P102 (12/2026)', 1,  3000000),
(1, 1,    1,    'Dien',      N'Điện sinh hoạt (60 kWh)',    60, 3500),
(1, 2,    1,    'Nuoc',      N'Nước máy (7 m³)',            7,  11000),
(1, 3,    NULL, 'DichVu',    N'Internet Wi-Fi',             1,  150000),
-- Hóa đơn 2: 2.800.000 + 175.000 + 55.000 + 200.000 = 3.230.000
(2, NULL, NULL, 'TienPhong', N'Tiền phòng P201 (12/2026)', 1,  2800000),
(2, 4,    2,    'Dien',      N'Điện sinh hoạt (50 kWh)',    50, 3500),
(2, 5,    2,    'Nuoc',      N'Nước máy (5 m³)',            5,  11000),
(2, 6,    NULL, 'DichVu',    N'Gửi xe máy (2 xe)',          2,  100000);

-- 12. ThanhToan (HĐ1 trả trước 2.000.000 còn nợ 1.437.000; HĐ2 trả đủ)
INSERT INTO ThanhToan (MaHoaDon, MaNguoiThu, MaBienLai, SoTien, PhuongThuc, NgayThanhToan, GhiChu) VALUES
(1, 2, 'BL-202612-001', 2000000, 'TienMat',     '2026-12-10 09:30:00', N'Thu đợt 1'),
(2, 3, 'BL-202612-002', 3230000, 'ChuyenKhoan', '2026-12-08 14:15:00', N'VCB FT26342001');

-- 13. SuCoBaoTri
INSERT INTO SuCoBaoTri (MaPhong, MaCuDan, MaNguoiXuLy, TieuDe, MoTa, MucUuTien, TrangThai, NgayHoanTat, ChiPhi) VALUES
(2, 1,    2, N'Rò rỉ vòi nước bồn rửa', N'Nước nhỏ giọt liên tục ở khớp nối', 3, 'DangXuLy', NULL, 0),
(4, NULL, 3, N'Thay đường ống cấp nước', N'Bảo trì định kỳ phòng P202',       2, 'HoanTat', '2026-12-20 16:00:00', 450000);

-- 14. ThongBao
INSERT INTO ThongBao (MaNguoiDang, TieuDe, NoiDung, DoiTuong, MaKhu, MaPhong, NgayBatDau, NgayKetThuc, TrangThai) VALUES
(1, N'Lịch nghỉ Tết Dương lịch 2027', N'BQL thông báo lịch trực bảo vệ dịp lễ.', 'TatCa',  NULL, NULL, '2026-12-28', '2027-01-03', 'DaDang'),
(2, N'Tổng vệ sinh hành lang Khu A',  N'Đề nghị cư dân dọn gọn giày dép trước 8h.', 'KhuTro', 1,    NULL, '2026-12-29', '2026-12-31', 'DaDang');
```

---

## 🏗️ PHẦN 6. KIẾN TRÚC CÔNG NGHỆ & TÍCH HỢP (JAVA + C# + SQL SERVER)

### 6.1. Sơ đồ kiến trúc 3 tầng (3-Tier Architecture – Mermaid)

```mermaid
flowchart TD
    UI["TANG TRINH BAY - C# WinForms (.NET Desktop): Forms, Models DTO, HttpClient + JWT, Export Excel/PDF"]
    API["TANG NGHIEP VU - Java Spring Boot (REST API): Spring Security JWT + RBAC, Controller, Service, Repository"]
    DB["TANG DU LIEU - Microsoft SQL Server: 14 Thuc the chuan hoa, PK/FK/UNIQUE/CHECK, Index, Transaction ACID"]

    UI -->|"HTTPS / JSON / Authorization: Bearer JWT"| API
    API -->|"JDBC / Spring Data JPA / Parameterized SQL"| DB
```

**Nguyên tắc tách tầng:**
- **C# WinForms** chỉ làm nhiệm vụ thu thập dữ liệu nhập, kiểm tra định dạng cơ bản phía client, gửi request HTTP/JSON kèm JWT và hiển thị dữ liệu / xuất báo cáo Excel–PDF. Client **không giữ chuỗi kết nối (connection string)** tới SQL Server.
- **Java Spring Boot** là **Single Source of Truth** cho toàn bộ quy tắc nghiệp vụ, transaction ACID và phân quyền dữ liệu. Điều này bảo đảm nếu về sau mở rộng thêm Web/Mobile App thì logic tính tiền và bảo mật vẫn dùng chung một lõi API.

### 6.2. Bảng phân vai công nghệ

| Thành phần hệ thống | Công nghệ đảm nhiệm | Lý do lựa chọn và trách nhiệm cụ thể |
|---|---|---|
| **RESTful API & Routing** | Java Spring Boot (Spring Web) | Chuẩn hóa giao tiếp JSON qua HTTP (`GET/POST/PUT/PATCH`), tách rời tầng giao diện và cơ sở dữ liệu. |
| **Xác thực & Phân quyền** | Java Spring Security + JWT + BCrypt | Xác thực tập trung, kiểm tra chữ ký token, vai trò (`Admin`/`QuanLy`/`CuDan`) và phạm vi khu trọ (`MaQuanLy`) trên từng request. |
| **Xử lý nghiệp vụ & Transaction** | Java Service (`@Transactional`) | Thực hiện đồng bộ kiểm tra chồng lấn hợp đồng, lập hóa đơn hàng loạt, ghi nhận thanh toán chống vượt dư nợ. |
| **Truy cập CSDL** | Spring Data JPA / JDBC Template | Ánh xạ 14 thực thể, sử dụng truy vấn tham số hóa chống SQL Injection, tối ưu truy vấn báo cáo tổng hợp (`Q01–Q30`). |
| **Ứng dụng Desktop** | C# WinForms | Tối ưu cho nhân viên văn phòng/chủ trọ nhập liệu nhanh (bảng chỉ số điện/nước, hóa đơn hàng loạt, lọc nhiều tiêu chí, xuất báo cáo). |
| **Giao tiếp API từ Client** | C# `HttpClient` + `System.Text.Json` | Gửi request bất đồng bộ (`async/await`), đính kèm `Bearer <JWT>`, xử lý chuẩn mã lỗi HTTP (`400/401/403/404/409`). |
| **Xuất báo cáo tài liệu** | Java tổng hợp số liệu; C# định dạng xuất | Server tính toán số liệu thống kê chuẩn theo quyền; C# kết xuất bảng biểu ra file Excel/PDF phục vụ lưu trữ hoặc gửi cư dân. |
| **Lưu trữ & Truy vấn** | Microsoft SQL Server | Hệ quản trị CSDL quan hệ mạnh về ràng buộc toàn vẹn (`CHECK`, `PERSISTED COMPUTED`), CTE và tổng hợp T-SQL. |

### 6.3. Thiết kế các nhóm REST API dự kiến

| Nhóm API (Base Path) | Endpoint tiêu biểu | Phương thức | Nghiệp vụ xử lý |
|---|---|---|---|
| **Auth & Users** (`/api/auth`, `/api/users`) | `/login`, `/me`, `/users`, `/users/{id}/status` | `POST`, `GET`, `PUT`, `PATCH` | Đăng nhập cấp JWT, quản lý tài khoản & vai trò (`F01–F02`). |
| **Khu trọ & Phòng** (`/api/khu-tro`, `/api/phong`) | `/khu-tro`, `/phong`, `/phong/trong` | `GET`, `POST`, `PUT`, `PATCH` | CRUD khu trọ, phòng, tra cứu phòng trống (`F03–F04`). |
| **Cư dân** (`/api/cu-dan`) | `/cu-dan`, `/cu-dan/{id}/link-account` | `GET`, `POST`, `PUT`, `POST` | Quản lý hồ sơ cư dân, tìm kiếm CCCD/tên, liên kết tài khoản (`F05`). |
| **Hợp đồng & Dịch vụ** (`/api/hop-dong`, `/api/dich-vu`) | `/hop-dong`, `/hop-dong/{id}/gia-han`, `/hop-dong/{id}/thanh-ly`, `/dang-ky-dich-vu` | `GET`, `POST`, `PUT`, `PATCH` | Lập, gia hạn, thanh lý hợp đồng; CRUD dịch vụ & đăng ký dịch vụ (`F06–F10`). |
| **Chỉ số & Hóa đơn** (`/api/chi-so`, `/api/hoa-don`) | `/chi-so/batch`, `/hoa-don/generate-batch`, `/hoa-don/{id}/phat-hanh` | `GET`, `POST`, `PATCH` | Nhập chỉ số tháng, sinh hóa đơn hàng loạt, phát hành hóa đơn (`F11–F13`). |
| **Thanh toán** (`/api/thanh-toan`) | `/thanh-toan`, `/hoa-don/{id}/thanh-toan` | `GET`, `POST` | Ghi nhận thu tiền, cấp biên lai, tra cứu lịch sử thu (`F14`). |
| **Sự cố & Thông báo** (`/api/su-co`, `/api/thong-bao`) | `/su-co`, `/su-co/{id}/xu-ly`, `/thong-bao`, `/thong-bao/hieu-luc` | `GET`, `POST`, `PATCH` | Tiếp nhận/xử lý sự cố, đăng và lọc thông báo (`F15–F17`). |
| **Báo cáo & Dashboard** (`/api/bao-cao`) | `/dashboard`, `/doanh-thu`, `/cong-no`, `/tong-hop-thang` | `GET` | Trả số liệu KPI, biểu đồ 12 tháng và báo cáo tổng hợp (`F18`, `F20`). |

### 6.4. Thiết kế bảo mật và toàn vẹn dữ liệu

1. **Mã hóa mật khẩu & Phiên JWT:**
   - Mật khẩu băm bằng `BCrypt` (work factor chuẩn $\ge 10$) với salt ngẫu nhiên trên mỗi tài khoản; không giải mã ngược và không bao giờ trả `MatKhauHash` trong Response DTO.
   - JWT được ký phía Java Server (HS256/RS256) với thời hạn ngắn; khi request đến, Filter kiểm tra lại `TrangThai` hiện hành của `NguoiDung` và `VaiTro` để thu hồi hiệu lực ngay nếu tài khoản bị khóa.
2. **Kiểm soát truy cập theo phạm vi dữ liệu (Data-Scope Authorization):**
   - `Admin`: Không giới hạn khu trọ.
   - `QuanLy`: Mọi truy vấn ghi/đọc trên `Phong`, `HopDongThue`, `ChiSoDienNuoc`, `HoaDon`, `ThanhToan`, `SuCoBaoTri`, `ThongBao` đều bắt buộc đối chiếu `KhuTro.MaQuanLy = currentUserId`.
   - `CuDan`: Chỉ truy cập bản ghi gắn với `CuDan.MaNguoiDung = currentUserId` và phòng có hợp đồng hiệu lực của mình.
3. **Bảo vệ dữ liệu cá nhân (PII) & An toàn giao tiếp:**
   - Che một phần số `CCCD` và `SoDienThoai` khi hiển thị danh sách tổng hợp; chỉ trả đầy đủ cho tài khoản có quyền xem chi tiết hồ sơ.
   - Giao tiếp giữa WinForms và Spring Boot bắt buộc chạy qua HTTPS; mọi truy vấn SQL dùng Parameterized Query để triệt tiêu SQL Injection.

### 6.5. Cấu trúc tổ chức mã nguồn dự kiến (Design Blueprint)

**Backend Java Spring Boot (`rental-api/`):**
```text
rental-api/
├── pom.xml                               # Khai báo Spring Web, Security, Data JPA, SQL Server Driver, JWT
└── src/main/
    ├── java/vn/nhatro/mis/
    │   ├── config/                       # Cấu hình CORS, Security, Jackson, Timezone (Asia/Ho_Chi_Minh)
    │   ├── security/                     # JwtTokenProvider, JwtAuthFilter, CustomUserDetailsService
    │   ├── entity/                       # 14 lớp @Entity ánh xạ 1-1 với 14 bảng SQL Server
    │   ├── repository/                   # JpaRepository và @Query / NativeQuery cho báo cáo Q01–Q30
    │   ├── dto/                          # Request/Response DTO tách biệt khỏi Entity
    │   ├── service/                      # Logic nghiệp vụ, Transaction, kiểm tra chồng kỳ & phân quyền khu
    │   ├── controller/                   # REST Controllers tiếp nhận request và trả chuẩn HTTP Status
    │   └── exception/                    # GlobalExceptionHandler, BusinessException (400/403/404/409)
    └── resources/
        └── application.yml               # Cấu hình kết nối SQL Server, JPA, JWT secret (biến môi trường)
```

**Client C# WinForms (`RentalMIS.sln`):**
```text
RentalMIS.sln
└── RentalMIS.WinForms/
    ├── Program.cs                        # Điểm khởi chạy ứng dụng và điều hướng Login → Main
    ├── Models/                           # Các lớp DTO ánh xạ JSON từ Java REST API
    ├── Services/                         # ApiClient (HttpClient), AuthSessionService, ExportService (Excel/PDF)
    ├── Forms/                            # Các Form nghiệp vụ theo 12 phân hệ (tương tác API, không nối trực tiếp DB)
    └── Utils/                            # Validate input, định dạng tiền VND, xử lý lỗi API tập trung
```

*(Lưu ý: Cây thư mục trên là kiến trúc thiết kế phục vụ giai đoạn lập trình sau buổi báo cáo thiết kế.)*

### 6.6. Chuyển đổi ER/RR sang Lớp Java & Enum (Project IntelliJ)

Theo yêu cầu thiết kế hướng đối tượng trên IntelliJ IDEA, 14 thực thể và các miền giá trị cố định được ánh xạ thành **Các lớp Enum** và **14 lớp Entity/Model Java** như sau:

#### a) Danh sách Enum chuẩn hóa

| Tên Enum Java | Giá trị hằng (`Enum Constants`) | Bảng / Thuộc tính sử dụng |
|---|---|---|
| `TenVaiTro` | `ADMIN`, `QUAN_LY`, `CU_DAN` | `VaiTro.TenVaiTro` |
| `TrangThaiPhong` | `SAN_SANG`, `BAO_TRI`, `NGUNG` | `Phong.TrangThai` |
| `GioiTinh` | `NAM`, `NU`, `KHAC` | `CuDan.GioiTinh` |
| `TrangThaiHopDong` | `HIEU_LUC`, `THANH_LY`, `HUY` | `HopDongThue.TrangThai` |
| `LoaiDichVu` | `DIEN`, `NUOC`, `CO_DINH` | `DichVu.LoaiDichVu` |
| `TrangThaiDangKy` | `HOAT_DONG`, `HUY` | `DangKyDichVu.TrangThai` |
| `TrangThaiHoaDon` | `NHAP`, `DA_PHAT_HANH` | `HoaDon.TrangThai` |
| `LoaiKhoanThu` | `TIEN_PHONG`, `DIEN`, `NUOC`, `DICH_VU` | `ChiTietHoaDon.LoaiKhoan` |
| `PhuongThucThanhToan` | `TIEN_MAT`, `CHUYEN_KHOAN` | `ThanhToan.PhuongThuc` |
| `MucUuTienSuCo` | `THAP(1)`, `VUA(2)`, `CAO(3)` | `SuCoBaoTri.MucUuTien` |
| `TrangThaiSuCo` | `MOI`, `DANG_XU_LY`, `HOAN_TAT`, `HUY` | `SuCoBaoTri.TrangThai` |
| `DoiTuongThongBao` | `TAT_CA`, `KHU_TRO`, `PHONG` | `ThongBao.DoiTuong` |
| `TrangThaiThongBao` | `NHAP`, `DA_DANG`, `HUY` | `ThongBao.TrangThai` |

#### b) Bảng ánh xạ 14 Quan hệ (RR) sang Lớp Java (`entity`)

| STT | Lớp Java (`vn.nhatro.mis.entity`) | Khóa chính | Thuộc tính tham chiếu đối tượng (`@ManyToOne` / `@OneToOne` / `@OneToMany`) | Thuộc tính mô tả & kiểu Java chính |
|---:|---|---|---|---|
| 1 | `VaiTro` | `Integer maVaiTro` | `List<NguoiDung> danhSachNguoiDung` | `TenVaiTro tenVaiTro`, `String moTa`, `Boolean trangThai`, `LocalDateTime ngayTao`, `LocalDateTime ngayCapNhat` |
| 2 | `NguoiDung` | `Integer maNguoiDung` | `VaiTro vaiTro`, `CuDan cuDan` (`0..1`) | `String tenDangNhap`, `String matKhauHash`, `String hoTen`, `String email`, `String soDienThoai`, `Boolean trangThai`, `LocalDateTime ngayTao` |
| 3 | `KhuTro` | `Integer maKhu` | `NguoiDung quanLy`, `List<Phong> danhSachPhong` | `String tenKhu`, `String diaChi`, `String soDienThoai`, `Boolean trangThai`, `LocalDateTime ngayTao` |
| 4 | `Phong` | `Integer maPhong` | `KhuTro khuTro`, `List<HopDongThue>`, `List<ChiSoDienNuoc>`, `List<SuCoBaoTri>` | `String soPhong`, `BigDecimal dienTich`, `BigDecimal giaPhong`, `Short sucChua`, `TrangThaiPhong trangThai`, `String moTa` |
| 5 | `CuDan` | `Integer maCuDan` | `NguoiDung nguoiDung` (nullable), `List<HopDongThue>` | `String hoTen`, `String cccd`, `LocalDate ngaySinh`, `GioiTinh gioiTinh`, `String soDienThoai`, `String diaChiThuongTru`, `Boolean trangThai`, `LocalDateTime ngayTao` |
| 6 | `HopDongThue` | `Integer maHopDong` | `Phong phong`, `CuDan cuDan`, `List<DangKyDichVu>`, `List<HoaDon>` | `String soHopDong`, `LocalDate ngayLap`, `LocalDate ngayBatDau`, `LocalDate ngayKetThuc`, `BigDecimal giaThue`, `BigDecimal tienCoc`, `TrangThaiHopDong trangThai`, `LocalDate ngayThanhLy`, `String ghiChu` |
| 7 | `DichVu` | `Integer maDichVu` | `List<DangKyDichVu>` | `String tenDichVu`, `LoaiDichVu loaiDichVu`, `String donViTinh`, `BigDecimal donGia`, `Boolean trangThai`, `String moTa` |
| 8 | `DangKyDichVu` | `Integer maDangKy` | `HopDongThue hopDong`, `DichVu dichVu` | `LocalDate ngayBatDau`, `LocalDate ngayKetThuc`, `BigDecimal donGiaApDung`, `Integer soLuong`, `TrangThaiDangKy trangThai` |
| 9 | `ChiSoDienNuoc` | `Integer maChiSo` | `Phong phong`, `NguoiDung nguoiGhi` | `Byte thang`, `Short nam`, `Integer dienCu`, `Integer dienMoi`, `Integer nuocCu`, `Integer nuocMoi`, `LocalDateTime ngayGhi` |
| 10 | `HoaDon` | `Integer maHoaDon` | `HopDongThue hopDong`, `NguoiDung nguoiLap`, `List<ChiTietHoaDon>`, `List<ThanhToan>` | `Byte thang`, `Short nam`, `LocalDate ngayLap`, `LocalDate hanThanhToan`, `BigDecimal tongTien`, `TrangThaiHoaDon trangThai` |
| 11 | `ChiTietHoaDon` | `Integer maChiTiet` | `HoaDon hoaDon`, `DangKyDichVu dangKyDichVu`, `ChiSoDienNuoc chiSoDienNuoc` | `LoaiKhoanThu loaiKhoan`, `String tenKhoan`, `BigDecimal soLuong`, `BigDecimal donGia`, `BigDecimal thanhTien` |
| 12 | `ThanhToan` | `Integer maThanhToan` | `HoaDon hoaDon`, `NguoiDung nguoiThu` | `String maBienLai`, `BigDecimal soTien`, `PhuongThucThanhToan phuongThuc`, `LocalDateTime ngayThanhToan`, `String ghiChu` |
| 13 | `SuCoBaoTri` | `Integer maSuCo` | `Phong phong`, `CuDan cuDan` (nullable), `NguoiDung nguoiXuLy` (nullable) | `String tieuDe`, `String moTa`, `MucUuTienSuCo mucUuTien`, `TrangThaiSuCo trangThai`, `LocalDateTime ngayBao`, `LocalDateTime ngayHoanTat`, `BigDecimal chiPhi` |
| 14 | `ThongBao` | `Integer maThongBao` | `NguoiDung nguoiDang`, `KhuTro khuTro` (nullable), `Phong phong` (nullable) | `String tieuDe`, `String noiDung`, `DoiTuongThongBao doiTuong`, `LocalDate ngayBatDau`, `LocalDate ngayKetThuc`, `TrangThaiThongBao trangThai` |

---

## 📌 PHẦN 7. GHI CHÚ PHẠM VI BÁO CÁO

### 7.1. Giới hạn phạm vi buổi báo cáo (Thứ Ba, 29/12/2026)

1. Buổi báo cáo chỉ nghiệm thu **bản thiết kế Hệ thống Thông tin Quản lý (MIS)**: phân tích bài toán, mô hình 14 thực thể, lược đồ ERD, đặc tả 20 chức năng, kiến trúc 3 tầng (Java Spring Boot + C# WinForms + SQL Server) và **30 câu truy vấn SQL** (mỗi thành viên 10 câu).
2. Toàn bộ cấu trúc thư mục Java/C# và các nhóm API trong Phần 6 mang tính **định hướng thiết kế kỹ thuật**, chưa phải mã nguồn ứng dụng đã hoàn thiện.
3. Các câu SQL trong Phần 5 đã được đối chiếu tĩnh khớp 100% tên bảng, tên cột và kiểu dữ liệu với mô hình 14 thực thể tại Phần 2; ở giai đoạn triển khai tiếp theo, nhóm sẽ tiến hành thực thi kiểm thử hiệu năng với dữ liệu mẫu trên SQL Server.
