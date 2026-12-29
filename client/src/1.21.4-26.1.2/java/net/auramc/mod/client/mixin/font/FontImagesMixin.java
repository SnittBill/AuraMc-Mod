package net.auramc.mod.client.mixin.font;

import net.auramc.mod.client.adapter.FontImages;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
abstract class FontImagesMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void auramc$clearReloadedImages(CallbackInfo callback) {
        FontImages.get().clear();
    }
}
