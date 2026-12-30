# Cấu hình kết nối SQL Server — MIS Sân Thể Thao (`SportCourtMIS`)

## 1. Thông số kết nối trực tiếp (SSMS / Azure Data Studio / DBeaver)
- **Server / Host:** `localhost,1433` (hoặc `localhost`)
- **Authentication:** SQL Server Authentication
- **Database:** `SportCourtMIS`
- **Username:** `sa`
- **Password:** `YourStrong@Passw0rd`
- **Trust Server Certificate:** `True` (bật nếu dùng TLS mặc định)

## 2. Khởi tạo nhanh chỉ 1 lệnh
- **Cách A — Docker (tự bật SQL Server + tạo bảng + nạp dữ liệu mẫu):**
  ```bash
  cd MIS_SanTheThao/database
  docker compose up -d
  ```
- **Cách B — SQL Server có sẵn trên máy (Windows/Linux):**
  - Windows: chạy `INIT_DB.bat`
  - Linux/macOS: chạy `./INIT_DB.sh`
- **Cách C — SSMS (SQL Server Management Studio):**
  1. Mở `Setup_All.sql` -> bật **Query > SQLCMD Mode** -> nhấn **Execute (F5)**
  2. Hoặc chạy lần lượt: `00_CreateDatabase.sql` -> `Schema.sql` -> `SeedData.sql` -> `VerifyData.sql`

## 3. Chuỗi kết nối cho ứng dụng
- **Spring Boot JDBC (`application.yml`):**
  ```text
  jdbc:sqlserver://localhost:1433;databaseName=SportCourtMIS;encrypt=true;trustServerCertificate=true
  ```
- **C# / ADO.NET:**
  ```text
  Server=localhost,1433;Database=SportCourtMIS;User Id=sa;Password=YourStrong@Passw0rd;TrustServerCertificate=True;
  ```
