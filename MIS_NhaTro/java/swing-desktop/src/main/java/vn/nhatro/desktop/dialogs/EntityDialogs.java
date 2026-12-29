package vn.nhatro.desktop.dialogs;

import vn.nhatro.desktop.components.ModernTableModel;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.FormatUtils;
import vn.nhatro.desktop.utils.ValidatorUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Các hộp thoại nhập liệu chuẩn hóa của MIS Nhà Trọ (CRUD, Hợp đồng, Chi tiết Hóa đơn, Tài khoản).
 */
public final class EntityDialogs {
    private EntityDialogs() {}

    public record ComboItem<T>(T value, String label) {
        @Override public String toString() { return label; }
    }

    public record KhuTroFormResult(String tenKhu, String diaChi, int maQuanLy, String sdt, boolean trangThai) {}
    public record PhongFormResult(int maKhu, String soPhong, BigDecimal dienTich, BigDecimal giaPhong, short sucChua, String trangThai, String moTa) {}
    public record CuDanFormResult(String hoTen, String cccd, String ngaySinh, String gioiTinh, String sdt, String diaChi, boolean trangThai) {}
    public record HopDongFormResult(int maPhong, int maCuDan, String soHopDong, String ngayBd, String ngayKt, BigDecimal giaThue, BigDecimal tienCoc, String ghiChu) {}
    public record DichVuFormResult(String ten, String loai, String dvt, BigDecimal donGia, boolean trangThai, String moTa) {}
    public record CreateUserResult(String vaiTro, String user, String pass, String hoTen, String email, String sdt) {}

