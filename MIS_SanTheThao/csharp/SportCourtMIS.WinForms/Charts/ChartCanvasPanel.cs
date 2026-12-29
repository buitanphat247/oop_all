using System.Drawing;
using System.Drawing.Drawing2D;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Themes;

namespace SportCourtMIS.WinForms.Charts;

public enum ChartKind
{
    Bar,
    Line,
    Pie
}

/// <summary>
/// Biểu đồ GDI+ tích hợp trực tiếp cho WinForms (Cột / Đường / Tròn) không cần thư viện ngoài.
/// </summary>
public sealed class ChartCanvasPanel : UserControl
{
    private string _title = "Biểu đồ";
    private ChartKind _kind = ChartKind.Bar;
    private List<(string Label, double Value, Color Color)> _series = [];

    public ChartCanvasPanel(string title, ChartKind kind)
    {
        _title = title;
        _kind = kind;
        DoubleBuffered = true;
        Dock = DockStyle.Fill;
        MinimumSize = new Size(260, 190);
        BackColor = ThemeManager.SurfaceBg;
    }

    public void SetData(string title, ChartKind kind, List<(string Label, double Value, Color Color)> items)
    {
        _title = title;
        _kind = kind;
        _series = items ?? [];
        BackColor = ThemeManager.SurfaceBg;
        Invalidate();
    }

    protected override void OnPaint(PaintEventArgs e)
    {
        base.OnPaint(e);
        Graphics g = e.Graphics;
        g.SmoothingMode = SmoothingMode.AntiAlias;
        g.Clear(ThemeManager.SurfaceBg);

        using var borderPen = new Pen(ThemeManager.BorderColor, 1);
        g.DrawRectangle(borderPen, 0, 0, Width - 1, Height - 1);

        using var titleFont = new Font("Segoe UI", 10f, FontStyle.Bold);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);
        g.DrawString(_title, titleFont, textBrush, 12, 8);

        if (_series.Count == 0 || _series.All(s => s.Value <= 0))
        {
            using var mutedBrush = new SolidBrush(ThemeManager.MutedColor);
            g.DrawString("Chưa có số liệu biểu đồ.", new Font("Segoe UI", 9f), mutedBrush, 14, Height / 2f - 10);
            return;
        }

        var plot = new Rectangle(48, 36, Math.Max(60, Width - 68), Math.Max(60, Height - 72));
        if (_kind == ChartKind.Pie)
        {
            DrawPie(g, plot);
        }
        else if (_kind == ChartKind.Line)
        {
            DrawLine(g, plot);
        }
        else
        {
            DrawBars(g, plot);
        }
    }

    private void DrawBars(Graphics g, Rectangle plot)
    {
        double max = Math.Max(1.0, _series.Max(s => s.Value));
        using var axisPen = new Pen(ThemeManager.BorderColor, 1);
        g.DrawLine(axisPen, plot.Left, plot.Bottom, plot.Right, plot.Bottom);
        g.DrawLine(axisPen, plot.Left, plot.Top, plot.Left, plot.Bottom);

        int n = _series.Count;
        float slotW = plot.Width / (float)n;
        float barW = Math.Max(8f, slotW * 0.62f);
        using var labelFont = new Font("Segoe UI", 7.8f);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);

        for (int i = 0; i < n; i++)
        {
            float h = (float)(_series[i].Value / max * (plot.Height - 10));
            float x = plot.Left + i * slotW + (slotW - barW) / 2f;
            float y = plot.Bottom - h;
            using var barBrush = new SolidBrush(_series[i].Color);
            g.FillRectangle(barBrush, x, y, barW, h);

            string lbl = _series[i].Label.Length > 10 ? _series[i].Label[..9] + "…" : _series[i].Label;
            g.DrawString(lbl, labelFont, textBrush, x, plot.Bottom + 4);
        }
    }

    private void DrawLine(Graphics g, Rectangle plot)
    {
        double max = Math.Max(1.0, _series.Max(s => s.Value));
        using var axisPen = new Pen(ThemeManager.BorderColor, 1);
        g.DrawLine(axisPen, plot.Left, plot.Bottom, plot.Right, plot.Bottom);
        g.DrawLine(axisPen, plot.Left, plot.Top, plot.Left, plot.Bottom);

        int n = _series.Count;
        var pts = new PointF[n];
        for (int i = 0; i < n; i++)
        {
            float x = n == 1 ? plot.Left + plot.Width / 2f : plot.Left + i * (plot.Width - 10f) / (n - 1);
            float y = plot.Bottom - (float)(_series[i].Value / max * (plot.Height - 12));
            pts[i] = new PointF(x, y);
        }
        using var linePen = new Pen(ThemeManager.Secondary, 2.5f);
        if (pts.Length > 1) g.DrawLines(linePen, pts);

        using var dotBrush = new SolidBrush(ThemeManager.Primary);
        using var labelFont = new Font("Segoe UI", 7.8f);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);
        for (int i = 0; i < n; i++)
        {
            g.FillEllipse(dotBrush, pts[i].X - 3.5f, pts[i].Y - 3.5f, 7, 7);
            g.DrawString(_series[i].Label, labelFont, textBrush, pts[i].X - 8, plot.Bottom + 4);
        }
    }

    private void DrawPie(Graphics g, Rectangle plot)
    {
        double total = _series.Sum(s => Math.Max(0, s.Value));
        if (total <= 0) return;

        int d = Math.Min(plot.Width / 2, plot.Height);
        var pieRect = new Rectangle(plot.Left - 20, plot.Top, Math.Max(50, d), Math.Max(50, d));
        float start = 0f;
        using var labelFont = new Font("Segoe UI", 8.5f);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);

        for (int i = 0; i < _series.Count; i++)
        {
            float sweep = (float)(_series[i].Value / total * 360.0);
            using var brush = new SolidBrush(_series[i].Color);
            g.FillPie(brush, pieRect, start, sweep);
            start += sweep;

            int lx = pieRect.Right + 16;
            int ly = pieRect.Top + i * 22;
            g.FillRectangle(brush, lx, ly + 3, 12, 12);
            double pct = _series[i].Value * 100.0 / total;
            g.DrawString($"{_series[i].Label} ({pct:N1}%)", labelFont, textBrush, lx + 18, ly);
        }
    }
}
