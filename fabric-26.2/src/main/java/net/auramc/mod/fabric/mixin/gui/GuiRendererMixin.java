package net.auramc.mod.fabric.mixin.gui;

import net.auramc.mod.fabric.render.model.MenuModelRenderer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {

    @ModifyVariable(method = "<init>", argsOnly = true, at = @At(value = "INVOKE",
            target = "Lcom/google/common/collect/ImmutableMap;builder()Lcom/google/common/collect/ImmutableMap$Builder;"))
    private List<PictureInPictureRenderer<?>> auramc$addMenuModels(List<PictureInPictureRenderer<?>> renderers) {
        List<PictureInPictureRenderer<?>> extended = new ArrayList<>(renderers);
        extended.add(new MenuModelRenderer());
        return extended;
    }
}
