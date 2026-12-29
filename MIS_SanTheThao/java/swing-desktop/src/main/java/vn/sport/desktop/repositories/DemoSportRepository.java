package vn.sport.desktop.repositories;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.utils.PasswordHashUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Cài đặt toàn bộ nghiệp vụ Sân thể thao & Dụng cụ trên dữ liệu JSON cục bộ (Demo Mode).
 */
public class DemoSportRepository extends AbstractJsonRepository<DemoStore> implements ISportDataRepository {
    public DemoSportRepository() {
        loadOrInit();
    }

    @Override protected Path seedPath() { return AppConfig.get().resolveSeedDemoFile(); }
    @Override protected Path workingPath() { return AppConfig.get().resolveWorkingDemoFile(); }
    @Override protected Class<DemoStore> storeType() { return DemoStore.class; }

    private DemoStore db() {
        if (store == null) loadOrInit();
        return store;
    }

    @Override
    public boolean testConnection() { return true; }

    @Override
    public AuthSession login(String username, String password) {
        NguoiDung u = db().nguoiDung.stream()
                .filter(x -> x.tenDangNhap != null && x.tenDangNhap.equalsIgnoreCase(username.trim()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Tên đăng nhập hoặc mật khẩu không đúng."));
        if (!Boolean.TRUE.equals(u.trangThai)) {
            throw new BusinessException("Tài khoản hiện đang bị khóa.");
        }
        if (!PasswordHashUtils.matches(password, u.matKhauHash)) {
            throw new BusinessException("Tên đăng nhập hoặc mật khẩu không đúng.");
        }
        AuthSession s = new AuthSession();
        s.token = "DEMO-TOKEN-" + u.maNguoiDung;
        s.maNguoiDung = u.maNguoiDung;
        s.tenDangNhap = u.tenDangNhap;
        s.hoTen = u.hoTen;
        s.vaiTro = u.tenVaiTro;
        return s;
    }

    @Override
    public synchronized void changePassword(AuthSession session, String oldPassword, String newPassword) {
        NguoiDung u = findUser(session.maNguoiDung);
        if (!PasswordHashUtils.matches(oldPassword, u.matKhauHash)) {
            throw new BusinessException("Mật khẩu hiện tại không đúng.");
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new BusinessException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        u.matKhauHash = PasswordHashUtils.hash(newPassword.trim());
        persist();
    }

    @Override public List<VaiTro> listVaiTro() { return new ArrayList<>(db().vaiTro); }

    @Override
    public List<NguoiDung> listUsers(AuthSession session) {
        requireAdmin(session);
        return new ArrayList<>(db().nguoiDung);
    }

    @Override
    public List<NguoiDung> listManagers(AuthSession session) {
        requireStaff(session);
        return db().nguoiDung.stream()
                .filter(u -> ("QuanLy".equals(u.tenVaiTro) || "Admin".equals(u.tenVaiTro)) && Boolean.TRUE.equals(u.trangThai))
                .toList();
    }

    @Override
    public synchronized NguoiDung createUser(AuthSession session, NguoiDung user, String rawPassword) {
        requireAdmin(session);
        boolean dup = db().nguoiDung.stream().anyMatch(x -> x.tenDangNhap.equalsIgnoreCase(user.tenDangNhap.trim()));
        if (dup) throw new BusinessException("Tên đăng nhập đã tồn tại: " + user.tenDangNhap);
        user.maNguoiDung = nextId(db().nguoiDung, x -> x.maNguoiDung);
        user.maVaiTro = "Admin".equals(user.tenVaiTro) ? 1 : ("QuanLy".equals(user.tenVaiTro) ? 2 : 3);
        user.matKhauHash = PasswordHashUtils.hash(rawPassword);
        user.trangThai = true;
        user.ngayTao = LocalDateTime.now().toString();
        db().nguoiDung.add(user);
        persist();
        return user;
    }

    @Override
    public synchronized void toggleUserStatus(AuthSession session, Integer userId, boolean active) {
        requireAdmin(session);
        NguoiDung u = findUser(userId);
        u.trangThai = active;
        persist();
    }

    @Override
    public List<CumSan> listCumSan(AuthSession session) {
        if (session.isQuanLy()) {
            return db().cumSan.stream().filter(c -> Objects.equals(c.maQuanLy, session.maNguoiDung)).toList();
        }
        return new ArrayList<>(db().cumSan);
    }

    @Override
    public synchronized CumSan saveCumSan(AuthSession session, CumSan item) {
        requireAdmin(session);
        LocalTime mo = LocalTime.parse(item.gioMoCua);
        LocalTime dong = LocalTime.parse(item.gioDongCua);
        if (!dong.isAfter(mo)) throw new BusinessException("Giờ đóng cửa phải lớn hơn giờ mở cửa.");
        NguoiDung ql = findUser(item.maQuanLy);
        if ("KhachHang".equals(ql.tenVaiTro)) throw new BusinessException("Người quản lý không thể là vai trò KhachHang.");
        item.tenQuanLy = ql.hoTen;
        final CumSan input = item;
        if (input.maCum == null) {
            boolean dup = db().cumSan.stream().anyMatch(c -> c.tenCum.equalsIgnoreCase(input.tenCum.trim()));
            if (dup) throw new BusinessException("Tên cụm sân đã tồn tại.");
            input.maCum = nextId(db().cumSan, c -> c.maCum);
            db().cumSan.add(input);
            persist();
            return input;
        }
        CumSan existing = findCum(input.maCum);
        existing.tenCum = input.tenCum;
        existing.diaChi = input.diaChi;
        existing.maQuanLy = input.maQuanLy;
        existing.tenQuanLy = ql.hoTen;
        existing.soDienThoai = input.soDienThoai;
        existing.gioMoCua = input.gioMoCua;
        existing.gioDongCua = input.gioDongCua;
        existing.trangThai = input.trangThai;
        persist();
        return existing;
    }

    @Override
    public synchronized void deleteCumSan(AuthSession session, Integer id) {
        requireAdmin(session);
        boolean used = db().sanTheThao.stream().anyMatch(s -> Objects.equals(s.maCum, id))
                || db().dungCu.stream().anyMatch(d -> Objects.equals(d.maCum, id));
        if (used) throw new BusinessException("Không thể xóa cụm sân đã có sân hoặc dụng cụ liên kết. Hãy chuyển trạng thái Ngưng.");
        db().cumSan.removeIf(c -> Objects.equals(c.maCum, id));
        persist();
    }

    @Override
    public List<SanTheThao> listSan(AuthSession session, Integer maCum) {
        return db().sanTheThao.stream()
                .filter(s -> maCum == null || Objects.equals(s.maCum, maCum))
                .filter(s -> !session.isQuanLy() || Objects.equals(findCum(s.maCum).maQuanLy, session.maNguoiDung))
                .toList();
    }

    @Override
    public List<SanTheThao> findAvailableCourts(AuthSession session, Integer maCum, String loaiSan, String ngayDat, String gioBd, String gioKt) {
        LocalTime start = LocalTime.parse(gioBd);
        LocalTime end = LocalTime.parse(gioKt);
        if (!end.isAfter(start)) throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        return db().sanTheThao.stream()
                .filter(s -> "SanSang".equals(s.trangThai))
                .filter(s -> maCum == null || Objects.equals(s.maCum, maCum))
                .filter(s -> loaiSan == null || loaiSan.isBlank() || loaiSan.equalsIgnoreCase(s.loaiSan))
                .filter(s -> {
                    CumSan c = findCum(s.maCum);
                    return Boolean.TRUE.equals(c.trangThai)
                            && !start.isBefore(LocalTime.parse(c.gioMoCua))
                            && !end.isAfter(LocalTime.parse(c.gioDongCua));
                })
                .filter(s -> !hasBookingConflict(s.maSan, ngayDat, start, end))
                .toList();
    }

    @Override
    public synchronized SanTheThao saveSan(AuthSession session, SanTheThao item) {
        requireStaff(session);
        CumSan cum = findCum(item.maCum);
        assertCanAccessCum(session, cum);
        item.tenCum = cum.tenCum;
        final SanTheThao input = item;
        if (input.maSan == null) {
            boolean dup = db().sanTheThao.stream().anyMatch(s -> Objects.equals(s.maCum, input.maCum) && s.maSoSan.equalsIgnoreCase(input.maSoSan.trim()));
            if (dup) throw new BusinessException("Mã số sân đã tồn tại trong cụm này.");
            input.maSan = nextId(db().sanTheThao, s -> s.maSan);
            db().sanTheThao.add(input);
            persist();
            return input;
        }
        SanTheThao ex = findSan(input.maSan);
        ex.maCum = input.maCum;
        ex.tenCum = cum.tenCum;
        ex.maSoSan = input.maSoSan;
        ex.loaiSan = input.loaiSan;
        ex.giaCoBan = input.giaCoBan;
        ex.trangThai = input.trangThai;
        ex.moTa = input.moTa;
        persist();
        return ex;
    }

    @Override
    public synchronized void deleteSan(AuthSession session, Integer id) {
        requireStaff(session);
        SanTheThao s = findSan(id);
        assertCanAccessCum(session, findCum(s.maCum));
        boolean used = db().datSan.stream().anyMatch(d -> Objects.equals(d.maSan, id))
                || db().baoTriSan.stream().anyMatch(b -> Objects.equals(b.maSan, id));
        if (used) throw new BusinessException("Sân đã có lịch đặt hoặc phiếu bảo trì, không thể xóa cứng.");
        db().sanTheThao.remove(s);
        persist();
    }

    @Override
    public List<KhachHang> searchKhachHang(AuthSession session, String keyword) {
        if (session.isKhachHang()) {
            return db().khachHang.stream().filter(k -> Objects.equals(k.maNguoiDung, session.maNguoiDung)).toList();
        }
        if (keyword == null || keyword.isBlank()) return new ArrayList<>(db().khachHang);
        String kw = keyword.trim().toLowerCase();
        return db().khachHang.stream()
                .filter(k -> (k.hoTen != null && k.hoTen.toLowerCase().contains(kw))
                        || (k.soDienThoai != null && k.soDienThoai.contains(kw)))
                .toList();
    }

    @Override
    public synchronized KhachHang saveKhachHang(AuthSession session, KhachHang item) {
        requireStaff(session);
        final KhachHang input = item;
        if (input.maKhachHang == null) {
            boolean dup = db().khachHang.stream().anyMatch(k -> k.soDienThoai.equals(input.soDienThoai.trim()));
            if (dup) throw new BusinessException("Số điện thoại khách hàng đã tồn tại.");
            input.maKhachHang = nextId(db().khachHang, k -> k.maKhachHang);
            input.ngayTao = LocalDateTime.now().toString();
            db().khachHang.add(input);
            persist();
            return input;
        }
        KhachHang ex = findKhach(input.maKhachHang);
        ex.hoTen = input.hoTen;
        ex.soDienThoai = input.soDienThoai;
        ex.cccd = input.cccd;
        ex.gioiTinh = input.gioiTinh;
        ex.hangThanhVien = input.hangThanhVien;
        ex.trangThai = input.trangThai;
        persist();
        return ex;
    }

    @Override
    public synchronized void deleteKhachHang(AuthSession session, Integer id) {
        requireStaff(session);
        boolean used = db().datSan.stream().anyMatch(d -> Objects.equals(d.maKhachHang, id));
        if (used) throw new BusinessException("Khách hàng đã có lịch sử đặt sân, không thể xóa cứng.");
        db().khachHang.removeIf(k -> Objects.equals(k.maKhachHang, id));
        persist();
    }

    @Override
    public List<KhungGioGia> listKhungGio(Integer maCum) {
        return db().khungGioGia.stream()
                .filter(k -> maCum == null || Objects.equals(k.maCum, maCum))
                .toList();
    }

    @Override
    public synchronized KhungGioGia saveKhungGio(AuthSession session, KhungGioGia item) {
        requireAdmin(session);
        LocalTime bd = LocalTime.parse(item.gioBatDau);
        LocalTime kt = LocalTime.parse(item.gioKetThuc);
        if (!kt.isAfter(bd)) throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        CumSan c = findCum(item.maCum);
        final KhungGioGia input = item;
        boolean overlap = db().khungGioGia.stream().anyMatch(k ->
                Boolean.TRUE.equals(k.trangThai)
                        && !Objects.equals(k.maKhungGio, input.maKhungGio)
                        && Objects.equals(k.maCum, input.maCum)
                        && k.loaiSan.equals(input.loaiSan)
                        && k.loaiNgay.equals(input.loaiNgay)
                        && LocalTime.parse(k.gioBatDau).isBefore(kt)
                        && LocalTime.parse(k.gioKetThuc).isAfter(bd));
        if (Boolean.TRUE.equals(input.trangThai) && overlap) {
            throw new BusinessException("Khung giờ giá bị chồng lấn với khung giờ đang bật.");
        }
        input.tenCum = c.tenCum;
        if (input.maKhungGio == null) {
            input.maKhungGio = nextId(db().khungGioGia, k -> k.maKhungGio);
            db().khungGioGia.add(input);
            persist();
            return input;
        }
        KhungGioGia ex = db().khungGioGia.stream().filter(k -> Objects.equals(k.maKhungGio, input.maKhungGio)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy khung giờ."));
        ex.maCum = input.maCum; ex.tenCum = c.tenCum; ex.loaiSan = input.loaiSan;
        ex.loaiNgay = input.loaiNgay; ex.tenKhungGio = input.tenKhungGio;
        ex.gioBatDau = input.gioBatDau; ex.gioKetThuc = input.gioKetThuc;
        ex.donGiaGio = input.donGiaGio; ex.trangThai = input.trangThai;
        persist();
        return ex;
    }

    @Override
    public synchronized void deleteKhungGio(AuthSession session, Integer id) {
        requireAdmin(session);
        db().khungGioGia.removeIf(k -> Objects.equals(k.maKhungGio, id));
        persist();
    }

    @Override
    public List<DatSan> listDatSan(AuthSession session, String ngay) {
        return db().datSan.stream()
                .filter(d -> ngay == null || ngay.isBlank() || ngay.equals(d.ngayDat))
                .filter(d -> {
                    if (session.isKhachHang()) {
                        return db().khachHang.stream().anyMatch(k -> Objects.equals(k.maKhachHang, d.maKhachHang)
                                && Objects.equals(k.maNguoiDung, session.maNguoiDung));
                    }
                    if (session.isQuanLy()) return Objects.equals(findCum(d.maCum).maQuanLy, session.maNguoiDung);
                    return true;
                })
                .sorted(Comparator.comparing((DatSan d) -> d.ngayDat).reversed().thenComparing(d -> d.gioBatDau).reversed())
                .toList();
    }

    @Override
    public synchronized DatSan createDatSan(AuthSession session, Integer maSan, Integer maKhachHang, String ngayDat,
                                            String gioBd, String gioKt, BigDecimal tienCoc, String ghiChu,
                                            Integer maDungCuKem, int soLuongKem) {
        LocalTime start = LocalTime.parse(gioBd);
        LocalTime end = LocalTime.parse(gioKt);
        if (!end.isAfter(start)) throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        if (Duration.between(start, end).toMinutes() < 60) throw new BusinessException("Thời lượng đặt sân tối thiểu 60 phút.");

        SanTheThao san = findSan(maSan);
        CumSan cum = findCum(san.maCum);
        if (session.isStaff()) assertCanAccessCum(session, cum);
        if (!"SanSang".equals(san.trangThai) || !Boolean.TRUE.equals(cum.trangThai)) {
            throw new BusinessException("Sân hoặc cụm sân hiện không sẵn sàng.");
        }
        if (start.isBefore(LocalTime.parse(cum.gioMoCua)) || end.isAfter(LocalTime.parse(cum.gioDongCua))) {
            throw new BusinessException("Khung giờ đặt nằm ngoài giờ mở/đóng cửa của cụm sân.");
        }
        if (hasBookingConflict(maSan, ngayDat, start, end)) {
            throw new BusinessException("Sân đã có lịch đặt trùng khung giờ này (No-Overlap Rule).");
        }

        KhachHang kh = findKhach(maKhachHang);
        BigDecimal tienSan = calculateCourtPrice(san, LocalDate.parse(ngayDat), start, end);

        DatSan ds = new DatSan();
        ds.maDatSan = nextId(db().datSan, d -> d.maDatSan);
        ds.maSan = san.maSan; ds.maCum = cum.maCum; ds.tenCum = cum.tenCum;
        ds.maSoSan = san.maSoSan; ds.loaiSan = san.loaiSan;
        ds.maKhachHang = kh.maKhachHang; ds.tenKhachHang = kh.hoTen; ds.soDienThoai = kh.soDienThoai;
        ds.maNguoiTao = session.maNguoiDung;
        ds.maPhieuDat = "DS-" + ngayDat.replace("-", "").substring(0, 6) + "-" + String.format("%04d", ds.maDatSan);
        ds.ngayDat = ngayDat; ds.gioBatDau = gioBd; ds.gioKetThuc = gioKt;
        ds.tienSan = tienSan;
        ds.tienCoc = tienCoc != null ? tienCoc : BigDecimal.ZERO;
        ds.trangThai = session.isStaff() ? "DaXacNhan" : "ChoXacNhan";
        ds.ngayTao = LocalDateTime.now().toString();
        ds.ghiChu = ghiChu;
        db().datSan.add(ds);

        if (maDungCuKem != null && soLuongKem > 0) {
            rentEquipmentInternal(ds, maDungCuKem, soLuongKem, ghiChu);
        }
        persist();
        return ds;
    }

    @Override
    public synchronized DatSan updateDatSanStatus(AuthSession session, Integer id, String status, String ghiChu) {
        DatSan ds = findDatSan(id);
        CumSan cum = findCum(ds.maCum);
        if (session.isKhachHang()) {
            if (!"Huy".equals(status)) throw new BusinessException("Khách hàng chỉ được hủy phiếu đặt.");
            KhachHang kh = findKhach(ds.maKhachHang);
            if (!Objects.equals(kh.maNguoiDung, session.maNguoiDung)) throw new BusinessException("Không có quyền thao tác phiếu này.");
        } else {
            assertCanAccessCum(session, cum);
        }
        if ("HoanThanh".equals(ds.trangThai) || "Huy".equals(ds.trangThai)) {
            throw new BusinessException("Phiếu đã kết thúc hoặc đã hủy, không thể đổi trạng thái.");
        }
        if ("Huy".equals(status)) {
            boolean hasIssuedInv = db().hoaDon.stream().anyMatch(h -> Objects.equals(h.maDatSan, id) && "DaPhatHanh".equals(h.trangThai));
            if (hasIssuedInv) throw new BusinessException("Không thể hủy phiếu đã phát hành hóa đơn.");
            for (ThueDungCu r : db().thueDungCu) {
                if (Objects.equals(r.maDatSan, id) && "DangThue".equals(r.trangThai)) {
                    r.trangThai = "Huy";
                    r.thoiGianTra = LocalDateTime.now().toString();
                    DungCu dc = findDungCu(r.maDungCu);
                    dc.soLuongKhaDung = Math.min(dc.soLuongTong, dc.soLuongKhaDung + r.soLuong);
                }
            }
        } else if ("HoanThanh".equals(status)) {
            boolean unreturned = db().thueDungCu.stream().anyMatch(r -> Objects.equals(r.maDatSan, id) && "DangThue".equals(r.trangThai));
            if (unreturned) throw new BusinessException("Vui lòng xác nhận hoàn trả/hư hỏng hết dụng cụ thuê trước khi Hoàn thành.");
        }
        ds.trangThai = status;
        if (ghiChu != null && !ghiChu.isBlank()) ds.ghiChu = ghiChu;
        persist();
        return ds;
    }

    @Override
    public List<DungCu> listDungCu(AuthSession session, Integer maCum) {
        return db().dungCu.stream()
                .filter(d -> maCum == null || Objects.equals(d.maCum, maCum))
                .filter(d -> !session.isQuanLy() || Objects.equals(findCum(d.maCum).maQuanLy, session.maNguoiDung))
                .toList();
    }

    @Override
    public synchronized DungCu saveDungCu(AuthSession session, DungCu item) {
        requireStaff(session);
        CumSan c = findCum(item.maCum);
        assertCanAccessCum(session, c);
        if (item.soLuongKhaDung > item.soLuongTong) {
            throw new BusinessException("Số lượng khả dụng không được lớn hơn số lượng tổng.");
        }
        item.tenCum = c.tenCum;
        if (item.maDungCu == null) {
            item.maDungCu = nextId(db().dungCu, d -> d.maDungCu);
            db().dungCu.add(item);
        } else {
            DungCu ex = findDungCu(item.maDungCu);
            ex.tenDungCu = item.tenDungCu; ex.loaiDungCu = item.loaiDungCu;
            ex.soLuongTong = item.soLuongTong; ex.soLuongKhaDung = item.soLuongKhaDung;
            ex.donGiaThue = item.donGiaThue; ex.giaBoiThuong = item.giaBoiThuong;
            ex.trangThai = item.trangThai;
            item = ex;
        }
        persist();
        return item;
    }

    @Override
    public synchronized void deleteDungCu(AuthSession session, Integer id) {
        requireStaff(session);
        DungCu dc = findDungCu(id);
        assertCanAccessCum(session, findCum(dc.maCum));
        boolean used = db().thueDungCu.stream().anyMatch(r -> Objects.equals(r.maDungCu, id));
        if (used) throw new BusinessException("Dụng cụ đã có lượt thuê lịch sử, không thể xóa cứng.");
        db().dungCu.remove(dc);
        persist();
    }

    @Override
    public List<ThueDungCu> listThueDungCu(AuthSession session, Integer maDatSan) {
        return db().thueDungCu.stream()
                .filter(r -> maDatSan == null || Objects.equals(r.maDatSan, maDatSan))
                .filter(r -> !session.isQuanLy() || Objects.equals(findCum(findDatSan(r.maDatSan).maCum).maQuanLy, session.maNguoiDung))
                .toList();
    }

    @Override
    public synchronized ThueDungCu rentDungCu(AuthSession session, Integer maDatSan, Integer maDungCu, int soLuong, String ghiChu) {
        requireStaff(session);
        DatSan ds = findDatSan(maDatSan);
        assertCanAccessCum(session, findCum(ds.maCum));
        if ("Huy".equals(ds.trangThai) || "HoanThanh".equals(ds.trangThai)) {
            throw new BusinessException("Không thể thuê dụng cụ cho phiếu đã hủy hoặc hoàn thành.");
        }
        ThueDungCu r = rentEquipmentInternal(ds, maDungCu, soLuong, ghiChu);
        persist();
        return r;
    }

    private ThueDungCu rentEquipmentInternal(DatSan ds, Integer maDungCu, int soLuong, String ghiChu) {
        DungCu dc = findDungCu(maDungCu);
        if (!Objects.equals(dc.maCum, ds.maCum)) throw new BusinessException("Dụng cụ phải thuộc cùng cụm sân với phiếu đặt.");
        if (!Boolean.TRUE.equals(dc.trangThai) || dc.soLuongKhaDung < soLuong) {
            throw new BusinessException("Không đủ tồn kho khả dụng cho: " + dc.tenDungCu + " (Còn " + dc.soLuongKhaDung + ").");
        }
        dc.soLuongKhaDung -= soLuong;
        ThueDungCu r = new ThueDungCu();
        r.maThue = nextId(db().thueDungCu, x -> x.maThue);
        r.maDatSan = ds.maDatSan; r.maPhieuDat = ds.maPhieuDat;
        r.maDungCu = dc.maDungCu; r.tenDungCu = dc.tenDungCu;
        r.soLuong = soLuong; r.donGiaApDung = dc.donGiaThue;
        r.thoiGianGiao = LocalDateTime.now().toString();
        r.trangThai = "DangThue"; r.ghiChu = ghiChu;
        db().thueDungCu.add(r);
        return r;
    }

    @Override
    public synchronized ThueDungCu returnDungCu(AuthSession session, Integer maThue, String trangThai, String ghiChu) {
        requireStaff(session);
        ThueDungCu r = db().thueDungCu.stream().filter(x -> Objects.equals(x.maThue, maThue)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy lượt thuê dụng cụ."));
        DatSan ds = findDatSan(r.maDatSan);
        assertCanAccessCum(session, findCum(ds.maCum));
        if (!"DangThue".equals(r.trangThai)) throw new BusinessException("Lượt thuê này đã xử lý hoàn trả trước đó.");
        if ("DaTra".equals(trangThai) || "Huy".equals(trangThai)) {
            DungCu dc = findDungCu(r.maDungCu);
            dc.soLuongKhaDung = Math.min(dc.soLuongTong, dc.soLuongKhaDung + r.soLuong);
        }
        r.trangThai = trangThai;
        r.thoiGianTra = LocalDateTime.now().toString();
        if (ghiChu != null && !ghiChu.isBlank()) r.ghiChu = ghiChu;
        persist();
        return r;
    }

    @Override
    public List<HoaDon> listHoaDon(AuthSession session) {
        return db().hoaDon.stream()
                .filter(h -> {
                    DatSan ds = findDatSan(h.maDatSan);
                    if (session.isKhachHang()) {
                        KhachHang kh = findKhach(ds.maKhachHang);
                        return Objects.equals(kh.maNguoiDung, session.maNguoiDung) && "DaPhatHanh".equals(h.trangThai);
                    }
                    if (session.isQuanLy()) return Objects.equals(findCum(ds.maCum).maQuanLy, session.maNguoiDung);
                    return true;
                })
                .sorted(Comparator.comparing((HoaDon h) -> h.maHoaDon).reversed())
                .toList();
    }

    @Override
    public HoaDon getHoaDonDetail(AuthSession session, Integer maHoaDon) {
        HoaDon hd = db().hoaDon.stream().filter(h -> Objects.equals(h.maHoaDon, maHoaDon)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn."));
        HoaDon copy = new HoaDon();
        copy.maHoaDon = hd.maHoaDon; copy.maDatSan = hd.maDatSan; copy.maPhieuDat = hd.maPhieuDat;
        copy.tenKhachHang = hd.tenKhachHang; copy.maNguoiLap = hd.maNguoiLap;
        copy.ngayLap = hd.ngayLap; copy.hanThanhToan = hd.hanThanhToan;
        copy.tongTien = hd.tongTien; copy.daThu = hd.daThu; copy.conNo = hd.conNo; copy.trangThai = hd.trangThai;
        copy.chiTiet = db().chiTietHoaDon.stream().filter(c -> Objects.equals(c.maHoaDon, maHoaDon)).toList();
        copy.thanhToan = db().thanhToan.stream().filter(t -> Objects.equals(t.maHoaDon, maHoaDon)).toList();
        return copy;
    }

    @Override
    public synchronized HoaDon createHoaDonFromBooking(AuthSession session, Integer maDatSan, String hanThanhToan,
                                                       boolean doiTruCoc, String phuongThucCoc, String tenPhuThu, BigDecimal tienPhuThu) {
        requireStaff(session);
        DatSan ds = findDatSan(maDatSan);
        assertCanAccessCum(session, findCum(ds.maCum));
        if ("Huy".equals(ds.trangThai)) throw new BusinessException("Không thể lập hóa đơn cho phiếu đã hủy.");
        if (db().hoaDon.stream().anyMatch(h -> Objects.equals(h.maDatSan, maDatSan))) {
            throw new BusinessException("Phiếu đặt sân này đã có hóa đơn.");
        }

        HoaDon hd = new HoaDon();
        hd.maHoaDon = nextId(db().hoaDon, h -> h.maHoaDon);
        hd.maDatSan = ds.maDatSan; hd.maPhieuDat = ds.maPhieuDat; hd.tenKhachHang = ds.tenKhachHang;
        hd.maNguoiLap = session.maNguoiDung; hd.ngayLap = LocalDateTime.now().toString();
        hd.hanThanhToan = (hanThanhToan != null && !hanThanhToan.isBlank()) ? hanThanhToan : LocalDate.now().toString();
        hd.trangThai = "DaPhatHanh";

        BigDecimal total = BigDecimal.ZERO;
        int nextCt = nextId(db().chiTietHoaDon, c -> c.maChiTiet);

        ChiTietHoaDon courtLine = new ChiTietHoaDon();
        courtLine.maChiTiet = nextCt++; courtLine.maHoaDon = hd.maHoaDon; courtLine.loaiKhoan = "TienSan";
        courtLine.tenKhoan = "Tiền sân " + ds.maSoSan + " (" + ds.gioBatDau.substring(0,5) + "–" + ds.gioKetThuc.substring(0,5) + ")";
        courtLine.soLuong = BigDecimal.ONE; courtLine.donGia = ds.tienSan; courtLine.thanhTien = ds.tienSan;
        db().chiTietHoaDon.add(courtLine);
        total = total.add(ds.tienSan);

        for (ThueDungCu r : db().thueDungCu) {
            if (!Objects.equals(r.maDatSan, maDatSan) || "Huy".equals(r.trangThai)) continue;
            ChiTietHoaDon rl = new ChiTietHoaDon();
            rl.maChiTiet = nextCt++; rl.maHoaDon = hd.maHoaDon; rl.maThue = r.maThue;
            rl.loaiKhoan = "ThueDungCu"; rl.tenKhoan = "Thuê " + r.soLuong + " " + r.tenDungCu;
            rl.soLuong = BigDecimal.valueOf(r.soLuong); rl.donGia = r.donGiaApDung;
            rl.thanhTien = rl.donGia.multiply(rl.soLuong);
            db().chiTietHoaDon.add(rl);
            total = total.add(rl.thanhTien);

            if ("HuHong".equals(r.trangThai)) {
                DungCu dc = findDungCu(r.maDungCu);
                ChiTietHoaDon dl = new ChiTietHoaDon();
                dl.maChiTiet = nextCt++; dl.maHoaDon = hd.maHoaDon; dl.maThue = r.maThue;
                dl.loaiKhoan = "BoiThuongHuHong"; dl.tenKhoan = "Bồi thường hỏng " + r.tenDungCu;
                dl.soLuong = BigDecimal.valueOf(r.soLuong); dl.donGia = dc.giaBoiThuong;
                dl.thanhTien = dl.donGia.multiply(dl.soLuong);
                db().chiTietHoaDon.add(dl);
                total = total.add(dl.thanhTien);
            }
        }

        if (tenPhuThu != null && !tenPhuThu.isBlank() && tienPhuThu != null && tienPhuThu.compareTo(BigDecimal.ZERO) > 0) {
            ChiTietHoaDon pt = new ChiTietHoaDon();
            pt.maChiTiet = nextCt++; pt.maHoaDon = hd.maHoaDon; pt.loaiKhoan = "PhuThu";
            pt.tenKhoan = tenPhuThu.trim(); pt.soLuong = BigDecimal.ONE; pt.donGia = tienPhuThu; pt.thanhTien = tienPhuThu;
            db().chiTietHoaDon.add(pt);
            total = total.add(tienPhuThu);
        }

        BigDecimal paid = BigDecimal.ZERO;
        if (doiTruCoc && ds.tienCoc != null && ds.tienCoc.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal coc = ds.tienCoc.min(total);
            ThanhToan tt = new ThanhToan();
            tt.maThanhToan = nextId(db().thanhToan, t -> t.maThanhToan);
            tt.maHoaDon = hd.maHoaDon; tt.maNguoiThu = session.maNguoiDung; tt.nguoiThu = session.hoTen;
            tt.maBienLai = "BL-COC-" + hd.maHoaDon + "-" + tt.maThanhToan;
            tt.soTien = coc; tt.phuongThuc = phuongThucCoc != null ? phuongThucCoc : "ChuyenKhoan";
            tt.ngayThanhToan = LocalDateTime.now().toString(); tt.ghiChu = "Đối trừ tiền cọc";
            db().thanhToan.add(tt);
            paid = coc;
        }

        hd.tongTien = total;
        hd.daThu = paid;
        hd.conNo = total.subtract(paid);
        db().hoaDon.add(hd);
        persist();
        return getHoaDonDetail(session, hd.maHoaDon);
    }

    @Override
    public List<ThanhToan> listThanhToan(AuthSession session) {
        return db().thanhToan.stream()
                .filter(t -> {
                    HoaDon hd = db().hoaDon.stream().filter(h -> Objects.equals(h.maHoaDon, t.maHoaDon)).findFirst().orElse(null);
                    if (hd == null) return false;
                    DatSan ds = findDatSan(hd.maDatSan);
                    return !session.isQuanLy() || Objects.equals(findCum(ds.maCum).maQuanLy, session.maNguoiDung);
                })
                .sorted(Comparator.comparing((ThanhToan t) -> t.maThanhToan).reversed())
                .toList();
    }

    @Override
    public synchronized ThanhToan recordPayment(AuthSession session, Integer maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) {
        requireStaff(session);
        HoaDon hd = db().hoaDon.stream().filter(h -> Objects.equals(h.maHoaDon, maHoaDon)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn."));
        assertCanAccessCum(session, findCum(findDatSan(hd.maDatSan).maCum));
        if (!"DaPhatHanh".equals(hd.trangThai)) throw new BusinessException("Chỉ thu tiền cho hóa đơn Đã phát hành.");
        if (soTien.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessException("Số tiền thu phải lớn hơn 0.");
        if (soTien.compareTo(hd.conNo) > 0) throw new BusinessException("Số tiền thu vượt quá dư nợ còn lại (" + hd.conNo + " đ).");

        ThanhToan tt = new ThanhToan();
        tt.maThanhToan = nextId(db().thanhToan, t -> t.maThanhToan);
        tt.maHoaDon = maHoaDon; tt.maNguoiThu = session.maNguoiDung; tt.nguoiThu = session.hoTen;
        tt.maBienLai = "BL-" + LocalDate.now().toString().replace("-", "").substring(0, 6) + "-" + String.format("%04d", tt.maThanhToan);
        tt.soTien = soTien; tt.phuongThuc = phuongThuc;
        tt.ngayThanhToan = LocalDateTime.now().toString(); tt.ghiChu = ghiChu;
        db().thanhToan.add(tt);

        hd.daThu = hd.daThu.add(soTien);
        hd.conNo = hd.tongTien.subtract(hd.daThu);
        persist();
        return tt;
    }

    @Override
    public List<BaoTriSan> listBaoTri(AuthSession session) {
        return db().baoTriSan.stream()
                .filter(b -> !session.isQuanLy() || Objects.equals(findCum(resolveCumFromBaoTri(b)).maQuanLy, session.maNguoiDung))
                .sorted(Comparator.comparing((BaoTriSan b) -> b.mucUuTien).reversed().thenComparing(b -> b.ngayBao))
                .toList();
    }

    @Override
    public synchronized BaoTriSan createBaoTri(AuthSession session, BaoTriSan item) {
        requireStaff(session);
        if ((item.maSan == null && item.maDungCu == null) || (item.maSan != null && item.maDungCu != null)) {
            throw new BusinessException("Phiếu bảo trì phải chọn đúng 1 đối tượng: Sân hoặc Dụng cụ.");
        }
        Integer cumId = resolveCumFromBaoTri(item);
        CumSan cum = findCum(cumId);
        assertCanAccessCum(session, cum);
        item.maBaoTri = nextId(db().baoTriSan, b -> b.maBaoTri);
        item.tenCum = cum.tenCum;
        item.doiTuongBaoTri = item.maSan != null ? "Sân " + findSan(item.maSan).maSoSan : findDungCu(item.maDungCu).tenDungCu;
        item.maNguoiBao = session.maNguoiDung; item.nguoiBao = session.hoTen;
        item.tenMucUuTien = item.mucUuTien == 3 ? "Cao" : (item.mucUuTien == 2 ? "Vừa" : "Thấp");
        item.trangThai = "Moi"; item.ngayBao = LocalDateTime.now().toString();
        if (item.chiPhi == null) item.chiPhi = BigDecimal.ZERO;
        db().baoTriSan.add(item);
        persist();
        return item;
    }

    @Override
    public synchronized BaoTriSan processBaoTri(AuthSession session, Integer id, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) {
        requireStaff(session);
        BaoTriSan bt = db().baoTriSan.stream().filter(b -> Objects.equals(b.maBaoTri, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy phiếu bảo trì."));
        assertCanAccessCum(session, findCum(resolveCumFromBaoTri(bt)));
        NguoiDung assignee = findUser(maNguoiXuLy != null ? maNguoiXuLy : session.maNguoiDung);
        bt.maNguoiXuLy = assignee.maNguoiDung; bt.nguoiXuLy = assignee.hoTen;
        bt.trangThai = trangThai;
        if (chiPhi != null) bt.chiPhi = chiPhi;
        if ("HoanTat".equals(trangThai)) bt.ngayHoanTat = LocalDateTime.now().toString();
        persist();
        return bt;
    }

    @Override
    public List<ThongBao> listThongBao(AuthSession session, String ngay) {
        return db().thongBao.stream()
                .filter(t -> ngay == null || ngay.isBlank() || (t.ngayKetThuc.compareTo(ngay) >= 0 && t.ngayBatDau.compareTo(ngay) <= 0))
                .toList();
    }

    @Override
    public synchronized ThongBao createThongBao(AuthSession session, ThongBao item) {
        requireStaff(session);
        if ("TatCa".equals(item.doiTuong)) {
            requireAdmin(session);
            item.maCum = null; item.maKhachHang = null;
        } else if ("CumSan".equals(item.doiTuong)) {
            if (item.maCum == null) throw new BusinessException("Vui lòng chọn cụm sân nhận thông báo.");
            assertCanAccessCum(session, findCum(item.maCum));
            item.maKhachHang = null;
        } else if ("KhachHang".equals(item.doiTuong)) {
            if (item.maKhachHang == null) throw new BusinessException("Vui lòng chọn khách hàng nhận thông báo.");
            item.maCum = null;
        }
        if (item.ngayKetThuc.compareTo(item.ngayBatDau) < 0) {
            throw new BusinessException("Ngày kết thúc phải >= ngày bắt đầu.");
        }
        item.maThongBao = nextId(db().thongBao, t -> t.maThongBao);
        item.maNguoiDang = session.maNguoiDung; item.nguoiDang = session.hoTen;
        item.trangThai = "DaDang";
        db().thongBao.add(item);
        persist();
        return item;
    }

    @Override
    public Map<String, Object> loadDashboardRaw(AuthSession session, int nam, int thang) {
        return Map.of("mode", "DEMO");
    }

    private boolean hasBookingConflict(Integer maSan, String ngayDat, LocalTime start, LocalTime end) {
        return db().datSan.stream().anyMatch(d ->
                Objects.equals(d.maSan, maSan)
                        && ngayDat.equals(d.ngayDat)
                        && !"Huy".equals(d.trangThai)
                        && LocalTime.parse(d.gioBatDau).isBefore(end)
                        && LocalTime.parse(d.gioKetThuc).isAfter(start));
    }

    private BigDecimal calculateCourtPrice(SanTheThao san, LocalDate date, LocalTime start, LocalTime end) {
        String loaiNgay = (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY)
                ? "CuoiTuan" : "NgayThuong";
        List<KhungGioGia> slots = db().khungGioGia.stream()
                .filter(k -> Boolean.TRUE.equals(k.trangThai) && Objects.equals(k.maCum, san.maCum)
                        && san.loaiSan.equals(k.loaiSan) && loaiNgay.equals(k.loaiNgay))
                .toList();
        if (slots.isEmpty()) {
            BigDecimal mins = BigDecimal.valueOf(Duration.between(start, end).toMinutes());
            return san.giaCoBan.multiply(mins).divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP);
        }
        BigDecimal total = BigDecimal.ZERO;
        long totalMin = Duration.between(start, end).toMinutes();
        long coveredMin = 0;
        for (KhungGioGia k : slots) {
            LocalTime s = start.isAfter(LocalTime.parse(k.gioBatDau)) ? start : LocalTime.parse(k.gioBatDau);
            LocalTime e = end.isBefore(LocalTime.parse(k.gioKetThuc)) ? end : LocalTime.parse(k.gioKetThuc);
            if (e.isAfter(s)) {
                long m = Duration.between(s, e).toMinutes();
                coveredMin += m;
                total = total.add(k.donGiaGio.multiply(BigDecimal.valueOf(m)).divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP));
            }
        }
        if (coveredMin < totalMin) {
            total = total.add(san.giaCoBan.multiply(BigDecimal.valueOf(totalMin - coveredMin)).divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP));
        }
        return total;
    }

    private Integer resolveCumFromBaoTri(BaoTriSan b) {
        return b.maSan != null ? findSan(b.maSan).maCum : findDungCu(b.maDungCu).maCum;
    }

    private void requireAdmin(AuthSession s) { if (!s.isAdmin()) throw new BusinessException("Chỉ Admin mới có quyền này."); }
    private void requireStaff(AuthSession s) { if (!s.isStaff()) throw new BusinessException("Chỉ Admin/Quản lý mới có quyền thao tác."); }
    private void assertCanAccessCum(AuthSession s, CumSan c) {
        if (s.isQuanLy() && !Objects.equals(c.maQuanLy, s.maNguoiDung)) {
            throw new BusinessException("Bạn không phụ trách cụm sân: " + c.tenCum);
        }
    }

    private NguoiDung findUser(Integer id) {
        return db().nguoiDung.stream().filter(x -> Objects.equals(x.maNguoiDung, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản #" + id));
    }
    private CumSan findCum(Integer id) {
        return db().cumSan.stream().filter(x -> Objects.equals(x.maCum, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy cụm sân #" + id));
    }
    private SanTheThao findSan(Integer id) {
        return db().sanTheThao.stream().filter(x -> Objects.equals(x.maSan, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy sân #" + id));
    }
    private KhachHang findKhach(Integer id) {
        return db().khachHang.stream().filter(x -> Objects.equals(x.maKhachHang, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy khách hàng #" + id));
    }
    private DatSan findDatSan(Integer id) {
        return db().datSan.stream().filter(x -> Objects.equals(x.maDatSan, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy phiếu đặt sân #" + id));
    }
    private DungCu findDungCu(Integer id) {
        return db().dungCu.stream().filter(x -> Objects.equals(x.maDungCu, id)).findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy dụng cụ #" + id));
    }
}
