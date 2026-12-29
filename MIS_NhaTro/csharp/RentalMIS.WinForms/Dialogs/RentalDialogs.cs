using System.Drawing;
using System.Windows.Forms;
using RentalMIS.WinForms.Models;
using RentalMIS.WinForms.Utils;

namespace RentalMIS.WinForms.Dialogs;

/// <summary>
/// Các hộp thoại CRUD và Chi tiết Hóa đơn dùng chung cho RentalMIS WinForms.
/// </summary>
public static class RentalDialogs
{
    public sealed record ComboItem<T>(T Value, string Text)
    {
        public override string ToString() => Text;
    }

    public static KhuTroRequest? ShowKhuTroDialog(IWin32Window owner, List<UserDto> managers, KhuTroDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm khu trọ mới" : $"Sửa khu trọ #{existing.MaKhu}", 470, 320);
        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.TenKhu ?? string.Empty };
        var txtDiaChi = new TextBox { Dock = DockStyle.Fill, Text = existing?.DiaChi ?? string.Empty };
        var cboQl = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (UserDto u in managers) cboQl.Items.Add(new ComboItem<int>(u.MaNguoiDung, $"{u.MaNguoiDung} - {u.HoTen}"));
        if (existing != null) cboQl.SelectedIndex = Math.Max(0, managers.FindIndex(m => m.MaNguoiDung == existing.MaQuanLy));
        else if (cboQl.Items.Count > 0) cboQl.SelectedIndex = 0;

