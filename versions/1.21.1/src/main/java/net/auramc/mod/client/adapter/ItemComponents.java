package net.auramc.mod.client.adapter;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.auramc.mod.AuraMc;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class ItemComponents {

    private static final String TEXTURES = "textures";

    private ItemComponents() {
    }

    public static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    static boolean setModel(ItemStack stack, String id) {
        return false;
    }

    public static void setDye(ItemStack stack, int color) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, false));
    }

    public static void setSkin(ItemStack stack, String texture) {
        stack.set(DataComponents.PROFILE, new ResolvableProfile(profile(texture)));
    }

    public static void setWornAsset(ItemStack stack, EquipmentSlot slot, String asset) {
    }

    static GameProfile profile(String texture) {
        UUID id = UUID.nameUUIDFromBytes(texture.getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(id, AuraMc.MOD_ID);
        profile.getProperties().put(TEXTURES, new Property(TEXTURES, texture));
        return profile;
    }
}
