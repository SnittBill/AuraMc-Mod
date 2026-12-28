package net.auramc.mod.fabric.mixin.font;

import net.auramc.mod.fabric.render.font.ReloadableFontImage;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.providers.BitmapProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BitmapProvider.class)
abstract class BitmapProviderMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auramc$releasePixels(@Coerce AutoCloseable image, CodepointMap<?> glyphs, CallbackInfo callback) {
        ((ReloadableFontImage) image).auramc$releasePixels();
    }
}
