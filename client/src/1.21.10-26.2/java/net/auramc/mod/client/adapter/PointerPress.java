package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;

public record PointerPress(MouseButtonEvent event, boolean doubleClick) {

    public double x() {
        return event.x();
    }

    public double y() {
        return event.y();
    }

    public int button() {
        return event.button();
    }

    public void passTo(GuiEventListener target) {
        target.mouseClicked(event, doubleClick);
    }
}
