package vn.sport.desktop;

import org.junit.jupiter.api.*;
import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử nghiệp vụ &amp; dữ liệu Demo Mode (4.078+ bản ghi) của MIS Sân Thể Thao.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SportBusinessServiceTest {
    private static SportBusinessService service;

    @BeforeAll
    static void init() {
        AppConfig.get().setRunMode(AppConfig.RunMode.DEMO);
        service = new SportBusinessService();
        service.resetDemoData();
        AuthSession s = service.login("admin_khang", "Admin@123");
        assertEquals("Admin", s.vaiTro);
    }

    @AfterAll
    static void restoreSeed() {
        service.resetDemoData();
    }

    @Test
    @Order(1)
    void testLoginBadPasswordRejected() {
        assertThrows(Exception.class, () -> service.login("admin_khang", "WrongPass999"));
        // Đăng nhập lại admin cho các test sau
        assertEquals("Admin", service.login("admin_khang", "Admin@123").vaiTro);
    }

    @Test
    @Order(2)
    void testDatasetCountsAndDashboardSummary() {
        assertTrue(service.listCumSan().size() >= 15);
        assertTrue(service.listSan(null).size() >= 100);
        assertTrue(service.searchKhachHang(null).size() >= 200);
        assertTrue(service.listDatSan(null).size() >= 500);
        assertTrue(service.listHoaDon().size() >= 400);

        DashboardSummary summary = service.computeDashboardSummary(LocalDate.now().toString());
        assertEquals(service.listCumSan().size(), summary.tongCumSan);
        assertEquals(service.listSan(null).size(), summary.tongSan);
        assertTrue(summary.tongCongNo.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    @Order(3)
    void testPreventOverlappingCourtBooking() {
        List<SanTheThao> ready = service.listSan(null).stream().filter(s -> "SanSang".equals(s.trangThai)).toList();
        SanTheThao court = ready.get(0);
        KhachHang kh = service.searchKhachHang(null).get(0);
        String testDate = "2027-06-15";

        DatSan created = service.createDatSan(court.maSan, kh.maKhachHang, testDate, "18:00", "20:00", new BigDecimal("100000"), "JUnit test", null, 0);
        assertNotNull(created.maDatSan);

        assertThrows(Exception.class, () ->
                service.createDatSan(court.maSan, kh.maKhachHang, testDate, "19:00", "21:00", new BigDecimal("50000"), "Overlap test", null, 0));
    }

    @Test
    @Order(4)
    void testEquipmentStockOverflowAndDamageCompensation() {
        DungCu eq = service.listDungCu(null).stream().filter(d -> d.soLuongKhaDung > 1).findFirst().orElseThrow();
        DatSan booking = service.listDatSan(null).stream()
                .filter(b -> "DaXacNhan".equals(b.trangThai) || "DangChoi".equals(b.trangThai) || "ChoXacNhan".equals(b.trangThai))
                .findFirst().orElseThrow();

        // Vượt tồn kho phải báo lỗi
        assertThrows(Exception.class, () -> service.rentDungCu(booking.maDatSan, eq.maDungCu, eq.soLuongKhaDung + 50, "Vượt kho"));

        // Thuê hợp lệ rồi báo hư hỏng -> số lượng tổng/khả dụng phản ánh đúng
        int beforeAvail = eq.soLuongKhaDung;
        ThueDungCu rent = service.rentDungCu(booking.maDatSan, eq.maDungCu, 1, "Test thuê");
        DungCu afterRent = service.listDungCu(null).stream().filter(d -> d.maDungCu == eq.maDungCu).findFirst().orElseThrow();
        assertEquals(beforeAvail - 1, afterRent.soLuongKhaDung);

        ThueDungCu returned = service.returnDungCu(rent.maThue, "HuHong", "Gãy cán vợt");
        assertEquals("HuHong", returned.trangThai);
    }

    @Test
    @Order(5)
    void testPaymentOverDebtBlockedAndDeleteWithFkBlocked() {
        HoaDon hdWithDebt = service.listHoaDon().stream()
                .filter(h -> "DaPhatHanh".equals(h.trangThai) && h.conNo != null && h.conNo.compareTo(new BigDecimal("1000")) > 0)
                .findFirst().orElseThrow();
        BigDecimal overPay = hdWithDebt.conNo.add(new BigDecimal("500000"));
        assertThrows(Exception.class, () -> service.recordPayment(hdWithDebt.maHoaDon, overPay, "TienMat", "Overpay test"));

        CumSan cumWithCourts = service.listCumSan().get(0);
        assertThrows(Exception.class, () -> service.deleteCumSan(cumWithCourts.maCum));
    }
}
