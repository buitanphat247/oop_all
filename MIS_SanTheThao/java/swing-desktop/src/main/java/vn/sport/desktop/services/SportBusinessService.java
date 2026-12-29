package vn.sport.desktop.services;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.repositories.ApiSportRepository;
import vn.sport.desktop.repositories.DemoSportRepository;
import vn.sport.desktop.repositories.ISportDataRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Tầng Service nghiệp vụ thống nhất: chọn Repository theo RunMode (API / DEMO) và tính toàn bộ báo cáo MIS.
 */
public class SportBusinessService {
    private final DemoSportRepository demoRepo = new DemoSportRepository();
    private final ApiSportRepository apiRepo = new ApiSportRepository();
    private AuthSession session;

    public ISportDataRepository repo() {
        return AppConfig.get().getRunMode() == AppConfig.RunMode.API ? apiRepo : demoRepo;
    }

    public AuthSession getSession() { return session; }
    public void logout() { this.session = null; }
    public void resetDemoData() { demoRepo.resetToSeed(); }

    public boolean pingApi() { return apiRepo.testConnection(); }

    public AuthSession login(String username, String password) {
        this.session = repo().login(username, password);
        return this.session;
    }

    public void changePassword(String oldPwd, String newPwd) {
        repo().changePassword(session, oldPwd, newPwd);
    }

    public List<VaiTro> listVaiTro() { return repo().listVaiTro(); }
    public List<NguoiDung> listUsers() { return repo().listUsers(session); }
    public List<NguoiDung> listManagers() { return repo().listManagers(session); }
    public NguoiDung createUser(NguoiDung u, String pwd) { return repo().createUser(session, u, pwd); }
    public void toggleUserStatus(Integer id, boolean active) { repo().toggleUserStatus(session, id, active); }

    public List<CumSan> listCumSan() { return repo().listCumSan(session); }
    public CumSan saveCumSan(CumSan item) { return repo().saveCumSan(session, item); }
    public void deleteCumSan(Integer id) { repo().deleteCumSan(session, id); }

    public List<SanTheThao> listSan(Integer maCum) { return repo().listSan(session, maCum); }
    public List<SanTheThao> findAvailableCourts(Integer maCum, String loai, String ngay, String bd, String kt) {
        return repo().findAvailableCourts(session, maCum, loai, ngay, bd, kt);
    }
    public SanTheThao saveSan(SanTheThao item) { return repo().saveSan(session, item); }
    public void deleteSan(Integer id) { repo().deleteSan(session, id); }

    public List<KhachHang> searchKhachHang(String kw) { return repo().searchKhachHang(session, kw); }
    public KhachHang saveKhachHang(KhachHang item) { return repo().saveKhachHang(session, item); }
    public void deleteKhachHang(Integer id) { repo().deleteKhachHang(session, id); }

    public List<KhungGioGia> listKhungGio(Integer maCum) { return repo().listKhungGio(maCum); }
    public KhungGioGia saveKhungGio(KhungGioGia item) { return repo().saveKhungGio(session, item); }
    public void deleteKhungGio(Integer id) { repo().deleteKhungGio(session, id); }

    public List<DatSan> listDatSan(String ngay) { return repo().listDatSan(session, ngay); }
    public DatSan createDatSan(Integer maSan, Integer maKhachHang, String ngayDat, String bd, String kt,
                               BigDecimal coc, String ghiChu, Integer maDungCuKem, int slKem) {
        return repo().createDatSan(session, maSan, maKhachHang, ngayDat, bd, kt, coc, ghiChu, maDungCuKem, slKem);
    }
    public DatSan updateDatSanStatus(Integer id, String status, String ghiChu) {
        return repo().updateDatSanStatus(session, id, status, ghiChu);
    }

    public List<DungCu> listDungCu(Integer maCum) { return repo().listDungCu(session, maCum); }
    public DungCu saveDungCu(DungCu item) { return repo().saveDungCu(session, item); }
    public void deleteDungCu(Integer id) { repo().deleteDungCu(session, id); }

    public List<ThueDungCu> listThueDungCu(Integer maDatSan) { return repo().listThueDungCu(session, maDatSan); }
    public ThueDungCu rentDungCu(Integer maDatSan, Integer maDungCu, int sl, String ghiChu) {
        return repo().rentDungCu(session, maDatSan, maDungCu, sl, ghiChu);
    }
    public ThueDungCu returnDungCu(Integer maThue, String status, String ghiChu) {
        return repo().returnDungCu(session, maThue, status, ghiChu);
    }

    public List<HoaDon> listHoaDon() { return repo().listHoaDon(session); }
    public HoaDon getHoaDonDetail(Integer id) { return repo().getHoaDonDetail(session, id); }
    public HoaDon createHoaDonFromBooking(Integer maDatSan, String han, boolean doiTruCoc, String ptCoc, String ptName, BigDecimal ptVal) {
        return repo().createHoaDonFromBooking(session, maDatSan, han, doiTruCoc, ptCoc, ptName, ptVal);
    }
    public List<ThanhToan> listThanhToan() { return repo().listThanhToan(session); }
    public ThanhToan recordPayment(Integer maHoaDon, BigDecimal amount, String method, String ghiChu) {
        return repo().recordPayment(session, maHoaDon, amount, method, ghiChu);
    }

