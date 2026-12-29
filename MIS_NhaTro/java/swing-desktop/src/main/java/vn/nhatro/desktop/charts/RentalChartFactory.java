package vn.nhatro.desktop.charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SymbolAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CenterTextMode;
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
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory dựng biểu đồ JFreeChart phong cách tối giản, mềm mại có hiệu ứng xuất hiện mượt (ease-out 60fps).
 */
public final class RentalChartFactory {
    private static final Color BORDER_LIGHT = new Color(0xE2, 0xE8, 0xF0);
    private static final Color GRID_LIGHT = new Color(0xEC, 0xF0, 0xF5);
    private static final Color MUTED_TEXT = new Color(0x64, 0x74, 0x8B);

    private RentalChartFactory() {}

    public static ChartPanel revenueBarChart(String title, Map<Integer, BigDecimal> monthly) {
        Map<String, Double> target = new LinkedHashMap<>();
        monthly.forEach((m, val) -> target.put("T" + m, val.doubleValue()));
        return animatedBarChart(title, "Doanh thu", target, new Color(0x3B, 0x82, 0xF6));
    }

    public static ChartPanel horizontalOrCategoryBar(String title, String xLabel, String yLabel, Map<String, ? extends Number> values, Color color) {
        Map<String, Double> target = new LinkedHashMap<>();
        values.forEach((k, v) -> target.put(k, v.doubleValue()));
        return animatedBarChart(title, yLabel, target, color);
    }

