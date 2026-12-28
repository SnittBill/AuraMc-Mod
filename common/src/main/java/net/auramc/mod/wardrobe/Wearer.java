package net.auramc.mod.wardrobe;

public record Wearer(int entityId, float age, float bodyYaw, float headYaw, float headPitch, boolean crouching,
                     WearerMotion motion) {
}
