package net.auramc.mod.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.auramc.mod.input.KeyCodes;

public final class InputCodes {

    private InputCodes() {
    }

    public static int of(InputConstants.Key key) {
        return switch (key.getType()) {
            case KEYSYM -> key.getValue();
            case MOUSE -> KeyCodes.ofMouseButton(key.getValue());
            default -> KeyCodes.UNKNOWN;
        };
    }
}
