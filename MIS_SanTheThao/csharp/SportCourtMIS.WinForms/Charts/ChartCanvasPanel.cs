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
/// Biểu đồ GDI+ tích hợp trực tiếp cho WinForms (Cột bo góc / Đường cong mềm / Donut) kèm animation 60fps.
/// </summary>
public sealed class ChartCanvasPanel : UserControl
{
    private string _title;
    private ChartKind _kind;
    private List<(string Label, double Value, Color Color)> _series = [];
    private readonly System.Windows.Forms.Timer _animTimer;
    private double _animProgress = 1.0;
    private long _animStartMs;
    private const double AnimDurationMs = 460.0;

    public ChartCanvasPanel(string title, ChartKind kind)
    {
        _title = title;
        _kind = kind;
        DoubleBuffered = true;
        Dock = DockStyle.Fill;
        MinimumSize = new Size(260, 200);
        BackColor = ThemeManager.SurfaceBg;

        _animTimer = new System.Windows.Forms.Timer { Interval = 16 };
        _animTimer.Tick += (_, _) =>
        {
            double elapsed = (DateTime.UtcNow.Ticks - _animStartMs) / (double)TimeSpan.TicksPerMillisecond;
            double raw = Math.Clamp(elapsed / AnimDurationMs, 0.0, 1.0);
            _animProgress = 1.0 - Math.Pow(1.0 - raw, 3);
            if (raw >= 1.0)
            {
                _animProgress = 1.0;
                _animTimer.Stop();
            }
            Invalidate();
        };
    }

    public void SetData(string title, ChartKind kind, List<(string Label, double Value, Color Color)> items)
    {
        _title = title;
        _kind = kind;
        _series = items ?? [];
        BackColor = ThemeManager.SurfaceBg;
        _animProgress = 0.02;
        _animStartMs = DateTime.UtcNow.Ticks;
        _animTimer.Stop();
        _animTimer.Start();
        Invalidate();
    }

    protected override void Dispose(bool disposing)
    {
        if (disposing)
        {
            _animTimer.Stop();
            _animTimer.Dispose();
        }
        base.Dispose(disposing);
    }

    protected override void OnPaint(PaintEventArgs e)
    {
        base.OnPaint(e);
        Graphics g = e.Graphics;
        g.SmoothingMode = SmoothingMode.AntiAlias;
        g.Clear(ThemeManager.SurfaceBg);

        using var borderPen = new Pen(Color.FromArgb(226, 232, 240), 1);
        g.DrawRectangle(borderPen, 0, 0, Width - 1, Height - 1);

        using var titleFont = new Font("Segoe UI", 10.5f, FontStyle.Bold);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);
        g.DrawString(_title, titleFont, textBrush, 14, 10);

        if (_series.Count == 0 || _series.All(s => s.Value <= 0))
        {
            using var mutedBrush = new SolidBrush(ThemeManager.MutedColor);
            g.DrawString("Chưa có số liệu biểu đồ.", new Font("Segoe UI", 9f), mutedBrush, 14, Height / 2f - 10);
            return;
        }

