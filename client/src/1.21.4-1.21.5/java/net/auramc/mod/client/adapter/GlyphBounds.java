package net.auramc.mod.client.adapter;

import net.auramc.mod.client.mixin.font.BakedGlyphAccessor;
import net.auramc.mod.client.mixin.font.FontAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.util.FormattedCharSequence;

import java.util.Optional;

public record GlyphBounds(int top, int height) {

    public static Optional<GlyphBounds> measure(Font font, FormattedCharSequence text) {
        Extent extent = new Extent();
        text.accept((index, style, codePoint) -> {
            BakedGlyph glyph = ((FontAccessor) font).auramc$fontSet(style.getFont()).getGlyph(codePoint);
            if (!(glyph instanceof EmptyGlyph)) {
                extent.include((BakedGlyphAccessor) glyph);
            }
            return true;
        });
        return extent.top > extent.bottom
                ? Optional.empty()
                : Optional.of(new GlyphBounds(extent.top, extent.bottom - extent.top));
    }

    private static final class Extent {

        private int top = Integer.MAX_VALUE;
        private int bottom = Integer.MIN_VALUE;

        private void include(BakedGlyphAccessor glyph) {
            top = Math.min(top, (int) Math.floor(glyph.auramc$up()));
            bottom = Math.max(bottom, (int) Math.ceil(glyph.auramc$down()));
        }
    }
}
