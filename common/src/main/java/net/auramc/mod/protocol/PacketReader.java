package net.auramc.mod.protocol;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public final class PacketReader {

    private static final int MAX_INFLATED_BYTES = 8 << 20;
    private static final int MAX_VARINT_BYTES = 5;

    private final ByteBuffer buffer;

    public PacketReader(byte[] data) {
        buffer = ByteBuffer.wrap(data);
    }

    public boolean hasRemaining() {
        return buffer.hasRemaining();
    }

    public int readUnsignedByte() {
        return Byte.toUnsignedInt(buffer.get());
    }

    public int readSignedByte() {
        return buffer.get();
    }

    public boolean readBoolean() {
        return buffer.get() != 0;
    }

    public float readFloat() {
        return buffer.getFloat();
    }

    public long readLong() {
        return buffer.getLong();
    }

    public int readRgb() {
        return readUnsignedByte() << 16 | readUnsignedByte() << 8 | readUnsignedByte();
    }

    public int readArgb() {
        return readUnsignedByte() << 24 | readRgb();
    }

    public int readVarInt() {
        int value = 0;
        for (int i = 0; i < MAX_VARINT_BYTES; i++) {
            int part = readUnsignedByte();
            value |= (part & 0x7F) << (7 * i);
            if ((part & 0x80) == 0) {
                return value;
            }
        }
        throw new IllegalArgumentException("VarInt is too long");
    }

    public int readCount() {
        int count = readVarInt();
        if (count < 0 || count > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid element count: " + count);
        }
        return count;
    }

    public byte[] readBytes(int length) {
        if (length < 0 || length > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid length: " + length);
        }
        byte[] bytes = new byte[length];
        buffer.get(bytes);
        return bytes;
    }

    public String readString() {
        return new String(readBytes(readVarInt()), StandardCharsets.UTF_8);
    }

    public <T> List<T> readList(Function<PacketReader, T> element) {
        int count = readCount();
        List<T> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(element.apply(this));
        }
        return list;
    }

    public byte[] readDeflated() {
        int inflatedLength = readVarInt();
        byte[] deflated = readBytes(readVarInt());
        if (inflatedLength < 0 || inflatedLength > MAX_INFLATED_BYTES) {
            throw new IllegalArgumentException("Invalid inflated length: " + inflatedLength);
        }
        return inflate(deflated, inflatedLength);
    }

    private static byte[] inflate(byte[] deflated, int inflatedLength) {
        byte[] inflated = new byte[inflatedLength];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(deflated);
            int offset = 0;
            while (offset < inflatedLength) {
                int read = inflater.inflate(inflated, offset, inflatedLength - offset);
                if (read == 0) {
                    throw new IllegalArgumentException("Deflated data is truncated");
                }
                offset += read;
            }
            return inflated;
        } catch (DataFormatException e) {
            throw new IllegalArgumentException("Deflated data is corrupted", e);
        } finally {
            inflater.end();
        }
    }
}
