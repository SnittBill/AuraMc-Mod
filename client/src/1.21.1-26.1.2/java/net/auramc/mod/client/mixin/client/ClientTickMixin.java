package net.auramc.mod.client.mixin.client;

import net.auramc.mod.client.adapter.FontImages;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class ClientTickMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void auramc$closeUnusedFontImages(CallbackInfo callback) {
        FontImages.get().tick();
    }
}
