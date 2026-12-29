package net.auramc.mod.client.mixin.render;

import net.auramc.mod.client.AuraClient;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class EntityBoundsMixin {

    @Unique
    private static final double AURAMC$WEARABLE_REACH = 1.5;

    @Inject(method = "getBoundingBoxForCulling", at = @At("RETURN"), cancellable = true)
    private void auramc$includeWearables(CallbackInfoReturnable<AABB> callback) {
        int entityId = ((LivingEntity) (Object) this).getId();
        if (AuraClient.get().session().wardrobe().isWearing(entityId)) {
            callback.setReturnValue(callback.getReturnValue().inflate(AURAMC$WEARABLE_REACH));
        }
    }
}
