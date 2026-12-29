package net.auramc.mod.client.render.text;

import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.PreparedText;
import net.auramc.mod.client.platform.ResourceState;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class CachedLine {

    private static final int LINE_Y = 3;

    private final Component text;
    private final boolean shadow;
    private final ResourceState resources;
    private @Nullable PreparedText prepared;
    private int preparedWidth;
    private int preparedGeneration;

    public CachedLine(Component text, boolean shadow, ResourceState resources) {
        this.text = text;
        this.shadow = shadow;
        this.resources = resources;
    }

    public static PreparedText prepare(Component text, int lineWidth, int guiWidth, boolean shadow, Font font) {
        return PreparedText.line(font, text.getVisualOrderText(), guiWidth / 2 - lineWidth / 2, LINE_Y, shadow);
    }

    public void draw(GuiCanvas canvas, Font font) {
        int width = canvas.width();
        if (prepared == null || preparedWidth != width || preparedGeneration != resources.generation()) {
            preparedWidth = width;
            preparedGeneration = resources.generation();
            prepared = prepare(text, font.width(text), width, shadow, font);
        }
        canvas.draw(prepared);
    }
}
