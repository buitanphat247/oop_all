# MIS Quản lý Cụm Sân Thể thao (Cầu lông / Pickleball) & Cho thuê Dụng cụ (`MIS_SanTheThao`)

**Nhóm thực hiện (theo tài liệu thiết kế gốc [Design_SanTheThao_MIS_Khang_Thanh.md](../Design_SanTheThao_MIS_Khang_Thanh.md)):**
- `25110227` — **Đặng Đoàn Minh Khang** (`Q01–Q15`)
- `25110335` — **Ngô Đức Thành** (`Q16–Q30`)

---

## 1. Hướng dẫn chạy dự án từ A → Z (Bật SQL Database trước)

Hệ thống chạy theo luồng: **SQL Server (`:1433`) → Spring Boot Backend (`:8080`) → Java Swing / C# WinForms**.  
Ứng dụng Desktop hỗ trợ **tự động dò kết nối** khi mở màn hình Đăng nhập:
- Nếu **SQL Server + Backend (`:8080`) đã bật** → tự động chọn **API Mode** (đọc/ghi dữ liệu chính trên SQL Server).
- Nếu **chưa bật Backend** → tự động chuyển sang **Demo Mode** (dùng bộ JSON cục bộ `demo-data/sport_demo_data.json`).

---

### Bước 1 — Bật SQL Server Database (`SportCourtMIS`) trước

#### Cách A: Dùng Docker Compose (Khuyên dùng — tự tạo DB + 14 bảng + nạp 4.078 bản ghi)
1. Mở terminal tại thư mục `MIS_SanTheThao/database`:
   ```bash
   cd MIS_SanTheThao/database
   docker compose up -d sqlserver db-init
   ```
2. Kiểm tra log nạp dữ liệu thành công (thấy đủ 14 bảng và `SportCourtMIS ready!`):
   ```bash
   docker logs sportcourt_db_init
   ```
3. Mở **SSMS / Azure Data Studio / DBeaver** để xem dữ liệu trực tiếp với thông số:
   | Thông số | Giá trị |
   |---|---|
   | **Server / Host** | `localhost,1433` |
   | **Database** | `SportCourtMIS` |
   | **Username** | `sa` |
   | **Password** | `YourStrong@Passw0rd` |
   | **TrustServerCertificate** | `True` |

#### Cách B: Dùng SQL Server cài sẵn trên máy (không dùng Docker)
- **Windows:** chạy `MIS_SanTheThao\database\INIT_DB.bat`
- **Linux / macOS:** chạy `./MIS_SanTheThao/database/INIT_DB.sh`
- **SSMS:** mở `MIS_SanTheThao/database/Setup_All.sql` → bật **Query → SQLCMD Mode** → nhấn **Execute (F5)** (hoặc chạy lần lượt `00_CreateDatabase.sql` → `Schema.sql` → `SeedData.sql` → `VerifyData.sql`).

---

### Bước 2 — Bật Spring Boot Backend (`http://localhost:8080`)

#### Nếu dùng Docker (bật luôn cả SQL Server + Backend trong 1 lệnh):
```bash
cd MIS_SanTheThao/database
docker compose up -d
```
*(Service `backend` tự động đợi `db-init` hoàn tất rồi mới khởi chạy trên cổng `8080`).*

#### Nếu chạy Backend bằng Maven / Java trực tiếp trên máy:
```bash
./RUN_BACKEND.sh sport
# Hoặc:
mvn -f MIS_SanTheThao/java/pom.xml spring-boot:run
```
*(Thông số DB mặc định nằm trong `MIS_SanTheThao/java/src/main/resources/application.yml`, có thể ghi đè qua biến môi trường `DB_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET`).*

#### Kiểm tra Backend đã kết nối SQL Server thành công:
```bash
curl http://localhost:8080/api/health
```
Kết quả chuẩn:
```json
{"status":"UP","service":"sport-court-api"}
```

---

### Bước 3 — Chạy ứng dụng Desktop (Java Swing & C# WinForms)

