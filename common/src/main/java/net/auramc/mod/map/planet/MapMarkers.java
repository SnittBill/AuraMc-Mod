package net.auramc.mod.map.planet;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.frame.FrameReader;
import net.auramc.mod.platform.WorldView;
import net.auramc.mod.protocol.PacketReader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

final class MapMarkers {

    private static final Area FIELD = new Area(340, 150, 1580, 990);
    private static final double FIELD_CENTER_X = 960;
    private static final double FIELD_CENTER_Y = 570;
    private static final double CULL_MARGIN = 40;
    private static final double MAX_STAMP_X = 1970;
    private static final long PULSE_PERIOD_MS = 1000;
    private static final double WAVE_PERIOD_MS = 200;
    private static final double HOVER_WAVE_PERIOD_MS = 90;
    private static final int ARROW_STEP_DEGREES = 45;
    private static final int ARROW_COUNT = 8;

    private final MapCamera camera;
    private final WorldView world;
    private final FrameReader frames;
    private final Map<String, MapMarker> known = new HashMap<>();
    private List<MapMarker> visible = List.of();
    private String hoveredId;

    MapMarkers(MapCamera camera, WorldView world, FrameReader frames) {
        this.camera = camera;
        this.world = world;
        this.frames = frames;
    }

    void read(PacketReader in) {
        in.readList(marker -> MapMarker.read(marker, frames)).forEach(marker -> known.put(marker.id(), marker));
        List<String> order = in.readList(PacketReader::readString);
        List<MapMarker> next = new ArrayList<>(order.size());
        for (String id : order) {
            MapMarker marker = known.get(id);
            if (marker != null) {
                next.add(marker);
            }
        }
        known.keySet().retainAll(new HashSet<>(order));
        visible = next;
    }

    void hover(String id) {
        hoveredId = id;
    }

    String idAt(double x, double y) {
        for (MapMarker marker : visible.reversed()) {
            if (marker.isHit(x - camera.toCanvasX(marker.x()), y - camera.toCanvasY(marker.z()))) {
                return marker.id();
            }
        }
        return null;
    }

    void draw(FrameStamp stamp) {
        long now = System.currentTimeMillis();
        MapMarker hovered = null;
        for (MapMarker marker : visible) {
            WorldView.Position position = position(marker);
            double x = camera.toCanvasX(position.x());
            double y = camera.toCanvasY(position.z());
            if (marker.hasEdgeArrows() && isOutsideField(x, y)) {
                drawEdgeArrow(stamp, marker, x, y, now);
            } else if (isOnScreen(x, y)) {
                boolean isHovered = marker.id().equals(hoveredId);
                drawMarker(stamp, marker, x, y, isHovered, now);
                hovered = isHovered ? marker : hovered;
            }
        }
        if (hovered != null && hovered.tooltip() != null) {
            stamp(stamp, hovered.tooltip(), camera.toCanvasX(hovered.x()), camera.toCanvasY(hovered.z()));
        }
    }

    private WorldView.Position position(MapMarker marker) {
        WorldView.Position fixed = new WorldView.Position(marker.x(), marker.z(), 0);
        return marker.isSelf() ? world.self().orElse(fixed) : fixed;
    }

    private static boolean isOutsideField(double x, double y) {
        return x < FIELD.left() || x > FIELD.right() || y < FIELD.top() || y > FIELD.bottom();
    }

    private boolean isOnScreen(double x, double y) {
        double right = Math.min(MAX_STAMP_X, Canvas.CENTER_X + camera.halfWidth() + CULL_MARGIN);
        return x >= Canvas.CENTER_X - camera.halfWidth() - CULL_MARGIN && x <= right
                && Math.abs(y - Canvas.CENTER_Y) <= camera.halfHeight() + CULL_MARGIN;
    }

    private void drawMarker(FrameStamp stamp, MapMarker marker, double x, double y, boolean isHovered, long now) {
        boolean pulse = now / PULSE_PERIOD_MS % 2 == 1;
        double lift = 0;
        if (isHovered) {
            lift = 4 + 2 * Math.sin(now / HOVER_WAVE_PERIOD_MS);
        } else if (marker.isBobbing()) {
            lift = 5 + 5 * Math.sin(now / WAVE_PERIOD_MS);
        }
        stamp(stamp, marker.frame(isHovered, pulse, camera.isOverview()), x, y - lift);
    }

    private static void drawEdgeArrow(FrameStamp stamp, MapMarker marker, double x, double y, long now) {
        double dx = x - FIELD_CENTER_X;
        double dy = y - FIELD_CENTER_Y;
        double reach = Math.min(reach(dx, FIELD.left() - FIELD_CENTER_X, FIELD.right() - FIELD_CENTER_X),
                reach(dy, FIELD.top() - FIELD_CENTER_Y, FIELD.bottom() - FIELD_CENTER_Y));
        double heading = (Math.toDegrees(Math.atan2(dx, -dy)) + 360) % 360;
        int direction = (int) Math.round(heading / ARROW_STEP_DEGREES) % ARROW_COUNT;
        double radians = Math.toRadians(direction * ARROW_STEP_DEGREES);
        double push = 3 + 3 * Math.sin(now / WAVE_PERIOD_MS);
        stamp(stamp, marker.edgeArrows().get(direction), FIELD_CENTER_X + dx * reach + Math.sin(radians) * push,
                FIELD_CENTER_Y + dy * reach - Math.cos(radians) * push);
    }

    private static double reach(double delta, double min, double max) {
        if (delta == 0) {
            return Double.MAX_VALUE;
        }
        return (delta > 0 ? max : min) / delta;
    }

    private static void stamp(FrameStamp stamp, Frame frame, double x, double y) {
        stamp.draw(frame, (int) Math.round(x - Canvas.CENTER_X), (int) Math.round(y - Canvas.CENTER_Y));
    }
}
