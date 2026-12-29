import 'gi://GnomeBluetooth?version=3.0';

import Clutter from 'gi://Clutter';
import Gio from 'gi://Gio';
import GLib from 'gi://GLib';
import GnomeBluetooth from 'gi://GnomeBluetooth';
import GObject from 'gi://GObject';
import NM from 'gi://NM';
import Shell from 'gi://Shell';
import St from 'gi://St';

import * as Main from 'resource:///org/gnome/shell/ui/main.js';
import * as PanelMenu from 'resource:///org/gnome/shell/ui/panelMenu.js';
import * as PopupMenu from 'resource:///org/gnome/shell/ui/popupMenu.js';
import * as VolumeStatus from 'resource:///org/gnome/shell/ui/status/volume.js';
import * as Util from 'resource:///org/gnome/shell/misc/util.js';

const TEXT_DECODER = new TextDecoder('utf-8');

function formatSpeed(bytesPerSec) {
    if (bytesPerSec < 1024)
        return `${Math.round(bytesPerSec)}B/s`;
    if (bytesPerSec < 1024 * 1024)
        return `${(bytesPerSec / 1024).toFixed(0)}K/s`;
    return `${(bytesPerSec / (1024 * 1024)).toFixed(1)}M/s`;
}

function isVirtualInterface(name) {
    return (
        name === 'lo' ||
        name.startsWith('docker') ||
        name.startsWith('br-') ||
        name.startsWith('veth') ||
        name.startsWith('virbr')
    );
}

/**
 * Right Island System Monitor & Status Indicators:
 * - Async /proc & /sys/class/hwmon telemetry (CPU, RAM, Load, Temp, Net Up/Down)
 * - Event-driven Wi-Fi, VPN, Bluetooth (NM & GnomeBluetooth)
 * - Volume & Microphone controls via GNOME Shell's Gvc.MixerControl singleton
 * - Camera privacy status via Shell.CameraMonitor
 * - Preserves kimpanel (Fcitx5) and provides GNOME Quick Settings launcher
 */
