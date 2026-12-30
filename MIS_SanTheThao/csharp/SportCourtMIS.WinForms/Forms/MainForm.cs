using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Themes;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Cửa sổ chính SportCourtMIS: Sidebar phân quyền + Breadcrumb + Mode Badge (Demo/API) + Điều hướng động.
/// </summary>
public sealed class MainForm : Form
{
    private readonly SportAppService _service;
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
    private readonly Label _lblBreadcrumb = new()
    {
        Text = "Sport Court MIS / Tổng quan",
        Font = UiTheme.TitleFont,
        AutoSize = true,
        Margin = new Padding(0, 4, 12, 0)
    };
    private readonly Label _lblModeBadge = new()
    {
        AutoSize = true,
        Padding = new Padding(10, 4, 10, 4),
        Font = new Font("Segoe UI", 8.5f, FontStyle.Bold),
        ForeColor = Color.White,
        Tag = "KEEP_COLOR",
        Margin = new Padding(0, 6, 8, 0)
    };
    private readonly Label _lblStatusBar = new()
    {
        Dock = DockStyle.Bottom,
        Height = 24,
        Padding = new Padding(12, 4, 12, 2),
        Font = new Font("Segoe UI", 8.5f),
        Text = "Sẵn sàng."
    };

    private readonly Dictionary<string, (Button NavBtn, string Breadcrumb, UserControl View)> _pages = new();
    private Panel? _sidebar;
    private UserControl? _activeView;
    private string _activeKey = "dashboard";

    public bool LogoutRequested { get; private set; }

    public MainForm(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildShell();
        Shown += async (_, _) => await ActivatePageAsync("dashboard");
    }

    private void BuildShell()
    {
        Text = $"Sport Court MIS — {_session.HoTen} ({_session.VaiTro})";
        Size = new Size(1380, 840);
        MinimumSize = new Size(960, 640);
        StartPosition = FormStartPosition.CenterScreen;

        _sidebar = new Panel { Dock = DockStyle.Left, Width = 236, BackColor = UiTheme.SidebarBg, Tag = "KEEP_COLOR" };
        var sidebar = _sidebar;
        var brand = new Panel { Dock = DockStyle.Top, Height = 78, Padding = new Padding(14, 12, 10, 8), Tag = "KEEP_COLOR" };
        brand.Controls.Add(new Label
        {
            Text = "Khang (25110227) · Thành (25110335)",
            ForeColor = Color.FromArgb(153, 246, 228),
            Font = new Font("Segoe UI", 8.3f),
            Dock = DockStyle.Bottom,
            Height = 20,
            Tag = "KEEP_COLOR"
        });
        brand.Controls.Add(new Label
        {
            Text = "SPORT COURT MIS",
            ForeColor = Color.White,
            Font = new Font("Segoe UI", 12.5f, FontStyle.Bold),
            Dock = DockStyle.Top,
            Height = 28,
            Tag = "KEEP_COLOR"
        });

        var footerInfo = new Label
        {
            Dock = DockStyle.Bottom,
            Height = 48,
            Padding = new Padding(12, 6, 12, 6),
            ForeColor = Color.FromArgb(148, 163, 184),
            Font = new Font("Segoe UI", 8f),
            Text = $"Tài khoản: {_session.TenDangNhap}\nVai trò: {_session.VaiTro}",
            Tag = "KEEP_COLOR"
        };

        sidebar.Controls.Add(_menuPanel);
        sidebar.Controls.Add(brand);
        sidebar.Controls.Add(footerInfo);

        var header = new Panel { Dock = DockStyle.Top, Height = 56, Padding = new Padding(12, 8, 12, 8), BackColor = Color.White };
        var leftHeader = new FlowLayoutPanel
        {
            Dock = DockStyle.Left,
            AutoSize = true,
            AutoSizeMode = AutoSizeMode.GrowAndShrink,
            WrapContents = false,
            Padding = new Padding(0, 2, 0, 0)
        };
        Button btnToggleSidebar = UiTheme.CreateSecondaryButton("☰", 42);
        btnToggleSidebar.Font = new Font("Segoe UI", 11f, FontStyle.Bold);
        btnToggleSidebar.Margin = new Padding(0, 1, 10, 0);
        btnToggleSidebar.Click += (_, _) =>
        {
            if (_sidebar != null) _sidebar.Visible = !_sidebar.Visible;
        };
        leftHeader.Controls.Add(btnToggleSidebar);
        leftHeader.Controls.Add(_lblBreadcrumb);

        var rightHeader = new FlowLayoutPanel
        {
            Dock = DockStyle.Right,
            AutoSize = true,
            AutoSizeMode = AutoSizeMode.GrowAndShrink,
            WrapContents = false,
            FlowDirection = FlowDirection.RightToLeft,
            Padding = new Padding(0, 2, 0, 0)
        };
        Button btnLogout = UiTheme.CreateSecondaryButton("Đăng xuất", 102);
        Button btnRefresh = UiTheme.CreatePrimaryButton("Làm mới", 94);
        btnLogout.Click += (_, _) => { LogoutRequested = true; Close(); };
        btnRefresh.Click += async (_, _) => await RefreshActiveAsync();

        rightHeader.Controls.Add(btnLogout);
        rightHeader.Controls.Add(btnRefresh);
        rightHeader.Controls.Add(_lblModeBadge);

        header.Controls.Add(leftHeader);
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
        _lblStatusBar.Text = $"Phiên: {_session.HoTen} ({_session.VaiTro})  |  Nguồn dữ liệu: {(isApi ? _session.BaseUrl : "demo-data/sport_demo_data.json")}";
    }

