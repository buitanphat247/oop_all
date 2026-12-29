# THIẾT KẾ HỆ THỐNG THÔNG TIN QUẢN LÝ (MIS)
# Đề tài: Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ

| Thông tin chung | Chi tiết |
|---|---|
| Tên đề tài | Hệ thống Thông tin Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ (Sports Court & Equipment Rental MIS) |
| Quy mô nhóm | 2 thành viên |
| Thành viên 1 | `25110227` – Đặng Đoàn Minh Khang |
| Thành viên 2 | `25110335` – Ngô Đức Thành |
| Công nghệ Backend | Java – Spring Boot (RESTful API, Spring Security, JPA/JDBC) |
| Công nghệ Client | C# – WinForms (Desktop Application tiêu thụ REST API) |
| Hệ quản trị CSDL | Microsoft SQL Server |
| Ngày báo cáo | Thứ Ba, 29/12/2026 |
| Phạm vi buổi báo cáo | Báo cáo bản thiết kế MIS và 30 câu truy vấn; **không trình bày mã nguồn** |
| Quy mô thiết kế | 14 thực thể chuẩn hóa, 12 phân hệ nghiệp vụ, 20 đặc tả chức năng (`F01–F20`), 30 truy vấn SQL (`Q01–Q30`) |

---

## 📋 PHẦN 1. TỔNG QUAN ĐỀ TÀI & PHÂN TÍCH NGHIỆP VỤ

### 1.1. Bối cảnh và bài toán thực tế

Sự phát triển mạnh mẽ của phong trào Cầu lông và Pickleball kéo theo nhu cầu vận hành chuyên nghiệp tại các cụm sân thể thao cho thuê theo giờ kết hợp dịch vụ cho thuê dụng cụ (vợt, giày, bóng/cầu, phụ kiện). Tuy nhiên, đa số cơ sở quy mô vừa và nhỏ (từ một đến nhiều cụm sân, mỗi cụm gồm nhiều sân Cầu lông và Pickleball) hiện vẫn quản lý bằng sổ ghi tay, bảng tính Excel rời rạc và tin nhắn cá nhân (Zalo, Messenger). Mô hình thủ công này phát sinh nhiều rủi ro nghiêm trọng trong vận hành và ra quyết định quản trị:

1. **Xung đột lịch đặt sân (Double-booking):** Lịch đặt sân ghi nhận rời rạc giữa tin nhắn và sổ quầy dễ khiến hai khách hàng đặt trùng cùng một sân trong khung giờ cao điểm (17h00–22h00), gây mâu thuẫn trực tiếp tại quầy và mất uy tín cơ sở.
2. **Nhầm lẫn bảng giá theo khung giờ, loại sân và ngày trong tuần:** Đơn giá sân Cầu lông và Pickleball khác nhau, đồng thời thay đổi linh hoạt giữa *Giờ thường*, *Giờ vàng* và *Cuối tuần*. Tính tiền thủ công khi khách chơi kéo dài qua nhiều khung giờ rất dễ áp sai đơn giá hoặc thiếu nhất quán giữa các ca trực.
3. **Thất thoát và khó kiểm soát tồn kho dụng cụ cho thuê:** Khi khách thuê vợt, giày hoặc bóng kèm theo lượt đặt sân, việc thiếu theo dõi theo thời gian thực giữa tổng số lượng (`SoLuongTong`) và số lượng khả dụng (`SoLuongKhaDung`) dễ dẫn đến giao quá số lượng còn lại, quên thu hồi dụng cụ khi khách check-out hoặc không quy được khoản bồi thường khi làm hư hỏng/mất.
4. **Khó đối soát tiền cọc, công nợ và thanh toán nhiều đợt:** Khách đặt sân thường chuyển khoản đặt cọc trước một phần và tất toán phần còn lại (tiền sân + tiền thuê dụng cụ + phụ thu/bồi thường) sau khi chơi xong qua nhiều phương thức (Tiền mặt, Chuyển khoản, Ví điện tử). Việc ghi chép rời rạc khiến chủ sân khó đối chiếu doanh thu thực thu và danh sách hóa đơn còn dư nợ.
5. **Thiếu số liệu tổng hợp phục vụ quản trị (MIS):** Chủ hệ thống mất nhiều thời gian tổng hợp hiệu suất khai thác theo cụm sân/loại sân, doanh thu thực thu 12 tháng, cơ cấu doanh thu giữa tiền sân với cho thuê dụng cụ và chi phí bảo trì sân/dụng cụ để ra quyết định đầu tư mặt sân mới hoặc điều chỉnh bảng giá giờ vàng.

Hệ thống **MIS Quản lý Cụm Sân Thể thao & Cho thuê Dụng cụ** được thiết kế nhằm tập trung hóa toàn bộ dữ liệu trên **SQL Server**, chuẩn hóa quy tắc chống trùng lịch, tính giá khung giờ, xuất/nhập kho dụng cụ và kiểm soát truy cập tại tầng **Java Spring Boot REST API**, đồng thời cung cấp ứng dụng **C# WinForms** phục vụ điều phối lịch sân tại quầy, thu ngân và báo cáo quản trị.

### 1.2. Mục tiêu hệ thống

- **Số hóa trọn vẹn vòng đời đặt sân & cho thuê dụng cụ:** Quản lý liên thông từ khai báo cụm sân, sân thể thao, bảng giá khung giờ, tiếp nhận đặt sân (chặn trùng giờ tuyệt đối), giao dụng cụ thuê, check-in/check-out, thu hồi dụng cụ, lập và phát hành hóa đơn cho đến thanh toán nhiều đợt.
- **Chuẩn hóa cơ chế tính phí và lưu vết lịch sử (Snapshot):** Đảm bảo tiền sân chốt trên `DatSan`, đơn giá thuê chốt trên `ThueDungCu` và từng dòng `ChiTietHoaDon` giữ nguyên giá trị tại thời điểm giao dịch, không bị biến dạng khi bảng giá `KhungGioGia` hay `DungCu.DonGiaThue` thay đổi về sau.
- **Kiểm soát tồn kho dụng cụ chính xác theo thời gian thực:** Tự động trừ `SoLuongKhaDung` khi xuất giao khách (`DangThue`), hoàn kho khi nhận lại nguyên vẹn (`DaTra`) và giữ nguyên kho kèm phát sinh dòng bồi thường khi khách làm hỏng/mất (`HuHong`).
- **Quản trị tài chính – tiền cọc – công nợ minh bạch:** Phân biệt rõ *doanh thu thực thu* (từ `ThanhToan`), *giá trị hóa đơn phát hành* (từ `HoaDon`) và *tiền cọc giữ sân* (trên `DatSan`); hỗ trợ thanh toán từng phần và xuất biên lai có mã duy nhất.
- **Đảm bảo bảo mật và phân quyền đa lớp (RBAC + Data Scope):** Tách biệt quyền hạn giữa `Admin`, `QuanLy` và `KhachHang`; ràng buộc phạm vi dữ liệu theo cụm sân phụ trách (`CumSan.MaQuanLy`) và hồ sơ cá nhân (`KhachHang.MaNguoiDung`) ngay tại tầng API.

### 1.3. Đối tượng sử dụng và ma trận phân quyền

Hệ thống phục vụ **3 nhóm vai trò** chuẩn hóa trong bảng `VaiTro`:

| Vai trò (`TenVaiTro`) | Mô tả đối tượng | Phạm vi dữ liệu được phép | Quyền hạn nghiệp vụ chính |
|---|---|---|---|
| **Admin** (Chủ chuỗi sân / Quản trị viên) | Chủ sở hữu hệ thống cụm sân hoặc quản trị viên hệ thống | Toàn bộ các cụm sân, sân thể thao, bảng giá, kho dụng cụ, khách hàng, tài khoản và báo cáo tổng hợp toàn hệ thống | Quản trị tài khoản và vai trò; CRUD toàn bộ danh mục (`CumSan`, `KhungGioGia`, `DungCu`); phân công `MaQuanLy` cho từng cụm; xem/can thiệp mọi nghiệp vụ và xuất báo cáo tổng hợp toàn hệ thống. |
| **QuanLy** (Nhân viên / Quản lý cụm sân) | Nhân sự điều phối quầy hoặc quản lý được giao vận hành một/nhiều cụm sân | Chỉ các sân, đặt sân, kho dụng cụ, lượt thuê, hóa đơn, thanh toán, bảo trì và thông báo thuộc cụm có `CumSan.MaQuanLy = currentUserId` | Quản lý sân và kho dụng cụ thuộc cụm phụ trách; quản lý hồ sơ khách hàng; xác nhận đặt sân, check-in/check-out; giao và nhận hoàn trả dụng cụ; lập và phát hành hóa đơn; thu tiền và cấp biên lai; lập/xử lý phiếu bảo trì; đăng thông báo phạm vi cụm/khách hàng thuộc quyền; xem báo cáo cụm phụ trách. |
| **KhachHang** (Người chơi / Thành viên) | Khách hàng có tài khoản đăng nhập liên kết (`KhachHang.MaNguoiDung`) | Chỉ dữ liệu gắn với `MaKhachHang` của chính mình (phiếu đặt sân, dụng cụ thuê, hóa đơn, lịch sử thanh toán); thông báo `TatCa` hoặc đúng cụm/khách hàng | Tra cứu sân trống theo ngày và khung giờ; gửi yêu cầu đặt sân (`ChoXacNhan`) và hủy lịch trước giờ chơi theo quy định; xem lịch sử thuê dụng cụ, hóa đơn `DaPhatHanh`, công nợ và biên lai của mình; xem thông báo còn hiệu lực. |

> **Nguyên tắc phân quyền bắt buộc:** Mọi kiểm tra vai trò và phạm vi sở hữu dữ liệu phải được thực thi ở tầng **Java Spring Boot API** thông qua JWT và Service Guard trước khi truy xuất SQL Server; ứng dụng C# WinForms chỉ ẩn/khóa thao tác theo quyền để hỗ trợ trải nghiệm, không thay thế kiểm soát bảo mật phía máy chủ.

### 1.4. Phạm vi chức năng – 12 phân hệ chính

| STT | Phân hệ | Thực thể liên quan | Mô tả chi tiết phạm vi nghiệp vụ |
|---:|---|---|---|
| 01 | **Đăng nhập & Phân quyền** | `VaiTro`, `NguoiDung` | Xác thực tên đăng nhập/mật khẩu qua BCrypt, cấp phát JWT token có thời hạn, kiểm tra trạng thái hoạt động tài khoản/vai trò, cấp/thu hồi tài khoản cho quản lý và khách hàng. |
| 02 | **Quản lý Cụm sân** | `CumSan`, `NguoiDung` | Khai báo danh mục cụm sân, địa chỉ, hotline, khung giờ mở/đóng cửa (`GioMoCua`, `GioDongCua`), gán người phụ trách (`MaQuanLy`) và bật/tắt trạng thái khai thác. |
| 03 | **Quản lý Sân thể thao** | `SanTheThao`, `CumSan`, `DatSan` | Quản lý mã số sân duy nhất trong từng cụm (`CL-01`, `PB-01`), loại sân (`CauLong`, `Pickleball`), giá tham chiếu cơ bản và trạng thái vận hành (`SanSang`, `BaoTri`, `Ngung`). |
| 04 | **Cấu hình Khung giờ giá** | `KhungGioGia`, `CumSan` | Thiết lập bảng giá linh hoạt theo cụm sân, loại sân, loại ngày (`NgayThuong`, `CuoiTuan`) và khung giờ (`GioBatDau`–`GioKetThuc`); kiểm tra không chồng khung giờ cùng nhóm. |
| 05 | **Quản lý Khách hàng** | `KhachHang`, `NguoiDung` | Lưu trữ hồ sơ người chơi (họ tên, SĐT duy nhất, CCCD tùy chọn, giới tính, hạng thành viên `Thuong`/`VIP`), liên kết 1:1 tùy chọn với tài khoản `NguoiDung`. |
| 06 | **Đặt sân & Điều phối lịch** | `DatSan`, `SanTheThao`, `KhachHang`, `KhungGioGia` | Tra cứu sân trống theo ngày/giờ, lập phiếu đặt sân (chặn trùng giờ tuyệt đối), tính tiền sân theo khung giờ, quản lý tiền cọc và chuyển trạng thái `ChoXacNhan → DaXacNhan → DangChoi → HoanThanh / Huy`. |
| 07 | **Quản lý Kho Dụng cụ** | `DungCu`, `CumSan` | Quản lý danh mục vợt Cầu lông, vợt Pickleball, giày, bóng/cầu, phụ kiện theo từng cụm sân; theo dõi `SoLuongTong`, `SoLuongKhaDung`, `DonGiaThue` và `GiaBoiThuong`. |
| 08 | **Cho thuê & Hoàn trả Dụng cụ** | `ThueDungCu`, `DatSan`, `DungCu` | Gắn dụng cụ thuê theo phiếu đặt sân, kiểm tra và trừ `SoLuongKhaDung` khi giao khách, ghi nhận hoàn trả nguyên vẹn (`DaTra` – cộng lại kho) hoặc hư hỏng/mất (`HuHong` – phát sinh bồi thường). |
| 09 | **Lập & Quản lý Hóa đơn** | `HoaDon`, `ChiTietHoaDon`, `DatSan`, `ThueDungCu` | Tổng hợp tiền sân + tiền thuê dụng cụ + bồi thường hư hỏng + phụ thu vào hóa đơn gắn 1:1 với phiếu đặt sân; kiểm tra khớp tổng chi tiết trước khi phát hành (`DaPhatHanh`) và khóa chỉnh sửa. |
| 10 | **Thanh toán & Công nợ** | `ThanhToan`, `HoaDon`, `NguoiDung` | Ghi nhận một hoặc nhiều lần thanh toán (`TienMat`, `ChuyenKhoan`, `ViDienTu`), sinh mã biên lai duy nhất (`MaBienLai`), chặn thu vượt dư nợ và tự động đối soát công nợ còn lại / quá hạn. |
| 11 | **Bảo trì Sân & Dụng cụ** | `BaoTriSan`, `SanTheThao`, `DungCu`, `NguoiDung` | Tiếp nhận phiếu sự cố bảo trì cho sân (rách lưới, bong thảm, hỏng đèn) hoặc dụng cụ (gãy vợt, rách giày), phân loại ưu tiên (`1-Thấp`, `2-Vừa`, `3-Cao`), phân công xử lý và ghi nhận chi phí bảo trì thực tế. |
| 12 | **Thông báo & Báo cáo MIS** | `ThongBao`, `CumSan`, `KhachHang`, và các bảng nghiệp vụ | Phát hành thông báo ưu đãi/bảo trì theo 3 phạm vi (`TatCa`, `CumSan`, `KhachHang`); tổng hợp báo cáo MIS về hiệu suất đặt sân, doanh thu thực thu 12 tháng, cơ cấu khoản thu, công nợ cuối kỳ và chi phí bảo trì. |

### 1.5. Quy ước và luật nghiệp vụ cốt lõi

Để hệ thống vận hành nhất quán và không mâu thuẫn dữ liệu giữa các bảng, các luật nghiệp vụ sau được áp dụng xuyên suốt:

1. **Quy tắc chống trùng lịch đặt sân (No-Overlap Rule):**
   - Tại bất kỳ thời điểm nào trên cùng một `MaSan` và cùng `NgayDat`, không được phép tồn tại hai phiếu `DatSan` có `TrangThai <> 'Huy'` mà khoảng thời gian `[GioBatDau, GioKetThuc)` giao nhau:
     $$\text{A.GioBatDau} < \text{B.GioKetThuc} \quad \land \quad \text{A.GioKetThuc} > \text{B.GioBatDau}$$
   - Khoảng đặt phải nằm trong khung giờ mở/đóng cửa của cụm sân (`CumSan.GioMoCua <= GioBatDau` và `GioKetThuc <= CumSan.GioDongCua`), có thời lượng tối thiểu 60 phút, và sân phải ở trạng thái `SanSang` thuộc cụm đang hoạt động (`CumSan.TrangThai = 1`).
2. **Quy tắc tính tiền sân theo khung giờ & lưu Snapshot:**
   - Khi tạo `DatSan`, hệ thống xác định `LoaiNgay` (`CuoiTuan` nếu Thứ 7/Chủ nhật; ngược lại `NgayThuong`), chia khoảng `[GioBatDau, GioKetThuc)` theo các đoạn giao với `KhungGioGia` đang kích hoạt của cụm và loại sân tương ứng. Nếu một khung giờ chưa có cấu hình riêng trong `KhungGioGia`, hệ thống dùng đơn giá tham chiếu `SanTheThao.GiaCoBan`.
   - Công thức tiền sân dự kiến:
     $$\text{TienSan} = \sum_{i} \text{ROUND}\left(\frac{\text{SoPhutTrongKhung}_i}{60.0} \times \text{DonGiaGio}_i,\; 0\right)$$
   - Giá trị này được lưu snapshot vào `DatSan.TienSan`. Mọi thay đổi giá trên `KhungGioGia` về sau không làm thay đổi các phiếu đã đặt trước đó.
3. **Quy tắc xuất/nhập kho dụng cụ & bồi thường:**
   - Trong cùng transaction tạo `ThueDungCu` (`TrangThai = 'DangThue'`), hệ thống khóa dòng `DungCu`, kiểm tra `SoLuong <= DungCu.SoLuongKhaDung`, đồng thời trừ `SoLuongKhaDung = SoLuongKhaDung - SoLuong` và chốt `DonGiaApDung = DungCu.DonGiaThue`.
   - Khi khách trả dụng cụ nguyên vẹn (`DaTra`), cộng trả lại `SoLuongKhaDung = SoLuongKhaDung + SoLuong` (đảm bảo không vượt `SoLuongTong`).
   - Khi khách làm hư hỏng hoặc mất (`HuHong`), **không** cộng lại vào `SoLuongKhaDung` và tự động sinh dòng `BoiThuongHuHong` trên `ChiTietHoaDon` với đơn giá `DungCu.GiaBoiThuong`.
4. **Đơn vị tiền tệ, Tiền cọc, Doanh thu thực thu & Công nợ:**
   - Toàn bộ giá trị tiền tệ dùng đơn vị VND, kiểu `DECIMAL(18,0)`, làm tròn đến hàng đồng (`ROUND(..., 0)`), tuyệt đối không dùng kiểu số thực dấu phẩy động (`FLOAT`/`REAL`).
   - Công thức từng dòng chi tiết trên `ChiTietHoaDon`:
     - Tiền sân (`TienSan`): $\text{ThanhTien} = \text{ROUND}(\text{SoGio} \times \text{DonGia}, 0)$ (hoặc $1 \times \text{DatSan.TienSan}$ nếu lượt chơi giao qua nhiều mức giá giờ).
     - Thuê dụng cụ (`ThueDungCu`): $\text{ThanhTien} = \text{ThueDungCu.SoLuong} \times \text{ThueDungCu.DonGiaApDung}$.
     - Bồi thường hư hỏng (`BoiThuongHuHong`): $\text{ThanhTien} = \text{SoLuongHuHong} \times \text{DungCu.GiaBoiThuong}$.
     - Phụ thu khác (`PhuThu` – thêm giờ, cầu/nước phụ trội): $\text{ThanhTien} = \text{SoLuong} \times \text{DonGia}$.
   - **Phân biệt Tiền cọc – Doanh thu – Công nợ:**
     - `DatSan.TienCoc` ghi nhận số tiền cọc giữ sân cam kết khi đặt. Khi `HoaDon` của lượt đặt đó được lập (`TongTien =` tổng tiền sân + dụng cụ + bồi thường/phụ thu), khoản tiền cọc khách đã nộp thực tế được ghi nhận/đối trừ như giao dịch `ThanhToan` đầu tiên của hóa đơn; lúc check-out khách chỉ thanh toán phần dư nợ còn lại (`ConNo = TongTien - DaThu`).
     - **Doanh thu trong báo cáo MIS** được ghi nhận theo **thực thu** (`SUM(ThanhToan.SoTien)` thuộc các hóa đơn `DaPhatHanh` trong kỳ báo cáo), bảo đảm tiền cọc đã thu không bị tính trùng hai lần và cũng không bị bỏ sót.
     - **Công nợ cuối kỳ** tại mốc `DenNgay` bằng tổng `TongTien` các hóa đơn `DaPhatHanh` lập trước `DenNgay` trừ tổng `SoTien` đã thanh toán trước `DenNgay`.
