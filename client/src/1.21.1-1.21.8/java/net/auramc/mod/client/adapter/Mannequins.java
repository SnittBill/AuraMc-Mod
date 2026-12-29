package net.auramc.mod.client.adapter;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;

import java.util.function.Supplier;

public final class Mannequins {

    private Mannequins() {
    }

    public static LivingEntity ofViewer() {
        LocalPlayer player = Minecraft.getInstance().player;
        return create(player.getGameProfile(), player::getSkin);
    }

    public static LivingEntity ofSkin(String texture) {
        GameProfile profile = ItemComponents.profile(texture);
        return create(profile, Minecraft.getInstance().getSkinManager().lookupInsecure(profile));
    }

    private static LivingEntity create(GameProfile profile, Supplier<PlayerSkin> skin) {
        return new RemotePlayer(Minecraft.getInstance().level, profile) {

            @Override
            public PlayerSkin getSkin() {
                return skin.get();
            }

            @Override
            public boolean isModelPartShown(PlayerModelPart part) {
                return part != PlayerModelPart.CAPE;
            }
        };
    }
}
