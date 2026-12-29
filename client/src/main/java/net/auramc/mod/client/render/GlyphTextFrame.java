package net.auramc.mod.client.render;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.client.render.hud.HudContext;
import net.auramc.mod.client.render.hud.HudParts;
import net.auramc.mod.client.render.text.CachedLine;
import net.auramc.mod.client.render.text.CustomFonts;
import net.auramc.mod.client.render.text.StyledRun;
import net.minecraft.client.gui.Font;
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
    public void draw(GuiCanvas canvas, Font font) {
        drawMoved(canvas, font, 0, 0);
    }

    @Override
    public void drawMoved(GuiCanvas canvas, Font font, int dx, int dy) {
        if (dx != lineX || dy != lineY) {
            lineX = dx;
            lineY = dy;
            line = new CachedLine(StyledRun.join(runs, run -> run.componentMovedBy(dx, dy)), false, resources);
        }
        line.draw(canvas, font);
    }

    @Override
    public void drawHud(GuiCanvas canvas, HudContext context) {
        if (hudParts != null) {
            hudParts.draw(canvas, context);
        } else {
            hudLine.draw(canvas, context.font());
        }
    }
}
