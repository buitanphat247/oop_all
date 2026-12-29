using RentalMIS.WinForms.Forms;
using RentalMIS.WinForms.Services;

namespace RentalMIS.WinForms;

/// <summary>
/// Entry point của ứng dụng C# WinForms Quản lý Nhà Trọ &amp; Dịch vụ Cư dân.
/// Hỗ trợ 2 chế độ: Demo Mode (JSON local 11.912+ bản ghi) và API Mode (Spring Boot 8081 + SQL Server).
/// </summary>
internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();

        var session = new AuthSessionService();
        using var apiClient = new ApiClient(session);
        var service = new RentalAppService(apiClient, session);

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
