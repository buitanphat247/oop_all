using System.Text.Json;
using RentalMIS.WinForms.Config;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Repositories;

/// <summary>
/// Repository Demo Mode cho RentalMIS WinForms (11.912+ bản ghi JSON, giữ toàn bộ ràng buộc nghiệp vụ).
/// </summary>
public sealed class DemoRentalRepository : IRentalRepository
{
    private static readonly JsonSerializerOptions JsonOpts = new()
    {
        PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
        PropertyNameCaseInsensitive = true,
        WriteIndented = true
    };

    private readonly AuthSessionService _session;
    private RentalDemoStore _store = new();
    private readonly object _sync = new();

    public DemoRentalRepository(AuthSessionService session)
    {
        _session = session;
        ReloadOrInit();
    }

    public void ReloadOrInit()
    {
        lock (_sync)
        {
            string work = AppConfig.Current.ResolveWorkingJsonPath();
            string seed = AppConfig.Current.ResolveSeedJsonPath();
            if (File.Exists(work))
            {
                _store = JsonSerializer.Deserialize<RentalDemoStore>(File.ReadAllText(work), JsonOpts) ?? new();
            }
            else if (File.Exists(seed))
            {
                _store = JsonSerializer.Deserialize<RentalDemoStore>(File.ReadAllText(seed), JsonOpts) ?? new();
                Persist();
            }
        }
    }

    public void ResetToSeed()
    {
        lock (_sync)
        {
            string seed = AppConfig.Current.ResolveSeedJsonPath();
            if (File.Exists(seed))
            {
                _store = JsonSerializer.Deserialize<RentalDemoStore>(File.ReadAllText(seed), JsonOpts) ?? new();
                Persist();
            }
        }
    }

    private void Persist()
    {
        try
        {
            string work = AppConfig.Current.ResolveWorkingJsonPath();
            Directory.CreateDirectory(Path.GetDirectoryName(work)!);
            File.WriteAllText(work, JsonSerializer.Serialize(_store, JsonOpts));
        }
        catch { }
    }

    public Task<AuthResponse> LoginAsync(string username, string password)
    {
        lock (_sync)
        {
            DemoUserRecord? u = _store.NguoiDung.FirstOrDefault(x => string.Equals(x.TenDangNhap, username, StringComparison.OrdinalIgnoreCase));
            if (u is null) throw new ApiException(401, "Tên đăng nhập không tồn tại.");
            if (!u.TrangThai) throw new ApiException(403, "Tài khoản đang bị khóa.");
            if (!PasswordHashHelper.Matches(password, u.MatKhauHash)) throw new ApiException(401, "Mật khẩu không chính xác.");
            return Task.FromResult(new AuthResponse($"DEMO-JWT-{Guid.NewGuid()}", u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.TenVaiTro));
        }
    }

    public Task ChangePasswordAsync(ChangePasswordRequest req)
    {
        lock (_sync)
        {
            DemoUserRecord? u = _store.NguoiDung.FirstOrDefault(x => x.MaNguoiDung == _session.MaNguoiDung)
                ?? throw new ApiException(404, "Không tìm thấy người dùng.");
            if (!PasswordHashHelper.Matches(req.MatKhauCu, u.MatKhauHash)) throw new ApiException(400, "Mật khẩu cũ không đúng.");
            u.MatKhauHash = PasswordHashHelper.Sha256Prefixed(req.MatKhauMoi);
            Persist();
            return Task.CompletedTask;
        }
    }

    public Task<List<VaiTroDto>> ListRolesAsync() => Task.FromResult(_store.VaiTro.ToList());

    public Task<List<UserDto>> ListUsersAsync() => Task.FromResult(_store.NguoiDung.Select(u => new UserDto(
        u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, u.TrangThai, null)).ToList());

    public Task<List<UserDto>> ListManagersAsync() => Task.FromResult(_store.NguoiDung
        .Where(u => !string.Equals(u.TenVaiTro, "CuDan", StringComparison.OrdinalIgnoreCase) && u.TrangThai)
        .Select(u => new UserDto(u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, u.TrangThai, null)).ToList());

    public Task<UserDto> CreateUserAsync(CreateUserRequest req)
    {
        lock (_sync)
        {
            if (_store.NguoiDung.Any(u => string.Equals(u.TenDangNhap, req.TenDangNhap, StringComparison.OrdinalIgnoreCase)))
                throw new ApiException(409, "Tên đăng nhập đã tồn tại.");
            VaiTroDto role = _store.VaiTro.FirstOrDefault(r => string.Equals(r.TenVaiTro, req.VaiTro, StringComparison.OrdinalIgnoreCase))
                ?? throw new ApiException(400, "Vai trò không hợp lệ.");
            var rec = new DemoUserRecord
            {
                MaNguoiDung = _store.NguoiDung.Select(x => x.MaNguoiDung).DefaultIfEmpty(0).Max() + 1,
                MaVaiTro = role.MaVaiTro,
                TenVaiTro = role.TenVaiTro,
                TenDangNhap = req.TenDangNhap,
                MatKhauHash = PasswordHashHelper.Sha256Prefixed(req.MatKhau),
                HoTen = req.HoTen,
                Email = req.Email,
                SoDienThoai = req.SoDienThoai,
                TrangThai = true,
                NgayTao = DateTime.Now.ToString("s")
            };
            _store.NguoiDung.Add(rec);
            Persist();
            return Task.FromResult(new UserDto(rec.MaNguoiDung, rec.TenDangNhap, rec.HoTen, rec.Email, rec.SoDienThoai, rec.TenVaiTro, rec.TrangThai, DateTime.Now));
        }
    }

