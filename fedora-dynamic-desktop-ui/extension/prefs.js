import Adw from 'gi://Adw';
import Gdk from 'gi://Gdk';
import Gio from 'gi://Gio';
import Gtk from 'gi://Gtk';

import {ExtensionPreferences} from 'resource:///org/gnome/Shell/Extensions/js/extensions/prefs.js';

const ALL_KEYS = [
    'enable-dynamic-hub',
    'compact-mode',
    'panel-position',
    'panel-height',
    'top-margin',
    'horizontal-margin',
    'island-spacing',
    'border-radius',
    'panel-opacity',
    'accent-color',
    'theme-mode',
    'enable-blur',
    'animation-speed',
    'respect-reduced-motion',
    'notification-duration',
    'fullscreen-behavior',
    'multi-monitor',
    'show-workspace-app-icons',
    'intercept-osd',
    'intercept-notifications',
    'metrics-interval-ms',
    'show-cpu',
    'show-ram',
    'show-load',
    'show-temp',
    'show-net',
    'show-wifi',
    'show-bluetooth',
    'show-vpn',
    'show-volume',
    'show-mic',
    'show-input-method',
    'show-battery',
];

function rgbaToHex(rgba) {
    const toHex = c => Math.max(0, Math.min(255, Math.round(c * 255)))
        .toString(16)
        .padStart(2, '0')
        .toUpperCase();
    return `#${toHex(rgba.red)}${toHex(rgba.green)}${toHex(rgba.blue)}`;
}

/**
 * GTK4 + Libadwaita Preferences window with live GSettings bindings
 * across Hub, Layout, Appearance, Indicators, and Reset controls.
 */