        var txtSdt = new TextBox { Dock = DockStyle.Fill, Text = existing?.SoDienThoai ?? "0903000111" };
        var chkActive = new CheckBox { Text = "Đang hoạt động", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateGrid(5);
        AddRow(tbl, 0, "Tên khu trọ (*):", txtTen);
        AddRow(tbl, 1, "Địa chỉ (*):", txtDiaChi);
        AddRow(tbl, 2, "Quản lý:", cboQl);
        AddRow(tbl, 3, "Số điện thoại:", txtSdt);
        AddRow(tbl, 4, "Trạng thái:", chkActive);

        KhuTroRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtTen.Text) || string.IsNullOrWhiteSpace(txtDiaChi.Text))
            {
                MessageBox.Show(dlg, "Tên khu trọ và địa chỉ không được trống.", "Kiểm tra", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            int maQl = (cboQl.SelectedItem as ComboItem<int>)?.Value ?? 2;
            res = new KhuTroRequest(txtTen.Text.Trim(), txtDiaChi.Text.Trim(), maQl, txtSdt.Text.Trim(), chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static PhongRequest? ShowPhongDialog(IWin32Window owner, List<KhuTroDto> khus, PhongDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm phòng mới" : $"Cập nhật phòng {existing.SoPhong}", 470, 390);
        var cboKhu = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (KhuTroDto k in khus) cboKhu.Items.Add(new ComboItem<int>(k.MaKhu, k.TenKhu));
        if (existing != null) cboKhu.SelectedIndex = Math.Max(0, khus.FindIndex(k => k.MaKhu == existing.MaKhu));
        else if (cboKhu.Items.Count > 0) cboKhu.SelectedIndex = 0;

        var txtSo = new TextBox { Dock = DockStyle.Fill, Text = existing?.SoPhong ?? "P101" };
        var numDt = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 500, Minimum = 5, Value = Math.Clamp(existing?.DienTich ?? 24m, 5, 500) };
        var numGia = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 50_000_000, Increment = 100_000, Value = Math.Clamp(existing?.GiaPhong ?? 3_200_000m, 0, 50_000_000) };
        var numSuc = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 10, Minimum = 1, Value = Math.Clamp(existing?.SucChua ?? (short)2, 1, 10) };
        var cboTt = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboTt.Items.AddRange(["SanSang", "BaoTri", "Ngung"]);
        cboTt.SelectedItem = existing?.TrangThai ?? "SanSang";
        var txtMoTa = new TextBox { Dock = DockStyle.Fill, Text = existing?.MoTa ?? string.Empty };

        TableLayoutPanel tbl = CreateGrid(7);
        AddRow(tbl, 0, "Khu trọ:", cboKhu);
        AddRow(tbl, 1, "Số phòng (*):", txtSo);
        AddRow(tbl, 2, "Diện tích (m2):", numDt);
        AddRow(tbl, 3, "Giá phòng (VND):", numGia);
        AddRow(tbl, 4, "Sức chứa:", numSuc);
        AddRow(tbl, 5, "Trạng thái:", cboTt);
        AddRow(tbl, 6, "Mô tả:", txtMoTa);

        PhongRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (cboKhu.SelectedItem is not ComboItem<int> k || string.IsNullOrWhiteSpace(txtSo.Text)) return;
            res = new PhongRequest(k.Value, txtSo.Text.Trim(), numDt.Value, numGia.Value, (short)numSuc.Value, cboTt.Text, txtMoTa.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static CuDanRequest? ShowCuDanDialog(IWin32Window owner, CuDanDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm cư dân mới" : $"Cập nhật cư dân #{existing.MaCuDan}", 470, 380);
        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.HoTen ?? string.Empty };
        var txtCccd = new TextBox { Dock = DockStyle.Fill, Text = existing?.Cccd ?? string.Empty };
        var txtNs = new TextBox { Dock = DockStyle.Fill, Text = existing?.NgaySinh ?? "2002-05-15" };
        var cboGt = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboGt.Items.AddRange(["Nam", "Nữ", "Khác"]);
        cboGt.SelectedItem = existing?.GioiTinh ?? "Nam";
        var txtSdt = new TextBox { Dock = DockStyle.Fill, Text = existing?.SoDienThoai ?? string.Empty };
        var txtDc = new TextBox { Dock = DockStyle.Fill, Text = existing?.DiaChiThuongTru ?? string.Empty };
        var chkActive = new CheckBox { Text = "Đang cư trú", Checked = existing?.TrangThai ?? true, AutoSize = true };

        TableLayoutPanel tbl = CreateGrid(7);
        AddRow(tbl, 0, "Họ tên (*):", txtTen);
        AddRow(tbl, 1, "Số CCCD (*):", txtCccd);
        AddRow(tbl, 2, "Ngày sinh (yyyy-MM-dd):", txtNs);
        AddRow(tbl, 3, "Giới tính:", cboGt);
        AddRow(tbl, 4, "Điện thoại (*):", txtSdt);
        AddRow(tbl, 5, "Địa chỉ:", txtDc);
        AddRow(tbl, 6, "Trạng thái:", chkActive);

        CuDanRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtTen.Text) || string.IsNullOrWhiteSpace(txtCccd.Text) || txtSdt.Text.Trim().Length < 9)
            {
                MessageBox.Show(dlg, "Họ tên, CCCD và số điện thoại hợp lệ là bắt buộc.", "Kiểm tra", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            res = new CuDanRequest(txtTen.Text.Trim(), txtCccd.Text.Trim(), txtNs.Text.Trim(), cboGt.Text, txtSdt.Text.Trim(), txtDc.Text.Trim(), existing?.MaNguoiDung, chkActive.Checked);
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static HopDongRequest? ShowHopDongDialog(IWin32Window owner, List<PhongDto> rooms, List<CuDanDto> cudans)
    {
        using var dlg = CreateDialog("Tạo hợp đồng thuê phòng mới", 500, 410);
        var cboPhong = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (PhongDto p in rooms) cboPhong.Items.Add(new ComboItem<int>(p.MaPhong, $"{p.TenKhu} - {p.SoPhong} ({FormatHelper.Vnd(p.GiaPhong)})"));
        if (cboPhong.Items.Count > 0) cboPhong.SelectedIndex = 0;

        var cboCd = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        foreach (CuDanDto c in cudans) cboCd.Items.Add(new ComboItem<int>(c.MaCuDan, $"{c.HoTen} ({c.SoDienThoai})"));
        if (cboCd.Items.Count > 0) cboCd.SelectedIndex = 0;

        var txtSo = new TextBox { Dock = DockStyle.Fill, Text = $"HD-{DateTime.Today.Year}-{DateTime.Now.Ticks % 10000}" };
        var txtBd = new TextBox { Dock = DockStyle.Fill, Text = DateTime.Today.ToString("yyyy-MM-dd") };
        var txtKt = new TextBox { Dock = DockStyle.Fill, Text = DateTime.Today.AddMonths(12).ToString("yyyy-MM-dd") };
        var numGia = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 50_000_000, Increment = 100_000, Value = rooms.Count > 0 ? Math.Clamp(rooms[0].GiaPhong, 0, 50_000_000) : 3_200_000 };
        var numCoc = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 50_000_000, Increment = 100_000, Value = numGia.Value };
        var txtNote = new TextBox { Dock = DockStyle.Fill, Text = "Hợp đồng mới" };

        TableLayoutPanel tbl = CreateGrid(8);
        AddRow(tbl, 0, "Phòng còn trống (*):", cboPhong);
        AddRow(tbl, 1, "Cư dân (*):", cboCd);
        AddRow(tbl, 2, "Số hợp đồng:", txtSo);
        AddRow(tbl, 3, "Ngày bắt đầu:", txtBd);
        AddRow(tbl, 4, "Ngày kết thúc:", txtKt);
        AddRow(tbl, 5, "Giá thuê/tháng:", numGia);
        AddRow(tbl, 6, "Tiền cọc:", numCoc);
        AddRow(tbl, 7, "Ghi chú:", txtNote);

        HopDongRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (cboPhong.SelectedItem is not ComboItem<int> p || cboCd.SelectedItem is not ComboItem<int> c) return;
            if (string.CompareOrdinal(txtKt.Text.Trim(), txtBd.Text.Trim()) <= 0)
            {
                MessageBox.Show(dlg, "Ngày kết thúc phải sau ngày bắt đầu.", "Kiểm tra", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }
            res = new HopDongRequest(p.Value, c.Value, txtSo.Text.Trim(), txtBd.Text.Trim(), txtKt.Text.Trim(), numGia.Value, numCoc.Value, txtNote.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static DichVuRequest? ShowDichVuDialog(IWin32Window owner, DichVuDto? existing)
    {
        using var dlg = CreateDialog(existing == null ? "Thêm dịch vụ mới" : $"Sửa dịch vụ #{existing.MaDichVu}", 460, 350);
        var txtTen = new TextBox { Dock = DockStyle.Fill, Text = existing?.TenDichVu ?? string.Empty };
        var cboLoai = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboLoai.Items.AddRange(["Dien", "Nuoc", "CoDinh"]);
        cboLoai.SelectedItem = existing?.LoaiDichVu ?? "CoDinh";
        var txtDvt = new TextBox { Dock = DockStyle.Fill, Text = existing?.DonViTinh ?? "Thang" };
        var numGia = new NumericUpDown { Dock = DockStyle.Fill, Maximum = 10_000_000, Increment = 10_000, Value = Math.Clamp(existing?.DonGia ?? 100_000m, 0, 10_000_000) };
        var chkActive = new CheckBox { Text = "Đang cung cấp", Checked = existing?.TrangThai ?? true, AutoSize = true };
        var txtMoTa = new TextBox { Dock = DockStyle.Fill, Text = existing?.MoTa ?? string.Empty };

        TableLayoutPanel tbl = CreateGrid(6);
        AddRow(tbl, 0, "Tên dịch vụ (*):", txtTen);
        AddRow(tbl, 1, "Loại dịch vụ:", cboLoai);
        AddRow(tbl, 2, "Đơn vị tính (*):", txtDvt);
        AddRow(tbl, 3, "Đơn giá (VND):", numGia);
        AddRow(tbl, 4, "Trạng thái:", chkActive);
        AddRow(tbl, 5, "Mô tả:", txtMoTa);

        DichVuRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtTen.Text) || string.IsNullOrWhiteSpace(txtDvt.Text)) return;
            res = new DichVuRequest(txtTen.Text.Trim(), cboLoai.Text, txtDvt.Text.Trim(), numGia.Value, chkActive.Checked, txtMoTa.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static CreateUserRequest? ShowCreateUserDialog(IWin32Window owner)
    {
        using var dlg = CreateDialog("Tạo tài khoản mới", 450, 350);
        var cboRole = new ComboBox { Dock = DockStyle.Fill, DropDownStyle = ComboBoxStyle.DropDownList };
        cboRole.Items.AddRange(["Admin", "QuanLy", "CuDan"]);
        cboRole.SelectedIndex = 2;
        var txtUser = new TextBox { Dock = DockStyle.Fill };
        var txtPass = new TextBox { Dock = DockStyle.Fill, UseSystemPasswordChar = true, Text = "NhaTro@123" };
        var txtTen = new TextBox { Dock = DockStyle.Fill };
        var txtEmail = new TextBox { Dock = DockStyle.Fill };
        var txtSdt = new TextBox { Dock = DockStyle.Fill };

        TableLayoutPanel tbl = CreateGrid(6);
        AddRow(tbl, 0, "Vai trò:", cboRole);
        AddRow(tbl, 1, "Tên đăng nhập (*):", txtUser);
        AddRow(tbl, 2, "Mật khẩu (*):", txtPass);
        AddRow(tbl, 3, "Họ tên (*):", txtTen);
        AddRow(tbl, 4, "Email:", txtEmail);
        AddRow(tbl, 5, "Số điện thoại:", txtSdt);

        CreateUserRequest? res = null;
        AttachButtons(dlg, tbl, () =>
        {
            if (string.IsNullOrWhiteSpace(txtUser.Text) || txtPass.Text.Length < 6 || string.IsNullOrWhiteSpace(txtTen.Text)) return;
            res = new CreateUserRequest(cboRole.Text, txtUser.Text.Trim(), txtPass.Text, txtTen.Text.Trim(), txtEmail.Text.Trim(), txtSdt.Text.Trim());
            dlg.DialogResult = DialogResult.OK;
        });
        return dlg.ShowDialog(owner) == DialogResult.OK ? res : null;
    }

    public static void ShowInvoiceDetailDialog(IWin32Window owner, HoaDonDto hd)
    {
        using var dlg = CreateDialog($"Chi tiết Hóa đơn #{hd.MaHoaDon} — {hd.SoPhong}", 700, 480);
        var lbl = new Label
        {
            Dock = DockStyle.Top,
            Height = 52,
            Padding = new Padding(10),
            Font = UiTheme.SectionFont,
            Text = $"{hd.TenKhu} - {hd.SoPhong} | Cư dân: {hd.TenCuDan} | Kỳ T{hd.Thang}/{hd.Nam}\nTổng: {FormatHelper.Vnd(hd.TongTien)} | Đã thu: {FormatHelper.Vnd(hd.DaThu)} | Còn nợ: {FormatHelper.Vnd(hd.ConNo)}"
        };
        var tabs = new TabControl { Dock = DockStyle.Fill };
        var tp1 = new TabPage("Chi tiết khoản thu");
        var g1 = UiTheme.CreateGrid();
        g1.DataSource = hd.ChiTiet.Select(c => new { c.MaChiTiet, c.LoaiKhoan, c.TenKhoan, c.SoLuong, DonGia = FormatHelper.Vnd(c.DonGia), ThanhTien = FormatHelper.Vnd(c.ThanhTien) }).ToList();
        tp1.Controls.Add(g1);

        var tp2 = new TabPage("Thanh toán");
        var g2 = UiTheme.CreateGrid();
        g2.DataSource = hd.ThanhToan.Select(t => new { t.MaBienLai, SoTien = FormatHelper.Vnd(t.SoTien), t.PhuongThuc, Ngay = t.NgayThanhToan?.ToString("dd/MM/yyyy") ?? "-", t.NguoiThu }).ToList();
        tp2.Controls.Add(g2);

        tabs.TabPages.AddRange([tp1, tp2]);
        Button btnClose = UiTheme.CreatePrimaryButton("Đóng", 96);
        btnClose.Click += (_, _) => dlg.Close();
        var footer = new FlowLayoutPanel { Dock = DockStyle.Bottom, Height = 44, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(8) };
        footer.Controls.Add(btnClose);

        dlg.Controls.Add(tabs);
        dlg.Controls.Add(lbl);
        dlg.Controls.Add(footer);
        dlg.ShowDialog(owner);
    }

    private static Form CreateDialog(string title, int w, int h) => new()
    {
        Text = title, Size = new Size(w, h), StartPosition = FormStartPosition.CenterParent,
        FormBorderStyle = FormBorderStyle.FixedDialog, MaximizeBox = false, MinimizeBox = false, Font = UiTheme.BodyFont
    };

    private static TableLayoutPanel CreateGrid(int rows)
    {
        var tbl = new TableLayoutPanel { Dock = DockStyle.Fill, ColumnCount = 2, RowCount = rows, Padding = new Padding(14) };
        tbl.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 165));
        tbl.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        for (int i = 0; i < rows; i++) tbl.RowStyles.Add(new RowStyle(SizeType.Absolute, 36));
        return tbl;
    }

    private static void AddRow(TableLayoutPanel tbl, int r, string lbl, Control input)
    {
        tbl.Controls.Add(new Label { Text = lbl, AutoSize = true, Anchor = AnchorStyles.Left }, 0, r);
        input.Margin = new Padding(4);
        tbl.Controls.Add(input, 1, r);
    }

    private static void AttachButtons(Form dlg, TableLayoutPanel tbl, Action onOk)
    {
        var footer = new FlowLayoutPanel { Dock = DockStyle.Bottom, Height = 46, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(10, 6, 12, 6) };
        Button btnOk = UiTheme.CreatePrimaryButton("Lưu dữ liệu", 110);
        Button btnCancel = UiTheme.CreateSecondaryButton("Hủy", 88);
        btnOk.Click += (_, _) => onOk();
        btnCancel.Click += (_, _) => dlg.DialogResult = DialogResult.Cancel;
        footer.Controls.AddRange([btnOk, btnCancel]);
        dlg.AcceptButton = btnOk;
        dlg.CancelButton = btnCancel;
        dlg.Controls.Add(tbl);
        dlg.Controls.Add(footer);
    }
}
