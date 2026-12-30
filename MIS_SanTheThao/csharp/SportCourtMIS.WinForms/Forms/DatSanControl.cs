using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Đặt sân: Tìm sân còn trống, Tạo phiếu đặt sân (chống trùng giờ), Lịch đặt &amp; Trạng thái Check-in/Hoàn thành/Hủy.
/// </summary>
public sealed class DatSanControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly AuthSessionService _session;

    private readonly PaginatedGridPanel<DatSanDto> _gridBookings = new("dat_san");
    private readonly DataGridView _gridAvail = UiTheme.CreateGrid();
    private readonly ComboBox _cboCum = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 190 };
    private readonly ComboBox _cboLoai = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 120 };
    private readonly DateTimePicker _dtpNgay = new() { Format = DateTimePickerFormat.Custom, CustomFormat = "dd/MM/yyyy", Width = 115 };
    private readonly TextBox _txtGioBd = new() { Text = "18:00", Width = 68 };
    private readonly TextBox _txtGioKt = new() { Text = "19:30", Width = 68 };
    private readonly ComboBox _cboKhach = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 200 };
    private readonly NumericUpDown _numCoc = new() { Maximum = 10_000_000, Increment = 50_000, Value = 100_000, Width = 110 };

    private List<SanDto> _availCourts = [];

    public DatSanControl(SportAppService service, AuthSessionService session)
    {
        _service = service;
        _session = session;
        BuildUi();
    }

    private void BuildUi()
    {
        var split = new SplitContainer { Dock = DockStyle.Fill, Orientation = Orientation.Horizontal, SplitterDistance = 265 };

        // Top: Tìm sân trống + Tạo phiếu đặt sân (tách 2 thanh WrapLayout không chen chúc)
        var topPanel = new Panel { Dock = DockStyle.Fill };
        var searchBar = new FlowLayoutPanel
        {
            Dock = DockStyle.Top,
            AutoSize = true,
            AutoSizeMode = AutoSizeMode.GrowAndShrink,
            WrapContents = true,
            Padding = new Padding(6, 6, 6, 4)
        };
        _cboLoai.Items.AddRange(["Tất cả", "CauLong", "Pickleball"]);
        _cboLoai.SelectedIndex = 0;

        Button btnFind = UiTheme.CreateSecondaryButton("Tìm sân trống", 118);
        Button btnCreate = UiTheme.CreatePrimaryButton("Đặt sân đang chọn", 142);
        btnFind.Click += async (_, _) => await FindAvailableAsync();
        btnCreate.Click += async (_, _) => await CreateBookingAsync();

        searchBar.Controls.Add(new Label { Text = "Cụm:", AutoSize = true, Margin = new Padding(4, 8, 2, 0) });
        searchBar.Controls.Add(_cboCum);
        searchBar.Controls.Add(new Label { Text = "Loại:", AutoSize = true, Margin = new Padding(6, 8, 2, 0) });
        searchBar.Controls.Add(_cboLoai);
        searchBar.Controls.Add(new Label { Text = "Ngày:", AutoSize = true, Margin = new Padding(6, 8, 2, 0) });
        searchBar.Controls.Add(_dtpNgay);
        searchBar.Controls.Add(new Label { Text = "Từ:", AutoSize = true, Margin = new Padding(6, 8, 2, 0) });
        searchBar.Controls.Add(_txtGioBd);
        searchBar.Controls.Add(new Label { Text = "Đến:", AutoSize = true, Margin = new Padding(6, 8, 2, 0) });
        searchBar.Controls.Add(_txtGioKt);
        searchBar.Controls.Add(btnFind);

        var bookBar = new FlowLayoutPanel
        {
            Dock = DockStyle.Bottom,
            AutoSize = true,
            AutoSizeMode = AutoSizeMode.GrowAndShrink,
            WrapContents = true,
            Padding = new Padding(6, 4, 6, 6)
        };
        bookBar.Controls.Add(new Label { Text = "Khách:", AutoSize = true, Margin = new Padding(4, 8, 2, 0) });
        bookBar.Controls.Add(_cboKhach);
        bookBar.Controls.Add(new Label { Text = "Cọc:", AutoSize = true, Margin = new Padding(8, 8, 2, 0) });
        bookBar.Controls.Add(_numCoc);
        bookBar.Controls.Add(btnCreate);

        topPanel.Controls.Add(_gridAvail);
        topPanel.Controls.Add(bookBar);
        topPanel.Controls.Add(searchBar);
        split.Panel1.Controls.Add(topPanel);

        // Bottom: Danh sách đặt sân phân trang + chuyển trạng thái
        _gridBookings.Configure(
            (b, kw) => b.MaPhieuDat.Contains(kw, StringComparison.OrdinalIgnoreCase) || b.TenKhachHang.Contains(kw, StringComparison.OrdinalIgnoreCase) || b.MaSoSan.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (b, opt) => b.TrangThai == opt,
            b => new { b.MaDatSan, b.MaPhieuDat, b.TenCum, b.MaSoSan, b.LoaiSan, b.TenKhachHang, Ngay = FormatHelper.ShortDate(b.NgayDat), Gio = $"{b.GioBatDau}-{b.GioKetThuc}", TienSan = FormatHelper.Vnd(b.TienSan), TienCoc = FormatHelper.Vnd(b.TienCoc), b.TrangThai },
            "ChoXacNhan", "DaXacNhan", "DangChoi", "HoanThanh", "Huy");

        Button btnConfirm = UiTheme.CreateSecondaryButton("Xác nhận", 92);
        Button btnCheckIn = UiTheme.CreatePrimaryButton("Check-in", 90);
        Button btnDone = UiTheme.CreatePrimaryButton("Hoàn thành", 98);
        Button btnCancel = UiTheme.CreateDangerButton("Hủy đặt", 88);
        Button btnInvoice = UiTheme.CreateSecondaryButton("Lập hóa đơn", 104);

        btnConfirm.Visible = btnCheckIn.Visible = btnDone.Visible = btnInvoice.Visible = _session.IsStaff;
        btnConfirm.Click += async (_, _) => await UpdateStatusAsync("DaXacNhan");
        btnCheckIn.Click += async (_, _) => await UpdateStatusAsync("DangChoi");
        btnDone.Click += async (_, _) => await UpdateStatusAsync("HoanThanh");
        btnCancel.Click += async (_, _) => await CancelBookingAsync();
        btnInvoice.Click += async (_, _) => await CreateInvoiceAsync();

        _gridBookings.Toolbar.Controls.AddRange([btnConfirm, btnCheckIn, btnDone, btnCancel, btnInvoice]);
        split.Panel2.Controls.Add(_gridBookings);
        Controls.Add(split);
    }

    public async Task RefreshDataAsync()
    {
        List<CumSanDto> cums = await _service.ListCumSanAsync();
        _cboCum.Items.Clear();
        _cboCum.Items.Add(new SportDialogs.ComboItem<int>(0, "Tất cả cụm sân"));
        foreach (CumSanDto c in cums) _cboCum.Items.Add(new SportDialogs.ComboItem<int>(c.MaCum, c.TenCum));
        _cboCum.SelectedIndex = 0;

        if (_session.IsStaff)
        {
            List<KhachHangDto> khs = await _service.SearchKhachHangAsync();
            _cboKhach.Items.Clear();
            foreach (KhachHangDto k in khs) _cboKhach.Items.Add(new SportDialogs.ComboItem<int>(k.MaKhachHang, $"{k.HoTen} ({k.SoDienThoai})"));
            if (_cboKhach.Items.Count > 0) _cboKhach.SelectedIndex = 0;
        }
        else
        {
            _cboKhach.Items.Clear();
            _cboKhach.Items.Add(new SportDialogs.ComboItem<int>(_session.MaNguoiDung, _session.HoTen));
            _cboKhach.SelectedIndex = 0;
        }

        _gridBookings.SetData(await _service.ListDatSanAsync());
        await FindAvailableAsync();
    }

    private async Task FindAvailableAsync()
    {
        int maCum = (_cboCum.SelectedItem as SportDialogs.ComboItem<int>)?.Value ?? 0;
        string? loai = _cboLoai.SelectedIndex <= 0 ? null : _cboLoai.Text;
        string ngay = _dtpNgay.Value.ToString("yyyy-MM-dd");
        _availCourts = await _service.FindAvailableCourtsAsync(maCum > 0 ? maCum : null, loai, ngay, _txtGioBd.Text.Trim(), _txtGioKt.Text.Trim());
        _gridAvail.DataSource = _availCourts.Select(s => new { s.MaSan, s.TenCum, s.MaSoSan, s.LoaiSan, GiaCoBan = FormatHelper.Vnd(s.GiaCoBan), s.TrangThai }).ToList();
    }

    private async Task CreateBookingAsync()
    {
        if (_gridAvail.CurrentRow is null || _gridAvail.CurrentRow.Index >= _availCourts.Count)
        {
            UiTheme.ShowInfo("Vui lòng chọn 1 sân còn trống từ bảng phía trên.");
            return;
        }
        if (_cboKhach.SelectedItem is not SportDialogs.ComboItem<int> kh)
        {
            UiTheme.ShowInfo("Vui lòng chọn khách hàng.");
            return;
        }
        SanDto court = _availCourts[_gridAvail.CurrentRow.Index];
        try
        {
            await _service.CreateDatSanAsync(new DatSanRequest(court.MaSan, kh.Value, _dtpNgay.Value.ToString("yyyy-MM-dd"), _txtGioBd.Text.Trim(), _txtGioKt.Text.Trim(), _numCoc.Value, "Đặt từ WinForms", null));
            await RefreshDataAsync();
            UiTheme.ShowInfo($"Đã tạo phiếu đặt sân {court.MaSoSan}.");
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task UpdateStatusAsync(string status)
    {
        DatSanDto? sel = _gridBookings.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn phiếu đặt sân."); return; }
        try
        {
            await _service.UpdateDatSanStatusAsync(sel.MaDatSan, new UpdateDatSanStatusRequest(status, null));
            await RefreshDataAsync();
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task CancelBookingAsync()
    {
        DatSanDto? sel = _gridBookings.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn phiếu đặt sân cần hủy."); return; }
        if (!UiTheme.Confirm($"Hủy phiếu đặt sân {sel.MaPhieuDat}?")) return;
        try
        {
            await _service.CancelDatSanAsync(sel.MaDatSan, "Hủy theo yêu cầu trên WinForms");
            await RefreshDataAsync();
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task CreateInvoiceAsync()
    {
        DatSanDto? sel = _gridBookings.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn phiếu đặt sân."); return; }
        try
        {
            HoaDonDto hd = await _service.CreateHoaDonFromBookingAsync(sel.MaDatSan, new TaoHoaDonRequest(DateTime.Today.AddDays(3).ToString("yyyy-MM-dd"), true, "ChuyenKhoan", null));
            SportDialogs.ShowInvoiceDetailDialog(this, hd);
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
