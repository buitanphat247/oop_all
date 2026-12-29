using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Config;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Themes;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Cửa sổ chính RentalMIS WinForms: Sidebar phân quyền + Breadcrumb + Mode Badge + Light/Dark Theme.
/// </summary>
public sealed class MainForm : Form
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly Panel _contentHost = new() { Dock = DockStyle.Fill, Padding = new Padding(12) };
    private readonly FlowLayoutPanel _menuPanel = new()
    {
        Dock = DockStyle.Fill,
        FlowDirection = FlowDirection.TopDown,
        WrapContents = false,
        AutoScroll = true,
        Padding = new Padding(8)
    };
    private readonly Label _lblBreadcrumb = new() { Text = "MIS Nhà Trọ / Dashboard", Font = UiTheme.TitleFont, AutoSize = true, Margin = new Padding(0, 4, 12, 0) };
    private readonly Label _lblModeBadge = new() { AutoSize = true, Padding = new Padding(10, 4, 10, 4), Font = new Font("Segoe UI", 8.5f, FontStyle.Bold), ForeColor = Color.White, Tag = "KEEP_COLOR", Margin = new Padding(0, 6, 8, 0) };
    private readonly Label _lblStatusBar = new() { Dock = DockStyle.Bottom, Height = 24, Padding = new Padding(12, 4, 12, 2), Font = new Font("Segoe UI", 8.5f) };

    private readonly Dictionary<string, (Button NavBtn, string Breadcrumb, UserControl View)> _pages = new();
    private UserControl? _activeView;

    public bool LogoutRequested { get; private set; }

    public MainForm(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildShell();
        Shown += async (_, _) => await ActivatePageAsync("dashboard");
    }

    private void BuildShell()
    {
        Text = $"MIS Nhà Trọ & Dịch vụ Cư dân — {_session.HoTen} ({_session.VaiTro})";
        Size = new Size(1380, 840);
        MinimumSize = new Size(1120, 700);
        StartPosition = FormStartPosition.CenterScreen;

        var sidebar = new Panel { Dock = DockStyle.Left, Width = 242, BackColor = UiTheme.SidebarBg, Tag = "KEEP_COLOR" };
        var brand = new Panel { Dock = DockStyle.Top, Height = 78, Padding = new Padding(14, 12, 10, 8), Tag = "KEEP_COLOR" };
        brand.Controls.Add(new Label { Text = "Trang · Nhi · Phát", ForeColor = Color.FromArgb(148, 163, 184), Font = new Font("Segoe UI", 8.5f), Dock = DockStyle.Bottom, Height = 20, Tag = "KEEP_COLOR" });
        brand.Controls.Add(new Label { Text = "NHÀ TRỌ & CƯ DÂN MIS", ForeColor = Color.White, Font = new Font("Segoe UI", 12f, FontStyle.Bold), Dock = DockStyle.Top, Height = 28, Tag = "KEEP_COLOR" });

        var footerInfo = new Label { Dock = DockStyle.Bottom, Height = 46, Padding = new Padding(12, 6, 12, 6), ForeColor = Color.FromArgb(148, 163, 184), Font = new Font("Segoe UI", 8f), Text = $"Tài khoản: {_session.TenDangNhap}\nVai trò: {_session.VaiTro}", Tag = "KEEP_COLOR" };

        sidebar.Controls.Add(_menuPanel);
        sidebar.Controls.Add(brand);
        sidebar.Controls.Add(footerInfo);

        var header = new Panel { Dock = DockStyle.Top, Height = 56, Padding = new Padding(14, 8, 14, 8) };
        var rightHeader = new FlowLayoutPanel { Dock = DockStyle.Right, Width = 470, FlowDirection = FlowDirection.RightToLeft };
        Button btnLogout = UiTheme.CreateSecondaryButton("Đăng xuất", 100);
        Button btnRefresh = UiTheme.CreatePrimaryButton("Làm mới", 92);
        btnLogout.Click += (_, _) => { LogoutRequested = true; Close(); };
        btnRefresh.Click += async (_, _) => await RefreshActiveAsync();
        rightHeader.Controls.AddRange([btnLogout, btnRefresh, _lblModeBadge]);

        header.Controls.Add(_lblBreadcrumb);
        header.Controls.Add(rightHeader);

        RegisterPages();

        var mainArea = new Panel { Dock = DockStyle.Fill };
        mainArea.Controls.Add(_contentHost);
        mainArea.Controls.Add(header);
        mainArea.Controls.Add(_lblStatusBar);

        Controls.Add(mainArea);
        Controls.Add(sidebar);
        RefreshModeBadge();
        ThemeManager.ApplyToControlTree(this);
    }

    private void RefreshModeBadge()
    {
        bool isApi = AppConfig.Current.RunMode == AppRunMode.Api;
        _lblModeBadge.Text = isApi ? "API MODE (SQL Server)" : "DEMO MODE (JSON Local)";
        _lblModeBadge.BackColor = isApi ? UiTheme.Success : ThemeManager.Primary;
        _lblStatusBar.Text = $"Phiên: {_session.HoTen} ({_session.VaiTro})  |  Nguồn dữ liệu: {(isApi ? _session.BaseUrl : "demo-data/rental_demo_data.json")}";
    }

    private void RegisterPages()
    {
        AddPage("dashboard", "01. Dashboard tổng quan", "MIS Nhà Trọ / Dashboard tổng quan", new DashboardControl(_service, _session));
        AddPage("khu_phong", "02. Khu trọ, Phòng & Sơ đồ", "MIS Nhà Trọ / Khu trọ, Phòng & Sơ đồ phòng", new KhuTroPhongControl(_service, _session));
        if (_session.IsStaff) AddPage("cu_dan", "03. Quản lý cư dân", "MIS Nhà Trọ / Cư dân", new CuDanControl(_service, _session));
        AddPage("hop_dong", "04. Hợp đồng & Dịch vụ", "MIS Nhà Trọ / Hợp đồng thuê & Dịch vụ", new HopDongDichVuControl(_service, _session));
        AddPage("hoa_don", "05. Điện nước, HĐ & Thu tiền", "MIS Nhà Trọ / Chỉ số điện nước, Hóa đơn & Công nợ", new ChiSoHoaDonControl(_service, _session));
        AddPage("su_co", "06. Sự cố, Bảo trì & Thông báo", "MIS Nhà Trọ / Sự cố & Thông báo", new SuCoThongBaoControl(_service, _session));
        AddPage("ho_so", "07. Hồ sơ & Cài đặt hệ thống", "MIS Nhà Trọ / Hồ sơ & Cài đặt", new HoSoCaiDatControl(_service, _session, () =>
        {
            RefreshModeBadge();
            ThemeManager.ApplyToControlTree(this);
        }));
    }

    private void AddPage(string key, string navTitle, string breadcrumb, UserControl view)
    {
        var btn = new Button
        {
            Text = navTitle, Width = 222, Height = 39, FlatStyle = FlatStyle.Flat, TextAlign = ContentAlignment.MiddleLeft,
            Padding = new Padding(10, 0, 6, 0), ForeColor = Color.FromArgb(226, 232, 240), BackColor = UiTheme.SidebarBg,
            Font = UiTheme.BodyFont, Cursor = Cursors.Hand, Margin = new Padding(0, 2, 0, 2), Tag = "KEEP_COLOR",
            FlatAppearance = { BorderSize = 0 }
        };
        btn.Click += async (_, _) => await ActivatePageAsync(key);
        _menuPanel.Controls.Add(btn);
        _pages[key] = (btn, breadcrumb, view);
    }

    private async Task ActivatePageAsync(string key)
    {
        if (!_pages.TryGetValue(key, out var target)) return;
        foreach (var kv in _pages)
        {
            bool active = kv.Key == key;
            kv.Value.NavBtn.BackColor = active ? ThemeManager.Primary : UiTheme.SidebarBg;
            kv.Value.NavBtn.Font = active ? new Font("Segoe UI", 9.5f, FontStyle.Bold) : UiTheme.BodyFont;
        }
        _lblBreadcrumb.Text = target.Breadcrumb;
        _contentHost.Controls.Clear();
        _activeView = target.View;
        _activeView.Dock = DockStyle.Fill;
        _contentHost.Controls.Add(_activeView);
        ThemeManager.ApplyToControlTree(_activeView);
        await RefreshActiveAsync();
    }

    private async Task RefreshActiveAsync()
    {
        if (_activeView is IRefreshableView r)
        {
            try { Cursor = Cursors.WaitCursor; await r.RefreshDataAsync(); }
            catch (Exception ex) { MessageBox.Show(this, ex.Message, "Lỗi tải dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning); }
            finally { Cursor = Cursors.Default; }
        }
    }
}
