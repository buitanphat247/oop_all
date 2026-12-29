package vn.nhatro.desktop.services;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.repositories.ApiRentalRepository;
import vn.nhatro.desktop.repositories.DemoRentalRepository;
import vn.nhatro.desktop.repositories.IRentalDataRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * Tầng Service nghiệp vụ MIS Nhà Trọ: điều phối Demo/API, kiểm tra ràng buộc &amp; tính số liệu báo cáo Q01-Q30.
 */
public class RentalBusinessService {
    private final DemoRentalRepository demoRepo = new DemoRentalRepository();
    private final ApiRentalRepository apiRepo = new ApiRentalRepository();
    private AuthSession session;

    private IRentalDataRepository repo() {
        return AppConfig.getInstance().getRunMode() == AppConfig.RunMode.API ? apiRepo : demoRepo;
    }

    public AuthSession getSession() { return session; }
    public boolean testApiHealth() { return apiRepo.testHealth(); }

    public AuthSession login(String username, String password) throws Exception {
        session = repo().login(username, password);
        demoRepo.attachSession(session);
        return session;
    }

    public void logout() { session = null; }
    public void resetDemoData() throws IOException { demoRepo.resetToSeed(); }

    public void changePassword(String oldPwd, String newPwd) throws Exception {
        if (newPwd == null || newPwd.length() < 6) throw new IllegalArgumentException("Mật khẩu mới tối thiểu 6 ký tự.");
        repo().changePassword(oldPwd, newPwd);
    }

    public List<VaiTro> listRoles() throws Exception { return repo().listRoles(); }
    public List<NguoiDung> listUsers() throws Exception { return repo().listUsers(); }
    public List<NguoiDung> listManagers() throws Exception { return repo().listManagers(); }
    public NguoiDung createUser(String vaiTro, String user, String pass, String hoTen, String email, String sdt) throws Exception {
        return repo().createUser(vaiTro, user, pass, hoTen, email, sdt);
    }
    public NguoiDung toggleUserStatus(int id, boolean active) throws Exception { return repo().toggleUserStatus(id, active); }

    public List<KhuTro> listKhuTro() throws Exception { return repo().listKhuTro(); }
    public KhuTro saveKhuTro(Integer id, String ten, String diaChi, int maQl, String sdt, boolean active) throws Exception {
        return repo().saveKhuTro(id, ten, diaChi, maQl, sdt, active);
    }
    public void deleteKhuTro(int id) throws Exception { repo().deleteKhuTro(id); }

    public List<Phong> listPhong(Integer maKhu) throws Exception { return repo().listPhong(maKhu); }
    public List<Phong> findAvailableRooms(Integer maKhu, String tuNgay, String denNgay) throws Exception {
        return repo().findAvailableRooms(maKhu, tuNgay, denNgay);
    }
    public Phong savePhong(Integer id, int maKhu, String soPhong, BigDecimal dt, BigDecimal gia, short sucChua, String trangThai, String moTa) throws Exception {
        return repo().savePhong(id, maKhu, soPhong, dt, gia, sucChua, trangThai, moTa);
    }
    public void deletePhong(int id) throws Exception { repo().deletePhong(id); }

    public List<CuDan> listCuDan(String kw) throws Exception { return repo().listCuDan(kw); }
    public CuDan saveCuDan(Integer id, String hoTen, String cccd, String ngaySinh, String gt, String sdt, String diaChi, Integer maNd, boolean active) throws Exception {
        return repo().saveCuDan(id, hoTen, cccd, ngaySinh, gt, sdt, diaChi, maNd, active);
    }
    public void deleteCuDan(int id) throws Exception { repo().deleteCuDan(id); }

