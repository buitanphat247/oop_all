-- ============================================================
-- 30 TRUY VAN NGHIEP VU & BAO CAO MIS (Q01 - Q30)
-- ============================================================
DECLARE @Nam INT = 2026, @Thang TINYINT = 12, @Ngay DATE = '2026-12-20';
DECLARE @TuNgay DATE = DATEFROMPARTS(@Nam, @Thang, 1);
DECLARE @DenNgay DATE = DATEADD(MONTH, 1, @TuNgay);
DECLARE @TuKhoa NVARCHAR(100) = N'Nguyễn', @MaKhu INT = 1, @Gia DECIMAL(18,0) = 50000, @MaHoaDon INT = 1;

-- Q01: Danh sach tai khoan dang hoat dong kem vai tro
SELECT n.MaNguoiDung, n.TenDangNhap, n.HoTen, v.TenVaiTro, n.Email, n.SoDienThoai
FROM NguoiDung n INNER JOIN VaiTro v ON v.MaVaiTro = n.MaVaiTro
WHERE n.TrangThai = 1 ORDER BY v.MaVaiTro, n.MaNguoiDung;

-- Q02: Danh sach khu tro kem so phong hien co
SELECT k.MaKhu, k.TenKhu, k.DiaChi, q.HoTen AS TenQuanLy, COUNT(p.MaPhong) AS TongPhong
FROM KhuTro k
INNER JOIN NguoiDung q ON q.MaNguoiDung = k.MaQuanLy
LEFT JOIN Phong p ON p.MaKhu = k.MaKhu
GROUP BY k.MaKhu, k.TenKhu, k.DiaChi, q.HoTen ORDER BY k.MaKhu;

-- Q03: Danh sach phong dang co hop dong hieu luc tai ngay @Ngay
SELECT k.TenKhu, p.MaPhong, p.SoPhong, h.SoHopDong, c.HoTen AS CuDan, h.GiaThue
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
INNER JOIN HopDongThue h ON h.MaPhong = p.MaPhong
INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
WHERE h.TrangThai = 'HieuLuc' AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc;

-- Q04: Tra cuu phong trong san sang cho thue theo ngay
SELECT k.TenKhu, p.MaPhong, p.SoPhong, p.DienTich, p.GiaPhong, p.SucChua
FROM Phong p INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE p.TrangThai = 'SanSang'
  AND NOT EXISTS (
      SELECT 1 FROM HopDongThue h
      WHERE h.MaPhong = p.MaPhong AND h.TrangThai = 'HieuLuc'
        AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
  )
ORDER BY k.TenKhu, p.SoPhong;

-- Q05: Tim cu dan theo ho ten / CCCD / SDT
SELECT MaCuDan, HoTen, CCCD, NgaySinh, GioiTinh, SoDienThoai, TrangThai
FROM CuDan
WHERE HoTen LIKE N'%' + @TuKhoa + N'%' OR CCCD LIKE '%' + @TuKhoa + '%' OR SoDienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY HoTen;

-- Q06: Ty le lap day va tinh trang phong theo tung khu tro
SELECT k.MaKhu, k.TenKhu, COUNT(DISTINCT p.MaPhong) AS TongPhong,
       COUNT(DISTINCT CASE WHEN h.MaHopDong IS NOT NULL THEN p.MaPhong END) AS PhongDangThue,
       CAST(COALESCE(COUNT(DISTINCT CASE WHEN h.MaHopDong IS NOT NULL THEN p.MaPhong END) * 100.0 / NULLIF(COUNT(DISTINCT p.MaPhong), 0), 0) AS DECIMAL(5,2)) AS TyLeLapDayPhanTram
FROM KhuTro k
LEFT JOIN Phong p ON p.MaKhu = k.MaKhu
LEFT JOIN HopDongThue h ON h.MaPhong = p.MaPhong AND h.TrangThai = 'HieuLuc' AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
GROUP BY k.MaKhu, k.TenKhu ORDER BY k.MaKhu;

-- Q07: Cu dan chua duoc gan tai khoan dang nhap
SELECT MaCuDan, HoTen, CCCD, SoDienThoai FROM CuDan WHERE MaNguoiDung IS NULL AND TrangThai = 1 ORDER BY MaCuDan;

