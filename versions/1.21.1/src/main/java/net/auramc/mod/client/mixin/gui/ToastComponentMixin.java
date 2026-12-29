package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.gui.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastComponent.class)
abstract class ToastComponentMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void auramc$hideOverMenu(GuiGraphics graphics, CallbackInfo callback) {
        if (Minecraft.getInstance().screen instanceof MenuScreen) {
            callback.cancel();
        }
    }
}
