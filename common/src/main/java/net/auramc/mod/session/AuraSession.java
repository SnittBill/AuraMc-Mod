package net.auramc.mod.session;

import net.auramc.mod.AuraMc;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.frame.FrameReader;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.input.AbilityKeys;
import net.auramc.mod.map.PlanetAtlas;
import net.auramc.mod.map.minimap.Minimap;
import net.auramc.mod.map.planet.PlanetMap;
import net.auramc.mod.map.tile.TileCache;
import net.auramc.mod.menu.Menu;
import net.auramc.mod.menu.Zone;
import net.auramc.mod.platform.Platform;
import net.auramc.mod.protocol.ClientMessage;
import net.auramc.mod.protocol.PacketReader;
import net.auramc.mod.protocol.PacketWriter;
import net.auramc.mod.protocol.Protocol;
import net.auramc.mod.protocol.ServerMessage;
import net.auramc.mod.wardrobe.Wardrobe;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public final class AuraSession {

    private static final String PREFIX = "§6[AuraMC] §c";
    private static final String OUTDATED_MOD = PREFIX + "Мод устарел: обнови его в главном меню.";
    private static final String MISSING_PACK = PREFIX
            + "Нет ресурспака сервера, меню не нарисовать. Включи ресурспак и перезайди.";

    private final Platform platform;
    private final FrameReader frames;
    private final TileCache tiles;
    private final PlanetAtlas atlas = new PlanetAtlas();
    private final Wardrobe wardrobe = new Wardrobe();
    private final SortedMap<Integer, Frame> hudFrames = new TreeMap<>();
    private final Menu menu;
    private final Minimap minimap;
    private final AbilityKeys abilityKeys;

    private int serverProtocol;
    private boolean packChecked;

    public AuraSession(Platform platform, HudLayout layout) {
        this.platform = platform;
        frames = new FrameReader(platform.frames());
        tiles = new TileCache(platform);
        menu = new Menu(platform.connection());
        minimap = new Minimap(platform, tiles, layout);
        abilityKeys = new AbilityKeys(platform.connection());
    }

    public Menu menu() {
        return menu;
    }

    public Wardrobe wardrobe() {
        return wardrobe;
    }

    public AbilityKeys abilityKeys() {
        return abilityKeys;
    }

    public Collection<Frame> hudFrames() {
        return hudFrames.values();
    }

    public void drawMinimap(Painter painter) {
        minimap.draw(painter);
    }

    public void join() {
        clear();
        sendHello();
    }

    public void leave() {
        clear();
    }

    public void onResourcesReloaded() {
        tiles.clear();
    }

    private void clear() {
        menu.reset();
        hudFrames.clear();
        atlas.clear();
        minimap.clear();
        wardrobe.clear();
        tiles.clear();
        abilityKeys.clear();
        serverProtocol = 0;
    }

    private void sendHello() {
        platform.connection().send(new PacketWriter(ClientMessage.HELLO)
                .writeVarInt(Protocol.HANDSHAKE_VERSION)
                .writeVarInt(Protocol.VERSION));
    }

    public void receive(byte[] data) {
        if (data.length == 0) {
            return;
        }
        PacketReader in = new PacketReader(data);
        try {
            ServerMessage.byId(in.readUnsignedByte()).ifPresent(message -> handle(message, in));
        } catch (RuntimeException e) {
            AuraMc.LOGGER.warn("Unreadable server message of {} bytes", data.length, e);
        }
    }

    private void handle(ServerMessage message, PacketReader in) {
        switch (message) {
            case PING -> sendHello();
            case WELCOME -> welcome(in.readVarInt());
            case OPEN -> openMenu();
            case CLOSE -> closeMenu();
            case SCENE -> showScene(frames.read(in), in);
            case SCENE_JSON -> showScene(frames.parseJson(in.readString()), in);
            case SCENE_JSON_DEFLATED -> showScene(frames.parseJson(readDeflatedText(in)), in);
            case OVERLAY -> showOverlay(frames.read(in), in);
            case OVERLAY_JSON -> showOverlay(frames.parseJson(in.readString()), in);
            case OVERLAY_JSON_DEFLATED -> showOverlay(frames.parseJson(readDeflatedText(in)), in);
            case UNCHANGED -> menu.refreshHover();
            case TEXT_FIELD -> menu.readTextField(in);
            case CAPTURE_KEY -> menu.readKeyCapture(in);
            case DOLL -> menu.readDoll(in);
            case MODELS -> menu.models().read(new PacketReader(in.readDeflated()));
            case KEY_BINDINGS -> abilityKeys.read(in);
            case WEARABLE_RIG -> wardrobe.readRig(in);
            case WEARABLE -> wardrobe.readWornItem(in);
            case HUD -> readHud(in);
            case EDIT_HUD -> platform.screens().openHudEditor();
            case PLANET -> atlas.readPlanet(in);
            case SECTORS -> atlas.readSectors(in);
            case MINIMAP -> minimap.read(in, atlas);
            case MINIMAP_MARKS -> minimap.readMarks(in);
            case PLANET_MAP -> menu.showMap(PlanetMap.read(in, atlas, tiles, platform, frames).orElse(null));
            case MAP_CAMERA -> updateMap(map -> map.readCamera(in));
            case MAP_MARKERS -> updateMap(map -> map.readMarkers(in));
        }
    }

    private void welcome(int protocol) {
        if (serverProtocol == 0 && protocol > Protocol.VERSION) {
            platform.showMessage(OUTDATED_MOD);
        }
        serverProtocol = Math.max(serverProtocol, protocol);
    }

    private void openMenu() {
        packChecked = false;
        menu.open();
        platform.screens().openMenu();
    }

    private void closeMenu() {
        boolean wasOpen = menu.isOpen();
        menu.reset();
        if (wasOpen) {
            platform.screens().closeMenu();
        }
    }

    private static String readDeflatedText(PacketReader in) {
        return new String(in.readDeflated(), StandardCharsets.UTF_8);
    }

    private void showScene(Frame frame, PacketReader in) {
        menu.showScene(frame, Menu.readZones(in));
        if (!packChecked) {
            packChecked = true;
            closeIfPackIsMissing(frame);
        }
    }

    private void closeIfPackIsMissing(Frame frame) {
        if (!platform.frames().hasFonts(frame)) {
            platform.showMessage(MISSING_PACK);
            menu.close();
            platform.screens().closeMenu();
        }
    }

    private void showOverlay(Frame frame, PacketReader in) {
        List<Zone> zones = Menu.readZones(in);
        menu.showOverlay(frame, zones, in.hasRemaining() && in.readBoolean());
    }

    private void readHud(PacketReader in) {
        int id = in.readVarInt();
        if (in.readBoolean()) {
            hudFrames.put(id, frames.read(in));
        } else {
            hudFrames.remove(id);
        }
    }

    private void updateMap(MapUpdate update) {
        if (menu.map() != null) {
            update.apply(menu.map());
        }
    }

    @FunctionalInterface
    private interface MapUpdate {

        void apply(PlanetMap map);
    }
}
