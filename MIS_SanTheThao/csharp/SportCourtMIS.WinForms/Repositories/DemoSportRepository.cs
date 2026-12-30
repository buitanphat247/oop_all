using System.Globalization;
using System.Text.Json;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Repositories;

/// <summary>
/// Kho dữ liệu Demo Mode cục bộ đọc/ghi file JSON dùng chung quy tắc nghiệp vụ với Java Swing &amp; Spring Boot.
/// </summary>
public sealed class DemoSportRepository : ISportRepository
{
    private static readonly JsonSerializerOptions JsonOpts = new()
    {
        PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
        PropertyNameCaseInsensitive = true,
        WriteIndented = true
    };

    private readonly AuthSessionService _session;
    private SportDemoStore? _store;

    public DemoSportRepository(AuthSessionService session)
    {
        _session = session;
    }

    public void Preload() => _ = Db();

    private SportDemoStore Db()
    {
        if (_store is not null) return _store;
        string work = AppConfig.Current.ResolveWorkingDemoPath();
        string seed = AppConfig.Current.ResolveSeedDemoPath();
        if (!File.Exists(work))
        {
            if (!File.Exists(seed))
                throw new ApiException(404, $"Không tìm thấy dữ liệu mẫu Demo: {seed}");
            Directory.CreateDirectory(Path.GetDirectoryName(work)!);
            File.Copy(seed, work, overwrite: true);
        }
        _store = JsonSerializer.Deserialize<SportDemoStore>(File.ReadAllText(work), JsonOpts) ?? new SportDemoStore();
        return _store;
    }

    public void ResetToSeed()
    {
        string seed = AppConfig.Current.ResolveSeedDemoPath();
        string work = AppConfig.Current.ResolveWorkingDemoPath();
        Directory.CreateDirectory(Path.GetDirectoryName(work)!);
        File.Copy(seed, work, overwrite: true);
        _store = JsonSerializer.Deserialize<SportDemoStore>(File.ReadAllText(work), JsonOpts) ?? new SportDemoStore();
    }

    private void Persist()
    {
        if (_store is null) return;
        string work = AppConfig.Current.ResolveWorkingDemoPath();
        Directory.CreateDirectory(Path.GetDirectoryName(work)!);
        File.WriteAllText(work, JsonSerializer.Serialize(_store, JsonOpts));
    }

    public Task<bool> TestConnectionAsync() => Task.FromResult(true);

    public Task<AuthResponse> LoginAsync(string username, string password)
    {
        DemoUserRow? user = Db().NguoiDung.FirstOrDefault(u =>
            string.Equals(u.TenDangNhap, username.Trim(), StringComparison.OrdinalIgnoreCase));
        if (user is null || !PasswordHashHelper.Matches(password, user.MatKhauHash))
            throw new ApiException(401, "Tên đăng nhập hoặc mật khẩu không đúng.");
        if (!user.TrangThai)
            throw new ApiException(403, "Tài khoản hiện đang bị khóa.");

        var auth = new AuthResponse($"DEMO-{user.MaNguoiDung}", user.MaNguoiDung, user.TenDangNhap, user.HoTen, user.TenVaiTro);
        _session.SetSession(auth);
        return Task.FromResult(auth);
    }

    public Task ChangePasswordAsync(ChangePasswordRequest req)
    {
        DemoUserRow user = FindUser(_session.MaNguoiDung);
        if (!PasswordHashHelper.Matches(req.MatKhauCu, user.MatKhauHash))
            throw new ApiException(400, "Mật khẩu hiện tại không chính xác.");
        if (req.MatKhauMoi.Trim().Length < 6)
            throw new ApiException(400, "Mật khẩu mới phải từ 6 ký tự.");
        user.MatKhauHash = PasswordHashHelper.Hash(req.MatKhauMoi.Trim());
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<VaiTroDto>> ListRolesAsync() => Task.FromResult(Db().VaiTro.ToList());

    public Task<List<UserDto>> ListUsersAsync()
    {
        RequireAdmin();
        return Task.FromResult(Db().NguoiDung.Select(ToUserDto).ToList());
    }

    public Task<List<UserDto>> ListManagersAsync()
    {
        RequireStaff();
        return Task.FromResult(Db().NguoiDung
            .Where(u => u.TrangThai && (u.TenVaiTro == "QuanLy" || u.TenVaiTro == "Admin"))
            .Select(ToUserDto).ToList());
    }

    public Task<UserDto> CreateUserAsync(CreateUserRequest req)
    {
        RequireAdmin();
        if (Db().NguoiDung.Any(u => string.Equals(u.TenDangNhap, req.TenDangNhap.Trim(), StringComparison.OrdinalIgnoreCase)))
            throw new ApiException(409, "Tên đăng nhập đã tồn tại.");
        int nextId = Db().NguoiDung.Select(u => u.MaNguoiDung).DefaultIfEmpty(0).Max() + 1;
        var row = new DemoUserRow
        {
            MaNguoiDung = nextId,
            MaVaiTro = req.VaiTro == "Admin" ? 1 : req.VaiTro == "QuanLy" ? 2 : 3,
            TenVaiTro = req.VaiTro,
            TenDangNhap = req.TenDangNhap.Trim(),
            MatKhauHash = PasswordHashHelper.Hash(req.MatKhau),
            HoTen = req.HoTen.Trim(),
            Email = req.Email,
            SoDienThoai = req.SoDienThoai,
            TrangThai = true,
            NgayTao = DateTime.Now.ToString("s")
        };
        Db().NguoiDung.Add(row);
        Persist();
        return Task.FromResult(ToUserDto(row));
    }

    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active)
    {
        RequireAdmin();
        DemoUserRow u = FindUser(userId);
        u.TrangThai = active;
        Persist();
        return Task.FromResult(ToUserDto(u));
    }

