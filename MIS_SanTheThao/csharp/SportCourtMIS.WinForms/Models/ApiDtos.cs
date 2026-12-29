namespace SportCourtMIS.WinForms.Models;

/// <summary>
/// Ngoại lệ chuẩn hóa từ REST API Spring Boot (chứa HTTP status và thông điệp nghiệp vụ).
/// </summary>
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

// ==================== CATALOG ====================
public sealed record CumSanRequest(
    string TenCum,
    string DiaChi,
    int MaQuanLy,
    string? SoDienThoai,
    string GioMoCua,
    string GioDongCua,
    bool? TrangThai
);

public sealed record CumSanDto(
    int MaCum,
    string TenCum,
    string DiaChi,
    int MaQuanLy,
    string TenQuanLy,
    string? SoDienThoai,
    string GioMoCua,
    string GioDongCua,
    bool TrangThai
);

public sealed record SanRequest(
    int MaCum,
    string MaSoSan,
    string LoaiSan,
    decimal GiaCoBan,
    string? TrangThai,
    string? MoTa
);

public sealed record SanDto(
    int MaSan,
    int MaCum,
    string TenCum,
    string MaSoSan,
    string LoaiSan,
    decimal GiaCoBan,
    string TrangThai,
    string? MoTa
);

public sealed record KhungGioGiaRequest(
    int MaCum,
    string LoaiSan,
    string LoaiNgay,
    string TenKhungGio,
    string GioBatDau,
    string GioKetThuc,
    decimal DonGiaGio,
    bool? TrangThai
);

public sealed record KhungGioGiaDto(
    int MaKhungGio,
    int MaCum,
    string TenCum,
    string LoaiSan,
    string LoaiNgay,
    string TenKhungGio,
    string GioBatDau,
    string GioKetThuc,
    decimal DonGiaGio,
    bool TrangThai
);

public sealed record KhachHangRequest(
    string HoTen,
    string SoDienThoai,
    string? Cccd,
    string? GioiTinh,
    string? HangThanhVien,
    int? MaNguoiDung,
    bool? TrangThai
);

public sealed record KhachHangDto(
    int MaKhachHang,
    int? MaNguoiDung,
    string HoTen,
    string SoDienThoai,
    string? Cccd,
    string? GioiTinh,
    string HangThanhVien,
    bool TrangThai,
    DateTime? NgayTao
);

// ==================== BOOKING & EQUIPMENT ====================
public sealed record ThueDungCuItemRequest(int MaDungCu, int SoLuong, string? GhiChu);

public sealed record DatSanRequest(
    int MaSan,
    int MaKhachHang,
    string NgayDat,
    string GioBatDau,
    string GioKetThuc,
    decimal? TienCoc,
    string? GhiChu,
    List<ThueDungCuItemRequest>? DungCuKemTheo
);

public sealed record DatSanDto(
    int MaDatSan,
    string MaPhieuDat,
    int MaSan,
    string MaSoSan,
    int MaCum,
    string TenCum,
    string LoaiSan,
    int MaKhachHang,
    string TenKhachHang,
    string SoDienThoai,
    string NgayDat,
    string GioBatDau,
    string GioKetThuc,
    decimal TienSan,
    decimal TienCoc,
    string TrangThai,
    DateTime? NgayTao,
    string? GhiChu
);

public sealed record UpdateDatSanStatusRequest(string TrangThai, string? GhiChu);

public sealed record DungCuRequest(
    int MaCum,
    string TenDungCu,
    string LoaiDungCu,
    int SoLuongTong,
    int SoLuongKhaDung,
    decimal DonGiaThue,
    decimal GiaBoiThuong,
    bool? TrangThai
);

public sealed record DungCuDto(
    int MaDungCu,
    int MaCum,
    string TenCum,
    string TenDungCu,
    string LoaiDungCu,
    int SoLuongTong,
    int SoLuongKhaDung,
    decimal DonGiaThue,
    decimal GiaBoiThuong,
    bool TrangThai
);

