using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Charts;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Themes;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Dashboard tổng quan MIS Sân Thể Thao: 12 KPI thực tế từ dữ liệu đang chạy + 4 biểu đồ GDI+ + Hóa đơn quá hạn.
/// </summary>
public sealed class DashboardControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly Label _vCumSan = new();
    private readonly Label _vTongSan = new();
    private readonly Label _vSanTrong = new();
    private readonly Label _vSanDangDung = new();
    private readonly Label _vSanBaoTri = new();
    private readonly Label _vDatHomNay = new();
    private readonly Label _vKhachHang = new();
    private readonly Label _vDungCuThue = new();
    private readonly Label _vDoanhThuHomNay = new();
    private readonly Label _vDoanhThuThang = new();
    private readonly Label _vCongNo = new();
    private readonly Label _vTyLeSuDung = new();

    private readonly ChartCanvasPanel _chartRev12 = new("Doanh thu 12 tháng (VND)", ChartKind.Bar);
    private readonly ChartCanvasPanel _chartType = new("Doanh thu theo loại sân", ChartKind.Pie);
    private readonly ChartCanvasPanel _chartUtil = new("Trạng thái sử dụng sân", ChartKind.Pie);
    private readonly ChartCanvasPanel _chartEquip = new("Top dụng cụ được thuê", ChartKind.Bar);
    private readonly DataGridView _gridDebt = UiTheme.CreateGrid();

    public DashboardControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var kpiGrid = new TableLayoutPanel
        {
            Dock = DockStyle.Top,
            Height = 152,
            ColumnCount = 6,
            RowCount = 2,
            Margin = new Padding(0, 0, 0, 8)
        };
        for (int i = 0; i < 6; i++) kpiGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 16.66f));
        kpiGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        kpiGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));

        AddKpiCard(kpiGrid, 0, 0, "Tổng cụm sân", _vCumSan, ThemeManager.Primary);
        AddKpiCard(kpiGrid, 1, 0, "Tổng số sân", _vTongSan, ThemeManager.Primary);
        AddKpiCard(kpiGrid, 2, 0, "Sân đang trống", _vSanTrong, UiTheme.Success);
        AddKpiCard(kpiGrid, 3, 0, "Sân đang dùng", _vSanDangDung, ThemeManager.Secondary);
        AddKpiCard(kpiGrid, 4, 0, "Sân bảo trì", _vSanBaoTri, UiTheme.Warning);
        AddKpiCard(kpiGrid, 5, 0, "Lượt đặt hôm nay", _vDatHomNay, ThemeManager.Accent);
        AddKpiCard(kpiGrid, 0, 1, "Khách hàng", _vKhachHang, ThemeManager.Primary);
        AddKpiCard(kpiGrid, 1, 1, "Dụng cụ đang thuê", _vDungCuThue, ThemeManager.Secondary);
        AddKpiCard(kpiGrid, 2, 1, "Doanh thu hôm nay", _vDoanhThuHomNay, UiTheme.Success);
        AddKpiCard(kpiGrid, 3, 1, "Doanh thu tháng", _vDoanhThuThang, ThemeManager.Primary);
        AddKpiCard(kpiGrid, 4, 1, "Tổng công nợ", _vCongNo, UiTheme.Danger);
        AddKpiCard(kpiGrid, 5, 1, "Tỷ lệ sử dụng sân", _vTyLeSuDung, ThemeManager.Accent);

        var chartsGrid = new TableLayoutPanel
        {
            Dock = DockStyle.Fill,
            ColumnCount = 2,
            RowCount = 2
        };
        chartsGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50f));
        chartsGrid.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50f));
        chartsGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        chartsGrid.RowStyles.Add(new RowStyle(SizeType.Percent, 50f));
        chartsGrid.Controls.Add(_chartRev12, 0, 0);
        chartsGrid.Controls.Add(_chartType, 1, 0);
        chartsGrid.Controls.Add(_chartUtil, 0, 1);
        chartsGrid.Controls.Add(_chartEquip, 1, 1);

        var debtBox = new GroupBox { Text = "Hóa đơn còn công nợ cần theo dõi", Dock = DockStyle.Bottom, Height = 165, Padding = new Padding(6) };
        debtBox.Controls.Add(_gridDebt);

        Controls.Add(chartsGrid);
        Controls.Add(debtBox);
        Controls.Add(kpiGrid);
    }

    private static void AddKpiCard(TableLayoutPanel parent, int col, int row, string title, Label valueLabel, Color accent)
    {
        var card = new Panel { Dock = DockStyle.Fill, Margin = new Padding(3), Padding = new Padding(8, 6, 8, 6), BorderStyle = BorderStyle.FixedSingle };
        var bar = new Panel { Dock = DockStyle.Left, Width = 4, BackColor = accent, Tag = "KEEP_COLOR" };
        var lblTitle = new Label { Text = title, Dock = DockStyle.Top, Height = 18, Font = new Font("Segoe UI", 8.2f) };
        valueLabel.Dock = DockStyle.Fill;
        valueLabel.Font = new Font("Segoe UI", 12.5f, FontStyle.Bold);
        valueLabel.ForeColor = accent;
        valueLabel.Text = "0";
        valueLabel.Tag = "KEEP_COLOR";
        card.Controls.Add(valueLabel);
        card.Controls.Add(lblTitle);
        card.Controls.Add(bar);
        parent.Controls.Add(card, col, row);
    }

    public async Task RefreshDataAsync()
    {
        string today = DateTime.Today.ToString("yyyy-MM-dd");
        var (kpi, rev12, revType, topEquip) = await _service.ComputeDashboardAsync(DateTime.Today.Year, today, _session.IsStaff);

        _vCumSan.Text = kpi.TongCumSan.ToString("N0");
        _vTongSan.Text = kpi.TongSan.ToString("N0");
        _vSanTrong.Text = kpi.SanTrong.ToString("N0");
        _vSanDangDung.Text = kpi.SanDangSuDung.ToString("N0");
        _vSanBaoTri.Text = kpi.SanBaoTri.ToString("N0");
        _vDatHomNay.Text = kpi.LuotDatHomNay.ToString("N0");
        _vKhachHang.Text = kpi.SoKhachHang.ToString("N0");
        _vDungCuThue.Text = kpi.DungCuDangThue.ToString("N0");
        _vDoanhThuHomNay.Text = FormatHelper.Vnd(kpi.DoanhThuHomNay);
        _vDoanhThuThang.Text = FormatHelper.Vnd(kpi.DoanhThuThang);
        _vCongNo.Text = FormatHelper.Vnd(kpi.CongNo);
        _vTyLeSuDung.Text = $"{kpi.TyLeSuDung:F1}%";

        _chartRev12.SetData("Doanh thu 12 tháng", ChartKind.Bar,
            rev12.OrderBy(kv => kv.Key).Select(kv => ($"T{kv.Key}", (double)kv.Value, ThemeManager.Primary)).ToList());

        Color[] palette = [ThemeManager.Primary, ThemeManager.Secondary, ThemeManager.Accent, UiTheme.Warning];
        _chartType.SetData("Doanh thu theo loại sân", ChartKind.Pie,
            revType.Select((kv, idx) => (kv.Key, (double)kv.Value, palette[idx % palette.Length])).ToList());

        _chartUtil.SetData("Tình trạng sân hôm nay", ChartKind.Pie,
        [
            ("Sẵn sàng", kpi.SanTrong, UiTheme.Success),
            ("Đang sử dụng", kpi.SanDangSuDung, ThemeManager.Secondary),
            ("Bảo trì", kpi.SanBaoTri, UiTheme.Warning)
        ]);

        _chartEquip.SetData("Top 5 dụng cụ được thuê nhiều", ChartKind.Bar,
            topEquip.OrderByDescending(kv => kv.Value).Take(5).Select((kv, idx) => (kv.Key, (double)kv.Value, palette[idx % palette.Length])).ToList());

        List<HoaDonDto> invs = await _service.ListHoaDonAsync();
        _gridDebt.DataSource = invs.Where(h => h.ConNo > 0).OrderByDescending(h => h.ConNo).Take(25).Select(h => new
        {
            h.MaHoaDon,
            h.MaPhieuDat,
            h.TenKhachHang,
            HanTT = h.HanThanhToan ?? "-",
            TongTien = FormatHelper.Vnd(h.TongTien),
            ConNo = FormatHelper.Vnd(h.ConNo),
            h.TrangThai
        }).ToList();
    }
}