-- Q08: Danh sach phong trong mot khu kem chi tiet
SELECT p.MaPhong, p.SoPhong, p.DienTich, p.GiaPhong, p.SucChua, p.TrangThai
FROM Phong p WHERE p.MaKhu = @MaKhu ORDER BY p.SoPhong;

-- Q09: Danh sach phong dang thue chua ghi chi so dien nuoc ky @Thang/@Nam
SELECT k.TenKhu, p.MaPhong, p.SoPhong, h.SoHopDong
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
INNER JOIN HopDongThue h ON h.MaPhong = p.MaPhong AND h.TrangThai = 'HieuLuc'
WHERE NOT EXISTS (SELECT 1 FROM ChiSoDienNuoc c WHERE c.MaPhong = p.MaPhong AND c.Thang = @Thang AND c.Nam = @Nam);

-- Q10: Danh sach cu dan trong khu @MaKhu dang co hop dong hieu luc
SELECT p.SoPhong, c.MaCuDan, c.HoTen, c.SoDienThoai, h.SoHopDong, h.NgayKetThuc
FROM CuDan c
INNER JOIN HopDongThue h ON h.MaCuDan = c.MaCuDan AND h.TrangThai = 'HieuLuc'
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
WHERE p.MaKhu = @MaKhu ORDER BY p.SoPhong;

-- Q11: Danh sach hop dong kem so dich vu dang su dung
SELECT h.MaHopDong, h.SoHopDong, p.SoPhong, COUNT(r.MaDangKy) AS SoDichVu
FROM HopDongThue h
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
LEFT JOIN DangKyDichVu r ON r.MaHopDong = h.MaHopDong AND r.TrangThai = 'HoatDong'
WHERE h.TrangThai = 'HieuLuc' GROUP BY h.MaHopDong, h.SoHopDong, p.SoPhong;

-- Q12: Hop dong sap het han trong 0..29 ngay toi
SELECT h.MaHopDong, h.SoHopDong, k.TenKhu, p.SoPhong, c.HoTen, c.SoDienThoai, h.NgayKetThuc,
       DATEDIFF(DAY, @Ngay, h.NgayKetThuc) AS SoNgayConLai
FROM HopDongThue h
INNER JOIN Phong p ON p.MaPhong = h.MaPhong
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
WHERE h.TrangThai = 'HieuLuc' AND DATEDIFF(DAY, @Ngay, h.NgayKetThuc) BETWEEN 0 AND 29
ORDER BY h.NgayKetThuc ASC;

-- Q13: Tieu thu dien nuoc theo tung phong trong ky @Thang/@Nam
SELECT k.TenKhu, p.SoPhong, cs.DienCu, cs.DienMoi, (cs.DienMoi - cs.DienCu) AS SoKwh,
       cs.NuocCu, cs.NuocMoi, (cs.NuocMoi - cs.NuocCu) AS SoKhoiNuoc
FROM ChiSoDienNuoc cs
INNER JOIN Phong p ON p.MaPhong = cs.MaPhong
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE cs.Thang = @Thang AND cs.Nam = @Nam ORDER BY k.TenKhu, p.SoPhong;

-- Q14: Thong ke luot dang ky tung dich vu (ke ca chua ai dang ky)
SELECT d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh, COUNT(r.MaDangKy) AS TongLuotDangKy
FROM DichVu d
LEFT JOIN DangKyDichVu r ON r.MaDichVu = d.MaDichVu AND r.TrangThai <> 'Huy'
GROUP BY d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh
ORDER BY TongLuotDangKy DESC, d.MaDichVu;

-- Q15: Tim hop dong thue theo ten cu dan
SELECT h.MaHopDong, h.SoHopDong, c.HoTen, c.CCCD, p.SoPhong, h.NgayBatDau, h.NgayKetThuc, h.TrangThai
FROM HopDongThue h INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan INNER JOIN Phong p ON p.MaPhong = h.MaPhong
WHERE c.HoTen LIKE N'%' + @TuKhoa + N'%' ORDER BY h.NgayBatDau DESC;

-- Q16: Dich vu dang hoat dong co don gia lon hon @Gia
SELECT MaDichVu, TenDichVu, LoaiDichVu, DonViTinh, DonGia
FROM DichVu WHERE TrangThai = 1 AND DonGia > @Gia ORDER BY DonGia DESC, MaDichVu;

