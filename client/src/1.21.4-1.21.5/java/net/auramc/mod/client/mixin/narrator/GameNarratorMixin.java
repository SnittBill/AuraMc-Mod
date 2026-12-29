package net.auramc.mod.client.mixin.narrator;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.NarratorStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameNarrator.class)
abstract class GameNarratorMixin {

    @Inject(method = "getStatus", at = @At("HEAD"), cancellable = true)
    private void auramc$reportOff(CallbackInfoReturnable<NarratorStatus> callback) {
        callback.setReturnValue(NarratorStatus.OFF);
    }

    @Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
    private void auramc$reportInactive(CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(false);
    }

    @Inject(method = {"updateNarratorStatus", "checkStatus", "logNarratedMessage"}, at = @At("HEAD"), cancellable = true)
    private void auramc$staySilent(CallbackInfo callback) {
        callback.cancel();
    }
}
