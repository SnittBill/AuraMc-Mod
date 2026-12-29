package net.auramc.mod.client.mixin.network;

import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.AuraPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class ClientCommonPacketListenerMixin {

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    @Final
    protected Connection connection;

    @Inject(method = "handleResourcePackPush", at = @At("HEAD"), cancellable = true)
    private void auramc$confirmLoadedPack(ClientboundResourcePackPushPacket packet, CallbackInfo callback) {
        if (minecraft.isSameThread() && AuraClient.get().packController().isLoaded(packet)) {
            connection.send(new ServerboundResourcePackPacket(packet.id(),
                    ServerboundResourcePackPacket.Action.ACCEPTED));
            connection.send(new ServerboundResourcePackPacket(packet.id(),
                    ServerboundResourcePackPacket.Action.DOWNLOADED));
            connection.send(new ServerboundResourcePackPacket(packet.id(),
                    ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
            callback.cancel();
        }
    }

    @Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V",
            at = @At("HEAD"), cancellable = true)
    private void auramc$receive(ClientboundCustomPayloadPacket packet, CallbackInfo callback) {
        if (packet.payload() instanceof AuraPayload payload) {
            AuraClient.get().receive(payload.data());
            callback.cancel();
        }
    }
}
