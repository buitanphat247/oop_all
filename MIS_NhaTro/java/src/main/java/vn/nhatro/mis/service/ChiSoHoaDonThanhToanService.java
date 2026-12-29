package vn.nhatro.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.dto.BillingDtos.*;
import vn.nhatro.mis.entity.*;
import vn.nhatro.mis.entity.enums.*;
import vn.nhatro.mis.exception.BusinessException;
import vn.nhatro.mis.exception.ConflictException;
import vn.nhatro.mis.exception.ResourceNotFoundException;
import vn.nhatro.mis.repository.*;
import vn.nhatro.mis.security.DataScopeGuard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ChiSoHoaDonThanhToanService {
    private final ChiSoDienNuocRepository chiSoRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final HopDongThueRepository hopDongRepository;
    private final DangKyDichVuRepository dangKyRepository;
    private final PhongRepository phongRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DataScopeGuard guard;

    public ChiSoHoaDonThanhToanService(
            ChiSoDienNuocRepository chiSoRepository,
            HoaDonRepository hoaDonRepository,
            ChiTietHoaDonRepository chiTietRepository,
            ThanhToanRepository thanhToanRepository,
            HopDongThueRepository hopDongRepository,
            DangKyDichVuRepository dangKyRepository,
            PhongRepository phongRepository,
            NguoiDungRepository nguoiDungRepository,
            DataScopeGuard guard) {
        this.chiSoRepository = chiSoRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietRepository = chiTietRepository;
        this.thanhToanRepository = thanhToanRepository;
        this.hopDongRepository = hopDongRepository;
        this.dangKyRepository = dangKyRepository;
        this.phongRepository = phongRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.guard = guard;
    }

    // ==================== CHỈ SỐ ĐIỆN NƯỚC ====================
    public List<ChiSoDto> listChiSo(int thang, int nam) {
        guard.requireStaff();
        List<ChiSoDienNuoc> rows = guard.isQuanLy()
                ? chiSoRepository.findByPhong_KhuTro_QuanLy_MaNguoiDungAndNamAndThangOrderByPhong_SoPhongAsc(
                        guard.currentUser().getMaNguoiDung(), (short) nam, (byte) thang)
                : chiSoRepository.findByNamAndThangOrderByPhong_KhuTro_MaKhuAscPhong_SoPhongAsc((short) nam, (byte) thang);
        return rows.stream().map(this::toChiSoDto).toList();
    }

    @Transactional
    public List<ChiSoDto> recordBatchChiSo(List<ChiSoRequest> items) {
        guard.requireStaff();
        NguoiDung actor = nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow();
        List<ChiSoDto> saved = new ArrayList<>();

        for (ChiSoRequest req : items) {
            Phong phong = phongRepository.findById(req.maPhong())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng #" + req.maPhong()));
            guard.assertCanAccessKhu(phong.getKhuTro());

            ChiSoDienNuoc entity = chiSoRepository
                    .findByPhong_MaPhongAndThangAndNam(phong.getMaPhong(), req.thang().byteValue(), req.nam().shortValue())
                    .orElse(null);

            int dienCu;
            int nuocCu;
            if (entity != null) {
                // Kiểm tra xem kỳ đó đã phát hành hóa đơn cho phòng này chưa
                LocalDate firstDay = LocalDate.of(req.nam(), req.thang(), 1);
                LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());
                for (HopDongThue hd : hopDongRepository.findActiveForPeriod(
                        firstDay, lastDay, phong.getKhuTro().getMaKhu(), null, TrangThaiHopDong.HIEU_LUC)) {
                    if (hd.getPhong().getMaPhong().equals(phong.getMaPhong())) {
                        hoaDonRepository.findByHopDong_MaHopDongAndThangAndNam(
                                hd.getMaHopDong(), req.thang().byteValue(), req.nam().shortValue())
                                .ifPresent(existingHd -> {
                                    if (existingHd.getTrangThai() == TrangThaiHoaDon.DA_PHAT_HANH) {
                                        throw new ConflictException("Phòng " + phong.getSoPhong()
                                                + " đã phát hành hóa đơn kỳ " + req.thang() + "/" + req.nam() + ", không thể sửa chỉ số.");
                                    }
                                });
                    }
                }
                dienCu = req.dienCu() != null ? req.dienCu() : entity.getDienCu();
                nuocCu = req.nuocCu() != null ? req.nuocCu() : entity.getNuocCu();
            } else {
                var prev = chiSoRepository.findTopByPhong_MaPhongOrderByNamDescThangDesc(phong.getMaPhong());
                dienCu = req.dienCu() != null ? req.dienCu() : prev.map(ChiSoDienNuoc::getDienMoi).orElse(0);
                nuocCu = req.nuocCu() != null ? req.nuocCu() : prev.map(ChiSoDienNuoc::getNuocMoi).orElse(0);
                entity = new ChiSoDienNuoc();
                entity.setPhong(phong);
                entity.setThang(req.thang().byteValue());
                entity.setNam(req.nam().shortValue());
            }

            if (req.dienMoi() < dienCu) {
                throw new BusinessException("Chỉ số điện mới phòng " + phong.getSoPhong() + " nhỏ hơn chỉ số cũ (" + dienCu + ").");
            }
            if (req.nuocMoi() < nuocCu) {
                throw new BusinessException("Chỉ số nước mới phòng " + phong.getSoPhong() + " nhỏ hơn chỉ số cũ (" + nuocCu + ").");
            }

            entity.setDienCu(dienCu);
            entity.setDienMoi(req.dienMoi());
            entity.setNuocCu(nuocCu);
            entity.setNuocMoi(req.nuocMoi());
            entity.setNgayGhi(LocalDateTime.now());
            entity.setNguoiGhi(actor);
            saved.add(toChiSoDto(chiSoRepository.save(entity)));
        }
        return saved;
    }

    // ==================== HÓA ĐƠN ====================
    public List<HoaDonDto> listInvoices() {
        List<HoaDon> rows;
        if (guard.isAdmin()) {
            rows = hoaDonRepository.findAllByOrderByNamDescThangDescMaHoaDonDesc();
        } else if (guard.isQuanLy()) {
            rows = hoaDonRepository.findByHopDong_Phong_KhuTro_QuanLy_MaNguoiDungOrderByNamDescThangDescMaHoaDonDesc(
                    guard.currentUser().getMaNguoiDung());
        } else {
            rows = hoaDonRepository.findByHopDong_CuDan_MaCuDanOrderByNamDescThangDescMaHoaDonDesc(guard.currentCuDanId());
        }
        return rows.stream().map(hd -> toHoaDonDto(hd, false)).toList();
    }

    public HoaDonDto getById(Integer id) {
        HoaDon hd = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn."));
        if (guard.isCuDan()) {
            guard.assertCanAccessCuDan(hd.getHopDong().getCuDan());
        } else {
            guard.assertCanAccessKhu(hd.getHopDong().getPhong().getKhuTro());
        }
        return toHoaDonDto(hd, true);
    }

    @Transactional
    public BatchHoaDonResultDto generateBatchInvoices(GenerateBatchHoaDonRequest req) {
        guard.requireStaff();
        NguoiDung actor = nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow();
        LocalDate firstDay = LocalDate.of(req.nam(), req.thang(), 1);
        LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());
        LocalDate ngayLap = LocalDate.now();
        LocalDate hanThanhToan = req.hanThanhToan() != null && !req.hanThanhToan().isBefore(ngayLap)
                ? req.hanThanhToan()
                : ngayLap.plusDays(10);

        List<HopDongThue> activeContracts = hopDongRepository.findActiveForPeriod(
                firstDay, lastDay, req.maKhu(), guard.scopedManagerId(), TrangThaiHopDong.HIEU_LUC);

        List<HoaDonDto> created = new ArrayList<>();
        int skipped = 0;

        for (HopDongThue hd : activeContracts) {
            if (hoaDonRepository.existsByHopDong_MaHopDongAndThangAndNam(
                    hd.getMaHopDong(), req.thang().byteValue(), req.nam().shortValue())) {
                skipped++;
                continue;
            }

            HoaDon invoice = new HoaDon();
            invoice.setHopDong(hd);
            invoice.setThang(req.thang().byteValue());
            invoice.setNam(req.nam().shortValue());
            invoice.setNgayLap(ngayLap);
            invoice.setHanThanhToan(hanThanhToan);
            invoice.setTrangThai(TrangThaiHoaDon.NHAP);
            invoice.setNguoiLap(actor);
            invoice.setTongTien(BigDecimal.ZERO);
            invoice = hoaDonRepository.save(invoice);

            List<ChiTietHoaDon> lines = new ArrayList<>();
            lines.add(buildLine(
                    invoice, null, null, LoaiKhoanThu.TIEN_PHONG,
                    "Tiền phòng " + hd.getPhong().getSoPhong() + " (" + req.thang() + "/" + req.nam() + ")",
                    BigDecimal.ONE, hd.getGiaThue()));

            ChiSoDienNuoc chiSo = chiSoRepository.findByPhong_MaPhongAndThangAndNam(
                    hd.getPhong().getMaPhong(), req.thang().byteValue(), req.nam().shortValue()).orElse(null);

            List<DangKyDichVu> activeRegs = dangKyRepository.findByHopDong_MaHopDongAndTrangThai(
                    hd.getMaHopDong(), TrangThaiDangKy.HOAT_DONG);

            for (DangKyDichVu dk : activeRegs) {
                if (dk.getNgayBatDau().isAfter(lastDay)
                        || (dk.getNgayKetThuc() != null && dk.getNgayKetThuc().isBefore(firstDay))) {
                    continue;
                }
                LoaiDichVu loai = dk.getDichVu().getLoaiDichVu();
                if (loai == LoaiDichVu.DIEN) {
                    if (chiSo == null) {
                        throw new BusinessException("Phòng " + hd.getPhong().getSoPhong()
                                + " chưa ghi chỉ số điện nước cho kỳ " + req.thang() + "/" + req.nam() + ".");
                    }
                    int kwh = chiSo.getDienMoi() - chiSo.getDienCu();
                    lines.add(buildLine(invoice, dk, chiSo, LoaiKhoanThu.DIEN,
                            dk.getDichVu().getTenDichVu() + " (" + kwh + " " + dk.getDichVu().getDonViTinh() + ")",
                            BigDecimal.valueOf(kwh), dk.getDonGiaApDung()));
                } else if (loai == LoaiDichVu.NUOC) {
                    if (chiSo == null) {
                        throw new BusinessException("Phòng " + hd.getPhong().getSoPhong()
                                + " chưa ghi chỉ số điện nước cho kỳ " + req.thang() + "/" + req.nam() + ".");
                    }
                    int m3 = chiSo.getNuocMoi() - chiSo.getNuocCu();
                    lines.add(buildLine(invoice, dk, chiSo, LoaiKhoanThu.NUOC,
                            dk.getDichVu().getTenDichVu() + " (" + m3 + " " + dk.getDichVu().getDonViTinh() + ")",
                            BigDecimal.valueOf(m3), dk.getDonGiaApDung()));
                } else {
                    lines.add(buildLine(invoice, dk, null, LoaiKhoanThu.DICH_VU,
                            dk.getDichVu().getTenDichVu(),
                            BigDecimal.valueOf(dk.getSoLuong()), dk.getDonGiaApDung()));
                }
            }

            chiTietRepository.saveAll(lines);
            BigDecimal total = lines.stream()
                    .map(l -> l.getSoLuong().multiply(l.getDonGia()).setScale(0, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            invoice.setTongTien(total);
            invoice = hoaDonRepository.save(invoice);
            created.add(toHoaDonDto(invoice, true));
        }

        return new BatchHoaDonResultDto(created.size(), skipped, created);
    }

    @Transactional
    public HoaDonDto phatHanhHoaDon(Integer id) {
        guard.requireStaff();
        HoaDon hd = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn."));
        guard.assertCanAccessKhu(hd.getHopDong().getPhong().getKhuTro());
        if (hd.getTrangThai() == TrangThaiHoaDon.DA_PHAT_HANH) {
            throw new BusinessException("Hóa đơn đã được phát hành trước đó.");
        }
        hd.setTrangThai(TrangThaiHoaDon.DA_PHAT_HANH);
        return toHoaDonDto(hoaDonRepository.save(hd), true);
    }

    // ==================== THANH TOÁN ====================
    public List<ThanhToanDto> listThanhToan() {
        guard.requireStaff();
        List<ThanhToan> rows = guard.isQuanLy()
                ? thanhToanRepository.findByHoaDon_HopDong_Phong_KhuTro_QuanLy_MaNguoiDungOrderByNgayThanhToanDesc(
                        guard.currentUser().getMaNguoiDung())
                : thanhToanRepository.findAllByOrderByNgayThanhToanDesc();
        return rows.stream().map(this::toThanhToanDto).toList();
    }

    @Transactional
    public ThanhToanDto recordPayment(Integer maHoaDon, ThanhToanRequest req) {
        guard.requireStaff();
        HoaDon hd = hoaDonRepository.findById(maHoaDon)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn."));
        guard.assertCanAccessKhu(hd.getHopDong().getPhong().getKhuTro());

        if (hd.getTrangThai() != TrangThaiHoaDon.DA_PHAT_HANH) {
            throw new BusinessException("Chỉ được thu tiền đối với hóa đơn Đã phát hành.");
        }

        BigDecimal daThu = thanhToanRepository.sumPaidByHoaDon(maHoaDon);
        BigDecimal conNo = hd.getTongTien().subtract(daThu);
        if (conNo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Hóa đơn này đã thanh toán đủ.");
        }
        if (req.soTien().compareTo(conNo) > 0) {
            throw new BusinessException("Số tiền thu vượt quá công nợ còn lại (" + conNo + ").");
        }

        NguoiDung nguoiThu = nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow();
        ThanhToan tt = new ThanhToan();
        tt.setHoaDon(hd);
        tt.setNguoiThu(nguoiThu);
        tt.setMaBienLai("BL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
                + "-" + ThreadLocalRandom.current().nextInt(100, 999));
        tt.setSoTien(req.soTien());
        tt.setPhuongThuc(req.phuongThuc());
        tt.setNgayThanhToan(LocalDateTime.now());
        tt.setGhiChu(req.ghiChu());

        return toThanhToanDto(thanhToanRepository.save(tt));
    }

    private ChiTietHoaDon buildLine(
            HoaDon hd,
            DangKyDichVu dk,
            ChiSoDienNuoc cs,
            LoaiKhoanThu loai,
            String ten,
            BigDecimal sl,
            BigDecimal dg) {
        ChiTietHoaDon line = new ChiTietHoaDon();
        line.setHoaDon(hd);
        line.setDangKyDichVu(dk);
        line.setChiSoDienNuoc(cs);
        line.setLoaiKhoan(loai);
        line.setTenKhoan(ten);
        line.setSoLuong(sl);
        line.setDonGia(dg);
        return line;
    }

    private ChiSoDto toChiSoDto(ChiSoDienNuoc c) {
        return new ChiSoDto(
                c.getMaChiSo(),
                c.getPhong().getMaPhong(),
                c.getPhong().getSoPhong(),
                c.getPhong().getKhuTro().getTenKhu(),
                c.getThang().intValue(),
                c.getNam().intValue(),
                c.getDienCu(),
                c.getDienMoi(),
                c.getDienMoi() - c.getDienCu(),
                c.getNuocCu(),
                c.getNuocMoi(),
                c.getNuocMoi() - c.getNuocCu(),
                c.getNgayGhi(),
                c.getNguoiGhi().getHoTen()
        );
    }

    private HoaDonDto toHoaDonDto(HoaDon h, boolean includeChildren) {
        BigDecimal daThu = thanhToanRepository.sumPaidByHoaDon(h.getMaHoaDon());
        BigDecimal conNo = h.getTongTien().subtract(daThu).max(BigDecimal.ZERO);
        List<ChiTietHoaDonDto> lines = includeChildren
                ? chiTietRepository.findByHoaDon_MaHoaDonOrderByMaChiTietAsc(h.getMaHoaDon()).stream()
                        .map(l -> new ChiTietHoaDonDto(
                                l.getMaChiTiet(),
                                l.getLoaiKhoan().getDbValue(),
                                l.getTenKhoan(),
                                l.getSoLuong(),
                                l.getDonGia(),
                                l.getThanhTien() != null
                                        ? l.getThanhTien()
                                        : l.getSoLuong().multiply(l.getDonGia()).setScale(0, RoundingMode.HALF_UP)))
                        .toList()
                : List.of();
        List<ThanhToanDto> payments = includeChildren
                ? thanhToanRepository.findByHoaDon_MaHoaDonOrderByNgayThanhToanAsc(h.getMaHoaDon()).stream()
                        .map(this::toThanhToanDto).toList()
                : List.of();

        return new HoaDonDto(
                h.getMaHoaDon(),
                h.getHopDong().getMaHopDong(),
                h.getHopDong().getSoHopDong(),
                h.getHopDong().getPhong().getSoPhong(),
                h.getHopDong().getPhong().getKhuTro().getTenKhu(),
                h.getHopDong().getCuDan().getHoTen(),
                h.getThang().intValue(),
                h.getNam().intValue(),
                h.getNgayLap(),
                h.getHanThanhToan(),
                h.getTongTien(),
                daThu,
                conNo,
                h.getTrangThai().getDbValue(),
                lines,
                payments
        );
    }

    private ThanhToanDto toThanhToanDto(ThanhToan t) {
        return new ThanhToanDto(
                t.getMaThanhToan(),
                t.getHoaDon().getMaHoaDon(),
                t.getMaBienLai(),
                t.getSoTien(),
                t.getPhuongThuc().getDbValue(),
                t.getNgayThanhToan(),
                t.getNguoiThu().getHoTen(),
                t.getGhiChu()
        );
    }
}
