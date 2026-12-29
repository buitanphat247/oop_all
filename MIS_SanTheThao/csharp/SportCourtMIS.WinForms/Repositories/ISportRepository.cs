using SportCourtMIS.WinForms.Models;

namespace SportCourtMIS.WinForms.Repositories;

/// <summary>
/// Giao diện trừu tượng truy cập dữ liệu (Demo Mode JSON cục bộ hoặc API Mode REST Spring Boot).
/// </summary>
public interface ISportRepository
{
    Task<bool> TestConnectionAsync();
    Task<AuthResponse> LoginAsync(string username, string password);
    Task ChangePasswordAsync(ChangePasswordRequest req);

    Task<List<VaiTroDto>> ListRolesAsync();
    Task<List<UserDto>> ListUsersAsync();
    Task<List<UserDto>> ListManagersAsync();
    Task<UserDto> CreateUserAsync(CreateUserRequest req);
    Task<UserDto> ToggleUserStatusAsync(int userId, bool active);

    Task<List<CumSanDto>> ListCumSanAsync();
    Task<CumSanDto> CreateCumSanAsync(CumSanRequest req);
    Task<CumSanDto> UpdateCumSanAsync(int id, CumSanRequest req);
    Task DeleteCumSanAsync(int id);

    Task<List<SanDto>> ListSanAsync(int? maCum = null);
    Task<List<SanDto>> FindAvailableCourtsAsync(int? maCum, string? loaiSan, string ngayDat, string gioBd, string gioKt);
    Task<SanDto> CreateSanAsync(SanRequest req);
    Task<SanDto> UpdateSanAsync(int id, SanRequest req);
    Task DeleteSanAsync(int id);

    Task<List<KhungGioGiaDto>> ListKhungGioAsync(int? maCum = null);
    Task<KhungGioGiaDto> CreateKhungGioAsync(KhungGioGiaRequest req);
    Task<KhungGioGiaDto> UpdateKhungGioAsync(int id, KhungGioGiaRequest req);
    Task DeleteKhungGioAsync(int id);

    Task<List<KhachHangDto>> SearchKhachHangAsync(string? keyword = null);
    Task<KhachHangDto> CreateKhachHangAsync(KhachHangRequest req);
    Task<KhachHangDto> UpdateKhachHangAsync(int id, KhachHangRequest req);
    Task DeleteKhachHangAsync(int id);

    Task<List<DatSanDto>> ListDatSanAsync(string? ngay = null);
    Task<DatSanDto> CreateDatSanAsync(DatSanRequest req);
    Task<DatSanDto> UpdateDatSanStatusAsync(int id, UpdateDatSanStatusRequest req);
    Task<DatSanDto> CancelDatSanAsync(int id, string? lyDo = null);

    Task<List<DungCuDto>> ListDungCuAsync(int? maCum = null);
    Task<DungCuDto> CreateDungCuAsync(DungCuRequest req);
    Task<DungCuDto> UpdateDungCuAsync(int id, DungCuRequest req);
    Task DeleteDungCuAsync(int id);

    Task<List<ThueDungCuDto>> ListThueDungCuAsync(int? maDatSan = null);
    Task<ThueDungCuDto> RentDungCuAsync(ThueDungCuRequest req);
    Task<ThueDungCuDto> ReturnDungCuAsync(int id, HoanTraDungCuRequest req);

    Task<List<HoaDonDto>> ListHoaDonAsync();
    Task<HoaDonDto> GetHoaDonAsync(int id);
    Task<HoaDonDto> CreateHoaDonFromBookingAsync(int maDatSan, TaoHoaDonRequest? req = null);
    Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req);

    Task<List<BaoTriDto>> ListBaoTriAsync();
    Task<BaoTriDto> CreateBaoTriAsync(BaoTriRequest req);
    Task<BaoTriDto> ProcessBaoTriAsync(int id, XuLyBaoTriRequest req);

    Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null);
    Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req);
}
