package net.auramc.mod.menu;

import net.auramc.mod.protocol.PacketReader;

public record TextField(String hint, float x, float y, float width, float height, int maxLength, String value) {

    public static final int MAX_LENGTH = 200;

    static TextField read(PacketReader in) {
        String hint = in.readString();
        if (!in.hasRemaining()) {
            return new TextField(hint, 0, 0, 0, 0, MAX_LENGTH, "");
        }
        return new TextField(hint, in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(),
                Math.clamp(in.readVarInt(), 1, MAX_LENGTH), in.readString());
    }

    public boolean isPlaced() {
        return width > 0;
    }
}
