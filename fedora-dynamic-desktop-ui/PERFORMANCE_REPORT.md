# PERFORMANCE REPORT — FEDORA GNOME DYNAMIC DESKTOP UI

**Date:** 2026-12-30  
**Host:** Fedora Linux 45 (Workstation Edition), Kernel `7.3.11-300.fc45.x86_64`  
**Hardware:** Intel Core Ultra 5 226V (8 CPUs), 15 GiB RAM, Intel Arc Graphics 130V/140V  
**Display:** `eDP-1` `2880x1800@120Hz+vrr`, fractional scale `1.5` (logical `1920x1200`)  
**Desktop Stack:** GNOME Shell `51.2`, Mutter `51.2`, GJS `1.90.2`, Wayland (`wayland-0` / nested `wayland-1`)

---

## 1. Optimization Architecture Implemented

1. **Zero Subprocess Polling:** CPU (`/proc/stat`), RAM (`/proc/meminfo`), Load (`/proc/loadavg`), CPU Package Temp (`/sys/class/hwmon/hwmon9/temp1_input`), and Network throughput (`/proc/net/dev`) are read asynchronously via `Gio.File.load_contents_async` inside a single consolidated `GLib.PRIORITY_LOW` timer (default `2000ms`), without spawning shell subprocesses.
2. **Event-Driven Subsystems:**
   - **Wi-Fi & VPN:** `NM.Client` GObject property/signal listeners.
   - **Bluetooth:** `GnomeBluetooth.Client` and `GListModel` signal listeners.
   - **Audio Output / Mic:** Shares GNOME Shell's existing singleton `VolumeStatus.getMixerControl()` (`Gvc.MixerControl`) instead of opening an extra PulseAudio/PipeWire client.
   - **Power & Charging:** `org.freedesktop.UPower` (`DisplayDevice`) and `org.freedesktop.UPower.PowerProfiles` D-Bus `g-properties-changed` signals.
   - **Camera Privacy:** Native `Shell.CameraMonitor` `notify::cameras-in-use` binding.
   - **MPRIS Media:** `org.freedesktop.DBus` `NameOwnerChanged` + `g-properties-changed`; playback `Position` polling (`1000ms`) runs **only** while `PlaybackStatus === 'Playing'` and the expanded `MEDIA` view is visible.
3. **Screen-Lock Power Saving:** Telemetry timer automatically halts when `Main.screenShield.locked` becomes `true` and resumes on unlock.
4. **Animation Coalescing & Reduced Motion:** `DynamicHubController` coalesces repeated hardware OSD events (`Volume`, `Brightness`) in-place without tearing down or re-expanding the capsule, and `AnimationEngine` guards every transition with `remove_all_transitions()`.

---

## 2. Measured Baseline vs. Active Runtime Benchmarks

### A. Primary Desktop Session Baseline (Pre-Deploy, `wayland-0`, PID `4893`)
Measured with `ps -eo pid,%cpu,%mem,rss,vsz,comm` before installing `dynamic-desktop-ui@buitanphat.dev` (with `Vitals@CoreCoding.com`, `dhruva@narkagni`, `kimpanel@kde.org`, `background-logo@fedorahosted.org` active):
- `gnome-shell`: **RSS `353,080 KB`** (`~344.8 MB`, `2.2%` RAM), VSZ `3,927,544 KB`, CPU `2.2%`
- `fcitx5`: **RSS `35,192 KB`** (`~34.4 MB`, `0.2%` RAM), CPU `0.0%`

After disabling `Vitals@CoreCoding.com` on `wayland-0` (PID `4893`):
- `gnome-shell`: **RSS `350,784 KB`** (`2.2%` RAM), CPU `2.3%`
- `fcitx5`: **RSS `35,192 KB`** (`0.2%` RAM), CPU `0.0%`

### B. Controlled A/B Runtime Measurement (`gnome-shell --devkit`, GNOME Shell 51.2)
Measured inside an isolated `dbus-run-session` GNOME Shell 51.2 instance (`wayland-1`) over 5-second sampling windows via `/proc/<pid>/stat` (`100` jiffies/s `USER_HZ`) and `ps`:

| Metric | Baseline (Extension `INACTIVE`) | With `dynamic-desktop-ui` (`ACTIVE`) | Delta / Observation |
|---|---|---|---|
| **Extension State** | `INACTIVE` | `ACTIVE` (`GetExtensionErrors`: `[]`) | Clean enable & disable |
| **GNOME Shell RSS** | `237,804 KB` | `231,116 KB` → `231,168 KB` (after 5s) | `+52 KB` across 5s active telemetry window (no memory leak) |
| **GNOME Shell Threads (`NLWP`)** | `29` | `29` | `+0` threads |
| **5s CPU Jiffies (`utime + stime`)** | `+4 utime / +0 stime` (`0.04s / 5s`) | `+11 utime / +1 stime` (`0.12s / 5s`) | `+0.08s` over 5s (`~1.6%` of 1 core / `~0.2%` of 8-CPU system) |
| **Runtime JS/CSS Errors** | `0` from extension | `0` from extension | Clean `disable()` → `INACTIVE` verified |

---

## 3. Lifecycle & Teardown Verification
- **Enable → Disable → Re-enable cycle:** Verified inside `gnome-shell --devkit`; `enable()` transitions cleanly to `ACTIVE`, `disable()` restores `#panel`, `Main.layoutManager.panelBox`, `Main.osdWindowManager.show`/`showAll`, `Main.messageTray._showNotification`, and stock `activities` / `dateMenu` / `quickSettings` slots, transitioning cleanly to `INACTIVE`.
- **Preferences (`prefs.js`) verification:** Verified GTK4 `4.24.2` + Libadwaita `1.10.0` startup and all 3 tabs (`Hub & Style`, `Layout`, `Indicators`) with zero markup or schema errors.
