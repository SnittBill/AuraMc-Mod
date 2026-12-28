package net.auramc.mod.fabric.mixin.network;

import net.auramc.mod.fabric.AuraClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void auramc$join(ClientboundLoginPacket packet, CallbackInfo callback) {
        AuraClient.get().session().join();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void auramc$leave(CallbackInfo callback) {
        AuraClient.get().session().leave();
    }
}
