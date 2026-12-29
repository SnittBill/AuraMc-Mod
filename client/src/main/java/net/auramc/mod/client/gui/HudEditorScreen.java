package net.auramc.mod.client.gui;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.adapter.CanvasScreen;
import net.auramc.mod.client.adapter.GuiCanvas;
import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.client.adapter.PointerPress;
import net.auramc.mod.draw.Canvas;
import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.hud.HudLayoutEditor;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends CanvasScreen {

    private final HudLayoutEditor editor;

    public HudEditorScreen(HudLayout layout) {
        super(AuraMc.NETWORK_NAME);
        editor = new HudLayoutEditor(layout);
    }

    @Override
    protected void draw(GuiCanvas canvas, int mouseX, int mouseY, float partialTick) {
        canvas.nextLayer();
        editor.draw(canvas.painter());
    }

    @Override
    protected void movePointer(double x, double y) {
        Canvas canvas = WindowView.canvas();
        editor.movePointer(x * canvas.windowWidth() / canvas.guiWidth(), y * canvas.windowHeight() / canvas.guiHeight());
    }

    @Override
    protected boolean press(PointerPress press) {
        movePointer(press.x(), press.y());
        if (press.button() <= GLFW.GLFW_MOUSE_BUTTON_RIGHT && editor.press(press.button())) {
            onClose();
        }
        return true;
    }

    @Override
    protected void release(int button) {
        editor.release();
    }

    @Override
    protected void scroll(int direction) {
        editor.scroll(direction);
    }

    @Override
    protected boolean pressKey(KeyPress press) {
        boolean closing = press.key() == GLFW.GLFW_KEY_ESCAPE || press.key() == GLFW.GLFW_KEY_ENTER;
        if (closing || press.matches(Minecraft.getInstance().options.keyInventory)) {
            onClose();
        }
        return true;
    }

    @Override
    public void removed() {
        editor.close();
    }
}
