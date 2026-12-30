-- ============================================================
-- TẠO DATABASE SQL SERVER CHO MIS NHÀ TRỌ (QuanLyNhaTroMIS)
-- Chạy trực tiếp trong SSMS / Azure Data Studio / sqlcmd
-- ============================================================
IF DB_ID(N'QuanLyNhaTroMIS') IS NULL
BEGIN
    CREATE DATABASE [QuanLyNhaTroMIS];
END
GO

USE [QuanLyNhaTroMIS];
GO
