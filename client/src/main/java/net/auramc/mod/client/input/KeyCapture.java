package net.auramc.mod.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.menu.CapturedKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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

    public static Optional<CapturedKey> fromKeyboard(KeyPress press) {
        return switch (press.key()) {
            case GLFW.GLFW_KEY_ESCAPE -> Optional.of(CapturedKey.CANCELLED);
            case GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_DELETE -> Optional.of(CapturedKey.REMOVED);
            default -> press.key() > 0 ? Optional.of(capture(press.input())) : Optional.empty();
        };
    }

    private static CapturedKey capture(InputConstants.Key key) {
        return new CapturedKey(InputCodes.of(key), key.getDisplayName().getString(), conflictingAction(key));
    }

    private static String conflictingAction(InputConstants.Key key) {
        return Arrays.stream(Minecraft.getInstance().options.keyMappings)
                .filter(mapping -> !mapping.isUnbound() && mapping.saveString().equals(key.getName()))
                .findFirst()
                .map(KeyMapping::getName)
                .map(name -> Component.translatable(name).getString())
                .orElse("");
    }
}
