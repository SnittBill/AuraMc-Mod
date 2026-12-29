package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.render.model.RenderedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;

public record EntitySnapshot(EntityRenderState state) {

    public static EntitySnapshot of(LivingEntity entity) {
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1);
        state.shadowPieces.clear();
        state.outlineColor = ModelOutput.NO_OUTLINE;
        state.lightCoords = RenderedModel.FULL_BRIGHT;
        state.nameTag = null;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180;
            living.yRot = 0;
            living.xRot = 0;
        }
        return new EntitySnapshot(state);
    }

    public void submit(PoseStack poses, ModelOutput output) {
        Minecraft.getInstance().getEntityRenderDispatcher()
                .submit(state, new CameraRenderState(), 0, 0, 0, poses, output.collector());
    }
}
