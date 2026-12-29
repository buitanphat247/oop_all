package vn.sport.mis.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Repository
public class BaoCaoRepository {
    @PersistenceContext
    private EntityManager em;

    // Q06: Thong ke tinh trang san theo cum
    public List<Map<String, Object>> thongKeSanTheoCum(Integer maQuanLy) {
        String sql = """
            SELECT c.MaCum, c.TenCum, COUNT(s.MaSan) AS TongSan,
                   SUM(CASE WHEN s.TrangThai = 'SanSang' THEN 1 ELSE 0 END) AS SanSanSang,
                   SUM(CASE WHEN s.TrangThai = 'BaoTri'  THEN 1 ELSE 0 END) AS SanBaoTri,
                   SUM(CASE WHEN s.LoaiSan = 'CauLong'   THEN 1 ELSE 0 END) AS SoSanCauLong,
                   SUM(CASE WHEN s.LoaiSan = 'Pickleball' THEN 1 ELSE 0 END) AS SoSanPickleball
            FROM CumSan c
            LEFT JOIN SanTheThao s ON s.MaCum = c.MaCum
            WHERE (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
            GROUP BY c.MaCum, c.TenCum
            ORDER BY c.MaCum
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maCum", r[0]);
            m.put("tenCum", r[1]);
            m.put("tongSan", r[2]);
            m.put("sanSanSang", r[3]);
            m.put("sanBaoTri", r[4]);
            m.put("soSanCauLong", r[5]);
            m.put("soSanPickleball", r[6]);
            result.add(m);
        }
        return result;
    }

    // Q21: Doanh thu thuc thu du 12 thang
    public List<Map<String, Object>> doanhThu12Thang(int nam, Integer maQuanLy) {
        String sql = """
            ;WITH ThangTrongNam AS (
                SELECT v.Thang FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12)) v(Thang)
            ),
            ThuTheoThang AS (
                SELECT MONTH(t.NgayThanhToan) AS Thang, SUM(t.SoTien) AS DoanhThu
                FROM ThanhToan t
                INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
                INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
                INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
                INNER JOIN CumSan c ON c.MaCum = s.MaCum
                WHERE h.TrangThai = 'DaPhatHanh'
                  AND t.NgayThanhToan >= DATEFROMPARTS(:nam, 1, 1)
                  AND t.NgayThanhToan < DATEFROMPARTS(:nam + 1, 1, 1)
                  AND (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
                GROUP BY MONTH(t.NgayThanhToan)
            )
            SELECT :nam AS Nam, m.Thang, COALESCE(a.DoanhThu, 0) AS DoanhThuThucThu
            FROM ThangTrongNam m
            LEFT JOIN ThuTheoThang a ON a.Thang = m.Thang
            ORDER BY m.Thang
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("nam", nam)
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nam", r[0]);
            m.put("thang", r[1]);
            m.put("doanhThuThucThu", r[2]);
            result.add(m);
        }
        return result;
    }

    // Q22 & Q23: Hoa don con du no / qua han
    public List<Map<String, Object>> hoaDonConNo(LocalDate ngayXet, boolean chiQuaHan, Integer maQuanLy) {
        String sql = """
            SELECT h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan, h.TongTien,
                   COALESCE(SUM(t.SoTien), 0) AS DaThu,
                   h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
            FROM HoaDon h
            INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
            INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
            INNER JOIN CumSan c ON c.MaCum = s.MaCum
            INNER JOIN KhachHang kh ON kh.MaKhachHang = d.MaKhachHang
            LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
            WHERE h.TrangThai = 'DaPhatHanh'
              AND (:chiQuaHan = 0 OR h.HanThanhToan < :ngayXet)
              AND (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
            GROUP BY h.MaHoaDon, d.MaPhieuDat, kh.HoTen, kh.SoDienThoai, h.HanThanhToan, h.TongTien
            HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
            ORDER BY h.HanThanhToan ASC, h.MaHoaDon
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("chiQuaHan", chiQuaHan ? 1 : 0)
                .setParameter("ngayXet", Date.valueOf(ngayXet))
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maHoaDon", r[0]);
            m.put("maPhieuDat", r[1]);
            m.put("tenKhachHang", r[2]);
            m.put("soDienThoai", r[3]);
            m.put("hanThanhToan", r[4] != null ? r[4].toString() : null);
            m.put("tongTien", r[5]);
            m.put("daThu", r[6]);
            m.put("conNo", r[7]);
            result.add(m);
        }
        return result;
    }

    // Q26: Co cau khoan thu theo nam
    public List<Map<String, Object>> coCauKhoanThu(int nam, Integer maQuanLy) {
        String sql = """
            SELECT c.LoaiKhoan, COUNT(*) AS SoDongChiTiet, SUM(c.ThanhTien) AS TongGiaTri
            FROM ChiTietHoaDon c
            INNER JOIN HoaDon h ON h.MaHoaDon = c.MaHoaDon
            INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
            INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
            INNER JOIN CumSan cs ON cs.MaCum = s.MaCum
            WHERE h.TrangThai = 'DaPhatHanh'
              AND h.NgayLap >= DATEFROMPARTS(:nam, 1, 1)
              AND h.NgayLap < DATEFROMPARTS(:nam + 1, 1, 1)
              AND (:maQuanLy IS NULL OR cs.MaQuanLy = :maQuanLy)
            GROUP BY c.LoaiKhoan
            ORDER BY TongGiaTri DESC
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("nam", nam)
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("loaiKhoan", r[0]);
            m.put("soDong", r[1]);
            m.put("tongGiaTri", r[2]);
            result.add(m);
        }
        return result;
    }

    // Q30: Bao cao MIS tong hop thang
    public Map<String, Object> tongHopThang(int nam, int thang, Integer maQuanLy) {
        LocalDate tuNgay = LocalDate.of(nam, thang, 1);
        LocalDate denNgay = tuNgay.plusMonths(1);
        String sql = """
            ;WITH ThuTrongKy AS (
                SELECT COALESCE(SUM(t.SoTien), 0) AS DoanhThu
                FROM ThanhToan t
                INNER JOIN HoaDon h ON h.MaHoaDon = t.MaHoaDon
                INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
                INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
                INNER JOIN CumSan c ON c.MaCum = s.MaCum
                WHERE h.TrangThai = 'DaPhatHanh'
                  AND t.NgayThanhToan >= :tuNgay AND t.NgayThanhToan < :denNgay
                  AND (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
            ),
            ThuLuyKe AS (
                SELECT MaHoaDon, SUM(SoTien) AS DaThu
                FROM ThanhToan WHERE NgayThanhToan < :denNgay GROUP BY MaHoaDon
            ),
            NoCuoiKy AS (
                SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
                FROM HoaDon h
                INNER JOIN DatSan d ON d.MaDatSan = h.MaDatSan
                INNER JOIN SanTheThao s ON s.MaSan = d.MaSan
                INNER JOIN CumSan c ON c.MaCum = s.MaCum
                LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
                WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap < :denNgay
                  AND (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
            ),
            BaoTriTrongKy AS (
                SELECT COUNT(*) AS SoPhieuBaoTri, COALESCE(SUM(b.ChiPhi), 0) AS TongChiPhiBaoTri
                FROM BaoTriSan b
                LEFT JOIN SanTheThao s ON s.MaSan = b.MaSan
                LEFT JOIN DungCu dc ON dc.MaDungCu = b.MaDungCu
                LEFT JOIN CumSan c ON c.MaCum = COALESCE(s.MaCum, dc.MaCum)
                WHERE b.NgayBao >= :tuNgay AND b.NgayBao < :denNgay
                  AND (:maQuanLy IS NULL OR c.MaQuanLy = :maQuanLy)
            )
            SELECT a.DoanhThu, b.CongNo, c.SoPhieuBaoTri, c.TongChiPhiBaoTri
            FROM ThuTrongKy a CROSS JOIN NoCuoiKy b CROSS JOIN BaoTriTrongKy c
            """;
        Object[] row = (Object[]) em.createNativeQuery(sql)
                .setParameter("tuNgay", Date.valueOf(tuNgay))
                .setParameter("denNgay", Date.valueOf(denNgay))
                .setParameter("maQuanLy", maQuanLy)
                .getSingleResult();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nam", nam);
        m.put("thang", thang);
        m.put("doanhThuThucThu", row[0] != null ? row[0] : BigDecimal.ZERO);
        m.put("congNoCuoiKy", row[1] != null ? row[1] : BigDecimal.ZERO);
        m.put("soPhieuBaoTri", row[2] != null ? row[2] : 0);
        m.put("tongChiPhiBaoTri", row[3] != null ? row[3] : BigDecimal.ZERO);
        return m;
    }
}
