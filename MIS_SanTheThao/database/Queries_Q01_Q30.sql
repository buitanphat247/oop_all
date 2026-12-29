-- ============================================================
-- 30 CÂU TRUY VẤN T-SQL (Q01–Q30) - CỤM SÂN THỂ THAO & DỤNG CỤ
-- Thành viên 1: 25110227 - Đặng Đoàn Minh Khang (Q01–Q15)
-- Thành viên 2: 25110335 - Ngô Đức Thành (Q16–Q30)
-- ============================================================

DECLARE @Ngay DATE = '2026-12-29';
DECLARE @Nam SMALLINT = 2026;
DECLARE @Thang TINYINT = 12;
DECLARE @MaCum INT = 1;
DECLARE @LoaiSan VARCHAR(20) = 'CauLong';
DECLARE @GioBatDau TIME(0) = '18:00:00';
DECLARE @GioKetThuc TIME(0) = '20:00:00';
DECLARE @TuKhoa NVARCHAR(100) = N'Minh';
DECLARE @MaHoaDon INT = 1;
DECLARE @TuNgay DATE = '2026-12-01';
DECLARE @DenNgay DATE = '2027-01-01';

-- Q01
SELECT n.MaNguoiDung, n.TenDangNhap, n.HoTen, n.Email, n.SoDienThoai, v.TenVaiTro, n.TrangThai
FROM NguoiDung n INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro ORDER BY n.MaNguoiDung;

-- Q02
SELECT c.MaCum, c.TenCum, s.LoaiSan, COUNT(s.MaSan) AS SoLuongSan
FROM CumSan c LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
GROUP BY c.MaCum, c.TenCum, s.LoaiSan ORDER BY c.MaCum, s.LoaiSan;

-- Q03
SELECT s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, s.GiaCoBan, s.MoTa
FROM SanTheThao s INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang' AND c.TrangThai = 1 AND s.LoaiSan = @LoaiSan ORDER BY c.TenCum, s.MaSoSan;

-- Q04
SELECT MaKhachHang, HoTen, SoDienThoai, HangThanhVien, GioiTinh, TrangThai
FROM KhachHang WHERE HoTen LIKE N'%' + @TuKhoa + N'%' OR SoDienThoai LIKE '%' + @TuKhoa + '%' ORDER BY HoTen;

-- Q05
SELECT k.MaKhungGio, c.TenCum, k.LoaiSan, k.LoaiNgay, k.TenKhungGio, k.GioBatDau, k.GioKetThuc, k.DonGiaGio
FROM KhungGioGia k INNER JOIN CumSan c ON c.MaCum = k.MaCum
WHERE k.TrangThai = 1 AND k.MaCum = @MaCum ORDER BY k.LoaiSan, k.LoaiNgay, k.GioBatDau;

-- Q06
SELECT c.MaCum, c.TenCum, COUNT(s.MaSan) AS TongSan,
       SUM(CASE WHEN s.TrangThai = 'SanSang' THEN 1 ELSE 0 END) AS SanSanSang,
       SUM(CASE WHEN s.TrangThai = 'BaoTri' THEN 1 ELSE 0 END) AS SanBaoTri,
       SUM(CASE WHEN s.LoaiSan = 'CauLong' THEN 1 ELSE 0 END) AS SoSanCauLong,
       SUM(CASE WHEN s.LoaiSan = 'Pickleball' THEN 1 ELSE 0 END) AS SoSanPickleball
FROM CumSan c LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum GROUP BY c.MaCum, c.TenCum ORDER BY c.MaCum;

-- Q07
SELECT c.MaCum, c.TenCum, c.DiaChi, c.SoDienThoai AS DienThoaiCum, c.GioMoCua, c.GioDongCua,
       n.HoTen AS TenQuanLy, n.SoDienThoai AS DienThoaiQuanLy, c.TrangThai
FROM CumSan c INNER JOIN NguoiDung n ON n.MaNguoiDung = c.MaQuanLy ORDER BY c.TenCum;

