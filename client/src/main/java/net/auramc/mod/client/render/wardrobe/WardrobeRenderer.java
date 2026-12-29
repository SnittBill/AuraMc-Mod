package net.auramc.mod.client.render.wardrobe;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.adapter.ItemModel;
import net.auramc.mod.client.adapter.ModelOutput;
import net.auramc.mod.client.platform.ResourceState;
import net.auramc.mod.wardrobe.Wardrobe;
import net.auramc.mod.wardrobe.Wearer;
import net.auramc.mod.wardrobe.WearerMotion;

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

    public void submit(WearerState state, int light, int outlineColor, PoseStack poses,
                       ModelOutput output) {
        if (!isVisible(state)) {
            return;
        }
        poses.pushPose();
        poses.scale(state.scale(), state.scale(), state.scale());
        if (state.crouching()) {
            poses.translate(0, CROUCH_OFFSET, 0);
        }
        wardrobe.render(wearer(state), (rig, bone, pose, glowing) -> {
            ItemModel model = RigModels.of(rig, resources.generation()).bones().get(bone);
            if (model != null) {
                poses.pushPose();
                poses.mulPose(pose);
                output.submitItem(model, poses, glowing ? FULL_BRIGHT : light, outlineColor);
                poses.popPose();
            }
        });
        poses.popPose();
    }

    private boolean isVisible(WearerState state) {
        return state.visible() && wardrobe.isWearing(state.entityId());
    }

    private Wearer wearer(WearerState state) {
        WearerMotion motion = WearerMotion.of(state.walkingSpeed() > WALKING_SPEED,
                flightDetector.isFlying(state.entityId(), state.age()), state.gliding());
        return new Wearer(state.entityId(), state.age(), state.bodyYaw(), state.headYaw(), state.headPitch(),
                state.crouching(), motion);
    }
}
