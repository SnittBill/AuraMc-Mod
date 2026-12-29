package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.render.model.RenderedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

public final class EntitySnapshot {

    private final Drawing drawing;

    private EntitySnapshot(Drawing drawing) {
        this.drawing = drawing;
    }

    public static EntitySnapshot of(LivingEntity entity) {
        return capture(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity), entity);
    }

    private static <S extends EntityRenderState> EntitySnapshot capture(EntityRenderer<? super LivingEntity, S> renderer,
                                                                        LivingEntity entity) {
        S state = renderer.createRenderState(entity, 1);
        state.nameTag = null;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180;
            living.yRot = 0;
            living.xRot = 0;
        }
        return new EntitySnapshot((poses, buffers) -> renderer.render(state, poses, buffers, RenderedModel.FULL_BRIGHT));
    }

    public void submit(PoseStack poses, ModelOutput output) {
        drawing.draw(poses, output.buffers());
    }

    @FunctionalInterface
    private interface Drawing {

        void draw(PoseStack poses, MultiBufferSource buffers);
    }
}
