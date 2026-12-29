package net.auramc.mod.client.render.model;

import net.auramc.mod.client.adapter.ItemComponents;
import net.auramc.mod.menu.model.ModelItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

final class ItemStacks {

    private ItemStacks() {
    }

    static ItemStack create(ModelItem item) {
        ItemStack stack = new ItemStack(ItemComponents.item(item.id()));
        if (!item.model().isEmpty()) {
            ItemComponents.setModel(stack, item.model());
        }
        if (item.hasCustomModelData()) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(item.floats(), item.flags(), item.strings(), item.colors()));
        }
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
