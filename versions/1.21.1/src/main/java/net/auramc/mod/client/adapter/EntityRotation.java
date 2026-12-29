package net.auramc.mod.client.adapter;

import net.minecraft.world.entity.LivingEntity;

public final class EntityRotation {

    private EntityRotation() {
    }

    public static void face(LivingEntity entity, float yaw) {
        entity.yBodyRot = yaw;
        entity.yBodyRotO = yaw;
        entity.yHeadRot = yaw;
        entity.yHeadRotO = yaw;
        entity.setXRot(0);
        entity.xRotO = 0;
    }
}
