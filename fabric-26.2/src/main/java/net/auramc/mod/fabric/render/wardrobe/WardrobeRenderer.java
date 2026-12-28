package net.auramc.mod.fabric.render.wardrobe;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.fabric.platform.ResourceState;
import net.auramc.mod.wardrobe.Wardrobe;
import net.auramc.mod.wardrobe.Wearer;
import net.auramc.mod.wardrobe.WearerMotion;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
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

    public void submit(AvatarRenderState state, PoseStack poses, SubmitNodeCollector collector) {
        if (!isVisible(state)) {
            return;
        }
        poses.pushPose();
        poses.scale(state.scale, state.scale, state.scale);
        if (state.isCrouching) {
            poses.translate(0, CROUCH_OFFSET, 0);
        }
        wardrobe.render(wearer(state), (rig, bone, pose, glowing) -> {
            ItemStackRenderState model = RigModels.of(rig, resources.generation()).bones().get(bone);
            if (model != null) {
                poses.pushPose();
                poses.mulPose(pose);
                model.submit(poses, collector, glowing ? FULL_BRIGHT : state.lightCoords, OverlayTexture.NO_OVERLAY,
                        state.outlineColor);
                poses.popPose();
            }
        });
        poses.popPose();
    }

    private boolean isVisible(AvatarRenderState state) {
        boolean upright = state.pose == Pose.STANDING || state.pose == Pose.CROUCHING;
        return wardrobe.isWearing(state.id) && !state.isSpectator && !state.isInvisible && upright;
    }

    private Wearer wearer(AvatarRenderState state) {
        WearerMotion motion = WearerMotion.of(state.walkAnimationSpeed > WALKING_SPEED,
                flightDetector.isFlying(state.id, state.ageInTicks), state.isFallFlying);
        return new Wearer(state.id, state.ageInTicks, state.bodyRot, state.bodyRot + state.yRot, state.xRot,
                state.isCrouching, motion);
    }
}
