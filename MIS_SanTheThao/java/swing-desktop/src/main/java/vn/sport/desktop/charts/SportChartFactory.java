package vn.sport.desktop.charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SymbolAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CenterTextMode;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYSplineRenderer;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory dựng biểu đồ JFreeChart mềm mại, tinh gọn với hiệu ứng xuất hiện 60fps (easeOutCubic).
 */
public final class SportChartFactory {
    private static final Color BORDER_LIGHT = new Color(0xE2, 0xE8, 0xF0);
    private static final Color GRID_LIGHT = new Color(0xEC, 0xF0, 0xF5);
    private static final Color MUTED_TEXT = new Color(0x64, 0x74, 0x8B);

    private SportChartFactory() {}

    public static ChartPanel createRevenueBarChart(int year, Map<Integer, BigDecimal> monthlyRevenue) {
        Map<String, Double> targets = new LinkedHashMap<>();
        monthlyRevenue.forEach((m, v) -> targets.put("T" + m, v.doubleValue()));
        return animatedBarChart("Doanh thu thực thu 12 tháng (" + year + ")", "Doanh thu", targets, ThemeManager.PRIMARY, PlotOrientation.VERTICAL, true);
    }

    public static ChartPanel createTopEquipmentBarChart(Map<String, Integer> topEquip) {
        Map<String, Double> targets = new LinkedHashMap<>();
        topEquip.forEach((name, qty) -> {
            String shortName = name.length() > 22 ? name.substring(0, 20) + "…" : name;
            targets.put(shortName, qty.doubleValue());
        });
        return animatedBarChart("Top dụng cụ được thuê nhiều nhất", "Lượt thuê", targets, ThemeManager.ACCENT, PlotOrientation.HORIZONTAL, false);
    }

