using System.Windows.Forms;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Quản lý Sự cố - Bảo trì &amp; Thông báo cư dân.
/// </summary>
public sealed class SuCoThongBaoControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<SuCoDto> _scGrid = new("su_co_bao_tri");
    private readonly PaginatedGridPanel<ThongBaoDto> _tbGrid = new("thong_bao_nha_tro");
    private readonly ComboBox _cboPhong = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 180 };
    private readonly TextBox _txtSc = new() { Width = 200, PlaceholderText = "Mô tả sự cố..." };
    private readonly NumericUpDown _numCost = new() { Maximum = 20_000_000, Increment = 50_000, Value = 250_000, Width = 110 };

    public SuCoThongBaoControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        var tpSc = new TabPage("Sự cố & Bảo trì");
        _scGrid.Configure(
            (s, kw) => s.TieuDe.Contains(kw, StringComparison.OrdinalIgnoreCase) || s.SoPhong.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (s, opt) => s.TrangThai == opt,
            s => new { s.MaSuCo, s.TenKhu, s.SoPhong, s.TieuDe, s.TenMucUuTien, s.TrangThai, ChiPhi = FormatHelper.Vnd(s.ChiPhi), s.NguoiXuLy },
            "Moi", "DangXuLy", "HoanTat");

        Button btnAddSc = UiTheme.CreatePrimaryButton("+ Báo sự cố", 104);
        btnAddSc.Click += async (_, _) => await CreateScAsync();
        _scGrid.Toolbar.Controls.AddRange([_cboPhong, _txtSc, btnAddSc]);

        if (_session.IsStaff)
        {
            Button btnStart = UiTheme.CreateSecondaryButton("Nhận xử lý", 96);
            Button btnDone = UiTheme.CreatePrimaryButton("Hoàn tất", 90);
            btnStart.Click += async (_, _) => await ProcessScAsync("DangXuLy");
            btnDone.Click += async (_, _) => await ProcessScAsync("HoanTat");
            _scGrid.Toolbar.Controls.AddRange([_numCost, btnStart, btnDone]);
        }
        tpSc.Controls.Add(_scGrid);

        var tpTb = new TabPage("Thông báo cư dân");
        _tbGrid.Configure(
            (t, kw) => t.TieuDe.Contains(kw, StringComparison.OrdinalIgnoreCase) || t.NoiDung.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (t, opt) => t.DoiTuong == opt,
            t => new { t.MaThongBao, t.TieuDe, t.DoiTuong, t.NgayBatDau, t.NgayKetThuc, t.TrangThai, t.NguoiDang },
            "TatCa", "CuDan", "QuanLy");
        if (_session.IsStaff)
        {
            var txtT = new TextBox { Width = 200, PlaceholderText = "Tiêu đề thông báo..." };
            var txtN = new TextBox { Width = 250, PlaceholderText = "Nội dung..." };
            Button btnTb = UiTheme.CreatePrimaryButton("Đăng thông báo", 122);
            btnTb.Click += async (_, _) =>
            {
                if (string.IsNullOrWhiteSpace(txtT.Text)) return;
                await _service.CreateThongBaoAsync(new ThongBaoRequest(txtT.Text.Trim(), txtN.Text.Trim(), "TatCa", null, null, DateTime.Today.ToString("yyyy-MM-dd"), DateTime.Today.AddDays(14).ToString("yyyy-MM-dd"), "DaDang"));
                txtT.Clear(); txtN.Clear();
                await RefreshDataAsync();
            };
            _tbGrid.Toolbar.Controls.AddRange([txtT, txtN, btnTb]);
        }
        tpTb.Controls.Add(_tbGrid);

        tabs.TabPages.AddRange([tpSc, tpTb]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        List<PhongDto> rooms = await _service.ListPhongAsync();
        _cboPhong.Items.Clear();
        foreach (PhongDto r in rooms.Take(80)) _cboPhong.Items.Add(new RentalDialogs.ComboItem<int>(r.MaPhong, $"{r.TenKhu} - {r.SoPhong}"));
        if (_cboPhong.Items.Count > 0) _cboPhong.SelectedIndex = 0;

        _scGrid.SetData(await _service.ListSuCoAsync());
        _tbGrid.SetData(await _service.ListThongBaoHieuLucAsync());
    }

    private async Task CreateScAsync()
    {
        if (_cboPhong.SelectedItem is not RentalDialogs.ComboItem<int> p || string.IsNullOrWhiteSpace(_txtSc.Text)) return;
        await _service.CreateSuCoAsync(new SuCoRequest(p.Value, null, _txtSc.Text.Trim(), "Ghi nhận từ WinForms", 2));
        _txtSc.Clear();
        await RefreshDataAsync();
    }

    private async Task ProcessScAsync(string status)
    {
        SuCoDto? sel = _scGrid.GetSelectedOriginal();
        if (sel is null) return;
        await _service.ProcessSuCoAsync(sel.MaSuCo, new XuLySuCoRequest(_session.MaNguoiDung, status, _numCost.Value));
        await RefreshDataAsync();
    }
}
