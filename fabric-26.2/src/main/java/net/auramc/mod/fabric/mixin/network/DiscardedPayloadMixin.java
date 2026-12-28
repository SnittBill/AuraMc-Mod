package net.auramc.mod.fabric.mixin.network;

import net.auramc.mod.fabric.network.AuraChannel;
import net.auramc.mod.fabric.network.AuraPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DiscardedPayload.class)
abstract class DiscardedPayloadMixin {

    @Inject(method = "codec", at = @At("HEAD"), cancellable = true)
    private static void auramc$keepOwnChannel(Identifier id, int maxSize,
                                              CallbackInfoReturnable<StreamCodec<?, ?>> callback) {
        if (AuraChannel.ID.equals(id)) {
            callback.setReturnValue(AuraPayload.codec(id, maxSize));
        }
    }
}
