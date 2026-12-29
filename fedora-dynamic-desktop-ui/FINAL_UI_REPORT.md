# FINAL UI REPORT — FEDORA GNOME DYNAMIC DESKTOP UI

## 1. Summary of Audit & Environment
- **Distribution:** Fedora Linux 45 (Workstation Edition), Kernel `7.3.11-300.fc45.x86_64`
- **Desktop Environment:** GNOME Shell `51.2`, Mutter `51.2`, GJS `1.90.2`, Wayland (`wayland-0`)
- **Toolkits:** GTK `3.24.52`, GTK `4.24.2`, Libadwaita `1.10.0`
- **Display Configuration:** `eDP-1` `2880x1800@120Hz+vrr`, fractional scaling `1.5` (logical `1920x1200`)
- **Preserved Environment:**
  - Bottom Dock (`dhruva@narkagni`) preserved untouched (`dynamic-panel=false`, `dock-position='BOTTOM'`).
  - Vietnamese Input Method (`fcitx5` + `fcitx5-unikey` + `kimpanel@kde.org`) preserved untouched (`fcitx5` running at `0.0%` CPU, `35,192 KB` RSS).
  - GNOME Quick Settings (`Main.panel.statusArea.quickSettings`) and Calendar/Notification Center (`Main.panel.statusArea.dateMenu`) remain mapped and accessible via click and shortcuts (`<Super>S`, `<Super>M`).
- **Pre-existing Conflict Handled:** `Vitals@CoreCoding.com` was paused (`gnome-extensions disable`) with user approval to avoid duplicate CPU/RAM/Temp indicators in the Right Island. Full restoration is preserved in the backup snapshot.
- **Reduced Motion Handling:** Audit detected `org.gnome.desktop.interface enable-animations = false` on the host. System dconf was left untouched (`false`), and extension setting `respect-reduced-motion` was set to `false` (per user approval) so capsule transitions animate smoothly while keeping the rest of the desktop unaltered.

---

## 2. Backup & Rollback Readiness
- **Backup Snapshot Created:** `backups/snapshot_20261230_002944` (and `backups/snapshot_20261230_003550`), symlinked at `backups/latest`.
- **Backed-Up Assets:** Complete `dconf` dumps (`/`, `/org/gnome/shell/`, `/org/gnome/desktop/`, `/org/gnome/mutter/`), enabled/disabled extension lists, `~/.local/share/gnome-shell/extensions`, `~/.themes`, `~/.local/share/icons`, `~/.config/monitors.xml`, and `~/.config/fcitx5`.
- **Scripts Included:** `BACKUP.sh`, `ROLLBACK.sh`, `INSTALL.sh`, `UNINSTALL.sh`.

---

## 3. Implemented Deliverables
Located in `/home/buitanphat/Documents/Project_OOP_2812/fedora-dynamic-desktop-ui/`:
- `extension/metadata.json` — Extension descriptor targeting GNOME Shell `49–51` (`dynamic-desktop-ui@buitanphat.dev`)
- `extension/schemas/org.gnome.shell.extensions.dynamic-desktop-ui.gschema.xml` — 33 compiled GSettings keys
- `extension/extension.js` — Lifecycle entry point
- `extension/floatingPanelManager.js` — Transparent `#panel` + floating capsule geometry (`panelBox` vertical margins, `translation_x` horizontal margins), Dark/Light adaptive mode, fullscreen handling, multi-monitor secondary bars
- `extension/workspaceIndicator.js` — Left Island animated workspace pills, dots, running app icons, click & scroll handlers
- `extension/dynamicHubController.js` — Center Island finite state machine (`IDLE`, `COMPACT`, `EXPANDED`, `NOTIFICATION`, `MEDIA`, `POPOVER`) + priority queue + WallClock + OSD (`show` & `showAll`) hooks
- `extension/animationEngine.js` — Clutter/St ease wrappers (`Hover 120ms`, `Expand 240ms`, `Collapse 210ms`, `Notification 250ms`, `Popover 180ms`)
- `extension/mediaController.js` — MPRIS2 D-Bus playback metadata, album art, controls, and active-only progress timer
- `extension/notificationIntegration.js` — Non-destructive `Main.messageTray._showNotification` integration
- `extension/systemMonitor.js` — Async `/proc` & `hwmon` (`coretemp`) telemetry + NM (`Wi-Fi`, `VPN`) + `GnomeBluetooth` + `Gvc` (`Volume`, `Mic`) + `Shell.CameraMonitor` + `kimpanel` preservation + Quick Settings launcher + interactive popovers
- `extension/powerIndicator.js` — `UPower` battery/charging indicator & `PowerProfiles` popover
- `extension/prefs.js` — GTK4 + Libadwaita Preferences UI (`Hub & Style`, `Layout`, `Indicators` + Reset Defaults)
- `extension/stylesheet.css` — Dark (`#0D1017` / `#171B24` / `#89B4FA`) and Light capsule stylesheet
- `dist/dynamic-desktop-ui@buitanphat.dev.shell-extension.zip` — Packed installable bundle (installed to `~/.local/share/gnome-shell/extensions/dynamic-desktop-ui@buitanphat.dev/`)

---

## 4. Verification Results & Live Session Note

### Verified Checks
- **GJS / Node Syntax & Resource Imports:** All 10 `.js` modules passed syntax check and GNOME Shell `51.2` `libshell-51.so` / `org.gnome.Shell.Extensions.src.gresource` resource verification.
- **GSettings Schema:** All 33 keys compiled via `glib-compile-schemas` and verified via `Gio.SettingsSchemaSource` in `gjs -m`.
- **Runtime Test (`gnome-shell --devkit`):** Verified `enable()` (`State: ACTIVE`, `GetExtensionErrors: []`), `notify-send` handling, live GSettings mutations (`theme-mode`, `compact-mode`, `accent-color`, `reset-recursively`), `disable()` (`State: INACTIVE`), and re-`enable()` with **0 extension errors**.
- **Preferences UI (`prefs.js`) Screenshots:** Rendered and visually verified via GTK4 `WidgetPaintable` on live `wayland-0`:
  - `screenshots/prefs_hub_style.png`
  - `screenshots/prefs_layout.png`
  - `screenshots/prefs_indicators.png`

### Current Live Wayland Session (`wayland-0`) Activation Note & Screenshot Scope
- On GNOME Shell Wayland, the already-running compositor process (`PID 4893`) only indexes newly added user extension directories in `~/.local/share/gnome-shell/extensions/` upon session startup (and ignores/strips unrecognized UUIDs from `dconf` until restart).
- Additionally, `org.gnome.Shell.Screenshot` restricts non-interactive D-Bus screenshot calls (`AccessDenied` outside `SettingsDaemon.MediaKeys` and `xdg-desktop-portal-gnome`), and `mutter-devkit`, `grim`, and `gnome-screenshot` are not installed on this host.
- **Next step to activate on your primary `wayland-0` session:** Log out and log back in (so GNOME Shell indexes `dynamic-desktop-ui@buitanphat.dev`), then run:
  ```bash
  gnome-extensions enable dynamic-desktop-ui@buitanphat.dev
  gnome-extensions prefs dynamic-desktop-ui@buitanphat.dev
  ```
- To capture a screenshot of your live desktop Top Bar after logging back in, press **`Print`** (native GNOME Screenshot UI). To revert everything to the exact state prior to installation at any time, run `./ROLLBACK.sh`.
