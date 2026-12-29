package vn.sport.desktop.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Toàn bộ mô hình dữ liệu 14 thực thể, phiên đăng nhập và DTO tổng hợp MIS cho Sân Thể thao.
 */
public final class SportModels {
    private SportModels() {}

    public static class BusinessException extends RuntimeException {
        public BusinessException(String message) { super(message); }
    }

    public static class AuthSession {
        public String token;
        public Integer maNguoiDung;
        public String tenDangNhap;
        public String hoTen;
        public String vaiTro;

        public boolean isAdmin() { return "Admin".equalsIgnoreCase(vaiTro); }
        public boolean isQuanLy() { return "QuanLy".equalsIgnoreCase(vaiTro); }
        public boolean isKhachHang() { return "KhachHang".equalsIgnoreCase(vaiTro); }
        public boolean isStaff() { return isAdmin() || isQuanLy(); }
    }

    public static class VaiTro {
        public Integer maVaiTro;
        public String tenVaiTro;
        public String moTa;
        public Boolean trangThai = true;
    }

    public static class NguoiDung {
        public Integer maNguoiDung;
        public Integer maVaiTro;
        public String tenVaiTro;
        public String tenDangNhap;
        public String matKhauHash;
        public String hoTen;
        public String email;
        public String soDienThoai;
        public Boolean trangThai = true;
        public String ngayTao;
        @Override public String toString() { return hoTen + " (" + tenDangNhap + ")"; }
    }

    public static class CumSan {
        public Integer maCum;
        public String tenCum;
        public String diaChi;
        public Integer maQuanLy;
        public String tenQuanLy;
        public String soDienThoai;
        public String gioMoCua = "05:00:00";
        public String gioDongCua = "23:00:00";
        public Boolean trangThai = true;
        @Override public String toString() { return tenCum; }
    }

    public static class SanTheThao {
        public Integer maSan;
        public Integer maCum;
        public String tenCum;
        public String maSoSan;
        public String loaiSan;
        public BigDecimal giaCoBan = BigDecimal.ZERO;
        public String trangThai = "SanSang";
        public String moTa;
        @Override public String toString() { return maSoSan + " - " + (tenCum != null ? tenCum : ""); }
    }

    public static class KhachHang {
        public Integer maKhachHang;
        public Integer maNguoiDung;
        public String hoTen;
        public String soDienThoai;
        public String cccd;
        public String gioiTinh = "Nam";
        public String hangThanhVien = "Thuong";
        public Boolean trangThai = true;
        public String ngayTao;
        @Override public String toString() { return hoTen + " (" + soDienThoai + ")"; }
    }

    public static class KhungGioGia {
        public Integer maKhungGio;
        public Integer maCum;
        public String tenCum;
        public String loaiSan;
        public String loaiNgay;
        public String tenKhungGio;
        public String gioBatDau;
        public String gioKetThuc;
        public BigDecimal donGiaGio = BigDecimal.ZERO;
        public Boolean trangThai = true;
    }

    public static class DatSan {
        public Integer maDatSan;
        public Integer maSan;
        public Integer maCum;
        public String tenCum;
        public String maSoSan;
        public String loaiSan;
        public Integer maKhachHang;
        public String tenKhachHang;
        public String soDienThoai;
        public Integer maNguoiTao;
        public String maPhieuDat;
        public String ngayDat;
        public String gioBatDau;
        public String gioKetThuc;
        public BigDecimal tienSan = BigDecimal.ZERO;
        public BigDecimal tienCoc = BigDecimal.ZERO;
        public String trangThai = "ChoXacNhan";
        public String ngayTao;
        public String ghiChu;
        @Override public String toString() { return maPhieuDat + " - " + tenKhachHang; }
    }

    public static class DungCu {
        public Integer maDungCu;
        public Integer maCum;
        public String tenCum;
        public String tenDungCu;
        public String loaiDungCu;
        public Integer soLuongTong = 0;
        public Integer soLuongKhaDung = 0;
        public BigDecimal donGiaThue = BigDecimal.ZERO;
        public BigDecimal giaBoiThuong = BigDecimal.ZERO;
        public Boolean trangThai = true;
        @Override public String toString() { return tenDungCu + " (Còn: " + soLuongKhaDung + ")"; }
    }

