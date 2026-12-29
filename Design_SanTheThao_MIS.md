# THIẾT KẾ HỆ THỐNG THÔNG TIN QUẢN LÝ (MIS)
# Đề tài: Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ

| Thông tin chung | Chi tiết |
|---|---|
| Tên đề tài | Hệ thống Thông tin Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ |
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

Sự phát triển mạnh mẽ của phong trào Cầu lông và Pickleball kéo theo nhu cầu quản lý các cụm sân thể thao cho thuê theo giờ kết hợp dịch vụ cho thuê dụng cụ (vợt, giày, bóng/cầu). Tuy nhiên, đa phần các chủ cụm sân vừa và nhỏ hiện nay vẫn vận hành thủ công bằng sổ giấy, bảng tính Excel hoặc tin nhắn Zalo, dẫn đến nhiều bất cập:

1. **Xung đột lịch đặt sân (Double-booking):** Ghi chép lịch rời rạc dễ dẫn đến việc hai khách hàng cùng đặt trùng một sân trong cùng khung giờ cao điểm (17h00–21h00), gây mất uy tín và khó xử lý tại quầy.
2. **Nhầm lẫn bảng giá theo khung giờ và loại sân:** Giá thuê sân Cầu lông và Pickleball khác nhau, đồng thời thay đổi giữa giờ hành chính, giờ cao điểm (giờ vàng) và cuối tuần. Tính tay bằng Excel dễ áp sai đơn giá khi khách chơi nối tiếp qua hai khung giờ.
3. **Thất thoát dụng cụ cho thuê:** Khi khách thuê vợt, giày hoặc bóng kèm theo lượt đặt sân, việc không theo dõi chặt chẽ số lượng tồn kho khả dụng và tình trạng hoàn trả (`DangThue`, `DaTra`, `HuHong`) gây thất thoát tài sản và khó quy trách nhiệm bồi thường.
4. **Khó kiểm soát tiền cọc, công nợ và thanh toán nhiều đợt:** Khách đặt sân thường chuyển khoản cọc trước một phần và thanh toán phần còn lại (tiền sân + tiền thuê dụng cụ + phụ thu) sau khi chơi xong; sổ tay khó tổng hợp chính xác dòng tiền thực thu theo ngày/tháng.
5. **Thiếu số liệu quản trị (MIS):** Chủ cụm sân khó thống kê tỷ lệ lấp đầy sân theo khung giờ vàng/thường, doanh thu từng loại sân, mức độ hao mòn/chi phí bảo trì mặt sân và tần suất sử dụng dụng cụ để ra quyết định đầu tư mở rộng.

Hệ thống **MIS Quản lý Cụm Sân Thể thao & Cho thuê Dụng cụ** được thiết kế nhằm tập trung hóa dữ liệu trên **SQL Server**, chuẩn hóa quy tắc đặt sân – tính giá – kiểm soát kho dụng cụ tại tầng **Java Spring Boot API**, và cung cấp ứng dụng **C# WinForms** phục vụ điều hành tại quầy và báo cáo quản trị.

### 1.2. Mục tiêu hệ thống

- **Số hóa trọn vẹn quy trình đặt sân & cho thuê dụng cụ:** Quản lý liên thông từ cấu hình cụm sân, sân thể thao, khung giờ giá, tiếp nhận đặt sân (kiểm tra trùng lịch tuyệt đối), xuất kho dụng cụ thuê, check-in/check-out, lập hóa đơn đến thanh toán và trả dụng cụ.
- **Tự động hóa tính tiền theo khung giờ và lưu vết Snapshot:** Đảm bảo giá sân và giá thuê dụng cụ trên phiếu đặt sân và hóa đơn đã phát hành được chốt tại thời điểm giao dịch, không bị sai lệch khi bảng giá thay đổi về sau.
- **Quản lý tồn kho dụng cụ theo thời gian thực:** Theo dõi chính xác `SoLuongTong` và `SoLuongKhaDung`, tự động trừ khi xuất thuê và hoàn kho khi khách trả đúng hạn, ghi nhận khoản bồi thường nếu hư hỏng/mất.
- **Minh bạch tài chính – công nợ – tiền cọc:** Phân biệt rõ tiền cọc đặt sân, doanh thu thực thu từ hóa đơn (`ThanhToan`) và công nợ còn lại của các đơn chưa tất toán.
- **Hỗ trợ ra quyết định quản trị (MIS) & Phân quyền chặt chẽ:** Cung cấp báo cáo hiệu suất khai thác sân, khung giờ cao điểm, doanh thu 12 tháng, chi phí bảo trì sân và phân quyền dữ liệu theo `Admin`, `QuanLy` (theo cụm sân phụ trách) và `KhachHang`.

### 1.3. Đối tượng sử dụng và ma trận phân quyền

Hệ thống phục vụ **3 nhóm vai trò** chuẩn hóa trong bảng `VaiTro`:

| Vai trò (`TenVaiTro`) | Mô tả đối tượng | Phạm vi dữ liệu được phép | Quyền hạn nghiệp vụ chính |
|---|---|---|---|
| **Admin** (Chủ chuỗi sân / Quản trị viên) | Chủ sở hữu hệ thống cụm sân | Toàn bộ cụm sân, sân, khách hàng, dụng cụ, hóa đơn và báo cáo toàn hệ thống | Quản trị tài khoản và vai trò; CRUD toàn bộ danh mục (`CumSan`, `KhungGioGia`, `DungCu`); phân công `MaQuanLy` cho từng cụm; xem/xử lý mọi giao dịch và báo cáo tổng hợp. |
| **QuanLy** (Nhân viên / Quản lý cụm sân) | Nhân sự trực quầy, điều phối cụm sân | Chỉ các sân, lịch đặt sân, thuê dụng cụ, hóa đơn, thanh toán, bảo trì và thông báo thuộc cụm có `CumSan.MaQuanLy = currentUserId` | Quản lý sân và khách hàng tại cụm phụ trách; xác nhận đặt sân, check-in/check-out, giao/nhận dụng cụ thuê; lập và phát hành hóa đơn; thu tiền & xuất biên lai; lập phiếu bảo trì sân; đăng thông báo phạm vi cụm/khách hàng. |
| **KhachHang** (Người chơi / Thành viên) | Khách hàng có tài khoản liên kết (`KhachHang.MaNguoiDung`) | Chỉ dữ liệu lịch đặt sân, dụng cụ thuê, hóa đơn và lịch sử thanh toán của chính `MaKhachHang` đó | Tra cứu sân trống theo ngày/giờ, gửi yêu cầu đặt sân và đăng ký thuê dụng cụ; xem hóa đơn, công nợ, biên lai của mình; nhận thông báo khuyến mãi/lịch bảo trì sân. |

> **Nguyên tắc phân quyền bắt buộc:** Mọi kiểm tra vai trò và phạm vi cụm sân (`MaQuanLy`) đều thực thi tại tầng **Java Spring Boot API** thông qua JWT và Service Guard trước khi truy vấn SQL Server.

### 1.4. Phạm vi chức năng – 12 phân hệ chính

| STT | Phân hệ | Thực thể liên quan | Mô tả chi tiết phạm vi nghiệp vụ |
|---:|---|---|---|
| 01 | **Đăng nhập & Phân quyền** | `VaiTro`, `NguoiDung` | Xác thực BCrypt, cấp JWT token, kiểm tra trạng thái tài khoản/vai trò và phân quyền dữ liệu theo cụm sân. |
| 02 | **Quản lý Cụm sân** | `CumSan`, `NguoiDung` | Khai báo cụm sân, địa chỉ, giờ mở/đóng cửa, hotline và phân công nhân sự quản lý (`MaQuanLy`). |
| 03 | **Quản lý Sân thể thao** | `SanTheThao`, `CumSan` | Quản lý danh sách sân (`CauLong`, `Pickleball`), loại mặt sân, giá niêm yết cơ bản và trạng thái vận hành (`SanSang`, `BaoTri`, `Ngung`). |
| 04 | **Cấu hình Khung giờ giá** | `KhungGioGia`, `CumSan` | Thiết lập bảng giá linh hoạt theo cụm sân, loại sân, ngày áp dụng (`NgayThuong`, `CuoiTuan`) và khung giờ (`GioBatDau`–`GioKetThuc`). |
| 05 | **Quản lý Khách hàng** | `KhachHang`, `NguoiDung` | Lưu hồ sơ người chơi (họ tên, SĐT, CCCD/Email, hạng thành viên `Thuong`/`VIP`) và liên kết 1:1 tùy chọn với tài khoản `NguoiDung`. |
| 06 | **Đặt sân & Điều phối lịch** | `DatSan`, `SanTheThao`, `KhachHang`, `KhungGioGia` | Tiếp nhận đặt sân theo ngày và khung giờ (`GioBatDau`, `GioKetThuc`), kiểm tra chống trùng lịch sân, quản lý tiền cọc và check-in/check-out. |
| 07 | **Quản lý Kho Dụng cụ** | `DungCu` | Danh mục vợt cầu lông, vợt Pickleball, giày, bóng/cầu; theo dõi `SoLuongTong`, `SoLuongKhaDung`, đơn giá thuê và đơn giá bồi thường. |
| 08 | **Cho thuê & Hoàn trả Dụng cụ** | `ThueDungCu`, `DatSan`, `DungCu` | Gắn dụng cụ thuê vào phiếu đặt sân, trừ tồn kho khả dụng khi giao, cập nhật `DaTra` (hoàn kho) hoặc `HuHong` khi kết thúc lượt chơi. |
| 09 | **Lập & Quản lý Hóa đơn** | `HoaDon`, `ChiTietHoaDon`, `DatSan`, `ThueDungCu` | Tự động tổng hợp tiền sân + tiền thuê dụng cụ + phụ thu/bồi thường vào hóa đơn, phát hành và khóa chi tiết tính phí. |
| 10 | **Thanh toán & Công nợ** | `ThanhToan`, `HoaDon`, `NguoiDung` | Ghi nhận thanh toán nhiều đợt (`TienMat`, `ChuyenKhoan`, `ViDienTu`), sinh `MaBienLai` duy nhất, chặn thu vượt dư nợ. |
| 11 | **Bảo trì Sân & Dụng cụ** | `BaoTriSan`, `SanTheThao`, `DungCu`, `NguoiDung` | Ghi nhận sự cố rách lưới, bong mặt sân, hỏng đèn hoặc hư hỏng dụng cụ; theo dõi tiến độ xử lý và chi phí sửa chữa. |
| 12 | **Thông báo & Báo cáo MIS** | `ThongBao`, `CumSan`, và các bảng nghiệp vụ | Đăng thông báo lịch bảo trì/khuyến mãi theo đối tượng; thống kê tỷ lệ lấp đầy sân, khung giờ vàng, doanh thu thực thu, công nợ và chi phí bảo trì. |

