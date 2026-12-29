# BUILD REPORT — KẾT QUẢ BIÊN DỊCH & ĐÓNG GÓI

**Môi trường build thực tế:**
- Hệ điều hành: Fedora Linux (`WAYLAND_DISPLAY=wayland-0`)
- Java JDK: OpenJDK 25 (`javac` target `--release 21`) + Apache Maven
- .NET SDK: `.NET SDK 10.0.116` (Roslyn `csc.dll` + `.NET 10.0.16` BCL ref assemblies)

---

## 1. Spring Boot REST API Backends
| Thành phần | Lệnh kiểm tra | Số file Java | Kết quả |
|---|---|---:|---|
| `MIS_SanTheThao/java/` | `mvn -B compile` | 78 | `BUILD SUCCESS` |
| `MIS_NhaTro/java/` | `mvn -B compile` | 73 | `BUILD SUCCESS` |

---

## 2. Java Swing Desktop Applications (`swing-desktop/`)
| Ứng dụng | Lệnh build & package | Số file Java (main+test) | Artifact đầu ra | Kết quả |
|---|---|---:|---|---|
| MIS Sân Thể Thao Swing | `mvn -o -B package` | 33 | `MIS_SanTheThao/java/swing-desktop/target/sport-court-swing-1.0.0.jar` + `target/libs/` | `BUILD SUCCESS` |
| MIS Nhà Trọ Swing | `mvn -o -B package` | 33 | `MIS_NhaTro/java/swing-desktop/target/rental-mis-swing-1.0.0.jar` + `target/libs/` | `BUILD SUCCESS` |

Dependencies được đóng gói sẵn vào `target/libs/`: `flatlaf-3.5.4.jar`, `jfreechart-1.5.5.jar`, `jackson-databind-2.18.2.jar`, `jackson-core-2.18.2.jar`, `jackson-annotations-2.18.2.jar`, `jackson-datatype-jsr310-2.18.2.jar`.

---

## 3. C# WinForms Desktop Applications (`csharp/`)
Do môi trường hiện tại là **Fedora Linux** không cài đặt Windows Desktop Runtime (`Microsoft.WindowsDesktop.App.Ref`), không thể chạy thực thi giao diện WinForms trực tiếp hoặc publish binary `.exe` thực thụ hoàn chỉnh bằng MSBuild Desktop workload trên Linux.

Thay vào đó, toàn bộ mã nguồn C# đã được kiểm tra chặt chẽ bằng trình biên dịch **Roslyn `csc.dll`** của `.NET 10.0.116`:
1. **Biên dịch strict toàn bộ tầng Core (không UI):** `Config/`, `Models/`, `Repositories/`, `Services/`, `Utils/` (dùng chung bộ `GlobalUsings` của `net8.0-windows`):
   - `SportCourtMIS.WinForms` Core (`12` file): **exit = 0**, 0 lỗi, xuất `/tmp/SportCore.dll`.
   - `RentalMIS.WinForms` Core (`12` file): **exit = 0**, 0 lỗi, xuất `/tmp/RentalCore.dll`.
2. **Kiểm tra cú pháp & kiểu nội bộ toàn bộ source WinForms (kể cả `Forms/`, `Dialogs/`, `Components/`, `Charts/`, `Themes/`):**
   - `SportCourtMIS.WinForms` (`29` file `.cs`): `0` lỗi nội bộ ngoài các type thuộc `System.Windows.Forms` / `System.Drawing`.
   - `RentalMIS.WinForms` (`28` file `.cs`): `0` lỗi nội bộ ngoài các type thuộc `System.Windows.Forms` / `System.Drawing`.

### Bước cần chạy tiếp trên Windows 10/11
```bat
BUILD_ALL.bat
RUN_CSHARP_WINFORMS.bat sport
RUN_CSHARP_WINFORMS.bat rental
```
Hoặc mở trực tiếp `MIS_SanTheThao\csharp\SportCourtMIS.sln` và `MIS_NhaTro\csharp\RentalMIS.sln` trong Visual Studio 2022+ để build Debug/Release và publish `.exe`.
