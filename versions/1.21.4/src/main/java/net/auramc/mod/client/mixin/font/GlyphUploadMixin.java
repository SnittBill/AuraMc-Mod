package net.auramc.mod.client.mixin.font;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.client.adapter.FontImages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.font.providers.BitmapProvider$Glyph$1")
abstract class GlyphUploadMixin {

    @Redirect(method = "upload", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/NativeImage;upload(IIIIIIIZ)V"))
    private void auramc$uploadReloaded(NativeImage image, int level, int x, int y, int sourceX, int sourceY, int width,
                                       int height, boolean close) {
        FontImages.get().readable(image).upload(level, x, y, sourceX, sourceY, width, height, close);
    }
}
