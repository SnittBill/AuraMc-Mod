package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.KeyEvent;

public record KeyPress(KeyEvent event) {

    public int key() {
        return event.key();
    }

    public boolean hasShift() {
        return event.hasShiftDown();
    }

    public boolean isPaste() {
        return event.isPaste();
    }

    public boolean isSelectAll() {
        return event.isSelectAll();
    }

    public InputConstants.Key input() {
        return InputConstants.getKey(event);
    }

    public boolean matches(KeyMapping mapping) {
        return mapping.matches(event);
    }

    public void passTo(GuiEventListener target) {
        target.keyPressed(event);
    }
}