    public static class ThueDungCu {
        public Integer maThue;
        public Integer maDatSan;
        public String maPhieuDat;
        public Integer maDungCu;
        public String tenDungCu;
        public Integer soLuong = 1;
        public BigDecimal donGiaApDung = BigDecimal.ZERO;
        public String thoiGianGiao;
        public String thoiGianTra;
        public String trangThai = "DangThue";
        public String ghiChu;
    }

    public static class HoaDon {
        public Integer maHoaDon;
        public Integer maDatSan;
        public String maPhieuDat;
        public String tenKhachHang;
        public Integer maNguoiLap;
        public String ngayLap;
        public String hanThanhToan;
        public BigDecimal tongTien = BigDecimal.ZERO;
        public BigDecimal daThu = BigDecimal.ZERO;
        public BigDecimal conNo = BigDecimal.ZERO;
        public String trangThai = "DaPhatHanh";
        public List<ChiTietHoaDon> chiTiet = new ArrayList<>();
        public List<ThanhToan> thanhToan = new ArrayList<>();
    }

    public static class ChiTietHoaDon {
        public Integer maChiTiet;
        public Integer maHoaDon;
        public Integer maThue;
        public String loaiKhoan;
        public String tenKhoan;
        public BigDecimal soLuong = BigDecimal.ONE;
        public BigDecimal donGia = BigDecimal.ZERO;
        public BigDecimal thanhTien = BigDecimal.ZERO;
    }

    public static class ThanhToan {
        public Integer maThanhToan;
        public Integer maHoaDon;
        public Integer maNguoiThu;
        public String nguoiThu;
        public String maBienLai;
        public BigDecimal soTien = BigDecimal.ZERO;
        public String phuongThuc = "TienMat";
        public String ngayThanhToan;
        public String ghiChu;
    }

    public static class BaoTriSan {
        public Integer maBaoTri;
        public Integer maSan;
        public Integer maDungCu;
        public String doiTuongBaoTri;
        public String tenCum;
        public Integer maNguoiBao;
        public String nguoiBao;
        public Integer maNguoiXuLy;
        public String nguoiXuLy;
        public String tieuDe;
        public String moTa;
        public Integer mucUuTien = 2;
        public String tenMucUuTien;
        public String trangThai = "Moi";
        public String ngayBao;
        public String ngayHoanTat;
        public BigDecimal chiPhi = BigDecimal.ZERO;
    }

    public static class ThongBao {
        public Integer maThongBao;
        public Integer maNguoiDang;
        public String nguoiDang;
        public String tieuDe;
        public String noiDung;
        public String doiTuong = "TatCa";
        public Integer maCum;
        public Integer maKhachHang;
        public String ngayBatDau;
        public String ngayKetThuc;
        public String trangThai = "DaDang";
    }

    public static class DemoStore {
        public List<VaiTro> vaiTro = new ArrayList<>();
        public List<NguoiDung> nguoiDung = new ArrayList<>();
        public List<CumSan> cumSan = new ArrayList<>();
        public List<SanTheThao> sanTheThao = new ArrayList<>();
        public List<KhachHang> khachHang = new ArrayList<>();
        public List<KhungGioGia> khungGioGia = new ArrayList<>();
        public List<DatSan> datSan = new ArrayList<>();
        public List<DungCu> dungCu = new ArrayList<>();
        public List<ThueDungCu> thueDungCu = new ArrayList<>();
        public List<HoaDon> hoaDon = new ArrayList<>();
        public List<ChiTietHoaDon> chiTietHoaDon = new ArrayList<>();
        public List<ThanhToan> thanhToan = new ArrayList<>();
        public List<BaoTriSan> baoTriSan = new ArrayList<>();
        public List<ThongBao> thongBao = new ArrayList<>();
    }

    public static class DashboardSummary {
        public int tongCumSan;
        public int tongSan;
        public int sanTrongHomNay;
        public int sanDangSuDung;
        public int sanBaoTri;
        public int luotDatHomNay;
        public int soKhachHang;
        public int dungCuDangThue;
        public BigDecimal doanhThuHomNay = BigDecimal.ZERO;
        public BigDecimal doanhThuThang = BigDecimal.ZERO;
        public BigDecimal tongCongNo = BigDecimal.ZERO;
        public double tyLeSuDungPhanTram;
    }
}
