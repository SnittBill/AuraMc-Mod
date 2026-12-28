package net.auramc.mod.wardrobe;

import org.joml.Matrix4f;

@FunctionalInterface
public interface BoneRenderer {

    void render(WearableRig rig, int bone, Matrix4f pose, boolean glowing);
}
