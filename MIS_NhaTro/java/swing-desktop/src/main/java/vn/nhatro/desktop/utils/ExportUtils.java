package vn.nhatro.desktop.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Xuất bảng dữ liệu sang CSV UTF-8 BOM và Excel SpreadsheetML (.xls) không cần POI ngoài.
 */
public final class ExportUtils {
    private ExportUtils() {}

    public static void exportCsv(Path out, List<String> headers, List<List<String>> rows) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(String.join(",", headers.stream().map(ExportUtils::csvEscape).toList())).append('\n');
        for (List<String> row : rows) {
            sb.append(String.join(",", row.stream().map(ExportUtils::csvEscape).toList())).append('\n');
        }
        Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
    }

    public static void exportExcelXml(Path out, String sheetName, List<String> headers, List<List<String>> rows) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        sb.append("<Worksheet ss:Name=\"").append(xmlEscape(sheetName)).append("\"><Table>\n");
        sb.append("<Row>");
        for (String h : headers) sb.append("<Cell><Data ss:Type=\"String\">").append(xmlEscape(h)).append("</Data></Cell>");
        sb.append("</Row>\n");
        for (List<String> row : rows) {
            sb.append("<Row>");
            for (String cell : row) sb.append("<Cell><Data ss:Type=\"String\">").append(xmlEscape(cell == null ? "" : cell)).append("</Data></Cell>");
            sb.append("</Row>\n");
        }
        sb.append("</Table></Worksheet></Workbook>");
        Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String csvEscape(String val) {
        if (val == null) return "";
        String cleaned = val.replace("\"", "\"\"");
        return (cleaned.contains(",") || cleaned.contains("\n") || cleaned.contains("\"")) ? "\"" + cleaned + "\"" : cleaned;
    }

    private static String xmlEscape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
