package net.auramc.mod.frame;

public interface FrameFactory {

    Frame fromGlyphs(GlyphFrame glyphs);

    Frame fromJson(String json);

    boolean hasFonts(Frame frame);
}
