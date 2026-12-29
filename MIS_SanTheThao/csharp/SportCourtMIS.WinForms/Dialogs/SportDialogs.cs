using System.Drawing;
using System.Windows.Forms;
using SportCourtMIS.WinForms.Models;
using SportCourtMIS.WinForms.Utils;

namespace SportCourtMIS.WinForms.Dialogs;

/// <summary>
/// Các hộp thoại nhập liệu CRUD (Thêm / Sửa / Chi tiết) dùng chung cho SportCourtMIS WinForms.
/// </summary>
public static class SportDialogs
{
    public static CumSanRequest? ShowCumSanDialog(IWin32Window owner, List<UserDto> managers, CumSanDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm cụm sân mới" : $"Cập nhật cụm sân #{existing.MaCum}", 480, 390);
        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.TenCum ?? string.Empty };
        var txtDiaChi = new TextBox { Dock = DockStyle.Fill, Text = existing?.DiaChi ?? string.Empty };
        var cboQl = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (UserDto u in managers) cboQl.Items.Add(new ComboItem<int>(u.MaNguoiDung, $"{u.MaNguoiDung} - {u.HoTen} ({u.TenDangNhap})"));
        if (existing != null)
        {
            int idx = managers.FindIndex(m => m.MaNguoiDung == existing.MaQuanLy);
            cboQl.SelectedIndex = idx >= 0 ? idx : (cboQl.Items.Count > 0 ? 0 : -1);
        }
        else if (cboQl.Items.Count > 0) cboQl.SelectedIndex = 0;

