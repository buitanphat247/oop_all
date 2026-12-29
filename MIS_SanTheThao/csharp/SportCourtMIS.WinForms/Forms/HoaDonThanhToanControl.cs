using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Hóa đơn, Chi tiết hóa đơn và Thanh toán nhiều đợt / Theo dõi công nợ.
/// </summary>
public sealed class HoaDonThanhToanControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<HoaDonDto> _grid = new("hoa_don_thanh_toan");
    private readonly NumericUpDown _numPay = new() { Maximum = 50_000_000, Increment = 50_000, Value = 100_000, Width = 120 };
    private readonly ComboBox _cboMethod = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 130 };

    public HoaDonThanhToanControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        _grid.Configure(
            (h, kw) => h.MaPhieuDat.Contains(kw, StringComparison.OrdinalIgnoreCase) || h.TenKhachHang.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (h, opt) => h.TrangThai == opt || (opt == "Còn nợ" && h.ConNo > 0),
            h => new { h.MaHoaDon, h.MaPhieuDat, h.TenKhachHang, HanTT = h.HanThanhToan ?? "-", TongTien = FormatHelper.Vnd(h.TongTien), DaThu = FormatHelper.Vnd(h.DaThu), ConNo = FormatHelper.Vnd(h.ConNo), h.TrangThai },
            "ChuaThanhToan", "ThanhToanMotPhan", "DaThanhToan", "Còn nợ");

        Button btnDetail = UiTheme.CreateSecondaryButton("Xem chi tiết hóa đơn", 150);
        btnDetail.Click += (_, _) =>
        {
            HoaDonDto? sel = _grid.GetSelectedOriginal();
            if (sel is null) UiTheme.ShowInfo("Vui lòng chọn 1 hóa đơn.");
            else SportDialogs.ShowInvoiceDetailDialog(this, sel);
        };
        _grid.Toolbar.Controls.Add(btnDetail);

        if (_session.IsStaff)
        {
            _cboMethod.Items.AddRange(["ChuyenKhoan", "TienMat", "The"]);
            _cboMethod.SelectedIndex = 0;
            Button btnPay = UiTheme.CreatePrimaryButton("Ghi nhận thanh toán", 148);
            btnPay.Click += async (_, _) => await PaySelectedAsync();
            _grid.Toolbar.Controls.AddRange([new Label { Text = "Số tiền:", AutoSize = true, Margin = new Padding(8, 7, 2, 0) }, _numPay, _cboMethod, btnPay]);
        }

        Controls.Add(_grid);
    }

    public async Task RefreshDataAsync()
    {
        _grid.SetData(await _service.ListHoaDonAsync());
    }

    private async Task PaySelectedAsync()
    {
        HoaDonDto? sel = _grid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn hóa đơn cần thanh toán."); return; }
        try
        {
            await _service.RecordPaymentAsync(sel.MaHoaDon, new ThanhToanRequest(_numPay.Value, _cboMethod.Text, "Thanh toán từ WinForms"));
            await RefreshDataAsync();
            UiTheme.ShowInfo($"Đã ghi nhận thanh toán cho HĐ #{sel.MaHoaDon}.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
