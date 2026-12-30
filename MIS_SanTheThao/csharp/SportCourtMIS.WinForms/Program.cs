using SportCourtMIS.WinForms.Forms;
using SportCourtMIS.WinForms.Services;

namespace SportCourtMIS.WinForms;

/// <summary>
/// Entry point của ứng dụng C# WinForms Quản lý Cụm Sân Thể thao &amp; Cho thuê Dụng cụ.
/// Hỗ trợ 2 chế độ: Demo Mode (JSON local 4.078+ bản ghi) và API Mode (Spring Boot + SQL Server).
/// </summary>
internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();

        var session = new AuthSessionService();
        using var apiClient = new ApiClient(session);
        var service = new SportAppService(apiClient, session);
        _ = Task.Run(() =>
        {
            try { service.PreloadDemoData(); } catch { /* ignore */ }
        });

        while (true)
        {
            using var loginForm = new LoginForm(service, session);
            if (loginForm.ShowDialog() != DialogResult.OK)
            {
                break;
            }

            using var mainForm = new MainForm(service, session);
            Application.Run(mainForm);

            if (!mainForm.LogoutRequested)
            {
                break;
            }

            session.Clear();
        }
    }
}
