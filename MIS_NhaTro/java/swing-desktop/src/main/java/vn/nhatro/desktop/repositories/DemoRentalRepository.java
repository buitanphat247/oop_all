package vn.nhatro.desktop.repositories;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.utils.PasswordHashUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Repository chạy Demo Mode offline trên bộ 11.912+ bản ghi JSON, giữ toàn bộ ràng buộc nghiệp vụ MIS Nhà Trọ.
 */
public class DemoRentalRepository extends AbstractJsonRepository<RentalDemoStore> implements IRentalDataRepository {
    private RentalDemoStore store;
    private AuthSession currentSession;

    public DemoRentalRepository() {
        reloadOrInit();
    }

    public synchronized void reloadOrInit() {
        try {
            Path work = AppConfig.getInstance().resolveWorkingJsonPath();
            Path seed = AppConfig.getInstance().resolveSeedJsonPath();
            if (Files.isRegularFile(work)) store = readJsonFile(work, RentalDemoStore.class);
            else if (Files.isRegularFile(seed)) {
                store = readJsonFile(seed, RentalDemoStore.class);
                persist();
            } else store = new RentalDemoStore();
            stitchInvoiceChildren();
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc dữ liệu Demo JSON: " + e.getMessage(), e);
        }
    }

    public synchronized void resetToSeed() throws IOException {
        Path seed = AppConfig.getInstance().resolveSeedJsonPath();
        store = readJsonFile(seed, RentalDemoStore.class);
        stitchInvoiceChildren();
        persist();
    }

    private void persist() {
        try {
            writeJsonFile(AppConfig.getInstance().resolveWorkingJsonPath(), store);
        } catch (IOException ignored) {}
    }

    private void stitchInvoiceChildren() {
        Map<Integer, List<ChiTietHoaDon>> detailsMap = new HashMap<>();
        for (ChiTietHoaDon ct : store.chiTietHoaDon) detailsMap.computeIfAbsent(ct.maHoaDon, k -> new ArrayList<>()).add(ct);
        Map<Integer, List<ThanhToan>> payMap = new HashMap<>();
        for (ThanhToan tt : store.thanhToan) payMap.computeIfAbsent(tt.maHoaDon, k -> new ArrayList<>()).add(tt);
        for (HoaDon hd : store.hoaDon) {
            hd.chiTiet = detailsMap.getOrDefault(hd.maHoaDon, new ArrayList<>());
            hd.thanhToan = payMap.getOrDefault(hd.maHoaDon, new ArrayList<>());
        }
    }

    public void attachSession(AuthSession s) { this.currentSession = s; }

    @Override
    public synchronized AuthSession login(String username, String password) {
        NguoiDung u = store.nguoiDung.stream()
                .filter(x -> x.tenDangNhap.equalsIgnoreCase(username))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tên đăng nhập không tồn tại."));
        if (!u.trangThai) throw new IllegalStateException("Tài khoản đã bị khóa.");
        if (!PasswordHashUtils.matches(password, u.matKhauHash)) {
            throw new IllegalArgumentException("Mật khẩu không chính xác.");
        }
        AuthSession s = new AuthSession();
        s.token = "DEMO-JWT-RENTAL-" + UUID.randomUUID();
        s.maNguoiDung = u.maNguoiDung;
        s.tenDangNhap = u.tenDangNhap;
        s.hoTen = u.hoTen;
        s.vaiTro = u.tenVaiTro;
        this.currentSession = s;
        return s;
    }

    @Override
    public synchronized void changePassword(String oldPassword, String newPassword) {
        if (currentSession == null) throw new IllegalStateException("Chưa đăng nhập.");
        NguoiDung u = store.nguoiDung.stream().filter(x -> x.maNguoiDung == currentSession.maNguoiDung).findFirst().orElseThrow();
        if (!PasswordHashUtils.matches(oldPassword, u.matKhauHash)) throw new IllegalArgumentException("Mật khẩu cũ không đúng.");
        u.matKhauHash = PasswordHashUtils.sha256Prefixed(newPassword);
        persist();
    }

    @Override
    public boolean testHealth() { return true; }

