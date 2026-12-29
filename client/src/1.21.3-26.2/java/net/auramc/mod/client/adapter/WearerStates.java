package net.auramc.mod.client.adapter;

import net.auramc.mod.client.render.wardrobe.WearerState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Pose;

public final class WearerStates {

    private WearerStates() {
    }

    public static WearerState of(HumanoidRenderState state, int entityId) {
        boolean upright = state.pose == Pose.STANDING || state.pose == Pose.CROUCHING;
        return new WearerState(entityId, state.scale, upright && !state.isInvisible, state.isCrouching,
                state.isFallFlying, state.walkAnimationSpeed, state.ageInTicks, state.bodyRot,
                state.bodyRot + state.yRot, state.xRot);
    }
}
