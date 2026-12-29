package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class CenteredEditBox extends EditBox {

    private static final int CARET_WIDTH = 4;

    private final Font font;
    private final int centerX;

    public CenteredEditBox(Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, message);
        this.font = font;
        centerX = x + width / 2;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        setX(centerX - Math.min(getWidth(), font.width(getValue()) + CARET_WIDTH) / 2);
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }
}
