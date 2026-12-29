package vn.nhatro.desktop.utils;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Kiểm tra hợp lệ đầu vào biểu mẫu MIS Nhà Trọ (tiếng Việt).
 */
public final class ValidatorUtils {
    private ValidatorUtils() {}

    public static void requireNonBlank(String val, String fieldName) {
        if (val == null || val.isBlank()) throw new IllegalArgumentException(fieldName + " không được để trống.");
    }

    public static void requirePhone(String phone) {
        requireNonBlank(phone, "Số điện thoại");
        if (!phone.trim().matches("^0\\d{8,10}$")) {
            throw new IllegalArgumentException("Số điện thoại phải bắt đầu bằng 0 và gồm 9–11 chữ số.");
        }
    }

    public static void requirePositive(BigDecimal val, String fieldName) {
        if (val == null || val.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0.");
        }
    }

    public static void requireNonNegative(BigDecimal val, String fieldName) {
        if (val == null || val.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " không được âm.");
        }
    }

    public static void requireDateRange(String startIso, String endIso) {
        LocalDate start = LocalDate.parse(startIso);
        LocalDate end = LocalDate.parse(endIso);
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
    }
}
