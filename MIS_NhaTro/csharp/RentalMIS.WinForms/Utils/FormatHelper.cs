using System.Globalization;

namespace RentalMIS.WinForms.Utils;

/// <summary>
/// Định dạng tiền tệ VNĐ, ngày tháng và nhãn trạng thái hiển thị thống nhất trên WinForms.
/// </summary>
public static class FormatHelper
{
    private static readonly CultureInfo ViCulture = new("vi-VN");

    public static string Currency(decimal? amount) => string.Format(ViCulture, "{0:N0} đ", amount ?? 0m);
    public static string Currency(decimal amount) => string.Format(ViCulture, "{0:N0} đ", amount);
    public static string Vnd(decimal? amount) => Currency(amount);
    public static string Vnd(decimal amount) => Currency(amount);

    public static string ShortDate(string? isoDate)
    {
        if (string.IsNullOrWhiteSpace(isoDate))
        {
            return "-";
        }
        return DateTime.TryParse(isoDate, out DateTime dt) ? dt.ToString("dd/MM/yyyy") : isoDate;
    }

    public static string StatusLabel(string? code) => code switch
    {
        "SanSang" => "Sẵn sàng",
        "BaoTri" => "Bảo trì",
        "Ngung" => "Ngưng sử dụng",
        "HieuLuc" => "Hiệu lực",
        "ThanhLy" => "Đã thanh lý",
        "Huy" => "Đã hủy",
        "HoatDong" => "Hoạt động",
        "Nhap" => "Nháp",
        "DaPhatHanh" => "Đã phát hành",
        "Moi" => "Mới",
        "DangXuLy" => "Đang xử lý",
        "HoanTat" => "Hoàn tất",
        "DaDang" => "Đã đăng",
        _ => string.IsNullOrWhiteSpace(code) ? "-" : code
    };
}
