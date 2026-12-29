package vn.nhatro.mis.repository;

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

    // Q06: Ty le lap day theo tung khu tro
    public List<Map<String, Object>> thongKeLapDayTheoKhu(LocalDate ngay, Integer maQuanLy) {
        String sql = """
            SELECT k.MaKhu, k.TenKhu,
                   COUNT(DISTINCT p.MaPhong) AS TongPhong,
                   COUNT(DISTINCT CASE WHEN h.MaHopDong IS NOT NULL THEN p.MaPhong END) AS PhongDangThue,
                   CAST(COALESCE(COUNT(DISTINCT CASE WHEN h.MaHopDong IS NOT NULL THEN p.MaPhong END) * 100.0
                        / NULLIF(COUNT(DISTINCT p.MaPhong), 0), 0) AS DECIMAL(5,2)) AS TyLeLapDayPhanTram
            FROM KhuTro k
            LEFT JOIN Phong p ON p.MaKhu = k.MaKhu
            LEFT JOIN HopDongThue h
                   ON h.MaPhong = p.MaPhong
                  AND h.TrangThai = 'HieuLuc'
                  AND :ngay BETWEEN h.NgayBatDau AND h.NgayKetThuc
            WHERE (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            GROUP BY k.MaKhu, k.TenKhu
            ORDER BY k.MaKhu
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("ngay", Date.valueOf(ngay))
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maKhu", r[0]);
            m.put("tenKhu", r[1]);
            m.put("tongPhong", r[2]);
            m.put("phongDangThue", r[3]);
            m.put("tyLeLapDay", r[4]);
            list.add(m);
        }
        return list;
    }

    // Q12: Hop dong sap het han trong 0..29 ngay toi
    public List<Map<String, Object>> hopDongSapHetHan(LocalDate ngay, Integer maQuanLy) {
        String sql = """
            SELECT h.MaHopDong, h.SoHopDong, k.TenKhu, p.SoPhong, c.HoTen, c.SoDienThoai,
                   h.NgayKetThuc, DATEDIFF(DAY, :ngay, h.NgayKetThuc) AS SoNgayConLai
            FROM HopDongThue h
            INNER JOIN Phong p ON p.MaPhong = h.MaPhong
            INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
            INNER JOIN CuDan c ON c.MaCuDan = h.MaCuDan
            WHERE h.TrangThai = 'HieuLuc'
              AND DATEDIFF(DAY, :ngay, h.NgayKetThuc) BETWEEN 0 AND 29
              AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            ORDER BY h.NgayKetThuc ASC
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("ngay", Date.valueOf(ngay))
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maHopDong", r[0]);
            m.put("soHopDong", r[1]);
            m.put("tenKhu", r[2]);
            m.put("soPhong", r[3]);
            m.put("tenCuDan", r[4]);
            m.put("soDienThoai", r[5]);
            m.put("ngayKetThuc", r[6] != null ? r[6].toString() : null);
            m.put("soNgayConLai", r[7]);
            list.add(m);
        }
        return list;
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
                INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
                INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
                INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
                WHERE h.TrangThai = 'DaPhatHanh'
                  AND t.NgayThanhToan >= DATEFROMPARTS(:nam, 1, 1)
                  AND t.NgayThanhToan < DATEFROMPARTS(:nam + 1, 1, 1)
                  AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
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
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nam", r[0]);
            m.put("thang", r[1]);
            m.put("doanhThuThucThu", r[2]);
            list.add(m);
        }
        return list;
    }

    // Q22 & Q23: Cong no / Hoa don qua han
    public List<Map<String, Object>> hoaDonConNo(LocalDate ngayXet, boolean chiQuaHan, Integer maQuanLy) {
        String sql = """
            SELECT h.MaHoaDon, hd.SoHopDong, p.SoPhong, c.HoTen, c.SoDienThoai,
                   h.Thang, h.Nam, h.HanThanhToan, h.TongTien,
                   COALESCE(SUM(t.SoTien), 0) AS DaThu,
                   h.TongTien - COALESCE(SUM(t.SoTien), 0) AS ConNo
            FROM HoaDon h
            INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
            INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
            INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
            INNER JOIN CuDan c ON c.MaCuDan = hd.MaCuDan
            LEFT JOIN ThanhToan t ON t.MaHoaDon = h.MaHoaDon
            WHERE h.TrangThai = 'DaPhatHanh'
              AND (:chiQuaHan = 0 OR h.HanThanhToan < :ngayXet)
              AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            GROUP BY h.MaHoaDon, hd.SoHopDong, p.SoPhong, c.HoTen, c.SoDienThoai,
                     h.Thang, h.Nam, h.HanThanhToan, h.TongTien
            HAVING h.TongTien > COALESCE(SUM(t.SoTien), 0)
            ORDER BY h.HanThanhToan ASC, h.MaHoaDon
            """;
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("chiQuaHan", chiQuaHan ? 1 : 0)
                .setParameter("ngayXet", Date.valueOf(ngayXet))
                .setParameter("maQuanLy", maQuanLy)
                .getResultList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maHoaDon", r[0]);
            m.put("soHopDong", r[1]);
            m.put("soPhong", r[2]);
            m.put("tenCuDan", r[3]);
            m.put("soDienThoai", r[4]);
            m.put("thang", r[5]);
            m.put("nam", r[6]);
            m.put("hanThanhToan", r[7] != null ? r[7].toString() : null);
            m.put("tongTien", r[8]);
            m.put("daThu", r[9]);
            m.put("conNo", r[10]);
            list.add(m);
        }
        return list;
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
                INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
                INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
                INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
                WHERE h.TrangThai = 'DaPhatHanh'
                  AND t.NgayThanhToan >= :tuNgay AND t.NgayThanhToan < :denNgay
                  AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            ),
            ThuLuyKe AS (
                SELECT MaHoaDon, SUM(SoTien) AS DaThu FROM ThanhToan WHERE NgayThanhToan < :denNgay GROUP BY MaHoaDon
            ),
            NoCuoiKy AS (
                SELECT COALESCE(SUM(h.TongTien - COALESCE(u.DaThu, 0)), 0) AS CongNo
                FROM HoaDon h
                INNER JOIN HopDongThue hd ON hd.MaHopDong = h.MaHopDong
                INNER JOIN Phong p ON p.MaPhong = hd.MaPhong
                INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
                LEFT JOIN ThuLuyKe u ON u.MaHoaDon = h.MaHoaDon
                WHERE h.TrangThai = 'DaPhatHanh' AND h.NgayLap < :denNgay
                  AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            ),
            SuCoTrongKy AS (
                SELECT COUNT(*) AS SoSuCo, COALESCE(SUM(s.ChiPhi), 0) AS TongChiPhi
                FROM SuCoBaoTri s
                INNER JOIN Phong p ON p.MaPhong = s.MaPhong
                INNER JOIN KhuTro k ON k.MaKhu = p.MaKhu
                WHERE s.NgayBao >= :tuNgay AND s.NgayBao < :denNgay
                  AND (:maQuanLy IS NULL OR k.MaQuanLy = :maQuanLy)
            )
            SELECT a.DoanhThu, b.CongNo, c.SoSuCo, c.TongChiPhi
            FROM ThuTrongKy a CROSS JOIN NoCuoiKy b CROSS JOIN SuCoTrongKy c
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
        m.put("soSuCoPhatSinh", row[2] != null ? row[2] : 0);
        m.put("tongChiPhiBaoTri", row[3] != null ? row[3] : BigDecimal.ZERO);
        return m;
    }
}
