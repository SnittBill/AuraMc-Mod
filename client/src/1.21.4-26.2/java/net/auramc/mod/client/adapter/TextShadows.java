package net.auramc.mod.client.adapter;

import net.minecraft.network.chat.Style;

public final class TextShadows {

    private TextShadows() {
    }

    public static Style withColor(Style style, int argb) {
        return style.withShadowColor(argb);
    }
}
