package net.auramc.mod.wardrobe;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class WornItem {

    private static final float BLEND_TICKS = 4;
    private static final float RESPAWN_TICKS = 20;

    private final WearableAnchor anchor;
    private String model = "";
    private boolean glowing;
    private float backOffset;

    private WearableClip clip;
    private float clipStartedAt;
    private float lastAge;
    private BonePoses shownPoses;
    private BonePoses previousPoses;

    WornItem(WearableAnchor anchor) {
        this.anchor = anchor;
    }

    void update(String newModel, boolean newGlowing, float newBackOffset) {
        if (!model.equals(newModel)) {
            model = newModel;
            clip = null;
            shownPoses = null;
            previousPoses = null;
        }
        glowing = newGlowing;
        backOffset = newBackOffset;
    }

    String model() {
        return model;
    }

    void render(Wearer wearer, WearableRig rig, BoneRenderer renderer) {
        BonePoses poses = animate(wearer, rig);
        Matrix4f base = new Matrix4f()
                .translation(0, WearableAnchor.rideHeight(wearer), 0)
                .rotateY((float) -Math.toRadians(anchor.yaw(wearer)));
        int bones = Math.min(rig.bones().size(), poses.count());
        for (int bone = 0; bone < bones; bone++) {
            Vector3f offset = poses.offset(bone);
            Quaternionf rotation = poses.rotation(bone);
            anchor.attach(wearer, backOffset, offset, rotation);
            Matrix4f pose = new Matrix4f(base)
                    .translate(offset)
                    .rotate(rotation)
                    .scale(rig.bones().get(bone).scale())
                    .rotateY((float) Math.PI);
            renderer.render(rig, bone, pose, glowing);
        }
    }

    private BonePoses animate(Wearer wearer, WearableRig rig) {
        if (wearer.age() < lastAge - RESPAWN_TICKS) {
            clip = null;
        }
        lastAge = wearer.age();
        WearableClip wanted = rig.clip(wearer.motion());
        if (wanted != clip) {
            previousPoses = clip == null ? null : shownPoses;
            clip = wanted;
            clipStartedAt = wearer.age();
        }
        float ticks = Math.max(0, wearer.age() - clipStartedAt);
        shownPoses = clip.at(ticks);
        if (previousPoses != null && ticks < BLEND_TICKS) {
            shownPoses = previousPoses.blend(shownPoses, ticks / BLEND_TICKS);
        } else {
            previousPoses = null;
        }
        return shownPoses;
    }
}
