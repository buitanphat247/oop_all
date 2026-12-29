package vn.nhatro.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.dto.OperationsDtos.*;
import vn.nhatro.mis.entity.*;
import vn.nhatro.mis.entity.enums.*;
import vn.nhatro.mis.exception.BusinessException;
import vn.nhatro.mis.exception.ForbiddenException;
import vn.nhatro.mis.exception.ResourceNotFoundException;
import vn.nhatro.mis.repository.*;
import vn.nhatro.mis.security.DataScopeGuard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SuCoThongBaoReportService {
    private final SuCoBaoTriRepository suCoRepository;
    private final ThongBaoRepository thongBaoRepository;
    private final PhongRepository phongRepository;
    private final KhuTroRepository khuTroRepository;
    private final CuDanRepository cuDanRepository;
    private final HopDongThueRepository hopDongRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final BaoCaoRepository baoCaoRepository;
    private final DataScopeGuard guard;

    public SuCoThongBaoReportService(
            SuCoBaoTriRepository suCoRepository,
            ThongBaoRepository thongBaoRepository,
            PhongRepository phongRepository,
            KhuTroRepository khuTroRepository,
            CuDanRepository cuDanRepository,
            HopDongThueRepository hopDongRepository,
            NguoiDungRepository nguoiDungRepository,
            BaoCaoRepository baoCaoRepository,
            DataScopeGuard guard) {
        this.suCoRepository = suCoRepository;
        this.thongBaoRepository = thongBaoRepository;
        this.phongRepository = phongRepository;
        this.khuTroRepository = khuTroRepository;
        this.cuDanRepository = cuDanRepository;
        this.hopDongRepository = hopDongRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.baoCaoRepository = baoCaoRepository;
        this.guard = guard;
    }

    // ==================== SỰ CỐ BẢO TRÌ ====================
    public List<SuCoDto> listSuCo() {
        List<SuCoBaoTri> rows;
        if (guard.isAdmin()) {
            rows = suCoRepository.findAllByOrderByMucUuTienDescNgayBaoAsc();
        } else if (guard.isQuanLy()) {
            rows = suCoRepository.findByPhong_KhuTro_QuanLy_MaNguoiDungOrderByMucUuTienDescNgayBaoAsc(
                    guard.currentUser().getMaNguoiDung());
        } else {
            rows = suCoRepository.findByCuDan_MaCuDanOrderByNgayBaoDesc(guard.currentCuDanId());
        }
        return rows.stream().map(this::toSuCoDto).toList();
    }

    @Transactional
    public SuCoDto createSuCo(SuCoRequest req) {
        Phong phong = phongRepository.findById(req.maPhong())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng."));
        CuDan reporter = null;

        if (guard.isCuDan()) {
            Integer cdId = guard.currentCuDanId();
            reporter = cuDanRepository.findById(cdId).orElseThrow();
            boolean hasActiveRoom = hopDongRepository.findByCuDan_MaCuDanOrderByNgayLapDesc(cdId).stream()
                    .anyMatch(h -> h.getTrangThai() == TrangThaiHopDong.HIEU_LUC
                            && h.getPhong().getMaPhong().equals(phong.getMaPhong()));
            if (!hasActiveRoom) {
                throw new ForbiddenException("Cư dân chỉ được báo sự cố cho phòng đang thuê hợp lệ.");
            }
        } else {
            guard.assertCanAccessKhu(phong.getKhuTro());
            if (req.maCuDan() != null) {
                reporter = cuDanRepository.findById(req.maCuDan())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân."));
            }
        }

        SuCoBaoTri sc = new SuCoBaoTri();
        sc.setPhong(phong);
        sc.setCuDan(reporter);
        sc.setTieuDe(req.tieuDe().trim());
        sc.setMoTa(req.moTa().trim());
        sc.setMucUuTien(req.mucUuTien() != null ? req.mucUuTien() : MucUuTienSuCo.VUA);
        sc.setTrangThai(TrangThaiSuCo.MOI);
        return toSuCoDto(suCoRepository.save(sc));
    }

    @Transactional
    public SuCoDto processSuCo(Integer id, XuLySuCoRequest req) {
        guard.requireStaff();
        SuCoBaoTri sc = suCoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu sự cố."));
        guard.assertCanAccessKhu(sc.getPhong().getKhuTro());

        if (req.maNguoiXuLy() != null) {
            NguoiDung assignee = nguoiDungRepository.findById(req.maNguoiXuLy())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân sự xử lý."));
            sc.setNguoiXuLy(assignee);
        } else if (sc.getNguoiXuLy() == null) {
            sc.setNguoiXuLy(nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow());
        }

        sc.setTrangThai(req.trangThai());
        if (req.chiPhi() != null) {
            sc.setChiPhi(req.chiPhi());
        }
        if (req.trangThai() == TrangThaiSuCo.HOAN_TAT) {
            sc.setNgayHoanTat(LocalDateTime.now());
        }
        return toSuCoDto(suCoRepository.save(sc));
    }

    // ==================== THÔNG BÁO ====================
    public List<ThongBaoDto> listThongBaoHieuLuc(LocalDate ngay) {
        LocalDate base = ngay != null ? ngay : LocalDate.now();
        return thongBaoRepository.findActiveInWindow(base, base.plusDays(6))
                .stream().map(this::toThongBaoDto).toList();
    }

    @Transactional
    public ThongBaoDto createThongBao(ThongBaoRequest req) {
        guard.requireStaff();
        if (req.ngayKetThuc().isBefore(req.ngayBatDau())) {
            throw new BusinessException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
        }

        ThongBao tb = new ThongBao();
        switch (req.doiTuong()) {
            case TAT_CA -> {
                guard.requireAdmin();
                if (req.maKhu() != null || req.maPhong() != null) {
                    throw new BusinessException("Thông báo TatCa không được gắn MaKhu hoặc MaPhong.");
                }
            }
            case KHU_TRO -> {
                if (req.maKhu() == null || req.maPhong() != null) {
                    throw new BusinessException("Thông báo KhuTro bắt buộc có MaKhu và không có MaPhong.");
                }
                KhuTro khu = khuTroRepository.findById(req.maKhu())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu trọ."));
                guard.assertCanAccessKhu(khu);
                tb.setKhuTro(khu);
            }
            case PHONG -> {
                if (req.maPhong() == null || req.maKhu() != null) {
                    throw new BusinessException("Thông báo Phong bắt buộc có MaPhong và không có MaKhu.");
                }
                Phong phong = phongRepository.findById(req.maPhong())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng."));
                guard.assertCanAccessKhu(phong.getKhuTro());
                tb.setPhong(phong);
            }
        }

        tb.setNguoiDang(nguoiDungRepository.findById(guard.currentUser().getMaNguoiDung()).orElseThrow());
        tb.setTieuDe(req.tieuDe().trim());
        tb.setNoiDung(req.noiDung().trim());
        tb.setDoiTuong(req.doiTuong());
        tb.setNgayBatDau(req.ngayBatDau());
        tb.setNgayKetThuc(req.ngayKetThuc());
        tb.setTrangThai(req.trangThai() != null ? req.trangThai() : TrangThaiThongBao.DA_DANG);
        return toThongBaoDto(thongBaoRepository.save(tb));
    }

    // ==================== BÁO CÁO MIS ====================
    public Map<String, Object> getDashboard(int nam, int thang) {
        guard.requireStaff();
        Integer managerId = guard.scopedManagerId();
        LocalDate today = LocalDate.now();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("khuTroStats", baoCaoRepository.thongKeLapDayTheoKhu(today, managerId));
        res.put("tongHopThang", baoCaoRepository.tongHopThang(nam, thang, managerId));
        res.put("doanhThu12Thang", baoCaoRepository.doanhThu12Thang(nam, managerId));
        res.put("hopDongSapHetHan", baoCaoRepository.hopDongSapHetHan(today, managerId));
        res.put("hoaDonQuaHan", baoCaoRepository.hoaDonConNo(today, true, managerId));
        return res;
    }

    public List<Map<String, Object>> getDoanhThu12Thang(int nam) {
        guard.requireStaff();
        return baoCaoRepository.doanhThu12Thang(nam, guard.scopedManagerId());
    }

    public List<Map<String, Object>> getCongNo(boolean quaHan) {
        guard.requireStaff();
        return baoCaoRepository.hoaDonConNo(LocalDate.now(), quaHan, guard.scopedManagerId());
    }

    public Map<String, Object> getTongHopThang(int nam, int thang) {
        guard.requireStaff();
        return baoCaoRepository.tongHopThang(nam, thang, guard.scopedManagerId());
    }

    private SuCoDto toSuCoDto(SuCoBaoTri s) {
        return new SuCoDto(
                s.getMaSuCo(),
                s.getPhong().getMaPhong(),
                s.getPhong().getSoPhong(),
                s.getPhong().getKhuTro().getTenKhu(),
                s.getCuDan() != null ? s.getCuDan().getMaCuDan() : null,
                s.getCuDan() != null ? s.getCuDan().getHoTen() : null,
                s.getTieuDe(),
                s.getMoTa(),
                s.getMucUuTien().getLevel(),
                s.getMucUuTien().getLabel(),
                s.getTrangThai().getDbValue(),
                s.getNguoiXuLy() != null ? s.getNguoiXuLy().getHoTen() : null,
                s.getNgayBao(),
                s.getNgayHoanTat(),
                s.getChiPhi()
        );
    }

    private ThongBaoDto toThongBaoDto(ThongBao t) {
        return new ThongBaoDto(
                t.getMaThongBao(),
                t.getTieuDe(),
                t.getNoiDung(),
                t.getDoiTuong().getDbValue(),
                t.getKhuTro() != null ? t.getKhuTro().getMaKhu() : null,
                t.getPhong() != null ? t.getPhong().getMaPhong() : null,
                t.getNgayBatDau(),
                t.getNgayKetThuc(),
                t.getTrangThai().getDbValue(),
                t.getNguoiDang().getHoTen()
        );
    }
}
