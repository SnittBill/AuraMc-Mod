package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.render.model.PlacedModel;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.Painter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;

import java.util.List;

public final class GuiCanvas implements AutoCloseable {

    private static final float BACKGROUND_DEPTH = -900;
    private static final double FARTHEST_DEPTH = 1;

    private final GuiGraphics graphics;
    private final WindowPainter painter;

    public GuiCanvas(GuiGraphics graphics) {
        this.graphics = graphics;
        painter = new WindowPainter(graphics);
    }

    public int width() {
        return graphics.guiWidth();
    }

    public int height() {
        return graphics.guiHeight();
    }

    public Painter painter() {
        return painter;
    }

    public void nextLayer() {
        flush();
        RenderSystem.getDevice().createCommandEncoder()
                .clearDepthTexture(Minecraft.getInstance().getMainRenderTarget().getDepthTexture(), FARTHEST_DEPTH);
    }

    private void flush() {
        painter.flush();
        graphics.flush();
    }

    public void fill(int left, int top, int right, int bottom, int argb) {
        painter.flush();
        graphics.fill(left, top, right, bottom, argb);
    }

    public void draw(PreparedText text) {
        flush();
        text.draw(graphics);
    }

    public void draw(Renderable widget, int mouseX, int mouseY, float partialTick) {
        flush();
        widget.render(graphics, mouseX, mouseY, partialTick);
    }

    public void drawModels(List<PlacedModel> models, Canvas canvas) {
        nextLayer();
        Lighting.setupForEntityInInventory();
        float guiPerPixel = (float) (canvas.guiWidth() / canvas.windowWidth());
        float scale = (float) canvas.scale() * guiPerPixel;
        for (PlacedModel placed : models) {
            PoseStack poses = new PoseStack();
            poses.mulPose(graphics.pose().last().pose());
            poses.translate((float) canvas.toGuiX(placed.centerX()), (float) canvas.toGuiY(placed.centerY()),
                    placed.background() ? BACKGROUND_DEPTH * guiPerPixel : 0);
            poses.scale(scale, -scale, scale);
            graphics.drawSpecial(buffers -> placed.model().submit(poses, new ModelOutput(buffers)));
        }
        Lighting.setupFor3DItems();
    }

    @Override
    public void close() {
        flush();
    }
}
