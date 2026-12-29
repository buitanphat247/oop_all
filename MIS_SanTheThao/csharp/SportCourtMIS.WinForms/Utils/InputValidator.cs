using System.Text.RegularExpressions;

namespace SportCourtMIS.WinForms.Utils;

/// <summary>
/// Kiểm tra dữ liệu đầu vào phía client trước khi gửi REST API.
/// </summary>
public static class InputValidator
{
    private static readonly Regex PhoneRegex = new(@"^0\d{9,10}$", RegexOptions.Compiled);
    private static readonly Regex CccdRegex = new(@"^\d{12}$", RegexOptions.Compiled);

    public static bool IsValidPhone(string? phone) =>
        !string.IsNullOrWhiteSpace(phone) && PhoneRegex.IsMatch(phone.Trim());

    public static bool IsValidCccd(string? cccd) =>
        string.IsNullOrWhiteSpace(cccd) || CccdRegex.IsMatch(cccd.Trim());

    public static string RequireText(string? value, string fieldLabel)
    {
        if (string.IsNullOrWhiteSpace(value))
        {
            throw new ArgumentException($"Vui lòng nhập {fieldLabel}.");
        }
        return value.Trim();
    }

    public static decimal ParsePositiveDecimal(string? raw, string fieldLabel, bool allowZero = false)
    {
        if (!decimal.TryParse(raw?.Trim().Replace(",", ""), out decimal value))
        {
            throw new ArgumentException($"{fieldLabel} phải là số hợp lệ.");
        }
        if (allowZero ? value < 0 : value <= 0)
        {
            throw new ArgumentException(allowZero
                ? $"{fieldLabel} không được âm."
                : $"{fieldLabel} phải lớn hơn 0.");
        }
        return value;
    }

    public static int ParsePositiveInt(string? raw, string fieldLabel, bool allowZero = false)
    {
        if (!int.TryParse(raw?.Trim(), out int value))
        {
            throw new ArgumentException($"{fieldLabel} phải là số nguyên.");
        }
        if (allowZero ? value < 0 : value <= 0)
        {
            throw new ArgumentException(allowZero
                ? $"{fieldLabel} không được âm."
                : $"{fieldLabel} phải lớn hơn 0.");
        }
        return value;
    }
}
