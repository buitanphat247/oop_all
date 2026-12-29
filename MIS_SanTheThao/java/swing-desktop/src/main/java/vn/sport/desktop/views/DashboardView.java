package vn.sport.desktop.views;

import vn.sport.desktop.charts.SportChartFactory;
import vn.sport.desktop.components.KpiCardPanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.models.SportModels.DashboardSummary;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Màn hình 02: Dashboard tổng quan (12 chỉ số KPI + 5 biểu đồ JFreeChart tính từ dữ liệu thực).
 */
public class DashboardView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;

    private final KpiCardPanel kpiCum = new KpiCardPanel("Tổng số cụm sân", ThemeManager.PRIMARY);
    private final KpiCardPanel kpiTongSan = new KpiCardPanel("Tổng số sân", ThemeManager.SECONDARY);
    private final KpiCardPanel kpiSanTrong = new KpiCardPanel("Sân đang trống", ThemeManager.ACCENT);
    private final KpiCardPanel kpiSanDung = new KpiCardPanel("Sân đang sử dụng", ThemeManager.STATUS_INFO);
    private final KpiCardPanel kpiBaoTri = new KpiCardPanel("Sân đang bảo trì", ThemeManager.STATUS_WARNING);
    private final KpiCardPanel kpiLuotDat = new KpiCardPanel("Lượt đặt hôm nay", ThemeManager.PRIMARY);
    private final KpiCardPanel kpiKhach = new KpiCardPanel("Số khách hàng", ThemeManager.SECONDARY);
    private final KpiCardPanel kpiDungCu = new KpiCardPanel("Dụng cụ đang thuê", ThemeManager.STATUS_INFO);
    private final KpiCardPanel kpiDtHomNay = new KpiCardPanel("Doanh thu hôm nay", ThemeManager.STATUS_SUCCESS);
    private final KpiCardPanel kpiDtThang = new KpiCardPanel("Doanh thu tháng", ThemeManager.STATUS_SUCCESS);
    private final KpiCardPanel kpiCongNo = new KpiCardPanel("Tổng công nợ", ThemeManager.STATUS_ERROR);
    private final KpiCardPanel kpiTyLe = new KpiCardPanel("Tỷ lệ sử dụng sân", ThemeManager.ACCENT);

    private final JPanel chartsGrid = new JPanel(new GridLayout(2, 3, 12, 12));

    public DashboardView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(3, 4, 10, 10));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiCum); kpiGrid.add(kpiTongSan); kpiGrid.add(kpiSanTrong); kpiGrid.add(kpiSanDung);
        kpiGrid.add(kpiBaoTri); kpiGrid.add(kpiLuotDat); kpiGrid.add(kpiKhach); kpiGrid.add(kpiDungCu);
        kpiGrid.add(kpiDtHomNay); kpiGrid.add(kpiDtThang); kpiGrid.add(kpiCongNo); kpiGrid.add(kpiTyLe);

        chartsGrid.setOpaque(false);
        add(kpiGrid, BorderLayout.NORTH);
        add(new JScrollPane(chartsGrid), BorderLayout.CENTER);
    }

    @Override
    public String getBreadcrumbTitle() {
        return "Trang chủ / Dashboard tổng quan";
    }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            String refDate = "2026-12-29";
            DashboardSummary s = service.computeDashboardSummary(refDate);
            Map<Integer, BigDecimal> rev12 = service.revenueByMonth(2026);
            Map<String, BigDecimal> revType = service.revenueByCourtType();
            Map<String, Integer> bookTrend = service.bookingsByRecentDays(2026);
            Map<String, Integer> topEquip = service.getSession().isStaff() ? service.topRentedEquipment(6) : Map.of();
            return new Object[]{s, rev12, revType, bookTrend, topEquip};
        }, res -> {
            DashboardSummary s = (DashboardSummary) res[0];
            @SuppressWarnings("unchecked") Map<Integer, BigDecimal> rev12 = (Map<Integer, BigDecimal>) res[1];
            @SuppressWarnings("unchecked") Map<String, BigDecimal> revType = (Map<String, BigDecimal>) res[2];
            @SuppressWarnings("unchecked") Map<String, Integer> bookTrend = (Map<String, Integer>) res[3];
            @SuppressWarnings("unchecked") Map<String, Integer> topEquip = (Map<String, Integer>) res[4];

            kpiCum.setValue(String.valueOf(s.tongCumSan), "Cụm đang khai thác");
            kpiTongSan.setValue(String.valueOf(s.tongSan), "Cầu lông & Pickleball");
            kpiSanTrong.setValue(String.valueOf(s.sanTrongHomNay), "Sẵn sàng nhận lịch");
            kpiSanDung.setValue(String.valueOf(s.sanDangSuDung), "Đang có khách / Đã chốt");
            kpiBaoTri.setValue(String.valueOf(s.sanBaoTri), "Tạm ngưng phục vụ");
            kpiLuotDat.setValue(String.valueOf(s.luotDatHomNay), "Ngày tham chiếu 29/12/2026");
            kpiKhach.setValue(String.valueOf(s.soKhachHang), "Hồ sơ khách hàng");
            kpiDungCu.setValue(String.valueOf(s.dungCuDangThue), "Đang giao tại sân");
            kpiDtHomNay.setValue(FormatUtils.currency(s.doanhThuHomNay), "Thực thu trong ngày");
            kpiDtThang.setValue(FormatUtils.currency(s.doanhThuThang), "Thực thu tháng 12/2026");
            kpiCongNo.setValue(FormatUtils.currency(s.tongCongNo), "Hóa đơn còn dư nợ");
            kpiTyLe.setValue(String.format("%.1f%%", s.tyLeSuDungPhanTram), "Hiệu suất sân sẵn sàng");

            for (KpiCardPanel card : new KpiCardPanel[]{kpiCum, kpiTongSan, kpiSanTrong, kpiSanDung, kpiBaoTri, kpiLuotDat, kpiKhach, kpiDungCu, kpiDtHomNay, kpiDtThang, kpiCongNo, kpiTyLe}) {
                card.refreshTheme();
            }

            chartsGrid.removeAll();
            chartsGrid.add(SportChartFactory.createRevenueBarChart(2026, rev12));
            chartsGrid.add(SportChartFactory.createUtilizationPieChart(s.sanTrongHomNay, s.sanDangSuDung, s.sanBaoTri));
            chartsGrid.add(SportChartFactory.createBookingsLineChart(bookTrend));
            chartsGrid.add(SportChartFactory.createCourtTypePieChart(revType));
            chartsGrid.add(SportChartFactory.createTopEquipmentBarChart(topEquip));
            chartsGrid.revalidate();
            chartsGrid.repaint();
        });
    }
}
