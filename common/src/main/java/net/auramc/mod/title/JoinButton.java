package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.pack.PackManager;

final class JoinButton {

    private static final double HEIGHT = 92;
    private static final double TEXT_SIZE = 5;
    private static final double SMALL_TEXT_SIZE = 3;
    private static final long LOADING_TEXT_DELAY_NS = 400_000_000;

    private final TitleButton button;
    private final String label;
    private final PackManager packs;
    private final Runnable join;
    private boolean waitingForPack;
    private long waitingSince;

    JoinButton(TitleButton button, String label, PackManager packs, Runnable join) {
        this.button = button;
        this.label = label;
        this.packs = packs;
        this.join = join;
    }

    void press() {
        if (!waitingForPack) {
            packs.refresh();
            if (packs.isPending()) {
                waitingForPack = true;
                waitingSince = System.nanoTime();
                return;
            }
        }
        joinServer();
    }

    private void joinServer() {
        waitingForPack = false;
        join.run();
    }

    void tick() {
        if (waitingForPack && !packs.isPending()) {
            joinServer();
        }
    }

    void cancel() {
        waitingForPack = false;
    }

    double draw(TitleWidgets widgets, boolean available, double y) {
        TitleFrame frame = widgets.frame();
        Area area = Area.ofSize(frame.units(TitleStyle.LEFT), y, frame.units(TitleStyle.WIDTH), frame.units(HEIGHT));
        if (available) {
            drawAvailable(widgets, area);
        } else {
            widgets.plate(area, TitleStyle.CARD, TitleStyle.LINE_DIM);
            double size = frame.wholeUnits(TEXT_SIZE);
            frame.painter().text(label, area.left() + frame.units(TitleStyle.PADDING),
                    TitleWidgets.centeredTextY(area, size), size, TitleStyle.TEXT_MUTED);
        }
        return widgets.nextY(area);
    }

    private void drawAvailable(TitleWidgets widgets, Area area) {
        TitleFrame frame = widgets.frame();
        double glow = widgets.place(button, area);
        double line = frame.wholeUnits(2);
        double progress = packs.isPending() ? packs.progress() : -1;
        widgets.plate(area, Colors.mix(TitleStyle.BUTTON, TitleStyle.BUTTON_HOVERED, glow), TitleStyle.BUTTON_LINE);
        double barWidth = area.width() - 8 * line;
        frame.painter().fill(area.left() + 4 * line, area.bottom() - 3 * line, barWidth, line, TitleStyle.BUTTON_SHADE);
        if (progress >= 0) {
            frame.painter().fill(area.left() + 4 * line, area.bottom() - 6 * line, Math.round(barWidth * progress),
                    4 * line, TitleStyle.BUTTON_PROGRESS);
            drawPercentage(frame, area, progress, line);
        }
        drawLabel(frame, area, area.left() + frame.units(TitleStyle.PADDING + TitleStyle.HOVER_SHIFT * glow),
                progress, line);
    }

    private void drawLabel(TitleFrame frame, Area area, double x, double progress, double line) {
        Painter painter = frame.painter();
        boolean busy = packs.isPending();
        boolean waitedLong = System.nanoTime() - waitingSince > LOADING_TEXT_DELAY_NS;
        if (!waitingForPack || progress < 0 && !waitedLong) {
            double size = frame.wholeUnits(TEXT_SIZE);
            painter.plainText(label, x, TitleWidgets.centeredTextY(area, size) - (busy ? line : 0), size,
                    TitleStyle.TEXT_DARK);
            return;
        }
        double size = frame.wholeUnits(SMALL_TEXT_SIZE);
        double spacing = Math.round(2.5 * size);
        double textHeight = 2 * TitleStyle.GLYPH_HEIGHT * size + spacing;
        double y = area.top() + Math.round((area.height() - textHeight) / 2) - (busy ? 2 * line : 0);
        painter.plainText("РЕСУРСПАК", x, y, size, TitleStyle.TEXT_DARK);
        painter.plainText("ЗАГРУЖАЕТСЯ", x, y + TitleStyle.GLYPH_HEIGHT * size + spacing, size, TitleStyle.TEXT_DARK);
    }

    private static void drawPercentage(TitleFrame frame, Area area, double progress, double line) {
        String percentage = (int) (progress * 100) + "%";
        double size = frame.wholeUnits(SMALL_TEXT_SIZE);
        double width = (frame.painter().textWidth(percentage) - 1) * size;
        frame.painter().plainText(percentage, area.right() - frame.units(TitleStyle.PADDING) - width,
                TitleWidgets.centeredTextY(area, size) - line, size, TitleStyle.TEXT_DARK);
    }
}
