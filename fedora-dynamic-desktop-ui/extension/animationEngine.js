import Clutter from 'gi://Clutter';
import Gio from 'gi://Gio';
import St from 'gi://St';

export const TIMINGS = Object.freeze({
    HOVER: 120,
    EXPAND: 240,
    COLLAPSE: 210,
    NOTIFICATION: 250,
    POPOVER: 180,
    WORKSPACE: 200,
    PROGRESS: 180,
});

/**
 * Centralized animation coordinator honoring OS reduced-motion preferences
 * and extension animation speed multipliers.
 */
export class AnimationEngine {
    constructor(settings) {
        this._settings = settings;
        this._interfaceSettings = new Gio.Settings({
            schema_id: 'org.gnome.desktop.interface',
        });
        this._stSettings = St.Settings.get();
    }

    get animationsEnabled() {
        const respectReduced = this._settings.get_boolean('respect-reduced-motion');
        if (!respectReduced)
            return true;

        const osAnimations = this._interfaceSettings.get_boolean('enable-animations');
        const stAnimations = this._stSettings?.enable_animations ?? true;
        return osAnimations && stAnimations;
    }

    get speedFactor() {
        return Math.max(0.5, Math.min(2.0, this._settings.get_double('animation-speed')));
    }

    duration(baseMs) {
        if (!this.animationsEnabled)
            return 0;
        return Math.max(16, Math.round(baseMs / this.speedFactor));
    }

    ease(actor, params) {
        if (!actor)
            return;

        const {
            duration = TIMINGS.EXPAND,
            mode = Clutter.AnimationMode.EASE_OUT_CUBIC,
            onComplete = null,
            ...props
        } = params;

        const finalDuration = this.duration(duration);
        actor.remove_all_transitions();

        if (finalDuration <= 0) {
            for (const [key, value] of Object.entries(props)) {
                if (key in actor)
                    actor[key] = value;
            }
            if (onComplete)
                onComplete();
            return;
        }

        actor.ease({
            ...props,
            duration: finalDuration,
            mode,
            onComplete: () => {
                if (onComplete)
                    onComplete();
            },
        });
    }

    easeProperty(actor, propertyName, targetValue, duration = TIMINGS.PROGRESS) {
        if (!actor)
            return;

        const finalDuration = this.duration(duration);
        if (finalDuration <= 0) {
            actor[propertyName] = targetValue;
            return;
        }

        actor.ease_property(propertyName, targetValue, {
            duration: finalDuration,
            mode: Clutter.AnimationMode.EASE_OUT_QUAD,
        });
    }

    fadeIn(actor, duration = TIMINGS.EXPAND) {
        if (!actor)
            return;
        actor.show();
        actor.opacity = 0;
        this.ease(actor, {
            opacity: 255,
            duration,
            mode: Clutter.AnimationMode.EASE_OUT_QUAD,
        });
    }

    fadeOut(actor, duration = TIMINGS.COLLAPSE, hideOnDone = true) {
        if (!actor)
            return;
        this.ease(actor, {
            opacity: 0,
            duration,
            mode: Clutter.AnimationMode.EASE_OUT_QUAD,
            onComplete: () => {
                if (hideOnDone && actor)
                    actor.hide();
            },
        });
    }

    attachHoverEffect(actor, normalScale = 1.0, hoverScale = 1.03) {
        if (!actor)
            return [];

        const enterId = actor.connect('enter-event', () => {
            if (!actor.reactive)
                return Clutter.EVENT_PROPAGATE;
            actor.add_style_pseudo_class('hover');
            this.ease(actor, {
                scale_x: hoverScale,
                scale_y: hoverScale,
                duration: TIMINGS.HOVER,
                mode: Clutter.AnimationMode.EASE_OUT_QUAD,
            });
            return Clutter.EVENT_PROPAGATE;
        });

        const leaveId = actor.connect('leave-event', () => {
            actor.remove_style_pseudo_class('hover');
            this.ease(actor, {
                scale_x: normalScale,
                scale_y: normalScale,
                duration: TIMINGS.HOVER,
                mode: Clutter.AnimationMode.EASE_OUT_QUAD,
            });
            return Clutter.EVENT_PROPAGATE;
        });

        return [enterId, leaveId];
    }

    destroy() {
        this._settings = null;
        this._interfaceSettings = null;
        this._stSettings = null;
    }
}
