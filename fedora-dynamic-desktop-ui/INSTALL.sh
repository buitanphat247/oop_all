#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${SCRIPT_DIR}/extension"
EXT_UUID="dynamic-desktop-ui@buitanphat.dev"
DEST_DIR="${HOME}/.local/share/gnome-shell/extensions/${EXT_UUID}"
DISABLE_VITALS="${1:-}"

echo "[1/5] Compiling GSettings schemas..."
glib-compile-schemas "${SRC_DIR}/schemas"

echo "[2/5] Running automatic safety backup..."
"${SCRIPT_DIR}/BACKUP.sh"

echo "[3/5] Packing and installing extension bundle..."
mkdir -p "${SCRIPT_DIR}/dist" "${DEST_DIR}"
gnome-extensions pack "${SRC_DIR}" \
    --extra-source=animationEngine.js \
    --extra-source=dynamicHubController.js \
    --extra-source=floatingPanelManager.js \
    --extra-source=mediaController.js \
    --extra-source=notificationIntegration.js \
    --extra-source=powerIndicator.js \
    --extra-source=systemMonitor.js \
    --extra-source=workspaceIndicator.js \
    --schema="schemas/org.gnome.shell.extensions.dynamic-desktop-ui.gschema.xml" \
    --force \
    -o "${SCRIPT_DIR}/dist"

if gnome-extensions install --force "${SCRIPT_DIR}/dist/${EXT_UUID}.shell-extension.zip" 2>/dev/null; then
    echo "Registered extension via gnome-extensions install."
else
    mkdir -p "${DEST_DIR}/schemas"
    cp -a "${SRC_DIR}"/*.js "${SRC_DIR}/metadata.json" "${SRC_DIR}/stylesheet.css" "${DEST_DIR}/"
    cp -a "${SRC_DIR}/schemas"/* "${DEST_DIR}/schemas/"
fi
glib-compile-schemas "${DEST_DIR}/schemas"

if [[ "${DISABLE_VITALS}" == "--disable-vitals" ]]; then
    echo "[4/5] Pausing Vitals@CoreCoding.com to prevent duplicate telemetry in Right Island..."
    gnome-extensions disable "Vitals@CoreCoding.com" 2>/dev/null || true
else
    echo "[4/5] Keeping existing extensions untouched (pass --disable-vitals if you want to hide duplicate Vitals metrics)."
fi

echo "[5/5] Enabling ${EXT_UUID}..."
if gnome-extensions enable "${EXT_UUID}" 2>/dev/null; then
    echo "Extension enabled."
else
    echo "Note: Current GNOME Wayland session has not indexed the new UUID yet."
    echo "Please log out and log back in, then run: gnome-extensions enable ${EXT_UUID}"
fi

echo "Installation complete!"
echo "Open preferences with: gnome-extensions prefs ${EXT_UUID}"
