using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Config;

namespace RentalMIS.WinForms.Themes;

/// <summary>
/// Quản lý Light Mode / Dark Mode chuẩn MIS Nhà Trọ (#2563EB / #4F46E5 / #0EA5E9).
/// </summary>
public static class ThemeManager
{
    public static Color Primary => Color.FromArgb(37, 99, 235);     // #2563EB
    public static Color Secondary => Color.FromArgb(79, 70, 229);   // #4F46E5
    public static Color Accent => Color.FromArgb(14, 165, 233);     // #0EA5E9
    public static Color CanvasBg => AppConfig.Current.DarkMode ? Color.FromArgb(11, 18, 32) : Color.FromArgb(248, 250, 252);
    public static Color SurfaceBg => AppConfig.Current.DarkMode ? Color.FromArgb(22, 33, 54) : Color.White;
    public static Color TextColor => AppConfig.Current.DarkMode ? Color.FromArgb(241, 245, 249) : Color.FromArgb(15, 23, 42);
    public static Color MutedColor => Color.FromArgb(100, 116, 139);
    public static Color BorderColor => AppConfig.Current.DarkMode ? Color.FromArgb(42, 58, 85) : Color.FromArgb(203, 213, 225);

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
            grid.AlternatingRowsDefaultCellStyle.BackColor = dark ? Color.FromArgb(30, 44, 68) : Color.FromArgb(248, 250, 252);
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
