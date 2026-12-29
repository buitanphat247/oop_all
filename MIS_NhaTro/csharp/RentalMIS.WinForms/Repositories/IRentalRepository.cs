using RentalMIS.WinForms.Models;

namespace RentalMIS.WinForms.Repositories;

/// <summary>
/// Interface trừu tượng nguồn dữ liệu MIS Nhà Trọ (Demo JSON cục bộ vs REST API Spring Boot 8081).
/// </summary>
public interface IRentalRepository
{
    Task<AuthResponse> LoginAsync(string username, string password);
    Task ChangePasswordAsync(ChangePasswordRequest req);
    Task<List<VaiTroDto>> ListRolesAsync();
    Task<List<UserDto>> ListUsersAsync();
    Task<List<UserDto>> ListManagersAsync();
    Task<UserDto> CreateUserAsync(CreateUserRequest req);
    Task<UserDto> ToggleUserStatusAsync(int userId, bool active);

    Task<List<KhuTroDto>> ListKhuTroAsync();
    Task<KhuTroDto> CreateKhuTroAsync(KhuTroRequest req);
    Task<KhuTroDto> UpdateKhuTroAsync(int id, KhuTroRequest req);
    Task DeleteKhuTroAsync(int id);

    Task<List<PhongDto>> ListPhongAsync(int? maKhu = null);
    Task<List<PhongDto>> FindAvailableRoomsAsync(int? maKhu, string? tuNgay, string? denNgay);
    Task<PhongDto> CreatePhongAsync(PhongRequest req);
    Task<PhongDto> UpdatePhongAsync(int id, PhongRequest req);
    Task DeletePhongAsync(int id);

    Task<List<CuDanDto>> SearchCuDanAsync(string? keyword = null);
    Task<CuDanDto> CreateCuDanAsync(CuDanRequest req);
    Task<CuDanDto> UpdateCuDanAsync(int id, CuDanRequest req);
    Task DeleteCuDanAsync(int id);

    Task<List<HopDongDto>> ListHopDongAsync();
    Task<HopDongDto> CreateHopDongAsync(HopDongRequest req);
    Task<HopDongDto> GiaHanHopDongAsync(int id, GiaHanHopDongRequest req);
    Task<HopDongDto> ThanhLyHopDongAsync(int id, ThanhLyHopDongRequest req);

    Task<List<DichVuDto>> ListDichVuAsync();
    Task<DichVuDto> CreateDichVuAsync(DichVuRequest req);
    Task<DichVuDto> UpdateDichVuAsync(int id, DichVuRequest req);
    Task<List<DangKyDichVuDto>> ListDangKyDichVuAsync(int maHopDong);
    Task<DangKyDichVuDto> RegisterServiceAsync(DangKyDichVuRequest req);
    Task<DangKyDichVuDto> CancelServiceAsync(int maDangKy);

    Task<List<ChiSoDto>> ListChiSoAsync(int thang, int nam);
    Task<List<ChiSoDto>> RecordBatchChiSoAsync(List<ChiSoRequest> items);

    Task<List<HoaDonDto>> ListHoaDonAsync();
    Task<HoaDonDto> GetHoaDonAsync(int id);
    Task<BatchHoaDonResultDto> GenerateBatchHoaDonAsync(GenerateBatchHoaDonRequest req);
    Task<HoaDonDto> PhatHanhHoaDonAsync(int id);
    Task<List<ThanhToanDto>> ListThanhToanAsync();
    Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req);

    Task<List<SuCoDto>> ListSuCoAsync();
    Task<SuCoDto> CreateSuCoAsync(SuCoRequest req);
    Task<SuCoDto> ProcessSuCoAsync(int id, XuLySuCoRequest req);
    Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null);
    Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req);
}
