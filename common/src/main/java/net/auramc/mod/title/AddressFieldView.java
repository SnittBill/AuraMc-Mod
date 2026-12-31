package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Painter;

final class AddressFieldView {

    private static final String PLACEHOLDER = "Введи IP";
    private static final double TEXT_SIZE = 3;
    private static final double CARET_WIDTH = 3;
    private static final double CARET_OVERHANG = 6;
    private static final double BLINKS_PER_SECOND = 2;

    private final AddressField field;

    AddressFieldView(AddressField field) {
        this.field = field;
    }

    double draw(TitleWidgets widgets, double y) {
        TitleFrame frame = widgets.frame();
        Painter painter = frame.painter();
        Area area = widgets.rowArea(y);
        widgets.plate(area, TitleStyle.CARD, TitleStyle.LINE_HOVERED);
        double size = frame.wholeUnits(TEXT_SIZE);
        double x = area.left() + frame.units(TitleStyle.PADDING);
        double textY = TitleWidgets.centeredTextY(area, size);
        String text = field.text();
        int capacity = (int) ((area.width() - 2 * frame.units(TitleStyle.PADDING)) / size);
        int first = firstVisible(painter, capacity);
        int last = lastVisible(painter, first, capacity);
        double overhang = frame.units(CARET_OVERHANG);
        double markHeight = TitleStyle.GLYPH_HEIGHT * size + 2 * overhang;
        if (field.isSelected()) {
            double width = painter.textWidth(text.substring(first, last)) * size;
            painter.fill(x - size, textY - overhang, width + size, markHeight, TitleStyle.SELECTION);
        }
        if (text.isEmpty()) {
            painter.text(PLACEHOLDER, x + size, textY, size, TitleStyle.TEXT_MUTED);
        } else {
            painter.text(text.substring(first, last), x, textY, size, TitleStyle.TEXT);
        }
        if (!field.isSelected() && (long) (frame.time() * BLINKS_PER_SECOND) % 2 == 0) {
            boolean atEnd = !text.isEmpty() && field.caret() == text.length();
            double caretX = x + painter.textWidth(text.substring(first, field.caret())) * size - (atEnd ? 0 : size);
            painter.fill(caretX, textY - overhang, frame.wholeUnits(CARET_WIDTH), markHeight, TitleStyle.GOLD);
        }
        return widgets.nextY(area);
    }

    private int firstVisible(Painter painter, int capacity) {
        int first = 0;
        while (painter.textWidth(field.text().substring(first, field.caret())) > capacity) {
            first++;
        }
        return first;
    }

    private int lastVisible(Painter painter, int first, int capacity) {
        int last = field.text().length();
        while (painter.textWidth(field.text().substring(first, last)) > capacity) {
            last--;
        }
        return last;
    }
}
