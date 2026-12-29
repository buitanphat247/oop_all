using System.Reflection;
using System.Security;
using System.Text;

namespace RentalMIS.WinForms.Services;

/// <summary>
/// Xuất bảng dữ liệu MIS Nhà Trọ ra CSV UTF-8 BOM và Excel SpreadsheetML (.xls).
/// </summary>
public static class ExportService
{
    public static void ExportToCsv<T>(IEnumerable<T> rows, string filePath)
    {
        PropertyInfo[] props = typeof(T).GetProperties(BindingFlags.Public | BindingFlags.Instance);
        var sb = new StringBuilder();
        sb.AppendLine(string.Join(",", props.Select(p => EscapeCsv(p.Name))));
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
        sb.AppendLine("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">");
        sb.AppendLine($"<Worksheet ss:Name=\"{SecurityElement.Escape(sheetName)}\"><Table>");
        sb.Append("<Row>");
        foreach (PropertyInfo p in props)
            sb.Append($"<Cell><Data ss:Type=\"String\">{SecurityElement.Escape(p.Name)}</Data></Cell>");
        sb.AppendLine("</Row>");
        foreach (T row in rows)
        {
            sb.Append("<Row>");
            foreach (PropertyInfo p in props)
            {
                string val = p.GetValue(row)?.ToString() ?? string.Empty;
                sb.Append($"<Cell><Data ss:Type=\"String\">{SecurityElement.Escape(val)}</Data></Cell>");
            }
            sb.AppendLine("</Row>");
        }
        sb.AppendLine("</Table></Worksheet></Workbook>");
        File.WriteAllText(filePath, sb.ToString(), Encoding.UTF8);
    }

    private static string EscapeCsv(string raw) =>
        raw.Contains(',') || raw.Contains('"') || raw.Contains('\n') || raw.Contains('\r')
            ? $"\"{raw.Replace("\"", "\"\"")}\""
            : raw;
}
