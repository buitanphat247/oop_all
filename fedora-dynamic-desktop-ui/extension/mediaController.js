import Gio from 'gi://Gio';
import GLib from 'gi://GLib';
import GObject from 'gi://GObject';
import Shell from 'gi://Shell';

const MPRIS_PREFIX = 'org.mpris.MediaPlayer2.';

const DBUS_IFACE = `
<node>
  <interface name="org.freedesktop.DBus">
    <method name="ListNames">
      <arg type="as" direction="out"/>
    </method>
    <signal name="NameOwnerChanged">
      <arg type="s" direction="out"/>
      <arg type="s" direction="out"/>
      <arg type="s" direction="out"/>
    </signal>
  </interface>
</node>`;

const MPRIS_IFACE = `
<node>
  <interface name="org.mpris.MediaPlayer2">
    <method name="Raise"/>
    <property name="CanRaise" type="b" access="read"/>
    <property name="Identity" type="s" access="read"/>
    <property name="DesktopEntry" type="s" access="read"/>
  </interface>
</node>`;

const MPRIS_PLAYER_IFACE = `
<node>
  <interface name="org.mpris.MediaPlayer2.Player">
    <method name="PlayPause"/>
    <method name="Next"/>
    <method name="Previous"/>
    <signal name="Seeked">
      <arg type="x" name="Position"/>
    </signal>
    <property name="PlaybackStatus" type="s" access="read"/>
    <property name="Metadata" type="a{sv}" access="read"/>
    <property name="CanGoNext" type="b" access="read"/>
    <property name="CanGoPrevious" type="b" access="read"/>
    <property name="CanPlay" type="b" access="read"/>
    <property name="CanPause" type="b" access="read"/>
    <property name="Position" type="x" access="read"/>
  </interface>
</node>`;

const DBusProxy = Gio.DBusProxy.makeProxyWrapper(DBUS_IFACE);
const MprisRootProxy = Gio.DBusProxy.makeProxyWrapper(MPRIS_IFACE);
const MprisPlayerProxy = Gio.DBusProxy.makeProxyWrapper(MPRIS_PLAYER_IFACE);

/**
 * Event-driven MPRIS2 controller tracking media metadata, playback status,
 * controls, and on-demand playback progress.
 */
