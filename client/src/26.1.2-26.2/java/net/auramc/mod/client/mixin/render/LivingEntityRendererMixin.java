package net.auramc.mod.client.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.ModelOutput;
import net.auramc.mod.client.adapter.WearerStates;
import net.auramc.mod.menu.FittingDoll;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {

    @Unique
    private static final double AURAMC$WEARABLE_REACH = 1.5;

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL"))
    private void auramc$submitWardrobe(LivingEntityRenderState state, PoseStack poses, SubmitNodeCollector collector,
                                       CameraRenderState camera, CallbackInfo callback) {
        if (state instanceof AvatarRenderState avatar && !avatar.isSpectator) {
            AuraClient.get().wardrobeRenderer().submit(WearerStates.of(avatar, avatar.id), avatar.lightCoords,
                    avatar.outlineColor, poses, new ModelOutput(collector));
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;"
            + "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void auramc$rotateFittingDoll(LivingEntity entity, LivingEntityRenderState state, float partialTick,
                                          CallbackInfo callback) {
        FittingDoll doll = AuraClient.get().session().menu().doll();
        if (doll.isShownBy(entity.getId())) {
            state.bodyRot = doll.yaw();
            state.yRot = 0;
            state.xRot = 0;
        }
    }

    @Inject(method = "getBoundingBoxForCulling(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/AABB;",
            at = @At("RETURN"), cancellable = true)
    private void auramc$includeWearables(LivingEntity entity, CallbackInfoReturnable<AABB> callback) {
        if (AuraClient.get().session().wardrobe().isWearing(entity.getId())) {
            callback.setReturnValue(callback.getReturnValue().inflate(AURAMC$WEARABLE_REACH));
        }
    }
}
