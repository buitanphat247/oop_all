using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Themes;

/// <summary>
/// Quản lý Light Mode / Dark Mode và bảng màu chuẩn Sport Court MIS (#0F766E / #14B8A6 / #22C55E).
/// </summary>
public static class ThemeManager
{
    public static Color Primary => Color.FromArgb(15, 118, 110);    // #0F766E
    public static Color Secondary => Color.FromArgb(20, 184, 166);  // #14B8A6
    public static Color Accent => Color.FromArgb(34, 197, 94);      // #22C55E
    public static Color CanvasBg => AppConfig.Current.DarkMode ? Color.FromArgb(11, 19, 30) : Color.FromArgb(248, 250, 252);
    public static Color SurfaceBg => AppConfig.Current.DarkMode ? Color.FromArgb(20, 30, 43) : Color.White;
    public static Color TextColor => AppConfig.Current.DarkMode ? Color.FromArgb(241, 245, 249) : Color.FromArgb(15, 23, 42);
    public static Color MutedColor => Color.FromArgb(100, 116, 139);
    public static Color BorderColor => AppConfig.Current.DarkMode ? Color.FromArgb(40, 54, 74) : Color.FromArgb(203, 213, 225);

    public static void ApplyToControlTree(Control root)
    {
        bool dark = AppConfig.Current.DarkMode;
        if (root is Form or UserControl)
        {
            root.BackColor = CanvasBg;
            root.ForeColor = TextColor;
        }
        else if (root is DataGridView grid)
        {
            grid.BackgroundColor = SurfaceBg;
            grid.DefaultCellStyle.BackColor = SurfaceBg;
            grid.DefaultCellStyle.ForeColor = TextColor;
            grid.AlternatingRowsDefaultCellStyle.BackColor = dark ? Color.FromArgb(28, 41, 58) : Color.FromArgb(248, 250, 252);
            grid.AlternatingRowsDefaultCellStyle.ForeColor = TextColor;
        }
        else if (root is GroupBox or TabPage)
        {
            root.BackColor = CanvasBg;
            root.ForeColor = TextColor;
        }
        else if (root is Label && root.ForeColor != Color.White && root.BackColor == Color.Transparent)
        {
            root.ForeColor = TextColor;
        }

        foreach (Control child in root.Controls)
        {
            if (!Equals(child.Tag, "KEEP_COLOR"))
            {
                ApplyToControlTree(child);
            }
        }
    }
}
