package net.auramc.mod.fabric.render.model;

import com.mojang.math.Axis;
import net.auramc.mod.menu.model.MenuModel;
import net.auramc.mod.menu.model.ModelPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

record ItemModelSource(ItemStack stack, ItemDisplayContext context) implements ModelSource {

    @Override
    public Optional<RenderedModel> extract(MenuModel model, float angle) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStackRenderState state = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(state, stack, context, minecraft.level, minecraft.player, 0);
        if (state.isEmpty()) {
            return Optional.empty();
        }
        ModelPose pose = model.pose();
        return Optional.of((poses, collector) -> {
            poses.mulPose(Axis.YP.rotationDegrees(180 + angle));
            poses.translate(pose.offset().x, pose.offset().y, pose.offset().z);
            poses.mulPose(pose.rotation());
            poses.scale(pose.scale(), pose.scale(), pose.scale());
            poses.mulPose(Axis.YP.rotationDegrees(180));
            state.submit(poses, collector, RenderedModel.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        });
    }
}
