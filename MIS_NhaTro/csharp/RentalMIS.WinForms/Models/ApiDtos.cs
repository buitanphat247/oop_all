namespace RentalMIS.WinForms.Models;

public sealed class ApiException(int statusCode, string message) : Exception(message)
{
    public int StatusCode { get; } = statusCode;
}

public sealed class ApiErrorResponse
{
    public int Status { get; set; }
    public string? Error { get; set; }
    public string? Message { get; set; }
}

// ==================== AUTH & USERS ====================
public sealed record LoginRequest(string TenDangNhap, string MatKhau);

public sealed record AuthResponse(
    string Token,
    int MaNguoiDung,
    string TenDangNhap,
    string HoTen,
    string VaiTro
);

public sealed record CreateUserRequest(
    string VaiTro,
    string TenDangNhap,
    string MatKhau,
    string HoTen,
    string? Email,
    string? SoDienThoai
);

public sealed record UserDto(
    int MaNguoiDung,
    string TenDangNhap,
    string HoTen,
    string? Email,
    string? SoDienThoai,
    string TenVaiTro,
    bool TrangThai,
    DateTime? NgayTao
);

// ==================== PROPERTY & RESIDENT ====================
public sealed record KhuTroRequest(
    string TenKhu,
    string DiaChi,
    int MaQuanLy,
    string? SoDienThoai,
    bool? TrangThai
);

public sealed record KhuTroDto(
    int MaKhu,
    string TenKhu,
    string DiaChi,
    int MaQuanLy,
    string TenQuanLy,
    string? SoDienThoai,
    bool TrangThai,
    DateTime? NgayTao
);

public sealed record PhongRequest(
    int MaKhu,
    string SoPhong,
    decimal DienTich,
    decimal GiaPhong,
    short SucChua,
    string? TrangThai,
    string? MoTa
);

public sealed record PhongDto(
    int MaPhong,
    int MaKhu,
    string TenKhu,
    string SoPhong,
    decimal DienTich,
    decimal GiaPhong,
    short SucChua,
    string TrangThai,
    string? MoTa
);

public sealed record CuDanRequest(
    string HoTen,
    string Cccd,
    string NgaySinh,
    string GioiTinh,
    string SoDienThoai,
    string? DiaChiThuongTru,
    int? MaNguoiDung,
    bool? TrangThai
);

public sealed record CuDanDto(
    int MaCuDan,
    int? MaNguoiDung,
    string HoTen,
    string Cccd,
    string NgaySinh,
    string GioiTinh,
    string SoDienThoai,
    string? DiaChiThuongTru,
    bool TrangThai,
    DateTime? NgayTao
);

// ==================== CONTRACTS & SERVICES ====================
public sealed record HopDongRequest(
    int MaPhong,
    int MaCuDan,
    string? SoHopDong,
    string NgayBatDau,
    string NgayKetThuc,
    decimal GiaThue,
    decimal? TienCoc,
    string? GhiChu
);

public sealed record GiaHanHopDongRequest(string NgayKetThucMoi, decimal? GiaThueMoi, string? GhiChu);
public sealed record ThanhLyHopDongRequest(string? NgayThanhLy, string? GhiChu);

public sealed record HopDongDto(
    int MaHopDong,
    string SoHopDong,
    int MaPhong,
    string SoPhong,
    int MaKhu,
    string TenKhu,
    int MaCuDan,
    string TenCuDan,
    string SoDienThoai,
    string NgayLap,
    string NgayBatDau,
    string NgayKetThuc,
    decimal GiaThue,
    decimal TienCoc,
    string TrangThai,
    string? NgayThanhLy,
    string? GhiChu
);

public sealed record DichVuRequest(
    string TenDichVu,
    string LoaiDichVu,
    string DonViTinh,
    decimal DonGia,
    bool? TrangThai,
    string? MoTa
);

public sealed record DichVuDto(
    int MaDichVu,
    string TenDichVu,
    string LoaiDichVu,
    string DonViTinh,
    decimal DonGia,
    bool TrangThai,
    string? MoTa
);

public sealed record DangKyDichVuRequest(
    int MaHopDong,
    int MaDichVu,
    string? NgayBatDau,
    decimal? DonGiaApDung,
    int? SoLuong
);

public sealed record DangKyDichVuDto(
    int MaDangKy,
    int MaHopDong,
    string SoHopDong,
    int MaDichVu,
    string TenDichVu,
    string LoaiDichVu,
    string DonViTinh,
    string NgayBatDau,
    string? NgayKetThuc,
    decimal DonGiaApDung,
    int SoLuong,
    string TrangThai
);

