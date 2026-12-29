package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.render.model.RenderedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;

public final class EntitySnapshot {

    private static final float FRONT_YAW = 180;
    private static final double NAME_HIDING_DEPTH = -10_000;

    private final LivingEntity entity;

    private EntitySnapshot(LivingEntity entity) {
        this.entity = entity;
    }

    public static EntitySnapshot of(LivingEntity entity) {
        entity.setPos(0, NAME_HIDING_DEPTH, 0);
        EntityRotation.face(entity, FRONT_YAW);
        return new EntitySnapshot(entity);
    }

    public void submit(PoseStack poses, ModelOutput output) {
        EntityRenderer<? super LivingEntity> renderer =
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        renderer.render(entity, 0, 1, poses, output.buffers(), RenderedModel.FULL_BRIGHT);
    }
}
