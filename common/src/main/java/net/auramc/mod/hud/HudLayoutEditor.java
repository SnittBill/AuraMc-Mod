package net.auramc.mod.hud;

import net.auramc.mod.draw.Area;
import net.auramc.mod.draw.Colors;
import net.auramc.mod.draw.Painter;
import net.auramc.mod.draw.Panels;

import java.util.List;

public final class HudLayoutEditor {

    private static final int LEFT_BUTTON = 0;
    private static final int RIGHT_BUTTON = 1;
    private static final double SNAP_DISTANCE = 7;
    private static final double EDGE_MARGIN = 0.012;
    private static final double MIN_CORNER_REACH = 10;
    private static final double CORNER_REACH_PER_HEIGHT = 1.0 / 90;
    private static final int HOVER_FILL = 0x18FFCC55;

    private final HudLayout layout;
    private final HudEditorDialog dialog = new HudEditorDialog();
    private double pointerX;
    private double pointerY;
    private HudElement held;
    private boolean resizing;
    private double grabX;
    private double grabY;

    public HudLayoutEditor(HudLayout layout) {
        this.layout = layout;
    }

    public void movePointer(double x, double y) {
        pointerX = x;
        pointerY = y;
        if (held == null) {
            return;
        }
        if (resizing) {
            resizeHeld();
        } else {
            moveHeld();
        }
    }

    private void resizeHeld() {
        HudBounds bounds = held.bounds();
        double size = Math.max((pointerX + grabX - held.x()) / bounds.width(),
                (pointerY + grabY - held.y()) / bounds.height());
        layout.move(held, held.x(), held.y(), held.id().snapSize(size));
    }

    private void moveHeld() {
        HudBounds bounds = held.bounds();
        double margin = Math.floor(EDGE_MARGIN * bounds.windowHeight() + 0.5);
        layout.move(held, snap(pointerX - grabX, bounds.windowWidth() - held.width(), margin),
                snap(pointerY - grabY, bounds.windowHeight() - held.height(), margin), held.size());
    }

    private static double snap(double position, double free, double margin) {
        for (double target : new double[]{margin, free - margin, free / 2, 0, free}) {
            if (Math.abs(position - target) <= SNAP_DISTANCE) {
                return target;
            }
        }
        return position;
    }

    public boolean press(int button) {
        if (held == null && button == LEFT_BUTTON) {
            if (dialog.isDoneHovered(pointerX, pointerY)) {
                return true;
            }
            if (dialog.isResetHovered(pointerX, pointerY)) {
                layout.resetAll();
                return false;
            }
        }
        HudElement element = elementUnderPointer();
        if (element == null) {
            return false;
        }
        if (button == RIGHT_BUTTON) {
            layout.reset(element.id());
        } else {
            grab(element);
        }
        return false;
    }

    private void grab(HudElement element) {
        held = element;
        resizing = isPointerOnCorner(element);
        grabX = resizing ? element.x() + element.width() - pointerX : pointerX - element.x();
        grabY = resizing ? element.y() + element.height() - pointerY : pointerY - element.y();
    }

    public void release() {
        held = null;
    }

    public void scroll(int direction) {
        HudElement element = held != null ? held : elementUnderPointer();
        if (element == null || held != null && resizing) {
            return;
        }
        double size = element.id().snapSize(element.size() + direction * element.id().wheelStep());
        if (size == element.size()) {
            return;
        }
        HudBounds bounds = element.bounds();
        double alongX = fraction(element.x(), bounds.freeWidth(element.size()));
        double alongY = fraction(element.y(), bounds.freeHeight(element.size()));
        layout.move(element, alongX * bounds.freeWidth(size), alongY * bounds.freeHeight(size), size);
        if (held != null) {
            grabX = pointerX - element.x();
            grabY = pointerY - element.y();
        }
    }

    private static double fraction(double position, double free) {
        return free > 0 ? position / free : 0;
    }

    public void close() {
        held = null;
        layout.save();
    }

    private HudElement elementUnderPointer() {
        return layout.visibleElements().stream()
                .filter(element -> element.area().contains(pointerX, pointerY) || isPointerOnCorner(element))
                .reduce((lower, upper) -> upper)
                .orElse(null);
    }

    private boolean isPointerOnCorner(HudElement element) {
        double reach = Math.max(MIN_CORNER_REACH, element.bounds().windowHeight() * CORNER_REACH_PER_HEIGHT);
        return Math.abs(pointerX - element.x() - element.width()) <= reach
                && Math.abs(pointerY - element.y() - element.height()) <= reach;
    }

    public void draw(Painter painter) {
        double scale = Math.max(1, Math.round(painter.height() / 450.0));
        List<HudElement> elements = layout.visibleElements();
        HudElement active = held;
        if (held == null && !dialog.isHovered(pointerX, pointerY)) {
            active = elementUnderPointer();
        }
        for (HudElement element : elements) {
            drawElement(painter, element, element == active, scale);
        }
        if (held == null) {
            dialog.draw(painter, scale, elements.stream().map(HudElement::area).toList(), pointerX, pointerY);
        } else {
            dialog.hide();
        }
    }

    private static void drawElement(Painter painter, HudElement element, boolean active, double scale) {
        int color = active ? Colors.GOLD : Colors.LINE;
        double x = Math.round(element.x() - 2 * scale);
        double y = Math.round(element.y() - 2 * scale);
        double width = Math.round(element.width() + 4 * scale);
        double height = Math.round(element.height() + 4 * scale);
        if (active) {
            painter.fill(x, y, width, height, HOVER_FILL);
        }
        Panels.outline(painter, x, y, width, height, 4 * scale, scale, color);
        double handle = 5 * scale;
        painter.fill(x + width - handle, y + height - handle, handle * 1.6, handle * 1.6, color);
        drawCaption(painter, element, Area.ofSize(x, y, width, height), active ? Colors.GOLD : Colors.TEXT, scale);
    }

    private static void drawCaption(Painter painter, HudElement element, Area frame, int color, double scale) {
        String caption = element.id().title() + " " + Math.round(element.size() * 100) + "%";
        double width = (painter.textWidth(caption) + 12) * scale;
        double height = 16 * scale;
        double x = Math.max(0, Math.min(painter.width() - width, frame.left() + (frame.width() - width) / 2));
        double below = frame.bottom() + 6 * scale;
        double y = below + height > painter.height() ? frame.top() - height - 4 * scale : below;
        Panels.panel(painter, x, y, width, height, scale / 2);
        painter.text(caption, Math.round(x + 6 * scale), Math.round(y + 4 * scale), scale, color);
    }
}