    public Task<UserDto> ToggleUserStatusAsync(int userId, bool active)
    {
        lock (_sync)
        {
            DemoUserRecord u = _store.NguoiDung.FirstOrDefault(x => x.MaNguoiDung == userId) ?? throw new ApiException(404, "Không thấy user.");
            u.TrangThai = active;
            Persist();
            return Task.FromResult(new UserDto(u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, u.TrangThai, null));
        }
    }

    private HashSet<int>? AllowedKhuIds()
    {
        if (!_session.IsQuanLy) return null;
        return _store.KhuTro.Where(k => k.MaQuanLy == _session.MaNguoiDung).Select(k => k.MaKhu).ToHashSet();
    }

    public Task<List<KhuTroDto>> ListKhuTroAsync()
    {
        HashSet<int>? allowed = AllowedKhuIds();
        return Task.FromResult(_store.KhuTro.Where(k => allowed is null || allowed.Contains(k.MaKhu))
            .Select(k => new KhuTroDto(k.MaKhu, k.TenKhu, k.DiaChi, k.MaQuanLy, k.TenQuanLy, k.SoDienThoai, k.TrangThai, null)).ToList());
    }

    public Task<KhuTroDto> CreateKhuTroAsync(KhuTroRequest req)
    {
        lock (_sync)
        {
            DemoUserRecord ql = _store.NguoiDung.FirstOrDefault(u => u.MaNguoiDung == req.MaQuanLy) ?? throw new ApiException(404, "Không thấy quản lý.");
            var rec = new DemoKhuTroRecord
            {
                MaKhu = _store.KhuTro.Select(x => x.MaKhu).DefaultIfEmpty(0).Max() + 1,
                TenKhu = req.TenKhu, DiaChi = req.DiaChi, MaQuanLy = req.MaQuanLy, TenQuanLy = ql.HoTen,
                SoDienThoai = req.SoDienThoai, TrangThai = req.TrangThai ?? true, NgayTao = DateTime.Now.ToString("s")
            };
            _store.KhuTro.Add(rec);
            Persist();
            return Task.FromResult(new KhuTroDto(rec.MaKhu, rec.TenKhu, rec.DiaChi, rec.MaQuanLy, rec.TenQuanLy, rec.SoDienThoai, rec.TrangThai, DateTime.Now));
        }
    }

    public Task<KhuTroDto> UpdateKhuTroAsync(int id, KhuTroRequest req)
    {
        lock (_sync)
        {
            DemoKhuTroRecord k = _store.KhuTro.FirstOrDefault(x => x.MaKhu == id) ?? throw new ApiException(404, "Không thấy khu trọ.");
            DemoUserRecord ql = _store.NguoiDung.FirstOrDefault(u => u.MaNguoiDung == req.MaQuanLy) ?? throw new ApiException(404, "Không thấy quản lý.");
            k.TenKhu = req.TenKhu; k.DiaChi = req.DiaChi; k.MaQuanLy = req.MaQuanLy; k.TenQuanLy = ql.HoTen;
            k.SoDienThoai = req.SoDienThoai; k.TrangThai = req.TrangThai ?? k.TrangThai;
            Persist();
            return Task.FromResult(new KhuTroDto(k.MaKhu, k.TenKhu, k.DiaChi, k.MaQuanLy, k.TenQuanLy, k.SoDienThoai, k.TrangThai, null));
        }
    }

    public Task DeleteKhuTroAsync(int id)
    {
        lock (_sync)
        {
            if (_store.Phong.Any(p => p.MaKhu == id)) throw new ApiException(409, "Không thể xóa khu trọ đang có phòng trực thuộc.");
            _store.KhuTro.RemoveAll(k => k.MaKhu == id);
            Persist();
            return Task.CompletedTask;
        }
    }

    public Task<List<PhongDto>> ListPhongAsync(int? maKhu = null)
    {
        HashSet<int>? allowed = AllowedKhuIds();
        return Task.FromResult(_store.Phong
            .Where(p => (!maKhu.HasValue || p.MaKhu == maKhu.Value) && (allowed is null || allowed.Contains(p.MaKhu)))
            .Select(p => new PhongDto(p.MaPhong, p.MaKhu, p.TenKhu, p.SoPhong, p.DienTich, p.GiaPhong, p.SucChua, p.TrangThai, p.MoTa)).ToList());
    }

    public async Task<List<PhongDto>> FindAvailableRoomsAsync(int? maKhu, string? tuNgay, string? denNgay)
    {
        List<PhongDto> rooms = await ListPhongAsync(maKhu);
        return rooms.Where(p =>
        {
            if (p.TrangThai != "SanSang") return false;
            string bd = string.IsNullOrWhiteSpace(tuNgay) ? DateTime.Today.ToString("yyyy-MM-dd") : tuNgay!;
            string kt = string.IsNullOrWhiteSpace(denNgay) ? DateTime.Today.AddYears(1).ToString("yyyy-MM-dd") : denNgay!;
            return !_store.HopDongThue.Any(h => h.MaPhong == p.MaPhong && h.TrangThai == "HieuLuc"
                && !(string.CompareOrdinal(kt, h.NgayBatDau) < 0 || string.CompareOrdinal(bd, h.NgayKetThuc) > 0));
        }).ToList();
    }