// ==================== METER, INVOICES & PAYMENTS ====================
public sealed record ChiSoRequest(
    int MaPhong,
    int Thang,
    int Nam,
    int? DienCu,
    int DienMoi,
    int? NuocCu,
    int NuocMoi
);

public sealed record ChiSoDto(
    int MaChiSo,
    int MaPhong,
    string SoPhong,
    string TenKhu,
    int Thang,
    int Nam,
    int DienCu,
    int DienMoi,
    int SoKwh,
    int NuocCu,
    int NuocMoi,
    int SoKhoiNuoc,
    DateTime? NgayGhi,
    string NguoiGhi
);

public sealed record GenerateBatchHoaDonRequest(int? MaKhu, int Thang, int Nam, string? HanThanhToan);

public sealed record BatchHoaDonResultDto(int CreatedCount, int SkippedCount, List<HoaDonDto> CreatedInvoices);

public sealed record ChiTietHoaDonDto(
    int MaChiTiet,
    string LoaiKhoan,
    string TenKhoan,
    decimal SoLuong,
    decimal DonGia,
    decimal ThanhTien
);

public sealed record ThanhToanRequest(decimal SoTien, string PhuongThuc, string? GhiChu);

public sealed record ThanhToanDto(
    int MaThanhToan,
    int MaHoaDon,
    string MaBienLai,
    decimal SoTien,
    string PhuongThuc,
    DateTime? NgayThanhToan,
    string NguoiThu,
    string? GhiChu
);

public sealed record HoaDonDto(
    int MaHoaDon,
    int MaHopDong,
    string SoHopDong,
    string SoPhong,
    string TenKhu,
    string TenCuDan,
    int Thang,
    int Nam,
    string NgayLap,
    string HanThanhToan,
    decimal TongTien,
    decimal DaThu,
    decimal ConNo,
    string TrangThai,
    List<ChiTietHoaDonDto> ChiTiet,
    List<ThanhToanDto> ThanhToan
);

// ==================== OPERATIONS & REPORTS ====================
public sealed record SuCoRequest(int MaPhong, int? MaCuDan, string TieuDe, string MoTa, int MucUuTien);
public sealed record XuLySuCoRequest(int? MaNguoiXuLy, string TrangThai, decimal? ChiPhi);

public sealed record SuCoDto(
    int MaSuCo,
    int MaPhong,
    string SoPhong,
    string TenKhu,
    int? MaCuDan,
    string? TenCuDan,
    string TieuDe,
    string MoTa,
    int MucUuTien,
    string TenMucUuTien,
    string TrangThai,
    string? NguoiXuLy,
    DateTime? NgayBao,
    DateTime? NgayHoanTat,
    decimal ChiPhi
);

public sealed record ThongBaoRequest(
    string TieuDe,
    string NoiDung,
    string DoiTuong,
    int? MaKhu,
    int? MaPhong,
    string NgayBatDau,
    string NgayKetThuc,
    string? TrangThai
);

public sealed record ThongBaoDto(
    int MaThongBao,
    string TieuDe,
    string NoiDung,
    string DoiTuong,
    int? MaKhu,
    int? MaPhong,
    string NgayBatDau,
    string NgayKetThuc,
    string TrangThai,
    string NguoiDang
);

public sealed record KhuTroStatDto(int MaKhu, string TenKhu, int TongPhong, int PhongDangThue, decimal TyLeLapDay);

public sealed record TongHopThangDto(
    int Nam,
    int Thang,
    decimal DoanhThuThucThu,
    decimal CongNoCuoiKy,
    int SoSuCoPhatSinh,
    decimal TongChiPhiBaoTri
);

public sealed record DoanhThuThangDto(int Nam, int Thang, decimal DoanhThuThucThu);

public sealed record HopDongSapHetHanDto(
    int MaHopDong,
    string SoHopDong,
    string TenKhu,
    string SoPhong,
    string TenCuDan,
    string SoDienThoai,
    string NgayKetThuc,
    int SoNgayConLai
);

public sealed record CongNoDto(
    int MaHoaDon,
    string SoHopDong,
    string SoPhong,
    string TenCuDan,
    string SoDienThoai,
    int Thang,
    int Nam,
    string HanThanhToan,
    decimal TongTien,
    decimal DaThu,
    decimal ConNo
);

public sealed record DashboardDto(
    List<KhuTroStatDto> KhuTroStats,
    TongHopThangDto? TongHopThang,
    List<DoanhThuThangDto> DoanhThu12Thang,
    List<HopDongSapHetHanDto> HopDongSapHetHan,
    List<CongNoDto> HoaDonQuaHan
);
