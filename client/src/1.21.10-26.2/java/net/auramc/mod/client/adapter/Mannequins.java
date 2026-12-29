package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.function.Supplier;

public final class Mannequins {

    private Mannequins() {
    }

    public static LivingEntity ofViewer() {
        return create(() -> Minecraft.getInstance().player.getSkin());
    }

    public static LivingEntity ofSkin(String texture) {
        return create(Minecraft.getInstance().getSkinManager().createLookup(ItemComponents.profile(texture), false));
    }

    private static LivingEntity create(Supplier<PlayerSkin> skin) {
        Minecraft minecraft = Minecraft.getInstance();
        return new ClientMannequin(minecraft.level, minecraft.playerSkinRenderCache()) {

            @Override
            public PlayerSkin getSkin() {
                return skin.get();
            }
        };
    }
}
