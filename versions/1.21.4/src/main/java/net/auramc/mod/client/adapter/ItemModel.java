package net.auramc.mod.client.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record ItemModel(ItemStackRenderState state) {

    public static ItemModel of(ItemStack stack, ItemDisplayContext context, @Nullable LivingEntity owner) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStackRenderState state = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(state, stack, context, false, minecraft.level, owner, 0);
        return new ItemModel(state);
    }

    public boolean isEmpty() {
        return state.isEmpty();
    }
}