    @Override
    public List<VaiTro> listRoles() { return List.copyOf(store.vaiTro); }

    @Override
    public List<NguoiDung> listUsers() { return List.copyOf(store.nguoiDung); }

    @Override
    public List<NguoiDung> listManagers() {
        return store.nguoiDung.stream().filter(u -> !"CuDan".equalsIgnoreCase(u.tenVaiTro) && u.trangThai).toList();
    }

    @Override
    public synchronized NguoiDung createUser(String vaiTro, String username, String password, String hoTen, String email, String sdt) {
        if (store.nguoiDung.stream().anyMatch(u -> u.tenDangNhap.equalsIgnoreCase(username))) {
            throw new IllegalStateException("Tên đăng nhập đã tồn tại.");
        }
        VaiTro role = store.vaiTro.stream().filter(r -> r.tenVaiTro.equalsIgnoreCase(vaiTro)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vai trò không hợp lệ: " + vaiTro));
        NguoiDung u = new NguoiDung();
        u.maNguoiDung = store.nguoiDung.stream().mapToInt(x -> x.maNguoiDung).max().orElse(0) + 1;
        u.maVaiTro = role.maVaiTro;
        u.tenVaiTro = role.tenVaiTro;
        u.tenDangNhap = username;
        u.matKhauHash = PasswordHashUtils.sha256Prefixed(password);
        u.hoTen = hoTen;
        u.email = email;
        u.soDienThoai = sdt;
        u.trangThai = true;
        u.ngayTao = LocalDateTime.now().toString();
        store.nguoiDung.add(u);
        persist();
        return u;
    }

    @Override
    public synchronized NguoiDung toggleUserStatus(int maNguoiDung, boolean active) {
        NguoiDung u = store.nguoiDung.stream().filter(x -> x.maNguoiDung == maNguoiDung).findFirst().orElseThrow();
        u.trangThai = active;
        persist();
        return u;
    }

    @Override
    public List<KhuTro> listKhuTro() {
        if (currentSession != null && currentSession.isQuanLy()) {
            return store.khuTro.stream().filter(k -> k.maQuanLy == currentSession.maNguoiDung).toList();
        }
        return List.copyOf(store.khuTro);
    }

    @Override
    public synchronized KhuTro saveKhuTro(Integer maKhu, String tenKhu, String diaChi, int maQuanLy, String sdt, boolean trangThai) {
        NguoiDung ql = store.nguoiDung.stream().filter(u -> u.maNguoiDung == maQuanLy).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Quản lý không tồn tại."));
        KhuTro k = maKhu == null ? new KhuTro() : store.khuTro.stream().filter(x -> x.maKhu == maKhu).findFirst().orElseThrow();
        if (maKhu == null) {
            k.maKhu = store.khuTro.stream().mapToInt(x -> x.maKhu).max().orElse(0) + 1;
            k.ngayTao = LocalDateTime.now().toString();
            store.khuTro.add(k);
        }
        k.tenKhu = tenKhu;
        k.diaChi = diaChi;
        k.maQuanLy = maQuanLy;
        k.tenQuanLy = ql.hoTen;
        k.soDienThoai = sdt;
        k.trangThai = trangThai;
        persist();
        return k;
    }

    @Override
    public synchronized void deleteKhuTro(int maKhu) {
        boolean hasRooms = store.phong.stream().anyMatch(p -> p.maKhu == maKhu);
        if (hasRooms) throw new IllegalStateException("Không thể xóa khu trọ đã có phòng trực thuộc (ràng buộc dữ liệu).");
        store.khuTro.removeIf(k -> k.maKhu == maKhu);
        persist();
    }

    @Override
    public List<Phong> listPhong(Integer maKhu) {
        Set<Integer> allowed = allowedKhuIds();
        return store.phong.stream()
                .filter(p -> (maKhu == null || p.maKhu == maKhu))
                .filter(p -> allowed == null || allowed.contains(p.maKhu))
                .toList();
    }

    @Override
    public List<Phong> findAvailableRooms(Integer maKhu, String tuNgay, String denNgay) {
        return listPhong(maKhu).stream().filter(p -> {
            if (!"SanSang".equals(p.trangThai)) return false;
            String start = tuNgay != null ? tuNgay : LocalDate.now().toString();
            String end = denNgay != null ? denNgay : LocalDate.now().plusYears(1).toString();
            return store.hopDongThue.stream().noneMatch(hd ->
                    hd.maPhong == p.maPhong && "HieuLuc".equals(hd.trangThai)
                            && !(end.compareTo(hd.ngayBatDau) < 0 || start.compareTo(hd.ngayKetThuc) > 0));
        }).toList();
    }

    @Override
    public synchronized Phong savePhong(Integer maPhong, int maKhu, String soPhong, BigDecimal dienTich, BigDecimal giaPhong, short sucChua, String trangThai, String moTa) {
        KhuTro k = store.khuTro.stream().filter(x -> x.maKhu == maKhu).findFirst().orElseThrow();
        Phong p = maPhong == null ? new Phong() : store.phong.stream().filter(x -> x.maPhong == maPhong).findFirst().orElseThrow();
        if (maPhong == null) {
            p.maPhong = store.phong.stream().mapToInt(x -> x.maPhong).max().orElse(0) + 1;
            store.phong.add(p);
        }
        p.maKhu = maKhu;
        p.tenKhu = k.tenKhu;
        p.soPhong = soPhong;
        p.dienTich = dienTich;
        p.giaPhong = giaPhong;
        p.sucChua = sucChua;
        p.trangThai = trangThai;
        p.moTa = moTa;
        persist();
        return p;
    }

    @Override
    public synchronized void deletePhong(int maPhong) {
        if (store.hopDongThue.stream().anyMatch(h -> h.maPhong == maPhong)) {
            throw new IllegalStateException("Không thể xóa phòng đã phát sinh hợp đồng thuê.");
        }
        store.phong.removeIf(p -> p.maPhong == maPhong);
        persist();
    }

    @Override
    public List<CuDan> listCuDan(String keyword) {
        return store.cuDan.stream().filter(c -> keyword == null || keyword.isBlank()
                || c.hoTen.toLowerCase().contains(keyword.toLowerCase())
                || c.soDienThoai.contains(keyword) || c.cccd.contains(keyword)).toList();
    }

    @Override
    public synchronized CuDan saveCuDan(Integer maCuDan, String hoTen, String cccd, String ngaySinh, String gioiTinh, String sdt, String diaChi, Integer maNguoiDung, boolean trangThai) {
        if (store.cuDan.stream().anyMatch(c -> (maCuDan == null || c.maCuDan != maCuDan) && c.cccd.equals(cccd))) {
            throw new IllegalStateException("CCCD đã tồn tại trong hệ thống.");
        }
        CuDan c = maCuDan == null ? new CuDan() : store.cuDan.stream().filter(x -> x.maCuDan == maCuDan).findFirst().orElseThrow();
        if (maCuDan == null) {
            c.maCuDan = store.cuDan.stream().mapToInt(x -> x.maCuDan).max().orElse(0) + 1;
            c.ngayTao = LocalDateTime.now().toString();
            store.cuDan.add(c);
        }
        c.hoTen = hoTen;
        c.cccd = cccd;
        c.ngaySinh = ngaySinh;
        c.gioiTinh = gioiTinh;
        c.soDienThoai = sdt;
        c.diaChiThuongTru = diaChi;
        c.maNguoiDung = maNguoiDung;
        c.trangThai = trangThai;
        persist();
        return c;
    }

    @Override
    public synchronized void deleteCuDan(int maCuDan) {
        if (store.hopDongThue.stream().anyMatch(h -> h.maCuDan == maCuDan)) {
            throw new IllegalStateException("Không thể xóa cư dân đã có hợp đồng thuê.");
        }
        store.cuDan.removeIf(c -> c.maCuDan == maCuDan);
        persist();
    }

    @Override
    public List<HopDongThue> listHopDong() {
        if (currentSession != null && currentSession.isCuDan()) {
            Set<Integer> myIds = myCuDanIds();
            return store.hopDongThue.stream().filter(h -> myIds.contains(h.maCuDan)).toList();
        }
        Set<Integer> allowed = allowedKhuIds();
        return store.hopDongThue.stream().filter(h -> allowed == null || allowed.contains(h.maKhu)).toList();
    }

    @Override
    public synchronized HopDongThue createHopDong(int maPhong, int maCuDan, String soHopDong, String ngayBd, String ngayKt, BigDecimal giaThue, BigDecimal tienCoc, String ghiChu) {
        Phong p = store.phong.stream().filter(x -> x.maPhong == maPhong).findFirst().orElseThrow();
        CuDan c = store.cuDan.stream().filter(x -> x.maCuDan == maCuDan).findFirst().orElseThrow();
        if ("BaoTri".equals(p.trangThai)) throw new IllegalStateException("Phòng đang bảo trì, không thể tạo hợp đồng.");
        boolean overlap = store.hopDongThue.stream().anyMatch(h ->
                h.maPhong == maPhong && "HieuLuc".equals(h.trangThai)
                        && !(ngayKt.compareTo(h.ngayBatDau) < 0 || ngayBd.compareTo(h.ngayKetThuc) > 0));
        if (overlap) throw new IllegalStateException("Phòng đang có hợp đồng hiệu lực trùng khoảng thời gian!");

        HopDongThue h = new HopDongThue();
        h.maHopDong = store.hopDongThue.stream().mapToInt(x -> x.maHopDong).max().orElse(0) + 1;
        h.soHopDong = (soHopDong == null || soHopDong.isBlank()) ? "HD-" + LocalDate.now().getYear() + "-" + String.format("%04d", h.maHopDong) : soHopDong;
        h.maPhong = maPhong;
        h.soPhong = p.soPhong;
        h.maKhu = p.maKhu;
        h.tenKhu = p.tenKhu;
        h.maCuDan = maCuDan;
        h.tenCuDan = c.hoTen;
        h.soDienThoai = c.soDienThoai;
        h.ngayLap = LocalDate.now().toString();
        h.ngayBatDau = ngayBd;
        h.ngayKetThuc = ngayKt;
        h.giaThue = giaThue;
        h.tienCoc = tienCoc;
        h.trangThai = "HieuLuc";
        h.ghiChu = ghiChu;
        store.hopDongThue.add(h);
        persist();
        return h;
    }

    @Override
    public synchronized HopDongThue giaHanHopDong(int maHopDong, String ngayKtMoi, BigDecimal giaThueMoi, String ghiChu) {
        HopDongThue h = store.hopDongThue.stream().filter(x -> x.maHopDong == maHopDong).findFirst().orElseThrow();
        if (!"HieuLuc".equals(h.trangThai) && !"HetHan".equals(h.trangThai)) {
            throw new IllegalStateException("Chỉ gia hạn hợp đồng đang hiệu lực hoặc vừa hết hạn.");
        }
        if (ngayKtMoi.compareTo(h.ngayKetThuc) <= 0) {
            throw new IllegalArgumentException("Ngày kết thúc mới phải lớn hơn ngày kết thúc cũ.");
        }
        h.ngayKetThuc = ngayKtMoi;
        if (giaThueMoi != null && giaThueMoi.compareTo(BigDecimal.ZERO) > 0) h.giaThue = giaThueMoi;
        h.trangThai = "HieuLuc";
        if (ghiChu != null && !ghiChu.isBlank()) h.ghiChu = ghiChu;
        persist();
        return h;
    }

    @Override
    public synchronized HopDongThue thanhLyHopDong(int maHopDong, String ngayThanhLy, String ghiChu) {
        HopDongThue h = store.hopDongThue.stream().filter(x -> x.maHopDong == maHopDong).findFirst().orElseThrow();
        h.trangThai = "ThanhLy";
        h.ngayThanhLy = ngayThanhLy != null ? ngayThanhLy : LocalDate.now().toString();
        if (ghiChu != null) h.ghiChu = ghiChu;
        persist();
        return h;
    }

    @Override
    public List<DichVu> listDichVu() { return List.copyOf(store.dichVu); }

    @Override
    public synchronized DichVu saveDichVu(Integer maDichVu, String ten, String loai, String dvt, BigDecimal donGia, boolean trangThai, String moTa) {
        DichVu d = maDichVu == null ? new DichVu() : store.dichVu.stream().filter(x -> x.maDichVu == maDichVu).findFirst().orElseThrow();
        if (maDichVu == null) {
            d.maDichVu = store.dichVu.stream().mapToInt(x -> x.maDichVu).max().orElse(0) + 1;
            store.dichVu.add(d);
        }
        d.tenDichVu = ten;
        d.loaiDichVu = loai;
        d.donViTinh = dvt;
        d.donGia = donGia;
        d.trangThai = trangThai;
        d.moTa = moTa;
        persist();
        return d;
    }

    @Override
    public List<DangKyDichVu> listDangKyDichVu(int maHopDong) {
        return store.dangKyDichVu.stream().filter(d -> d.maHopDong == maHopDong).toList();
    }

    @Override
    public synchronized DangKyDichVu registerService(int maHopDong, int maDichVu, String ngayBd, BigDecimal donGia, int soLuong) {
        HopDongThue h = store.hopDongThue.stream().filter(x -> x.maHopDong == maHopDong).findFirst().orElseThrow();
        DichVu dv = store.dichVu.stream().filter(x -> x.maDichVu == maDichVu).findFirst().orElseThrow();
        DangKyDichVu dk = new DangKyDichVu();
        dk.maDangKy = store.dangKyDichVu.stream().mapToInt(x -> x.maDangKy).max().orElse(0) + 1;
        dk.maHopDong = maHopDong;
        dk.soHopDong = h.soHopDong;
        dk.maDichVu = maDichVu;
        dk.tenDichVu = dv.tenDichVu;
        dk.loaiDichVu = dv.loaiDichVu;
        dk.donViTinh = dv.donViTinh;
        dk.ngayBatDau = ngayBd != null ? ngayBd : LocalDate.now().toString();
        dk.donGiaApDung = donGia != null ? donGia : dv.donGia;
        dk.soLuong = soLuong;
        dk.trangThai = "HoatDong";
        store.dangKyDichVu.add(dk);
        persist();
        return dk;
    }

    @Override
    public synchronized DangKyDichVu cancelRegisteredService(int maDangKy) {
        DangKyDichVu dk = store.dangKyDichVu.stream().filter(x -> x.maDangKy == maDangKy).findFirst().orElseThrow();
        dk.trangThai = "Huy";
        dk.ngayKetThuc = LocalDate.now().toString();
        persist();
        return dk;
    }

    @Override
    public List<ChiSoDienNuoc> listChiSo(int thang, int nam) {
        return store.chiSoDienNuoc.stream().filter(c -> c.thang == thang && c.nam == nam).toList();
    }

    public List<ChiSoDienNuoc> listAllChiSo() { return List.copyOf(store.chiSoDienNuoc); }

    @Override
    public synchronized List<ChiSoDienNuoc> recordBatchChiSo(List<ChiSoDienNuoc> items) {
        List<ChiSoDienNuoc> saved = new ArrayList<>();
        for (ChiSoDienNuoc req : items) {
            if (req.dienMoi < req.dienCu) throw new IllegalArgumentException("Chỉ số điện mới không được nhỏ hơn chỉ số cũ.");
            if (req.nuocMoi < req.nuocCu) throw new IllegalArgumentException("Chỉ số nước mới không được nhỏ hơn chỉ số cũ.");
            Phong p = store.phong.stream().filter(x -> x.maPhong == req.maPhong).findFirst().orElseThrow();
            Optional<ChiSoDienNuoc> existing = store.chiSoDienNuoc.stream()
                    .filter(c -> c.maPhong == req.maPhong && c.thang == req.thang && c.nam == req.nam).findFirst();
            ChiSoDienNuoc target = existing.orElseGet(() -> {
                ChiSoDienNuoc c = new ChiSoDienNuoc();
                c.maChiSo = store.chiSoDienNuoc.stream().mapToInt(x -> x.maChiSo).max().orElse(0) + 1;
                store.chiSoDienNuoc.add(c);
                return c;
            });
            target.maPhong = req.maPhong;
            target.soPhong = p.soPhong;
            target.tenKhu = p.tenKhu;
            target.thang = req.thang;
            target.nam = req.nam;
            target.dienCu = req.dienCu;
            target.dienMoi = req.dienMoi;
            target.soKwh = req.dienMoi - req.dienCu;
            target.nuocCu = req.nuocCu;
            target.nuocMoi = req.nuocMoi;
            target.soKhoiNuoc = req.nuocMoi - req.nuocCu;
            target.ngayGhi = LocalDateTime.now().toString();
            target.maNguoiGhi = currentSession != null ? currentSession.maNguoiDung : 1;
            target.nguoiGhi = currentSession != null ? currentSession.hoTen : "Admin";
            saved.add(target);
        }
        persist();
        return saved;
    }

    @Override
    public List<HoaDon> listHoaDon() {
        if (currentSession != null && currentSession.isCuDan()) {
            Set<Integer> myContractIds = new HashSet<>(listHopDong().stream().map(h -> h.maHopDong).toList());
            return store.hoaDon.stream().filter(hd -> myContractIds.contains(hd.maHopDong)).toList();
        }
        return List.copyOf(store.hoaDon);
    }

    @Override
    public HoaDon getHoaDonById(int maHoaDon) {
        return store.hoaDon.stream().filter(h -> h.maHoaDon == maHoaDon).findFirst().orElseThrow();
    }

    @Override
    public synchronized BatchInvoiceResult generateBatchInvoices(Integer maKhu, int thang, int nam, String hanThanhToan) {
        BatchInvoiceResult res = new BatchInvoiceResult();
        DichVu dvDien = store.dichVu.stream().filter(d -> "Dien".equals(d.loaiDichVu)).findFirst().orElse(null);
        DichVu dvNuoc = store.dichVu.stream().filter(d -> "Nuoc".equals(d.loaiDichVu)).findFirst().orElse(null);
        BigDecimal giaDien = dvDien != null ? dvDien.donGia : new BigDecimal("3500");
        BigDecimal giaNuoc = dvNuoc != null ? dvNuoc.donGia : new BigDecimal("18000");

        for (HopDongThue hd : store.hopDongThue) {
            if (!"HieuLuc".equals(hd.trangThai)) continue;
            if (maKhu != null && hd.maKhu != maKhu) continue;
            boolean exists = store.hoaDon.stream().anyMatch(x -> x.maHopDong == hd.maHopDong && x.thang == thang && x.nam == nam);
            if (exists) { res.skippedCount++; continue; }

            HoaDon inv = new HoaDon();
            inv.maHoaDon = store.hoaDon.stream().mapToInt(x -> x.maHoaDon).max().orElse(0) + 1;
            inv.maHopDong = hd.maHopDong;
            inv.soHopDong = hd.soHopDong;
            inv.soPhong = hd.soPhong;
            inv.tenKhu = hd.tenKhu;
            inv.tenCuDan = hd.tenCuDan;
            inv.thang = thang;
            inv.nam = nam;
            inv.ngayLap = LocalDate.now().toString();
            inv.hanThanhToan = hanThanhToan != null ? hanThanhToan : LocalDate.now().plusDays(10).toString();
            inv.daThu = BigDecimal.ZERO;
            inv.trangThai = "DaPhatHanh";
            inv.maNguoiLap = currentSession != null ? currentSession.maNguoiDung : 1;

            int nextCt = store.chiTietHoaDon.stream().mapToInt(x -> x.maChiTiet).max().orElse(0) + 1;
            ChiTietHoaDon ctPhong = new ChiTietHoaDon();
            ctPhong.maChiTiet = nextCt++;
            ctPhong.maHoaDon = inv.maHoaDon;
            ctPhong.loaiKhoan = "TienPhong";
            ctPhong.tenKhoan = "Tiền thuê phòng " + hd.soPhong + " T" + thang + "/" + nam;
            ctPhong.soLuong = BigDecimal.ONE;
            ctPhong.donGia = hd.giaThue;
            ctPhong.thanhTien = hd.giaThue;
            inv.chiTiet.add(ctPhong);
            store.chiTietHoaDon.add(ctPhong);

            Optional<ChiSoDienNuoc> csOpt = store.chiSoDienNuoc.stream()
                    .filter(c -> c.maPhong == hd.maPhong && c.thang == thang && c.nam == nam).findFirst();
            if (csOpt.isPresent()) {
                ChiSoDienNuoc cs = csOpt.get();
                ChiTietHoaDon ctDien = new ChiTietHoaDon();
                ctDien.maChiTiet = nextCt++;
                ctDien.maHoaDon = inv.maHoaDon;
                ctDien.maChiSo = cs.maChiSo;
                ctDien.loaiKhoan = "Dien";
                ctDien.tenKhoan = "Tiền điện (" + cs.soKwh + " kWh)";
                ctDien.soLuong = BigDecimal.valueOf(cs.soKwh);
                ctDien.donGia = giaDien;
                ctDien.thanhTien = giaDien.multiply(ctDien.soLuong);
                inv.chiTiet.add(ctDien);
                store.chiTietHoaDon.add(ctDien);

                ChiTietHoaDon ctNuoc = new ChiTietHoaDon();
                ctNuoc.maChiTiet = nextCt++;
                ctNuoc.maHoaDon = inv.maHoaDon;
                ctNuoc.maChiSo = cs.maChiSo;
                ctNuoc.loaiKhoan = "Nuoc";
                ctNuoc.tenKhoan = "Tiền nước (" + cs.soKhoiNuoc + " m3)";
                ctNuoc.soLuong = BigDecimal.valueOf(cs.soKhoiNuoc);
                ctNuoc.donGia = giaNuoc;
                ctNuoc.thanhTien = giaNuoc.multiply(ctNuoc.soLuong);
                inv.chiTiet.add(ctNuoc);
                store.chiTietHoaDon.add(ctNuoc);
            }

            for (DangKyDichVu dk : store.dangKyDichVu) {
                if (dk.maHopDong == hd.maHopDong && "HoatDong".equals(dk.trangThai)) {
                    ChiTietHoaDon ctDv = new ChiTietHoaDon();
                    ctDv.maChiTiet = nextCt++;
                    ctDv.maHoaDon = inv.maHoaDon;
                    ctDv.maDangKy = dk.maDangKy;
                    ctDv.loaiKhoan = "DichVu";
                    ctDv.tenKhoan = dk.tenDichVu;
                    ctDv.soLuong = BigDecimal.valueOf(dk.soLuong);
                    ctDv.donGia = dk.donGiaApDung;
                    ctDv.thanhTien = dk.donGiaApDung.multiply(ctDv.soLuong);
                    inv.chiTiet.add(ctDv);
                    store.chiTietHoaDon.add(ctDv);
                }
            }

            inv.tongTien = inv.chiTiet.stream().map(x -> x.thanhTien).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(0, RoundingMode.HALF_UP);
            inv.conNo = inv.tongTien;
            store.hoaDon.add(inv);
            res.createdInvoices.add(inv);
            res.createdCount++;
        }
        persist();
        return res;
    }

    @Override
    public synchronized HoaDon phatHanhHoaDon(int maHoaDon) {
        HoaDon hd = getHoaDonById(maHoaDon);
        if (!"Nhap".equals(hd.trangThai)) {
            throw new IllegalStateException("Hóa đơn đã được phát hành hoặc đã khóa, không thể phát hành lại.");
        }
        hd.trangThai = "DaPhatHanh";
        persist();
        return hd;
    }

    @Override
    public List<ThanhToan> listThanhToan() { return List.copyOf(store.thanhToan); }

    @Override
    public synchronized ThanhToan recordPayment(int maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) {
        HoaDon hd = getHoaDonById(maHoaDon);
        if ("Nhap".equals(hd.trangThai)) throw new IllegalStateException("Không thể thanh toán hóa đơn ở trạng thái Nháp.");
        if (soTien.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Số tiền thanh toán phải > 0.");
        if (soTien.compareTo(hd.conNo) > 0) throw new IllegalStateException("Số tiền thanh toán vượt quá công nợ còn lại (" + hd.conNo + ").");

        ThanhToan tt = new ThanhToan();
        tt.maThanhToan = store.thanhToan.stream().mapToInt(x -> x.maThanhToan).max().orElse(0) + 1;
        tt.maHoaDon = maHoaDon;
        tt.maNguoiThu = currentSession != null ? currentSession.maNguoiDung : 1;
        tt.nguoiThu = currentSession != null ? currentSession.hoTen : "Admin";
        tt.maBienLai = "BL-DEMO-" + tt.maThanhToan;
        tt.soTien = soTien;
        tt.phuongThuc = phuongThuc;
        tt.ngayThanhToan = LocalDateTime.now().toString();
        tt.ghiChu = ghiChu;
        store.thanhToan.add(tt);
        hd.thanhToan.add(tt);
        hd.daThu = hd.daThu.add(soTien);
        hd.conNo = hd.tongTien.subtract(hd.daThu);
        persist();
        return tt;
    }

    @Override
    public List<SuCoBaoTri> listSuCo() { return List.copyOf(store.suCoBaoTri); }

    @Override
    public synchronized SuCoBaoTri createSuCo(int maPhong, Integer maCuDan, String tieuDe, String moTa, int mucUuTien) {
        Phong p = store.phong.stream().filter(x -> x.maPhong == maPhong).findFirst().orElseThrow();
        SuCoBaoTri s = new SuCoBaoTri();
        s.maSuCo = store.suCoBaoTri.stream().mapToInt(x -> x.maSuCo).max().orElse(0) + 1;
        s.maPhong = maPhong;
        s.soPhong = p.soPhong;
        s.tenKhu = p.tenKhu;
        s.maCuDan = maCuDan;
        s.tieuDe = tieuDe;
        s.moTa = moTa;
        s.mucUuTien = mucUuTien;
        s.tenMucUuTien = mucUuTien == 3 ? "Khẩn cấp" : (mucUuTien == 2 ? "Cao" : "Bình thường");
        s.trangThai = "Moi";
        s.ngayBao = LocalDateTime.now().toString();
        s.chiPhi = BigDecimal.ZERO;
        store.suCoBaoTri.add(s);
        persist();
        return s;
    }

    @Override
    public synchronized SuCoBaoTri processSuCo(int maSuCo, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) {
        SuCoBaoTri s = store.suCoBaoTri.stream().filter(x -> x.maSuCo == maSuCo).findFirst().orElseThrow();
        s.trangThai = trangThai;
        if (chiPhi != null) s.chiPhi = chiPhi;
        s.nguoiXuLy = currentSession != null ? currentSession.hoTen : "Quản lý";
        if ("HoanTat".equals(trangThai)) s.ngayHoanTat = LocalDateTime.now().toString();
        persist();
        return s;
    }

    @Override
    public List<ThongBao> listThongBao(String ngay) { return List.copyOf(store.thongBao); }

    @Override
    public synchronized ThongBao createThongBao(String tieuDe, String noiDung, String doiTuong, Integer maKhu, Integer maPhong, String ngayBd, String ngayKt) {
        ThongBao tb = new ThongBao();
        tb.maThongBao = store.thongBao.stream().mapToInt(x -> x.maThongBao).max().orElse(0) + 1;
        tb.tieuDe = tieuDe;
        tb.noiDung = noiDung;
        tb.doiTuong = doiTuong;
        tb.maKhu = maKhu;
        tb.maPhong = maPhong;
        tb.ngayBatDau = ngayBd;
        tb.ngayKetThuc = ngayKt;
        tb.trangThai = "DaDang";
        tb.nguoiDang = currentSession != null ? currentSession.hoTen : "Admin";
        store.thongBao.add(tb);
        persist();
        return tb;
    }

    private Set<Integer> allowedKhuIds() {
        if (currentSession == null || currentSession.isAdmin() || currentSession.isCuDan()) return null;
        Set<Integer> set = new HashSet<>();
        for (KhuTro k : store.khuTro) if (k.maQuanLy == currentSession.maNguoiDung) set.add(k.maKhu);
        return set;
    }

    private Set<Integer> myCuDanIds() {
        Set<Integer> set = new HashSet<>();
        if (currentSession == null) return set;
        for (CuDan c : store.cuDan) {
            if (c.maNguoiDung != null && c.maNguoiDung == currentSession.maNguoiDung) set.add(c.maCuDan);
        }
        return set;
    }
}
