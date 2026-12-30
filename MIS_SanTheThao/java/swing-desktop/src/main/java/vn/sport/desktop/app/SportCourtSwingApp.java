package vn.sport.desktop.app;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.views.LoginFrame;
import vn.sport.desktop.views.MainFrame;

import javax.swing.*;
import java.util.concurrent.CompletableFuture;

/**
 * Entry point của ứng dụng Java Swing Desktop — MIS Quản lý Cụm Sân Thể thao &amp; Cho thuê Dụng cụ.
 * Chủ động nạp sẵn dữ liệu vào RAM ngay khi khởi động để đăng nhập và chuyển trang tức thì.
 */
public final class SportCourtSwingApp {
    private SportCourtSwingApp() {}

    public static void main(String[] args) {
        for (String arg : args) {
            if ("--api".equalsIgnoreCase(arg)) AppConfig.get().setRunMode(AppConfig.RunMode.API);
            if ("--demo".equalsIgnoreCase(arg)) AppConfig.get().setRunMode(AppConfig.RunMode.DEMO);
        }
        CompletableFuture<SportBusinessService> preloadFuture = CompletableFuture.supplyAsync(SportBusinessService::new);

        SwingUtilities.invokeLater(() -> {
            configureAutoHiDpi();
            ThemeManager.applyTheme(false);
            SportBusinessService service = preloadFuture.join();
            showLogin(service);
        });
    }

    private static void configureAutoHiDpi() {
        if (System.getProperty("flatlaf.uiScale") == null) {
            var gd = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
            if (gd.getBounds().width >= 2560 && gd.getDefaultTransform().getScaleX() <= 1.1) {
                System.setProperty("flatlaf.uiScale", "1.8");
            }
        }
    }

    private static void showLogin(SportBusinessService service) {
        new LoginFrame(service, session -> new MainFrame(service, () -> showLogin(service)).setVisible(true)).setVisible(true);
    }
}
