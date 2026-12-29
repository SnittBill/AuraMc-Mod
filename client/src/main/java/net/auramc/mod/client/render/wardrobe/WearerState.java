package net.auramc.mod.client.render.wardrobe;

public record WearerState(int entityId, float scale, boolean visible, boolean crouching, boolean gliding,
                          float walkingSpeed, float age, float bodyYaw, float headYaw, float headPitch) {
}
