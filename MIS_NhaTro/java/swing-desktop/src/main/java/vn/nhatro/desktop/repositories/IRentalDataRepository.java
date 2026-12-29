package vn.nhatro.desktop.repositories;

import vn.nhatro.desktop.models.RentalModels.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interface trừu tượng nguồn dữ liệu MIS Nhà Trọ (Demo JSON cục bộ vs REST API Spring Boot).
 */
public interface IRentalDataRepository {
    AuthSession login(String username, String password) throws Exception;
    void changePassword(String oldPassword, String newPassword) throws Exception;
    boolean testHealth() throws Exception;

    List<VaiTro> listRoles() throws Exception;
    List<NguoiDung> listUsers() throws Exception;
    List<NguoiDung> listManagers() throws Exception;
    NguoiDung createUser(String vaiTro, String username, String password, String hoTen, String email, String sdt) throws Exception;
    NguoiDung toggleUserStatus(int maNguoiDung, boolean active) throws Exception;

    List<KhuTro> listKhuTro() throws Exception;
    KhuTro saveKhuTro(Integer maKhu, String tenKhu, String diaChi, int maQuanLy, String sdt, boolean trangThai) throws Exception;
    void deleteKhuTro(int maKhu) throws Exception;

    List<Phong> listPhong(Integer maKhu) throws Exception;
    List<Phong> findAvailableRooms(Integer maKhu, String tuNgay, String denNgay) throws Exception;
    Phong savePhong(Integer maPhong, int maKhu, String soPhong, BigDecimal dienTich, BigDecimal giaPhong, short sucChua, String trangThai, String moTa) throws Exception;
    void deletePhong(int maPhong) throws Exception;

    List<CuDan> listCuDan(String keyword) throws Exception;
    CuDan saveCuDan(Integer maCuDan, String hoTen, String cccd, String ngaySinh, String gioiTinh, String sdt, String diaChi, Integer maNguoiDung, boolean trangThai) throws Exception;
    void deleteCuDan(int maCuDan) throws Exception;

    List<HopDongThue> listHopDong() throws Exception;
    HopDongThue createHopDong(int maPhong, int maCuDan, String soHopDong, String ngayBd, String ngayKt, BigDecimal giaThue, BigDecimal tienCoc, String ghiChu) throws Exception;
    HopDongThue giaHanHopDong(int maHopDong, String ngayKtMoi, BigDecimal giaThueMoi, String ghiChu) throws Exception;
    HopDongThue thanhLyHopDong(int maHopDong, String ngayThanhLy, String ghiChu) throws Exception;

    List<DichVu> listDichVu() throws Exception;
    DichVu saveDichVu(Integer maDichVu, String ten, String loai, String dvt, BigDecimal donGia, boolean trangThai, String moTa) throws Exception;
    List<DangKyDichVu> listDangKyDichVu(int maHopDong) throws Exception;
    DangKyDichVu registerService(int maHopDong, int maDichVu, String ngayBd, BigDecimal donGia, int soLuong) throws Exception;
    DangKyDichVu cancelRegisteredService(int maDangKy) throws Exception;

    List<ChiSoDienNuoc> listChiSo(int thang, int nam) throws Exception;
    List<ChiSoDienNuoc> recordBatchChiSo(List<ChiSoDienNuoc> items) throws Exception;

    List<HoaDon> listHoaDon() throws Exception;
    HoaDon getHoaDonById(int maHoaDon) throws Exception;
    BatchInvoiceResult generateBatchInvoices(Integer maKhu, int thang, int nam, String hanThanhToan) throws Exception;
    HoaDon phatHanhHoaDon(int maHoaDon) throws Exception;

    List<ThanhToan> listThanhToan() throws Exception;
    ThanhToan recordPayment(int maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) throws Exception;

    List<SuCoBaoTri> listSuCo() throws Exception;
    SuCoBaoTri createSuCo(int maPhong, Integer maCuDan, String tieuDe, String moTa, int mucUuTien) throws Exception;
    SuCoBaoTri processSuCo(int maSuCo, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) throws Exception;

    List<ThongBao> listThongBao(String ngay) throws Exception;
    ThongBao createThongBao(String tieuDe, String noiDung, String doiTuong, Integer maKhu, Integer maPhong, String ngayBd, String ngayKt) throws Exception;
}