-- Q17: Dem luot dang ky dich vu dang su dung theo nhom loai
SELECT d.LoaiDichVu, COUNT(*) AS SoLuotDangSuDung
FROM DichVu d
INNER JOIN DangKyDichVu r ON r.MaDichVu = d.MaDichVu
INNER JOIN HopDongThue h ON h.MaHopDong = r.MaHopDong
WHERE r.TrangThai = 'HoatDong' AND r.NgayBatDau <= @Ngay AND (r.NgayKetThuc IS NULL OR r.NgayKetThuc >= @Ngay)
  AND h.TrangThai = 'HieuLuc' AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
GROUP BY d.LoaiDichVu ORDER BY SoLuotDangSuDung DESC;

-- Q18: Danh sach hop dong kem phong va khu tro
SELECT h.MaHopDong, h.SoHopDong, k.TenKhu, p.SoPhong, h.GiaThue, h.NgayBatDau, h.NgayKetThuc, h.TrangThai
FROM HopDongThue h INNER JOIN Phong p ON p.MaPhong = h.MaPhong INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
ORDER BY k.TenKhu, p.SoPhong, h.NgayBatDau DESC;

-- Q19: Top 5 cu dan da/dang thue nhieu phong khac nhau nhat
SELECT TOP (5) c.MaCuDan, c.HoTen, c.SoDienThoai, COUNT(DISTINCT h.MaPhong) AS SoPhongKhacNhau
FROM CuDan c INNER JOIN HopDongThue h ON h.MaCuDan = c.MaCuDan
WHERE h.TrangThai <> 'Huy' AND h.NgayBatDau <= @Ngay
GROUP BY c.MaCuDan, c.HoTen, c.SoDienThoai ORDER BY SoPhongKhacNhau DESC, c.MaCuDan;

-- Q20: Dich vu dang dang ky theo tung phong tai ngay @Ngay
SELECT k.TenKhu, p.MaPhong, p.SoPhong, h.SoHopDong, d.TenDichVu, d.LoaiDichVu, r.DonGiaApDung, r.SoLuong
FROM Phong p
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
INNER JOIN HopDongThue h ON h.MaPhong = p.MaPhong
INNER JOIN DangKyDichVu r ON r.MaHopDong = h.MaHopDong
INNER JOIN DichVu d ON d.MaDichVu = r.MaDichVu
WHERE h.TrangThai = 'HieuLuc' AND @Ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
  AND r.TrangThai = 'HoatDong' AND r.NgayBatDau <= @Ngay AND (r.NgayKetThuc IS NULL OR r.NgayKetThuc >= @Ngay)
ORDER BY k.TenKhu, p.SoPhong, d.TenDichVu;

-- Q21: Doanh thu thuc thu du 12 thang trong nam @Nam
;WITH ThangTrongNam AS (
    SELECT v.Thang FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12)) v(Thang)
),
ThuTheoThang AS (
    SELECT MONTH(t.NgayThanhToan) AS Thang, SUM(t.SoTien) AS DoanhThu
    FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh'
      AND t.NgayThanhToan >= DATEFROMPARTS(@Nam, 1, 1)
      AND t.NgayThanhToan < DATEFROMPARTS(@Nam + 1, 1, 1)
    GROUP BY MONTH(t.NgayThanhToan)
)
SELECT @Nam AS Nam, m.Thang, COALESCE(a.DoanhThu, 0) AS DoanhThuThucThu
FROM ThangTrongNam m LEFT JOIN ThuTheoThang a ON a.Thang = m.Thang ORDER BY m.Thang;

-- Q22: Hoa don da phat hanh con du no
SELECT h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.TongTien,
       COALESCE(SUM(t.SoTien), 0) AS DaThu,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh'
GROUP BY h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.Nam, h.Thang, h.MaHoaDon;

-- Q23: Hoa don qua han thanh toan tai ngay @Ngay
SELECT h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.HanThanhToan,
       DATEDIFF(DAY, h.HanThanhToan, @Ngay) AS SoNgayQuaHan,
       h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
FROM HoaDon h LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND h.HanThanhToan < @Ngay
GROUP BY h.MaHoaDon, h.MaHopDong, h.Thang, h.Nam, h.HanThanhToan, h.TongTien
HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
ORDER BY h.HanThanhToan ASC, h.MaHoaDon;

