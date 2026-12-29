using System.Drawing;
using System.Windows.Forms;

namespace SportCourtMIS.WinForms.Utils;

/// <summary>
/// Bảng màu và helper tạo control thống nhất cho ứng dụng WinForms Quản lý Cụm Sân Thể thao.
/// </summary>
public static class UiTheme
{
    public static readonly Color Primary = Color.FromArgb(15, 118, 110);       // Teal 700
    public static readonly Color PrimaryDark = Color.FromArgb(17, 94, 89);     // Teal 800
    public static readonly Color SidebarBg = Color.FromArgb(19, 32, 46);       // Dark Slate
    public static readonly Color SidebarHover = Color.FromArgb(30, 50, 71);
    public static readonly Color CanvasBg = Color.FromArgb(244, 247, 249);
    public static readonly Color CardBg = Color.White;
    public static readonly Color BorderColor = Color.FromArgb(222, 228, 235);
    public static readonly Color TextPrimary = Color.FromArgb(22, 33, 46);
    public static readonly Color TextMuted = Color.FromArgb(100, 116, 139);
    public static readonly Color Success = Color.FromArgb(22, 163, 74);
    public static readonly Color Warning = Color.FromArgb(217, 119, 6);
    public static readonly Color Danger = Color.FromArgb(220, 38, 38);

    public static readonly Font TitleFont = new("Segoe UI", 14f, FontStyle.Bold);
    public static readonly Font SectionFont = new("Segoe UI", 10.5f, FontStyle.Bold);
    public static readonly Font BodyFont = new("Segoe UI", 9.5f, FontStyle.Regular);
    public static readonly Font KpiFont = new("Segoe UI", 17f, FontStyle.Bold);

    public static Button CreatePrimaryButton(string text, int width = 120)
    {
        return new Button
        {
            Text = text,
            Width = width,
            Height = 32,
            BackColor = Primary,
            ForeColor = Color.White,
            FlatStyle = FlatStyle.Flat,
            Font = new Font("Segoe UI", 9.5f, FontStyle.Bold),
            Cursor = Cursors.Hand,
            FlatAppearance = { BorderSize = 0 }
        };
    }

    public static Button CreateSecondaryButton(string text, int width = 110)
    {
        return new Button
        {
            Text = text,
            Width = width,
            Height = 32,
            BackColor = Color.White,
            ForeColor = TextPrimary,
            FlatStyle = FlatStyle.Flat,
            Font = BodyFont,
            Cursor = Cursors.Hand,
            FlatAppearance = { BorderColor = BorderColor, BorderSize = 1 }
        };
    }

    public static Button CreateDangerButton(string text, int width = 110)
    {
        return new Button
        {
            Text = text,
            Width = width,
            Height = 32,
            BackColor = Danger,
            ForeColor = Color.White,
            FlatStyle = FlatStyle.Flat,
            Font = new Font("Segoe UI", 9.5f, FontStyle.Bold),
            Cursor = Cursors.Hand,
            FlatAppearance = { BorderSize = 0 }
        };
    }

    public static DataGridView CreateGrid()
    {
        var grid = new DataGridView
        {
            Dock = DockStyle.Fill,
            ReadOnly = true,
            AllowUserToAddRows = false,
            AllowUserToDeleteRows = false,
            MultiSelect = false,
            SelectionMode = DataGridViewSelectionMode.FullRowSelect,
            AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill,
            BackgroundColor = CardBg,
            BorderStyle = BorderStyle.FixedSingle,
            RowHeadersVisible = false,
            EnableHeadersVisualStyles = false,
            Font = BodyFont,
            AlternatingRowsDefaultCellStyle = new DataGridViewCellStyle
            {
                BackColor = Color.FromArgb(248, 250, 252)
            }
        };

        grid.ColumnHeadersDefaultCellStyle = new DataGridViewCellStyle
        {
            BackColor = SidebarBg,
            ForeColor = Color.White,
            Font = new Font("Segoe UI", 9.5f, FontStyle.Bold),
            Padding = new Padding(6, 5, 6, 5)
        };
        grid.ColumnHeadersHeight = 34;
        grid.RowTemplate.Height = 30;
        return grid;
    }

    public static Panel CreateCard(string? headerTitle = null, Padding? padding = null)
    {
        var panel = new Panel
        {
            BackColor = CardBg,
            BorderStyle = BorderStyle.FixedSingle,
            Padding = padding ?? new Padding(12),
            Dock = DockStyle.Fill
        };

        if (!string.IsNullOrWhiteSpace(headerTitle))
        {
            var header = new Label
            {
                Text = headerTitle,
                Font = SectionFont,
                ForeColor = PrimaryDark,
                Dock = DockStyle.Top,
                Height = 26
            };
            panel.Controls.Add(header);
        }

        return panel;
    }

    public static void ShowError(string message) =>
        MessageBox.Show(message, "Lỗi", MessageBoxButtons.OK, MessageBoxIcon.Error);

    public static void ShowInfo(string message) =>
        MessageBox.Show(message, "Thông báo", MessageBoxButtons.OK, MessageBoxIcon.Information);

    public static bool Confirm(string message) =>
        MessageBox.Show(message, "Xác nhận", MessageBoxButtons.YesNo, MessageBoxIcon.Question) == DialogResult.Yes;
}
