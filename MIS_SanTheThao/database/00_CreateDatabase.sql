-- ============================================================
-- TẠO DATABASE SQL SERVER CHO MIS SÂN THỂ THAO (SportCourtMIS)
-- Chạy trực tiếp trong SSMS / Azure Data Studio / sqlcmd
-- ============================================================
IF DB_ID(N'SportCourtMIS') IS NULL
BEGIN
    CREATE DATABASE [SportCourtMIS];
END
GO

USE [SportCourtMIS];
GO
