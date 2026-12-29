using System.Windows.Forms;
using RentalMIS.WinForms.Components;
using RentalMIS.WinForms.Dialogs;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Services;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Forms;

/// <summary>
/// Quản lý Cư dân (CRUD đầy đủ + Kiểm tra ràng buộc hợp đồng + Tìm kiếm + Phân trang + Xuất file).
/// </summary>
public sealed class CuDanControl : UserControl, IRefreshableView
{
    private readonly RentalAppService _service;
    private readonly PaginatedGridPanel<CuDanDto> _grid = new("cu_dan");

    public CuDanControl(RentalAppService service, AuthSessionService _)
    {
        _service = service;
        BuildUi();
    }

    private void BuildUi()
    {
        _grid.Configure(
            (c, kw) => c.HoTen.Contains(kw, StringComparison.OrdinalIgnoreCase) || c.Cccd.Contains(kw) || c.SoDienThoai.Contains(kw),
            (c, opt) => (opt == "Đang ở" && c.TrangThai) || (opt == "Ngưng" && !c.TrangThai),
            c => new { c.MaCuDan, c.HoTen, c.Cccd, NgaySinh = FormatHelper.ShortDate(c.NgaySinh), c.GioiTinh, c.SoDienThoai, c.DiaChiThuongTru, TrangThai = c.TrangThai ? "Đang ở" : "Ngưng" },
            "Đang ở", "Ngưng");

        Button btnAdd = UiTheme.CreatePrimaryButton("+ Thêm cư dân", 118);
        Button btnEdit = UiTheme.CreateSecondaryButton("Sửa", 76);
        Button btnDel = UiTheme.CreateDangerButton("Xóa", 76);
        btnAdd.Click += async (_, _) => await SaveAsync(null);
        btnEdit.Click += async (_, _) => { CuDanDto? s = _grid.GetSelectedOriginal(); if (s != null) await SaveAsync(s); };
        btnDel.Click += async (_, _) => await DeleteAsync();
        _grid.Toolbar.Controls.AddRange([btnAdd, btnEdit, btnDel]);
        Controls.Add(_grid);
    }

    public async Task RefreshDataAsync() => _grid.SetData(await _service.SearchCuDanAsync());

    private async Task SaveAsync(CuDanDto? existing)
    {
        CuDanRequest? req = RentalDialogs.ShowCuDanDialog(this, existing);
        if (req is null) return;
        try
        {
            if (existing is null) await _service.CreateCuDanAsync(req); else await _service.UpdateCuDanAsync(existing.MaCuDan, req);
            await RefreshDataAsync();
        }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }

    private async Task DeleteAsync()
    {
        CuDanDto? sel = _grid.GetSelectedOriginal();
        if (sel is null) return;
        if (!UiTheme.Confirm($"Xóa cư dân {sel.HoTen}?")) return;
        try { await _service.DeleteCuDanAsync(sel.MaCuDan); await RefreshDataAsync(); }
        catch (Exception ex) { UiTheme.ShowError(ex.Message); }
    }
}
