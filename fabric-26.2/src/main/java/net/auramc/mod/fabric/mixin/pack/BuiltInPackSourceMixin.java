package net.auramc.mod.fabric.mixin.pack;

import net.auramc.mod.fabric.AuraClient;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(BuiltInPackSource.class)
abstract class BuiltInPackSourceMixin {

    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void auramc$listPacks(Consumer<Pack> output, CallbackInfo callback) {
        if ((Object) this instanceof ClientPackSource) {
            AuraClient.get().packController().listPacks(output);
        }
    }
}
