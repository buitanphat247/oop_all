package vn.nhatro.desktop.views;

import vn.nhatro.desktop.charts.RentalChartFactory;
import vn.nhatro.desktop.components.KpiCardPanel;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.FormatUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Dashboard tổng quan MIS Nhà Trọ: 12 thẻ KPI tinh gọn + 4 biểu đồ mềm mại (Bar, Donut, Spline).
 */
public class DashboardView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final KpiCardPanel kpiKhu = new KpiCardPanel("Tổng khu trọ", ThemeManager.PRIMARY, "Cụm nhà trọ");
    private final KpiCardPanel kpiPhong = new KpiCardPanel("Tổng số phòng", ThemeManager.PRIMARY, "Toàn hệ thống");
    private final KpiCardPanel kpiTrong = new KpiCardPanel("Phòng trống", ThemeManager.SUCCESS, "Sẵn sàng cho thuê");
    private final KpiCardPanel kpiDangThue = new KpiCardPanel("Phòng đang thuê", ThemeManager.SECONDARY, "Đang có cư dân");
    private final KpiCardPanel kpiBaoTri = new KpiCardPanel("Phòng bảo trì", ThemeManager.WARNING, "Đang sửa chữa");
    private final KpiCardPanel kpiLapDay = new KpiCardPanel("Tỷ lệ lấp đầy", ThemeManager.ACCENT, "Tỷ trọng phòng thuê");
    private final KpiCardPanel kpiCuDan = new KpiCardPanel("Tổng cư dân", ThemeManager.PRIMARY, "Cư dân đăng ký");
    private final KpiCardPanel kpiSapHetHan = new KpiCardPanel("HĐ sắp hết hạn", ThemeManager.WARNING, "Trong 30 ngày tới");
    private final KpiCardPanel kpiHdNo = new KpiCardPanel("HĐ chưa thanh toán", ThemeManager.ERROR, "Còn công nợ");
    private final KpiCardPanel kpiDoanhThu = new KpiCardPanel("Tổng doanh thu", ThemeManager.SUCCESS, "Thực thu tích lũy");
    private final KpiCardPanel kpiCongNo = new KpiCardPanel("Tổng công nợ", ThemeManager.ERROR, "Chưa thu");
    private final KpiCardPanel kpiSuCo = new KpiCardPanel("Sự cố chưa xử lý", ThemeManager.WARNING, "Mới / Đang xử lý");

    private final JPanel chartsGrid = new JPanel(new GridLayout(2, 2, 12, 12));

    public DashboardView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(10, 14, 12, 14));
        buildUi();
    }

    private void buildUi() {
        JPanel kpiGrid = new JPanel(new GridLayout(2, 6, 10, 10));
        kpiGrid.add(kpiKhu);
        kpiGrid.add(kpiPhong);
        kpiGrid.add(kpiTrong);
        kpiGrid.add(kpiDangThue);
        kpiGrid.add(kpiBaoTri);
        kpiGrid.add(kpiLapDay);
        kpiGrid.add(kpiCuDan);
        kpiGrid.add(kpiSapHetHan);
        kpiGrid.add(kpiHdNo);
        kpiGrid.add(kpiDoanhThu);
        kpiGrid.add(kpiCongNo);
        kpiGrid.add(kpiSuCo);

        add(kpiGrid, BorderLayout.NORTH);
        add(chartsGrid, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            DashboardSummary sum;
            Map<Integer, BigDecimal> rev12;
            Map<String, BigDecimal> revByKhu;
            Map<Integer, int[]> elecWater;

            @Override
            protected Void doInBackground() throws Exception {
                int y = LocalDate.now().getYear();
                sum = service.computeDashboardSummary();
                rev12 = service.revenueByMonth(y);
                if (rev12.values().stream().allMatch(v -> v.compareTo(BigDecimal.ZERO) == 0)) {
                    rev12 = service.revenueByMonth(y - 1);
                }
                revByKhu = service.revenueByKhuTro();
                elecWater = service.utilityConsumptionByMonth(y);
                if (elecWater.values().stream().allMatch(a -> a[0] == 0 && a[1] == 0)) {
                    elecWater = service.utilityConsumptionByMonth(y - 1);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    kpiKhu.setValue(String.valueOf(sum.tongKhuTro));
                    kpiPhong.setValue(String.valueOf(sum.tongPhong));
                    kpiTrong.setValue(String.valueOf(sum.phongTrong));
                    kpiDangThue.setValue(String.valueOf(sum.phongDangThue));
                    kpiBaoTri.setValue(String.valueOf(sum.phongBaoTri));
                    kpiLapDay.setValue(String.format("%.1f%%", sum.tyLeLapDay));
                    kpiCuDan.setValue(session.isStaff() ? String.valueOf(sum.tongCuDan) : "Cá nhân");
                    kpiSapHetHan.setValue(String.valueOf(sum.hopDongSapHetHan));
                    kpiHdNo.setValue(String.valueOf(sum.hoaDonChuaTT));
                    kpiDoanhThu.setValue(FormatUtils.vnd(sum.tongDoanhThu));
                    kpiCongNo.setValue(FormatUtils.vnd(sum.tongCongNo));
                    kpiSuCo.setValue(String.valueOf(sum.suCoChuaXuLy));
                    for (KpiCardPanel card : new KpiCardPanel[]{kpiKhu, kpiPhong, kpiTrong, kpiDangThue, kpiBaoTri, kpiLapDay, kpiCuDan, kpiSapHetHan, kpiHdNo, kpiDoanhThu, kpiCongNo, kpiSuCo}) {
                        card.refreshThemeColors();
                    }

                    chartsGrid.removeAll();
                    chartsGrid.add(RentalChartFactory.revenueBarChart("Doanh thu 12 tháng", rev12));
                    Map<String, Number> occMap = new LinkedHashMap<>();
                    occMap.put("Đang thuê", sum.phongDangThue);
                    occMap.put("Trống", sum.phongTrong);
                    occMap.put("Bảo trì", sum.phongBaoTri);
                    chartsGrid.add(RentalChartFactory.pieChart("Tỷ lệ lấp đầy phòng", occMap, String.format("%.1f%%", sum.tyLeLapDay)));
                    chartsGrid.add(RentalChartFactory.dualLineChart("Điện (kWh) & Nước (m3) tiêu thụ", "Điện (kWh)", "Nước (m3)", elecWater));
                    chartsGrid.add(RentalChartFactory.horizontalOrCategoryBar("Doanh thu theo Khu trọ", "Khu trọ", "Thực thu",
                            revByKhu.entrySet().stream().limit(6).collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll),
                            ThemeManager.SECONDARY));
                    chartsGrid.revalidate();
                    chartsGrid.repaint();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DashboardView.this, "Lỗi tải Dashboard: " + ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
