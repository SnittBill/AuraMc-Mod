package net.auramc.mod.fabric.mixin.client;

import net.auramc.mod.fabric.AuraClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void auramc$tick(CallbackInfo callback) {
        AuraClient.get().tick((Minecraft) (Object) this);
    }
}
