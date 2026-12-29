package vn.sport.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.CatalogDtos.*;
import vn.sport.mis.entity.*;
import vn.sport.mis.entity.enums.*;
import vn.sport.mis.exception.BusinessException;
import vn.sport.mis.exception.ConflictException;
import vn.sport.mis.exception.ResourceNotFoundException;
import vn.sport.mis.repository.*;
import vn.sport.mis.security.DataScopeGuard;
import vn.sport.mis.security.UserPrincipal;

import java.util.List;

@Service
public class CatalogService {
    private final CumSanRepository cumSanRepository;
    private final SanTheThaoRepository sanRepository;
    private final KhungGioGiaRepository khungGioRepository;
    private final KhachHangRepository khachHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DataScopeGuard guard;

    public CatalogService(CumSanRepository cumSanRepository,
                          SanTheThaoRepository sanRepository,
                          KhungGioGiaRepository khungGioRepository,
                          KhachHangRepository khachHangRepository,
                          NguoiDungRepository nguoiDungRepository,
                          DataScopeGuard guard) {
        this.cumSanRepository = cumSanRepository;
        this.sanRepository = sanRepository;
        this.khungGioRepository = khungGioRepository;
        this.khachHangRepository = khachHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.guard = guard;
    }

    public List<CumSanDto> listCumSan() {
        UserPrincipal user = guard.currentUser();
        List<CumSan> list = user.getRole() == TenVaiTro.QUAN_LY
                ? cumSanRepository.findByQuanLy_MaNguoiDung(user.getMaNguoiDung())
                : cumSanRepository.findAll();
        return list.stream().map(this::toCumDto).toList();
    }

    @Transactional
    public CumSanDto createCumSan(CumSanRequest req) {
        guard.requireAdmin();
        if (cumSanRepository.existsByTenCum(req.tenCum().trim()))
            throw new ConflictException("Tên cụm sân đã tồn tại.");
        if (!req.gioDongCua().isAfter(req.gioMoCua()))
            throw new BusinessException("Giờ đóng cửa phải sau giờ mở cửa.");

        NguoiDung ql = nguoiDungRepository.findById(req.maQuanLy())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người quản lý."));
        if (ql.getVaiTro().getTenVaiTro() == TenVaiTro.KHACH_HANG || !Boolean.TRUE.equals(ql.getTrangThai()))
            throw new BusinessException("Người quản lý phải là tài khoản Admin/QuanLy đang hoạt động.");

        CumSan c = new CumSan();
        c.setTenCum(req.tenCum().trim());
        c.setDiaChi(req.diaChi().trim());
        c.setQuanLy(ql);
        c.setSoDienThoai(req.soDienThoai());
        c.setGioMoCua(req.gioMoCua());
        c.setGioDongCua(req.gioDongCua());
        c.setTrangThai(req.trangThai() == null || req.trangThai());
        return toCumDto(cumSanRepository.save(c));
    }

    @Transactional
    public CumSanDto updateCumSan(Integer id, CumSanRequest req) {
        guard.requireAdmin();
        CumSan c = cumSanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cụm sân."));
        if (!req.gioDongCua().isAfter(req.gioMoCua()))
            throw new BusinessException("Giờ đóng cửa phải sau giờ mở cửa.");
        NguoiDung ql = nguoiDungRepository.findById(req.maQuanLy())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người quản lý."));

        c.setTenCum(req.tenCum().trim());
        c.setDiaChi(req.diaChi().trim());
        c.setQuanLy(ql);
        c.setSoDienThoai(req.soDienThoai());
        c.setGioMoCua(req.gioMoCua());
        c.setGioDongCua(req.gioDongCua());
        if (req.trangThai() != null)
            c.setTrangThai(req.trangThai());
        return toCumDto(cumSanRepository.save(c));
    }

    public List<SanDto> listSan(Integer maCum) {
        UserPrincipal user = guard.currentUser();
        List<SanTheThao> list;
        if (maCum != null) {
            list = sanRepository.findByCumSan_MaCum(maCum);
        } else if (user.getRole() == TenVaiTro.QUAN_LY) {
            list = sanRepository.findByCumSan_QuanLy_MaNguoiDung(user.getMaNguoiDung());
        } else {
            list = sanRepository.findAll();
        }
        return list.stream().map(this::toSanDto).toList();
    }

