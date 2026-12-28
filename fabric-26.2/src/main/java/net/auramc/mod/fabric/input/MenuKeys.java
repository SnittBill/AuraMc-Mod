package net.auramc.mod.fabric.input;

import net.auramc.mod.input.MenuKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class MenuKeys {

    private final Map<MenuKey, KeyMapping> mappings = new EnumMap<>(MenuKey.class);

    public MenuKeys(Options options) {
        mappings.put(MenuKey.UP, options.keyUp);
        mappings.put(MenuKey.DOWN, options.keyDown);
        mappings.put(MenuKey.LEFT, options.keyLeft);
        mappings.put(MenuKey.RIGHT, options.keyRight);
        mappings.put(MenuKey.JUMP, options.keyJump);
        mappings.put(MenuKey.SNEAK, options.keyShift);
    }

    public Optional<MenuKey> find(KeyEvent event) {
        for (Map.Entry<MenuKey, KeyMapping> mapping : mappings.entrySet()) {
            if (mapping.getValue().matches(event)) {
                return Optional.of(mapping.getKey());
            }
        }
        boolean digit = event.key() >= GLFW.GLFW_KEY_1 && event.key() <= GLFW.GLFW_KEY_5;
        return digit ? Optional.of(MenuKey.digit(event.key() - GLFW.GLFW_KEY_0)) : Optional.empty();
    }

    public Optional<MenuKey> findDirection(KeyEvent event) {
        return find(event).filter(MenuKey::isDirection);
    }
}