### 1.5. Quy ước và luật nghiệp vụ cốt lõi

1. **Chống trùng lịch đặt sân (No-Overlap Rule):**
   - Tại cùng một `MaSan` và cùng `NgayDat`, không được phép tồn tại hai phiếu `DatSan` có trạng thái khác `'Huy'` mà khoảng thời gian `[GioBatDau, GioKetThuc)` giao nhau (`A.GioBatDau < B.GioKetThuc AND A.GioKetThuc > B.GioBatDau`).
   - Thời lượng đặt tối thiểu 60 phút; sân ở trạng thái `BaoTri` hoặc `Ngung` không cho phép tạo phiếu `DatSan` mới.
2. **Quy tắc tính giá sân theo khung giờ:**
   - Khi tạo `DatSan`, hệ thống tra cứu `KhungGioGia` khớp với `MaCum`, `LoaiSan` và ngày đặt để tính `TienSanDuKien` và lưu snapshot vào `DatSan.TienSan` (không bị thay đổi nếu bảng giá thay đổi sau đó).
3. **Quy tắc xuất/nhập kho dụng cụ cho thuê:**
   - Khi tạo `ThueDungCu` (`TrangThai = 'DangThue'`), kiểm tra `SoLuong <= DungCu.SoLuongKhaDung` và trừ `SoLuongKhaDung` trong cùng transaction.
   - Khi khách trả đủ (`TrangThai = 'DaTra'`), cộng lại `SoLuongKhaDung`; nếu `TrangThai = 'HuHong'`, không cộng lại vào kho khả dụng cho đến khi bảo trì/bổ sung, đồng thời phát sinh dòng `BoiThuongHuHong` trên `ChiTietHoaDon`.
4. **Đơn vị tiền tệ, Doanh thu thực thu & Công nợ:**
   - Toàn bộ tiền tệ dùng VND, kiểu `DECIMAL(18,0)`, làm tròn đến đồng.
   - `TienCoc` trên `DatSan` là khoản đảm bảo giữ sân; khi lập `HoaDon`, hệ thống ghi nhận tổng giá trị dịch vụ sử dụng và đối trừ các đợt `ThanhToan` thực tế. Doanh thu báo cáo MIS tính theo **thực thu** (`SUM(ThanhToan.SoTien)` của hóa đơn `DaPhatHanh`).
5. **Trạng thái suy diễn động:**
   - Các trạng thái *Quá hạn thanh toán* hay *Sân đang có khách* được suy diễn động theo thời điểm hiện tại (`@Ngay`, `@GioHienTai`) để tránh sai lệch dữ liệu lưu trữ.

---

## 🗃️ PHẦN 2. THIẾT KẾ CƠ SỞ DỮ LIỆU – ĐẶC TẢ 14 THỰC THỂ

### 2.1. Quy ước thiết kế lược đồ SQL Server

- **Số lượng thực thể:** Cố định **đúng 14 thực thể**, không tạo thêm bảng phụ ngoài phạm vi.
- **Đặt tên & khóa chính:** Tên bảng và tên cột viết tiếng Việt không dấu theo `PascalCase`; mọi bảng dùng khóa chính tự tăng `INT IDENTITY(1,1)`.
- **Kiểu dữ liệu chuẩn:** Chuỗi tiếng Việt dùng `NVARCHAR`, mã/SĐT/trạng thái dùng `VARCHAR`, tiền tệ dùng `DECIMAL(18,0)`, giờ dùng `TIME(0)`, ngày dùng `DATE`, dấu thời gian dùng `DATETIME2(0)` theo giờ Việt Nam (`UTC+7`).
- **Toàn vẹn tham chiếu:** Khóa ngoại mặc định `ON DELETE NO ACTION`; ưu tiên ngừng kích hoạt hoặc hủy (`TrangThai = 0` / `'Huy'`) thay cho xóa vật lý.

### 2.2. Thực thể 1: `VaiTro` – Vai trò người dùng

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaVaiTro` | `INT` | `PK, IDENTITY(1,1)` | Định danh duy nhất vai trò |
| `TenVaiTro` | `VARCHAR(20)` | `NOT NULL, UNIQUE, CHECK (TenVaiTro IN ('Admin','QuanLy','KhachHang'))` | Mã vai trò chuẩn RBAC |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Mô tả phạm vi quyền hạn |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Kích hoạt; `0`: Tạm khóa |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm khởi tạo |
| `NgayCapNhat` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm cập nhật gần nhất |

### 2.3. Thực thể 2: `NguoiDung` – Tài khoản hệ thống

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaNguoiDung` | `INT` | `PK, IDENTITY(1,1)` | Định danh tài khoản |
| `MaVaiTro` | `INT` | `FK → VaiTro(MaVaiTro), NOT NULL` | Vai trò của tài khoản |
| `TenDangNhap` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | Tên đăng nhập duy nhất |
| `MatKhauHash` | `VARCHAR(100)` | `NOT NULL` | Chuỗi băm BCrypt, không lưu mật khẩu gốc |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên hiển thị |
| `Email` | `VARCHAR(254)` | `NULL` | Email liên hệ |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Số điện thoại |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Hoạt động; `0`: Bị khóa |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Ngày tạo tài khoản |

### 2.4. Thực thể 3: `CumSan` – Cụm sân thể thao

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaCum` | `INT` | `PK, IDENTITY(1,1)` | Định danh cụm sân |
| `TenCum` | `NVARCHAR(100)` | `NOT NULL, UNIQUE` | Tên cụm sân (ví dụ: *Cụm Sân Thủ Đức*) |
| `DiaChi` | `NVARCHAR(250)` | `NOT NULL` | Địa chỉ cơ sở |
| `MaQuanLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Quản lý phụ trách cụm sân |
| `SoDienThoai` | `VARCHAR(15)` | `NULL` | Hotline đặt sân của cụm |
| `GioMoCua` | `TIME(0)` | `NOT NULL, DEFAULT '05:00:00'` | Giờ mở cửa hàng ngày |
| `GioDongCua` | `TIME(0)` | `NOT NULL, DEFAULT '23:00:00', CHECK (GioDongCua > GioMoCua)` | Giờ đóng cửa hàng ngày |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang hoạt động; `0`: Ngừng |

### 2.5. Thực thể 4: `SanTheThao` – Sân trong cụm

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaSan` | `INT` | `PK, IDENTITY(1,1)` | Định danh sân |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân chứa sân này |
| `MaSoSan` | `VARCHAR(20)` | `NOT NULL, UNIQUE (MaCum, MaSoSan)` | Ký hiệu sân (ví dụ: `CL-01`, `PB-02`) |
| `LoaiSan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiSan IN ('CauLong','Pickleball'))` | Môn thể thao của sân |
| `GiaCoBan` | `DECIMAL(18,0)` | `NOT NULL, CHECK (GiaCoBan >= 0)` | Giá thuê tham chiếu mỗi giờ (VND) |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'SanSang', CHECK (TrangThai IN ('SanSang','BaoTri','Ngung'))` | Trạng thái vận hành vật lý |
| `MoTa` | `NVARCHAR(255)` | `NULL` | Đặc điểm thảm sân, đèn chiếu sáng |

### 2.6. Thực thể 5: `KhachHang` – Khách hàng / Người chơi

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaKhachHang` | `INT` | `PK, IDENTITY(1,1)` | Định danh khách hàng |
| `MaNguoiDung` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL, UNIQUE WHERE MaNguoiDung IS NOT NULL` | Tài khoản đăng nhập (tùy chọn 0..1) |
| `HoTen` | `NVARCHAR(100)` | `NOT NULL` | Họ và tên khách hàng |
| `SoDienThoai` | `VARCHAR(15)` | `NOT NULL, UNIQUE` | Số điện thoại liên hệ chính |
| `CCCD` | `VARCHAR(12)` | `NULL` | Số CCCD (dùng xác minh khi thuê vợt cao cấp) |
| `GioiTinh` | `NVARCHAR(10)` | `NOT NULL, DEFAULT N'Nam', CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác'))` | Giới tính |
| `HangThanhVien` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'Thuong', CHECK (HangThanhVien IN ('Thuong','VIP'))` | Hạng thành viên |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang theo dõi; `0`: Ngừng |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Ngày lập hồ sơ |

### 2.7. Thực thể 6: `KhungGioGia` – Cấu hình bảng giá theo khung giờ

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaKhungGio` | `INT` | `PK, IDENTITY(1,1)` | Định danh cấu hình giá |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân áp dụng |
| `LoaiSan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiSan IN ('CauLong','Pickleball'))` | Loại sân áp dụng |
| `LoaiNgay` | `VARCHAR(15)` | `NOT NULL, CHECK (LoaiNgay IN ('NgayThuong','CuoiTuan'))` | Ngày thường (T2–T6) hay Cuối tuần (T7–CN) |
| `TenKhungGio` | `NVARCHAR(60)` | `NOT NULL` | Tên khung (ví dụ: *Giờ thường*, *Giờ vàng*) |
| `GioBatDau` | `TIME(0)` | `NOT NULL` | Giờ bắt đầu áp dụng |
| `GioKetThuc` | `TIME(0)` | `NOT NULL, CHECK (GioKetThuc > GioBatDau)` | Giờ kết thúc áp dụng |
| `DonGiaGio` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaGio >= 0)` | Đơn giá mỗi giờ trong khung này (VND) |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Đang áp dụng; `0`: Ngừng |

### 2.8. Thực thể 7: `DatSan` – Phiếu đặt sân

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDatSan` | `INT` | `PK, IDENTITY(1,1)` | Định danh phiếu đặt sân |
| `MaSan` | `INT` | `FK → SanTheThao(MaSan), NOT NULL` | Sân được đặt |
| `MaKhachHang` | `INT` | `FK → KhachHang(MaKhachHang), NOT NULL` | Khách hàng đặt sân |
| `MaNguoiTao` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân viên tạo hoặc tài khoản khách |
| `MaPhieuDat` | `VARCHAR(30)` | `NOT NULL, UNIQUE` | Mã phiếu hiển thị (ví dụ: `DS-202612-001`) |
| `NgayDat` | `DATE` | `NOT NULL` | Ngày chơi sân |
| `GioBatDau` | `TIME(0)` | `NOT NULL` | Giờ bắt đầu chơi |
| `GioKetThuc` | `TIME(0)` | `NOT NULL, CHECK (GioKetThuc > GioBatDau)` | Giờ kết thúc chơi |
| `TienSan` | `DECIMAL(18,0)` | `NOT NULL, CHECK (TienSan >= 0)` | Tiền sân chốt tại lúc đặt (snapshot) |
| `TienCoc` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TienCoc >= 0)` | Tiền cọc giữ sân |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'ChoXacNhan', CHECK (TrangThai IN ('ChoXacNhan','DaXacNhan','DangChoi','HoanThanh','Huy'))` | Trạng thái vòng đời đặt sân |
| `NgayTao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm lập phiếu |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Ghi chú yêu cầu thêm |

### 2.9. Thực thể 8: `DungCu` – Danh mục dụng cụ cho thuê

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaDungCu` | `INT` | `PK, IDENTITY(1,1)` | Định danh dụng cụ |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NOT NULL` | Cụm sân quản lý kho dụng cụ |
| `TenDungCu` | `NVARCHAR(100)` | `NOT NULL` | Tên dụng cụ (Vợt Yonex, Vợt Pickleball Joola, Giày...) |
| `LoaiDungCu` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiDungCu IN ('VotCauLong','VotPickleball','Giay','BongCau','PhuKien'))` | Phân loại dụng cụ |
| `SoLuongTong` | `INT` | `NOT NULL, CHECK (SoLuongTong >= 0)` | Tổng số lượng tài sản |
| `SoLuongKhaDung` | `INT` | `NOT NULL, CHECK (SoLuongKhaDung >= 0)` | Số lượng hiện sẵn sàng cho thuê ($\le$ `SoLuongTong`) |
| `DonGiaThue` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaThue >= 0)` | Giá thuê mỗi lượt chơi (VND) |
| `GiaBoiThuong` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (GiaBoiThuong >= 0)` | Mức bồi thường nếu làm hỏng/mất |
| `TrangThai` | `BIT` | `NOT NULL, DEFAULT 1` | `1`: Cho phép thuê; `0`: Ngừng |