    public Task<PhongDto> CreatePhongAsync(PhongRequest req)
    {
        lock (_sync)
        {
            DemoKhuTroRecord k = _store.KhuTro.FirstOrDefault(x => x.MaKhu == req.MaKhu) ?? throw new ApiException(404, "Không thấy khu trọ.");
            var rec = new DemoPhongRecord
            {
                MaPhong = _store.Phong.Select(x => x.MaPhong).DefaultIfEmpty(0).Max() + 1,
                MaKhu = req.MaKhu, TenKhu = k.TenKhu, SoPhong = req.SoPhong, DienTich = req.DienTich,
                GiaPhong = req.GiaPhong, SucChua = req.SucChua, TrangThai = req.TrangThai ?? "SanSang", MoTa = req.MoTa
            };
            _store.Phong.Add(rec);
            Persist();
            return Task.FromResult(new PhongDto(rec.MaPhong, rec.MaKhu, rec.TenKhu, rec.SoPhong, rec.DienTich, rec.GiaPhong, rec.SucChua, rec.TrangThai, rec.MoTa));
        }
    }

    public Task<PhongDto> UpdatePhongAsync(int id, PhongRequest req)
    {
        lock (_sync)
        {
            DemoPhongRecord p = _store.Phong.FirstOrDefault(x => x.MaPhong == id) ?? throw new ApiException(404, "Không thấy phòng.");
            DemoKhuTroRecord k = _store.KhuTro.FirstOrDefault(x => x.MaKhu == req.MaKhu) ?? throw new ApiException(404, "Không thấy khu trọ.");
            p.MaKhu = req.MaKhu; p.TenKhu = k.TenKhu; p.SoPhong = req.SoPhong; p.DienTich = req.DienTich;
            p.GiaPhong = req.GiaPhong; p.SucChua = req.SucChua; p.TrangThai = req.TrangThai ?? p.TrangThai; p.MoTa = req.MoTa;
            Persist();
            return Task.FromResult(new PhongDto(p.MaPhong, p.MaKhu, p.TenKhu, p.SoPhong, p.DienTich, p.GiaPhong, p.SucChua, p.TrangThai, p.MoTa));
        }
    }

    public Task DeletePhongAsync(int id)
    {
        lock (_sync)
        {
            if (_store.HopDongThue.Any(h => h.MaPhong == id)) throw new ApiException(409, "Không thể xóa phòng đã phát sinh hợp đồng thuê.");
            _store.Phong.RemoveAll(p => p.MaPhong == id);
            Persist();
            return Task.CompletedTask;
        }
    }