    public List<BaoTriSan> listBaoTri() { return repo().listBaoTri(session); }
    public BaoTriSan createBaoTri(BaoTriSan bt) { return repo().createBaoTri(session, bt); }
    public BaoTriSan processBaoTri(Integer id, Integer assignee, String status, BigDecimal chiPhi) {
        return repo().processBaoTri(session, id, assignee, status, chiPhi);
    }

    public List<ThongBao> listThongBao(String ngay) { return repo().listThongBao(session, ngay); }
    public ThongBao createThongBao(ThongBao tb) { return repo().createThongBao(session, tb); }

    // ==================== DASHBOARD & THỐNG KÊ TÍNH TỪ DỮ LIỆU THẬT ====================
    public DashboardSummary computeDashboardSummary(String referenceDate) {
        List<CumSan> cums = listCumSan();
        List<SanTheThao> sans = listSan(null);
        List<DatSan> bookings = listDatSan(null);
        List<KhachHang> custs = session.isStaff() ? searchKhachHang(null) : List.of();
        List<ThueDungCu> rentals = session.isStaff() ? listThueDungCu(null) : List.of();
        List<HoaDon> invoices = listHoaDon();

        DashboardSummary s = new DashboardSummary();
        s.tongCumSan = cums.size();
        s.tongSan = sans.size();
        s.sanBaoTri = (int) sans.stream().filter(x -> "BaoTri".equals(x.trangThai)).count();
        Set<Integer> busyToday = new HashSet<>();
        for (DatSan d : bookings) {
            if (referenceDate.equals(d.ngayDat) && !"Huy".equals(d.trangThai)) {
                s.luotDatHomNay++;
                if ("DangChoi".equals(d.trangThai) || "DaXacNhan".equals(d.trangThai)) busyToday.add(d.maSan);
            }
        }
        s.sanDangSuDung = (int) sans.stream().filter(x -> "SanSang".equals(x.trangThai) && busyToday.contains(x.maSan)).count();
        s.sanTrongHomNay = Math.max(0, (int) sans.stream().filter(x -> "SanSang".equals(x.trangThai)).count() - s.sanDangSuDung);
        s.soKhachHang = custs.size();
        s.dungCuDangThue = rentals.stream().filter(r -> "DangThue".equals(r.trangThai)).mapToInt(r -> r.soLuong).sum();

        String monthPrefix = referenceDate.substring(0, 7);
        for (HoaDon h : invoices) {
            if ("DaPhatHanh".equals(h.trangThai)) {
                s.tongCongNo = s.tongCongNo.add(h.conNo == null ? BigDecimal.ZERO : h.conNo);
                if (h.ngayLap != null && h.ngayLap.startsWith(referenceDate)) {
                    s.doanhThuHomNay = s.doanhThuHomNay.add(h.daThu == null ? BigDecimal.ZERO : h.daThu);
                }
                if (h.ngayLap != null && h.ngayLap.startsWith(monthPrefix)) {
                    s.doanhThuThang = s.doanhThuThang.add(h.daThu == null ? BigDecimal.ZERO : h.daThu);
                }
            }
        }
        long ready = sans.stream().filter(x -> "SanSang".equals(x.trangThai)).count();
        s.tyLeSuDungPhanTram = ready == 0 ? 0.0 : (busyToday.size() * 100.0) / ready;
        return s;
    }

    public Map<Integer, BigDecimal> revenueByMonth(int year) {
        Map<Integer, BigDecimal> map = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) map.put(m, BigDecimal.ZERO);
        String yr = String.valueOf(year);
        for (HoaDon h : listHoaDon()) {
            if ("DaPhatHanh".equals(h.trangThai) && h.ngayLap != null && h.ngayLap.startsWith(yr)) {
                int month = Integer.parseInt(h.ngayLap.substring(5, 7));
                map.put(month, map.get(month).add(h.daThu == null ? BigDecimal.ZERO : h.daThu));
            }
        }
        return map;
    }

    public Map<String, BigDecimal> revenueByCourtType() {
        Map<Integer, String> bookingType = new HashMap<>();
        for (DatSan d : listDatSan(null)) bookingType.put(d.maDatSan, d.loaiSan);
        Map<String, BigDecimal> out = new LinkedHashMap<>();
        out.put("Cầu lông", BigDecimal.ZERO);
        out.put("Pickleball", BigDecimal.ZERO);
        for (HoaDon h : listHoaDon()) {
            if (!"DaPhatHanh".equals(h.trangThai)) continue;
            String ls = bookingType.getOrDefault(h.maDatSan, "CauLong");
            String key = "Pickleball".equals(ls) ? "Pickleball" : "Cầu lông";
            out.put(key, out.get(key).add(h.tongTien == null ? BigDecimal.ZERO : h.tongTien));
        }
        return out;
    }

    public Map<String, Integer> topRentedEquipment(int limit) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ThueDungCu r : listThueDungCu(null)) {
            if (!"Huy".equals(r.trangThai)) {
                counts.merge(r.tenDungCu, r.soLuong, Integer::sum);
            }
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    public Map<String, Integer> bookingsByRecentDays(int year) {
        Map<String, Integer> map = new TreeMap<>();
        String yr = String.valueOf(year);
        for (DatSan d : listDatSan(null)) {
            if (!"Huy".equals(d.trangThai) && d.ngayDat != null && d.ngayDat.startsWith(yr)) {
                String ym = d.ngayDat.substring(0, 7);
                map.merge(ym, 1, Integer::sum);
            }
        }
        return map;
    }
}
