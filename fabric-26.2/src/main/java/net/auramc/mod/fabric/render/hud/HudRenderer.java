package net.auramc.mod.fabric.render.hud;

import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.fabric.render.ClientFrame;
import net.auramc.mod.fabric.render.WindowPainter;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.session.AuraSession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Collection;

public final class HudRenderer {

    private final AuraSession session;
    private final HudLayout layout;
    private final ResourceState resources;

    public HudRenderer(AuraSession session, HudLayout layout, ResourceState resources) {
        this.session = session;
        this.layout = layout;
        this.resources = resources;
    }

    public int draw(GuiGraphicsExtractor graphics) {
        if (!resources.isServerPackLoaded()) {
            return 0;
        }
        HudContext context = new HudContext(Minecraft.getInstance().font, layout, session.abilityKeys());
        graphics.nextStratum();
        session.drawMinimap(new WindowPainter(graphics));
        Collection<Frame> frames = session.hudFrames();
        for (Frame frame : frames) {
            graphics.nextStratum();
            ((ClientFrame) frame).drawHud(graphics, context);
        }
        return frames.size();
    }
}