        var plot = new Rectangle(52, 42, Math.Max(60, Width - 74), Math.Max(60, Height - 80));
        if (_kind == ChartKind.Pie)
        {
            DrawDonut(g, plot);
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

    private static void DrawHorizontalGrid(Graphics g, Rectangle plot, double maxVal)
    {
        using var gridPen = new Pen(Color.FromArgb(241, 245, 249), 1) { DashStyle = DashStyle.Dash };
        using var axisPen = new Pen(Color.FromArgb(203, 213, 225), 1);
        using var tickFont = new Font("Segoe UI", 7.5f);
        using var mutedBrush = new SolidBrush(ThemeManager.MutedColor);

        const int steps = 4;
        for (int i = 0; i <= steps; i++)
        {
            float y = plot.Bottom - (plot.Height * i / (float)steps);
            g.DrawLine(i == 0 ? axisPen : gridPen, plot.Left, y, plot.Right, y);
            double v = maxVal * i / steps;
            string txt = v >= 1_000_000 ? $"{v / 1_000_000:0.#}M" : (v >= 1_000 ? $"{v / 1_000:0.#}K" : $"{v:0}");
            g.DrawString(txt, tickFont, mutedBrush, 6, y - 7);
        }
    }

    private void DrawBars(Graphics g, Rectangle plot)
    {
        double max = Math.Max(1.0, _series.Max(s => s.Value));
        DrawHorizontalGrid(g, plot, max);

        int n = _series.Count;
        float slotW = plot.Width / (float)n;
        float barW = Math.Clamp(slotW * 0.54f, 10f, 44f);
        using var labelFont = new Font("Segoe UI", 7.8f);
        using var textBrush = new SolidBrush(ThemeManager.MutedColor);

        for (int i = 0; i < n; i++)
        {
            float targetH = (float)(_series[i].Value / max * (plot.Height - 8));
            float h = Math.Max(2f, targetH * (float)_animProgress);
            float x = plot.Left + i * slotW + (slotW - barW) / 2f;
            float y = plot.Bottom - h;

            Color baseCol = _series[i].Color;
            Color lightCol = ControlPaint.Light(baseCol, 0.25f);
            using var grad = new LinearGradientBrush(
                new RectangleF(x, y, barW, Math.Max(2f, h)),
                lightCol,
                baseCol,
                LinearGradientMode.Vertical);

            using var path = CreateTopRoundedRect(x, y, barW, h, Math.Min(6f, barW / 3f));
            g.FillPath(grad, path);

            string lbl = _series[i].Label.Length > 10 ? _series[i].Label[..9] + "…" : _series[i].Label;
            SizeF sz = g.MeasureString(lbl, labelFont);
            g.DrawString(lbl, labelFont, textBrush, x + (barW - sz.Width) / 2f, plot.Bottom + 5);
        }
    }

    private void DrawLine(Graphics g, Rectangle plot)
    {
        double max = Math.Max(1.0, _series.Max(s => s.Value));
        DrawHorizontalGrid(g, plot, max);

        int n = _series.Count;
        var pts = new PointF[n];
        for (int i = 0; i < n; i++)
        {
            float x = n == 1 ? plot.Left + plot.Width / 2f : plot.Left + i * (plot.Width - 10f) / (n - 1);
            float targetOffset = (float)(_series[i].Value / max * (plot.Height - 10));
            float y = plot.Bottom - targetOffset * (float)_animProgress;
            pts[i] = new PointF(x, y);
        }

        if (pts.Length > 1)
        {
            using var areaPath = new GraphicsPath();
            areaPath.AddCurve(pts, 0.36f);
            areaPath.AddLine(pts[^1].X, plot.Bottom, pts[0].X, plot.Bottom);
            areaPath.CloseFigure();
            using var areaBrush = new LinearGradientBrush(
                plot,
                Color.FromArgb(65, ThemeManager.Secondary),
                Color.FromArgb(6, ThemeManager.Secondary),
                LinearGradientMode.Vertical);
            g.FillPath(areaBrush, areaPath);

            using var linePen = new Pen(ThemeManager.Primary, 2.6f) { LineJoin = LineJoin.Round };
            g.DrawCurve(linePen, pts, 0.36f);
        }

        using var dotFill = new SolidBrush(Color.White);
        using var dotRing = new Pen(ThemeManager.Primary, 2.2f);
        using var labelFont = new Font("Segoe UI", 7.8f);
        using var textBrush = new SolidBrush(ThemeManager.MutedColor);
        for (int i = 0; i < n; i++)
        {
            g.FillEllipse(dotFill, pts[i].X - 4f, pts[i].Y - 4f, 8, 8);
            g.DrawEllipse(dotRing, pts[i].X - 4f, pts[i].Y - 4f, 8, 8);
            g.DrawString(_series[i].Label, labelFont, textBrush, pts[i].X - 10, plot.Bottom + 5);
        }
    }

    private void DrawDonut(Graphics g, Rectangle plot)
    {
        double total = _series.Sum(s => Math.Max(0, s.Value));
        if (total <= 0) return;

        int d = Math.Min(plot.Width / 2, plot.Height);
        var pieRect = new Rectangle(plot.Left - 14, plot.Top + 4, Math.Max(60, d - 6), Math.Max(60, d - 6));
        float start = -90f;
        float maxSweep = 360f * (float)_animProgress;
        using var labelFont = new Font("Segoe UI", 8.5f);
        using var textBrush = new SolidBrush(ThemeManager.TextColor);

        for (int i = 0; i < _series.Count; i++)
        {
            float sweep = (float)(_series[i].Value / total * maxSweep);
            using var brush = new SolidBrush(_series[i].Color);
            if (sweep > 0.2f) g.FillPie(brush, pieRect, start, sweep);
            start += sweep;

            int lx = pieRect.Right + 20;
            int ly = pieRect.Top + 10 + i * 24;
            g.FillEllipse(brush, lx, ly + 3, 11, 11);
            double pct = _series[i].Value * 100.0 / total;
            g.DrawString($"{_series[i].Label} ({pct:N1}%)", labelFont, textBrush, lx + 18, ly);
        }

        // Inner donut hole
        int hole = (int)(pieRect.Width * 0.54f);
        int hx = pieRect.Left + (pieRect.Width - hole) / 2;
        int hy = pieRect.Top + (pieRect.Height - hole) / 2;
        using var holeBrush = new SolidBrush(ThemeManager.SurfaceBg);
        g.FillEllipse(holeBrush, hx, hy, hole, hole);
    }

    private static GraphicsPath CreateTopRoundedRect(float x, float y, float w, float h, float r)
    {
        var path = new GraphicsPath();
        if (h <= r * 2)
        {
            path.AddRectangle(new RectangleF(x, y, w, h));
            return path;
        }
        float d = r * 2;
        path.AddArc(x, y, d, d, 180, 90);
        path.AddArc(x + w - d, y, d, d, 270, 90);
        path.AddLine(x + w, y + h, x, y + h);
        path.CloseFigure();
        return path;
    }
}
