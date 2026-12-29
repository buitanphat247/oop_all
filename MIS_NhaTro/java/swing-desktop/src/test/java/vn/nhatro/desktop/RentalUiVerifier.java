package vn.nhatro.desktop;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.AuthSession;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.views.LoginFrame;
import vn.nhatro.desktop.views.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Khởi chạy thực tế MIS Nhà Trọ (Java Swing) trên màn hình, chuyển qua các module và lưu ảnh chụp thực tế.
 */
public final class RentalUiVerifier {
    public static void main(String[] args) throws Exception {
        Path outDir = Paths.get("/home/buitanphat/Documents/Project_OOP_2812/MIS_NhaTro/screenshots");
        Files.createDirectories(outDir);

        AppConfig.getInstance().setRunMode(AppConfig.RunMode.DEMO);
        RentalBusinessService service = new RentalBusinessService();
        service.resetDemoData();

        // 1. LoginFrame Light Mode
        final LoginFrame[] loginHolder = new LoginFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            ThemeManager.applyTheme(false);
            loginHolder[0] = new LoginFrame(service);
            loginHolder[0].setVisible(true);
            loginHolder[0].toFront();
        });
        Thread.sleep(900);
        captureWindow(loginHolder[0], outDir.resolve("01_login_light.png"));
        SwingUtilities.invokeAndWait(() -> loginHolder[0].dispose());

        // 2. MainFrame Light Mode at 1366x768
        AuthSession s = service.login("admin", "Admin@123");
        final MainFrame[] mainHolder = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            ThemeManager.applyTheme(false);
            mainHolder[0] = new MainFrame(service, s);
            mainHolder[0].setSize(1366, 768);
            mainHolder[0].setLocationRelativeTo(null);
            mainHolder[0].setVisible(true);
        });
        Thread.sleep(1600);
        captureWindow(mainHolder[0], outDir.resolve("02_dashboard_light_1366x768.png"));

        String[][] screens = {
                {"khu_phong", "03_khu_tro_so_do_phong.png"},
                {"cu_dan", "04_quan_ly_cu_dan.png"},
                {"hop_dong", "05_hop_dong_dich_vu.png"},
                {"chi_so", "06_chi_so_dien_nuoc.png"},
                {"hoa_don", "07_hoa_don_thanh_toan.png"},
                {"bao_cao", "08_bao_cao_thong_ke.png"}
        };
        for (String[] sc : screens) {
            SwingUtilities.invokeAndWait(() -> mainHolder[0].showView(sc[0]));
            Thread.sleep(1200);
            captureWindow(mainHolder[0], outDir.resolve(sc[1]));
        }

        // 3. Dark Mode verification
        SwingUtilities.invokeAndWait(() -> {
            AppConfig.getInstance().setDarkMode(true);
            ThemeManager.applyTheme(true);
            mainHolder[0].setSize(1600, 920);
            mainHolder[0].showView("dashboard");
        });
        Thread.sleep(1400);
        captureWindow(mainHolder[0], outDir.resolve("09_dashboard_dark.png"));

        SwingUtilities.invokeAndWait(() -> mainHolder[0].dispose());
        service.resetDemoData();
        System.out.println("RENTAL_SCREENSHOTS_CAPTURED=9");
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
