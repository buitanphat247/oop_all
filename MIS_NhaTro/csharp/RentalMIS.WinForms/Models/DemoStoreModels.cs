namespace RentalMIS.WinForms.Models;

public sealed record ChangePasswordRequest(string MatKhauCu, string MatKhauMoi);

public sealed record VaiTroDto(int MaVaiTro, string TenVaiTro, string? MoTa, bool TrangThai);

public sealed class DemoUserRecord
{
    public int MaNguoiDung { get; set; }
    public int MaVaiTro { get; set; }
    public string TenVaiTro { get; set; } = string.Empty;
    public string TenDangNhap { get; set; } = string.Empty;
    public string MatKhauHash { get; set; } = string.Empty;
    public string HoTen { get; set; } = string.Empty;
    public string? Email { get; set; }
    public string? SoDienThoai { get; set; }
    public bool TrangThai { get; set; } = true;
    public string? NgayTao { get; set; }
}

public sealed class DemoKhuTroRecord
{
    public int MaKhu { get; set; }
    public string TenKhu { get; set; } = string.Empty;
    public string DiaChi { get; set; } = string.Empty;
    public int MaQuanLy { get; set; }
    public string TenQuanLy { get; set; } = string.Empty;
    public string? SoDienThoai { get; set; }
    public bool TrangThai { get; set; } = true;
    public string? NgayTao { get; set; }
}

public sealed class DemoPhongRecord
{
    public int MaPhong { get; set; }
    public int MaKhu { get; set; }
    public string TenKhu { get; set; } = string.Empty;
    public string SoPhong { get; set; } = string.Empty;
    public decimal DienTich { get; set; }
    public decimal GiaPhong { get; set; }
    public short SucChua { get; set; }
    public string TrangThai { get; set; } = "Trong";
    public string? MoTa { get; set; }
}

public sealed class DemoCuDanRecord
{
    public int MaCuDan { get; set; }
    public int? MaNguoiDung { get; set; }
    public string HoTen { get; set; } = string.Empty;
    public string Cccd { get; set; } = string.Empty;
    public string NgaySinh { get; set; } = string.Empty;
    public string GioiTinh { get; set; } = string.Empty;
    public string SoDienThoai { get; set; } = string.Empty;
    public string? DiaChiThuongTru { get; set; }
    public bool TrangThai { get; set; } = true;
    public string? NgayTao { get; set; }
}

public sealed class DemoHopDongRecord
{
    public int MaHopDong { get; set; }
    public string SoHopDong { get; set; } = string.Empty;
    public int MaPhong { get; set; }
    public string SoPhong { get; set; } = string.Empty;
    public int MaKhu { get; set; }
    public string TenKhu { get; set; } = string.Empty;
    public int MaCuDan { get; set; }
    public string TenCuDan { get; set; } = string.Empty;
    public string SoDienThoai { get; set; } = string.Empty;
    public string NgayLap { get; set; } = string.Empty;
    public string NgayBatDau { get; set; } = string.Empty;
    public string NgayKetThuc { get; set; } = string.Empty;
    public decimal GiaThue { get; set; }
    public decimal TienCoc { get; set; }
    public string TrangThai { get; set; } = "HieuLuc";
    public string? NgayThanhLy { get; set; }
    public string? GhiChu { get; set; }
}

public sealed class DemoDichVuRecord
{
    public int MaDichVu { get; set; }
    public string TenDichVu { get; set; } = string.Empty;
    public string LoaiDichVu { get; set; } = string.Empty;
    public string DonViTinh { get; set; } = string.Empty;
    public decimal DonGia { get; set; }
    public bool TrangThai { get; set; } = true;
    public string? MoTa { get; set; }
}

public sealed class DemoDangKyDichVuRecord
{
    public int MaDangKy { get; set; }
    public int MaHopDong { get; set; }
    public string SoHopDong { get; set; } = string.Empty;
    public int MaDichVu { get; set; }
    public string TenDichVu { get; set; } = string.Empty;
    public string LoaiDichVu { get; set; } = string.Empty;
    public string DonViTinh { get; set; } = string.Empty;
    public string NgayBatDau { get; set; } = string.Empty;
    public string? NgayKetThuc { get; set; }
    public decimal DonGiaApDung { get; set; }
    public int SoLuong { get; set; }
    public string TrangThai { get; set; } = "HieuLuc";
}

public sealed class DemoChiSoRecord
{
    public int MaChiSo { get; set; }
    public int MaPhong { get; set; }
    public string SoPhong { get; set; } = string.Empty;
    public string TenKhu { get; set; } = string.Empty;
    public int Thang { get; set; }
    public int Nam { get; set; }
    public int DienCu { get; set; }
    public int DienMoi { get; set; }
    public int SoKwh { get; set; }
    public int NuocCu { get; set; }
    public int NuocMoi { get; set; }
    public int SoKhoiNuoc { get; set; }
    public string? NgayGhi { get; set; }
    public int? MaNguoiGhi { get; set; }
    public string NguoiGhi { get; set; } = string.Empty;
}

