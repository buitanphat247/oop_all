using SportCourtMIS.WinForms.Models;

namespace SportCourtMIS.WinForms.Services;

/// <summary>
/// Lưu phiên đăng nhập JWT và kiểm tra quyền hiển thị theo vai trò trên client.
/// </summary>
public sealed class AuthSessionService
{
    public string BaseUrl { get; set; } = "http://localhost:8080";
    public string? Token { get; private set; }
    public int MaNguoiDung { get; private set; }
    public string TenDangNhap { get; private set; } = string.Empty;
    public string HoTen { get; private set; } = string.Empty;
    public string VaiTro { get; private set; } = string.Empty;

    public bool IsAuthenticated => !string.IsNullOrWhiteSpace(Token);
    public bool IsAdmin => string.Equals(VaiTro, "Admin", StringComparison.OrdinalIgnoreCase);
    public bool IsQuanLy => string.Equals(VaiTro, "QuanLy", StringComparison.OrdinalIgnoreCase);
    public bool IsKhachHang => string.Equals(VaiTro, "KhachHang", StringComparison.OrdinalIgnoreCase);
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
