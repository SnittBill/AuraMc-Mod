package net.auramc.mod.fabric.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AuraPayload(Identifier id, byte[] data) implements CustomPacketPayload {

    public static <T extends FriendlyByteBuf> StreamCodec<T, AuraPayload> codec(Identifier id, int maxSize) {
        return CustomPacketPayload.codec((payload, buffer) -> buffer.writeBytes(payload.data),
                buffer -> read(id, maxSize, buffer));
    }

    private static AuraPayload read(Identifier id, int maxSize, FriendlyByteBuf buffer) {
        int size = buffer.readableBytes();
        if (size > maxSize) {
            throw new IllegalArgumentException("Payload of " + size + " bytes is too large");
        }
        byte[] data = new byte[size];
        buffer.readBytes(data);
        return new AuraPayload(id, data);
    }

    @Override
    public Type<AuraPayload> type() {
        return new Type<>(id);
    }
}
