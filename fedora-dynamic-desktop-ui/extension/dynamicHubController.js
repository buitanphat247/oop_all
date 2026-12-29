import Clutter from 'gi://Clutter';
import Gio from 'gi://Gio';
import GLib from 'gi://GLib';
import GnomeDesktop from 'gi://GnomeDesktop';
import GObject from 'gi://GObject';
import Graphene from 'gi://Graphene';
import Pango from 'gi://Pango';
import St from 'gi://St';

import * as Main from 'resource:///org/gnome/shell/ui/main.js';
import * as PanelMenu from 'resource:///org/gnome/shell/ui/panelMenu.js';
import * as PopupMenu from 'resource:///org/gnome/shell/ui/popupMenu.js';

import {TIMINGS} from './animationEngine.js';

export const HubState = Object.freeze({
    IDLE: 'IDLE',
    COMPACT: 'COMPACT',
    EXPANDED: 'EXPANDED',
    NOTIFICATION: 'NOTIFICATION',
    MEDIA: 'MEDIA',
    POPOVER: 'POPOVER',
});

const PRIORITY = Object.freeze({
    IDLE: 0,
    COMPACT: 1,
    WORKSPACE: 2,
    HARDWARE: 3,
    NOTIFICATION: 4,
    INTERACTIVE: 5,
});

/**
 * Center Island: Adaptive Dynamic Hub with an explicit state machine and
 * coalesced event queue preventing overlapping transitions or layout jitter.
 */
