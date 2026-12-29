using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Repositories;

namespace SportCourtMIS.WinForms.Services;

/// <summary>
/// Client giao tiếp REST API Spring Boot (tự gắn JWT Bearer và chuẩn hóa thông báo lỗi).
/// </summary>
public sealed class ApiClient : ISportRepository, IDisposable
{
    private static readonly JsonSerializerOptions JsonOptions = new()
    {
        PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
        PropertyNameCaseInsensitive = true
    };

    private readonly HttpClient _http;
    private readonly AuthSessionService _session;

    public ApiClient(AuthSessionService session)
    {
        _session = session;
        _http = new HttpClient { Timeout = TimeSpan.FromSeconds(20) };
    }

    public void Dispose() => _http.Dispose();

    private string BuildUrl(string relativePath)
    {
        string baseUrl = string.IsNullOrWhiteSpace(AppConfig.Current.ApiBaseUrl)
            ? _session.BaseUrl
            : AppConfig.Current.ApiBaseUrl;
        return $"{baseUrl.Trim().TrimEnd('/')}{relativePath}";
    }

    private async Task<T> SendAsync<T>(HttpMethod method, string relativePath, object? payload = null)
    {
        using var req = new HttpRequestMessage(method, BuildUrl(relativePath));
        if (_session.IsAuthenticated)
        {
            req.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _session.Token);
        }

        if (payload is not null)
        {
            string json = JsonSerializer.Serialize(payload, JsonOptions);
            req.Content = new StringContent(json, Encoding.UTF8, "application/json");
        }

        HttpResponseMessage res;
        try
        {
            res = await _http.SendAsync(req);
        }
        catch (HttpRequestException ex)
        {
            throw new ApiException(0, $"Không thể kết nối tới API ({_session.BaseUrl}): {ex.Message}");
        }
        catch (TaskCanceledException)
        {
            throw new ApiException(408, "Yêu cầu tới API quá thời gian chờ.");
        }

        string body = await res.Content.ReadAsStringAsync();
        if (!res.IsSuccessStatusCode)
        {
            string errorMsg = TryExtractErrorMessage(body) ?? $"Lỗi API HTTP {(int)res.StatusCode}";
            throw new ApiException((int)res.StatusCode, errorMsg);
        }

        if (string.IsNullOrWhiteSpace(body) && (typeof(T) == typeof(bool) || typeof(T) == typeof(object)))
        {
            return (T)(object)true;
        }

