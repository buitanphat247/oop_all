using System.Windows.Forms;
using SportCourtMIS.WinForms.Components;
using SportCourtMIS.WinForms.Dialogs;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Services;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Forms;

/// <summary>
/// Quản lý Khách hàng &amp; Khung giờ bảng giá (CRUD đầy đủ + Tìm kiếm + Lọc + Phân trang + Xuất file).
/// </summary>
public sealed class KhachHangControl : UserControl, IRefreshableView
{
    private readonly SportAppService _service;
    private readonly PaginatedGridPanel<KhachHangDto> _khGrid = new("khach_hang");
    private readonly PaginatedGridPanel<KhungGioGiaDto> _kgGrid = new("khung_gio_gia");
    private List<CumSanDto> _cums = [];

    public KhachHangControl(SportAppService service, AuthSessionService _)
    {
        _service = service;
        BuildUi();
    }

    private void BuildUi()
    {
        var tabs = new TabControl { Dock = DockStyle.Fill };

        var tpKh = new TabPage("Quản lý khách hàng");
        _khGrid.Configure(
            (k, kw) => k.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase) || k.SoDienThoai.Contains(kw, StringComparison.OrdinalIgnoreCase) || (k.Cccd?.Contains(kw) ?? false),
            (k, opt) => k.HangThanhVien == opt || (opt == "Hoạt động" && k.TrangThai),
            k => new { k.MaKhachHang, k.HoTen, k.SoDienThoai, k.Cccd, k.GioiTinh, k.HangThanhVien, TrangThai = k.TrangThai ? "Hoạt động" : "Khóa" },
            "VIP", "ThanThiet", "Thuong", "Hoạt động");

        Button btnAddKh = UiTheme.CreatePrimaryButton("+ Thêm khách", 112);
        Button btnEditKh = UiTheme.CreateSecondaryButton("Sửa khách", 96);
        Button btnDelKh = UiTheme.CreateDangerButton("Xóa khách", 96);
        btnAddKh.Click += async (_, _) => await AddKhAsync();
        btnEditKh.Click += async (_, _) => await EditKhAsync();
        btnDelKh.Click += async (_, _) => await DeleteKhAsync();
        _khGrid.Grid.CellDoubleClick += async (_, e) => { if (e.RowIndex >= 0) await EditKhAsync(); };
        _khGrid.Toolbar.Controls.AddRange([btnAddKh, btnEditKh, btnDelKh]);
        tpKh.Controls.Add(_khGrid);

        var tpKg = new TabPage("Quản lý khung giờ & Bảng giá");
        _kgGrid.Configure(
            (g, kw) => g.TenCum.Contains(kw, StringComparison.OrdinalIgnoreCase) || g.TenKhungGio.Contains(kw, StringComparison.OrdinalIgnoreCase),
            (g, opt) => g.LoaiSan == opt || g.LoaiNgay == opt,
            g => new { g.MaKhungGio, g.TenCum, g.LoaiSan, g.LoaiNgay, g.TenKhungGio, Khung = $"{g.GioBatDau}-{g.GioKetThuc}", DonGia = FormatHelper.Vnd(g.DonGiaGio), HieuLuc = g.TrangThai ? "Áp dụng" : "Ngưng" },
            "CauLong", "Pickleball", "NgayThuong", "CuoiTuan");

        Button btnAddKg = UiTheme.CreatePrimaryButton("+ Thêm khung giờ", 132);
        Button btnEditKg = UiTheme.CreateSecondaryButton("Sửa khung giờ", 112);
        Button btnDelKg = UiTheme.CreateDangerButton("Xóa khung giờ", 112);
        btnAddKg.Click += async (_, _) => await AddKgAsync();
        btnEditKg.Click += async (_, _) => await EditKgAsync();
        btnDelKg.Click += async (_, _) => await DeleteKgAsync();
        _kgGrid.Grid.CellDoubleClick += async (_, e) => { if (e.RowIndex >= 0) await EditKgAsync(); };
        _kgGrid.Toolbar.Controls.AddRange([btnAddKg, btnEditKg, btnDelKg]);
        tpKg.Controls.Add(_kgGrid);

        tabs.TabPages.AddRange([tpKh, tpKg]);
        Controls.Add(tabs);
    }

    public async Task RefreshDataAsync()
    {
        _cums = await _service.ListCumSanAsync();
        _khGrid.SetData(await _service.SearchKhachHangAsync());
        _kgGrid.SetData(await _service.ListKhungGioAsync());
    }

    private async Task AddKhAsync()
    {
        KhachHangRequest? req = SportDialogs.ShowKhachHangDialog(this, null);
        if (req is null) return;
        try { await _service.CreateKhachHangAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã thêm khách hàng."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task EditKhAsync()
    {
        KhachHangDto? sel = _khGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn khách hàng."); return; }
        KhachHangRequest? req = SportDialogs.ShowKhachHangDialog(this, sel);
        if (req is null) return;
        try { await _service.UpdateKhachHangAsync(sel.MaKhachHang, req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã cập nhật khách hàng."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteKhAsync()
    {
        KhachHangDto? sel = _khGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn khách hàng."); return; }
        if (!UiTheme.Confirm($"Xác nhận xóa khách hàng \"{sel.HoTen}\"?")) return;
        try { await _service.DeleteKhachHangAsync(sel.MaKhachHang); await RefreshDataAsync(); UiTheme.ShowInfo("Đã xóa khách hàng."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task AddKgAsync()
    {
        KhungGioGiaRequest? req = SportDialogs.ShowKhungGioDialog(this, _cums, null);
        if (req is null) return;
        try { await _service.CreateKhungGioAsync(req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã thêm khung giờ giá."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task EditKgAsync()
    {
        KhungGioGiaDto? sel = _kgGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn khung giờ."); return; }
        KhungGioGiaRequest? req = SportDialogs.ShowKhungGioDialog(this, _cums, sel);
        if (req is null) return;
        try { await _service.UpdateKhungGioAsync(sel.MaKhungGio, req); await RefreshDataAsync(); UiTheme.ShowInfo("Đã cập nhật khung giờ."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteKgAsync()
    {
        KhungGioGiaDto? sel = _kgGrid.GetSelectedOriginal();
        if (sel is null) { UiTheme.ShowInfo("Vui lòng chọn khung giờ."); return; }
        if (!UiTheme.Confirm($"Xác nhận xóa khung giờ \"{sel.TenKhungGio}\"?")) return;
        try { await _service.DeleteKhungGioAsync(sel.MaKhungGio); await RefreshDataAsync(); UiTheme.ShowInfo("Đã xóa khung giờ."); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
