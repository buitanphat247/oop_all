import Clutter from 'gi://Clutter';
import Gio from 'gi://Gio';
import St from 'gi://St';

import * as Main from 'resource:///org/gnome/shell/ui/main.js';

function hexToRgba(hex, alpha) {
    const clean = (hex || '#171B24').replace('#', '');
    const r = parseInt(clean.slice(0, 2), 16) || 23;
    const g = parseInt(clean.slice(2, 4), 16) || 27;
    const b = parseInt(clean.slice(4, 6), 16) || 36;
    return `rgba(${r}, ${g}, ${b}, ${alpha.toFixed(2)})`;
}

/**
 * Manages the floating three-island Top Bar layout, theme synchronization,
 * DPI/scaling responsiveness, fullscreen handling, and multi-monitor bars.
 */
export class FloatingPanelManager {
    constructor(settings, components) {
        this._settings = settings;
        this._workspaceIndicator = components.workspaceIndicator;
        this._hub = components.hub;
        this._systemMonitor = components.systemMonitor;
        this._powerIndicator = components.powerIndicator;

        this._interfaceSettings = new Gio.Settings({schema_id: 'org.gnome.desktop.interface'});
        this._secondaryBars = [];
        this._savedState = {};
    }

    enable() {
        const panel = Main.panel;
        if (!panel)
            return;

        this._savedState = {
            panelStyle: panel.get_style(),
            leftStyle: panel._leftBox.get_style(),
            centerStyle: panel._centerBox.get_style(),
            rightStyle: panel._rightBox.get_style(),
            activitiesVisible: panel.statusArea.activities?.container?.visible ?? true,
            dateMenuFirstChildVisible: panel.statusArea.dateMenu?.get_first_child()?.visible ?? true,
            dateMenuStyle: panel.statusArea.dateMenu?.get_style() ?? null,
            qsIndicatorsVisible: panel.statusArea.quickSettings?._indicators?.visible ?? true,
            qsStyle: panel.statusArea.quickSettings?.get_style() ?? null,
            panelBoxY: Main.layoutManager.panelBox.y,
            panelBoxStyle: Main.layoutManager.panelBox.get_style(),
            leftTx: panel._leftBox.translation_x,
            rightTx: panel._rightBox.translation_x,
        };

        panel.add_style_class_name('dynamic-desktop-panel');
        panel._leftBox.add_style_class_name('dynamic-island-capsule');
        panel._leftBox.add_style_class_name('dynamic-island-left');
        panel._centerBox.add_style_class_name('dynamic-island-center-wrap');
        panel._rightBox.add_style_class_name('dynamic-island-capsule');
        panel._rightBox.add_style_class_name('dynamic-island-right');

        // Preserve stock actors mapped so GNOME shortcuts (<Super>M, <Super>S) keep working,
        // while hiding redundant stock visual boxes.
        if (panel.statusArea.activities)
            panel.statusArea.activities.container.hide();

        if (panel.statusArea.dateMenu) {
            panel.statusArea.dateMenu.get_first_child()?.hide();
            panel.statusArea.dateMenu.add_style_class_name('dynamic-hidden-slot');
        }

        if (panel.statusArea.quickSettings) {
            panel.statusArea.quickSettings._indicators?.hide();
            panel.statusArea.quickSettings.add_style_class_name('dynamic-hidden-slot');
        }

        // Mount Left, Center, Right islands into Main.panel statusArea
        panel.addToStatusArea('dynamic-workspaces', this._workspaceIndicator, 0, 'left');
        panel.addToStatusArea('dynamic-hub', this._hub, 0, 'center');

        let rightIdx = 0;
        for (const btn of this._systemMonitor.panelButtons) {
            const role = `dynamic-sys-${rightIdx}`;
            panel.addToStatusArea(role, btn, rightIdx, 'right');
            rightIdx++;
        }
        panel.addToStatusArea('dynamic-power', this._powerIndicator, rightIdx, 'right');

        // Connect live reactive settings
        this._settings.connectObject(
            'changed::panel-height', () => this.applyAppearance(),
            'changed::top-margin', () => this.applyAppearance(),
            'changed::horizontal-margin', () => this.applyAppearance(),
            'changed::island-spacing', () => this.applyAppearance(),
            'changed::border-radius', () => this.applyAppearance(),
            'changed::panel-opacity', () => this.applyAppearance(),
            'changed::accent-color', () => this.applyAppearance(),
            'changed::theme-mode', () => this.applyAppearance(),
            'changed::enable-blur', () => this.applyAppearance(),
            'changed::compact-mode', () => this.applyAppearance(),
            'changed::panel-position', () => this._syncPanelPosition(),
            'changed::fullscreen-behavior', () => this._syncFullscreen(),
            'changed::multi-monitor', () => this._rebuildSecondaryMonitors(),
            this
        );

        this._interfaceSettings.connectObject(
            'changed::color-scheme', () => this.applyAppearance(),
            this
        );

        Main.layoutManager.connectObject(
            'monitors-changed', () => {
                this.applyAppearance();
                this._syncPanelPosition();
                this._rebuildSecondaryMonitors();
            },
            this
        );

        global.display.connectObject(
            'in-fullscreen-changed', () => this._syncFullscreen(),
            this
        );

        this.applyAppearance();
        this._syncPanelPosition();
        this._syncFullscreen();
        this._rebuildSecondaryMonitors();
    }

