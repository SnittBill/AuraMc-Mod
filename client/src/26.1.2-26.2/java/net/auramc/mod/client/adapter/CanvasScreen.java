package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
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
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        draw(new GuiCanvas(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public void mouseMoved(double x, double y) {
        movePointer(x, y);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return press(new PointerPress(event, doubleClick));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        movePointer(event.x(), event.y());
        release(event.button());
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
    public boolean keyPressed(KeyEvent event) {
        return pressKey(new KeyPress(event));
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return releaseKey(new KeyPress(event));
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return typeCharacter(new TypedCharacter(event));
    }
}