    private void RegisterPages()
    {
        AddPage("dashboard", "01. Dashboard tổng quan", "Sport Court MIS / Dashboard tổng quan", new DashboardControl(_service, _session));
        AddPage("cum_san", "02. Cụm sân & Sân thể thao", "Sport Court MIS / Danh mục cụm sân & sân", new CumSanSanControl(_service, _session));

        if (_session.IsStaff)
        {
            AddPage("khach_hang", "03. Khách hàng & Khung giờ giá", "Sport Court MIS / Khách hàng & Khung giờ", new KhachHangControl(_service, _session));
        }

        AddPage("dat_san", "04. Đặt sân & Lịch sân", "Sport Court MIS / Tìm sân trống & Đặt sân", new DatSanControl(_service, _session));
        AddPage("dung_cu", "05. Kho & Thuê/Trả dụng cụ", "Sport Court MIS / Dụng cụ thể thao", new DungCuControl(_service, _session));
        AddPage("hoa_don", "06. Hóa đơn & Thanh toán", "Sport Court MIS / Hóa đơn & Công nợ", new HoaDonThanhToanControl(_service, _session));

        if (_session.IsStaff)
        {
            AddPage("bao_tri", "07. Bảo trì & Thông báo", "Sport Court MIS / Vận hành bảo trì & Thông báo", new BaoTriThongBaoControl(_service, _session));
            AddPage("bao_cao", "08. Báo cáo & Phân quyền", "Sport Court MIS / Báo cáo MIS, Tài khoản & Vai trò", new BaoCaoTaiKhoanControl(_service, _session));
        }

        AddPage("ho_so", "09. Hồ sơ & Cài đặt hệ thống", "Sport Court MIS / Hồ sơ cá nhân & Cài đặt", new HoSoCaiDatControl(_service, _session, () =>
        {
            RefreshModeBadge();
            ThemeManager.ApplyToControlTree(this);
        }));
    }

    private void AddPage(string key, string navTitle, string breadcrumb, UserControl view)
    {
        var btn = new Button
        {
            Text = navTitle,
            Width = 216,
            Height = 39,
            FlatStyle = FlatStyle.Flat,
            TextAlign = ContentAlignment.MiddleLeft,
            Padding = new Padding(10, 0, 6, 0),
            ForeColor = Color.FromArgb(226, 232, 240),
            BackColor = UiTheme.SidebarBg,
            Font = UiTheme.BodyFont,
            Cursor = Cursors.Hand,
            Margin = new Padding(0, 2, 0, 2),
            Tag = "KEEP_COLOR",
            FlatAppearance = { BorderSize = 0, MouseOverBackColor = UiTheme.SidebarHover }
        };
        btn.Click += async (_, _) => await ActivatePageAsync(key);
        _menuPanel.Controls.Add(btn);
        _pages[key] = (btn, breadcrumb, view);
    }

    private async Task ActivatePageAsync(string key)
    {
        if (!_pages.TryGetValue(key, out var target)) return;
        _activeKey = key;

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
        if (_activeView is IRefreshableView refreshable)
        {
            try
            {
                Cursor = Cursors.WaitCursor;
                await refreshable.RefreshDataAsync();
            }
            catch (Exception ex)
            {
                MessageBox.Show(this, ex.Message, "Lỗi tải dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
            }
            finally
            {
                Cursor = Cursors.Default;
            }
        }
    }
}
