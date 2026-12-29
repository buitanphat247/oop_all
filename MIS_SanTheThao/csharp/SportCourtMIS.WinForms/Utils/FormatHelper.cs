using System.Globalization;

namespace SportCourtMIS.WinForms.Utils;

/// <summary>
/// Định dạng tiền tệ, ngày giờ và nhãn trạng thái hiển thị thống nhất trên WinForms.
/// </summary>
public static class FormatHelper
{
    private static readonly CultureInfo ViCulture = new("vi-VN");

    public static string Currency(decimal? amount)
    {
        decimal val = amount ?? 0m;
        return string.Format(ViCulture, "{0:N0} đ", val);
    }

    public static string Currency(decimal amount) => string.Format(ViCulture, "{0:N0} đ", amount);
    public static string Vnd(decimal amount) => Currency(amount);
    public static string Vnd(decimal? amount) => Currency(amount);

    public static string ShortDate(string? isoDate)
    {
        if (string.IsNullOrWhiteSpace(isoDate))
        {
            return "-";
        }
        return DateTime.TryParse(isoDate, out DateTime dt) ? dt.ToString("dd/MM/yyyy") : isoDate;
    }

    public static string ShortTime(string? isoTime)
    {
        if (string.IsNullOrWhiteSpace(isoTime))
        {
            return "-";
        }
        return isoTime.Length >= 5 ? isoTime[..5] : isoTime;
    }

    public static string StatusLabel(string? code) => code switch
    {
        "SanSang" => "Sẵn sàng",
        "BaoTri" => "Bảo trì",
        "Ngung" => "Ngưng hoạt động",
        "ChoXacNhan" => "Chờ xác nhận",
        "DaXacNhan" => "Đã xác nhận",
        "DangChoi" => "Đang chơi",
        "HoanThanh" => "Hoàn thành",
        "Huy" => "Đã hủy",
        "DangThue" => "Đang thuê",
        "DaTra" => "Đã trả",
        "HuHong" => "Hư hỏng/Mất",
        "ChuaThanhToan" => "Chưa thanh toán",
        "ThanhToanMotPhan" => "Thanh toán 1 phần",
        "DaThanhToan" => "Đã thanh toán",
        "Moi" => "Mới",
        "DangXuLy" => "Đang xử lý",
        "HoanTat" => "Hoàn tất",
        "DaDang" => "Đã đăng",
        "Nhap" => "Nháp",
        _ => string.IsNullOrWhiteSpace(code) ? "-" : code
    };
}
