package net.auramc.mod.client.gui;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

final class FittingCamera {

    private @Nullable CameraType previousView;

    void holdFirstPerson(Minecraft minecraft) {
        CameraType view = minecraft.options.getCameraType();
        if (!view.isFirstPerson() && minecraft.getCameraEntity() != minecraft.player) {
            previousView = view;
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
        }
    }

    void restore(Minecraft minecraft) {
        if (previousView != null) {
            minecraft.options.setCameraType(previousView);
            previousView = null;
        }
    }
}
