# FINAL IMPLEMENTATION REPORT — HỆ THỐNG MIS JAVA SWING + C# WINFORMS

Báo cáo tổng kết kết quả triển khai hoàn chỉnh cả hai dự án theo tài liệu thiết kế gốc và kiến trúc **API Mode (Spring Boot + SQL Server)** song song **Demo Mode (JSON cục bộ)**.

---

## 1. Thống kê tổng quan dự án

| Chỉ tiêu | MIS Sân Thể Thao (`MIS_SanTheThao`) | MIS Nhà Trọ (`MIS_NhaTro`) |
|---|---|---|
| **Thành viên theo tài liệu gốc** | `25110227` — Đặng Đoàn Minh Khang<br>`25110335` — Ngô Đức Thành | `25110371` — Huỳnh Thị Thùy Trang<br>`25110283` — Lê Thị Tuyết Nhi<br>`25110289` — Bùi Tấn Phát |
| **Số thực thể SQL & Domain** | 14 thực thể | 14 thực thể |
| **Số truy vấn MIS (`Queries_Q01_Q30.sql`)** | 30 truy vấn (`Q01–Q30`) | 30 truy vấn (`Q01–Q30`) |
| **Tổng bản ghi dữ liệu mẫu** | **4.078** bản ghi (yêu cầu >= 3.368) | **11.912** bản ghi (yêu cầu >= 8.318) |
| **Số REST API Spring Boot** | **48 endpoints** (cổng `8080`) | **50 endpoints** (cổng `8081`) |
| **Số file Java Backend** | 78 file `.java` | 73 file `.java` |
| **Số file Java Swing Desktop (`main+test`)** | 33 file `.java` | 33 file `.java` |
| **Số file C# WinForms Desktop** | 29 file `.cs` | 28 file `.cs` |
| **Bảng màu chủ đạo** | Teal / Emerald (`#0F766E`, `#14B8A6`, `#22C55E`) | Blue / Indigo (`#2563EB`, `#4F46E5`, `#0EA5E9`) |
| **Ảnh chụp UI Java Swing thực tế** | 8 ảnh (`MIS_SanTheThao/screenshots/`) | 9 ảnh (`MIS_NhaTro/screenshots/`) |

---

## 2. Tổng số màn hình & chức năng đã triển khai (trên cả Swing & WinForms)

### 2.1 MIS Quản lý Cụm Sân Thể Thao (24 nhóm giao diện nghiệp vụ)
1. Đăng nhập (chọn Demo Mode / API Mode, kiểm tra kết nối `/api/health`, chọn nhanh tài khoản demo, Light/Dark).
2. Dashboard tổng quan (12 thẻ KPI tính từ dữ liệu thật + 5 biểu đồ + danh sách hóa đơn quá hạn).
3. Quản lý cụm sân (CRUD, lọc, tìm kiếm, phân trang, xuất CSV/Excel).
4. Quản lý sân thể thao (CRUD, lọc theo loại Cầu lông/Pickleball & trạng thái).
5. Quản lý khách hàng (CRUD, tìm theo SĐT/CCCD, phân hạng thành viên).
6. Quản lý khung giờ & bảng giá (CRUD phân biệt Ngày thường / Cuối tuần).
7. Lịch đặt sân theo ngày (`Q12`), Tìm sân trống chống trùng giờ (`08`), Tạo phiếu đặt sân (`09`), Quản lý danh sách đặt sân (`10`: Xác nhận, Check-in, Hoàn thành, Hủy).
8. Quản lý kho dụng cụ (`11`), Cho thuê dụng cụ kiểm tra tồn kho (`12`), Trả dụng cụ (`13`), Xử lý hư hỏng bồi thường (`14`).
9. Quản lý hóa đơn (`15`), Chi tiết hóa đơn & khoản thu (`16`), Quản lý thanh toán nhiều đợt & công nợ (`17`).
10. Bảo trì sân/dụng cụ (`18`), Quản lý thông báo (`19`).
11. Quản lý tài khoản (`20`), Vai trò & phân quyền (`21`), Báo cáo thống kê MIS `Q01–Q30` (`22`), Hồ sơ cá nhân & đổi mật khẩu (`23`), Cài đặt hệ thống & khôi phục dữ liệu mẫu (`24`).

