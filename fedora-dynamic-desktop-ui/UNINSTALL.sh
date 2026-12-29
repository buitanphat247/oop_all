#!/usr/bin/env bash
set -euo pipefail

EXT_UUID="dynamic-desktop-ui@buitanphat.dev"
DEST_DIR="${HOME}/.local/share/gnome-shell/extensions/${EXT_UUID}"

echo "[1/3] Disabling ${EXT_UUID}..."
gnome-extensions disable "${EXT_UUID}" 2>/dev/null || true

echo "[2/3] Removing extension files..."
rm -rf "${DEST_DIR}"

echo "[3/3] Resetting extension GSettings..."
dconf reset -f /org/gnome/shell/extensions/dynamic-desktop-ui/ 2>/dev/null || true

echo "Uninstall completed. Run ./ROLLBACK.sh if you also want to restore a previous backup snapshot."