### 2.10. Thực thể 9: `ThueDungCu` – Chi tiết thuê dụng cụ theo lượt đặt sân

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThue` | `INT` | `PK, IDENTITY(1,1)` | Định danh lượt thuê dụng cụ |
| `MaDatSan` | `INT` | `FK → DatSan(MaDatSan), NOT NULL` | Phiếu đặt sân gắn kèm |
| `MaDungCu` | `INT` | `FK → DungCu(MaDungCu), NOT NULL` | Dụng cụ được thuê |
| `SoLuong` | `INT` | `NOT NULL, CHECK (SoLuong > 0)` | Số lượng thuê |
| `DonGiaApDung` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGiaApDung >= 0)` | Giá thuê chốt tại thời điểm giao |
| `ThoiGianGiao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm xuất kho giao khách |
| `ThoiGianTra` | `DATETIME2(0)` | `NULL` | Thời điểm khách trả dụng cụ |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'DangThue', CHECK (TrangThai IN ('DangThue','DaTra','HuHong','Huy'))` | Tình trạng hoàn trả dụng cụ |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Ghi chú tình trạng lúc giao/nhận |

### 2.11. Thực thể 10: `HoaDon` – Hóa đơn thanh toán

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaHoaDon` | `INT` | `PK, IDENTITY(1,1)` | Định danh hóa đơn |
| `MaDatSan` | `INT` | `FK → DatSan(MaDatSan), NOT NULL, UNIQUE` | Một phiếu đặt sân phát sinh tối đa 1 hóa đơn |
| `MaNguoiLap` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân sự lập hóa đơn |
| `NgayLap` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm lập / phát hành hóa đơn |
| `HanThanhToan` | `DATE` | `NOT NULL` | Hạn thanh toán |
| `TongTien` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (TongTien >= 0)` | Tổng tiền bằng tổng `ThanhTien` chi tiết |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaPhatHanh'))` | `Nhap`: Đang kiểm tra; `DaPhatHanh`: Đã chốt |

### 2.12. Thực thể 11: `ChiTietHoaDon` – Dòng chi tiết hóa đơn

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaChiTiet` | `INT` | `PK, IDENTITY(1,1)` | Định danh dòng chi tiết |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn cha |
| `MaThue` | `INT` | `FK → ThueDungCu(MaThue), NULL` | Tham chiếu lượt thuê dụng cụ (`NULL` nếu là tiền sân/phụ thu) |
| `LoaiKhoan` | `VARCHAR(20)` | `NOT NULL, CHECK (LoaiKhoan IN ('TienSan','ThueDungCu','BoiThuongHuHong','PhuThu'))` | Nhóm khoản thu |
| `TenKhoan` | `NVARCHAR(120)` | `NOT NULL` | Tên khoản thu snapshot |
| `SoLuong` | `DECIMAL(10,2)` | `NOT NULL, CHECK (SoLuong >= 0)` | Số giờ sân hoặc số lượng dụng cụ |
| `DonGia` | `DECIMAL(18,0)` | `NOT NULL, CHECK (DonGia >= 0)` | Đơn giá áp dụng (VND) |
| `ThanhTien` | `DECIMAL(18,0)` | `COMPUTED PERSISTED: CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0))` | Thành tiền từng dòng |

### 2.13. Thực thể 12: `ThanhToan` – Ghi nhận thanh toán

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThanhToan` | `INT` | `PK, IDENTITY(1,1)` | Định danh giao dịch thanh toán |
| `MaHoaDon` | `INT` | `FK → HoaDon(MaHoaDon), NOT NULL` | Hóa đơn được thanh toán |
| `MaNguoiThu` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Nhân viên xác nhận thu |
| `MaBienLai` | `VARCHAR(40)` | `NOT NULL, UNIQUE` | Mã biên lai duy nhất |
| `SoTien` | `DECIMAL(18,0)` | `NOT NULL, CHECK (SoTien > 0)` | Số tiền thực thu (VND) |
| `PhuongThuc` | `VARCHAR(20)` | `NOT NULL, CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan','ViDienTu'))` | Phương thức thanh toán |
| `NgayThanhToan` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm thu tiền |
| `GhiChu` | `NVARCHAR(255)` | `NULL` | Mã tham chiếu giao dịch ngân hàng/ví |

### 2.14. Thực thể 13: `BaoTriSan` – Sự cố & Bảo trì sân/dụng cụ

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaBaoTri` | `INT` | `PK, IDENTITY(1,1)` | Định danh phiếu bảo trì |
| `MaSan` | `INT` | `FK → SanTheThao(MaSan), NULL` | Sân cần bảo trì (nếu sự cố sân) |
| `MaDungCu` | `INT` | `FK → DungCu(MaDungCu), NULL` | Dụng cụ cần sửa (nếu sự cố dụng cụ) |
| `MaNguoiBao` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người lập phiếu |
| `MaNguoiXuLy` | `INT` | `FK → NguoiDung(MaNguoiDung), NULL` | Nhân sự phụ trách xử lý |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tóm tắt sự cố |
| `MoTa` | `NVARCHAR(1000)` | `NOT NULL` | Chi tiết hư hỏng |
| `MucUuTien` | `TINYINT` | `NOT NULL, DEFAULT 2, CHECK (MucUuTien BETWEEN 1 AND 3)` | `1`: Thấp; `2`: Vừa; `3`: Cao |
| `TrangThai` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'Moi', CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy'))` | Tiến độ xử lý |
| `NgayBao` | `DATETIME2(0)` | `NOT NULL, DEFAULT SYSDATETIME()` | Thời điểm ghi nhận |
| `NgayHoanTat` | `DATETIME2(0)` | `NULL` | Thời điểm hoàn thành |
| `ChiPhi` | `DECIMAL(18,0)` | `NOT NULL, DEFAULT 0, CHECK (ChiPhi >= 0)` | Chi phí sửa chữa thực tế |

### 2.15. Thực thể 14: `ThongBao` – Thông báo nội bộ & Khuyến mãi

| Thuộc tính | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `MaThongBao` | `INT` | `PK, IDENTITY(1,1)` | Định danh thông báo |
| `MaNguoiDang` | `INT` | `FK → NguoiDung(MaNguoiDung), NOT NULL` | Người đăng |
| `TieuDe` | `NVARCHAR(150)` | `NOT NULL` | Tiêu đề thông báo |
| `NoiDung` | `NVARCHAR(2000)` | `NOT NULL` | Nội dung chi tiết |
| `DoiTuong` | `VARCHAR(15)` | `NOT NULL, CHECK (DoiTuong IN ('TatCa','CumSan','KhachHang'))` | Phạm vi nhận |
| `MaCum` | `INT` | `FK → CumSan(MaCum), NULL` | Cụm sân nhận (khi `DoiTuong = 'CumSan'`) |
| `MaKhachHang` | `INT` | `FK → KhachHang(MaKhachHang), NULL` | Khách hàng nhận (khi `DoiTuong = 'KhachHang'`) |
| `NgayBatDau` | `DATE` | `NOT NULL` | Ngày bắt đầu hiển thị |
| `NgayKetThuc` | `DATE` | `NOT NULL, CHECK (NgayKetThuc >= NgayBatDau)` | Ngày kết thúc hiệu lực |
| `TrangThai` | `VARCHAR(15)` | `NOT NULL, DEFAULT 'Nhap', CHECK (TrangThai IN ('Nhap','DaDang','Huy'))` | Trạng thái phát hành |

### 2.16. Chiến lược chỉ mục (Indexing)

