package vn.nhatro.desktop.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Các mô hình thực thể, DTO và dữ liệu tổng hợp Dashboard của MIS Nhà Trọ (14 thực thể + báo cáo).
 */
public final class RentalModels {
    private RentalModels() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VaiTro {
        public int maVaiTro;
        public String tenVaiTro;
        public String moTa;
        public boolean trangThai = true;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NguoiDung {
        public int maNguoiDung;
        public int maVaiTro;
        public String tenVaiTro;
        public String tenDangNhap;
        public String matKhauHash;
        public String hoTen;
        public String email;
        public String soDienThoai;
        public boolean trangThai = true;
        public String ngayTao;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class KhuTro {
        public int maKhu;
        public String tenKhu;
        public String diaChi;
        public int maQuanLy;
        public String tenQuanLy;
        public String soDienThoai;
        public boolean trangThai = true;
        public String ngayTao;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Phong {
        public int maPhong;
        public int maKhu;
        public String tenKhu;
        public String soPhong;
        public BigDecimal dienTich;
        public BigDecimal giaPhong;
        public short sucChua;
        public String trangThai;
        public String moTa;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CuDan {
        public int maCuDan;
        public Integer maNguoiDung;
        public String hoTen;
        public String cccd;
        public String ngaySinh;
        public String gioiTinh;
        public String soDienThoai;
        public String diaChiThuongTru;
        public boolean trangThai = true;
        public String ngayTao;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HopDongThue {
        public int maHopDong;
        public String soHopDong;
        public int maPhong;
        public String soPhong;
        public int maKhu;
        public String tenKhu;
        public int maCuDan;
        public String tenCuDan;
        public String soDienThoai;
        public String ngayLap;
        public String ngayBatDau;
        public String ngayKetThuc;
        public BigDecimal giaThue;
        public BigDecimal tienCoc;
        public String trangThai;
        public String ngayThanhLy;
        public String ghiChu;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DichVu {
        public int maDichVu;
        public String tenDichVu;
        public String loaiDichVu;
        public String donViTinh;
        public BigDecimal donGia;
        public boolean trangThai = true;
        public String moTa;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DangKyDichVu {
        public int maDangKy;
        public int maHopDong;
        public String soHopDong;
        public int maDichVu;
        public String tenDichVu;
        public String loaiDichVu;
        public String donViTinh;
        public String ngayBatDau;
        public String ngayKetThuc;
        public BigDecimal donGiaApDung;
        public int soLuong;
        public String trangThai;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChiSoDienNuoc {
        public int maChiSo;
        public int maPhong;
        public String soPhong;
        public String tenKhu;
        public int thang;
        public int nam;
        public int dienCu;
        public int dienMoi;
        public int soKwh;
        public int nuocCu;
        public int nuocMoi;
        public int soKhoiNuoc;
        public String ngayGhi;
        public Integer maNguoiGhi;
        public String nguoiGhi;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChiTietHoaDon {
        public int maChiTiet;
        public int maHoaDon;
        public Integer maDangKy;
        public Integer maChiSo;
        public String loaiKhoan;
        public String tenKhoan;
        public BigDecimal soLuong;
        public BigDecimal donGia;
        public BigDecimal thanhTien;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ThanhToan {
        public int maThanhToan;
        public int maHoaDon;
        public Integer maNguoiThu;
        public String nguoiThu;
        public String maBienLai;
        public BigDecimal soTien;
        public String phuongThuc;
        public String ngayThanhToan;
        public String ghiChu;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HoaDon {
        public int maHoaDon;
        public int maHopDong;
        public String soHopDong;
        public String soPhong;
        public String tenKhu;
        public String tenCuDan;
        public int thang;
        public int nam;
        public String ngayLap;
        public String hanThanhToan;
        public BigDecimal tongTien;
        public BigDecimal daThu;
        public BigDecimal conNo;
        public String trangThai;
        public Integer maNguoiLap;
        public List<ChiTietHoaDon> chiTiet = new ArrayList<>();
        public List<ThanhToan> thanhToan = new ArrayList<>();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SuCoBaoTri {
        public int maSuCo;
        public int maPhong;
        public String soPhong;
        public String tenKhu;
        public Integer maCuDan;
        public String tenCuDan;
        public Integer maNguoiXuLy;
        public String nguoiXuLy;
        public String tieuDe;
        public String moTa;
        public int mucUuTien;
        public String tenMucUuTien;
        public String trangThai;
        public String ngayBao;
        public String ngayHoanTat;
        public BigDecimal chiPhi;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ThongBao {
        public int maThongBao;
        public Integer maNguoiDang;
        public String nguoiDang;
        public String tieuDe;
        public String noiDung;
        public String doiTuong;
        public Integer maKhu;
        public Integer maPhong;
        public String ngayBatDau;
        public String ngayKetThuc;
        public String trangThai;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AuthSession {
        public String token;
        public int maNguoiDung;
        public String tenDangNhap;
        public String hoTen;
        public String vaiTro;

        public boolean isAdmin() { return "Admin".equalsIgnoreCase(vaiTro); }
        public boolean isQuanLy() { return "QuanLy".equalsIgnoreCase(vaiTro); }
        public boolean isCuDan() { return "CuDan".equalsIgnoreCase(vaiTro); }
        public boolean isStaff() { return isAdmin() || isQuanLy(); }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RentalDemoStore {
        public List<VaiTro> vaiTro = new ArrayList<>();
        public List<NguoiDung> nguoiDung = new ArrayList<>();
        public List<KhuTro> khuTro = new ArrayList<>();
        public List<Phong> phong = new ArrayList<>();
        public List<CuDan> cuDan = new ArrayList<>();
        public List<HopDongThue> hopDongThue = new ArrayList<>();
        public List<DichVu> dichVu = new ArrayList<>();
        public List<DangKyDichVu> dangKyDichVu = new ArrayList<>();
        public List<ChiSoDienNuoc> chiSoDienNuoc = new ArrayList<>();
        public List<HoaDon> hoaDon = new ArrayList<>();
        public List<ChiTietHoaDon> chiTietHoaDon = new ArrayList<>();
        public List<ThanhToan> thanhToan = new ArrayList<>();
        public List<SuCoBaoTri> suCoBaoTri = new ArrayList<>();
        public List<ThongBao> thongBao = new ArrayList<>();
    }

    public static class DashboardSummary {
        public int tongKhuTro;
        public int tongPhong;
        public int phongTrong;
        public int phongDangThue;
        public int phongBaoTri;
        public double tyLeLapDay;
        public int tongCuDan;
        public int hopDongSapHetHan;
        public int hoaDonChuaTT;
        public BigDecimal tongDoanhThu = BigDecimal.ZERO;
        public BigDecimal tongCongNo = BigDecimal.ZERO;
        public int suCoChuaXuLy;
    }

    public static class BatchInvoiceResult {
        public int createdCount;
        public int skippedCount;
        public List<HoaDon> createdInvoices = new ArrayList<>();
    }
}
