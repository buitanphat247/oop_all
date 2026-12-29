# MIS Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ (`MIS_SanTheThao`)

**Nhóm thực hiện (theo tài liệu thiết kế gốc [Design_SanTheThao_MIS_Khang_Thanh.md](../Design_SanTheThao_MIS_Khang_Thanh.md)):**
- `25110227` — **Đặng Đoàn Minh Khang** (`Q01–Q15`)
- `25110335` — **Ngô Đức Thành** (`Q16–Q30`)

---

## Cấu trúc thư mục
- `database/`:
  - `Schema.sql`: Tạo 14 bảng SQL Server, Primary Key, Foreign Key, Index, Check Constraint.
  - `SeedData.sql`: Sinh **4.078 bản ghi** mẫu nhất quán trên 14 bảng (tối thiểu yêu cầu 3.368).
  - `Queries_Q01_Q30.sql`: Đầy đủ 30 truy vấn T-SQL phân chia `Q01–Q15` và `Q16–Q30`.
  - `VerifyData.sql`: Kiểm tra số lượng từng bảng và tính toàn vẹn dữ liệu.
- `demo-data/`: `sport_demo_data.json` (**4.078 bản ghi**) cho Demo Mode offline (tự động lưu trạng thái làm việc sang `sport_demo_working.json` và hỗ trợ khôi phục dữ liệu mẫu).
- `java/`:
  - Spring Boot 3.4 REST API (`78` file nguồn, **48 REST API**, cổng mặc định `8080`, JWT + `DataScopeGuard`).
  - `swing-desktop/`: Ứng dụng **Java Swing Desktop** (`33` file `.java`, FlatLaf 3.5.4 + JFreeChart 1.5.5 + Jackson 2.18.2 + JUnit 5), hỗ trợ **Demo Mode** và **API Mode**, Light/Dark Mode.
- `csharp/`: Giải pháp **C# WinForms (.NET 8 Windows)** (`SportCourtMIS.sln`, `29` file `.cs`), hỗ trợ song song **Demo Mode** và **API Mode**, Light/Dark Mode, biểu đồ GDI+ (`ChartCanvasPanel`), bảng phân trang + xuất CSV/Excel XML.
- `screenshots/`: Ảnh chụp màn hình thực tế Java Swing Desktop (`8` ảnh Light/Dark tại 1366×768 và 1600×920).

---

## Tài khoản đăng nhập mẫu (Demo Mode & API Mode)
| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
|---|---|---|---|
| `Admin` | `admin_khang` | `Admin@123` | Đặng Đoàn Minh Khang — Toàn quyền |
| `QuanLy` | `ql_thanh` | `QuanLy@123` | Ngô Đức Thành — Quản lý cụm sân #1 |
| `QuanLy` | `ql_nam` | `QuanLy@123` | Quản lý cụm sân #2 (cùng các tài khoản `ql_san_006..021`) |
| `KhachHang` | `kh_minh` | `Khach@123` | Khách hàng mẫu (cùng `kh_vy`, `kh_sport_022..160`) |

---

## Hướng dẫn khởi chạy
### 1. Chạy trực tiếp Java Swing (Demo Mode hoặc API Mode)
- Linux / Fedora:
  ```bash
  ./RUN_JAVA_SWING.sh sport
  ```
- Windows:
  ```bat
  RUN_JAVA_SWING.bat sport
  ```

### 2. Chạy Backend Spring Boot + SQL Server (API Mode cổng 8080)
1. Chạy `MIS_SanTheThao/database/Schema.sql` và `MIS_SanTheThao/database/SeedData.sql` trên SQL Server.
2. Cấu hình `DB_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET` (tối thiểu 32 byte khi chạy production) và chạy:
   ```bash
   ./RUN_BACKEND.sh sport
   ```
3. Trên ứng dụng Java Swing hoặc C# WinForms, chọn chế độ **API Mode** (`http://localhost:8080`).

### 3. Chạy C# WinForms (trên Windows với .NET 8 Desktop SDK)
```bat
RUN_CSHARP_WINFORMS.bat sport
```
