package net.auramc.mod.client.render.wardrobe;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.adapter.ModelOutput;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.wardrobe.Wardrobe;
import net.auramc.mod.wardrobe.Wearer;
import net.auramc.mod.wardrobe.WearerMotion;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Pose;

public final class WardrobeRenderer {

    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float WALKING_SPEED = 0.1f;
    private static final float CROUCH_OFFSET = 2 / 16f;

    private final FlightDetector flightDetector = new FlightDetector();
    private final Wardrobe wardrobe;
    private final ResourceState resources;

    public WardrobeRenderer(Wardrobe wardrobe, ResourceState resources) {
        this.wardrobe = wardrobe;
        this.resources = resources;
    }

    public void submit(HumanoidRenderState state, int entityId, int light, int outlineColor, PoseStack poses,
                       ModelOutput output) {
        if (!isVisible(state, entityId)) {
            return;
        }
        poses.pushPose();
        poses.scale(state.scale, state.scale, state.scale);
        if (state.isCrouching) {
            poses.translate(0, CROUCH_OFFSET, 0);
        }
        wardrobe.render(wearer(state, entityId), (rig, bone, pose, glowing) -> {
            ItemStackRenderState model = RigModels.of(rig, resources.generation()).bones().get(bone);
            if (model != null) {
                poses.pushPose();
                poses.mulPose(pose);
                output.submitItem(model, poses, glowing ? FULL_BRIGHT : light, outlineColor);
                poses.popPose();
            }
        });
        poses.popPose();
    }

    private boolean isVisible(HumanoidRenderState state, int entityId) {
        boolean upright = state.pose == Pose.STANDING || state.pose == Pose.CROUCHING;
        return wardrobe.isWearing(entityId) && !state.isInvisible && upright;
    }

    private Wearer wearer(HumanoidRenderState state, int entityId) {
        WearerMotion motion = WearerMotion.of(state.walkAnimationSpeed > WALKING_SPEED,
                flightDetector.isFlying(entityId, state.ageInTicks), state.isFallFlying);
        return new Wearer(entityId, state.ageInTicks, state.bodyRot, state.bodyRot + state.yRot, state.xRot,
                state.isCrouching, motion);
    }
}
