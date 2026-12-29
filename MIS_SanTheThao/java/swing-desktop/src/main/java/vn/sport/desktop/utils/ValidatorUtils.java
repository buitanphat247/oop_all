package vn.sport.desktop.utils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Kiểm tra hợp lệ dữ liệu biểu mẫu phía desktop và trả thông báo tiếng Việt.
 */
public final class ValidatorUtils {
    private ValidatorUtils() {}

    public static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + label + ".");
        }
        return value.trim();
    }

    public static String requirePhone(String value) {
        String s = requireText(value, "số điện thoại");
        if (!s.matches("^0\\d{9,10}$")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10–11 chữ số và bắt đầu bằng 0.");
        }
        return s;
    }

    public static String optionalCccd(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        String s = value.trim();
        if (!s.matches("^\\d{12}$")) {
            throw new IllegalArgumentException("CCCD phải gồm đúng 12 chữ số.");
        }
        return s;
    }

    public static BigDecimal parseNonNegativeMoney(String raw, String label) {
        try {
            BigDecimal val = new BigDecimal(raw.trim().replace(".", "").replace(",", ""));
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(label + " không được âm.");
            }
            return val;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " phải là số tiền hợp lệ.");
        }
    }

    public static int parseInt(String raw, String label, int min) {
        try {
            int v = Integer.parseInt(raw.trim());
            if (v < min) {
                throw new IllegalArgumentException(label + " phải >= " + min + ".");
            }
            return v;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " phải là số nguyên hợp lệ.");
        }
    }

    public static LocalDate parseDate(String raw, String label) {
        try {
            return LocalDate.parse(raw.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " phải đúng định dạng YYYY-MM-DD.");
        }
    }

    public static LocalTime parseTime(String raw, String label) {
        try {
            String s = raw.trim();
            if (s.length() == 5) s += ":00";
            return LocalTime.parse(s);
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " phải đúng định dạng HH:mm hoặc HH:mm:ss.");
        }
    }
}
