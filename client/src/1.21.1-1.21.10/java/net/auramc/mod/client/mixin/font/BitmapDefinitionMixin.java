package net.auramc.mod.client.mixin.font;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.client.adapter.FontImages;
import net.minecraft.client.gui.font.providers.BitmapProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BitmapProvider.Definition.class)
abstract class BitmapDefinitionMixin {

    @Shadow
    @Final
    private ResourceLocation file;

    @Inject(method = "load", at = @At("RETURN"))
    private void auramc$releasePixels(ResourceManager resources, CallbackInfoReturnable<GlyphProvider> callback) {
        NativeImage image = ((BitmapProviderAccessor) callback.getReturnValue()).auramc$image();
        FontImages.get().release(image, file.withPrefix("textures/").toString());
    }
}
