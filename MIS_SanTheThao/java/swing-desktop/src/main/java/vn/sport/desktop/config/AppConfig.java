package vn.sport.desktop.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Cấu hình chạy ứng dụng Swing (API Mode vs Demo Mode, URL backend, theme Light/Dark).
 */
public final class AppConfig {
    public enum RunMode {
        DEMO("Demo Mode (Dữ liệu cục bộ)"),
        API("API Mode (Spring Boot + SQL Server)");

        private final String label;
        RunMode(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private static final AppConfig INSTANCE = new AppConfig();

    private RunMode runMode = RunMode.DEMO;
    private String apiBaseUrl = "http://localhost:8080";
    private boolean darkMode = false;
    private int pageSize = 100;

    private AppConfig() {}

    public static AppConfig get() { return INSTANCE; }

    public RunMode getRunMode() { return runMode; }
    public void setRunMode(RunMode runMode) { this.runMode = runMode; }

    public String getApiBaseUrl() { return apiBaseUrl; }
    public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl == null ? "" : apiBaseUrl.trim().replaceAll("/+$", ""); }

    public boolean isDarkMode() { return darkMode; }
    public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = Math.max(10, pageSize); }

    public Path resolveSeedDemoFile() {
        Path[] candidates = {
            Paths.get("demo-data/sport_demo_data.json"),
            Paths.get("../demo-data/sport_demo_data.json"),
            Paths.get("../../demo-data/sport_demo_data.json"),
            Paths.get("MIS_SanTheThao/demo-data/sport_demo_data.json"),
            Paths.get("/home/buitanphat/Documents/Project_OOP_2812/MIS_SanTheThao/demo-data/sport_demo_data.json")
        };
        for (Path p : candidates) {
            if (Files.exists(p)) {
                return p.toAbsolutePath().normalize();
            }
        }
        return Paths.get("MIS_SanTheThao/demo-data/sport_demo_data.json").toAbsolutePath();
    }

    public Path resolveWorkingDemoFile() {
        Path seed = resolveSeedDemoFile();
        return seed.getParent().resolve("sport_demo_working.json");
    }
}
