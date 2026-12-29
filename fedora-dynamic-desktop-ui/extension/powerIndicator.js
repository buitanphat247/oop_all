import Clutter from 'gi://Clutter';
import Gio from 'gi://Gio';
import GLib from 'gi://GLib';
import GObject from 'gi://GObject';
import St from 'gi://St';

import * as PanelMenu from 'resource:///org/gnome/shell/ui/panelMenu.js';
import * as PopupMenu from 'resource:///org/gnome/shell/ui/popupMenu.js';

const UPOWER_BUS = 'org.freedesktop.UPower';
const UPOWER_PATH = '/org/freedesktop/UPower/devices/DisplayDevice';
const UPOWER_IFACE = 'org.freedesktop.UPower.Device';

const PP_BUS = 'org.freedesktop.UPower.PowerProfiles';
const PP_PATH = '/org/freedesktop/UPower/PowerProfiles';
const PP_IFACE = 'org.freedesktop.UPower.PowerProfiles';

const PROFILE_LABELS = {
    'power-saver': 'Power Saver',
    'balanced': 'Balanced',
    'performance': 'Performance',
};

function formatDuration(seconds) {
    if (!seconds || seconds <= 0)
        return '--';
    const mins = Math.round(seconds / 60);
    const hrs = Math.floor(mins / 60);
    const rem = mins % 60;
    return hrs > 0 ? `${hrs}h ${rem}m` : `${rem}m`;
}

/**
 * Right Island Power & Battery Indicator with UPower D-Bus integration
 * and PowerProfiles switcher popover.
 */
