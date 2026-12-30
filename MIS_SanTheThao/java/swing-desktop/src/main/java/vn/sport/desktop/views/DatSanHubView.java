package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;
import vn.sport.desktop.utils.ValidatorUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Màn hình 07 (Lịch đặt sân ngày), 08 (Tìm sân trống), 09 (Tạo phiếu đặt) và 10 (Quản lý đặt sân).
 */
public class DatSanHubView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();

    private final PaginatedTablePanel<SanTheThao> tblAvailable;
    private final PaginatedTablePanel<DatSan> tblBookings;
    private final PaginatedTablePanel<DatSan> tblDaySchedule;

    private final JComboBox<CumSan> cboCum = new JComboBox<>();
    private final JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Tất cả", "CauLong", "Pickleball"});
    private final JTextField txtNgay = new JTextField("2026-12-30", 10);
    private final JTextField txtBd = new JTextField("17:00:00", 8);
    private final JTextField txtKt = new JTextField("19:00:00", 8);

    private final JComboBox<KhachHang> cboKhach = new JComboBox<>();
    private final JTextField txtCoc = new JTextField("100000", 8);
    private final JComboBox<DungCu> cboDungCuKem = new JComboBox<>();
    private final JSpinner spnSlKem = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
    private final JTextField txtGhiChu = new JTextField(14);
    private final JTextField txtScheduleDate = new JTextField("2026-12-29", 10);

    public DatSanHubView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblAvailable = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", s -> s.maSan, Integer.class),
                new ModernTableModel.ColumnDef<>("Cụm sân", s -> s.tenCum),
                new ModernTableModel.ColumnDef<>("Mã sân", s -> s.maSoSan),
                new ModernTableModel.ColumnDef<>("Loại sân", s -> FormatUtils.statusLabel(s.loaiSan)),
                new ModernTableModel.ColumnDef<>("Giá cơ bản", s -> FormatUtils.currency(s.giaCoBan)),
                new ModernTableModel.ColumnDef<>("Mô tả", s -> s.moTa)
        ), "SanTrong", "Danh sách Sân còn trống");
        tblAvailable.setMatchers((s, kw) -> s.maSoSan.toLowerCase().contains(kw) || s.tenCum.toLowerCase().contains(kw), (s, o) -> true);

        tblBookings = createBookingTable("DanhSachDatSan");
        tblDaySchedule = createBookingTable("LichDatSanNgay");

        tabs.addTab("Tìm sân trống & Tạo phiếu", buildSearchAndCreateTab());
        tabs.addTab("Quản lý danh sách đặt sân", tblBookings);
        tabs.addTab("Lịch sân theo ngày (Q12)", buildScheduleTab());
        add(tabs, BorderLayout.CENTER);
    }

    public void selectTab(int idx) { if (idx >= 0 && idx < tabs.getTabCount()) tabs.setSelectedIndex(idx); }

    private PaginatedTablePanel<DatSan> createBookingTable(String exportName) {
        PaginatedTablePanel<DatSan> p = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", d -> d.maDatSan, Integer.class),
                new ModernTableModel.ColumnDef<>("Mã phiếu", d -> d.maPhieuDat),
                new ModernTableModel.ColumnDef<>("Cụm / Sân", d -> d.tenCum + " (" + d.maSoSan + ")"),
                new ModernTableModel.ColumnDef<>("Khách hàng", d -> d.tenKhachHang),
                new ModernTableModel.ColumnDef<>("SĐT", d -> d.soDienThoai),
                new ModernTableModel.ColumnDef<>("Ngày đặt", d -> FormatUtils.date(d.ngayDat)),
                new ModernTableModel.ColumnDef<>("Khung giờ", d -> FormatUtils.time(d.gioBatDau) + " - " + FormatUtils.time(d.gioKetThuc)),
                new ModernTableModel.ColumnDef<>("Tiền sân", d -> FormatUtils.currency(d.tienSan)),
                new ModernTableModel.ColumnDef<>("Cọc", d -> FormatUtils.currency(d.tienCoc)),
                new ModernTableModel.ColumnDef<>("Trạng thái", d -> FormatUtils.statusLabel(d.trangThai))
        ), exportName, "Danh sách Đặt sân");
        p.setFilterOptions("ChoXacNhan", "DaXacNhan", "DangChoi", "HoanThanh", "Huy");
        p.setMatchers(
                (d, kw) -> d.maPhieuDat.toLowerCase().contains(kw) || d.tenKhachHang.toLowerCase().contains(kw) || d.soDienThoai.contains(kw) || d.maSoSan.toLowerCase().contains(kw),
                (d, opt) -> opt.equals(d.trangThai));

        if (service.getSession().isStaff()) {
            JButton btnConfirm = ThemeManager.secondaryButton("Xác nhận");
            JButton btnCheckIn = ThemeManager.secondaryButton("Check-in (Đang chơi)");
            JButton btnDone = ThemeManager.primaryButton("Hoàn thành");
            JButton btnInv = ThemeManager.primaryButton("Lập Hóa đơn");
            btnConfirm.addActionListener(e -> changeStatus(p.getSelectedItem(), "DaXacNhan"));
            btnCheckIn.addActionListener(e -> changeStatus(p.getSelectedItem(), "DangChoi"));
            btnDone.addActionListener(e -> changeStatus(p.getSelectedItem(), "HoanThanh"));
            btnInv.addActionListener(e -> {
                DatSan sel = p.getSelectedItem();
                if (sel != null && EntityDialogs.showCreateInvoiceDialog(this, service, sel)) refreshData();
            });
            p.getToolbar().add(btnConfirm); p.getToolbar().add(btnCheckIn); p.getToolbar().add(btnDone); p.getToolbar().add(btnInv);
        }
        JButton btnCancel = ThemeManager.dangerButton("Hủy phiếu");
        btnCancel.addActionListener(e -> {
            DatSan sel = p.getSelectedItem();
            if (sel != null && JOptionPane.showConfirmDialog(this, "Hủy phiếu " + sel.maPhieuDat + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                changeStatus(sel, "Huy");
            }
        });
        p.getToolbar().add(btnCancel);
        return p;
    }

    private JPanel buildSearchAndCreateTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JPanel searchBar = new JPanel(new vn.sport.desktop.components.WrapLayout(FlowLayout.LEFT, 6, 4));
        searchBar.add(new JLabel("Cụm:")); searchBar.add(cboCum);
        searchBar.add(new JLabel("Loại:")); searchBar.add(cboLoai);
        searchBar.add(new JLabel("Ngày:")); searchBar.add(txtNgay);
        searchBar.add(new JLabel("Từ:")); searchBar.add(txtBd);
        searchBar.add(new JLabel("Đến:")); searchBar.add(txtKt);
        JButton btnSearch = ThemeManager.primaryButton("Tìm sân trống");
        btnSearch.addActionListener(e -> findAvailable());
        searchBar.add(btnSearch);

        JPanel createBar = new JPanel(new vn.sport.desktop.components.WrapLayout(FlowLayout.LEFT, 6, 4));
        createBar.add(new JLabel("Khách:")); createBar.add(cboKhach);
        createBar.add(new JLabel("Cọc:")); createBar.add(txtCoc);
        createBar.add(new JLabel("Dụng cụ:")); createBar.add(cboDungCuKem);
        createBar.add(new JLabel("SL:")); createBar.add(spnSlKem);
        createBar.add(new JLabel("Ghi chú:")); createBar.add(txtGhiChu);
        JButton btnBook = ThemeManager.primaryButton("Đặt sân đang chọn");
        btnBook.addActionListener(e -> createBooking());
        createBar.add(btnBook);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(tblAvailable, BorderLayout.CENTER);
        panel.add(createBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildScheduleTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel bar = new JPanel(new vn.sport.desktop.components.WrapLayout(FlowLayout.LEFT, 8, 4));
        bar.add(new JLabel("Ngày lịch sân (YYYY-MM-DD):"));
        bar.add(txtScheduleDate);
        JButton btnLoad = ThemeManager.primaryButton("Xem lịch ngày");
        btnLoad.addActionListener(e -> loadScheduleForDate());
        bar.add(btnLoad);
        p.add(bar, BorderLayout.NORTH);
        p.add(tblDaySchedule, BorderLayout.CENTER);
        return p;
    }

    private void findAvailable() {
        NavigationController.runAsync(this, statusLabel, () -> {
            CumSan cum = (CumSan) cboCum.getSelectedItem();
            Integer maCum = (cum != null && cum.maCum != null && cum.maCum > 0) ? cum.maCum : null;
            String loai = cboLoai.getSelectedIndex() > 0 ? (String) cboLoai.getSelectedItem() : null;
            String ng = ValidatorUtils.parseDate(txtNgay.getText(), "Ngày đặt").toString();
            String bd = ValidatorUtils.parseTime(txtBd.getText(), "Giờ bắt đầu").toString();
            if (bd.length() == 5) bd += ":00";
            String kt = ValidatorUtils.parseTime(txtKt.getText(), "Giờ kết thúc").toString();
            if (kt.length() == 5) kt += ":00";
            return service.findAvailableCourts(maCum, loai, ng, bd, kt);
        }, tblAvailable::setData);
    }

    private void createBooking() {
        SanTheThao selSan = tblAvailable.getSelectedItem();
        if (selSan == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sân còn trống trong bảng.");
            return;
        }
        KhachHang kh = (KhachHang) cboKhach.getSelectedItem();
        if (kh == null) {
            JOptionPane.showMessageDialog(this, "Chưa chọn hồ sơ khách hàng.");
            return;
        }
        NavigationController.runAsync(this, statusLabel, () -> {
            String ng = ValidatorUtils.parseDate(txtNgay.getText(), "Ngày đặt").toString();
            String bd = ValidatorUtils.parseTime(txtBd.getText(), "Giờ bắt đầu").toString();
            if (bd.length() == 5) bd += ":00";
            String kt = ValidatorUtils.parseTime(txtKt.getText(), "Giờ kết thúc").toString();
            if (kt.length() == 5) kt += ":00";
            BigDecimal coc = ValidatorUtils.parseNonNegativeMoney(txtCoc.getText(), "Tiền cọc");
            DungCu dc = (DungCu) cboDungCuKem.getSelectedItem();
            Integer maDc = (dc != null && dc.maDungCu != null && dc.maDungCu > 0) ? dc.maDungCu : null;
            int sl = ((Number) spnSlKem.getValue()).intValue();
            return service.createDatSan(selSan.maSan, kh.maKhachHang, ng, bd, kt, coc, txtGhiChu.getText().trim(), maDc, sl);
        }, created -> {
            JOptionPane.showMessageDialog(this, "Đặt sân thành công! Mã phiếu: " + created.maPhieuDat
                    + "\nTiền sân dự kiến: " + FormatUtils.currency(created.tienSan));
            refreshData();
        });
    }

    private void changeStatus(DatSan sel, String status) {
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu đặt sân.");
            return;
        }
        NavigationController.runAsync(this, statusLabel, () -> service.updateDatSanStatus(sel.maDatSan, status, null), d -> refreshData());
    }

    private void loadScheduleForDate() {
        NavigationController.runAsync(this, statusLabel, () -> service.listDatSan(txtScheduleDate.getText().trim()), tblDaySchedule::setData);
    }

    @Override public String getBreadcrumbTitle() { return "Đặt sân / Tìm sân trống, Tạo phiếu & Lịch sân"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<CumSan> cums = service.listCumSan();
            List<KhachHang> khs = service.searchKhachHang(null);
            List<DungCu> dcs = service.getSession().isStaff() ? service.listDungCu(null) : List.of();
            List<DatSan> allB = service.listDatSan(null);
            List<DatSan> dayB = service.listDatSan(txtScheduleDate.getText().trim());
            return new Object[]{cums, khs, dcs, allB, dayB};
        }, res -> {
            cboCum.removeAllItems();
            CumSan allC = new CumSan(); allC.maCum = 0; allC.tenCum = "-- Tất cả cụm --";
            cboCum.addItem(allC);
            for (CumSan c : (List<CumSan>) res[0]) cboCum.addItem(c);

            cboKhach.removeAllItems();
            for (KhachHang k : (List<KhachHang>) res[1]) cboKhach.addItem(k);

            cboDungCuKem.removeAllItems();
            DungCu noneDc = new DungCu(); noneDc.maDungCu = 0; noneDc.tenDungCu = "-- Không kèm --"; noneDc.soLuongKhaDung = 0;
            cboDungCuKem.addItem(noneDc);
            for (DungCu d : (List<DungCu>) res[2]) {
                if (Boolean.TRUE.equals(d.trangThai) && d.soLuongKhaDung > 0) cboDungCuKem.addItem(d);
            }

            tblBookings.setData((List<DatSan>) res[3]);
            tblDaySchedule.setData((List<DatSan>) res[4]);
            findAvailable();
        });
    }
}
