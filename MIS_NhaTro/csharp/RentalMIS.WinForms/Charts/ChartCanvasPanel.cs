using System.Drawing;
using System.Drawing.Drawing2D;
using System.Windows.Forms;
using RentalMIS.WinForms.Themes;

namespace RentalMIS.WinForms.Charts;

public enum ChartKind
{
    Bar,
    Line,
    Pie
}

/// <summary>
/// Biểu đồ GDI+ mềm mại có animation xuất hiện 60fps (ease-out cubic) cho RentalMIS WinForms.
/// </summary>
public sealed class ChartCanvasPanel : UserControl
{
    private string _title;
    private ChartKind _kind;
    private List<(string Label, double Value, Color Color)> _series = [];
    private readonly System.Windows.Forms.Timer _animTimer = new() { Interval = 16 };
    private float _progress = 1f;

    public ChartCanvasPanel(string title, ChartKind kind)
    {
        _title = title;
        _kind = kind;
        DoubleBuffered = true;
        Dock = DockStyle.Fill;
        MinimumSize = new Size(260, 190);
        BackColor = ThemeManager.SurfaceBg;
        _animTimer.Tick += (_, _) =>
        {
            _progress = Math.Min(1f, _progress + 0.04f);
            Invalidate();
            if (_progress >= 1f) _animTimer.Stop();
        };
    }

    protected override void Dispose(bool disposing)
    {
        if (disposing) _animTimer.Dispose();
        base.Dispose(disposing);
    }

    public void SetData(string title, ChartKind kind, List<(string Label, double Value, Color Color)> items)
    {
        _title = title;
        _kind = kind;
        _series = items ?? [];
        BackColor = ThemeManager.SurfaceBg;
        _progress = 0f;
        _animTimer.Start();
        Invalidate();
    }

    private static float EaseOutCubic(float t)
    {
        float inv = 1f - t;
        return 1f - inv * inv * inv;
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
        g.DrawString(_title, titleFont, textBrush, 14, 10);

        if (_series.Count == 0 || _series.All(s => s.Value <= 0))
        {
            using var muted = new SolidBrush(ThemeManager.MutedColor);
            g.DrawString("Chưa có số liệu biểu đồ.", new Font("Segoe UI", 9f), muted, 14, Height / 2f - 10);
            return;
        }

        float ease = EaseOutCubic(_progress);
        Rectangle plot = new(48, 38, Math.Max(80, Width - 70), Math.Max(60, Height - 72));
        using var labelFont = new Font("Segoe UI", 8f);
        using var gridPen = new Pen(Color.FromArgb(236, 240, 245), 1) { DashStyle = DashStyle.Dot };

        if (_kind == ChartKind.Pie)
        {
            double total = _series.Sum(x => Math.Max(0, x.Value));
            int size = Math.Min(plot.Height, plot.Width / 2);
            Rectangle pieRect = new(plot.Left + 8, plot.Top + 4, Math.Max(64, size), Math.Max(64, size));
            float start = -90f;
            int ly = plot.Top + 10;
            foreach (var item in _series)
            {
                float sweep = (float)(Math.Max(0, item.Value) / total * 360.0) * ease;
                using var b = new SolidBrush(item.Color);
                if (sweep > 0.2f) g.FillPie(b, pieRect, start, sweep);
                g.FillEllipse(b, pieRect.Right + 16, ly + 3, 9, 9);
                g.DrawString($"{item.Label}: {item.Value:N0}", labelFont, textBrush, pieRect.Right + 30, ly);
                start += sweep;
                ly += 20;
            }
            int hole = (int)(pieRect.Width * 0.56);
            int hx = pieRect.Left + (pieRect.Width - hole) / 2;
            int hy = pieRect.Top + (pieRect.Height - hole) / 2;
            using var holeBrush = new SolidBrush(ThemeManager.SurfaceBg);
            g.FillEllipse(holeBrush, hx, hy, hole, hole);
            return;
        }

        double max = _series.Max(x => x.Value);
        if (max <= 0) max = 1;
        for (int i = 0; i <= 4; i++)
        {
            int y = plot.Bottom - (int)(plot.Height * i / 4.0);
            g.DrawLine(gridPen, plot.Left, y, plot.Right, y);
        }

        int n = _series.Count;
        float step = plot.Width / (float)Math.Max(1, n);
        List<PointF> linePts = [];

        for (int i = 0; i < n; i++)
        {
            var item = _series[i];
            float ratio = (float)(Math.Max(0, item.Value) / max);
            float barH = ratio * plot.Height * ease;
            float cx = plot.Left + step * (i + 0.5f);
            float cy = plot.Bottom - barH;
            linePts.Add(new PointF(cx, cy));

            if (_kind == ChartKind.Bar)
            {
                float bw = Math.Max(8f, step * 0.48f);
                using var b = new SolidBrush(item.Color);
                g.FillRectangle(b, cx - bw / 2f, cy, bw, barH);
            }
            string lbl = item.Label.Length > 10 ? item.Label[..10] : item.Label;
            g.DrawString(lbl, labelFont, textBrush, cx - 16, plot.Bottom + 4);
        }

        if (_kind == ChartKind.Line && linePts.Count > 1)
        {
            using var lp = new Pen(_series[0].Color, 2.6f) { LineJoin = LineJoin.Round, StartCap = LineCap.Round, EndCap = LineCap.Round };
            g.DrawCurve(lp, linePts.ToArray(), 0.45f);
        }
    }
}
