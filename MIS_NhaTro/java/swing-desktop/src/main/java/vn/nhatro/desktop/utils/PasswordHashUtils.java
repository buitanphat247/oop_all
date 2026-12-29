package vn.nhatro.desktop.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * Kiểm tra băm mật khẩu Demo Mode (tương thích sha256: và mật khẩu demo seed).
 */
public final class PasswordHashUtils {
    private PasswordHashUtils() {}

    public static String sha256Prefixed(String raw) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return "sha256:" + HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean matches(String raw, String storedHash) {
        if (storedHash == null || storedHash.isBlank()) return false;
        if (storedHash.startsWith("sha256:")) return storedHash.equals(sha256Prefixed(raw));
        if (storedHash.startsWith("DEMO_PLACEHOLDER:")) {
            return storedHash.equals("DEMO_PLACEHOLDER:" + raw);
        }
        return raw.equals(storedHash);
    }
}