        T? parsed = JsonSerializer.Deserialize<T>(body, JsonOptions);
        return parsed ?? throw new ApiException((int)res.StatusCode, "Không thể đọc dữ liệu JSON từ máy chủ.");
    }

    private static string? TryExtractErrorMessage(string body)
    {
        if (string.IsNullOrWhiteSpace(body))
        {
            return null;
        }
        try
        {
            var err = JsonSerializer.Deserialize<ApiErrorResponse>(body, JsonOptions);
            return string.IsNullOrWhiteSpace(err?.Message) ? err?.Error : err.Message;
        }
        catch
        {
            return body.Length > 200 ? body[..200] : body;
        }
    }

    // ==================== HEALTH & AUTH ====================
    public async Task<bool> TestConnectionAsync()
    {
        try
        {
            var res = await HealthCheckAsync();
            return res.TryGetValue("status", out string? st) && string.Equals(st, "UP", StringComparison.OrdinalIgnoreCase);
        }
        catch
        {
            return false;
        }
    }

    public Task<Dictionary<string, string>> HealthCheckAsync() =>
        SendAsync<Dictionary<string, string>>(HttpMethod.Get, "/api/health");

    public async Task<AuthResponse> LoginAsync(string username, string password)
    {
        AuthResponse res = await SendAsync<AuthResponse>(HttpMethod.Post, "/api/auth/login", new LoginRequest(username, password));
        _session.SetSession(res);
        return res;
    }

    public Task ChangePasswordAsync(ChangePasswordRequest req) =>
        SendAsync<Dictionary<string, string>>(HttpMethod.Post, "/api/auth/change-password", req);

    public Task<List<VaiTroDto>> ListRolesAsync() =>
        SendAsync<List<VaiTroDto>>(HttpMethod.Get, "/api/roles");

    public Task<UserDto> GetMeAsync() => SendAsync<UserDto>(HttpMethod.Get, "/api/auth/me");
    public Task<List<UserDto>> ListUsersAsync() => SendAsync<List<UserDto>>(HttpMethod.Get, "/api/users");
    public Task<List<UserDto>> ListManagersAsync() => SendAsync<List<UserDto>>(HttpMethod.Get, "/api/users/managers");
    public Task<UserDto> CreateUserAsync(CreateUserRequest req) => SendAsync<UserDto>(HttpMethod.Post, "/api/users", req);

    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active) =>
        SendAsync<UserDto>(HttpMethod.Patch, $"/api/users/{userId}/status?trangThai={active.ToString().ToLowerInvariant()}");

    // ==================== CATALOG ====================
    public Task<List<CumSanDto>> ListCumSanAsync() => SendAsync<List<CumSanDto>>(HttpMethod.Get, "/api/cum-san");
    public Task<CumSanDto> CreateCumSanAsync(CumSanRequest req) => SendAsync<CumSanDto>(HttpMethod.Post, "/api/cum-san", req);
    public Task<CumSanDto> UpdateCumSanAsync(int id, CumSanRequest req) => SendAsync<CumSanDto>(HttpMethod.Put, $"/api/cum-san/{id}", req);
    public Task DeleteCumSanAsync(int id) => SendAsync<object>(HttpMethod.Delete, $"/api/cum-san/{id}");

    public Task<List<SanDto>> ListSanAsync(int? maCum = null) =>
        SendAsync<List<SanDto>>(HttpMethod.Get, maCum.HasValue ? $"/api/san?maCum={maCum.Value}" : "/api/san");

    public Task<SanDto> CreateSanAsync(SanRequest req) => SendAsync<SanDto>(HttpMethod.Post, "/api/san", req);
    public Task<SanDto> UpdateSanAsync(int id, SanRequest req) => SendAsync<SanDto>(HttpMethod.Put, $"/api/san/{id}", req);
    public Task DeleteSanAsync(int id) => SendAsync<object>(HttpMethod.Delete, $"/api/san/{id}");

    public Task<List<KhungGioGiaDto>> ListKhungGioAsync(int? maCum = null) =>
        SendAsync<List<KhungGioGiaDto>>(HttpMethod.Get, maCum.HasValue ? $"/api/khung-gio-gia?maCum={maCum.Value}" : "/api/khung-gio-gia");

    public Task<KhungGioGiaDto> CreateKhungGioAsync(KhungGioGiaRequest req) =>
        SendAsync<KhungGioGiaDto>(HttpMethod.Post, "/api/khung-gio-gia", req);
    public Task<KhungGioGiaDto> UpdateKhungGioAsync(int id, KhungGioGiaRequest req) =>
        SendAsync<KhungGioGiaDto>(HttpMethod.Put, $"/api/khung-gio-gia/{id}", req);
    public Task DeleteKhungGioAsync(int id) =>
        SendAsync<object>(HttpMethod.Delete, $"/api/khung-gio-gia/{id}");

    public Task<List<KhachHangDto>> SearchKhachHangAsync(string? keyword = null)
    {
        string path = string.IsNullOrWhiteSpace(keyword)
            ? "/api/khach-hang"
            : $"/api/khach-hang?keyword={Uri.EscapeDataString(keyword.Trim())}";
        return SendAsync<List<KhachHangDto>>(HttpMethod.Get, path);
    }

    public Task<KhachHangDto> CreateKhachHangAsync(KhachHangRequest req) =>
        SendAsync<KhachHangDto>(HttpMethod.Post, "/api/khach-hang", req);
    public Task<KhachHangDto> UpdateKhachHangAsync(int id, KhachHangRequest req) =>
        SendAsync<KhachHangDto>(HttpMethod.Put, $"/api/khach-hang/{id}", req);
    public Task DeleteKhachHangAsync(int id) =>
        SendAsync<object>(HttpMethod.Delete, $"/api/khach-hang/{id}");

    // ==================== BOOKING & EQUIPMENT ====================
    public Task<List<SanDto>> FindAvailableCourtsAsync(int? maCum, string? loaiSan, string ngayDat, string gioBatDau, string gioKetThuc)
    {
        var qs = new List<string>
        {
            $"ngayDat={Uri.EscapeDataString(ngayDat)}",
            $"gioBatDau={Uri.EscapeDataString(gioBatDau)}",
            $"gioKetThuc={Uri.EscapeDataString(gioKetThuc)}"
        };
        if (maCum.HasValue)
        {
            qs.Add($"maCum={maCum.Value}");
        }
        if (!string.IsNullOrWhiteSpace(loaiSan))
        {
            qs.Add($"loaiSan={Uri.EscapeDataString(loaiSan)}");
        }
        return SendAsync<List<SanDto>>(HttpMethod.Get, $"/api/san/trong?{string.Join("&", qs)}");
    }

    public Task<List<DatSanDto>> ListDatSanAsync(string? ngay = null) =>
        SendAsync<List<DatSanDto>>(HttpMethod.Get, string.IsNullOrWhiteSpace(ngay) ? "/api/dat-san" : $"/api/dat-san?ngay={Uri.EscapeDataString(ngay)}");

    public Task<DatSanDto> CreateDatSanAsync(DatSanRequest req) =>
        SendAsync<DatSanDto>(HttpMethod.Post, "/api/dat-san", req);

    public Task<DatSanDto> UpdateDatSanStatusAsync(int id, UpdateDatSanStatusRequest req) =>
        SendAsync<DatSanDto>(HttpMethod.Patch, $"/api/dat-san/{id}/trang-thai", req);

    public Task<DatSanDto> CancelDatSanAsync(int id, string? lyDo = null)
    {
        string path = string.IsNullOrWhiteSpace(lyDo)
            ? $"/api/dat-san/{id}/huy"
            : $"/api/dat-san/{id}/huy?lyDo={Uri.EscapeDataString(lyDo.Trim())}";
        return SendAsync<DatSanDto>(HttpMethod.Patch, path);
    }

    public Task<List<DungCuDto>> ListDungCuAsync(int? maCum = null) =>
        SendAsync<List<DungCuDto>>(HttpMethod.Get, maCum.HasValue ? $"/api/dung-cu?maCum={maCum.Value}" : "/api/dung-cu");

    public Task<DungCuDto> CreateDungCuAsync(DungCuRequest req) => SendAsync<DungCuDto>(HttpMethod.Post, "/api/dung-cu", req);
    public Task<DungCuDto> UpdateDungCuAsync(int id, DungCuRequest req) => SendAsync<DungCuDto>(HttpMethod.Put, $"/api/dung-cu/{id}", req);
    public Task DeleteDungCuAsync(int id) => SendAsync<object>(HttpMethod.Delete, $"/api/dung-cu/{id}");

    public Task<List<ThueDungCuDto>> ListThueDungCuAsync(int? maDatSan = null) =>
        SendAsync<List<ThueDungCuDto>>(HttpMethod.Get, maDatSan.HasValue ? $"/api/thue-dung-cu?maDatSan={maDatSan.Value}" : "/api/thue-dung-cu");

    public Task<ThueDungCuDto> RentDungCuAsync(ThueDungCuRequest req) =>
        SendAsync<ThueDungCuDto>(HttpMethod.Post, "/api/thue-dung-cu", req);

    public Task<ThueDungCuDto> ReturnDungCuAsync(int id, HoanTraDungCuRequest req) =>
        SendAsync<ThueDungCuDto>(HttpMethod.Patch, $"/api/thue-dung-cu/{id}/hoan-tra", req);

    // ==================== BILLING ====================
    public Task<List<HoaDonDto>> ListHoaDonAsync() => SendAsync<List<HoaDonDto>>(HttpMethod.Get, "/api/hoa-don");
    public Task<HoaDonDto> GetHoaDonAsync(int id) => SendAsync<HoaDonDto>(HttpMethod.Get, $"/api/hoa-don/{id}");

    public Task<HoaDonDto> CreateHoaDonFromBookingAsync(int maDatSan, TaoHoaDonRequest? req = null) =>
        SendAsync<HoaDonDto>(HttpMethod.Post, $"/api/hoa-don/tu-dat-san/{maDatSan}", req ?? new TaoHoaDonRequest(null, true, "ChuyenKhoan", null));

    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req) =>
        SendAsync<ThanhToanDto>(HttpMethod.Post, $"/api/hoa-don/{maHoaDon}/thanh-toan", req);

    // ==================== OPERATIONS & REPORTS ====================
    public Task<List<BaoTriDto>> ListBaoTriAsync() => SendAsync<List<BaoTriDto>>(HttpMethod.Get, "/api/bao-tri");
    public Task<BaoTriDto> CreateBaoTriAsync(BaoTriRequest req) => SendAsync<BaoTriDto>(HttpMethod.Post, "/api/bao-tri", req);
    public Task<BaoTriDto> ProcessBaoTriAsync(int id, XuLyBaoTriRequest req) => SendAsync<BaoTriDto>(HttpMethod.Patch, $"/api/bao-tri/{id}/xu-ly", req);

    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null) =>
        SendAsync<List<ThongBaoDto>>(HttpMethod.Get, string.IsNullOrWhiteSpace(ngay) ? "/api/thong-bao/hieu-luc" : $"/api/thong-bao/hieu-luc?ngay={Uri.EscapeDataString(ngay)}");

    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req) => SendAsync<ThongBaoDto>(HttpMethod.Post, "/api/thong-bao", req);

    public Task<DashboardDto> GetDashboardAsync(int nam, int thang) =>
        SendAsync<DashboardDto>(HttpMethod.Get, $"/api/bao-cao/dashboard?nam={nam}&thang={thang}");

    public Task<List<DoanhThuThangDto>> GetDoanhThuAsync(int nam) =>
        SendAsync<List<DoanhThuThangDto>>(HttpMethod.Get, $"/api/bao-cao/doanh-thu?nam={nam}");

    public Task<List<CongNoDto>> GetCongNoAsync(bool quaHan) =>
        SendAsync<List<CongNoDto>>(HttpMethod.Get, $"/api/bao-cao/cong-no?quaHan={quaHan.ToString().ToLowerInvariant()}");
}
