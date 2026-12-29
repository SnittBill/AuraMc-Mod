package net.auramc.mod.client.mixin.font;

import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.client.adapter.FontImages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.gui.font.providers.BitmapProvider$Glyph$1")
abstract class GlyphUploadMixin {

    @ModifyArg(method = "upload", index = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/CommandEncoder;"
                    + "writeToTexture(Lcom/mojang/blaze3d/textures/GpuTexture;"
                    + "Lcom/mojang/blaze3d/platform/NativeImage;IIIIIIII)V"))
    private NativeImage auramc$reloadPixels(NativeImage image) {
        return FontImages.get().readable(image);
    }
}
