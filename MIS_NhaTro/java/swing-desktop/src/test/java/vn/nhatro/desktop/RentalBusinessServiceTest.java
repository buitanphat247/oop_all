package vn.nhatro.desktop;

import org.junit.jupiter.api.*;
import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử nghiệp vụ &amp; dữ liệu Demo Mode (11.912+ bản ghi) của MIS Nhà Trọ.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RentalBusinessServiceTest {
    private static RentalBusinessService service;

    @BeforeAll
    static void init() throws Exception {
        AppConfig.getInstance().setRunMode(AppConfig.RunMode.DEMO);
        service = new RentalBusinessService();
        service.resetDemoData();
        AuthSession s = service.login("admin", "Admin@123");
        assertEquals("Admin", s.vaiTro);
    }

    @AfterAll
    static void restoreSeed() throws Exception {
        service.resetDemoData();
    }

    @Test
    @Order(1)
    void testLoginAndDatasetVolumes() throws Exception {
        assertThrows(Exception.class, () -> service.login("admin", "SaiMatKhau"));
        assertEquals("Admin", service.login("admin", "Admin@123").vaiTro);

        assertTrue(service.listKhuTro().size() >= 15);
        assertTrue(service.listPhong(null).size() >= 200);
        assertTrue(service.listCuDan(null).size() >= 180);
        assertTrue(service.listHopDong().size() >= 150);
        assertTrue(service.listHoaDon().size() >= 1200);

        DashboardSummary sum = service.computeDashboardSummary();
        assertEquals(service.listPhong(null).size(), sum.tongPhong);
        assertTrue(sum.tongDoanhThu.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @Order(2)
    void testPreventOverlappingRentalContract() throws Exception {
        Phong emptyRoom = service.findAvailableRooms(null, "2027-01-01", "2027-12-31").stream().findFirst().orElseThrow();
        CuDan cd = service.listCuDan(null).get(0);

        HopDongThue hd = service.createHopDong(emptyRoom.maPhong, cd.maCuDan, "HD-TEST-001",
                "2027-01-01", "2027-12-31", new BigDecimal("3500000"), new BigDecimal("3500000"), "JUnit test");
        assertEquals("HieuLuc", hd.trangThai);

        // Chồng lấn ngày thuê cùng phòng phải báo lỗi
        assertThrows(Exception.class, () -> service.createHopDong(emptyRoom.maPhong, cd.maCuDan, "HD-TEST-002",
                "2027-06-01", "2028-05-31", new BigDecimal("3500000"), new BigDecimal("3500000"), "Overlap"));

        // Gia hạn và thanh lý hoạt động bình thường
        HopDongThue extended = service.giaHanHopDong(hd.maHopDong, "2028-06-30", new BigDecimal("3700000"), "Gia hạn");
        assertEquals("2028-06-30", extended.ngayKetThuc);
        HopDongThue liquidated = service.thanhLyHopDong(hd.maHopDong, "2027-01-05", "Thanh lý test");
        assertEquals("ThanhLy", liquidated.trangThai);
    }

    @Test
    @Order(3)
    void testInvalidUtilityReadingsRejected() throws Exception {
        Phong room = service.listPhong(null).get(0);
        ChiSoDienNuoc badElec = new ChiSoDienNuoc();
        badElec.maPhong = room.maPhong;
        badElec.thang = 7;
        badElec.nam = 2027;
        badElec.dienCu = 500;
        badElec.dienMoi = 420;
        badElec.nuocCu = 50;
        badElec.nuocMoi = 60;
        assertThrows(Exception.class, () -> service.recordBatchChiSo(List.of(badElec)));

        ChiSoDienNuoc badWater = new ChiSoDienNuoc();
        badWater.maPhong = room.maPhong;
        badWater.thang = 7;
        badWater.nam = 2027;
        badWater.dienCu = 500;
        badWater.dienMoi = 560;
        badWater.nuocCu = 80;
        badWater.nuocMoi = 70;
        assertThrows(Exception.class, () -> service.recordBatchChiSo(List.of(badWater)));
    }

    @Test
    @Order(4)
    void testBatchInvoicesPublishedRuleOverpaymentAndFkDelete() throws Exception {
        BatchInvoiceResult batch = service.generateBatchInvoices(null, 8, 2027, "2027-08-10");
        assertTrue(batch.createdCount > 0);
        HoaDon first = batch.createdInvoices.get(0);
        assertEquals("DaPhatHanh", first.trangThai);

        // Hóa đơn đã phát hành không được phát hành lại
        assertThrows(Exception.class, () -> service.phatHanhHoaDon(first.maHoaDon));

        // Không được thanh toán vượt công nợ
        assertThrows(Exception.class, () -> service.recordPayment(first.maHoaDon, first.conNo.add(new BigDecimal("1000")), "TienMat", "Overpay"));

        // Không được xóa Khu trọ đang có phòng
        KhuTro k = service.listKhuTro().get(0);
        assertThrows(Exception.class, () -> service.deleteKhuTro(k.maKhu));
    }
}
