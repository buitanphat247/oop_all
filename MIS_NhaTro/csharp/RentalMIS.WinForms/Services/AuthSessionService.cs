using RentalMIS.WinForms.Models;

namespace RentalMIS.WinForms.Services;

/// <summary>
/// Lưu phiên đăng nhập JWT và vai trò (Admin / QuanLy / CuDan) trên WinForms client.
/// </summary>
public sealed class AuthSessionService
{
    public string BaseUrl { get; set; } = "http://localhost:8081";
    public string? Token { get; private set; }
    public int MaNguoiDung { get; private set; }
    public string TenDangNhap { get; private set; } = string.Empty;
    public string HoTen { get; private set; } = string.Empty;
    public string VaiTro { get; private set; } = string.Empty;

    public bool IsAuthenticated => !string.IsNullOrWhiteSpace(Token);
    public bool IsAdmin => string.Equals(VaiTro, "Admin", StringComparison.OrdinalIgnoreCase);
    public bool IsQuanLy => string.Equals(VaiTro, "QuanLy", StringComparison.OrdinalIgnoreCase);
    public bool IsCuDan => string.Equals(VaiTro, "CuDan", StringComparison.OrdinalIgnoreCase);
    public bool IsStaff => IsAdmin || IsQuanLy;

    public void SetSession(AuthResponse auth)
    {
        Token = auth.Token;
        MaNguoiDung = auth.MaNguoiDung;
        TenDangNhap = auth.TenDangNhap;
        HoTen = auth.HoTen;
        VaiTro = auth.VaiTro;
    }

    public void Clear()
    {
        Token = null;
        MaNguoiDung = 0;
        TenDangNhap = string.Empty;
        HoTen = string.Empty;
        VaiTro = string.Empty;
    }
}
