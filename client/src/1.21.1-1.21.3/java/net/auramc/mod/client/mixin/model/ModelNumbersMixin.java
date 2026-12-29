package net.auramc.mod.client.mixin.model;

import net.auramc.mod.client.adapter.override.ModelNumbers;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
abstract class ModelNumbersMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void auramc$forgetNumbers(CallbackInfo callback) {
        ModelNumbers.get().clear();
    }
}
