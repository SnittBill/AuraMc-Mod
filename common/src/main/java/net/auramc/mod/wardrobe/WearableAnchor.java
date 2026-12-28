package net.auramc.mod.wardrobe;

import org.joml.Quaternionf;
import org.joml.Vector3f;

enum WearableAnchor {

    HEAD {
        @Override
        float yaw(Wearer wearer) {
            return wearer.headYaw();
        }

        @Override
        void attach(Wearer wearer, float backOffset, Vector3f offset, Quaternionf rotation) {
            Quaternionf tilt = new Quaternionf().rotationX((float) Math.toRadians(wearer.headPitch()));
            offset.y += RIDE_STANDING - NECK_STANDING;
            tilt.transform(offset);
            rotation.premul(tilt);
            offset.y += wearer.crouching() ? NECK_CROUCHING - RIDE_CROUCHING : NECK_STANDING - RIDE_STANDING;
        }
    },

    GROUND {
        @Override
        void attach(Wearer wearer, float backOffset, Vector3f offset, Quaternionf rotation) {
            offset.y += RIDE_STANDING - rideHeight(wearer);
        }
    },

    TORSO {
        @Override
        void attach(Wearer wearer, float backOffset, Vector3f offset, Quaternionf rotation) {
            offset.z -= backOffset * PIXEL;
            if (wearer.crouching()) {
                Quaternionf tilt = new Quaternionf().rotationX(CROUCH_TILT);
                offset.y += RIDE_STANDING - TORSO_STANDING;
                tilt.transform(offset);
                offset.y += TORSO_CROUCHING - RIDE_CROUCHING;
                rotation.premul(tilt);
            }
        }
    };

    private static final float PIXEL = 1 / 16f;
    private static final float PLAYER_SCALE = 0.9375f;
    private static final float MODEL_HEIGHT = 1.501f;
    private static final float RIDE_STANDING = 1.8f;
    private static final float RIDE_CROUCHING = 1.5f;
    private static final float CROUCH_TILT = 0.5f;
    private static final float TORSO_STANDING = PLAYER_SCALE * MODEL_HEIGHT;
    private static final float TORSO_CROUCHING = PLAYER_SCALE * (MODEL_HEIGHT - 3.2f * PIXEL) - 2 * PIXEL;
    private static final float NECK_STANDING = PLAYER_SCALE * MODEL_HEIGHT;
    private static final float NECK_CROUCHING = PLAYER_SCALE * (MODEL_HEIGHT - 4.2f * PIXEL) - 2 * PIXEL;

    static WearableAnchor ofSlot(String slot) {
        return switch (slot) {
            case "HEAD", "FACE" -> HEAD;
            case "AURA" -> GROUND;
            default -> TORSO;
        };
    }

    static float rideHeight(Wearer wearer) {
        return wearer.crouching() ? RIDE_CROUCHING : RIDE_STANDING;
    }

    float yaw(Wearer wearer) {
        return wearer.bodyYaw();
    }

    abstract void attach(Wearer wearer, float backOffset, Vector3f offset, Quaternionf rotation);
}
