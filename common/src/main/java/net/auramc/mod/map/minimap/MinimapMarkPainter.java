package net.auramc.mod.map.minimap;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.ClippedPainter;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Texture;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.map.MapIcon;
import net.auramc.mod.map.MapProjection;
import net.auramc.mod.map.tile.TileCache;
import net.auramc.mod.platform.WorldView;

import java.util.List;
import java.util.Optional;

final class MinimapMarkPainter {

    private static final int MAX_FACES = 24;
    private static final int DOT_CORE = 0xFF1E1A2A;
    private static final int WAYPOINT_RIM = 0xFF15101F;
    private static final double MOB_SIZE = 6;
    private static final double WAYPOINT_SIZE = 8;
    private static final double BOSS_SIZE = 20;
    private static final double FACE_SIZE = 16;
    private static final double MIN_FACE_PIXELS = 8;
    private static final double TARGET_SIZE = 18;
    private static final double TARGET_PULSE = 2;
    private static final double TARGET_PULSE_PERIOD_MS = 160;
    private static final double TARGET_ARROW_SIZE = 16;
    private static final TextureArea FACE = new TextureArea(8 / 64.0, 8 / 64.0, 16 / 64.0, 16 / 64.0);
    private static final TextureArea HAT = new TextureArea(40 / 64.0, 8 / 64.0, 48 / 64.0, 16 / 64.0);

    private final Painter painter;
    private final ClippedPainter clipped;
    private final TileCache tiles;
    private final WorldView world;
    private final MapProjection projection;
    private final Area map;
    private final double scale;
    private int faces;

    MinimapMarkPainter(Painter painter, ClippedPainter clipped, TileCache tiles, WorldView world,
                       MapProjection projection, MinimapWindow window) {
        this.painter = painter;
        this.clipped = clipped;
        this.tiles = tiles;
        this.world = world;
        this.projection = projection;
        map = window.map();
        scale = window.scale();
    }

    void paint(List<MinimapMark> marks) {
        for (MarkKind kind : MarkKind.values()) {
            marks.stream().filter(mark -> mark.kind() == kind).forEach(this::paint);
        }
    }

    private void paint(MinimapMark mark) {
        WorldView.Position position = mark.position(world);
        double x = projection.toScreenX(position.x());
        double y = projection.toScreenY(position.z());
        double margin = mark.kind().margin() * scale;
        boolean outside = x < map.left() + margin || y < map.top() + margin
                || x > map.right() - margin || y > map.bottom() - margin;
        if (mark.kind() == MarkKind.TARGET) {
            paintTarget(x, y, margin, outside);
        } else if (!outside) {
            paintInside(mark, x, y);
        }
    }

    private void paintInside(MinimapMark mark, double x, double y) {
        switch (mark.kind()) {
            case MOB -> paintDot(x, y, MOB_SIZE * scale, DOT_CORE, mark.color(), scale);
            case WAYPOINT -> paintDot(x, y, WAYPOINT_SIZE * scale, WAYPOINT_RIM, mark.color(), scale);
            case BOSS -> paintBoss(x, y);
            default -> paintPlayer(mark, x, y);
        }
    }

    private void paintBoss(double x, double y) {
        double size = BOSS_SIZE * scale;
        tiles.icon(MapIcon.BOSS).ifPresent(icon ->
                clipped.image(icon.texture(), x - size / 2, y - size / 2, size, size, TextureArea.FULL));
    }

    private void paintPlayer(MinimapMark mark, double x, double y) {
        Optional<Texture> skin = faces++ < MAX_FACES ? world.skin(mark.playerId()) : Optional.empty();
        if (skin.isEmpty()) {
            paintDot(x, y, WAYPOINT_SIZE * scale, mark.color(), DOT_CORE, 2 * scale);
            return;
        }
        double border = Math.max(1, Math.round(scale));
        double size = Math.max(MIN_FACE_PIXELS, Math.round(FACE_SIZE * scale));
        double left = Math.round(x - size / 2 - border);
        double top = Math.round(y - size / 2 - border);
        clipped.fill(left, top, size + 2 * border, size + 2 * border, mark.color());
        clipped.image(skin.get(), left + border, top + border, size, size, FACE);
        clipped.image(skin.get(), left + border, top + border, size, size, HAT);
    }

    private void paintDot(double x, double y, double size, int rimColor, int coreColor, double borderWidth) {
        double border = Math.max(1, Math.round(borderWidth));
        double left = Math.round(x - size / 2);
        double top = Math.round(y - size / 2);
        double side = Math.round(size);
        clipped.fill(left, top, side, side, rimColor);
        clipped.fill(left + border, top + border, side - 2 * border, side - 2 * border, coreColor);
    }

    private void paintTarget(double x, double y, double margin, boolean outside) {
        if (outside) {
            paintTargetArrow(x - projection.centerX(), y - projection.centerY(), map.width() / 2 - margin);
            return;
        }
        double pulse = TARGET_PULSE * Math.sin(System.currentTimeMillis() / TARGET_PULSE_PERIOD_MS);
        double size = (TARGET_SIZE + pulse) * scale;
        tiles.icon(MapIcon.TARGET).ifPresent(icon -> painter.image(icon.texture(), x - size / 2, y - size / 2,
                size, size, TextureArea.FULL, Colors.OPAQUE_WHITE));
    }

    private void paintTargetArrow(double dx, double dy, double reach) {
        double ratio = reach / Math.max(Math.abs(dx), Math.abs(dy));
        tiles.icon(MapIcon.ARROW).ifPresent(icon -> painter.rotatedImage(icon.texture(),
                projection.centerX() + dx * ratio, projection.centerY() + dy * ratio,
                TARGET_ARROW_SIZE * scale, Math.atan2(dx, -dy)));
    }
}
