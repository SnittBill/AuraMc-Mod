package net.auramc.mod.client.render;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.render.hud.HudContext;
import net.auramc.mod.frame.Frame;
import net.minecraft.client.gui.Font;

public interface ClientFrame extends Frame {

    boolean hasFonts();

    void draw(GuiCanvas canvas, Font font);

    void drawMoved(GuiCanvas canvas, Font font, int dx, int dy);

    void drawHud(GuiCanvas canvas, HudContext context);
}
