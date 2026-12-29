# DATA REPORT — BÁO CÁO DỮ LIỆU MẪU & TOÀN VẸN NGHIỆP VỤ

Báo cáo thống kê số lượng bản ghi thực tế đã sinh trong cả hai bộ dữ liệu `SeedData.sql` (SQL Server) và `demo-data/*.json` (Demo Mode cho Java Swing & C# WinForms).

## 1. Dự án 01 — MIS Cụm Sân Thể Thao (`MIS_SanTheThao`)

| STT | Thực thể (Bảng) | Yêu cầu tối thiểu | Số lượng thực tế | Trạng thái |
|---|---|---:|---:|---|
| 1 | `VaiTro` | 3 | 3 | Đạt |
| 2 | `NguoiDung` | 150 | 160 | Đạt |
| 3 | `CumSan` | 15 | 16 | Đạt |
| 4 | `SanTheThao` | 100 | 112 | Đạt |
| 5 | `KhachHang` | 200 | 210 | Đạt |
| 6 | `KhungGioGia` | 100 | 128 | Đạt |
| 7 | `DatSan` | 500 | 560 | Đạt |
| 8 | `DungCu` | 100 | 112 | Đạt |
| 9 | `ThueDungCu` | 300 | 340 | Đạt |
| 10 | `HoaDon` | 400 | 440 | Đạt |
| 11 | `ChiTietHoaDon` | 1.000 | 1.232 | Đạt |
| 12 | `ThanhToan` | 300 | 545 | Đạt |
| 13 | `BaoTriSan` | 100 | 110 | Đạt |
| 14 | `ThongBao` | 100 | 110 | Đạt |
| **Tổng** | **14 thực thể** | **3.368** | **4.078** | **Đạt (121%)** |

### Kiểm tra ràng buộc toàn vẹn (`VerifyData.sql` & JSON Validator)
- Không trùng khóa chính hoặc khóa ngoại.
- Không có lịch đặt sân (`DatSan`) trùng khung giờ trên cùng `MaSan` khi trạng thái khác `Huy` (`0` xung đột).
- Tất cả hóa đơn thỏa mãn `TongTien == SUM(ChiTietHoaDon.ThanhTien)` và `SUM(ThanhToan.SoTien) <= TongTien`.
- Tồn kho dụng cụ đảm bảo `0 <= SoLuongKhaDung <= SoLuongTong`.

---

## 2. Dự án 02 — MIS Nhà Trọ & Dịch vụ Cư dân (`MIS_NhaTro`)

| STT | Thực thể (Bảng) | Yêu cầu tối thiểu | Số lượng thực tế | Trạng thái |
|---|---|---:|---:|---|
| 1 | `VaiTro` | 3 | 3 | Đạt |
| 2 | `NguoiDung` | 150 | 160 | Đạt |
| 3 | `KhuTro` | 15 | 16 | Đạt |
| 4 | `Phong` | 200 | 220 | Đạt |
| 5 | `CuDan` | 180 | 190 | Đạt |
| 6 | `HopDongThue` | 150 | 165 | Đạt |
| 7 | `DichVu` | 20 | 20 | Đạt |
| 8 | `DangKyDichVu` | 400 | 658 | Đạt |
| 9 | `ChiSoDienNuoc` | 1.200 | 1.500 | Đạt |
| 10 | `HoaDon` | 1.200 | 1.260 | Đạt |
| 11 | `ChiTietHoaDon` | 3.600 | 6.282 | Đạt |
| 12 | `ThanhToan` | 1.000 | 1.218 | Đạt |
| 13 | `SuCoBaoTri` | 100 | 110 | Đạt |
| 14 | `ThongBao` | 100 | 110 | Đạt |
| **Tổng** | **14 thực thể** | **8.318** | **11.912** | **Đạt (143%)** |

### Kiểm tra ràng buộc toàn vẹn (`VerifyData.sql` & JSON Validator)
- `Phong` tuân thủ trạng thái DB (`SanSang`: 206, `BaoTri`: 10, `Ngung`: 4).
- Không có hai `HopDongThue` trạng thái `HieuLuc` trùng khoảng thời gian trên cùng `MaPhong` (`0` xung đột).
- Toàn bộ chỉ số điện nước thỏa mãn `DienMoi >= DienCu` và `NuocMoi >= NuocCu`.
- Tất cả hóa đơn thỏa mãn `TongTien == SUM(ChiTietHoaDon.ThanhTien)` và `SUM(ThanhToan.SoTien) <= TongTien`.
