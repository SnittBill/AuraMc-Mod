package net.auramc.mod.fabric.gui;

import com.mojang.blaze3d.platform.Window;
import net.auramc.mod.AuraMc;
import net.auramc.mod.fabric.render.WindowPainter;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.hud.HudLayoutEditor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends Screen {

    private final HudLayoutEditor editor;

    public HudEditorScreen(HudLayout layout) {
        super(Component.literal(AuraMc.NETWORK_NAME));
        editor = new HudLayoutEditor(layout);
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
        editor.draw(new WindowPainter(graphics));
    }

    private void movePointer(double guiX, double guiY) {
        Window window = minecraft.getWindow();
        editor.movePointer(guiX * window.getWidth() / window.getGuiScaledWidth(),
                guiY * window.getHeight() / window.getGuiScaledHeight());
    }

    @Override
    public void mouseMoved(double x, double y) {
        movePointer(x, y);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        movePointer(event.x(), event.y());
        if (event.button() <= GLFW.GLFW_MOUSE_BUTTON_RIGHT && editor.press(event.button())) {
            onClose();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        movePointer(event.x(), event.y());
        editor.release();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY != 0) {
            editor.scroll(scrollY > 0 ? 1 : -1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape() || event.key() == GLFW.GLFW_KEY_ENTER || minecraft.options.keyInventory.matches(event)) {
            onClose();
        }
        return true;
    }

    @Override
    public void removed() {
        editor.close();
    }
}
