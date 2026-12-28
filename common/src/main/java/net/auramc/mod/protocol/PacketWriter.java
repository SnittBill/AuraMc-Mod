package net.auramc.mod.protocol;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class PacketWriter {

    private static final int INITIAL_CAPACITY = 64;

    private final ByteArrayOutputStream output = new ByteArrayOutputStream(INITIAL_CAPACITY);

    public PacketWriter(ClientMessage message) {
        output.write(message.id());
    }

    public PacketWriter writeByte(int value) {
        output.write(value);
        return this;
    }

    public PacketWriter writeBoolean(boolean value) {
        return writeByte(value ? 1 : 0);
    }

    public PacketWriter writeFloat(float value) {
        int bits = Float.floatToIntBits(value);
        output.write(bits >>> 24);
        output.write(bits >>> 16);
        output.write(bits >>> 8);
        output.write(bits);
        return this;
    }

    public PacketWriter writeVarInt(int value) {
        int rest = value;
        while ((rest & ~0x7F) != 0) {
            output.write(rest & 0x7F | 0x80);
            rest >>>= 7;
        }
        output.write(rest);
        return this;
    }

    public PacketWriter writeString(String value) {
        byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
        writeVarInt(bytes.length);
        output.write(bytes, 0, bytes.length);
        return this;
    }

    public byte[] toByteArray() {
        return output.toByteArray();
    }
}
