package vn.sport.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.BillingDtos.*;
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
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class HoaDonThanhToanService {
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final DatSanRepository datSanRepository;
    private final ThueDungCuRepository thueDungCuRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DataScopeGuard guard;

    public HoaDonThanhToanService(HoaDonRepository hoaDonRepository,
                                  ChiTietHoaDonRepository chiTietRepository,
                                  ThanhToanRepository thanhToanRepository,
                                  DatSanRepository datSanRepository,
                                  ThueDungCuRepository thueDungCuRepository,
                                  NguoiDungRepository nguoiDungRepository,
                                  DataScopeGuard guard) {
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietRepository = chiTietRepository;
        this.thanhToanRepository = thanhToanRepository;
        this.datSanRepository = datSanRepository;
        this.thueDungCuRepository = thueDungCuRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.guard = guard;
    }

    public List<HoaDonDto> listInvoices() {
        UserPrincipal user = guard.currentUser();
        List<HoaDon> list;
        if (user.getRole() == TenVaiTro.KHACH_HANG)
            list = hoaDonRepository.findByDatSan_KhachHang_NguoiDung_MaNguoiDungOrderByNgayLapDesc(user.getMaNguoiDung())
                    .stream().filter(h -> h.getTrangThai() == TrangThaiHoaDon.DA_PHAT_HANH).toList();
        else if (user.getRole() == TenVaiTro.QUAN_LY)
            list = hoaDonRepository.findByDatSan_SanTheThao_CumSan_QuanLy_MaNguoiDungOrderByNgayLapDesc(user.getMaNguoiDung());
        else
            list = hoaDonRepository.findAll();
        return list.stream().map(this::toDto).toList();
    }

    public HoaDonDto getById(Integer id) {
        UserPrincipal user = guard.currentUser();
        HoaDon h = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn."));
        if (user.getRole() == TenVaiTro.KHACH_HANG) {
            KhachHang kh = h.getDatSan().getKhachHang();
            if (kh.getNguoiDung() == null || !kh.getNguoiDung().getMaNguoiDung().equals(user.getMaNguoiDung())
                    || h.getTrangThai() != TrangThaiHoaDon.DA_PHAT_HANH) {
                throw new ForbiddenException("Không có quyền xem hóa đơn này.");
            }
        } else {
            guard.assertCanAccessCum(h.getDatSan().getSanTheThao().getCumSan());
        }
        return toDto(h);
    }

    @Transactional
    public HoaDonDto createFromBooking(Integer maDatSan, TaoHoaDonRequest req) {
        guard.requireStaff();
        UserPrincipal actor = guard.currentUser();
        DatSan ds = datSanRepository.findById(maDatSan)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt sân."));
        guard.assertCanAccessCum(ds.getSanTheThao().getCumSan());
        if (ds.getTrangThai() == TrangThaiDatSan.HUY)
            throw new BusinessException("Không thể lập hóa đơn cho phiếu đặt đã hủy.");
        if (hoaDonRepository.existsByDatSan_MaDatSan(maDatSan))
            throw new ConflictException("Phiếu đặt sân này đã có hóa đơn.");

        NguoiDung nguoiLap = nguoiDungRepository.findById(actor.getMaNguoiDung()).orElseThrow();
        HoaDon hd = new HoaDon();
        hd.setDatSan(ds);
        hd.setNguoiLap(nguoiLap);
        hd.setNgayLap(LocalDateTime.now());
        hd.setHanThanhToan(req != null && req.hanThanhToan() != null ? req.hanThanhToan() : LocalDate.now());
        hd.setTrangThai(TrangThaiHoaDon.DA_PHAT_HANH);

        BigDecimal total = BigDecimal.ZERO;

        // 1. Court line
        long minutes = Duration.between(ds.getGioBatDau(), ds.getGioKetThuc()).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        ChiTietHoaDon courtLine = new ChiTietHoaDon();
        courtLine.setHoaDon(hd);
        courtLine.setLoaiKhoan(LoaiKhoanThu.TIEN_SAN);
        courtLine.setTenKhoan(String.format("Tiền sân %s (%s–%s)",
                ds.getSanTheThao().getMaSoSan(), ds.getGioBatDau(), ds.getGioKetThuc()));
        courtLine.setSoLuong(BigDecimal.ONE);
        courtLine.setDonGia(ds.getTienSan());
        hd.getDanhSachChiTiet().add(courtLine);
        total = total.add(ds.getTienSan());

        // 2. Equipment rental & damage lines
        List<ThueDungCu> rentals = thueDungCuRepository.findByDatSan_MaDatSan(maDatSan);
        for (ThueDungCu r : rentals) {
            if (r.getTrangThai() == TrangThaiThueDungCu.HUY)
                continue;
            ChiTietHoaDon rentLine = new ChiTietHoaDon();
            rentLine.setHoaDon(hd);
            rentLine.setThueDungCu(r);
            rentLine.setLoaiKhoan(LoaiKhoanThu.THUE_DUNG_CU);
            rentLine.setTenKhoan("Thuê " + r.getSoLuong() + " " + r.getDungCu().getTenDungCu());
            rentLine.setSoLuong(BigDecimal.valueOf(r.getSoLuong()));
            rentLine.setDonGia(r.getDonGiaApDung());
            hd.getDanhSachChiTiet().add(rentLine);
            total = total.add(r.getDonGiaApDung().multiply(BigDecimal.valueOf(r.getSoLuong())));

            if (r.getTrangThai() == TrangThaiThueDungCu.HU_HONG) {
                BigDecimal dmgPrice = r.getDungCu().getGiaBoiThuong();
                ChiTietHoaDon dmgLine = new ChiTietHoaDon();
                dmgLine.setHoaDon(hd);
                dmgLine.setThueDungCu(r);
                dmgLine.setLoaiKhoan(LoaiKhoanThu.BOI_THUONG_HU_HONG);
                dmgLine.setTenKhoan("Bồi thường hỏng " + r.getDungCu().getTenDungCu());
                dmgLine.setSoLuong(BigDecimal.valueOf(r.getSoLuong()));
                dmgLine.setDonGia(dmgPrice);
                hd.getDanhSachChiTiet().add(dmgLine);
                total = total.add(dmgPrice.multiply(BigDecimal.valueOf(r.getSoLuong())));
            }
        }

        // 3. Extra surcharges
        if (req != null && req.phuThu() != null) {
            for (PhuThuRequest pt : req.phuThu()) {
                ChiTietHoaDon ptLine = new ChiTietHoaDon();
                ptLine.setHoaDon(hd);
                ptLine.setLoaiKhoan(LoaiKhoanThu.PHU_THU);
                ptLine.setTenKhoan(pt.tenKhoan().trim());
                ptLine.setSoLuong(pt.soLuong());
                ptLine.setDonGia(pt.donGia());
                hd.getDanhSachChiTiet().add(ptLine);
                total = total.add(pt.soLuong().multiply(pt.donGia()).setScale(0, RoundingMode.HALF_UP));
            }
        }

        hd.setTongTien(total);
        HoaDon saved = hoaDonRepository.save(hd);

        // Optional deposit offset as first payment
        boolean applyDeposit = req == null || req.doiTruTienCoc() == null || req.doiTruTienCoc();
        if (applyDeposit && ds.getTienCoc().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal depositAmt = ds.getTienCoc().min(total);
            if (depositAmt.compareTo(BigDecimal.ZERO) > 0) {
                ThanhToan tt = new ThanhToan();
                tt.setHoaDon(saved);
                tt.setNguoiThu(nguoiLap);
                tt.setMaBienLai(generateReceiptCode());
                tt.setSoTien(depositAmt);
                tt.setPhuongThuc(req != null && req.phuongThucCoc() != null
                        ? req.phuongThucCoc() : PhuongThucThanhToan.CHUYEN_KHOAN);
                tt.setGhiChu("Đối trừ tiền cọc đặt sân " + ds.getMaPhieuDat());
                thanhToanRepository.save(tt);
            }
        }
        return toDto(hoaDonRepository.findById(saved.getMaHoaDon()).orElse(saved));
    }

    @Transactional
    public ThanhToanDto recordPayment(Integer maHoaDon, ThanhToanRequest req) {
        guard.requireStaff();
        UserPrincipal actor = guard.currentUser();
        HoaDon hd = hoaDonRepository.findByIdForUpdate(maHoaDon)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn."));
        guard.assertCanAccessCum(hd.getDatSan().getSanTheThao().getCumSan());
        if (hd.getTrangThai() != TrangThaiHoaDon.DA_PHAT_HANH)
            throw new BusinessException("Chỉ được thanh toán cho hóa đơn đã phát hành.");

        BigDecimal paid = thanhToanRepository.sumPaidByHoaDon(maHoaDon);
        BigDecimal remaining = hd.getTongTien().subtract(paid);
        if (req.soTien().compareTo(remaining) > 0) {
            throw new BusinessException("Số tiền thu (" + req.soTien() + ") vượt quá dư nợ còn lại (" + remaining + ").");
        }

        NguoiDung nguoiThu = nguoiDungRepository.findById(actor.getMaNguoiDung()).orElseThrow();
        ThanhToan tt = new ThanhToan();
        tt.setHoaDon(hd);
        tt.setNguoiThu(nguoiThu);
        tt.setMaBienLai(generateReceiptCode());
        tt.setSoTien(req.soTien());
        tt.setPhuongThuc(req.phuongThuc());
        tt.setGhiChu(req.ghiChu());

        ThanhToan saved = thanhToanRepository.save(tt);
        return toPaymentDto(saved);
    }

    private String generateReceiptCode() {
        return "BL-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private HoaDonDto toDto(HoaDon h) {
        List<ChiTietHoaDonDto> details = chiTietRepository.findByHoaDon_MaHoaDonOrderByMaChiTietAsc(h.getMaHoaDon())
                .stream().map(c -> new ChiTietHoaDonDto(
                        c.getMaChiTiet(),
                        c.getThueDungCu() != null ? c.getThueDungCu().getMaThue() : null,
                        c.getLoaiKhoan().getDbValue(),
                        c.getTenKhoan(),
                        c.getSoLuong(),
                        c.getDonGia(),
                        c.getThanhTien() != null ? c.getThanhTien()
                                : c.getSoLuong().multiply(c.getDonGia()).setScale(0, RoundingMode.HALF_UP)))
                .toList();
        List<ThanhToanDto> payments = thanhToanRepository.findByHoaDon_MaHoaDonOrderByNgayThanhToanAsc(h.getMaHoaDon())
                .stream().map(this::toPaymentDto).toList();
        BigDecimal daThu = payments.stream().map(ThanhToanDto::soTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal conNo = h.getTongTien().subtract(daThu).max(BigDecimal.ZERO);

        return new HoaDonDto(
                h.getMaHoaDon(),
                h.getDatSan().getMaDatSan(),
                h.getDatSan().getMaPhieuDat(),
                h.getDatSan().getKhachHang().getHoTen(),
                h.getNgayLap(),
                h.getHanThanhToan(),
                h.getTongTien(),
                daThu,
                conNo,
                h.getTrangThai().getDbValue(),
                details,
                payments);
    }

    private ThanhToanDto toPaymentDto(ThanhToan t) {
        return new ThanhToanDto(t.getMaThanhToan(), t.getHoaDon().getMaHoaDon(), t.getMaBienLai(),
                t.getSoTien(), t.getPhuongThuc().getDbValue(), t.getNgayThanhToan(),
                t.getNguoiThu().getHoTen(), t.getGhiChu());
    }
}
