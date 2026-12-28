package net.auramc.mod.map.minimap;

import net.auramc.mod.draw.Area;
import net.auramc.mod.hud.HudBounds;
import net.auramc.mod.hud.HudElement;

record MinimapWindow(double x, double y, double scale) {

    static final double PLATE_HEIGHT = 32;
    static final double COORDINATE_WIDTH = 90;
    static final double NOTCH = 6;

    private static final double MAP_SIZE = 184;
    private static final double MAP_OFFSET_Y = 36;
    private static final double COORDINATES_OFFSET_Y = MAP_OFFSET_Y + MAP_SIZE + 4;
    private static final double DESIGN_SIZE = 256;
    private static final double SIZE_STEP = 128;
    private static final double SCREEN_MARGIN = 0.012;
    private static final int SIZES_PER_CORNER = 3;
    private static final int TOP_RIGHT = 1;
    private static final int BOTTOM_LEFT = 2;
    private static final int BOTTOM_RIGHT = 3;
    private static final int CENTER = 4;
    private static final double CENTER_FRACTION = 0.90;
    private static final double[] SIZE_FRACTIONS = {0.27, 0.36, 0.45};

    static MinimapWindow ofSlot(int slot, int windowWidth, int windowHeight) {
        int corner = corner(slot);
        double fraction = corner == CENTER ? CENTER_FRACTION : SIZE_FRACTIONS[Math.max(0, slot - 1) % SIZES_PER_CORNER];
        double side = Math.max(1, Math.floor(fraction * windowHeight / SIZE_STEP + 0.5)) * SIZE_STEP;
        double scale = side / DESIGN_SIZE;
        double freeSide = DESIGN_SIZE - MAP_SIZE;
        if (corner == CENTER) {
            double left = Math.floor((windowWidth - side) / 2);
            return new MinimapWindow(left + freeSide / 2 * scale, Math.floor((windowHeight - side) / 2), scale);
        }
        double margin = Math.floor(SCREEN_MARGIN * windowHeight + 0.5);
        boolean right = corner == TOP_RIGHT || corner == BOTTOM_RIGHT;
        boolean bottom = corner >= BOTTOM_LEFT;
        double x = right ? windowWidth - margin - side + freeSide * scale : margin;
        double y = bottom ? windowHeight - margin - side : margin;
        return new MinimapWindow(x, y, scale);
    }

    static boolean isMovable(int slot) {
        return corner(slot) != CENTER;
    }

    private static int corner(int slot) {
        return (slot - 1) / SIZES_PER_CORNER;
    }

    HudBounds bounds(int windowWidth, int windowHeight) {
        return new HudBounds(x, y, mapSize(), DESIGN_SIZE * scale, windowWidth, windowHeight);
    }

    MinimapWindow movedTo(HudElement element) {
        return new MinimapWindow(element.x(), element.y(), scale * element.size());
    }

    double mapSize() {
        return MAP_SIZE * scale;
    }

    Area map() {
        return Area.ofSize(x, y + MAP_OFFSET_Y * scale, mapSize(), mapSize());
    }

    double coordinatesY() {
        return y + COORDINATES_OFFSET_Y * scale;
    }
}