| Bảng | Chỉ mục đề xuất (ngoài PK & UNIQUE) | Mục tiêu hiệu năng |
|---|---|---|
| `DatSan` | `IX_DatSan_San_Ngay_Gio (MaSan, NgayDat, GioBatDau, GioKetThuc) INCLUDE (TrangThai)` | Tăng tốc kiểm tra trùng lịch đặt sân và tìm sân trống theo khung giờ (`Q11`, `Q12`). |
| `KhungGioGia` | `IX_KhungGioGia_Cum_Loai (MaCum, LoaiSan, LoaiNgay, TrangThai)` | Tăng tốc tra cứu đơn giá giờ vàng/thường khi tạo phiếu đặt sân. |
| `ThueDungCu` | `IX_ThueDungCu_DatSan_TrangThai (MaDatSan, TrangThai)` | Tối ưu truy vấn dụng cụ đang thuê chưa trả và tính hóa đơn (`Q16`, `Q20`). |
| `HoaDon` | `IX_HoaDon_TrangThai_Han (TrangThai, HanThanhToan) INCLUDE (MaDatSan, TongTien, NgayLap)` | Tối ưu truy vấn hóa đơn còn nợ, quá hạn và công nợ cuối kỳ (`Q22`, `Q23`, `Q30`). |
| `ThanhToan` | `IX_ThanhToan_Ngay_HoaDon (NgayThanhToan, MaHoaDon) INCLUDE (SoTien, PhuongThuc)` | Tối ưu báo cáo doanh thu thực thu 12 tháng và theo phương thức (`Q21`, `Q25`, `Q30`). |
| `BaoTriSan` | `IX_BaoTriSan_TrangThai_UuTien (TrangThai, MucUuTien DESC, NgayBao ASC)` | Tối ưu hàng đợi xử lý sự cố sân/dụng cụ và chi phí bảo trì tháng (`Q27`, `Q28`). |

---

## 🔗 PHẦN 3. LƯỢC ĐỒ THỰC THỂ LIÊN KẾT (ERD) & PHÂN TÍCH QUAN HỆ

### 3.1. Lược đồ Quan hệ (Relational Schema – RR) & Phân loại Thuộc tính

1. **VaiTro** (`MaVaiTro` [PK], TenVaiTro [UK], MoTa, TrangThai, NgayTao, NgayCapNhat)
2. **NguoiDung** (`MaNguoiDung` [PK], *MaVaiTro* [FK → VaiTro], TenDangNhap [UK], MatKhauHash, HoTen, Email, SoDienThoai, TrangThai, NgayTao)
3. **CumSan** (`MaCum` [PK], *MaQuanLy* [FK → NguoiDung], TenCum [UK], DiaChi, SoDienThoai, GioMoCua, GioDongCua, TrangThai)
4. **SanTheThao** (`MaSan` [PK], *MaCum* [FK → CumSan], MaSoSan [UK theo MaCum], LoaiSan, GiaCoBan, TrangThai, MoTa)
5. **KhachHang** (`MaKhachHang` [PK], *MaNguoiDung* [FK → NguoiDung, UK có lọc], HoTen, SoDienThoai [UK], CCCD, GioiTinh, HangThanhVien, TrangThai, NgayTao)
6. **KhungGioGia** (`MaKhungGio` [PK], *MaCum* [FK → CumSan], LoaiSan, LoaiNgay, TenKhungGio, GioBatDau, GioKetThuc, DonGiaGio, TrangThai)
7. **DatSan** (`MaDatSan` [PK], *MaSan* [FK → SanTheThao], *MaKhachHang* [FK → KhachHang], *MaNguoiTao* [FK → NguoiDung], MaPhieuDat [UK], NgayDat, GioBatDau, GioKetThuc, TienSan, TienCoc, TrangThai, NgayTao, GhiChu)
8. **DungCu** (`MaDungCu` [PK], *MaCum* [FK → CumSan], TenDungCu, LoaiDungCu, SoLuongTong, SoLuongKhaDung, DonGiaThue, GiaBoiThuong, TrangThai)
9. **ThueDungCu** (`MaThue` [PK], *MaDatSan* [FK → DatSan], *MaDungCu* [FK → DungCu], SoLuong, DonGiaApDung, ThoiGianGiao, ThoiGianTra, TrangThai, GhiChu)
10. **HoaDon** (`MaHoaDon` [PK], *MaDatSan* [FK → DatSan, UK], *MaNguoiLap* [FK → NguoiDung], NgayLap, HanThanhToan, TongTien, TrangThai)
11. **ChiTietHoaDon** (`MaChiTiet` [PK], *MaHoaDon* [FK → HoaDon], *MaThue* [FK → ThueDungCu], LoaiKhoan, TenKhoan, SoLuong, DonGia, ThanhTien)
12. **ThanhToan** (`MaThanhToan` [PK], *MaHoaDon* [FK → HoaDon], *MaNguoiThu* [FK → NguoiDung], MaBienLai [UK], SoTien, PhuongThuc, NgayThanhToan, GhiChu)
13. **BaoTriSan** (`MaBaoTri` [PK], *MaSan* [FK → SanTheThao], *MaDungCu* [FK → DungCu], *MaNguoiBao* [FK → NguoiDung], *MaNguoiXuLy* [FK → NguoiDung], TieuDe, MoTa, MucUuTien, TrangThai, NgayBao, NgayHoanTat, ChiPhi)
14. **ThongBao** (`MaThongBao` [PK], *MaNguoiDang* [FK → NguoiDung], *MaCum* [FK → CumSan], *MaKhachHang* [FK → KhachHang], TieuDe, NoiDung, DoiTuong, NgayBatDau, NgayKetThuc, TrangThai)

> **Quy ước:** `[PK]` = Khóa chính; `*Thuộc tính* [FK]` = Khóa ngoại; `[UK]` = Khóa duy nhất; các thuộc tính còn lại là **thuộc tính mô tả**.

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
        varchar TrangThai
    }
    DungCu {
        int MaDungCu PK
        int MaCum FK
        nvarchar TenDungCu
        varchar LoaiDungCu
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
        varchar TrangThai
    }
