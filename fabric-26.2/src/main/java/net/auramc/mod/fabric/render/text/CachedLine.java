package net.auramc.mod.fabric.render.text;

import net.auramc.mod.fabric.mixin.gui.GuiGraphicsAccessor;
import net.auramc.mod.fabric.platform.ResourceState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

public final class CachedLine {

    private static final int LINE_Y = 3;
    private static final int WHITE = -1;

    private final Component text;
    private final boolean shadow;
    private final ResourceState resources;
    private @Nullable GuiTextRenderState prepared;
    private int preparedWidth;
    private int preparedGeneration;

    public CachedLine(Component text, boolean shadow, ResourceState resources) {
        this.text = text;
        this.shadow = shadow;
        this.resources = resources;
    }

    public static GuiTextRenderState prepare(Component text, int lineWidth, int guiWidth, boolean shadow, Font font) {
        return new GuiTextRenderState(font, text.getVisualOrderText(), new Matrix3x2f(),
                guiWidth / 2 - lineWidth / 2, LINE_Y, WHITE, 0, shadow, false, null);
    }

    public void draw(GuiGraphicsExtractor graphics, Font font) {
        int width = graphics.guiWidth();
        if (prepared == null || preparedWidth != width || preparedGeneration != resources.generation()) {
            preparedWidth = width;
            preparedGeneration = resources.generation();
            prepared = prepare(text, font.width(text), width, shadow, font);
        }
        ((GuiGraphicsAccessor) graphics).auramc$renderState().addText(prepared);
    }
}
