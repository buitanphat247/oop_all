package vn.nhatro.desktop.views;

import vn.nhatro.desktop.components.PaginatedTablePanel;
import vn.nhatro.desktop.dialogs.EntityDialogs;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Ghi chỉ số điện nước (kiểm tra chỉ số mới >= cũ) &amp; Xem lịch sử tiêu thụ điện nước theo tháng/năm.
 */
public class ChiSoDienNuocView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final PaginatedTablePanel<ChiSoDienNuoc> tablePanel;

    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboPhong = new JComboBox<>();
    private final JSpinner spThang = new JSpinner(new SpinnerNumberModel(LocalDate.now().getMonthValue(), 1, 12, 1));
    private final JSpinner spNam = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2020, 2035, 1));
    private final JSpinner spDienCu = new JSpinner(new SpinnerNumberModel(1200, 0, 999999, 10));
    private final JSpinner spDienMoi = new JSpinner(new SpinnerNumberModel(1350, 0, 999999, 10));
    private final JSpinner spNuocCu = new JSpinner(new SpinnerNumberModel(120, 0, 99999, 2));
    private final JSpinner spNuocMoi = new JSpinner(new SpinnerNumberModel(132, 0, 99999, 2));

    public ChiSoDienNuocView(RentalBusinessService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(8, 12, 8, 12));

        tablePanel = new PaginatedTablePanel<>(
                "chi_so_dien_nuoc",
                new String[]{"Mã", "Khu trọ", "Phòng", "Tháng/Năm", "Điện cũ", "Điện mới", "Tiêu thụ (kWh)", "Nước cũ", "Nước mới", "Khối (m3)", "Người ghi"},
                c -> new Object[]{c.maChiSo, c.tenKhu, c.soPhong, c.thang + "/" + c.nam, c.dienCu, c.dienMoi, c.soKwh, c.nuocCu, c.nuocMoi, c.soKhoiNuoc, c.nguoiGhi},
                "2026", "2025", "2024");
        tablePanel.setPredicates(
                (c, kw) -> c.soPhong.toLowerCase().contains(kw) || c.tenKhu.toLowerCase().contains(kw),
                (c, opt) -> String.valueOf(c.nam).equals(opt));

        buildUi();
    }

    private void buildUi() {
        JPanel recordBox = new JPanel(new vn.nhatro.desktop.components.WrapLayout(FlowLayout.LEFT, 8, 6));
        recordBox.setBorder(BorderFactory.createTitledBorder("Ghi chỉ số điện / nước mới"));
        JButton btnSave = ThemeManager.primaryButton("Ghi chỉ số");
        btnSave.addActionListener(e -> recordSingle());

        recordBox.add(new JLabel("Phòng:")); recordBox.add(cboPhong);
        recordBox.add(new JLabel("Tháng:")); recordBox.add(spThang);
        recordBox.add(new JLabel("Năm:")); recordBox.add(spNam);
        recordBox.add(new JLabel("Điện cũ:")); recordBox.add(spDienCu);
        recordBox.add(new JLabel("Điện mới:")); recordBox.add(spDienMoi);
        recordBox.add(new JLabel("Nước cũ:")); recordBox.add(spNuocCu);
        recordBox.add(new JLabel("Nước mới:")); recordBox.add(spNuocMoi);
        recordBox.add(btnSave);

        add(recordBox, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            List<Phong> rooms;
            List<ChiSoDienNuoc> readings;

            @Override protected Void doInBackground() throws Exception {
                rooms = service.listPhong(null);
                readings = service.listAllChiSo();
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    cboPhong.removeAllItems();
                    for (Phong p : rooms) cboPhong.addItem(new EntityDialogs.ComboItem<>(p.maPhong, p.tenKhu + " - " + p.soPhong));
                    tablePanel.setData(readings);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ChiSoDienNuocView.this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void recordSingle() {
        EntityDialogs.ComboItem<Integer> p = (EntityDialogs.ComboItem<Integer>) cboPhong.getSelectedItem();
        if (p == null) return;
        ChiSoDienNuoc item = new ChiSoDienNuoc();
        item.maPhong = p.value();
        item.thang = ((Number) spThang.getValue()).intValue();
        item.nam = ((Number) spNam.getValue()).intValue();
        item.dienCu = ((Number) spDienCu.getValue()).intValue();
        item.dienMoi = ((Number) spDienMoi.getValue()).intValue();
        item.nuocCu = ((Number) spNuocCu.getValue()).intValue();
        item.nuocMoi = ((Number) spNuocMoi.getValue()).intValue();
        try {
            service.recordBatchChiSo(List.of(item));
            refreshData();
            JOptionPane.showMessageDialog(this, "Đã lưu chỉ số điện nước thành công.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Chỉ số không hợp lệ", JOptionPane.WARNING_MESSAGE);
        }
    }
}
