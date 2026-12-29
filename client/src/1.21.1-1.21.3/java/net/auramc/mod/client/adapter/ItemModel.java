package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record ItemModel(ItemStack stack, ItemDisplayContext context, BakedModel model) {

    public static ItemModel of(ItemStack stack, ItemDisplayContext context, @Nullable LivingEntity owner) {
        Minecraft minecraft = Minecraft.getInstance();
        return new ItemModel(stack, context, minecraft.getItemRenderer().getModel(stack, minecraft.level, owner, 0));
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
