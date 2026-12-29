package vn.sport.desktop.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Định dạng tiền tệ VND, ngày tháng dd/MM/yyyy và nhãn trạng thái tiếng Việt.
 */
public final class FormatUtils {
    private static final DecimalFormat CURRENCY_FMT;
    private static final DateTimeFormatter DATE_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        sym.setGroupingSeparator('.');
        CURRENCY_FMT = new DecimalFormat("#,##0", sym);
    }

    private FormatUtils() {}

    public static String currency(BigDecimal val) {
        return CURRENCY_FMT.format(val == null ? BigDecimal.ZERO : val) + " đ";
    }

    public static String currency(long val) {
        return CURRENCY_FMT.format(val) + " đ";
    }

    public static String date(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) return "-";
        try {
            return LocalDate.parse(isoDate.substring(0, 10)).format(DATE_VN);
        } catch (Exception ex) {
            return isoDate;
        }
    }

    public static String dateTime(String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isBlank()) return "-";
        try {
            String clean = isoDateTime.replace(" ", "T");
            if (clean.length() >= 16) {
                return LocalDateTime.parse(clean.substring(0, 19)).format(DATETIME_VN);
            }
            return date(clean);
        } catch (Exception ex) {
            return isoDateTime;
        }
    }

    public static String time(String isoTime) {
        if (isoTime == null || isoTime.isBlank()) return "-";
        return isoTime.length() >= 5 ? isoTime.substring(0, 5) : isoTime;
    }

    public static String statusLabel(String code) {
        if (code == null) return "-";
        return switch (code) {
            case "SanSang" -> "Sẵn sàng";
            case "BaoTri" -> "Bảo trì";
            case "Ngung" -> "Ngưng hoạt động";
            case "ChoXacNhan" -> "Chờ xác nhận";
            case "DaXacNhan" -> "Đã xác nhận";
            case "DangChoi" -> "Đang chơi";
            case "HoanThanh" -> "Hoàn thành";
            case "Huy" -> "Đã hủy";
            case "DangThue" -> "Đang thuê";
            case "DaTra" -> "Đã trả";
            case "HuHong" -> "Hư hỏng/Mất";
            case "Nhap" -> "Nháp";
            case "DaPhatHanh" -> "Đã phát hành";
            case "Moi" -> "Mới";
            case "DangXuLy" -> "Đang xử lý";
            case "HoanTat" -> "Hoàn tất";
            case "DaDang" -> "Đã đăng";
            case "CauLong" -> "Cầu lông";
            case "Pickleball" -> "Pickleball";
            case "NgayThuong" -> "Ngày thường";
            case "CuoiTuan" -> "Cuối tuần";
            case "TienMat" -> "Tiền mặt";
            case "ChuyenKhoan" -> "Chuyển khoản";
            case "ViDienTu" -> "Ví điện tử";
            default -> code;
        };
    }
}