### 2.2 MIS Quản lý Nhà Trọ & Dịch vụ Cư dân (26 nhóm giao diện nghiệp vụ)
1. Đăng nhập (Demo Mode / API Mode 8081, nút tài khoản demo Admin/Quản lý/Cư dân).
2. Dashboard tổng quan (12 thẻ KPI tỷ lệ lấp đầy, doanh thu, công nợ, sự cố, HĐ sắp hết hạn + 4 biểu đồ + danh sách hóa đơn nợ).
3. Quản lý khu trọ (`03`), Quản lý phòng (`04`), Sơ đồ phòng trực quan 220 phòng (`05` theo màu Trống / Đang thuê / Bảo trì).
4. Quản lý cư dân (`06` — chặn xóa khi đã phát sinh hợp đồng).
5. Quản lý hợp đồng thuê (`07`), Tạo hợp đồng kiểm tra trùng phòng trống (`08`), Gia hạn hợp đồng (`09`), Thanh lý hợp đồng (`10`).
6. Quản lý danh mục dịch vụ (`11`), Đăng ký / hủy dịch vụ theo hợp đồng (`12`).
7. Ghi chỉ số điện nước kiểm tra `moi >= cu` (`13`), Lịch sử điện nước (`14`).
8. Quản lý hóa đơn (`15`), Tạo hóa đơn hàng loạt theo kỳ & khu (`16`), Chi tiết hóa đơn (`17`), Thanh toán một phần / toàn bộ (`18`), Theo dõi công nợ (`19`).
9. Quản lý sự cố & bảo trì (`20`), Quản lý thông báo cư dân (`21`).
10. Quản lý tài khoản (`22`), Vai trò & phân quyền (`23`), Báo cáo thống kê MIS `Q01–Q30` (`24`), Hồ sơ cá nhân (`25`), Cài đặt hệ thống & khôi phục dữ liệu mẫu (`26`).

---

## 3. Kết quả Build, Test & Các vấn đề còn tồn tại

| Hạng mục | Kết quả | Chi tiết |
|---|---|---|
| Spring Boot Backend (`mvn compile`) | Đạt | Sport `78` files & Rental `73` files biên dịch thành công |
| Java Swing JUnit 5 (`mvn test`) | Đạt | Sport `5/5` PASS, Rental `4/4` PASS (Demo Mode) |
| Java Swing JAR Packaging (`mvn package`) | Đạt | Sinh `sport-court-swing-1.0.0.jar` & `rental-mis-swing-1.0.0.jar` |
| Java Swing Visual Run (`DISPLAY=:0`) | Đạt | 17 ảnh thật không tràn chữ ở Light/Dark Mode |
| C# Core Roslyn Check (`.NET 10.0.16`) | Đạt | `SportCore` (`12` files) `exit=0`, `RentalCore` (`12` files) `exit=0`, UI `0` lỗi nội bộ |
| Chạy thực tế C# WinForms EXE | Giới hạn môi trường | Môi trường hiện tại là Fedora Linux (không có Windows Desktop Runtime để run WinForms GUI) |
| Kết nối SQL Server live | Giới hạn môi trường | Chưa có SQL Server instance chạy cục bộ trên Linux; đã xác minh Schema/Seed/VerifyData bằng Python + Spring JPA compile |

---

## 4. Hướng dẫn khởi chạy & Tài khoản Demo

### Khởi chạy nhanh trên Linux / Fedora
- MIS Sân Thể Thao (Java Swing): `./RUN_JAVA_SWING.sh sport`
- MIS Nhà Trọ (Java Swing): `./RUN_JAVA_SWING.sh rental`
- Build toàn bộ Backend + Swing: `./BUILD_ALL.sh`

### Khởi chạy trên Windows
1. Mở SQL Server Management Studio, chạy `Schema.sql`, `SeedData.sql`, kiểm tra với `VerifyData.sql`.
2. Chạy Backend: `RUN_BACKEND.bat sport` (cổng `8080`) hoặc `RUN_BACKEND.bat rental` (cổng `8081`).
3. Chạy Java Swing: `RUN_JAVA_SWING.bat sport` / `RUN_JAVA_SWING.bat rental`.
4. Chạy & kiểm thử C# WinForms (1366×768, 1920×1080, DPI 125%/150%): `RUN_CSHARP_WINFORMS.bat sport` / `RUN_CSHARP_WINFORMS.bat rental`.

### Tài khoản Demo
- **Sân Thể Thao:** `admin_khang` / `Admin@123`, `ql_thanh` / `QuanLy@123`, `kh_minh` / `Khach@123`
- **Nhà Trọ:** `admin` / `Admin@123`, `ql_khua` / `QuanLy@123`, `ql_khub` / `QuanLy@123`, `cd_an` / `CuDan@123`
