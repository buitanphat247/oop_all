package vn.sport.desktop;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.views.LoginFrame;
import vn.sport.desktop.views.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Khởi chạy thực tế MIS Sân Thể Thao (Java Swing) trên màn hình, chuyển qua các module và lưu ảnh chụp thực tế.
 */
public final class SportUiVerifier {
    public static void main(String[] args) throws Exception {
        Path outDir = Paths.get("/home/buitanphat/Documents/Project_OOP_2812/MIS_SanTheThao/screenshots");
        Files.createDirectories(outDir);

        AppConfig.get().setRunMode(AppConfig.RunMode.DEMO);
        SportBusinessService service = new SportBusinessService();
        service.resetDemoData();

        // 1. LoginFrame Light Mode
        final LoginFrame[] loginHolder = new LoginFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            ThemeManager.applyTheme(false);
            loginHolder[0] = new LoginFrame(service, s -> {});
            loginHolder[0].setVisible(true);
            loginHolder[0].toFront();
        });
        Thread.sleep(900);
        captureWindow(loginHolder[0], outDir.resolve("01_login_light.png"));
        SwingUtilities.invokeAndWait(() -> loginHolder[0].dispose());

        // 2. MainFrame Light Mode at 1366x768
        service.login("admin_khang", "Admin@123");
        final MainFrame[] mainHolder = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            ThemeManager.applyTheme(false);
            mainHolder[0] = new MainFrame(service, () -> {});
            mainHolder[0].setSize(1366, 768);
            mainHolder[0].setLocationRelativeTo(null);
            mainHolder[0].setVisible(true);
        });
        Thread.sleep(1600);
        captureWindow(mainHolder[0], outDir.resolve("02_dashboard_light_1366x768.png"));

        String[][] screens = {
                {"datsan", "03_dat_san_lich_trong.png"},
                {"cumsan", "04_cum_san_bang_gia.png"},
                {"dungcu", "05_dung_cu_cho_thue.png"},
                {"hoadon", "06_hoa_don_thanh_toan.png"},
                {"baocao", "07_bao_cao_thong_ke.png"}
        };
        for (String[] sc : screens) {
            SwingUtilities.invokeAndWait(() -> mainHolder[0].activateView(sc[0]));
            Thread.sleep(1200);
            captureWindow(mainHolder[0], outDir.resolve(sc[1]));
        }

        // 3. Dark Mode verification at 1920x1080
        SwingUtilities.invokeAndWait(() -> {
            AppConfig.get().setDarkMode(true);
            ThemeManager.applyTheme(true);
            mainHolder[0].setSize(1600, 920);
            mainHolder[0].activateView("dashboard");
        });
        Thread.sleep(1400);
        captureWindow(mainHolder[0], outDir.resolve("08_dashboard_dark.png"));

        SwingUtilities.invokeAndWait(() -> mainHolder[0].dispose());
        service.resetDemoData();
        System.out.println("SPORT_SCREENSHOTS_CAPTURED=8");
        System.exit(0);
    }

    private static void captureWindow(Window w, Path target) throws Exception {
        BufferedImage img = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_ARGB);
        SwingUtilities.invokeAndWait(() -> {
            w.validate();
            Graphics2D g = img.createGraphics();
            w.paintAll(g);
            g.dispose();
        });
        ImageIO.write(img, "png", target.toFile());
    }
}
