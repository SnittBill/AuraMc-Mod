package net.auramc.mod.fabric.network;

import net.auramc.mod.platform.ServerConnection;
import net.auramc.mod.protocol.PacketWriter;
import net.auramc.mod.protocol.Protocol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;

public final class AuraChannel implements ServerConnection {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Protocol.CHANNEL_NAMESPACE, Protocol.CHANNEL_PATH);

    @Override
    public void send(PacketWriter message) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener != null) {
            listener.send(new ServerboundCustomPayloadPacket(new AuraPayload(ID, message.toByteArray())));
        }
    }
}
