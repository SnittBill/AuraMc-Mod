package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.adapter.GlyphBounds;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.Optional;

record PanelGlyphs(FormattedCharSequence text, int x, int width, int layer, int top, int height) {

    private static final int LAYER_SHIFT = 13;
    private static final int LAYER_ORIGIN = 4102;

    static Optional<PanelGlyphs> measure(Component component, int x, int width, Font font) {
        FormattedCharSequence text = component.getVisualOrderText();
        return GlyphBounds.measure(font, text).map(bounds -> {
            int layer = bounds.top() >> LAYER_SHIFT;
            int top = bounds.top() - (layer << LAYER_SHIFT) - LAYER_ORIGIN;
            return new PanelGlyphs(text, x, width, layer, top, bounds.height());
        });
    }

    int textY() {
        return -(layer << LAYER_SHIFT) - LAYER_ORIGIN;
    }
}