export const SystemMonitor = GObject.registerClass({
    Signals: {
        'system-event': {
            param_types: [GObject.TYPE_STRING, GObject.TYPE_STRING, GObject.TYPE_STRING],
        },
    },
}, class SystemMonitor extends GObject.Object {
    _init(settings, animEngine, powerIndicator) {
        super._init();

        this._settings = settings;
        this._anim = animEngine;
        this._powerIndicator = powerIndicator;
        this._cancellable = new Gio.Cancellable();
        this._destroyed = false;

        this._prevCpuTotal = 0;
        this._prevCpuIdle = 0;
        this._prevNetRx = 0;
        this._prevNetTx = 0;
        this._prevNetTs = 0;
        this._tempPath = null;
        this._metricsTimerId = 0;

        this._cpuPct = 0;
        this._ramPct = 0;
        this._ramUsedGb = 0;
        this._ramTotalGb = 0;
        this._load1 = '0.00';
        this._tempC = null;
        this._rxRate = 0;
        this._txRate = 0;

        this._wifiConnected = null;
        this._wifiSsid = '';
        this._vpnActive = false;
        this._vpnName = '';
        this._btPowered = null;
        this._btConnectedNames = [];
        this._cameraInUse = false;
        this._micMuted = true;
        this._micRunning = false;

        this._indicators = [];
        this._buildTelemetryButton();
        this._buildConnectivityButton();
        this._buildAudioPrivacyButton();
        this._buildInputFallbackButton();
        this._buildQuickSettingsButton();

        this._discoverThermalSensor();
        this._initNetworkManager();
        this._initBluetooth();
        this._initAudioAndCamera();
        this._initInputWatcher();

        this._settings.connectObject(
            'changed::show-cpu', () => this._syncTelemetryVisibility(),
            'changed::show-ram', () => this._syncTelemetryVisibility(),
            'changed::show-load', () => this._syncTelemetryVisibility(),
            'changed::show-temp', () => this._syncTelemetryVisibility(),
            'changed::show-net', () => this._syncTelemetryVisibility(),
            'changed::show-wifi', () => this._syncConnectivityUI(),
            'changed::show-bluetooth', () => this._syncConnectivityUI(),
            'changed::show-vpn', () => this._syncConnectivityUI(),
            'changed::show-volume', () => this._syncAudioUI(),
            'changed::show-mic', () => this._syncAudioUI(),
            'changed::show-input-method', () => this._syncInputVisibility(),
            'changed::metrics-interval-ms', () => this._restartMetricsTimer(),
            this
        );

        Main.screenShield?.connectObject(
            'locked-changed', () => this._onScreenLockChanged(),
            this
        );

        this._syncTelemetryVisibility();
        this._restartMetricsTimer();
    }

    get panelButtons() {
        return this._indicators;
    }

    applyAccentColor(hex) {
        this._telCpuBar.fill.set_style(`background-color: ${hex};`);
        this._telRamBar.fill.set_style(`background-color: ${hex};`);
        this._vpnIcon.set_style(`color: ${hex};`);
        this._telHeader.label.set_style(`color: ${hex};`);
    }

    /* ──────────────── 1. TELEMETRY CHIP & POPOVER ──────────────── */

    _buildTelemetryButton() {
        const btn = new PanelMenu.Button(0.0, 'System Telemetry', false);
        btn.add_style_class_name('dynamic-status-chip dynamic-telemetry-chip');

        const box = new St.BoxLayout({
            style_class: 'dynamic-chip-box',
            y_align: Clutter.ActorAlign.CENTER,
        });
        btn.add_child(box);

        this._cpuBox = this._makeMetricPill('cpu-symbolic', '0%');
        this._ramBox = this._makeMetricPill('drive-harddisk-symbolic', '0%');
        this._tempBox = this._makeMetricPill('temperature-symbolic', '--°');
        this._loadBox = this._makeMetricPill('utilities-system-monitor-symbolic', '0.00');
        this._netBox = this._makeMetricPill('network-transmit-receive-symbolic', '↓0K ↑0K');

        box.add_child(this._cpuBox.root);
        box.add_child(this._ramBox.root);
        box.add_child(this._tempBox.root);
        box.add_child(this._loadBox.root);
        box.add_child(this._netBox.root);

        btn.menu.box.add_style_class_name('dynamic-popover-menu');
        this._telHeader = new PopupMenu.PopupMenuItem('System Resources', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        });
        btn.menu.addMenuItem(this._telHeader);

        this._telCpuBar = this._addProgressMenuRow(btn.menu, 'CPU Usage');
        this._telRamBar = this._addProgressMenuRow(btn.menu, 'Memory');
        this._telTempItem = new PopupMenu.PopupMenuItem('CPU Temperature: --', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._telLoadItem = new PopupMenu.PopupMenuItem('System Load: --', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._telNetItem = new PopupMenu.PopupMenuItem('Network: ↓ 0 B/s  ↑ 0 B/s', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        btn.menu.addMenuItem(this._telTempItem);
        btn.menu.addMenuItem(this._telLoadItem);
        btn.menu.addMenuItem(this._telNetItem);
        btn.menu.addMenuItem(new PopupMenu.PopupSeparatorMenuItem());

        const openResItem = new PopupMenu.PopupMenuItem('Open System Monitor');
        openResItem.connect('activate', () => {
            btn.menu.close();
            const app =
                Shell.AppSystem.get_default().lookup_app('net.nokyan.Resources.desktop') ||
                Shell.AppSystem.get_default().lookup_app('org.gnome.SystemMonitor.desktop');
            if (app)
                app.activate();
            else
                Util.spawn(['gnome-system-monitor']);
        });
        btn.menu.addMenuItem(openResItem);

        this._anim.attachHoverEffect(btn, 1.0, 1.03);
        this._telemetryBtn = btn;
        this._indicators.push(btn);
    }

    _makeMetricPill(iconName, initialText) {
        const root = new St.BoxLayout({
            style_class: 'dynamic-metric-pill',
            y_align: Clutter.ActorAlign.CENTER,
        });
        const icon = new St.Icon({
            icon_name: iconName,
            fallback_icon_name: 'utilities-system-monitor-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        const label = new St.Label({
            text: initialText,
            style_class: 'dynamic-chip-label',
            y_align: Clutter.ActorAlign.CENTER,
        });
        root.add_child(icon);
        root.add_child(label);
        return {root, icon, label};
    }

    _addProgressMenuRow(menu, title) {
        const item = new PopupMenu.PopupBaseMenuItem({reactive: false});
        const col = new St.BoxLayout({
            orientation: Clutter.Orientation.VERTICAL,
            x_expand: true,
            style_class: 'dynamic-popover-bar-box',
        });
        const top = new St.BoxLayout({x_expand: true});
        const nameLbl = new St.Label({text: title, x_expand: true, style_class: 'dynamic-popover-subitem'});
        const valLbl = new St.Label({text: '0%', style_class: 'dynamic-popover-value'});
        top.add_child(nameLbl);
        top.add_child(valLbl);

        const track = new St.Widget({
            style_class: 'dynamic-progress-track',
            x_expand: true,
        });
        const fill = new St.Widget({
            style_class: 'dynamic-progress-fill',
            width: 0,
        });
        track.add_child(fill);

        col.add_child(top);
        col.add_child(track);
        item.add_child(col);
        menu.addMenuItem(item);
        return {valLbl, track, fill};
    }

    _updateProgressRow(row, ratio, text) {
        row.valLbl.text = text;
        const trackW = Math.max(160, row.track.width || 210);
        const targetW = Math.round(trackW * Math.max(0, Math.min(1, ratio)));
        this._anim.ease(row.fill, {
            width: targetW,
            duration: 180,
            mode: Clutter.AnimationMode.EASE_OUT_QUAD,
        });
    }

    /* ──────────────── 2. CONNECTIVITY CHIP & POPOVER ──────────────── */

    _buildConnectivityButton() {
        const btn = new PanelMenu.Button(0.0, 'Connectivity Status', false);
        btn.add_style_class_name('dynamic-status-chip dynamic-connectivity-chip');

        const box = new St.BoxLayout({
            style_class: 'dynamic-chip-box',
            y_align: Clutter.ActorAlign.CENTER,
        });
        btn.add_child(box);

        this._wifiIcon = new St.Icon({
            icon_name: 'network-wireless-offline-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._btIcon = new St.Icon({
            icon_name: 'bluetooth-disabled-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._vpnIcon = new St.Icon({
            icon_name: 'network-vpn-symbolic',
            style_class: 'dynamic-icon dynamic-accent-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });

        box.add_child(this._wifiIcon);
        box.add_child(this._btIcon);
        box.add_child(this._vpnIcon);

        btn.menu.box.add_style_class_name('dynamic-popover-menu');
        btn.menu.addMenuItem(new PopupMenu.PopupMenuItem('Network & Connectivity', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        }));
        this._wifiDetailItem = new PopupMenu.PopupMenuItem('Wi-Fi: Checking…', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._btDetailItem = new PopupMenu.PopupMenuItem('Bluetooth: Checking…', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._vpnDetailItem = new PopupMenu.PopupMenuItem('VPN: Disconnected', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        btn.menu.addMenuItem(this._wifiDetailItem);
        btn.menu.addMenuItem(this._btDetailItem);
        btn.menu.addMenuItem(this._vpnDetailItem);
        btn.menu.addMenuItem(new PopupMenu.PopupSeparatorMenuItem());

        const openQsItem = new PopupMenu.PopupMenuItem('Open Quick Settings');
        openQsItem.connect('activate', () => {
            btn.menu.close();
            Main.panel.toggleQuickSettings();
        });
        const openNetSettings = new PopupMenu.PopupMenuItem('Network Settings');
        openNetSettings.connect('activate', () => {
            btn.menu.close();
            Shell.AppSystem.get_default().lookup_app('gnome-network-panel.desktop')?.activate();
        });
        btn.menu.addMenuItem(openQsItem);
        btn.menu.addMenuItem(openNetSettings);

        this._anim.attachHoverEffect(btn, 1.0, 1.04);
        this._connectivityBtn = btn;
        this._indicators.push(btn);
    }

    /* ──────────────── 3. AUDIO & PRIVACY CHIP & POPOVER ──────────────── */

    _buildAudioPrivacyButton() {
        const btn = new PanelMenu.Button(0.0, 'Audio & Privacy', false);
        btn.add_style_class_name('dynamic-status-chip dynamic-audio-chip');

        const box = new St.BoxLayout({
            style_class: 'dynamic-chip-box',
            y_align: Clutter.ActorAlign.CENTER,
        });
        btn.add_child(box);

        this._volIcon = new St.Icon({
            icon_name: 'audio-volume-medium-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._volLabel = new St.Label({
            text: '',
            style_class: 'dynamic-chip-label',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._micIcon = new St.Icon({
            icon_name: 'microphone-sensitivity-high-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._camIcon = new St.Icon({
            icon_name: 'camera-web-symbolic',
            style_class: 'dynamic-icon privacy-indicator',
            y_align: Clutter.ActorAlign.CENTER,
            visible: false,
        });

        box.add_child(this._volIcon);
        box.add_child(this._volLabel);
        box.add_child(this._micIcon);
        box.add_child(this._camIcon);

        // Scroll wheel adjusts output volume smoothly
        const scrollController = new Clutter.ScrollController({
            flags: Clutter.ScrollControllerFlags.SCROLL_VERTICAL |
                Clutter.ScrollControllerFlags.PHYSICAL_DIRECTION,
        });
        scrollController.connect('scroll', (_c, _s, _src, _dx, dy) => {
            if (!this._mixer || !this._defaultSink || Math.abs(dy) < 0.05)
                return Clutter.EVENT_PROPAGATE;
            const maxNorm = this._mixer.get_vol_max_norm();
            const step = Math.round(maxNorm * 0.05);
            const cur = this._defaultSink.is_muted ? 0 : this._defaultSink.volume;
            const next = Math.max(0, Math.min(maxNorm, cur + (dy < 0 ? step : -step)));
            this._defaultSink.set_volume(next);
            this._defaultSink.change_is_muted(next === 0);
            this._defaultSink.push_volume();
            return Clutter.EVENT_STOP;
        });
        btn.add_action(scrollController);

        btn.menu.box.add_style_class_name('dynamic-popover-menu');
        btn.menu.addMenuItem(new PopupMenu.PopupMenuItem('Audio & Privacy', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        }));
        this._audioOutItem = new PopupMenu.PopupMenuItem('Output: --', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._micToggleItem = new PopupMenu.PopupSwitchMenuItem('Microphone Enabled', true);
        this._micToggleItem.connect('toggled', (_item, state) => {
            if (this._defaultSource)
                this._defaultSource.change_is_muted(!state);
        });
        this._camDetailItem = new PopupMenu.PopupMenuItem('Camera: Idle', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        const soundSettingsItem = new PopupMenu.PopupMenuItem('Sound Settings');
        soundSettingsItem.connect('activate', () => {
            btn.menu.close();
            Shell.AppSystem.get_default().lookup_app('gnome-sound-panel.desktop')?.activate();
        });

        btn.menu.addMenuItem(this._audioOutItem);
        btn.menu.addMenuItem(this._micToggleItem);
        btn.menu.addMenuItem(this._camDetailItem);
        btn.menu.addMenuItem(new PopupMenu.PopupSeparatorMenuItem());
        btn.menu.addMenuItem(soundSettingsItem);

        this._anim.attachHoverEffect(btn, 1.0, 1.04);
        this._audioBtn = btn;
        this._indicators.push(btn);
    }

    /* ──────────────── 4. INPUT METHOD FALLBACK & QUICK SETTINGS ──────────────── */

    _buildInputFallbackButton() {
        const btn = new PanelMenu.Button(0.0, 'Input Method Fallback', false);
        btn.add_style_class_name('dynamic-status-chip dynamic-im-chip');

        this._imLabel = new St.Label({
            text: 'EN',
            style_class: 'dynamic-chip-label',
            y_align: Clutter.ActorAlign.CENTER,
        });
        btn.add_child(this._imLabel);

        btn.menu.box.add_style_class_name('dynamic-popover-menu');
        btn.menu.addMenuItem(new PopupMenu.PopupMenuItem('Input Method (Fcitx5 / GNOME)', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        }));
        const openImItem = new PopupMenu.PopupMenuItem('Configure Fcitx5 / Keyboard');
        openImItem.connect('activate', () => {
            btn.menu.close();
            const app =
                Shell.AppSystem.get_default().lookup_app('org.fcitx.Fcitx5.desktop') ||
                Shell.AppSystem.get_default().lookup_app('fcitx5-configtool.desktop') ||
                Shell.AppSystem.get_default().lookup_app('gnome-keyboard-panel.desktop');
            app?.activate();
        });
        btn.menu.addMenuItem(openImItem);

        this._imBtn = btn;
        this._indicators.push(btn);
    }

    _buildQuickSettingsButton() {
        const btn = new PanelMenu.Button(0.0, 'System Quick Settings', true);
        btn.add_style_class_name('dynamic-status-chip dynamic-qs-trigger');

        const icon = new St.Icon({
            icon_name: 'emblem-system-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        btn.add_child(icon);
        const qsClick = new Clutter.ClickGesture({recognize_on_press: true});
        qsClick.connect('recognize', () => {
            Main.panel.toggleQuickSettings();
        });
        btn.add_action(qsClick);

        this._anim.attachHoverEffect(btn, 1.0, 1.06);
        this._qsTriggerBtn = btn;
        this._indicators.push(btn);
    }

    /* ──────────────── TELEMETRY READERS (ASYNC, ZERO SUBPROCESS) ──────────────── */

    _discoverThermalSensor() {
        try {
            const hwmonDir = Gio.File.new_for_path('/sys/class/hwmon');
            const enumerator = hwmonDir.enumerate_children(
                'standard::name', Gio.FileQueryInfoFlags.NONE, null
            );
            const candidates = [];
            let info;
            while ((info = enumerator.next_file(null)) !== null) {
                const name = info.get_name();
                const nameFile = Gio.File.new_for_path(`/sys/class/hwmon/${name}/name`);
                try {
                    const [ok, bytes] = nameFile.load_contents(null);
                    if (!ok)
                        continue;
                    const drv = TEXT_DECODER.decode(bytes).trim();
                    const temp1 = `/sys/class/hwmon/${name}/temp1_input`;
                    if (GLib.file_test(temp1, GLib.FileTest.EXISTS)) {
                        candidates.push({drv, path: temp1});
                    }
                } catch {
                    // Skip unreadable hwmon entry
                }
            }
            const priority = ['coretemp', 'k10temp', 'zenpower', 'acpitz'];
            for (const target of priority) {
                const hit = candidates.find(c => c.drv === target);
                if (hit) {
                    this._tempPath = hit.path;
                    break;
                }
            }
            if (!this._tempPath && candidates.length > 0)
                this._tempPath = candidates[0].path;
        } catch (e) {
            console.debug(`DynamicDesktopUI thermal discovery: ${e.message}`);
        }
    }

    _restartMetricsTimer() {
        if (this._metricsTimerId) {
            GLib.source_remove(this._metricsTimerId);
            this._metricsTimerId = 0;
        }
        if (this._destroyed || Main.screenShield?.locked)
            return;

        const needAny =
            this._settings.get_boolean('show-cpu') ||
            this._settings.get_boolean('show-ram') ||
            this._settings.get_boolean('show-load') ||
            this._settings.get_boolean('show-temp') ||
            this._settings.get_boolean('show-net');

        if (!needAny)
            return;

        this._pollMetrics();
        const interval = Math.max(1000, this._settings.get_int('metrics-interval-ms'));
        this._metricsTimerId = GLib.timeout_add(GLib.PRIORITY_LOW, interval, () => {
            if (this._destroyed) {
                this._metricsTimerId = 0;
                return GLib.SOURCE_REMOVE;
            }
            this._pollMetrics();
            return GLib.SOURCE_CONTINUE;
        });
        GLib.Source.set_name_by_id(this._metricsTimerId, '[dynamic-desktop-ui] system-metrics');
    }

    _onScreenLockChanged() {
        if (Main.screenShield?.locked) {
            if (this._metricsTimerId) {
                GLib.source_remove(this._metricsTimerId);
                this._metricsTimerId = 0;
            }
        } else {
            this._restartMetricsTimer();
        }
    }

    _readFileAsync(path, callback) {
        Gio.File.new_for_path(path).load_contents_async(this._cancellable, (file, res) => {
            if (this._destroyed)
                return;
            try {
                const [ok, bytes] = file.load_contents_finish(res);
                if (ok)
                    callback(TEXT_DECODER.decode(bytes));
            } catch {
                // Ignore transient cancel/read error
            }
        });
    }

    _pollMetrics() {
        if (this._settings.get_boolean('show-cpu')) {
            this._readFileAsync('/proc/stat', text => {
                const firstLine = text.split('\n', 1)[0];
                const parts = firstLine.trim().split(/\s+/).slice(1).map(Number);
                if (parts.length < 4)
                    return;
                const idle = parts[3] + (parts[4] || 0);
                const total = parts.reduce((a, b) => a + b, 0);
                if (this._prevCpuTotal > 0 && total > this._prevCpuTotal) {
                    const diffTotal = total - this._prevCpuTotal;
                    const diffIdle = idle - this._prevCpuIdle;
                    this._cpuPct = Math.round(((diffTotal - diffIdle) / diffTotal) * 100);
                }
                this._prevCpuTotal = total;
                this._prevCpuIdle = idle;
                this._cpuBox.label.text = `${this._cpuPct}%`;
                this._updateProgressRow(this._telCpuBar, this._cpuPct / 100, `${this._cpuPct}%`);
            });
        }

        if (this._settings.get_boolean('show-ram')) {
            this._readFileAsync('/proc/meminfo', text => {
                const totalMatch = text.match(/MemTotal:\s+(\d+)/);
                const availMatch = text.match(/MemAvailable:\s+(\d+)/);
                if (!totalMatch || !availMatch)
                    return;
                const totalKb = Number(totalMatch[1]);
                const availKb = Number(availMatch[1]);
                const usedKb = Math.max(0, totalKb - availKb);
                this._ramPct = Math.round((usedKb / totalKb) * 100);
                this._ramTotalGb = totalKb / (1024 * 1024);
                this._ramUsedGb = usedKb / (1024 * 1024);
                this._ramBox.label.text = `${this._ramPct}%`;
                this._updateProgressRow(
                    this._telRamBar,
                    this._ramPct / 100,
                    `${this._ramUsedGb.toFixed(1)}/${this._ramTotalGb.toFixed(1)}G`
                );
            });
        }

        if (this._settings.get_boolean('show-load')) {
            this._readFileAsync('/proc/loadavg', text => {
                const parts = text.trim().split(/\s+/);
                this._load1 = parts[0] || '0.00';
                this._loadBox.label.text = this._load1;
                this._telLoadItem.label.text = `Load Avg: ${parts.slice(0, 3).join(' · ')}`;
            });
        }

        if (this._settings.get_boolean('show-temp') && this._tempPath) {
            this._readFileAsync(this._tempPath, text => {
                const millideg = Number(text.trim());
                if (Number.isFinite(millideg)) {
                    this._tempC = Math.round(millideg / 1000);
                    this._tempBox.label.text = `${this._tempC}°`;
                    this._telTempItem.label.text = `CPU Package Temp: ${this._tempC}°C`;
                }
            });
        }

        if (this._settings.get_boolean('show-net')) {
            this._readFileAsync('/proc/net/dev', text => {
                const lines = text.split('\n').slice(2);
                let rxSum = 0;
                let txSum = 0;
                for (const line of lines) {
                    const colonIdx = line.indexOf(':');
                    if (colonIdx === -1)
                        continue;
                    const iface = line.slice(0, colonIdx).trim();
                    if (isVirtualInterface(iface))
                        continue;
                    const nums = line.slice(colonIdx + 1).trim().split(/\s+/).map(Number);
                    if (nums.length >= 9) {
                        rxSum += nums[0] || 0;
                        txSum += nums[8] || 0;
                    }
                }
                const nowMs = GLib.get_monotonic_time() / 1000;
                if (this._prevNetTs > 0 && nowMs > this._prevNetTs) {
                    const dtSec = (nowMs - this._prevNetTs) / 1000;
                    this._rxRate = Math.max(0, (rxSum - this._prevNetRx) / dtSec);
                    this._txRate = Math.max(0, (txSum - this._prevNetTx) / dtSec);
                    this._netBox.label.text = `↓${formatSpeed(this._rxRate)} ↑${formatSpeed(this._txRate)}`;
                    this._telNetItem.label.text =
                        `Network: ↓ ${formatSpeed(this._rxRate)}  ↑ ${formatSpeed(this._txRate)}`;
                }
                this._prevNetRx = rxSum;
                this._prevNetTx = txSum;
                this._prevNetTs = nowMs;
            });
        }
    }

    _syncTelemetryVisibility() {
        this._cpuBox.root.visible = this._settings.get_boolean('show-cpu');
        this._ramBox.root.visible = this._settings.get_boolean('show-ram');
        this._loadBox.root.visible = this._settings.get_boolean('show-load');
        this._tempBox.root.visible = this._settings.get_boolean('show-temp') && Boolean(this._tempPath);
        this._netBox.root.visible = this._settings.get_boolean('show-net');

        this._telemetryBtn.visible =
            this._cpuBox.root.visible ||
            this._ramBox.root.visible ||
            this._loadBox.root.visible ||
            this._tempBox.root.visible ||
            this._netBox.root.visible;

        this._restartMetricsTimer();
    }

    /* ──────────────── NETWORK MANAGER (WIFI + VPN) ──────────────── */

    _initNetworkManager() {
        NM.Client.new_async(this._cancellable, (_src, res) => {
            if (this._destroyed)
                return;
            try {
                this._nmClient = NM.Client.new_finish(res);
                this._nmClient.connectObject(
                    'notify::wireless-enabled', () => this._syncNetworkState(true),
                    'notify::primary-connection', () => this._syncNetworkState(true),
                    'notify::active-connections', () => this._syncNetworkState(true),
                    'notify::state', () => this._syncNetworkState(true),
                    this
                );
                this._syncNetworkState(false);
            } catch (e) {
                console.debug(`DynamicDesktopUI NM init: ${e.message}`);
            }
        });
    }

    _syncNetworkState(emitEvents) {
        if (!this._nmClient || this._destroyed)
            return;

        const wirelessEnabled = this._nmClient.wireless_enabled;
        const activeConns = this._nmClient.get_active_connections() || [];

        const wifiConn = activeConns.find(c =>
            c.get_connection_type() === '802-11-wireless' &&
            c.get_state() === NM.ActiveConnectionState.ACTIVATED
        );
        const vpnConn = activeConns.find(c => {
            const t = c.get_connection_type();
            return (t === 'vpn' || t === 'wireguard' || c.get_id()?.toLowerCase().includes('tailscale')) &&
                c.get_state() === NM.ActiveConnectionState.ACTIVATED;
        });

        const connected = Boolean(wifiConn);
        const ssid = wifiConn?.get_id() ?? '';

        if (connected) {
            this._wifiIcon.icon_name = 'network-wireless-signal-excellent-symbolic';
            this._wifiDetailItem.label.text = `Wi-Fi: Connected (${ssid})`;
        } else if (wirelessEnabled) {
            this._wifiIcon.icon_name = 'network-wireless-offline-symbolic';
            this._wifiDetailItem.label.text = 'Wi-Fi: Disconnected';
        } else {
            this._wifiIcon.icon_name = 'network-wireless-disabled-symbolic';
            this._wifiDetailItem.label.text = 'Wi-Fi: Disabled';
        }

        this._vpnActive = Boolean(vpnConn);
        this._vpnName = vpnConn?.get_id() ?? '';
        this._vpnDetailItem.label.text = this._vpnActive
            ? `VPN: Active (${this._vpnName})`
            : 'VPN: Disconnected';

        if (emitEvents && this._wifiConnected !== null && this._wifiConnected !== connected) {
            if (connected)
                this.emit('system-event', 'Wi-Fi Connected', ssid || 'Wireless', 'network-wireless-signal-excellent-symbolic');
            else
                this.emit('system-event', 'Wi-Fi Disconnected', 'No wireless link', 'network-wireless-offline-symbolic');
        }

        this._wifiConnected = connected;
        this._wifiSsid = ssid;
        this._syncConnectivityUI();
    }

    /* ──────────────── BLUETOOTH ──────────────── */

    _initBluetooth() {
        try {
            this._btClient = new GnomeBluetooth.Client();
            this._btClient.connectObject(
                'notify::default-adapter-powered', () => this._syncBluetooth(true),
                'device-added', () => this._syncBluetooth(true),
                'device-removed', () => this._syncBluetooth(true),
                this
            );
            this._btModel = this._btClient.get_devices();
            this._btModel?.connectObject('items-changed', () => this._syncBluetooth(true), this);
            this._syncBluetooth(false);
        } catch (e) {
            console.debug(`DynamicDesktopUI Bluetooth init: ${e.message}`);
        }
    }

    _syncBluetooth(emitEvents) {
        if (!this._btClient || this._destroyed)
            return;

        const powered = Boolean(this._btClient.default_adapter_powered);
        const connectedNames = [];

        if (this._btModel) {
            const n = this._btModel.get_n_items();
            for (let i = 0; i < n; i++) {
                const dev = this._btModel.get_item(i);
                if (dev?.connected)
                    connectedNames.push(dev.alias || dev.name || 'Device');
            }
        }

        if (!powered) {
            this._btIcon.icon_name = 'bluetooth-disabled-symbolic';
            this._btDetailItem.label.text = 'Bluetooth: Off';
        } else if (connectedNames.length > 0) {
            this._btIcon.icon_name = 'bluetooth-active-symbolic';
            this._btDetailItem.label.text = `Bluetooth: ${connectedNames.join(', ')}`;
        } else {
            this._btIcon.icon_name = 'bluetooth-symbolic';
            this._btDetailItem.label.text = 'Bluetooth: Ready';
        }

        if (emitEvents && this._btPowered !== null) {
            const prevCount = this._btConnectedNames.length;
            const nextCount = connectedNames.length;
            if (nextCount > prevCount) {
                this.emit('system-event', 'Bluetooth Connected', connectedNames[nextCount - 1], 'bluetooth-active-symbolic');
            } else if (nextCount < prevCount) {
                this.emit('system-event', 'Bluetooth Disconnected', 'Device disconnected', 'bluetooth-symbolic');
            }
        }

        this._btPowered = powered;
        this._btConnectedNames = connectedNames;
        this._syncConnectivityUI();
    }

    _syncConnectivityUI() {
        this._wifiIcon.visible = this._settings.get_boolean('show-wifi');
        this._btIcon.visible = this._settings.get_boolean('show-bluetooth');
        this._vpnIcon.visible = this._settings.get_boolean('show-vpn') && this._vpnActive;

        this._connectivityBtn.visible =
            this._wifiIcon.visible || this._btIcon.visible || this._vpnIcon.visible;
    }

    /* ──────────────── AUDIO (GVC) & CAMERA MONITOR ──────────────── */

    _initAudioAndCamera() {
        try {
            this._mixer = VolumeStatus.getMixerControl();
            this._mixer.connectObject(
                'state-changed', () => this._syncAudioStreams(false),
                'default-sink-changed', () => this._syncAudioStreams(true),
                'default-source-changed', () => this._syncAudioStreams(false),
                this
            );
            this._syncAudioStreams(false);
        } catch (e) {
            console.debug(`DynamicDesktopUI mixer init: ${e.message}`);
        }

        try {
            this._cameraMonitor = new Shell.CameraMonitor();
            this._cameraMonitor.connectObject('notify::cameras-in-use', () => {
                const active = Boolean(this._cameraMonitor.cameras_in_use);
                this._camIcon.visible = active;
                this._camDetailItem.label.text = active ? 'Camera: In Use' : 'Camera: Idle';
                if (active !== this._cameraInUse) {
                    this._cameraInUse = active;
                    if (active)
                        this.emit('system-event', 'Camera Active', 'Application using camera', 'camera-web-symbolic');
                }
                this._syncAudioUI();
            }, this);
            this._camIcon.visible = Boolean(this._cameraMonitor.cameras_in_use);
        } catch (e) {
            console.debug(`DynamicDesktopUI cameraMonitor init: ${e.message}`);
        }
    }

    _syncAudioStreams(emitSinkChange) {
        if (!this._mixer || this._destroyed)
            return;

        const sink = this._mixer.get_default_sink();
        if (sink !== this._defaultSink) {
            this._defaultSink?.disconnectObject(this);
            this._defaultSink = sink;
            if (sink) {
                sink.connectObject(
                    'notify::volume', () => this._updateAudioLabels(),
                    'notify::is-muted', () => this._updateAudioLabels(),
                    this
                );
                if (emitSinkChange) {
                    this.emit(
                        'system-event',
                        'Audio Output Changed',
                        sink.get_description() || 'Audio Device',
                        'audio-headphones-symbolic'
                    );
                }
            }
        }

        const source = this._mixer.get_default_source();
        if (source !== this._defaultSource) {
            this._defaultSource?.disconnectObject(this);
            this._defaultSource = source;
            if (source) {
                source.connectObject('notify::is-muted', () => {
                    this._updateAudioLabels();
                    const muted = Boolean(source.is_muted);
                    if (muted !== this._micMuted) {
                        this._micMuted = muted;
                        this.emit(
                            'system-event',
                            muted ? 'Microphone Muted' : 'Microphone Active',
                            source.get_description() || 'Default Input',
                            muted ? 'microphone-disabled-symbolic' : 'microphone-sensitivity-high-symbolic'
                        );
                    }
                }, this);
            }
        }

        this._updateAudioLabels();
    }

    _updateAudioLabels() {
        if (this._defaultSink && this._mixer) {
            const maxNorm = this._mixer.get_vol_max_norm();
            const pct = this._defaultSink.is_muted
                ? 0
                : Math.round((this._defaultSink.volume / maxNorm) * 100);
            this._volLabel.text = `${pct}%`;

            if (this._defaultSink.is_muted || pct === 0)
                this._volIcon.icon_name = 'audio-volume-muted-symbolic';
            else if (pct < 35)
                this._volIcon.icon_name = 'audio-volume-low-symbolic';
            else if (pct < 70)
                this._volIcon.icon_name = 'audio-volume-medium-symbolic';
            else
                this._volIcon.icon_name = 'audio-volume-high-symbolic';

            this._audioOutItem.label.text =
                `Output (${pct}%): ${this._defaultSink.get_description() || 'Default'}`;
        }

        if (this._defaultSource) {
            const muted = Boolean(this._defaultSource.is_muted);
            this._micMuted = muted;
            this._micIcon.icon_name = muted
                ? 'microphone-disabled-symbolic'
                : 'microphone-sensitivity-high-symbolic';
            if (muted)
                this._micIcon.remove_style_class_name('privacy-indicator');
            else
                this._micIcon.add_style_class_name('privacy-indicator');
            this._micToggleItem.setToggleState(!muted);
        }

        this._syncAudioUI();
    }

    _syncAudioUI() {
        const showVol = this._settings.get_boolean('show-volume');
        const showMic = this._settings.get_boolean('show-mic');
        this._volIcon.visible = showVol;
        this._volLabel.visible = showVol;
        this._micIcon.visible = showMic && Boolean(this._defaultSource);
        this._audioBtn.visible =
            this._volIcon.visible || this._micIcon.visible || this._camIcon.visible;
    }

    /* ──────────────── INPUT METHOD (KIMPANEL SAFE) ──────────────── */

    _initInputWatcher() {
        this._inputSettings = new Gio.Settings({schema_id: 'org.gnome.desktop.input-sources'});
        this._inputSettings.connectObject('changed::current', () => this._syncInputVisibility(), this);
        this._syncInputVisibility();
    }

    _syncInputVisibility() {
        const showIm = this._settings.get_boolean('show-input-method');
        const kimpanelActive = Boolean(Main.panel.statusArea.kimpanel?.visible);
        if (Main.panel.statusArea.kimpanel)
            Main.panel.statusArea.kimpanel.container.visible = showIm;

        // Show lightweight fallback only when kimpanel is not active
        this._imBtn.visible = showIm && !kimpanelActive;
        if (this._imBtn.visible) {
            const sources = this._inputSettings.get_value('sources').deepUnpack();
            const idx = this._inputSettings.get_uint('current');
            const current = sources[idx]?.[1] || 'us';
            this._imLabel.text = current.slice(0, 2).toUpperCase();
        }
    }

    destroy() {
        this._destroyed = true;
        if (this._metricsTimerId) {
            GLib.source_remove(this._metricsTimerId);
            this._metricsTimerId = 0;
        }
        this._cancellable?.cancel();
        this._cancellable = null;

        this._nmClient?.disconnectObject(this);
        this._btClient?.disconnectObject(this);
        this._btModel?.disconnectObject(this);
        this._mixer?.disconnectObject(this);
        this._defaultSink?.disconnectObject(this);
        this._defaultSource?.disconnectObject(this);
        this._cameraMonitor?.disconnectObject(this);
        this._inputSettings?.disconnectObject(this);
        this._settings?.disconnectObject(this);
        Main.screenShield?.disconnectObject(this);

        for (const btn of this._indicators)
            btn.destroy();
        this._indicators = [];
    }
});