5. **Trạng thái suy diễn vs Trạng thái lưu trữ:**
   - Các trạng thái phụ thuộc mốc thời gian hiện tại như *Sân đang có khách / Sân trống trong khung giờ*, *Hóa đơn Chưa trả / Trả một phần / Đã thanh toán / Quá hạn* được **suy diễn động** bằng truy vấn tại thời điểm xét (`@Ngay`, `@GioBatDau`, `@GioKetThuc`), không lưu cứng dư thừa vào bảng.

---

## 🗃️ PHẦN 2. THIẾT KẾ CƠ SỞ DỮ LIỆU – ĐẶC TẢ 14 THỰC THỂ

### 2.1. Quy ước thiết kế lược đồ SQL Server

- **Số lượng thực thể:** Cố định **đúng 14 thực thể**, không tạo thêm bảng phụ ngoài phạm vi.
- **Định danh & đặt tên:** Tên bảng và tên cột viết tiếng Việt không dấu theo quy ước `PascalCase`. Mọi bảng đều dùng khóa chính tự tăng `INT IDENTITY(1,1)`.
- **Kiểu dữ liệu chuẩn hóa:**
  - Chuỗi hiển thị tiếng Việt có dấu dùng `NVARCHAR(...)`.
  - Mã định danh nghiệp vụ, tên đăng nhập, số điện thoại, số CCCD, mã trạng thái dùng `VARCHAR(...)` để tối ưu lưu trữ và chỉ mục.
  - Tiền tệ dùng `DECIMAL(18,0)`; số giờ hoặc số lượng tính tiền dùng `DECIMAL(10,2)`.
  - Khung giờ dùng `TIME(0)`; ngày nghiệp vụ dùng `DATE`; dấu thời gian dùng `DATETIME2(0)` theo múi giờ Việt Nam (`UTC+7`).
- **Chiến lược xóa và toàn vẹn:** Toàn bộ khóa ngoại (`FK`) mặc định dùng `ON DELETE NO ACTION`. Hệ thống ưu tiên **ngừng hoạt động / hủy** (`TrangThai = 0` hoặc `'Huy'`) thay cho xóa vật lý nếu bản ghi đã phát sinh giao dịch liên kết.

### 2.2. Thực thể 1: `VaiTro` – Vai trò người dùng

Lưu danh mục các nhóm quyền trong hệ thống (`Admin`, `QuanLy`, `KhachHang`).

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaVaiTro` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất vai trò |
| `TenVaiTro` | `VARCHAR(20)` | `NOT NULL, UNIQUE, CHECK (TenVaiTro IN ('Admin','QuanLy','KhachHang'))` | Mã vai trò chuẩn hóa cho phân quyền RBAC |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Diễn giải phạm vi quyền hạn của vai trò |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang kích hoạt; `0`: Tạm khóa vai trò |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm khởi tạo bản ghi |
| `NgayCapNhat` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm cập nhật gần nhất |

### 2.3. Thực thể 2: `NguoiDung` – Tài khoản hệ thống

Lưu thông tin xác thực và danh tính tài khoản đăng nhập cho quản trị viên, quản lý cụm sân và khách hàng.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaNguoiDung` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất tài khoản |
| `MaVaiTro` | `INT` | `FK → VaiTro(MaVaiTro), NOT NULL` | Vai trò được gán cho tài khoản |
| `TenDangNhap` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | Tên đăng nhập duy nhất toàn hệ thống |
| `MatKhauHash` | `VARCHAR(100)` | `NOT NULL` | Chuỗi băm BCrypt có salt; không lưu mật khẩu thô |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên hiển thị trên giao diện và biên lai |
| `Email` | `VARCHAR(254)` | `NULL` | Địa chỉ email liên hệ |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Số điện thoại liên hệ của tài khoản |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Hoạt động; `0`: Bị khóa đăng nhập |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm tạo tài khoản |

### 2.4. Thực thể 3: `CumSan` – Cụm sân thể thao

Quản lý thông tin các cơ sở/cụm sân, khung giờ vận hành và nhân sự chịu trách nhiệm quản lý.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaCum` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất cụm sân |
| `TenCum` | `NVARCHAR(100)` | `NOT NULL, UNIQUE` | Tên gọi phân biệt của cụm sân |
| `DiaChi` | `NVARCHAR(250)` | `NOT NULL` | Địa chỉ vật lý của cụm sân |
| `MaQuanLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người phụ trách quản lý cụm (kiểm tra vai trò `QuanLy`/`Admin` ở API) |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Số hotline đặt sân của cụm |
| `GioMoCua` | `TIME(0)` | `NOT NULL, DEFAULT '05:00:00'` | Giờ mở cửa phục vụ hàng ngày |
| `GioDongCua` | `TIME(0)` | `NOT NULL, DEFAULT '23:00:00', CHECK (GioDongCua > GioMoCua)` | Giờ đóng cửa hàng ngày |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang khai thác; `0`: Ngừng khai thác |

### 2.5. Thực thể 4: `SanTheThao` – Sân trong cụm

Lưu danh sách từng sân Cầu lông và Pickleball thuộc một cụm sân cùng trạng thái vận hành.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaSan` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất của sân |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân chứa sân này |
| `MaSoSan` | `VARCHAR(20)` | `NOT NULL, UNIQUE (MaCum, MaSoSan)` | Mã hiệu sân (ví dụ: `CL-01`, `PB-01`; duy nhất trong một cụm) |
| `LoaiSan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiSan IN ('CauLong','Pickleball'))` | Phân loại môn thể thao của sân |
| `GiaCoBan` | `DECIMAL(18,0)` | `NOT NULL, CHECK (GiaCoBan >= 0)` | Giá thuê tham chiếu theo giờ (VND) khi không rơi vào khung giờ riêng |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'SanSang', CHECK (TrangThai IN ('SanSang','BaoTri','Ngung'))` | Trạng thái vận hành vật lý của sân |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Ghi chú loại thảm/sàn, mái che, hệ thống đèn |

> **Ghi chú nghiệp vụ:** Tình trạng *Sân trống / Đang có khách* theo khung giờ không lưu cứng trong `SanTheThao.TrangThai` mà được suy diễn động từ bảng `DatSan`.

### 2.6. Thực thể 5: `KhachHang` – Khách hàng / Người chơi

Lưu hồ sơ người chơi đặt sân và thuê dụng cụ; có thể liên kết tùy chọn với một tài khoản đăng nhập.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaKhachHang` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất hồ sơ khách hàng |
| `MaNguoiDung` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL, UNIQUE WHERE MaNguoiDung IS NOT NULL` | Tài khoản đăng nhập của khách hàng (Filtered Unique Index cho phép nhiều giá trị `NULL` cho khách vãng lai) |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên khách hàng |
| `SoDienThoai` | `VARCHAR(15)` | `NOT NULL, UNIQUE` | Số điện thoại liên hệ chính (duy nhất) |
| `CCCD` | `VARCHAR(12)` | `NULL` | Số CCCD (dùng xác minh khi thuê vợt cao cấp hoặc khách VIP) |
| `GioiTinh` | `NVARCHAR(10)` | `NOT NULL, DEFAULT N'Nam', CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác'))` | Giới tính phục vụ thống kê khách hàng |
| `HangThanhVien` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'Thuong', CHECK (HangThanhVien IN ('Thuong','VIP'))` | Hạng thành viên để áp dụng chính sách ưu đãi |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Hồ sơ đang theo dõi; `0`: Ngừng theo dõi |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Ngày lập hồ sơ khách hàng |

### 2.7. Thực thể 6: `KhungGioGia` – Cấu hình bảng giá theo khung giờ

Quản lý bảng giá thuê sân linh hoạt theo cụm sân, loại sân, loại ngày và khung giờ trong ngày.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaKhungGio` | `INT` | `PK, IDENTITY(1,1)` | Định danh cấu hình khung giờ giá |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân áp dụng |
| `LoaiSan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiSan IN ('CauLong','Pickleball'))` | Loại sân áp dụng (`CauLong` hoặc `Pickleball`) |
| `LoaiNgay` | `VARCHAR(15)` | `NOT NULL, CHECK (LoaiNgay IN ('NgayThuong','CuoiTuan'))` | Áp dụng cho Thứ 2–Thứ 6 (`NgayThuong`) hay Thứ 7–CN (`CuoiTuan`) |
| `TenKhungGio` | `NVARCHAR(60)` | `NOT NULL` | Tên khung giờ (ví dụ: *Giờ thường*, *Giờ vàng*, *Đêm muộn*) |
| `GioBatDau` | `TIME(0)` | `NOT NULL` | Thời điểm bắt đầu áp dụng đơn giá |
| `GioKetThuc` | `TIME(0)` | `NOT NULL, CHECK (GioKetThuc > GioBatDau)` | Thời điểm kết thúc áp dụng đơn giá |
| `DonGiaGio` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaGio >= 0)` | Đơn giá mỗi giờ trong khung này (VND) |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang áp dụng; `0`: Ngừng áp dụng |

> **Ràng buộc nghiệp vụ:** Tầng Service kiểm tra khi thêm/sửa `KhungGioGia` đang bật (`TrangThai = 1`) không được trùng hoặc chồng chéo khoảng `[GioBatDau, GioKetThuc)` trên cùng bộ `(MaCum, LoaiSan, LoaiNgay)`.

### 2.8. Thực thể 7: `DatSan` – Phiếu đặt sân

Ghi nhận thông tin đặt sân theo ngày và khung giờ, chốt tiền sân tại lúc đặt và quản lý vòng đời lượt chơi.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDatSan` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất phiếu đặt sân |
| `MaSan` | `INT` | `FK → SanTheThao(MaSan), NOT NULL` | Sân được đặt |
| `MaKhachHang` | `INT` | `FK → KhachHang(MaKhachHang), NOT NULL` | Khách hàng đặt sân |
| `MaNguoiTao` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân viên trực quầy tạo hộ hoặc tài khoản khách tự đặt |
| `MaPhieuDat` | `VARCHAR(30)` | `NOT NULL, UNIQUE` | Mã phiếu hiển thị trên chứng từ (ví dụ: `DS-202612-001`) |
| `NgayDat` | `DATE` | `NOT NULL` | Ngày chơi sân |
| `GioBatDau` | `TIME(0)` | `NOT NULL` | Giờ bắt đầu sử dụng sân |
| `GioKetThuc` | `TIME(0)` | `NOT NULL, CHECK (GioKetThuc > GioBatDau)` | Giờ kết thúc sử dụng sân |
| `TienSan` | `DECIMAL(18,0)` | `NOT NULL, CHECK (TienSan >= 0)` | Tiền sân chốt tại thời điểm đặt (Snapshot VND) |
| `TienCoc` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TienCoc >= 0)` | Số tiền đặt cọc giữ sân cam kết (VND) |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'ChoXacNhan', CHECK (TrangThai IN ('ChoXacNhan','DaXacNhan','DangChoi','HoanThanh','Huy'))` | Trạng thái vòng đời phiếu đặt sân |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm tạo phiếu đặt sân |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Ghi chú yêu cầu thêm hoặc lý do hủy |

### 2.9. Thực thể 8: `DungCu` – Danh mục dụng cụ cho thuê

Quản lý kho dụng cụ cho thuê tại từng cụm sân, số lượng tổng, số lượng khả dụng và mức giá thuê/bồi thường.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDungCu` | `INT` | `PK, IDENTITY(1,1)` | Định danh dụng cụ |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân quản lý kho dụng cụ này |
| `TenDungCu` | `NVARCHAR(100)` | `NOT NULL, UNIQUE (MaCum, TenDungCu)` | Tên dụng cụ (duy nhất trong phạm vi một cụm sân) |
| `LoaiDungCu` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiDungCu IN ('VotCauLong','VotPickleball','Giay','BongCau','PhuKien'))` | Phân loại dụng cụ thể thao |
| `SoLuongTong` | `INT` | `NOT NULL, CHECK (SoLuongTong >= 0)` | Tổng số lượng tài sản thuộc cụm |
| `SoLuongKhaDung` | `INT` | `NOT NULL, CHECK (SoLuongKhaDung >= 0), CHECK (SoLuongKhaDung <= SoLuongTong)` | Số lượng hiện còn sẵn sàng cho thuê trong kho |
| `DonGiaThue` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaThue >= 0)` | Đơn giá thuê mặc định mỗi lượt chơi (VND) |
| `GiaBoiThuong` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (GiaBoiThuong >= 0)` | Đơn giá bồi thường nếu khách làm hư hỏng/mất (VND) |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Cho phép thuê; `0`: Ngừng cho thuê |

### 2.10. Thực thể 9: `ThueDungCu` – Chi tiết thuê dụng cụ theo lượt đặt sân

Bảng liên kết giải quyết quan hệ `N:N` giữa `DatSan` và `DungCu`, lưu số lượng, đơn giá chốt và trạng thái giao/nhận.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThue` | `INT` | `PK, IDENTITY(1,1)` | Định danh lượt thuê dụng cụ |
| `MaDatSan` | `INT` | `FK → DatSan(MaDatSan), NOT NULL` | Phiếu đặt sân gắn kèm lượt thuê |
| `MaDungCu` | `INT` | `FK → DungCu(MaDungCu), NOT NULL` | Dụng cụ được khách thuê |
| `SoLuong` | `INT` | `NOT NULL, CHECK (SoLuong > 0)` | Số lượng dụng cụ xuất thuê |
| `DonGiaApDung` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaApDung >= 0)` | Đơn giá thuê chốt tại thời điểm xuất giao (Snapshot VND) |
| `ThoiGianGiao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm xuất kho giao cho khách |
| `ThoiGianTra` | `DATETIME2(0)` | `NULL, CHECK (ThoiGianTra IS NULL OR ThoiGianTra >= ThoiGianGiao)` | Thời điểm nhận lại dụng cụ từ khách |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'DangThue', CHECK (TrangThai IN ('DangThue','DaTra','HuHong','Huy'))` | Trạng thái hoàn trả dụng cụ |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Ghi chú tình trạng thực tế khi giao/nhận |

### 2.11. Thực thể 10: `HoaDon` – Hóa đơn thanh toán

Lưu thông tin tổng hợp chứng từ phải thu gắn 1:1 với một phiếu đặt sân.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaHoaDon` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất hóa đơn |
| `MaDatSan` | `INT` | `FK → DatSan(MaDatSan), NOT NULL, UNIQUE` | Phiếu đặt sân phát sinh hóa đơn (tối đa 1 hóa đơn/phiếu) |
| `MaNguoiLap` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân sự lập/phát hành hóa đơn |
| `NgayLap` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm lập nháp; chốt thành ngày phát hành chính thức khi chuyển `DaPhatHanh` |
| `HanThanhToan` | `DATE` | `NOT NULL, CHECK (HanThanhToan >= CAST(NgayLap AS DATE))` | Ngày đến hạn phải tất toán hóa đơn |
| `TongTien` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TongTien >= 0)` | Tổng tiền phải thu bằng tổng `ThanhTien` các dòng chi tiết |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaPhatHanh'))` | `Nhap`: Đang kiểm tra; `DaPhatHanh`: Đã khóa nội dung và cho phép thu tiền |

### 2.12. Thực thể 11: `ChiTietHoaDon` – Dòng chi tiết hóa đơn

Phân rã chi tiết từng khoản thu trong một hóa đơn, lưu snapshot tên khoản và đơn giá tại thời điểm tính phí.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaChiTiet` | `INT` | `PK, IDENTITY(1,1)` | Định danh dòng chi tiết |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn cha |
| `MaThue` | `INT` | `FK → ThueDungCu(MaThue), NULL` | Tham chiếu lượt thuê dụng cụ (`NULL` với `TienSan` hoặc `PhuThu`) |
| `LoaiKhoan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiKhoan IN ('TienSan','ThueDungCu','BoiThuongHuHong','PhuThu'))` | Phân loại khoản thu |
| `TenKhoan` | `NVARCHAR(120)` | `NOT NULL` | Tên khoản thu lưu snapshot (ví dụ: *Tiền sân CL-01 (18h–20h)*) |
| `SoLuong` | `DECIMAL(10,2)` | `NOT NULL, CHECK (SoLuong >= 0)` | Số giờ chơi hoặc số lượng dụng cụ/phụ thu |
| `DonGia` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGia >= 0)` | Đơn giá áp dụng tại thời điểm tính phí (VND) |
| `ThanhTien` | `DECIMAL(18,0)` | `COMPUTED PERSISTED: CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0))` | Cột tính toán tự động và lưu trữ vật lý trên SQL Server |

### 2.13. Thực thể 12: `ThanhToan` – Ghi nhận thanh toán

Lưu lịch sử các giao dịch thực thu cho từng hóa đơn đã phát hành, hỗ trợ thanh toán một phần hoặc nhiều đợt.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThanhToan` | `INT` | `PK, IDENTITY(1,1)` | Định danh giao dịch thanh toán |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn được thanh toán (phải ở trạng thái `DaPhatHanh`) |
| `MaNguoiThu` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Quản lý/Admin xác nhận thu tiền |
| `MaBienLai` | `VARCHAR(40)` | `NOT NULL, UNIQUE` | Số biên lai duy nhất chống ghi nhận trùng |
| `SoTien` | `DECIMAL(18,0)` | `NOT NULL, CHECK (SoTien > 0)` | Số tiền thực thu trong giao dịch (VND) |
| `PhuongThuc` | `VARCHAR(20)` | `NOT NULL, CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan','ViDienTu'))` | Hình thức thanh toán |
| `NgayThanhToan` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm ghi nhận giao dịch thu |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Mã giao dịch ngân hàng/ví hoặc ghi chú đối trừ tiền cọc |

> **Tính bất biến giao dịch:** Giao dịch đã ghi vào `ThanhToan` không được sửa/xóa trực tiếp; API khóa bản ghi `HoaDon` trong transaction khi kiểm tra `SoTien <= TongTien - SUM(DaThu)` để ngăn thu vượt dư nợ khi có thao tác đồng thời.

### 2.14. Thực thể 13: `BaoTriSan` – Sự cố & Bảo trì sân/dụng cụ

