package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.gui.MenuScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void auramc$hideUnderMenu(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo callback) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof MenuScreen) {
            minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = true;
            callback.cancel();
        }
    }
}
