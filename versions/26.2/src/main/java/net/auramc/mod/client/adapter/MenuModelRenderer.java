package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.render.model.PlacedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

public final class MenuModelRenderer extends PictureInPictureRenderer<MenuModelScene> {

    private static final float BACKGROUND_DEPTH = -900;

    @Override
    protected void renderToTexture(MenuModelScene scene, PoseStack unused, SubmitNodeCollector collector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        ModelOutput output = new ModelOutput(collector);
        float scale = scene.canvasScale();
        PoseStack poses = new PoseStack();
        for (PlacedModel placed : scene.models()) {
            poses.pushPose();
            poses.translate(scene.left() + placed.centerX() * scale, scene.top() + placed.centerY() * scale,
                    placed.background() ? BACKGROUND_DEPTH : 0);
            poses.scale(scale, -scale, scale);
            placed.model().submit(poses, output);
            poses.popPose();
        }
    }

    @Override
    public Class<MenuModelScene> getRenderStateClass() {
        return MenuModelScene.class;
    }

    @Override
    protected String getTextureLabel() {
        return "auramc_menu_models";
    }
}