-- Q08
SELECT TOP (5) c.TenCum, k.LoaiSan, k.LoaiNgay, k.TenKhungGio, k.GioBatDau, k.GioKetThuc, k.DonGiaGio
FROM KhungGioGia k INNER JOIN CumSan c ON c.MaCum = k.MaCum WHERE k.TrangThai = 1 ORDER BY k.DonGiaGio DESC, k.MaKhungGio;

-- Q09
SELECT n.MaNguoiDung, n.TenDangNhap, n.HoTen, n.Email, n.SoDienThoai
FROM NguoiDung n INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
WHERE v.TenVaiTro = 'QuanLy' AND n.TrangThai = 1 ORDER BY n.HoTen;

-- Q10
SELECT HangThanhVien, GioiTinh, COUNT(*) AS SoKhachHang
FROM KhachHang WHERE TrangThai = 1 GROUP BY HangThanhVien, GioiTinh ORDER BY HangThanhVien, SoKhachHang DESC;

-- Q11
SELECT s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, s.GiaCoBan
FROM SanTheThao s INNER JOIN CumSan c ON c.MaCum = s.MaCum
WHERE s.TrangThai = 'SanSang' AND c.TrangThai = 1
  AND c.GioMoCua <= @GioBatDau AND c.GioDongCua >= @GioKetThuc
  AND NOT EXISTS (
      SELECT 1 FROM DatSan d WHERE d.MaSan = s.MaSan AND d.NgayDat = @Ngay
        AND d.TrangThai <> 'Huy' AND d.GioBatDau < @GioKetThuc AND d.GioKetThuc > @GioBatDau
  )
ORDER BY c.TenCum, s.MaSoSan;

-- Q12
SELECT d.MaPhieuDat, c.TenCum, s.MaSoSan, s.LoaiSan, kh.HoTen AS TenKhachHang, kh.SoDienThoai,
       d.GioBatDau, d.GioKetThuc, d.TienSan, d.TienCoc, d.TrangThai
FROM DatSan d
INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
INNER JOIN CumSan c ON c.MaCum = s.MaCum
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
WHERE d.NgayDat = @Ngay AND d.TrangThai <> 'Huy' ORDER BY c.TenCum, d.GioBatDau, s.MaSoSan;

-- Q13
SELECT MONTH(NgayDat) AS Thang, COUNT(*) AS SoLuotDat, SUM(TienSan) AS TongTienSanDuKien, SUM(TienCoc) AS TongTienCocCamKet
FROM DatSan WHERE TrangThai <> 'Huy' AND NgayDat >= DATEFROMPARTS(@Nam, 1, 1) AND NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayDat) ORDER BY Thang;

-- Q14
SELECT d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, s.MaSoSan, d.NgayDat, d.GioBatDau, d.GioKetThuc, d.TrangThai
FROM DatSan d INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
WHERE kh.HoTen LIKE N'%' + @TuKhoa + N'%' OR kh.SoDienThoai LIKE '%' + @TuKhoa + '%' ORDER BY d.NgayDat DESC, d.GioBatDau DESC;

-- Q15
SELECT TOP (5) s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan, COUNT(d.MaDatSan) AS SoLuotDat
FROM SanTheThao s INNER JOIN CumSan c ON c.MaCum = s.MaCum INNER JOIN DatSan d ON d.MaSan = s.MaSan
WHERE d.TrangThai <> 'Huy' AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1) AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY s.MaSan, s.MaSoSan, c.TenCum, s.LoaiSan ORDER BY SoLuotDat DESC, s.MaSan;

-- Q16
SELECT dc.MaDungCu, c.TenCum, dc.TenDungCu, dc.LoaiDungCu, dc.SoLuongTong, dc.SoLuongKhaDung,
       COALESCE(SUM(t.SoLuong), 0) AS TongSoLuongDaThue
FROM DungCu dc INNER JOIN CumSan c ON c.MaCum = dc.MaCum
LEFT JOIN ThueDungCu t ON t.MaDungCu = dc.MaDungCu AND t.TrangThai <> 'Huy'
GROUP BY dc.MaDungCu, c.TenCum, dc.TenDungCu, dc.LoaiDungCu, dc.SoLuongTong, dc.SoLuongKhaDung
ORDER BY TongSoLuongDaThue DESC, dc.MaDungCu;