-- Q24: Chi tiet cac khoan thu cua hoa don @MaHoaDon
SELECT h.MaHoaDon, hd.SoHopDong, h.Thang, h.Nam, c.LoaiKhoan, c.TenKhoan, c.SoLuong, c.DonGia, c.ThanhTien
FROM HoaDon h
INNER JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
WHERE h.MaHoaDon = @MaHoaDon ORDER BY c.MaChiTiet;

-- Q25: Tong hop thanh toan theo phuong thuc trong ky
SELECT t.PhuongThuc, COUNT(*) AS SoGiaoDich, SUM(t.SoTien) AS TongThu
FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
WHERE h.TrangThai = 'DaPhatHanh' AND t.NgayThanhToan >= @TuNgay AND t.NgayThanhToan < @DenNgay
GROUP BY t.PhuongThuc ORDER BY TongThu DESC;

-- Q26: Top 5 phong co tong gia tri hoa don cao nhat nam @Nam
SELECT TOP (5) p.MaPhong, p.SoPhong, COUNT(h.MaHoaDon) AS SoHoaDon, SUM(h.TongTien) AS TongGiaTriHoaDon
FROM HoaDon h
INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
WHERE h.TrangThai = 'DaPhatHanh' AND h.Nam = @Nam
GROUP BY p.MaPhong, p.SoPhong ORDER BY TongGiaTriHoaDon DESC, p.MaPhong;

-- Q27: Su co chua xu ly xong theo muc uu tien giam dan va ngay bao
SELECT s.MaSuCo, k.TenKhu, p.SoPhong, s.TieuDe, s.NgayBao, s.MucUuTien,
       CASE s.MucUuTien WHEN 3 THEN N'Cao' WHEN 2 THEN N'Vừa' ELSE N'Thấp' END AS TenMucUuTien,
       s.TrangThai
FROM SuCoBaoTri s
INNER JOIN Phong p ON p.MaPhong = s.MaPhong
INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
WHERE s.TrangThai IN ('Moi', 'DangXuLy')
ORDER BY s.MucUuTien DESC, s.NgayBao ASC, s.MaSuCo;

-- Q28: Tong chi phi bao tri hoan tat theo thang trong nam @Nam
SELECT MONTH(NgayHoanTat) AS Thang, COUNT(*) AS SoPhieuHoanTat, SUM(ChiPhi) AS TongChiPhiBaoTri
FROM SuCoBaoTri
WHERE TrangThai = 'HoanTat'
  AND NgayHoanTat >= DATEFROMPARTS(@Nam, 1, 1)
  AND NgayHoanTat < DATEFROMPARTS(@Nam + 1, 1, 1)
GROUP BY MONTH(NgayHoanTat) ORDER BY Thang;

-- Q29: Thong bao da dang hieu luc trong 7 ngay toi tinh tu @Ngay
SELECT MaThongBao, TieuDe, DoiTuong, MaKhu, MaPhong, NgayBatDau, NgayKetThuc
FROM ThongBao
WHERE TrangThai = 'DaDang' AND NgayKetThuc >= @Ngay AND NgayBatDau < DATEADD(DAY, 7, @Ngay)
ORDER BY NgayBatDau ASC, MaThongBao;

-- Q30: Bao cao MIS tong hop thang
;WITH ThuTrongKy AS (
    SELECT COALESCE(SUM(t.SoTien), 0) AS DoanhThu
    FROM ThanhToan t INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND t.NgayThanhToan >= @TuNgay AND t.NgayThanhToan < @DenNgay
),
ThuLuyKe AS (
    SELECT MaHoaDon, SUM(SoTien) AS DaThu FROM ThanhToan WHERE NgayThanhToan < @DenNgay GROUP BY MaHoaDon
),
NoCuoiKy AS (
    SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
    FROM HoaDon h LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
    WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap < @DenNgay
),
SuCoTrongKy AS (
    SELECT COUNT(*) AS SoSuCo FROM SuCoBaoTri WHERE NgayBao >= @TuNgay AND NgayBao < @DenNgay
)
SELECT YEAR(@TuNgay) AS Nam, MONTH(@TuNgay) AS Thang,
       a.DoanhThu AS DoanhThuThucThu, b.CongNo AS CongNoCuoiKy, c.SoSuCo AS SoSuCoPhatSinh
FROM ThuTrongKy a CROSS JOIN NoCuoiKy b CROSS JOIN SuCoTrongKy c;
GO
