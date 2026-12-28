package net.auramc.mod.fabric.mixin.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.auramc.mod.fabric.AuraClient;
import net.auramc.mod.fabric.input.InputCodes;
import net.auramc.mod.input.AbilityKeys;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {

    @Inject(method = "set", at = @At("HEAD"), cancellable = true)
    private static void auramc$handleAbilityKey(InputConstants.Key key, boolean pressed, CallbackInfo callback) {
        AbilityKeys abilityKeys = AuraClient.get().session().abilityKeys();
        int code = InputCodes.of(key);
        if (!pressed) {
            abilityKeys.release(code);
        } else if (abilityKeys.press(code)) {
            callback.cancel();
        }
    }

    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void auramc$skipAbilityKeyClick(InputConstants.Key key, CallbackInfo callback) {
        if (AuraClient.get().session().abilityKeys().isBound(InputCodes.of(key))) {
            callback.cancel();
        }
    }
}
