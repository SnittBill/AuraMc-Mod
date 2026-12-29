package net.auramc.mod.client.adapter;

import net.auramc.mod.protocol.Protocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AuraPayload(byte[] data) implements CustomPacketPayload {

    private static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath(Protocol.CHANNEL_NAMESPACE,
            Protocol.CHANNEL_PATH);
    private static final CustomPacketPayload.Type<AuraPayload> TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static boolean isOwnChannel(ResourceLocation channel) {
        return CHANNEL.equals(channel);
    }

    public static <T extends FriendlyByteBuf> StreamCodec<T, AuraPayload> codec(int maxSize) {
        return CustomPacketPayload.codec((payload, buffer) -> buffer.writeBytes(payload.data),
                buffer -> read(maxSize, buffer));
    }

    private static AuraPayload read(int maxSize, FriendlyByteBuf buffer) {
        int size = buffer.readableBytes();
        if (size > maxSize) {
            throw new IllegalArgumentException("Payload of " + size + " bytes is too large");
        }
        byte[] data = new byte[size];
        buffer.readBytes(data);
        return new AuraPayload(data);
    }

    @Override
    public CustomPacketPayload.Type<AuraPayload> type() {
        return TYPE;
    }
}
