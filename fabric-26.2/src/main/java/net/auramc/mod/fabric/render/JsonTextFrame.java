package net.auramc.mod.fabric.render;

import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.fabric.render.hud.HudContext;
import net.auramc.mod.fabric.render.text.CachedLine;
import net.auramc.mod.fabric.render.text.CustomFonts;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class JsonTextFrame implements ClientFrame {

    private final Component text;
    private final CachedLine line;
    private final CachedLine hudLine;

    JsonTextFrame(Component text, ResourceState resources) {
        this.text = text;
        line = new CachedLine(text, false, resources);
        hudLine = new CachedLine(text, true, resources);
    }

    @Override
    public boolean hasFonts() {
        return CustomFonts.isAvailable(text);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, Font font) {
        line.draw(graphics, font);
    }

    @Override
    public void drawMoved(GuiGraphicsExtractor graphics, Font font, int dx, int dy) {
        line.draw(graphics, font);
    }

    @Override
    public void drawHud(GuiGraphicsExtractor graphics, HudContext context) {
        hudLine.draw(graphics, context.font());
    }
}