Quản lý quy trình tiếp nhận hư hỏng, phân công sửa chữa và thống kê chi phí bảo trì cho sân thể thao hoặc dụng cụ.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaBaoTri` | `INT` | `PK, IDENTITY(1,1)` | Định danh phiếu bảo trì |
| `MaSan` | `INT` | `FK → SanTheThao(MaSan), NULL` | Sân cần sửa chữa (`NULL` nếu bảo trì dụng cụ) |
| `MaDungCu` | `INT` | `FK → DungCu(MaDungCu), NULL` | Dụng cụ cần sửa chữa (`NULL` nếu bảo trì sân) |
| `MaNguoiBao` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân sự/quản lý lập phiếu sự cố |
| `MaNguoiXuLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL` | Nhân viên được phân công xử lý (`NULL` khi mới lập) |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tóm tắt ngắn gọn sự cố |
| `MoTa` | `NVARCHAR(1000)` | `NOT NULL` | Mô tả chi tiết hiện trạng, vị trí hư hỏng |
| `MucUuTien` | `TINYINT` | `NOT NULL, DEFAULT 2, CHECK (MucUuTien BETWEEN 1 AND 3)` | `1`: Thấp; `2`: Vừa; `3`: Cao |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Moi', CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy'))` | Trạng thái xử lý phiếu bảo trì |
| `NgayBao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm ghi nhận phiếu |
| `NgayHoanTat` | `DATETIME2(0)` | `NULL, CHECK (NgayHoanTat IS NULL OR NgayHoanTat >= NgayBao)` | Thời điểm nghiệm thu hoàn tất |
| `ChiPhi` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (ChiPhi >= 0)` | Chi phí sửa chữa thực tế (VND) |

> **Ràng buộc đối tượng (`CHECK` mức bảng):**
> `((MaSan IS NOT NULL AND MaDungCu IS NULL) OR (MaSan IS NULL AND MaDungCu IS NOT NULL))`

### 2.15. Thực thể 14: `ThongBao` – Thông báo nội bộ & Khuyến mãi

Quản lý thông báo lịch bảo trì, điều chỉnh giá hoặc chương trình ưu đãi gửi tới toàn hệ thống, một cụm sân hoặc một khách hàng.

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThongBao` | `INT` | `PK, IDENTITY(1,1)` | Định danh thông báo |
| `MaNguoiDang` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người soạn và phát hành thông báo |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tiêu đề thông báo |
| `NoiDung` | `NVARCHAR(2000)` | `NOT NULL` | Nội dung chi tiết thông báo |
| `DoiTuong` | `VARCHAR(15)` | `NOT NULL, CHECK (DoiTuong IN ('TatCa','CumSan','KhachHang'))` | Phạm vi đối tượng nhận thông báo |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NULL` | Cụm sân nhận (chỉ có giá trị khi `DoiTuong = 'CumSan'`) |
| `MaKhachHang` | `INT` | `FK → KhachHang(MaKhachHang), NULL` | Khách hàng nhận (chỉ có giá trị khi `DoiTuong = 'KhachHang'`) |
| `NgayBatDau` | `DATE` | `NOT NULL` | Ngày bắt đầu hiển thị |
| `NgayKetThuc` | `DATE` | `NOT NULL, CHECK (NgayKetThuc >= NgayBatDau)` | Ngày cuối hiệu lực hiển thị (tính cả ngày này) |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaDang','Huy'))` | Trạng thái phát hành thông báo |

> **Ràng buộc phạm vi (`CHECK` mức bảng):**
> `(DoiTuong = 'TatCa' AND MaCum IS NULL AND MaKhachHang IS NULL) OR (DoiTuong = 'CumSan' AND MaCum IS NOT NULL AND MaKhachHang IS NULL) OR (DoiTuong = 'KhachHang' AND MaCum IS NULL AND MaKhachHang IS NOT NULL)`

### 2.16. Chiến lược chỉ mục (Indexing) và toàn vẹn đồng thời

| Nhóm bảng / Nghiệp vụ | Chỉ mục đề xuất (ngoài PK & UNIQUE) | Mục tiêu hiệu năng & toàn vẹn |
|---|---|---|
| `DatSan` | `IX_DatSan_San_Ngay_Gio (MaSan, NgayDat, GioBatDau, GioKetThuc) INCLUDE (TrangThai)` | Tăng tốc kiểm tra trùng lịch đặt sân, lọc sân trống theo khung giờ và thống kê lượt đặt theo tháng (`Q11`, `Q12`, `Q13`, `Q15`). |
| `KhungGioGia` | `IX_KhungGioGia_Cum_Loai (MaCum, LoaiSan, LoaiNgay, TrangThai)` | Tăng tốc tra cứu đơn giá giờ vàng/thường khi tính tiền sân tự động (`Q05`, `Q08`). |
| `ThueDungCu` | `IX_ThueDungCu_DatSan_TrangThai (MaDatSan, TrangThai) INCLUDE (MaDungCu, SoLuong)` | Tối ưu truy vấn dụng cụ đang thuê chưa trả, dụng cụ hư hỏng và tổng hợp hóa đơn (`Q16`, `Q17`, `Q20`). |
| `HoaDon` | `IX_HoaDon_TrangThai_Han (TrangThai, HanThanhToan) INCLUDE (MaDatSan, TongTien, NgayLap)` | Tối ưu truy vấn hóa đơn còn dư nợ, hóa đơn quá hạn và tổng hợp công nợ cuối kỳ (`Q22`, `Q23`, `Q30`). |
| `ThanhToan` | `IX_ThanhToan_Ngay_HoaDon (NgayThanhToan, MaHoaDon) INCLUDE (SoTien, PhuongThuc)` | Tối ưu báo cáo doanh thu thực thu 12 tháng và theo phương thức thanh toán (`Q21`, `Q25`, `Q30`). |
| `BaoTriSan` | `IX_BaoTriSan_TrangThai_UuTien (TrangThai, MucUuTien DESC, NgayBao ASC)` | Tối ưu hàng đợi xử lý sự cố ưu tiên cao và thống kê chi phí bảo trì theo tháng hoàn tất (`Q27`, `Q28`). |
| `ThongBao` | `IX_ThongBao_TrangThai_HieuLuc (TrangThai, NgayBatDau, NgayKetThuc)` | Tăng tốc lọc thông báo đang còn hiệu lực trong cửa sổ 7 ngày (`Q29`). |

---

## 🔗 PHẦN 3. LƯỢC ĐỒ THỰC THỂ LIÊN KẾT (ERD) & PHÂN TÍCH QUAN HỆ

### 3.1. Lược đồ Quan hệ (Relational Schema – RR) & Phân loại Thuộc tính

Theo chuẩn thiết kế CSDL quan hệ, mỗi thực thể được chuyển thành một quan hệ (bảng) với **thuộc tính khóa** (`<u>PK</u>`, `FK`, `UK`) và **thuộc tính mô tả** rõ ràng:

1. **VaiTro** (<u>MaVaiTro</u> [PK], TenVaiTro [UK], MoTa, TrangThai, NgayTao, NgayCapNhat)
2. **NguoiDung** (<u>MaNguoiDung</u> [PK], *MaVaiTro* [FK → VaiTro], TenDangNhap [UK], MatKhauHash, HoTen, Email, SoDienThoai, TrangThai, NgayTao)
3. **CumSan** (<u>MaCum</u> [PK], *MaQuanLy* [FK → NguoiDung], TenCum [UK], DiaChi, SoDienThoai, GioMoCua, GioDongCua, TrangThai)
4. **SanTheThao** (<u>MaSan</u> [PK], *MaCum* [FK → CumSan], MaSoSan [UK theo MaCum], LoaiSan, GiaCoBan, TrangThai, MoTa)
5. **KhachHang** (<u>MaKhachHang</u> [PK], *MaNguoiDung* [FK → NguoiDung, UK có lọc], HoTen, SoDienThoai [UK], CCCD, GioiTinh, HangThanhVien, TrangThai, NgayTao)
6. **KhungGioGia** (<u>MaKhungGio</u> [PK], *MaCum* [FK → CumSan], LoaiSan, LoaiNgay, TenKhungGio, GioBatDau, GioKetThuc, DonGiaGio, TrangThai)
7. **DatSan** (<u>MaDatSan</u> [PK], *MaSan* [FK → SanTheThao], *MaKhachHang* [FK → KhachHang], *MaNguoiTao* [FK → NguoiDung], MaPhieuDat [UK], NgayDat, GioBatDau, GioKetThuc, TienSan, TienCoc, TrangThai, NgayTao, GhiChu)
8. **DungCu** (<u>MaDungCu</u> [PK], *MaCum* [FK → CumSan], TenDungCu [UK theo MaCum], LoaiDungCu, SoLuongTong, SoLuongKhaDung, DonGiaThue, GiaBoiThuong, TrangThai)
9. **ThueDungCu** (<u>MaThue</u> [PK], *MaDatSan* [FK → DatSan], *MaDungCu* [FK → DungCu], SoLuong, DonGiaApDung, ThoiGianGiao, ThoiGianTra, TrangThai, GhiChu)
10. **HoaDon** (<u>MaHoaDon</u> [PK], *MaDatSan* [FK → DatSan, UK], *MaNguoiLap* [FK → NguoiDung], NgayLap, HanThanhToan, TongTien, TrangThai)
11. **ChiTietHoaDon** (<u>MaChiTiet</u> [PK], *MaHoaDon* [FK → HoaDon], *MaThue* [FK → ThueDungCu], LoaiKhoan, TenKhoan, SoLuong, DonGia, ThanhTien)
12. **ThanhToan** (<u>MaThanhToan</u> [PK], *MaHoaDon* [FK → HoaDon], *MaNguoiThu* [FK → NguoiDung], MaBienLai [UK], SoTien, PhuongThuc, NgayThanhToan, GhiChu)
13. **BaoTriSan** (<u>MaBaoTri</u> [PK], *MaSan* [FK → SanTheThao], *MaDungCu* [FK → DungCu], *MaNguoiBao* [FK → NguoiDung], *MaNguoiXuLy* [FK → NguoiDung], TieuDe, MoTa, MucUuTien, TrangThai, NgayBao, NgayHoanTat, ChiPhi)
14. **ThongBao** (<u>MaThongBao</u> [PK], *MaNguoiDang* [FK → NguoiDung], *MaCum* [FK → CumSan], *MaKhachHang* [FK → KhachHang], TieuDe, NoiDung, DoiTuong, NgayBatDau, NgayKetThuc, TrangThai)

> **Quy ước ký hiệu:** `<u>Thuộc tính</u> [PK]` = Khóa chính; `*Thuộc tính* [FK]` = Khóa ngoại; `[UK]` = Khóa duy nhất; các thuộc tính còn lại là **thuộc tính mô tả** nghiệp vụ.

### 3.2. Sơ đồ ERD (Mermaid `erDiagram`)

```mermaid
erDiagram
    VaiTro ||--o{ NguoiDung : "phan quyen"
    NguoiDung ||--o| KhachHang : "lien ket ho so"
    NguoiDung ||--o{ CumSan : "quan ly"
    CumSan ||--o{ SanTheThao : "chua"
    CumSan ||--o{ KhungGioGia : "cau hinh gia"
    CumSan ||--o{ DungCu : "quan ly kho"
    SanTheThao ||--o{ DatSan : "duoc dat"
    KhachHang ||--o{ DatSan : "dat san"
    NguoiDung ||--o{ DatSan : "tao phieu"
    DatSan ||--o{ ThueDungCu : "thue kem"
    DungCu ||--o{ ThueDungCu : "duoc thue"
    DatSan ||--o| HoaDon : "phat sinh"
    NguoiDung ||--o{ HoaDon : "lap"
    HoaDon ||--|{ ChiTietHoaDon : "gom"
    ThueDungCu ||--o{ ChiTietHoaDon : "nguon thue"
    HoaDon ||--o{ ThanhToan : "thanh toan"
    NguoiDung ||--o{ ThanhToan : "xac nhan thu"
    SanTheThao ||--o{ BaoTriSan : "bao tri san"
    DungCu ||--o{ BaoTriSan : "bao tri dung cu"
    NguoiDung ||--o{ BaoTriSan : "bao va xu ly"
    NguoiDung ||--o{ ThongBao : "dang"
    CumSan ||--o{ ThongBao : "nhan theo cum"
    KhachHang ||--o{ ThongBao : "nhan ca nhan"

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
    CumSan {
        int MaCum PK
        int MaQuanLy FK
        nvarchar TenCum UK
        time GioMoCua
        time GioDongCua
        bit TrangThai
    }
    SanTheThao {
        int MaSan PK
        int MaCum FK
        varchar MaSoSan
        varchar LoaiSan
        decimal GiaCoBan
        varchar TrangThai
    }
    KhachHang {
        int MaKhachHang PK
        int MaNguoiDung FK
        nvarchar HoTen
        varchar SoDienThoai UK
        varchar HangThanhVien
    }
    KhungGioGia {
        int MaKhungGio PK
        int MaCum FK
        varchar LoaiSan
        varchar LoaiNgay
        time GioBatDau
        time GioKetThuc
        decimal DonGiaGio
    }
    DatSan {
        int MaDatSan PK
        int MaSan FK
        int MaKhachHang FK
        int MaNguoiTao FK
        varchar MaPhieuDat UK
        date NgayDat
        time GioBatDau
        time GioKetThuc
        decimal TienSan
        decimal TienCoc
        varchar TrangThai
    }
    DungCu {
        int MaDungCu PK
        int MaCum FK
        nvarchar TenDungCu
        varchar LoaiDungCu
        int SoLuongTong
        int SoLuongKhaDung
        decimal DonGiaThue
    }
    ThueDungCu {
        int MaThue PK
        int MaDatSan FK
        int MaDungCu FK
        int SoLuong
        decimal DonGiaApDung
        varchar TrangThai
    }
    HoaDon {
        int MaHoaDon PK
        int MaDatSan FK
        int MaNguoiLap FK
        decimal TongTien
        date HanThanhToan
        varchar TrangThai
    }
    ChiTietHoaDon {
        int MaChiTiet PK
        int MaHoaDon FK
        int MaThue FK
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
    BaoTriSan {
        int MaBaoTri PK
        int MaSan FK
        int MaDungCu FK
        int MaNguoiBao FK
        int MaNguoiXuLy FK
        tinyint MucUuTien
        varchar TrangThai
        decimal ChiPhi
    }
    ThongBao {
        int MaThongBao PK
        int MaNguoiDang FK
        int MaCum FK
        int MaKhachHang FK
        varchar DoiTuong
        nvarchar TieuDe
        varchar TrangThai
    }
```

### 3.3. Giải thích nguồn gốc nghiệp vụ của các mối quan hệ

| Cặp thực thể | Bội số | Nguồn gốc nghiệp vụ và ý nghĩa thiết kế |
|---|---|---|
| `VaiTro` – `NguoiDung` | `1:N` | Chuẩn hóa mô hình phân quyền RBAC cho 3 nhóm tài khoản (`Admin`, `QuanLy`, `KhachHang`). |
| `NguoiDung` – `KhachHang` | `0..1:0..1` | Quan hệ 1:1 tùy chọn: khách vãng lai đặt sân tại quầy có thể chưa tạo tài khoản; ngược lại tài khoản Admin/Quản lý không có hồ sơ khách hàng. |
| `NguoiDung` – `CumSan` | `1:N` | Một nhân viên quản lý có thể phụ trách một hoặc nhiều cụm sân khác nhau; mỗi cụm chỉ định một quản lý chính làm căn cứ lọc quyền dữ liệu. |
| `CumSan` – `SanTheThao` / `KhungGioGia` / `DungCu` | `1:N` | Phân cấp theo cơ sở vật lý: mỗi cụm sở hữu danh sách sân riêng, bảng giá theo khung giờ riêng và kho dụng cụ cho thuê riêng biệt. |
| `SanTheThao` – `DatSan` | `1:N` | Lưu lịch sử các lượt đặt sân qua nhiều ngày và nhiều khung giờ khác nhau; ngăn chồng lấn thời gian trên cùng sân ở tầng Service. |
| `KhachHang` – `DatSan` | `1:N` | Một khách hàng có thể đặt nhiều lượt chơi ở nhiều ngày hoặc nhiều sân khác nhau. |
| `DatSan` – `ThueDungCu` – `DungCu` | `1:N` & `N:1` (Giải quyết `N:N`) | Một lượt đặt sân có thể thuê nhiều loại dụng cụ và một loại dụng cụ phục vụ nhiều lượt đặt. Bảng trung gian `ThueDungCu` lưu `SoLuong`, `DonGiaApDung`, thời gian giao/nhận và trạng thái hoàn trả. |
| `DatSan` – `HoaDon` | `1:0..1` | Mỗi phiếu đặt sân phát sinh tối đa một hóa đơn tổng hợp tiền sân, thuê dụng cụ, bồi thường hư hỏng (nếu có) và phụ thu. |
| `HoaDon` – `ChiTietHoaDon` | `1:N` | Phân rã từng khoản thu thành dòng riêng để in biên nhận minh bạch; các dòng thuê/bồi thường dụng cụ gắn `MaThue` để truy xuất nguồn gốc. |
| `HoaDon` – `ThanhToan` | `1:N` | Phản ánh thực tế khách hàng thanh toán nhiều đợt (chuyển khoản cọc trước, trả phần còn lại tại quầy bằng tiền mặt/ví điện tử), mỗi giao dịch cấp mã biên lai riêng. |
| `SanTheThao` / `DungCu` – `BaoTriSan` | `0..1:N` | Theo dõi lịch sử hư hỏng và chi phí bảo trì cho từng sân hoặc từng mặt hàng dụng cụ (loại trừ lẫn nhau qua ràng buộc `CHECK`). |
| `NguoiDung` – `DatSan` / `HoaDon` / `ThanhToan` / `BaoTriSan` / `ThongBao` | `1:N` (hoặc `0..1:N`) | Bảo đảm Audit Trail đầy đủ: mọi tác vụ nghiệp vụ đều ghi nhận rõ người lập phiếu đặt, người lập hóa đơn, người thu tiền, người báo/xử lý bảo trì và người đăng thông báo. |
| `CumSan` / `KhachHang` – `ThongBao` | `0..1:N` | Hỗ trợ phát hành thông báo theo 3 cấp độ: toàn hệ thống, theo cụm sân cụ thể hoặc đích danh một khách hàng. |

### 3.4. Chuẩn hóa dữ liệu (3NF) và chủ đích lưu Snapshot

Lược đồ đạt **Chuẩn 3 (3NF)** ở các bảng danh mục và bảng quan hệ. Một số cột có tính chất tương đồng giá trị giữa các bảng (như `SanTheThao.GiaCoBan` / `KhungGioGia.DonGiaGio` vs `DatSan.TienSan`, `DungCu.DonGiaThue` vs `ThueDungCu.DonGiaApDung` vs `ChiTietHoaDon.DonGia`, `HoaDon.TongTien`) **không phải vi phạm chuẩn hóa**, mà là **Snapshot nghiệp vụ có chủ đích**:
- Khi chủ cụm sân tăng giá giờ vàng hoặc thay đổi giá thuê vợt, các phiếu đặt sân đã xác nhận và các hóa đơn đã phát hành trước đó **không bị thay đổi ngược dòng lịch sử**.
- Giá trị `HoaDon.TongTien` được chốt bằng tổng các dòng `ChiTietHoaDon.ThanhTien` trong transaction lập/phát hành để tăng tốc độ truy vấn công nợ hàng loạt mà vẫn đối soát được với từng dòng chi tiết.

---

## ⚙️ PHẦN 4. ĐẶC TẢ CHỨC NĂNG & LUỒNG NGHIỆP VỤ (F01–F20)

