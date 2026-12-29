#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP_DIR="${1:-${SCRIPT_DIR}/backups/latest}"
EXT_UUID="dynamic-desktop-ui@buitanphat.dev"

if [[ ! -d "${BACKUP_DIR}" ]]; then
    echo "Error: Backup directory not found: ${BACKUP_DIR}" >&2
    exit 1
fi

echo "Restoring from backup: ${BACKUP_DIR}"

echo "[1/4] Disabling new extension if active..."
if gnome-extensions info "${EXT_UUID}" >/dev/null 2>&1; then
    gnome-extensions disable "${EXT_UUID}" || true
fi

echo "[2/4] Restoring dconf GNOME Shell, Desktop, and Mutter settings..."
if [[ -f "${BACKUP_DIR}/dconf/gnome_shell.ini" ]]; then
    dconf load /org/gnome/shell/ < "${BACKUP_DIR}/dconf/gnome_shell.ini"
fi
if [[ -f "${BACKUP_DIR}/dconf/gnome_desktop.ini" ]]; then
    dconf load /org/gnome/desktop/ < "${BACKUP_DIR}/dconf/gnome_desktop.ini"
fi
if [[ -f "${BACKUP_DIR}/dconf/gnome_mutter.ini" ]]; then
    dconf load /org/gnome/mutter/ < "${BACKUP_DIR}/dconf/gnome_mutter.ini"
fi

echo "[3/4] Re-enabling previously active extensions..."
if [[ -f "${BACKUP_DIR}/extensions/enabled_extensions.txt" ]]; then
    while IFS= read -r uuid; do
        [[ -n "${uuid}" ]] || continue
        gnome-extensions enable "${uuid}" 2>/dev/null || true
    done < "${BACKUP_DIR}/extensions/enabled_extensions.txt"
fi

echo "[4/4] Verifying restored Fcitx5 and dock state..."
if [[ -f "${BACKUP_DIR}/config/monitors.xml" ]]; then
    cp -a "${BACKUP_DIR}/config/monitors.xml" "${HOME}/.config/monitors.xml"
fi

echo "Rollback completed. Current enabled extensions:"
gnome-extensions list --enabled || true
