package net.auramc.mod.hud;

import net.auramc.mod.draw.Area;

public final class HudElement {

    private static final long VISIBLE_MS = 500;

    private final HudId id;
    private HudBounds bounds;
    private int slot;
    private double x;
    private double y;
    private double size;
    private long drawnAt;

    HudElement(HudId id) {
        this.id = id;
    }

    void update(HudBounds newBounds, int newSlot, HudPlacement placement) {
        bounds = newBounds;
        slot = newSlot;
        drawnAt = System.currentTimeMillis();
        if (placement == null) {
            size = 1;
            x = bounds.x();
            y = bounds.y();
        } else {
            size = placement.size;
            x = Math.round(placement.x * Math.max(0, bounds.freeWidth(size)));
            y = Math.round(placement.y * Math.max(0, bounds.freeHeight(size)));
        }
    }

    boolean isVisible() {
        return System.currentTimeMillis() - drawnAt < VISIBLE_MS;
    }

    HudBounds bounds() {
        return bounds;
    }

    int slot() {
        return slot;
    }

    public HudId id() {
        return id;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double size() {
        return size;
    }

    public double width() {
        return bounds.width() * size;
    }

    public double height() {
        return bounds.height() * size;
    }

    public Area area() {
        return Area.ofSize(x, y, width(), height());
    }
}
