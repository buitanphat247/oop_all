import {Extension} from 'resource:///org/gnome/shell/extensions/extension.js';

import {AnimationEngine} from './animationEngine.js';
import {DynamicHubController} from './dynamicHubController.js';
import {FloatingPanelManager} from './floatingPanelManager.js';
import {MediaController} from './mediaController.js';
import {NotificationIntegration} from './notificationIntegration.js';
import {PowerIndicator} from './powerIndicator.js';
import {SystemMonitor} from './systemMonitor.js';
import {WorkspaceIndicator} from './workspaceIndicator.js';

/**
 * Main Extension Lifecycle Controller for Fedora GNOME Dynamic Desktop UI.
 * Cleanly initializes modular components on enable() and tears down all
 * hooks, D-Bus proxies, timers, and UI actors on disable().
 */
export default class DynamicDesktopUIExtension extends Extension {
    enable() {
        this._settings = this.getSettings();
        this._animEngine = new AnimationEngine(this._settings);
        this._mediaController = new MediaController();

        this._workspaceIndicator = new WorkspaceIndicator(this._settings, this._animEngine);
        this._hub = new DynamicHubController(this._settings, this._animEngine, this._mediaController);
        this._powerIndicator = new PowerIndicator(this._settings, this._animEngine);
        this._systemMonitor = new SystemMonitor(
            this._settings, this._animEngine, this._powerIndicator
        );

        this._notificationIntegration = new NotificationIntegration(
            this._settings,
            notif => this._hub?.pushNotification(notif)
        );
        this._notificationIntegration.enable();

        this._powerIndicator.connectObject(
            'power-event', (_p, title, iconName, level, isCharging) => {
                this._hub?.pushEvent({
                    type: 'power',
                    priority: 3,
                    title,
                    subtitle: isCharging ? 'Charging active' : 'Discharging',
                    iconName,
                    level,
                    durationMs: 2600,
                });
            },
            this
        );

        this._systemMonitor.connectObject(
            'system-event', (_s, title, subtitle, iconName) => {
                this._hub?.pushEvent({
                    type: title.toLowerCase().replace(/\s+/g, '-'),
                    priority: 3,
                    title,
                    subtitle,
                    iconName,
                    durationMs: 2400,
                });
            },
            this
        );

        this._panelManager = new FloatingPanelManager(this._settings, {
            workspaceIndicator: this._workspaceIndicator,
            hub: this._hub,
            systemMonitor: this._systemMonitor,
            powerIndicator: this._powerIndicator,
        });
        this._panelManager.enable();
    }

    disable() {
        this._powerIndicator?.disconnectObject(this);
        this._systemMonitor?.disconnectObject(this);

        this._panelManager?.destroy();
        this._panelManager = null;

        this._notificationIntegration?.destroy();
        this._notificationIntegration = null;

        this._systemMonitor?.destroy();
        this._systemMonitor = null;

        this._powerIndicator?.destroy();
        this._powerIndicator = null;

        this._hub?.destroy();
        this._hub = null;

        this._workspaceIndicator?.destroy();
        this._workspaceIndicator = null;

        this._mediaController?.destroy();
        this._mediaController = null;

        this._animEngine?.destroy();
        this._animEngine = null;

        this._settings = null;
    }
}
