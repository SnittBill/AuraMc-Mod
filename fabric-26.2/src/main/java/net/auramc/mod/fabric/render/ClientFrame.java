package net.auramc.mod.fabric.render;

import net.auramc.mod.fabric.render.hud.HudContext;
import net.auramc.mod.frame.Frame;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ClientFrame extends Frame {

    boolean hasFonts();

    void draw(GuiGraphicsExtractor graphics, Font font);

    void drawMoved(GuiGraphicsExtractor graphics, Font font, int dx, int dy);

    void drawHud(GuiGraphicsExtractor graphics, HudContext context);
}
