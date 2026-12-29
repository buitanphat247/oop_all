using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Charts;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Themes;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Dashboard tổng quan RentalMIS: 12 thẻ KPI + 4 biểu đồ GDI+ + Bảng công nợ.
/// </summary>
public sealed class DashboardControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly AuthSessionService _session;

    private readonly Label _vKhu = new();
    private readonly Label _vPhong = new();
    private readonly Label _vTrong = new();
    private readonly Label _vDangThue = new();
    private readonly Label _vBaoTri = new();
    private readonly Label _vLapDay = new();
    private readonly Label _vCuDan = new();
    private readonly Label _vSapHetHan = new();
    private readonly Label _vHdNo = new();
    private readonly Label _vDoanhThu = new();
    private readonly Label _vCongNo = new();
    private readonly Label _vSuCo = new();

    private readonly ChartCanvasPanel _chartRev12 = new("Doanh thu 12 tháng (VND)", ChartKind.Bar);
    private readonly ChartCanvasPanel _chartOcc = new("Tỷ lệ lấp đầy phòng", ChartKind.Pie);
    private readonly ChartCanvasPanel _chartDebt12 = new("Công nợ theo tháng", ChartKind.Line);
    private readonly ChartCanvasPanel _chartKhuRev = new("Doanh thu theo Khu trọ", ChartKind.Bar);

    public DashboardControl(RentalAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var kpiGrid = new TableLayoutPanel { Dock = DockStyle.Top, Height = 152, ColumnCount = 6, RowCount = 2 };
        for (int i = 0; i < 6; i++) kpiGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 16.66f));
        kpiGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        kpiGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));

        AddCard(kpiGrid, 0, 0, "Tổng khu trọ", _vKhu, ThemeManager.Primary);
        AddCard(kpiGrid, 1, 0, "Tổng số phòng", _vPhong, ThemeManager.Primary);
        AddCard(kpiGrid, 2, 0, "Phòng trống", _vTrong, UiTheme.Success);
        AddCard(kpiGrid, 3, 0, "Phòng đang thuê", _vDangThue, ThemeManager.Secondary);
        AddCard(kpiGrid, 4, 0, "Phòng bảo trì", _vBaoTri, UiTheme.Warning);
        AddCard(kpiGrid, 5, 0, "Tỷ lệ lấp đầy", _vLapDay, ThemeManager.Accent);
        AddCard(kpiGrid, 0, 1, "Tổng cư dân", _vCuDan, ThemeManager.Primary);
        AddCard(kpiGrid, 1, 1, "HĐ sắp hết hạn", _vSapHetHan, UiTheme.Warning);
        AddCard(kpiGrid, 2, 1, "HĐ chưa thanh toán", _vHdNo, UiTheme.Danger);
        AddCard(kpiGrid, 3, 1, "Tổng doanh thu", _vDoanhThu, UiTheme.Success);
        AddCard(kpiGrid, 4, 1, "Tổng công nợ", _vCongNo, UiTheme.Danger);
        AddCard(kpiGrid, 5, 1, "Sự cố chưa xử lý", _vSuCo, UiTheme.Warning);

        var chartsGrid = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, RowCount = 2 };
        chartsGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50f));
        chartsGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50f));
        chartsGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        chartsGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        chartsGrid.Controls.Add(_chartRev12, 0, 0);
        chartsGrid.Controls.Add(_chartOcc, 1, 0);
        chartsGrid.Controls.Add(_chartDebt12, 0, 1);
        chartsGrid.Controls.Add(_chartKhuRev, 1, 1);

        Controls.Add(chartsGrid);
        Controls.Add(kpiGrid);
    }

    private static void AddCard(TableLayoutPanel parent, int col, int row, string title, Label valLbl, Color accent)
    {
        var card = new Panel { Dock = DockStyle.Fill, Margin = new Padding(3), Padding = new Padding(8, 6, 8, 6), BorderStyle = BorderStyle.FixedSingle };
        var bar = new Panel { Dock = DockStyle.Left, Width = 4, BackColor = accent, Tag = "KEEP_COLOR" };
        var lblTitle = new Label { Text = title, Dock = DockStyle.Top, Height = 18, Font = new Font("Segoe UI", 8.2f) };
        valLbl.Dock = DockStyle.Fill;
        valLbl.Font = new Font("Segoe UI", 12.5f, FontStyle.Bold);
        valLbl.ForeColor = accent;
        valLbl.Text = "0";
        valLbl.Tag = "KEEP_COLOR";
        card.Controls.Add(valLbl);
        card.Controls.Add(lblTitle);
        card.Controls.Add(bar);
        parent.Controls.Add(card, col, row);
    }

    public async Task RefreshDataAsync()
    {
        var (kpi, rev12, debt12, revKhu) = await _service.ComputeDashboardAsync(DateTime.Today.Year, _session.IsStaff);
        _vKhu.Text = kpi.TongKhuTro.ToString("N0");
        _vPhong.Text = kpi.TongPhong.ToString("N0");
        _vTrong.Text = kpi.PhongTrong.ToString("N0");
        _vDangThue.Text = kpi.PhongDangThue.ToString("N0");
        _vBaoTri.Text = kpi.PhongBaoTri.ToString("N0");
        _vLapDay.Text = $"{kpi.TyLeLapDay:F1}%";
        _vCuDan.Text = _session.IsStaff ? kpi.TongCuDan.ToString("N0") : "Cá nhân";
        _vSapHetHan.Text = kpi.HopDongSapHetHan.ToString("N0");
        _vHdNo.Text = kpi.HoaDonChuaTT.ToString("N0");
        _vDoanhThu.Text = FormatHelper.Vnd(kpi.TongDoanhThu);
        _vCongNo.Text = FormatHelper.Vnd(kpi.TongCongNo);
        _vSuCo.Text = kpi.SuCoChuaXuLy.ToString("N0");

        _chartRev12.SetData("Doanh thu thực thu 12 tháng", ChartKind.Bar, rev12.OrderBy(kv => kv.Key).Select(kv => ($"T{kv.Key}", (double)kv.Value, ThemeManager.Primary)).ToList());
        _chartOcc.SetData("Tỷ lệ lấp đầy phòng", ChartKind.Pie, [("Đang thuê", kpi.PhongDangThue, ThemeManager.Primary), ("Trống", kpi.PhongTrong, UiTheme.Success), ("Bảo trì", kpi.PhongBaoTri, UiTheme.Warning)]);
        _chartDebt12.SetData("Công nợ phát sinh theo tháng", ChartKind.Line, debt12.OrderBy(kv => kv.Key).Select(kv => ($"T{kv.Key}", (double)kv.Value, UiTheme.Danger)).ToList());
        _chartKhuRev.SetData("Doanh thu theo Khu trọ", ChartKind.Bar, revKhu.Select(kv => (kv.Key, (double)kv.Value, ThemeManager.Secondary)).ToList());
    }
}
