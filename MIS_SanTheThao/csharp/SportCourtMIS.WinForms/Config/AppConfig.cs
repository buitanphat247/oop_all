namespace SportCourtMIS.WinForms.Config;

public enum AppRunMode
{
    Demo,
    Api
}

/// <summary>
/// Cấu hình chạy WinForms (Demo Mode vs API Mode, URL backend, Light/Dark, phân trang).
/// </summary>
public sealed class AppConfig
{
    public static AppConfig Current { get; } = new();

    public AppRunMode RunMode { get; set; } = AppRunMode.Demo;
    public string ApiBaseUrl { get; set; } = "http://localhost:8080";
    public bool DarkMode { get; set; }
    public int PageSize { get; set; } = 25;

    public string ResolveSeedDemoPath()
    {
        string[] candidates =
        [
            Path.Combine(AppContext.BaseDirectory, "demo-data", "sport_demo_data.json"),
            Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "..", "demo-data", "sport_demo_data.json")),
            Path.GetFullPath(Path.Combine(Directory.GetCurrentDirectory(), "demo-data", "sport_demo_data.json")),
            Path.GetFullPath(Path.Combine(Directory.GetCurrentDirectory(), "..", "demo-data", "sport_demo_data.json")),
            @"MIS_SanTheThao/demo-data/sport_demo_data.json"
        ];
        foreach (string p in candidates)
        {
            if (File.Exists(p)) return p;
        }
        return Path.GetFullPath(Path.Combine("demo-data", "sport_demo_data.json"));
    }

    public string ResolveWorkingDemoPath()
    {
        string seed = ResolveSeedDemoPath();
        return Path.Combine(Path.GetDirectoryName(seed) ?? ".", "sport_demo_working.json");
    }
}