    @Transactional
    public SanDto createSan(SanRequest req) {
        guard.requireStaff();
        CumSan cum = cumSanRepository.findById(req.maCum())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cụm sân."));
        guard.assertCanAccessCum(cum);
        if (sanRepository.existsByCumSan_MaCumAndMaSoSan(req.maCum(), req.maSoSan().trim()))
            throw new ConflictException("Mã số sân đã tồn tại trong cụm này.");

        SanTheThao s = new SanTheThao();
        s.setCumSan(cum);
        s.setMaSoSan(req.maSoSan().trim());
        s.setLoaiSan(req.loaiSan());
        s.setGiaCoBan(req.giaCoBan());
        s.setTrangThai(req.trangThai() != null ? req.trangThai() : TrangThaiSan.SAN_SANG);
        s.setMoTa(req.moTa());
        return toSanDto(sanRepository.save(s));
    }

    @Transactional
    public SanDto updateSan(Integer id, SanRequest req) {
        guard.requireStaff();
        SanTheThao s = sanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân."));
        guard.assertCanAccessCum(s.getCumSan());
        s.setLoaiSan(req.loaiSan());
        s.setGiaCoBan(req.giaCoBan());
        if (req.trangThai() != null)
            s.setTrangThai(req.trangThai());
        s.setMoTa(req.moTa());
        return toSanDto(sanRepository.save(s));
    }

    public List<KhungGioGiaDto> listKhungGio(Integer maCum) {
        List<KhungGioGia> list = maCum != null
                ? khungGioRepository.findByCumSan_MaCumOrderByLoaiSanAscLoaiNgayAscGioBatDauAsc(maCum)
                : khungGioRepository.findAll();
        return list.stream().map(this::toKhungGioDto).toList();
    }

    @Transactional
    public KhungGioGiaDto createKhungGio(KhungGioGiaRequest req) {
        guard.requireAdmin();
        if (!req.gioKetThuc().isAfter(req.gioBatDau()))
            throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        CumSan cum = cumSanRepository.findById(req.maCum())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cụm sân."));
        boolean active = req.trangThai() == null || req.trangThai();
        if (active && khungGioRepository.existsOverlappingSlot(
                req.maCum(), req.loaiSan(), req.loaiNgay(), req.gioBatDau(), req.gioKetThuc(), null)) {
            throw new ConflictException("Khung giờ giá bị chồng lấn với khung giờ khác cùng loại sân và loại ngày.");
        }

        KhungGioGia k = new KhungGioGia();
        k.setCumSan(cum);
        k.setLoaiSan(req.loaiSan());
        k.setLoaiNgay(req.loaiNgay());
        k.setTenKhungGio(req.tenKhungGio().trim());
        k.setGioBatDau(req.gioBatDau());
        k.setGioKetThuc(req.gioKetThuc());
        k.setDonGiaGio(req.donGiaGio());
        k.setTrangThai(active);
        return toKhungGioDto(khungGioRepository.save(k));
    }

    public List<KhachHangDto> searchKhachHang(String keyword) {
        guard.requireStaff();
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return khachHangRepository.searchByKeyword(kw).stream().map(this::toKhachHangDto).toList();
    }

    @Transactional
    public KhachHangDto createKhachHang(KhachHangRequest req) {
        guard.requireStaff();
        if (khachHangRepository.existsBySoDienThoai(req.soDienThoai().trim()))
            throw new ConflictException("Số điện thoại khách hàng đã tồn tại.");

        KhachHang kh = new KhachHang();
        kh.setHoTen(req.hoTen().trim());
        kh.setSoDienThoai(req.soDienThoai().trim());
        kh.setCccd(req.cccd());
        kh.setGioiTinh(req.gioiTinh() != null ? req.gioiTinh() : GioiTinh.NAM);
        kh.setHangThanhVien(req.hangThanhVien() != null ? req.hangThanhVien() : HangThanhVien.THUONG);
        kh.setTrangThai(req.trangThai() == null || req.trangThai());

        if (req.maNguoiDung() != null) {
            NguoiDung user = nguoiDungRepository.findById(req.maNguoiDung())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản liên kết."));
            if (user.getVaiTro().getTenVaiTro() != TenVaiTro.KHACH_HANG)
                throw new BusinessException("Chỉ được liên kết với tài khoản có vai trò KhachHang.");
            if (khachHangRepository.findByNguoiDung_MaNguoiDung(req.maNguoiDung()).isPresent())
                throw new ConflictException("Tài khoản này đã được liên kết với khách hàng khác.");
            kh.setNguoiDung(user);
        }
        return toKhachHangDto(khachHangRepository.save(kh));
    }

