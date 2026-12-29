package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class WindowCursor {

    private static final long DEFAULT = 0;

    private long current = DEFAULT;

    public void show(GuiCanvas canvas, long wanted) {
        if (wanted != current) {
            current = wanted;
            GLFW.glfwSetCursor(Minecraft.getInstance().getWindow().getWindow(), wanted);
        }
    }

    public void reset() {
        if (current != DEFAULT) {
            current = DEFAULT;
            GLFW.glfwSetCursor(Minecraft.getInstance().getWindow().getWindow(), DEFAULT);
        }
    }
}
