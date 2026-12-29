using System.Reflection;
using System.Text;

namespace SportCourtMIS.WinForms.Services;

/// <summary>
/// Xuất dữ liệu ra CSV (UTF-8 BOM) và Excel Workbook (.xls SpreadsheetML) mở trực tiếp bằng Excel.
/// </summary>
public static class ExportService
{
    public static void ExportToCsv<T>(IEnumerable<T> rows, string filePath, string[]? headers = null, string[]? propertyNames = null)
    {
        PropertyInfo[] props = ResolveProps<T>(propertyNames);
        var sb = new StringBuilder();
        string[] headerCells = headers is { Length: > 0 } ? headers : props.Select(p => p.Name).ToArray();
        sb.AppendLine(string.Join(",", headerCells.Select(EscapeCsv)));
        foreach (T row in rows)
        {
            sb.AppendLine(string.Join(",", props.Select(p => EscapeCsv(p.GetValue(row)?.ToString() ?? string.Empty))));
        }
        File.WriteAllText(filePath, sb.ToString(), new UTF8Encoding(encoderShouldEmitUTF8Identifier: true));
    }

    public static void ExportToExcelXml<T>(IEnumerable<T> rows, string filePath, string sheetName = "BaoCao")
    {
        PropertyInfo[] props = typeof(T).GetProperties(BindingFlags.Public | BindingFlags.Instance);
        var sb = new StringBuilder();
        sb.AppendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.AppendLine("<?mso-application progid=\"Excel.Sheet\"?>");
        sb.AppendLine("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">");
        sb.AppendLine($" <Worksheet ss:Name=\"{EscapeXml(sheetName)}\"><Table>");
        sb.Append("  <Row>");
        foreach (PropertyInfo p in props)
            sb.Append($"<Cell><Data ss:Type=\"String\">{EscapeXml(p.Name)}</Data></Cell>");
        sb.AppendLine("</Row>");
        foreach (T row in rows)
        {
            sb.Append("  <Row>");
            foreach (PropertyInfo p in props)
            {
                object? val = p.GetValue(row);
                string type = val is int or long or decimal or double or float ? "Number" : "String";
                sb.Append($"<Cell><Data ss:Type=\"{type}\">{EscapeXml(val?.ToString() ?? string.Empty)}</Data></Cell>");
            }
            sb.AppendLine("</Row>");
        }
        sb.AppendLine(" </Table></Worksheet></Workbook>");
        File.WriteAllText(filePath, sb.ToString(), new UTF8Encoding(encoderShouldEmitUTF8Identifier: true));
    }

    private static PropertyInfo[] ResolveProps<T>(string[]? propertyNames) =>
        propertyNames is { Length: > 0 }
            ? propertyNames.Select(n => typeof(T).GetProperty(n) ?? throw new InvalidOperationException($"Không tìm thấy {n}")).ToArray()
            : typeof(T).GetProperties(BindingFlags.Public | BindingFlags.Instance);

    private static string EscapeCsv(string raw) =>
        raw.Contains(',') || raw.Contains('"') || raw.Contains('\n') || raw.Contains('\r')
            ? $"\"{raw.Replace("\"", "\"\"")}\""
            : raw;

    private static string EscapeXml(string s) =>
        s.Replace("&", "&amp;").Replace("<", "&lt;").Replace(">", "&gt;").Replace("\"", "&quot;");
}
