package vn.nhatro.desktop.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Cấu hình toàn cục của ứng dụng MIS Nhà trọ Java Swing (API Mode vs Demo Mode, đường dẫn dữ liệu).
 */
public final class AppConfig {
    public enum RunMode { DEMO, API }

    private static final AppConfig INSTANCE = new AppConfig();

    private RunMode runMode = RunMode.DEMO;
    private String apiBaseUrl = "http://localhost:8081";
    private boolean darkMode = false;
    private int pageSize = 100;

    private AppConfig() {}

    public static AppConfig getInstance() { return INSTANCE; }

    public RunMode getRunMode() { return runMode; }
    public void setRunMode(RunMode runMode) { this.runMode = runMode; }
    public String getApiBaseUrl() { return apiBaseUrl; }
    public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }
    public boolean isDarkMode() { return darkMode; }
    public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = Math.max(10, Math.min(200, pageSize)); }

    public Path resolveSeedJsonPath() {
        Path[] candidates = {
                Paths.get("demo-data", "rental_demo_data.json"),
                Paths.get("..", "..", "demo-data", "rental_demo_data.json"),
                Paths.get("..", "demo-data", "rental_demo_data.json"),
                Paths.get("MIS_NhaTro", "demo-data", "rental_demo_data.json"),
                Paths.get("/home/buitanphat/Documents/Project_OOP_2812/MIS_NhaTro/demo-data/rental_demo_data.json")
        };
        for (Path p : candidates) {
            if (Files.isRegularFile(p)) return p.toAbsolutePath().normalize();
        }
        return candidates[0].toAbsolutePath().normalize();
    }

    public Path resolveWorkingJsonPath() {
        Path seed = resolveSeedJsonPath();
        return seed.getParent().resolve("rental_demo_working.json");
    }
}
