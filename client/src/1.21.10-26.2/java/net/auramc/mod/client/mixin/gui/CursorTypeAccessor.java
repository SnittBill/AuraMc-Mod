package net.auramc.mod.client.mixin.gui;

import com.mojang.blaze3d.platform.cursor.CursorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CursorType.class)
public interface CursorTypeAccessor {

    @Invoker("<init>")
    static CursorType auramc$create(String name, long handle) {
        throw new AssertionError();
    }
}
