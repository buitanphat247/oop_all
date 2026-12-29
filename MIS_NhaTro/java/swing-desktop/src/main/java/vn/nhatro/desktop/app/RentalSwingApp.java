package vn.nhatro.desktop.app;

import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.views.LoginFrame;

import javax.swing.*;
import java.util.concurrent.CompletableFuture;

/**
 * Entry point của ứng dụng MIS Quản lý Nhà Trọ &amp; Dịch vụ Cư dân.
 * Chủ động nạp trước dữ liệu JSON vào RAM ngay khi khởi động để đăng nhập &amp; chuyển trang tức thì.
 */
public final class RentalSwingApp {
    private RentalSwingApp() {}

    public static void main(String[] args) {
        // Nạp trước dữ liệu Demo vào RAM song song với quá trình khởi tạo giao diện
        CompletableFuture<RentalBusinessService> preloadFuture = CompletableFuture.supplyAsync(RentalBusinessService::new);

        SwingUtilities.invokeLater(() -> {
            if (System.getProperty("flatlaf.uiScale") == null) {
                var gd = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
                if (gd.getBounds().width >= 2560 && gd.getDefaultTransform().getScaleX() <= 1.1) {
                    System.setProperty("flatlaf.uiScale", "1.8");
                }
            }
            ThemeManager.applyTheme(false);
            RentalBusinessService service = preloadFuture.join();
            new LoginFrame(service).setVisible(true);
        });
    }
}