    _isDarkMode() {
        const mode = this._settings.get_string('theme-mode');
        if (mode === 'dark')
            return true;
        if (mode === 'light')
            return false;
        return this._interfaceSettings.get_string('color-scheme') === 'prefer-dark';
    }

    applyAppearance() {
        const panel = Main.panel;
        if (!panel)
            return;

        const dark = this._isDarkMode();
        const height = this._settings.get_int('panel-height');
        const vMargin = this._settings.get_int('top-margin');
        const hMargin = this._settings.get_int('horizontal-margin');
        const spacing = this._settings.get_int('island-spacing');
        const radius = this._settings.get_int('border-radius');
        const opacity = this._settings.get_int('panel-opacity') / 100.0;
        const accent = this._settings.get_string('accent-color') || '#89B4FA';
        const blur = this._settings.get_boolean('enable-blur');
        const pos = this._settings.get_string('panel-position');

        const baseHex = dark ? '#0D1017' : '#F8FAFC';
        const surfaceHex = dark ? '#171B24' : '#FFFFFF';
        const bgCss = hexToRgba(surfaceHex, Math.max(0.35, Math.min(1.0, opacity)));
        const hubBgCss = hexToRgba(baseHex, Math.max(0.45, Math.min(1.0, opacity + 0.05)));
        const borderCss = dark ? 'rgba(255, 255, 255, 0.09)' : 'rgba(15, 23, 42, 0.12)';
        const shadowCss = blur
            ? (dark ? '0 6px 20px rgba(0, 0, 0, 0.42)' : '0 6px 18px rgba(15, 23, 42, 0.14)')
            : 'none';

        panel.remove_style_class_name('dynamic-theme-dark');
        panel.remove_style_class_name('dynamic-theme-light');
        panel.add_style_class_name(dark ? 'dynamic-theme-dark' : 'dynamic-theme-light');

        if (blur)
            panel.add_style_class_name('dynamic-blur-active');
        else
            panel.remove_style_class_name('dynamic-blur-active');

        const padTop = pos === 'top' ? vMargin : 6;
        const padBottom = pos === 'bottom' ? vMargin : 6;

        Main.layoutManager.panelBox.set_style(
            `background-color: transparent; padding: ${padTop}px 0 ${padBottom}px 0;`
        );

        panel.set_style(
            `background-color: transparent; border: none; box-shadow: none; ` +
            `height: ${height}px; padding: 0;`
        );

        panel._leftBox.translation_x = hMargin;
        panel._rightBox.translation_x = -hMargin;

        const sideCapsuleStyle =
            `min-height: ${height}px; border-radius: ${radius}px; ` +
            `background-color: ${bgCss}; border: 1px solid ${borderCss}; ` +
            `box-shadow: ${shadowCss}; spacing: ${spacing}px;`;

        panel._leftBox.set_style(sideCapsuleStyle);
        panel._rightBox.set_style(sideCapsuleStyle);

        this._hub.applyStyle({
            accentColor: accent,
            height,
            radius,
            bgCss: hubBgCss,
            borderCss,
            shadowCss,
        });
        this._workspaceIndicator.applyAccentColor(accent);
        this._systemMonitor.applyAccentColor(accent);
    }

    _syncPanelPosition() {
        const primary = Main.layoutManager.primaryMonitor;
        const panelBox = Main.layoutManager.panelBox;
        if (!primary || !panelBox)
            return;

        const pos = this._settings.get_string('panel-position');
        if (pos === 'bottom') {
            const targetY = primary.y + primary.height - Math.max(44, panelBox.height);
            panelBox.set_position(primary.x, targetY);
        } else {
            panelBox.set_position(primary.x, primary.y);
        }
    }

