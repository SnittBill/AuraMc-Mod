package net.auramc.mod.fabric.render.hud;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

final class HudFonts {

    static final String LEVEL_PANEL_PREFIX = "betterhud:hud_jc2_stats_hud_";
    static final String LEVEL_PANEL_FRAME_SUFFIX = "_image";
    static final String ABILITY_SLOT = "betterhud:hud_ab2_key";
    static final String JETPACK = "betterhud:hud_jet2_ring";
    static final String RUNE = "betterhud:hud_ab2_rune_frame";

    private static final Style SPACE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.parse("betterhud:space")));
    private static final int SPACE_ORIGIN = 0xD0000;

    private HudFonts() {
    }

    static Component space(int width) {
        return Component.literal(Character.toString(SPACE_ORIGIN + width)).withStyle(SPACE);
    }
}