    private static ChartPanel animatedBarChart(String title, String seriesKey, Map<String, Double> targets, Color barColor, PlotOrientation orientation, boolean vndAxis) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        double maxVal = 1.0;
        for (Map.Entry<String, Double> e : targets.entrySet()) {
            ds.addValue(0.0, seriesKey, e.getKey());
            maxVal = Math.max(maxVal, e.getValue());
        }
        JFreeChart chart = ChartFactory.createBarChart(title, null, null, ds, orientation, false, true, false);
        styleSoftBarChart(chart, barColor, vndAxis);
        if (chart.getCategoryPlot().getRangeAxis() instanceof NumberAxis range) {
            range.setAutoRange(false);
            range.setRange(0.0, maxVal * 1.15);
        }
        ChartPanel panel = wrapCard(chart);
        startAnimation(panel, progress -> {
            int i = 0;
            int total = Math.max(1, targets.size());
            for (Map.Entry<String, Double> e : targets.entrySet()) {
                double start = (i * 0.25) / total;
                double localP = Math.max(0.0, Math.min(1.0, (progress - start) / Math.max(0.2, 1.0 - start)));
                ds.setValue(e.getValue() * easeOutCubic(localP), seriesKey, e.getKey());
                i++;
            }
        });
        return panel;
    }

    public static ChartPanel createCourtTypePieChart(Map<String, BigDecimal> byType) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        byType.forEach((k, v) -> ds.setValue(k, v.doubleValue()));
        return animatedDonut("Cơ cấu doanh thu theo loại sân", ds, new Color[]{ThemeManager.PRIMARY, ThemeManager.SECONDARY, ThemeManager.ACCENT}, null);
    }

    public static ChartPanel createUtilizationPieChart(int sanTrong, int sanDangDung, int sanBaoTri) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        ds.setValue("Đang trống", sanTrong);
        ds.setValue("Đang sử dụng", sanDangDung);
        ds.setValue("Bảo trì", sanBaoTri);
        int total = Math.max(1, sanTrong + sanDangDung + sanBaoTri);
        String center = String.format("%.0f%% trống", sanTrong * 100.0 / total);
        return animatedDonut("Tỷ lệ trạng thái sân hiện tại", ds, new Color[]{ThemeManager.ACCENT, ThemeManager.STATUS_INFO, ThemeManager.STATUS_WARNING}, center);
    }

    private static ChartPanel animatedDonut(String title, DefaultPieDataset<String> ds, Color[] colors, String centerText) {
        RingPlot plot = new RingPlot(ds);
        plot.setSectionDepth(0.36);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionOutlinesVisible(false);
        plot.setSeparatorsVisible(true);
        plot.setSeparatorPaint(Color.WHITE);
        plot.setSeparatorStroke(new BasicStroke(2.5f));
        plot.setSimpleLabels(true);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0} ({2})"));
        plot.setLabelBackgroundPaint(new Color(255, 255, 255, 220));
        plot.setLabelOutlinePaint(BORDER_LIGHT);
        plot.setLabelShadowPaint(null);
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        plot.setLabelPaint(ThemeManager.TEXT_LIGHT);
        plot.setForegroundAlpha(0.05f);
        plot.setStartAngle(210.0);

        if (centerText != null && !centerText.isBlank()) {
            plot.setCenterTextMode(CenterTextMode.FIXED);
            plot.setCenterText(centerText);
            plot.setCenterTextFont(new Font("SansSerif", Font.BOLD, 14));
            plot.setCenterTextColor(ThemeManager.TEXT_LIGHT);
        }

        int i = 0;
        for (Object key : ds.getKeys()) {
            plot.setSectionPaint((Comparable<?>) key, colors[i % colors.length]);
            i++;
        }

        JFreeChart chart = new JFreeChart(title, new Font("SansSerif", Font.BOLD, 13), plot, true);
        styleBaseChart(chart);
        ChartPanel panel = wrapCard(chart);

        startAnimation(panel, progress -> {
            double ease = easeOutCubic(progress);
            plot.setStartAngle(90.0 + (1.0 - ease) * 120.0);
            plot.setForegroundAlpha((float) Math.max(0.05, Math.min(1.0, ease)));
        });
        return panel;
    }

    public static ChartPanel createBookingsLineChart(Map<String, Integer> byMonth) {
        XYSeries series = new XYSeries("Lượt đặt");
        String[] labels = new String[Math.max(1, byMonth.size())];
        double minV = Double.MAX_VALUE, maxV = Double.MIN_VALUE;
        int idx = 0;
        for (Map.Entry<String, Integer> e : byMonth.entrySet()) {
            labels[idx] = "T" + e.getKey().substring(5);
            double v = e.getValue();
            series.add(idx, v);
            minV = Math.min(minV, v);
            maxV = Math.max(maxV, v);
            idx++;
        }
        if (idx == 0) {
            labels[0] = "T1";
            series.add(0, 0);
            minV = 0; maxV = 10;
        }
        double pad = Math.max(3.0, (maxV - minV) * 0.35);
        double lo = Math.max(0.0, minV - pad), hi = maxV + pad;
        for (int k = 0; k < series.getItemCount(); k++) series.updateByIndex(k, lo);

        XYSeriesCollection ds = new XYSeriesCollection(series);
        SymbolAxis xAxis = new SymbolAxis(null, labels);
        xAxis.setGridBandsVisible(false);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAutoRange(false);
        yAxis.setRange(lo, hi);

        XYSplineRenderer r = new XYSplineRenderer(14);
        r.setSeriesPaint(0, ThemeManager.SECONDARY);
        r.setSeriesStroke(0, new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        r.setSeriesShapesVisible(0, true);
        r.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-3, -3, 6, 6));

        XYPlot plot = new XYPlot(ds, xAxis, yAxis, r);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setDomainGridlinesVisible(false);
        plot.setRangeGridlinesVisible(true);
        plot.setRangeGridlinePaint(GRID_LIGHT);
        plot.setRangeGridlineStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
        plot.getDomainAxis().setAxisLineVisible(false);
        plot.getDomainAxis().setTickMarksVisible(false);
        plot.getDomainAxis().setTickLabelPaint(MUTED_TEXT);
        plot.getRangeAxis().setAxisLineVisible(false);
        plot.getRangeAxis().setTickMarksVisible(false);
        plot.getRangeAxis().setTickLabelPaint(MUTED_TEXT);

        JFreeChart chart = new JFreeChart("Xu hướng lượt đặt sân theo tháng", new Font("SansSerif", Font.BOLD, 13), plot, false);
        styleBaseChart(chart);
        ChartPanel panel = wrapCard(chart);

        startAnimation(panel, progress -> {
            double ease = easeOutCubic(progress);
            plot.setForegroundAlpha((float) Math.min(1.0, 0.25 + 0.75 * ease));
            int i = 0;
            for (Integer val : byMonth.values()) {
                series.updateByIndex(i, lo + (val - lo) * ease);
                i++;
            }
        });
        return panel;
    }

    private static void startAnimation(ChartPanel panel, java.util.function.DoubleConsumer onStep) {
        final int totalSteps = 30;
        final int[] step = {0};
        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            step[0]++;
            onStep.accept(Math.min(1.0, step[0] / (double) totalSteps));
            if (step[0] >= totalSteps) timer.stop();
        });
        panel.addHierarchyListener(e -> {
            if (!panel.isDisplayable() && timer.isRunning()) timer.stop();
        });
        timer.setInitialDelay(40);
        timer.start();
    }

    private static double easeOutCubic(double t) {
        double inv = 1.0 - t;
        return 1.0 - inv * inv * inv;
    }

    private static void styleSoftBarChart(JFreeChart chart, Color barColor, boolean vndAxis) {
        styleBaseChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinesVisible(true);
        plot.setRangeGridlinePaint(GRID_LIGHT);
        plot.setRangeGridlineStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
        plot.setDomainGridlinesVisible(false);
        plot.setInsets(new RectangleInsets(8, 8, 8, 12));

        CategoryAxis domain = plot.getDomainAxis();
        domain.setAxisLineVisible(false);
        domain.setTickMarksVisible(false);
        domain.setTickLabelPaint(MUTED_TEXT);
        domain.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));

        if (plot.getRangeAxis() instanceof NumberAxis range) {
            range.setAxisLineVisible(false);
            range.setTickMarksVisible(false);
            range.setTickLabelPaint(MUTED_TEXT);
            range.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
            if (vndAxis) range.setNumberFormatOverride(compactVndFormat());
        }

        if (plot.getRenderer() instanceof BarRenderer br) {
            br.setBarPainter(new StandardBarPainter());
            br.setShadowVisible(false);
            br.setDrawBarOutline(false);
            br.setSeriesPaint(0, barColor);
            br.setMaximumBarWidth(0.46);
        }
    }

    private static void styleBaseChart(JFreeChart chart) {
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setPadding(new RectangleInsets(6, 8, 6, 8));
        if (chart.getTitle() != null) {
            chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 13));
            chart.getTitle().setPaint(ThemeManager.TEXT_LIGHT);
        }
        if (chart.getLegend() != null) {
            chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
            chart.getLegend().setBackgroundPaint(Color.WHITE);
            chart.getLegend().setItemPaint(MUTED_TEXT);
            chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 11));
        }
    }

    private static NumberFormat compactVndFormat() {
        return new NumberFormat() {
            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
                double abs = Math.abs(number);
                if (abs >= 1_000_000_000) return toAppendTo.append(String.format("%.1f Tỷ", number / 1_000_000_000.0));
                if (abs >= 1_000_000) return toAppendTo.append(String.format("%.0f Tr", number / 1_000_000.0));
                if (abs >= 1_000) return toAppendTo.append(String.format("%.0f K", number / 1_000.0));
                return toAppendTo.append(String.format("%.0f", number));
            }
            @Override public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) { return format((double) number, toAppendTo, pos); }
            @Override public Number parse(String source, ParsePosition parsePosition) { return null; }
        };
    }

    private static ChartPanel wrapCard(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(6, 6, 6, 6)));
        return panel;
    }
}
