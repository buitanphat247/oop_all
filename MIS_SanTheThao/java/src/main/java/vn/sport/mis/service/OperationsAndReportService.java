package vn.sport.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.OperationsDtos.*;
import vn.sport.mis.entity.*;
import vn.sport.mis.entity.enums.*;
import vn.sport.mis.exception.BusinessException;
import vn.sport.mis.exception.ResourceNotFoundException;
import vn.sport.mis.repository.*;
import vn.sport.mis.security.DataScopeGuard;
import vn.sport.mis.security.UserPrincipal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OperationsAndReportService {
    private final BaoTriSanRepository baoTriRepository;
    private final ThongBaoRepository thongBaoRepository;
    private final SanTheThaoRepository sanRepository;
    private final DungCuRepository dungCuRepository;
    private final CumSanRepository cumSanRepository;
    private final KhachHangRepository khachHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final BaoCaoRepository baoCaoRepository;
    private final DataScopeGuard guard;

    public OperationsAndReportService(BaoTriSanRepository baoTriRepository,
                                      ThongBaoRepository thongBaoRepository,
                                      SanTheThaoRepository sanRepository,
                                      DungCuRepository dungCuRepository,
                                      CumSanRepository cumSanRepository,
                                      KhachHangRepository khachHangRepository,
                                      NguoiDungRepository nguoiDungRepository,
                                      BaoCaoRepository baoCaoRepository,
                                      DataScopeGuard guard) {
        this.baoTriRepository = baoTriRepository;
        this.thongBaoRepository = thongBaoRepository;
        this.sanRepository = sanRepository;
        this.dungCuRepository = dungCuRepository;
        this.cumSanRepository = cumSanRepository;
        this.khachHangRepository = khachHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.baoCaoRepository = baoCaoRepository;
        this.guard = guard;
    }

    public List<BaoTriDto> listBaoTri() {
        guard.requireStaff();
        UserPrincipal user = guard.currentUser();
        Integer managerId = user.getRole() == TenVaiTro.QUAN_LY ? user.getMaNguoiDung() : null;
        return baoTriRepository.findAllScoped(managerId).stream().map(this::toBaoTriDto).toList();
    }

    @Transactional
    public BaoTriDto createBaoTri(BaoTriRequest req) {
        guard.requireStaff();
        boolean hasSan = req.maSan() != null;
        boolean hasDc = req.maDungCu() != null;
        if (hasSan == hasDc)
            throw new BusinessException("Phiếu bảo trì phải gắn với đúng 1 sân HOẶC 1 dụng cụ.");

        BaoTriSan bt = new BaoTriSan();
        if (hasSan) {
            SanTheThao san = sanRepository.findById(req.maSan())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân."));
            guard.assertCanAccessCum(san.getCumSan());
            bt.setSanTheThao(san);
        } else {
            DungCu dc = dungCuRepository.findById(req.maDungCu())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dụng cụ."));
            guard.assertCanAccessCum(dc.getCumSan());
            bt.setDungCu(dc);
        }

        NguoiDung reporter = nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow();
        bt.setNguoiBao(reporter);
        bt.setTieuDe(req.tieuDe().trim());
        bt.setMoTa(req.moTa().trim());
        bt.setMucUuTien(req.mucUuTien() != null ? req.mucUuTien() : MucUuTienBaoTri.VUA);
        bt.setTrangThai(TrangThaiBaoTri.MOI);
        return toBaoTriDto(baoTriRepository.save(bt));
    }

    @Transactional
    public BaoTriDto processBaoTri(Integer id, XuLyBaoTriRequest req) {
        guard.requireStaff();
        BaoTriSan bt = baoTriRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu bảo trì."));
        CumSan cum = bt.getSanTheThao() != null ? bt.getSanTheThao().getCumSan() : bt.getDungCu().getCumSan();
        guard.assertCanAccessCum(cum);

        if (req.maNguoiXuLy() != null) {
            NguoiDung assignee = nguoiDungRepository.findById(req.maNguoiXuLy())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân sự xử lý."));
            bt.setNguoiXuLy(assignee);
        } else if (bt.getNguoiXuLy() == null) {
            bt.setNguoiXuLy(nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow());
        }

        bt.setTrangThai(req.trangThai());
        if (req.chiPhi() != null)
            bt.setChiPhi(req.chiPhi());
        if (req.trangThai() == TrangThaiBaoTri.HOAN_TAT)
            bt.setNgayHoanTat(LocalDateTime.now());
        return toBaoTriDto(baoTriRepository.save(bt));
    }

    public List<ThongBaoDto> listThongBaoHieuLuc(LocalDate ngay) {
        LocalDate base = ngay != null ? ngay : LocalDate.now();
        return thongBaoRepository.findActiveInWindow(base, base.plusDays(6))
                .stream().map(this::toThongBaoDto).toList();
    }

    @Transactional
    public ThongBaoDto createThongBao(ThongBaoRequest req) {
        guard.requireStaff();
        UserPrincipal actor = guard.currentUser();
        if (req.ngayKetThuc().isBefore(req.ngayBatDau()))
            throw new BusinessException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");

        ThongBao tb = new ThongBao();
        switch (req.doiTuong()) {
            case TAT_CA -> {
                guard.requireAdmin();
                if (req.maCum() != null || req.maKhachHang() != null)
                    throw new BusinessException("Thông báo TatCa không được gắn MaCum hoặc MaKhachHang.");
            }
            case CUM_SAN -> {
                if (req.maCum() == null || req.maKhachHang() != null)
                    throw new BusinessException("Thông báo CumSan bắt buộc có MaCum và không có MaKhachHang.");
                CumSan cum = cumSanRepository.findById(req.maCum())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cụm sân."));
                guard.assertCanAccessCum(cum);
                tb.setCumSan(cum);
            }
            case KHACH_HANG -> {
                if (req.maKhachHang() == null || req.maCum() != null)
                    throw new BusinessException("Thông báo KhachHang bắt buộc có MaKhachHang và không có MaCum.");
                KhachHang kh = khachHangRepository.findById(req.maKhachHang())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
                tb.setKhachHang(kh);
            }
        }

        tb.setNguoiDang(nguoiDungRepository.findById(actor.getMaNguoiDung()).orElseThrow());
        tb.setTieuDe(req.tieuDe().trim());
        tb.setNoiDung(req.noiDung().trim());
        tb.setDoiTuong(req.doiTuong());
        tb.setNgayBatDau(req.ngayBatDau());
        tb.setNgayKetThuc(req.ngayKetThuc());
        tb.setTrangThai(req.trangThai() != null ? req.trangThai() : TrangThaiThongBao.DA_DANG);
        return toThongBaoDto(thongBaoRepository.save(tb));
    }

    public Map<String, Object> getDashboard(int nam, int thang) {
        guard.requireStaff();
        Integer managerId = scopedManagerId();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("cumSanStats", baoCaoRepository.thongKeSanTheoCum(managerId));
        res.put("tongHopThang", baoCaoRepository.tongHopThang(nam, thang, managerId));
        res.put("doanhThu12Thang", baoCaoRepository.doanhThu12Thang(nam, managerId));
        res.put("hoaDonQuaHan", baoCaoRepository.hoaDonConNo(LocalDate.now(), true, managerId));
        res.put("coCauKhoanThu", baoCaoRepository.coCauKhoanThu(nam, managerId));
        return res;
    }

    public List<Map<String, Object>> getDoanhThu12Thang(int nam) {
        guard.requireStaff();
        return baoCaoRepository.doanhThu12Thang(nam, scopedManagerId());
    }

    public List<Map<String, Object>> getCongNo(boolean quaHan) {
        guard.requireStaff();
        return baoCaoRepository.hoaDonConNo(LocalDate.now(), quaHan, scopedManagerId());
    }

    private Integer scopedManagerId() {
        UserPrincipal u = guard.currentUser();
        return u.getRole() == TenVaiTro.QUAN_LY ? u.getMaNguoiDung() : null;
    }

    private BaoTriDto toBaoTriDto(BaoTriSan b) {
        CumSan cum = b.getSanTheThao() != null ? b.getSanTheThao().getCumSan() : b.getDungCu().getCumSan();
        String target = b.getSanTheThao() != null ? b.getSanTheThao().getMaSoSan() : b.getDungCu().getTenDungCu();
        return new BaoTriDto(
                b.getMaBaoTri(),
                b.getSanTheThao() != null ? b.getSanTheThao().getMaSan() : null,
                b.getDungCu() != null ? b.getDungCu().getMaDungCu() : null,
                target, cum.getTenCum(), b.getTieuDe(), b.getMoTa(),
                b.getMucUuTien().getLevel(), b.getMucUuTien().getLabel(),
                b.getTrangThai().getDbValue(), b.getNguoiBao().getHoTen(),
                b.getNguoiXuLy() != null ? b.getNguoiXuLy().getHoTen() : null,
                b.getNgayBao(), b.getNgayHoanTat(), b.getChiPhi() != null ? b.getChiPhi() : BigDecimal.ZERO);
    }

    private ThongBaoDto toThongBaoDto(ThongBao t) {
        return new ThongBaoDto(
                t.getMaThongBao(), t.getTieuDe(), t.getNoiDung(), t.getDoiTuong().getDbValue(),
                t.getCumSan() != null ? t.getCumSan().getMaCum() : null,
                t.getKhachHang() != null ? t.getKhachHang().getMaKhachHang() : null,
                t.getNgayBatDau(), t.getNgayKetThuc(), t.getTrangThai().getDbValue(),
                t.getNguoiDang().getHoTen());
    }
}
