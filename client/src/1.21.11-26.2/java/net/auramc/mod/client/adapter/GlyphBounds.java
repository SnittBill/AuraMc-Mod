package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;

import java.util.Optional;

public record GlyphBounds(int top, int height) {

    public static Optional<GlyphBounds> measure(Font font, FormattedCharSequence text) {
        return Optional.ofNullable(font.prepareText(text, 0, 0, -1, false, false, 0).bounds())
                .map(bounds -> new GlyphBounds(bounds.top(), bounds.height()));
    }
}
