package net.auramc.mod.fabric.render.hud;

import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Panels;

final class AbilityKeyCap {

    private static final double DOT_SIZE = 0.8;
    private static final double MAX_WIDTH = 24;
    private static final int PADDING = 6;
    private static final int MIN_WIDTH = 11;
    private static final int HEIGHT = 11;
    private static final int FILL = 0xF0201538;
    private static final int SELECTED_LINE = 0xFFFFE9A8;
    private static final int SELECTED_TEXT = 0xFF281A00;

    private AbilityKeyCap() {
    }

    static void draw(Painter painter, AbilitySlot slot, String label, double lineLeft, double pixelsPerGui, int guiHeight) {
        double dot = Math.max(1, Math.round(pixelsPerGui * DOT_SIZE));
        int textWidth = painter.textWidth(label) - 1;
        if ((textWidth + PADDING) * dot > MAX_WIDTH * pixelsPerGui && dot > 1) {
            dot--;
        }
        double width = Math.max(MIN_WIDTH, textWidth + PADDING) * dot;
        double height = HEIGHT * dot;
        double x = Math.round((lineLeft + slot.centerX()) * pixelsPerGui - width / 2);
        double y = Math.round((guiHeight - slot.bottomOffset()) * pixelsPerGui - height);
        Panels.fill(painter, x, y, width, height, dot, slot.selected() ? Colors.GOLD : FILL);
        Panels.edges(painter, x, y, width, height, dot, Math.max(1, Math.round(dot / 2)),
                slot.selected() ? SELECTED_LINE : Colors.LINE);
        painter.plainText(label, Math.round(x + (width - textWidth * dot) / 2), y + 2 * dot, dot,
                slot.selected() ? SELECTED_TEXT : Colors.TEXT);
    }
}
