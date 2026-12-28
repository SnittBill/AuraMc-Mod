package net.auramc.mod.fabric.render.model;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.auramc.mod.AuraMc;
import net.auramc.mod.menu.model.ModelItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

final class ItemStacks {

    private static final String TEXTURES = "textures";

    private ItemStacks() {
    }

    static ItemStack create(ModelItem item) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item.id())));
        if (!item.model().isEmpty()) {
            stack.set(DataComponents.ITEM_MODEL, Identifier.parse(item.model()));
        }
        if (item.hasCustomModelData()) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(item.floats(), item.flags(), item.strings(), item.colors()));
        }
        item.dye().ifPresent(color -> stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color)));
        if (item.glint()) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        if (!item.skin().isEmpty()) {
            stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(skinProfile(item.skin())));
        }
        return stack;
    }

    static ItemStack createWorn(ModelItem item, EquipmentSlot slot) {
        ItemStack stack = create(item);
        if (!item.wornAsset().isEmpty()) {
            stack.set(DataComponents.EQUIPPABLE, Equippable.builder(slot)
                    .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.parse(item.wornAsset())))
                    .build());
        }
        return stack;
    }

    static GameProfile skinProfile(String texture) {
        UUID id = UUID.nameUUIDFromBytes(texture.getBytes(StandardCharsets.UTF_8));
        return new GameProfile(id, AuraMc.MOD_ID,
                new PropertyMap(ImmutableMultimap.of(TEXTURES, new Property(TEXTURES, texture))));
    }
}
