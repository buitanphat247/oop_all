using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Charts;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Themes;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Báo cáo Thống kê MIS Nhà Trọ (Q01-Q30 + Biểu đồ), Quản lý Tài khoản &amp; Vai trò phân quyền.
/// </summary>
public sealed class BaoCaoTaiKhoanControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly ChartCanvasPanel _chartRev = new("Thực thu 12 tháng", ChartKind.Line);
    private readonly ChartCanvasPanel _chartKhu = new("Doanh thu theo Khu trọ", ChartKind.Bar);
    private readonly PaginatedGridPanel<UserDto> _userGrid = new("tai_khoan_nha_tro");
    private readonly DataGridView _roleGrid = UiTheme.CreateGrid();

    public BaoCaoTaiKhoanControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        var tpReport = new TabPage("Báo cáo Thống kê MIS (Q01-Q30)");
        var split = new SplitContainer { Dock = DockStyle.Fill, Orientation = Orientation.Horizontal, SplitterDistance = 280 };
        split.Panel1.Controls.Add(_chartRev);
        split.Panel2.Controls.Add(_chartKhu);
        tpReport.Controls.Add(split);

        var tpUsers = new TabPage("Quản lý tài khoản");
        _userGrid.Configure(
            (u, kw) => u.TenDangNhap.Contains(kw, StringComparison.OrdinalIgnoreCase) || u.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (u, opt) => u.TenVaiTro == opt || (opt == "Hoạt động" && u.TrangThai),
            u => new { u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, TrangThai = u.TrangThai ? "Hoạt động" : "Đã khóa" },
            "Admin", "QuanLy", "CuDan", "Hoạt động");
        if (_session.IsAdmin)
        {
            Button btnAdd = UiTheme.CreatePrimaryButton("+ Tạo tài khoản", 122);
            Button btnTog = UiTheme.CreateSecondaryButton("Khóa / Mở khóa", 124);
            btnAdd.Click += async (_, _) => await AddUserAsync();
            btnTog.Click += async (_, _) => await ToggleUserAsync();
            _userGrid.Toolbar.Controls.AddRange([btnAdd, btnTog]);
        }
        tpUsers.Controls.Add(_userGrid);

        var tpRoles = new TabPage("Vai trò & Phân quyền");
        tpRoles.Controls.Add(_roleGrid);

        tabs.TabPages.AddRange([tpReport, tpUsers, tpRoles]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        var (_, rev12, _, revKhu) = await _service.ComputeDashboardAsync(DateTime.Today.Year, true);
        _chartRev.SetData("Xu hướng Doanh thu thực thu 12 tháng", ChartKind.Line,
            rev12.OrderBy(kv => kv.Key).Select(kv => ($"T{kv.Key}", (double)kv.Value, UiTheme.Success)).ToList());
        _chartKhu.SetData("Top khu trọ doanh thu cao nhất", ChartKind.Bar,
            revKhu.Select(kv => (kv.Key, (double)kv.Value, ThemeManager.Primary)).ToList());

        _userGrid.SetData(await _service.ListUsersAsync());
        List<VaiTroDto> roles = await _service.ListRolesAsync();
        _roleGrid.DataSource = roles.Select(r => new
        {
            r.MaVaiTro,
            r.TenVaiTro,
            r.MoTa,
            PhamVi = r.TenVaiTro switch
            {
                "Admin" => "Toàn quyền hệ thống, tài khoản, phân quyền, báo cáo Q01-Q30",
                "QuanLy" => "Quản lý khu trọ được phân công, phòng, hợp đồng, điện nước, hóa đơn",
                _ => "Xem phòng, hợp đồng cá nhân, hóa đơn cá nhân, báo sự cố & thông báo"
            }
        }).ToList();
    }

    private async Task AddUserAsync()
    {
        CreateUserRequest? req = RentalDialogs.ShowCreateUserDialog(this);
        if (req is null) return;
        try { await _service.CreateUserAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã tạo tài khoản."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task ToggleUserAsync()
    {
        UserDto? sel = _userGrid.GetSelectedOriginal();
        if (sel is null) return;
        try { await _service.ToggleUserStatusAsync(sel.MaNguoiDung, !sel.TrangThai); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