#### 3.1. Chạy Java Swing (Linux / macOS / Windows)
- Chạy từ file `.jar` đã build sẵn:
  ```bash
  java -jar MIS_SanTheThao/java/swing-desktop/target/sport-court-swing-1.0.0.jar
  ```
- Hoặc chạy qua Maven / script:
  ```bash
  ./RUN_JAVA_SWING.sh sport        # Linux / macOS
  RUN_JAVA_SWING.bat sport         # Windows
  ```

#### 3.2. Chạy C# WinForms (Windows)
- Chạy trực tiếp file thực thi đã publish:
  ```bat
  MIS_SanTheThao\csharp\publish-win64\SportCourtMIS.WinForms.exe
  ```
- Hoặc chạy từ source bằng .NET 8 Desktop SDK:
  ```bat
  RUN_CSHARP_WINFORMS.bat sport
  ```

> **Lưu ý khi đăng nhập:** Ở màn hình Đăng nhập, app tự động kiểm tra `http://localhost:8080`. Nếu thấy thông báo *"Đã kết nối API Server + SQL Server (Dữ liệu chính)"*, bạn chỉ cần chọn tài khoản mẫu hoặc nhập `admin_khang` / `Admin@123` rồi bấm **Đăng nhập**. Cả Java Swing và C# WinForms sẽ thao tác chung trên cùng 1 database `SportCourtMIS`.

---

### Bước 4 — Dừng hệ thống / Khôi phục dữ liệu sạch (khi cần)
- **Tắt Backend & SQL Server (giữ nguyên dữ liệu đã thao tác):**
  ```bash
  cd MIS_SanTheThao/database
  docker compose down
  ```
- **Xóa sạch volume để seed lại 4.078 bản ghi từ đầu:**
  ```bash
  cd MIS_SanTheThao/database
  docker compose down -v
  docker compose up -d
  ```

---

## 2. Kiến trúc hệ thống

```text
┌─────────────────────────────┐
│  Java Swing Desktop (.jar)  │──┐
└─────────────────────────────┘  │   API Mode (HTTP REST + JWT)
                                 ├──► Spring Boot Backend (:8080) ──► SQL Server (:1433 / SportCourtMIS)
┌─────────────────────────────┐  │
│  C# WinForms Desktop (.exe) │──┘
└─────────────────────────────┘
        │
        └── Demo Mode (Auto-fallback khi offline) ──► demo-data/sport_demo_data.json (4.078 bản ghi)
```

---

## 3. Sơ đồ ERD (14 thực thể)

```mermaid
erDiagram
    VaiTro ||--o{ NguoiDung : "phan_quyen"
    NguoiDung ||--o{ CumSan : "quan_ly"
    NguoiDung ||--o| KhachHang : "lien_ket_tai_khoan"
    NguoiDung ||--o{ DatSan : "tao_phieu"
    NguoiDung ||--o{ HoaDon : "lap_hoa_don"
    NguoiDung ||--o{ ThanhToan : "thu_tien"
    NguoiDung ||--o{ BaoTriSan : "bao_cao_xu_ly"
    NguoiDung ||--o{ ThongBao : "dang_thong_bao"

    CumSan ||--o{ SanTheThao : "gom"
    CumSan ||--o{ KhungGioGia : "ap_dung_gia"
    CumSan ||--o{ DungCu : "quan_ly_kho"
    CumSan ||--o{ ThongBao : "gui_theo_cum"

    SanTheThao ||--o{ DatSan : "duoc_dat"
    SanTheThao ||--o{ BaoTriSan : "bao_tri"

    KhachHang ||--o{ DatSan : "dat_san"
    KhachHang ||--o{ ThongBao : "nhan_rieng"

    DatSan ||--o{ ThueDungCu : "thue_kem"
    DatSan ||--o| HoaDon : "xuat_hoa_don"

    DungCu ||--o{ ThueDungCu : "cho_thue"
    DungCu ||--o{ BaoTriSan : "bao_tri_dung_cu"

    HoaDon ||--o{ ChiTietHoaDon : "gom_khoan"
    HoaDon ||--o{ ThanhToan : "thanh_toan"
    ThueDungCu ||--o{ ChiTietHoaDon : "tinh_phi"

    VaiTro {
        int MaVaiTro PK
        varchar TenVaiTro
        nvarchar MoTa
    }
    NguoiDung {
        int MaNguoiDung PK
        int MaVaiTro FK
        varchar TenDangNhap
        varchar MatKhauHash
        nvarchar HoTen
        bit TrangThai
    }
    CumSan {
        int MaCum PK
        nvarchar TenCum
        nvarchar DiaChi
        int MaQuanLy FK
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
        varchar SoDienThoai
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
        varchar MaPhieuDat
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
        decimal GiaBoiThuong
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
        datetime2 NgayLap
        decimal TongTien
        varchar TrangThai
    }
    ChiTietHoaDon {
        int MaChiTiet PK
        int MaHoaDon FK
        int MaThue FK
        varchar LoaiKhoan
        int SoLuong
        decimal DonGia
    }
    ThanhToan {
        int MaThanhToan PK
        int MaHoaDon FK
        int MaNguoiThu FK
        varchar MaBienLai
        decimal SoTien
        varchar PhuongThuc
    }
    BaoTriSan {
        int MaBaoTri PK
        int MaSan FK
        int MaDungCu FK
        nvarchar TieuDe
        varchar TrangThai
        decimal ChiPhi
    }
    ThongBao {
        int MaThongBao PK
        int MaNguoiDang FK
        nvarchar TieuDe
        varchar DoiTuong
        varchar TrangThai
    }
```

