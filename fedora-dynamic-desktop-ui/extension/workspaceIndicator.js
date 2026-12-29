import Clutter from 'gi://Clutter';
import GObject from 'gi://GObject';
import Graphene from 'gi://Graphene';
import Shell from 'gi://Shell';
import St from 'gi://St';

import * as Main from 'resource:///org/gnome/shell/ui/main.js';
import * as PanelMenu from 'resource:///org/gnome/shell/ui/panelMenu.js';

import {TIMINGS} from './animationEngine.js';

/**
 * Left Island: Floating capsule displaying animated workspace pills,
 * active app icons per workspace, click-to-switch, overview button, and scroll switching.
 */
export const WorkspaceIndicator = GObject.registerClass(
class WorkspaceIndicator extends PanelMenu.Button {
    _init(settings, animEngine) {
        super._init(0.0, 'Dynamic Workspaces', true);

        this._settings = settings;
        this._anim = animEngine;
        this._windowTracker = Shell.WindowTracker.get_default();
        this._hoverCleanup = [];
        this._pillMap = new Map();
        this._accentColor = '#89B4FA';

        this.add_style_class_name('dynamic-workspace-button');

        this._rootBox = new St.BoxLayout({
            style_class: 'dynamic-island-inner dynamic-left-inner',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this.add_child(this._rootBox);

        // Overview trigger button
        this._overviewBtn = new St.Button({
            style_class: 'dynamic-overview-btn',
            can_focus: true,
            y_align: Clutter.ActorAlign.CENTER,
            accessible_name: 'Toggle Overview',
            child: new St.Icon({
                icon_name: 'view-grid-symbolic',
                style_class: 'dynamic-icon',
            }),
        });
        this._overviewBtn.connect('clicked', () => {
            if (Main.overview.shouldToggleByCornerOrButton())
                Main.overview.toggle();
        });
        this._hoverCleanup.push(...this._anim.attachHoverEffect(this._overviewBtn, 1.0, 1.08));
        this._rootBox.add_child(this._overviewBtn);

        this._wsBox = new St.BoxLayout({
            style_class: 'dynamic-ws-list',
            y_align: Clutter.ActorAlign.CENTER,
        });
        this._rootBox.add_child(this._wsBox);

        // Scroll support across the Left Island
        const scrollController = new Clutter.ScrollController({
            flags: Clutter.ScrollControllerFlags.SCROLL_VERTICAL |
                Clutter.ScrollControllerFlags.PHYSICAL_DIRECTION,
        });
        scrollController.connect('scroll', (_ctrl, _sprite, _source, _dx, dy) => {
            const wsManager = global.workspace_manager;
            const current = wsManager.get_active_workspace_index();
            const count = wsManager.n_workspaces;
            if (count <= 1 || Math.abs(dy) < 0.05)
                return Clutter.EVENT_PROPAGATE;
            const nextIdx = Math.max(0, Math.min(count - 1, current + (dy > 0 ? 1 : -1)));
            if (nextIdx !== current) {
                wsManager.get_workspace_by_index(nextIdx)?.activate(global.get_current_time());
            }
            return Clutter.EVENT_STOP;
        });
        this.add_action(scrollController);

        const wsManager = global.workspace_manager;
        wsManager.connectObject(
            'notify::n-workspaces', () => this._rebuildWorkspaces(),
            'active-workspace-changed', () => this._syncActiveState(),
            'workspace-added', () => this._rebuildWorkspaces(),
            'workspace-removed', () => this._rebuildWorkspaces(),
            this
        );

        global.display.connectObject(
            'window-created', () => this._syncAppIcons(),
            this
        );
        this._windowTracker.connectObject(
            'tracked-windows-changed', () => this._syncAppIcons(),
            this
        );
        Main.overview.connectObject(
            'showing', () => this._overviewBtn.add_style_pseudo_class('checked'),
            'hiding', () => this._overviewBtn.remove_style_pseudo_class('checked'),
            this
        );
        this._settings.connectObject(
            'changed::show-workspace-app-icons', () => this._rebuildWorkspaces(),
            this
        );

        this._rebuildWorkspaces();
    }

    _rebuildWorkspaces() {
        this._wsBox.destroy_all_children();
        this._pillMap.clear();

        const wsManager = global.workspace_manager;
        const count = wsManager.n_workspaces;

        for (let i = 0; i < count; i++) {
            const ws = wsManager.get_workspace_by_index(i);
            const btn = new St.Button({
                style_class: 'dynamic-ws-item',
                can_focus: true,
                y_align: Clutter.ActorAlign.CENTER,
                pivot_point: new Graphene.Point({x: 0.5, y: 0.5}),
            });

            const content = new St.BoxLayout({
                style_class: 'dynamic-ws-item-box',
                y_align: Clutter.ActorAlign.CENTER,
            });
            const dot = new St.Widget({
                style_class: 'dynamic-ws-dot',
                y_align: Clutter.ActorAlign.CENTER,
                pivot_point: new Graphene.Point({x: 0.5, y: 0.5}),
            });
            const iconsBox = new St.BoxLayout({
                style_class: 'dynamic-ws-apps',
                y_align: Clutter.ActorAlign.CENTER,
            });

            content.add_child(dot);
            content.add_child(iconsBox);
            btn.set_child(content);

            const wsIndex = i;
            btn.connect('clicked', () => {
                global.workspace_manager.get_workspace_by_index(wsIndex)
                    ?.activate(global.get_current_time());
            });

            this._wsBox.add_child(btn);
            this._pillMap.set(ws, {btn, dot, iconsBox, index: i});
        }

        this._syncActiveState();
        this._syncAppIcons();
    }

    _syncActiveState() {
        const activeIdx = global.workspace_manager.get_active_workspace_index();

        for (const {btn, dot, index} of this._pillMap.values()) {
            const isActive = index === activeIdx;
            if (isActive) {
                btn.add_style_pseudo_class('active');
                dot.add_style_class_name('active');
                dot.set_style(`background-color: ${this._accentColor};`);
                this._anim.ease(dot, {
                    width: 26,
                    opacity: 255,
                    duration: TIMINGS.WORKSPACE,
                    mode: Clutter.AnimationMode.EASE_OUT_CUBIC,
                });
            } else {
                btn.remove_style_pseudo_class('active');
                dot.remove_style_class_name('active');
                dot.set_style(null);
                this._anim.ease(dot, {
                    width: 8,
                    opacity: 155,
                    duration: TIMINGS.WORKSPACE,
                    mode: Clutter.AnimationMode.EASE_OUT_CUBIC,
                });
            }
        }
    }

    _syncAppIcons() {
        const showApps = this._settings.get_boolean('show-workspace-app-icons');
        for (const [ws, entry] of this._pillMap.entries()) {
            entry.iconsBox.destroy_all_children();
            if (!showApps || !ws) {
                entry.iconsBox.hide();
                continue;
            }

            const seenApps = new Set();
            const windows = ws.list_windows().filter(w => !w.is_skip_taskbar());
            for (const win of windows) {
                const app = this._windowTracker.get_window_app(win);
                if (!app)
                    continue;
                const appId = app.get_id();
                if (seenApps.has(appId))
                    continue;
                seenApps.add(appId);

                const icon = app.create_icon_texture(14);
                icon.add_style_class_name('dynamic-ws-app-icon');
                entry.iconsBox.add_child(icon);

                if (seenApps.size >= 3)
                    break;
            }
            entry.iconsBox.visible = seenApps.size > 0;
        }
    }

    applyAccentColor(accentHex) {
        this._accentColor = accentHex;
        for (const {dot} of this._pillMap.values()) {
            if (dot.has_style_class_name('active'))
                dot.set_style(`background-color: ${accentHex};`);
            else
                dot.set_style(null);
        }
    }

    _onDestroy() {
        global.workspace_manager.disconnectObject(this);
        global.display.disconnectObject(this);
        this._windowTracker?.disconnectObject(this);
        Main.overview.disconnectObject(this);
        this._settings?.disconnectObject(this);
        this._pillMap.clear();
        this._hoverCleanup = [];
        super._onDestroy();
    }
});
