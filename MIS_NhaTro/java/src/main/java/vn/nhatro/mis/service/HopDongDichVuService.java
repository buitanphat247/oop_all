package vn.nhatro.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.dto.ContractServiceDtos.*;
import vn.nhatro.mis.entity.*;
import vn.nhatro.mis.entity.enums.TrangThaiDangKy;
import vn.nhatro.mis.entity.enums.TrangThaiHopDong;
import vn.nhatro.mis.entity.enums.TrangThaiPhong;
import vn.nhatro.mis.exception.BusinessException;
import vn.nhatro.mis.exception.ConflictException;
import vn.nhatro.mis.exception.ResourceNotFoundException;
import vn.nhatro.mis.repository.*;
import vn.nhatro.mis.security.DataScopeGuard;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class HopDongDichVuService {
    private final HopDongThueRepository hopDongRepository;
    private final PhongRepository phongRepository;
    private final CuDanRepository cuDanRepository;
    private final DichVuRepository dichVuRepository;
    private final DangKyDichVuRepository dangKyRepository;
    private final DataScopeGuard guard;

    public HopDongDichVuService(
            HopDongThueRepository hopDongRepository,
            PhongRepository phongRepository,
            CuDanRepository cuDanRepository,
            DichVuRepository dichVuRepository,
            DangKyDichVuRepository dangKyRepository,
            DataScopeGuard guard) {
        this.hopDongRepository = hopDongRepository;
        this.phongRepository = phongRepository;
        this.cuDanRepository = cuDanRepository;
        this.dichVuRepository = dichVuRepository;
        this.dangKyRepository = dangKyRepository;
        this.guard = guard;
    }

    // ==================== HỢP ĐỒNG THUÊ ====================
    public List<HopDongDto> listHopDong() {
        List<HopDongThue> rows;
        if (guard.isAdmin()) {
            rows = hopDongRepository.findAll();
        } else if (guard.isQuanLy()) {
            rows = hopDongRepository.findByPhong_KhuTro_QuanLy_MaNguoiDungOrderByNgayLapDesc(
                    guard.currentUser().getMaNguoiDung());
        } else {
            rows = hopDongRepository.findByCuDan_MaCuDanOrderByNgayLapDesc(guard.currentCuDanId());
        }
        return rows.stream().map(this::toHopDongDto).toList();
    }

    @Transactional
    public HopDongDto createHopDong(HopDongRequest req) {
        guard.requireStaff();
        if (req.ngayKetThuc().isBefore(req.ngayBatDau())) {
            throw new BusinessException("Ngày kết thúc hợp đồng phải lớn hơn hoặc bằng ngày bắt đầu.");
        }

        // Khóa bi quan dòng Phòng để chống lập trùng hợp đồng đồng thời
        Phong phong = phongRepository.findByIdWithLock(req.maPhong())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng."));
        guard.assertCanAccessKhu(phong.getKhuTro());
        if (phong.getTrangThai() != TrangThaiPhong.SAN_SANG) {
            throw new BusinessException("Phòng không ở trạng thái Sẵn sàng (hiện tại: "
                    + phong.getTrangThai().getDbValue() + ").");
        }

        boolean overlapped = hopDongRepository.existsOverlappingActiveContract(
                phong.getMaPhong(), req.ngayBatDau(), req.ngayKetThuc(), null, TrangThaiHopDong.HIEU_LUC);
        if (overlapped) {
            throw new ConflictException("Phòng đã có hợp đồng hiệu lực trùng trong khoảng thời gian này.");
        }

        CuDan cuDan = cuDanRepository.findById(req.maCuDan())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân."));
        if (!Boolean.TRUE.equals(cuDan.getTrangThai())) {
            throw new BusinessException("Hồ sơ cư dân đang ngưng hoạt động.");
        }

        HopDongThue hd = new HopDongThue();
        hd.setPhong(phong);
        hd.setCuDan(cuDan);
        String soHd = (req.soHopDong() == null || req.soHopDong().isBlank())
                ? "HD-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-"
                  + ThreadLocalRandom.current().nextInt(1000, 9999)
                : req.soHopDong().trim();
        hd.setSoHopDong(soHd);
        hd.setNgayLap(LocalDate.now());
        hd.setNgayBatDau(req.ngayBatDau());
        hd.setNgayKetThuc(req.ngayKetThuc());
        hd.setGiaThue(req.giaThue());
        hd.setTienCoc(req.tienCoc() != null ? req.tienCoc() : java.math.BigDecimal.ZERO);
        hd.setTrangThai(TrangThaiHopDong.HIEU_LUC);
        hd.setGhiChu(req.ghiChu());

        return toHopDongDto(hopDongRepository.save(hd));
    }

    @Transactional
    public HopDongDto giaHanHopDong(Integer id, GiaHanHopDongRequest req) {
        guard.requireStaff();
        HopDongThue hd = hopDongRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hợp đồng."));
        guard.assertCanAccessKhu(hd.getPhong().getKhuTro());
        if (hd.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new BusinessException("Chỉ có thể gia hạn hợp đồng đang Hiệu lực.");
        }
        if (req.ngayKetThucMoi().isBefore(hd.getNgayKetThuc())) {
            throw new BusinessException("Ngày kết thúc mới phải lớn hơn hoặc bằng ngày kết thúc hiện tại.");
        }

        boolean overlapped = hopDongRepository.existsOverlappingActiveContract(
                hd.getPhong().getMaPhong(), hd.getNgayBatDau(), req.ngayKetThucMoi(), hd.getMaHopDong(), TrangThaiHopDong.HIEU_LUC);
        if (overlapped) {
            throw new ConflictException("Khoảng thời gian gia hạn bị trùng với hợp đồng khác.");
        }

        hd.setNgayKetThuc(req.ngayKetThucMoi());
        if (req.giaThueMoi() != null) {
            hd.setGiaThue(req.giaThueMoi());
        }
        if (req.ghiChu() != null && !req.ghiChu().isBlank()) {
            hd.setGhiChu(req.ghiChu().trim());
        }
        return toHopDongDto(hopDongRepository.save(hd));
    }

    @Transactional
    public HopDongDto thanhLyHopDong(Integer id, ThanhLyHopDongRequest req) {
        guard.requireStaff();
        HopDongThue hd = hopDongRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hợp đồng."));
        guard.assertCanAccessKhu(hd.getPhong().getKhuTro());
        if (hd.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new BusinessException("Chỉ có thể thanh lý hợp đồng đang Hiệu lực.");
        }

        LocalDate ngayTl = req != null && req.ngayThanhLy() != null ? req.ngayThanhLy() : LocalDate.now();
        hd.setTrangThai(TrangThaiHopDong.THANH_LY);
        hd.setNgayThanhLy(ngayTl);
        if (req != null && req.ghiChu() != null && !req.ghiChu().isBlank()) {
            hd.setGhiChu(req.ghiChu().trim());
        }

        // Chốt ngày kết thúc của các dịch vụ đang hoạt động
        List<DangKyDichVu> activeRegs = dangKyRepository.findByHopDong_MaHopDongAndTrangThai(
                hd.getMaHopDong(), TrangThaiDangKy.HOAT_DONG);
        for (DangKyDichVu dk : activeRegs) {
            dk.setNgayKetThuc(ngayTl);
            dk.setTrangThai(TrangThaiDangKy.HUY);
            dangKyRepository.save(dk);
        }

        return toHopDongDto(hopDongRepository.save(hd));
    }

    // ==================== DỊCH VỤ & ĐĂNG KÝ ====================
    public List<DichVuDto> listDichVu() {
        return dichVuRepository.findAll().stream().map(this::toDichVuDto).toList();
    }

    @Transactional
    public DichVuDto createDichVu(DichVuRequest req) {
        guard.requireAdmin();
        String ten = req.tenDichVu().trim();
        if (dichVuRepository.existsByTenDichVu(ten)) {
            throw new ConflictException("Tên dịch vụ đã tồn tại: " + ten);
        }
        DichVu dv = new DichVu();
        dv.setTenDichVu(ten);
        dv.setLoaiDichVu(req.loaiDichVu());
        dv.setDonViTinh(req.donViTinh().trim());
        dv.setDonGia(req.donGia());
        dv.setTrangThai(req.trangThai() != null ? req.trangThai() : Boolean.TRUE);
        dv.setMoTa(req.moTa());
        return toDichVuDto(dichVuRepository.save(dv));
    }

    @Transactional
    public DichVuDto updateDichVu(Integer id, DichVuRequest req) {
        guard.requireAdmin();
        DichVu dv = dichVuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ."));
        dv.setTenDichVu(req.tenDichVu().trim());
        dv.setLoaiDichVu(req.loaiDichVu());
        dv.setDonViTinh(req.donViTinh().trim());
        dv.setDonGia(req.donGia());
        if (req.trangThai() != null) {
            dv.setTrangThai(req.trangThai());
        }
        dv.setMoTa(req.moTa());
        return toDichVuDto(dichVuRepository.save(dv));
    }

    public List<DangKyDichVuDto> listDangKy(Integer maHopDong) {
        HopDongThue hd = hopDongRepository.findById(maHopDong)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hợp đồng."));
        if (guard.isCuDan()) {
            guard.assertCanAccessCuDan(hd.getCuDan());
        } else {
            guard.assertCanAccessKhu(hd.getPhong().getKhuTro());
        }
        return dangKyRepository.findByHopDong_MaHopDongOrderByMaDangKyAsc(maHopDong)
                .stream().map(this::toDangKyDto).toList();
    }

    @Transactional
    public DangKyDichVuDto registerService(DangKyDichVuRequest req) {
        guard.requireStaff();
        HopDongThue hd = hopDongRepository.findById(req.maHopDong())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hợp đồng."));
        guard.assertCanAccessKhu(hd.getPhong().getKhuTro());
        if (hd.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new BusinessException("Chỉ có thể đăng ký dịch vụ cho hợp đồng đang Hiệu lực.");
        }
        DichVu dv = dichVuRepository.findById(req.maDichVu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ."));
        if (!Boolean.TRUE.equals(dv.getTrangThai())) {
            throw new BusinessException("Dịch vụ đang ngừng cung cấp.");
        }

        DangKyDichVu dk = new DangKyDichVu();
        dk.setHopDong(hd);
        dk.setDichVu(dv);
        dk.setNgayBatDau(req.ngayBatDau() != null ? req.ngayBatDau() : LocalDate.now());
        dk.setDonGiaApDung(req.donGiaApDung() != null ? req.donGiaApDung() : dv.getDonGia());
        dk.setSoLuong(req.soLuong() != null ? req.soLuong() : 1);
        dk.setTrangThai(TrangThaiDangKy.HOAT_DONG);
        return toDangKyDto(dangKyRepository.save(dk));
    }

    @Transactional
    public DangKyDichVuDto cancelService(Integer maDangKy) {
        guard.requireStaff();
        DangKyDichVu dk = dangKyRepository.findById(maDangKy)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đăng ký dịch vụ."));
        guard.assertCanAccessKhu(dk.getHopDong().getPhong().getKhuTro());
        dk.setTrangThai(TrangThaiDangKy.HUY);
        dk.setNgayKetThuc(LocalDate.now());
        return toDangKyDto(dangKyRepository.save(dk));
    }

    private HopDongDto toHopDongDto(HopDongThue h) {
        return new HopDongDto(
                h.getMaHopDong(),
                h.getSoHopDong(),
                h.getPhong().getMaPhong(),
                h.getPhong().getSoPhong(),
                h.getPhong().getKhuTro().getMaKhu(),
                h.getPhong().getKhuTro().getTenKhu(),
                h.getCuDan().getMaCuDan(),
                h.getCuDan().getHoTen(),
                h.getCuDan().getSoDienThoai(),
                h.getNgayLap(),
                h.getNgayBatDau(),
                h.getNgayKetThuc(),
                h.getGiaThue(),
                h.getTienCoc(),
                h.getTrangThai().getDbValue(),
                h.getNgayThanhLy(),
                h.getGhiChu()
        );
    }

    private DichVuDto toDichVuDto(DichVu d) {
        return new DichVuDto(
                d.getMaDichVu(),
                d.getTenDichVu(),
                d.getLoaiDichVu().getDbValue(),
                d.getDonViTinh(),
                d.getDonGia(),
                d.getTrangThai(),
                d.getMoTa()
        );
    }

    private DangKyDichVuDto toDangKyDto(DangKyDichVu r) {
        return new DangKyDichVuDto(
                r.getMaDangKy(),
                r.getHopDong().getMaHopDong(),
                r.getHopDong().getSoHopDong(),
                r.getDichVu().getMaDichVu(),
                r.getDichVu().getTenDichVu(),
                r.getDichVu().getLoaiDichVu().getDbValue(),
                r.getDichVu().getDonViTinh(),
                r.getNgayBatDau(),
                r.getNgayKetThuc(),
                r.getDonGiaApDung(),
                r.getSoLuong(),
                r.getTrangThai().getDbValue()
        );
    }
}