```

### 3.3. Giải thích nguồn gốc nghiệp vụ của các mối quan hệ

| Cặp thực thể | Bội số | Nguồn gốc nghiệp vụ |
|---|---|---|
| `VaiTro` – `NguoiDung` | `1:N` | Phân quyền RBAC cho 3 nhóm tài khoản (`Admin`, `QuanLy`, `KhachHang`). |
| `NguoiDung` – `KhachHang` | `0..1:0..1` | Khách vãng lai đặt sân tại quầy có thể chưa tạo tài khoản; nhân viên/Admin không có hồ sơ khách hàng. |
| `NguoiDung` – `CumSan` | `1:N` | Một quản lý có thể phụ trách một hoặc nhiều cụm sân để làm căn cứ lọc quyền dữ liệu. |
| `CumSan` – `SanTheThao` / `KhungGioGia` / `DungCu` | `1:N` | Mỗi cụm sân sở hữu các sân riêng, bảng giá khung giờ riêng và kho dụng cụ riêng. |
| `SanTheThao` – `DatSan` & `KhachHang` – `DatSan` | `1:N` | Một sân có nhiều lượt đặt theo ngày/giờ (không chồng nhau); một khách hàng có thể đặt nhiều lượt. |
| `DatSan` – `ThueDungCu` – `DungCu` | `1:N` & `N:1` | Giải quyết quan hệ `N:N` giữa phiếu đặt sân và dụng cụ; lưu `SoLuong`, `DonGiaApDung` và trạng thái trả/hư hỏng. |
| `DatSan` – `HoaDon` | `1:0..1` | Mỗi phiếu đặt sân phát sinh tối đa 1 hóa đơn tổng hợp tiền sân, dụng cụ thuê và bồi thường (nếu có). |
| `HoaDon` – `ChiTietHoaDon` | `1:N` | Phân rã từng khoản thu; dòng thuê dụng cụ liên kết `MaThue` để truy vết. |
| `HoaDon` – `ThanhToan` | `1:N` | Một hóa đơn có thể thu nhiều lần (cọc chuyển khoản trước, phần còn lại thanh toán tại quầy). |
| `SanTheThao` / `DungCu` – `BaoTriSan` | `0..1:N` | Ghi nhận sự cố hư hỏng mặt sân, lưới hoặc dụng cụ cùng chi phí sửa chữa. |
| `CumSan` / `KhachHang` – `ThongBao` | `0..1:N` | Gửi thông báo toàn hệ thống, theo cụm sân hoặc gửi riêng cho một khách hàng. |

---

## ⚙️ PHẦN 4. ĐẶC TẢ CHỨC NĂNG & LUỒNG NGHIỆP VỤ (F01–F20)

### 4.1. Bảng đặc tả 20 chức năng (`F01–F20`)

| Mã | Chức năng | Input | Xử lý (Logic & Ràng buộc) | Output | Vai trò được phép |
|---|---|---|---|---|---|
| **F01** | Đăng nhập hệ thống | `TenDangNhap`, `MatKhau` | Kiểm tra tài khoản/vai trò hoạt động, đối chiếu BCrypt, cấp JWT. | JWT token + thông tin phiên | Tất cả |
| **F02** | Phân quyền & Quản lý tài khoản | `MaVaiTro`, `TenDangNhap`, `MatKhau`, `HoTen`, `TrangThai` | Admin tạo/khóa tài khoản; API kiểm tra JWT, role và `MaQuanLy`. | Danh sách tài khoản (ẩn hash) | Admin; mọi role chịu kiểm tra |
| **F03** | CRUD Cụm sân | `TenCum`, `DiaChi`, `MaQuanLy`, `GioMoCua`, `GioDongCua` | Kiểm tra `TenCum` duy nhất, `GioDongCua > GioMoCua`, `MaQuanLy` hợp lệ. | Bản ghi `CumSan` | Admin CRUD; Quản lý xem |
| **F04** | CRUD Sân thể thao | `MaCum`, `MaSoSan`, `LoaiSan`, `GiaCoBan`, `TrangThai` | Kiểm tra trùng `(MaCum, MaSoSan)`, quyền quản lý cụm, giá $\ge 0$. | Danh sách/chi tiết sân | Admin, Quản lý (theo cụm) |
| **F05** | Cấu hình Khung giờ giá | `MaCum`, `LoaiSan`, `LoaiNgay`, `GioBatDau`, `GioKetThuc`, `DonGiaGio` | Kiểm tra không chồng lấn khung giờ trên cùng cụm/loại sân/loại ngày. | Bảng giá khung giờ | Admin CRUD; Quản lý xem |
| **F06** | CRUD Khách hàng | `HoTen`, `SoDienThoai`, `CCCD`, `GioiTinh`, `HangThanhVien`, `MaNguoiDung` | Kiểm tra `SoDienThoai` duy nhất, liên kết `MaNguoiDung` đúng role `KhachHang`. | Hồ sơ khách hàng | Admin, Quản lý |
| **F07** | Tra cứu sân trống | `MaCum`, `LoaiSan`, `NgayDat`, `GioBatDau`, `GioKetThuc` | Lọc sân `SanSang` không có `DatSan` (khác `Huy`) giao khoảng giờ. | Danh sách sân trống + giá | Tất cả |
| **F08** | Đặt sân thể thao | `MaSan`, `MaKhachHang`, `NgayDat`, `GioBatDau`, `GioKetThuc`, `TienCoc` | Khóa dòng `SanTheThao`, chặn trùng giờ, tính `TienSan` từ `KhungGioGia`, sinh `MaPhieuDat`. | Phiếu `DatSan` mới | Admin, Quản lý, Khách hàng |
| **F09** | Xác nhận / Check-in / Check-out | `MaDatSan`, `TrangThaiMoi` | Chuyển `ChoXacNhan → DaXacNhan → DangChoi → HoanThanh` hoặc `Huy`. | Trạng thái cập nhật | Admin, Quản lý |
| **F10** | Hủy phiếu đặt sân | `MaDatSan`, `LyDo` | Chỉ hủy khi chưa `HoanThanh`; tự động hủy các `ThueDungCu` chưa giao (nếu có). | Phiếu `DatSan` = `Huy` | Admin, Quản lý, Khách hàng |
| **F11** | CRUD Kho Dụng cụ | `MaCum`, `TenDungCu`, `LoaiDungCu`, `SoLuongTong`, `DonGiaThue`, `GiaBoiThuong` | Kiểm tra `SoLuongKhaDung <= SoLuongTong`, đơn giá $\ge 0$. | Danh mục kho dụng cụ | Admin, Quản lý (theo cụm) |
| **F12** | Cho thuê Dụng cụ | `MaDatSan`, `MaDungCu`, `SoLuong` | Kiểm tra `DatSan` hợp lệ, `SoLuong <= SoLuongKhaDung`, trừ kho và chốt `DonGiaApDung`. | Bản ghi `ThueDungCu` | Admin, Quản lý |
| **F13** | Hoàn trả / Ghi nhận hư hỏng Dụng cụ | `MaThue`, `TrangThai` (`DaTra`/`HuHong`) | Nếu `DaTra` cộng lại `SoLuongKhaDung`; nếu `HuHong` giữ nguyên kho và ghi nhận bồi thường. | Kho và trạng thái cập nhật | Admin, Quản lý |
| **F14** | Lập & Phát hành Hóa đơn | `MaDatSan`, `HanThanhToan`, `PhuThu` | Tổng hợp `TienSan` + `ThueDungCu` + `BoiThuongHuHong` → `HoaDon` + `ChiTietHoaDon`, chuyển `DaPhatHanh`. | Hóa đơn chính thức | Admin, Quản lý |
| **F15** | Ghi nhận Thanh toán | `MaHoaDon`, `SoTien`, `PhuongThuc`, `GhiChu` | Khóa `HoaDon`, kiểm tra `0 < SoTien <= ConNo`, sinh `MaBienLai` duy nhất. | Biên lai + Dư nợ mới | Admin, Quản lý |
| **F16** | Theo dõi Công nợ & Quá hạn | `MaCum`, `@Ngay` | Lọc hóa đơn `DaPhatHanh` có `TongTien > SUM(ThanhToan)`. | Danh sách công nợ | Admin, Quản lý |
| **F17** | Tiếp nhận & Xử lý Bảo trì | `MaSan`/`MaDungCu`, `TieuDe`, `MucUuTien`, `MaNguoiXuLy`, `ChiPhi` | Chuyển `Moi → DangXuLy → HoanTat/Huy`; cập nhật chi phí bảo trì. | Phiếu `BaoTriSan` | Admin, Quản lý |
| **F18** | Đăng Thông báo | `TieuDe`, `NoiDung`, `DoiTuong`, `MaCum`, `MaKhachHang`, `NgayBatDau`, `NgayKetThuc` | Kiểm tra ràng buộc phạm vi và quyền cụm sân; phát hành `DaDang`. | Thông báo hiển thị | Admin, Quản lý |
| **F19** | Tra cứu cá nhân (Khách hàng) | `MaNguoiDung` từ JWT | Lọc lịch đặt sân, dụng cụ thuê, hóa đơn và thông báo của riêng khách hàng. | Dữ liệu cá nhân | Khách hàng |
| **F20** | Dashboard & Xuất Báo cáo MIS | `MaCum`, `Nam`, `Thang` | Tổng hợp tỷ lệ lấp đầy sân, khung giờ cao điểm, doanh thu thực thu, chi phí bảo trì. | KPI + Báo cáo Excel/PDF | Admin, Quản lý |

### 4.2. Chi tiết các luồng nghiệp vụ & Ma trận trạng thái

#### Luồng A: Đặt sân chống trùng giờ & Cho thuê Dụng cụ (`F07`, `F08`, `F12`, `F13`)

```mermaid
flowchart TD
    A["1. Khach chon CumSan, LoaiSan, NgayDat, GioBatDau..GioKetThuc"] --> B["2. Khoa dong SanTheThao trong Transaction"]
    B --> C{"Kiem tra trung gio voi DatSan khac (TrangThai <> Huy)?"}
    C -->|"Trung khung gio"| E1["Tu choi dat san: Tra ma loi 409 Conflict"]
    C -->|"San trong"| D["3. Tra KhungGioGia -> Chot TienSan & Tao DatSan"]
    D --> E["4. Neu co thue dung cu: Kiem tra SoLuong <= SoLuongKhaDung"]
    E -->|"Khong du kho"| E2["Canh bao het dung cu / Dieu chinh so luong"]
    E -->|"Du kho"| F["5. Tru SoLuongKhaDung & Tao ThueDungCu (DangThue)"]
    F --> G["6. Commit Transaction -> Xac nhan phieu dat san"]
```

#### Luồng B: Trả dụng cụ, Lập Hóa đơn & Thanh toán nhiều đợt (`F13`, `F14`, `F15`)

```mermaid
flowchart TD
    B1["1. Ket thuc gio choi: Kiem tra tinh trang DungCu thue"] -->|"Nguyen ven (DaTra)"| B2["Cong lai SoLuongKhaDung trong kho"]
    B1 -->|"Hu hong / Mat (HuHong)"| B3["Giu nguyen kho + Phat sinh khoan BoiThuongHuHong"]
    B2 --> B4["2. Lap HoaDon: TienSan + ThueDungCu + BoiThuong + PhuThu"]
    B3 --> B4
    B4 --> B5["3. Chot TongTien -> Phat hanh HoaDon (DaPhatHanh)"]
    B5 --> B6["4. Ghi nhan ThanhToan (1..N dot): Kiem tra SoTien <= ConNo -> Sinh MaBienLai"]
```

#### Luồng C: Vòng đời trạng thái Phiếu Đặt Sân (`stateDiagram-v2`)

```mermaid
stateDiagram-v2
    [*] --> ChoXacNhan : Tao phieu dat san (F08)
    ChoXacNhan --> DaXacNhan : Nhan coc / Xac nhan (F09)
    ChoXacNhan --> Huy : Khach huy / Het han giu cho (F10)
    DaXacNhan --> DangChoi : Khach Check-in nhan san (F09)
    DaXacNhan --> Huy : Huy truoc gio choi (F10)
    DangChoi --> HoanThanh : Check-out & Tra dung cu (F09, F13)
    HoanThanh --> [*]
    Huy --> [*]
```

### 4.3. Sơ đồ Tuần tự (Sequence Diagram – Mermaid)

#### 4.3.1. Sequence Diagram 1: Đặt sân & Thuê dụng cụ chống trùng giờ (`F08`, `F12`)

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
    Svc->>DB: Khoa dong SanTheThao & Kiem tra giao gio DatSan
    DB-->>Svc: Ket qua kiem tra trung lich
    alt Trung gio hoac San dang bao tri
        Svc-->>Ctrl: Bao xung dot lich san
        Ctrl-->>Client: 409 Conflict
    else San trong
        Svc->>DB: Tra KhungGioGia -> Tinh TienSan snapshot
        Svc->>DB: INSERT DatSan & Tru SoLuongKhaDung DungCu
        Svc->>DB: INSERT ThueDungCu (DangThue)
        DB-->>Svc: Commit Transaction
        Svc-->>Ctrl: Tra MaPhieuDat + Chi tiet
        Ctrl-->>Client: 201 Created
        Client-->>Staff: Hien thi phieu dat san thanh cong
    end
```

#### 4.3.2. Sequence Diagram 2: Trả dụng cụ, Phát hành Hóa đơn & Thanh toán (`F13 – F15`)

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
| `25110283` | **Lê Thị Tuyết Nhi** | Người dùng, Vai trò, Cụm sân, Sân thể thao, Khung giờ giá, Khách hàng | `Q01 – Q10` | 10 |
| `25110289` | **Bùi Tấn Phát** | Đặt sân, Kho dụng cụ, Thuê dụng cụ | `Q11 – Q20` | 10 |
| `25110371` | **Huỳnh Thị Thùy Trang** | Hóa đơn, Chi tiết hóa đơn, Thanh toán, Bảo trì sân, Thông báo, Báo cáo MIS | `Q21 – Q30` | 10 |
| **Tổng cộng** | **3 thành viên** | **Toàn bộ 14 thực thể** | **`Q01 – Q30`** | **30** |

### 5.2. Nhóm 1: Lê Thị Tuyết Nhi (`Q01 – Q10`)

**Q01. Danh sách người dùng kèm tên vai trò**
```sql
SELECT n.MaNguoiDung, n.TenDangNhap, n.HoTen, n.SoDienThoai, v.TenVaiTro, n.TrangThai
FROM NguoiDung n
INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
ORDER BY n.MaNguoiDung;
```

**Q02. Đếm số lượng sân theo từng cụm sân và loại sân (kể cả cụm chưa có sân)**
```sql
SELECT c.MaCum, c.TenCum, s.LoaiSan, COUNT(s.MaSan) AS SoLuongSan
FROM CumSan c
LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
GROUP BY c.MaCum, c.TenCum, s.LoaiSan
ORDER BY c.MaCum, s.LoaiSan;
```

**Q03. Danh sách sân sẵn sàng hoạt động theo loại sân (`CauLong` / `Pickleball`)**
```sql
SELECT s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, s.GiaCoBan
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang' AND c.TrangThai = 1 AND s.LoaiSan = @LoaiSan
ORDER BY c.TenCum, s.MaSoSan;
```

