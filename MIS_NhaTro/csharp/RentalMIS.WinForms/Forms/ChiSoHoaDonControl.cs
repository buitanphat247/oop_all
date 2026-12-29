using System.Windows.Forms;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Ghi chỉ số Điện Nước, Hóa đơn hàng loạt, Chi tiết hóa đơn &amp; Thanh toán / Công nợ.
/// </summary>
public sealed class ChiSoHoaDonControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<ChiSoDto> _csGrid = new("chi_so_dien_nuoc");
    private readonly PaginatedGridPanel<HoaDonDto> _hdGrid = new("hoa_don_nha_tro");
    private readonly PaginatedGridPanel<ThanhToanDto> _ttGrid = new("thanh_toan_nha_tro");

    private readonly ComboBox _cboPhong = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 185 };
    private readonly NumericUpDown _numThang = new() { Minimum = 1, Maximum = 12, Value = DateTime.Today.Month, Width = 54 };
    private readonly NumericUpDown _numNam = new() { Minimum = 2020, Maximum = 2035, Value = DateTime.Today.Year, Width = 68 };
    private readonly NumericUpDown _numDienCu = new() { Maximum = 999999, Value = 1200, Width = 78 };
    private readonly NumericUpDown _numDienMoi = new() { Maximum = 999999, Value = 1320, Width = 78 };
    private readonly NumericUpDown _numNuocCu = new() { Maximum = 99999, Value = 120, Width = 68 };
    private readonly NumericUpDown _numNuocMoi = new() { Maximum = 99999, Value = 130, Width = 68 };

    private readonly NumericUpDown _numPay = new() { Maximum = 50_000_000, Increment = 100_000, Value = 1_500_000, Width = 120 };
    private readonly ComboBox _cboMethod = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 125 };

    public ChiSoHoaDonControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        // Tab 1: Hóa đơn & Thanh toán
        var tpHd = new TabPage("Hóa đơn & Công nợ");
        _hdGrid.Configure(
            (h, kw) => h.TenCuDan.Contains(kw, StringComparison.OrdinalIgnoreCase) || h.SoPhong.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (h, opt) => h.TrangThai == opt || (opt == "Còn nợ" && h.ConNo > 0),
            h => new { h.MaHoaDon, h.TenKhu, h.SoPhong, h.TenCuDan, Ky = $"T{h.Thang}/{h.Nam}", TongTien = FormatHelper.Vnd(h.TongTien), DaThu = FormatHelper.Vnd(h.DaThu), ConNo = FormatHelper.Vnd(h.ConNo), h.TrangThai },
            "Nhap", "DaPhatHanh", "Còn nợ");

        Button btnDetail = UiTheme.CreateSecondaryButton("Chi tiết HĐ", 104);
        btnDetail.Click += (_, _) => { HoaDonDto? s = _hdGrid.GetSelectedOriginal(); if (s != null) RentalDialogs.ShowInvoiceDetailDialog(this, s); };
        _hdGrid.Toolbar.Controls.Add(btnDetail);

        if (_session.IsStaff)
        {
            _cboMethod.Items.AddRange(["ChuyenKhoan", "TienMat", "The"]);
            _cboMethod.SelectedIndex = 0;
            Button btnGen = UiTheme.CreatePrimaryButton("Tạo HĐ hàng loạt", 136);
            Button btnPub = UiTheme.CreateSecondaryButton("Phát hành", 92);
            Button btnPay = UiTheme.CreatePrimaryButton("Thu tiền", 88);
            btnGen.Click += async (_, _) => await GenerateBatchAsync();
            btnPub.Click += async (_, _) => await PublishAsync();
            btnPay.Click += async (_, _) => await PayAsync();
            _hdGrid.Toolbar.Controls.AddRange([btnGen, btnPub, new Label { Text = "Thu:", AutoSize = true, Margin = new Padding(6, 7, 2, 0) }, _numPay, _cboMethod, btnPay]);
        }
        tpHd.Controls.Add(_hdGrid);

        // Tab 2: Ghi chỉ số điện nước
        var tpCs = new TabPage("Chỉ số điện nước");
        _csGrid.Configure(
            (c, kw) => c.SoPhong.Contains(kw, StringComparison.OrdinalIgnoreCase) || c.TenKhu.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (c, opt) => c.Nam.ToString() == opt,
            c => new { c.MaChiSo, c.TenKhu, c.SoPhong, Ky = $"{c.Thang}/{c.Nam}", c.DienCu, c.DienMoi, c.SoKwh, c.NuocCu, c.NuocMoi, c.SoKhoiNuoc, c.NguoiGhi },
            "2026", "2025", "2024");
        if (_session.IsStaff)
        {
            Button btnSaveCs = UiTheme.CreatePrimaryButton("Ghi chỉ số", 96);
            btnSaveCs.Click += async (_, _) => await RecordMeterAsync();
            _csGrid.Toolbar.Controls.AddRange([_cboPhong, _numThang, _numNam, new Label { Text = "Đ:", AutoSize = true, Margin = new Padding(4, 7, 2, 0) }, _numDienCu, _numDienMoi, new Label { Text = "N:", AutoSize = true, Margin = new Padding(4, 7, 2, 0) }, _numNuocCu, _numNuocMoi, btnSaveCs]);
        }
        tpCs.Controls.Add(_csGrid);

        // Tab 3: Giao dịch thanh toán
        var tpTt = new TabPage("Lịch sử thanh toán");
        _ttGrid.Configure(
            (t, kw) => t.MaBienLai.Contains(kw, StringComparison.OrdinalIgnoreCase) || t.MaHoaDon.ToString().Contains(kw),
            (t, opt) => t.PhuongThuc == opt,
            t => new { t.MaThanhToan, t.MaHoaDon, t.MaBienLai, SoTien = FormatHelper.Vnd(t.SoTien), t.PhuongThuc, t.NguoiThu, t.GhiChu },
            "ChuyenKhoan", "TienMat", "The");
        tpTt.Controls.Add(_ttGrid);

        tabs.TabPages.AddRange([tpHd, tpCs, tpTt]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        List<PhongDto> rooms = await _service.ListPhongAsync();
        _cboPhong.Items.Clear();
        foreach (PhongDto r in rooms.Take(80)) _cboPhong.Items.Add(new RentalDialogs.ComboItem<int>(r.MaPhong, $"{r.TenKhu} - {r.SoPhong}"));
        if (_cboPhong.Items.Count > 0) _cboPhong.SelectedIndex = 0;

        _hdGrid.SetData(await _service.ListHoaDonAsync());
        _csGrid.SetData(await _service.ListChiSoAsync(0, 0));
        _ttGrid.SetData(await _service.ListThanhToanAsync());
    }

    private async Task RecordMeterAsync()
    {
        if (_cboPhong.SelectedItem is not RentalDialogs.ComboItem<int> p) return;
        try
        {
            await _service.RecordBatchChiSoAsync([new ChiSoRequest(p.Value, (int)_numThang.Value, (int)_numNam.Value, (int)_numDienCu.Value, (int)_numDienMoi.Value, (int)_numNuocCu.Value, (int)_numNuocMoi.Value)]);
            await RefreshDataAsync();
            UiTheme.ShowInfo("Đã ghi chỉ số điện nước.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task GenerateBatchAsync()
    {
        try
        {
            BatchHoaDonResultDto res = await _service.GenerateBatchHoaDonAsync(new GenerateBatchHoaDonRequest(null, DateTime.Today.Month, DateTime.Today.Year, DateTime.Today.AddDays(10).ToString("yyyy-MM-dd")));
            await RefreshDataAsync();
            UiTheme.ShowInfo($"Đã tạo {res.CreatedCount} hóa đơn (bỏ qua {res.SkippedCount}).");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task PublishAsync()
    {
        HoaDonDto? sel = _hdGrid.GetSelectedOriginal();
        if (sel is null) return;
        try { await _service.PhatHanhHoaDonAsync(sel.MaHoaDon); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task PayAsync()
    {
        HoaDonDto? sel = _hdGrid.GetSelectedOriginal();
        if (sel is null) return;
        try { await _service.RecordPaymentAsync(sel.MaHoaDon, new ThanhToanRequest(_numPay.Value, _cboMethod.Text, "Thu từ WinForms")); await RefreshDataAsync(); UiTheme.ShowInfo("Đã ghi nhận thanh toán."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
