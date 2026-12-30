using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Repositories;

namespace SportCourtMIS.WinForms.Services;

/// <summary>
/// Service điều phối trung tâm của SportCourtMIS WinForms (chọn Demo Mode vs API Mode &amp; tính toán KPI/Biểu đồ MIS).
/// </summary>
public sealed class SportAppService : ISportRepository
{
    private readonly ApiClient _apiRepo;
    private readonly DemoSportRepository _demoRepo;

    public SportAppService(ApiClient apiRepo, AuthSessionService session)
    {
        _apiRepo = apiRepo;
        _demoRepo = new DemoSportRepository(session);
    }

    private ISportRepository Repo => AppConfig.Current.RunMode == AppRunMode.Api ? _apiRepo : _demoRepo;

    public void PreloadDemoData() => _demoRepo.Preload();
    public void ResetDemoData() => _demoRepo.ResetToSeed();
    public Task<bool> TestConnectionAsync() => _apiRepo.TestConnectionAsync();
    public Task<AuthResponse> LoginAsync(string username, string password) => Repo.LoginAsync(username, password);
    public Task ChangePasswordAsync(ChangePasswordRequest req) => Repo.ChangePasswordAsync(req);
    public Task<List<VaiTroDto>> ListRolesAsync() => Repo.ListRolesAsync();
    public Task<List<UserDto>> ListUsersAsync() => Repo.ListUsersAsync();
    public Task<List<UserDto>> ListManagersAsync() => Repo.ListManagersAsync();
    public Task<UserDto> CreateUserAsync(CreateUserRequest req) => Repo.CreateUserAsync(req);
    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active) => Repo.ToggleUserStatusAsync(userId, active);
    public Task<List<CumSanDto>> ListCumSanAsync() => Repo.ListCumSanAsync();
    public Task<CumSanDto> CreateCumSanAsync(CumSanRequest req) => Repo.CreateCumSanAsync(req);
    public Task<CumSanDto> UpdateCumSanAsync(int id, CumSanRequest req) => Repo.UpdateCumSanAsync(id, req);
    public Task DeleteCumSanAsync(int id) => Repo.DeleteCumSanAsync(id);
    public Task<List<SanDto>> ListSanAsync(int? maCum = null) => Repo.ListSanAsync(maCum);
    public Task<List<SanDto>> FindAvailableCourtsAsync(int? maCum, string? loaiSan, string ngayDat, string gioBd, string gioKt) =>
        Repo.FindAvailableCourtsAsync(maCum, loaiSan, ngayDat, gioBd, gioKt);
    public Task<SanDto> CreateSanAsync(SanRequest req) => Repo.CreateSanAsync(req);
    public Task<SanDto> UpdateSanAsync(int id, SanRequest req) => Repo.UpdateSanAsync(id, req);
    public Task DeleteSanAsync(int id) => Repo.DeleteSanAsync(id);
    public Task<List<KhungGioGiaDto>> ListKhungGioAsync(int? maCum = null) => Repo.ListKhungGioAsync(maCum);
    public Task<KhungGioGiaDto> CreateKhungGioAsync(KhungGioGiaRequest req) => Repo.CreateKhungGioAsync(req);
    public Task<KhungGioGiaDto> UpdateKhungGioAsync(int id, KhungGioGiaRequest req) => Repo.UpdateKhungGioAsync(id, req);
    public Task DeleteKhungGioAsync(int id) => Repo.DeleteKhungGioAsync(id);
    public Task<List<KhachHangDto>> SearchKhachHangAsync(string? keyword = null) => Repo.SearchKhachHangAsync(keyword);
    public Task<KhachHangDto> CreateKhachHangAsync(KhachHangRequest req) => Repo.CreateKhachHangAsync(req);
    public Task<KhachHangDto> UpdateKhachHangAsync(int id, KhachHangRequest req) => Repo.UpdateKhachHangAsync(id, req);
    public Task DeleteKhachHangAsync(int id) => Repo.DeleteKhachHangAsync(id);
    public Task<List<DatSanDto>> ListDatSanAsync(string? ngay = null) => Repo.ListDatSanAsync(ngay);
    public Task<DatSanDto> CreateDatSanAsync(DatSanRequest req) => Repo.CreateDatSanAsync(req);
    public Task<DatSanDto> UpdateDatSanStatusAsync(int id, UpdateDatSanStatusRequest req) => Repo.UpdateDatSanStatusAsync(id, req);
    public Task<DatSanDto> CancelDatSanAsync(int id, string? lyDo = null) => Repo.CancelDatSanAsync(id, lyDo);
    public Task<List<DungCuDto>> ListDungCuAsync(int? maCum = null) => Repo.ListDungCuAsync(maCum);
    public Task<DungCuDto> CreateDungCuAsync(DungCuRequest req) => Repo.CreateDungCuAsync(req);
    public Task<DungCuDto> UpdateDungCuAsync(int id, DungCuRequest req) => Repo.UpdateDungCuAsync(id, req);
    public Task DeleteDungCuAsync(int id) => Repo.DeleteDungCuAsync(id);
    public Task<List<ThueDungCuDto>> ListThueDungCuAsync(int? maDatSan = null) => Repo.ListThueDungCuAsync(maDatSan);
    public Task<ThueDungCuDto> RentDungCuAsync(ThueDungCuRequest req) => Repo.RentDungCuAsync(req);
    public Task<ThueDungCuDto> ReturnDungCuAsync(int id, HoanTraDungCuRequest req) => Repo.ReturnDungCuAsync(id, req);
    public Task<List<HoaDonDto>> ListHoaDonAsync() => Repo.ListHoaDonAsync();
    public Task<HoaDonDto> GetHoaDonAsync(int id) => Repo.GetHoaDonAsync(id);
    public Task<HoaDonDto> CreateHoaDonFromBookingAsync(int maDatSan, TaoHoaDonRequest? req = null) => Repo.CreateHoaDonFromBookingAsync(maDatSan, req);
    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req) => Repo.RecordPaymentAsync(maHoaDon, req);
    public Task<List<BaoTriDto>> ListBaoTriAsync() => Repo.ListBaoTriAsync();
    public Task<BaoTriDto> CreateBaoTriAsync(BaoTriRequest req) => Repo.CreateBaoTriAsync(req);
    public Task<BaoTriDto> ProcessBaoTriAsync(int id, XuLyBaoTriRequest req) => Repo.ProcessBaoTriAsync(id, req);
    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null) => Repo.ListThongBaoHieuLucAsync(ngay);
    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req) => Repo.CreateThongBaoAsync(req);

    public async Task<(SportDashboardKpi Kpi, Dictionary<int, decimal> Rev12, Dictionary<string, decimal> RevType, Dictionary<string, int> TopEquip)> ComputeDashboardAsync(int year, string refDate, bool isStaff)
    {
        List<CumSanDto> cums = await ListCumSanAsync();
        List<SanDto> sans = await ListSanAsync();
        List<DatSanDto> bookings = await ListDatSanAsync();
        List<KhachHangDto> khs = isStaff ? await SearchKhachHangAsync() : [];
        List<ThueDungCuDto> rentals = isStaff ? await ListThueDungCuAsync() : [];
        List<HoaDonDto> invs = await ListHoaDonAsync();

        var kpi = new SportDashboardKpi
        {
            TongCumSan = cums.Count,
            TongSan = sans.Count,
            SanBaoTri = sans.Count(s => s.TrangThai == "BaoTri"),
            SoKhachHang = khs.Count,
            DungCuDangThue = rentals.Where(r => r.TrangThai == "DangThue").Sum(r => r.SoLuong)
        };

        HashSet<int> busy = [];
        foreach (DatSanDto d in bookings)
        {
            if (d.NgayDat == refDate && d.TrangThai != "Huy")
            {
                kpi.LuotDatHomNay++;
                if (d.TrangThai is "DangChoi" or "DaXacNhan") busy.Add(d.MaSan);
            }
        }
        int ready = sans.Count(s => s.TrangThai == "SanSang");
        kpi.SanDangSuDung = sans.Count(s => s.TrangThai == "SanSang" && busy.Contains(s.MaSan));
        kpi.SanTrongHomNay = Math.Max(0, ready - kpi.SanDangSuDung);
        kpi.TyLeSuDungPhanTram = ready == 0 ? 0 : kpi.SanDangSuDung * 100.0 / ready;

        var rev12 = Enumerable.Range(1, 12).ToDictionary(m => m, _ => 0m);
        string monthPrefix = refDate[..7];
        foreach (HoaDonDto h in invs.Where(x => x.TrangThai == "DaPhatHanh"))
        {
            kpi.TongCongNo += h.ConNo;
            if (h.NgayLap?.Year == year)
            {
                rev12[h.NgayLap.Value.Month] += h.DaThu;
                if (h.NgayLap.Value.ToString("yyyy-MM-dd") == refDate) kpi.DoanhThuHomNay += h.DaThu;
                if (h.NgayLap.Value.ToString("yyyy-MM") == monthPrefix) kpi.DoanhThuThang += h.DaThu;
            }
        }

        Dictionary<int, string> bookingType = bookings.ToDictionary(b => b.MaDatSan, b => b.LoaiSan);
        var revType = new Dictionary<string, decimal> { ["Cầu lông"] = 0m, ["Pickleball"] = 0m };
        foreach (HoaDonDto h in invs.Where(x => x.TrangThai == "DaPhatHanh"))
        {
            string key = bookingType.GetValueOrDefault(h.MaDatSan) == "Pickleball" ? "Pickleball" : "Cầu lông";
            revType[key] += h.TongTien;
        }

        Dictionary<string, int> topEquip = rentals
            .Where(r => r.TrangThai != "Huy")
            .GroupBy(r => r.TenDungCu)
            .OrderByDescending(g => g.Sum(x => x.SoLuong))
            .Take(6)
            .ToDictionary(g => g.Key, g => g.Sum(x => x.SoLuong));

        return (kpi, rev12, revType, topEquip);
    }
}
