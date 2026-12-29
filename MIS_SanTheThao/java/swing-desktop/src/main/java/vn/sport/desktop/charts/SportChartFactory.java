package vn.sport.desktop.charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.theme.ThemeManager;

import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Tạo các biểu đồ JFreeChart (Cột, Đường, Tròn) từ số liệu thật cho Dashboard và Báo cáo MIS Sân Thể thao.
 */
public final class SportChartFactory {
    private SportChartFactory() {}

    public static ChartPanel createRevenueBarChart(int year, Map<Integer, BigDecimal> monthlyRevenue) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        monthlyRevenue.forEach((m, v) -> ds.addValue(v.doubleValue(), "Doanh thu (VNĐ)", "T" + m));
        JFreeChart chart = ChartFactory.createBarChart(
                "Doanh thu thực thu 12 tháng (" + year + ")",
                "Tháng", "VNĐ", ds, PlotOrientation.VERTICAL, false, true, false);
        styleCategoryChart(chart, ThemeManager.PRIMARY);
        return wrapPanel(chart);
    }

    public static ChartPanel createCourtTypePieChart(Map<String, BigDecimal> byType) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        byType.forEach((k, v) -> ds.setValue(k, v.doubleValue()));
        JFreeChart chart = ChartFactory.createPieChart("Cơ cấu doanh thu theo loại sân", ds, true, true, false);
        stylePieChart(chart, new Color[]{ThemeManager.PRIMARY, ThemeManager.SECONDARY, ThemeManager.ACCENT});
        return wrapPanel(chart);
    }

    public static ChartPanel createUtilizationPieChart(int sanTrong, int sanDangDung, int sanBaoTri) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        ds.setValue("Đang trống", sanTrong);
        ds.setValue("Đang sử dụng", sanDangDung);
        ds.setValue("Bảo trì", sanBaoTri);
        JFreeChart chart = ChartFactory.createPieChart("Tỷ lệ trạng thái sân hiện tại", ds, true, true, false);
        stylePieChart(chart, new Color[]{ThemeManager.ACCENT, ThemeManager.STATUS_INFO, ThemeManager.STATUS_WARNING});
        return wrapPanel(chart);
    }

    public static ChartPanel createBookingsLineChart(Map<String, Integer> byMonth) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        byMonth.forEach((ym, count) -> ds.addValue(count, "Lượt đặt", ym.substring(5)));
        JFreeChart chart = ChartFactory.createLineChart(
                "Xu hướng lượt đặt sân theo tháng",
                "Tháng", "Số lượt", ds, PlotOrientation.VERTICAL, false, true, false);
        styleChartBase(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer r = (LineAndShapeRenderer) plot.getRenderer();
        r.setSeriesPaint(0, ThemeManager.SECONDARY);
        r.setSeriesStroke(0, new BasicStroke(2.5f));
        r.setDefaultShapesVisible(true);
        return wrapPanel(chart);
    }

    public static ChartPanel createTopEquipmentBarChart(Map<String, Integer> topEquip) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        topEquip.forEach((name, qty) -> {
            String shortName = name.length() > 22 ? name.substring(0, 20) + "…" : name;
            ds.addValue(qty, "Lượt thuê", shortName);
        });
        JFreeChart chart = ChartFactory.createBarChart(
                "Top dụng cụ được thuê nhiều nhất",
                "Dụng cụ", "Số lượng thuê", ds, PlotOrientation.HORIZONTAL, false, true, false);
        styleCategoryChart(chart, ThemeManager.ACCENT);
        return wrapPanel(chart);
    }

    private static ChartPanel wrapPanel(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true);
        panel.setPreferredSize(new Dimension(380, 240));
        return panel;
    }

    private static void styleCategoryChart(JFreeChart chart, Color barColor) {
        styleChartBase(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        if (plot.getRenderer() instanceof BarRenderer br) {
            br.setSeriesPaint(0, barColor);
            br.setShadowVisible(false);
        }
    }

    @SuppressWarnings("rawtypes")
    private static void stylePieChart(JFreeChart chart, Color[] colors) {
        styleChartBase(chart);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setOutlineVisible(false);
        int i = 0;
        for (Object key : plot.getDataset().getKeys()) {
            plot.setSectionPaint((Comparable) key, colors[i % colors.length]);
            i++;
        }
    }

    private static void styleChartBase(JFreeChart chart) {
        boolean dark = AppConfig.get().isDarkMode();
        Color bg = ThemeManager.surfaceColor(dark);
        Color fg = ThemeManager.textColor(dark);
        chart.setBackgroundPaint(bg);
        if (chart.getTitle() != null) {
            chart.getTitle().setPaint(fg);
            chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 13));
        }
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(bg);
            chart.getLegend().setItemPaint(fg);
        }
        chart.getPlot().setBackgroundPaint(bg);
        chart.getPlot().setOutlineVisible(false);
        if (chart.getPlot() instanceof CategoryPlot cp) {
            cp.setRangeGridlinePaint(ThemeManager.borderColor(dark));
            cp.getDomainAxis().setTickLabelPaint(fg);
            cp.getDomainAxis().setLabelPaint(fg);
            cp.getRangeAxis().setTickLabelPaint(fg);
            cp.getRangeAxis().setLabelPaint(fg);
        } else if (chart.getPlot() instanceof PiePlot pp) {
            pp.setLabelBackgroundPaint(bg);
            pp.setLabelPaint(fg);
        }
    }
}
