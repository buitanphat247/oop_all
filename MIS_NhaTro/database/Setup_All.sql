-- ============================================================
-- MASTER SETUP SCRIPT (SQLCMD Mode trong SSMS hoặc sqlcmd CLI)
-- Tạo Database -> Tạo 14 bảng -> Nạp dữ liệu mẫu -> Kiểm tra số dòng
-- ============================================================
:on error exit
:r ./00_CreateDatabase.sql
GO
USE [QuanLyNhaTroMIS];
GO
:r ./Schema.sql
GO
:r ./SeedData.sql
GO
:r ./VerifyData.sql
GO