    public List<HopDongThue> listHopDong() throws Exception { return repo().listHopDong(); }
    public HopDongThue createHopDong(int maPhong, int maCuDan, String soHd, String bd, String kt, BigDecimal gia, BigDecimal coc, String ghiChu) throws Exception {
        return repo().createHopDong(maPhong, maCuDan, soHd, bd, kt, gia, coc, ghiChu);
    }
    public HopDongThue giaHanHopDong(int id, String ktMoi, BigDecimal giaMoi, String ghiChu) throws Exception {
        return repo().giaHanHopDong(id, ktMoi, giaMoi, ghiChu);
    }
    public HopDongThue thanhLyHopDong(int id, String ngayTl, String ghiChu) throws Exception {
        return repo().thanhLyHopDong(id, ngayTl, ghiChu);
    }

    public List<DichVu> listDichVu() throws Exception { return repo().listDichVu(); }
    public DichVu saveDichVu(Integer id, String ten, String loai, String dvt, BigDecimal gia, boolean active, String moTa) throws Exception {
        return repo().saveDichVu(id, ten, loai, dvt, gia, active, moTa);
    }
    public List<DangKyDichVu> listDangKyDichVu(int maHopDong) throws Exception { return repo().listDangKyDichVu(maHopDong); }
    public DangKyDichVu registerService(int maHopDong, int maDichVu, String ngayBd, BigDecimal donGia, int soLuong) throws Exception {
        return repo().registerService(maHopDong, maDichVu, ngayBd, donGia, soLuong);
    }
    public DangKyDichVu cancelRegisteredService(int maDangKy) throws Exception { return repo().cancelRegisteredService(maDangKy); }

