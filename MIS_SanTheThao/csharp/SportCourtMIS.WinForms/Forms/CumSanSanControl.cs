using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Cụm Sân &amp; Sân Thể Thao (CRUD đầy đủ + Lọc + Phân trang + Xuất CSV/Excel).
/// </summary>
public sealed class CumSanSanControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<CumSanDto> _cumGrid = new("cum_san");
    private readonly PaginatedGridPanel<SanDto> _sanGrid = new("san_the_thao");
    private List<CumSanDto> _cums = [];
    private List<UserDto> _managers = [];

    public CumSanSanControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Cụm sân
        var tpCum = new TabPage("Quản lý cụm sân");
        _cumGrid.Configure(
            (c, kw) => c.TenCum.Contains(kw, StringComparison.OrdinalIgnoreCase) || c.DiaChi.Contains(kw, StringComparison.OrdinalIgnoreCase) || c.TenQuanLy.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (c, opt) => (opt == "Hoạt động" && c.TrangThai) || (opt == "Ngưng" && !c.TrangThai),
            c => new { c.MaCum, c.TenCum, c.DiaChi, c.TenQuanLy, c.SoDienThoai, Gio = $"{c.GioMoCua} - {c.GioDongCua}", TrangThai = c.TrangThai ? "Hoạt động" : "Ngưng" },
            "Hoạt động", "Ngưng");

        if (_session.IsStaff)
        {
            Button btnAddCum = UiTheme.CreatePrimaryButton("+ Thêm cụm", 112);
            Button btnEditCum = UiTheme.CreateSecondaryButton("Sửa cụm", 92);
            Button btnDelCum = UiTheme.CreateDangerButton("Xóa cụm", 92);
            btnAddCum.Click += async (_, _) => await AddCumAsync();
            btnEditCum.Click += async (_, _) => await EditCumAsync();
            btnDelCum.Click += async (_, _) => await DeleteCumAsync();
            _cumGrid.Grid.CellDoubleClick += async (_, e) => { if (e.RowIndex >= 0) await EditCumAsync(); };
            _cumGrid.Toolbar.Controls.AddRange([btnAddCum, btnEditCum, btnDelCum]);
        }
        tpCum.Controls.Add(_cumGrid);

        // Tab 2: Sân thể thao
        var tpSan = new TabPage("Quản lý sân thể thao");
        _sanGrid.Configure(
            (s, kw) => s.MaSoSan.Contains(kw, StringComparison.OrdinalIgnoreCase) || s.TenCum.Contains(kw, StringComparison.OrdinalIgnoreCase) || s.LoaiSan.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (s, opt) => s.LoaiSan == opt || s.TrangThai == opt,
            s => new { s.MaSan, s.TenCum, s.MaSoSan, s.LoaiSan, GiaCoBan = FormatHelper.Vnd(s.GiaCoBan), s.TrangThai, s.MoTa },
            "CauLong", "Pickleball", "SanSang", "BaoTri");

        if (_session.IsStaff)
        {
            Button btnAddSan = UiTheme.CreatePrimaryButton("+ Thêm sân", 108);
            Button btnEditSan = UiTheme.CreateSecondaryButton("Sửa sân", 90);
            Button btnDelSan = UiTheme.CreateDangerButton("Xóa sân", 90);
            btnAddSan.Click += async (_, _) => await AddSanAsync();
            btnEditSan.Click += async (_, _) => await EditSanAsync();
            btnDelSan.Click += async (_, _) => await DeleteSanAsync();
            _sanGrid.Grid.CellDoubleClick += async (_, e) => { if (e.RowIndex >= 0) await EditSanAsync(); };
            _sanGrid.Toolbar.Controls.AddRange([btnAddSan, btnEditSan, btnDelSan]);
        }
        tpSan.Controls.Add(_sanGrid);

        tabs.TabPages.AddRange([tpCum, tpSan]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        _cums = await _service.ListCumSanAsync();
        List<SanDto> sans = await _service.ListSanAsync();
        if (_session.IsStaff)
        {
            _managers = await _service.ListManagersAsync();
        }
        _cumGrid.SetData(_cums);
        _sanGrid.SetData(sans);
    }

    private async Task AddCumAsync()
    {
        CumSanRequest? req = SportDialogs.ShowCumSanDialog(this, _managers, null);
        if (req is null) return;
        try
        {
            await _service.CreateCumSanAsync(req);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã thêm cụm sân mới.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task EditCumAsync()
    {
        CumSanDto? sel = _cumGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn cụm sân cần sửa."); return; }
        CumSanRequest? req = SportDialogs.ShowCumSanDialog(this, _managers, sel);
        if (req is null) return;
        try
        {
            await _service.UpdateCumSanAsync(sel.MaCum, req);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã cập nhật cụm sân.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteCumAsync()
    {
        CumSanDto? sel = _cumGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn cụm sân cần xóa."); return; }
        if (!UiTheme.Confirm($"Xác nhận xóa cụm sân \"{sel.TenCum}\"?")) return;
        try
        {
            await _service.DeleteCumSanAsync(sel.MaCum);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã xóa cụm sân.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task AddSanAsync()
    {
        SanRequest? req = SportDialogs.ShowSanDialog(this, _cums, null);
        if (req is null) return;
        try
        {
            await _service.CreateSanAsync(req);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã thêm sân mới.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task EditSanAsync()
    {
        SanDto? sel = _sanGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn sân cần sửa."); return; }
        SanRequest? req = SportDialogs.ShowSanDialog(this, _cums, sel);
        if (req is null) return;
        try
        {
            await _service.UpdateSanAsync(sel.MaSan, req);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã cập nhật sân.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteSanAsync()
    {
        SanDto? sel = _sanGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn sân cần xóa."); return; }
        if (!UiTheme.Confirm($"Xác nhận xóa sân {sel.MaSoSan}?")) return;
        try
        {
            await _service.DeleteSanAsync(sel.MaSan);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã xóa sân.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
