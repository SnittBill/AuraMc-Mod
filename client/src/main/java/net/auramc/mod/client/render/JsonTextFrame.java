package net.auramc.mod.client.render;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.client.render.hud.HudContext;
import net.auramc.mod.client.render.text.CachedLine;
import net.auramc.mod.client.render.text.CustomFonts;
import net.minecraft.client.gui.Font;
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
    public void draw(GuiCanvas canvas, Font font) {
        line.draw(canvas, font);
    }

    @Override
    public void drawMoved(GuiCanvas canvas, Font font, int dx, int dy) {
        line.draw(canvas, font);
    }

    @Override
    public void drawHud(GuiCanvas canvas, HudContext context) {
        hudLine.draw(canvas, context.font());
    }
}
