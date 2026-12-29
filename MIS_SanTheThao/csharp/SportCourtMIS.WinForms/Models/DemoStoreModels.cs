using SportCourtMIS.WinForms.Models;

namespace SportCourtMIS.WinForms.Models;

public sealed record ChangePasswordRequest(string MatKhauCu, string MatKhauMoi);

public sealed record VaiTroDto(int MaVaiTro, string TenVaiTro, string? MoTa, bool TrangThai);

public sealed class DemoUserRow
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

public sealed class DemoHoaDonRow
{
    public int MaHoaDon { get; set; }
    public int MaDatSan { get; set; }
    public string MaPhieuDat { get; set; } = string.Empty;
    public string TenKhachHang { get; set; } = string.Empty;
    public int MaNguoiLap { get; set; }
    public string? NgayLap { get; set; }
    public string? HanThanhToan { get; set; }
    public decimal TongTien { get; set; }
    public decimal DaThu { get; set; }
    public decimal ConNo { get; set; }
    public string TrangThai { get; set; } = "DaPhatHanh";
}

public sealed class DemoChiTietRow
{
    public int MaChiTiet { get; set; }
    public int MaHoaDon { get; set; }
    public int? MaThue { get; set; }
    public string LoaiKhoan { get; set; } = string.Empty;
    public string TenKhoan { get; set; } = string.Empty;
    public decimal SoLuong { get; set; }
    public decimal DonGia { get; set; }
    public decimal ThanhTien { get; set; }
}

public sealed class SportDemoStore
{
    public List<VaiTroDto> VaiTro { get; set; } = [];
    public List<DemoUserRow> NguoiDung { get; set; } = [];
    public List<CumSanDto> CumSan { get; set; } = [];
    public List<SanDto> SanTheThao { get; set; } = [];
    public List<KhachHangDto> KhachHang { get; set; } = [];
    public List<KhungGioGiaDto> KhungGioGia { get; set; } = [];
    public List<DatSanDto> DatSan { get; set; } = [];
    public List<DungCuDto> DungCu { get; set; } = [];
    public List<ThueDungCuDto> ThueDungCu { get; set; } = [];
    public List<DemoHoaDonRow> HoaDon { get; set; } = [];
    public List<DemoChiTietRow> ChiTietHoaDon { get; set; } = [];
    public List<ThanhToanDto> ThanhToan { get; set; } = [];
    public List<BaoTriDto> BaoTriSan { get; set; } = [];
    public List<ThongBaoDto> ThongBao { get; set; } = [];
}

public sealed class SportDashboardKpi
{
    public int TongCumSan { get; set; }
    public int TongSan { get; set; }
    public int SanTrongHomNay { get; set; }
    public int SanDangSuDung { get; set; }
    public int SanBaoTri { get; set; }
    public int LuotDatHomNay { get; set; }
    public int SoKhachHang { get; set; }
    public int DungCuDangThue { get; set; }
    public decimal DoanhThuHomNay { get; set; }
    public decimal DoanhThuThang { get; set; }
    public decimal TongCongNo { get; set; }
    public double TyLeSuDungPhanTram { get; set; }
}
