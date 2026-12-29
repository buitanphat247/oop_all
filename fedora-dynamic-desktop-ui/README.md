# Fedora GNOME Dynamic Desktop UI

Modular GNOME Shell extension (`dynamic-desktop-ui@buitanphat.dev`) engineered for **Fedora Linux 45 (GNOME Shell 51.2 / Mutter 51.2 / Wayland)** featuring a three-island floating Top Bar, Adaptive Dynamic Hub state machine, MPRIS media controller, unified async system telemetry, and GTK4/Libadwaita Preferences.

## Features
- **Left Island (Workspace Indicator):** Animated capsule pill for active workspace, dot indicators for inactive workspaces, running app icons, click-to-switch, scroll-wheel switching, and Overview trigger.
- **Center Island (Adaptive Dynamic Hub):** Explicit finite state machine (`IDLE`, `COMPACT`, `EXPANDED`, `NOTIFICATION`, `MEDIA`, `POPOVER`) with coalesced event queue for Volume, Brightness, Charger/Battery, Wi-Fi, Bluetooth, Audio Output, Workspace, Microphone, Camera (`Shell.CameraMonitor`), Notifications (`MessageTray`), and MPRIS Media Playback.
- **Right Island (System Status):** Async `/proc` & `/sys/class/hwmon` CPU, RAM, Load, CPU Temp, Network Up/Down; event-driven Wi-Fi, Bluetooth, VPN, Volume (with scroll), Microphone, Battery & Power Profiles; preserves `kimpanel@kde.org` (Fcitx5 Vietnamese) and native GNOME Quick Settings.
- **Preferences UI (`prefs.js`):** Full GTK4 + Libadwaita window with live GSettings updates and factory reset.

## Directory Structure
- `extension/` — GNOME Shell 51 ESM extension source, `metadata.json`, `stylesheet.css`, `schemas/`
- `BACKUP.sh` — Timestamped backup of `dconf`, extensions, themes, icons, `monitors.xml`, `fcitx5`
- `ROLLBACK.sh` — Full one-command restore from backup snapshot
- `INSTALL.sh` — Compiles schemas, runs backup, installs to `~/.local/share/gnome-shell/extensions/`, enables extension
- `UNINSTALL.sh` — Disables and removes extension cleanly

## Quick Usage
```bash
chmod +x BACKUP.sh ROLLBACK.sh INSTALL.sh UNINSTALL.sh
./BACKUP.sh
./INSTALL.sh               # or ./INSTALL.sh --disable-vitals
gnome-extensions prefs dynamic-desktop-ui@buitanphat.dev
```