export const PowerIndicator = GObject.registerClass({
    Signals: {
        'power-event': {
            param_types: [GObject.TYPE_STRING, GObject.TYPE_STRING, GObject.TYPE_DOUBLE, GObject.TYPE_BOOLEAN],
        },
    },
}, class PowerIndicator extends PanelMenu.Button {
    _init(settings, animEngine) {
        super._init(0.0, 'Dynamic Power Status', false);

        this._settings = settings;
        this._anim = animEngine;
        this._cancellable = new Gio.Cancellable();
        this._destroyed = false;

        this._lastState = null;
        this._isPresent = false;
        this._percentage = 0;
        this._state = 0;
        this._energyRate = 0;
        this._timeToEmpty = 0;
        this._timeToFull = 0;
        this._activeProfile = 'balanced';
        this._availableProfiles = ['power-saver', 'balanced', 'performance'];

        this.add_style_class_name('dynamic-status-chip dynamic-power-chip');

        const box = new St.BoxLayout({
            style_class: 'dynamic-chip-box',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this.add_child(box);

        this._icon = new St.Icon({
            icon_name: 'battery-good-symbolic',
            style_class: 'dynamic-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._label = new St.Label({
            text: '--%',
            style_class: 'dynamic-chip-label',
            y_align: Clutter.ActorAlign.CENTER,
        });
        box.add_child(this._icon);
        box.add_child(this._label);

        this._anim.attachHoverEffect(this, 1.0, 1.04);
        this._buildMenu();

        this._settings.connectObject(
            'changed::show-battery', () => this._syncVisibility(),
            this
        );

        this._initUPowerProxy();
        this._initPowerProfilesProxy();
    }

    _buildMenu() {
        this.menu.box.add_style_class_name('dynamic-popover-menu');

        this._headerItem = new PopupMenu.PopupMenuItem('Battery & Power', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        });
        this.menu.addMenuItem(this._headerItem);

        this._detailItem = new PopupMenu.PopupMenuItem('Reading power status…', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this.menu.addMenuItem(this._detailItem);

        this.menu.addMenuItem(new PopupMenu.PopupSeparatorMenuItem());

        this._profileTitle = new PopupMenu.PopupMenuItem('Power Mode', {
            reactive: false,
            style_class: 'dynamic-popover-section-title',
        });
        this.menu.addMenuItem(this._profileTitle);

        this._profileItems = new Map();
        for (const profileKey of ['power-saver', 'balanced', 'performance']) {
            const item = new PopupMenu.PopupMenuItem(PROFILE_LABELS[profileKey]);
            item.connect('activate', () => this._setPowerProfile(profileKey));
            this.menu.addMenuItem(item);
            this._profileItems.set(profileKey, item);
        }
    }

    _initUPowerProxy() {
        Gio.DBusProxy.new(
            Gio.DBus.system,
            Gio.DBusProxyFlags.NONE,
            null,
            UPOWER_BUS,
            UPOWER_PATH,
            UPOWER_IFACE,
            this._cancellable,
            (_src, res) => {
                if (this._destroyed)
                    return;
                try {
                    this._upowerProxy = Gio.DBusProxy.new_finish(res);
                    this._upowerProxy.connectObject(
                        'g-properties-changed',
                        () => this._syncUPower(true),
                        this
                    );
                    this._syncUPower(false);
                } catch (e) {
                    console.debug(`DynamicDesktopUI UPower proxy: ${e.message}`);
                }
            }
        );
    }

    _initPowerProfilesProxy() {
        Gio.DBusProxy.new(
            Gio.DBus.system,
            Gio.DBusProxyFlags.NONE,
            null,
            PP_BUS,
            PP_PATH,
            PP_IFACE,
            this._cancellable,
            (_src, res) => {
                if (this._destroyed)
                    return;
                try {
                    this._ppProxy = Gio.DBusProxy.new_finish(res);
                    this._ppProxy.connectObject(
                        'g-properties-changed',
                        () => this._syncPowerProfiles(),
                        this
                    );
                    this._syncPowerProfiles();
                } catch (e) {
                    console.debug(`DynamicDesktopUI PowerProfiles proxy: ${e.message}`);
                }
            }
        );
    }

    _readProp(proxy, name, fallback = null) {
        const v = proxy?.get_cached_property(name);
        return v ? v.deepUnpack() : fallback;
    }

    _syncUPower(emitEvent) {
        if (!this._upowerProxy || this._destroyed)
            return;

        this._isPresent = Boolean(this._readProp(this._upowerProxy, 'IsPresent', false));
        this._percentage = Math.round(Number(this._readProp(this._upowerProxy, 'Percentage', 0)));
        this._state = Number(this._readProp(this._upowerProxy, 'State', 0));
        this._energyRate = Number(this._readProp(this._upowerProxy, 'EnergyRate', 0));
        this._timeToEmpty = Number(this._readProp(this._upowerProxy, 'TimeToEmpty', 0));
        this._timeToFull = Number(this._readProp(this._upowerProxy, 'TimeToFull', 0));

        const isCharging = this._state === 1 || this._state === 4 || this._state === 5;
        const fill = Math.max(0, Math.min(100, 10 * Math.floor(this._percentage / 10)));
        let iconName;
        if (this._state === 4 || (this._state === 1 && fill === 100))
            iconName = 'battery-level-100-charged-symbolic';
        else if (isCharging)
            iconName = `battery-level-${fill}-charging-symbolic`;
        else
            iconName = `battery-level-${fill}-symbolic`;

        this._icon.icon_name = iconName;
        this._label.text = `${this._percentage}%`;

        this.remove_style_class_name('state-charging');
        this.remove_style_class_name('state-warning');
        this.remove_style_class_name('state-error');

        if (isCharging)
            this.add_style_class_name('state-charging');
        else if (this._percentage <= 15)
            this.add_style_class_name('state-error');
        else if (this._percentage <= 25)
            this.add_style_class_name('state-warning');

        let statusText = 'On Battery';
        if (this._state === 1)
            statusText = `Charging · ${formatDuration(this._timeToFull)} to full`;
        else if (this._state === 4)
            statusText = 'Fully Charged';
        else if (this._state === 5)
            statusText = 'Plugged In (Threshold)';
        else if (this._timeToEmpty > 0)
            statusText = `${formatDuration(this._timeToEmpty)} remaining`;

        const wattText = this._energyRate > 0.1 ? ` (${this._energyRate.toFixed(1)}W)` : '';
        this._headerItem.label.text = `Battery · ${this._percentage}%`;
        this._detailItem.label.text = `${statusText}${wattText}`;

        if (emitEvent && this._lastState !== null && this._lastState !== this._state && this._isPresent) {
            const eventTitle = isCharging ? 'Charger Connected' : 'Running on Battery';
            this.emit('power-event', eventTitle, iconName, this._percentage / 100, isCharging);
        }
        this._lastState = this._state;
        this._syncVisibility();
    }

    _syncPowerProfiles() {
        if (!this._ppProxy || this._destroyed)
            return;

        this._activeProfile = this._readProp(this._ppProxy, 'ActiveProfile', 'balanced');
        const profilesRaw = this._readProp(this._ppProxy, 'Profiles', []);
        const available = new Set(
            profilesRaw.map(p => p.Profile?.deepUnpack?.() ?? p.Profile).filter(Boolean)
        );
        if (available.size > 0)
            this._availableProfiles = [...available];

        for (const [key, item] of this._profileItems.entries()) {
            item.visible = this._availableProfiles.includes(key);
            item.setOrnament(key === this._activeProfile
                ? PopupMenu.Ornament.DOT
                : PopupMenu.Ornament.NONE);
        }
    }

    _setPowerProfile(profileKey) {
        if (!this._ppProxy)
            return;
        Gio.DBus.system.call(
            PP_BUS,
            PP_PATH,
            'org.freedesktop.DBus.Properties',
            'Set',
            new GLib.Variant('(ssv)', [PP_IFACE, 'ActiveProfile', new GLib.Variant('s', profileKey)]),
            null,
            Gio.DBusCallFlags.NONE,
            1000,
            null,
            (conn, res) => {
                try {
                    conn.call_finish(res);
                } catch (e) {
                    console.debug(`DynamicDesktopUI Set PowerProfile: ${e.message}`);
                }
            }
        );
    }

    _syncVisibility() {
        const enabled = this._settings.get_boolean('show-battery');
        this.visible = enabled && this._isPresent;
    }

    _onDestroy() {
        this._destroyed = true;
        this._cancellable?.cancel();
        this._cancellable = null;
        this._upowerProxy?.disconnectObject(this);
        this._ppProxy?.disconnectObject(this);
        this._settings?.disconnectObject(this);
        this._upowerProxy = null;
        this._ppProxy = null;
        this._profileItems.clear();
        super._onDestroy();
    }
});
