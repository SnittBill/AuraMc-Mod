package net.auramc.mod.client.mixin.font;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.client.adapter.FontImages;
import net.minecraft.client.gui.font.providers.BitmapProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BitmapProvider.class)
abstract class BitmapProviderMixin {

    @Shadow
    @Final
    private NativeImage image;

    @Inject(method = "close", at = @At("HEAD"))
    private void auramc$forgetImage(CallbackInfo callback) {
        FontImages.get().forget(image);
    }
}
