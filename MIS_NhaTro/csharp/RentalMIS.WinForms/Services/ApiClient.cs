using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Repositories;

namespace RentalMIS.WinForms.Services;

/// <summary>
/// Client giao tiếp REST API Spring Boot (cổng 8081) cho RentalMIS WinForms, triển khai IRentalRepository.
/// </summary>
public sealed class ApiClient : IRentalRepository, IDisposable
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

    private string BuildUrl(string relativePath) => $"{_session.BaseUrl.Trim().TrimEnd('/')}{relativePath}";

    private async Task<T> SendAsync<T>(HttpMethod method, string relativePath, object? payload = null)
    {
        using var req = new HttpRequestMessage(method, BuildUrl(relativePath));
        if (_session.IsAuthenticated)
        {
            req.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _session.Token);
        }
        if (payload is not null)
        {
            req.Content = new StringContent(JsonSerializer.Serialize(payload, JsonOptions), Encoding.UTF8, "application/json");
        }

        HttpResponseMessage res;
        try { res = await _http.SendAsync(req); }
        catch (HttpRequestException ex) { throw new ApiException(0, $"Không kết nối được API ({_session.BaseUrl}): {ex.Message}"); }
        catch (TaskCanceledException) { throw new ApiException(408, "Yêu cầu tới API quá thời gian chờ."); }

        string body = await res.Content.ReadAsStringAsync();
        if (!res.IsSuccessStatusCode)
        {
            string msg = TryExtractErrorMessage(body) ?? $"Lỗi API HTTP {(int)res.StatusCode}";
            throw new ApiException((int)res.StatusCode, msg);
        }
        if (typeof(T) == typeof(bool) && string.IsNullOrWhiteSpace(body)) return (T)(object)true;
        T? parsed = JsonSerializer.Deserialize<T>(body, JsonOptions);
        return parsed ?? throw new ApiException((int)res.StatusCode, "Không thể đọc dữ liệu JSON từ máy chủ.");
    }

    private static string? TryExtractErrorMessage(string body)
    {
        if (string.IsNullOrWhiteSpace(body)) return null;
        try
        {
            var err = JsonSerializer.Deserialize<ApiErrorResponse>(body, JsonOptions);
            return string.IsNullOrWhiteSpace(err?.Message) ? err?.Error : err.Message;
        }
        catch { return body.Length > 200 ? body[..200] : body; }
    }

    public async Task<bool> TestConnectionAsync()
    {
        try
        {
            await SendAsync<Dictionary<string, string>>(HttpMethod.Get, "/api/health");
            return true;
        }
        catch { return false; }
    }

    public async Task<AuthResponse> LoginAsync(string username, string password)
    {
        AuthResponse res = await SendAsync<AuthResponse>(HttpMethod.Post, "/api/auth/login", new LoginRequest(username, password));
        _session.SetSession(res);
        return res;
    }

    public Task ChangePasswordAsync(ChangePasswordRequest req) => SendAsync<bool>(HttpMethod.Post, "/api/auth/change-password", req);
    public Task<List<VaiTroDto>> ListRolesAsync() => SendAsync<List<VaiTroDto>>(HttpMethod.Get, "/api/roles");
    public Task<List<UserDto>> ListUsersAsync() => SendAsync<List<UserDto>>(HttpMethod.Get, "/api/users");
    public Task<List<UserDto>> ListManagersAsync() => SendAsync<List<UserDto>>(HttpMethod.Get, "/api/users/managers");
    public Task<UserDto> CreateUserAsync(CreateUserRequest req) => SendAsync<UserDto>(HttpMethod.Post, "/api/users", req);
    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active) =>
        SendAsync<UserDto>(HttpMethod.Patch, $"/api/users/{userId}/status?trangThai={active.ToString().ToLowerInvariant()}");

    public Task<List<KhuTroDto>> ListKhuTroAsync() => SendAsync<List<KhuTroDto>>(HttpMethod.Get, "/api/khu-tro");
    public Task<KhuTroDto> CreateKhuTroAsync(KhuTroRequest req) => SendAsync<KhuTroDto>(HttpMethod.Post, "/api/khu-tro", req);
    public Task<KhuTroDto> UpdateKhuTroAsync(int id, KhuTroRequest req) => SendAsync<KhuTroDto>(HttpMethod.Put, $"/api/khu-tro/{id}", req);
    public Task DeleteKhuTroAsync(int id) => SendAsync<bool>(HttpMethod.Delete, $"/api/khu-tro/{id}");

    public Task<List<PhongDto>> ListPhongAsync(int? maKhu = null) =>
        SendAsync<List<PhongDto>>(HttpMethod.Get, maKhu.HasValue ? $"/api/phong?maKhu={maKhu.Value}" : "/api/phong");

    public Task<List<PhongDto>> FindAvailableRoomsAsync(int? maKhu, string? tuNgay, string? denNgay)
    {
        var qs = new List<string>();
        if (maKhu.HasValue) qs.Add($"maKhu={maKhu.Value}");
        if (!string.IsNullOrWhiteSpace(tuNgay)) qs.Add($"tuNgay={Uri.EscapeDataString(tuNgay)}");
        if (!string.IsNullOrWhiteSpace(denNgay)) qs.Add($"denNgay={Uri.EscapeDataString(denNgay)}");
        string suffix = qs.Count > 0 ? "?" + string.Join("&", qs) : "";
        return SendAsync<List<PhongDto>>(HttpMethod.Get, $"/api/phong/trong{suffix}");
    }

    public Task<PhongDto> CreatePhongAsync(PhongRequest req) => SendAsync<PhongDto>(HttpMethod.Post, "/api/phong", req);
    public Task<PhongDto> UpdatePhongAsync(int id, PhongRequest req) => SendAsync<PhongDto>(HttpMethod.Put, $"/api/phong/{id}", req);
    public Task DeletePhongAsync(int id) => SendAsync<bool>(HttpMethod.Delete, $"/api/phong/{id}");

    public Task<List<CuDanDto>> SearchCuDanAsync(string? keyword = null) =>
        SendAsync<List<CuDanDto>>(HttpMethod.Get, string.IsNullOrWhiteSpace(keyword) ? "/api/cu-dan" : $"/api/cu-dan?keyword={Uri.EscapeDataString(keyword.Trim())}");

    public Task<CuDanDto> CreateCuDanAsync(CuDanRequest req) => SendAsync<CuDanDto>(HttpMethod.Post, "/api/cu-dan", req);
    public Task<CuDanDto> UpdateCuDanAsync(int id, CuDanRequest req) => SendAsync<CuDanDto>(HttpMethod.Put, $"/api/cu-dan/{id}", req);
    public Task DeleteCuDanAsync(int id) => SendAsync<bool>(HttpMethod.Delete, $"/api/cu-dan/{id}");

    public Task<List<HopDongDto>> ListHopDongAsync() => SendAsync<List<HopDongDto>>(HttpMethod.Get, "/api/hop-dong");
    public Task<HopDongDto> CreateHopDongAsync(HopDongRequest req) => SendAsync<HopDongDto>(HttpMethod.Post, "/api/hop-dong", req);
    public Task<HopDongDto> GiaHanHopDongAsync(int id, GiaHanHopDongRequest req) => SendAsync<HopDongDto>(HttpMethod.Patch, $"/api/hop-dong/{id}/gia-han", req);
    public Task<HopDongDto> ThanhLyHopDongAsync(int id, ThanhLyHopDongRequest req) => SendAsync<HopDongDto>(HttpMethod.Patch, $"/api/hop-dong/{id}/thanh-ly", req);

    public Task<List<DichVuDto>> ListDichVuAsync() => SendAsync<List<DichVuDto>>(HttpMethod.Get, "/api/dich-vu");
    public Task<DichVuDto> CreateDichVuAsync(DichVuRequest req) => SendAsync<DichVuDto>(HttpMethod.Post, "/api/dich-vu", req);
    public Task<DichVuDto> UpdateDichVuAsync(int id, DichVuRequest req) => SendAsync<DichVuDto>(HttpMethod.Put, $"/api/dich-vu/{id}", req);
    public Task<List<DangKyDichVuDto>> ListDangKyDichVuAsync(int maHopDong) => SendAsync<List<DangKyDichVuDto>>(HttpMethod.Get, $"/api/dang-ky-dich-vu?maHopDong={maHopDong}");
    public Task<DangKyDichVuDto> RegisterServiceAsync(DangKyDichVuRequest req) => SendAsync<DangKyDichVuDto>(HttpMethod.Post, "/api/dang-ky-dich-vu", req);
    public Task<DangKyDichVuDto> CancelServiceAsync(int maDangKy) => SendAsync<DangKyDichVuDto>(HttpMethod.Patch, $"/api/dang-ky-dich-vu/{maDangKy}/huy");

    public Task<List<ChiSoDto>> ListChiSoAsync(int thang, int nam) => SendAsync<List<ChiSoDto>>(HttpMethod.Get, $"/api/chi-so?thang={thang}&nam={nam}");
    public Task<List<ChiSoDto>> RecordBatchChiSoAsync(List<ChiSoRequest> items) => SendAsync<List<ChiSoDto>>(HttpMethod.Post, "/api/chi-so/batch", items);

    public Task<List<HoaDonDto>> ListHoaDonAsync() => SendAsync<List<HoaDonDto>>(HttpMethod.Get, "/api/hoa-don");
    public Task<HoaDonDto> GetHoaDonAsync(int id) => SendAsync<HoaDonDto>(HttpMethod.Get, $"/api/hoa-don/{id}");
    public Task<BatchHoaDonResultDto> GenerateBatchHoaDonAsync(GenerateBatchHoaDonRequest req) => SendAsync<BatchHoaDonResultDto>(HttpMethod.Post, "/api/hoa-don/generate-batch", req);
    public Task<HoaDonDto> PhatHanhHoaDonAsync(int id) => SendAsync<HoaDonDto>(HttpMethod.Patch, $"/api/hoa-don/{id}/phat-hanh");
    public Task<List<ThanhToanDto>> ListThanhToanAsync() => SendAsync<List<ThanhToanDto>>(HttpMethod.Get, "/api/thanh-toan");
    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req) => SendAsync<ThanhToanDto>(HttpMethod.Post, $"/api/hoa-don/{maHoaDon}/thanh-toan", req);

    public Task<List<SuCoDto>> ListSuCoAsync() => SendAsync<List<SuCoDto>>(HttpMethod.Get, "/api/su-co");
    public Task<SuCoDto> CreateSuCoAsync(SuCoRequest req) => SendAsync<SuCoDto>(HttpMethod.Post, "/api/su-co", req);
    public Task<SuCoDto> ProcessSuCoAsync(int id, XuLySuCoRequest req) => SendAsync<SuCoDto>(HttpMethod.Patch, $"/api/su-co/{id}/xu-ly", req);
    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null) =>
        SendAsync<List<ThongBaoDto>>(HttpMethod.Get, string.IsNullOrWhiteSpace(ngay) ? "/api/thong-bao/hieu-luc" : $"/api/thong-bao/hieu-luc?ngay={Uri.EscapeDataString(ngay)}");
    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req) => SendAsync<ThongBaoDto>(HttpMethod.Post, "/api/thong-bao", req);
}
