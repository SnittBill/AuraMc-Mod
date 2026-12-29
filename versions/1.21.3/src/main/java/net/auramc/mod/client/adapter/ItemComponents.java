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
import net.minecraft.world.item.equipment.Equippable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class ItemComponents {

    private static final String TEXTURES = "textures";

    private ItemComponents() {
    }

    public static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id));
    }

    static boolean setModel(ItemStack stack, String id) {
        ResourceLocation model = ResourceLocation.parse(id);
        boolean exists = GameResources.exists(model.withPath(path -> "models/item/" + path + ".json").toString());
        if (exists) {
            stack.set(DataComponents.ITEM_MODEL, model);
        }
        return exists;
    }

    public static void setDye(ItemStack stack, int color) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, false));
    }

    public static void setSkin(ItemStack stack, String texture) {
        stack.set(DataComponents.PROFILE, new ResolvableProfile(profile(texture)));
    }

    public static void setWornAsset(ItemStack stack, EquipmentSlot slot, String asset) {
        stack.set(DataComponents.EQUIPPABLE,
                Equippable.builder(slot).setModel(ResourceLocation.parse(asset)).build());
    }

    static GameProfile profile(String texture) {
        UUID id = UUID.nameUUIDFromBytes(texture.getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(id, AuraMc.MOD_ID);
        profile.getProperties().put(TEXTURES, new Property(TEXTURES, texture));
        return profile;
    }
}
