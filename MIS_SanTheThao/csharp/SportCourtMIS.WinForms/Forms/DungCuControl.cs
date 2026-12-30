using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Kho dụng cụ + Cho thuê theo phiếu đặt + Trả dụng cụ / Xử lý hư hỏng bồi thường.
/// </summary>
public sealed class DungCuControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<DungCuDto> _khoGrid = new("kho_dung_cu");
    private readonly PaginatedGridPanel<ThueDungCuDto> _thueGrid = new("thue_dung_cu");
    private readonly ComboBox _cboBooking = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 230 };
    private readonly NumericUpDown _numSoLuong = new() { Minimum = 1, Maximum = 50, Value = 2, Width = 70 };
    private List<CumSanDto> _cums = [];

    public DungCuControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Kho dụng cụ & Thuê
        var tpKho = new TabPage("Kho dụng cụ & Cho thuê");
        _khoGrid.Configure(
            (d, kw) => d.TenDungCu.Contains(kw, StringComparison.OrdinalIgnoreCase) || d.TenCum.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (d, opt) => d.LoaiDungCu == opt || (opt == "Còn hàng" && d.SoLuongKhaDung > 0),
            d => new { d.MaDungCu, d.TenCum, d.TenDungCu, d.LoaiDungCu, TonKho = $"{d.SoLuongKhaDung}/{d.SoLuongTong}", GiaThue = FormatHelper.Vnd(d.DonGiaThue), BoiThuong = FormatHelper.Vnd(d.GiaBoiThuong), TrangThai = d.TrangThai ? "Sẵn sàng" : "Ngưng" },
            "VotCauLong", "VotPickleball", "Bong", "CauLong", "Còn hàng");

        if (_session.IsStaff)
        {
            Button btnAdd = UiTheme.CreatePrimaryButton("+ Thêm dụng cụ", 122);
            Button btnEdit = UiTheme.CreateSecondaryButton("Sửa", 76);
            Button btnDel = UiTheme.CreateDangerButton("Xóa", 76);
            btnAdd.Click += async (_, _) => await AddEquipAsync();
            btnEdit.Click += async (_, _) => await EditEquipAsync();
            btnDel.Click += async (_, _) => await DeleteEquipAsync();
            _khoGrid.Grid.CellDoubleClick += async (_, e) => { if (e.RowIndex >= 0) await EditEquipAsync(); };
            _khoGrid.Toolbar.Controls.AddRange([btnAdd, btnEdit, btnDel]);
        }
        Button btnRent = UiTheme.CreatePrimaryButton("Thuê theo phiếu đặt", 150);
        btnRent.Click += async (_, _) => await RentSelectedAsync();
        _khoGrid.Toolbar.Controls.AddRange([new Label { Text = "Phiếu đặt:", AutoSize = true, Margin = new Padding(8, 7, 2, 0) }, _cboBooking, new Label { Text = "SL:", AutoSize = true, Margin = new Padding(6, 7, 2, 0) }, _numSoLuong, btnRent]);
        tpKho.Controls.Add(_khoGrid);

        // Tab 2: Theo dõi Thuê / Trả / Hư hỏng
        var tpThue = new TabPage("Theo dõi trả & Hư hỏng dụng cụ");
        _thueGrid.Configure(
            (r, kw) => r.TenDungCu.Contains(kw, StringComparison.OrdinalIgnoreCase) || r.MaPhieuDat.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (r, opt) => r.TrangThai == opt,
            r => new { r.MaThue, r.MaPhieuDat, r.TenDungCu, r.SoLuong, DonGia = FormatHelper.Vnd(r.DonGiaApDung), r.TrangThai, r.GhiChu },
            "DangThue", "DaTra", "HuHong");

        if (_session.IsStaff)
        {
            Button btnReturnOk = UiTheme.CreatePrimaryButton("Xác nhận đã trả tốt", 148);
            Button btnDamaged = UiTheme.CreateDangerButton("Ghi nhận hư hỏng & Bồi thường", 206);
            btnReturnOk.Click += async (_, _) => await ReturnSelectedAsync("DaTra", "Hoàn trả nguyên vẹn");
            btnDamaged.Click += async (_, _) => await ReturnSelectedAsync("HuHong", "Hư hỏng - tính phí bồi thường");
            _thueGrid.Toolbar.Controls.AddRange([btnReturnOk, btnDamaged]);
        }
        tpThue.Controls.Add(_thueGrid);

        tabs.TabPages.AddRange([tpKho, tpThue]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        _cums = await _service.ListCumSanAsync();
        _khoGrid.SetData(await _service.ListDungCuAsync());
        _thueGrid.SetData(await _service.ListThueDungCuAsync());

        List<DatSanDto> activeBookings = (await _service.ListDatSanAsync())
            .Where(b => b.TrangThai is "ChoXacNhan" or "DaXacNhan" or "DangChoi").Take(60).ToList();
        _cboBooking.Items.Clear();
        foreach (DatSanDto b in activeBookings)
            _cboBooking.Items.Add(new SportDialogs.ComboItem<int>(b.MaDatSan, $"{b.MaPhieuDat} - {b.MaSoSan} ({b.TenKhachHang})"));
        if (_cboBooking.Items.Count > 0) _cboBooking.SelectedIndex = 0;
    }

    private async Task AddEquipAsync()
    {
        DungCuRequest? req = SportDialogs.ShowDungCuDialog(this, _cums, null);
        if (req is null) return;
        try { await _service.CreateDungCuAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã thêm dụng cụ."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task EditEquipAsync()
    {
        DungCuDto? sel = _khoGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn dụng cụ."); return; }
        DungCuRequest? req = SportDialogs.ShowDungCuDialog(this, _cums, sel);
        if (req is null) return;
        try { await _service.UpdateDungCuAsync(sel.MaDungCu, req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã cập nhật dụng cụ."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteEquipAsync()
    {
        DungCuDto? sel = _khoGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn dụng cụ."); return; }
        if (!UiTheme.Confirm($"Xác nhận xóa dụng cụ \"{sel.TenDungCu}\"?")) return;
        try { await _service.DeleteDungCuAsync(sel.MaDungCu); await RefreshDataAsync(); UiTheme.ShowInfo("Đã xóa dụng cụ."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task RentSelectedAsync()
    {
        DungCuDto? eq = _khoGrid.GetSelectedOriginal();
        if (eq is null || _cboBooking.SelectedItem is not SportDialogs.ComboItem<int> bk)
        {
            UiTheme.ShowInfo("Vui lòng chọn dụng cụ và phiếu đặt sân.");
            return;
        }
        try
        {
            await _service.RentDungCuAsync(new ThueDungCuRequest(bk.Value, eq.MaDungCu, (int)_numSoLuong.Value, "Thuê từ WinForms"));
            await RefreshDataAsync();
            UiTheme.ShowInfo($"Đã cho thuê {(int)_numSoLuong.Value}x {eq.TenDungCu}.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task ReturnSelectedAsync(string status, string note)
    {
        ThueDungCuDto? rent = _thueGrid.GetSelectedOriginal();
        if (rent is null) { UiTheme.ShowInfo("Vui lòng chọn dòng thuê dụng cụ."); return; }
        try
        {
            await _service.ReturnDungCuAsync(rent.MaThue, new HoanTraDungCuRequest(status, note));
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã cập nhật trạng thái trả dụng cụ.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
