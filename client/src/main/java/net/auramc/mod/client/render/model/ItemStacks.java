package net.auramc.mod.client.render.model;

import net.auramc.mod.client.adapter.ItemComponents;
import net.auramc.mod.client.adapter.ItemDefinitions;
import net.auramc.mod.menu.model.ModelItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

final class ItemStacks {

    private ItemStacks() {
    }

    static ItemStack create(ModelItem item) {
        ItemStack stack = ItemDefinitions.create(item);
        item.dye().ifPresent(color -> ItemComponents.setDye(stack, color));
        if (item.glint()) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        if (!item.skin().isEmpty()) {
            ItemComponents.setSkin(stack, item.skin());
        }
        return stack;
    }

    static ItemStack createWorn(ModelItem item, EquipmentSlot slot) {
        ItemStack stack = create(item);
        if (!item.wornAsset().isEmpty()) {
            ItemComponents.setWornAsset(stack, slot, item.wornAsset());
        }
        return stack;
    }
}
