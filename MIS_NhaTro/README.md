# MIS Quản lý Nhà trọ & Dịch vụ Cư dân (`MIS_NhaTro`)

**Nhóm thực hiện (theo tài liệu thiết kế gốc [De_bai_MIS_Quan_ly_Nha_tro_va_Dich_vu_Cu_dan.md](../De_bai_MIS_Quan_ly_Nha_tro_va_Dich_vu_Cu_dan.md)):**
- `25110371` — **Huỳnh Thị Thùy Trang** (`Q21–Q30`)
- `25110283` — **Lê Thị Tuyết Nhi** (`Q01–Q10`)
- `25110289` — **Bùi Tấn Phát** (`Q11–Q20`)

---

## Cấu trúc thư mục
- `database/`:
  - `Schema.sql`: Tạo 14 bảng SQL Server, Primary Key, Foreign Key, Index, Check Constraint.
  - `SeedData.sql`: Sinh **11.912 bản ghi** mẫu nhất quán trên 14 bảng (tối thiểu yêu cầu 8.318).
  - `Queries_Q01_Q30.sql`: Đầy đủ 30 truy vấn T-SQL phân chia `Q01–Q10`, `Q11–Q20`, `Q21–Q30`.
  - `VerifyData.sql`: Kiểm tra số lượng từng bảng và tính toàn vẹn dữ liệu.
- `demo-data/`: `rental_demo_data.json` (**11.912 bản ghi**) cho Demo Mode offline (tự động lưu trạng thái sang `rental_demo_working.json` và hỗ trợ khôi phục dữ liệu mẫu).
- `java/`:
  - Spring Boot 3.4 REST API (`73` file nguồn, **50 REST API**, cổng mặc định `8081`, JWT + `DataScopeGuard`).
  - `swing-desktop/`: Ứng dụng **Java Swing Desktop** (`33` file `.java`, FlatLaf 3.5.4 + JFreeChart 1.5.5 + Jackson 2.18.2 + JUnit 5), hỗ trợ **Demo Mode** và **API Mode**, Light/Dark Mode.
- `csharp/`: Giải pháp **C# WinForms (.NET 8 Windows)** (`RentalMIS.sln`, `28` file `.cs`), hỗ trợ song song **Demo Mode** và **API Mode**, Light/Dark Mode, sơ đồ phòng trực quan, biểu đồ GDI+ (`ChartCanvasPanel`), xuất CSV/Excel XML.
- `screenshots/`: Ảnh chụp màn hình thực tế Java Swing Desktop (`9` ảnh Light/Dark gồm Sơ đồ phòng 220 phòng, Dashboard, Hợp đồng, Điện nước, Hóa đơn, Báo cáo).

---

## Tài khoản đăng nhập mẫu (Demo Mode & API Mode)
| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
|---|---|---|---|
| `Admin` | `admin` | `Admin@123` | Huỳnh Thị Thùy Trang — Toàn quyền |
| `QuanLy` | `ql_khua` | `QuanLy@123` | Lê Thị Tuyết Nhi — Quản lý Khu A |
| `QuanLy` | `ql_khub` | `QuanLy@123` | Bùi Tấn Phát — Quản lý Khu B (cùng `ql_khu_006..021`) |
| `CuDan` | `cd_an` | `CuDan@123` | Cư dân mẫu (cùng `cd_binh`, `cd_tro_022..160`) |

---

## Hướng dẫn khởi chạy
### 1. Chạy trực tiếp Java Swing (Demo Mode hoặc API Mode)
- Linux / Fedora:
  ```bash
  ./RUN_JAVA_SWING.sh rental
  ```
- Windows:
  ```bat
  RUN_JAVA_SWING.bat rental
  ```

### 2. Chạy Backend Spring Boot + SQL Server (API Mode cổng 8081)
1. Chạy `MIS_NhaTro/database/Schema.sql` và `MIS_NhaTro/database/SeedData.sql` trên SQL Server.
2. Cấu hình `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` và chạy:
   ```bash
   ./RUN_BACKEND.sh rental
   ```
3. Trên ứng dụng Java Swing hoặc C# WinForms, chọn chế độ **API Mode** (`http://localhost:8081`).

### 3. Chạy C# WinForms (trên Windows với .NET 8 Desktop SDK)
```bat
RUN_CSHARP_WINFORMS.bat rental
```