    @Transactional
    public KhungGioGiaDto updateKhungGio(Integer id, KhungGioGiaRequest req) {
        guard.requireAdmin();
        if (!req.gioKetThuc().isAfter(req.gioBatDau()))
            throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        KhungGioGia k = khungGioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khung giờ giá."));
        boolean active = req.trangThai() == null || req.trangThai();
        if (active && khungGioRepository.existsOverlappingSlot(
                k.getCumSan().getMaCum(), req.loaiSan(), req.loaiNgay(), req.gioBatDau(), req.gioKetThuc(), id)) {
            throw new ConflictException("Khung giờ giá bị chồng lấn với khung giờ khác cùng loại sân và loại ngày.");
        }
        k.setLoaiSan(req.loaiSan());
        k.setLoaiNgay(req.loaiNgay());
        k.setTenKhungGio(req.tenKhungGio().trim());
        k.setGioBatDau(req.gioBatDau());
        k.setGioKetThuc(req.gioKetThuc());
        k.setDonGiaGio(req.donGiaGio());
        k.setTrangThai(active);
        return toKhungGioDto(khungGioRepository.save(k));
    }

    @Transactional
    public KhachHangDto updateKhachHang(Integer id, KhachHangRequest req) {
        guard.requireStaff();
        KhachHang kh = khachHangRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
        kh.setHoTen(req.hoTen().trim());
        kh.setSoDienThoai(req.soDienThoai().trim());
        kh.setCccd(req.cccd());
        if (req.gioiTinh() != null) kh.setGioiTinh(req.gioiTinh());
        if (req.hangThanhVien() != null) kh.setHangThanhVien(req.hangThanhVien());
        if (req.trangThai() != null) kh.setTrangThai(req.trangThai());
        return toKhachHangDto(khachHangRepository.save(kh));
    }

    @Transactional
    public void deleteCumSan(Integer id) {
        guard.requireAdmin();
        if (!cumSanRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy cụm sân.");
        cumSanRepository.deleteById(id);
        cumSanRepository.flush();
    }

    @Transactional
    public void deleteSan(Integer id) {
        guard.requireStaff();
        SanTheThao s = sanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân."));
        guard.assertCanAccessCum(s.getCumSan());
        sanRepository.delete(s);
        sanRepository.flush();
    }

    @Transactional
    public void deleteKhungGio(Integer id) {
        guard.requireAdmin();
        if (!khungGioRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy khung giờ giá.");
        khungGioRepository.deleteById(id);
        khungGioRepository.flush();
    }

    @Transactional
    public void deleteKhachHang(Integer id) {
        guard.requireStaff();
        if (!khachHangRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy khách hàng.");
        khachHangRepository.deleteById(id);
        khachHangRepository.flush();
    }

    public CumSanDto toCumDto(CumSan c) {
        return new CumSanDto(c.getMaCum(), c.getTenCum(), c.getDiaChi(),
                c.getQuanLy().getMaNguoiDung(), c.getQuanLy().getHoTen(),
                c.getSoDienThoai(), c.getGioMoCua(), c.getGioDongCua(), c.getTrangThai());
    }

    public SanDto toSanDto(SanTheThao s) {
        return new SanDto(s.getMaSan(), s.getCumSan().getMaCum(), s.getCumSan().getTenCum(),
                s.getMaSoSan(), s.getLoaiSan().getDbValue(), s.getGiaCoBan(),
                s.getTrangThai().getDbValue(), s.getMoTa());
    }

    private KhungGioGiaDto toKhungGioDto(KhungGioGia k) {
        return new KhungGioGiaDto(k.getMaKhungGio(), k.getCumSan().getMaCum(), k.getCumSan().getTenCum(),
                k.getLoaiSan().getDbValue(), k.getLoaiNgay().getDbValue(), k.getTenKhungGio(),
                k.getGioBatDau(), k.getGioKetThuc(), k.getDonGiaGio(), k.getTrangThai());
    }

    private KhachHangDto toKhachHangDto(KhachHang k) {
        return new KhachHangDto(k.getMaKhachHang(),
                k.getNguoiDung() != null ? k.getNguoiDung().getMaNguoiDung() : null,
                k.getHoTen(), k.getSoDienThoai(), k.getCccd(),
                k.getGioiTinh().getDbValue(), k.getHangThanhVien().getDbValue(),
                k.getTrangThai(), k.getNgayTao());
    }
}
