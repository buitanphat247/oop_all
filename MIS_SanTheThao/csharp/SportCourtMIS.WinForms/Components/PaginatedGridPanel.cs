using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Config;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Themes;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Components;

/// <summary>
/// Bảng dữ liệu WinForms chuẩn hóa: Tìm kiếm, Lọc trạng thái, Phân trang, Empty State &amp; Xuất CSV/Excel.
/// </summary>
public sealed class PaginatedGridPanel<T> : UserControl
{
    private readonly DataGridView _grid = UiTheme.CreateGrid();
    private readonly TextBox _txtSearch = new() { Width = 210, PlaceholderText = "Tìm kiếm nhanh..." };
    private readonly ComboBox _cboFilter = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 145 };
    private readonly Label _lblPage = new() { AutoSize = true, Text = "Trang 1/1 (0 bản ghi)" };
    private readonly Label _lblEmpty = new() { Dock = DockStyle.Fill, TextAlign = ContentAlignment.MiddleCenter, Text = "Không có dữ liệu phù hợp.", Visible = false };
    private readonly FlowLayoutPanel _customToolbar = new()
    {
        Dock = DockStyle.Top,
        AutoSize = true,
        AutoSizeMode = AutoSizeMode.GrowAndShrink,
        WrapContents = true,
        Padding = new Padding(6, 4, 6, 4)
    };

    private List<T> _allRows = [];
    private List<T> _filteredRows = [];
    private int _page = 1;
    private Func<T, string, bool> _searchMatcher = (_, _) => true;
    private Func<T, string, bool> _filterMatcher = (_, _) => true;
    private Func<T, object> _projector = item => item!;
    private readonly string _exportName;

    public DataGridView Grid => _grid;
    public FlowLayoutPanel Toolbar => _customToolbar;

    public PaginatedGridPanel(string exportName)
    {
        _exportName = exportName;
        Dock = DockStyle.Fill;
        BuildUi();
    }

    private void BuildUi()
    {
        var topSearch = new FlowLayoutPanel
        {
            Dock = DockStyle.Top,
            AutoSize = true,
            AutoSizeMode = AutoSizeMode.GrowAndShrink,
            WrapContents = true,
            Padding = new Padding(6, 6, 6, 4)
        };
        _cboFilter.Items.Add("Tất cả");
        _cboFilter.SelectedIndex = 0;
        _txtSearch.TextChanged += (_, _) => { _page = 1; ApplyFilter(); };
        _cboFilter.SelectedIndexChanged += (_, _) => { _page = 1; ApplyFilter(); };

        Button btnCsv = UiTheme.CreateSecondaryButton("Xuất CSV", 92);
        btnCsv.Click += (_, _) => ExportRows(isExcel: false);
        Button btnExcel = UiTheme.CreateSecondaryButton("Xuất Excel", 98);
        btnExcel.Click += (_, _) => ExportRows(isExcel: true);

        topSearch.Controls.Add(new Label { Text = "Tìm:", AutoSize = true, Margin = new Padding(2, 8, 2, 0) });
        topSearch.Controls.Add(_txtSearch);
        topSearch.Controls.Add(new Label { Text = "Lọc:", AutoSize = true, Margin = new Padding(8, 8, 2, 0) });
        topSearch.Controls.Add(_cboFilter);
        topSearch.Controls.Add(btnCsv);
        topSearch.Controls.Add(btnExcel);

        var paging = new FlowLayoutPanel { Dock = DockStyle.Bottom, Height = 38, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(6, 4, 6, 4) };
        Button btnNext = UiTheme.CreateSecondaryButton("Sau >", 78);
        Button btnPrev = UiTheme.CreateSecondaryButton("< Trước", 78);
        btnPrev.Click += (_, _) => { if (_page > 1) { _page--; ApplyFilter(); } };
        btnNext.Click += (_, _) =>
        {
            int max = Math.Max(1, (int)Math.Ceiling(_filteredRows.Count / (double)AppConfig.Current.PageSize));
            if (_page < max) { _page++; ApplyFilter(); }
        };
        paging.Controls.Add(btnNext);
        paging.Controls.Add(btnPrev);
        paging.Controls.Add(_lblPage);

        var host = new Panel { Dock = DockStyle.Fill };
        host.Controls.Add(_grid);
        host.Controls.Add(_lblEmpty);

        Controls.Add(host);
        Controls.Add(paging);
        Controls.Add(_customToolbar);
        Controls.Add(topSearch);
    }

    public void Configure(
        Func<T, string, bool> searchMatcher,
        Func<T, string, bool> filterMatcher,
        Func<T, object> projector,
        params string[] filterOptions)
    {
        _searchMatcher = searchMatcher;
        _filterMatcher = filterMatcher;
        _projector = projector;
        _cboFilter.Items.Clear();
        _cboFilter.Items.Add("Tất cả");
        foreach (string opt in filterOptions) _cboFilter.Items.Add(opt);
        _cboFilter.SelectedIndex = 0;
    }

    public void SetData(List<T> rows)
    {
        _allRows = rows ?? [];
        _page = 1;
        ApplyFilter();
    }

    public T? GetSelectedOriginal()
    {
        if (_grid.CurrentRow is null) return default;
        int idx = (_page - 1) * AppConfig.Current.PageSize + _grid.CurrentRow.Index;
        return idx >= 0 && idx < _filteredRows.Count ? _filteredRows[idx] : default;
    }

    private void ApplyFilter()
    {
        string kw = _txtSearch.Text.Trim().ToLowerInvariant();
        string opt = _cboFilter.SelectedItem?.ToString() ?? "Tất cả";

        _filteredRows = _allRows
            .Where(x => string.IsNullOrEmpty(kw) || _searchMatcher(x, kw))
            .Where(x => opt == "Tất cả" || _filterMatcher(x, opt))
            .ToList();

        int pageSize = AppConfig.Current.PageSize;
        int totalPages = Math.Max(1, (int)Math.Ceiling(_filteredRows.Count / (double)pageSize));
        if (_page > totalPages) _page = totalPages;
        List<T> slice = _filteredRows.Skip((_page - 1) * pageSize).Take(pageSize).ToList();

        _grid.DataSource = slice.Select(_projector).ToList();
        _grid.Visible = slice.Count > 0;
        _lblEmpty.Visible = slice.Count == 0;
        _lblPage.Text = $"Trang {_page}/{totalPages} ({_filteredRows.Count} bản ghi)";
    }

    private void ExportRows(bool isExcel)
    {
        using var dlg = new SaveFileDialog
        {
            Filter = isExcel ? "Excel Workbook (*.xls)|*.xls" : "CSV files (*.csv)|*.csv",
            FileName = isExcel ? $"{_exportName}.xls" : $"{_exportName}.csv"
        };
        if (dlg.ShowDialog() != DialogResult.OK) return;
        if (isExcel) ExportService.ExportToExcelXml(_filteredRows, dlg.FileName, _exportName);
        else ExportService.ExportToCsv(_filteredRows, dlg.FileName);
        UiTheme.ShowInfo($"Đã xuất {_filteredRows.Count} dòng ra:\n{dlg.FileName}");
    }
}
