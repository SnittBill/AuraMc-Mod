package net.auramc.mod.map;

import net.auramc.mod.protocol.PacketReader;

public record Sector(double minX, double minZ, double maxX, double maxZ, int owner) {

    static Sector read(PacketReader in) {
        return new Sector(in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readUnsignedByte());
    }
}
