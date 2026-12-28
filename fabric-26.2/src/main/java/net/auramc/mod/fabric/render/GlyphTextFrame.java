package net.auramc.mod.fabric.render;

import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.fabric.render.hud.HudContext;
import net.auramc.mod.fabric.render.hud.HudParts;
import net.auramc.mod.fabric.render.text.CachedLine;
import net.auramc.mod.fabric.render.text.CustomFonts;
import net.auramc.mod.fabric.render.text.StyledRun;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

final class GlyphTextFrame implements ClientFrame {

    private final List<StyledRun> runs;
    private final @Nullable HudParts hudParts;
    private final ResourceState resources;
    private final Component text;
    private final CachedLine hudLine;
    private CachedLine line;
    private int lineX;
    private int lineY;

    GlyphTextFrame(List<StyledRun> runs, @Nullable HudParts hudParts, ResourceState resources) {
        this.runs = runs;
        this.hudParts = hudParts;
        this.resources = resources;
        text = StyledRun.join(runs, StyledRun::component);
        line = new CachedLine(text, false, resources);
        hudLine = new CachedLine(text, true, resources);
    }

    @Override
    public boolean hasFonts() {
        return CustomFonts.isAvailable(text);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, Font font) {
        drawMoved(graphics, font, 0, 0);
    }

    @Override
    public void drawMoved(GuiGraphicsExtractor graphics, Font font, int dx, int dy) {
        if (dx != lineX || dy != lineY) {
            lineX = dx;
            lineY = dy;
            line = new CachedLine(StyledRun.join(runs, run -> run.componentMovedBy(dx, dy)), false, resources);
        }
        line.draw(graphics, font);
    }

    @Override
    public void drawHud(GuiGraphicsExtractor graphics, HudContext context) {
        if (hudParts != null) {
            hudParts.draw(graphics, context);
        } else {
            hudLine.draw(graphics, context.font());
        }
    }
}
