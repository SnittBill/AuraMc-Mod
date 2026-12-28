package net.auramc.mod.menu;

import net.auramc.mod.protocol.PacketReader;

public record Zone(String id, float x, float y, float width, float height) {

    private static final float MAX_BUTTON_WIDTH = 880;
    private static final float MAX_BUTTON_HEIGHT = 560;

    static Zone read(PacketReader in) {
        return new Zone(in.readString(), in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat());
    }

    static Zone readUnnamed(PacketReader in) {
        return new Zone("", in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat());
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= x && pointX < x + width && pointY >= y && pointY < y + height;
    }

    boolean isButton() {
        return width < MAX_BUTTON_WIDTH && height < MAX_BUTTON_HEIGHT;
    }
}
