package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.components.events.GuiEventListener;

public record PointerPress(double x, double y, int button) {

    public void passTo(GuiEventListener target) {
        target.mouseClicked(x, y, button);
    }
}
