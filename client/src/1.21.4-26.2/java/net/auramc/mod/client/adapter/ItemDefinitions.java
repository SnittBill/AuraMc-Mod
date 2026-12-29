package net.auramc.mod.client.adapter;

import net.auramc.mod.menu.model.ModelItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;

import java.util.Optional;

public final class ItemDefinitions {

    private ItemDefinitions() {
    }

    public static Optional<ItemStack> find(String namespace, String path) {
        if (!GameResources.exists(namespace + ":items/" + path + ".json")) {
            return Optional.empty();
        }
        ItemStack stack = new ItemStack(Items.PAPER);
        ItemComponents.setModel(stack, namespace + ":" + path);
        return Optional.of(stack);
    }

    public static ItemStack create(ModelItem item) {
        ItemStack stack = new ItemStack(ItemComponents.item(item.id()));
        if (!item.model().isEmpty()) {
            ItemComponents.setModel(stack, item.model());
        }
        if (item.hasCustomModelData()) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(item.floats(), item.flags(), item.strings(), item.colors()));
        }
        return stack;
    }
}
