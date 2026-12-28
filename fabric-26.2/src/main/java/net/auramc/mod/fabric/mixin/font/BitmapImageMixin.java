package net.auramc.mod.fabric.mixin.font;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.NativeImage;
import net.auramc.mod.fabric.render.font.ReloadableFontImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

@Mixin(targets = "net.minecraft.client.gui.font.providers.BitmapProvider$ImageDataHolder")
abstract class BitmapImageMixin implements ReloadableFontImage {

    @Unique
    private static final int AURAMC$MAX_RESIDENT_PIXELS = 48 * 48;

    @Shadow
    @Final
    private Identifier identifier;

    @Shadow
    @Final
    private NativeImage image;

    @Unique
    private boolean auramc$released;

    @Unique
    private NativeImage auramc$reloaded;

    @Override
    public void auramc$releasePixels() {
        if (image.getWidth() * image.getHeight() > AURAMC$MAX_RESIDENT_PIXELS) {
            auramc$released = true;
            image.close();
        }
    }

    @Redirect(method = "gpuData", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/NativeImage;getPixelBytes()Ljava/nio/ByteBuffer;"))
    private ByteBuffer auramc$reloadPixels(NativeImage original) {
        if (!auramc$released) {
            return original.getPixelBytes();
        }
        auramc$reloaded = auramc$reload(original);
        return auramc$reloaded.getPixelBytes();
    }

    @Unique
    private NativeImage auramc$reload(NativeImage original) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(identifier)) {
            NativeImage reloaded = NativeImage.read(original.format(), in);
            if (reloaded.getWidth() == original.getWidth() && reloaded.getHeight() == original.getHeight()) {
                return reloaded;
            }
            reloaded.close();
        } catch (IOException e) {
            return auramc$blank(original);
        }
        return auramc$blank(original);
    }

    @Unique
    private static NativeImage auramc$blank(NativeImage original) {
        return new NativeImage(original.format(), original.getWidth(), original.getHeight(), true);
    }

    @Inject(method = "gpuData", at = @At("RETURN"))
    private void auramc$closeReloaded(CallbackInfoReturnable<GpuBuffer> callback) {
        if (auramc$reloaded != null) {
            auramc$reloaded.close();
            auramc$reloaded = null;
        }
    }
}