public sealed class DemoHoaDonRecord
{
    public int MaHoaDon { get; set; }
    public int MaHopDong { get; set; }
    public string SoHopDong { get; set; } = string.Empty;
    public string SoPhong { get; set; } = string.Empty;
    public string TenKhu { get; set; } = string.Empty;
    public string TenCuDan { get; set; } = string.Empty;
    public int Thang { get; set; }
    public int Nam { get; set; }
    public string NgayLap { get; set; } = string.Empty;
    public string HanThanhToan { get; set; } = string.Empty;
    public decimal TongTien { get; set; }
    public decimal DaThu { get; set; }
    public decimal ConNo { get; set; }
    public string TrangThai { get; set; } = "ChuaThanhToan";
    public int? MaNguoiLap { get; set; }
}

public sealed class DemoChiTietHoaDonRecord
{
    public int MaChiTiet { get; set; }
    public int MaHoaDon { get; set; }
    public int? MaDangKy { get; set; }
    public int? MaChiSo { get; set; }
    public string LoaiKhoan { get; set; } = string.Empty;
    public string TenKhoan { get; set; } = string.Empty;
    public decimal SoLuong { get; set; }
    public decimal DonGia { get; set; }
    public decimal ThanhTien { get; set; }
}

public sealed class DemoThanhToanRecord
{
    public int MaThanhToan { get; set; }
    public int MaHoaDon { get; set; }
    public int? MaNguoiThu { get; set; }
    public string NguoiThu { get; set; } = string.Empty;
    public string MaBienLai { get; set; } = string.Empty;
    public decimal SoTien { get; set; }
    public string PhuongThuc { get; set; } = string.Empty;
    public string? NgayThanhToan { get; set; }
    public string? GhiChu { get; set; }
}

public sealed class DemoSuCoRecord
{
    public int MaSuCo { get; set; }
    public int MaPhong { get; set; }
    public string SoPhong { get; set; } = string.Empty;
    public string TenKhu { get; set; } = string.Empty;
    public int? MaCuDan { get; set; }
    public string? TenCuDan { get; set; }
    public int? MaNguoiXuLy { get; set; }
    public string? NguoiXuLy { get; set; }
    public string TieuDe { get; set; } = string.Empty;
    public string MoTa { get; set; } = string.Empty;
    public int MucUuTien { get; set; }
    public string TenMucUuTien { get; set; } = string.Empty;
    public string TrangThai { get; set; } = "Moi";
    public string? NgayBao { get; set; }
    public string? NgayHoanTat { get; set; }
    public decimal ChiPhi { get; set; }
}

public sealed class DemoThongBaoRecord
{
    public int MaThongBao { get; set; }
    public int? MaNguoiDang { get; set; }
    public string NguoiDang { get; set; } = string.Empty;
    public string TieuDe { get; set; } = string.Empty;
    public string NoiDung { get; set; } = string.Empty;
    public string DoiTuong { get; set; } = "TatCa";
    public int? MaKhu { get; set; }
    public int? MaPhong { get; set; }
    public string NgayBatDau { get; set; } = string.Empty;
    public string NgayKetThuc { get; set; } = string.Empty;
    public string TrangThai { get; set; } = "DaDang";
}

public sealed class RentalDemoStore
{
    public List<VaiTroDto> VaiTro { get; set; } = [];
    public List<DemoUserRecord> NguoiDung { get; set; } = [];
    public List<DemoKhuTroRecord> KhuTro { get; set; } = [];
    public List<DemoPhongRecord> Phong { get; set; } = [];
    public List<DemoCuDanRecord> CuDan { get; set; } = [];
    public List<DemoHopDongRecord> HopDongThue { get; set; } = [];
    public List<DemoDichVuRecord> DichVu { get; set; } = [];
    public List<DemoDangKyDichVuRecord> DangKyDichVu { get; set; } = [];
    public List<DemoChiSoRecord> ChiSoDienNuoc { get; set; } = [];
    public List<DemoHoaDonRecord> HoaDon { get; set; } = [];
    public List<DemoChiTietHoaDonRecord> ChiTietHoaDon { get; set; } = [];
    public List<DemoThanhToanRecord> ThanhToan { get; set; } = [];
    public List<DemoSuCoRecord> SuCoBaoTri { get; set; } = [];
    public List<DemoThongBaoRecord> ThongBao { get; set; } = [];
}

public sealed class RentalDashboardKpi
{
    public int TongKhuTro { get; set; }
    public int TongPhong { get; set; }
    public int PhongTrong { get; set; }
    public int PhongDangThue { get; set; }
    public int PhongBaoTri { get; set; }
    public double TyLeLapDay { get; set; }
    public int TongCuDan { get; set; }
    public int HopDongSapHetHan { get; set; }
    public int HoaDonChuaTT { get; set; }
    public decimal TongDoanhThu { get; set; }
    public decimal TongCongNo { get; set; }
    public int SuCoChuaXuLy { get; set; }
}
