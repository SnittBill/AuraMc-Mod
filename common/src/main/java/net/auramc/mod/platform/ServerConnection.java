package net.auramc.mod.platform;

import net.auramc.mod.protocol.PacketWriter;

@FunctionalInterface
public interface ServerConnection {

    void send(PacketWriter message);
}
