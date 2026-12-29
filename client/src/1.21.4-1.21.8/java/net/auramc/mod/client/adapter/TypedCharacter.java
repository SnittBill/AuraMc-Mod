package net.auramc.mod.client.adapter;

import net.minecraft.client.gui.components.events.GuiEventListener;

public record TypedCharacter(char character, int modifiers) {

    public boolean passTo(GuiEventListener target) {
        return target.charTyped(character, modifiers);
    }
}