### 4.1. Bảng đặc tả 20 chức năng (`F01–F20`)

| Mã | Chức năng | Input (Đầu vào) | Xử lý (Logic & Kiểm tra nghiệp vụ) | Output (Đầu ra) | Vai trò được phép |
|---|---|---|---|---|---|
| **F01** | Đăng nhập hệ thống | `TenDangNhap`, `MatKhau` | Kiểm tra tài khoản tồn tại, `NguoiDung.TrangThai = 1` và `VaiTro.TrangThai = 1`; đối chiếu BCrypt với `MatKhauHash`; sinh JWT token chứa userId, role và thời hạn. | JWT token, thông tin người dùng, vai trò hoặc thông báo lỗi xác thực (`401`). | Tất cả |
| **F02** | Phân quyền & Quản lý tài khoản | `MaVaiTro`, `TenDangNhap`, `MatKhau`, `HoTen`, `Email`, `SoDienThoai`, `TrangThai` | Admin tạo/khóa/mở khóa tài khoản; kiểm tra trùng `TenDangNhap`; băm mật khẩu bằng BCrypt; mọi endpoint API đều kiểm tra role và phạm vi cụm (`MaQuanLy` / `MaNguoiDung`). | Danh sách/chi tiết tài khoản (ẩn `MatKhauHash`), mã trạng thái `200/403`. | Admin quản trị; mọi vai trò chịu kiểm tra |
| **F03** | CRUD Cụm sân | `TenCum`, `DiaChi`, `MaQuanLy`, `SoDienThoai`, `GioMoCua`, `GioDongCua`, `TrangThai` | Kiểm tra `TenCum` duy nhất, `GioDongCua > GioMoCua`, `MaQuanLy` có vai trò `QuanLy` hoặc `Admin` đang hoạt động; không xóa vật lý nếu cụm đã có sân/dụng cụ. | Bản ghi `CumSan` và danh sách cụm theo quyền. | Admin CRUD; Quản lý xem cụm phụ trách |
| **F04** | CRUD Sân thể thao | `MaCum`, `MaSoSan`, `LoaiSan`, `GiaCoBan`, `TrangThai`, `MoTa` | Kiểm tra quyền quản lý cụm, trùng `(MaCum, MaSoSan)`, `LoaiSan` hợp lệ (`CauLong`/`Pickleball`), `GiaCoBan >= 0`. | Thông tin sân kèm trạng thái vận hành. | Admin, Quản lý (theo cụm) |
| **F05** | Cấu hình Khung giờ giá | `MaCum`, `LoaiSan`, `LoaiNgay`, `TenKhungGio`, `GioBatDau`, `GioKetThuc`, `DonGiaGio`, `TrangThai` | Kiểm tra `GioKetThuc > GioBatDau`, `DonGiaGio >= 0`, không chồng lấn khung giờ đang bật trên cùng `(MaCum, LoaiSan, LoaiNgay)`. | Bảng giá khung giờ cập nhật. | Admin CRUD; Quản lý xem |
| **F06** | CRUD Khách hàng & Liên kết tài khoản | `HoTen`, `SoDienThoai`, `CCCD`, `GioiTinh`, `HangThanhVien`, `MaNguoiDung` | Kiểm tra `SoDienThoai` duy nhất; nếu gắn `MaNguoiDung` thì tài khoản phải có vai trò `KhachHang` và chưa gắn hồ sơ khác (Filtered Unique Index). | Hồ sơ khách hàng (che bớt CCCD theo quyền). | Admin, Quản lý |
| **F07** | Tra cứu sân trống theo khung giờ | `MaCum`, `LoaiSan`, `NgayDat`, `GioBatDau`, `GioKetThuc` | Lọc sân `SanSang` thuộc cụm đang hoạt động, khung giờ nằm trong `GioMoCua..GioDongCua`, không có `DatSan` (`TrangThai <> 'Huy'`) giao khoảng `[GioBatDau, GioKetThuc)`. | Danh sách sân trống kèm giá dự kiến theo `KhungGioGia`. | Tất cả |
| **F08** | Lập phiếu Đặt sân | `MaSan`, `MaKhachHang`, `NgayDat`, `GioBatDau`, `GioKetThuc`, `TienCoc`, `GhiChu` | Mở transaction khóa dòng `SanTheThao`; kiểm tra `SanSang`, giờ hợp lệ, không chồng lịch `DatSan`; tính `TienSan` snapshot từ `KhungGioGia`; sinh `MaPhieuDat`. | Phiếu `DatSan` mới (`ChoXacNhan` hoặc `DaXacNhan`). | Admin, Quản lý, Khách hàng |
| **F09** | Xác nhận / Check-in / Check-out | `MaDatSan`, `TrangThaiMoi` | Kiểm tra chuyển trạng thái hợp lệ: `ChoXacNhan → DaXacNhan → DangChoi → HoanThanh`; khi check-out kiểm tra tình trạng dụng cụ thuê kèm theo. | Phiếu đặt sân được cập nhật trạng thái. | Admin, Quản lý (theo cụm) |
| **F10** | Hủy phiếu Đặt sân | `MaDatSan`, `GhiChu` | Chỉ cho phép hủy khi chưa `HoanThanh` và chưa lập hóa đơn `DaPhatHanh`; tự động hoàn trả hoặc hủy các bản ghi `ThueDungCu` gắn kèm (nếu có). | Phiếu `DatSan` chuyển `Huy`; trả lại lịch trống. | Admin, Quản lý, Khách hàng (phiếu của mình trước giờ chơi) |
| **F11** | CRUD Kho Dụng cụ | `MaCum`, `TenDungCu`, `LoaiDungCu`, `SoLuongTong`, `SoLuongKhaDung`, `DonGiaThue`, `GiaBoiThuong` | Kiểm tra quyền cụm, trùng `(MaCum, TenDungCu)`, `0 <= SoLuongKhaDung <= SoLuongTong`, đơn giá $\ge 0$. | Danh mục và tồn kho dụng cụ theo cụm. | Admin, Quản lý (theo cụm) |
| **F12** | Cho thuê Dụng cụ theo lượt đặt | `MaDatSan`, `MaDungCu`, `SoLuong`, `GhiChu` | Mở transaction khóa dòng `DungCu`; kiểm tra `DatSan` chưa `Huy`/`HoanThanh`, dụng cụ cùng cụm với sân, `SoLuong <= SoLuongKhaDung`; trừ kho và chốt `DonGiaApDung`. | Bản ghi `ThueDungCu` trạng thái `DangThue`. | Admin, Quản lý (theo cụm) |
| **F13** | Hoàn trả / Ghi nhận hư hỏng Dụng cụ | `MaThue`, `TrangThaiMoi` (`DaTra`/`HuHong`), `GhiChu` | Kiểm tra `ThueDungCu` đang `DangThue`; cập nhật `ThoiGianTra = SYSDATETIME()`; nếu `DaTra` cộng lại `SoLuongKhaDung`; nếu `HuHong` giữ nguyên kho khả dụng để tính bồi thường. | Kho và trạng thái thuê dụng cụ được cập nhật. | Admin, Quản lý (theo cụm) |
| **F14** | Lập & Phát hành Hóa đơn | `MaDatSan`, `HanThanhToan`, danh sách `PhuThu` (nếu có) | Kiểm tra chưa có hóa đơn cho `MaDatSan`; gom `DatSan.TienSan` + các dòng `ThueDungCu` (`<> 'Huy'`) + dòng `BoiThuongHuHong` (nếu `HuHong`) + `PhuThu` → tạo `HoaDon` + `ChiTietHoaDon`, đối trừ `TienCoc` (nếu đã thu), phát hành `DaPhatHanh`. | Hóa đơn chính thức và các dòng chi tiết breakdown. | Admin, Quản lý (theo cụm) |
| **F15** | Ghi nhận Thanh toán | `MaHoaDon`, `SoTien`, `PhuongThuc`, `GhiChu` | Kiểm tra `HoaDon.TrangThai = 'DaPhatHanh'`; khóa dòng hóa đơn trong transaction, tính `ConNo = TongTien - SUM(DaThu)`; kiểm tra `0 < SoTien <= ConNo`; cấp `MaBienLai` duy nhất. | Bản ghi `ThanhToan`, số biên lai, số dư nợ mới. | Admin, Quản lý (theo cụm) |
| **F16** | Theo dõi Công nợ & Quá hạn | `MaCum`, `@Ngay` | Lọc các hóa đơn `DaPhatHanh` có `TongTien > SUM(ThanhToan.SoTien)` và tính số ngày quá hạn so với `HanThanhToan`. | Danh sách hóa đơn còn dư nợ / quá hạn. | Admin, Quản lý (theo cụm) |
| **F17** | Tiếp nhận & Xử lý Bảo trì | `MaSan` hoặc `MaDungCu`, `TieuDe`, `MoTa`, `MucUuTien`, `MaNguoiXuLy`, `TrangThai`, `ChiPhi` | Kiểm tra đúng 1 đối tượng (`MaSan` XOR `MaDungCu`) thuộc quyền cụm; chuyển vòng đời `Moi → DangXuLy → HoanTat / Huy`; cập nhật `NgayHoanTat` và `ChiPhi >= 0`. | Phiếu `BaoTriSan` và tổng chi phí bảo trì. | Admin, Quản lý (theo cụm) |
| **F18** | Đăng Thông báo nội bộ / Ưu đãi | `TieuDe`, `NoiDung`, `DoiTuong`, `MaCum`, `MaKhachHang`, `NgayBatDau`, `NgayKetThuc`, `TrangThai` | Kiểm tra ràng buộc `DoiTuong` với `MaCum`/`MaKhachHang` và `NgayKetThuc >= NgayBatDau`; Quản lý không được đăng phạm vi `TatCa` hoặc cụm ngoài quyền. | Thông báo lưu nháp hoặc phát hành (`DaDang`). | Admin (mọi phạm vi); Quản lý (Cụm/Khách thuộc quyền) |
| **F19** | Tra cứu cá nhân (Self-service) | `MaNguoiDung` từ JWT, bộ lọc ngày/trạng thái | Lọc chính xác `KhachHang` gắn với `MaNguoiDung`, các phiếu `DatSan`, `ThueDungCu`, `HoaDon` (`DaPhatHanh`), `ThanhToan` và `ThongBao` thuộc phạm vi khách hàng. | Dữ liệu cá nhân chỉ đọc (Read-only). | Khách hàng (dữ liệu bản thân); Admin, Quản lý |
| **F20** | Dashboard & Xuất Báo cáo MIS | `MaCum`, `Nam`, `Thang`, định dạng (`PDF`/`Excel`) | Tổng hợp KPI tức thời: tổng sân theo trạng thái, lượt đặt sân hôm nay, doanh thu thực thu 12 tháng, cơ cấu doanh thu, công nợ cuối kỳ, phiếu bảo trì ưu tiên cao. | Dữ liệu KPI, biểu đồ và file báo cáo PDF/Excel. | Admin, Quản lý (theo cụm) |

### 4.2. Chi tiết các luồng nghiệp vụ & Quy trình quản lý (Workflows)

#### Luồng A: Quản lý Cụm sân – Sân – Khung giờ giá & Kho Dụng cụ (`F03`, `F04`, `F05`, `F11`)

1. **Điều kiện tiên quyết:** Người thực hiện đã xác thực JWT (`Admin` hoặc `QuanLy`). Với `QuanLy`, hệ thống kiểm tra `CumSan.MaQuanLy = currentUserId`.
2. **Cấu hình Cụm & Sân:** `Admin` khai báo `CumSan` với `GioMoCua < GioDongCua` và gán `MaQuanLy`; khai báo các sân `CauLong` và `Pickleball` với `MaSoSan` duy nhất trong cụm. Khi chuyển sân sang `BaoTri`, hệ thống cảnh báo nếu sân đang có lịch đặt `DaXacNhan`/`DangChoi` trong tương lai để điều phối chuyển sân.
3. **Cấu hình Khung giờ giá & Kho Dụng cụ:** Thiết lập `KhungGioGia` cho ngày thường và cuối tuần không giao nhau theo `(MaCum, LoaiSan, LoaiNgay)`; khai báo kho `DungCu` riêng theo từng cụm và bảo đảm `0 <= SoLuongKhaDung <= SoLuongTong`.

---

#### Luồng B: Tra cứu sân trống, Đặt sân chống trùng giờ & Giao dụng cụ (`F07`, `F08`, `F12`)

```mermaid
flowchart TD
    A["1. Chon CumSan, LoaiSan, NgayDat, GioBatDau..GioKetThuc"] --> B["2. Khoa dong SanTheThao trong Transaction"]
    B --> C{"Kiem tra trung gio voi DatSan khac (TrangThai <> Huy)?"}
    C -->|"Trung khung gio hoac ngoai gio mo cua"| E1["Tu choi dat san: Tra ma loi 409 Conflict"]
    C -->|"San trong & SanSang"| D["3. Tra KhungGioGia -> Chot TienSan snapshot & Tao DatSan"]
    D --> E{"Co thue dung cu kem theo?"}
    E -->|"Khong"| G["5. Commit Transaction -> Xac nhan DatSan"]
    E -->|"Co"| F["4. Khoa dong DungCu: Kiem tra SoLuong <= SoLuongKhaDung"]
    F -->|"Khong du kho"| E2["Rollback / Canh bao het dung cu kha dung"]
    F -->|"Du kho"| H["Tru SoLuongKhaDung & INSERT ThueDungCu (DangThue)"]
    H --> G
```

- **Chi tiết chống tranh chấp (Concurrency Control):** Hai khách hoặc hai nhân viên quầy cùng đặt một sân vào cùng khung giờ sẽ được tuần tự hóa bằng khóa dòng trên `SanTheThao` trong `@Transactional`; người đến sau thấy bản ghi xung đột sẽ nhận `409 Conflict` ngay lập tức.

---

#### Luồng C: Check-out, Trả dụng cụ, Phát hành Hóa đơn & Thanh toán nhiều đợt (`F09`, `F13`, `F14`, `F15`)

```mermaid
flowchart TD
    B1["1. Check-out luot choi: Kiem tra tinh trang tung ThueDungCu (DangThue)"] -->|"Nguyen ven (DaTra)"| B2["Cong tra SoLuong vao DungCu.SoLuongKhaDung"]
    B1 -->|"Hu hong / Mat (HuHong)"| B3["Giu nguyen kho + Phat sinh dong BoiThuongHuHong"]
    B2 --> B4["2. Tao HoaDon (Nhap) & ChiTietHoaDon (TienSan + ThueDungCu + BoiThuong + PhuThu)"]
    B3 --> B4
    B4 --> B5["3. Chot TongTien = SUM(ThanhTien) -> Chuyen DaPhatHanh & Khoa sua"]
    B5 --> B6["4. Ghi nhan ThanhToan (Doi tru coc + Thu phan con lai): Kiem tra SoTien <= ConNo -> Sinh MaBienLai"]
```

**Ví dụ minh họa tính toán hóa đơn (Phiếu `DS-202612-001` – Sân `CL-01` – Ngày `29/12/2026`):**
- Tiền sân `CL-01` khung giờ vàng `18h00–20h00` (`2 giờ × 120.000 đ/giờ`): $2 \times 120.000 = 240.000\text{ đ}$
- Thuê 2 Vợt Cầu lông Yonex Astrox (`2 chiếc × 40.000 đ/lượt`, trả nguyên vẹn `DaTra`): $2 \times 40.000 = 80.000\text{ đ}$
- **Tổng tiền (`HoaDon.TongTien`):** $320.000\text{ đ}$.
- Giao dịch 1 (Đối trừ tiền cọc đã chuyển khoản trước): `100.000 đ` (`ChuyenKhoan`) → **Đã thu:** `100.000 đ`, **Còn nợ:** `220.000 đ`.
- Giao dịch 2 (Thanh toán tại quầy sau khi chơi xong): `220.000 đ` (`TienMat`) → **Đã thu:** `320.000 đ`, **Còn nợ:** `0 đ` (*Đã thanh toán*).

*(Trường hợp làm hỏng dụng cụ như Phiếu `DS-202612-003`: Tiền sân `240.000 đ` + Thuê bóng `25.000 đ` + Bồi thường hỏng bóng `150.000 đ` = `415.000 đ`; mới thanh toán cọc `100.000 đ` → Còn nợ `315.000 đ`.)*

---

#### Luồng D: Hủy phiếu đặt sân & Hoàn trả trạng thái (`F10`)

- Phiếu ở trạng thái `ChoXacNhan` hoặc `DaXacNhan` (chưa check-in và chưa phát sinh hóa đơn `DaPhatHanh`) được phép chuyển sang `Huy`.
- Nếu khách đã nhận trước dụng cụ (`ThueDungCu.TrangThai = 'DangThue'`) trước khi hủy, hệ thống bắt buộc chuyển trạng thái dụng cụ sang `Huy` và cộng hoàn lại `SoLuongKhaDung` vào bảng `DungCu` trong cùng transaction.

---

#### Luồng E: Tiếp nhận, Phân công & Xử lý Bảo trì Sân/Dụng cụ (`F17`)

```mermaid
flowchart TD
    I1["1. QuanLy hoac NhanVien tao phieu BaoTriSan (MaSan XOR MaDungCu, TrangThai = Moi)"] --> I2["2. Phan loai MucUuTien: 3-Cao, 2-Vua, 1-Thap"]
    I2 --> I3["3. Phan cong MaNguoiXuLy -> Chuyen DangXuLy (San co the chuyen BaoTri)"]
    I3 -->|"Khong hop le / Trung lap"| I4["Chuyen Huy (ChiPhi = 0)"]
    I3 -->|"Sua chua xong"| I5["4. Nghiem thu: Chuyen HoanTat, ghi NgayHoanTat >= NgayBao & ChiPhi >= 0"]
    I5 --> I6["5. Khoi phuc San = SanSang (hoac nhap lai DungCu) & Tong hop chi phi (Q28)"]
```

---

#### Luồng F: Phát hành Thông báo & Tổng hợp Báo cáo MIS (`F18`, `F20`)

1. **Quản lý Thông báo (`F18`):** Kiểm tra chặt chẽ `DoiTuong` (`TatCa`, `CumSan`, `KhachHang`) khớp với `MaCum`/`MaKhachHang` và `NgayKetThuc >= NgayBatDau`. `Admin` đăng được mọi phạm vi; `QuanLy` chỉ đăng cho `CumSan` mình phụ trách hoặc `KhachHang` từng đặt sân tại cụm mình.
2. **Tổng hợp Báo cáo & Dashboard (`F20`):** Tính toán thời gian thực trạng thái sẵn sàng sân theo cụm (`Q06`), lịch sân trong ngày (`Q12`), doanh thu thực thu 12 tháng (`Q21`), cơ cấu doanh thu (`Q26`), công nợ quá hạn (`Q22`, `Q23`), hàng đợi bảo trì ưu tiên (`Q27`) và báo cáo tổng hợp MIS theo tháng (`Q30`).

### 4.2b. Ma trận chuyển đổi trạng thái các thực thể chính

```mermaid
stateDiagram-v2
    [*] --> ChoXacNhan : Tao phieu dat san (F08)
    ChoXacNhan --> DaXacNhan : Nhan coc / Xac nhan (F09)
    ChoXacNhan --> Huy : Khach huy / Qua han giu cho (F10)
    DaXacNhan --> DangChoi : Khach Check-in nhan san (F09)
    DaXacNhan --> Huy : Huy truoc gio choi (F10)
    DangChoi --> HoanThanh : Check-out & Tra dung cu (F09, F13)
    HoanThanh --> [*]
    Huy --> [*]
```

