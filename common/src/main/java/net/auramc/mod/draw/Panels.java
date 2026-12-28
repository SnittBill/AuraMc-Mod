package net.auramc.mod.draw;

public final class Panels {

    private static final double NOTCH = 4;
    private static final double LINE_WIDTH = 2;

    private Panels() {
    }

    public static void panel(Painter painter, double x, double y, double width, double height, double scale) {
        double left = Math.round(x);
        double top = Math.round(y);
        double roundedWidth = Math.round(width);
        double roundedHeight = Math.round(height);
        double notch = Math.round(NOTCH * scale);
        double line = Math.max(1, Math.round(LINE_WIDTH * scale));
        fill(painter, left, top, roundedWidth, roundedHeight, notch, Colors.PANEL);
        outline(painter, left, top, roundedWidth, roundedHeight, notch, line, Colors.LINE);
    }

    public static void fill(Painter painter, double x, double y, double width, double height, double notch, int argb) {
        painter.fill(x + notch, y, width - 2 * notch, notch, argb);
        painter.fill(x, y + notch, width, height - 2 * notch, argb);
        painter.fill(x + notch, y + height - notch, width - 2 * notch, notch, argb);
    }

    public static void outline(Painter painter, double x, double y, double width, double height,
                               double notch, double line, int argb) {
        edges(painter, x, y, width, height, notch, line, argb);
        double right = x + width;
        double bottom = y + height;
        for (boolean atRight : new boolean[]{false, true}) {
            double stepX = atRight ? right - notch - line : x + notch;
            double cornerX = atRight ? right - notch - line : x;
            painter.fill(stepX, y + line, line, notch - line, argb);
            painter.fill(stepX, bottom - notch, line, notch - line, argb);
            painter.fill(cornerX, y + notch, notch + line, line, argb);
            painter.fill(cornerX, bottom - notch - line, notch + line, line, argb);
        }
    }

    public static void edges(Painter painter, double x, double y, double width, double height,
                             double notch, double line, int argb) {
        painter.fill(x + notch, y, width - 2 * notch, line, argb);
        painter.fill(x + notch, y + height - line, width - 2 * notch, line, argb);
        painter.fill(x, y + notch, line, height - 2 * notch, argb);
        painter.fill(x + width - line, y + notch, line, height - 2 * notch, argb);
    }
}
