using System.Security.Cryptography;
using System.Text;

namespace SportCourtMIS.WinForms.Utils;

/// <summary>
/// Băm SHA-256 đồng bộ định dạng sha256:... với Java Swing Demo Mode.
/// </summary>
public static class PasswordHashHelper
{
    public static string Hash(string rawPassword)
    {
        byte[] bytes = SHA256.HashData(Encoding.UTF8.GetBytes(rawPassword));
        return "sha256:" + Convert.ToHexString(bytes).ToLowerInvariant();
    }

    public static bool Matches(string rawPassword, string? storedHash) =>
        !string.IsNullOrEmpty(storedHash) && string.Equals(Hash(rawPassword), storedHash, StringComparison.OrdinalIgnoreCase);
}