-- Q17
SELECT t.MaThue, d.MaPhieuDat, kh.HoTen AS TenKhachHang, kh.SoDienThoai, dc.TenDungCu, t.SoLuong, t.ThoiGianGiao
FROM ThueDungCu t
INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan
INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'DangThue' ORDER BY t.ThoiGianGiao ASC, t.MaThue;

-- Q18
SELECT LoaiDungCu, COUNT(*) AS SoMatHang, SUM(SoLuongTong) AS TongTonKho, SUM(SoLuongKhaDung) AS TongKhaDung
FROM DungCu WHERE TrangThai = 1 GROUP BY LoaiDungCu ORDER BY TongTonKho DESC;

-- Q19
SELECT TOP (5) kh.MaKhachHang, kh.HoTen, kh.HangThanhVien, COUNT(d.MaDatSan) AS SoLuotHoanThanh,
       CAST(SUM(DATEDIFF(MINUTE, d.GioBatDau, d.GioKetThuc)) / 60.0 AS DECIMAL(10,2)) AS TongGioChoi
FROM KhachHang kh INNER JOIN DatSan d ON d.MaKhachHang = kh.MaKhachHang
WHERE d.TrangThai = 'HoanThanh' AND d.NgayDat >= DATEFROMPARTS(@Nam, 1, 1) AND d.NgayDat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY kh.MaKhachHang, kh.HoTen, kh.HangThanhVien ORDER BY TongGioChoi DESC, kh.MaKhachHang;

-- Q20
SELECT t.MaThue, d.MaPhieuDat, kh.HoTen AS TenKhachHang, dc.TenDungCu, t.SoLuong, dc.GiaBoiThuong,
       (t.SoLuong * dc.GiaBoiThuong) AS TienBoiThuongDuKien, t.ThoiGianTra
FROM ThueDungCu t INNER JOIN DatSan d ON d.MaDatSan = t.MaDatSan INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang INNER JOIN DungCu dc ON dc.MaDungCu = t.MaDungCu
WHERE t.TrangThai = 'HuHong' ORDER BY t.ThoiGianTra DESC, t.MaThue;

-- Q21
;WITH ThangTrongNam AS (SELECT v.Thang FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12)) v(Thang)),
ThuTheoThang AS (
    SELECT MONTH(t.NgayThanhToan) AS Thang, SUM(t.SoTien) AS DoanhThu
    FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, 1, 1) AND t.NgayThanhToan < DATEFROMPARTS(@Nam + 1, 1, 1)
    GROUP BY MONTH(t.NgayThanhToan)
)
SELECT @Nam AS Nam, m.Thang, COALESCE(a.DoanhThu, 0) AS DoanhThuThucThu
FROM ThangTrongNam m LEFT JOIN ThuTheoThang a ON a.Thang = m.Thang ORDER BY m.Thang;

-- Q22
SELECT h.MaHoaDon, d.MaPhieuDat, h.NgayLap, h.HanThanhToan, h.TongTien,
       COALESCE(SUM(t.SoTien), 0) AS DaThu, h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
GROUP BY h.MaHoaDon, d.MaPhieuDat, h.NgayLap, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0) ORDER BY h.HanThanhToan ASC, h.MaHoaDon;

-- Q23
SELECT h.MaHoaDon, d.MaPhieuDat, kh.HoTen AS TenKhachHang, kh.SoDienThoai, h.HanThanhToan,
       DATEDIFF(DAY, h.HanThanhToan, @Ngay) AS SoNgayQuaHan, h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND h.HanThanhToan < @Ngay
GROUP BY h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0) ORDER BY h.HanThanhToan ASC, h.MaHoaDon;

