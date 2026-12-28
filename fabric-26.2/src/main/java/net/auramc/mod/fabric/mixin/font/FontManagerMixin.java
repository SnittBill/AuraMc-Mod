package net.auramc.mod.fabric.mixin.font;

import net.auramc.mod.fabric.AuraClient;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
abstract class FontManagerMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void auramc$onFontsReloaded(CallbackInfo callback) {
        AuraClient.get().onResourcesReloaded();
    }
}