    public Task<List<CuDanDto>> SearchCuDanAsync(string? keyword = null)
    {
        string kw = keyword?.Trim() ?? string.Empty;
        return Task.FromResult(_store.CuDan
            .Where(c => string.IsNullOrEmpty(kw) || c.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase) || c.Cccd.Contains(kw) || c.SoDienThoai.Contains(kw))
            .Select(c => new CuDanDto(c.MaCuDan, c.MaNguoiDung, c.HoTen, c.Cccd, c.NgaySinh, c.GioiTinh, c.SoDienThoai, c.DiaChiThuongTru, c.TrangThai, null)).ToList());
    }

    public Task<CuDanDto> CreateCuDanAsync(CuDanRequest req)
    {
        lock (_sync)
        {
            if (_store.CuDan.Any(c => c.Cccd == req.Cccd)) throw new ApiException(409, "CCCD đã tồn tại.");
            var rec = new DemoCuDanRecord
            {
                MaCuDan = _store.CuDan.Select(x => x.MaCuDan).DefaultIfEmpty(0).Max() + 1,
                MaNguoiDung = req.MaNguoiDung, HoTen = req.HoTen, Cccd = req.Cccd, NgaySinh = req.NgaySinh,
                GioiTinh = req.GioiTinh, SoDienThoai = req.SoDienThoai, DiaChiThuongTru = req.DiaChiThuongTru, TrangThai = req.TrangThai ?? true
            };
            _store.CuDan.Add(rec);
            Persist();
            return Task.FromResult(new CuDanDto(rec.MaCuDan, rec.MaNguoiDung, rec.HoTen, rec.Cccd, rec.NgaySinh, rec.GioiTinh, rec.SoDienThoai, rec.DiaChiThuongTru, rec.TrangThai, null));
        }
    }

    public Task<CuDanDto> UpdateCuDanAsync(int id, CuDanRequest req)
    {
        lock (_sync)
        {
            DemoCuDanRecord c = _store.CuDan.FirstOrDefault(x => x.MaCuDan == id) ?? throw new ApiException(404, "Không thấy cư dân.");
            c.HoTen = req.HoTen; c.Cccd = req.Cccd; c.NgaySinh = req.NgaySinh; c.GioiTinh = req.GioiTinh;
            c.SoDienThoai = req.SoDienThoai; c.DiaChiThuongTru = req.DiaChiThuongTru; c.TrangThai = req.TrangThai ?? c.TrangThai;
            Persist();
            return Task.FromResult(new CuDanDto(c.MaCuDan, c.MaNguoiDung, c.HoTen, c.Cccd, c.NgaySinh, c.GioiTinh, c.SoDienThoai, c.DiaChiThuongTru, c.TrangThai, null));
        }
    }

    public Task DeleteCuDanAsync(int id)
    {
        lock (_sync)
        {
            if (_store.HopDongThue.Any(h => h.MaCuDan == id)) throw new ApiException(409, "Không thể xóa cư dân đã có hợp đồng thuê.");
            _store.CuDan.RemoveAll(c => c.MaCuDan == id);
            Persist();
            return Task.CompletedTask;
        }
    }

    public Task<List<HopDongDto>> ListHopDongAsync()
    {
        HashSet<int>? allowed = AllowedKhuIds();
        HashSet<int>? myCd = _session.IsCuDan ? _store.CuDan.Where(c => c.MaNguoiDung == _session.MaNguoiDung).Select(c => c.MaCuDan).ToHashSet() : null;
        return Task.FromResult(_store.HopDongThue
            .Where(h => (allowed is null || allowed.Contains(h.MaKhu)) && (myCd is null || myCd.Contains(h.MaCuDan)))
            .Select(ToDto).ToList());
    }

    public Task<HopDongDto> CreateHopDongAsync(HopDongRequest req)
    {
        lock (_sync)
        {
            DemoPhongRecord p = _store.Phong.FirstOrDefault(x => x.MaPhong == req.MaPhong) ?? throw new ApiException(404, "Không thấy phòng.");
            DemoCuDanRecord c = _store.CuDan.FirstOrDefault(x => x.MaCuDan == req.MaCuDan) ?? throw new ApiException(404, "Không thấy cư dân.");
            if (p.TrangThai == "BaoTri") throw new ApiException(409, "Phòng đang bảo trì.");
            bool overlap = _store.HopDongThue.Any(h => h.MaPhong == req.MaPhong && h.TrangThai == "HieuLuc"
                && !(string.CompareOrdinal(req.NgayKetThuc, h.NgayBatDau) < 0 || string.CompareOrdinal(req.NgayBatDau, h.NgayKetThuc) > 0));
            if (overlap) throw new ApiException(409, "Phòng đang có hợp đồng hiệu lực trùng khoảng thời gian.");
            int id = _store.HopDongThue.Select(x => x.MaHopDong).DefaultIfEmpty(0).Max() + 1;
            var rec = new DemoHopDongRecord
            {
                MaHopDong = id, SoHopDong = string.IsNullOrWhiteSpace(req.SoHopDong) ? $"HD-{DateTime.Today.Year}-{id:D4}" : req.SoHopDong!,
                MaPhong = p.MaPhong, SoPhong = p.SoPhong, MaKhu = p.MaKhu, TenKhu = p.TenKhu,
                MaCuDan = c.MaCuDan, TenCuDan = c.HoTen, SoDienThoai = c.SoDienThoai,
                NgayLap = DateTime.Today.ToString("yyyy-MM-dd"), NgayBatDau = req.NgayBatDau, NgayKetThuc = req.NgayKetThuc,
                GiaThue = req.GiaThue, TienCoc = req.TienCoc ?? req.GiaThue, TrangThai = "HieuLuc", GhiChu = req.GhiChu
            };
            _store.HopDongThue.Add(rec);
            Persist();
            return Task.FromResult(ToDto(rec));
        }
    }

    public Task<HopDongDto> GiaHanHopDongAsync(int id, GiaHanHopDongRequest req)
    {
        lock (_sync)
        {
            DemoHopDongRecord h = _store.HopDongThue.FirstOrDefault(x => x.MaHopDong == id) ?? throw new ApiException(404, "Không thấy hợp đồng.");
            if (string.CompareOrdinal(req.NgayKetThucMoi, h.NgayKetThuc) <= 0) throw new ApiException(400, "Ngày kết thúc mới phải sau ngày kết thúc cũ.");
            h.NgayKetThuc = req.NgayKetThucMoi;
            if (req.GiaThueMoi.HasValue && req.GiaThueMoi > 0) h.GiaThue = req.GiaThueMoi.Value;
            h.TrangThai = "HieuLuc";
            if (!string.IsNullOrWhiteSpace(req.GhiChu)) h.GhiChu = req.GhiChu;
            Persist();
            return Task.FromResult(ToDto(h));
        }
    }

    public Task<HopDongDto> ThanhLyHopDongAsync(int id, ThanhLyHopDongRequest req)
    {
        lock (_sync)
        {
            DemoHopDongRecord h = _store.HopDongThue.FirstOrDefault(x => x.MaHopDong == id) ?? throw new ApiException(404, "Không thấy hợp đồng.");
            h.TrangThai = "ThanhLy";
            h.NgayThanhLy = req.NgayThanhLy ?? DateTime.Today.ToString("yyyy-MM-dd");
            if (!string.IsNullOrWhiteSpace(req.GhiChu)) h.GhiChu = req.GhiChu;
            Persist();
            return Task.FromResult(ToDto(h));
        }
    }

    public Task<List<DichVuDto>> ListDichVuAsync() => Task.FromResult(_store.DichVu
        .Select(d => new DichVuDto(d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh, d.DonGia, d.TrangThai, d.MoTa)).ToList());

    public Task<DichVuDto> CreateDichVuAsync(DichVuRequest req)
    {
        lock (_sync)
        {
            var rec = new DemoDichVuRecord
            {
                MaDichVu = _store.DichVu.Select(x => x.MaDichVu).DefaultIfEmpty(0).Max() + 1,
                TenDichVu = req.TenDichVu, LoaiDichVu = req.LoaiDichVu, DonViTinh = req.DonViTinh,
                DonGia = req.DonGia, TrangThai = req.TrangThai ?? true, MoTa = req.MoTa
            };
            _store.DichVu.Add(rec);
            Persist();
            return Task.FromResult(new DichVuDto(rec.MaDichVu, rec.TenDichVu, rec.LoaiDichVu, rec.DonViTinh, rec.DonGia, rec.TrangThai, rec.MoTa));
        }
    }

    public Task<DichVuDto> UpdateDichVuAsync(int id, DichVuRequest req)
    {
        lock (_sync)
        {
            DemoDichVuRecord d = _store.DichVu.FirstOrDefault(x => x.MaDichVu == id) ?? throw new ApiException(404, "Không thấy dịch vụ.");
            d.TenDichVu = req.TenDichVu; d.LoaiDichVu = req.LoaiDichVu; d.DonViTinh = req.DonViTinh;
            d.DonGia = req.DonGia; d.TrangThai = req.TrangThai ?? d.TrangThai; d.MoTa = req.MoTa;
            Persist();
            return Task.FromResult(new DichVuDto(d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh, d.DonGia, d.TrangThai, d.MoTa));
        }
    }

    public Task<List<DangKyDichVuDto>> ListDangKyDichVuAsync(int maHopDong) => Task.FromResult(_store.DangKyDichVu
        .Where(x => x.MaHopDong == maHopDong)
        .Select(x => new DangKyDichVuDto(x.MaDangKy, x.MaHopDong, x.SoHopDong, x.MaDichVu, x.TenDichVu, x.LoaiDichVu, x.DonViTinh, x.NgayBatDau, x.NgayKetThuc, x.DonGiaApDung, x.SoLuong, x.TrangThai)).ToList());

    public Task<DangKyDichVuDto> RegisterServiceAsync(DangKyDichVuRequest req)
    {
        lock (_sync)
        {
            DemoHopDongRecord h = _store.HopDongThue.FirstOrDefault(x => x.MaHopDong == req.MaHopDong) ?? throw new ApiException(404, "Không thấy hợp đồng.");
            DemoDichVuRecord d = _store.DichVu.FirstOrDefault(x => x.MaDichVu == req.MaDichVu) ?? throw new ApiException(404, "Không thấy dịch vụ.");
            var rec = new DemoDangKyDichVuRecord
            {
                MaDangKy = _store.DangKyDichVu.Select(x => x.MaDangKy).DefaultIfEmpty(0).Max() + 1,
                MaHopDong = h.MaHopDong, SoHopDong = h.SoHopDong, MaDichVu = d.MaDichVu, TenDichVu = d.TenDichVu,
                LoaiDichVu = d.LoaiDichVu, DonViTinh = d.DonViTinh,
                NgayBatDau = req.NgayBatDau ?? DateTime.Today.ToString("yyyy-MM-dd"),
                DonGiaApDung = req.DonGiaApDung ?? d.DonGia, SoLuong = req.SoLuong ?? 1, TrangThai = "HoatDong"
            };
            _store.DangKyDichVu.Add(rec);
            Persist();
            return Task.FromResult(new DangKyDichVuDto(rec.MaDangKy, rec.MaHopDong, rec.SoHopDong, rec.MaDichVu, rec.TenDichVu, rec.LoaiDichVu, rec.DonViTinh, rec.NgayBatDau, rec.NgayKetThuc, rec.DonGiaApDung, rec.SoLuong, rec.TrangThai));
        }
    }

    public Task<DangKyDichVuDto> CancelServiceAsync(int maDangKy)
    {
        lock (_sync)
        {
            DemoDangKyDichVuRecord x = _store.DangKyDichVu.FirstOrDefault(r => r.MaDangKy == maDangKy) ?? throw new ApiException(404, "Không thấy đăng ký.");
            x.TrangThai = "Huy";
            x.NgayKetThuc = DateTime.Today.ToString("yyyy-MM-dd");
            Persist();
            return Task.FromResult(new DangKyDichVuDto(x.MaDangKy, x.MaHopDong, x.SoHopDong, x.MaDichVu, x.TenDichVu, x.LoaiDichVu, x.DonViTinh, x.NgayBatDau, x.NgayKetThuc, x.DonGiaApDung, x.SoLuong, x.TrangThai));
        }
    }

    public Task<List<ChiSoDto>> ListChiSoAsync(int thang, int nam) => Task.FromResult(_store.ChiSoDienNuoc
        .Where(c => (thang == 0 || c.Thang == thang) && (nam == 0 || c.Nam == nam))
        .Select(c => new ChiSoDto(c.MaChiSo, c.MaPhong, c.SoPhong, c.TenKhu, c.Thang, c.Nam, c.DienCu, c.DienMoi, c.SoKwh, c.NuocCu, c.NuocMoi, c.SoKhoiNuoc, null, c.NguoiGhi)).ToList());

    public Task<List<ChiSoDto>> RecordBatchChiSoAsync(List<ChiSoRequest> items)
    {
        lock (_sync)
        {
            List<ChiSoDto> result = [];
            foreach (ChiSoRequest req in items)
            {
                int dCu = req.DienCu ?? 0;
                int nCu = req.NuocCu ?? 0;
                if (req.DienMoi < dCu) throw new ApiException(400, "Chỉ số điện mới không được nhỏ hơn chỉ số cũ.");
                if (req.NuocMoi < nCu) throw new ApiException(400, "Chỉ số nước mới không được nhỏ hơn chỉ số cũ.");
                DemoPhongRecord p = _store.Phong.FirstOrDefault(x => x.MaPhong == req.MaPhong) ?? throw new ApiException(404, "Không thấy phòng.");
                DemoChiSoRecord? existing = _store.ChiSoDienNuoc.FirstOrDefault(c => c.MaPhong == req.MaPhong && c.Thang == req.Thang && c.Nam == req.Nam);
                if (existing is null)
                {
                    existing = new DemoChiSoRecord { MaChiSo = _store.ChiSoDienNuoc.Select(x => x.MaChiSo).DefaultIfEmpty(0).Max() + 1 };
                    _store.ChiSoDienNuoc.Add(existing);
                }
                existing.MaPhong = p.MaPhong; existing.SoPhong = p.SoPhong; existing.TenKhu = p.TenKhu;
                existing.Thang = req.Thang; existing.Nam = req.Nam;
                existing.DienCu = dCu; existing.DienMoi = req.DienMoi; existing.SoKwh = req.DienMoi - dCu;
                existing.NuocCu = nCu; existing.NuocMoi = req.NuocMoi; existing.SoKhoiNuoc = req.NuocMoi - nCu;
                existing.NgayGhi = DateTime.Now.ToString("s"); existing.MaNguoiGhi = _session.MaNguoiDung; existing.NguoiGhi = _session.HoTen;
                result.Add(new ChiSoDto(existing.MaChiSo, existing.MaPhong, existing.SoPhong, existing.TenKhu, existing.Thang, existing.Nam, existing.DienCu, existing.DienMoi, existing.SoKwh, existing.NuocCu, existing.NuocMoi, existing.SoKhoiNuoc, DateTime.Now, existing.NguoiGhi));
            }
            Persist();
            return Task.FromResult(result);
        }
    }

    public Task<List<HoaDonDto>> ListHoaDonAsync()
    {
        HashSet<int>? myContracts = _session.IsCuDan
            ? _store.HopDongThue.Where(h => _store.CuDan.Any(c => c.MaCuDan == h.MaCuDan && c.MaNguoiDung == _session.MaNguoiDung)).Select(h => h.MaHopDong).ToHashSet()
            : null;
        return Task.FromResult(_store.HoaDon.Where(h => myContracts is null || myContracts.Contains(h.MaHopDong)).Select(ToDto).ToList());
    }

    public Task<HoaDonDto> GetHoaDonAsync(int id)
    {
        DemoHoaDonRecord h = _store.HoaDon.FirstOrDefault(x => x.MaHoaDon == id) ?? throw new ApiException(404, "Không thấy hóa đơn.");
        return Task.FromResult(ToDto(h));
    }

    public Task<BatchHoaDonResultDto> GenerateBatchHoaDonAsync(GenerateBatchHoaDonRequest req)
    {
        lock (_sync)
        {
            List<HoaDonDto> created = [];
            int skipped = 0;
            decimal giaDien = _store.DichVu.FirstOrDefault(d => d.LoaiDichVu == "Dien")?.DonGia ?? 3500m;
            decimal giaNuoc = _store.DichVu.FirstOrDefault(d => d.LoaiDichVu == "Nuoc")?.DonGia ?? 18000m;

            foreach (DemoHopDongRecord hd in _store.HopDongThue.Where(h => h.TrangThai == "HieuLuc" && (!req.MaKhu.HasValue || h.MaKhu == req.MaKhu)))
            {
                if (_store.HoaDon.Any(x => x.MaHopDong == hd.MaHopDong && x.Thang == req.Thang && x.Nam == req.Nam))
                {
                    skipped++; continue;
                }
                int id = _store.HoaDon.Select(x => x.MaHoaDon).DefaultIfEmpty(0).Max() + 1;
                int nextCt = _store.ChiTietHoaDon.Select(x => x.MaChiTiet).DefaultIfEmpty(0).Max() + 1;
                List<DemoChiTietHoaDonRecord> lines =
                [
                    new DemoChiTietHoaDonRecord { MaChiTiet = nextCt++, MaHoaDon = id, LoaiKhoan = "TienPhong", TenKhoan = $"Tiền phòng {hd.SoPhong} T{req.Thang}/{req.Nam}", SoLuong = 1, DonGia = hd.GiaThue, ThanhTien = hd.GiaThue }
                ];
                DemoChiSoRecord? cs = _store.ChiSoDienNuoc.FirstOrDefault(c => c.MaPhong == hd.MaPhong && c.Thang == req.Thang && c.Nam == req.Nam);
                if (cs != null)
                {
                    lines.Add(new DemoChiTietHoaDonRecord { MaChiTiet = nextCt++, MaHoaDon = id, MaChiSo = cs.MaChiSo, LoaiKhoan = "Dien", TenKhoan = $"Điện ({cs.SoKwh} kWh)", SoLuong = cs.SoKwh, DonGia = giaDien, ThanhTien = cs.SoKwh * giaDien });
                    lines.Add(new DemoChiTietHoaDonRecord { MaChiTiet = nextCt++, MaHoaDon = id, MaChiSo = cs.MaChiSo, LoaiKhoan = "Nuoc", TenKhoan = $"Nước ({cs.SoKhoiNuoc} m3)", SoLuong = cs.SoKhoiNuoc, DonGia = giaNuoc, ThanhTien = cs.SoKhoiNuoc * giaNuoc });
                }
                foreach (DemoDangKyDichVuRecord dk in _store.DangKyDichVu.Where(r => r.MaHopDong == hd.MaHopDong && r.TrangThai == "HoatDong"))
                {
                    lines.Add(new DemoChiTietHoaDonRecord { MaChiTiet = nextCt++, MaHoaDon = id, MaDangKy = dk.MaDangKy, LoaiKhoan = "DichVu", TenKhoan = dk.TenDichVu, SoLuong = dk.SoLuong, DonGia = dk.DonGiaApDung, ThanhTien = dk.SoLuong * dk.DonGiaApDung });
                }
                decimal total = lines.Sum(l => l.ThanhTien);
                var inv = new DemoHoaDonRecord
                {
                    MaHoaDon = id, MaHopDong = hd.MaHopDong, SoHopDong = hd.SoHopDong, SoPhong = hd.SoPhong, TenKhu = hd.TenKhu,
                    TenCuDan = hd.TenCuDan, Thang = req.Thang, Nam = req.Nam,
                    NgayLap = DateTime.Today.ToString("yyyy-MM-dd"),
                    HanThanhToan = req.HanThanhToan ?? DateTime.Today.AddDays(10).ToString("yyyy-MM-dd"),
                    TongTien = total, DaThu = 0, ConNo = total, TrangThai = "DaPhatHanh", MaNguoiLap = _session.MaNguoiDung
                };
                _store.HoaDon.Add(inv);
                _store.ChiTietHoaDon.AddRange(lines);
                created.Add(ToDto(inv));
            }
            Persist();
            return Task.FromResult(new BatchHoaDonResultDto(created.Count, skipped, created));
        }
    }

    public Task<HoaDonDto> PhatHanhHoaDonAsync(int id)
    {
        lock (_sync)
        {
            DemoHoaDonRecord h = _store.HoaDon.FirstOrDefault(x => x.MaHoaDon == id) ?? throw new ApiException(404, "Không thấy hóa đơn.");
            if (h.TrangThai != "Nhap") throw new ApiException(409, "Hóa đơn đã phát hành hoặc đã khóa.");
            h.TrangThai = "DaPhatHanh";
            Persist();
            return Task.FromResult(ToDto(h));
        }
    }

    public Task<List<ThanhToanDto>> ListThanhToanAsync() => Task.FromResult(_store.ThanhToan
        .Select(t => new ThanhToanDto(t.MaThanhToan, t.MaHoaDon, t.MaBienLai, t.SoTien, t.PhuongThuc, null, t.NguoiThu, t.GhiChu)).ToList());

    public Task<ThanhToanDto> RecordPaymentAsync(int maHoaDon, ThanhToanRequest req)
    {
        lock (_sync)
        {
            DemoHoaDonRecord h = _store.HoaDon.FirstOrDefault(x => x.MaHoaDon == maHoaDon) ?? throw new ApiException(404, "Không thấy hóa đơn.");
            if (h.TrangThai == "Nhap") throw new ApiException(409, "Không thể thanh toán hóa đơn trạng thái Nháp.");
            if (req.SoTien <= 0) throw new ApiException(400, "Số tiền phải > 0.");
            if (req.SoTien > h.ConNo) throw new ApiException(409, $"Số tiền thanh toán vượt quá công nợ ({h.ConNo:N0} đ).");

            int id = _store.ThanhToan.Select(x => x.MaThanhToan).DefaultIfEmpty(0).Max() + 1;
            var tt = new DemoThanhToanRecord
            {
                MaThanhToan = id, MaHoaDon = maHoaDon, MaNguoiThu = _session.MaNguoiDung, NguoiThu = _session.HoTen,
                MaBienLai = $"BL-DEMO-{id}", SoTien = req.SoTien, PhuongThuc = req.PhuongThuc,
                NgayThanhToan = DateTime.Now.ToString("s"), GhiChu = req.GhiChu
            };
            h.DaThu += req.SoTien;
            h.ConNo = h.TongTien - h.DaThu;
            _store.ThanhToan.Add(tt);
            Persist();
            return Task.FromResult(new ThanhToanDto(tt.MaThanhToan, tt.MaHoaDon, tt.MaBienLai, tt.SoTien, tt.PhuongThuc, DateTime.Now, tt.NguoiThu, tt.GhiChu));
        }
    }

    public Task<List<SuCoDto>> ListSuCoAsync() => Task.FromResult(_store.SuCoBaoTri
        .Select(s => new SuCoDto(s.MaSuCo, s.MaPhong, s.SoPhong, s.TenKhu, s.MaCuDan, s.TenCuDan, s.TieuDe, s.MoTa, s.MucUuTien, s.TenMucUuTien, s.TrangThai, s.NguoiXuLy, null, null, s.ChiPhi)).ToList());

    public Task<SuCoDto> CreateSuCoAsync(SuCoRequest req)
    {
        lock (_sync)
        {
            DemoPhongRecord p = _store.Phong.FirstOrDefault(x => x.MaPhong == req.MaPhong) ?? throw new ApiException(404, "Không thấy phòng.");
            var rec = new DemoSuCoRecord
            {
                MaSuCo = _store.SuCoBaoTri.Select(x => x.MaSuCo).DefaultIfEmpty(0).Max() + 1,
                MaPhong = p.MaPhong, SoPhong = p.SoPhong, TenKhu = p.TenKhu, MaCuDan = req.MaCuDan,
                TieuDe = req.TieuDe, MoTa = req.MoTa, MucUuTien = req.MucUuTien,
                TenMucUuTien = req.MucUuTien == 3 ? "Khẩn cấp" : (req.MucUuTien == 2 ? "Cao" : "Bình thường"),
                TrangThai = "Moi", NgayBao = DateTime.Now.ToString("s"), ChiPhi = 0
            };
            _store.SuCoBaoTri.Add(rec);
            Persist();
            return Task.FromResult(new SuCoDto(rec.MaSuCo, rec.MaPhong, rec.SoPhong, rec.TenKhu, rec.MaCuDan, rec.TenCuDan, rec.TieuDe, rec.MoTa, rec.MucUuTien, rec.TenMucUuTien, rec.TrangThai, rec.NguoiXuLy, DateTime.Now, null, rec.ChiPhi));
        }
    }

    public Task<SuCoDto> ProcessSuCoAsync(int id, XuLySuCoRequest req)
    {
        lock (_sync)
        {
            DemoSuCoRecord s = _store.SuCoBaoTri.FirstOrDefault(x => x.MaSuCo == id) ?? throw new ApiException(404, "Không thấy sự cố.");
            s.TrangThai = req.TrangThai;
            s.NguoiXuLy = _session.HoTen;
            if (req.ChiPhi.HasValue) s.ChiPhi = req.ChiPhi.Value;
            if (req.TrangThai == "HoanTat") s.NgayHoanTat = DateTime.Now.ToString("s");
            Persist();
            return Task.FromResult(new SuCoDto(s.MaSuCo, s.MaPhong, s.SoPhong, s.TenKhu, s.MaCuDan, s.TenCuDan, s.TieuDe, s.MoTa, s.MucUuTien, s.TenMucUuTien, s.TrangThai, s.NguoiXuLy, null, null, s.ChiPhi));
        }
    }

    public Task<List<ThongBaoDto>> ListThongBaoHieuLucAsync(string? ngay = null) => Task.FromResult(_store.ThongBao
        .Select(t => new ThongBaoDto(t.MaThongBao, t.TieuDe, t.NoiDung, t.DoiTuong, t.MaKhu, t.MaPhong, t.NgayBatDau, t.NgayKetThuc, t.TrangThai, t.NguoiDang)).ToList());

    public Task<ThongBaoDto> CreateThongBaoAsync(ThongBaoRequest req)
    {
        lock (_sync)
        {
            var rec = new DemoThongBaoRecord
            {
                MaThongBao = _store.ThongBao.Select(x => x.MaThongBao).DefaultIfEmpty(0).Max() + 1,
                MaNguoiDang = _session.MaNguoiDung, NguoiDang = _session.HoTen,
                TieuDe = req.TieuDe, NoiDung = req.NoiDung, DoiTuong = req.DoiTuong,
                MaKhu = req.MaKhu, MaPhong = req.MaPhong, NgayBatDau = req.NgayBatDau, NgayKetThuc = req.NgayKetThuc, TrangThai = "DaDang"
            };
            _store.ThongBao.Add(rec);
            Persist();
            return Task.FromResult(new ThongBaoDto(rec.MaThongBao, rec.TieuDe, rec.NoiDung, rec.DoiTuong, rec.MaKhu, rec.MaPhong, rec.NgayBatDau, rec.NgayKetThuc, rec.TrangThai, rec.NguoiDang));
        }
    }

    private static HopDongDto ToDto(DemoHopDongRecord h) => new(
        h.MaHopDong, h.SoHopDong, h.MaPhong, h.SoPhong, h.MaKhu, h.TenKhu, h.MaCuDan, h.TenCuDan,
        h.SoDienThoai, h.NgayLap, h.NgayBatDau, h.NgayKetThuc, h.GiaThue, h.TienCoc, h.TrangThai, h.NgayThanhLy, h.GhiChu);

    private HoaDonDto ToDto(DemoHoaDonRecord h)
    {
        List<ChiTietHoaDonDto> cts = _store.ChiTietHoaDon.Where(c => c.MaHoaDon == h.MaHoaDon)
            .Select(c => new ChiTietHoaDonDto(c.MaChiTiet, c.LoaiKhoan, c.TenKhoan, c.SoLuong, c.DonGia, c.ThanhTien)).ToList();
        List<ThanhToanDto> tts = _store.ThanhToan.Where(t => t.MaHoaDon == h.MaHoaDon)
            .Select(t => new ThanhToanDto(t.MaThanhToan, t.MaHoaDon, t.MaBienLai, t.SoTien, t.PhuongThuc, null, t.NguoiThu, t.GhiChu)).ToList();
        return new HoaDonDto(h.MaHoaDon, h.MaHopDong, h.SoHopDong, h.SoPhong, h.TenKhu, h.TenCuDan, h.Thang, h.Nam, h.NgayLap, h.HanThanhToan, h.TongTien, h.DaThu, h.ConNo, h.TrangThai, cts, tts);
    }
}
