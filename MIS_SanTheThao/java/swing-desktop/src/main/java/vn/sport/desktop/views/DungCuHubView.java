package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Màn hình 11 (Kho dụng cụ), 12 (Cho thuê dụng cụ), 13 (Trả dụng cụ) và 14 (Xử lý dụng cụ hư hỏng).
 */
public class DungCuHubView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();

    private final PaginatedTablePanel<DungCu> tblKho;
    private final PaginatedTablePanel<ThueDungCu> tblRent;
    private final PaginatedTablePanel<ThueDungCu> tblDamage;

    private final JComboBox<DatSan> cboBooking = new JComboBox<>();
    private final JComboBox<DungCu> cboEquip = new JComboBox<>();
    private final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JTextField txtNote = new JTextField(14);

    private List<CumSan> clusters = List.of();

    public DungCuHubView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblKho = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", d -> d.maDungCu, Integer.class),
                new ModernTableModel.ColumnDef<>("Cụm sân", d -> d.tenCum),
                new ModernTableModel.ColumnDef<>("Tên dụng cụ", d -> d.tenDungCu),
                new ModernTableModel.ColumnDef<>("Loại", d -> d.loaiDungCu),
                new ModernTableModel.ColumnDef<>("Tổng", d -> d.soLuongTong, Integer.class),
                new ModernTableModel.ColumnDef<>("Khả dụng", d -> d.soLuongKhaDung, Integer.class),
                new ModernTableModel.ColumnDef<>("Giá thuê", d -> FormatUtils.currency(d.donGiaThue)),
                new ModernTableModel.ColumnDef<>("Bồi thường", d -> FormatUtils.currency(d.giaBoiThuong)),
                new ModernTableModel.ColumnDef<>("Trạng thái", d -> Boolean.TRUE.equals(d.trangThai) ? "Đang bật" : "Ngưng")
        ), "KhoDungCu", "Danh sách Kho Dụng cụ");
        tblKho.setFilterOptions("VotCauLong", "VotPickleball", "Giay", "BongCau", "PhuKien");
        tblKho.setMatchers(
                (d, kw) -> d.tenDungCu.toLowerCase().contains(kw) || d.tenCum.toLowerCase().contains(kw),
                (d, opt) -> opt.equals(d.loaiDungCu));

        JButton btnAdd = ThemeManager.primaryButton("+ Thêm dụng cụ");
        JButton btnEdit = ThemeManager.secondaryButton("Sửa kho/giá");
        JButton btnDel = ThemeManager.dangerButton("Xóa");
        Runnable onEditEq = () -> {
            DungCu sel = tblKho.requireSelected("dụng cụ");
            if (sel != null && EntityDialogs.showDungCuDialog(this, service, sel, clusters)) refreshData();
        };
        btnAdd.addActionListener(e -> { if (EntityDialogs.showDungCuDialog(this, service, null, clusters)) refreshData(); });
        btnEdit.addActionListener(e -> onEditEq.run());
        tblKho.setOnDoubleClick(onEditEq);
        btnDel.addActionListener(e -> {
            DungCu sel = tblKho.requireSelected("dụng cụ");
            if (sel != null && JOptionPane.showConfirmDialog(this, "Xóa dụng cụ " + sel.tenDungCu + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                NavigationController.runAsync(this, statusLabel, () -> { service.deleteDungCu(sel.maDungCu); return null; }, v -> refreshData());
            }
        });
        tblKho.getToolbar().add(btnAdd); tblKho.getToolbar().add(btnEdit); tblKho.getToolbar().add(btnDel);

        tblRent = createRentalTable("ThueTraDungCu");
        JButton btnTra = ThemeManager.primaryButton("Trả nguyên vẹn (DaTra)");
        JButton btnHong = ThemeManager.dangerButton("Báo hư hỏng/mất (HuHong)");
        JButton btnHuy = ThemeManager.secondaryButton("Hủy thuê (Huy)");
        btnTra.addActionListener(e -> returnSelected("DaTra"));
        btnHong.addActionListener(e -> returnSelected("HuHong"));
        btnHuy.addActionListener(e -> returnSelected("Huy"));
        tblRent.getToolbar().add(btnTra); tblRent.getToolbar().add(btnHong); tblRent.getToolbar().add(btnHuy);

        JPanel rentBar = new JPanel(new vn.sport.desktop.components.WrapLayout(FlowLayout.LEFT, 6, 4));
        rentBar.add(new JLabel("Phiếu đặt:")); rentBar.add(cboBooking);
        rentBar.add(new JLabel("Dụng cụ:")); rentBar.add(cboEquip);
        rentBar.add(new JLabel("SL:")); rentBar.add(spnQty);
        rentBar.add(new JLabel("Ghi chú:")); rentBar.add(txtNote);
        JButton btnRentNow = ThemeManager.primaryButton("Giao thuê dụng cụ");
        btnRentNow.addActionListener(e -> doRent());
        rentBar.add(btnRentNow);

        JPanel rentTab = new JPanel(new BorderLayout(0, 6));
        rentTab.setOpaque(false);
        rentTab.add(rentBar, BorderLayout.NORTH);
        rentTab.add(tblRent, BorderLayout.CENTER);

        tblDamage = createRentalTable("DungCuHuHong");
        tabs.addTab("Kho dụng cụ", tblKho);
        tabs.addTab("Cho thuê & Trả dụng cụ", rentTab);
        tabs.addTab("Xử lý dụng cụ hư hỏng", tblDamage);
        add(tabs, BorderLayout.CENTER);
    }

    public void selectTab(int idx) { if (idx >= 0 && idx < tabs.getTabCount()) tabs.setSelectedIndex(idx); }

    private PaginatedTablePanel<ThueDungCu> createRentalTable(String exportName) {
        PaginatedTablePanel<ThueDungCu> p = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã thuê", r -> r.maThue, Integer.class),
                new ModernTableModel.ColumnDef<>("Phiếu đặt", r -> r.maPhieuDat),
                new ModernTableModel.ColumnDef<>("Dụng cụ", r -> r.tenDungCu),
                new ModernTableModel.ColumnDef<>("SL", r -> r.soLuong, Integer.class),
                new ModernTableModel.ColumnDef<>("Đơn giá", r -> FormatUtils.currency(r.donGiaApDung)),
                new ModernTableModel.ColumnDef<>("Giao lúc", r -> FormatUtils.dateTime(r.thoiGianGiao)),
                new ModernTableModel.ColumnDef<>("Trả lúc", r -> FormatUtils.dateTime(r.thoiGianTra)),
                new ModernTableModel.ColumnDef<>("Trạng thái", r -> FormatUtils.statusLabel(r.trangThai)),
                new ModernTableModel.ColumnDef<>("Ghi chú", r -> r.ghiChu)
        ), exportName, "Danh sách Thuê & Hoàn trả Dụng cụ");
        p.setFilterOptions("DangThue", "DaTra", "HuHong", "Huy");
        p.setMatchers(
                (r, kw) -> r.maPhieuDat.toLowerCase().contains(kw) || r.tenDungCu.toLowerCase().contains(kw),
                (r, opt) -> opt.equals(r.trangThai));
        return p;
    }

    private void doRent() {
        DatSan ds = (DatSan) cboBooking.getSelectedItem();
        DungCu dc = (DungCu) cboEquip.getSelectedItem();
        if (ds == null || dc == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu đặt sân và dụng cụ.");
            return;
        }
        int qty = ((Number) spnQty.getValue()).intValue();
        NavigationController.runAsync(this, statusLabel,
                () -> service.rentDungCu(ds.maDatSan, dc.maDungCu, qty, txtNote.getText().trim()),
                r -> { JOptionPane.showMessageDialog(this, "Đã giao thuê " + qty + " " + dc.tenDungCu); refreshData(); });
    }

    private void returnSelected(String status) {
        ThueDungCu sel = tblRent.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lượt thuê trong bảng.");
            return;
        }
        String note = "HuHong".equals(status) ? "Ghi nhận hư hỏng/mất để tính bồi thường" : "Hoàn trả dụng cụ";
        NavigationController.runAsync(this, statusLabel, () -> service.returnDungCu(sel.maThue, status, note), r -> refreshData());
    }

    @Override public String getBreadcrumbTitle() { return "Dụng cụ / Kho, Cho thuê, Trả & Xử lý hư hỏng"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<CumSan> cs = service.listCumSan();
            List<DungCu> inv = service.listDungCu(null);
            List<ThueDungCu> allR = service.listThueDungCu(null);
            List<DatSan> bks = service.listDatSan(null);
            return new Object[]{cs, inv, allR, bks};
        }, res -> {
            clusters = (List<CumSan>) res[0];
            List<DungCu> inv = (List<DungCu>) res[1];
            List<ThueDungCu> allR = (List<ThueDungCu>) res[2];
            List<DatSan> bks = (List<DatSan>) res[3];

            tblKho.setData(inv);
            tblRent.setData(allR);
            tblDamage.setData(allR.stream().filter(r -> "HuHong".equals(r.trangThai)).toList());

            cboBooking.removeAllItems();
            bks.stream().filter(b -> !"Huy".equals(b.trangThai) && !"HoanThanh".equals(b.trangThai)).forEach(cboBooking::addItem);
            cboEquip.removeAllItems();
            inv.stream().filter(d -> Boolean.TRUE.equals(d.trangThai) && d.soLuongKhaDung > 0).forEach(cboEquip::addItem);
        });
    }
}