    public Task<List<CumSanDto>> ListCumSanAsync()
    {
        IEnumerable<CumSanDto> q = Db().CumSan;
        if (_session.IsQuanLy) q = q.Where(c => c.MaQuanLy == _session.MaNguoiDung);
        return Task.FromResult(q.ToList());
    }

    public Task<CumSanDto> CreateCumSanAsync(CumSanRequest req)
    {
        RequireAdmin();
        DemoUserRow ql = FindUser(req.MaQuanLy);
        int id = Db().CumSan.Select(c => c.MaCum).DefaultIfEmpty(0).Max() + 1;
        var dto = new CumSanDto(id, req.TenCum.Trim(), req.DiaChi.Trim(), ql.MaNguoiDung, ql.HoTen, req.SoDienThoai, req.GioMoCua, req.GioDongCua, req.TrangThai ?? true);
        Db().CumSan.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<CumSanDto> UpdateCumSanAsync(int id, CumSanRequest req)
    {
        RequireAdmin();
        int idx = Db().CumSan.FindIndex(c => c.MaCum == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy cụm sân.");
        DemoUserRow ql = FindUser(req.MaQuanLy);
        var dto = new CumSanDto(id, req.TenCum.Trim(), req.DiaChi.Trim(), ql.MaNguoiDung, ql.HoTen, req.SoDienThoai, req.GioMoCua, req.GioDongCua, req.TrangThai ?? true);
        Db().CumSan[idx] = dto;
        Persist();
        return Task.FromResult(dto);
    }

    public Task DeleteCumSanAsync(int id)
    {
        RequireAdmin();
        if (Db().SanTheThao.Any(s => s.MaCum == id) || Db().DungCu.Any(d => d.MaCum == id))
            throw new ApiException(409, "Không thể xóa cụm sân đã có sân hoặc dụng cụ liên kết.");
        Db().CumSan.RemoveAll(c => c.MaCum == id);
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<SanDto>> ListSanAsync(int? maCum = null)
    {
        IEnumerable<SanDto> q = Db().SanTheThao;
        if (maCum.HasValue) q = q.Where(s => s.MaCum == maCum.Value);
        if (_session.IsQuanLy) q = q.Where(s => FindCum(s.MaCum).MaQuanLy == _session.MaNguoiDung);
        return Task.FromResult(q.ToList());
    }

    public Task<List<SanDto>> FindAvailableCourtsAsync(int? maCum, string? loaiSan, string ngayDat, string gioBd, string gioKt)
    {
        TimeSpan s = TimeSpan.Parse(gioBd);
        TimeSpan e = TimeSpan.Parse(gioKt);
        if (e <= s) throw new ApiException(400, "Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        List<SanDto> list = Db().SanTheThao
            .Where(c => c.TrangThai == "SanSang")
            .Where(c => !maCum.HasValue || c.MaCum == maCum.Value)
            .Where(c => string.IsNullOrWhiteSpace(loaiSan) || c.LoaiSan == loaiSan)
            .Where(c =>
            {
                CumSanDto cum = FindCum(c.MaCum);
                return cum.TrangThai && s >= TimeSpan.Parse(cum.GioMoCua) && e <= TimeSpan.Parse(cum.GioDongCua);
            })
            .Where(c => !HasConflict(c.MaSan, ngayDat, s, e))
            .ToList();
        return Task.FromResult(list);
    }

    public Task<SanDto> CreateSanAsync(SanRequest req)
    {
        RequireStaff();
        CumSanDto cum = FindCum(req.MaCum);
        AssertCanAccessCum(cum);
        int id = Db().SanTheThao.Select(s => s.MaSan).DefaultIfEmpty(0).Max() + 1;
        var dto = new SanDto(id, cum.MaCum, cum.TenCum, req.MaSoSan.Trim(), req.LoaiSan, req.GiaCoBan, req.TrangThai ?? "SanSang", req.MoTa);
        Db().SanTheThao.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<SanDto> UpdateSanAsync(int id, SanRequest req)
    {
        RequireStaff();
        int idx = Db().SanTheThao.FindIndex(s => s.MaSan == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy sân.");
        CumSanDto cum = FindCum(req.MaCum);
        AssertCanAccessCum(cum);
        var dto = new SanDto(id, cum.MaCum, cum.TenCum, req.MaSoSan.Trim(), req.LoaiSan, req.GiaCoBan, req.TrangThai ?? "SanSang", req.MoTa);
        Db().SanTheThao[idx] = dto;
        Persist();
        return Task.FromResult(dto);
    }

    public Task DeleteSanAsync(int id)
    {
        RequireStaff();
        SanDto san = FindSan(id);
        AssertCanAccessCum(FindCum(san.MaCum));
        if (Db().DatSan.Any(d => d.MaSan == id) || Db().BaoTriSan.Any(b => b.MaSan == id))
            throw new ApiException(409, "Sân đã phát sinh lịch đặt hoặc bảo trì, không thể xóa cứng.");
        Db().SanTheThao.RemoveAll(s => s.MaSan == id);
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<KhungGioGiaDto>> ListKhungGioAsync(int? maCum = null) =>
        Task.FromResult(Db().KhungGioGia.Where(k => !maCum.HasValue || k.MaCum == maCum.Value).ToList());

    public Task<KhungGioGiaDto> CreateKhungGioAsync(KhungGioGiaRequest req)
    {
        RequireAdmin();
        CumSanDto cum = FindCum(req.MaCum);
        int id = Db().KhungGioGia.Select(k => k.MaKhungGio).DefaultIfEmpty(0).Max() + 1;
        var dto = new KhungGioGiaDto(id, cum.MaCum, cum.TenCum, req.LoaiSan, req.LoaiNgay, req.TenKhungGio, req.GioBatDau, req.GioKetThuc, req.DonGiaGio, req.TrangThai ?? true);
        Db().KhungGioGia.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<KhungGioGiaDto> UpdateKhungGioAsync(int id, KhungGioGiaRequest req)
    {
        RequireAdmin();
        int idx = Db().KhungGioGia.FindIndex(k => k.MaKhungGio == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy khung giờ giá.");
        CumSanDto cum = FindCum(req.MaCum);
        var dto = new KhungGioGiaDto(id, cum.MaCum, cum.TenCum, req.LoaiSan, req.LoaiNgay, req.TenKhungGio, req.GioBatDau, req.GioKetThuc, req.DonGiaGio, req.TrangThai ?? true);
        Db().KhungGioGia[idx] = dto;
        Persist();
        return Task.FromResult(dto);
    }

    public Task DeleteKhungGioAsync(int id)
    {
        RequireAdmin();
        Db().KhungGioGia.RemoveAll(k => k.MaKhungGio == id);
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<KhachHangDto>> SearchKhachHangAsync(string? keyword = null)
    {
        if (_session.IsKhachHang)
            return Task.FromResult(Db().KhachHang.Where(k => k.MaNguoiDung == _session.MaNguoiDung).ToList());
        if (string.IsNullOrWhiteSpace(keyword)) return Task.FromResult(Db().KhachHang.ToList());
        string kw = keyword.Trim();
        return Task.FromResult(Db().KhachHang.Where(k =>
            k.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase) || k.SoDienThoai.Contains(kw)).ToList());
    }

    public Task<KhachHangDto> CreateKhachHangAsync(KhachHangRequest req)
    {
        RequireStaff();
        if (Db().KhachHang.Any(k => k.SoDienThoai == req.SoDienThoai.Trim()))
            throw new ApiException(409, "Số điện thoại khách hàng đã tồn tại.");
        int id = Db().KhachHang.Select(k => k.MaKhachHang).DefaultIfEmpty(0).Max() + 1;
        var dto = new KhachHangDto(id, req.MaNguoiDung, req.HoTen.Trim(), req.SoDienThoai.Trim(), req.Cccd, req.GioiTinh ?? "Nam", req.HangThanhVien ?? "Thuong", req.TrangThai ?? true, DateTime.Now);
        Db().KhachHang.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<KhachHangDto> UpdateKhachHangAsync(int id, KhachHangRequest req)
    {
        RequireStaff();
        int idx = Db().KhachHang.FindIndex(k => k.MaKhachHang == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy khách hàng.");
        KhachHangDto old = Db().KhachHang[idx];
        var dto = new KhachHangDto(id, old.MaNguoiDung, req.HoTen.Trim(), req.SoDienThoai.Trim(), req.Cccd, req.GioiTinh ?? old.GioiTinh, req.HangThanhVien ?? old.HangThanhVien, req.TrangThai ?? old.TrangThai, old.NgayTao);
        Db().KhachHang[idx] = dto;
        Persist();
        return Task.FromResult(dto);
    }

    public Task DeleteKhachHangAsync(int id)
    {
        RequireStaff();
        if (Db().DatSan.Any(d => d.MaKhachHang == id))
            throw new ApiException(409, "Khách hàng đã phát sinh phiếu đặt sân, không thể xóa cứng.");
        Db().KhachHang.RemoveAll(k => k.MaKhachHang == id);
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<DatSanDto>> ListDatSanAsync(string? ngay = null)
    {
        IEnumerable<DatSanDto> q = Db().DatSan;
        if (!string.IsNullOrWhiteSpace(ngay)) q = q.Where(d => d.NgayDat == ngay);
        if (_session.IsKhachHang)
        {
            HashSet<int> myKhs = Db().KhachHang.Where(k => k.MaNguoiDung == _session.MaNguoiDung).Select(k => k.MaKhachHang).ToHashSet();
            q = q.Where(d => myKhs.Contains(d.MaKhachHang));
        }
        else if (_session.IsQuanLy)
        {
            q = q.Where(d => FindCum(d.MaCum).MaQuanLy == _session.MaNguoiDung);
        }
        return Task.FromResult(q.OrderByDescending(d => d.NgayDat).ThenByDescending(d => d.GioBatDau).ToList());
    }

    public Task<DatSanDto> CreateDatSanAsync(DatSanRequest req)
    {
        TimeSpan bd = TimeSpan.Parse(req.GioBatDau);
        TimeSpan kt = TimeSpan.Parse(req.GioKetThuc);
        if (kt <= bd || (kt - bd).TotalMinutes < 60)
            throw new ApiException(400, "Thời lượng đặt sân tối thiểu 60 phút.");

        SanDto san = FindSan(req.MaSan);
        CumSanDto cum = FindCum(san.MaCum);
        if (_session.IsStaff) AssertCanAccessCum(cum);
        if (san.TrangThai != "SanSang" || !cum.TrangThai)
            throw new ApiException(409, "Sân hoặc cụm sân hiện không sẵn sàng.");
        if (HasConflict(san.MaSan, req.NgayDat, bd, kt))
            throw new ApiException(409, "Sân đã có lịch đặt trùng khung giờ này.");

        KhachHangDto kh = Db().KhachHang.FirstOrDefault(k => k.MaKhachHang == req.MaKhachHang)
            ?? throw new ApiException(404, "Không tìm thấy khách hàng.");
        decimal tienSan = CalcCourtPrice(san, DateTime.Parse(req.NgayDat, CultureInfo.InvariantCulture), bd, kt);
        int id = Db().DatSan.Select(d => d.MaDatSan).DefaultIfEmpty(0).Max() + 1;
        string code = $"DS-{req.NgayDat.Replace("-", "")[..6]}-{id:04d}";
        var dto = new DatSanDto(id, code, san.MaSan, san.MaSoSan, cum.MaCum, cum.TenCum, san.LoaiSan, kh.MaKhachHang, kh.HoTen, kh.SoDienThoai,
            req.NgayDat, req.GioBatDau, req.GioKetThuc, tienSan, req.TienCoc ?? 0m, _session.IsStaff ? "DaXacNhan" : "ChoXacNhan", DateTime.Now, req.GhiChu);
        Db().DatSan.Add(dto);

        if (req.DungCuKemTheo is { Count: > 0 })
        {
            foreach (ThueDungCuItemRequest item in req.DungCuKemTheo)
            {
                RentInternal(dto, item.MaDungCu, item.SoLuong, item.GhiChu);
            }
        }
        Persist();
        return Task.FromResult(dto);
    }

    public Task<DatSanDto> UpdateDatSanStatusAsync(int id, UpdateDatSanStatusRequest req)
    {
        int idx = Db().DatSan.FindIndex(d => d.MaDatSan == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy phiếu đặt.");
        DatSanDto old = Db().DatSan[idx];
        AssertCanAccessCum(FindCum(old.MaCum));
        if (old.TrangThai is "HoanThanh" or "Huy")
            throw new ApiException(400, "Phiếu đã kết thúc hoặc hủy.");
        if (req.TrangThai == "HoanThanh" && Db().ThueDungCu.Any(r => r.MaDatSan == id && r.TrangThai == "DangThue"))
            throw new ApiException(400, "Vui lòng hoàn trả dụng cụ trước khi hoàn thành.");
        var updated = old with { TrangThai = req.TrangThai, GhiChu = req.GhiChu ?? old.GhiChu };
        Db().DatSan[idx] = updated;
        Persist();
        return Task.FromResult(updated);
    }

    public Task<DatSanDto> CancelDatSanAsync(int id, string? lyDo = null)
    {
        int idx = Db().DatSan.FindIndex(d => d.MaDatSan == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy phiếu đặt.");
        DatSanDto old = Db().DatSan[idx];
        if (Db().HoaDon.Any(h => h.MaDatSan == id && h.TrangThai == "DaPhatHanh"))
            throw new ApiException(400, "Không thể hủy phiếu đã phát hành hóa đơn.");
        for (int i = 0; i < Db().ThueDungCu.Count; i++)
        {
            ThueDungCuDto r = Db().ThueDungCu[i];
            if (r.MaDatSan == id && r.TrangThai == "DangThue")
            {
                Db().ThueDungCu[i] = r with { TrangThai = "Huy", ThoiGianTra = DateTime.Now };
                AdjustStock(r.MaDungCu, r.SoLuong);
            }
        }
        var updated = old with { TrangThai = "Huy", GhiChu = lyDo ?? old.GhiChu };
        Db().DatSan[idx] = updated;
        Persist();
        return Task.FromResult(updated);
    }

    public Task<List<DungCuDto>> ListDungCuAsync(int? maCum = null)
    {
        IEnumerable<DungCuDto> q = Db().DungCu;
        if (maCum.HasValue) q = q.Where(d => d.MaCum == maCum.Value);
        if (_session.IsQuanLy) q = q.Where(d => FindCum(d.MaCum).MaQuanLy == _session.MaNguoiDung);
        return Task.FromResult(q.ToList());
    }

    public Task<DungCuDto> CreateDungCuAsync(DungCuRequest req)
    {
        RequireStaff();
        CumSanDto cum = FindCum(req.MaCum);
        AssertCanAccessCum(cum);
        if (req.SoLuongKhaDung > req.SoLuongTong) throw new ApiException(400, "Khả dụng không được vượt quá tổng.");
        int id = Db().DungCu.Select(d => d.MaDungCu).DefaultIfEmpty(0).Max() + 1;
        var dto = new DungCuDto(id, cum.MaCum, cum.TenCum, req.TenDungCu.Trim(), req.LoaiDungCu, req.SoLuongTong, req.SoLuongKhaDung, req.DonGiaThue, req.GiaBoiThuong, req.TrangThai ?? true);
        Db().DungCu.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<DungCuDto> UpdateDungCuAsync(int id, DungCuRequest req)
    {
        RequireStaff();
        int idx = Db().DungCu.FindIndex(d => d.MaDungCu == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy dụng cụ.");
        CumSanDto cum = FindCum(req.MaCum);
        AssertCanAccessCum(cum);
        if (req.SoLuongKhaDung > req.SoLuongTong) throw new ApiException(400, "Khả dụng không được vượt quá tổng.");
        var dto = new DungCuDto(id, cum.MaCum, cum.TenCum, req.TenDungCu.Trim(), req.LoaiDungCu, req.SoLuongTong, req.SoLuongKhaDung, req.DonGiaThue, req.GiaBoiThuong, req.TrangThai ?? true);
        Db().DungCu[idx] = dto;
        Persist();
        return Task.FromResult(dto);
    }

    public Task DeleteDungCuAsync(int id)
    {
        RequireStaff();
        if (Db().ThueDungCu.Any(r => r.MaDungCu == id))
            throw new ApiException(409, "Dụng cụ đã có lượt thuê lịch sử, không thể xóa cứng.");
        Db().DungCu.RemoveAll(d => d.MaDungCu == id);
        Persist();
        return Task.CompletedTask;
    }

    public Task<List<ThueDungCuDto>> ListThueDungCuAsync(int? maDatSan = null)
    {
        IEnumerable<ThueDungCuDto> q = Db().ThueDungCu;
        if (maDatSan.HasValue) q = q.Where(r => r.MaDatSan == maDatSan.Value);
        return Task.FromResult(q.OrderByDescending(r => r.MaThue).ToList());
    }

    public Task<ThueDungCuDto> RentDungCuAsync(ThueDungCuRequest req)
    {
        RequireStaff();
        DatSanDto ds = Db().DatSan.FirstOrDefault(d => d.MaDatSan == req.MaDatSan) ?? throw new ApiException(404, "Không tìm thấy phiếu đặt.");
        AssertCanAccessCum(FindCum(ds.MaCum));
        ThueDungCuDto dto = RentInternal(ds, req.MaDungCu, req.SoLuong, req.GhiChu);
        Persist();
        return Task.FromResult(dto);
    }

    private ThueDungCuDto RentInternal(DatSanDto ds, int maDungCu, int soLuong, string? ghiChu)
    {
        int idx = Db().DungCu.FindIndex(d => d.MaDungCu == maDungCu);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy dụng cụ.");
        DungCuDto dc = Db().DungCu[idx];
        if (dc.MaCum != ds.MaCum) throw new ApiException(400, "Dụng cụ không thuộc cùng cụm sân.");
        if (!dc.TrangThai || dc.SoLuongKhaDung < soLuong) throw new ApiException(409, "Không đủ số lượng khả dụng trong kho.");
        Db().DungCu[idx] = dc with { SoLuongKhaDung = dc.SoLuongKhaDung - soLuong };
        int id = Db().ThueDungCu.Select(r => r.MaThue).DefaultIfEmpty(0).Max() + 1;
        var dto = new ThueDungCuDto(id, ds.MaDatSan, ds.MaPhieuDat, dc.MaDungCu, dc.TenDungCu, soLuong, dc.DonGiaThue, DateTime.Now, null, "DangThue", ghiChu);
        Db().ThueDungCu.Add(dto);
        return dto;
    }

    public Task<ThueDungCuDto> ReturnDungCuAsync(int id, HoanTraDungCuRequest req)
    {
        RequireStaff();
        int idx = Db().ThueDungCu.FindIndex(r => r.MaThue == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy lượt thuê.");
        ThueDungCuDto old = Db().ThueDungCu[idx];
        if (old.TrangThai != "DangThue") throw new ApiException(400, "Lượt thuê đã hoàn trả trước đó.");
        if (req.TrangThai is "DaTra" or "Huy") AdjustStock(old.MaDungCu, old.SoLuong);
        var updated = old with { TrangThai = req.TrangThai, ThoiGianTra = DateTime.Now, GhiChu = req.GhiChu ?? old.GhiChu };
        Db().ThueDungCu[idx] = updated;
        Persist();
        return Task.FromResult(updated);
    }

    public Task<List<HoaDonDto>> ListHoaDonAsync()
    {
        IEnumerable<DemoHoaDonRow> q = Db().HoaDon;
        if (_session.IsQuanLy)
            q = q.Where(h => FindCum(Db().DatSan.First(d => d.MaDatSan == h.MaDatSan).MaCum).MaQuanLy == _session.MaNguoiDung);
        else if (_session.IsKhachHang)
        {
            HashSet<int> myKhs = Db().KhachHang.Where(k => k.MaNguoiDung == _session.MaNguoiDung).Select(k => k.MaKhachHang).ToHashSet();
            q = q.Where(h => h.TrangThai == "DaPhatHanh" && myKhs.Contains(Db().DatSan.First(d => d.MaDatSan == h.MaDatSan).MaKhachHang));
        }
        return Task.FromResult(q.OrderByDescending(h => h.MaHoaDon).Select(h => ToHoaDonDto(h, false)).ToList());
    }

    public Task<HoaDonDto> GetHoaDonAsync(int id)
    {
        DemoHoaDonRow row = Db().HoaDon.FirstOrDefault(h => h.MaHoaDon == id) ?? throw new ApiException(404, "Không tìm thấy hóa đơn.");
        return Task.FromResult(ToHoaDonDto(row, true));
    }

    public Task<HoaDonDto> CreateHoaDonFromBookingAsync(int maDatSan, TaoHoaDonRequest? req = null)
    {
        RequireStaff();
        DatSanDto ds = Db().DatSan.FirstOrDefault(d => d.MaDatSan == maDatSan) ?? throw new ApiException(404, "Không tìm thấy phiếu đặt.");
        if (ds.TrangThai == "Huy") throw new ApiException(400, "Không thể lập hóa đơn cho phiếu đã hủy.");
        if (Db().HoaDon.Any(h => h.MaDatSan == maDatSan)) throw new ApiException(409, "Phiếu đặt sân đã có hóa đơn.");

        int hdId = Db().HoaDon.Select(h => h.MaHoaDon).DefaultIfEmpty(0).Max() + 1;
        int ctId = Db().ChiTietHoaDon.Select(c => c.MaChiTiet).DefaultIfEmpty(0).Max() + 1;
        decimal total = ds.TienSan;

        Db().ChiTietHoaDon.Add(new DemoChiTietRow
        {
            MaChiTiet = ctId++, MaHoaDon = hdId, LoaiKhoan = "TienSan",
            TenKhoan = $"Tiền sân {ds.MaSoSan} ({FormatHelper.ShortTime(ds.GioBatDau)}–{FormatHelper.ShortTime(ds.GioKetThuc)})",
            SoLuong = 1, DonGia = ds.TienSan, ThanhTien = ds.TienSan
        });

        foreach (ThueDungCuDto r in Db().ThueDungCu.Where(x => x.MaDatSan == maDatSan && x.TrangThai != "Huy"))
        {
            decimal amt = r.SoLuong * r.DonGiaApDung;
            Db().ChiTietHoaDon.Add(new DemoChiTietRow
            {
                MaChiTiet = ctId++, MaHoaDon = hdId, MaThue = r.MaThue, LoaiKhoan = "ThueDungCu",
                TenKhoan = $"Thuê {r.SoLuong} {r.TenDungCu}", SoLuong = r.SoLuong, DonGia = r.DonGiaApDung, ThanhTien = amt
            });
            total += amt;
            if (r.TrangThai == "HuHong")
            {
                DungCuDto dc = Db().DungCu.First(x => x.MaDungCu == r.MaDungCu);
                decimal dmg = r.SoLuong * dc.GiaBoiThuong;
                Db().ChiTietHoaDon.Add(new DemoChiTietRow
                {
                    MaChiTiet = ctId++, MaHoaDon = hdId, MaThue = r.MaThue, LoaiKhoan = "BoiThuongHuHong",
                    TenKhoan = $"Bồi thường hỏng {r.TenDungCu}", SoLuong = r.SoLuong, DonGia = dc.GiaBoiThuong, ThanhTien = dmg
                });
                total += dmg;
            }
        }
        if (req?.PhuThu is { Count: > 0 })
        {
            foreach (PhuThuRequest pt in req.PhuThu)
            {
                decimal amt = pt.SoLuong * pt.DonGia;
                Db().ChiTietHoaDon.Add(new DemoChiTietRow { MaChiTiet = ctId++, MaHoaDon = hdId, LoaiKhoan = "PhuThu", TenKhoan = pt.TenKhoan, SoLuong = pt.SoLuong, DonGia = pt.DonGia, ThanhTien = amt });
                total += amt;
            }
        }

        decimal paid = 0m;
        if ((req?.DoiTruTienCoc ?? true) && ds.TienCoc > 0)
        {
            paid = Math.Min(total, ds.TienCoc);
            int pId = Db().ThanhToan.Select(t => t.MaThanhToan).DefaultIfEmpty(0).Max() + 1;
            Db().ThanhToan.Add(new ThanhToanDto(pId, hdId, $"BL-COC-{hdId}-{pId}", paid, req?.PhuongThucCoc ?? "ChuyenKhoan", DateTime.Now, _session.HoTen, "Đối trừ tiền cọc"));
        }

        var row = new DemoHoaDonRow
        {
            MaHoaDon = hdId, MaDatSan = maDatSan, MaPhieuDat = ds.MaPhieuDat, TenKhachHang = ds.TenKhachHang,
            MaNguoiLap = _session.MaNguoiDung, NgayLap = DateTime.Now.ToString("s"),
            HanThanhToan = req?.HanThanhToan ?? DateTime.Today.ToString("yyyy-MM-dd"),
            TongTien = total, DaThu = paid, ConNo = total - paid, TrangThai = "DaPhatHanh"
        };
        Db().HoaDon.Add(row);
        Persist();
        return Task.FromResult(ToHoaDonDto(row, true));
    }

    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req)
    {
        RequireStaff();
        DemoHoaDonRow row = Db().HoaDon.FirstOrDefault(h => h.MaHoaDon == maHoaDon) ?? throw new ApiException(404, "Không tìm thấy hóa đơn.");
        if (row.TrangThai != "DaPhatHanh") throw new ApiException(400, "Chỉ thu tiền hóa đơn Đã phát hành.");
        if (req.SoTien <= 0 || req.SoTien > row.ConNo)
            throw new ApiException(400, $"Số tiền thu phải > 0 và <= dư nợ ({FormatHelper.Currency(row.ConNo)}).");

        int pId = Db().ThanhToan.Select(t => t.MaThanhToan).DefaultIfEmpty(0).Max() + 1;
        var pay = new ThanhToanDto(pId, maHoaDon, $"BL-{DateTime.Now:yyyyMM}-{pId:04d}", req.SoTien, req.PhuongThuc, DateTime.Now, _session.HoTen, req.GhiChu);
        Db().ThanhToan.Add(pay);
        row.DaThu += req.SoTien;
        row.ConNo = row.TongTien - row.DaThu;
        Persist();
        return Task.FromResult(pay);
    }

    public Task<List<BaoTriDto>> ListBaoTriAsync() => Task.FromResult(Db().BaoTriSan.OrderByDescending(b => b.MucUuTien).ToList());

    public Task<BaoTriDto> CreateBaoTriAsync(BaoTriRequest req)
    {
        RequireStaff();
        if ((req.MaSan is null && req.MaDungCu is null) || (req.MaSan is not null && req.MaDungCu is not null))
            throw new ApiException(400, "Chọn đúng 1 đối tượng: Sân hoặc Dụng cụ.");
        int cumId = req.MaSan.HasValue ? FindSan(req.MaSan.Value).MaCum : Db().DungCu.First(d => d.MaDungCu == req.MaDungCu!.Value).MaCum;
        CumSanDto cum = FindCum(cumId);
        string obj = req.MaSan.HasValue ? "Sân " + FindSan(req.MaSan.Value).MaSoSan : Db().DungCu.First(d => d.MaDungCu == req.MaDungCu!.Value).TenDungCu;
        int id = Db().BaoTriSan.Select(b => b.MaBaoTri).DefaultIfEmpty(0).Max() + 1;
        string lbl = req.MucUuTien == 3 ? "Cao" : req.MucUuTien == 2 ? "Vừa" : "Thấp";
        var dto = new BaoTriDto(id, req.MaSan, req.MaDungCu, obj, cum.TenCum, req.TieuDe.Trim(), req.MoTa.Trim(), req.MucUuTien, lbl, "Moi", _session.HoTen, null, DateTime.Now, null, 0);
        Db().BaoTriSan.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    public Task<BaoTriDto> ProcessBaoTriAsync(int id, XuLyBaoTriRequest req)
    {
        RequireStaff();
        int idx = Db().BaoTriSan.FindIndex(b => b.MaBaoTri == id);
        if (idx < 0) throw new ApiException(404, "Không tìm thấy phiếu bảo trì.");
        BaoTriDto old = Db().BaoTriSan[idx];
        var updated = old with { TrangThai = req.TrangThai, NguoiXuLy = _session.HoTen, ChiPhi = req.ChiPhi ?? old.ChiPhi, NgayHoanTat = req.TrangThai == "HoanTat" ? DateTime.Now : old.NgayHoanTat };
        Db().BaoTriSan[idx] = updated;
        Persist();
        return Task.FromResult(updated);
    }

    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null)
    {
        IEnumerable<ThongBaoDto> q = Db().ThongBao;
        if (!string.IsNullOrWhiteSpace(ngay))
            q = q.Where(t => string.CompareOrdinal(t.NgayBatDau, ngay) <= 0 && string.CompareOrdinal(t.NgayKetThuc, ngay) >= 0);
        return Task.FromResult(q.OrderByDescending(t => t.MaThongBao).ToList());
    }

    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req)
    {
        RequireStaff();
        if (req.DoiTuong == "TatCa") RequireAdmin();
        int id = Db().ThongBao.Select(t => t.MaThongBao).DefaultIfEmpty(0).Max() + 1;
        var dto = new ThongBaoDto(id, req.TieuDe.Trim(), req.NoiDung.Trim(), req.DoiTuong, req.MaCum, req.MaKhachHang, req.NgayBatDau, req.NgayKetThuc, req.TrangThai ?? "DaDang", _session.HoTen);
        Db().ThongBao.Add(dto);
        Persist();
        return Task.FromResult(dto);
    }

    private HoaDonDto ToHoaDonDto(DemoHoaDonRow h, bool includeChildren)
    {
        List<ChiTietHoaDonDto> lines = includeChildren
            ? Db().ChiTietHoaDon.Where(c => c.MaHoaDon == h.MaHoaDon).Select(c => new ChiTietHoaDonDto(c.MaChiTiet, c.MaThue, c.LoaiKhoan, c.TenKhoan, c.SoLuong, c.DonGia, c.ThanhTien)).ToList()
            : [];
        List<ThanhToanDto> pays = includeChildren ? Db().ThanhToan.Where(p => p.MaHoaDon == h.MaHoaDon).ToList() : [];
        return new HoaDonDto(h.MaHoaDon, h.MaDatSan, h.MaPhieuDat, h.TenKhachHang,
            DateTime.TryParse(h.NgayLap, out DateTime dt) ? dt : null, h.HanThanhToan, h.TongTien, h.DaThu, h.ConNo, h.TrangThai, lines, pays);
    }

    private void AdjustStock(int maDungCu, int delta)
    {
        int idx = Db().DungCu.FindIndex(d => d.MaDungCu == maDungCu);
        if (idx >= 0)
        {
            DungCuDto d = Db().DungCu[idx];
            Db().DungCu[idx] = d with { SoLuongKhaDung = Math.Clamp(d.SoLuongKhaDung + delta, 0, d.SoLuongTong) };
        }
    }

    private bool HasConflict(int maSan, string ngay, TimeSpan bd, TimeSpan kt) =>
        Db().DatSan.Any(d => d.MaSan == maSan && d.NgayDat == ngay && d.TrangThai != "Huy"
                             && TimeSpan.Parse(d.GioBatDau) < kt && TimeSpan.Parse(d.GioKetThuc) > bd);

    private decimal CalcCourtPrice(SanDto san, DateTime date, TimeSpan bd, TimeSpan kt)
    {
        string loaiNgay = date.DayOfWeek is DayOfWeek.Saturday or DayOfWeek.Sunday ? "CuoiTuan" : "NgayThuong";
        List<KhungGioGiaDto> slots = Db().KhungGioGia.Where(k => k.TrangThai && k.MaCum == san.MaCum && k.LoaiSan == san.LoaiSan && k.LoaiNgay == loaiNgay).ToList();
        double totalMin = (kt - bd).TotalMinutes;
        if (slots.Count == 0) return Math.Round(san.GiaCoBan * (decimal)(totalMin / 60.0), 0);
        decimal total = 0; double covered = 0;
        foreach (KhungGioGiaDto k in slots)
        {
            TimeSpan s = bd > TimeSpan.Parse(k.GioBatDau) ? bd : TimeSpan.Parse(k.GioBatDau);
            TimeSpan e = kt < TimeSpan.Parse(k.GioKetThuc) ? kt : TimeSpan.Parse(k.GioKetThuc);
            if (e > s) { double m = (e - s).TotalMinutes; covered += m; total += Math.Round(k.DonGiaGio * (decimal)(m / 60.0), 0); }
        }
        if (covered < totalMin) total += Math.Round(san.GiaCoBan * (decimal)((totalMin - covered) / 60.0), 0);
        return total;
    }

    private static UserDto ToUserDto(DemoUserRow u) =>
        new(u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, u.TrangThai, DateTime.TryParse(u.NgayTao, out DateTime dt) ? dt : null);

    private DemoUserRow FindUser(int id) => Db().NguoiDung.FirstOrDefault(u => u.MaNguoiDung == id) ?? throw new ApiException(404, "Không tìm thấy người dùng.");
    private CumSanDto FindCum(int id) => Db().CumSan.FirstOrDefault(c => c.MaCum == id) ?? throw new ApiException(404, "Không tìm thấy cụm sân.");
    private SanDto FindSan(int id) => Db().SanTheThao.FirstOrDefault(s => s.MaSan == id) ?? throw new ApiException(404, "Không tìm thấy sân.");
    private void RequireAdmin() { if (!_session.IsAdmin) throw new ApiException(403, "Chỉ Admin mới có quyền."); }
    private void RequireStaff() { if (!_session.IsStaff) throw new ApiException(403, "Chỉ Admin/Quản lý mới có quyền."); }
    private void AssertCanAccessCum(CumSanDto cum) { if (_session.IsQuanLy && cum.MaQuanLy != _session.MaNguoiDung) throw new ApiException(403, "Bạn không phụ trách cụm sân này."); }
}