| Thực thể | Trạng thái gốc | Chuyển đổi hợp lệ | Điều kiện chuyển đổi bắt buộc |
|---|---|---|---|
| `SanTheThao` | `SanSang` / `BaoTri` / `Ngung` | Chuyển qua lại giữa 3 trạng thái vận hành | Cảnh báo nếu chuyển `BaoTri`/`Ngung` khi sân còn `DatSan` chưa hoàn thành. |
| `DatSan` | `ChoXacNhan` / `DaXacNhan` / `DangChoi` / `HoanThanh` / `Huy` | `ChoXacNhan → DaXacNhan → DangChoi → HoanThanh` hoặc `ChoXacNhan/DaXacNhan → Huy` | Không thể chuyển ngược từ `HoanThanh`/`Huy`; `HoanThanh` yêu cầu đã chốt xử lý dụng cụ thuê kèm. |
| `ThueDungCu` | `DangThue` / `DaTra` / `HuHong` / `Huy` | `DangThue → DaTra`, `DangThue → HuHong`, `DangThue → Huy` | Chuyển `DaTra`/`Huy` cộng lại `SoLuongKhaDung`; `HuHong` giữ nguyên kho khả dụng và ghi nhận bồi thường. |
| `HoaDon` | `Nhap` / `DaPhatHanh` | `Nhap → DaPhatHanh` (một chiều) | `TongTien` khớp tổng `ChiTietHoaDon.ThanhTien`; sau khi phát hành không sửa được chi tiết. |
| `BaoTriSan` | `Moi` / `DangXuLy` / `HoanTat` / `Huy` | `Moi → DangXuLy → HoanTat` hoặc `Moi/DangXuLy → Huy` | `HoanTat` bắt buộc có `MaNguoiXuLy`, `NgayHoanTat >= NgayBao`, `ChiPhi >= 0`. |
| `ThongBao` | `Nhap` / `DaDang` / `Huy` | `Nhap → DaDang → Huy` hoặc `Nhap → Huy` | `DaDang` yêu cầu hợp lệ phạm vi (`DoiTuong` vs `MaCum`/`MaKhachHang`) và `NgayKetThuc >= NgayBatDau`. |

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

#### 4.3.2. Sequence Diagram 2: Đặt sân chống trùng giờ & Thuê dụng cụ (`F08`, `F12`)

```mermaid
sequenceDiagram
    actor Staff as Quan ly / Khach hang
    participant Client as C# WinForms
    participant Ctrl as DatSanController
    participant Svc as DatSanService (@Transactional)
    participant DB as SQL Server

    Staff->>Client: Chon San, NgayDat, GioBatDau..GioKetThuc, DungCu
    Client->>Ctrl: POST /api/dat-san (Bearer JWT)
    Ctrl->>Svc: taoPhieuDatSan(dto, currentUser)
    Svc->>DB: Kiem tra quyen CumSan (MaQuanLy == currentUser)
    Svc->>DB: Khoa dong SanTheThao & Kiem tra giao gio DatSan
    DB-->>Svc: Ket qua kiem tra trung lich
    alt Trung gio hoac San dang bao tri
        Svc-->>Ctrl: Bao xung dot lich san
        Ctrl-->>Client: 409 Conflict
    else San trong
        Svc->>DB: Tra KhungGioGia -> Tinh TienSan snapshot
        Svc->>DB: INSERT DatSan & Khoa/Tru SoLuongKhaDung DungCu
        Svc->>DB: INSERT ThueDungCu (DangThue)
        DB-->>Svc: Commit Transaction
        Svc-->>Ctrl: Tra MaPhieuDat + Chi tiet
        Ctrl-->>Client: 201 Created
        Client-->>Staff: Hien thi phieu dat san thanh cong
    end
```

#### 4.3.3. Sequence Diagram 3: Trả dụng cụ, Phát hành Hóa đơn & Thanh toán (`F13 – F15`)

```mermaid
sequenceDiagram
    actor Staff as Quan ly cum san
    participant Client as C# WinForms
    participant API as Java Spring Boot API
    participant DB as SQL Server

    Staff->>Client: Xac nhan tra dung cu & Lap hoa don
    Client->>API: POST /api/hoa-don/tu-dat-san/{id} (Bearer JWT)
    API->>DB: Cap nhat ThueDungCu (DaTra/HuHong) & Hoan kho DungCu
    API->>DB: INSERT HoaDon (DaPhatHanh) + ChiTietHoaDon
    DB-->>API: Commit Transaction
    API-->>Client: 201 Created (HoaDon + TongTien)

    Staff->>Client: Nhap SoTien & PhuongThuc thanh toan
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
| `25110227` | **Đặng Đoàn Minh Khang** | Vai trò, Người dùng, Cụm sân, Sân thể thao, Khung giờ giá, Khách hàng & Đặt sân (Lịch sân / Sân trống) | `Q01 – Q15` | 15 |
| `25110335` | **Ngô Đức Thành** | Kho dụng cụ, Thuê/trả dụng cụ, Hóa đơn, Chi tiết hóa đơn, Thanh toán, Bảo trì sân, Thông báo & Báo cáo MIS | `Q16 – Q30` | 15 |
| **Tổng cộng** | **2 thành viên** | **Toàn bộ 14 thực thể** | **`Q01 – Q30`** | **30** |

**Quy ước kỹ thuật cho 30 câu truy vấn SQL Server:**
- Toàn bộ truy vấn sử dụng cú pháp **T-SQL (Microsoft SQL Server)** chuẩn hóa và đối chiếu khớp tuyệt đối với 14 bảng ở Phần 2.
- Tham số đầu vào chuẩn: `@Ngay DATE` (ngày xét nghiệp vụ theo giờ VN, ví dụ `'2026-12-29'`), `@Nam SMALLINT`, `@Thang TINYINT`, `@MaCum INT`, `@LoaiSan VARCHAR(20)`, `@GioBatDau TIME(0)`, `@GioKetThuc TIME(0)`, `@TuKhoa NVARCHAR(100)`, `@MaHoaDon INT`, `@TuNgay DATE`, `@DenNgay DATE`.
- Các câu truy vấn bên dưới minh họa góc nhìn toàn hệ thống (`Admin`); khi `QuanLy` hoặc `KhachHang` gọi qua API, tầng Service bổ sung bộ lọc theo `c.MaQuanLy = @CurrentUserId` hoặc `kh.MaNguoiDung = @CurrentUserId`.
- Tuyệt đối không select cột `MatKhauHash` trong bất kỳ truy vấn nào.

---

### 5.2. Nhóm 1: Đặng Đoàn Minh Khang (`Q01 – Q15`)

#### Bảng tổng hợp `Q01 – Q15`

| Mã | Mô tả nghiệp vụ | Bảng liên quan | Kỹ thuật SQL chính |
|---|---|---|---|
| **Q01** | Liệt kê danh sách người dùng kèm tên vai trò và trạng thái hoạt động | `NguoiDung`, `VaiTro` | `INNER JOIN`, `ORDER BY` |
| **Q02** | Đếm số lượng sân theo từng cụm sân và loại sân (kể cả cụm chưa có sân) | `CumSan`, `SanTheThao` | `LEFT JOIN`, `COUNT`, `GROUP BY` |
| **Q03** | Liệt kê các sân sẵn sàng hoạt động theo loại sân (`CauLong` / `Pickleball`) | `SanTheThao`, `CumSan` | `INNER JOIN`, `WHERE` |
| **Q04** | Tìm kiếm khách hàng theo Họ tên hoặc Số điện thoại | `KhachHang` | `LIKE` Unicode `N'%'` |
| **Q05** | Xem bảng cấu hình khung giờ giá đang áp dụng của một cụm sân | `KhungGioGia`, `CumSan` | `INNER JOIN`, `ORDER BY` |
| **Q06** ★ | Thống kê tổng số sân, sân sẵn sàng, sân bảo trì và số sân Pickleball theo từng cụm | `CumSan`, `SanTheThao` | `LEFT JOIN`, `COUNT`, `SUM(CASE WHEN ...)` |
| **Q07** | Danh sách cụm sân kèm thông tin người quản lý phụ trách và giờ mở/đóng cửa | `CumSan`, `NguoiDung` | `INNER JOIN` |
| **Q08** | Top 5 khung giờ có đơn giá theo giờ cao nhất toàn hệ thống | `KhungGioGia`, `CumSan` | `TOP (5)`, `ORDER BY DESC` |
| **Q09** | Lọc danh sách tài khoản có vai trò Quản lý (`QuanLy`) đang hoạt động | `NguoiDung`, `VaiTro` | `INNER JOIN`, `WHERE` |
| **Q10** | Thống kê cơ cấu khách hàng theo hạng thành viên (`Thuong`/`VIP`) và giới tính | `KhachHang` | `GROUP BY`, `COUNT(*)` |
| **Q11** ★ | Tìm sân đang trống trong ngày `@Ngay` và khung giờ `@GioBatDau – @GioKetThuc` | `SanTheThao`, `CumSan`, `DatSan` | `NOT EXISTS`, kiểm tra giao khoảng giờ |
| **Q12** ★ | Danh sách lịch đặt sân trong ngày `@Ngay` kèm tên cụm, sân và khách hàng | `DatSan`, `SanTheThao`, `CumSan`, `KhachHang` | `INNER JOIN` 4 bảng |
| **Q13** ★ | Thống kê số lượt đặt sân, tổng tiền sân dự kiến và tiền cọc theo tháng trong năm `@Nam` | `DatSan` | `MONTH`, `SUM`, `DATEFROMPARTS` SARGable |
| **Q14** | Tìm kiếm phiếu đặt sân theo tên hoặc số điện thoại khách hàng | `DatSan`, `KhachHang`, `SanTheThao` | `INNER JOIN` 3 bảng, `LIKE` |
| **Q15** | Top 5 sân được đặt nhiều lượt nhất trong năm `@Nam` | `SanTheThao`, `CumSan`, `DatSan` | `TOP (5)`, `COUNT`, `GROUP BY` |

#### Chi tiết SQL Server `Q01 – Q15`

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
*Giải thích:* Kết nối `NguoiDung` và `VaiTro` qua `MaVaiTro`, loại trừ tuyệt đối cột `MatKhauHash` để bảo mật thông tin xác thực.

**Q02. Đếm số lượng sân theo từng cụm sân và loại sân**
```sql
SELECT c.MaCum,
       c.TenCum,
       s.LoaiSan,
       COUNT(s.MaSan) AS SoLuongSan
FROM CumSan c
LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
GROUP BY c.MaCum, c.TenCum, s.LoaiSan
ORDER BY c.MaCum, s.LoaiSan;
```
*Giải thích:* Dùng `LEFT JOIN` và `COUNT(s.MaSan)` để cụm sân mới khởi tạo chưa có sân nào vẫn xuất hiện trên kết quả với `SoLuongSan = 0`.

**Q03. Danh sách sân sẵn sàng hoạt động theo loại sân `@LoaiSan`**
```sql
SELECT s.MaSan,
       s.MaSoSan,
       c.TenCum,
       s.LoaiSan,
       s.GiaCoBan,
       s.MoTa
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang'
  AND c.TrangThai = 1
  AND s.LoaiSan = @LoaiSan
ORDER BY c.TenCum, s.MaSoSan;
```

**Q04. Tìm kiếm khách hàng theo Họ tên hoặc Số điện thoại**
```sql
SELECT MaKhachHang,
       HoTen,
       SoDienThoai,
       HangThanhVien,
       GioiTinh,
       TrangThai
FROM KhachHang
WHERE HoTen LIKE N'%' + @TuKhoa + N'%'
   OR SoDienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY HoTen;
```

**Q05. Liệt kê bảng giá khung giờ đang áp dụng của một cụm sân `@MaCum`**
```sql
SELECT k.MaKhungGio,
       c.TenCum,
       k.LoaiSan,
       k.LoaiNgay,
       k.TenKhungGio,
       k.GioBatDau,
       k.GioKetThuc,
       k.DonGiaGio
FROM KhungGioGia k
INNER JOIN CumSan c ON c.MaCum = k.MaCum
WHERE k.TrangThai = 1
  AND k.MaCum = @MaCum
ORDER BY k.LoaiSan, k.LoaiNgay, k.GioBatDau;
```

**Q06 ★. Thống kê tổng số sân, sân sẵn sàng, sân bảo trì và phân loại theo từng cụm**
```sql
SELECT c.MaCum,
       c.TenCum,
       COUNT(s.MaSan) AS TongSan,
       SUM(CASE WHEN s.TrangThai = 'SanSang' THEN 1 ELSE 0 END) AS SanSanSang,
       SUM(CASE WHEN s.TrangThai = 'BaoTri'  THEN 1 ELSE 0 END) AS SanBaoTri,
       SUM(CASE WHEN s.LoaiSan = 'CauLong'   THEN 1 ELSE 0 END) AS SoSanCauLong,
       SUM(CASE WHEN s.LoaiSan = 'Pickleball' THEN 1 ELSE 0 END) AS SoSanPickleball
FROM CumSan c
LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
GROUP BY c.MaCum, c.TenCum
ORDER BY c.MaCum;
```
*Giải thích:* Kết hợp `LEFT JOIN` và `SUM(CASE WHEN ...)` trên một lượt quét duy nhất để tổng hợp đồng thời trạng thái sẵn sàng/bảo trì và cơ cấu môn thể thao tại từng cụm, bảo đảm cụm chưa có sân trả về `0`.

**Q07. Danh sách cụm sân kèm người quản lý phụ trách**
```sql
SELECT c.MaCum,
       c.TenCum,
       c.DiaChi,
       c.SoDienThoai AS DienThoaiCum,
       c.GioMoCua,
       c.GioDongCua,
       n.HoTen AS TenQuanLy,
       n.SoDienThoai AS DienThoaiQuanLy,
       c.TrangThai
FROM CumSan c
INNER JOIN NguoiDung n ON n.MaNguoiDung = c.MaQuanLy
ORDER BY c.TenCum;
```

**Q08. Top 5 khung giờ có đơn giá cao nhất toàn hệ thống**
```sql
SELECT TOP (5)
       c.TenCum,
       k.LoaiSan,
       k.LoaiNgay,
       k.TenKhungGio,
       k.GioBatDau,
       k.GioKetThuc,
       k.DonGiaGio
FROM KhungGioGia k
INNER JOIN CumSan c ON c.MaCum = k.MaCum
WHERE k.TrangThai = 1
ORDER BY k.DonGiaGio DESC, k.MaKhungGio;
```

**Q09. Danh sách tài khoản có vai trò Quản lý (`QuanLy`) đang hoạt động**
```sql
SELECT n.MaNguoiDung,
       n.TenDangNhap,
       n.HoTen,
       n.Email,
       n.SoDienThoai
FROM NguoiDung n
INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
WHERE v.TenVaiTro = 'QuanLy'
  AND n.TrangThai = 1
ORDER BY n.HoTen;
```

**Q10. Thống kê số lượng khách hàng theo hạng thành viên và giới tính**
```sql
SELECT HangThanhVien,
       GioiTinh,
       COUNT(*) AS SoKhachHang
FROM KhachHang
WHERE TrangThai = 1
GROUP BY HangThanhVien, GioiTinh
ORDER BY HangThanhVien, SoKhachHang DESC;
```

**Q11 ★. Tìm các sân đang trống trong ngày `@Ngay` và khung giờ `@GioBatDau – @GioKetThuc`**
```sql
SELECT s.MaSan,
       s.MaSoSan,
       c.TenCum,
       s.LoaiSan,
       s.GiaCoBan
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang'
  AND c.TrangThai = 1
  AND c.GioMoCua <= @GioBatDau
  AND c.GioDongCua >= @GioKetThuc
  AND NOT EXISTS (
      SELECT 1
      FROM DatSan d
      WHERE d.MaSan = s.MaSan
        AND d.NgayDat = @Ngay
        AND d.TrangThai <> 'Huy'
        AND d.GioBatDau < @GioKetThuc
        AND d.GioKetThuc > @GioBatDau
  )
ORDER BY c.TenCum, s.MaSoSan;
```
*Giải thích:* Kiểm tra đồng thời sân đang `SanSang`, cụm đang hoạt động, khung giờ tìm kiếm nằm gọn trong `GioMoCua..GioDongCua`, và không tồn tại bất kỳ phiếu `DatSan` (khác `'Huy'`) nào giao khoảng `[GioBatDau, GioKetThuc)`.

**Q12 ★. Danh sách lịch đặt sân trong ngày `@Ngay` kèm thông tin khách và sân**
```sql
SELECT d.MaPhieuDat,
       c.TenCum,
       s.MaSoSan,
       s.LoaiSan,
       kh.HoTen AS TenKhachHang,
       kh.SoDienThoai,
       d.GioBatDau,
       d.GioKetThuc,
       d.TienSan,
       d.TienCoc,
       d.TrangThai
FROM DatSan d
INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
INNER JOIN CumSan c ON c.MaCum = s.MaCum
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
WHERE d.NgayDat = @Ngay
  AND d.TrangThai <> 'Huy'
ORDER BY c.TenCum, d.GioBatDau, s.MaSoSan;
```

**Q13 ★. Thống kê số lượt đặt sân, tổng tiền sân dự kiến và tiền cọc theo tháng trong năm `@Nam`**
```sql
SELECT MONTH(NgayDat) AS Thang,
       COUNT(*) AS SoLuotDat,
       SUM(TienSan) AS TongTienSanDuKien,
       SUM(TienCoc) AS TongTienCocCamKet
FROM DatSan
WHERE TrangThai <> 'Huy'
  AND NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayDat)
ORDER BY Thang;
```
*Giải thích:* Dùng khoảng bán mở `[DATEFROMPARTS(@Nam,1,1), DATEFROMPARTS(@Nam+1,1,1))` để tận dụng chỉ mục trên `NgayDat` (SARGable), loại bỏ các phiếu đã hủy. Tiền cọc được tổng hợp riêng trên `DatSan` để phân biệt với doanh thu thực thu ở `Q21`.

**Q14. Tìm kiếm phiếu đặt sân theo tên hoặc số điện thoại khách hàng**
```sql
SELECT d.MaPhieuDat,
       kh.HoTen,
       kh.SoDienThoai,
       s.MaSoSan,
       d.NgayDat,
       d.GioBatDau,
       d.GioKetThuc,
       d.TrangThai
FROM DatSan d
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
WHERE kh.HoTen LIKE N'%' + @TuKhoa + N'%'
   OR kh.SoDienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY d.NgayDat DESC, d.GioBatDau DESC;
```

**Q15. Top 5 sân được đặt nhiều lượt nhất trong năm `@Nam`**
```sql
SELECT TOP (5)
       s.MaSan,
       s.MaSoSan,
       c.TenCum,
       s.LoaiSan,
       COUNT(d.MaDatSan) AS SoLuotDat
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
INNER JOIN DatSan d ON d.MaSan = s.MaSan
WHERE d.TrangThai <> 'Huy'
  AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan
