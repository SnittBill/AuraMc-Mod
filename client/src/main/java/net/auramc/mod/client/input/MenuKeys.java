package net.auramc.mod.client.input;

import net.auramc.mod.client.adapter.KeyPress;
import net.auramc.mod.input.MenuKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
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

    public Optional<MenuKey> find(KeyPress press) {
        for (Map.Entry<MenuKey, KeyMapping> mapping : mappings.entrySet()) {
            if (press.matches(mapping.getValue())) {
                return Optional.of(mapping.getKey());
            }
        }
        boolean digit = press.key() >= GLFW.GLFW_KEY_1 && press.key() <= GLFW.GLFW_KEY_5;
        return digit ? Optional.of(MenuKey.digit(press.key() - GLFW.GLFW_KEY_0)) : Optional.empty();
    }

    public Optional<MenuKey> findDirection(KeyPress press) {
        return find(press).filter(MenuKey::isDirection);
    }
}
