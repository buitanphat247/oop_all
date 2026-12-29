using System.Security.Cryptography;
using System.Text;

namespace RentalMIS.WinForms.Utils;

/// <summary>
/// Kiểm tra &amp; băm mật khẩu SHA-256 tương thích Demo JSON và seed SQL.
/// </summary>
public static class PasswordHashHelper
{
    public static string Sha256Prefixed(string raw)
    {
        byte[] bytes = SHA256.HashData(Encoding.UTF8.GetBytes(raw));
        return "sha256:" + Convert.ToHexString(bytes).ToLowerInvariant();
    }

    public static bool Matches(string raw, string? stored)
    {
        if (string.IsNullOrWhiteSpace(stored)) return false;
        if (stored.StartsWith("sha256:", StringComparison.Ordinal))
        {
            return string.Equals(stored, Sha256Prefixed(raw), StringComparison.Ordinal);
        }
        if (stored.StartsWith("DEMO_PLACEHOLDER:", StringComparison.Ordinal))
        {
            return string.Equals(stored, "DEMO_PLACEHOLDER:" + raw, StringComparison.Ordinal);
        }
        return string.Equals(raw, stored, StringComparison.Ordinal);
    }
}
