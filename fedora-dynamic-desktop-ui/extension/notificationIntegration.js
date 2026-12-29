import * as Main from 'resource:///org/gnome/shell/ui/main.js';
import * as MessageTray from 'resource:///org/gnome/shell/ui/messageTray.js';

/**
 * Integrates GNOME Shell MessageTray notifications with the Dynamic Hub
 * without removing entries from GNOME's Notification Center / Calendar tray.
 */
export class NotificationIntegration {
    constructor(settings, onNotification) {
        this._settings = settings;
        this._onNotification = onNotification;
        this._origShowNotification = null;
        this._hooked = false;
    }

    enable() {
        const tray = Main.messageTray;
        if (!tray || this._hooked)
            return;

        this._origShowNotification = tray._showNotification;
        const self = this;

        tray._showNotification = function () {
            const shouldIntercept =
                self._settings.get_boolean('enable-dynamic-hub') &&
                self._settings.get_boolean('intercept-notifications');

            if (!shouldIntercept) {
                return self._origShowNotification.call(this);
            }

            const notification = this._notificationQueue.shift();
            if (!notification)
                return;

            // Keep notification intact in source history (Notification Center)
            // while acknowledging the stock banner popup.
            notification.acknowledged = true;
            try {
                notification.playSound();
            } catch {
                // Ignore sound errors if sound theme disabled
            }
            this.emit('queue-changed');

            const sourceTitle = notification.source?.title ?? 'Notification';
            const gicon = notification.gicon ?? notification.source?.icon ?? null;
            const urgency = notification.urgency ?? MessageTray.Urgency.NORMAL;

            self._onNotification({
                notification,
                sourceTitle,
                title: notification.title || sourceTitle,
                body: notification.body || '',
                gicon,
                urgency,
                activate: () => {
                    try {
                        notification.activate();
                    } catch (e) {
                        console.debug(`DynamicDesktopUI notification activate: ${e.message}`);
                    }
                },
                dismiss: () => {
                    try {
                        notification.destroy(MessageTray.NotificationDestroyedReason.DISMISSED);
                    } catch {
                        // Ignore already destroyed notification
                    }
                },
            });
        };

        this._hooked = true;
    }

    destroy() {
        if (this._hooked && Main.messageTray && this._origShowNotification) {
            Main.messageTray._showNotification = this._origShowNotification;
        }
        this._origShowNotification = null;
        this._hooked = false;
        this._onNotification = null;
        this._settings = null;
    }
}
