-- ============================================================
-- KIEM TRA SO LUONG & TOAN VEN DU LIEU MIS NHA TRO
-- ============================================================
SELECT 'VaiTro' AS Bang, COUNT(*) AS SoBanGhi, 3 AS ToiThieu FROM VaiTro
UNION ALL SELECT 'NguoiDung', COUNT(*), 150 FROM NguoiDung
UNION ALL SELECT 'KhuTro', COUNT(*), 15 FROM KhuTro
UNION ALL SELECT 'Phong', COUNT(*), 200 FROM Phong
UNION ALL SELECT 'CuDan', COUNT(*), 180 FROM CuDan
UNION ALL SELECT 'HopDongThue', COUNT(*), 150 FROM HopDongThue
UNION ALL SELECT 'DichVu', COUNT(*), 20 FROM DichVu
UNION ALL SELECT 'DangKyDichVu', COUNT(*), 400 FROM DangKyDichVu
UNION ALL SELECT 'ChiSoDienNuoc', COUNT(*), 1200 FROM ChiSoDienNuoc
UNION ALL SELECT 'HoaDon', COUNT(*), 1200 FROM HoaDon
UNION ALL SELECT 'ChiTietHoaDon', COUNT(*), 3600 FROM ChiTietHoaDon
UNION ALL SELECT 'ThanhToan', COUNT(*), 1000 FROM ThanhToan
UNION ALL SELECT 'SuCoBaoTri', COUNT(*), 100 FROM SuCoBaoTri
UNION ALL SELECT 'ThongBao', COUNT(*), 100 FROM ThongBao;

-- Kiem tra hop dong hieu luc chong thoi gian tren cung 1 phong (ky vong = 0 dong)
SELECT a.MaHopDong AS HD1, b.MaHopDong AS HD2, a.MaPhong
FROM HopDongThue a INNER JOIN HopDongThue b ON a.MaPhong = b.MaPhong AND a.MaHopDong < b.MaHopDong
WHERE a.TrangThai = 'HieuLuc' AND b.TrangThai = 'HieuLuc'
  AND a.NgayBatDau <= b.NgayKetThuc AND a.NgayKetThuc >= b.NgayBatDau;

-- Kiem tra TongTien HoaDon khop SUM(ChiTietHoaDon.ThanhTien) (ky vong = 0 dong)
SELECT h.MaHoaDon, h.TongTien, COALESCE(SUM(c.ThanhTien), 0) AS TongChiTiet
FROM HoaDon h LEFT JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
GROUP BY h.MaHoaDon, h.TongTien HAVING h.TongTien <> COALESCE(SUM(c.ThanhTien), 0);

-- Kiem tra khong thanh toan vuot TongTien (ky vong = 0 dong)
SELECT h.MaHoaDon, h.TongTien, COALESCE(SUM(t.SoTien), 0) AS DaThu
FROM HoaDon h LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
GROUP BY h.MaHoaDon, h.TongTien HAVING COALESCE(SUM(t.SoTien), 0) > h.TongTien;
GO
