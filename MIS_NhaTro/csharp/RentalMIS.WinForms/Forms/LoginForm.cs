using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Config;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Themes;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

public interface IRefreshableView
{
    Task RefreshDataAsync();
}

/// <summary>
/// Màn hình đăng nhập MIS Nhà Trọ (Demo Mode JSON vs API Mode Spring Boot 8081).
/// </summary>
public sealed class LoginForm : Form
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly ComboBox _cboMode = new() { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList, Font = UiTheme.BodyFont };
    private readonly TextBox _txtUrl = new() { Text = AppConfig.Current.ApiBaseUrl, Dock = DockStyle.Fill, Font = UiTheme.BodyFont };
    private readonly TextBox _txtUser = new() { Text = "admin", Dock = DockStyle.Fill, Font = UiTheme.BodyFont };
    private readonly TextBox _txtPass = new() { Text = "Admin@123", Dock = DockStyle.Fill, UseSystemPasswordChar = true, Font = UiTheme.BodyFont };
    private readonly Button _btnLogin = UiTheme.CreatePrimaryButton("Đăng nhập", 132);
    private readonly Button _btnPing = UiTheme.CreateSecondaryButton("Kiểm tra API", 116);
    private readonly Label _lblStatus = new() { AutoSize = true, ForeColor = UiTheme.Success, Font = UiTheme.BodyFont, Text = "Đang dùng Demo Mode (11.912+ bản ghi mẫu JSON)." };

    public LoginForm(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        Text = "Đăng nhập — MIS Nhà Trọ & Dịch vụ Cư dân";
        Size = new Size(560, 480);
        StartPosition = FormStartPosition.CenterScreen;
        FormBorderStyle = FormBorderStyle.FixedDialog;
        MaximizeBox = false;
        AcceptButton = _btnLogin;

        var banner = new Panel { Dock = DockStyle.Top, Height = 84, BackColor = UiTheme.SidebarBg, Padding = new Padding(18, 12, 18, 10), Tag = "KEEP_COLOR" };
        banner.Controls.Add(new Label
        {
            Text = "Huỳnh Thị Thùy Trang (25110371) · Lê Thị Tuyết Nhi (25110283) · Bùi Tấn Phát (25110289)",
            ForeColor = Color.FromArgb(148, 163, 184),
            Font = new Font("Segoe UI", 8.5f),
            Dock = DockStyle.Bottom,
            Height = 28,
            Tag = "KEEP_COLOR"
        });
        banner.Controls.Add(new Label
        {
            Text = "RENTAL & RESIDENT MIS — C# WINFORMS",
            ForeColor = Color.White,
            Font = new Font("Segoe UI", 14.5f, FontStyle.Bold),
            Dock = DockStyle.Top,
            Height = 30,
            Tag = "KEEP_COLOR"
        });

        _cboMode.Items.Add("Demo Mode (Offline JSON cục bộ)");
        _cboMode.Items.Add("API Mode (Spring Boot 8081 + SQL Server)");
        _cboMode.SelectedIndex = AppConfig.Current.RunMode == AppRunMode.Api ? 1 : 0;
        _cboMode.SelectedIndexChanged += (_, _) =>
        {
            bool api = _cboMode.SelectedIndex == 1;
            AppConfig.Current.RunMode = api ? AppRunMode.Api : AppRunMode.Demo;
            _txtUrl.Enabled = api;
            _btnPing.Enabled = api;
            _lblStatus.ForeColor = api ? ThemeManager.Primary : UiTheme.Success;
            _lblStatus.Text = api ? "API Mode: kết nối Spring Boot cổng 8081." : "Demo Mode: đọc/ghi cục bộ JSON, không giả lập SQL Server.";
        };
        _txtUrl.Enabled = false;
        _btnPing.Enabled = false;

        var form = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, RowCount = 7, Padding = new Padding(22, 16, 22, 12) };
        form.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 132));
        form.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));

        AddRow(form, 0, "Chế độ chạy:", _cboMode);
        AddRow(form, 1, "API Server:", _txtUrl);
        AddRow(form, 2, "Tên đăng nhập:", _txtUser);
        AddRow(form, 3, "Mật khẩu:", _txtPass);

        var quickPanel = new FlowLayoutPanel { Dock = DockStyle.Fill, WrapContents = true, AutoSize = true };
        quickPanel.Controls.Add(QuickBtn("Admin (Trang)", "admin", "Admin@123"));
        quickPanel.Controls.Add(QuickBtn("QL Khu A (Nhi)", "ql_khua", "QuanLy@123"));
        quickPanel.Controls.Add(QuickBtn("QL Khu B (Phát)", "ql_khub", "QuanLy@123"));
        quickPanel.Controls.Add(QuickBtn("Cư dân", "cd_an", "CuDan@123"));
        form.Controls.Add(new Label { Text = "Tài khoản mẫu:", AutoSize = true, Anchor = AnchorStyles.Left }, 0, 4);
        form.Controls.Add(quickPanel, 1, 4);

        var actions = new FlowLayoutPanel { Dock = DockStyle.Fill, AutoSize = true };
        actions.Controls.AddRange([_btnLogin, _btnPing]);
        form.Controls.Add(actions, 1, 5);
        form.Controls.Add(_lblStatus, 1, 6);

        _btnPing.Click += async (_, _) => await PingAsync();
        _btnLogin.Click += async (_, _) => await LoginAsync();

        Controls.Add(form);
        Controls.Add(banner);
        ThemeManager.ApplyToControlTree(this);
    }

    private static void AddRow(TableLayoutPanel tbl, int r, string caption, Control ctrl)
    {
        tbl.RowStyles.Add(new RowStyle(SizeType.Absolute, 36));
        tbl.Controls.Add(new Label { Text = caption, AutoSize = true, Anchor = AnchorStyles.Left }, 0, r);
        ctrl.Margin = new Padding(3, 5, 3, 5);
        tbl.Controls.Add(ctrl, 1, r);
    }

    private Button QuickBtn(string label, string u, string p)
    {
        Button b = UiTheme.CreateSecondaryButton(label, 118);
        b.Height = 28;
        b.Click += (_, _) => { _txtUser.Text = u; _txtPass.Text = p; };
        return b;
    }

    private async Task PingAsync()
    {
        AppConfig.Current.ApiBaseUrl = _txtUrl.Text.Trim();
        _session.BaseUrl = AppConfig.Current.ApiBaseUrl;
        bool ok = await _service.TestConnectionAsync();
        _lblStatus.ForeColor = ok ? UiTheme.Success : UiTheme.Danger;
        _lblStatus.Text = ok ? "API Backend sẵn sàng (/api/health = OK)." : "Không kết nối được cổng 8081.";
    }

    private async Task LoginAsync()
    {
        AppConfig.Current.RunMode = _cboMode.SelectedIndex == 1 ? AppRunMode.Api : AppRunMode.Demo;
        AppConfig.Current.ApiBaseUrl = _txtUrl.Text.Trim();
        _session.BaseUrl = AppConfig.Current.ApiBaseUrl;
        _btnLogin.Enabled = false;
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
        finally { _btnLogin.Enabled = true; }
    }
}
