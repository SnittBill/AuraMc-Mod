package net.auramc.mod.menu;

final class HoverHint {

    private static final long LIFETIME_MS = 700;

    private Zone zone;
    private long expiresAt;

    void show(Zone hovered) {
        zone = hovered != null && hovered.isButton() ? hovered : null;
        expiresAt = System.currentTimeMillis() + LIFETIME_MS;
    }

    void clear() {
        zone = null;
    }

    Zone current() {
        if (zone != null && System.currentTimeMillis() > expiresAt) {
            zone = null;
        }
        return zone;
    }
}
