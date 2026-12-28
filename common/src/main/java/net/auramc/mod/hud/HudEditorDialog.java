package net.auramc.mod.hud;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Panels;

import java.util.List;

final class HudEditorDialog {

    private static final String TITLE = "НАСТРОЙКА ЭКРАНА";
    private static final String RESET = "СБРОСИТЬ";
    private static final String DONE = "ГОТОВО";
    private static final List<String> HELP = List.of(
            "Тащи мышью - переставить",
            "Колесо или угол рамки - размер",
            "ПКМ - вернуть на место");

    private static final double WIDTH = 236;
    private static final double HEIGHT = 118;
    private static final double BUTTON_WIDTH = 100;
    private static final double BUTTON_HEIGHT = 22;
    private static final double BUTTON_MARGIN_X = 14;
    private static final double BUTTON_MARGIN_Y = 12;
    private static final double[][] POSITIONS = {{0.5, 0.5}, {0.5, 0.06}, {0.5, 0.8}, {0.05, 0.5}, {0.95, 0.5}};

    private static final int GOLD_HOVERED = 0xFFFFE09A;
    private static final int BUTTON = 0xFF2C2148;
    private static final int BUTTON_HOVERED = 0xFF4A3670;
    private static final Area HIDDEN = new Area(0, 0, 0, 0);

    private Area resetButton = HIDDEN;
    private Area doneButton = HIDDEN;

    void hide() {
        resetButton = HIDDEN;
        doneButton = HIDDEN;
    }

    boolean isResetHovered(double x, double y) {
        return resetButton.contains(x, y);
    }

    boolean isDoneHovered(double x, double y) {
        return doneButton.contains(x, y);
    }

    boolean isHovered(double x, double y) {
        return isResetHovered(x, y) || isDoneHovered(x, y);
    }

    void draw(Painter painter, double scale, List<Area> occupied, double pointerX, double pointerY) {
        Area area = findPlace(painter, WIDTH * scale, HEIGHT * scale, occupied);
        Panels.panel(painter, area.left(), area.top(), area.width(), area.height(), 1.5 * scale);
        drawCentered(painter, TITLE, area, 12 * scale, 1.5 * scale, Colors.LAVENDER);
        for (int i = 0; i < HELP.size(); i++) {
            int color = i == 0 || occupied.isEmpty() ? Colors.TEXT : Colors.TEXT_MUTED;
            drawCentered(painter, HELP.get(i), area, (34 + 14 * i) * scale, scale, color);
        }
        double buttonWidth = BUTTON_WIDTH * scale;
        double buttonHeight = BUTTON_HEIGHT * scale;
        double y = area.bottom() - buttonHeight - BUTTON_MARGIN_Y * scale;
        double margin = BUTTON_MARGIN_X * scale;
        resetButton = Area.ofSize(area.left() + margin, y, buttonWidth, buttonHeight);
        doneButton = Area.ofSize(area.right() - margin - buttonWidth, y, buttonWidth, buttonHeight);
        drawResetButton(painter, scale, isResetHovered(pointerX, pointerY));
        drawDoneButton(painter, scale, isDoneHovered(pointerX, pointerY));
    }

    private static Area findPlace(Painter painter, double width, double height, List<Area> occupied) {
        Area best = null;
        double leastOverlap = Double.MAX_VALUE;
        for (double[] position : POSITIONS) {
            Area area = Area.ofSize(Math.round((painter.width() - width) * position[0]),
                    Math.round((painter.height() - height) * position[1]), width, height);
            double overlap = occupied.stream().mapToDouble(area::overlap).sum();
            if (overlap < leastOverlap) {
                leastOverlap = overlap;
                best = area;
            }
        }
        return best;
    }

    private static void drawCentered(Painter painter, String text, Area area, double offsetY, double scale, int color) {
        double x = area.left() + (area.width() - painter.textWidth(text) * scale) / 2;
        painter.text(text, Math.round(x), Math.round(area.top() + offsetY), scale, color);
    }

    private void drawResetButton(Painter painter, double scale, boolean hovered) {
        fillButton(painter, resetButton, scale, hovered ? BUTTON_HOVERED : BUTTON);
        Panels.outline(painter, resetButton.left(), resetButton.top(), resetButton.width(), resetButton.height(),
                2 * scale, Math.max(1, scale / 2), Colors.LINE);
        drawLabel(painter, resetButton, RESET, scale, Colors.TEXT);
    }

    private void drawDoneButton(Painter painter, double scale, boolean hovered) {
        fillButton(painter, doneButton, scale, hovered ? GOLD_HOVERED : Colors.GOLD);
        drawLabel(painter, doneButton, DONE, scale, Colors.TEXT_DARK);
    }

    private static void fillButton(Painter painter, Area button, double scale, int color) {
        Panels.fill(painter, button.left(), button.top(), button.width(), button.height(), 2 * scale, color);
    }

    private static void drawLabel(Painter painter, Area button, String label, double scale, int color) {
        double width = (painter.textWidth(label) - 1) * scale;
        painter.plainText(label, Math.round(button.left() + (button.width() - width) / 2),
                Math.round(button.top() + 7 * scale), scale, color);
    }
}
