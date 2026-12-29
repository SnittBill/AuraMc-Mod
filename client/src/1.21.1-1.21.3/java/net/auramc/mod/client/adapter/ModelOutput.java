package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;

public record ModelOutput(MultiBufferSource buffers) {

    public static final int NO_OUTLINE = 0;

    public void submitItem(ItemModel item, PoseStack poses, int light, int outlineColor) {
        poses.pushPose();
        Minecraft.getInstance().getItemRenderer().render(item.stack(), item.context(), false, poses, buffers, light,
                OverlayTexture.NO_OVERLAY, item.model());
        poses.popPose();
    }
}