export const MediaController = GObject.registerClass({
    Signals: {
        'changed': {},
        'position-updated': {param_types: [GObject.TYPE_DOUBLE]},
    },
}, class MediaController extends GObject.Object {
    _init() {
        super._init();

        this._players = new Map();
        this._activeBusName = null;
        this._positionTimerId = 0;
        this._positionPollingEnabled = false;
        this._destroyed = false;

        this._dbusProxy = new DBusProxy(
            Gio.DBus.session,
            'org.freedesktop.DBus',
            '/org/freedesktop/DBus',
            this._onDBusReady.bind(this)
        );
    }

    _onDBusReady(proxy, error) {
        if (error || this._destroyed)
            return;

        this._dbusProxy.ListNamesAsync()
            .then(([names]) => {
                if (this._destroyed)
                    return;
                for (const name of names) {
                    if (name.startsWith(MPRIS_PREFIX))
                        this._addPlayer(name);
                }
            })
            .catch(e => console.debug(`DynamicDesktopUI MPRIS ListNames: ${e.message}`));

        this._nameChangedId = this._dbusProxy.connectSignal(
            'NameOwnerChanged',
            (_proxy, _sender, [name, oldOwner, newOwner]) => {
                if (!name.startsWith(MPRIS_PREFIX) || this._destroyed)
                    return;
                if (oldOwner)
                    this._removePlayer(name);
                if (newOwner)
                    this._addPlayer(name);
            }
        );
    }

    _addPlayer(busName) {
        if (this._players.has(busName) || this._destroyed)
            return;

        const record = {
            busName,
            rootProxy: null,
            playerProxy: null,
            identity: busName.slice(MPRIS_PREFIX.length),
            app: null,
            status: 'Stopped',
            title: '',
            artist: '',
            artUrl: '',
            lengthUs: 0,
            positionUs: 0,
            canPlay: false,
            canNext: false,
            canPrev: false,
        };
        this._players.set(busName, record);

        record.rootProxy = new MprisRootProxy(
            Gio.DBus.session,
            busName,
            '/org/mpris/MediaPlayer2',
            (proxy, err) => {
                if (err || this._destroyed || !this._players.has(busName))
                    return;
                if (proxy.DesktopEntry) {
                    record.app = Shell.AppSystem.get_default().lookup_app(
                        `${proxy.DesktopEntry}.desktop`
                    );
                }
                record.identity = record.app?.get_name() ?? proxy.Identity ?? record.identity;
                this._selectActiveAndEmit();
            }
        );

        record.playerProxy = new MprisPlayerProxy(
            Gio.DBus.session,
            busName,
            '/org/mpris/MediaPlayer2',
            (proxy, err) => {
                if (err || this._destroyed || !this._players.has(busName))
                    return;
                proxy.connectObject(
                    'g-properties-changed',
                    () => this._syncPlayerState(record),
                    this
                );
                proxy.connectSignal('Seeked', (_p, _s, [pos]) => {
                    record.positionUs = Number(pos) || 0;
                    this._emitPosition(record);
                });
                this._syncPlayerState(record);
            }
        );
    }

    _removePlayer(busName) {
        const record = this._players.get(busName);
        if (!record)
            return;

        record.rootProxy?.disconnectObject(this);
        record.playerProxy?.disconnectObject(this);
        this._players.delete(busName);

        if (this._activeBusName === busName)
            this._activeBusName = null;

        this._selectActiveAndEmit();
    }

    _syncPlayerState(record) {
        const p = record.playerProxy;
        if (!p || this._destroyed)
            return;

        const metadata = {};
        if (p.Metadata) {
            for (const key of Object.keys(p.Metadata))
                metadata[key] = p.Metadata[key]?.deepUnpack?.() ?? p.Metadata[key];
        }

        const rawTitle = metadata['xesam:title'];
        const rawArtists = metadata['xesam:artist'];
        const rawArt = metadata['mpris:artUrl'];
        const rawLength = metadata['mpris:length'];

        record.title = typeof rawTitle === 'string' && rawTitle.trim() ? rawTitle : '';
        record.artist = Array.isArray(rawArtists)
            ? rawArtists.filter(a => typeof a === 'string' && a.trim()).join(', ')
            : '';
        record.artUrl = typeof rawArt === 'string' ? rawArt : '';
        record.lengthUs = Number(rawLength) > 0 ? Number(rawLength) : 0;
        record.status = p.PlaybackStatus || 'Stopped';
        record.canPlay = Boolean(p.CanPlay) && record.title.length > 0;
        record.canNext = Boolean(p.CanGoNext);
        record.canPrev = Boolean(p.CanGoPrevious);
        record.positionUs = Number(p.Position) >= 0 ? Number(p.Position) : record.positionUs;

        this._selectActiveAndEmit();
    }

    _selectActiveAndEmit() {
        const available = [...this._players.values()].filter(r => r.canPlay || r.title);
        const playing = available.find(r => r.status === 'Playing');
        const paused = available.find(r => r.status === 'Paused');
        const chosen = playing || paused || available[0] || null;

        this._activeBusName = chosen ? chosen.busName : null;
        this._syncPositionTimer();
        this.emit('changed');
    }

    get activePlayer() {
        return this._activeBusName ? this._players.get(this._activeBusName) ?? null : null;
    }

    get hasActiveMedia() {
        const player = this.activePlayer;
        return Boolean(player && (player.status === 'Playing' || player.status === 'Paused'));
    }

    get isPlaying() {
        return this.activePlayer?.status === 'Playing';
    }

    setPositionPollingEnabled(enabled) {
        this._positionPollingEnabled = Boolean(enabled);
        this._syncPositionTimer();
    }

    _syncPositionTimer() {
        const shouldPoll = this._positionPollingEnabled && this.isPlaying && !this._destroyed;
        if (!shouldPoll) {
            if (this._positionTimerId) {
                GLib.source_remove(this._positionTimerId);
                this._positionTimerId = 0;
            }
            return;
        }

        if (this._positionTimerId)
            return;

        this._positionTimerId = GLib.timeout_add(GLib.PRIORITY_DEFAULT, 1000, () => {
            if (this._destroyed || !this.isPlaying) {
                this._positionTimerId = 0;
                return GLib.SOURCE_REMOVE;
            }
            this._refreshActivePosition();
            return GLib.SOURCE_CONTINUE;
        });
        GLib.Source.set_name_by_id(this._positionTimerId, '[dynamic-desktop-ui] mpris-position');
    }

    _refreshActivePosition() {
        const player = this.activePlayer;
        if (!player)
            return;

        Gio.DBus.session.call(
            player.busName,
            '/org/mpris/MediaPlayer2',
            'org.freedesktop.DBus.Properties',
            'Get',
            new GLib.Variant('(ss)', ['org.mpris.MediaPlayer2.Player', 'Position']),
            new GLib.VariantType('(v)'),
            Gio.DBusCallFlags.NONE,
            500,
            null,
            (conn, res) => {
                if (this._destroyed)
                    return;
                try {
                    const reply = conn.call_finish(res);
                    const [variant] = reply.deepUnpack();
                    player.positionUs = Number(variant.deepUnpack()) || 0;
                    this._emitPosition(player);
                } catch {
                    // Player might have closed or not expose Position dynamically
                }
            }
        );
    }

    _emitPosition(record) {
        if (!record || record.busName !== this._activeBusName)
            return;
        const ratio = record.lengthUs > 0
            ? Math.max(0, Math.min(1, record.positionUs / record.lengthUs))
            : 0;
        this.emit('position-updated', ratio);
    }

    playPause() {
        this.activePlayer?.playerProxy?.PlayPauseAsync().catch(
            e => console.debug(`DynamicDesktopUI MPRIS PlayPause: ${e.message}`)
        );
    }

    next() {
        this.activePlayer?.playerProxy?.NextAsync().catch(
            e => console.debug(`DynamicDesktopUI MPRIS Next: ${e.message}`)
        );
    }

    previous() {
        this.activePlayer?.playerProxy?.PreviousAsync().catch(
            e => console.debug(`DynamicDesktopUI MPRIS Prev: ${e.message}`)
        );
    }

    raise() {
        const player = this.activePlayer;
        if (!player)
            return;
        if (player.app)
            player.app.activate();
        else if (player.rootProxy?.CanRaise)
            player.rootProxy.RaiseAsync().catch(e => console.debug(e.message));
    }

    destroy() {
        this._destroyed = true;
        if (this._positionTimerId) {
            GLib.source_remove(this._positionTimerId);
            this._positionTimerId = 0;
        }
        if (this._dbusProxy && this._nameChangedId) {
            this._dbusProxy.disconnectSignal(this._nameChangedId);
            this._nameChangedId = 0;
        }
        for (const record of this._players.values()) {
            record.rootProxy?.disconnectObject(this);
            record.playerProxy?.disconnectObject(this);
        }
        this._players.clear();
        this._dbusProxy = null;
    }
});
