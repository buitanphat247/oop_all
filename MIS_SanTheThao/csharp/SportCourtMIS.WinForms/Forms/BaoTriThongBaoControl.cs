using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Bảo trì sân/dụng cụ &amp; Thông báo cư dân/khách hàng.
/// </summary>
public sealed class BaoTriThongBaoControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly PaginatedGridPanel<BaoTriDto> _btGrid = new("bao_tri_san");
    private readonly PaginatedGridPanel<ThongBaoDto> _tbGrid = new("thong_bao_san");
    private readonly ComboBox _cboSan = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 190 };
    private readonly TextBox _txtTieuDe = new() { Width = 210, PlaceholderText = "Tiêu đề bảo trì..." };
    private readonly NumericUpDown _numCost = new() { Maximum = 20_000_000, Increment = 50_000, Value = 350_000, Width = 110 };

    public BaoTriThongBaoControl(SportAppService service, AuthSessionService _)
    {
        _service = service;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        var tpBt = new TabPage("Quản lý bảo trì sân");
        _btGrid.Configure(
            (b, kw) => b.TieuDe.Contains(kw, StringComparison.OrdinalIgnoreCase) || b.DoiTuongBaoTri.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (b, opt) => b.TrangThai == opt,
            b => new { b.MaBaoTri, b.TenCum, b.DoiTuongBaoTri, b.TieuDe, b.TenMucUuTien, b.TrangThai, ChiPhi = FormatHelper.Vnd(b.ChiPhi) },
            "Moi", "DangXuLy", "HoanTat");

        Button btnCreateBt = UiTheme.CreatePrimaryButton("+ Báo bảo trì", 116);
        Button btnStartBt = UiTheme.CreateSecondaryButton("Bắt đầu xử lý", 112);
        Button btnDoneBt = UiTheme.CreatePrimaryButton("Hoàn tất", 92);
        btnCreateBt.Click += async (_, _) => await CreateMaintenanceAsync();
        btnStartBt.Click += async (_, _) => await ProcessMaintenanceAsync("DangXuLy");
        btnDoneBt.Click += async (_, _) => await ProcessMaintenanceAsync("HoanTat");
        _btGrid.Toolbar.Controls.AddRange([_cboSan, _txtTieuDe, btnCreateBt, _numCost, btnStartBt, btnDoneBt]);
        tpBt.Controls.Add(_btGrid);

        var tpTb = new TabPage("Quản lý thông báo");
        _tbGrid.Configure(
            (t, kw) => t.TieuDe.Contains(kw, StringComparison.OrdinalIgnoreCase) || t.NoiDung.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (t, opt) => t.DoiTuong == opt || t.TrangThai == opt,
            t => new { t.MaThongBao, t.TieuDe, t.DoiTuong, t.NgayBatDau, t.NgayKetThuc, t.TrangThai, t.NguoiDang },
            "TatCa", "KhachHang", "DaDang");

        var txtTbTitle = new TextBox { Width = 220, PlaceholderText = "Tiêu đề thông báo mới..." };
        var txtTbBody = new TextBox { Width = 260, PlaceholderText = "Nội dung chi tiết..." };
        Button btnAddTb = UiTheme.CreatePrimaryButton("Đăng thông báo", 124);
        btnAddTb.Click += async (_, _) =>
        {
            if (string.IsNullOrWhiteSpace(txtTbTitle.Text)) return;
            await _service.CreateThongBaoAsync(new ThongBaoRequest(txtTbTitle.Text.Trim(), txtTbBody.Text.Trim(), "TatCa", null, null, DateTime.Today.ToString("yyyy-MM-dd"), DateTime.Today.AddDays(14).ToString("yyyy-MM-dd"), "DaDang"));
            txtTbTitle.Clear();
            txtTbBody.Clear();
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã đăng thông báo mới.");
        };
        _tbGrid.Toolbar.Controls.AddRange([txtTbTitle, txtTbBody, btnAddTb]);
        tpTb.Controls.Add(_tbGrid);

        tabs.TabPages.AddRange([tpBt, tpTb]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        List<SanDto> sans = await _service.ListSanAsync();
        _cboSan.Items.Clear();
        foreach (SanDto s in sans.Take(60))
            _cboSan.Items.Add(new SportDialogs.ComboItem<int>(s.MaSan, $"{s.MaSoSan} - {s.TenCum}"));
        if (_cboSan.Items.Count > 0) _cboSan.SelectedIndex = 0;

        _btGrid.SetData(await _service.ListBaoTriAsync());
        _tbGrid.SetData(await _service.ListThongBaoHieuLucAsync());
    }

    private async Task CreateMaintenanceAsync()
    {
        if (_cboSan.SelectedItem is not SportDialogs.ComboItem<int> san || string.IsNullOrWhiteSpace(_txtTieuDe.Text))
        {
            UiTheme.ShowInfo("Vui lòng chọn sân và nhập tiêu đề bảo trì.");
            return;
        }
        await _service.CreateBaoTriAsync(new BaoTriRequest(san.Value, null, _txtTieuDe.Text.Trim(), "Ghi nhận từ WinForms", 2));
        _txtTieuDe.Clear();
        await RefreshDataAsync();
    }

    private async Task ProcessMaintenanceAsync(string status)
    {
        BaoTriDto? sel = _btGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn phiếu bảo trì."); return; }
        await _service.ProcessBaoTriAsync(sel.MaBaoTri, new XuLyBaoTriRequest(null, status, _numCost.Value));
        await RefreshDataAsync();
    }
}