        var txtSdt = new TextBox { Dock = DockStyle.Fill, Text = existing?.SoDienThoai ?? "0901000999" };
        var txtMo = new TextBox { Dock = DockStyle.Fill, Text = existing?.GioMoCua ?? "05:30" };
        var txtDong = new TextBox { Dock = DockStyle.Fill, Text = existing?.GioDongCua ?? "22:30" };
        var chkActive = new CheckBox { Text = "Đang hoạt động", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateFormGrid(7);
        AddRow(tbl, 0, "Tên cụm sân (*):", txtTen);
        AddRow(tbl, 1, "Địa chỉ (*):", txtDiaChi);
        AddRow(tbl, 2, "Quản lý phụ trách:", cboQl);
        AddRow(tbl, 3, "Số điện thoại:", txtSdt);
        AddRow(tbl, 4, "Giờ mở cửa (HH:mm):", txtMo);
        AddRow(tbl, 5, "Giờ đóng cửa (HH:mm):", txtDong);
        AddRow(tbl, 6, "Trạng thái:", chkActive);

        CumSanRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtTen.Text) || string.IsNullOrWhiteSpace(txtDiaChi.Text))
            {
                MessageBox.Show(dlg, "Tên cụm sân và địa chỉ không được để trống.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            int maQl = (cboQl.SelectedItem as ComboItem<int>)?.Value ?? 2;
            result = new CumSanRequest(txtTen.Text.Trim(), txtDiaChi.Text.Trim(), maQl, txtSdt.Text.Trim(), txtMo.Text.Trim(), txtDong.Text.Trim(), chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });

        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static SanRequest? ShowSanDialog(IWin32Window owner, List<CumSanDto> clusters, SanDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm sân thể thao mới" : $"Cập nhật sân {existing.MaSoSan}", 470, 380);
        var cboCum = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (CumSanDto c in clusters) cboCum.Items.Add(new ComboItem<int>(c.MaCum, c.TenCum));
        if (existing != null)
        {
            int idx = clusters.FindIndex(c => c.MaCum == existing.MaCum);
            cboCum.SelectedIndex = idx >= 0 ? idx : (cboCum.Items.Count > 0 ? 0 : -1);
        }
        else if (cboCum.Items.Count > 0) cboCum.SelectedIndex = 0;

        var txtMaSo = new TextBox { Dock = DockStyle.Fill, Text = existing?.MaSoSan ?? "CL-NEW" };
        var cboLoai = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboLoai.Items.AddRange(["CauLong", "Pickleball"]);
        cboLoai.SelectedItem = existing?.LoaiSan ?? "CauLong";

        var numGia = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 5_000_000, Increment = 10_000, Value = Math.Clamp(existing?.GiaCoBan ?? 90_000m, 0, 5_000_000) };
        var cboTrangThai = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboTrangThai.Items.AddRange(["SanSang", "BaoTri", "NgungHoatDong"]);
        cboTrangThai.SelectedItem = existing?.TrangThai ?? "SanSang";
        var txtMoTa = new TextBox { Dock = DockStyle.Fill, Text = existing?.MoTa ?? string.Empty };

        TableLayoutPanel tbl = CreateFormGrid(6);
        AddRow(tbl, 0, "Cụm sân (*):", cboCum);
        AddRow(tbl, 1, "Mã số sân (*):", txtMaSo);
        AddRow(tbl, 2, "Loại sân:", cboLoai);
        AddRow(tbl, 3, "Giá cơ bản/giờ (VND):", numGia);
        AddRow(tbl, 4, "Trạng thái:", cboTrangThai);
        AddRow(tbl, 5, "Mô tả:", txtMoTa);

        SanRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (cboCum.SelectedItem is not ComboItem<int> cumItem || string.IsNullOrWhiteSpace(txtMaSo.Text))
            {
                MessageBox.Show(dlg, "Vui lòng chọn cụm sân và nhập mã số sân.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            result = new SanRequest(cumItem.Value, txtMaSo.Text.Trim(), cboLoai.Text, numGia.Value, cboTrangThai.Text, txtMoTa.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static KhungGioGiaRequest? ShowKhungGioDialog(IWin32Window owner, List<CumSanDto> clusters, KhungGioGiaDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm khung giờ bảng giá" : $"Cập nhật khung giờ #{existing.MaKhungGio}", 480, 410);
        var cboCum = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (CumSanDto c in clusters) cboCum.Items.Add(new ComboItem<int>(c.MaCum, c.TenCum));
        if (existing != null) cboCum.SelectedIndex = Math.Max(0, clusters.FindIndex(c => c.MaCum == existing.MaCum));
        else if (cboCum.Items.Count > 0) cboCum.SelectedIndex = 0;

        var cboLoaiSan = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboLoaiSan.Items.AddRange(["CauLong", "Pickleball"]);
        cboLoaiSan.SelectedItem = existing?.LoaiSan ?? "CauLong";

        var cboLoaiNgay = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboLoaiNgay.Items.AddRange(["NgayThuong", "CuoiTuan"]);
        cboLoaiNgay.SelectedItem = existing?.LoaiNgay ?? "NgayThuong";

        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.TenKhungGio ?? "Giờ vàng buổi tối" };
        var txtBd = new TextBox { Dock = DockStyle.Fill, Text = existing?.GioBatDau ?? "17:00" };
        var txtKt = new TextBox { Dock = DockStyle.Fill, Text = existing?.GioKetThuc ?? "21:00" };
        var numGia = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 5_000_000, Increment = 5_000, Value = Math.Clamp(existing?.DonGiaGio ?? 120_000m, 0, 5_000_000) };
        var chkActive = new CheckBox { Text = "Đang áp dụng", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateFormGrid(8);
        AddRow(tbl, 0, "Cụm sân:", cboCum);
        AddRow(tbl, 1, "Loại sân:", cboLoaiSan);
        AddRow(tbl, 2, "Loại ngày:", cboLoaiNgay);
        AddRow(tbl, 3, "Tên khung giờ (*):", txtTen);
        AddRow(tbl, 4, "Giờ bắt đầu (HH:mm):", txtBd);
        AddRow(tbl, 5, "Giờ kết thúc (HH:mm):", txtKt);
        AddRow(tbl, 6, "Đơn giá giờ (VND):", numGia);
        AddRow(tbl, 7, "Hiệu lực:", chkActive);

        KhungGioGiaRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (cboCum.SelectedItem is not ComboItem<int> cumItem || string.IsNullOrWhiteSpace(txtTen.Text))
            {
                MessageBox.Show(dlg, "Thiếu thông tin cụm sân hoặc tên khung giờ.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            if (string.CompareOrdinal(txtBd.Text.Trim(), txtKt.Text.Trim()) >= 0)
            {
                MessageBox.Show(dlg, "Giờ bắt đầu phải nhỏ hơn giờ kết thúc.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            result = new KhungGioGiaRequest(cumItem.Value, cboLoaiSan.Text, cboLoaiNgay.Text, txtTen.Text.Trim(), txtBd.Text.Trim(), txtKt.Text.Trim(), numGia.Value, chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static KhachHangRequest? ShowKhachHangDialog(IWin32Window owner, KhachHangDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm khách hàng mới" : $"Cập nhật khách hàng #{existing.MaKhachHang}", 460, 350);
        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.HoTen ?? string.Empty };
        var txtSdt = new TextBox { Dock = DockStyle.Fill, Text = existing?.SoDienThoai ?? string.Empty };
        var txtCccd = new TextBox { Dock = DockStyle.Fill, Text = existing?.Cccd ?? string.Empty };
        var cboGt = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboGt.Items.AddRange(["Nam", "Nữ", "Khác"]);
        cboGt.SelectedItem = existing?.GioiTinh ?? "Nam";
        var cboHang = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboHang.Items.AddRange(["Thuong", "ThanThiet", "VIP"]);
        cboHang.SelectedItem = existing?.HangThanhVien ?? "Thuong";
        var chkActive = new CheckBox { Text = "Hoạt động", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateFormGrid(6);
        AddRow(tbl, 0, "Họ và tên (*):", txtTen);
        AddRow(tbl, 1, "Số điện thoại (*):", txtSdt);
        AddRow(tbl, 2, "CCCD (12 số):", txtCccd);
        AddRow(tbl, 3, "Giới tính:", cboGt);
        AddRow(tbl, 4, "Hạng thành viên:", cboHang);
        AddRow(tbl, 5, "Trạng thái:", chkActive);

        KhachHangRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtTen.Text) || txtSdt.Text.Trim().Length < 9)
            {
                MessageBox.Show(dlg, "Họ tên và số điện thoại hợp lệ là bắt buộc.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            result = new KhachHangRequest(txtTen.Text.Trim(), txtSdt.Text.Trim(), string.IsNullOrWhiteSpace(txtCccd.Text) ? null : txtCccd.Text.Trim(), cboGt.Text, cboHang.Text, existing?.MaNguoiDung, chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static DungCuRequest? ShowDungCuDialog(IWin32Window owner, List<CumSanDto> clusters, DungCuDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm dụng cụ cho thuê" : $"Cập nhật dụng cụ #{existing.MaDungCu}", 470, 400);
        var cboCum = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (CumSanDto c in clusters) cboCum.Items.Add(new ComboItem<int>(c.MaCum, c.TenCum));
        if (existing != null) cboCum.SelectedIndex = Math.Max(0, clusters.FindIndex(c => c.MaCum == existing.MaCum));
        else if (cboCum.Items.Count > 0) cboCum.SelectedIndex = 0;

        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.TenDungCu ?? string.Empty };
        var cboLoai = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboLoai.Items.AddRange(["VotCauLong", "VotPickleball", "Bong", "CauLong", "Giay"]);
        cboLoai.SelectedItem = existing?.LoaiDungCu ?? "VotCauLong";
        var numTong = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 5000, Minimum = 1, Value = Math.Clamp(existing?.SoLuongTong ?? 20, 1, 5000) };
        var numKhaDung = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 5000, Minimum = 0, Value = Math.Clamp(existing?.SoLuongKhaDung ?? 20, 0, 5000) };
        var numGiaThue = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 2_000_000, Increment = 5_000, Value = Math.Clamp(existing?.DonGiaThue ?? 30_000m, 0, 2_000_000) };
        var numBoiThuong = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 20_000_000, Increment = 50_000, Value = Math.Clamp(existing?.GiaBoiThuong ?? 450_000m, 0, 20_000_000) };
        var chkActive = new CheckBox { Text = "Cho phép thuê", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateFormGrid(8);
        AddRow(tbl, 0, "Cụm sân:", cboCum);
        AddRow(tbl, 1, "Tên dụng cụ (*):", txtTen);
        AddRow(tbl, 2, "Loại dụng cụ:", cboLoai);
        AddRow(tbl, 3, "Tổng số lượng:", numTong);
        AddRow(tbl, 4, "Số lượng khả dụng:", numKhaDung);
        AddRow(tbl, 5, "Đơn giá thuê (VND):", numGiaThue);
        AddRow(tbl, 6, "Giá bồi thường hư/mất:", numBoiThuong);
        AddRow(tbl, 7, "Trạng thái:", chkActive);

        DungCuRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (cboCum.SelectedItem is not ComboItem<int> cumItem || string.IsNullOrWhiteSpace(txtTen.Text))
            {
                MessageBox.Show(dlg, "Vui lòng chọn cụm sân và nhập tên dụng cụ.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            if (numKhaDung.Value > numTong.Value)
            {
                MessageBox.Show(dlg, "Số lượng khả dụng không được vượt quá tổng số lượng.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            result = new DungCuRequest(cumItem.Value, txtTen.Text.Trim(), cboLoai.Text, (int)numTong.Value, (int)numKhaDung.Value, numGiaThue.Value, numBoiThuong.Value, chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static CreateUserRequest? ShowCreateUserDialog(IWin32Window owner)
    {
        using var dlg = CreateDialog("Tạo tài khoản hệ thống mới", 460, 360);
        var cboRole = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboRole.Items.AddRange(["Admin", "QuanLy", "KhachHang"]);
        cboRole.SelectedIndex = 2;
        var txtUser = new TextBox { Dock = DockStyle.Fill };
        var txtPass = new TextBox { Dock = DockStyle.Fill, UseSystemPasswordChar = true, Text = "Sport@123" };
        var txtHoTen = new TextBox { Dock = DockStyle.Fill };
        var txtEmail = new TextBox { Dock = DockStyle.Fill };
        var txtSdt = new TextBox { Dock = DockStyle.Fill };

        TableLayoutPanel tbl = CreateFormGrid(6);
        AddRow(tbl, 0, "Vai trò (*):", cboRole);
        AddRow(tbl, 1, "Tên đăng nhập (*):", txtUser);
        AddRow(tbl, 2, "Mật khẩu (*):", txtPass);
        AddRow(tbl, 3, "Họ và tên (*):", txtHoTen);
        AddRow(tbl, 4, "Email:", txtEmail);
        AddRow(tbl, 5, "Số điện thoại:", txtSdt);

        CreateUserRequest? result = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtUser.Text) || txtPass.Text.Length < 6 || string.IsNullOrWhiteSpace(txtHoTen.Text))
            {
                MessageBox.Show(dlg, "Tên đăng nhập, họ tên và mật khẩu >= 6 ký tự là bắt buộc.", "Kiểm tra dữ liệu", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            result = new CreateUserRequest(cboRole.Text, txtUser.Text.Trim(), txtPass.Text, txtHoTen.Text.Trim(), string.IsNullOrWhiteSpace(txtEmail.Text) ? null : txtEmail.Text.Trim(), string.IsNullOrWhiteSpace(txtSdt.Text) ? null : txtSdt.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? result : null;
    }

    public static void ShowInvoiceDetailDialog(IWin32Window owner, HoaDonDto hd)
    {
        using var dlg = CreateDialog($"Chi tiết Hóa đơn #{hd.MaHoaDon} — {hd.MaPhieuDat}", 680, 480);
        var info = new Label
        {
            Dock = DockStyle.Top,
            Height = 52,
            Padding = new Padding(8),
            Font = UiTheme.SectionFont,
            Text = $"Khách hàng: {hd.TenKhachHang}  |  Trạng thái: {hd.TrangThai}\nTổng tiền: {FormatHelper.Vnd(hd.TongTien)}  |  Đã thu: {FormatHelper.Vnd(hd.DaThu)}  |  Còn nợ: {FormatHelper.Vnd(hd.ConNo)}"
        };

        var tabs = new TabControl { Dock = DockStyle.Fill };
        var tpCt = new TabPage("Chi tiết khoản thu");
        var gCt = UiTheme.CreateGrid();
        gCt.DataSource = hd.ChiTiet.Select(c => new { c.MaChiTiet, c.LoaiKhoan, c.TenKhoan, c.SoLuong, DonGia = FormatHelper.Vnd(c.DonGia), ThanhTien = FormatHelper.Vnd(c.ThanhTien) }).ToList();
        tpCt.Controls.Add(gCt);

        var tpTt = new TabPage("Lịch sử thanh toán");
        var gTt = UiTheme.CreateGrid();
        gTt.DataSource = hd.ThanhToan.Select(t => new { t.MaBienLai, SoTien = FormatHelper.Vnd(t.SoTien), t.PhuongThuc, Ngay = t.NgayThanhToan?.ToString("dd/MM/yyyy HH:mm") ?? "-", t.NguoiThu, t.GhiChu }).ToList();
        tpTt.Controls.Add(gTt);

        tabs.TabPages.Add(tpCt);
        tabs.TabPages.Add(tpTt);

        var btnClose = UiTheme.CreatePrimaryButton("Đóng", 100);
        btnClose.Click += (_, _) => dlg.Close();
        var footer = new FlowLayoutPanel { Dock = DockStyle.Bottom, Height = 44, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(8) };
        footer.Controls.Add(btnClose);

        dlg.Controls.Add(tabs);
        dlg.Controls.Add(info);
        dlg.Controls.Add(footer);
        dlg.ShowDialog(owner);
    }

    private static Form CreateDialog(string title, int w, int h) => new()
    {
        Text = title,
        Size = new Size(w, h),
        StartPosition = FormStartPosition.CenterParent,
        FormBorderStyle = FormBorderStyle.FixedDialog,
        MaximizeBox = false,
        MinimizeBox = false,
        Font = UiTheme.BodyFont
    };

    private static TableLayoutPanel CreateFormGrid(int rows)
    {
        var tbl = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, RowCount = rows, Padding = new Padding(14) };
        tbl.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 165));
        tbl.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        for (int i = 0; i < rows; i++) tbl.RowStyles.Add(new RowStyle(SizeType.Absolute, 36));
        return tbl;
    }

    private static void AddRow(TableLayoutPanel tbl, int row, string label, Control input)
    {
        tbl.Controls.Add(new Label { Text = label, AutoSize = true, Anchor = AnchorStyles.Left }, 0, row);
        input.Margin = new Padding(4);
        tbl.Controls.Add(input, 1, row);
    }

    private static void AttachButtons(Form dlg, TableLayoutPanel tbl, Action onOk)
    {
        var footer = new FlowLayoutPanel { Dock = DockStyle.Bottom, Height = 46, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(10, 6, 12, 6) };
        Button btnOk = UiTheme.CreatePrimaryButton("Lưu dữ liệu", 112);
        Button btnCancel = UiTheme.CreateSecondaryButton("Hủy bỏ", 90);
        btnOk.Click += (_, _) => onOk();
        btnCancel.Click += (_, _) => dlg.DialogResult = DialogResult.Cancel;
        footer.Controls.Add(btnOk);
        footer.Controls.Add(btnCancel);
        dlg.AcceptButton = btnOk;
        dlg.CancelButton = btnCancel;
        dlg.Controls.Add(tbl);
        dlg.Controls.Add(footer);
    }

    public sealed record ComboItem<T>(T Value, string Text)
    {
        public override string ToString() => Text;
    }
}
