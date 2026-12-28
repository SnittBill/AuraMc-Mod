package net.auramc.mod.map.planet;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.ClippedPainter;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.frame.FrameReader;
import net.auramc.mod.input.MenuKey;
import net.auramc.mod.map.MapPainter;
import net.auramc.mod.map.MapProjection;
import net.auramc.mod.map.Planet;
import net.auramc.mod.map.PlanetAtlas;
import net.auramc.mod.map.TileLevel;
import net.auramc.mod.map.tile.TileCache;
import net.auramc.mod.platform.Platform;
import net.auramc.mod.protocol.PacketReader;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class PlanetMap {

    private static final int CAMERA_FLY = 0;
    private static final int CAMERA_ZOOM = 1;
    private static final int CAMERA_LOCK = 2;

    private static final String DETAILED_LEVEL = "z1";
    private static final String[] WIDE_LEVELS = {"s16", "w4", "z4"};
    private static final String[] BACKDROP_LEVELS = {"z4", "s16", "w4"};
    private static final int MAX_DETAILED_TILES = 170;

    private static final int SPACE = 0xFF07060C;
    private static final int BACKDROP_SHADE = 0xB0000000;
    private static final double SECTOR_LINE = 2;

    private static final double POINTER_JITTER = 2;
    private static final double LABEL_X = 44;
    private static final double LABEL_Y = 56;
    private static final double LABEL_SCALE = 3;

    private static final double MIN_STEP_SECONDS = 0.0005;
    private static final double MAX_STEP_SECONDS = 0.1;
    private static final double NANOS_PER_SECOND = 1e9;

    private final Planet planet;
    private final TileCache tiles;
    private final MapCamera camera;
    private final MapViewReporter reporter;
    private final MapMarkers markers;

    private Set<MenuKey> heldKeys = Set.of();
    private boolean locked;
    private double pointerX = Canvas.CENTER_X;
    private double pointerY = Canvas.CENTER_Y;
    private boolean pointerMoved;
    private boolean pointerOnButton;
    private long drawnAt = System.nanoTime();

    private PlanetMap(Planet planet, MapCamera camera, TileCache tiles, Platform platform, FrameReader frames) {
        this.planet = planet;
        this.camera = camera;
        this.tiles = tiles;
        reporter = new MapViewReporter(platform.connection());
        markers = new MapMarkers(camera, platform.world(), frames);
    }

    public static Optional<PlanetMap> read(PacketReader in, PlanetAtlas atlas, TileCache tiles, Platform platform,
                                           FrameReader frames) {
        Optional<Planet> planet = atlas.find(in.readString());
        double x = in.readFloat();
        double z = in.readFloat();
        int zoom = in.readUnsignedByte();
        List<ZoomStep> steps = in.readList(ZoomStep::read);
        return planet.filter(found -> !steps.isEmpty())
                .map(found -> new PlanetMap(found, new MapCamera(found, x, z, zoom, steps), tiles, platform, frames));
    }

    public void readMarkers(PacketReader in) {
        markers.read(in);
    }

    public void readCamera(PacketReader in) {
        switch (in.readUnsignedByte()) {
            case CAMERA_LOCK -> setLocked(in.readBoolean());
            case CAMERA_ZOOM -> camera.zoomBy(in.readSignedByte(), Canvas.CENTER_X, Canvas.CENTER_Y);
            case CAMERA_FLY -> camera.flyTo(in.readFloat(), in.readFloat(), in.readSignedByte());
            default -> throw new IllegalArgumentException("Unknown camera command");
        }
    }

    private void setLocked(boolean value) {
        locked = value;
        if (locked) {
            camera.halt();
            heldKeys = Set.of();
            markers.hover(null);
        }
    }

    public boolean isLocked() {
        return locked;
    }

    public boolean isDragged() {
        return camera.isDragged();
    }

    public void movePointer(double x, double y, boolean onButton) {
        if (Math.abs(x - pointerX) + Math.abs(y - pointerY) > POINTER_JITTER) {
            pointerMoved = true;
        }
        camera.drag(x - pointerX, y - pointerY);
        pointerX = x;
        pointerY = y;
        pointerOnButton = onButton;
        markers.hover(onButton || camera.isDragged() ? null : markerAt(x, y));
    }

    public String markerAt(double x, double y) {
        return locked ? null : markers.idAt(x, y);
    }

    public void grab() {
        camera.grab();
        markers.hover(null);
    }

    public void release() {
        camera.release();
    }

    public void zoom(int direction, double x, double y) {
        camera.zoomBy(direction, x, y);
    }

    public void steer(Set<MenuKey> keys) {
        heldKeys = locked ? Set.of() : Set.copyOf(keys);
        if (!keys.isEmpty()) {
            camera.cancelFlight();
        }
    }

    public void reportViewNow() {
        reporter.report(camera);
    }

    public void draw(Painter painter, Canvas canvas) {
        tiles.beginFrame();
        advance(painter, canvas);
        double scale = canvas.scale();
        double centerX = painter.width() * 0.5;
        double centerY = canvas.toWindowY(Canvas.CENTER_Y);
        Area window = Area.ofSize(0, 0, painter.width(), painter.height());
        ClippedPainter clipped = new ClippedPainter(painter, window);
        MapPainter mapPainter = new MapPainter(clipped, tiles, window);
        clipped.fill(0, 0, painter.width(), painter.height(), SPACE);
        if (!coversWindow()) {
            paintBackdrop(mapPainter, scale, centerX, centerY);
            clipped.fill(0, 0, painter.width(), painter.height(), BACKDROP_SHADE);
        }
        MapProjection projection = camera.projection(scale, centerX, centerY);
        paintLevels(mapPainter, projection);
        mapPainter.paintSectors(planet.sectors(), projection, Math.max(1, Math.round(SECTOR_LINE * scale)));
    }

    private void advance(Painter painter, Canvas canvas) {
        long now = System.nanoTime();
        double seconds = Math.clamp((now - drawnAt) / NANOS_PER_SECOND, MIN_STEP_SECONDS, MAX_STEP_SECONDS);
        drawnAt = now;
        camera.resize(painter.width() / 2.0 / canvas.scale(), painter.height() / 2.0 / canvas.scale());
        camera.advance(seconds, push());
        reporter.reportIfDue(camera);
        if (!camera.isDragged() && !pointerOnButton) {
            markers.hover(markerAt(pointerX, pointerY));
        }
    }

    private MapPush push() {
        if (!heldKeys.isEmpty()) {
            return MapPush.fromKeys(heldKeys);
        }
        boolean edgesActive = pointerMoved && !pointerOnButton && !camera.isFlying() && !locked;
        return edgesActive
                ? MapPush.fromEdges(pointerX, pointerY, camera.halfWidth(), camera.halfHeight())
                : MapPush.NONE;
    }

    private boolean coversWindow() {
        return planet.width() * camera.scaleX() >= 2 * camera.halfWidth() - 1
                && planet.height() * camera.scaleZ() >= 2 * camera.halfHeight() - 1;
    }

    private void paintBackdrop(MapPainter painter, double scale, double centerX, double centerY) {
        double stretch = scale * Math.max(2 * camera.halfWidth() / planet.width(),
                2 * camera.halfHeight() / planet.height());
        MapProjection projection = new MapProjection(planet.centerX(), planet.centerZ(), stretch, stretch,
                centerX, centerY);
        planet.firstLevelOf(BACKDROP_LEVELS).ifPresent(level -> painter.paintLevel(level, projection));
    }

    private void paintLevels(MapPainter painter, MapProjection projection) {
        Optional<TileLevel> detailed = planet.firstLevelOf(DETAILED_LEVEL)
                .filter(level -> visibleTiles(level) <= MAX_DETAILED_TILES);
        boolean complete = detailed.isPresent() && painter.paintLevel(detailed.get(), projection);
        if (!complete) {
            planet.firstLevelOf(WIDE_LEVELS).ifPresent(level -> painter.paintLevel(level, projection));
            detailed.ifPresent(level -> painter.paintLevel(level, projection));
        }
    }

    private double visibleTiles(TileLevel level) {
        double columns = 2 * camera.halfWidth() / camera.scaleX() / level.spanX() + 1;
        double rows = 2 * camera.halfHeight() / camera.scaleZ() / level.spanZ() + 1;
        return Math.min(level.columns(), columns) * Math.min(level.rows(), rows);
    }

    public void drawMarkers(FrameStamp stamp) {
        markers.draw(stamp);
    }

    public void drawCoordinates(Painter painter, Canvas canvas) {
        if (locked) {
            return;
        }
        int x = (int) Math.floor(camera.toWorldX(pointerX));
        int z = (int) Math.floor(camera.toWorldZ(pointerY));
        painter.text("X " + x + "   Z " + z, Math.round(canvas.toWindowX(LABEL_X)), Math.round(canvas.toWindowY(LABEL_Y)),
                LABEL_SCALE * canvas.scale(), Colors.TEXT);
    }
}
