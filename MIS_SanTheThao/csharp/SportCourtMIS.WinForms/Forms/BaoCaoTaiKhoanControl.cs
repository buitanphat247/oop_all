using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Charts;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Themes;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Báo cáo Thống kê (Q01-Q30 + Biểu đồ + Xuất CSV/Excel), Quản lý Tài khoản &amp; Vai trò phân quyền.
/// </summary>
public sealed class BaoCaoTaiKhoanControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly ChartCanvasPanel _chartRev = new("Doanh thu 12 tháng theo thực thu", ChartKind.Line);
    private readonly ChartCanvasPanel _chartTopEquip = new("Top dụng cụ thuê nhiều nhất", ChartKind.Bar);
    private readonly PaginatedGridPanel<UserDto> _userGrid = new("tai_khoan_sport");
    private readonly DataGridView _roleGrid = UiTheme.CreateGrid();

    public BaoCaoTaiKhoanControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Báo cáo thống kê MIS
        var tpReport = new TabPage("Báo cáo & Biểu đồ MIS (Q01-Q30)");
        var chartSplit = new SplitContainer { Dock = DockStyle.Fill, Orientation = Orientation.Horizontal, SplitterDistance = 280 };
        chartSplit.Panel1.Controls.Add(_chartRev);
        chartSplit.Panel2.Controls.Add(_chartTopEquip);
        tpReport.Controls.Add(chartSplit);

        // Tab 2: Tài khoản người dùng
        var tpUsers = new TabPage("Quản lý tài khoản");
        _userGrid.Configure(
            (u, kw) => u.TenDangNhap.Contains(kw, StringComparison.OrdinalIgnoreCase) || u.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (u, opt) => u.TenVaiTro == opt || (opt == "Hoạt động" && u.TrangThai),
            u => new { u.MaNguoiDung, u.TenDangNhap, u.HoTen, u.Email, u.SoDienThoai, u.TenVaiTro, TrangThai = u.TrangThai ? "Hoạt động" : "Đã khóa" },
            "Admin", "QuanLy", "KhachHang", "Hoạt động");

        if (_session.IsAdmin)
        {
            Button btnAddUser = UiTheme.CreatePrimaryButton("+ Tạo tài khoản", 122);
            Button btnToggle = UiTheme.CreateSecondaryButton("Khóa / Mở khóa", 124);
            btnAddUser.Click += async (_, _) => await AddUserAsync();
            btnToggle.Click += async (_, _) => await ToggleUserAsync();
            _userGrid.Toolbar.Controls.AddRange([btnAddUser, btnToggle]);
        }
        tpUsers.Controls.Add(_userGrid);

        // Tab 3: Vai trò & Phân quyền
        var tpRoles = new TabPage("Vai trò & Phân quyền");
        tpRoles.Controls.Add(_roleGrid);

        tabs.TabPages.AddRange([tpReport, tpUsers, tpRoles]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        var (_, rev12, _, topEquip) = await _service.ComputeDashboardAsync(DateTime.Today.Year, DateTime.Today.ToString("yyyy-MM-dd"), true);
        _chartRev.SetData($"Doanh thu thực thu 12 tháng ({DateTime.Today.Year})", ChartKind.Line,
            rev12.OrderBy(kv => kv.Key).Select(kv => ($"T{kv.Key}", (double)kv.Value, ThemeManager.Primary)).ToList());

        Color[] colors = [ThemeManager.Primary, ThemeManager.Secondary, ThemeManager.Accent, UiTheme.Warning, UiTheme.Success];
        _chartTopEquip.SetData("Top 8 dụng cụ cho thuê", ChartKind.Bar,
            topEquip.OrderByDescending(kv => kv.Value).Take(8).Select((kv, i) => (kv.Key, (double)kv.Value, colors[i % colors.Length])).ToList());

        _userGrid.SetData(await _service.ListUsersAsync());
        List<VaiTroDto> roles = await _service.ListRolesAsync();
        _roleGrid.DataSource = roles.Select(r => new
        {
            r.MaVaiTro,
            r.TenVaiTro,
            r.MoTa,
            PhamViQuyen = r.TenVaiTro switch
            {
                "Admin" => "Toàn quyền hệ thống, tài khoản, phân quyền, báo cáo Q01-Q30",
                "QuanLy" => "Quản lý cụm sân được phân công, đặt sân, thuê/trả dụng cụ, hóa đơn, bảo trì",
                _ => "Xem sân trống, đặt sân cá nhân, thuê dụng cụ, xem hóa đơn & thông báo"
            }
        }).ToList();
    }

    private async Task AddUserAsync()
    {
        CreateUserRequest? req = SportDialogs.ShowCreateUserDialog(this);
        if (req is null) return;
        try { await _service.CreateUserAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã tạo tài khoản mới."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task ToggleUserAsync()
    {
        UserDto? sel = _userGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn tài khoản."); return; }
        try { await _service.ToggleUserStatusAsync(sel.MaNguoiDung, !sel.TrangThai); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
