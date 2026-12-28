package net.auramc.mod.title;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Panels;

final class TitleWidgets {

    private static final double LINE_WIDTH = 2;
    private static final double ROW_TEXT_SIZE = 3;
    private static final int VALUE_SPACING = 6;

    private final TitleFrame frame;
    private final TitleButtons buttons;

    TitleWidgets(TitleFrame frame, TitleButtons buttons) {
        this.frame = frame;
        this.buttons = buttons;
    }

    TitleFrame frame() {
        return frame;
    }

    double place(TitleButton button, Area area) {
        return buttons.place(button, area, frame.step());
    }

    void plate(Area area, int fill, int line) {
        double lineWidth = frame.wholeUnits(LINE_WIDTH);
        double notch = 2 * lineWidth;
        Painter painter = frame.painter();
        Panels.fill(painter, area.left(), area.top(), area.width(), area.height(), notch, fill);
        Panels.outline(painter, area.left(), area.top(), area.width(), area.height(), notch, lineWidth, line);
    }

    double row(TitleButton button, String name, RowValue value, double y) {
        Area area = rowArea(y);
        double glow = place(button, area);
        plate(area, Colors.mix(TitleStyle.PANEL, TitleStyle.PANEL_HOVERED, glow),
                Colors.mix(TitleStyle.LINE, TitleStyle.LINE_HOVERED, glow));
        double size = rowTextSize(name, value.text(), area.width());
        double textY = centeredTextY(area, size);
        frame.painter().text(name, rowTextX(area, glow), textY, size, TitleStyle.TEXT);
        frame.painter().text(value.text(), rowValueX(area, value.text(), size), textY, size, value.color());
        return nextY(area);
    }

    double highlightedRow(TitleButton button, String name, String value, double progress, double y) {
        Area area = rowArea(y);
        double glow = place(button, area);
        plate(area, Colors.mix(TitleStyle.GOLD, TitleStyle.GOLD_HOVERED, glow), TitleStyle.GOLD_LINE);
        double line = frame.wholeUnits(LINE_WIDTH);
        if (progress > 0) {
            frame.painter().fill(area.left() + 4 * line, area.bottom() - 5 * line,
                    Math.round((area.width() - 8 * line) * progress), 3 * line, TitleStyle.GOLD_PROGRESS);
        }
        double size = rowTextSize(name, value, area.width());
        double textY = centeredTextY(area, size);
        frame.painter().plainText(name, rowTextX(area, glow), textY, size, TitleStyle.TEXT_DARK);
        frame.painter().plainText(value, rowValueX(area, value, size), textY, size, TitleStyle.TEXT_DARK);
        return nextY(area);
    }

    private Area rowArea(double y) {
        return Area.ofSize(frame.units(TitleStyle.LEFT), y, frame.units(TitleStyle.WIDTH),
                frame.units(TitleStyle.ROW_HEIGHT));
    }

    private double rowTextX(Area area, double glow) {
        return area.left() + frame.units(TitleStyle.PADDING + TitleStyle.HOVER_SHIFT * glow);
    }

    private double rowValueX(Area area, String value, double size) {
        return area.right() - frame.units(TitleStyle.PADDING) - (frame.painter().textWidth(value) - 1) * size;
    }

    private double rowTextSize(String name, String value, double width) {
        double size = frame.wholeUnits(ROW_TEXT_SIZE);
        double available = width - frame.units(2 * TitleStyle.PADDING + TitleStyle.HOVER_SHIFT);
        int textWidth = frame.painter().textWidth(name) + frame.painter().textWidth(value) + VALUE_SPACING;
        while (size > 1 && !value.isEmpty() && textWidth * size > available) {
            size--;
        }
        return size;
    }

    static double centeredTextY(Area area, double size) {
        return area.top() + Math.round((area.height() - TitleStyle.GLYPH_HEIGHT * size) / 2);
    }

    private double nextY(Area area) {
        return area.bottom() + frame.units(TitleStyle.GAP);
    }

    record RowValue(String text, int color) {

        static final RowValue NONE = new RowValue("", TitleStyle.TEXT);

        static RowValue toggled(String text, boolean on) {
            return new RowValue(text, on ? TitleStyle.GOLD : TitleStyle.TEXT_MUTED);
        }
    }
}