-- Q24
SELECT h.MaHoaDon, d.MaPhieuDat, h.NgayLap, c.LoaiKhoan, c.TenKhoan, c.SoLuong, c.DonGia, c.ThanhTien
FROM HoaDon h INNER JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
WHERE h.MaHoaDon = @MaHoaDon ORDER BY c.MaChiTiet;

-- Q25
SELECT t.PhuongThuc, COUNT(*) AS SoGiaoDich, SUM(t.SoTien) AS TongThu
FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, @Thang, 1) AND t.NgayThanhToan < DATEADD(MONTH, 1, DATEFROMPARTS(@Nam, @Thang, 1))
GROUP BY t.PhuongThuc ORDER BY TongThu DESC;

-- Q26
SELECT c.LoaiKhoan, COUNT(*) AS SoDongChiTiet, SUM(c.ThanhTien) AS TongGiaTri
FROM ChiTietHoaDon c INNER JOIN HoaDon h ON h.MaHoaDon = c.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap >= DATEFROMPARTS(@Nam, 1, 1) AND h.NgayLap < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY c.LoaiKhoan ORDER BY TongGiaTri DESC;

-- Q27
SELECT b.MaBaoTri, cs.TenCum, CASE WHEN b.MaSan IS NOT NULL THEN N'Sân' ELSE N'Dụng cụ' END AS PhanLoai,
       COALESCE(s.MaSoSan, dc.TenDungCu) AS DoiTuongBaoTri, b.TieuDe, b.NgayBao, b.MucUuTien,
       CASE b.MucUuTien WHEN 3 THEN N'Cao' WHEN 2 THEN N'Vừa' ELSE N'Thấp' END AS TenMucUuTien, b.TrangThai
FROM BaoTriSan b LEFT JOIN SanTheThao s ON s.MaSan = b.MaSan LEFT JOIN DungCu dc ON dc.MaDungCu = b.MaDungCu
LEFT JOIN CumSan cs ON cs.MaCum = COALESCE(s.MaCum, dc.MaCum)
WHERE b.TrangThai IN ('Moi', 'DangXuLy') ORDER BY b.MucUuTien DESC, b.NgayBao ASC, b.MaBaoTri;

-- Q28
SELECT MONTH(NgayHoanTat) AS Thang, COUNT(*) AS SoPhieuHoanTat, SUM(ChiPhi) AS TongChiPhiBaoTri
FROM BaoTriSan WHERE TrangThai = 'HoanTat' AND NgayHoanTat >= DATEFROMPARTS(@Nam, 1, 1) AND NgayHoanTat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayHoanTat) ORDER BY Thang;

-- Q29
SELECT MaThongBao, TieuDe, DoiTuong, MaCum, MaKhachHang, NgayBatDau, NgayKetThuc
FROM ThongBao WHERE TrangThai = 'DaDang' AND NgayKetThuc >= @Ngay AND NgayBatDau < DATEADD(DAY, 7, @Ngay)
ORDER BY NgayBatDau ASC, MaThongBao;

-- Q30
;WITH ThuTrongKy AS (
    SELECT COALESCE(SUM(t.SoTien), 0) AS DoanhThu
    FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND t.NgayThanhToan >= @TuNgay AND t.NgayThanhToan < @DenNgay
),
ThuLuyKe AS (SELECT MaHoaDon, SUM(SoTien) AS DaThu FROM ThanhToan WHERE NgayThanhToan < @DenNgay GROUP BY MaHoaDon),
NoCuoiKy AS (
    SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
    FROM HoaDon h LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap < @DenNgay
),
BaoTriTrongKy AS (SELECT COUNT(*) AS SoPhieuBaoTri FROM BaoTriSan WHERE NgayBao >= @TuNgay AND NgayBao < @DenNgay)
SELECT YEAR(@TuNgay) AS Nam, MONTH(@TuNgay) AS Thang, a.DoanhThu AS DoanhThuThucThu, b.CongNo AS CongNoCuoiKy, c.SoPhieuBaoTri AS SoPhieuBaoTriPhatSinh
FROM ThuTrongKy a CROSS JOIN NoCuoiKy b CROSS JOIN BaoTriTrongKy c;
