package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.gui.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void auramc$hideHandUnderMenu(CameraRenderState camera, float partialTick, Matrix4fc projection,
                                          CallbackInfo callback) {
        if (Minecraft.getInstance().screen instanceof MenuScreen) {
            callback.cancel();
        }
    }
}
