using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Themes;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Quản lý Khu trọ, Phòng &amp; Sơ đồ phòng trực quan (Trống / Đang thuê / Bảo trì).
/// </summary>
public sealed class KhuTroPhongControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<KhuTroDto> _khuGrid = new("khu_tro");
    private readonly PaginatedGridPanel<PhongDto> _phongGrid = new("phong_tro");
    private readonly FlowLayoutPanel _mapFlow = new() { Dock = DockStyle.Fill, AutoScroll = true, Padding = new Padding(10) };
    private readonly ComboBox _cboKhuMap = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 220 };

    private List<KhuTroDto> _khus = [];
    private List<PhongDto> _phongs = [];
    private List<UserDto> _managers = [];
    private HashSet<int> _rentedRoomIds = [];

    public KhuTroPhongControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Sơ đồ phòng
        var tpMap = new TabPage("Sơ đồ phòng trực quan");
        var mapTop = new FlowLayoutPanel { Dock = DockStyle.Top, Height = 42, Padding = new Padding(6) };
        mapTop.Controls.Add(new Label { Text = "Chọn khu trọ:", AutoSize = true, Margin = new Padding(4, 8, 4, 0) });
        mapTop.Controls.Add(_cboKhuMap);
        _cboKhuMap.SelectedIndexChanged += (_, _) => RenderRoomMap();
        tpMap.Controls.Add(_mapFlow);
        tpMap.Controls.Add(mapTop);

        // Tab 2: Khu trọ
        var tpKhu = new TabPage("Quản lý khu trọ");
        _khuGrid.Configure(
            (k, kw) => k.TenKhu.Contains(kw, StringComparison.OrdinalIgnoreCase) || k.DiaChi.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (k, opt) => (opt == "Hoạt động" && k.TrangThai) || (opt == "Ngưng" && !k.TrangThai),
            k => new { k.MaKhu, k.TenKhu, k.DiaChi, k.TenQuanLy, k.SoDienThoai, TrangThai = k.TrangThai ? "Hoạt động" : "Ngưng" },
            "Hoạt động", "Ngưng");
        if (_session.IsStaff)
        {
            Button btnAddK = UiTheme.CreatePrimaryButton("+ Thêm khu", 104);
            Button btnEditK = UiTheme.CreateSecondaryButton("Sửa khu", 90);
            Button btnDelK = UiTheme.CreateDangerButton("Xóa khu", 90);
            btnAddK.Click += async (_, _) => await SaveKhuAsync(null);
            btnEditK.Click += async (_, _) => { KhuTroDto? s = _khuGrid.GetSelectedOriginal(); if (s != null) await SaveKhuAsync(s); };
            btnDelK.Click += async (_, _) => await DeleteKhuAsync();
            _khuGrid.Toolbar.Controls.AddRange([btnAddK, btnEditK, btnDelK]);
        }
        tpKhu.Controls.Add(_khuGrid);

        // Tab 3: Phòng
        var tpPhong = new TabPage("Quản lý phòng");
        _phongGrid.Configure(
            (p, kw) => p.SoPhong.Contains(kw, StringComparison.OrdinalIgnoreCase) || p.TenKhu.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (p, opt) => p.TrangThai == opt,
            p => new { p.MaPhong, p.TenKhu, p.SoPhong, DienTich = $"{p.DienTich} m2", Gia = FormatHelper.Vnd(p.GiaPhong), p.SucChua, p.TrangThai, p.MoTa },
            "SanSang", "BaoTri", "Ngung");
        if (_session.IsStaff)
        {
            Button btnAddP = UiTheme.CreatePrimaryButton("+ Thêm phòng", 114);
            Button btnEditP = UiTheme.CreateSecondaryButton("Sửa phòng", 94);
            Button btnDelP = UiTheme.CreateDangerButton("Xóa phòng", 94);
            btnAddP.Click += async (_, _) => await SavePhongAsync(null);
            btnEditP.Click += async (_, _) => { PhongDto? s = _phongGrid.GetSelectedOriginal(); if (s != null) await SavePhongAsync(s); };
            btnDelP.Click += async (_, _) => await DeletePhongAsync();
            _phongGrid.Toolbar.Controls.AddRange([btnAddP, btnEditP, btnDelP]);
        }
        tpPhong.Controls.Add(_phongGrid);

        tabs.TabPages.AddRange([tpMap, tpKhu, tpPhong]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        _khus = await _service.ListKhuTroAsync();
        _phongs = await _service.ListPhongAsync();
        _rentedRoomIds = (await _service.ListHopDongAsync()).Where(h => h.TrangThai == "HieuLuc").Select(h => h.MaPhong).ToHashSet();
        if (_session.IsStaff) _managers = await _service.ListManagersAsync();

        _khuGrid.SetData(_khus);
        _phongGrid.SetData(_phongs);

        _cboKhuMap.Items.Clear();
        _cboKhuMap.Items.Add(new RentalDialogs.ComboItem<int>(0, $"Tất cả khu trọ ({_phongs.Count} phòng)"));
        foreach (KhuTroDto k in _khus) _cboKhuMap.Items.Add(new RentalDialogs.ComboItem<int>(k.MaKhu, k.TenKhu));
        _cboKhuMap.SelectedIndex = 0;
        RenderRoomMap();
    }

    private void RenderRoomMap()
    {
        _mapFlow.Controls.Clear();
        int filterKhu = (_cboKhuMap.SelectedItem as RentalDialogs.ComboItem<int>)?.Value ?? 0;
        foreach (PhongDto p in _phongs.Where(x => filterKhu == 0 || x.MaKhu == filterKhu).Take(120))
        {
            bool rented = p.TrangThai == "SanSang" && _rentedRoomIds.Contains(p.MaPhong);
            Color accent = p.TrangThai switch { "SanSang" => rented ? ThemeManager.Primary : UiTheme.Success, "BaoTri" => UiTheme.Warning, _ => Color.Gray };
            string st = p.TrangThai == "SanSang" ? (rented ? "Đang thuê" : "Trống") : FormatHelper.StatusLabel(p.TrangThai);
            var card = new Panel { Width = 175, Height = 96, Margin = new Padding(6), Padding = new Padding(8), BorderStyle = BorderStyle.FixedSingle, Tag = "KEEP_COLOR", BackColor = accent };
            card.Controls.Add(new Label { Dock = DockStyle.Bottom, Height = 46, ForeColor = Color.White, Font = new Font("Segoe UI", 8.5f), Text = $"{p.TenKhu}\n{FormatHelper.Vnd(p.GiaPhong)} · {st}", Tag = "KEEP_COLOR" });
            card.Controls.Add(new Label { Dock = DockStyle.Top, Height = 26, ForeColor = Color.White, Font = new Font("Segoe UI", 10.5f, FontStyle.Bold), Text = $"{p.SoPhong} ({p.DienTich}m2)", Tag = "KEEP_COLOR" });
            _mapFlow.Controls.Add(card);
        }
    }

    private async Task SaveKhuAsync(KhuTroDto? existing)
    {
        KhuTroRequest? req = RentalDialogs.ShowKhuTroDialog(this, _managers, existing);
        if (req is null) return;
        try
        {
            if (existing is null) await _service.CreateKhuTroAsync(req); else await _service.UpdateKhuTroAsync(existing.MaKhu, req);
            await RefreshDataAsync();
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteKhuAsync()
    {
        KhuTroDto? sel = _khuGrid.GetSelectedOriginal();
        if (sel is null) return;
        if (!UiTheme.Confirm($"Xóa khu trọ {sel.TenKhu}?")) return;
        try { await _service.DeleteKhuTroAsync(sel.MaKhu); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task SavePhongAsync(PhongDto? existing)
    {
        PhongRequest? req = RentalDialogs.ShowPhongDialog(this, _khus, existing);
        if (req is null) return;
        try
        {
            if (existing is null) await _service.CreatePhongAsync(req); else await _service.UpdatePhongAsync(existing.MaPhong, req);
            await RefreshDataAsync();
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeletePhongAsync()
    {
        PhongDto? sel = _phongGrid.GetSelectedOriginal();
        if (sel is null) return;
        if (!UiTheme.Confirm($"Xóa phòng {sel.SoPhong}?")) return;
        try { await _service.DeletePhongAsync(sel.MaPhong); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
