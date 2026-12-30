package vn.sport.desktop.dialogs;

import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;
import vn.sport.desktop.utils.ValidatorUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * Tập hợp các hộp thoại Thêm / Sửa / Chi tiết chuẩn hóa tiếng Việt cho Sân Thể thao.
 */
public final class EntityDialogs {
    private EntityDialogs() {}

    private static boolean showFormDialog(Component parent, String title, JPanel form, Runnable onSave) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(0, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));

        JLabel lblError = new JLabel();
        lblError.setOpaque(true);
        lblError.setBackground(new Color(0xFE, 0xF2, 0xF2));
        lblError.setForeground(new Color(0xDC, 0x26, 0x26));
        lblError.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblError.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xFE, 0xCA, 0xCA), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        lblError.setVisible(false);

        final boolean[] saved = {false};
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnCancel = ThemeManager.secondaryButton("Đóng");
        JButton btnSave = ThemeManager.primaryButton("Lưu dữ liệu");
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            lblError.setVisible(false);
            try {
                onSave.run();
                saved[0] = true;
                dlg.dispose();
            } catch (Exception ex) {
                String msg = (ex.getMessage() == null || ex.getMessage().isBlank()) ? "Vui lòng kiểm tra lại thông tin đã nhập." : ex.getMessage();
                lblError.setText("<html>" + msg + "</html>");
                lblError.setVisible(true);
                dlg.pack();
                dlg.setMinimumSize(new Dimension(480, Math.min(620, dlg.getPreferredSize().height + 24)));
            }
        });
        footer.add(btnCancel);
        footer.add(btnSave);
        dlg.getRootPane().setDefaultButton(btnSave);

        JPanel southBox = new JPanel(new BorderLayout(0, 4));
        southBox.setBorder(BorderFactory.createEmptyBorder(0, 14, 4, 14));
        southBox.add(lblError, BorderLayout.NORTH);
        southBox.add(footer, BorderLayout.SOUTH);

        dlg.add(new JScrollPane(form), BorderLayout.CENTER);
        dlg.add(southBox, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(480, Math.min(560, dlg.getPreferredSize().height + 30)));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
        return saved[0];
    }

    private static JPanel gridForm() {
        return new JPanel(new GridBagLayout());
    }

    private static void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0; lc.gridy = row; lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(5, 4, 5, 10);
        panel.add(new JLabel(label), lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1; fc.gridy = row; fc.weightx = 1.0; fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(5, 0, 5, 4);
        panel.add(field, fc);
    }

    public static boolean showCumSanDialog(Component parent, SportBusinessService svc, CumSan existing, List<NguoiDung> managers) {
        JTextField txtTen = new JTextField(existing != null ? existing.tenCum : "", 22);
        JTextField txtDiaChi = new JTextField(existing != null ? existing.diaChi : "", 22);
        JComboBox<NguoiDung> cboQl = new JComboBox<>(managers.toArray(new NguoiDung[0]));
        if (existing != null) {
            managers.stream().filter(m -> m.maNguoiDung.equals(existing.maQuanLy)).findFirst().ifPresent(cboQl::setSelectedItem);
        }
        JTextField txtSdt = new JTextField(existing != null && existing.soDienThoai != null ? existing.soDienThoai : "0283800000");
        JTextField txtMo = new JTextField(existing != null ? existing.gioMoCua : "05:00:00");
        JTextField txtDong = new JTextField(existing != null ? existing.gioDongCua : "23:00:00");
        JCheckBox chkActive = new JCheckBox("Đang hoạt động", existing == null || Boolean.TRUE.equals(existing.trangThai));

        JPanel f = gridForm();
        addRow(f, 0, "Tên cụm sân (*):", txtTen);
        addRow(f, 1, "Địa chỉ (*):", txtDiaChi);
        addRow(f, 2, "Quản lý (*):", cboQl);
        addRow(f, 3, "Số điện thoại:", txtSdt);
        addRow(f, 4, "Giờ mở cửa:", txtMo);
        addRow(f, 5, "Giờ đóng cửa:", txtDong);
        addRow(f, 6, "Trạng thái:", chkActive);

        return showFormDialog(parent, existing == null ? "Thêm cụm sân mới" : "Cập nhật cụm sân", f, () -> {
            NguoiDung ql = (NguoiDung) cboQl.getSelectedItem();
            if (ql == null) throw new IllegalArgumentException("Vui lòng chọn người quản lý.");
            CumSan item = existing != null ? existing : new CumSan();
            item.tenCum = ValidatorUtils.requireText(txtTen.getText(), "tên cụm sân");
            item.diaChi = ValidatorUtils.requireText(txtDiaChi.getText(), "địa chỉ");
            item.maQuanLy = ql.maNguoiDung;
            item.soDienThoai = txtSdt.getText().trim();
            item.gioMoCua = ValidatorUtils.parseTime(txtMo.getText(), "giờ mở cửa").toString();
            if (item.gioMoCua.length() == 5) item.gioMoCua += ":00";
            item.gioDongCua = ValidatorUtils.parseTime(txtDong.getText(), "giờ đóng cửa").toString();
            if (item.gioDongCua.length() == 5) item.gioDongCua += ":00";
            item.trangThai = chkActive.isSelected();
            svc.saveCumSan(item);
        });
    }

    public static boolean showSanDialog(Component parent, SportBusinessService svc, SanTheThao existing, List<CumSan> clusters) {
        JComboBox<CumSan> cboCum = new JComboBox<>(clusters.toArray(new CumSan[0]));
        if (existing != null) clusters.stream().filter(c -> c.maCum.equals(existing.maCum)).findFirst().ifPresent(cboCum::setSelectedItem);
        JTextField txtMaSo = new JTextField(existing != null ? existing.maSoSan : "");
        JComboBox<String> cboLoai = new JComboBox<>(new String[]{"CauLong", "Pickleball"});
        if (existing != null) cboLoai.setSelectedItem(existing.loaiSan);
        JTextField txtGia = new JTextField(existing != null ? existing.giaCoBan.toPlainString() : "100000");
        JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"SanSang", "BaoTri", "Ngung"});
        if (existing != null) cboTrangThai.setSelectedItem(existing.trangThai);
        JTextField txtMoTa = new JTextField(existing != null && existing.moTa != null ? existing.moTa : "");

        JPanel f = gridForm();
        addRow(f, 0, "Cụm sân (*):", cboCum);
        addRow(f, 1, "Mã số sân (*):", txtMaSo);
        addRow(f, 2, "Loại sân (*):", cboLoai);
        addRow(f, 3, "Giá cơ bản (*):", txtGia);
        addRow(f, 4, "Trạng thái:", cboTrangThai);
        addRow(f, 5, "Mô tả:", txtMoTa);

        return showFormDialog(parent, existing == null ? "Thêm sân thể thao" : "Cập nhật sân", f, () -> {
            CumSan cum = (CumSan) cboCum.getSelectedItem();
            if (cum == null) throw new IllegalArgumentException("Vui lòng chọn cụm sân.");
            SanTheThao item = existing != null ? existing : new SanTheThao();
            item.maCum = cum.maCum;
            item.maSoSan = ValidatorUtils.requireText(txtMaSo.getText(), "mã số sân");
            item.loaiSan = (String) cboLoai.getSelectedItem();
            item.giaCoBan = ValidatorUtils.parseNonNegativeMoney(txtGia.getText(), "Giá cơ bản");
            item.trangThai = (String) cboTrangThai.getSelectedItem();
            item.moTa = txtMoTa.getText().trim();
            svc.saveSan(item);
        });
    }

    public static boolean showKhachHangDialog(Component parent, SportBusinessService svc, KhachHang existing) {
        JTextField txtTen = new JTextField(existing != null ? existing.hoTen : "");
        JTextField txtSdt = new JTextField(existing != null ? existing.soDienThoai : "");
        JTextField txtCccd = new JTextField(existing != null && existing.cccd != null ? existing.cccd : "");
        JComboBox<String> cboGt = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        if (existing != null) cboGt.setSelectedItem(existing.gioiTinh);
        JComboBox<String> cboHang = new JComboBox<>(new String[]{"Thuong", "VIP"});
        if (existing != null) cboHang.setSelectedItem(existing.hangThanhVien);
        JCheckBox chkActive = new JCheckBox("Đang hoạt động", existing == null || Boolean.TRUE.equals(existing.trangThai));

        JPanel f = gridForm();
        addRow(f, 0, "Họ tên (*):", txtTen);
        addRow(f, 1, "Số điện thoại (*):", txtSdt);
        addRow(f, 2, "CCCD (12 số):", txtCccd);
        addRow(f, 3, "Giới tính:", cboGt);
        addRow(f, 4, "Hạng thành viên:", cboHang);
        addRow(f, 5, "Trạng thái:", chkActive);

        return showFormDialog(parent, existing == null ? "Thêm khách hàng" : "Cập nhật khách hàng", f, () -> {
            KhachHang item = existing != null ? existing : new KhachHang();
            item.hoTen = ValidatorUtils.requireText(txtTen.getText(), "họ tên");
            item.soDienThoai = ValidatorUtils.requirePhone(txtSdt.getText());
            item.cccd = ValidatorUtils.optionalCccd(txtCccd.getText());
            item.gioiTinh = (String) cboGt.getSelectedItem();
            item.hangThanhVien = (String) cboHang.getSelectedItem();
            item.trangThai = chkActive.isSelected();
            svc.saveKhachHang(item);
        });
    }

    public static boolean showKhungGioDialog(Component parent, SportBusinessService svc, KhungGioGia existing, List<CumSan> clusters) {
        JComboBox<CumSan> cboCum = new JComboBox<>(clusters.toArray(new CumSan[0]));
        if (existing != null) clusters.stream().filter(c -> c.maCum.equals(existing.maCum)).findFirst().ifPresent(cboCum::setSelectedItem);
        JComboBox<String> cboLoaiSan = new JComboBox<>(new String[]{"CauLong", "Pickleball"});
        JComboBox<String> cboLoaiNgay = new JComboBox<>(new String[]{"NgayThuong", "CuoiTuan"});
        JTextField txtTen = new JTextField(existing != null ? existing.tenKhungGio : "Giờ vàng");
        JTextField txtBd = new JTextField(existing != null ? existing.gioBatDau : "17:00:00");
        JTextField txtKt = new JTextField(existing != null ? existing.gioKetThuc : "22:00:00");
        JTextField txtGia = new JTextField(existing != null ? existing.donGiaGio.toPlainString() : "120000");
        if (existing != null) { cboLoaiSan.setSelectedItem(existing.loaiSan); cboLoaiNgay.setSelectedItem(existing.loaiNgay); }
        JCheckBox chkActive = new JCheckBox("Áp dụng", existing == null || Boolean.TRUE.equals(existing.trangThai));

        JPanel f = gridForm();
        addRow(f, 0, "Cụm sân (*):", cboCum);
        addRow(f, 1, "Loại sân:", cboLoaiSan);
        addRow(f, 2, "Loại ngày:", cboLoaiNgay);
        addRow(f, 3, "Tên khung giờ (*):", txtTen);
        addRow(f, 4, "Giờ bắt đầu:", txtBd);
        addRow(f, 5, "Giờ kết thúc:", txtKt);
        addRow(f, 6, "Đơn giá / giờ (*):", txtGia);
        addRow(f, 7, "Trạng thái:", chkActive);

        return showFormDialog(parent, existing == null ? "Thêm khung giờ giá" : "Cập nhật khung giờ giá", f, () -> {
            CumSan cum = (CumSan) cboCum.getSelectedItem();
            if (cum == null) throw new IllegalArgumentException("Chọn cụm sân.");
            KhungGioGia item = existing != null ? existing : new KhungGioGia();
            item.maCum = cum.maCum;
            item.loaiSan = (String) cboLoaiSan.getSelectedItem();
            item.loaiNgay = (String) cboLoaiNgay.getSelectedItem();
            item.tenKhungGio = ValidatorUtils.requireText(txtTen.getText(), "tên khung giờ");
            item.gioBatDau = ValidatorUtils.parseTime(txtBd.getText(), "giờ bắt đầu").toString();
            if (item.gioBatDau.length() == 5) item.gioBatDau += ":00";
            item.gioKetThuc = ValidatorUtils.parseTime(txtKt.getText(), "giờ kết thúc").toString();
            if (item.gioKetThuc.length() == 5) item.gioKetThuc += ":00";
            if (item.gioBatDau.compareTo(item.gioKetThuc) >= 0) {
                throw new IllegalArgumentException("Giờ bắt đầu phải nhỏ hơn giờ kết thúc.");
            }
            item.donGiaGio = ValidatorUtils.parseNonNegativeMoney(txtGia.getText(), "Đơn giá");
            item.trangThai = chkActive.isSelected();
            svc.saveKhungGio(item);
        });
    }

    public static boolean showDungCuDialog(Component parent, SportBusinessService svc, DungCu existing, List<CumSan> clusters) {
        JComboBox<CumSan> cboCum = new JComboBox<>(clusters.toArray(new CumSan[0]));
        if (existing != null) clusters.stream().filter(c -> c.maCum.equals(existing.maCum)).findFirst().ifPresent(cboCum::setSelectedItem);
        JTextField txtTen = new JTextField(existing != null ? existing.tenDungCu : "");
        JComboBox<String> cboLoai = new JComboBox<>(new String[]{"VotCauLong", "VotPickleball", "Giay", "BongCau", "PhuKien"});
        if (existing != null) cboLoai.setSelectedItem(existing.loaiDungCu);
        JTextField txtTong = new JTextField(existing != null ? String.valueOf(existing.soLuongTong) : "15");
        JTextField txtKha = new JTextField(existing != null ? String.valueOf(existing.soLuongKhaDung) : "15");
        JTextField txtThue = new JTextField(existing != null ? existing.donGiaThue.toPlainString() : "40000");
        JTextField txtBt = new JTextField(existing != null ? existing.giaBoiThuong.toPlainString() : "800000");
        JCheckBox chkActive = new JCheckBox("Đang cho thuê", existing == null || Boolean.TRUE.equals(existing.trangThai));

        JPanel f = gridForm();
        addRow(f, 0, "Cụm sân (*):", cboCum);
        addRow(f, 1, "Tên dụng cụ (*):", txtTen);
        addRow(f, 2, "Loại:", cboLoai);
        addRow(f, 3, "Số lượng tổng (*):", txtTong);
        addRow(f, 4, "Khả dụng (*):", txtKha);
        addRow(f, 5, "Đơn giá thuê (*):", txtThue);
        addRow(f, 6, "Giá bồi thường:", txtBt);
        addRow(f, 7, "Trạng thái:", chkActive);

        return showFormDialog(parent, existing == null ? "Thêm dụng cụ" : "Cập nhật dụng cụ", f, () -> {
            CumSan cum = (CumSan) cboCum.getSelectedItem();
            if (cum == null) throw new IllegalArgumentException("Chọn cụm sân.");
            DungCu item = existing != null ? existing : new DungCu();
            item.maCum = cum.maCum;
            item.tenDungCu = ValidatorUtils.requireText(txtTen.getText(), "tên dụng cụ");
            item.loaiDungCu = (String) cboLoai.getSelectedItem();
            item.soLuongTong = ValidatorUtils.parseInt(txtTong.getText(), "Số lượng tổng", 1);
            item.soLuongKhaDung = ValidatorUtils.parseInt(txtKha.getText(), "Số lượng khả dụng", 0);
            if (item.soLuongKhaDung > item.soLuongTong) {
                throw new IllegalArgumentException("Số lượng khả dụng không được lớn hơn tổng số lượng.");
            }
            item.donGiaThue = ValidatorUtils.parseNonNegativeMoney(txtThue.getText(), "Đơn giá thuê");
            item.giaBoiThuong = ValidatorUtils.parseNonNegativeMoney(txtBt.getText(), "Giá bồi thường");
            item.trangThai = chkActive.isSelected();
            svc.saveDungCu(item);
        });
    }

    public static void showHoaDonDetailDialog(Component parent, HoaDon hd) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent), "Chi tiết Hóa đơn #" + hd.maHoaDon + " (" + hd.maPhieuDat + ")", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setSize(760, 500);
        dlg.setLocationRelativeTo(parent);

        JPanel head = new JPanel(new GridLayout(2, 3, 8, 4));
        head.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        head.add(new JLabel("Khách hàng: " + hd.tenKhachHang));
        head.add(new JLabel("Ngày lập: " + FormatUtils.dateTime(hd.ngayLap)));
        head.add(new JLabel("Trạng thái: " + FormatUtils.statusLabel(hd.trangThai)));
        head.add(new JLabel("Tổng tiền: " + FormatUtils.currency(hd.tongTien)));
        head.add(new JLabel("Đã thu: " + FormatUtils.currency(hd.daThu)));
        head.add(new JLabel("Còn nợ: " + FormatUtils.currency(hd.conNo)));

        String[] lineCols = {"Mã CT", "Loại khoản", "Tên khoản thu", "SL", "Đơn giá", "Thành tiền"};
        Object[][] lineData = hd.chiTiet.stream().map(c -> new Object[]{
                c.maChiTiet, c.loaiKhoan, c.tenKhoan, c.soLuong, FormatUtils.currency(c.donGia), FormatUtils.currency(c.thanhTien)
        }).toArray(Object[][]::new);
        JTable tblLines = new JTable(lineData, lineCols);

        String[] payCols = {"Mã biên lai", "Số tiền", "Phương thức", "Ngày thu", "Người thu", "Ghi chú"};
        Object[][] payData = hd.thanhToan.stream().map(p -> new Object[]{
                p.maBienLai, FormatUtils.currency(p.soTien), FormatUtils.statusLabel(p.phuongThuc), FormatUtils.dateTime(p.ngayThanhToan), p.nguoiThu, p.ghiChu
        }).toArray(Object[][]::new);
        JTable tblPay = new JTable(payData, payCols);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblLines), new JScrollPane(tblPay));
        split.setDividerLocation(210);

        JButton btnClose = ThemeManager.secondaryButton("Đóng");
        btnClose.addActionListener(e -> dlg.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        foot.add(btnClose);

        dlg.add(head, BorderLayout.NORTH);
        dlg.add(split, BorderLayout.CENTER);
        dlg.add(foot, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    public static boolean showThuTienDialog(Component parent, SportBusinessService svc, HoaDon hd) {
        JTextField txtAmount = new JTextField(hd.conNo.toPlainString());
        JComboBox<String> cboMethod = new JComboBox<>(new String[]{"ChuyenKhoan", "TienMat", "ViDienTu"});
        JTextField txtNote = new JTextField("Thanh toán tại quầy");
        JPanel f = gridForm();
        addRow(f, 0, "Hóa đơn:", new JLabel("#" + hd.maHoaDon + " — Nợ: " + FormatUtils.currency(hd.conNo)));
        addRow(f, 1, "Số tiền thu (*):", txtAmount);
        addRow(f, 2, "Phương thức:", cboMethod);
        addRow(f, 3, "Ghi chú:", txtNote);
        return showFormDialog(parent, "Thu tiền hóa đơn #" + hd.maHoaDon, f, () -> {
            BigDecimal amount = ValidatorUtils.parseNonNegativeMoney(txtAmount.getText(), "Số tiền thu");
            svc.recordPayment(hd.maHoaDon, amount, (String) cboMethod.getSelectedItem(), txtNote.getText().trim());
        });
    }

    public static boolean showCreateInvoiceDialog(Component parent, SportBusinessService svc, DatSan booking) {
        JTextField txtHan = new JTextField(java.time.LocalDate.now().toString());
        JCheckBox chkCoc = new JCheckBox("Đối trừ tiền cọc (" + FormatUtils.currency(booking.tienCoc) + ")", booking.tienCoc.compareTo(BigDecimal.ZERO) > 0);
        JComboBox<String> cboCocMethod = new JComboBox<>(new String[]{"ChuyenKhoan", "TienMat", "ViDienTu"});
        JTextField txtPhuThuName = new JTextField("");
        JTextField txtPhuThuGia = new JTextField("0");
        JPanel f = gridForm();
        addRow(f, 0, "Phiếu đặt:", new JLabel(booking.maPhieuDat + " (" + booking.tenKhachHang + ")"));
        addRow(f, 1, "Hạn thanh toán:", txtHan);
        addRow(f, 2, "Đối trừ cọc:", chkCoc);
        addRow(f, 3, "Phương thức cọc:", cboCocMethod);
        addRow(f, 4, "Phụ thu thêm (nếu có):", txtPhuThuName);
        addRow(f, 5, "Tiền phụ thu:", txtPhuThuGia);
        return showFormDialog(parent, "Lập & Phát hành Hóa đơn", f, () -> {
            String han = ValidatorUtils.parseDate(txtHan.getText(), "Hạn thanh toán").toString();
            BigDecimal pt = ValidatorUtils.parseNonNegativeMoney(txtPhuThuGia.getText(), "Tiền phụ thu");
            svc.createHoaDonFromBooking(booking.maDatSan, han, chkCoc.isSelected(),
                    (String) cboCocMethod.getSelectedItem(), txtPhuThuName.getText().trim(), pt);
        });
    }

    public static boolean showBaoTriDialog(Component parent, SportBusinessService svc, List<SanTheThao> sans, List<DungCu> dcs) {
        JComboBox<String> cboType = new JComboBox<>(new String[]{"Sân thể thao", "Dụng cụ"});
        JComboBox<SanTheThao> cboSan = new JComboBox<>(sans.toArray(new SanTheThao[0]));
        JComboBox<DungCu> cboDc = new JComboBox<>(dcs.toArray(new DungCu[0]));
        cboDc.setEnabled(false);
        cboType.addActionListener(e -> {
            boolean isSan = cboType.getSelectedIndex() == 0;
            cboSan.setEnabled(isSan);
            cboDc.setEnabled(!isSan);
        });
        JTextField txtTitle = new JTextField();
        JTextArea txtDesc = new JTextArea(3, 20);
        JComboBox<String> cboPriority = new JComboBox<>(new String[]{"1 - Thấp", "2 - Vừa", "3 - Cao"});
        cboPriority.setSelectedIndex(1);

        JPanel f = gridForm();
        addRow(f, 0, "Đối tượng bảo trì:", cboType);
        addRow(f, 1, "Chọn sân:", cboSan);
        addRow(f, 2, "Chọn dụng cụ:", cboDc);
        addRow(f, 3, "Tiêu đề (*):", txtTitle);
        addRow(f, 4, "Mô tả (*):", new JScrollPane(txtDesc));
        addRow(f, 5, "Mức ưu tiên:", cboPriority);

        return showFormDialog(parent, "Lập phiếu Bảo trì sân / dụng cụ", f, () -> {
            BaoTriSan bt = new BaoTriSan();
            if (cboType.getSelectedIndex() == 0) {
                SanTheThao s = (SanTheThao) cboSan.getSelectedItem();
                if (s == null) throw new IllegalArgumentException("Chọn sân.");
                bt.maSan = s.maSan;
            } else {
                DungCu d = (DungCu) cboDc.getSelectedItem();
                if (d == null) throw new IllegalArgumentException("Chọn dụng cụ.");
                bt.maDungCu = d.maDungCu;
            }
            bt.tieuDe = ValidatorUtils.requireText(txtTitle.getText(), "tiêu đề");
            bt.moTa = ValidatorUtils.requireText(txtDesc.getText(), "mô tả");
            bt.mucUuTien = cboPriority.getSelectedIndex() + 1;
            svc.createBaoTri(bt);
        });
    }

    public static boolean showThongBaoDialog(Component parent, SportBusinessService svc, List<CumSan> cums, List<KhachHang> khs) {
        JTextField txtTitle = new JTextField();
        JTextArea txtBody = new JTextArea(3, 22);
        DefaultComboBoxModel<String> scopeModel = new DefaultComboBoxModel<>();
        if (svc.getSession().isAdmin()) scopeModel.addElement("TatCa");
        scopeModel.addElement("CumSan");
        scopeModel.addElement("KhachHang");
        JComboBox<String> cboScope = new JComboBox<>(scopeModel);
        JComboBox<CumSan> cboCum = new JComboBox<>(cums.toArray(new CumSan[0]));
        JComboBox<KhachHang> cboKh = new JComboBox<>(khs.toArray(new KhachHang[0]));
        Runnable sync = () -> {
            String sc = (String) cboScope.getSelectedItem();
            cboCum.setEnabled("CumSan".equals(sc));
            cboKh.setEnabled("KhachHang".equals(sc));
        };
        cboScope.addActionListener(e -> sync.run());
        sync.run();
        JTextField txtBd = new JTextField(java.time.LocalDate.now().toString());
        JTextField txtKt = new JTextField(java.time.LocalDate.now().plusDays(7).toString());

        JPanel f = gridForm();
        addRow(f, 0, "Tiêu đề (*):", txtTitle);
        addRow(f, 1, "Nội dung (*):", new JScrollPane(txtBody));
        addRow(f, 2, "Phạm vi:", cboScope);
        addRow(f, 3, "Cụm sân:", cboCum);
        addRow(f, 4, "Khách hàng:", cboKh);
        addRow(f, 5, "Ngày bắt đầu:", txtBd);
        addRow(f, 6, "Ngày kết thúc:", txtKt);

        return showFormDialog(parent, "Phát hành Thông báo mới", f, () -> {
            ThongBao tb = new ThongBao();
            tb.tieuDe = ValidatorUtils.requireText(txtTitle.getText(), "tiêu đề");
            tb.noiDung = ValidatorUtils.requireText(txtBody.getText(), "nội dung");
            tb.doiTuong = (String) cboScope.getSelectedItem();
            if ("CumSan".equals(tb.doiTuong) && cboCum.getSelectedItem() instanceof CumSan c) tb.maCum = c.maCum;
            if ("KhachHang".equals(tb.doiTuong) && cboKh.getSelectedItem() instanceof KhachHang k) tb.maKhachHang = k.maKhachHang;
            tb.ngayBatDau = ValidatorUtils.parseDate(txtBd.getText(), "Ngày bắt đầu").toString();
            tb.ngayKetThuc = ValidatorUtils.parseDate(txtKt.getText(), "Ngày kết thúc").toString();
            if (tb.ngayKetThuc.compareTo(tb.ngayBatDau) < 0) {
                throw new IllegalArgumentException("Ngày kết thúc không được trước ngày bắt đầu.");
            }
            svc.createThongBao(tb);
        });
    }

    public static boolean showCreateUserDialog(Component parent, SportBusinessService svc) {
        JComboBox<String> cboRole = new JComboBox<>(new String[]{"QuanLy", "KhachHang", "Admin"});
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField("Demo@123");
        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtSdt = new JTextField();

        JPanel f = gridForm();
        addRow(f, 0, "Vai trò:", cboRole);
        addRow(f, 1, "Tên đăng nhập (*):", txtUser);
        addRow(f, 2, "Mật khẩu (*):", txtPass);
        addRow(f, 3, "Họ tên (*):", txtName);
        addRow(f, 4, "Email:", txtEmail);
        addRow(f, 5, "Số điện thoại:", txtSdt);

        return showFormDialog(parent, "Tạo tài khoản mới", f, () -> {
            NguoiDung u = new NguoiDung();
            u.tenVaiTro = (String) cboRole.getSelectedItem();
            u.tenDangNhap = ValidatorUtils.requireText(txtUser.getText(), "tên đăng nhập");
            String pwd = new String(txtPass.getPassword()).trim();
            if (pwd.length() < 6) throw new IllegalArgumentException("Mật khẩu phải từ 6 ký tự.");
            u.hoTen = ValidatorUtils.requireText(txtName.getText(), "họ tên");
            u.email = txtEmail.getText().trim();
            u.soDienThoai = txtSdt.getText().trim();
            svc.createUser(u, pwd);
        });
    }
}