    public static KhuTroFormResult showKhuTroDialog(Component parent, List<NguoiDung> managers, KhuTro existing) {
        JTextField txtTen = new JTextField(existing != null ? existing.tenKhu : "");
        JTextField txtDiaChi = new JTextField(existing != null ? existing.diaChi : "");
        JComboBox<ComboItem<Integer>> cboQl = new JComboBox<>();
        for (NguoiDung u : managers) cboQl.addItem(new ComboItem<>(u.maNguoiDung, u.maNguoiDung + " - " + u.hoTen));
        if (existing != null) selectCombo(cboQl, existing.maQuanLy);
        JTextField txtSdt = new JTextField(existing != null ? existing.soDienThoai : "0903000111");
        JCheckBox chkActive = new JCheckBox("Đang hoạt động", existing == null || existing.trangThai);

        JPanel form = gridPanel(new String[]{"Tên khu trọ (*):", "Địa chỉ (*):", "Quản lý khu:", "Số điện thoại:", "Trạng thái:"},
                new Component[]{txtTen, txtDiaChi, cboQl, txtSdt, chkActive});

        while (showConfirmDialog(parent, existing == null ? "Thêm khu trọ mới" : "Sửa khu trọ #" + existing.maKhu, form)) {
            try {
                ValidatorUtils.requireNonBlank(txtTen.getText(), "Tên khu trọ");
                ValidatorUtils.requireNonBlank(txtDiaChi.getText(), "Địa chỉ");
                ComboItem<Integer> sel = (ComboItem<Integer>) cboQl.getSelectedItem();
                if (sel == null) throw new IllegalArgumentException("Vui lòng chọn quản lý.");
                return new KhuTroFormResult(txtTen.getText().trim(), txtDiaChi.getText().trim(), sel.value(), txtSdt.getText().trim(), chkActive.isSelected());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static PhongFormResult showPhongDialog(Component parent, List<KhuTro> khus, Phong existing) {
        JComboBox<ComboItem<Integer>> cboKhu = new JComboBox<>();
        for (KhuTro k : khus) cboKhu.addItem(new ComboItem<>(k.maKhu, k.tenKhu));
        if (existing != null) selectCombo(cboKhu, existing.maKhu);
        JTextField txtSo = new JTextField(existing != null ? existing.soPhong : "P101");
        JTextField txtDt = new JTextField(existing != null && existing.dienTich != null ? existing.dienTich.toPlainString() : "24");
        JTextField txtGia = new JTextField(existing != null && existing.giaPhong != null ? existing.giaPhong.toPlainString() : "3200000");
        JSpinner spSucChua = new JSpinner(new SpinnerNumberModel(existing != null ? existing.sucChua : 2, 1, 10, 1));
        JComboBox<String> cboTt = new JComboBox<>(new String[]{"SanSang", "BaoTri", "Ngung"});
        if (existing != null && existing.trangThai != null) cboTt.setSelectedItem(existing.trangThai);
        JTextField txtMoTa = new JTextField(existing != null && existing.moTa != null ? existing.moTa : "");

        JPanel form = gridPanel(new String[]{"Khu trọ (*):", "Số phòng (*):", "Diện tích (m2):", "Giá thuê (VND):", "Sức chứa tối đa:", "Trạng thái:", "Mô tả:"},
                new Component[]{cboKhu, txtSo, txtDt, txtGia, spSucChua, cboTt, txtMoTa});

        while (showConfirmDialog(parent, existing == null ? "Thêm phòng mới" : "Cập nhật phòng " + existing.soPhong, form)) {
            try {
                ComboItem<Integer> k = (ComboItem<Integer>) cboKhu.getSelectedItem();
                if (k == null) throw new IllegalArgumentException("Chưa chọn khu trọ.");
                ValidatorUtils.requireNonBlank(txtSo.getText(), "Số phòng");
                BigDecimal dt = new BigDecimal(txtDt.getText().trim());
                BigDecimal gia = new BigDecimal(txtGia.getText().trim());
                ValidatorUtils.requirePositive(dt, "Diện tích");
                ValidatorUtils.requireNonNegative(gia, "Giá phòng");
                return new PhongFormResult(k.value(), txtSo.getText().trim(), dt, gia, ((Number) spSucChua.getValue()).shortValue(), String.valueOf(cboTt.getSelectedItem()), txtMoTa.getText().trim());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static CuDanFormResult showCuDanDialog(Component parent, CuDan existing) {
        JTextField txtHoTen = new JTextField(existing != null ? existing.hoTen : "");
        JTextField txtCccd = new JTextField(existing != null ? existing.cccd : "");
        JTextField txtNgaySinh = new JTextField(existing != null && existing.ngaySinh != null ? existing.ngaySinh : "2002-05-15");
        JComboBox<String> cboGt = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        if (existing != null && existing.gioiTinh != null) cboGt.setSelectedItem(existing.gioiTinh);
        JTextField txtSdt = new JTextField(existing != null ? existing.soDienThoai : "");
        JTextField txtDiaChi = new JTextField(existing != null ? existing.diaChiThuongTru : "");
        JCheckBox chkActive = new JCheckBox("Đang cư trú / Hoạt động", existing == null || existing.trangThai);

        JPanel form = gridPanel(new String[]{"Họ và tên (*):", "Số CCCD (*):", "Ngày sinh (yyyy-MM-dd):", "Giới tính:", "Số điện thoại (*):", "Địa chỉ thường trú:", "Trạng thái:"},
                new Component[]{txtHoTen, txtCccd, txtNgaySinh, cboGt, txtSdt, txtDiaChi, chkActive});

        while (showConfirmDialog(parent, existing == null ? "Thêm cư dân mới" : "Cập nhật cư dân #" + existing.maCuDan, form)) {
            try {
                ValidatorUtils.requireNonBlank(txtHoTen.getText(), "Họ và tên");
                ValidatorUtils.requireNonBlank(txtCccd.getText(), "CCCD");
                ValidatorUtils.requirePhone(txtSdt.getText().trim());
                LocalDate.parse(txtNgaySinh.getText().trim());
                return new CuDanFormResult(txtHoTen.getText().trim(), txtCccd.getText().trim(), txtNgaySinh.getText().trim(), String.valueOf(cboGt.getSelectedItem()), txtSdt.getText().trim(), txtDiaChi.getText().trim(), chkActive.isSelected());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static HopDongFormResult showHopDongDialog(Component parent, List<Phong> rooms, List<CuDan> cudans) {
        JComboBox<ComboItem<Integer>> cboPhong = new JComboBox<>();
        for (Phong p : rooms) cboPhong.addItem(new ComboItem<>(p.maPhong, p.tenKhu + " — " + p.soPhong + " (" + FormatUtils.vnd(p.giaPhong) + ")"));
        JComboBox<ComboItem<Integer>> cboCuDan = new JComboBox<>();
        for (CuDan c : cudans) cboCuDan.addItem(new ComboItem<>(c.maCuDan, c.hoTen + " (" + c.soDienThoai + ")"));

        JTextField txtSoHd = new JTextField("HD-" + LocalDate.now().getYear() + "-" + (System.currentTimeMillis() % 10000));
        JTextField txtBd = new JTextField(LocalDate.now().toString());
        JTextField txtKt = new JTextField(LocalDate.now().plusMonths(12).toString());
        JTextField txtGia = new JTextField(rooms.isEmpty() ? "3500000" : rooms.get(0).giaPhong.toPlainString());
        JTextField txtCoc = new JTextField(rooms.isEmpty() ? "3500000" : rooms.get(0).giaPhong.toPlainString());
        JTextField txtNote = new JTextField("Hợp đồng thuê tiêu chuẩn 12 tháng");

        cboPhong.addActionListener(e -> {
            ComboItem<Integer> sel = (ComboItem<Integer>) cboPhong.getSelectedItem();
            if (sel != null) rooms.stream().filter(p -> p.maPhong == sel.value()).findFirst().ifPresent(p -> {
                txtGia.setText(p.giaPhong.toPlainString());
                txtCoc.setText(p.giaPhong.toPlainString());
            });
        });

        JPanel form = gridPanel(new String[]{"Phòng còn trống (*):", "Cư dân (*):", "Số hợp đồng:", "Ngày bắt đầu:", "Ngày kết thúc:", "Giá thuê/tháng:", "Tiền đặt cọc:", "Ghi chú:"},
                new Component[]{cboPhong, cboCuDan, txtSoHd, txtBd, txtKt, txtGia, txtCoc, txtNote});

        while (showConfirmDialog(parent, "Lập hợp đồng thuê phòng mới", form)) {
            try {
                ComboItem<Integer> p = (ComboItem<Integer>) cboPhong.getSelectedItem();
                ComboItem<Integer> c = (ComboItem<Integer>) cboCuDan.getSelectedItem();
                if (p == null || c == null) throw new IllegalArgumentException("Phải chọn phòng và cư dân.");
                ValidatorUtils.requireDateRange(txtBd.getText().trim(), txtKt.getText().trim());
                BigDecimal gia = new BigDecimal(txtGia.getText().trim());
                BigDecimal coc = new BigDecimal(txtCoc.getText().trim());
                ValidatorUtils.requirePositive(gia, "Giá thuê");
                ValidatorUtils.requireNonNegative(coc, "Tiền cọc");
                return new HopDongFormResult(p.value(), c.value(), txtSoHd.getText().trim(), txtBd.getText().trim(), txtKt.getText().trim(), gia, coc, txtNote.getText().trim());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static DichVuFormResult showDichVuDialog(Component parent, DichVu existing) {
        JTextField txtTen = new JTextField(existing != null ? existing.tenDichVu : "");
        JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Dien", "Nuoc", "CoDinh"});
        if (existing != null && existing.loaiDichVu != null) cboLoai.setSelectedItem(existing.loaiDichVu);
        JTextField txtDvt = new JTextField(existing != null ? existing.donViTinh : "Thang");
        JTextField txtGia = new JTextField(existing != null && existing.donGia != null ? existing.donGia.toPlainString() : "100000");
        JCheckBox chkActive = new JCheckBox("Đang cung cấp", existing == null || existing.trangThai);
        JTextField txtMoTa = new JTextField(existing != null && existing.moTa != null ? existing.moTa : "");

        JPanel form = gridPanel(new String[]{"Tên dịch vụ (*):", "Loại dịch vụ:", "Đơn vị tính (*):", "Đơn giá (VND):", "Trạng thái:", "Mô tả:"},
                new Component[]{txtTen, cboLoai, txtDvt, txtGia, chkActive, txtMoTa});

        while (showConfirmDialog(parent, existing == null ? "Thêm dịch vụ mới" : "Sửa dịch vụ #" + existing.maDichVu, form)) {
            try {
                ValidatorUtils.requireNonBlank(txtTen.getText(), "Tên dịch vụ");
                ValidatorUtils.requireNonBlank(txtDvt.getText(), "Đơn vị tính");
                BigDecimal gia = new BigDecimal(txtGia.getText().trim());
                ValidatorUtils.requireNonNegative(gia, "Đơn giá");
                return new DichVuFormResult(txtTen.getText().trim(), String.valueOf(cboLoai.getSelectedItem()), txtDvt.getText().trim(), gia, chkActive.isSelected(), txtMoTa.getText().trim());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static CreateUserResult showCreateUserDialog(Component parent) {
        JComboBox<String> cboRole = new JComboBox<>(new String[]{"Admin", "QuanLy", "CuDan"});
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField("NhaTro@123");
        JTextField txtHoTen = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtSdt = new JTextField();

        JPanel form = gridPanel(new String[]{"Vai trò:", "Tên đăng nhập (*):", "Mật khẩu (*):", "Họ và tên (*):", "Email:", "Số điện thoại:"},
                new Component[]{cboRole, txtUser, txtPass, txtHoTen, txtEmail, txtSdt});

        while (showConfirmDialog(parent, "Tạo tài khoản hệ thống", form)) {
            try {
                ValidatorUtils.requireNonBlank(txtUser.getText(), "Tên đăng nhập");
                String pwd = new String(txtPass.getPassword());
                if (pwd.length() < 6) throw new IllegalArgumentException("Mật khẩu phải >= 6 ký tự.");
                ValidatorUtils.requireNonBlank(txtHoTen.getText(), "Họ và tên");
                return new CreateUserResult(String.valueOf(cboRole.getSelectedItem()), txtUser.getText().trim(), pwd, txtHoTen.getText().trim(), txtEmail.getText().trim(), txtSdt.getText().trim());
            } catch (Exception ex) { warn(parent, ex.getMessage()); }
        }
        return null;
    }

    public static void showInvoiceDetailDialog(Component parent, HoaDon hd) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, "Chi tiết Hóa đơn #" + hd.maHoaDon + " — Phòng " + hd.soPhong, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(760, 500);
        dlg.setLocationRelativeTo(parent);
        dlg.setLayout(new BorderLayout(8, 8));

        JLabel header = new JLabel(String.format("<html><b>%s - %s</b> | Cư dân: <b>%s</b> | Kỳ: T%d/%d<br>Tổng tiền: <b>%s</b> | Đã thu: %s | Còn nợ: <font color='#DC2626'><b>%s</b></font> (%s)</html>",
                hd.tenKhu, hd.soPhong, hd.tenCuDan, hd.thang, hd.nam,
                FormatUtils.vnd(hd.tongTien), FormatUtils.vnd(hd.daThu), FormatUtils.vnd(hd.conNo), FormatUtils.statusLabel(hd.trangThai)));
        header.setBorder(new EmptyBorder(10, 14, 6, 14));

        JTabbedPane tabs = new JTabbedPane();
        ModernTableModel<ChiTietHoaDon> mCt = new ModernTableModel<>(
                new String[]{"Mã CT", "Loại khoản", "Tên khoản thu", "SL", "Đơn giá", "Thành tiền"},
                c -> new Object[]{c.maChiTiet, c.loaiKhoan, c.tenKhoan, c.soLuong, FormatUtils.vnd(c.donGia), FormatUtils.vnd(c.thanhTien)});
        mCt.setRows(hd.chiTiet);
        tabs.addTab("Chi tiết khoản thu (" + hd.chiTiet.size() + ")", new JScrollPane(new JTable(mCt)));

        ModernTableModel<ThanhToan> mTt = new ModernTableModel<>(
                new String[]{"Biên lai", "Số tiền", "Phương thức", "Ngày thu", "Người thu", "Ghi chú"},
                t -> new Object[]{t.maBienLai, FormatUtils.vnd(t.soTien), t.phuongThuc, FormatUtils.date(t.ngayThanhToan), t.nguoiThu, t.ghiChu});
        mTt.setRows(hd.thanhToan);
        tabs.addTab("Lịch sử thanh toán (" + hd.thanhToan.size() + ")", new JScrollPane(new JTable(mTt)));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = ThemeManager.primaryButton("Đóng");
        btnClose.addActionListener(e -> dlg.dispose());
        footer.add(btnClose);

        dlg.add(header, BorderLayout.NORTH);
        dlg.add(tabs, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private static JPanel gridPanel(String[] labels, Component[] inputs) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            p.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            inputs[i].setPreferredSize(new Dimension(260, 28));
            p.add(inputs[i], gbc);
        }
        return p;
    }

    private static void selectCombo(JComboBox<ComboItem<Integer>> cbo, int id) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).value() == id) { cbo.setSelectedIndex(i); return; }
        }
    }

    private static boolean showConfirmDialog(Component parent, String title, JPanel body) {
        return JOptionPane.showConfirmDialog(parent, body, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Kiểm tra dữ liệu", JOptionPane.WARNING_MESSAGE);
    }
}
