package vn.sport.desktop.views;

import vn.sport.desktop.charts.SportChartFactory;
import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.models.SportModels.DatSan;
import vn.sport.desktop.models.SportModels.HoaDon;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

/**
 * Màn hình 22: Báo cáo thống kê MIS (Q01–Q30) theo năm/tháng + 4 biểu đồ + xuất CSV/Excel/PDF.
 */
public class BaoCaoThongKeView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JSpinner spnYear = new JSpinner(new SpinnerNumberModel(2026, 2020, 2035, 1));
    private final JPanel chartsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
    private final PaginatedTablePanel<HoaDon> tblCongNo;

    public BaoCaoThongKeView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout(0, 10));
        setOpaque(false);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topBar.add(new JLabel("Năm báo cáo MIS:"));
        topBar.add(spnYear);
        JButton btnLoad = ThemeManager.primaryButton("Tổng hợp báo cáo");
        btnLoad.addActionListener(e -> refreshData());
        topBar.add(btnLoad);

        chartsPanel.setOpaque(false);
        chartsPanel.setPreferredSize(new Dimension(0, 270));

        tblCongNo = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã HĐ", h -> h.maHoaDon, Integer.class),
                new ModernTableModel.ColumnDef<>("Mã phiếu đặt", h -> h.maPhieuDat),
                new ModernTableModel.ColumnDef<>("Khách hàng", h -> h.tenKhachHang),
                new ModernTableModel.ColumnDef<>("Hạn TT", h -> FormatUtils.date(h.hanThanhToan)),
                new ModernTableModel.ColumnDef<>("Tổng tiền", h -> FormatUtils.currency(h.tongTien)),
                new ModernTableModel.ColumnDef<>("Đã thu", h -> FormatUtils.currency(h.daThu)),
                new ModernTableModel.ColumnDef<>("Còn nợ", h -> FormatUtils.currency(h.conNo))
        ), "BaoCaoCongNo", "Báo cáo Hóa đơn còn dư nợ (Q22-Q23)");
        tblCongNo.setMatchers(
                (h, kw) -> h.maPhieuDat.toLowerCase().contains(kw) || h.tenKhachHang.toLowerCase().contains(kw),
                (h, opt) -> true);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(chartsPanel, BorderLayout.NORTH);
        center.add(tblCongNo, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    @Override public String getBreadcrumbTitle() { return "Báo cáo / Thống kê MIS 12 tháng, Công nợ & Cơ cấu"; }

    @Override
    public void refreshData() {
        int year = ((Number) spnYear.getValue()).intValue();
        NavigationController.runAsync(this, statusLabel, () -> {
            Map<Integer, BigDecimal> rev = service.revenueByMonth(year);
            Map<String, BigDecimal> byType = service.revenueByCourtType();
            Map<String, Integer> topEq = service.topRentedEquipment(6);
            List<HoaDon> debts = service.listHoaDon().stream()
                    .filter(h -> "DaPhatHanh".equals(h.trangThai) && h.conNo.compareTo(BigDecimal.ZERO) > 0)
                    .toList();
            return new Object[]{rev, byType, topEq, debts};
        }, res -> {
            chartsPanel.removeAll();
            chartsPanel.add(SportChartFactory.createRevenueBarChart(year, (Map<Integer, BigDecimal>) res[0]));
            chartsPanel.add(SportChartFactory.createCourtTypePieChart((Map<String, BigDecimal>) res[1]));
            chartsPanel.add(SportChartFactory.createTopEquipmentBarChart((Map<String, Integer>) res[2]));
            chartsPanel.revalidate();
            chartsPanel.repaint();
            tblCongNo.setData((List<HoaDon>) res[3]);
        });
    }
}
