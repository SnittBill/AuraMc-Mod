package net.auramc.mod.fabric.render.wardrobe;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

final class FlightDetector {

    private static final int MIN_AIR_TICKS = 14;
    private static final double FALLING_SPEED = 0.6;

    private final Map<Integer, Float> lastGroundedAge = new HashMap<>();

    boolean isFlying(int entityId, float age) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.level.getEntity(entityId) instanceof Player player)) {
            return false;
        }
        if (player == minecraft.player) {
            return player.getAbilities().flying;
        }
        boolean respawned = lastGroundedAge.getOrDefault(entityId, 0f) > age;
        if (respawned || isSupportedOrFalling(player)) {
            lastGroundedAge.put(entityId, age);
            return false;
        }
        return age - lastGroundedAge.computeIfAbsent(entityId, id -> age) > MIN_AIR_TICKS;
    }

    private static boolean isSupportedOrFalling(Player player) {
        return player.onGround() || player.isPassenger() || Math.abs(player.getY() - player.yo) > FALLING_SPEED;
    }
}
