package net.auramc.mod.menu.model;

enum ModelMotion {

    STILL {
        @Override
        double angle(double seconds) {
            return 0;
        }
    },
    SPIN {
        @Override
        double angle(double seconds) {
            return seconds * 32 % 360;
        }
    },
    SWAY {
        @Override
        double angle(double seconds) {
            return 32 * Math.sin(seconds * 0.9);
        }
    },
    SLOW_SPIN {
        @Override
        double angle(double seconds) {
            return seconds * 16 % 360;
        }
    };

    private static final ModelMotion[] VALUES = values();

    static ModelMotion byId(int id) {
        return id < VALUES.length ? VALUES[id] : STILL;
    }

    abstract double angle(double seconds);
}
