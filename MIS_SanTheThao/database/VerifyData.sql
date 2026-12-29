-- ============================================================
-- KIEM TRA SO LUONG & TOAN VEN DU LIEU MIS SAN THE THAO
-- ============================================================
SELECT 'VaiTro' AS Bang, COUNT(*) AS SoBanGhi, 3 AS ToiThieu FROM VaiTro
UNION ALL SELECT 'NguoiDung', COUNT(*), 150 FROM NguoiDung
UNION ALL SELECT 'CumSan', COUNT(*), 15 FROM CumSan
UNION ALL SELECT 'SanTheThao', COUNT(*), 100 FROM SanTheThao
UNION ALL SELECT 'KhachHang', COUNT(*), 200 FROM KhachHang
UNION ALL SELECT 'KhungGioGia', COUNT(*), 100 FROM KhungGioGia
UNION ALL SELECT 'DatSan', COUNT(*), 500 FROM DatSan
UNION ALL SELECT 'DungCu', COUNT(*), 100 FROM DungCu
UNION ALL SELECT 'ThueDungCu', COUNT(*), 300 FROM ThueDungCu
UNION ALL SELECT 'HoaDon', COUNT(*), 400 FROM HoaDon
UNION ALL SELECT 'ChiTietHoaDon', COUNT(*), 1000 FROM ChiTietHoaDon
UNION ALL SELECT 'ThanhToan', COUNT(*), 300 FROM ThanhToan
UNION ALL SELECT 'BaoTriSan', COUNT(*), 100 FROM BaoTriSan
UNION ALL SELECT 'ThongBao', COUNT(*), 100 FROM ThongBao;

-- Kiem tra lich dat san bi trung (ky vong = 0 dong)
SELECT a.MaDatSan AS Phieu1, b.MaDatSan AS Phieu2, a.MaSan, a.NgayDat
FROM DatSan a INNER JOIN DatSan b ON a.MaSan = b.MaSan AND a.NgayDat = b.NgayDat AND a.MaDatSan < b.MaDatSan
WHERE a.TrangThai <> 'Huy' AND b.TrangThai <> 'Huy' AND a.GioBatDau < b.GioKetThuc AND a.GioKetThuc > b.GioBatDau;

-- Kiem tra TongTien HoaDon khop SUM(ChiTietHoaDon.ThanhTien) (ky vong = 0 dong)
SELECT h.MaHoaDon, h.TongTien, COALESCE(SUM(c.ThanhTien), 0) AS TongChiTiet
FROM HoaDon h LEFT JOIN ChiTietHoaDon c ON c.MaHoaDon = h.MaHoaDon
GROUP BY h.MaHoaDon, h.TongTien HAVING h.TongTien <> COALESCE(SUM(c.ThanhTien), 0);

-- Kiem tra khong thanh toan vuot TongTien (ky vong = 0 dong)
SELECT h.MaHoaDon, h.TongTien, COALESCE(SUM(t.SoTien), 0) AS DaThu
FROM HoaDon h LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
GROUP BY h.MaHoaDon, h.TongTien HAVING COALESCE(SUM(t.SoTien), 0) > h.TongTien;
GO