ORDER BY SoLuotDat DESC, s.MaSan;
```

---

### 5.3. Nhóm 2: Ngô Đức Thành (`Q16 – Q30`)

#### Bảng tổng hợp `Q16 – Q30`

| Mã | Mô tả nghiệp vụ | Bảng liên quan | Kỹ thuật SQL chính |
|---|---|---|---|
| **Q16** | Danh sách dụng cụ và tổng số lượng đã cho thuê (kể cả dụng cụ chưa có lượt thuê) | `DungCu`, `CumSan`, `ThueDungCu` | `LEFT JOIN`, `COALESCE(SUM(...), 0)` |
| **Q17** | Danh sách dụng cụ đang được thuê chưa trả (`DangThue`) kèm phiếu đặt và khách hàng | `ThueDungCu`, `DatSan`, `KhachHang`, `DungCu` | `INNER JOIN` 4 bảng |
| **Q18** | Thống kê số mặt hàng, tổng tồn kho và tổng khả dụng theo từng loại dụng cụ | `DungCu` | `GROUP BY`, `COUNT`, `SUM` |
| **Q19** | Top 5 khách hàng đặt sân hoàn thành nhiều giờ chơi nhất trong năm `@Nam` | `KhachHang`, `DatSan` | `TOP (5)`, `DATEDIFF(MINUTE, ...)`, `SUM` |
| **Q20** | Danh sách dụng cụ bị ghi nhận hư hỏng (`HuHong`) kèm tiền bồi thường dự kiến | `ThueDungCu`, `DatSan`, `KhachHang`, `DungCu` | `INNER JOIN` 4 bảng, tính tiền bồi thường |
| **Q21** ★ | Báo cáo doanh thu thực thu đủ 12 tháng trong năm `@Nam` (tháng không thu hiển thị `0`) | `ThanhToan`, `HoaDon` | `CTE (VALUES 1..12)`, `LEFT JOIN`, `COALESCE` |
| **Q22** | Danh sách hóa đơn đã phát hành còn dư nợ (chưa thu hoặc thu một phần) | `HoaDon`, `DatSan`, `ThanhToan` | `LEFT JOIN`, `GROUP BY`, `HAVING` |
| **Q23** | Danh sách hóa đơn quá hạn thanh toán tại ngày `@Ngay` và vẫn còn dư nợ | `HoaDon`, `DatSan`, `KhachHang`, `ThanhToan` | `WHERE HanThanhToan < @Ngay`, `HAVING` |
| **Q24** | Chi tiết các khoản thu của một hóa đơn kèm mã phiếu đặt sân | `HoaDon`, `ChiTietHoaDon`, `DatSan` | `INNER JOIN` 3 bảng |
| **Q25** | Tổng hợp tiền thực thu theo phương thức thanh toán trong tháng `@Thang/@Nam` | `ThanhToan`, `HoaDon` | `DATEFROMPARTS`, `DATEADD`, `GROUP BY` |
| **Q26** | Cơ cấu giá trị hóa đơn phát hành theo nhóm khoản thu (`TienSan` / `ThueDungCu` / `BoiThuongHuHong` / `PhuThu`) | `ChiTietHoaDon`, `HoaDon` | `INNER JOIN`, `SUM`, `GROUP BY` |
| **Q27** ★ | Danh sách phiếu bảo trì sân/dụng cụ chưa hoàn tất sắp xếp theo ưu tiên giảm dần | `BaoTriSan`, `SanTheThao`, `DungCu`, `CumSan` | `LEFT JOIN`, `COALESCE`, `CASE WHEN` |
| **Q28** | Thống kê tổng chi phí bảo trì đã hoàn tất theo từng tháng trong năm `@Nam` | `BaoTriSan` | `MONTH`, `SUM`, `GROUP BY` |
| **Q29** | Danh sách thông báo đã đăng có hiệu lực giao với cửa sổ 7 ngày tới tính từ `@Ngay` | `ThongBao` | `DATEADD`, kiểm tra giao khoảng ngày |
| **Q30** ★ | Báo cáo tổng hợp MIS tháng: Doanh thu thực thu + Công nợ cuối kỳ + Số phiếu bảo trì | `HoaDon`, `ThanhToan`, `BaoTriSan` | Đa `CTE` độc lập, `CROSS JOIN` |

#### Chi tiết SQL Server `Q16 – Q30`

**Q16. Danh sách dụng cụ và tổng số lượng đã cho thuê hợp lệ**
```sql
SELECT dc.MaDungCu,
       c.TenCum,
       dc.TenDungCu,
       dc.LoaiDungCu,
       dc.SoLuongTong,
       dc.SoLuongKhaDung,
       COALESCE(SUM(t.SoLuong), 0) AS TongSoLuongDaThue
FROM DungCu dc
INNER JOIN CumSan c ON c.MaCum = dc.MaCum
LEFT JOIN ThueDungCu t
       ON t.MaDungCu = dc.MaDungCu
      AND t.TrangThai <> 'Huy'
GROUP BY dc.MaDungCu, c.TenCum, dc.TenDungCu, dc.LoaiDungCu, dc.SoLuongTong, dc.SoLuongKhaDung
ORDER BY TongSoLuongDaThue DESC, dc.MaDungCu;
```
*Giải thích:* Điều kiện `t.TrangThai <> 'Huy'` đặt ngay trong mệnh đề `ON` của `LEFT JOIN` để những dụng cụ mới nhập kho chưa từng được thuê vẫn hiển thị với `TongSoLuongDaThue = 0`.

**Q17. Danh sách các dụng cụ đang được thuê chưa trả (`TrangThai = 'DangThue'`)**
```sql
SELECT t.MaThue,
       d.MaPhieuDat,
       kh.HoTen AS TenKhachHang,
       kh.SoDienThoai,
       dc.TenDungCu,
       t.SoLuong,
       t.ThoiGianGiao
FROM ThueDungCu t
INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'DangThue'
ORDER BY t.ThoiGianGiao ASC, t.MaThue;
```

**Q18. Thống kê tồn kho và số lượng khả dụng theo loại dụng cụ**
```sql
SELECT LoaiDungCu,
       COUNT(*) AS SoMatHang,
       SUM(SoLuongTong) AS TongTonKho,
       SUM(SoLuongKhaDung) AS TongKhaDung
FROM DungCu
WHERE TrangThai = 1
GROUP BY LoaiDungCu
ORDER BY TongTonKho DESC;
```

**Q19. Top 5 khách hàng đặt sân hoàn thành nhiều giờ chơi nhất trong năm `@Nam`**
```sql
SELECT TOP (5)
       kh.MaKhachHang,
       kh.HoTen,
       kh.HangThanhVien,
       COUNT(d.MaDatSan) AS SoLuotHoanThanh,
       CAST(SUM(DATEDIFF(MINUTE, d.GioBatDau, d.GioKetThuc)) / 60.0 AS DECIMAL(10,2)) AS TongGioChoi
FROM KhachHang kh
INNER JOIN DatSan d ON d.MaKhachHang = kh.MaKhachHang
WHERE d.TrangThai = 'HoanThanh'
  AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY kh.MaKhachHang, kh.HoTen, kh.HangThanhVien
ORDER BY TongGioChoi DESC, kh.MaKhachHang;
```

**Q20. Danh sách dụng cụ bị hư hỏng (`TrangThai = 'HuHong'`) kèm chi phí bồi thường dự kiến**
```sql
SELECT t.MaThue,
       d.MaPhieuDat,
       kh.HoTen AS TenKhachHang,
       dc.TenDungCu,
       t.SoLuong,
       dc.GiaBoiThuong,
       (t.SoLuong * dc.GiaBoiThuong) AS TienBoiThuongDuKien,
       t.ThoiGianTra
FROM ThueDungCu t
INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'HuHong'
ORDER BY t.ThoiGianTra DESC, t.MaThue;
```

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
*Giải thích:* Bảng ảo `VALUES (1)..(12)` đảm bảo biểu đồ báo cáo năm luôn trả về đủ 12 tháng kể cả tháng chưa phát sinh giao dịch thu tiền (`0`). Doanh thu được ghi nhận theo `ThanhToan.NgayThanhToan` (dòng tiền thực thu).

**Q22. Danh sách hóa đơn đã phát hành còn dư nợ**
```sql
SELECT h.MaHoaDon,
       d.MaPhieuDat,
       h.NgayLap,
       h.HanThanhToan,
       h.TongTien,
       COALESCE(SUM(t.SoTien), 0) AS DaThu,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
GROUP BY h.MaHoaDon, d.MaPhieuDat, h.NgayLap, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.HanThanhToan ASC, h.MaHoaDon;
```

**Q23. Danh sách hóa đơn quá hạn thanh toán tại ngày `@Ngay`**
```sql
SELECT h.MaHoaDon,
       d.MaPhieuDat,
       kh.HoTen AS TenKhachHang,
       kh.SoDienThoai,
       h.HanThanhToan,
       DATEDIFF(DAY, h.HanThanhToan, @Ngay) AS SoNgayQuaHan,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
  AND h.HanThanhToan < @Ngay
GROUP BY h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.HanThanhToan ASC, h.MaHoaDon;
```

**Q24. Chi tiết các khoản thu của một hóa đơn `@MaHoaDon` (JOIN 3 bảng)**
```sql
SELECT h.MaHoaDon,
       d.MaPhieuDat,
       h.NgayLap,
       c.LoaiKhoan,
       c.TenKhoan,
       c.SoLuong,
       c.DonGia,
       c.ThanhTien
FROM HoaDon h
INNER JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
WHERE h.MaHoaDon = @MaHoaDon
ORDER BY c.MaChiTiet;
```

**Q25. Tổng hợp tiền thực thu theo phương thức thanh toán trong tháng `@Thang/@Nam`**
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

**Q26. Cơ cấu giá trị hóa đơn phát hành theo nhóm khoản thu trong năm `@Nam`**
```sql
SELECT c.LoaiKhoan,
       COUNT(*) AS SoDongChiTiet,
       SUM(c.ThanhTien) AS TongGiaTri
FROM ChiTietHoaDon c
INNER JOIN HoaDon h ON h.MaHoaDon = c.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
  AND h.NgayLap >= DATEFROMPARTS(@Nam, 1, 1)
  AND h.NgayLap < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY c.LoaiKhoan
ORDER BY TongGiaTri DESC;
```

**Q27 ★. Danh sách phiếu bảo trì sân/dụng cụ chưa hoàn tất theo mức độ ưu tiên**
```sql
SELECT b.MaBaoTri,
       cs.TenCum,
       CASE WHEN b.MaSan IS NOT NULL THEN N'Sân' ELSE N'Dụng cụ' END AS PhanLoai,
       COALESCE(s.MaSoSan, dc.TenDungCu) AS DoiTuongBaoTri,
       b.TieuDe,
       b.NgayBao,
       b.MucUuTien,
       CASE b.MucUuTien
           WHEN 3 THEN N'Cao'
           WHEN 2 THEN N'Vừa'
           ELSE N'Thấp'
       END AS TenMucUuTien,
       b.TrangThai
FROM BaoTriSan b
LEFT JOIN SanTheThao s ON s.MaSan = b.MaSan
LEFT JOIN DungCu dc ON dc.MaDungCu = b.MaDungCu
LEFT JOIN CumSan cs ON cs.MaCum = COALESCE(s.MaCum, dc.MaCum)
WHERE b.TrangThai IN ('Moi', 'DangXuLy')
ORDER BY b.MucUuTien DESC, b.NgayBao ASC, b.MaBaoTri;
```
*Giải thích:* Phiếu có `MucUuTien` cao (`3 - Cao`) được xếp lên đầu hàng đợi; nếu cùng mức ưu tiên thì sắp theo `NgayBao ASC` để xử lý phiếu tồn đọng lâu hơn trước. Ràng buộc `CK_BaoTri_DoiTuong` bảo đảm luôn xác định được duy nhất 1 sân hoặc 1 dụng cụ và cụm sân tương ứng.

**Q28. Thống kê tổng chi phí bảo trì đã hoàn tất theo từng tháng trong năm `@Nam`**
```sql
SELECT MONTH(NgayHoanTat) AS Thang,
       COUNT(*) AS SoPhieuHoanTat,
       SUM(ChiPhi) AS TongChiPhiBaoTri
FROM BaoTriSan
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
       MaCum,
       MaKhachHang,
       NgayBatDau,
       NgayKetThuc
FROM ThongBao
WHERE TrangThai = 'DaDang'
  AND NgayKetThuc >= @Ngay
  AND NgayBatDau < DATEADD(DAY, 7, @Ngay)
ORDER BY NgayBatDau ASC, MaThongBao;
```
*Giải thích:* Kiểm tra giao giữa hai khoảng thời gian: khoảng hiệu lực `[NgayBatDau, NgayKetThuc]` của thông báo và cửa sổ 7 ngày `[@Ngay, @Ngay + 6 ngày]`.

**Q30 ★. Báo cáo tổng hợp MIS theo tháng: Doanh thu thực thu + Công nợ cuối kỳ + Số phiếu bảo trì**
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
BaoTriTrongKy AS (
    SELECT COUNT(*) AS SoPhieuBaoTri
    FROM BaoTriSan
    WHERE NgayBao >= @TuNgay
      AND NgayBao < @DenNgay
)
SELECT YEAR(@TuNgay) AS Nam,
       MONTH(@TuNgay) AS Thang,
       a.DoanhThu AS DoanhThuThucThu,
       b.CongNo AS CongNoCuoiKy,
       c.SoPhieuBaoTri AS SoPhieuBaoTriPhatSinh
FROM ThuTrongKy a
CROSS JOIN NoCuoiKy b
CROSS JOIN BaoTriTrongKy c;
```
*Giải thích:* Với kỳ báo cáo tháng 12/2026, tham số truyền vào là `@TuNgay = '2026-12-01'`, `@DenNgay = '2027-01-01'`. Việc tách 3 nhánh tổng hợp thành các CTE độc lập trước khi `CROSS JOIN` giúp loại bỏ hoàn toàn lỗi **tích Đề-các (Cartesian product / fan-trap)** khi JOIN trực tiếp giữa `HoaDon`, `ThanhToan` và `BaoTriSan`.

---

### 5.4. Kịch bản kiểm thử logic truy vấn dự kiến

| Kịch bản kiểm thử (Edge Case) | Truy vấn liên quan | Kết quả thiết kế kỳ vọng |
|---|---|---|
| Cụm sân mới tạo chưa có sân nào | `Q02`, `Q06` | Cụm vẫn xuất hiện với `TongSan = 0`, `SanSanSang = 0` (không bị rơi mất do `INNER JOIN`). |
| Đặt sân sát mép khung giờ đã đặt (`18:00–20:00` vs `20:00–21:00`) | `Q11` | Không báo trùng lịch vì điều kiện giao là bất đẳng thức nghiêm ngặt (`GioBatDau < @GioKetThuc AND GioKetThuc > @GioBatDau`). |
| Dụng cụ mới nhập kho chưa ai thuê | `Q16` | Vẫn liệt kê dụng cụ với `TongSoLuongDaThue = 0`. |
| Khách làm hỏng dụng cụ khi trả | `Q20`, `Q24`, `Q26` | Hiện dòng `HuHong` ở `Q20` và dòng `BoiThuongHuHong` trong hóa đơn (`Q24`, `Q26`). |
| Hóa đơn ở trạng thái `Nhap` hoặc trả nhiều lần | `Q21`, `Q22`, `Q23` | Bỏ qua hoàn toàn hóa đơn `Nhap`; hóa đơn trả một phần có `ConNo = TongTien - SUM(SoTien)`. |
| Hóa đơn lập tháng 11, trả tiền nốt vào tháng 12 | `Q21`, `Q30` | Báo cáo tháng 11 ghi nhận công nợ cuối kỳ; báo cáo tháng 12 ghi nhận doanh thu thực thu phần mới thu. |
| Tháng chưa có giao dịch thu tiền nào | `Q21`, `Q30` | `Q21` vẫn trả đủ 12 dòng với tháng đó bằng `0`; `Q30` trả `DoanhThuThucThu = 0`. |
| Phiếu bảo trì cùng mức ưu tiên cao nhưng báo vào các ngày khác nhau | `Q27` | Xếp mức ưu tiên `3` trước, sau đó phiếu có `NgayBao` cũ hơn lên trước. |

---

### 5.5. Script SQL Server: DDL Tạo 14 Bảng, Chỉ mục & Dữ liệu Mẫu (`Schema.sql`)

#### 5.5.1. Script tạo cấu trúc 14 bảng & chỉ mục (`CREATE TABLE` & `CREATE INDEX`)