export default class DynamicDesktopUIPreferences extends ExtensionPreferences {
    fillPreferencesWindow(window) {
        const settings = this.getSettings();
        const interfaceSettings = new Gio.Settings({schema_id: 'org.gnome.desktop.interface'});

        window.set_default_size(680, 740);
        window.set_title('Fedora Dynamic Desktop UI — Preferences');

        /* ──────────────── PAGE 1: DYNAMIC HUB & APPEARANCE ──────────────── */
        const appearancePage = new Adw.PreferencesPage({
            title: 'Hub & Style',
            icon_name: 'applications-graphics-symbolic',
        });
        window.add(appearancePage);

        const hubGroup = new Adw.PreferencesGroup({
            title: 'Adaptive Dynamic Hub',
            description: 'Center floating capsule with state machine, OSD HUD, media player, and notifications.',
        });
        appearancePage.add(hubGroup);

        this._addSwitch(hubGroup, settings, 'enable-dynamic-hub',
            'Enable Dynamic Hub', 'Show Adaptive Dynamic Hub in the center capsule');
        this._addSwitch(hubGroup, settings, 'compact-mode',
            'Compact Mode', 'Use tighter padding and concise media pill styling');
        this._addSwitch(hubGroup, settings, 'intercept-osd',
            'Hub OSD Integration', 'Show volume and brightness changes inside Dynamic Hub');
        this._addSwitch(hubGroup, settings, 'intercept-notifications',
            'Hub Notification Banners', 'Display incoming notifications inside Dynamic Hub while preserving Notification Center');

        const notifRow = new Adw.SpinRow({
            title: 'Notification Display Duration (ms)',
            subtitle: 'How long transient notification banners remain expanded',
            adjustment: new Gtk.Adjustment({lower: 2000, upper: 15000, step_increment: 500, page_increment: 1000}),
        });
        settings.bind('notification-duration', notifRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        hubGroup.add(notifRow);

        const themeGroup = new Adw.PreferencesGroup({
            title: 'Design System &amp; Glass',
            description: 'Customize capsule colors, opacity, corner radius, and motion speed.',
        });
        appearancePage.add(themeGroup);

        const themeCombo = new Adw.ComboRow({
            title: 'Theme Mode',
            subtitle: 'Follow GNOME color scheme or force Dark / Light capsules',
            model: new Gtk.StringList({strings: ['Auto (System)', 'Dark (#0D1017)', 'Light (#F8FAFC)']}),
        });
        const themeNicks = ['auto', 'dark', 'light'];
        themeCombo.set_selected(Math.max(0, themeNicks.indexOf(settings.get_string('theme-mode'))));
        themeCombo.connect('notify::selected', () => {
            settings.set_string('theme-mode', themeNicks[themeCombo.get_selected()] || 'auto');
        });
        themeGroup.add(themeCombo);

        // Accent color picker + quick swatches
        const accentRow = new Adw.ActionRow({
            title: 'Accent Color',
            subtitle: 'Applies to active workspace pill, progress bars, and highlights',
        });
        const colorDialog = new Gtk.ColorDialog({with_alpha: false});
        const colorBtn = new Gtk.ColorDialogButton({
            dialog: colorDialog,
            valign: Gtk.Align.CENTER,
        });
        const syncButtonColor = () => {
            const rgba = new Gdk.RGBA();
            if (rgba.parse(settings.get_string('accent-color') || '#89B4FA'))
                colorBtn.set_rgba(rgba);
        };
        syncButtonColor();
        colorBtn.connect('notify::rgba', () => {
            const hex = rgbaToHex(colorBtn.get_rgba());
            if (hex !== settings.get_string('accent-color'))
                settings.set_string('accent-color', hex);
        });
        settings.connect('changed::accent-color', syncButtonColor);
        accentRow.add_suffix(colorBtn);
        themeGroup.add(accentRow);

        const opacityRow = new Adw.SpinRow({
            title: 'Capsule Opacity (%)',
            subtitle: 'Background translucency level (35%–100%)',
            adjustment: new Gtk.Adjustment({lower: 35, upper: 100, step_increment: 5}),
        });
        settings.bind('panel-opacity', opacityRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        themeGroup.add(opacityRow);

        const radiusRow = new Adw.SpinRow({
            title: 'Border Radius (px)',
            subtitle: 'Recommended capsule range: 18–24px',
            adjustment: new Gtk.Adjustment({lower: 8, upper: 28, step_increment: 1}),
        });
        settings.bind('border-radius', radiusRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        themeGroup.add(radiusRow);

        this._addSwitch(themeGroup, settings, 'enable-blur',
            'Frosted Translucent Elevation', 'Enable elevated shadow and translucent surface border');

        const animGroup = new Adw.PreferencesGroup({
            title: 'Motion &amp; Accessibility',
            description: interfaceSettings.get_boolean('enable-animations')
                ? 'System desktop animations are currently ENABLED.'
                : 'Note: GNOME reduced-motion (enable-animations=false) is currently active on this system.',
        });
        appearancePage.add(animGroup);

        const speedRow = new Adw.SpinRow({
            title: 'Animation Speed Multiplier',
            subtitle: 'Higher values animate faster (0.5x – 2.0x)',
            digits: 1,
            adjustment: new Gtk.Adjustment({lower: 0.5, upper: 2.0, step_increment: 0.1}),
        });
        settings.bind('animation-speed', speedRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        animGroup.add(speedRow);

        this._addSwitch(animGroup, settings, 'respect-reduced-motion',
            'Respect OS Reduced Motion', 'Skip transitions automatically when GNOME animations are disabled');

        /* ──────────────── PAGE 2: LAYOUT & MONITORS ──────────────── */
        const layoutPage = new Adw.PreferencesPage({
            title: 'Layout',
            icon_name: 'view-continuous-symbolic',
        });
        window.add(layoutPage);

        const panelGroup = new Adw.PreferencesGroup({
            title: 'Floating Panel Geometry',
            description: 'Configure panel edge, capsule dimensions, and island spacing.',
        });
        layoutPage.add(panelGroup);

        const posCombo = new Adw.ComboRow({
            title: 'Panel Position',
            subtitle: 'Keep Top recommended when a bottom dock is active',
            model: new Gtk.StringList({strings: ['Top', 'Bottom']}),
        });
        const posNicks = ['top', 'bottom'];
        posCombo.set_selected(Math.max(0, posNicks.indexOf(settings.get_string('panel-position'))));
        posCombo.connect('notify::selected', () => {
            settings.set_string('panel-position', posNicks[posCombo.get_selected()] || 'top');
        });
        panelGroup.add(posCombo);

        const heightRow = new Adw.SpinRow({
            title: 'Panel Height (px)',
            subtitle: 'Recommended: 34–40px',
            adjustment: new Gtk.Adjustment({lower: 28, upper: 48, step_increment: 1}),
        });
        settings.bind('panel-height', heightRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        panelGroup.add(heightRow);

        const topMarginRow = new Adw.SpinRow({
            title: 'Vertical Edge Margin (px)',
            subtitle: 'Recommended: 6–8px',
            adjustment: new Gtk.Adjustment({lower: 0, upper: 20, step_increment: 1}),
        });
        settings.bind('top-margin', topMarginRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        panelGroup.add(topMarginRow);

        const hMarginRow = new Adw.SpinRow({
            title: 'Horizontal Edge Margin (px)',
            subtitle: 'Recommended: 10–14px',
            adjustment: new Gtk.Adjustment({lower: 0, upper: 32, step_increment: 1}),
        });
        settings.bind('horizontal-margin', hMarginRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        panelGroup.add(hMarginRow);

        const spacingRow = new Adw.SpinRow({
            title: 'Indicator Spacing (px)',
            subtitle: 'Spacing between items inside islands',
            adjustment: new Gtk.Adjustment({lower: 4, upper: 24, step_increment: 1}),
        });
        settings.bind('island-spacing', spacingRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        panelGroup.add(spacingRow);

        const behaviorGroup = new Adw.PreferencesGroup({
            title: 'Workspace, Fullscreen &amp; Multi-Monitor',
        });
        layoutPage.add(behaviorGroup);

        this._addSwitch(behaviorGroup, settings, 'show-workspace-app-icons',
            'Show Running App Icons in Workspaces', 'Display active app icons beside workspace dots');

        const fsCombo = new Adw.ComboRow({
            title: 'Fullscreen Mode',
            model: new Gtk.StringList({strings: ['Auto-hide in Fullscreen', 'Keep Panel Visible']}),
        });
        const fsNicks = ['auto-hide', 'keep-visible'];
        fsCombo.set_selected(Math.max(0, fsNicks.indexOf(settings.get_string('fullscreen-behavior'))));
        fsCombo.connect('notify::selected', () => {
            settings.set_string('fullscreen-behavior', fsNicks[fsCombo.get_selected()] || 'auto-hide');
        });
        behaviorGroup.add(fsCombo);

        this._addSwitch(behaviorGroup, settings, 'multi-monitor',
            'Multi-Monitor Floating Bars', 'Display lightweight floating indicator bar on external monitors');

        /* ──────────────── PAGE 3: SYSTEM INDICATORS & RESET ──────────────── */
        const indicatorsPage = new Adw.PreferencesPage({
            title: 'Indicators',
            icon_name: 'utilities-system-monitor-symbolic',
        });
        window.add(indicatorsPage);

        const telemetryGroup = new Adw.PreferencesGroup({
            title: 'System Telemetry',
            description: 'Asynchronous /proc and hwmon monitoring with minimal overhead.',
        });
        indicatorsPage.add(telemetryGroup);

        const intervalRow = new Adw.SpinRow({
            title: 'Telemetry Refresh Interval (ms)',
            subtitle: 'Higher values reduce wakeups (1000–10000 ms)',
            adjustment: new Gtk.Adjustment({lower: 1000, upper: 10000, step_increment: 500}),
        });
        settings.bind('metrics-interval-ms', intervalRow, 'value', Gio.SettingsBindFlags.DEFAULT);
        telemetryGroup.add(intervalRow);

        this._addSwitch(telemetryGroup, settings, 'show-cpu', 'CPU Usage', 'Show CPU percentage');
        this._addSwitch(telemetryGroup, settings, 'show-ram', 'RAM Usage', 'Show memory usage percentage');
        this._addSwitch(telemetryGroup, settings, 'show-temp', 'CPU Temperature', 'Show hwmon thermal reading');
        this._addSwitch(telemetryGroup, settings, 'show-load', 'System Load', 'Show 1-minute load average');
        this._addSwitch(telemetryGroup, settings, 'show-net', 'Network Speed', 'Show upload &amp; download throughput');

        const statusGroup = new Adw.PreferencesGroup({
            title: 'Status &amp; Hardware Indicators',
        });
        indicatorsPage.add(statusGroup);

        this._addSwitch(statusGroup, settings, 'show-wifi', 'Wi-Fi Indicator', 'Show wireless connectivity status');
        this._addSwitch(statusGroup, settings, 'show-bluetooth', 'Bluetooth Indicator', 'Show adapter and connected devices');
        this._addSwitch(statusGroup, settings, 'show-vpn', 'VPN Indicator', 'Show active VPN / WireGuard / Tailscale badge');
        this._addSwitch(statusGroup, settings, 'show-volume', 'Volume Indicator', 'Show audio level with scroll-wheel support');
        this._addSwitch(statusGroup, settings, 'show-mic', 'Microphone Indicator', 'Show active/muted microphone privacy indicator');
        this._addSwitch(statusGroup, settings, 'show-input-method', 'Input Method (Fcitx5)', 'Show Vietnamese / keyboard input indicator');
        this._addSwitch(statusGroup, settings, 'show-battery', 'Battery &amp; Power', 'Show battery level, charging state, and power profile menu');

        const resetGroup = new Adw.PreferencesGroup({
            title: 'Maintenance',
        });
        indicatorsPage.add(resetGroup);

        const resetRow = new Adw.ActionRow({
            title: 'Restore Default Settings',
            subtitle: 'Reset all Fedora Dynamic Desktop UI preferences to factory defaults',
        });
        const resetBtn = new Gtk.Button({
            label: 'Reset Defaults',
            valign: Gtk.Align.CENTER,
            css_classes: ['destructive-action'],
        });
        resetBtn.connect('clicked', () => {
            for (const key of ALL_KEYS)
                settings.reset(key);
        });
        resetRow.add_suffix(resetBtn);
        resetGroup.add(resetRow);
    }

    _addSwitch(group, settings, key, title, subtitle) {
        const row = new Adw.SwitchRow({title, subtitle});
        settings.bind(key, row, 'active', Gio.SettingsBindFlags.DEFAULT);
        group.add(row);
        return row;
    }
}
