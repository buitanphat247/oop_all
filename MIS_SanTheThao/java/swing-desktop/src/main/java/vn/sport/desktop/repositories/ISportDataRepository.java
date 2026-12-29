package vn.sport.desktop.repositories;

import vn.sport.desktop.models.SportModels.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Giao diện trừu tượng hóa nguồn dữ liệu (API Mode vs Demo Mode) cho MIS Sân Thể thao.
 */
public interface ISportDataRepository {
    boolean testConnection();
    AuthSession login(String username, String password);
    void changePassword(AuthSession session, String oldPassword, String newPassword);

    List<VaiTro> listVaiTro();
    List<NguoiDung> listUsers(AuthSession session);
    List<NguoiDung> listManagers(AuthSession session);
    NguoiDung createUser(AuthSession session, NguoiDung user, String rawPassword);
    void toggleUserStatus(AuthSession session, Integer userId, boolean active);

    List<CumSan> listCumSan(AuthSession session);
    CumSan saveCumSan(AuthSession session, CumSan item);
    void deleteCumSan(AuthSession session, Integer id);

    List<SanTheThao> listSan(AuthSession session, Integer maCum);
    List<SanTheThao> findAvailableCourts(AuthSession session, Integer maCum, String loaiSan, String ngayDat, String gioBd, String gioKt);
    SanTheThao saveSan(AuthSession session, SanTheThao item);
    void deleteSan(AuthSession session, Integer id);

    List<KhachHang> searchKhachHang(AuthSession session, String keyword);
    KhachHang saveKhachHang(AuthSession session, KhachHang item);
    void deleteKhachHang(AuthSession session, Integer id);

    List<KhungGioGia> listKhungGio(Integer maCum);
    KhungGioGia saveKhungGio(AuthSession session, KhungGioGia item);
    void deleteKhungGio(AuthSession session, Integer id);

    List<DatSan> listDatSan(AuthSession session, String ngay);
    DatSan createDatSan(AuthSession session, Integer maSan, Integer maKhachHang, String ngayDat,
                        String gioBd, String gioKt, BigDecimal tienCoc, String ghiChu,
                        Integer maDungCuKem, int soLuongKem);
    DatSan updateDatSanStatus(AuthSession session, Integer id, String status, String ghiChu);

    List<DungCu> listDungCu(AuthSession session, Integer maCum);
    DungCu saveDungCu(AuthSession session, DungCu item);
    void deleteDungCu(AuthSession session, Integer id);

    List<ThueDungCu> listThueDungCu(AuthSession session, Integer maDatSan);
    ThueDungCu rentDungCu(AuthSession session, Integer maDatSan, Integer maDungCu, int soLuong, String ghiChu);
    ThueDungCu returnDungCu(AuthSession session, Integer maThue, String trangThai, String ghiChu);

    List<HoaDon> listHoaDon(AuthSession session);
    HoaDon getHoaDonDetail(AuthSession session, Integer maHoaDon);
    HoaDon createHoaDonFromBooking(AuthSession session, Integer maDatSan, String hanThanhToan,
                                   boolean doiTruCoc, String phuongThucCoc, String tenPhuThu, BigDecimal tienPhuThu);
    List<ThanhToan> listThanhToan(AuthSession session);
    ThanhToan recordPayment(AuthSession session, Integer maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu);

    List<BaoTriSan> listBaoTri(AuthSession session);
    BaoTriSan createBaoTri(AuthSession session, BaoTriSan item);
    BaoTriSan processBaoTri(AuthSession session, Integer id, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi);

    List<ThongBao> listThongBao(AuthSession session, String ngay);
    ThongBao createThongBao(AuthSession session, ThongBao item);

    Map<String, Object> loadDashboardRaw(AuthSession session, int nam, int thang);
}
