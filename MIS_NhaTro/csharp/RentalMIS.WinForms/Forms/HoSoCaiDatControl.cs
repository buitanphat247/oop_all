using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Config;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Hồ sơ cá nhân, Đổi mật khẩu và Cài đặt hệ thống RentalMIS (Demo/API Mode, Dark Mode, Reset Demo JSON).
/// </summary>
public sealed class HoSoCaiDatControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;
    private readonly Action _onSettingsChanged;

    private readonly Label _lblProfile = new() { AutoSize = true, Font = UiTheme.SectionFont };
    private readonly TextBox _txtOldPwd = new() { Width = 190, UseSystemPasswordChar = true };
    private readonly TextBox _txtNewPwd = new() { Width = 190, UseSystemPasswordChar = true };
    private readonly ComboBox _cboMode = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 220 };
    private readonly TextBox _txtApiUrl = new() { Width = 220 };

    public HoSoCaiDatControl(RentalAppService service, AuthSessionService session, Action onSettingsChanged)
    {
        _service = service;
        _session = session;
        _onSettingsChanged = onSettingsChanged;
        BuildUi();
    }

    private void BuildUi()
    {
        var stack = new FlowLayoutPanel { Dock = DockStyle.Fill, FlowDirection = FlowDirection.TopDown, WrapContents = false, AutoScroll = true, Padding = new Padding(12) };

        var gbProfile = new GroupBox { Text = "Hồ sơ tài khoản đang đăng nhập", Width = 920, Height = 92, Padding = new Padding(12) };
        gbProfile.Controls.Add(_lblProfile);
        _lblProfile.Location = new Point(16, 28);

        var gbPwd = new GroupBox { Text = "Đổi mật khẩu", Width = 920, Height = 90, Padding = new Padding(12) };
        var pPwd = new FlowLayoutPanel { Dock = DockStyle.Fill };
        Button btnPwd = UiTheme.CreatePrimaryButton("Cập nhật mật khẩu", 142);
        btnPwd.Click += async (_, _) => await ChangePwdAsync();
        pPwd.Controls.AddRange([new Label { Text = "Mật khẩu cũ:", AutoSize = true, Margin = new Padding(4, 8, 2, 0) }, _txtOldPwd, new Label { Text = "Mật khẩu mới:", AutoSize = true, Margin = new Padding(10, 8, 2, 0) }, _txtNewPwd, btnPwd]);
        gbPwd.Controls.Add(pPwd);

        var gbSys = new GroupBox { Text = "Cài đặt hệ thống & Nguồn dữ liệu", Width = 920, Height = 128, Padding = new Padding(12) };
        var pSys = new FlowLayoutPanel { Dock = DockStyle.Fill };
        _cboMode.Items.AddRange(["Demo Mode (Offline JSON)", "API Mode (Spring Boot + SQL Server)"]);
        Button btnSave = UiTheme.CreatePrimaryButton("Lưu cài đặt", 120);
        Button btnReset = UiTheme.CreateDangerButton("Khôi phục dữ liệu mẫu Demo", 190);
        btnSave.Click += (_, _) =>
        {
            AppConfig.Current.RunMode = _cboMode.SelectedIndex == 1 ? AppRunMode.Api : AppRunMode.Demo;
            AppConfig.Current.ApiBaseUrl = _txtApiUrl.Text.Trim();
            _session.BaseUrl = AppConfig.Current.ApiBaseUrl;
            _onSettingsChanged();
            UiTheme.ShowInfo("Đã lưu cài đặt.");
        };
        btnReset.Click += (_, _) =>
        {
            if (UiTheme.Confirm("Khôi phục nguyên trạng 11.912 bản ghi dữ liệu mẫu Demo?"))
            {
                _service.ResetDemoData();
                UiTheme.ShowInfo("Đã khôi phục dữ liệu mẫu Demo.");
            }
        };
        pSys.Controls.AddRange([new Label { Text = "Chế độ:", AutoSize = true, Margin = new Padding(4, 8, 2, 0) }, _cboMode, new Label { Text = "API URL:", AutoSize = true, Margin = new Padding(10, 8, 2, 0) }, _txtApiUrl, btnSave, btnReset]);
        gbSys.Controls.Add(pSys);

        stack.Controls.AddRange([gbProfile, gbPwd, gbSys]);
        Controls.Add(stack);
    }

    public Task RefreshDataAsync()
    {
        _lblProfile.Text = $"Họ tên: {_session.HoTen}  |  Tài khoản: {_session.TenDangNhap}  |  Vai trò: {_session.VaiTro}\nNhóm: Huỳnh Thị Thùy Trang (25110371) · Lê Thị Tuyết Nhi (25110283) · Bùi Tấn Phát (25110289)";
        _cboMode.SelectedIndex = AppConfig.Current.RunMode == AppRunMode.Api ? 1 : 0;
        _txtApiUrl.Text = AppConfig.Current.ApiBaseUrl;
        return Task.CompletedTask;
    }

    private async Task ChangePwdAsync()
    {
        if (_txtNewPwd.Text.Length < 6) { UiTheme.ShowError("Mật khẩu mới tối thiểu 6 ký tự."); return; }
        try
        {
            await _service.ChangePasswordAsync(new ChangePasswordRequest(_txtOldPwd.Text, _txtNewPwd.Text));
            _txtOldPwd.Clear(); _txtNewPwd.Clear();
            UiTheme.ShowInfo("Đã đổi mật khẩu thành công.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
