package vn.nhatro.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.dto.PropertyDtos.*;
import vn.nhatro.mis.entity.CuDan;
import vn.nhatro.mis.entity.KhuTro;
import vn.nhatro.mis.entity.NguoiDung;
import vn.nhatro.mis.entity.Phong;
import vn.nhatro.mis.entity.enums.TenVaiTro;
import vn.nhatro.mis.entity.enums.TrangThaiHopDong;
import vn.nhatro.mis.entity.enums.TrangThaiPhong;
import vn.nhatro.mis.exception.BusinessException;
import vn.nhatro.mis.exception.ConflictException;
import vn.nhatro.mis.exception.ResourceNotFoundException;
import vn.nhatro.mis.repository.CuDanRepository;
import vn.nhatro.mis.repository.KhuTroRepository;
import vn.nhatro.mis.repository.NguoiDungRepository;
import vn.nhatro.mis.repository.PhongRepository;
import vn.nhatro.mis.security.DataScopeGuard;

import java.time.LocalDate;
import java.util.List;

@Service
public class PropertyService {
    private final KhuTroRepository khuTroRepository;
    private final PhongRepository phongRepository;
    private final CuDanRepository cuDanRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DataScopeGuard guard;

    public PropertyService(
            KhuTroRepository khuTroRepository,
            PhongRepository phongRepository,
            CuDanRepository cuDanRepository,
            NguoiDungRepository nguoiDungRepository,
            DataScopeGuard guard) {
        this.khuTroRepository = khuTroRepository;
        this.phongRepository = phongRepository;
        this.cuDanRepository = cuDanRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.guard = guard;
    }

    // ==================== KHU TRỌ ====================
    public List<KhuTroDto> listKhuTro() {
        List<KhuTro> rows = guard.isQuanLy()
                ? khuTroRepository.findByQuanLy_MaNguoiDung(guard.currentUser().getMaNguoiDung())
                : khuTroRepository.findAll();
        return rows.stream().map(this::toKhuDto).toList();
    }

    @Transactional
    public KhuTroDto createKhuTro(KhuTroRequest req) {
        guard.requireAdmin();
        String ten = req.tenKhu().trim();
        if (khuTroRepository.existsByTenKhu(ten)) {
            throw new ConflictException("Tên khu trọ đã tồn tại: " + ten);
        }
        NguoiDung ql = resolveManager(req.maQuanLy());
        KhuTro khu = new KhuTro();
        khu.setTenKhu(ten);
        khu.setDiaChi(req.diaChi().trim());
        khu.setQuanLy(ql);
        khu.setSoDienThoai(req.soDienThoai());
        khu.setTrangThai(req.trangThai() != null ? req.trangThai() : Boolean.TRUE);
        return toKhuDto(khuTroRepository.save(khu));
    }

    @Transactional
    public KhuTroDto updateKhuTro(Integer id, KhuTroRequest req) {
        guard.requireAdmin();
        KhuTro khu = khuTroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu trọ."));
        NguoiDung ql = resolveManager(req.maQuanLy());
        khu.setTenKhu(req.tenKhu().trim());
        khu.setDiaChi(req.diaChi().trim());
        khu.setQuanLy(ql);
        khu.setSoDienThoai(req.soDienThoai());
        if (req.trangThai() != null) {
            khu.setTrangThai(req.trangThai());
        }
        return toKhuDto(khuTroRepository.save(khu));
    }

    private NguoiDung resolveManager(Integer maQuanLy) {
        NguoiDung ql = nguoiDungRepository.findById(maQuanLy)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản quản lý."));
        if (ql.getVaiTro().getTenVaiTro() == TenVaiTro.CU_DAN || !Boolean.TRUE.equals(ql.getTrangThai())) {
            throw new BusinessException("Người quản lý khu trọ phải là Admin hoặc QuanLy đang hoạt động.");
        }
        return ql;
    }

