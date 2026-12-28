package net.auramc.mod.fabric.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.auramc.mod.menu.CapturedKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.Optional;

public final class KeyCapture {

    private static final int FIRST_BINDABLE_BUTTON = 2;

    private KeyCapture() {
    }

    public static Optional<CapturedKey> fromMouse(int button) {
        return button < FIRST_BINDABLE_BUTTON
                ? Optional.empty()
                : Optional.of(capture(InputConstants.Type.MOUSE.getOrCreate(button)));
    }

    public static Optional<CapturedKey> fromKeyboard(KeyEvent event) {
        return switch (event.key()) {
            case GLFW.GLFW_KEY_ESCAPE -> Optional.of(CapturedKey.CANCELLED);
            case GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_DELETE -> Optional.of(CapturedKey.REMOVED);
            default -> event.key() > 0 ? Optional.of(capture(InputConstants.getKey(event))) : Optional.empty();
        };
    }

    private static CapturedKey capture(InputConstants.Key key) {
        return new CapturedKey(InputCodes.of(key), key.getDisplayName().getString(), conflictingAction(key));
    }

    private static String conflictingAction(InputConstants.Key key) {
        return Arrays.stream(Minecraft.getInstance().options.keyMappings)
                .filter(mapping -> !mapping.isUnbound() && mapping.matches(key))
                .findFirst()
                .map(KeyMapping::getName)
                .map(name -> Component.translatable(name).getString())
                .orElse("");
    }
}
