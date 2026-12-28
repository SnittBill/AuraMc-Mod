package net.auramc.mod.frame;

import net.auramc.mod.protocol.PacketReader;

import java.util.List;

public record GlyphFrame(List<GlyphRun> runs) {

    static GlyphFrame read(PacketReader in) {
        List<String> fonts = in.readList(PacketReader::readString);
        return new GlyphFrame(in.readList(run -> GlyphRun.read(run, fonts)));
    }
}