---

## 4. Cấu trúc thư mục

- `database/`:
  - `00_CreateDatabase.sql`: Tạo database `SportCourtMIS` nếu chưa tồn tại.
  - `Schema.sql`: Tạo 14 bảng SQL Server, Primary Key, Foreign Key, Index, Check Constraint.
  - `SeedData.sql`: Nạp **4.078 bản ghi** mẫu nhất quán trên 14 bảng (tối thiểu yêu cầu 3.368).
  - `Queries_Q01_Q30.sql`: Đầy đủ 30 truy vấn T-SQL phân chia `Q01–Q15` và `Q16–Q30`.
  - `VerifyData.sql`: Kiểm tra số lượng từng bảng và tính toàn vẹn dữ liệu.
  - `Setup_All.sql`, `docker-compose.yml`, `INIT_DB.sh`, `INIT_DB.bat`, `README_SQLSERVER.md`: Bộ khởi tạo SQL Server & Backend tự động.
- `demo-data/`: `sport_demo_data.json` (**4.078 bản ghi**) cho Demo Mode offline.
- `java/`:
  - Spring Boot 3.4 REST API + `Dockerfile` (cổng `8080`, cấu hình tại `src/main/resources/application.yml`).
  - `swing-desktop/`: Ứng dụng **Java Swing Desktop** (FlatLaf + JFreeChart + Jackson + JUnit 5), file chạy tại `swing-desktop/target/sport-court-swing-1.0.0.jar`.
- `csharp/`:
  - Giải pháp **C# WinForms (.NET 8 Windows)** (`SportCourtMIS.sln`), file publish Windows x64 tại `csharp/publish-win64/SportCourtMIS.WinForms.exe`.
- `screenshots/`: Ảnh chụp màn hình thực tế ứng dụng Java Swing (Light Mode).

---

## 5. Tài khoản đăng nhập mẫu (Demo Mode & API Mode)

| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
|---|---|---|---|
| `Admin` | `admin_khang` | `Admin@123` | Đặng Đoàn Minh Khang — Toàn quyền |
| `QuanLy` | `ql_thanh` | `QuanLy@123` | Ngô Đức Thành — Quản lý cụm sân #1 |
| `QuanLy` | `ql_nam` | `QuanLy@123` | Quản lý cụm sân #2 (cùng `ql_san_006..021`) |
| `KhachHang` | `kh_minh` | `Khach@123` | Khách hàng mẫu (cùng `kh_vy`, `kh_sport_022..160`) |
