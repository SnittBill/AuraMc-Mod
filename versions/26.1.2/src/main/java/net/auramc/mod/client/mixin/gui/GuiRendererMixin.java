package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.adapter.MenuModelRenderer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {

    @ModifyVariable(method = "<init>", argsOnly = true, at = @At(value = "INVOKE",
            target = "Lcom/google/common/collect/ImmutableMap;builder()Lcom/google/common/collect/ImmutableMap$Builder;"))
    private List<PictureInPictureRenderer<?>> auramc$addMenuModels(List<PictureInPictureRenderer<?>> renderers,
                                                                    GuiRenderState state,
                                                                    MultiBufferSource.BufferSource bufferSource) {
        List<PictureInPictureRenderer<?>> extended = new ArrayList<>(renderers);
        extended.add(new MenuModelRenderer(bufferSource));
        return extended;
    }
}
