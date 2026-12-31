package net.auramc.mod.title;

import net.auramc.mod.draw.Area;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class TitleButtons {

    private static final double GLOW_EASING = 16;

    private final List<PlacedButton> placed = new ArrayList<>();
    private final Map<TitleButton, Double> glow = new EnumMap<>(TitleButton.class);
    private TitleButton focused;
    private double pointerX = -1;
    private double pointerY = -1;

    void movePointer(double x, double y) {
        if (x != pointerX || y != pointerY) {
            focused = null;
        }
        pointerX = x;
        pointerY = y;
    }

    double pointerX() {
        return pointerX;
    }

    double pointerY() {
        return pointerY;
    }

    void beginFrame() {
        placed.clear();
    }

    void reset() {
        placed.clear();
        focused = null;
    }

    double place(TitleButton button, Area area, double step) {
        PlacedButton placedButton = new PlacedButton(button, area);
        placed.add(placedButton);
        double target = isActive(placedButton) ? 1 : 0;
        double current = glow.getOrDefault(button, 0.0);
        double next = current + (target - current) * (1 - Math.exp(-step * GLOW_EASING));
        glow.put(button, next);
        return next;
    }

    Optional<TitleButton> focused() {
        return Optional.ofNullable(focused);
    }

    Optional<TitleButton> active() {
        return placed.stream().filter(this::isActive).map(PlacedButton::button).findFirst();
    }

    private boolean isActive(PlacedButton button) {
        return focused != null ? button.button() == focused : button.area().contains(pointerX, pointerY);
    }

    void moveFocus(int direction) {
        if (placed.isEmpty()) {
            return;
        }
        List<TitleButton> order = placed.stream().map(PlacedButton::button).toList();
        int start = direction > 0 ? -1 : order.size();
        int current = active().map(order::indexOf).orElse(start);
        focused = order.get(Math.floorMod(current + direction, order.size()));
    }

    private record PlacedButton(TitleButton button, Area area) {
    }
}