    _syncFullscreen() {
        const primary = Main.layoutManager.primaryMonitor;
        const panelBox = Main.layoutManager.panelBox;
        if (!primary || !panelBox)
            return;

        const behavior = this._settings.get_string('fullscreen-behavior');
        if (behavior === 'keep-visible') {
            panelBox.show();
            return;
        }
        panelBox.visible = !primary.inFullscreen;
    }

    _rebuildSecondaryMonitors() {
        for (const bar of this._secondaryBars) {
            Main.layoutManager.removeChrome(bar);
            bar.destroy();
        }
        this._secondaryBars = [];

        if (!this._settings.get_boolean('multi-monitor'))
            return;

        const primaryIdx = Main.layoutManager.primaryIndex;
        const height = this._settings.get_int('panel-height');
        const vMargin = this._settings.get_int('top-margin');
        const hMargin = this._settings.get_int('horizontal-margin');
        const radius = this._settings.get_int('border-radius');

        Main.layoutManager.monitors.forEach((mon, idx) => {
            if (idx === primaryIdx)
                return;

            const bar = new St.BoxLayout({
                style_class: 'dynamic-secondary-bar',
                x: mon.x + hMargin,
                y: mon.y + vMargin,
                width: Math.max(200, mon.width - 2 * hMargin),
                height,
                reactive: false,
            });
            const wsPill = new St.Label({
                text: `Monitor ${idx + 1}`,
                style_class: 'dynamic-island-capsule dynamic-secondary-pill',
                style: `border-radius: ${radius}px; padding: 4px 12px;`,
                y_align: Clutter.ActorAlign.CENTER,
            });
            bar.add_child(wsPill);

            Main.layoutManager.addChrome(bar, {affectsStruts: false});
            this._secondaryBars.push(bar);
        });
    }

    destroy() {
        this._settings?.disconnectObject(this);
        this._interfaceSettings?.disconnectObject(this);
        Main.layoutManager.disconnectObject(this);
        global.display.disconnectObject(this);

        for (const bar of this._secondaryBars) {
            Main.layoutManager.removeChrome(bar);
            bar.destroy();
        }
        this._secondaryBars = [];

        const panel = Main.panel;
        if (panel) {
            panel.remove_style_class_name('dynamic-desktop-panel');
            panel.remove_style_class_name('dynamic-theme-dark');
            panel.remove_style_class_name('dynamic-theme-light');
            panel.remove_style_class_name('dynamic-blur-active');
            panel.set_style(this._savedState.panelStyle ?? null);

            panel._leftBox.remove_style_class_name('dynamic-island-capsule');
            panel._leftBox.remove_style_class_name('dynamic-island-left');
            panel._leftBox.translation_x = this._savedState.leftTx ?? 0;
            panel._leftBox.set_style(this._savedState.leftStyle ?? null);

            panel._centerBox.remove_style_class_name('dynamic-island-center-wrap');
            panel._centerBox.set_style(this._savedState.centerStyle ?? null);

            panel._rightBox.remove_style_class_name('dynamic-island-capsule');
            panel._rightBox.remove_style_class_name('dynamic-island-right');
            panel._rightBox.translation_x = this._savedState.rightTx ?? 0;
            panel._rightBox.set_style(this._savedState.rightStyle ?? null);

            if (panel.statusArea.activities && this._savedState.activitiesVisible)
                panel.statusArea.activities.container.show();

            if (panel.statusArea.dateMenu) {
                panel.statusArea.dateMenu.remove_style_class_name('dynamic-hidden-slot');
                if (this._savedState.dateMenuFirstChildVisible)
                    panel.statusArea.dateMenu.get_first_child()?.show();
            }

            if (panel.statusArea.quickSettings) {
                panel.statusArea.quickSettings.remove_style_class_name('dynamic-hidden-slot');
                if (this._savedState.qsIndicatorsVisible)
                    panel.statusArea.quickSettings._indicators?.show();
            }

            const primary = Main.layoutManager.primaryMonitor;
            if (primary && Main.layoutManager.panelBox) {
                Main.layoutManager.panelBox.set_style(this._savedState.panelBoxStyle ?? null);
                Main.layoutManager.panelBox.set_position(primary.x, primary.y);
                Main.layoutManager.panelBox.show();
            }
        }

        this._savedState = {};
        this._settings = null;
        this._interfaceSettings = null;
    }
}
