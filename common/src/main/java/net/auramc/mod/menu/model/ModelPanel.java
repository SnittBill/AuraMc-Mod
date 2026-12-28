package net.auramc.mod.menu.model;

import net.auramc.mod.protocol.PacketReader;

public record ModelPanel(float centerX, float centerY, float width, float height, int argb) {

    static ModelPanel read(PacketReader in) {
        return new ModelPanel(in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readVarInt());
    }
}
