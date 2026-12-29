package vn.sport.desktop.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Tiện ích băm SHA-256 dùng cho xác thực tài khoản cục bộ trong Demo Mode (không lưu plaintext).
 */
public final class PasswordHashUtils {
    private PasswordHashUtils() {}

    public static String hash(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder("sha256:");
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể băm mật khẩu.", ex);
        }
    }

    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) return false;
        return hash(rawPassword).equalsIgnoreCase(storedHash);
    }
}
