package net.auramc.mod.client.render.hud;

import net.auramc.mod.client.adapter.TextStyles;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

final class HudFonts {

    static final String LEVEL_PANEL_PREFIX = "betterhud:hud_jc2_stats_hud_";
    static final String LEVEL_PANEL_FRAME_SUFFIX = "_image";
    static final String ABILITY_SLOT = "betterhud:hud_ab2_key";
    static final String JETPACK = "betterhud:hud_jet2_ring";
    static final String RUNE = "betterhud:hud_ab2_rune_frame";

    private static final Style SPACE = TextStyles.withFont(Style.EMPTY, "betterhud:space");
    private static final int SPACE_ORIGIN = 0xD0000;

    private HudFonts() {
    }

    static Component space(int width) {
        return Component.literal(Character.toString(SPACE_ORIGIN + width)).withStyle(SPACE);
    }
}
