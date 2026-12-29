package net.auramc.mod.client.render.hud;

import net.auramc.mod.hud.HudLayout;
import net.auramc.mod.input.AbilityKeys;
import net.minecraft.client.gui.Font;

public record HudContext(Font font, HudLayout layout, AbilityKeys keys) {
}