public sealed record ThueDungCuRequest(int MaDatSan, int MaDungCu, int SoLuong, string? GhiChu);

public sealed record HoanTraDungCuRequest(string TrangThai, string? GhiChu);

public sealed record ThueDungCuDto(
    int MaThue,
    int MaDatSan,
    string MaPhieuDat,
    int MaDungCu,
    string TenDungCu,
    int SoLuong,
    decimal DonGiaApDung,
    DateTime? ThoiGianGiao,
    DateTime? ThoiGianTra,
    string TrangThai,
    string? GhiChu
);

// ==================== BILLING & PAYMENT ====================
public sealed record PhuThuRequest(string TenKhoan, decimal SoLuong, decimal DonGia);

public sealed record TaoHoaDonRequest(
    string? HanThanhToan,
    bool? DoiTruTienCoc,
    string? PhuongThucCoc,
    List<PhuThuRequest>? PhuThu
);

public sealed record ChiTietHoaDonDto(
    int MaChiTiet,
    int? MaThue,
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
    int MaDatSan,
    string MaPhieuDat,
    string TenKhachHang,
    DateTime? NgayLap,
    string? HanThanhToan,
    decimal TongTien,
    decimal DaThu,
    decimal ConNo,
    string TrangThai,
    List<ChiTietHoaDonDto> ChiTiet,
    List<ThanhToanDto> ThanhToan
);

// ==================== OPERATIONS & REPORTS ====================
public sealed record BaoTriRequest(
    int? MaSan,
    int? MaDungCu,
    string TieuDe,
    string MoTa,
    int MucUuTien
);

public sealed record XuLyBaoTriRequest(int? MaNguoiXuLy, string TrangThai, decimal? ChiPhi);

public sealed record BaoTriDto(
    int MaBaoTri,
    int? MaSan,
    int? MaDungCu,
    string DoiTuongBaoTri,
    string TenCum,
    string TieuDe,
    string MoTa,
    int MucUuTien,
    string TenMucUuTien,
    string TrangThai,
    string NguoiBao,
    string? NguoiXuLy,
    DateTime? NgayBao,
    DateTime? NgayHoanTat,
    decimal? ChiPhi
);

public sealed record ThongBaoRequest(
    string TieuDe,
    string NoiDung,
    string DoiTuong,
    int? MaCum,
    int? MaKhachHang,
    string NgayBatDau,
    string NgayKetThuc,
    string? TrangThai
);

public sealed record ThongBaoDto(
    int MaThongBao,
    string TieuDe,
    string NoiDung,
    string DoiTuong,
    int? MaCum,
    int? MaKhachHang,
    string NgayBatDau,
    string NgayKetThuc,
    string TrangThai,
    string NguoiDang
);

public sealed record CumSanStatDto(
    int MaCum,
    string TenCum,
    int TongSan,
    int SanSanSang,
    int SanBaoTri,
    int SoSanCauLong,
    int SoSanPickleball
);

public sealed record TongHopThangDto(
    int Nam,
    int Thang,
    decimal DoanhThuThucThu,
    decimal CongNoCuoiKy,
    int SoPhieuBaoTri,
    decimal TongChiPhiBaoTri
);

public sealed record DoanhThuThangDto(int Nam, int Thang, decimal DoanhThuThucThu);

public sealed record CongNoDto(
    int MaHoaDon,
    string MaPhieuDat,
    string TenKhachHang,
    string SoDienThoai,
    string? HanThanhToan,
    decimal TongTien,
    decimal DaThu,
    decimal ConNo
);

public sealed record CoCauKhoanThuDto(string LoaiKhoan, int SoDong, decimal TongGiaTri);

public sealed record DashboardDto(
    List<CumSanStatDto> CumSanStats,
    TongHopThangDto? TongHopThang,
    List<DoanhThuThangDto> DoanhThu12Thang,
    List<CongNoDto> HoaDonQuaHan,
    List<CoCauKhoanThuDto> CoCauKhoanThu
);
