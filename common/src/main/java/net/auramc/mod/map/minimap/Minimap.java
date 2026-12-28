package net.auramc.mod.map.minimap;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.ClippedPainter;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Panels;
import net.auramc.mod.hud.HudElement;
import net.auramc.mod.hud.HudId;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.map.MapIcon;
import net.auramc.mod.map.MapPainter;
import net.auramc.mod.map.MapProjection;
import net.auramc.mod.map.Planet;
import net.auramc.mod.map.PlanetAtlas;
import net.auramc.mod.map.tile.TileCache;
import net.auramc.mod.platform.Platform;
import net.auramc.mod.platform.WorldView;
import net.auramc.mod.protocol.ClientMessage;
import net.auramc.mod.protocol.PacketReader;
import net.auramc.mod.protocol.PacketWriter;

import java.util.List;
import java.util.Locale;

public final class Minimap {

    private static final String DETAILED_LEVEL = "z1";
    private static final int BACKGROUND = 0xFF0D1118;
    private static final double ARROW_SIZE = 26;
    private static final double TEXT_SCALE = 2;
    private static final double TEXT_OFFSET_Y = 8;
    private static final double FRAME_LINE = 2;
    private static final double RIGHT_SIDE = 0.8;
    private static final double TOP_SIDE = 0.35;
    private static final double SERVER_CANVAS_HEIGHT = 1080;
    private static final int DEFAULT_LAYOUT = -1;

    private final Platform platform;
    private final TileCache tiles;
    private final HudLayout layout;

    private Planet planet;
    private int slot;
    private double pixelsPerBlock;
    private String title = "";
    private List<MinimapMark> marks = List.of();
    private int reportedBottom = DEFAULT_LAYOUT;

    public Minimap(Platform platform, TileCache tiles, HudLayout layout) {
        this.platform = platform;
        this.tiles = tiles;
        this.layout = layout;
    }

    public void read(PacketReader in, PlanetAtlas atlas) {
        if (!in.readBoolean()) {
            planet = null;
            marks = List.of();
            return;
        }
        planet = atlas.find(in.readString()).orElse(null);
        slot = in.readUnsignedByte();
        pixelsPerBlock = in.readFloat();
        title = in.readString().toUpperCase(Locale.ROOT);
    }

    public void readMarks(PacketReader in) {
        List<MinimapMark> next = in.readList(MinimapMark::read);
        for (MinimapMark mark : next) {
            if (mark.hasEntity()) {
                marks.stream()
                        .filter(previous -> previous.entityId() == mark.entityId())
                        .findFirst()
                        .ifPresent(previous -> mark.glideFrom(previous, platform.world()));
            }
        }
        marks = next;
    }

    public void clear() {
        planet = null;
        reportedBottom = DEFAULT_LAYOUT;
    }

    public void draw(Painter painter) {
        tiles.beginFrame();
        if (planet != null) {
            platform.world().self().ifPresent(self -> draw(painter, self));
        }
    }

    private void draw(Painter painter, WorldView.Position self) {
        MinimapWindow window = placeWindow(painter);
        Area map = window.map();
        double scale = window.scale();
        double notch = MinimapWindow.NOTCH * scale;
        double centerX = map.left() + map.width() / 2;
        double centerY = map.top() + map.height() / 2;
        double blockSize = pixelsPerBlock * scale;
        MapProjection projection = new MapProjection(self.x(), self.z(), blockSize, blockSize, centerX, centerY);
        ClippedPainter clipped = new ClippedPainter(painter, notchedAreas(map, notch));

        drawPlate(painter, title, window.x(), window.y(), window.mapSize(), scale, Colors.GOLD);
        clipped.fill(map.left(), map.top(), map.width(), map.height(), BACKGROUND);
        MapPainter mapPainter = new MapPainter(clipped, tiles, map);
        planet.firstLevelOf(DETAILED_LEVEL).ifPresent(level -> mapPainter.paintLevel(level, projection));
        mapPainter.paintSectors(planet.sectors(), projection, Math.max(1, Math.round(scale)));
        new MinimapMarkPainter(painter, clipped, tiles, platform.world(), projection, window).paint(marks);
        tiles.icon(MapIcon.ARROW).ifPresent(arrow -> painter.rotatedImage(arrow.texture(), centerX, centerY,
                ARROW_SIZE * scale, Math.toRadians(self.yaw() + 180)));
        Panels.outline(painter, map.left(), map.top(), map.width(), map.height(), notch,
                Math.max(1, Math.round(FRAME_LINE * scale)), Colors.LINE);
        drawCoordinates(painter, window, self);
    }

    private static Area[] notchedAreas(Area map, double notch) {
        return new Area[]{
                new Area(map.left() + notch, map.top(), map.right() - notch, map.top() + notch),
                new Area(map.left(), map.top() + notch, map.right(), map.bottom() - notch),
                new Area(map.left() + notch, map.bottom() - notch, map.right() - notch, map.bottom())};
    }

    private MinimapWindow placeWindow(Painter painter) {
        MinimapWindow window = MinimapWindow.ofSlot(slot, painter.width(), painter.height());
        if (!MinimapWindow.isMovable(slot)) {
            return window;
        }
        HudElement element = layout.place(HudId.MINIMAP, slot, window.bounds(painter.width(), painter.height()));
        reportLayout(element, painter);
        return window.movedTo(element);
    }

    private void reportLayout(HudElement element, Painter painter) {
        boolean moved = layout.isMoved(HudId.MINIMAP, slot);
        int bottom = moved ? bottomOverServerHud(element, painter) : DEFAULT_LAYOUT;
        if (bottom != reportedBottom) {
            reportedBottom = bottom;
            platform.connection().send(new PacketWriter(ClientMessage.HUD_LAYOUT)
                    .writeBoolean(moved)
                    .writeFloat(Math.max(0, bottom)));
        }
    }

    private static int bottomOverServerHud(HudElement element, Painter painter) {
        boolean coversServerHud = element.x() + element.width() > painter.width() * RIGHT_SIDE
                && element.y() < painter.height() * TOP_SIDE;
        double bottom = element.y() + element.height();
        return coversServerHud ? (int) Math.ceil(bottom * SERVER_CANVAS_HEIGHT / painter.height()) : 0;
    }

    private static void drawCoordinates(Painter painter, MinimapWindow window, WorldView.Position self) {
        double width = MinimapWindow.COORDINATE_WIDTH * window.scale();
        double right = window.x() + window.mapSize() - width;
        drawPlate(painter, "X " + (int) Math.floor(self.x()), window.x(), window.coordinatesY(), width,
                window.scale(), Colors.TEXT);
        drawPlate(painter, "Z " + (int) Math.floor(self.z()), right, window.coordinatesY(), width,
                window.scale(), Colors.TEXT);
    }

    private static void drawPlate(Painter painter, String text, double x, double y, double width, double scale, int color) {
        Panels.panel(painter, x, y, width, MinimapWindow.PLATE_HEIGHT * scale, scale);
        double textWidth = (painter.textWidth(text) - 1) * TEXT_SCALE * scale;
        painter.text(text, Math.round(x + (width - textWidth) / 2), Math.round(y + TEXT_OFFSET_Y * scale),
                TEXT_SCALE * scale, color);
    }
}
