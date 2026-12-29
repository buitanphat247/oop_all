# DESIGN SPECIFICATION — FEDORA GNOME DYNAMIC DESKTOP UI

## 1. Audited Baseline Environment
- **OS:** Fedora Linux 45 (Workstation Edition), Kernel `7.3.11-300.fc45.x86_64`
- **Desktop:** GNOME Shell `51.2` / Mutter `51.2` / GJS `1.90.2` on **Wayland** (`wayland-0`)
- **UI Toolkits:** GTK `3.24.52`, GTK `4.24.2`, Libadwaita `1.10.0`
- **Hardware:** Intel Core Ultra 5 226V (8 CPUs), 15 GiB RAM, Intel Arc Graphics 130V/140V
- **Display:** `eDP-1` `2880x1800@120Hz+vrr` with fractional scale `1.5` (logical `1920x1200`)
- **Theme / Icons:** `Colloid-Dark` / `Colloid`, `color-scheme = 'prefer-dark'`, `enable-animations = false` (reduced motion currently active in dconf)
- **Active Extensions:**
  - `dhruva@narkagni` (Bottom dock, `dynamic-panel=false` -> preserved untouched)
  - `kimpanel@kde.org` (Fcitx5 Vietnamese IM panel -> preserved in Right Island)
  - `background-logo@fedorahosted.org` (Fedora wallpaper logo -> preserved)
  - `Vitals@CoreCoding.com` (Top-right system stats -> potential overlap with Right Island; documented conflict option in installer/rollback)
- **Sensors & Interfaces:** `hwmon9` (`coretemp`), `intel_backlight`, `BAT0` + `ADP0`, `wlo1` + `tailscale0`, `Gvc`, `NM`, `GnomeBluetooth 3.0`, `UPowerGlib`, `Shell.CameraMonitor`

## 2. Three-Island Floating Top Bar Architecture
1. **Left Island (`WorkspaceIndicator`):** Floating capsule inside `#panelLeft`. Renders active workspace as an accent capsule pill (`width: 28px`) and inactive workspaces as compact dots (`8px`), plus optional running application icons. Supports direct click switching, overview toggle, and smooth scroll-wheel navigation.
2. **Center Island (`DynamicHubController`):** Floating capsule inside `#panelCenter` powered by an explicit finite state machine (`IDLE`, `COMPACT`, `EXPANDED`, `NOTIFICATION`, `MEDIA`, `POPOVER`) and priority-coalesced event queue:
   - `IDLE`: Date + time capsule, click toggles Calendar/Hub Popover.
   - `COMPACT`: Mini media pill (album icon, track title, playback indicator) when media is active.
   - `EXPANDED`: Transient animated capsule for Volume, Brightness, AC Charger/Battery, Wi-Fi, Bluetooth, Audio Sink change, Workspace change, Mic mute/activity, Camera in use (`Shell.CameraMonitor`).
   - `NOTIFICATION`: Intercepted banner from `Main.messageTray` without dropping entries from Notification Center.
   - `MEDIA`: Expanded MPRIS controller with album art, progress bar, Play/Pause, Previous, Next.
   - `POPOVER`: Interactive Hub menu with media quick controls, privacy readout, notification center link, and extension preferences shortcut.
3. **Right Island (`SystemMonitor` + `PowerIndicator` + Native Status Preservation):** Floating capsule inside `#panelRight`:
   - Async `/proc/stat`, `/proc/meminfo`, `/proc/loadavg`, `/proc/net/dev`, and `/sys/class/hwmon` (`coretemp`) telemetry with zero subprocess calls, paused automatically when screen is locked (`Main.screenShield`).
   - Event-driven Wi-Fi (`NM`), Bluetooth (`GnomeBluetooth`), VPN (`NM`), Volume (`Gvc`), Microphone (`Gvc`), Input Method (`kimpanel` preserved + fallback `InputSourceManager`), and Battery/Power Profiles (`UPower` + `PowerProfiles`).
   - Detailed popovers per group + dedicated button preserving full access to GNOME Quick Settings (`Main.panel.toggleQuickSettings()`).

## 3. Module Map (`dynamic-desktop-ui@buitanphat.dev`)
- `extension.js`: Lifecycle (`enable`/`disable`), GSettings wiring, clean teardown.
- `floatingPanelManager.js`: Transparent panel shell, 3 floating capsules, DPI/scaling, theme mode, fullscreen/multi-monitor handling.
- `animationEngine.js`: Transition timings (`Hover 120ms`, `Expand 240ms`, `Collapse 210ms`, `Notification 250ms`, `Popover 180ms`), reduced-motion awareness.
- `workspaceIndicator.js`: Left Island workspace pills, running app badges, scroll/click handlers.
- `dynamicHubController.js`: Center Island state machine, event queue, HUD & clock rendering.
- `mediaController.js`: MPRIS D-Bus controller and playback progress updater.
- `notificationIntegration.js`: Non-destructive `Main.messageTray` banner router.
- `systemMonitor.js`: Telemetry readers, Network/BT/VPN/Audio/Input indicators & popovers.
- `powerIndicator.js`: Battery & Power Profile indicator & popover.
- `prefs.js`: GTK4 + Libadwaita preferences window covering all 15 customization controls.
- `stylesheet.css`: Dark (`#0D1017` / `#171B24` / `#89B4FA`) and Light adaptive capsule styling.
