package net.auramc.mod.frame;

import net.auramc.mod.protocol.PacketReader;

public final class FrameReader {

    private static final int GLYPHS = 0;

    private final FrameFactory factory;

    public FrameReader(FrameFactory factory) {
        this.factory = factory;
    }

    public Frame read(PacketReader in) {
        return in.readUnsignedByte() == GLYPHS
                ? factory.fromGlyphs(GlyphFrame.read(in))
                : factory.fromJson(in.readString());
    }

    public Frame readOptional(PacketReader in) {
        return in.readBoolean() ? read(in) : null;
    }

    public Frame parseJson(String json) {
        return factory.fromJson(json);
    }
}
