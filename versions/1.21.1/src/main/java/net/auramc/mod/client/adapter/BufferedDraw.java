package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.function.Consumer;

final class BufferedDraw {

    private BufferedDraw() {
    }

    static void run(GuiGraphics graphics, Consumer<MultiBufferSource> drawing) {
        graphics.flush();
        drawing.accept(graphics.bufferSource());
        graphics.flush();
    }
}
