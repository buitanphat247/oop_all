package vn.nhatro.desktop.utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Định dạng tiền tệ VND, ngày dd/MM/yyyy và nhãn tiếng Việt cho MIS Nhà Trọ.
 */
public final class FormatUtils {
    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final NumberFormat NF = NumberFormat.getNumberInstance(VI);
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FormatUtils() {}

    public static String vnd(BigDecimal amount) {
        if (amount == null) return "0 đ";
        return NF.format(amount) + " đ";
    }

    public static String vnd(double amount) {
        return NF.format(Math.round(amount)) + " đ";
    }

    public static String date(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) return "-";
        try {
            return LocalDate.parse(isoDate.substring(0, 10)).format(DMY);
        } catch (Exception e) {
            return isoDate;
        }
    }

    public static String statusLabel(String code) {
        if (code == null) return "-";
        return switch (code) {
            case "SanSang" -> "Sẵn sàng";
            case "BaoTri" -> "Đang bảo trì";
            case "Ngung" -> "Ngưng hoạt động";
            case "HieuLuc" -> "Đang hiệu lực";
            case "ThanhLy" -> "Đã thanh lý";
            case "Huy" -> "Đã hủy";
            case "HoatDong" -> "Hoạt động";
            case "Nhap" -> "Nháp";
            case "DaPhatHanh" -> "Đã phát hành";
            case "Moi" -> "Mới tiếp nhận";
            case "DangXuLy" -> "Đang xử lý";
            case "HoanTat" -> "Hoàn tất";
            case "DaDang" -> "Đã đăng";
            default -> code;
        };
    }
}