```sql
-- ============================================================
-- HỆ THỐNG MIS: CỤM SÂN THỂ THAO & CHO THUÊ DỤNG CỤ (SQL SERVER)
-- 14 THỰC THỂ CHUẨN HÓA + RÀNG BUỘC TOÀN VẸN + CHỈ MỤC
-- ============================================================

-- 1. VaiTro
CREATE TABLE VaiTro (
    MaVaiTro    INT IDENTITY(1,1) PRIMARY KEY,
    TenVaiTro   VARCHAR(20)   NOT NULL UNIQUE CHECK (TenVaiTro IN ('Admin','QuanLy','KhachHang')),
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

-- 3. CumSan
CREATE TABLE CumSan (
    MaCum       INT IDENTITY(1,1) PRIMARY KEY,
    TenCum      NVARCHAR(100) NOT NULL UNIQUE,
    DiaChi      NVARCHAR(250) NOT NULL,
    MaQuanLy    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    SoDienThoai VARCHAR(15)   NULL,
    GioMoCua    TIME(0)       NOT NULL DEFAULT '05:00:00',
    GioDongCua  TIME(0)       NOT NULL DEFAULT '23:00:00',
    TrangThai   BIT           NOT NULL DEFAULT 1,
    CONSTRAINT CK_CumSan_Gio CHECK (GioDongCua > GioMoCua)
);

-- 4. SanTheThao
CREATE TABLE SanTheThao (
    MaSan     INT IDENTITY(1,1) PRIMARY KEY,
    MaCum     INT           NOT NULL REFERENCES CumSan(MaCum),
    MaSoSan   VARCHAR(20)   NOT NULL,
    LoaiSan   VARCHAR(20)   NOT NULL CHECK (LoaiSan IN ('CauLong','Pickleball')),
    GiaCoBan  DECIMAL(18,0) NOT NULL CHECK (GiaCoBan >= 0),
    TrangThai VARCHAR(20)   NOT NULL DEFAULT 'SanSang' CHECK (TrangThai IN ('SanSang','BaoTri','Ngung')),
    MoTa      NVARCHAR(255) NULL,
    CONSTRAINT UQ_San_Cum_MaSo UNIQUE (MaCum, MaSoSan)
);

-- 5. KhachHang
CREATE TABLE KhachHang (
    MaKhachHang   INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDung   INT           NULL REFERENCES NguoiDung(MaNguoiDung),
    HoTen         NVARCHAR(100) NOT NULL,
    SoDienThoai   VARCHAR(15)   NOT NULL UNIQUE,
    CCCD          VARCHAR(12)   NULL,
    GioiTinh      NVARCHAR(10)  NOT NULL DEFAULT N'Nam' CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác')),
    HangThanhVien VARCHAR(15)   NOT NULL DEFAULT 'Thuong' CHECK (HangThanhVien IN ('Thuong','VIP')),
    TrangThai     BIT           NOT NULL DEFAULT 1,
    NgayTao       DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);
CREATE UNIQUE INDEX UQ_KhachHang_MaNguoiDung ON KhachHang(MaNguoiDung) WHERE MaNguoiDung IS NOT NULL;

-- 6. KhungGioGia
CREATE TABLE KhungGioGia (
    MaKhungGio  INT IDENTITY(1,1) PRIMARY KEY,
    MaCum       INT           NOT NULL REFERENCES CumSan(MaCum),
    LoaiSan     VARCHAR(20)   NOT NULL CHECK (LoaiSan IN ('CauLong','Pickleball')),
    LoaiNgay    VARCHAR(15)   NOT NULL CHECK (LoaiNgay IN ('NgayThuong','CuoiTuan')),
    TenKhungGio NVARCHAR(60)  NOT NULL,
    GioBatDau   TIME(0)       NOT NULL,
    GioKetThuc  TIME(0)       NOT NULL,
    DonGiaGio   DECIMAL(18,0) NOT NULL CHECK (DonGiaGio >= 0),
    TrangThai   BIT           NOT NULL DEFAULT 1,
    CONSTRAINT CK_KhungGio_Gio CHECK (GioKetThuc > GioBatDau)
);

-- 7. DatSan
CREATE TABLE DatSan (
    MaDatSan    INT IDENTITY(1,1) PRIMARY KEY,
    MaSan       INT           NOT NULL REFERENCES SanTheThao(MaSan),
    MaKhachHang INT           NOT NULL REFERENCES KhachHang(MaKhachHang),
    MaNguoiTao  INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaPhieuDat  VARCHAR(30)   NOT NULL UNIQUE,
    NgayDat     DATE          NOT NULL,
    GioBatDau   TIME(0)       NOT NULL,
    GioKetThuc  TIME(0)       NOT NULL,
    TienSan     DECIMAL(18,0) NOT NULL CHECK (TienSan >= 0),
    TienCoc     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TienCoc >= 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'ChoXacNhan' CHECK (TrangThai IN ('ChoXacNhan','DaXacNhan','DangChoi','HoanThanh','Huy')),
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu      NVARCHAR(255) NULL,
    CONSTRAINT CK_DatSan_Gio CHECK (GioKetThuc > GioBatDau)
);

-- 8. DungCu
CREATE TABLE DungCu (
    MaDungCu       INT IDENTITY(1,1) PRIMARY KEY,
    MaCum          INT           NOT NULL REFERENCES CumSan(MaCum),
    TenDungCu      NVARCHAR(100) NOT NULL,
    LoaiDungCu     VARCHAR(20)   NOT NULL CHECK (LoaiDungCu IN ('VotCauLong','VotPickleball','Giay','BongCau','PhuKien')),
    SoLuongTong    INT           NOT NULL CHECK (SoLuongTong >= 0),
    SoLuongKhaDung INT           NOT NULL CHECK (SoLuongKhaDung >= 0),
    DonGiaThue     DECIMAL(18,0) NOT NULL CHECK (DonGiaThue >= 0),
    GiaBoiThuong   DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (GiaBoiThuong >= 0),
    TrangThai      BIT           NOT NULL DEFAULT 1,
    CONSTRAINT UQ_DungCu_Cum_Ten UNIQUE (MaCum, TenDungCu),
    CONSTRAINT CK_DungCu_Kho CHECK (SoLuongKhaDung <= SoLuongTong)
);

-- 9. ThueDungCu
CREATE TABLE ThueDungCu (
    MaThue       INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL REFERENCES DatSan(MaDatSan),
    MaDungCu     INT           NOT NULL REFERENCES DungCu(MaDungCu),
    SoLuong      INT           NOT NULL CHECK (SoLuong > 0),
    DonGiaApDung DECIMAL(18,0) NOT NULL CHECK (DonGiaApDung >= 0),
    ThoiGianGiao DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    ThoiGianTra  DATETIME2(0)  NULL,
    TrangThai    VARCHAR(15)   NOT NULL DEFAULT 'DangThue' CHECK (TrangThai IN ('DangThue','DaTra','HuHong','Huy')),
    GhiChu       NVARCHAR(255) NULL,
    CONSTRAINT CK_ThueDungCu_ThoiGian CHECK (ThoiGianTra IS NULL OR ThoiGianTra >= ThoiGianGiao)
);

-- 10. HoaDon
CREATE TABLE HoaDon (
    MaHoaDon     INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL UNIQUE REFERENCES DatSan(MaDatSan),
    MaNguoiLap   INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    NgayLap      DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    HanThanhToan DATE          NOT NULL,
    TongTien     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai    VARCHAR(20)   NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaPhatHanh')),
    CONSTRAINT CK_HoaDon_Han CHECK (HanThanhToan >= CAST(NgayLap AS DATE))
);

-- 11. ChiTietHoaDon
CREATE TABLE ChiTietHoaDon (
    MaChiTiet INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon  INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaThue    INT           NULL REFERENCES ThueDungCu(MaThue),
    LoaiKhoan VARCHAR(20)   NOT NULL CHECK (LoaiKhoan IN ('TienSan','ThueDungCu','BoiThuongHuHong','PhuThu')),
    TenKhoan  NVARCHAR(120) NOT NULL,
    SoLuong   DECIMAL(10,2) NOT NULL CHECK (SoLuong >= 0),
    DonGia    DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    ThanhTien AS CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0)) PERSISTED
);

-- 12. ThanhToan
CREATE TABLE ThanhToan (
    MaThanhToan   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon      INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaNguoiThu    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaBienLai     VARCHAR(40)   NOT NULL UNIQUE,
    SoTien        DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
    PhuongThuc    VARCHAR(20)   NOT NULL CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan','ViDienTu')),
    NgayThanhToan DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu        NVARCHAR(255) NULL
);

-- 13. BaoTriSan
CREATE TABLE BaoTriSan (
    MaBaoTri    INT IDENTITY(1,1) PRIMARY KEY,
    MaSan       INT            NULL REFERENCES SanTheThao(MaSan),
    MaDungCu    INT            NULL REFERENCES DungCu(MaDungCu),
    MaNguoiBao  INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaNguoiXuLy INT            NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    MoTa        NVARCHAR(1000) NOT NULL,
    MucUuTien   TINYINT        NOT NULL DEFAULT 2 CHECK (MucUuTien BETWEEN 1 AND 3),
    TrangThai   VARCHAR(20)    NOT NULL DEFAULT 'Moi' CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy')),
    NgayBao     DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    NgayHoanTat DATETIME2(0)   NULL,
    ChiPhi      DECIMAL(18,0)  NOT NULL DEFAULT 0 CHECK (ChiPhi >= 0),
    CONSTRAINT CK_BaoTri_DoiTuong CHECK (
        (MaSan IS NOT NULL AND MaDungCu IS NULL) OR
        (MaSan IS NULL     AND MaDungCu IS NOT NULL)
    ),
    CONSTRAINT CK_BaoTri_Ngay CHECK (NgayHoanTat IS NULL OR NgayHoanTat >= NgayBao)
);

-- 14. ThongBao
CREATE TABLE ThongBao (
    MaThongBao  INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDang INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    NoiDung     NVARCHAR(2000) NOT NULL,
    DoiTuong    VARCHAR(15)    NOT NULL CHECK (DoiTuong IN ('TatCa','CumSan','KhachHang')),
    MaCum       INT            NULL REFERENCES CumSan(MaCum),
    MaKhachHang INT            NULL REFERENCES KhachHang(MaKhachHang),
    NgayBatDau  DATE           NOT NULL,
    NgayKetThuc DATE           NOT NULL,
    TrangThai   VARCHAR(15)    NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaDang','Huy')),
    CONSTRAINT CK_ThongBao_Ngay CHECK (NgayKetThuc >= NgayBatDau),
    CONSTRAINT CK_ThongBao_PhamVi CHECK (
        (DoiTuong = 'TatCa'     AND MaCum IS NULL     AND MaKhachHang IS NULL) OR
        (DoiTuong = 'CumSan'    AND MaCum IS NOT NULL AND MaKhachHang IS NULL) OR
        (DoiTuong = 'KhachHang' AND MaCum IS NULL     AND MaKhachHang IS NOT NULL)
    )
);

-- Chỉ mục tối ưu truy vấn
CREATE INDEX IX_DatSan_San_Ngay_Gio ON DatSan(MaSan, NgayDat, GioBatDau, GioKetThuc) INCLUDE (TrangThai);
CREATE INDEX IX_KhungGioGia_Cum_Loai ON KhungGioGia(MaCum, LoaiSan, LoaiNgay, TrangThai);
CREATE INDEX IX_ThueDungCu_DatSan_TrangThai ON ThueDungCu(MaDatSan, TrangThai) INCLUDE (MaDungCu, SoLuong);
CREATE INDEX IX_HoaDon_TrangThai_Han ON HoaDon(TrangThai, HanThanhToan) INCLUDE (MaDatSan, TongTien, NgayLap);
CREATE INDEX IX_ThanhToan_Ngay_HoaDon ON ThanhToan(NgayThanhToan, MaHoaDon) INCLUDE (SoTien, PhuongThuc);
CREATE INDEX IX_BaoTriSan_TrangThai_UuTien ON BaoTriSan(TrangThai, MucUuTien DESC, NgayBao ASC);
CREATE INDEX IX_ThongBao_TrangThai_HieuLuc ON ThongBao(TrangThai, NgayBatDau, NgayKetThuc);
```

#### 5.5.2. Script tạo dữ liệu mẫu (`INSERT INTO` cho 14 thực thể)

```sql
-- 1. VaiTro
INSERT INTO VaiTro (TenVaiTro, MoTa) VALUES
('Admin',     N'Quản trị toàn hệ thống cụm sân'),
('QuanLy',    N'Quản lý cụm sân được phân công'),
('KhachHang', N'Khách hàng tra cứu sân, đặt sân và xem hóa đơn');

-- 2. NguoiDung (MatKhauHash minh họa chuỗi BCrypt)
INSERT INTO NguoiDung (MaVaiTro, TenDangNhap, MatKhauHash, HoTen, Email, SoDienThoai) VALUES
(1, 'admin_khang', '$2a$10$demoHashAdmin0000000000000000000000000000000', N'Đặng Đoàn Minh Khang', 'khang@sportmis.vn', '0902511027'),
(2, 'ql_thanh',    '$2a$10$demoHashQL1000000000000000000000000000000000', N'Ngô Đức Thành',        'thanh@sportmis.vn', '0902511035'),
(2, 'ql_nam',      '$2a$10$demoHashQL2000000000000000000000000000000000', N'Phạm Hoàng Nam',       'nam@sportmis.vn',   '0903000003'),
(3, 'kh_minh',     '$2a$10$demoHashKH1000000000000000000000000000000000', N'Trần Quang Minh',      'minh@gmail.com',    '0918000001'),
(3, 'kh_vy',       '$2a$10$demoHashKH2000000000000000000000000000000000', N'Nguyễn Thảo Vy',       'vy@gmail.com',      '0918000002');

-- 3. CumSan
INSERT INTO CumSan (TenCum, DiaChi, MaQuanLy, SoDienThoai) VALUES
(N'Cụm Sân Thủ Đức',    N'18 Hoàng Diệu 2, TP. Thủ Đức, TP.HCM',       2, '0283811111'),
(N'Cụm Sân Bình Thạnh', N'90 Xô Viết Nghệ Tĩnh, Bình Thạnh, TP.HCM',   3, '0283822222');

-- 4. SanTheThao
INSERT INTO SanTheThao (MaCum, MaSoSan, LoaiSan, GiaCoBan, TrangThai, MoTa) VALUES
(1, 'CL-01', 'CauLong',    90000,  'SanSang', N'Thảm Yonex tiêu chuẩn thi đấu'),
(1, 'CL-02', 'CauLong',    90000,  'SanSang', N'Thảm PVC chống trượt, đèn LED chống chói'),
(1, 'PB-01', 'Pickleball', 160000, 'SanSang', N'Sân mái che, sơn Acrylic 7 lớp'),
(2, 'PB-02', 'Pickleball', 180000, 'BaoTri',  N'Đang sơn lại vạch kẻ sân'),
(2, 'CL-03', 'CauLong',    100000, 'SanSang', N'Sân trong nhà có điều hòa');

-- 5. KhachHang
INSERT INTO KhachHang (MaNguoiDung, HoTen, SoDienThoai, CCCD, GioiTinh, HangThanhVien) VALUES
(4,    N'Trần Quang Minh', '0918000001', '079098001122', N'Nam', 'VIP'),
(5,    N'Nguyễn Thảo Vy',  '0918000002', '079199003344', N'Nữ',  'Thuong'),
(NULL, N'Lê Hoàng Phúc',   '0918000003', NULL,           N'Nam', 'Thuong');

-- 6. KhungGioGia
INSERT INTO KhungGioGia (MaCum, LoaiSan, LoaiNgay, TenKhungGio, GioBatDau, GioKetThuc, DonGiaGio) VALUES
(1, 'CauLong',    'NgayThuong', N'Giờ thường',         '05:00:00', '17:00:00', 80000),
(1, 'CauLong',    'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 120000),
(1, 'Pickleball', 'NgayThuong', N'Giờ thường',         '05:00:00', '17:00:00', 140000),
(1, 'Pickleball', 'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 200000),
(2, 'CauLong',    'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 120000),
(2, 'Pickleball', 'CuoiTuan',   N'Giờ vàng cuối tuần', '16:00:00', '22:00:00', 220000);

-- 7. DatSan
INSERT INTO DatSan (MaSan, MaKhachHang, MaNguoiTao, MaPhieuDat, NgayDat, GioBatDau, GioKetThuc, TienSan, TienCoc, TrangThai) VALUES
(1, 1, 2, 'DS-202612-001', '2026-12-29', '18:00:00', '20:00:00', 240000, 100000, 'HoanThanh'),
(3, 2, 2, 'DS-202612-002', '2026-12-29', '19:00:00', '20:00:00', 200000, 100000, 'DangChoi'),
(5, 3, 3, 'DS-202612-003', '2026-12-28', '17:00:00', '19:00:00', 240000, 100000, 'HoanThanh');

-- 8. DungCu (SoLuongKhaDung phản ánh thực tế các lượt đang thuê/hỏng)
INSERT INTO DungCu (MaCum, TenDungCu, LoaiDungCu, SoLuongTong, SoLuongKhaDung, DonGiaThue, GiaBoiThuong) VALUES
(1, N'Vợt Cầu lông Yonex Astrox',        'VotCauLong',    20, 20, 40000, 1200000),
(1, N'Vợt Pickleball Joola Perseus',     'VotPickleball', 12, 10, 60000, 1800000),
(1, N'Giày Cầu lông Mizuno Wave',        'Giay',          15, 15, 30000, 900000),
(2, N'Bộ Bóng Pickleball Franklin (3q)', 'BongCau',       30, 29, 25000, 150000);

-- 9. ThueDungCu
INSERT INTO ThueDungCu (MaDatSan, MaDungCu, SoLuong, DonGiaApDung, ThoiGianGiao, ThoiGianTra, TrangThai, GhiChu) VALUES
(1, 1, 2, 40000, '2026-12-29 17:55:00', '2026-12-29 20:02:00', 'DaTra',    N'Khách trả đủ, vợt nguyên vẹn'),
(2, 2, 2, 60000, '2026-12-29 18:55:00', NULL,                  'DangThue', N'Đang sử dụng tại sân PB-01'),
(3, 4, 1, 25000, '2026-12-28 16:55:00', '2026-12-28 19:05:00', 'HuHong',   N'Bị nứt vỡ 2 quả khi trả');

-- 10. HoaDon
INSERT INTO HoaDon (MaDatSan, MaNguoiLap, NgayLap, HanThanhToan, TongTien, TrangThai) VALUES
(1, 2, '2026-12-29 20:05:00', '2026-12-29', 320000, 'DaPhatHanh'),
(3, 3, '2026-12-28 19:10:00', '2026-12-28', 415000, 'DaPhatHanh');

-- 11. ChiTietHoaDon (HĐ1: 240.000 + 80.000 = 320.000; HĐ2: 240.000 + 25.000 + 150.000 = 415.000)
INSERT INTO ChiTietHoaDon (MaHoaDon, MaThue, LoaiKhoan, TenKhoan, SoLuong, DonGia) VALUES
(1, NULL, 'TienSan',         N'Tiền sân CL-01 (18h00–20h00)',               2, 120000),
(1, 1,    'ThueDungCu',      N'Thuê 2 Vợt Cầu lông Yonex Astrox',           2, 40000),
(2, NULL, 'TienSan',         N'Tiền sân CL-03 (17h00–19h00)',               2, 120000),
(2, 3,    'ThueDungCu',      N'Thuê 1 Bộ Bóng Pickleball Franklin (3q)',    1, 25000),
(2, 3,    'BoiThuongHuHong', N'Bồi thường hỏng Bộ Bóng Pickleball Franklin',1, 150000);

-- 12. ThanhToan (HĐ1 trả đủ 320.000; HĐ2 mới cọc 100.000 -> còn nợ 315.000 quá hạn ngày 28/12)
INSERT INTO ThanhToan (MaHoaDon, MaNguoiThu, MaBienLai, SoTien, PhuongThuc, NgayThanhToan, GhiChu) VALUES
(1, 2, 'BL-202612-001', 100000, 'ChuyenKhoan', '2026-12-29 10:15:00', N'Đối trừ tiền cọc giữ sân'),
(1, 2, 'BL-202612-002', 220000, 'TienMat',     '2026-12-29 20:06:00', N'Thanh toán phần còn lại tại quầy'),
(2, 3, 'BL-202612-003', 100000, 'ViDienTu',    '2026-12-28 11:00:00', N'MoMo - Tiền cọc giữ sân');

-- 13. BaoTriSan
INSERT INTO BaoTriSan (MaSan, MaDungCu, MaNguoiBao, MaNguoiXuLy, TieuDe, MoTa, MucUuTien, TrangThai, NgayBao, NgayHoanTat, ChiPhi) VALUES
(4,    NULL, 3, 3, N'Sơn lại vạch sân PB-02',       N'Vạch biên bị mờ do mưa tạt',                   2, 'DangXuLy', '2026-12-28 08:30:00', NULL,                  0),
(NULL, 4,    3, 3, N'Kiểm tra và thay thế bóng hỏng',N'Loại bỏ bộ bóng nứt sau lượt DS-202612-003', 1, 'HoanTat',  '2026-12-28 19:30:00', '2026-12-29 09:00:00', 120000);

-- 14. ThongBao
INSERT INTO ThongBao (MaNguoiDang, TieuDe, NoiDung, DoiTuong, MaCum, MaKhachHang, NgayBatDau, NgayKetThuc, TrangThai) VALUES
(1, N'Ưu đãi giờ thấp điểm Tết 2027',    N'Giảm 20% giá sân khung giờ 09h00–15h00 tại tất cả cụm sân.', 'TatCa',  NULL, NULL, '2026-12-28', '2027-01-05', 'DaDang'),
(2, N'Lịch kiểm tra đèn Cụm Thủ Đức',    N'Sân CL-02 tạm bảo trì hệ thống đèn vào sáng 31/12/2026.',   'CumSan', 1,    NULL, '2026-12-29', '2026-12-31', 'DaDang');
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
- **C# WinForms** chỉ làm nhiệm vụ thu thập dữ liệu nhập tại quầy, hiển thị sơ đồ lịch đặt sân trực quan, kiểm tra định dạng cơ bản phía client, gửi request HTTP/JSON kèm JWT và xuất hóa đơn/báo cáo Excel–PDF. Client **không giữ chuỗi kết nối (connection string)** tới SQL Server.
- **Java Spring Boot** là **Single Source of Truth** cho toàn bộ quy tắc nghiệp vụ, kiểm soát trùng lịch sân, trừ/nhập kho dụng cụ trong `@Transactional`, phân quyền RBAC và bảo mật dữ liệu. Nếu về sau mở rộng thêm ứng dụng đặt sân Web hoặc Mobile cho người chơi thì toàn bộ logic vẫn dùng chung một lõi API.

### 6.2. Bảng phân vai công nghệ

| Thành phần hệ thống | Công nghệ đảm nhiệm | Lý do lựa chọn và trách nhiệm cụ thể |
|---|---|---|
| **RESTful API & Routing** | Java Spring Boot (Spring Web) | Chuẩn hóa giao tiếp JSON qua HTTP (`GET/POST/PUT/PATCH`), tách rời tầng giao diện và cơ sở dữ liệu. |
| **Xác thực & Phân quyền** | Java Spring Security + JWT + BCrypt | Xác thực tập trung, kiểm tra chữ ký token, vai trò (`Admin`/`QuanLy`/`KhachHang`) và phạm vi cụm sân (`CumSan.MaQuanLy`) trên từng request. |
| **Xử lý nghiệp vụ & Transaction** | Java Service (`@Transactional`) | Thực hiện đồng bộ khóa sân chống double-booking, trừ/hoàn kho `DungCu`, lập hóa đơn và chặn thu vượt dư nợ. |
| **Truy cập CSDL** | Spring Data JPA / JDBC Template | Ánh xạ 14 thực thể, dùng truy vấn tham số hóa chống SQL Injection và thực thi tối ưu bộ truy vấn báo cáo (`Q01–Q30`). |
| **Ứng dụng Desktop** | C# WinForms | Tối ưu cho nhân viên lễ tân/quản lý sân thao tác nhanh tại quầy (chọn slot giờ trống, giao/trả vợt giày, thu tiền nhanh, xuất báo cáo). |
| **Giao tiếp API từ Client** | C# `HttpClient` + `System.Text.Json` | Gửi request bất đồng bộ (`async/await`), đính kèm `Bearer <JWT>`, xử lý chuẩn mã lỗi HTTP (`400/401/403/404/409`). |
| **Xuất báo cáo tài liệu** | Java tổng hợp số liệu; C# định dạng xuất | Server tính toán số liệu thống kê chuẩn theo quyền; C# kết xuất bảng biểu ra file Excel/PDF phục vụ in biên lai và báo cáo. |
| **Lưu trữ & Truy vấn** | Microsoft SQL Server | Hệ quản trị CSDL quan hệ mạnh về ràng buộc toàn vẹn (`CHECK`, `PERSISTED COMPUTED`, Filtered Index), CTE và tổng hợp T-SQL. |

### 6.3. Thiết kế các nhóm REST API dự kiến

| Nhóm API (Base Path) | Endpoint tiêu biểu | Phương thức | Nghiệp vụ xử lý |
|---|---|---|---|
| **Auth & Users** (`/api/auth`, `/api/users`) | `/login`, `/me`, `/users`, `/users/{id}/status` | `POST`, `GET`, `PUT`, `PATCH` | Đăng nhập cấp JWT, quản lý tài khoản & vai trò (`F01–F02`). |
| **Cụm sân & Sân** (`/api/cum-san`, `/api/san`) | `/cum-san`, `/san`, `/san/trong` | `GET`, `POST`, `PUT`, `PATCH` | CRUD cụm sân, sân thể thao, tra cứu sân trống theo ngày/giờ (`F03–F04`, `F07`). |
| **Khung giờ giá & Khách hàng** (`/api/khung-gio-gia`, `/api/khach-hang`) | `/khung-gio-gia`, `/khach-hang`, `/khach-hang/{id}/link-account` | `GET`, `POST`, `PUT` | Cấu hình bảng giá theo khung giờ, quản lý hồ sơ khách hàng & liên kết tài khoản (`F05–F06`). |
| **Đặt sân** (`/api/dat-san`) | `/dat-san`, `/dat-san/{id}/trang-thai`, `/dat-san/{id}/huy` | `GET`, `POST`, `PATCH` | Tạo phiếu đặt sân chống trùng giờ, check-in/check-out, hủy lịch (`F08–F10`). |
| **Kho & Thuê Dụng cụ** (`/api/dung-cu`, `/api/thue-dung-cu`) | `/dung-cu`, `/thue-dung-cu`, `/thue-dung-cu/{id}/hoan-tra` | `GET`, `POST`, `PUT`, `PATCH` | Quản lý tồn kho, xuất giao dụng cụ theo lượt đặt, xác nhận trả hoặc hư hỏng (`F11–F13`). |
| **Hóa đơn & Thanh toán** (`/api/hoa-don`, `/api/thanh-toan`) | `/hoa-don/tu-dat-san/{id}`, `/hoa-don/{id}/phat-hanh`, `/hoa-don/{id}/thanh-toan` | `GET`, `POST`, `PATCH` | Sinh hóa đơn tự động, phát hành khóa sửa, ghi nhận thu tiền & cấp biên lai (`F14–F16`). |
| **Bảo trì & Thông báo** (`/api/bao-tri`, `/api/thong-bao`) | `/bao-tri`, `/bao-tri/{id}/xu-ly`, `/thong-bao`, `/thong-bao/hieu-luc` | `GET`, `POST`, `PATCH` | Lập/xử lý phiếu bảo trì sân/dụng cụ, đăng và lọc thông báo (`F17–F18`). |
| **Báo cáo & Dashboard** (`/api/bao-cao`) | `/dashboard`, `/doanh-thu`, `/cong-no`, `/tong-hop-thang` | `GET` | Trả số liệu KPI, biểu đồ 12 tháng và báo cáo tổng hợp MIS (`F19–F20`). |

### 6.4. Thiết kế bảo mật và toàn vẹn dữ liệu

1. **Mã hóa mật khẩu & Phiên JWT:**
   - Mật khẩu băm bằng `BCrypt` (work factor chuẩn $\ge 10$) với salt ngẫu nhiên trên mỗi tài khoản; không giải mã ngược và không bao giờ trả `MatKhauHash` trong Response DTO.
   - JWT được ký phía Java Server (HS256/RS256) với thời hạn ngắn; khi request đến, Filter kiểm tra lại `TrangThai` hiện hành của `NguoiDung` và `VaiTro` để thu hồi hiệu lực ngay nếu tài khoản bị khóa.
2. **Kiểm soát truy cập theo phạm vi dữ liệu (Data-Scope Authorization):**
   - `Admin`: Không giới hạn cụm sân.
   - `QuanLy`: Mọi truy vấn ghi/đọc trên `SanTheThao`, `DatSan`, `DungCu`, `ThueDungCu`, `HoaDon`, `ThanhToan`, `BaoTriSan`, `ThongBao` đều bắt buộc đối chiếu `CumSan.MaQuanLy = currentUserId`.
   - `KhachHang`: Chỉ truy cập bản ghi gắn với `KhachHang.MaNguoiDung = currentUserId`.
3. **Bảo vệ dữ liệu cá nhân (PII) & An toàn giao tiếp:**
   - Che một phần số `CCCD` và `SoDienThoai` khi hiển thị danh sách tổng hợp; chỉ trả đầy đủ cho tài khoản có quyền xem chi tiết hồ sơ.
   - Giao tiếp giữa WinForms và Spring Boot bắt buộc chạy qua HTTPS; mọi truy vấn SQL dùng Parameterized Query để triệt tiêu SQL Injection.

### 6.5. Cấu trúc tổ chức mã nguồn dự kiến (Design Blueprint)

**Backend Java Spring Boot (`sport-court-api/`):**
```text
sport-court-api/
├── pom.xml                               # Khai báo Spring Web, Security, Data JPA, SQL Server Driver, JWT
└── src/main/
    ├── java/vn/sport/mis/
    │   ├── config/                       # Cấu hình CORS, Security, Jackson, Timezone (Asia/Ho_Chi_Minh)
    │   ├── security/                     # JwtTokenProvider, JwtAuthFilter, CustomUserDetailsService
    │   ├── entity/                       # 14 lớp @Entity ánh xạ 1-1 với 14 bảng SQL Server + Enum
    │   ├── repository/                   # JpaRepository và @Query / NativeQuery cho báo cáo Q01–Q30
    │   ├── dto/                          # Request/Response DTO tách biệt khỏi Entity
    │   ├── service/                      # Logic nghiệp vụ, Transaction khóa sân/kho, phân quyền cụm
    │   ├── controller/                   # REST Controllers tiếp nhận request và trả chuẩn HTTP Status
    │   └── exception/                    # GlobalExceptionHandler, BusinessException (400/403/404/409)
    └── resources/
        └── application.yml               # Cấu hình kết nối SQL Server, JPA, JWT secret (biến môi trường)
