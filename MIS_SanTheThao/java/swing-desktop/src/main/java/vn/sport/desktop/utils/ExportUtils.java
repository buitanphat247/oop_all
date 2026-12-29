package vn.sport.desktop.utils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;

/**
 * Xuất dữ liệu bảng JTable ra CSV (UTF-8 BOM), Excel (.xls SpreadsheetML) và In / Xuất PDF qua hộp thoại in hệ thống.
 */
public final class ExportUtils {
    private ExportUtils() {}

    public static void exportCsv(Component parent, JTable table, String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV UTF-8 (*.csv)", "csv"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = ensureExt(fc.getSelectedFile(), ".csv");
        try {
            TableModel m = table.getModel();
            StringBuilder sb = new StringBuilder("\uFEFF");
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) sb.append(',');
                sb.append(escapeCsv(m.getColumnName(c)));
            }
            sb.append('\n');
            for (int r = 0; r < m.getRowCount(); r++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) sb.append(',');
                    Object v = m.getValueAt(r, c);
                    sb.append(escapeCsv(v == null ? "" : v.toString()));
                }
                sb.append('\n');
            }
            java.nio.file.Files.writeString(file.toPath(), sb.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(parent, "Đã xuất CSV thành công:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Lỗi xuất CSV: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void exportExcelXml(Component parent, JTable table, String defaultName, String sheetTitle) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName + ".xls"));
        fc.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xls)", "xls"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = ensureExt(fc.getSelectedFile(), ".xls");
        try {
            TableModel m = table.getModel();
            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
            xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
            xml.append(" <Worksheet ss:Name=\"").append(escapeXml(sheetTitle)).append("\"><Table>\n");
            xml.append("  <Row>");
            for (int c = 0; c < m.getColumnCount(); c++) {
                xml.append("<Cell><Data ss:Type=\"String\">").append(escapeXml(m.getColumnName(c))).append("</Data></Cell>");
            }
            xml.append("</Row>\n");
            for (int r = 0; r < m.getRowCount(); r++) {
                xml.append("  <Row>");
                for (int c = 0; c < m.getColumnCount(); c++) {
                    Object v = m.getValueAt(r, c);
                    String str = v == null ? "" : v.toString();
                    String type = (v instanceof Number) ? "Number" : "String";
                    xml.append("<Cell><Data ss:Type=\"").append(type).append("\">").append(escapeXml(str)).append("</Data></Cell>");
                }
                xml.append("</Row>\n");
            }
            xml.append(" </Table></Worksheet>\n</Workbook>");
            java.nio.file.Files.writeString(file.toPath(), xml.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(parent, "Đã xuất Excel (.xls) thành công:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Lỗi xuất Excel: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void printOrExportPdf(Component parent, JTable table, String title) {
        try {
            boolean done = table.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(title),
                    new MessageFormat("Trang {0}"));
            if (done) {
                JOptionPane.showMessageDialog(parent, "Đã gửi lệnh in / xuất PDF thành công.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Không thể mở hộp thoại in/PDF: " + ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static File ensureExt(File f, String ext) {
        return f.getName().toLowerCase().endsWith(ext) ? f : new File(f.getParentFile(), f.getName() + ext);
    }

    private static String escapeCsv(String raw) {
        if (raw.contains(",") || raw.contains("\"") || raw.contains("\n") || raw.contains("\r")) {
            return "\"" + raw.replace("\"", "\"\"") + "\"";
        }
        return raw;
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