    // ==================== PHÒNG ====================
    public List<PhongDto> listPhong(Integer maKhu) {
        List<Phong> rows;
        if (maKhu != null) {
            KhuTro khu = khuTroRepository.findById(maKhu)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu trọ."));
            if (guard.isQuanLy()) {
                guard.assertCanAccessKhu(khu);
            }
            rows = phongRepository.findByKhuTro_MaKhuOrderBySoPhongAsc(maKhu);
        } else if (guard.isQuanLy()) {
            rows = phongRepository.findByKhuTro_QuanLy_MaNguoiDungOrderByKhuTro_MaKhuAscSoPhongAsc(
                    guard.currentUser().getMaNguoiDung());
        } else {
            rows = phongRepository.findAll();
        }
        return rows.stream().map(this::toPhongDto).toList();
    }

    public List<PhongDto> findAvailableRooms(Integer maKhu, LocalDate tuNgay, LocalDate denNgay) {
        LocalDate start = tuNgay != null ? tuNgay : LocalDate.now();
        LocalDate end = denNgay != null ? denNgay : start;
        if (end.isBefore(start)) {
            throw new BusinessException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
        }
        Integer scopedManager = guard.scopedManagerId();
        return phongRepository.findAvailableRooms(
                        maKhu, scopedManager, start, end, TrangThaiPhong.SAN_SANG, TrangThaiHopDong.HIEU_LUC)
                .stream().map(this::toPhongDto).toList();
    }

