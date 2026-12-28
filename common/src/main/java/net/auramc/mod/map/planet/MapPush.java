package net.auramc.mod.map.planet;

import net.auramc.mod.draw.Canvas;
import net.auramc.mod.input.MenuKey;

import java.util.Set;

record MapPush(double x, double y) {

    static final MapPush NONE = new MapPush(0, 0);

    private static final double KEY_SPEED = 1100;
    private static final double EDGE_SPEED = 900;
    private static final double EDGE_SIZE = 60;

    boolean isActive() {
        return x != 0 || y != 0;
    }

    static MapPush fromKeys(Set<MenuKey> keys) {
        return new MapPush(axis(keys, MenuKey.LEFT, MenuKey.RIGHT), axis(keys, MenuKey.UP, MenuKey.DOWN));
    }

    private static double axis(Set<MenuKey> keys, MenuKey negative, MenuKey positive) {
        return (keys.contains(positive) ? KEY_SPEED : 0) - (keys.contains(negative) ? KEY_SPEED : 0);
    }

    static MapPush fromEdges(double pointerX, double pointerY, double halfWidth, double halfHeight) {
        return new MapPush(edge(pointerX, Canvas.CENTER_X - halfWidth, Canvas.CENTER_X + halfWidth),
                edge(pointerY, Canvas.CENTER_Y - halfHeight, Canvas.CENTER_Y + halfHeight));
    }

    private static double edge(double position, double min, double max) {
        if (position < min + EDGE_SIZE) {
            return ((position - min) / EDGE_SIZE - 1) * EDGE_SPEED;
        }
        if (position > max - EDGE_SIZE) {
            return (1 - (max - position) / EDGE_SIZE) * EDGE_SPEED;
        }
        return 0;
    }
}
