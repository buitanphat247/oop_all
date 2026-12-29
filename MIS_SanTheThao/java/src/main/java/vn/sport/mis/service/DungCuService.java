package vn.sport.mis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.BookingDtos.*;
import vn.sport.mis.entity.CumSan;
import vn.sport.mis.entity.DatSan;
import vn.sport.mis.entity.DungCu;
import vn.sport.mis.entity.ThueDungCu;
import vn.sport.mis.entity.enums.TenVaiTro;
import vn.sport.mis.entity.enums.TrangThaiDatSan;
import vn.sport.mis.entity.enums.TrangThaiThueDungCu;
import vn.sport.mis.exception.BusinessException;
import vn.sport.mis.exception.ConflictException;
import vn.sport.mis.exception.ResourceNotFoundException;
import vn.sport.mis.repository.CumSanRepository;
import vn.sport.mis.repository.DatSanRepository;
import vn.sport.mis.repository.DungCuRepository;
import vn.sport.mis.repository.ThueDungCuRepository;
import vn.sport.mis.security.DataScopeGuard;
import vn.sport.mis.security.UserPrincipal;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DungCuService {
    private final DungCuRepository dungCuRepository;
    private final ThueDungCuRepository thueDungCuRepository;
    private final CumSanRepository cumSanRepository;
    private final DatSanRepository datSanRepository;
    private final DataScopeGuard guard;

    public DungCuService(DungCuRepository dungCuRepository,
                         ThueDungCuRepository thueDungCuRepository,
                         CumSanRepository cumSanRepository,
                         DatSanRepository datSanRepository,
                         DataScopeGuard guard) {
        this.dungCuRepository = dungCuRepository;
        this.thueDungCuRepository = thueDungCuRepository;
        this.cumSanRepository = cumSanRepository;
        this.datSanRepository = datSanRepository;
        this.guard = guard;
    }

    public List<DungCuDto> listDungCu(Integer maCum) {
        UserPrincipal user = guard.currentUser();
        List<DungCu> list;
        if (maCum != null)
            list = dungCuRepository.findByCumSan_MaCum(maCum);
        else if (user.getRole() == TenVaiTro.QUAN_LY)
            list = dungCuRepository.findByCumSan_QuanLy_MaNguoiDung(user.getMaNguoiDung());
        else
            list = dungCuRepository.findAll();
        return list.stream().map(this::toDto).toList();
    }

    @Transactional
    public DungCuDto createDungCu(DungCuRequest req) {
        guard.requireStaff();
        CumSan cum = cumSanRepository.findById(req.maCum())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cụm sân."));
        guard.assertCanAccessCum(cum);
        if (req.soLuongKhaDung() > req.soLuongTong())
            throw new BusinessException("Số lượng khả dụng không được lớn hơn tổng số lượng.");
        if (dungCuRepository.existsByCumSan_MaCumAndTenDungCu(req.maCum(), req.tenDungCu().trim()))
            throw new ConflictException("Tên dụng cụ đã tồn tại trong cụm này.");

        DungCu dc = new DungCu();
        dc.setCumSan(cum);
        dc.setTenDungCu(req.tenDungCu().trim());
        dc.setLoaiDungCu(req.loaiDungCu());
        dc.setSoLuongTong(req.soLuongTong());
        dc.setSoLuongKhaDung(req.soLuongKhaDung());
        dc.setDonGiaThue(req.donGiaThue());
        dc.setGiaBoiThuong(req.giaBoiThuong());
        dc.setTrangThai(req.trangThai() == null || req.trangThai());
        return toDto(dungCuRepository.save(dc));
    }

    @Transactional
    public DungCuDto updateDungCu(Integer id, DungCuRequest req) {
        guard.requireStaff();
        DungCu dc = dungCuRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dụng cụ."));
        guard.assertCanAccessCum(dc.getCumSan());
        if (req.soLuongKhaDung() > req.soLuongTong())
            throw new BusinessException("Số lượng khả dụng không được vượt quá tổng số lượng.");

        dc.setTenDungCu(req.tenDungCu().trim());
        dc.setLoaiDungCu(req.loaiDungCu());
        dc.setSoLuongTong(req.soLuongTong());
        dc.setSoLuongKhaDung(req.soLuongKhaDung());
        dc.setDonGiaThue(req.donGiaThue());
        dc.setGiaBoiThuong(req.giaBoiThuong());
        if (req.trangThai() != null)
            dc.setTrangThai(req.trangThai());
        return toDto(dungCuRepository.save(dc));
    }

    public List<ThueDungCuDto> listRentals(Integer maDatSan) {
        UserPrincipal user = guard.currentUser();
        if (maDatSan != null)
            return thueDungCuRepository.findByDatSan_MaDatSan(maDatSan).stream().map(this::toRentalDto).toList();
        if (user.getRole() == TenVaiTro.QUAN_LY)
            return thueDungCuRepository
                    .findByDatSan_SanTheThao_CumSan_QuanLy_MaNguoiDungOrderByThoiGianGiaoDesc(user.getMaNguoiDung())
                    .stream().map(this::toRentalDto).toList();
        return thueDungCuRepository.findAll().stream().map(this::toRentalDto).toList();
    }

    @Transactional
    public ThueDungCuDto rentEquipment(ThueDungCuRequest req) {
        guard.requireStaff();
        DatSan ds = datSanRepository.findById(req.maDatSan())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu đặt sân."));
        guard.assertCanAccessCum(ds.getSanTheThao().getCumSan());
        if (ds.getTrangThai() == TrangThaiDatSan.HUY || ds.getTrangThai() == TrangThaiDatSan.HOAN_THANH)
            throw new BusinessException("Không thể thuê thêm dụng cụ cho phiếu đã hủy hoặc đã hoàn thành.");

        DungCu dc = dungCuRepository.findByIdForUpdate(req.maDungCu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dụng cụ."));
        if (!dc.getCumSan().getMaCum().equals(ds.getSanTheThao().getCumSan().getMaCum()))
            throw new BusinessException("Dụng cụ không thuộc cụm sân của phiếu đặt.");
        if (!Boolean.TRUE.equals(dc.getTrangThai()) || dc.getSoLuongKhaDung() < req.soLuong())
            throw new ConflictException("Không đủ số lượng khả dụng trong kho.");

        dc.setSoLuongKhaDung(dc.getSoLuongKhaDung() - req.soLuong());
        dungCuRepository.save(dc);

        ThueDungCu thue = new ThueDungCu();
        thue.setDatSan(ds);
        thue.setDungCu(dc);
        thue.setSoLuong(req.soLuong());
        thue.setDonGiaApDung(dc.getDonGiaThue());
        thue.setTrangThai(TrangThaiThueDungCu.DANG_THUE);
        thue.setGhiChu(req.ghiChu());
        return toRentalDto(thueDungCuRepository.save(thue));
    }

    @Transactional
    public ThueDungCuDto returnEquipment(Integer maThue, HoanTraDungCuRequest req) {
        guard.requireStaff();
        ThueDungCu thue = thueDungCuRepository.findById(maThue)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lượt thuê dụng cụ."));
        guard.assertCanAccessCum(thue.getDatSan().getSanTheThao().getCumSan());
        if (thue.getTrangThai() != TrangThaiThueDungCu.DANG_THUE)
            throw new BusinessException("Lượt thuê này đã được xử lý trước đó.");

        if (req.trangThai() == TrangThaiThueDungCu.DA_TRA || req.trangThai() == TrangThaiThueDungCu.HUY) {
            DungCu dc = dungCuRepository.findByIdForUpdate(thue.getDungCu().getMaDungCu()).orElseThrow();
            dc.setSoLuongKhaDung(Math.min(dc.getSoLuongTong(), dc.getSoLuongKhaDung() + thue.getSoLuong()));
            dungCuRepository.save(dc);
        } else if (req.trangThai() != TrangThaiThueDungCu.HU_HONG) {
            throw new BusinessException("Trạng thái hoàn trả không hợp lệ.");
        }

        thue.setTrangThai(req.trangThai());
        thue.setThoiGianTra(LocalDateTime.now());
        if (req.ghiChu() != null)
            thue.setGhiChu(req.ghiChu());
        return toRentalDto(thueDungCuRepository.save(thue));
    }

    private DungCuDto toDto(DungCu d) {
        return new DungCuDto(d.getMaDungCu(), d.getCumSan().getMaCum(), d.getCumSan().getTenCum(),
                d.getTenDungCu(), d.getLoaiDungCu().getDbValue(),
                d.getSoLuongTong(), d.getSoLuongKhaDung(),
                d.getDonGiaThue(), d.getGiaBoiThuong(), d.getTrangThai());
    }

    private ThueDungCuDto toRentalDto(ThueDungCu t) {
        return new ThueDungCuDto(t.getMaThue(), t.getDatSan().getMaDatSan(), t.getDatSan().getMaPhieuDat(),
                t.getDungCu().getMaDungCu(), t.getDungCu().getTenDungCu(), t.getSoLuong(),
                t.getDonGiaApDung(), t.getThoiGianGiao(), t.getThoiGianTra(),
                t.getTrangThai().getDbValue(), t.getGhiChu());
    }
}