    public List<ChiSoDienNuoc> listChiSo(int thang, int nam) throws Exception { return repo().listChiSo(thang, nam); }
    public List<ChiSoDienNuoc> listAllChiSo() throws Exception {
        if (AppConfig.getInstance().getRunMode() == AppConfig.RunMode.DEMO) return demoRepo.listAllChiSo();
        LocalDate now = LocalDate.now();
        List<ChiSoDienNuoc> all = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = YearMonth.from(now).minusMonths(i);
            all.addAll(repo().listChiSo(ym.getMonthValue(), ym.getYear()));
        }
        return all;
    }
    public List<ChiSoDienNuoc> recordBatchChiSo(List<ChiSoDienNuoc> items) throws Exception { return repo().recordBatchChiSo(items); }

    public List<HoaDon> listHoaDon() throws Exception { return repo().listHoaDon(); }
    public HoaDon getHoaDonById(int id) throws Exception { return repo().getHoaDonById(id); }
    public BatchInvoiceResult generateBatchInvoices(Integer maKhu, int thang, int nam, String hanTt) throws Exception {
        return repo().generateBatchInvoices(maKhu, thang, nam, hanTt);
    }
    public HoaDon phatHanhHoaDon(int id) throws Exception { return repo().phatHanhHoaDon(id); }

    public List<ThanhToan> listThanhToan() throws Exception { return repo().listThanhToan(); }
    public ThanhToan recordPayment(int maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) throws Exception {
        return repo().recordPayment(maHoaDon, soTien, phuongThuc, ghiChu);
    }

    public List<SuCoBaoTri> listSuCo() throws Exception { return repo().listSuCo(); }
    public SuCoBaoTri createSuCo(int maPhong, Integer maCuDan, String tieuDe, String moTa, int mucUuTien) throws Exception {
        return repo().createSuCo(maPhong, maCuDan, tieuDe, moTa, mucUuTien);
    }
    public SuCoBaoTri processSuCo(int maSuCo, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) throws Exception {
        return repo().processSuCo(maSuCo, maNguoiXuLy, trangThai, chiPhi);
    }

    public List<ThongBao> listThongBao(String ngay) throws Exception { return repo().listThongBao(ngay); }
    public ThongBao createThongBao(String tieuDe, String noiDung, String doiTuong, Integer maKhu, Integer maPhong, String bd, String kt) throws Exception {
        return repo().createThongBao(tieuDe, noiDung, doiTuong, maKhu, maPhong, bd, kt);
    }

    public DashboardSummary computeDashboardSummary() throws Exception {
        DashboardSummary s = new DashboardSummary();
        List<KhuTro> khus = listKhuTro();
        List<Phong> phongs = listPhong(null);
        List<CuDan> cudans = (session != null && session.isStaff()) ? listCuDan(null) : List.of();
        List<HopDongThue> hds = listHopDong();
        List<HoaDon> invs = listHoaDon();
        List<SuCoBaoTri> suCos = listSuCo();

        Set<Integer> rentedRoomIds = hds.stream()
                .filter(h -> "HieuLuc".equals(h.trangThai))
                .map(h -> h.maPhong)
                .collect(java.util.stream.Collectors.toSet());
        s.tongKhuTro = khus.size();
        s.tongPhong = phongs.size();
        s.phongBaoTri = (int) phongs.stream().filter(p -> "BaoTri".equals(p.trangThai)).count();
        s.phongDangThue = (int) phongs.stream().filter(p -> "SanSang".equals(p.trangThai) && rentedRoomIds.contains(p.maPhong)).count();
        s.phongTrong = Math.max(0, (int) phongs.stream().filter(p -> "SanSang".equals(p.trangThai)).count() - s.phongDangThue);
        s.tyLeLapDay = s.tongPhong > 0 ? (s.phongDangThue * 100.0 / s.tongPhong) : 0.0;
        s.tongCuDan = cudans.size();

        LocalDate today = LocalDate.now();
        LocalDate plus30 = today.plusDays(30);
        s.hopDongSapHetHan = (int) hds.stream().filter(h -> "HieuLuc".equals(h.trangThai) && h.ngayKetThuc != null)
                .filter(h -> {
                    try {
                        LocalDate kt = LocalDate.parse(h.ngayKetThuc.substring(0, 10));
                        return !kt.isBefore(today) && !kt.isAfter(plus30);
                    } catch (Exception e) { return false; }
                }).count();

        s.hoaDonChuaTT = (int) invs.stream().filter(i -> i.conNo != null && i.conNo.compareTo(BigDecimal.ZERO) > 0).count();
        s.tongDoanhThu = invs.stream().map(i -> i.daThu != null ? i.daThu : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        s.tongCongNo = invs.stream().map(i -> i.conNo != null ? i.conNo : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        s.suCoChuaXuLy = (int) suCos.stream().filter(x -> !"HoanTat".equals(x.trangThai)).count();
        return s;
    }

    public Map<Integer, BigDecimal> revenueByMonth(int year) throws Exception {
        Map<Integer, BigDecimal> map = new TreeMap<>();
        for (int m = 1; m <= 12; m++) map.put(m, BigDecimal.ZERO);
        for (HoaDon hd : listHoaDon()) {
            if (hd.nam == year && hd.daThu != null) {
                map.merge(hd.thang, hd.daThu, BigDecimal::add);
            }
        }
        return map;
    }

    public Map<Integer, BigDecimal> debtByMonth(int year) throws Exception {
        Map<Integer, BigDecimal> map = new TreeMap<>();
        for (int m = 1; m <= 12; m++) map.put(m, BigDecimal.ZERO);
        for (HoaDon hd : listHoaDon()) {
            if (hd.nam == year && hd.conNo != null) {
                map.merge(hd.thang, hd.conNo, BigDecimal::add);
            }
        }
        return map;
    }

    public Map<String, BigDecimal> revenueByKhuTro() throws Exception {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (HoaDon hd : listHoaDon()) {
            if (hd.tenKhu != null && hd.daThu != null) {
                map.merge(hd.tenKhu, hd.daThu, BigDecimal::add);
            }
        }
        return map;
    }

    public Map<String, Integer> contractStatusCounts() throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (HopDongThue hd : listHopDong()) {
            map.merge(hd.trangThai, 1, Integer::sum);
        }
        return map;
    }

    public Map<Integer, int[]> utilityConsumptionByMonth(int year) throws Exception {
        Map<Integer, int[]> map = new TreeMap<>();
        for (int m = 1; m <= 12; m++) map.put(m, new int[]{0, 0});
        for (ChiSoDienNuoc c : listAllChiSo()) {
            if (c.nam == year) {
                int[] arr = map.get(c.thang);
                arr[0] += c.soKwh;
                arr[1] += c.soKhoiNuoc;
            }
        }
        return map;
    }
}
