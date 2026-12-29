package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.lwjgl.glfw.GLFW;

public record KeyPress(int key, int scanCode, int modifiers) {

    public boolean hasShift() {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }

    public InputConstants.Key input() {
        return InputConstants.getKey(key, scanCode);
    }

    public boolean matches(KeyMapping mapping) {
        return mapping.matches(key, scanCode);
    }

    public void passTo(GuiEventListener target) {
        target.keyPressed(key, scanCode, modifiers);
    }
}
