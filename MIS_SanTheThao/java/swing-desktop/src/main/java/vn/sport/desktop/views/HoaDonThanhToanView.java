package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.HoaDon;
import vn.sport.desktop.models.SportModels.ThanhToan;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Màn hình 15 (Quản lý hóa đơn), 16 (Chi tiết hóa đơn) và 17 (Quản lý thanh toán & Công nợ).
 */
public class HoaDonThanhToanView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();

    private final PaginatedTablePanel<HoaDon> tblHoaDon;
    private final PaginatedTablePanel<ThanhToan> tblThanhToan;

    public HoaDonThanhToanView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblHoaDon = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã HĐ", h -> h.maHoaDon, Integer.class),
                new ModernTableModel.ColumnDef<>("Phiếu đặt", h -> h.maPhieuDat),
                new ModernTableModel.ColumnDef<>("Khách hàng", h -> h.tenKhachHang),
                new ModernTableModel.ColumnDef<>("Ngày lập", h -> FormatUtils.dateTime(h.ngayLap)),
                new ModernTableModel.ColumnDef<>("Hạn TT", h -> FormatUtils.date(h.hanThanhToan)),
                new ModernTableModel.ColumnDef<>("Tổng tiền", h -> FormatUtils.currency(h.tongTien)),
                new ModernTableModel.ColumnDef<>("Đã thu", h -> FormatUtils.currency(h.daThu)),
                new ModernTableModel.ColumnDef<>("Còn nợ", h -> FormatUtils.currency(h.conNo)),
                new ModernTableModel.ColumnDef<>("Trạng thái", h -> FormatUtils.statusLabel(h.trangThai))
        ), "HoaDon", "Danh sách Hóa đơn");
        tblHoaDon.setFilterOptions("Còn nợ", "Đã trả đủ", "Nháp");
        tblHoaDon.setMatchers(
                (h, kw) -> h.maPhieuDat.toLowerCase().contains(kw) || h.tenKhachHang.toLowerCase().contains(kw) || String.valueOf(h.maHoaDon).equals(kw),
                (h, opt) -> switch (opt) {
                    case "Còn nợ" -> "DaPhatHanh".equals(h.trangThai) && h.conNo.compareTo(BigDecimal.ZERO) > 0;
                    case "Đã trả đủ" -> "DaPhatHanh".equals(h.trangThai) && h.conNo.compareTo(BigDecimal.ZERO) == 0;
                    case "Nháp" -> "Nhap".equals(h.trangThai);
                    default -> true;
                });

        JButton btnDetail = ThemeManager.secondaryButton("Xem chi tiết hóa đơn");
        btnDetail.addActionListener(e -> openDetail());
        tblHoaDon.setOnDoubleClick(this::openDetail);
        tblHoaDon.getToolbar().add(btnDetail);

        if (service.getSession().isStaff()) {
            JButton btnPay = ThemeManager.primaryButton("Thu tiền / Tất toán");
            btnPay.addActionListener(e -> openPayment());
            tblHoaDon.getToolbar().add(btnPay);
        }

        tblThanhToan = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã TT", t -> t.maThanhToan, Integer.class),
                new ModernTableModel.ColumnDef<>("Mã HĐ", t -> t.maHoaDon, Integer.class),
                new ModernTableModel.ColumnDef<>("Mã biên lai", t -> t.maBienLai),
                new ModernTableModel.ColumnDef<>("Số tiền", t -> FormatUtils.currency(t.soTien)),
                new ModernTableModel.ColumnDef<>("Phương thức", t -> FormatUtils.statusLabel(t.phuongThuc)),
                new ModernTableModel.ColumnDef<>("Ngày thu", t -> FormatUtils.dateTime(t.ngayThanhToan)),
                new ModernTableModel.ColumnDef<>("Người thu", t -> t.nguoiThu),
                new ModernTableModel.ColumnDef<>("Ghi chú", t -> t.ghiChu)
        ), "ThanhToan", "Lịch sử Giao dịch Thanh toán");
        tblThanhToan.setFilterOptions("TienMat", "ChuyenKhoan", "ViDienTu");
        tblThanhToan.setMatchers(
                (t, kw) -> t.maBienLai.toLowerCase().contains(kw) || (t.nguoiThu != null && t.nguoiThu.toLowerCase().contains(kw)),
                (t, opt) -> opt.equals(t.phuongThuc));

        tabs.addTab("Hóa đơn & Công nợ", tblHoaDon);
        tabs.addTab("Lịch sử Thanh toán", tblThanhToan);
        add(tabs, BorderLayout.CENTER);
    }

    public void selectTab(int idx) { if (idx >= 0 && idx < tabs.getTabCount()) tabs.setSelectedIndex(idx); }

    private void openDetail() {
        HoaDon sel = tblHoaDon.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn."); return; }
        NavigationController.runAsync(this, statusLabel, () -> service.getHoaDonDetail(sel.maHoaDon),
                detail -> EntityDialogs.showHoaDonDetailDialog(this, detail));
    }

    private void openPayment() {
        HoaDon sel = tblHoaDon.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần thu."); return; }
        if (sel.conNo.compareTo(BigDecimal.ZERO) <= 0) { JOptionPane.showMessageDialog(this, "Hóa đơn đã thanh toán đủ."); return; }
        if (EntityDialogs.showThuTienDialog(this, service, sel)) refreshData();
    }

    @Override public String getBreadcrumbTitle() { return "Tài chính / Hóa đơn, Chi tiết & Thanh toán"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<HoaDon> invs = service.listHoaDon();
            List<ThanhToan> pays = service.getSession().isStaff() ? service.listThanhToan() : List.of();
            return new Object[]{invs, pays};
        }, res -> {
            tblHoaDon.setData((List<HoaDon>) res[0]);
            tblThanhToan.setData((List<ThanhToan>) res[1]);
        });
    }
}
