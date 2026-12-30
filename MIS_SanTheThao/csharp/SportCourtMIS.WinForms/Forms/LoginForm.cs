using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Themes;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

public interface IRefreshableView
{
    Task RefreshDataAsync();
}

/// <summary>
/// Màn hình đăng nhập hỗ trợ chọn Demo Mode (JSON offline) hoặc API Mode (Spring Boot JWT + SQL Server).
/// </summary>
public sealed class LoginForm : Form
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly ComboBox _cboMode = new() { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList, Font = UiTheme.BodyFont };
    private readonly TextBox _txtUrl = new() { Text = AppConfig.Current.ApiBaseUrl, Dock = DockStyle.Fill, Font = UiTheme.BodyFont };
    private readonly TextBox _txtUser = new() { Text = "admin_khang", Dock = DockStyle.Fill, Font = UiTheme.BodyFont };
    private readonly TextBox _txtPass = new() { Text = "Admin@123", Dock = DockStyle.Fill, UseSystemPasswordChar = true, Font = UiTheme.BodyFont };
    private readonly Button _btnLogin = UiTheme.CreatePrimaryButton("Đăng nhập", 132);
    private readonly Button _btnPing = UiTheme.CreateSecondaryButton("Kiểm tra API", 116);
    private readonly Label _lblStatus = new() { AutoSize = true, ForeColor = UiTheme.TextMuted, Font = UiTheme.BodyFont, Text = "Đang dùng Demo Mode (4.078+ bản ghi mẫu JSON)." };

    public LoginForm(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
        Shown += async (_, _) => await AutoDetectModeAsync();
    }

    private void BuildUi()
    {
        Text = "Đăng nhập - MIS Cụm Sân Thể Thao (Khang & Thành)";
        Size = new Size(540, 470);
        StartPosition = FormStartPosition.CenterScreen;
        FormBorderStyle = FormBorderStyle.FixedDialog;
        MaximizeBox = false;
        AcceptButton = _btnLogin;

        var banner = new Panel { Dock = DockStyle.Top, Height = 84, BackColor = UiTheme.SidebarBg, Padding = new Padding(18, 12, 18, 10), Tag = "KEEP_COLOR" };
        banner.Controls.Add(new Label
        {
            Text = "Hệ thống Quản lý Cụm Sân Thể thao & Dụng cụ\nĐặng Đoàn Minh Khang (25110227) · Ngô Đức Thành (25110335)",
            ForeColor = Color.FromArgb(148, 163, 184),
            Font = new Font("Segoe UI", 8.5f),
            Dock = DockStyle.Bottom,
            Height = 32,
            Tag = "KEEP_COLOR"
        });
        banner.Controls.Add(new Label
        {
            Text = "SPORT COURT MIS — C# WINFORMS",
            ForeColor = Color.White,
            Font = new Font("Segoe UI", 14.5f, FontStyle.Bold),
            Dock = DockStyle.Top,
            Height = 28,
            Tag = "KEEP_COLOR"
        });

        _cboMode.Items.Add("Demo Mode (Offline JSON cục bộ)");
        _cboMode.Items.Add("API Mode (Spring Boot + SQL Server)");
        _cboMode.SelectedIndex = AppConfig.Current.RunMode == AppRunMode.Api ? 1 : 0;
        _cboMode.SelectedIndexChanged += (_, _) =>
        {
            bool isApi = _cboMode.SelectedIndex == 1;
            AppConfig.Current.RunMode = isApi ? AppRunMode.Api : AppRunMode.Demo;
            _txtUrl.Enabled = isApi;
            _btnPing.Enabled = isApi;
            _lblStatus.ForeColor = isApi ? ThemeManager.MutedColor : UiTheme.Success;
            _lblStatus.Text = isApi
                ? "Chế độ API Mode: kết nối REST API Spring Boot (cổng 8080)."
                : "Chế độ Demo Mode: đọc/ghi cục bộ JSON, không giả lập kết nối SQL Server.";
        };
        _txtUrl.Enabled = AppConfig.Current.RunMode == AppRunMode.Api;
        _btnPing.Enabled = AppConfig.Current.RunMode == AppRunMode.Api;

        var form = new TableLayoutPanel
        {
            Dock = DockStyle.Fill,
            ColumnCount = 2,
            RowCount = 7,
            Padding = new Padding(22, 16, 22, 12)
        };
        form.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 132));
        form.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));

        AddFieldRow(form, 0, "Chế độ chạy:", _cboMode);
        AddFieldRow(form, 1, "API Server:", _txtUrl);
        AddFieldRow(form, 2, "Tên đăng nhập:", _txtUser);
        AddFieldRow(form, 3, "Mật khẩu:", _txtPass);

        var quickPanel = new FlowLayoutPanel { Dock = DockStyle.Fill, WrapContents = true, AutoSize = true };
        quickPanel.Controls.Add(CreateDemoButton("Admin (Khang)", "admin_khang", "Admin@123"));
        quickPanel.Controls.Add(CreateDemoButton("Quản lý (Thành)", "ql_thanh", "QuanLy@123"));
        quickPanel.Controls.Add(CreateDemoButton("Khách hàng", "kh_minh", "Khach@123"));
        form.Controls.Add(new Label { Text = "Tài khoản mẫu:", AutoSize = true, Anchor = AnchorStyles.Left }, 0, 4);
        form.Controls.Add(quickPanel, 1, 4);

        var actions = new FlowLayoutPanel { Dock = DockStyle.Fill, AutoSize = true, Padding = new Padding(0, 4, 0, 0) };
        actions.Controls.Add(_btnLogin);
        actions.Controls.Add(_btnPing);
        form.Controls.Add(actions, 1, 5);
        form.Controls.Add(_lblStatus, 1, 6);

        _btnPing.Click += async (_, _) => await PingApiAsync();
        _btnLogin.Click += async (_, _) => await LoginAsync();

        Controls.Add(form);
        Controls.Add(banner);
        ThemeManager.ApplyToControlTree(this);
    }

    private static void AddFieldRow(TableLayoutPanel panel, int row, string caption, Control control)
    {
        panel.RowStyles.Add(new RowStyle(SizeType.Absolute, 36));
        panel.Controls.Add(new Label { Text = caption, AutoSize = true, Anchor = AnchorStyles.Left, Font = UiTheme.BodyFont }, 0, row);
        control.Margin = new Padding(3, 5, 3, 5);
        panel.Controls.Add(control, 1, row);
    }

    private Button CreateDemoButton(string label, string user, string pass)
    {
        var btn = UiTheme.CreateSecondaryButton(label, 114);
        btn.Height = 28;
        btn.Click += (_, _) =>
        {
            _txtUser.Text = user;
            _txtPass.Text = pass;
        };
        return btn;
    }

    private async Task AutoDetectModeAsync()
    {
        _session.BaseUrl = _txtUrl.Text.Trim();
        _lblStatus.ForeColor = UiTheme.TextMuted;
        _lblStatus.Text = "Đang kiểm tra kết nối API Server (" + _session.BaseUrl + ")...";
        bool ok = await _service.TestConnectionAsync();
        AppConfig.Current.RunMode = ok ? AppRunMode.Api : AppRunMode.Demo;
        _cboMode.SelectedIndex = ok ? 1 : 0;
        _lblStatus.ForeColor = ok ? UiTheme.Success : ThemeManager.MutedColor;
        _lblStatus.Text = ok
            ? "Đã kết nối API Server + SQL Server (Dữ liệu chính)."
            : "Không kết nối được API (:8080) — tự động dùng Demo Mode JSON cục bộ.";
    }

    private async Task PingApiAsync()
    {
        AppConfig.Current.ApiBaseUrl = _txtUrl.Text.Trim();
        _session.BaseUrl = AppConfig.Current.ApiBaseUrl;
        _lblStatus.ForeColor = UiTheme.TextMuted;
        _lblStatus.Text = "Đang kiểm tra kết nối Spring Boot API...";
        bool ok = await _service.TestConnectionAsync();
        _lblStatus.ForeColor = ok ? UiTheme.Success : UiTheme.Danger;
        _lblStatus.Text = ok ? "API Backend sẵn sàng (GET /api/health = OK)." : "Không kết nối được Backend! Vui lòng bật Spring Boot hoặc chuyển Demo Mode.";
    }

    private async Task LoginAsync()
    {
        AppConfig.Current.ApiBaseUrl = _txtUrl.Text.Trim();
        _session.BaseUrl = AppConfig.Current.ApiBaseUrl;
        bool wantApi = _cboMode.SelectedIndex == 1;
        if (wantApi && !await _service.TestConnectionAsync())
        {
            wantApi = false;
            _cboMode.SelectedIndex = 0;
        }
        AppConfig.Current.RunMode = wantApi ? AppRunMode.Api : AppRunMode.Demo;
        _btnLogin.Enabled = false;
        _lblStatus.ForeColor = UiTheme.TextMuted;
        _lblStatus.Text = "Đang xác thực tài khoản...";

        try
        {
            var auth = await _service.LoginAsync(_txtUser.Text.Trim(), _txtPass.Text);
            _session.SetSession(auth);
            DialogResult = DialogResult.OK;
            Close();
        }
        catch (Exception ex)
        {
            _lblStatus.ForeColor = UiTheme.Danger;
            _lblStatus.Text = ex.Message;
            MessageBox.Show(this, ex.Message, "Đăng nhập thất bại", MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            _btnLogin.Enabled = true;
        }
    }
}