export const DynamicHubController = GObject.registerClass(
class DynamicHubController extends PanelMenu.Button {
    _init(settings, animEngine, mediaController) {
        super._init(0.5, 'Adaptive Dynamic Hub', false);

        this._settings = settings;
        this._anim = animEngine;
        this._media = mediaController;

        this._state = HubState.IDLE;
        this._currentPriority = PRIORITY.IDLE;
        this._collapseTimerId = 0;
        this._eventQueue = [];
        this._destroyed = false;
        this._hovered = false;
        this._accentColor = '#89B4FA';
        this._origOsdShow = null;
        this._origOsdShowAll = null;
        this._activeNotif = null;

        this.add_style_class_name('dynamic-hub-button');

        this._capsule = new St.BoxLayout({
            style_class: 'dynamic-hub-capsule',
            y_align: Clutter.ActorAlign.CENTER,
            clip_to_allocation: true,
            pivot_point: new Graphene.Point({x: 0.5, y: 0.5}),
        });
        this.add_child(this._capsule);

        this._buildIdleView();
        this._buildCompactMediaView();
        this._buildExpandedHudView();
        this._buildNotificationView();
        this._buildMediaExpandedView();
        this._buildPopoverMenu();

        this._clock = new GnomeDesktop.WallClock();
        this._clock.connectObject('notify::clock', () => this._updateClockText(), this);
        this._updateClockText();

        // Hover enters expanded Media Player when media is active
        this.connect('enter-event', () => {
            this._hovered = true;
            if (this._state === HubState.COMPACT && this._media.hasActiveMedia &&
                this._settings.get_boolean('enable-dynamic-hub')) {
                this._transitionTo(HubState.MEDIA, PRIORITY.INTERACTIVE);
            }
            return Clutter.EVENT_PROPAGATE;
        });
        this.connect('leave-event', () => {
            this._hovered = false;
            if (this._state === HubState.MEDIA && !this.menu.isOpen) {
                this._scheduleCollapse(900);
            }
            return Clutter.EVENT_PROPAGATE;
        });

        this.menu.connect('open-state-changed', (_m, isOpen) => {
            if (isOpen) {
                this._syncPopoverMenu();
                this._transitionTo(HubState.POPOVER, PRIORITY.INTERACTIVE);
            } else {
                this._returnToRestingState();
            }
        });

        this._media.connectObject(
            'changed', () => this._onMediaChanged(),
            'position-updated', (_m, ratio) => this._updateMediaProgress(ratio),
            this
        );

        global.workspace_manager.connectObject(
            'active-workspace-changed', () => {
                if (!this._settings.get_boolean('enable-dynamic-hub'))
                    return;
                const idx = global.workspace_manager.get_active_workspace_index() + 1;
                const total = global.workspace_manager.n_workspaces;
                this.pushEvent({
                    type: 'workspace',
                    priority: PRIORITY.WORKSPACE,
                    title: `Workspace ${idx} / ${total}`,
                    subtitle: 'Switched desktop',
                    iconName: 'view-paged-symbolic',
                    durationMs: 1400,
                });
            },
            this
        );

        this._settings.connectObject(
            'changed::enable-dynamic-hub', () => this._returnToRestingState(),
            'changed::compact-mode', () => this._returnToRestingState(),
            'changed::accent-color', () => this._applyAccent(),
            this
        );

        this._hookOsdManager();
        this._showView(this._idleBox);
        this._applyAccent();
    }

    /* ──────────────── SUBVIEWS ──────────────── */

    _buildIdleView() {
        this._idleBox = new St.BoxLayout({
            style_class: 'dynamic-hub-view dynamic-hub-idle',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._clockLabel = new St.Label({
            text: '--:--',
            style_class: 'dynamic-hub-clock',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._idleBox.add_child(this._clockLabel);
        this._capsule.add_child(this._idleBox);
    }

    _buildCompactMediaView() {
        this._compactBox = new St.BoxLayout({
            style_class: 'dynamic-hub-view dynamic-hub-compact',
            y_align: Clutter.ActorAlign.CENTER,
            visible: false,
        });
        this._compactIcon = new St.Icon({
            icon_name: 'audio-x-generic-symbolic',
            style_class: 'dynamic-icon dynamic-accent-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._compactTitle = new St.Label({
            text: '',
            style_class: 'dynamic-hub-compact-title',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._compactTitle.clutter_text.ellipsize = Pango.EllipsizeMode.END;
        this._compactClock = new St.Label({
            text: '',
            style_class: 'dynamic-hub-compact-clock',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._compactBox.add_child(this._compactIcon);
        this._compactBox.add_child(this._compactTitle);
        this._compactBox.add_child(this._compactClock);
        this._capsule.add_child(this._compactBox);
    }

    _buildExpandedHudView() {
        this._hudBox = new St.BoxLayout({
            style_class: 'dynamic-hub-view dynamic-hub-expanded',
            y_align: Clutter.ActorAlign.CENTER,
            visible: false,
        });
        this._hudIcon = new St.Icon({
            icon_name: 'audio-volume-medium-symbolic',
            style_class: 'dynamic-icon dynamic-accent-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        const mid = new St.BoxLayout({
            orientation: Clutter.Orientation.VERTICAL,
            y_align: Clutter.ActorAlign.CENTER,
            style_class: 'dynamic-hud-text-col',
        });
        this._hudTitle = new St.Label({
            text: '',
            style_class: 'dynamic-hud-title',
        });
        this._hudSubtitle = new St.Label({
            text: '',
            style_class: 'dynamic-hud-subtitle',
        });
        mid.add_child(this._hudTitle);
        mid.add_child(this._hudSubtitle);

        this._hudBarTrack = new St.Widget({
            style_class: 'dynamic-hud-bar-track',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._hudBarFill = new St.Widget({
            style_class: 'dynamic-hud-bar-fill',
            width: 0,
        });
        this._hudBarTrack.add_child(this._hudBarFill);

        this._hudValue = new St.Label({
            text: '',
            style_class: 'dynamic-hud-value',
            y_align: Clutter.ActorAlign.CENTER,
        });

        this._hudBox.add_child(this._hudIcon);
        this._hudBox.add_child(mid);
        this._hudBox.add_child(this._hudBarTrack);
        this._hudBox.add_child(this._hudValue);
        this._capsule.add_child(this._hudBox);
    }

    _buildNotificationView() {
        this._notifBox = new St.BoxLayout({
            style_class: 'dynamic-hub-view dynamic-hub-notification',
            y_align: Clutter.ActorAlign.CENTER,
            visible: false,
        });
        this._notifIcon = new St.Icon({
            icon_name: 'preferences-system-notifications-symbolic',
            style_class: 'dynamic-notif-icon',
            y_align: Clutter.ActorAlign.CENTER,
        });
        const textCol = new St.BoxLayout({
            orientation: Clutter.Orientation.VERTICAL,
            y_align: Clutter.ActorAlign.CENTER,
            style_class: 'dynamic-notif-text-col',
        });
        this._notifTitle = new St.Label({
            text: '',
            style_class: 'dynamic-hud-title',
        });
        this._notifTitle.clutter_text.ellipsize = Pango.EllipsizeMode.END;
        this._notifBody = new St.Label({
            text: '',
            style_class: 'dynamic-hud-subtitle',
        });
        this._notifBody.clutter_text.ellipsize = Pango.EllipsizeMode.END;
        textCol.add_child(this._notifTitle);
        textCol.add_child(this._notifBody);

        const openBtn = new St.Button({
            style_class: 'dynamic-hub-mini-btn',
            y_align: Clutter.ActorAlign.CENTER,
            child: new St.Icon({icon_name: 'go-next-symbolic', style_class: 'dynamic-icon-sm'}),
        });
        openBtn.connect('clicked', () => {
            this._activeNotif?.activate?.();
            this._returnToRestingState();
        });

        const closeBtn = new St.Button({
            style_class: 'dynamic-hub-mini-btn',
            y_align: Clutter.ActorAlign.CENTER,
            child: new St.Icon({icon_name: 'window-close-symbolic', style_class: 'dynamic-icon-sm'}),
        });
        closeBtn.connect('clicked', () => {
            this._activeNotif?.dismiss?.();
            this._returnToRestingState();
        });

        this._notifBox.add_child(this._notifIcon);
        this._notifBox.add_child(textCol);
        this._notifBox.add_child(openBtn);
        this._notifBox.add_child(closeBtn);
        this._capsule.add_child(this._notifBox);
    }

    _buildMediaExpandedView() {
        this._mediaBox = new St.BoxLayout({
            style_class: 'dynamic-hub-view dynamic-hub-media',
            y_align: Clutter.ActorAlign.CENTER,
            visible: false,
        });
        this._mediaArtIcon = new St.Icon({
            icon_name: 'audio-x-generic-symbolic',
            style_class: 'dynamic-media-art',
            y_align: Clutter.ActorAlign.CENTER,
        });
        const infoCol = new St.BoxLayout({
            orientation: Clutter.Orientation.VERTICAL,
            y_align: Clutter.ActorAlign.CENTER,
            style_class: 'dynamic-media-info-col',
        });
        this._mediaTitle = new St.Label({
            text: 'No Media',
            style_class: 'dynamic-hud-title',
        });
        this._mediaTitle.clutter_text.ellipsize = Pango.EllipsizeMode.END;
        this._mediaArtist = new St.Label({
            text: '',
            style_class: 'dynamic-hud-subtitle',
        });
        this._mediaArtist.clutter_text.ellipsize = Pango.EllipsizeMode.END;

        this._mediaProgressTrack = new St.Widget({
            style_class: 'dynamic-media-progress-track',
        });
        this._mediaProgressFill = new St.Widget({
            style_class: 'dynamic-media-progress-fill',
            width: 0,
        });
        this._mediaProgressTrack.add_child(this._mediaProgressFill);

        infoCol.add_child(this._mediaTitle);
        infoCol.add_child(this._mediaArtist);
        infoCol.add_child(this._mediaProgressTrack);

        const prevBtn = new St.Button({
            style_class: 'dynamic-hub-mini-btn',
            y_align: Clutter.ActorAlign.CENTER,
            child: new St.Icon({icon_name: 'media-skip-backward-symbolic', style_class: 'dynamic-icon-sm'}),
        });
        prevBtn.connect('clicked', () => this._media.previous());

        this._playPauseIcon = new St.Icon({
            icon_name: 'media-playback-pause-symbolic',
            style_class: 'dynamic-icon-sm',
        });
        const playBtn = new St.Button({
            style_class: 'dynamic-hub-mini-btn dynamic-media-play-btn',
            y_align: Clutter.ActorAlign.CENTER,
            child: this._playPauseIcon,
        });
        playBtn.connect('clicked', () => this._media.playPause());

        const nextBtn = new St.Button({
            style_class: 'dynamic-hub-mini-btn',
            y_align: Clutter.ActorAlign.CENTER,
            child: new St.Icon({icon_name: 'media-skip-forward-symbolic', style_class: 'dynamic-icon-sm'}),
        });
        nextBtn.connect('clicked', () => this._media.next());

        this._mediaBox.add_child(this._mediaArtIcon);
        this._mediaBox.add_child(infoCol);
        this._mediaBox.add_child(prevBtn);
        this._mediaBox.add_child(playBtn);
        this._mediaBox.add_child(nextBtn);
        this._capsule.add_child(this._mediaBox);
    }

    _buildPopoverMenu() {
        this.menu.box.add_style_class_name('dynamic-popover-menu');
        this._popTitle = new PopupMenu.PopupMenuItem('Adaptive Dynamic Hub', {
            reactive: false,
            style_class: 'dynamic-popover-header',
        });
        this._popMediaItem = new PopupMenu.PopupMenuItem('Media: Idle', {
            reactive: false,
            style_class: 'dynamic-popover-subitem',
        });
        this._popMediaToggle = new PopupMenu.PopupMenuItem('Play / Pause');
        this._popMediaToggle.connect('activate', () => this._media.playPause());
        this._popRaiseMedia = new PopupMenu.PopupMenuItem('Open Media App');
        this._popRaiseMedia.connect('activate', () => {
            this.menu.close();
            this._media.raise();
        });

        const openCalItem = new PopupMenu.PopupMenuItem('Open Calendar & Notifications');
        openCalItem.connect('activate', () => {
            this.menu.close();
            Main.panel.toggleCalendar();
        });

        this.menu.addMenuItem(this._popTitle);
        this.menu.addMenuItem(this._popMediaItem);
        this.menu.addMenuItem(this._popMediaToggle);
        this.menu.addMenuItem(this._popRaiseMedia);
        this.menu.addMenuItem(new PopupMenu.PopupSeparatorMenuItem());
        this.menu.addMenuItem(openCalItem);
    }

    _syncPopoverMenu() {
        this._popTitle.label.text = `Adaptive Dynamic Hub · ${this._clockLabel.text}`;
        const p = this._media.activePlayer;
        if (p) {
            this._popMediaItem.label.text = `${p.status}: ${p.title}${p.artist ? ` — ${p.artist}` : ''}`;
            this._popMediaToggle.visible = true;
            this._popRaiseMedia.visible = true;
        } else {
            this._popMediaItem.label.text = 'Media: Nothing playing';
            this._popMediaToggle.visible = false;
            this._popRaiseMedia.visible = false;
        }
    }

    /* ──────────────── OSD HOOK ──────────────── */

    _hookOsdManager() {
        const mgr = Main.osdWindowManager;
        if (!mgr || this._origOsdShow)
            return;

        this._origOsdShow = mgr.show;
        this._origOsdShowAll = mgr.showAll;
        const self = this;

        const handleOsd = (icon, label, levelVal, maxVal) => {
            const iconName = icon?.names?.[0] ?? icon?.to_string?.() ?? 'preferences-system-symbolic';
            const isBrightness = iconName.includes('brightness');
            const isVolume = iconName.includes('volume') || iconName.includes('headphones');
            const title = label || (isBrightness ? 'Brightness' : isVolume ? 'Volume' : 'System Level');

            self.pushEvent({
                type: isBrightness ? 'brightness' : isVolume ? 'volume' : 'osd',
                priority: PRIORITY.HARDWARE,
                title,
                subtitle: '',
                gicon: icon,
                iconName,
                level: levelVal != null ? Math.max(0, Math.min(1, levelVal / maxVal)) : null,
                durationMs: 2200,
            });
        };

        mgr.show = function (icon, label, levels) {
            const shouldIntercept =
                self._settings.get_boolean('enable-dynamic-hub') &&
                self._settings.get_boolean('intercept-osd');

            if (!shouldIntercept)
                return self._origOsdShow.call(this, icon, label, levels);

            let levelVal = null;
            let maxVal = 1.0;
            if (levels && typeof levels === 'object') {
                const entry = levels[0] ?? Object.values(levels).find(Boolean);
                if (entry) {
                    levelVal = entry.level;
                    maxVal = entry.maxLevel > 0 ? entry.maxLevel : 1.0;
                }
            }
            handleOsd(icon, label, levelVal, maxVal);
        };

        mgr.showAll = function (icon, label, level, maxLevel = 1) {
            const shouldIntercept =
                self._settings.get_boolean('enable-dynamic-hub') &&
                self._settings.get_boolean('intercept-osd');

            if (!shouldIntercept)
                return self._origOsdShowAll.call(this, icon, label, level, maxLevel);

            handleOsd(icon, label, level, maxLevel > 0 ? maxLevel : 1);
        };
    }

    /* ──────────────── STATE MACHINE & EVENT QUEUE ──────────────── */

    pushEvent(evt) {
        if (this._destroyed || !this._settings.get_boolean('enable-dynamic-hub'))
            return;

        // Coalesce repeated hardware events of the same type in place (zero flicker)
        if (this._state === HubState.EXPANDED && this._activeEventType === evt.type) {
            this._applyExpandedEvent(evt);
            this._scheduleCollapse(evt.durationMs ?? 2400);
            return;
        }

        if (evt.priority < this._currentPriority && this._state !== HubState.IDLE && this._state !== HubState.COMPACT) {
            this._eventQueue.push(evt);
            return;
        }

        this._dispatchEvent(evt);
    }

    pushNotification(notifData) {
        if (this._destroyed || !this._settings.get_boolean('enable-dynamic-hub'))
            return;

        this._activeNotif = notifData;
        const durationMs = this._settings.get_int('notification-duration');
        this._dispatchEvent({
            type: 'notification',
            priority: PRIORITY.NOTIFICATION,
            notifData,
            durationMs,
        });
    }

    _dispatchEvent(evt) {
        this._activeEventType = evt.type;
        if (evt.type === 'notification') {
            if (evt.notifData.gicon) {
                this._notifIcon.icon_name = null;
                this._notifIcon.gicon = evt.notifData.gicon;
            } else {
                this._notifIcon.gicon = null;
                this._notifIcon.icon_name = 'preferences-system-notifications-symbolic';
            }
            this._notifTitle.text = evt.notifData.title || evt.notifData.sourceTitle;
            this._notifBody.text = evt.notifData.body || evt.notifData.sourceTitle;
            this._notifBody.visible = Boolean(this._notifBody.text);
            this._transitionTo(HubState.NOTIFICATION, PRIORITY.NOTIFICATION);
            this._scheduleCollapse(evt.durationMs ?? 4500);
            return;
        }

        this._applyExpandedEvent(evt);
        this._transitionTo(HubState.EXPANDED, evt.priority ?? PRIORITY.HARDWARE);
        this._scheduleCollapse(evt.durationMs ?? 2400);
    }

    _applyExpandedEvent(evt) {
        if (evt.gicon) {
            this._hudIcon.icon_name = null;
            this._hudIcon.gicon = evt.gicon;
        } else {
            this._hudIcon.gicon = null;
            this._hudIcon.icon_name = evt.iconName || 'dialog-information-symbolic';
        }

        this._hudTitle.text = evt.title || '';
        this._hudSubtitle.text = evt.subtitle || '';
        this._hudSubtitle.visible = Boolean(evt.subtitle);

        if (typeof evt.level === 'number') {
            const pct = Math.round(evt.level * 100);
            this._hudBarTrack.visible = true;
            this._hudValue.visible = true;
            this._hudValue.text = `${pct}%`;
            const targetW = Math.round(92 * Math.max(0, Math.min(1, evt.level)));
            this._anim.ease(this._hudBarFill, {
                width: targetW,
                duration: TIMINGS.PROGRESS,
                mode: Clutter.AnimationMode.EASE_OUT_QUAD,
            });
        } else {
            this._hudBarTrack.visible = false;
            this._hudValue.visible = false;
        }
    }

    _transitionTo(nextState, priority) {
        if (this._destroyed)
            return;

        this._clearCollapseTimer();
        this._state = nextState;
        this._currentPriority = priority;
        this._media.setPositionPollingEnabled(nextState === HubState.MEDIA);

        let targetView = this._idleBox;
        let duration = TIMINGS.COLLAPSE;

        switch (nextState) {
        case HubState.COMPACT:
            targetView = this._compactBox;
            duration = TIMINGS.EXPAND;
            break;
        case HubState.EXPANDED:
            targetView = this._hudBox;
            duration = TIMINGS.EXPAND;
            break;
        case HubState.NOTIFICATION:
            targetView = this._notifBox;
            duration = TIMINGS.NOTIFICATION;
            break;
        case HubState.MEDIA:
            targetView = this._mediaBox;
            duration = TIMINGS.EXPAND;
            break;
        case HubState.POPOVER:
            targetView = this._media.hasActiveMedia ? this._compactBox : this._idleBox;
            duration = TIMINGS.POPOVER;
            break;
        case HubState.IDLE:
        default:
            targetView = this._idleBox;
            duration = TIMINGS.COLLAPSE;
            break;
        }

        this._showView(targetView, duration);
    }

    _showView(view, duration = TIMINGS.EXPAND) {
        for (const child of [this._idleBox, this._compactBox, this._hudBox, this._notifBox, this._mediaBox]) {
            if (child === view) {
                if (!child.visible) {
                    child.show();
                    child.opacity = 0;
                    this._anim.ease(child, {
                        opacity: 255,
                        duration,
                        mode: Clutter.AnimationMode.EASE_OUT_QUAD,
                    });
                } else {
                    child.opacity = 255;
                }
            } else {
                child.remove_all_transitions();
                child.hide();
            }
        }

        this._capsule.remove_style_class_name('is-expanded');
        this._capsule.remove_style_class_name('is-compact');
        if (this._settings.get_boolean('compact-mode'))
            this._capsule.add_style_class_name('is-compact-mode');
        else
            this._capsule.remove_style_class_name('is-compact-mode');

        if (this._state === HubState.EXPANDED || this._state === HubState.NOTIFICATION || this._state === HubState.MEDIA)
            this._capsule.add_style_class_name('is-expanded');
        else if (this._state === HubState.COMPACT)
            this._capsule.add_style_class_name('is-compact');
    }

    _scheduleCollapse(ms) {
        this._clearCollapseTimer();
        this._collapseTimerId = GLib.timeout_add_once(GLib.PRIORITY_DEFAULT, ms, () => {
            this._collapseTimerId = 0;
            if (this._destroyed)
                return;
            if (this._eventQueue.length > 0) {
                const nextEvt = this._eventQueue.shift();
                this._dispatchEvent(nextEvt);
            } else {
                this._returnToRestingState();
            }
        });
        GLib.Source.set_name_by_id(this._collapseTimerId, '[dynamic-desktop-ui] hub-collapse');
    }

    _clearCollapseTimer() {
        if (this._collapseTimerId) {
            GLib.source_remove(this._collapseTimerId);
            this._collapseTimerId = 0;
        }
    }

    _returnToRestingState() {
        this._activeEventType = null;
        this._activeNotif = null;

        if (!this._settings.get_boolean('enable-dynamic-hub')) {
            this._transitionTo(HubState.IDLE, PRIORITY.IDLE);
            return;
        }

        if (this._media.hasActiveMedia) {
            this._syncMediaWidgets();
            if (this._hovered)
                this._transitionTo(HubState.MEDIA, PRIORITY.INTERACTIVE);
            else
                this._transitionTo(HubState.COMPACT, PRIORITY.COMPACT);
        } else {
            this._transitionTo(HubState.IDLE, PRIORITY.IDLE);
        }
    }

    _onMediaChanged() {
        this._syncMediaWidgets();
        if (this._state === HubState.IDLE || this._state === HubState.COMPACT || this._state === HubState.MEDIA)
            this._returnToRestingState();
    }

    _syncMediaWidgets() {
        const player = this._media.activePlayer;
        if (!player)
            return;

        this._compactTitle.text = player.title;
        this._compactClock.text = this._clockLabel.text;
        this._mediaTitle.text = player.title;
        this._mediaArtist.text = player.artist || player.identity || '';
        this._playPauseIcon.icon_name = player.status === 'Playing'
            ? 'media-playback-pause-symbolic'
            : 'media-playback-start-symbolic';

        if (player.artUrl && player.artUrl.startsWith('file://')) {
            try {
                const file = Gio.File.new_for_uri(player.artUrl);
                const fileIcon = new Gio.FileIcon({file});
                this._mediaArtIcon.icon_name = null;
                this._compactIcon.icon_name = null;
                this._mediaArtIcon.gicon = fileIcon;
                this._compactIcon.gicon = fileIcon;
            } catch {
                this._mediaArtIcon.gicon = null;
                this._compactIcon.gicon = null;
                this._mediaArtIcon.icon_name = 'audio-x-generic-symbolic';
                this._compactIcon.icon_name = 'audio-x-generic-symbolic';
            }
        } else if (player.app?.get_icon()) {
            const appIcon = player.app.get_icon();
            this._mediaArtIcon.icon_name = null;
            this._compactIcon.icon_name = null;
            this._mediaArtIcon.gicon = appIcon;
            this._compactIcon.gicon = appIcon;
        } else {
            this._mediaArtIcon.gicon = null;
            this._compactIcon.gicon = null;
            this._mediaArtIcon.icon_name = 'audio-x-generic-symbolic';
            this._compactIcon.icon_name = 'audio-x-generic-symbolic';
        }
    }

    _updateMediaProgress(ratio) {
        const trackW = Math.max(100, this._mediaProgressTrack.width || 140);
        const fillW = Math.round(trackW * Math.max(0, Math.min(1, ratio)));
        this._anim.ease(this._mediaProgressFill, {
            width: fillW,
            duration: 200,
            mode: Clutter.AnimationMode.LINEAR,
        });
    }

    _updateClockText() {
        const text = this._clock.clock || '';
        this._clockLabel.text = text;
        this._compactClock.text = text;
    }

    applyStyle({accentColor, height, radius, bgCss, borderCss, shadowCss}) {
        this._accentColor = accentColor;
        const shadow = shadowCss ? ` box-shadow: ${shadowCss};` : '';
        this._capsule.set_style(
            `min-height: ${height}px; border-radius: ${radius}px; background-color: ${bgCss}; border: 1px solid ${borderCss};${shadow}`
        );
        this._applyAccent();
    }

    _applyAccent() {
        const hex = this._settings.get_string('accent-color') || this._accentColor;
        this._hudBarFill.set_style(`background-color: ${hex};`);
        this._mediaProgressFill.set_style(`background-color: ${hex};`);
        this._hudValue.set_style(`color: ${hex};`);
        this._hudIcon.set_style(`color: ${hex};`);
        this._compactIcon.set_style(`color: ${hex};`);
        this._popTitle.label.set_style(`color: ${hex};`);
    }

    _onDestroy() {
        this._destroyed = true;
        this._clearCollapseTimer();
        this._eventQueue = [];

        if (Main.osdWindowManager) {
            if (this._origOsdShow) {
                Main.osdWindowManager.show = this._origOsdShow;
                this._origOsdShow = null;
            }
            if (this._origOsdShowAll) {
                Main.osdWindowManager.showAll = this._origOsdShowAll;
                this._origOsdShowAll = null;
            }
        }

        this._clock?.disconnectObject(this);
        this._media?.disconnectObject(this);
        global.workspace_manager.disconnectObject(this);
        this._settings?.disconnectObject(this);
        this._clock = null;
        super._onDestroy();
    }
});
