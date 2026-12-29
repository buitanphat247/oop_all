package vn.nhatro.desktop.views;

import vn.nhatro.desktop.components.PaginatedTablePanel;
import vn.nhatro.desktop.dialogs.EntityDialogs;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.FormatUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Quản lý Hóa đơn, Tạo hóa đơn hàng loạt theo kỳ, Phát hành, Ghi nhận thanh toán &amp; Theo dõi công nợ.
 */
public class HoaDonCongNoView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final PaginatedTablePanel<HoaDon> hdTable;
    private final PaginatedTablePanel<ThanhToan> ttTable;

    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboKhu = new JComboBox<>();
    private final JSpinner spThang = new JSpinner(new SpinnerNumberModel(LocalDate.now().getMonthValue(), 1, 12, 1));
    private final JSpinner spNam = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2020, 2035, 1));
    private final JTextField txtPayAmount = new JTextField("1500000", 10);
    private final JComboBox<String> cboMethod = new JComboBox<>(new String[]{"ChuyenKhoan", "TienMat", "The"});

    public HoaDonCongNoView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        hdTable = new PaginatedTablePanel<>(
                "hoa_don_nha_tro",
                new String[]{"Mã HĐ", "Khu trọ", "Phòng", "Cư dân", "Kỳ", "Hạn TT", "Tổng tiền", "Đã thu", "Còn nợ", "Trạng thái"},
                h -> new Object[]{h.maHoaDon, h.tenKhu, h.soPhong, h.tenCuDan, "T" + h.thang + "/" + h.nam, FormatUtils.date(h.hanThanhToan), FormatUtils.vnd(h.tongTien), FormatUtils.vnd(h.daThu), FormatUtils.vnd(h.conNo), FormatUtils.statusLabel(h.trangThai)},
                "Nhap", "DaPhatHanh", "Còn nợ");
        hdTable.setPredicates(
                (h, kw) -> h.tenCuDan.toLowerCase().contains(kw) || h.soPhong.toLowerCase().contains(kw) || String.valueOf(h.maHoaDon).contains(kw),
                (h, opt) -> opt.equals(h.trangThai) || ("Còn nợ".equals(opt) && h.conNo != null && h.conNo.compareTo(BigDecimal.ZERO) > 0));

        ttTable = new PaginatedTablePanel<>(
                "lich_su_thanh_toan",
                new String[]{"Mã TT", "Mã HĐ", "Biên lai", "Số tiền", "Phương thức", "Ngày thu", "Người thu", "Ghi chú"},
                t -> new Object[]{t.maThanhToan, t.maHoaDon, t.maBienLai, FormatUtils.vnd(t.soTien), t.phuongThuc, FormatUtils.date(t.ngayThanhToan), t.nguoiThu, t.ghiChu},
                "ChuyenKhoan", "TienMat", "The");
        ttTable.setPredicates(
                (t, kw) -> t.maBienLai.toLowerCase().contains(kw) || String.valueOf(t.maHoaDon).contains(kw),
                (t, opt) -> opt.equals(t.phuongThuc));

        buildUi();
    }

    private void buildUi() {
        JTabbedPane tabs = new JTabbedPane();

        JButton btnDetail = ThemeManager.secondaryButton("Chi tiết hóa đơn");
        btnDetail.addActionListener(e -> {
            HoaDon sel = hdTable.getSelectedItem();
            if (sel != null) EntityDialogs.showInvoiceDetailDialog(this, sel);
            else JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 hóa đơn.");
        });
        hdTable.getActionToolbar().add(btnDetail);

        if (session.isStaff()) {
            JButton btnGenBatch = ThemeManager.primaryButton("Tạo HĐ hàng loạt");
            JButton btnPublish = ThemeManager.secondaryButton("Phát hành HĐ");
            JButton btnPay = ThemeManager.primaryButton("Ghi nhận thanh toán");
            btnGenBatch.addActionListener(e -> generateBatch());
            btnPublish.addActionListener(e -> publishSelected());
            btnPay.addActionListener(e -> recordPayment());

            hdTable.getActionToolbar().add(new JLabel("Khu:"));
            hdTable.getActionToolbar().add(cboKhu);
            hdTable.getActionToolbar().add(new JLabel("Kỳ:"));
            hdTable.getActionToolbar().add(spThang);
            hdTable.getActionToolbar().add(spNam);
            hdTable.getActionToolbar().add(btnGenBatch);
            hdTable.getActionToolbar().add(btnPublish);
            hdTable.getActionToolbar().add(new JLabel("Thu:"));
            hdTable.getActionToolbar().add(txtPayAmount);
            hdTable.getActionToolbar().add(cboMethod);
            hdTable.getActionToolbar().add(btnPay);
        }

        tabs.addTab("Quản lý hóa đơn & Công nợ", hdTable);
        tabs.addTab("Lịch sử giao dịch thanh toán", ttTable);
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            List<KhuTro> khus;
            List<HoaDon> invs;
            List<ThanhToan> pays;

            @Override protected Void doInBackground() throws Exception {
                khus = service.listKhuTro();
                invs = service.listHoaDon();
                pays = service.listThanhToan();
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    cboKhu.removeAllItems();
                    cboKhu.addItem(new EntityDialogs.ComboItem<>(0, "Tất cả khu"));
                    for (KhuTro k : khus) cboKhu.addItem(new EntityDialogs.ComboItem<>(k.maKhu, k.tenKhu));
                    hdTable.setData(invs);
                    ttTable.setData(pays);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(HoaDonCongNoView.this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void generateBatch() {
        EntityDialogs.ComboItem<Integer> k = (EntityDialogs.ComboItem<Integer>) cboKhu.getSelectedItem();
        Integer maKhu = (k == null || k.value() == 0) ? null : k.value();
        try {
            BatchInvoiceResult res = service.generateBatchInvoices(maKhu, ((Number) spThang.getValue()).intValue(), ((Number) spNam.getValue()).intValue(), LocalDate.now().plusDays(10).toString());
            refreshData();
            JOptionPane.showMessageDialog(this, "Đã tạo mới " + res.createdCount + " hóa đơn (bỏ qua " + res.skippedCount + " hóa đơn đã có).", "Tạo hóa đơn hàng loạt", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void publishSelected() {
        HoaDon sel = hdTable.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn."); return; }
        try {
            service.phatHanhHoaDon(sel.maHoaDon);
            refreshData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể phát hành", JOptionPane.WARNING_MESSAGE); }
    }

    private void recordPayment() {
        HoaDon sel = hdTable.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn."); return; }
        try {
            BigDecimal amt = new BigDecimal(txtPayAmount.getText().trim());
            service.recordPayment(sel.maHoaDon, amt, String.valueOf(cboMethod.getSelectedItem()), "Thu trên Swing Desktop");
            refreshData();
            JOptionPane.showMessageDialog(this, "Đã ghi nhận thanh toán thành công.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thanh toán", JOptionPane.WARNING_MESSAGE); }
    }
}
