package net.auramc.mod.client.render.model;

import com.mojang.math.Axis;
import net.auramc.mod.client.adapter.ItemModels;
import net.auramc.mod.client.adapter.ModelOutput;
import net.auramc.mod.menu.model.MenuModel;
import net.auramc.mod.menu.model.ModelPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

record ItemModelSource(ItemStack stack, ItemDisplayContext context) implements ModelSource {

    @Override
    public Optional<RenderedModel> extract(MenuModel model, float angle) {
        ItemStackRenderState state = ItemModels.resolve(stack, context, Minecraft.getInstance().player);
        if (state.isEmpty()) {
            return Optional.empty();
        }
        ModelPose pose = model.pose();
        return Optional.of((poses, output) -> {
            poses.mulPose(Axis.YP.rotationDegrees(180 + angle));
            poses.translate(pose.offset().x, pose.offset().y, pose.offset().z);
            poses.mulPose(pose.rotation());
            poses.scale(pose.scale(), pose.scale(), pose.scale());
            poses.mulPose(Axis.YP.rotationDegrees(180));
            output.submitItem(state, poses, RenderedModel.FULL_BRIGHT, ModelOutput.NO_OUTLINE);
        });
    }
}
