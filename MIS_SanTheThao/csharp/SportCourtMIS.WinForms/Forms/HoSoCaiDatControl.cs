using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Hồ sơ cá nhân, Đổi mật khẩu và Cài đặt hệ thống (Demo/API Mode, Light/Dark, Reset dữ liệu mẫu).
/// </summary>
public sealed class HoSoCaiDatControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;
    private readonly Action _onSettingsChanged;

    private readonly Label _lblProfile = new() { AutoSize = true, Font = UiTheme.SectionFont };
    private readonly TextBox _txtOldPwd = new() { Width = 190, UseSystemPasswordChar = true };
    private readonly TextBox _txtNewPwd = new() { Width = 190, UseSystemPasswordChar = true };
    private readonly ComboBox _cboMode = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 220 };
    private readonly TextBox _txtApiUrl = new() { Width = 220 };

    public HoSoCaiDatControl(SportAppService service, AuthSessionService session, Action onSettingsChanged)
    {
        _service = service;
        _session = session;
        _onSettingsChanged = onSettingsChanged;
        BuildUi();
    }

    private void BuildUi()
    {
        var layout = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, RowCount = 1, Padding = new Padding(8) };
        layout.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));
        layout.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));

        Panel profileCard = UiTheme.CreateCard("Hồ sơ cá nhân & Đổi mật khẩu");
        var pTable = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, Padding = new Padding(8, 30, 8, 8) };
        pTable.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 145));
        pTable.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        pTable.Controls.Add(_lblProfile, 0, 0);
        pTable.SetColumnSpan(_lblProfile, 2);
        pTable.Controls.Add(new Label { Text = "Mật khẩu cũ:", AutoSize = true, Margin = new Padding(0, 8, 0, 0) }, 0, 1);
        pTable.Controls.Add(_txtOldPwd, 1, 1);
        pTable.Controls.Add(new Label { Text = "Mật khẩu mới:", AutoSize = true, Margin = new Padding(0, 8, 0, 0) }, 0, 2);
        pTable.Controls.Add(_txtNewPwd, 1, 2);
        Button btnPwd = UiTheme.CreatePrimaryButton("Đổi mật khẩu", 130);
        btnPwd.Click += async (_, _) => await ChangePasswordAsync();
        pTable.Controls.Add(btnPwd, 1, 3);
        profileCard.Controls.Add(pTable);

        Panel settingCard = UiTheme.CreateCard("Cài đặt hệ thống & Dữ liệu");
        var sTable = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, Padding = new Padding(8, 30, 8, 8) };
        sTable.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 155));
        sTable.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        _cboMode.Items.AddRange(["Demo Mode (Cục bộ)", "API Mode (Spring Boot)"]);
        sTable.Controls.Add(new Label { Text = "Chế độ hoạt động:", AutoSize = true, Margin = new Padding(0, 8, 0, 0) }, 0, 0);
        sTable.Controls.Add(_cboMode, 1, 0);
        sTable.Controls.Add(new Label { Text = "API URL:", AutoSize = true, Margin = new Padding(0, 8, 0, 0) }, 0, 1);
        sTable.Controls.Add(_txtApiUrl, 1, 1);

        var btns = new FlowLayoutPanel { Dock = DockStyle.Fill, AutoSize = true };
        Button btnApply = UiTheme.CreatePrimaryButton("Lưu cài đặt", 115);
        btnApply.Click += (_, _) => ApplySettings();
        Button btnReset = UiTheme.CreateDangerButton("Khôi phục Demo", 130);
        btnReset.Click += (_, _) =>
        {
            if (UiTheme.Confirm("Khôi phục toàn bộ dữ liệu Demo Mode (4.078 bản ghi) về mặc định?"))
            {
                _service.ResetDemoData();
                UiTheme.ShowInfo("Đã khôi phục dữ liệu mẫu Demo.");
                _onSettingsChanged();
            }
        };
        btns.Controls.Add(btnApply);
        btns.Controls.Add(btnReset);
        sTable.Controls.Add(btns, 0, 3);
        sTable.SetColumnSpan(btns, 2);
        settingCard.Controls.Add(sTable);

        layout.Controls.Add(profileCard, 0, 0);
        layout.Controls.Add(settingCard, 1, 0);
        Controls.Add(layout);
    }

    public Task RefreshDataAsync()
    {
        _lblProfile.Text = $"Họ tên: {_session.HoTen}   |   Tài khoản: {_session.TenDangNhap} ({_session.VaiTro})";
        _cboMode.SelectedIndex = AppConfig.Current.RunMode == AppRunMode.Api ? 1 : 0;
        _txtApiUrl.Text = AppConfig.Current.ApiBaseUrl;
        return Task.CompletedTask;
    }

    private async Task ChangePasswordAsync()
    {
        try
        {
            await _service.ChangePasswordAsync(new ChangePasswordRequest(_txtOldPwd.Text, _txtNewPwd.Text));
            _txtOldPwd.Clear();
            _txtNewPwd.Clear();
            UiTheme.ShowInfo("Đổi mật khẩu thành công.");
        }
        catch (Exception ex)
        {
            UiTheme.ShowError(ex.Message);
        }
    }

    private void ApplySettings()
    {
        AppConfig.Current.RunMode = _cboMode.SelectedIndex == 1 ? AppRunMode.Api : AppRunMode.Demo;
        AppConfig.Current.ApiBaseUrl = _txtApiUrl.Text.Trim();
        _session.BaseUrl = _txtApiUrl.Text.Trim();
        _onSettingsChanged();
        UiTheme.ShowInfo("Đã áp dụng cài đặt.");
    }
}
