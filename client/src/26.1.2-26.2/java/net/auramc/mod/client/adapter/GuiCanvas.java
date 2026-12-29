package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.cursor.CursorType;
import net.auramc.mod.client.mixin.gui.GuiGraphicsAccessor;
import net.auramc.mod.client.render.model.PlacedModel;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.draw.Painter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

import java.util.List;

public final class GuiCanvas {

    private final GuiGraphicsExtractor graphics;
    private final GuiRenderState output;
    private final Painter painter;

    public GuiCanvas(GuiGraphicsExtractor graphics) {
        this.graphics = graphics;
        output = ((GuiGraphicsAccessor) graphics).auramc$renderState();
        painter = new WindowPainter(output);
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
        graphics.nextStratum();
    }

    public void fill(int left, int top, int right, int bottom, int argb) {
        graphics.fill(left, top, right, bottom, argb);
    }

    public void draw(PreparedText text) {
        output.addText(text.state());
    }

    public void draw(Renderable widget, int mouseX, int mouseY, float partialTick) {
        widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    public void drawModels(List<PlacedModel> models, Canvas canvas) {
        double pixelsPerGui = canvas.windowWidth() / canvas.guiWidth();
        output.addPicturesInPictureState(new MenuModelScene(models, (float) canvas.scale(),
                (float) (canvas.toGuiX(0) * pixelsPerGui), (float) (canvas.toGuiY(0) * pixelsPerGui),
                width(), height()));
    }

    void requestCursor(CursorType cursor) {
        graphics.requestCursor(cursor);
    }
}
