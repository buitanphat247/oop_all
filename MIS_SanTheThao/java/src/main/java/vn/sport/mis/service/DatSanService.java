package vn.sport.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.BookingDtos.*;
import vn.sport.mis.dto.CatalogDtos.SanDto;
import vn.sport.mis.entity.*;
import vn.sport.mis.entity.enums.*;
import vn.sport.mis.exception.BusinessException;
import vn.sport.mis.exception.ConflictException;
import vn.sport.mis.exception.ForbiddenException;
import vn.sport.mis.exception.ResourceNotFoundException;
import vn.sport.mis.repository.*;
import vn.sport.mis.security.DataScopeGuard;
import vn.sport.mis.security.UserPrincipal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class DatSanService {
    private final DatSanRepository datSanRepository;
    private final SanTheThaoRepository sanRepository;
    private final KhachHangRepository khachHangRepository;
    private final KhungGioGiaRepository khungGioRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DungCuRepository dungCuRepository;
    private final ThueDungCuRepository thueDungCuRepository;
    private final HoaDonRepository hoaDonRepository;
    private final CatalogService catalogService;
    private final DataScopeGuard guard;

    public DatSanService(DatSanRepository datSanRepository,
                         SanTheThaoRepository sanRepository,
                         KhachHangRepository khachHangRepository,
                         KhungGioGiaRepository khungGioRepository,
                         NguoiDungRepository nguoiDungRepository,
                         DungCuRepository dungCuRepository,
                         ThueDungCuRepository thueDungCuRepository,
                         HoaDonRepository hoaDonRepository,
                         CatalogService catalogService,
                         DataScopeGuard guard) {
        this.datSanRepository = datSanRepository;
        this.sanRepository = sanRepository;
        this.khachHangRepository = khachHangRepository;
        this.khungGioRepository = khungGioRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.dungCuRepository = dungCuRepository;
        this.thueDungCuRepository = thueDungCuRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.catalogService = catalogService;
        this.guard = guard;
    }

    public List<SanDto> findAvailableCourts(Integer maCum, LoaiSan loaiSan,
                                            LocalDate ngayDat, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau))
            throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        return sanRepository.findAvailableCourts(maCum, loaiSan, ngayDat, gioBatDau, gioKetThuc)
                .stream().map(catalogService::toSanDto).toList();
    }

    public List<DatSanDto> listBookings(LocalDate ngay) {
        UserPrincipal user = guard.currentUser();
        if (user.getRole() == TenVaiTro.KHACH_HANG) {
            return datSanRepository
                    .findByKhachHang_NguoiDung_MaNguoiDungOrderByNgayDatDescGioBatDauDesc(user.getMaNguoiDung())
                    .stream().map(this::toDto).toList();
        }
        Integer managerId = user.getRole() == TenVaiTro.QUAN_LY ? user.getMaNguoiDung() : null;
        return datSanRepository.searchSchedule(ngay, managerId).stream().map(this::toDto).toList();
    }

    @Transactional
    public DatSanDto createBooking(DatSanRequest req) {
        UserPrincipal actor = guard.currentUser();
        if (!req.gioKetThuc().isAfter(req.gioBatDau()))
            throw new BusinessException("Giờ kết thúc phải sau giờ bắt đầu.");
        long minutes = Duration.between(req.gioBatDau(), req.gioKetThuc()).toMinutes();
        if (minutes < 60)
            throw new BusinessException("Thời lượng đặt sân tối thiểu 60 phút.");

        SanTheThao san = sanRepository.findByIdForUpdate(req.maSan())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân."));
        if (guard.isStaff(actor))
            guard.assertCanAccessCum(san.getCumSan());

        if (san.getTrangThai() != TrangThaiSan.SAN_SANG || !Boolean.TRUE.equals(san.getCumSan().getTrangThai()))
            throw new ConflictException("Sân hoặc cụm sân hiện không sẵn sàng cho đặt lịch.");

        if (req.gioBatDau().isBefore(san.getCumSan().getGioMoCua())
                || req.gioKetThuc().isAfter(san.getCumSan().getGioDongCua())) {
            throw new BusinessException("Khung giờ đặt nằm ngoài giờ hoạt động của cụm sân.");
        }

        if (datSanRepository.existsOverlappingBooking(san.getMaSan(), req.ngayDat(), req.gioBatDau(), req.gioKetThuc(), null))
            throw new ConflictException("Sân đã có lịch đặt trùng khung giờ này.");

        KhachHang kh = resolveCustomer(actor, req.maKhachHang());
        NguoiDung nguoiTao = nguoiDungRepository.findById(actor.getMaNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người tạo."));

        BigDecimal tienSan = calculateCourtPrice(san, req.ngayDat(), req.gioBatDau(), req.gioKetThuc());
        String maPhieu = "DS-" + req.ngayDat().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

        DatSan ds = new DatSan();
        ds.setSanTheThao(san);
        ds.setKhachHang(kh);
        ds.setNguoiTao(nguoiTao);
        ds.setMaPhieuDat(maPhieu);
        ds.setNgayDat(req.ngayDat());
        ds.setGioBatDau(req.gioBatDau());
        ds.setGioKetThuc(req.gioKetThuc());
        ds.setTienSan(tienSan);
        ds.setTienCoc(req.tienCoc() != null ? req.tienCoc() : BigDecimal.ZERO);
        ds.setTrangThai(guard.isStaff(actor) ? TrangThaiDatSan.DA_XAC_NHAN : TrangThaiDatSan.CHO_XAC_NHAN);
        ds.setGhiChu(req.ghiChu());

        DatSan saved = datSanRepository.save(ds);

        if (req.dungCuKemTheo() != null && !req.dungCuKemTheo().isEmpty()) {
            guard.requireStaff();
            for (ThueDungCuItemRequest item : req.dungCuKemTheo()) {
                DungCu dc = dungCuRepository.findByIdForUpdate(item.maDungCu())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dụng cụ #" + item.maDungCu()));
                if (!dc.getCumSan().getMaCum().equals(san.getCumSan().getMaCum()))
                    throw new BusinessException("Dụng cụ không thuộc cùng cụm sân.");
                if (!Boolean.TRUE.equals(dc.getTrangThai()) || dc.getSoLuongKhaDung() < item.soLuong())
                    throw new ConflictException("Không đủ số lượng khả dụng cho dụng cụ: " + dc.getTenDungCu());

                dc.setSoLuongKhaDung(dc.getSoLuongKhaDung() - item.soLuong());
                dungCuRepository.save(dc);

                ThueDungCu thue = new ThueDungCu();
                thue.setDatSan(saved);
                thue.setDungCu(dc);
                thue.setSoLuong(item.soLuong());
                thue.setDonGiaApDung(dc.getDonGiaThue());
                thue.setTrangThai(TrangThaiThueDungCu.DANG_THUE);
                thue.setGhiChu(item.ghiChu());
                thueDungCuRepository.save(thue);
            }
        }
        return toDto(saved);
    }

    @Transactional
    public DatSanDto updateStatus(Integer id, UpdateDatSanStatusRequest req) {
        guard.requireStaff();
        DatSan ds = datSanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt sân."));
        guard.assertCanAccessCum(ds.getSanTheThao().getCumSan());

        TrangThaiDatSan current = ds.getTrangThai();
        TrangThaiDatSan next = req.trangThai();
        if (current == TrangThaiDatSan.HOAN_THANH || current == TrangThaiDatSan.HUY)
            throw new BusinessException("Phiếu đã ở trạng thái kết thúc, không thể thay đổi.");
        if (next == TrangThaiDatSan.HUY)
            return cancelBooking(id, req.ghiChu());

        ds.setTrangThai(next);
        if (req.ghiChu() != null)
            ds.setGhiChu(req.ghiChu());
        return toDto(datSanRepository.save(ds));
    }

    @Transactional
    public DatSanDto cancelBooking(Integer id, String lyDo) {
        UserPrincipal actor = guard.currentUser();
        DatSan ds = datSanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt sân."));
        if (actor.getRole() == TenVaiTro.KHACH_HANG) {
            if (ds.getKhachHang().getNguoiDung() == null
                    || !ds.getKhachHang().getNguoiDung().getMaNguoiDung().equals(actor.getMaNguoiDung())) {
                throw new ForbiddenException("Bạn chỉ có thể hủy phiếu đặt sân của chính mình.");
            }
        } else {
            guard.assertCanAccessCum(ds.getSanTheThao().getCumSan());
        }

        if (ds.getTrangThai() == TrangThaiDatSan.HOAN_THANH || ds.getTrangThai() == TrangThaiDatSan.HUY)
            throw new BusinessException("Không thể hủy phiếu đã hoàn thành hoặc đã hủy.");
        if (hoaDonRepository.existsByDatSan_MaDatSan(id))
            throw new ConflictException("Phiếu đã phát sinh hóa đơn, không thể hủy trực tiếp.");

        List<ThueDungCu> rentals = thueDungCuRepository.findByDatSan_MaDatSan(id);
        for (ThueDungCu r : rentals) {
            if (r.getTrangThai() == TrangThaiThueDungCu.DANG_THUE) {
                DungCu dc = dungCuRepository.findByIdForUpdate(r.getDungCu().getMaDungCu()).orElseThrow();
                dc.setSoLuongKhaDung(Math.min(dc.getSoLuongTong(), dc.getSoLuongKhaDung() + r.getSoLuong()));
                dungCuRepository.save(dc);
                r.setTrangThai(TrangThaiThueDungCu.HUY);
                thueDungCuRepository.save(r);
            }
        }
        ds.setTrangThai(TrangThaiDatSan.HUY);
        if (lyDo != null && !lyDo.isBlank())
            ds.setGhiChu(lyDo);
        return toDto(datSanRepository.save(ds));
    }

    private KhachHang resolveCustomer(UserPrincipal actor, Integer requestedKhachHangId) {
        if (actor.getRole() == TenVaiTro.KHACH_HANG) {
            return khachHangRepository.findByNguoiDung_MaNguoiDung(actor.getMaNguoiDung())
                    .orElseThrow(() -> new ResourceNotFoundException("Tài khoản chưa liên kết hồ sơ khách hàng."));
        }
        return khachHangRepository.findById(requestedKhachHangId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
    }

    private BigDecimal calculateCourtPrice(SanTheThao san, LocalDate ngayDat, LocalTime start, LocalTime end) {
        DayOfWeek dow = ngayDat.getDayOfWeek();
        LoaiNgayGia loaiNgay = (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY)
                ? LoaiNgayGia.CUOI_TUAN : LoaiNgayGia.NGAY_THUONG;
        List<KhungGioGia> slots = khungGioRepository
                .findByCumSan_MaCumAndLoaiSanAndLoaiNgayAndTrangThaiTrueOrderByGioBatDauAsc(
                        san.getCumSan().getMaCum(), san.getLoaiSan(), loaiNgay);

        long totalMinutes = Duration.between(start, end).toMinutes();
        long coveredMinutes = 0;
        BigDecimal total = BigDecimal.ZERO;

        for (KhungGioGia slot : slots) {
            LocalTime overlapStart = start.isAfter(slot.getGioBatDau()) ? start : slot.getGioBatDau();
            LocalTime overlapEnd = end.isBefore(slot.getGioKetThuc()) ? end : slot.getGioKetThuc();
            if (overlapEnd.isAfter(overlapStart)) {
                long mins = Duration.between(overlapStart, overlapEnd).toMinutes();
                coveredMinutes += mins;
                BigDecimal amount = BigDecimal.valueOf(mins)
                        .multiply(slot.getDonGiaGio())
                        .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP);
                total = total.add(amount);
            }
        }
        long remaining = totalMinutes - coveredMinutes;
        if (remaining > 0) {
            total = total.add(BigDecimal.valueOf(remaining)
                    .multiply(san.getGiaCoBan())
                    .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP));
        }
        return total;
    }

    public DatSanDto toDto(DatSan d) {
        SanTheThao s = d.getSanTheThao();
        CumSan c = s.getCumSan();
        KhachHang kh = d.getKhachHang();
        return new DatSanDto(d.getMaDatSan(), d.getMaPhieuDat(), s.getMaSan(), s.getMaSoSan(),
                c.getMaCum(), c.getTenCum(), s.getLoaiSan().getDbValue(),
                kh.getMaKhachHang(), kh.getHoTen(), kh.getSoDienThoai(),
                d.getNgayDat(), d.getGioBatDau(), d.getGioKetThuc(),
                d.getTienSan(), d.getTienCoc(), d.getTrangThai().getDbValue(),
                d.getNgayTao(), d.getGhiChu());
    }
}
