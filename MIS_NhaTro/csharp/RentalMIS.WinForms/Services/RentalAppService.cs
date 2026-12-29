using RentalMIS.WinForms.Config;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Repositories;

namespace RentalMIS.WinForms.Services;

/// <summary>
/// Service điều phối trung tâm của RentalMIS WinForms (Demo JSON vs REST API + KPI &amp; Biểu đồ MIS).
/// </summary>
public sealed class RentalAppService : IRentalRepository
{
    private readonly ApiClient _apiRepo;
    private readonly DemoRentalRepository _demoRepo;

    public RentalAppService(ApiClient apiRepo, AuthSessionService session)
    {
        _apiRepo = apiRepo;
        _demoRepo = new DemoRentalRepository(session);
    }

    private IRentalRepository Repo => AppConfig.Current.RunMode == AppRunMode.Api ? _apiRepo : _demoRepo;

    public void ResetDemoData() => _demoRepo.ResetToSeed();
    public Task<bool> TestConnectionAsync() => _apiRepo.TestConnectionAsync();
    public Task<AuthResponse> LoginAsync(string username, string password) => Repo.LoginAsync(username, password);
    public Task ChangePasswordAsync(ChangePasswordRequest req) => Repo.ChangePasswordAsync(req);
    public Task<List<VaiTroDto>> ListRolesAsync() => Repo.ListRolesAsync();
    public Task<List<UserDto>> ListUsersAsync() => Repo.ListUsersAsync();
    public Task<List<UserDto>> ListManagersAsync() => Repo.ListManagersAsync();
    public Task<UserDto> CreateUserAsync(CreateUserRequest req) => Repo.CreateUserAsync(req);
    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active) => Repo.ToggleUserStatusAsync(userId, active);
    public Task<List<KhuTroDto>> ListKhuTroAsync() => Repo.ListKhuTroAsync();
    public Task<KhuTroDto> CreateKhuTroAsync(KhuTroRequest req) => Repo.CreateKhuTroAsync(req);
    public Task<KhuTroDto> UpdateKhuTroAsync(int id, KhuTroRequest req) => Repo.UpdateKhuTroAsync(id, req);
    public Task DeleteKhuTroAsync(int id) => Repo.DeleteKhuTroAsync(id);
    public Task<List<PhongDto>> ListPhongAsync(int? maKhu = null) => Repo.ListPhongAsync(maKhu);
    public Task<List<PhongDto>> FindAvailableRoomsAsync(int? maKhu, string? tuNgay, string? denNgay) => Repo.FindAvailableRoomsAsync(maKhu, tuNgay, denNgay);
    public Task<PhongDto> CreatePhongAsync(PhongRequest req) => Repo.CreatePhongAsync(req);
    public Task<PhongDto> UpdatePhongAsync(int id, PhongRequest req) => Repo.UpdatePhongAsync(id, req);
    public Task DeletePhongAsync(int id) => Repo.DeletePhongAsync(id);
    public Task<List<CuDanDto>> SearchCuDanAsync(string? keyword = null) => Repo.SearchCuDanAsync(keyword);
    public Task<CuDanDto> CreateCuDanAsync(CuDanRequest req) => Repo.CreateCuDanAsync(req);
    public Task<CuDanDto> UpdateCuDanAsync(int id, CuDanRequest req) => Repo.UpdateCuDanAsync(id, req);
    public Task DeleteCuDanAsync(int id) => Repo.DeleteCuDanAsync(id);
    public Task<List<HopDongDto>> ListHopDongAsync() => Repo.ListHopDongAsync();
    public Task<HopDongDto> CreateHopDongAsync(HopDongRequest req) => Repo.CreateHopDongAsync(req);
    public Task<HopDongDto> GiaHanHopDongAsync(int id, GiaHanHopDongRequest req) => Repo.GiaHanHopDongAsync(id, req);
    public Task<HopDongDto> ThanhLyHopDongAsync(int id, ThanhLyHopDongRequest req) => Repo.ThanhLyHopDongAsync(id, req);
    public Task<List<DichVuDto>> ListDichVuAsync() => Repo.ListDichVuAsync();
    public Task<DichVuDto> CreateDichVuAsync(DichVuRequest req) => Repo.CreateDichVuAsync(req);
    public Task<DichVuDto> UpdateDichVuAsync(int id, DichVuRequest req) => Repo.UpdateDichVuAsync(id, req);
    public Task<List<DangKyDichVuDto>> ListDangKyDichVuAsync(int maHopDong) => Repo.ListDangKyDichVuAsync(maHopDong);
    public Task<DangKyDichVuDto> RegisterServiceAsync(DangKyDichVuRequest req) => Repo.RegisterServiceAsync(req);
    public Task<DangKyDichVuDto> CancelServiceAsync(int maDangKy) => Repo.CancelServiceAsync(maDangKy);
    public Task<List<ChiSoDto>> ListChiSoAsync(int thang, int nam) => Repo.ListChiSoAsync(thang, nam);
    public Task<List<ChiSoDto>> RecordBatchChiSoAsync(List<ChiSoRequest> items) => Repo.RecordBatchChiSoAsync(items);
    public Task<List<HoaDonDto>> ListHoaDonAsync() => Repo.ListHoaDonAsync();
    public Task<HoaDonDto> GetHoaDonAsync(int id) => Repo.GetHoaDonAsync(id);
    public Task<BatchHoaDonResultDto> GenerateBatchHoaDonAsync(GenerateBatchHoaDonRequest req) => Repo.GenerateBatchHoaDonAsync(req);
    public Task<HoaDonDto> PhatHanhHoaDonAsync(int id) => Repo.PhatHanhHoaDonAsync(id);
    public Task<List<ThanhToanDto>> ListThanhToanAsync() => Repo.ListThanhToanAsync();
    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req) => Repo.RecordPaymentAsync(maHoaDon, req);
    public Task<List<SuCoDto>> ListSuCoAsync() => Repo.ListSuCoAsync();
    public Task<SuCoDto> CreateSuCoAsync(SuCoRequest req) => Repo.CreateSuCoAsync(req);
    public Task<SuCoDto> ProcessSuCoAsync(int id, XuLySuCoRequest req) => Repo.ProcessSuCoAsync(id, req);
    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null) => Repo.ListThongBaoHieuLucAsync(ngay);
    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req) => Repo.CreateThongBaoAsync(req);

    public async Task<(RentalDashboardKpi Kpi, Dictionary<int, decimal> Rev12, Dictionary<int, decimal> Debt12, Dictionary<string, decimal> RevKhu)> ComputeDashboardAsync(int year, bool isStaff)
    {
        List<KhuTroDto> khus = await ListKhuTroAsync();
        List<PhongDto> phongs = await ListPhongAsync();
        List<CuDanDto> cudans = isStaff ? await SearchCuDanAsync() : [];
        List<HopDongDto> hds = await ListHopDongAsync();
        List<HoaDonDto> invs = await ListHoaDonAsync();
        List<SuCoDto> suCos = await ListSuCoAsync();

        DateTime today = DateTime.Today;
        DateTime plus30 = today.AddDays(30);

        HashSet<int> rentedRooms = hds.Where(h => h.TrangThai == "HieuLuc").Select(h => h.MaPhong).ToHashSet();
        int readyCount = phongs.Count(p => p.TrangThai == "SanSang");
        int rentedCount = phongs.Count(p => p.TrangThai == "SanSang" && rentedRooms.Contains(p.MaPhong));

        var kpi = new RentalDashboardKpi
        {
            TongKhuTro = khus.Count,
            TongPhong = phongs.Count,
            PhongTrong = Math.Max(0, readyCount - rentedCount),
            PhongDangThue = rentedCount,
            PhongBaoTri = phongs.Count(p => p.TrangThai == "BaoTri"),
            TyLeLapDay = phongs.Count > 0 ? rentedCount * 100.0 / phongs.Count : 0,
            TongCuDan = cudans.Count,
            HopDongSapHetHan = hds.Count(h => h.TrangThai == "HieuLuc" && DateTime.TryParse(h.NgayKetThuc, out DateTime dt) && dt >= today && dt <= plus30),
            HoaDonChuaTT = invs.Count(i => i.ConNo > 0),
            TongDoanhThu = invs.Sum(i => i.DaThu),
            TongCongNo = invs.Sum(i => i.ConNo),
            SuCoChuaXuLy = suCos.Count(s => s.TrangThai != "HoanTat")
        };

        var rev12 = Enumerable.Range(1, 12).ToDictionary(m => m, _ => 0m);
        var debt12 = Enumerable.Range(1, 12).ToDictionary(m => m, _ => 0m);
        int targetYear = invs.Any(i => i.Nam == year) ? year : year - 1;
        foreach (HoaDonDto inv in invs.Where(i => i.Nam == targetYear))
        {
            if (inv.Thang is >= 1 and <= 12)
            {
                rev12[inv.Thang] += inv.DaThu;
                debt12[inv.Thang] += inv.ConNo;
            }
        }

        Dictionary<string, decimal> revKhu = invs
            .GroupBy(i => i.TenKhu)
            .OrderByDescending(g => g.Sum(x => x.DaThu))
            .Take(6)
            .ToDictionary(g => g.Key, g => g.Sum(x => x.DaThu));

        return (kpi, rev12, debt12, revKhu);
    }
}