**Q04. Tìm kiếm khách hàng theo Tên hoặc Số điện thoại**
```sql
SELECT MaKhachHang, HoTen, SoDienThoai, HangThanhVien, TrangThai
FROM KhachHang
WHERE HoTen LIKE N'%' + @TuKhoa + N'%' OR SoDienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY HoTen;
```

**Q05. Liệt kê khung giờ giá đang áp dụng của một cụm sân**
```sql
SELECT k.MaKhungGio, c.TenCum, k.LoaiSan, k.LoaiNgay, k.TenKhungGio, k.GioBatDau, k.GioKetThuc, k.DonGiaGio
FROM KhungGioGia k
INNER JOIN CumSan c ON c.MaCum = k.MaCum
WHERE k.TrangThai = 1 AND k.MaCum = @MaCum
ORDER BY k.LoaiSan, k.LoaiNgay, k.GioBatDau;
```

**Q06 ★. Thống kê tổng số sân, số sân sẵn sàng và số sân đang bảo trì theo từng cụm**
```sql
SELECT c.MaCum,
       c.TenCum,
       COUNT(s.MaSan) AS TongSan,
       SUM(CASE WHEN s.TrangThai = 'SanSang' THEN 1 ELSE 0 END) AS SanSanSang,
       SUM(CASE WHEN s.TrangThai = 'BaoTri'  THEN 1 ELSE 0 END) AS SanBaoTri,
       SUM(CASE WHEN s.LoaiSan = 'Pickleball' THEN 1 ELSE 0 END) AS SoSanPickleball
FROM CumSan c
LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
GROUP BY c.MaCum, c.TenCum
ORDER BY c.MaCum;
```

**Q07. Danh sách cụm sân kèm thông tin người quản lý phụ trách**
```sql
SELECT c.MaCum, c.TenCum, c.DiaChi, c.GioMoCua, c.GioDongCua, n.HoTen AS NguoiQuanLy, n.SoDienThoai
FROM CumSan c
INNER JOIN NguoiDung n ON n.MaNguoiDung = c.MaQuanLy
ORDER BY c.TenCum;
```

**Q08. Top 5 khung giờ có đơn giá cao nhất toàn hệ thống**
```sql
SELECT TOP (5) c.TenCum, k.LoaiSan, k.LoaiNgay, k.TenKhungGio, k.GioBatDau, k.GioKetThuc, k.DonGiaGio
FROM KhungGioGia k
INNER JOIN CumSan c ON c.MaCum = k.MaCum
WHERE k.TrangThai = 1
ORDER BY k.DonGiaGio DESC, k.MaKhungGio;
```

**Q09. Danh sách tài khoản có vai trò `QuanLy` đang hoạt động**
```sql
SELECT n.MaNguoiDung, n.TenDangNhap, n.HoTen, n.Email, n.SoDienThoai
FROM NguoiDung n
INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
WHERE v.TenVaiTro = 'QuanLy' AND n.TrangThai = 1
ORDER BY n.HoTen;
```

**Q10. Thống kê số lượng khách hàng theo hạng thành viên và giới tính**
```sql
SELECT HangThanhVien, GioiTinh, COUNT(*) AS SoKhachHang
FROM KhachHang
WHERE TrangThai = 1
GROUP BY HangThanhVien, GioiTinh
ORDER BY HangThanhVien, SoKhachHang DESC;
```

### 5.3. Nhóm 2: Bùi Tấn Phát (`Q11 – Q20`)

**Q11. Tìm các sân đang trống trong ngày `@Ngay` và khung giờ `@GioBatDau – @GioKetThuc`**
```sql
SELECT s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, s.GiaCoBan
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang'
  AND c.TrangThai = 1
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

**Q12 ★. Danh sách lịch đặt sân trong ngày `@Ngay` kèm thông tin khách và sân**
```sql
SELECT d.MaPhieuDat, c.TenCum, s.MaSoSan, s.LoaiSan, kh.HoTen AS TenKhach, kh.SoDienThoai,
       d.GioBatDau, d.GioKetThuc, d.TienSan, d.TienCoc, d.TrangThai
FROM DatSan d
INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
INNER JOIN CumSan c ON c.MaCum = s.MaCum
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
WHERE d.NgayDat = @Ngay
  AND d.TrangThai <> 'Huy'
ORDER BY c.TenCum, d.GioBatDau, s.MaSoSan;
```

**Q13 ★. Thống kê số lượt đặt sân và tổng tiền cọc theo từng tháng trong năm `@Nam`**
```sql
SELECT MONTH(NgayDat) AS Thang,
       COUNT(*) AS SoLuotDat,
       SUM(TienSan) AS TongTienSanDuKien,
       SUM(TienCoc) AS TongTienCoc
FROM DatSan
WHERE TrangThai <> 'Huy'
  AND NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayDat)
ORDER BY Thang;
```

**Q14. Danh sách dụng cụ và tổng số lượt đã được thuê (tính cả chưa có lượt thuê)**
```sql
SELECT dc.MaDungCu, dc.TenDungCu, dc.LoaiDungCu, dc.SoLuongKhaDung,
       COALESCE(SUM(t.SoLuong), 0) AS TongSoLuongDaThue
FROM DungCu dc
LEFT JOIN ThueDungCu t ON t.MaDungCu = dc.MaDungCu AND t.TrangThai <> 'Huy'
GROUP BY dc.MaDungCu, dc.TenDungCu, dc.LoaiDungCu, dc.SoLuongKhaDung
ORDER BY TongSoLuongDaThue DESC;
```

**Q15. Tìm kiếm phiếu đặt sân theo tên hoặc số điện thoại khách hàng**
```sql
SELECT d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, s.MaSoSan, d.NgayDat, d.GioBatDau, d.GioKetThuc, d.TrangThai
FROM DatSan d
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
WHERE kh.HoTen LIKE N'%' + @TuKhoa + N'%' OR kh.SoDienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY d.NgayDat DESC, d.GioBatDau DESC;
```

**Q16. Danh sách các dụng cụ đang được thuê chưa trả (`TrangThai = 'DangThue'`)**
```sql
SELECT t.MaThue, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, dc.TenDungCu, t.SoLuong, t.ThoiGianGiao
FROM ThueDungCu t
INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'DangThue'
ORDER BY t.ThoiGianGiao ASC;
```

**Q17. Thống kê số lượng dụng cụ khả dụng và tổng giá trị cho thuê theo loại dụng cụ**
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

**Q18. Top 5 sân được đặt nhiều lượt nhất trong năm `@Nam`**
```sql
SELECT TOP (5) s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, COUNT(d.MaDatSan) AS SoLuotDat
FROM SanTheThao s
INNER JOIN CumSan c ON c.MaCum = s.MaCum
INNER JOIN DatSan d ON d.MaSan = s.MaSan
WHERE d.TrangThai <> 'Huy'
  AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan
ORDER BY SoLuotDat DESC;
```

**Q19. Top 5 khách hàng đặt sân nhiều giờ nhất trong năm `@Nam`**
```sql
SELECT TOP (5) kh.MaKhachHang, kh.HoTen, kh.HangThanhVien,
       COUNT(d.MaDatSan) AS SoLuotDat,
       SUM(DATEDIFF(MINUTE, d.GioBatDau, d.GioKetThuc) / 60.0) AS TongGioChoi
FROM KhachHang kh
INNER JOIN DatSan d ON d.MaKhachHang = kh.MaKhachHang
WHERE d.TrangThai = 'HoanThanh'
  AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1)
  AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY kh.MaKhachHang, kh.HoTen, kh.HangThanhVien
ORDER BY TongGioChoi DESC;
```

**Q20. Danh sách dụng cụ bị ghi nhận hư hỏng (`TrangThai = 'HuHong'`) kèm chi phí bồi thường**
```sql
SELECT t.MaThue, d.MaPhieuDat, kh.HoTen, dc.TenDungCu, t.SoLuong, dc.GiaBoiThuong,
       (t.SoLuong * dc.GiaBoiThuong) AS TienBoiThuongDuKien, t.ThoiGianTra
FROM ThueDungCu t
INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'HuHong'
ORDER BY t.ThoiGianTra DESC;
```

### 5.4. Nhóm 3: Huỳnh Thị Thùy Trang (`Q21 – Q30`)

**Q21 ★. Báo cáo doanh thu thực thu đủ 12 tháng trong năm `@Nam`**
```sql
;WITH ThangTrongNam AS (
    SELECT v.Thang FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12)) v(Thang)
),
ThuTheoThang AS (
    SELECT MONTH(t.NgayThanhToan) AS Thang, SUM(t.SoTien) AS DoanhThu
    FROM ThanhToan t
    INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, 1, 1)
      AND t.NgayThanhToan < DATEFROMPARTS(@Nam + 1, 1, 1)
    GROUP BY MONTH(t.NgayThanhToan)
)
SELECT @Nam AS Nam, m.Thang, COALESCE(a.DoanhThu, 0) AS DoanhThuThucThu
FROM ThangTrongNam m
LEFT JOIN ThuTheoThang a ON a.Thang = m.Thang
ORDER BY m.Thang;
```

**Q22. Danh sách hóa đơn đã phát hành còn dư nợ**
```sql
SELECT h.MaHoaDon, d.MaPhieuDat, h.TongTien,
       COALESCE(SUM(t.SoTien), 0) AS DaThu,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
GROUP BY h.MaHoaDon, d.MaPhieuDat, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.MaHoaDon DESC;
```

**Q23. Danh sách hóa đơn quá hạn thanh toán tại ngày `@Ngay`**
```sql
SELECT h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND h.HanThanhToan < @Ngay
GROUP BY h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.HanThanhToan ASC;
```

**Q24. Chi tiết các khoản thu của một hóa đơn kèm mã phiếu đặt sân (JOIN 3 bảng)**
```sql
SELECT h.MaHoaDon, d.MaPhieuDat, c.LoaiKhoan, c.TenKhoan, c.SoLuong, c.DonGia, c.ThanhTien
FROM HoaDon h
INNER JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
WHERE h.MaHoaDon = @MaHoaDon
ORDER BY c.MaChiTiet;
```

**Q25. Thống kê tiền thực thu theo phương thức thanh toán trong tháng `@Thang/@Nam`**
```sql
SELECT t.PhuongThuc, COUNT(*) AS SoGiaoDich, SUM(t.SoTien) AS TongThu
FROM ThanhToan t
INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
  AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, @Thang, 1)
  AND t.NgayThanhToan < DATEADD(MONTH, 1, DATEFROMPARTS(@Nam, @Thang, 1))
