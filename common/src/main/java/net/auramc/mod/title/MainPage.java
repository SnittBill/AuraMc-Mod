package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.pack.PackManager;

final class MainPage implements TitlePage {

    private static final double PLAY_HEIGHT = 92;
    private static final double PLAY_TEXT_SIZE = 5;
    private static final double SMALL_TEXT_SIZE = 3;
    private static final long LOADING_TEXT_DELAY_NS = 400_000_000;

    private final TitleActions actions;
    private final PackManager packs;
    private final UpdateRow updateRow;
    private final Runnable openPackPage;
    private boolean waitingForPack;
    private long waitingSince;

    MainPage(TitleActions actions, PackManager packs, UpdateRow updateRow, Runnable openPackPage) {
        this.actions = actions;
        this.packs = packs;
        this.updateRow = updateRow;
        this.openPackPage = openPackPage;
    }

    @Override
    public void press(TitleButton button) {
        switch (button) {
            case PLAY -> play();
            case PACK -> {
                waitingForPack = false;
                openPackPage.run();
            }
            case OPTIONS -> actions.openOptions();
            case QUIT -> actions.quit();
            case UPDATE -> updateRow.press();
            default -> {
            }
        }
    }

    private void play() {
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
        actions.play();
    }

    @Override
    public void tick() {
        if (waitingForPack && !packs.isPending()) {
            joinServer();
        }
    }

    @Override
    public void close() {
        waitingForPack = false;
    }

    @Override
    public void draw(TitleWidgets widgets) {
        TitleFrame frame = widgets.frame();
        double y = frame.top() + frame.units(TitleStyle.TOP);
        y = drawPlayButton(widgets, y);
        String packTitle = packs.isEnabled() ? packs.kind().title() : "ВЫКЛ";
        y = widgets.row(TitleButton.PACK, "РЕСУРСПАК",
                TitleWidgets.RowValue.toggled(packTitle, packs.isEnabled()), y);
        y = widgets.row(TitleButton.OPTIONS, "НАСТРОЙКИ", TitleWidgets.RowValue.NONE, y);
        y = widgets.row(TitleButton.QUIT, "ВЫХОД", TitleWidgets.RowValue.NONE, y);
        updateRow.draw(widgets, y);
    }

    private double drawPlayButton(TitleWidgets widgets, double y) {
        TitleFrame frame = widgets.frame();
        Area area = Area.ofSize(frame.units(TitleStyle.LEFT), y, frame.units(TitleStyle.WIDTH), frame.units(PLAY_HEIGHT));
        double glow = widgets.place(TitleButton.PLAY, area);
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
        drawPlayLabel(frame, area, area.left() + frame.units(TitleStyle.PADDING + TitleStyle.HOVER_SHIFT * glow),
                progress, line);
        return area.bottom() + frame.units(TitleStyle.GAP);
    }

    private void drawPlayLabel(TitleFrame frame, Area area, double x, double progress, double line) {
        Painter painter = frame.painter();
        boolean busy = packs.isPending();
        boolean waitedLong = System.nanoTime() - waitingSince > LOADING_TEXT_DELAY_NS;
        if (!waitingForPack || progress < 0 && !waitedLong) {
            double size = frame.wholeUnits(PLAY_TEXT_SIZE);
            painter.plainText("ИГРАТЬ", x, TitleWidgets.centeredTextY(area, size) - (busy ? line : 0), size,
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
