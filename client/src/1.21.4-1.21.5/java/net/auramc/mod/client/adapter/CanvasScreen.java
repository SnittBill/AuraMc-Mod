package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class CanvasScreen extends Screen {

    protected CanvasScreen(String title) {
        super(Component.literal(title));
    }

    protected abstract void draw(GuiCanvas canvas, int mouseX, int mouseY, float partialTick);

    protected abstract void movePointer(double x, double y);

    protected abstract boolean press(PointerPress press);

    protected abstract void release(int button);

    protected abstract void scroll(int direction);

    protected abstract boolean pressKey(KeyPress press);

    protected boolean releaseKey(KeyPress press) {
        return false;
    }

    protected boolean typeCharacter(TypedCharacter character) {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        try (GuiCanvas canvas = new GuiCanvas(graphics)) {
            draw(canvas, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        movePointer(x, y);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return press(new PointerPress(x, y, button));
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        movePointer(x, y);
        release(button);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY != 0) {
            scroll(scrollY > 0 ? 1 : -1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return pressKey(new KeyPress(key, scanCode, modifiers));
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        return releaseKey(new KeyPress(key, scanCode, modifiers));
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return typeCharacter(new TypedCharacter(character, modifiers));
    }
}
