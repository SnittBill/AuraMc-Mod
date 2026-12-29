package net.auramc.mod.client.mixin.network;

import net.auramc.mod.client.adapter.AuraPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DiscardedPayload.class)
abstract class DiscardedPayloadMixin {

    @Inject(method = "codec", at = @At("HEAD"), cancellable = true)
    private static void auramc$keepOwnChannel(ResourceLocation id, int maxSize,
                                              CallbackInfoReturnable<StreamCodec<?, ?>> callback) {
        if (AuraPayload.isOwnChannel(id)) {
            callback.setReturnValue(AuraPayload.codec(maxSize));
        }
    }
}
