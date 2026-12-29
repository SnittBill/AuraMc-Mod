package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public record ModelOutput(MultiBufferSource buffers) {

    public static final int NO_OUTLINE = 0;

    public void submitItem(ItemStackRenderState state, PoseStack poses, int light, int outlineColor) {
        state.render(poses, buffers, light, OverlayTexture.NO_OVERLAY);
    }
}
