package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.texture.AbstractTexture;

public final class PlayerSkins {

    private PlayerSkins() {
    }

    public static AbstractTexture texture(PlayerInfo player) {
        return Minecraft.getInstance().getTextureManager().getTexture(player.getSkin().body().texturePath());
    }
}
