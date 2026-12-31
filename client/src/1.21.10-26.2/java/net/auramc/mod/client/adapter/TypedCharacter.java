package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.CharacterEvent;

public record TypedCharacter(CharacterEvent event) {

    public int codePoint() {
        return event.codepoint();
    }

    public boolean passTo(GuiEventListener target) {
        return target.charTyped(event);
    }
}
