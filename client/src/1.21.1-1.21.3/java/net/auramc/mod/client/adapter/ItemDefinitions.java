package net.auramc.mod.client.adapter;

import net.auramc.mod.client.adapter.override.ModelNumbers;
import net.auramc.mod.menu.model.ModelItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.Optional;

public final class ItemDefinitions {

    private ItemDefinitions() {
    }

    public static Optional<ItemStack> find(String namespace, String path) {
        return ModelNumbers.get().find(namespace, path);
    }

    public static ItemStack create(ModelItem item) {
        ItemStack stack = new ItemStack(ItemComponents.item(item.id()));
        if (!item.floats().isEmpty()) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(item.floats().getFirst().intValue()));
        }
        if (item.model().isEmpty() || ItemComponents.setModel(stack, item.model()) || !item.floats().isEmpty()) {
            return stack;
        }
        ResourceLocation model = ResourceLocation.parse(item.model());
        return find(model.getNamespace(), model.getPath()).orElse(stack);
    }
}