```

**Client C# WinForms (`SportCourtMIS.sln`):**
```text
SportCourtMIS.sln
└── SportCourtMIS.WinForms/
    ├── Program.cs                        # Điểm khởi chạy ứng dụng và điều hướng Login → Main
    ├── Models/                           # Các lớp DTO ánh xạ JSON từ Java REST API
    ├── Services/                         # ApiClient (HttpClient), AuthSessionService, ExportService (Excel/PDF)
    ├── Forms/                            # Các Form điều phối lịch sân, kho dụng cụ, thu ngân, báo cáo (không nối trực tiếp DB)
    └── Utils/                            # Validate input, định dạng tiền VND, xử lý lỗi API tập trung
```

*(Lưu ý: Cây thư mục trên là kiến trúc thiết kế phục vụ giai đoạn lập trình sau buổi báo cáo thiết kế.)*

### 6.6. Chuyển đổi ER/RR sang Lớp Java & Enum (Project IntelliJ)

Theo yêu cầu thiết kế hướng đối tượng trên IntelliJ IDEA, 14 thực thể và các miền giá trị cố định được ánh xạ thành **Các lớp Enum** và **14 lớp Entity/Model Java** như sau:

#### a) Danh sách Enum chuẩn hóa

| Tên Enum Java | Giá trị hằng (`Enum Constants`) | Bảng / Thuộc tính sử dụng |
|---|---|---|
| `TenVaiTro` | `ADMIN`, `QUAN_LY`, `KHACH_HANG` | `VaiTro.TenVaiTro` |
| `LoaiSan` | `CAU_LONG`, `PICKLEBALL` | `SanTheThao.LoaiSan`, `KhungGioGia.LoaiSan` |
| `TrangThaiSan` | `SAN_SANG`, `BAO_TRI`, `NGUNG` | `SanTheThao.TrangThai` |
| `GioiTinh` | `NAM`, `NU`, `KHAC` | `KhachHang.GioiTinh` |
| `HangThanhVien` | `THUONG`, `VIP` | `KhachHang.HangThanhVien` |
| `LoaiNgayGia` | `NGAY_THUONG`, `CUOI_TUAN` | `KhungGioGia.LoaiNgay` |
| `TrangThaiDatSan` | `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `DANG_CHOI`, `HOAN_THANH`, `HUY` | `DatSan.TrangThai` |
| `LoaiDungCu` | `VOT_CAU_LONG`, `VOT_PICKLEBALL`, `GIAY`, `BONG_CAU`, `PHU_KIEN` | `DungCu.LoaiDungCu` |
| `TrangThaiThueDungCu` | `DANG_THUE`, `DA_TRA`, `HU_HONG`, `HUY` | `ThueDungCu.TrangThai` |
| `TrangThaiHoaDon` | `NHAP`, `DA_PHAT_HANH` | `HoaDon.TrangThai` |
| `LoaiKhoanThu` | `TIEN_SAN`, `THUE_DUNG_CU`, `BOI_THUONG_HU_HONG`, `PHU_THU` | `ChiTietHoaDon.LoaiKhoan` |
| `PhuongThucThanhToan` | `TIEN_MAT`, `CHUYEN_KHOAN`, `VI_DIEN_TU` | `ThanhToan.PhuongThuc` |
| `MucUuTienBaoTri` | `THAP(1)`, `VUA(2)`, `CAO(3)` | `BaoTriSan.MucUuTien` |
| `TrangThaiBaoTri` | `MOI`, `DANG_XU_LY`, `HOAN_TAT`, `HUY` | `BaoTriSan.TrangThai` |
| `DoiTuongThongBao` | `TAT_CA`, `CUM_SAN`, `KHACH_HANG` | `ThongBao.DoiTuong` |
| `TrangThaiThongBao` | `NHAP`, `DA_DANG`, `HUY` | `ThongBao.TrangThai` |

#### b) Bảng ánh xạ 14 Quan hệ (RR) sang Lớp Java (`vn.sport.mis.entity`)

| STT | Lớp Java (`vn.sport.mis.entity`) | Khóa chính | Thuộc tính tham chiếu đối tượng (`@ManyToOne` / `@OneToOne` / `@OneToMany`) | Thuộc tính mô tả & kiểu Java chính |
|---:|---|---|---|---|
| 1 | `VaiTro` | `Integer maVaiTro` | `List<NguoiDung> danhSachNguoiDung` | `TenVaiTro tenVaiTro`, `String moTa`, `Boolean trangThai`, `LocalDateTime ngayTao`, `LocalDateTime ngayCapNhat` |
| 2 | `NguoiDung` | `Integer maNguoiDung` | `VaiTro vaiTro`, `KhachHang khachHang` (`0..1`) | `String tenDangNhap`, `String matKhauHash`, `String hoTen`, `String email`, `String soDienThoai`, `Boolean trangThai`, `LocalDateTime ngayTao` |
| 3 | `CumSan` | `Integer maCum` | `NguoiDung quanLy`, `List<SanTheThao>`, `List<KhungGioGia>`, `List<DungCu>` | `String tenCum`, `String diaChi`, `String soDienThoai`, `LocalTime gioMoCua`, `LocalTime gioDongCua`, `Boolean trangThai` |
| 4 | `SanTheThao` | `Integer maSan` | `CumSan cumSan`, `List<DatSan>`, `List<BaoTriSan>` | `String maSoSan`, `LoaiSan loaiSan`, `BigDecimal giaCoBan`, `TrangThaiSan trangThai`, `String moTa` |
| 5 | `KhachHang` | `Integer maKhachHang` | `NguoiDung nguoiDung` (nullable), `List<DatSan>` | `String hoTen`, `String soDienThoai`, `String cccd`, `GioiTinh gioiTinh`, `HangThanhVien hangThanhVien`, `Boolean trangThai`, `LocalDateTime ngayTao` |
| 6 | `KhungGioGia` | `Integer maKhungGio` | `CumSan cumSan` | `LoaiSan loaiSan`, `LoaiNgayGia loaiNgay`, `String tenKhungGio`, `LocalTime gioBatDau`, `LocalTime gioKetThuc`, `BigDecimal donGiaGio`, `Boolean trangThai` |
| 7 | `DatSan` | `Integer maDatSan` | `SanTheThao sanTheThao`, `KhachHang khachHang`, `NguoiDung nguoiTao`, `List<ThueDungCu>`, `HoaDon hoaDon` (`0..1`) | `String maPhieuDat`, `LocalDate ngayDat`, `LocalTime gioBatDau`, `LocalTime gioKetThuc`, `BigDecimal tienSan`, `BigDecimal tienCoc`, `TrangThaiDatSan trangThai`, `LocalDateTime ngayTao`, `String ghiChu` |
| 8 | `DungCu` | `Integer maDungCu` | `CumSan cumSan`, `List<ThueDungCu>`, `List<BaoTriSan>` | `String tenDungCu`, `LoaiDungCu loaiDungCu`, `Integer soLuongTong`, `Integer soLuongKhaDung`, `BigDecimal donGiaThue`, `BigDecimal giaBoiThuong`, `Boolean trangThai` |
| 9 | `ThueDungCu` | `Integer maThue` | `DatSan datSan`, `DungCu dungCu` | `Integer soLuong`, `BigDecimal donGiaApDung`, `LocalDateTime thoiGianGiao`, `LocalDateTime thoiGianTra`, `TrangThaiThueDungCu trangThai`, `String ghiChu` |
| 10 | `HoaDon` | `Integer maHoaDon` | `DatSan datSan`, `NguoiDung nguoiLap`, `List<ChiTietHoaDon>`, `List<ThanhToan>` | `LocalDateTime ngayLap`, `LocalDate hanThanhToan`, `BigDecimal tongTien`, `TrangThaiHoaDon trangThai` |
| 11 | `ChiTietHoaDon` | `Integer maChiTiet` | `HoaDon hoaDon`, `ThueDungCu thueDungCu` (nullable) | `LoaiKhoanThu loaiKhoan`, `String tenKhoan`, `BigDecimal soLuong`, `BigDecimal donGia`, `BigDecimal thanhTien` |
| 12 | `ThanhToan` | `Integer maThanhToan` | `HoaDon hoaDon`, `NguoiDung nguoiThu` | `String maBienLai`, `BigDecimal soTien`, `PhuongThucThanhToan phuongThuc`, `LocalDateTime ngayThanhToan`, `String ghiChu` |
| 13 | `BaoTriSan` | `Integer maBaoTri` | `SanTheThao sanTheThao` (nullable), `DungCu dungCu` (nullable), `NguoiDung nguoiBao`, `NguoiDung nguoiXuLy` (nullable) | `String tieuDe`, `String moTa`, `MucUuTienBaoTri mucUuTien`, `TrangThaiBaoTri trangThai`, `LocalDateTime ngayBao`, `LocalDateTime ngayHoanTat`, `BigDecimal chiPhi` |
| 14 | `ThongBao` | `Integer maThongBao` | `NguoiDung nguoiDang`, `CumSan cumSan` (nullable), `KhachHang khachHang` (nullable) | `String tieuDe`, `String noiDung`, `DoiTuongThongBao doiTuong`, `LocalDate ngayBatDau`, `LocalDate ngayKetThuc`, `TrangThaiThongBao trangThai` |

---

## 📌 PHẦN 7. GHI CHÚ PHẠM VI BÁO CÁO

### 7.1. Giới hạn phạm vi buổi báo cáo (Thứ Ba, 29/12/2026)

1. Buổi báo cáo chỉ nghiệm thu **bản thiết kế Hệ thống Thông tin Quản lý (MIS)**: phân tích bài toán, mô hình **14 thực thể**, lược đồ **ERD & RR**, đặc tả **20 chức năng (`F01–F20`)**, luồng nghiệp vụ & sơ đồ tuần tự, kiến trúc 3 tầng (**Java Spring Boot + C# WinForms + SQL Server**), ánh xạ **Java Entity/Enum** và **30 câu truy vấn SQL (`Q01–Q30`)** (chia đều 15 câu/thành viên).
2. Toàn bộ cấu trúc thư mục Java/C# và các nhóm API trong Phần 6 mang tính **định hướng thiết kế kỹ thuật**, chưa phải mã nguồn ứng dụng đã hoàn thiện.
3. Các câu T-SQL và script `CREATE TABLE` / `INSERT INTO` trong Phần 5 đã được đối chiếu tĩnh khớp 100% tên bảng, tên cột và kiểu dữ liệu với mô hình 14 thực thể tại Phần 2; ở giai đoạn triển khai tiếp theo, nhóm sẽ tiến hành thực thi kiểm thử hiệu năng với dữ liệu mẫu trên SQL Server.
