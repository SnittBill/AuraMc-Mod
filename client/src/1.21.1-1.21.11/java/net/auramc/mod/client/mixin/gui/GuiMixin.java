package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.gui.MenuScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void auramc$hideUnderMenu(GuiGraphics graphics, DeltaTracker delta, CallbackInfo callback) {
        if (Minecraft.getInstance().screen instanceof MenuScreen) {
            callback.cancel();
        }
    }
}
