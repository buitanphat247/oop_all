namespace RentalMIS.WinForms.Config;

public enum AppRunMode
{
    Demo = 0,
    Api = 1
}

/// <summary>
/// Cấu hình toàn cục của RentalMIS WinForms (Demo JSON cục bộ vs REST API Spring Boot cổng 8081).
/// </summary>
public sealed class AppConfig
{
    public static AppConfig Current { get; } = new();

    public AppRunMode RunMode { get; set; } = AppRunMode.Demo;
    public string ApiBaseUrl { get; set; } = "http://localhost:8081";
    public bool DarkMode { get; set; } = false;
    public int PageSize { get; set; } = 100;

    public string ResolveSeedJsonPath()
    {
        string baseDir = AppContext.BaseDirectory;
        string[] candidates =
        [
            Path.Combine(baseDir, "demo-data", "rental_demo_data.json"),
            Path.Combine(baseDir, "..", "..", "..", "..", "demo-data", "rental_demo_data.json"),
            Path.Combine(Environment.CurrentDirectory, "demo-data", "rental_demo_data.json"),
            Path.Combine(Environment.CurrentDirectory, "..", "demo-data", "rental_demo_data.json"),
            @"C:\Project_OOP_2812\MIS_NhaTro\demo-data\rental_demo_data.json",
            "/home/buitanphat/Documents/Project_OOP_2812/MIS_NhaTro/demo-data/rental_demo_data.json"
        ];
        foreach (string c in candidates)
        {
            string full = Path.GetFullPath(c);
            if (File.Exists(full)) return full;
        }
        return Path.GetFullPath(candidates[0]);
    }

    public string ResolveWorkingJsonPath()
    {
        string seed = ResolveSeedJsonPath();
        string dir = Path.GetDirectoryName(seed) ?? AppContext.BaseDirectory;
        return Path.Combine(dir, "rental_demo_working.json");
    }
}
