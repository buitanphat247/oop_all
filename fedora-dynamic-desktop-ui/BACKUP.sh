#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP_ROOT="${1:-${SCRIPT_DIR}/backups}"
TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_DIR="${BACKUP_ROOT}/snapshot_${TIMESTAMP}"

mkdir -p "${BACKUP_DIR}/dconf" "${BACKUP_DIR}/extensions" "${BACKUP_DIR}/themes" "${BACKUP_DIR}/config"

echo "[1/5] Backing up dconf settings..."
dconf dump / > "${BACKUP_DIR}/dconf/all_dconf.ini"
dconf dump /org/gnome/shell/ > "${BACKUP_DIR}/dconf/gnome_shell.ini"
dconf dump /org/gnome/desktop/ > "${BACKUP_DIR}/dconf/gnome_desktop.ini"
dconf dump /org/gnome/mutter/ > "${BACKUP_DIR}/dconf/gnome_mutter.ini"

echo "[2/5] Backing up extension lists and gsettings..."
gnome-extensions list --enabled > "${BACKUP_DIR}/extensions/enabled_extensions.txt" 2>/dev/null || true
gnome-extensions list --details > "${BACKUP_DIR}/extensions/all_extensions_details.txt" 2>/dev/null || true
gsettings get org.gnome.shell enabled-extensions > "${BACKUP_DIR}/dconf/enabled-extensions.gsetting"
gsettings get org.gnome.shell disabled-extensions > "${BACKUP_DIR}/dconf/disabled-extensions.gsetting"
gsettings get org.gnome.desktop.interface enable-animations > "${BACKUP_DIR}/dconf/enable-animations.gsetting"
gsettings get org.gnome.desktop.interface color-scheme > "${BACKUP_DIR}/dconf/color-scheme.gsetting"

echo "[3/5] Backing up user GNOME Shell extensions..."
if [[ -d "${HOME}/.local/share/gnome-shell/extensions" ]]; then
    tar -czf "${BACKUP_DIR}/extensions/user_extensions.tar.gz" -C "${HOME}/.local/share/gnome-shell" extensions
fi

echo "[4/5] Backing up user themes, icons, monitors, and Fcitx5 config..."
if [[ -d "${HOME}/.themes" ]]; then
    tar -czf "${BACKUP_DIR}/themes/dot_themes.tar.gz" -C "${HOME}" .themes
fi
if [[ -d "${HOME}/.local/share/icons" ]]; then
    tar -czf "${BACKUP_DIR}/themes/local_icons.tar.gz" -C "${HOME}/.local/share" icons
fi
if [[ -f "${HOME}/.config/monitors.xml" ]]; then
    cp -a "${HOME}/.config/monitors.xml" "${BACKUP_DIR}/config/monitors.xml"
fi
if [[ -d "${HOME}/.config/fcitx5" ]]; then
    tar -czf "${BACKUP_DIR}/config/fcitx5.tar.gz" -C "${HOME}/.config" fcitx5
fi

echo "[5/5] Recording system metadata..."
{
    echo "timestamp=${TIMESTAMP}"
    echo "fedora=$(cat /etc/fedora-release 2>/dev/null || true)"
    echo "gnome_shell=$(gnome-shell --version 2>/dev/null || true)"
    echo "session_type=${XDG_SESSION_TYPE:-unknown}"
} > "${BACKUP_DIR}/metadata.env"

ln -sfn "${BACKUP_DIR}" "${BACKUP_ROOT}/latest"
echo "Backup completed successfully at: ${BACKUP_DIR}"