GROUP BY t.PhuongThuc
ORDER BY TongThu DESC;
```

**Q26. Cơ cấu doanh thu hóa đơn theo nhóm khoản thu (`TienSan` / `ThueDungCu` / `BoiThuongHuHong`)**
```sql
SELECT c.LoaiKhoan, SUM(c.ThanhTien) AS TongGiaTri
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
       COALESCE(s.MaSoSan, dc.TenDungCu) AS DoiTuongBaoTri,
       b.TieuDe,
       b.NgayBao,
       CASE b.MucUuTien WHEN 3 THEN N'Cao' WHEN 2 THEN N'Vừa' ELSE N'Thấp' END AS UuTien,
       b.TrangThai
FROM BaoTriSan b
LEFT JOIN SanTheThao s ON s.MaSan = b.MaSan
LEFT JOIN DungCu dc ON dc.MaDungCu = b.MaDungCu
WHERE b.TrangThai IN ('Moi', 'DangXuLy')
ORDER BY b.MucUuTien DESC, b.NgayBao ASC, b.MaBaoTri;
```

**Q28. Tổng chi phí bảo trì đã hoàn tất theo từng tháng trong năm `@Nam`**
```sql
SELECT MONTH(NgayHoanTat) AS Thang, COUNT(*) AS SoPhieuHoanTat, SUM(ChiPhi) AS TongChiPhiBaoTri
FROM BaoTriSan
WHERE TrangThai = 'HoanTat'
  AND NgayHoanTat >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayHoanTat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayHoanTat)
ORDER BY Thang;
```

**Q29. Thông báo đã đăng còn hiệu lực hoặc sắp hiệu lực trong 7 ngày tới**
```sql
SELECT MaThongBao, TieuDe, DoiTuong, MaCum, MaKhachHang, NgayBatDau, NgayKetThuc
FROM ThongBao
WHERE TrangThai = 'DaDang'
  AND NgayKetThuc >= @Ngay
  AND NgayBatDau < DATEADD(DAY, 7, @Ngay)
ORDER BY NgayBatDau ASC, MaThongBao;
```

**Q30 ★. Báo cáo tổng hợp MIS theo tháng: Doanh thu thực thu + Công nợ cuối kỳ + Số sự cố bảo trì**
```sql
;WITH ThuTrongKy AS (
    SELECT COALESCE(SUM(t.SoTien), 0) AS DoanhThu
    FROM ThanhToan t
    INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND t.NgayThanhToan >= @TuNgay AND t.NgayThanhToan < @DenNgay
),
ThuLuyKe AS (
    SELECT MaHoaDon, SUM(SoTien) AS DaThu
    FROM ThanhToan WHERE NgayThanhToan < @DenNgay GROUP BY MaHoaDon
),
NoCuoiKy AS (
    SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
    FROM HoaDon h
    LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap < @DenNgay
),
BaoTriTrongKy AS (
    SELECT COUNT(*) AS SoPhieuBaoTri
    FROM BaoTriSan WHERE NgayBao >= @TuNgay AND NgayBao < @DenNgay
)
SELECT YEAR(@TuNgay) AS Nam, MONTH(@TuNgay) AS Thang,
       a.DoanhThu AS DoanhThuThucThu,
       b.CongNo AS CongNoCuoiKy,
       c.SoPhieuBaoTri
FROM ThuTrongKy a CROSS JOIN NoCuoiKy b CROSS JOIN BaoTriTrongKy c;
```

### 5.5. Script SQL Server: DDL Tạo 14 Bảng & Dữ liệu Mẫu

```sql
-- ============================================================
-- HỆ THỐNG MIS: CỤM SÂN THỂ THAO & CHO THUÊ DỤNG CỤ (SQL SERVER)
-- ============================================================

CREATE TABLE VaiTro (
    MaVaiTro    INT IDENTITY(1,1) PRIMARY KEY,
    TenVaiTro   VARCHAR(20)   NOT NULL UNIQUE CHECK (TenVaiTro IN ('Admin','QuanLy','KhachHang')),
    MoTa        NVARCHAR(255) NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    NgayCapNhat DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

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
    CONSTRAINT CK_DungCu_Kho CHECK (SoLuongKhaDung <= SoLuongTong)
);

CREATE TABLE ThueDungCu (
    MaThue       INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL REFERENCES DatSan(MaDatSan),
    MaDungCu     INT           NOT NULL REFERENCES DungCu(MaDungCu),
    SoLuong      INT           NOT NULL CHECK (SoLuong > 0),
    DonGiaApDung DECIMAL(18,0) NOT NULL CHECK (DonGiaApDung >= 0),
    ThoiGianGiao DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    ThoiGianTra  DATETIME2(0)  NULL,
    TrangThai    VARCHAR(15)   NOT NULL DEFAULT 'DangThue' CHECK (TrangThai IN ('DangThue','DaTra','HuHong','Huy')),
    GhiChu       NVARCHAR(255) NULL
);

CREATE TABLE HoaDon (
    MaHoaDon     INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL UNIQUE REFERENCES DatSan(MaDatSan),
    MaNguoiLap   INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    NgayLap      DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    HanThanhToan DATE          NOT NULL,
    TongTien     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai    VARCHAR(20)   NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaPhatHanh'))
);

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
    ChiPhi      DECIMAL(18,0)  NOT NULL DEFAULT 0 CHECK (ChiPhi >= 0)
);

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
    CONSTRAINT CK_ThongBao_Ngay CHECK (NgayKetThuc >= NgayBatDau)
);

-- ============================================================
-- DỮ LIỆU MẪU (INSERT INTO CHO 14 BẢNG)
-- ============================================================
INSERT INTO VaiTro (TenVaiTro, MoTa) VALUES
('Admin', N'Quản trị toàn hệ thống'),
('QuanLy', N'Quản lý cụm sân'),
('KhachHang', N'Khách hàng đặt sân');

INSERT INTO NguoiDung (MaVaiTro, TenDangNhap, MatKhauHash, HoTen, Email, SoDienThoai) VALUES
(1, 'admin',   '$2a$10$demoHashAdmin0000000000000000000000000000000', N'Huỳnh Thị Thùy Trang', 'trang@sport.vn', '0901000001'),
(2, 'ql_cum1', '$2a$10$demoHashQL1000000000000000000000000000000000', N'Lê Thị Tuyết Nhi',    'nhi@sport.vn',   '0901000002'),
(2, 'ql_cum2', '$2a$10$demoHashQL2000000000000000000000000000000000', N'Bùi Tấn Phát',         'phat@sport.vn',  '0901000003'),
(3, 'kh_minh', '$2a$10$demoHashKH1000000000000000000000000000000000', N'Trần Quang Minh',      'minh@gmail.com', '0918000001');

INSERT INTO CumSan (TenCum, DiaChi, MaQuanLy, SoDienThoai) VALUES
(N'Cụm Sân Thủ Đức',    N'18 Hoàng Diệu 2, TP. Thủ Đức', 2, '0283811111'),
(N'Cụm Sân Bình Thạnh', N'90 Xô Viết Nghệ Tĩnh, Bình Thạnh', 3, '0283822222');

INSERT INTO SanTheThao (MaCum, MaSoSan, LoaiSan, GiaCoBan, TrangThai, MoTa) VALUES
(1, 'CL-01', 'CauLong',    90000,  'SanSang', N'Thảm Yonex tiêu chuẩn'),
(1, 'PB-01', 'Pickleball', 160000, 'SanSang', N'Sân ngoài trời có mái che'),
(2, 'PB-02', 'Pickleball', 180000, 'BaoTri',  N'Đang sơn lại vạch kẻ sân');

INSERT INTO KhachHang (MaNguoiDung, HoTen, SoDienThoai, HangThanhVien) VALUES
(4,    N'Trần Quang Minh', '0918000001', 'VIP'),
(NULL, N'Nguyễn Thảo Vy',  '0918000002', 'Thuong');

INSERT INTO KhungGioGia (MaCum, LoaiSan, LoaiNgay, TenKhungGio, GioBatDau, GioKetThuc, DonGiaGio) VALUES
(1, 'CauLong',    'NgayThuong', N'Giờ thường', '05:00:00', '17:00:00', 80000),
(1, 'CauLong',    'NgayThuong', N'Giờ vàng',   '17:00:00', '22:00:00', 120000),
(1, 'Pickleball', 'NgayThuong', N'Giờ vàng',   '17:00:00', '22:00:00', 200000);

INSERT INTO DatSan (MaSan, MaKhachHang, MaNguoiTao, MaPhieuDat, NgayDat, GioBatDau, GioKetThuc, TienSan, TienCoc, TrangThai) VALUES
(1, 1, 2, 'DS-202612-001', '2026-12-29', '18:00:00', '20:00:00', 240000, 100000, 'HoanThanh'),
(2, 2, 2, 'DS-202612-002', '2026-12-29', '19:00:00', '20:00:00', 200000, 100000, 'DaXacNhan');

INSERT INTO DungCu (MaCum, TenDungCu, LoaiDungCu, SoLuongTong, SoLuongKhaDung, DonGiaThue, GiaBoiThuong) VALUES
(1, N'Vợt Cầu lông Yonex Astrox', 'VotCauLong',    20, 18, 40000, 1200000),
(1, N'Vợt Pickleball Joola',      'VotPickleball', 12, 10, 60000, 1800000);

INSERT INTO ThueDungCu (MaDatSan, MaDungCu, SoLuong, DonGiaApDung, TrangThai) VALUES
(1, 1, 2, 40000, 'DaTra'),
(2, 2, 2, 60000, 'DangThue');

INSERT INTO HoaDon (MaDatSan, MaNguoiLap, NgayLap, HanThanhToan, TongTien, TrangThai) VALUES
(1, 2, '2026-12-29 20:05:00', '2026-12-29', 320000, 'DaPhatHanh');

INSERT INTO ChiTietHoaDon (MaHoaDon, MaThue, LoaiKhoan, TenKhoan, SoLuong, DonGia) VALUES
(1, NULL, 'TienSan',    N'Tiền sân CL-01 (18h–20h)', 2, 120000),
(1, 1,    'ThueDungCu', N'Thuê 2 Vợt Yonex Astrox',   2, 40000);

