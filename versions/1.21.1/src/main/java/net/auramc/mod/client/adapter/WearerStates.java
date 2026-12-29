package net.auramc.mod.client.adapter;

import net.auramc.mod.client.render.wardrobe.WearerState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

public final class WearerStates {

    private static final float MAX_RIDER_TURN = 85;
    private static final float EASY_RIDER_TURN = 50;
    private static final float RIDER_TURN_SHARE = 0.2f;

    private WearerStates() {
    }

    public static WearerState of(Player player, float partialTick) {
        boolean upright = player.getPose() == Pose.STANDING || player.getPose() == Pose.CROUCHING;
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        return new WearerState(player.getId(), player.getScale(), upright && !player.isInvisible(),
                player.isCrouching(), player.isFallFlying(), walkingSpeed(player, partialTick),
                player.tickCount + partialTick, bodyYaw(player, headYaw, partialTick), headYaw,
                Mth.lerp(partialTick, player.xRotO, player.getXRot()));
    }

    private static float walkingSpeed(Player player, float partialTick) {
        return player.isPassenger() || !player.isAlive() ? 0 : player.walkAnimation.speed(partialTick);
    }

    private static float bodyYaw(Player player, float headYaw, float partialTick) {
        if (!(player.getVehicle() instanceof LivingEntity vehicle)) {
            return Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        }
        float vehicleYaw = Mth.rotLerp(partialTick, vehicle.yBodyRotO, vehicle.yBodyRot);
        float turn = Mth.clamp(Mth.wrapDegrees(headYaw - vehicleYaw), -MAX_RIDER_TURN, MAX_RIDER_TURN);
        float excess = Math.abs(turn) > EASY_RIDER_TURN ? turn * RIDER_TURN_SHARE : 0;
        return headYaw - turn + excess;
    }
}