    @Transactional
    public PhongDto createPhong(PhongRequest req) {
        guard.requireStaff();
        KhuTro khu = khuTroRepository.findById(req.maKhu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khu trọ."));
        guard.assertCanAccessKhu(khu);
        String soPhong = req.soPhong().trim();
        if (phongRepository.existsByKhuTro_MaKhuAndSoPhong(req.maKhu(), soPhong)) {
            throw new ConflictException("Số phòng đã tồn tại trong khu trọ này: " + soPhong);
        }
        Phong p = new Phong();
        p.setKhuTro(khu);
        p.setSoPhong(soPhong);
        p.setDienTich(req.dienTich());
        p.setGiaPhong(req.giaPhong());
        p.setSucChua(req.sucChua());
        p.setTrangThai(req.trangThai() != null ? req.trangThai() : TrangThaiPhong.SAN_SANG);
        p.setMoTa(req.moTa());
        return toPhongDto(phongRepository.save(p));
    }

    @Transactional
    public PhongDto updatePhong(Integer id, PhongRequest req) {
        guard.requireStaff();
        Phong p = phongRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng."));
        guard.assertCanAccessKhu(p.getKhuTro());
        p.setSoPhong(req.soPhong().trim());
        p.setDienTich(req.dienTich());
        p.setGiaPhong(req.giaPhong());
        p.setSucChua(req.sucChua());
        if (req.trangThai() != null) {
            p.setTrangThai(req.trangThai());
        }
        p.setMoTa(req.moTa());
        return toPhongDto(phongRepository.save(p));
    }

    // ==================== CƯ DÂN ====================
    public List<CuDanDto> searchCuDan(String keyword) {
        if (guard.isCuDan()) {
            CuDan own = cuDanRepository.findById(guard.currentCuDanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ cư dân."));
            return List.of(toCuDanDto(own, false));
        }
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return cuDanRepository.search(kw).stream().map(c -> toCuDanDto(c, true)).toList();
    }

    @Transactional
    public CuDanDto createCuDan(CuDanRequest req) {
        guard.requireStaff();
        String cccd = req.cccd().trim();
        if (!cccd.matches("\\d{12}")) {
            throw new BusinessException("CCCD phải gồm đúng 12 chữ số.");
        }
        if (cuDanRepository.existsByCccd(cccd)) {
            throw new ConflictException("Số CCCD đã tồn tại trong hệ thống.");
        }

        CuDan cd = new CuDan();
        cd.setHoTen(req.hoTen().trim());
        cd.setCccd(cccd);
        cd.setNgaySinh(req.ngaySinh());
        cd.setGioiTinh(req.gioiTinh());
        cd.setSoDienThoai(req.soDienThoai().trim());
        cd.setDiaChiThuongTru(req.diaChiThuongTru());
        cd.setTrangThai(req.trangThai() != null ? req.trangThai() : Boolean.TRUE);
        if (req.maNguoiDung() != null) {
            attachAccount(cd, req.maNguoiDung());
        }
        return toCuDanDto(cuDanRepository.save(cd), false);
    }

    @Transactional
    public CuDanDto linkAccount(Integer maCuDan, Integer maNguoiDung) {
        guard.requireAdmin();
        CuDan cd = cuDanRepository.findById(maCuDan)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân."));
        attachAccount(cd, maNguoiDung);
        return toCuDanDto(cuDanRepository.save(cd), false);
    }

    @Transactional
    public CuDanDto updateCuDan(Integer id, CuDanRequest req) {
        guard.requireStaff();
        CuDan cd = cuDanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân."));
        cd.setHoTen(req.hoTen().trim());
        cd.setNgaySinh(req.ngaySinh());
        cd.setGioiTinh(req.gioiTinh());
        cd.setSoDienThoai(req.soDienThoai().trim());
        cd.setDiaChiThuongTru(req.diaChiThuongTru());
        if (req.trangThai() != null) cd.setTrangThai(req.trangThai());
        return toCuDanDto(cuDanRepository.save(cd), false);
    }

    @Transactional
    public void deleteKhuTro(Integer id) {
        guard.requireAdmin();
        if (!khuTroRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy khu trọ.");
        khuTroRepository.deleteById(id);
        khuTroRepository.flush();
    }

    @Transactional
    public void deletePhong(Integer id) {
        guard.requireStaff();
        Phong p = phongRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng."));
        guard.assertCanAccessKhu(p.getKhuTro());
        phongRepository.delete(p);
        phongRepository.flush();
    }

    @Transactional
    public void deleteCuDan(Integer id) {
        guard.requireStaff();
        if (!cuDanRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy cư dân.");
        cuDanRepository.deleteById(id);
        cuDanRepository.flush();
    }

    private void attachAccount(CuDan cd, Integer maNguoiDung) {
        NguoiDung user = nguoiDungRepository.findById(maNguoiDung)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        if (user.getVaiTro().getTenVaiTro() != TenVaiTro.CU_DAN) {
            throw new BusinessException("Tài khoản liên kết phải thuộc vai trò CuDan.");
        }
        cuDanRepository.findByNguoiDung_MaNguoiDung(maNguoiDung).ifPresent(existing -> {
            if (!existing.getMaCuDan().equals(cd.getMaCuDan())) {
                throw new ConflictException("Tài khoản này đã gắn cho cư dân khác.");
            }
        });
        cd.setNguoiDung(user);
    }

    private KhuTroDto toKhuDto(KhuTro k) {
        return new KhuTroDto(
                k.getMaKhu(),
                k.getTenKhu(),
                k.getDiaChi(),
                k.getQuanLy().getMaNguoiDung(),
                k.getQuanLy().getHoTen(),
                k.getSoDienThoai(),
                k.getTrangThai(),
                k.getNgayTao()
        );
    }

    private PhongDto toPhongDto(Phong p) {
        return new PhongDto(
                p.getMaPhong(),
                p.getKhuTro().getMaKhu(),
                p.getKhuTro().getTenKhu(),
                p.getSoPhong(),
                p.getDienTich(),
                p.getGiaPhong(),
                p.getSucChua(),
                p.getTrangThai().getDbValue(),
                p.getMoTa()
        );
    }

    private CuDanDto toCuDanDto(CuDan c, boolean maskPii) {
        String cccd = maskPii && c.getCccd() != null && c.getCccd().length() == 12
                ? c.getCccd().substring(0, 4) + "****" + c.getCccd().substring(8)
                : c.getCccd();
        return new CuDanDto(
                c.getMaCuDan(),
                c.getNguoiDung() != null ? c.getNguoiDung().getMaNguoiDung() : null,
                c.getHoTen(),
                cccd,
                c.getNgaySinh(),
                c.getGioiTinh().getDbValue(),
                c.getSoDienThoai(),
                c.getDiaChiThuongTru(),
                c.getTrangThai(),
                c.getNgayTao()
        );
    }
}
