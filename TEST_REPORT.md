# TEST REPORT — KIỂM THỬ NGHIỆP VỤ & GIAO DIỆN

## 1. Kiểm thử Unit & Business Rules (JUnit 5 — Demo Mode)

### 1.1 MIS Sân Thể Thao (`SportBusinessServiceTest`)
Chạy qua `mvn -o -B -f MIS_SanTheThao/java/swing-desktop/pom.xml test`: **Tests run: 5, Failures: 0, Errors: 0, Skipped: 0**.

| Test Case | Nội dung kiểm thử | Kết quả |
|---|---|---|
| `testLoginBadPasswordRejected` | Từ chối sai mật khẩu và xác thực đăng nhập `admin_khang` (`Admin`) | PASS |
| `testDatasetCountsAndDashboardSummary` | Kiểm tra số bản ghi `CumSan` (>=15), `SanTheThao` (>=100), `KhachHang` (>=200), `DatSan` (>=500), `HoaDon` (>=400) và tính KPI Dashboard thực tế | PASS |
| `testPreventOverlappingCourtBooking` | Tạo phiếu đặt sân thành công và chặn đặt sân trùng giờ trên cùng sân | PASS |
| `testEquipmentStockOverflowAndDamageCompensation` | Chặn thuê vượt quá `soLuongKhaDung`, trừ kho khi thuê và ghi nhận trạng thái `HuHong` | PASS |
| `testPaymentOverDebtBlockedAndDeleteWithFkBlocked` | Chặn thanh toán vượt công nợ còn lại và chặn xóa `CumSan` đã có sân con | PASS |

### 1.2 MIS Nhà Trọ (`RentalBusinessServiceTest`)
Chạy qua `mvn -o -B -f MIS_NhaTro/java/swing-desktop/pom.xml test`: **Tests run: 4, Failures: 0, Errors: 0, Skipped: 0**.

| Test Case | Nội dung kiểm thử | Kết quả |
|---|---|---|
| `testLoginAndDatasetVolumes` | Từ chối mật khẩu sai, đăng nhập `admin` (`Admin`), xác nhận >= 15 khu, >= 200 phòng, >= 180 cư dân, >= 150 hợp đồng, >= 1.200 hóa đơn | PASS |
| `testPreventOverlappingRentalContract` | Tạo hợp đồng phòng trống, chặn tạo hợp đồng mới chồng lấn ngày trên cùng phòng, kiểm thử gia hạn và thanh lý hợp đồng | PASS |
| `testInvalidUtilityReadingsRejected` | Chặn chỉ số điện mới < điện cũ và chỉ số nước mới < nước cũ | PASS |
| `testBatchInvoicesPublishedRuleOverpaymentAndFkDelete` | Tạo hóa đơn hàng loạt theo kỳ, chặn phát hành lại hóa đơn đã `DaPhatHanh`, chặn thu tiền vượt công nợ, chặn xóa `KhuTro` còn phòng | PASS |

---

## 2. Kiểm thử Giao diện Thực tế Java Swing (Fedora Wayland/XWayland `:0`)
Cả hai ứng dụng Java Swing được khởi chạy trực tiếp trên desktop bằng `SportUiVerifier` và `RentalUiVerifier`, kiểm tra render **1366×768 Light Mode** và **1600×920 Dark Mode**, chụp **17 ảnh thật** (`8` ảnh Sân Thể Thao, `9` ảnh Nhà Trọ) tại `screenshots/`.

- **Kiểm tra trực quan từ ảnh chụp:**
  - `MIS_SanTheThao`: Đăng nhập, Dashboard 12 KPI + 5 biểu đồ (Light & Dark), Đặt sân & Lịch trống, Cụm sân/Bảng giá, Dụng cụ, Hóa đơn & Thanh toán, Báo cáo MIS đều hiển thị đầy đủ, không tràn chữ, không chồng chéo.
  - `MIS_NhaTro`: Phát hiện khi kiểm tra ảnh lần đầu KPI `Tổng doanh thu` (`4.660.676.500 đ`) bị cắt nhẹ ở 1366×768, `KpiCardPanel` chưa đổi nền tối ở Dark Mode, và 2 nhãn sidebar dài bị `...`; đã sửa `FONT_KPI = 16`, mở rộng sidebar `260px`, bổ sung `KpiCardPanel.updateUI()` + `refreshThemeColors()`, build lại và chụp lại xác nhận sạch lỗi ở cả Light Mode lẫn Dark Mode.

---

## 3. Giới hạn kiểm thử cần lưu ý
1. **C# WinForms trên Windows:** Chưa khởi chạy trực tiếp hai cửa sổ WinForms trên Windows do môi trường thực thi là Fedora Linux (chỉ đã biên dịch kiểm tra toàn bộ tầng Core = 0 lỗi và kiểm tra cú pháp/kiểu UI với Roslyn `csc.dll`). Cần mở trên Windows bằng `RUN_CSHARP_WINFORMS.bat` để nghiệm thu trực quan WinForms (1366×768, 1920×1080, DPI 125%/150%).
2. **Kết nối SQL Server thực tế:** Các test tự động JUnit 5 chạy trên **Demo Mode** (`sport_demo_data.json` và `rental_demo_data.json`). Backend Spring Boot đã biên dịch thành công nhưng chưa kết nối tới SQL Server live trong môi trường không có instance SQL Server đang chạy.
