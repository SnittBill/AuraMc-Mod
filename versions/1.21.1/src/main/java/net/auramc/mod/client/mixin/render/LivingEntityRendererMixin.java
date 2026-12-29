package net.auramc.mod.client.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.EntityRotation;
import net.auramc.mod.client.adapter.ModelOutput;
import net.auramc.mod.client.adapter.WearerStates;
import net.auramc.mod.menu.FittingDoll;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void auramc$rotateFittingDoll(LivingEntity entity, float yaw, float partialTick, PoseStack poses,
                                          MultiBufferSource buffers, int light, CallbackInfo callback) {
        FittingDoll doll = AuraClient.get().session().menu().doll();
        if (doll.isShownBy(entity.getId())) {
            EntityRotation.face(entity, doll.yaw());
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("TAIL"))
    private void auramc$renderWardrobe(LivingEntity entity, float yaw, float partialTick, PoseStack poses,
                                       MultiBufferSource buffers, int light, CallbackInfo callback) {
        if (entity instanceof Player player && !player.isSpectator()) {
            AuraClient.get().wardrobeRenderer().submit(WearerStates.of(player, partialTick), light,
                    ModelOutput.NO_OUTLINE, poses, new ModelOutput(buffers));
        }
    }
}
