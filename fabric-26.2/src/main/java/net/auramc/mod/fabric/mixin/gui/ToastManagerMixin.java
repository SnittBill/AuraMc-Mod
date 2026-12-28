package net.auramc.mod.fabric.mixin.gui;

import net.auramc.mod.fabric.gui.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
abstract class ToastManagerMixin {

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void auramc$hideOverMenu(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        if (Minecraft.getInstance().gui.screen() instanceof MenuScreen) {
            callback.cancel();
        }
    }
}
