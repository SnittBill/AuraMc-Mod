package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;

public record ModelOutput(SubmitNodeCollector collector) {

    public static final int NO_OUTLINE = 0;

    public void submitItem(ItemModel model, PoseStack poses, int light, int outlineColor) {
        model.state().submit(poses, collector, light, OverlayTexture.NO_OVERLAY, outlineColor);
    }
}
