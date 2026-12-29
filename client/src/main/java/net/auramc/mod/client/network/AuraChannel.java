package net.auramc.mod.client.network;

import net.auramc.mod.client.adapter.AuraPayload;
import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.protocol.PacketWriter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

public final class AuraChannel implements ServerConnection {

    @Override
    public void send(PacketWriter message) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener != null) {
            listener.send(new ServerboundCustomPayloadPacket(new AuraPayload(message.toByteArray())));
        }
    }
}
