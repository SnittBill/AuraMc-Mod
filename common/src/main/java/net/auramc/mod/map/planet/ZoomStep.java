package net.auramc.mod.map.planet;

import net.auramc.mod.protocol.PacketReader;

record ZoomStep(double scaleX, double scaleZ) {

    static ZoomStep read(PacketReader in) {
        return new ZoomStep(in.readFloat(), in.readFloat());
    }
}
