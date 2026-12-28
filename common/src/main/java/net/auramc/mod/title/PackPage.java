package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.TextureArea;
import net.auramc.mod.pack.PackManager;
import net.auramc.mod.pack.PackVariant;

final class PackPage implements TitlePage {

    private static final double CARD_WIDTH = 219;
    private static final double CARD_HEIGHT = 216;
    private static final double PICTURE_SIZE = 112;
    private static final double STATUS_HEIGHT = 46;
    private static final int BYTES_PER_MEGABYTE_SHIFT = 20;

    private final TitleActions actions;
    private final PackManager packs;
    private final TitlePictures pictures;
    private final Runnable goBack;
    private TitlePicture solidPicture;
    private TitlePicture flatPicture;

    PackPage(TitleActions actions, PackManager packs, TitlePictures pictures, Runnable goBack) {
        this.actions = actions;
        this.packs = packs;
        this.pictures = pictures;
        this.goBack = goBack;
    }

    @Override
    public void press(TitleButton button) {
        switch (button) {
            case AUTO_PACK -> actions.selectPack(packs.kind(), !packs.isEnabled());
            case SOLID_PACK -> select(PackVariant.SOLID);
            case FLAT_PACK -> select(PackVariant.FLAT);
            case BACK -> goBack.run();
            default -> {
            }
        }
    }

    private void select(PackVariant kind) {
        if (packs.variant() != kind) {
            actions.selectPack(kind, true);
        }
    }

    @Override
    public void close() {
        if (solidPicture != null) {
            solidPicture.close();
            flatPicture.close();
            solidPicture = null;
            flatPicture = null;
        }
    }

    @Override
    public void draw(TitleWidgets widgets) {
        if (solidPicture == null) {
            solidPicture = new TitlePicture(pictures.load("pack3d", true));
            flatPicture = new TitlePicture(pictures.load("pack2d", false));
        }
        TitleFrame frame = widgets.frame();
        double left = frame.units(TitleStyle.LEFT);
        double width = frame.units(TitleStyle.WIDTH);
        double cardWidth = frame.units(CARD_WIDTH);
        double cardHeight = frame.units(CARD_HEIGHT);
        double y = frame.top() + frame.units(TitleStyle.TOP);
        y = widgets.row(TitleButton.AUTO_PACK, "ПАК ПРИ ЗАПУСКЕ",
                TitleWidgets.RowValue.toggled(packs.isEnabled() ? "ДА" : "НЕТ", packs.isEnabled()), y);
        drawCard(widgets, new Card(TitleButton.SOLID_PACK, PackVariant.SOLID, solidPicture, "ОБЪЁМНЫЙ"),
                Area.ofSize(left, y, cardWidth, cardHeight));
        drawCard(widgets, new Card(TitleButton.FLAT_PACK, PackVariant.FLAT, flatPicture, "ВЫШЕ FPS"),
                Area.ofSize(left + width - cardWidth, y, cardWidth, cardHeight));
        y += cardHeight + frame.units(TitleStyle.GAP);
        drawStatus(frame, left, y, width);
        widgets.row(TitleButton.BACK, "НАЗАД", TitleWidgets.RowValue.NONE, y + frame.units(STATUS_HEIGHT));
    }

    private void drawCard(TitleWidgets widgets, Card card, Area area) {
        TitleFrame frame = widgets.frame();
        Painter painter = frame.painter();
        boolean available = packs.isAvailable(card.kind());
        boolean selected = packs.variant() == card.kind();
        double glow = available ? widgets.place(card.button(), area) : 0;
        int fill = selected ? TitleStyle.PANEL_HOVERED : Colors.mix(TitleStyle.CARD, TitleStyle.PANEL, glow);
        int line = selected ? TitleStyle.GOLD : Colors.mix(TitleStyle.LINE_DIM, TitleStyle.LINE_HOVERED, glow);
        widgets.plate(area, fill, line);
        if (card.picture().isShown(frame.time())) {
            double size = frame.units(PICTURE_SIZE);
            painter.image(card.picture().texture(), area.left() + Math.round((area.width() - size) / 2),
                    area.top() + frame.units(16 - 4 * glow), size, size, TextureArea.FULL,
                    available ? Colors.OPAQUE_WHITE : TitleStyle.UNAVAILABLE_TINT);
        }
        int titleColor = available ? TitleStyle.TEXT : TitleStyle.TEXT_MUTED;
        drawCentered(frame, card.kind().title(), area, 138, 3, selected ? TitleStyle.GOLD : titleColor);
        drawCentered(frame, available ? card.description() : "СКОРО", area, 176, 2, TitleStyle.TEXT_MUTED);
    }

    private static void drawCentered(TitleFrame frame, String text, Area area, double offsetY, double textSize, int color) {
        double size = frame.wholeUnits(textSize);
        double width = (frame.painter().textWidth(text) - 1) * size;
        frame.painter().text(text, area.left() + Math.round((area.width() - width) / 2),
                area.top() + frame.units(offsetY), size, color);
    }

    private void drawStatus(TitleFrame frame, double x, double y, double width) {
        Painter painter = frame.painter();
        if (packs.isPending() && packs.progress() >= 0) {
            double barY = y + frame.units(26);
            double barHeight = frame.units(6);
            painter.fill(x, barY, width, barHeight, TitleStyle.PROGRESS_TRACK);
            painter.fill(x, barY, Math.round(width * packs.progress()), barHeight, TitleStyle.BUTTON);
        }
        painter.text(statusText(), x, y, frame.wholeUnits(2), TitleStyle.TEXT);
    }

    private String statusText() {
        if (packs.isPending()) {
            double progress = packs.progress();
            return progress < 0 ? "Включаю..." : "Скачано " + (int) (progress * 100) + "% из "
                    + (packs.totalBytes() >> BYTES_PER_MEGABYTE_SHIFT) + " МБ";
        }
        if (!packs.isEnabled()) {
            return "Пак поставит сервер при входе";
        }
        return packs.isActive() ? "Включён" : "Скачается с сервера при входе";
    }

    private record Card(TitleButton button, PackVariant kind, TitlePicture picture, String description) {
    }
}
