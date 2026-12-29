using System.Windows.Forms;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Quản lý Hợp đồng thuê (Tạo mới chống trùng lịch, Gia hạn, Thanh lý) &amp; Dịch vụ cư dân.
/// </summary>
public sealed class HopDongDichVuControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<HopDongDto> _hdGrid = new("hop_dong_thue");
    private readonly PaginatedGridPanel<DichVuDto> _dvGrid = new("dich_vu");
    private readonly PaginatedGridPanel<DangKyDichVuDto> _dkGrid = new("dang_ky_dich_vu");

    private readonly ComboBox _cboHd = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 240 };
    private readonly ComboBox _cboDv = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 210 };
    private readonly NumericUpDown _numQty = new() { Minimum = 1, Maximum = 20, Value = 1, Width = 68 };
    private List<PhongDto> _availRooms = [];
    private List<CuDanDto> _cudans = [];

    public HopDongDichVuControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Hợp đồng
        var tpHd = new TabPage("Hợp đồng thuê phòng");
        _hdGrid.Configure(
            (h, kw) => h.SoHopDong.Contains(kw, StringComparison.OrdinalIgnoreCase) || h.TenCuDan.Contains(kw, StringComparison.OrdinalIgnoreCase) || h.SoPhong.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (h, opt) => h.TrangThai == opt,
            h => new { h.MaHopDong, h.SoHopDong, h.TenKhu, h.SoPhong, h.TenCuDan, Bd = FormatHelper.ShortDate(h.NgayBatDau), Kt = FormatHelper.ShortDate(h.NgayKetThuc), Gia = FormatHelper.Vnd(h.GiaThue), Coc = FormatHelper.Vnd(h.TienCoc), h.TrangThai },
            "HieuLuc", "ThanhLy", "Huy");
        if (_session.IsStaff)
        {
            Button btnAdd = UiTheme.CreatePrimaryButton("+ Tạo hợp đồng", 122);
            Button btnExt = UiTheme.CreateSecondaryButton("Gia hạn +6T", 104);
            Button btnLiq = UiTheme.CreateDangerButton("Thanh lý", 90);
            btnAdd.Click += async (_, _) => await CreateHdAsync();
            btnExt.Click += async (_, _) => await ExtendHdAsync();
            btnLiq.Click += async (_, _) => await LiquidateHdAsync();
            _hdGrid.Toolbar.Controls.AddRange([btnAdd, btnExt, btnLiq]);
        }
        tpHd.Controls.Add(_hdGrid);

        // Tab 2: Danh mục dịch vụ
        var tpDv = new TabPage("Danh mục dịch vụ");
        _dvGrid.Configure(
            (d, kw) => d.TenDichVu.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (d, opt) => d.LoaiDichVu == opt,
            d => new { d.MaDichVu, d.TenDichVu, d.LoaiDichVu, d.DonViTinh, DonGia = FormatHelper.Vnd(d.DonGia), TrangThai = d.TrangThai ? "Hoạt động" : "Ngưng", d.MoTa },
            "Dien", "Nuoc", "CoDinh");
        if (_session.IsStaff)
        {
            Button btnAddDv = UiTheme.CreatePrimaryButton("+ Thêm DV", 102);
            Button btnEditDv = UiTheme.CreateSecondaryButton("Sửa DV", 86);
            btnAddDv.Click += async (_, _) => await SaveDvAsync(null);
            btnEditDv.Click += async (_, _) => { DichVuDto? s = _dvGrid.GetSelectedOriginal(); if (s != null) await SaveDvAsync(s); };
            _dvGrid.Toolbar.Controls.AddRange([btnAddDv, btnEditDv]);
        }
        tpDv.Controls.Add(_dvGrid);

        // Tab 3: Đăng ký dịch vụ
        var tpDk = new TabPage("Đăng ký dịch vụ");
        _dkGrid.Configure(
            (r, kw) => r.TenDichVu.Contains(kw, StringComparison.OrdinalIgnoreCase) || r.SoHopDong.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (r, opt) => r.TrangThai == opt,
            r => new { r.MaDangKy, r.SoHopDong, r.TenDichVu, r.LoaiDichVu, NgayBd = FormatHelper.ShortDate(r.NgayBatDau), DonGia = FormatHelper.Vnd(r.DonGiaApDung), r.SoLuong, r.TrangThai },
            "HoatDong", "Huy");
        Button btnLoadDk = UiTheme.CreateSecondaryButton("Tải theo HĐ", 100);
        Button btnReg = UiTheme.CreatePrimaryButton("Đăng ký DV", 108);
        Button btnCancelDk = UiTheme.CreateDangerButton("Hủy ĐK", 82);
        btnCancelDk.Visible = _session.IsStaff;
        btnLoadDk.Click += async (_, _) => await LoadDkAsync();
        btnReg.Click += async (_, _) => await RegisterDkAsync();
        btnCancelDk.Click += async (_, _) => await CancelDkAsync();
        _dkGrid.Toolbar.Controls.AddRange([new Label { Text = "HĐ:", AutoSize = true, Margin = new Padding(4, 7, 2, 0) }, _cboHd, btnLoadDk, _cboDv, _numQty, btnReg, btnCancelDk]);
        tpDk.Controls.Add(_dkGrid);

        tabs.TabPages.AddRange([tpHd, tpDv, tpDk]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        List<HopDongDto> hds = await _service.ListHopDongAsync();
        List<DichVuDto> dvs = await _service.ListDichVuAsync();
        _availRooms = await _service.FindAvailableRoomsAsync(null, null, null);
        if (_session.IsStaff) _cudans = await _service.SearchCuDanAsync();

        _hdGrid.SetData(hds);
        _dvGrid.SetData(dvs);

        _cboHd.Items.Clear();
        foreach (HopDongDto h in hds.Where(x => x.TrangThai == "HieuLuc").Take(80))
            _cboHd.Items.Add(new RentalDialogs.ComboItem<int>(h.MaHopDong, $"{h.SoHopDong} - {h.SoPhong} ({h.TenCuDan})"));
        if (_cboHd.Items.Count > 0) _cboHd.SelectedIndex = 0;

        _cboDv.Items.Clear();
        foreach (DichVuDto d in dvs)
            _cboDv.Items.Add(new RentalDialogs.ComboItem<int>(d.MaDichVu, $"{d.TenDichVu} ({FormatHelper.Vnd(d.DonGia)})"));
        if (_cboDv.Items.Count > 0) _cboDv.SelectedIndex = 0;

        await LoadDkAsync();
    }

    private async Task LoadDkAsync()
    {
        if (_cboHd.SelectedItem is RentalDialogs.ComboItem<int> hd)
            _dkGrid.SetData(await _service.ListDangKyDichVuAsync(hd.Value));
    }

    private async Task CreateHdAsync()
    {
        HopDongRequest? req = RentalDialogs.ShowHopDongDialog(this, _availRooms, _cudans);
        if (req is null) return;
        try { await _service.CreateHopDongAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã tạo hợp đồng mới."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task ExtendHdAsync()
    {
        HopDongDto? sel = _hdGrid.GetSelectedOriginal();
        if (sel is null) return;
        DateTime curEnd = DateTime.TryParse(sel.NgayKetThuc, out DateTime dt) ? dt : DateTime.Today;
        try { await _service.GiaHanHopDongAsync(sel.MaHopDong, new GiaHanHopDongRequest(curEnd.AddMonths(6).ToString("yyyy-MM-dd"), sel.GiaThue, "Gia hạn 6 tháng")); await RefreshDataAsync(); UiTheme.ShowInfo($"Đã gia hạn HĐ {sel.SoHopDong}."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task LiquidateHdAsync()
    {
        HopDongDto? sel = _hdGrid.GetSelectedOriginal();
        if (sel is null || !UiTheme.Confirm($"Thanh lý hợp đồng {sel.SoHopDong}?")) return;
        try { await _service.ThanhLyHopDongAsync(sel.MaHopDong, new ThanhLyHopDongRequest(DateTime.Today.ToString("yyyy-MM-dd"), "Thanh lý")); await RefreshDataAsync(); UiTheme.ShowInfo("Đã thanh lý hợp đồng."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task SaveDvAsync(DichVuDto? existing)
    {
        DichVuRequest? req = RentalDialogs.ShowDichVuDialog(this, existing);
        if (req is null) return;
        try { if (existing is null) await _service.CreateDichVuAsync(req); else await _service.UpdateDichVuAsync(existing.MaDichVu, req); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task RegisterDkAsync()
    {
        if (_cboHd.SelectedItem is not RentalDialogs.ComboItem<int> hd || _cboDv.SelectedItem is not RentalDialogs.ComboItem<int> dv) return;
        try { await _service.RegisterServiceAsync(new DangKyDichVuRequest(hd.Value, dv.Value, DateTime.Today.ToString("yyyy-MM-dd"), null, (int)_numQty.Value)); await LoadDkAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task CancelDkAsync()
    {
        DangKyDichVuDto? sel = _dkGrid.GetSelectedOriginal();
        if (sel is null) return;
        try { await _service.CancelServiceAsync(sel.MaDangKy); await LoadDkAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