INSERT INTO ThanhToan (MaHoaDon, MaNguoiThu, MaBienLai, SoTien, PhuongThuc, GhiChu) VALUES
(1, 2, 'BL-202612-001', 100000, 'ChuyenKhoan', N'Cọc giữ sân'),
(1, 2, 'BL-202612-002', 220000, 'TienMat',     N'Thanh toán phần còn lại tại quầy');

INSERT INTO BaoTriSan (MaSan, MaDungCu, MaNguoiBao, MaNguoiXuLy, TieuDe, MoTa, MucUuTien, TrangThai, NgayHoanTat, ChiPhi) VALUES
(3, NULL, 3, 3, N'Sơn lại vạch sân PB-02', N'Vạch biên bị mờ do mưa', 2, 'DangXuLy', NULL, 0);

INSERT INTO ThongBao (MaNguoiDang, TieuDe, NoiDung, DoiTuong, MaCum, MaKhachHang, NgayBatDau, NgayKetThuc, TrangThai) VALUES
(1, N'Ưu đãi giờ thấp điểm Tết 2027', N'Giảm 20% khung giờ 9h–15h.', 'TatCa', NULL, NULL, '2026-12-28', '2027-01-05', 'DaDang');
```

---

## 🏗️ PHẦN 6. KIẾN TRÚC CÔNG NGHỆ, JAVA ER/RR & ENUM (JAVA + C# + SQL SERVER)

### 6.1. Sơ đồ kiến trúc 3 tầng (Mermaid)

```mermaid
flowchart TD
    UI["TANG TRINH BAY - C# WinForms (.NET Desktop): Forms, DTO, HttpClient + JWT, Export Excel/PDF"]
    API["TANG NGHIEP VU - Java Spring Boot (REST API): Spring Security JWT + RBAC, Controller, Service, Repository"]
    DB["TANG DU LIEU - Microsoft SQL Server: 14 Thuc the chuan hoa, PK/FK/UNIQUE/CHECK, Index, Transaction ACID"]

    UI -->|"HTTPS / JSON / Authorization: Bearer JWT"| API
    API -->|"JDBC / Spring Data JPA / Parameterized SQL"| DB
```

### 6.2. Bảng phân vai công nghệ & Bảo mật

| Thành phần | Công nghệ | Trách nhiệm chính |
|---|---|---|
| **REST API & Bảo mật** | Java Spring Boot + Spring Security + JWT + BCrypt | Xác thực, phân quyền `Admin`/`QuanLy`/`KhachHang`, khóa phạm vi `CumSan.MaQuanLy`, kiểm tra trùng giờ đặt sân và trừ kho dụng cụ trong `@Transactional`. |
| **Desktop Client** | C# WinForms + `HttpClient` | Giao diện điều hành lịch sân tại quầy, giao/nhận dụng cụ, thu tiền, xuất hóa đơn/báo cáo Excel–PDF (không giữ chuỗi kết nối SQL Server). |
| **Cơ sở dữ liệu** | Microsoft SQL Server | Lưu trữ 14 thực thể, `PERSISTED COMPUTED` cột `ThanhTien`, chỉ mục và truy vấn tổng hợp `Q01–Q30`. |

### 6.3. Chuyển đổi ER/RR sang Lớp Java & Enum (Project IntelliJ)

#### a) Danh sách Enum Java

| Tên Enum | Giá trị hằng | Thuộc tính sử dụng |
|---|---|---|
| `TenVaiTro` | `ADMIN`, `QUAN_LY`, `KHACH_HANG` | `VaiTro.TenVaiTro` |
| `LoaiSan` | `CAU_LONG`, `PICKLEBALL` | `SanTheThao.LoaiSan`, `KhungGioGia.LoaiSan` |
| `TrangThaiSan` | `SAN_SANG`, `BAO_TRI`, `NGUNG` | `SanTheThao.TrangThai` |
| `LoaiNgayGia` | `NGAY_THUONG`, `CUOI_TUAN` | `KhungGioGia.LoaiNgay` |
| `HangThanhVien` | `THUONG`, `VIP` | `KhachHang.HangThanhVien` |
| `TrangThaiDatSan` | `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `DANG_CHOI`, `HOAN_THANH`, `HUY` | `DatSan.TrangThai` |
| `LoaiDungCu` | `VOT_CAU_LONG`, `VOT_PICKLEBALL`, `GIAY`, `BONG_CAU`, `PHU_KIEN` | `DungCu.LoaiDungCu` |
| `TrangThaiThueDungCu` | `DANG_THUE`, `DA_TRA`, `HU_HONG`, `HUY` | `ThueDungCu.TrangThai` |
| `TrangThaiHoaDon` | `NHAP`, `DA_PHAT_HANH` | `HoaDon.TrangThai` |
| `LoaiKhoanThu` | `TIEN_SAN`, `THUE_DUNG_CU`, `BOI_THUONG_HU_HONG`, `PHU_THU` | `ChiTietHoaDon.LoaiKhoan` |
| `PhuongThucThanhToan` | `TIEN_MAT`, `CHUYEN_KHOAN`, `VI_DIEN_TU` | `ThanhToan.PhuongThuc` |
| `TrangThaiBaoTri` | `MOI`, `DANG_XU_LY`, `HOAN_TAT`, `HUY` | `BaoTriSan.TrangThai` |
| `DoiTuongThongBao` | `TAT_CA`, `CUM_SAN`, `KHACH_HANG` | `ThongBao.DoiTuong` |

#### b) Bảng ánh xạ 14 Quan hệ (RR) sang Lớp Entity Java (`vn.sport.mis.entity`)

| STT | Lớp Java | Khóa chính | Tham chiếu đối tượng (`@ManyToOne`/`@OneToOne`/`@OneToMany`) | Thuộc tính mô tả chính |
|---:|---|---|---|---|
| 1 | `VaiTro` | `Integer maVaiTro` | `List<NguoiDung>` | `TenVaiTro`, `moTa`, `trangThai`, `ngayTao`, `ngayCapNhat` |
| 2 | `NguoiDung` | `Integer maNguoiDung` | `VaiTro`, `KhachHang` (`0..1`) | `tenDangNhap`, `matKhauHash`, `hoTen`, `email`, `soDienThoai`, `trangThai` |
| 3 | `CumSan` | `Integer maCum` | `NguoiDung quanLy`, `List<SanTheThao>`, `List<KhungGioGia>`, `List<DungCu>` | `tenCum`, `diaChi`, `soDienThoai`, `gioMoCua`, `gioDongCua`, `trangThai` |
| 4 | `SanTheThao` | `Integer maSan` | `CumSan`, `List<DatSan>`, `List<BaoTriSan>` | `maSoSan`, `LoaiSan`, `giaCoBan`, `TrangThaiSan`, `moTa` |
| 5 | `KhachHang` | `Integer maKhachHang` | `NguoiDung` (nullable), `List<DatSan>` | `hoTen`, `soDienThoai`, `cccd`, `gioiTinh`, `HangThanhVien`, `trangThai` |
| 6 | `KhungGioGia` | `Integer maKhungGio` | `CumSan` | `LoaiSan`, `LoaiNgayGia`, `tenKhungGio`, `gioBatDau`, `gioKetThuc`, `donGiaGio` |
| 7 | `DatSan` | `Integer maDatSan` | `SanTheThao`, `KhachHang`, `NguoiDung nguoiTao`, `List<ThueDungCu>`, `HoaDon` | `maPhieuDat`, `ngayDat`, `gioBatDau`, `gioKetThuc`, `tienSan`, `tienCoc`, `TrangThaiDatSan` |
| 8 | `DungCu` | `Integer maDungCu` | `CumSan`, `List<ThueDungCu>` | `tenDungCu`, `LoaiDungCu`, `soLuongTong`, `soLuongKhaDung`, `donGiaThue`, `giaBoiThuong` |
| 9 | `ThueDungCu` | `Integer maThue` | `DatSan`, `DungCu` | `soLuong`, `donGiaApDung`, `thoiGianGiao`, `thoiGianTra`, `TrangThaiThueDungCu` |
| 10 | `HoaDon` | `Integer maHoaDon` | `DatSan`, `NguoiDung nguoiLap`, `List<ChiTietHoaDon>`, `List<ThanhToan>` | `ngayLap`, `hanThanhToan`, `tongTien`, `TrangThaiHoaDon` |
| 11 | `ChiTietHoaDon` | `Integer maChiTiet` | `HoaDon`, `ThueDungCu` (nullable) | `LoaiKhoanThu`, `tenKhoan`, `soLuong`, `donGia`, `thanhTien` |
| 12 | `ThanhToan` | `Integer maThanhToan` | `HoaDon`, `NguoiDung nguoiThu` | `maBienLai`, `soTien`, `PhuongThucThanhToan`, `ngayThanhToan`, `ghiChu` |
| 13 | `BaoTriSan` | `Integer maBaoTri` | `SanTheThao`, `DungCu`, `NguoiDung nguoiBao`, `NguoiDung nguoiXuLy` | `tieuDe`, `moTa`, `mucUuTien`, `TrangThaiBaoTri`, `ngayBao`, `ngayHoanTat`, `chiPhi` |
| 14 | `ThongBao` | `Integer maThongBao` | `NguoiDung nguoiDang`, `CumSan`, `KhachHang` | `tieuDe`, `noiDung`, `DoiTuongThongBao`, `ngayBatDau`, `ngayKetThuc`, `trangThai` |

---

## 📌 PHẦN 7. GHI CHÚ PHẠM VI BÁO CÁO

1. Buổi báo cáo Thứ Ba, ngày 29/12/2026 chỉ nghiệm thu **bản thiết kế MIS**: tổng quan nghiệp vụ, mô hình **14 thực thể**, lược đồ **ERD & RR**, đặc tả **20 chức năng (`F01–F20`)**, luồng nghiệp vụ & sơ đồ tuần tự, kiến trúc 3 tầng **Java + C# + SQL Server**, ánh xạ **Java Entity/Enum** và **30 câu truy vấn (`Q01–Q30`)**.
2. Toàn bộ phần Java/C# trong tài liệu mang tính định hướng thiết kế, **không trình bày mã nguồn ứng dụng hoàn chỉnh**.
3. Các câu T-SQL và script `CREATE TABLE` / `INSERT INTO` trong Phần 5 đã được đối chiếu tĩnh khớp 100% tên bảng, tên cột và kiểu dữ liệu với thiết kế 14 thực thể ở Phần 2.
