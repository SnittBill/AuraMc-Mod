package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.client.render.ClientFrame;
import net.auramc.mod.frame.Frame;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.session.AuraSession;
import net.minecraft.client.Minecraft;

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

    public int draw(GuiCanvas canvas) {
        if (!resources.isServerPackLoaded()) {
            return 0;
        }
        HudContext context = new HudContext(Minecraft.getInstance().font, layout, session.abilityKeys());
        canvas.nextLayer();
        session.drawMinimap(canvas.painter());
        Collection<Frame> frames = session.hudFrames();
        for (Frame frame : frames) {
            canvas.nextLayer();
            ((ClientFrame) frame).drawHud(canvas, context);
        }
        return frames.size();
    }
}