    private static ChartPanel animatedBarChart(String title, String seriesKey, Map<String, Double> targets, Color color) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        double maxVal = 1.0;
        for (Map.Entry<String, Double> e : targets.entrySet()) {
            ds.addValue(0.0, seriesKey, e.getKey());
            if (e.getValue() > maxVal) maxVal = e.getValue();
        }
        JFreeChart chart = ChartFactory.createBarChart(title, null, null, ds);
        styleSoftBarChart(chart, color, true);
        if (chart.getCategoryPlot().getRangeAxis() instanceof NumberAxis range) {
            range.setAutoRange(false);
            range.setRange(0.0, maxVal * 1.12);
        }
        ChartPanel panel = wrapCard(chart);
        startAnimation(panel, progress -> {
            int i = 0;
            int total = Math.max(1, targets.size());
            for (Map.Entry<String, Double> e : targets.entrySet()) {
                double localStart = (i * 0.25) / total;
                double localP = Math.max(0.0, Math.min(1.0, (progress - localStart) / Math.max(0.2, 1.0 - localStart)));
                ds.setValue(e.getValue() * easeOutCubic(localP), seriesKey, e.getKey());
                i++;
            }
        });
        return panel;
    }

    public static ChartPanel dualLineChart(String title, String s1, String s2, Map<Integer, int[]> data) {
        XYSeries series1 = new XYSeries(s1);
        XYSeries series2 = new XYSeries(s2);
        double min1 = Double.MAX_VALUE, max1 = Double.MIN_VALUE;
        double min2 = Double.MAX_VALUE, max2 = Double.MIN_VALUE;
        for (Map.Entry<Integer, int[]> e : data.entrySet()) {
            int m = e.getKey();
            int[] arr = e.getValue();
            series1.add(m - 1, arr[0]);
            series2.add(m - 1, arr[1]);
            min1 = Math.min(min1, arr[0]); max1 = Math.max(max1, arr[0]);
            min2 = Math.min(min2, arr[1]); max2 = Math.max(max2, arr[1]);
        }
        if (min1 == Double.MAX_VALUE) { min1 = 0; max1 = 10; min2 = 0; max2 = 10; }
        double pad1 = Math.max(10.0, (max1 - min1) * 0.35);
        double pad2 = Math.max(5.0, (max2 - min2) * 0.35);
        double y1Lo = Math.max(0.0, min1 - pad1), y1Hi = max1 + pad1;
        double y2Lo = Math.max(0.0, min2 - pad2), y2Hi = max2 + pad2;

        // Đặt giá trị khởi đầu về đáy trục để animation mọc mượt từ đáy lên
        int idxInit = 0;
        for (Map.Entry<Integer, int[]> e : data.entrySet()) {
            series1.updateByIndex(idxInit, y1Lo);
            series2.updateByIndex(idxInit, y2Lo);
            idxInit++;
        }

        XYSeriesCollection ds1 = new XYSeriesCollection(series1);
        XYSeriesCollection ds2 = new XYSeriesCollection(series2);

        String[] months = {"T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8", "T9", "T10", "T11", "T12"};
        SymbolAxis xAxis = new SymbolAxis(null, months);
        xAxis.setGridBandsVisible(false);

        NumberAxis yAxis1 = new NumberAxis("Điện (kWh)");
        yAxis1.setAutoRange(false);
        yAxis1.setRange(y1Lo, y1Hi);
        yAxis1.setNumberFormatOverride(new DecimalFormat("#,##0"));
        yAxis1.setLabelPaint(ThemeManager.PRIMARY);
        yAxis1.setLabelFont(new Font("SansSerif", Font.BOLD, 11));

        NumberAxis yAxis2 = new NumberAxis("Nước (m³)");
        yAxis2.setAutoRange(false);
        yAxis2.setRange(y2Lo, y2Hi);
        yAxis2.setNumberFormatOverride(new DecimalFormat("#,##0"));
        yAxis2.setAxisLineVisible(false);
        yAxis2.setTickMarksVisible(false);
        yAxis2.setTickLabelPaint(new Color(0x05, 0x96, 0x69));
        yAxis2.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        yAxis2.setLabelPaint(new Color(0x05, 0x96, 0x69));
        yAxis2.setLabelFont(new Font("SansSerif", Font.BOLD, 11));

        XYSplineRenderer r1 = new XYSplineRenderer(14);
        r1.setSeriesPaint(0, ThemeManager.PRIMARY);
        r1.setSeriesStroke(0, new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        r1.setSeriesShapesVisible(0, true);
        r1.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-3, -3, 6, 6));

        XYSplineRenderer r2 = new XYSplineRenderer(14);
        r2.setSeriesPaint(0, new Color(0x10, 0xB9, 0x81));
        r2.setSeriesStroke(0, new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{6f, 4f}, 0f));
        r2.setSeriesShapesVisible(0, true);
        r2.setSeriesShape(0, new java.awt.geom.Rectangle2D.Double(-3, -3, 6, 6));

        XYPlot plot = new XYPlot(ds1, xAxis, yAxis1, r1);
        plot.setDataset(1, ds2);
        plot.setRangeAxis(1, yAxis2);
        plot.setRenderer(1, r2);
        plot.mapDatasetToRangeAxis(1, 1);
        styleXyPlot(plot);
        JFreeChart chart = new JFreeChart(title, new Font("SansSerif", Font.BOLD, 13), plot, true);
        styleBaseChart(chart);
        ChartPanel panel = wrapCard(chart);

        startAnimation(panel, progress -> {
            double ease = easeOutCubic(progress);
            plot.setForegroundAlpha((float) Math.min(1.0, 0.25 + 0.75 * ease));
            int idx = 0;
            for (Map.Entry<Integer, int[]> e : data.entrySet()) {
                double v1 = y1Lo + (e.getValue()[0] - y1Lo) * ease;
                double v2 = y2Lo + (e.getValue()[1] - y2Lo) * ease;
                series1.updateByIndex(idx, v1);
                series2.updateByIndex(idx, v2);
                idx++;
            }
        });
        return panel;
    }

    public static ChartPanel lineChart(String title, String seriesName, Map<Integer, BigDecimal> monthly, Color lineColor) {
        XYSeries series = new XYSeries(seriesName);
        double maxVal = 1.0;
        for (Map.Entry<Integer, BigDecimal> e : monthly.entrySet()) {
            series.add(e.getKey() - 1, 0.0);
            maxVal = Math.max(maxVal, e.getValue().doubleValue());
        }
        XYSeriesCollection ds = new XYSeriesCollection(series);

        String[] months = {"T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8", "T9", "T10", "T11", "T12"};
        SymbolAxis xAxis = new SymbolAxis(null, months);
        xAxis.setGridBandsVisible(false);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAutoRange(false);
        yAxis.setRange(0.0, maxVal * 1.15);
        yAxis.setNumberFormatOverride(compactVndFormat());

        XYSplineRenderer renderer = new XYSplineRenderer(14);
        renderer.setSeriesPaint(0, lineColor);
        renderer.setSeriesStroke(0, new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        renderer.setSeriesShapesVisible(0, false);

        XYPlot plot = new XYPlot(ds, xAxis, yAxis, renderer);
        styleXyPlot(plot);
        JFreeChart chart = new JFreeChart(title, new Font("SansSerif", Font.BOLD, 13), plot, true);
        styleBaseChart(chart);
        ChartPanel panel = wrapCard(chart);

        startAnimation(panel, progress -> {
            double ease = easeOutCubic(progress);
            plot.setForegroundAlpha((float) Math.min(1.0, 0.25 + 0.75 * ease));
            int idx = 0;
            for (Map.Entry<Integer, BigDecimal> e : monthly.entrySet()) {
                series.updateByIndex(idx, e.getValue().doubleValue() * ease);
                idx++;
            }
        });
        return panel;
    }

    public static ChartPanel pieChart(String title, Map<String, ? extends Number> slices, String centerLabel) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        slices.forEach((k, v) -> ds.setValue(k, v));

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
        plot.setLabelPaint(ThemeManager.textPrimary(false));
        plot.setForegroundAlpha(0.05f);
        plot.setStartAngle(210.0);

        if (centerLabel != null && !centerLabel.isBlank()) {
            plot.setCenterTextMode(CenterTextMode.FIXED);
            plot.setCenterText(centerLabel);
            plot.setCenterTextFont(new Font("SansSerif", Font.BOLD, 16));
            plot.setCenterTextColor(ThemeManager.textPrimary(false));
        }

        Color[] palette = {ThemeManager.PRIMARY, new Color(0x10, 0xB9, 0x81), new Color(0xF5, 0x9E, 0x0B), ThemeManager.ACCENT};
        int idx = 0;
        for (String key : slices.keySet()) {
            plot.setSectionPaint(key, palette[idx % palette.length]);
            idx++;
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

    public static ChartPanel pieChart(String title, Map<String, ? extends Number> slices) {
        return pieChart(title, slices, null);
    }

    private static void startAnimation(ChartPanel panel, java.util.function.DoubleConsumer onStep) {
        final int totalSteps = 30;
        final int[] step = {0};
        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            step[0]++;
            double progress = Math.min(1.0, step[0] / (double) totalSteps);
            onStep.accept(progress);
            if (step[0] >= totalSteps) {
                timer.stop();
            }
        });
        panel.addHierarchyListener(e -> {
            if (!panel.isDisplayable() && timer.isRunning()) {
                timer.stop();
            }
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
            br.setItemMargin(0.08);
        }
    }

    private static void styleXyPlot(XYPlot plot) {
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setDomainGridlinesVisible(false);
        plot.setRangeGridlinesVisible(true);
        plot.setRangeGridlinePaint(GRID_LIGHT);
        plot.setRangeGridlineStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
        plot.setInsets(new RectangleInsets(8, 8, 8, 12));

        plot.getDomainAxis().setAxisLineVisible(false);
        plot.getDomainAxis().setTickMarksVisible(false);
        plot.getDomainAxis().setTickLabelPaint(MUTED_TEXT);
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));

        plot.getRangeAxis().setAxisLineVisible(false);
        plot.getRangeAxis().setTickMarksVisible(false);
        plot.getRangeAxis().setTickLabelPaint(MUTED_TEXT);
        plot.getRangeAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
    }

    private static void styleBaseChart(JFreeChart chart) {
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setPadding(new RectangleInsets(6, 8, 6, 8));
        if (chart.getTitle() != null) {
            chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 13));
            chart.getTitle().setPaint(ThemeManager.textPrimary(false));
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
