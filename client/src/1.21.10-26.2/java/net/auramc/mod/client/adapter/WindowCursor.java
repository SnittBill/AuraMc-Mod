package net.auramc.mod.client.adapter;

import com.mojang.blaze3d.platform.cursor.CursorType;
import net.auramc.mod.AuraMc;
import net.auramc.mod.client.mixin.gui.CursorTypeAccessor;

public final class WindowCursor {

    private CursorType cursor = CursorType.DEFAULT;
    private long handle;

    public void show(GuiCanvas canvas, long wanted) {
        if (wanted != handle) {
            handle = wanted;
            cursor = wanted == 0 ? CursorType.DEFAULT : CursorTypeAccessor.auramc$create(AuraMc.MOD_ID, wanted);
        }
        canvas.requestCursor(cursor);
    }

    public void reset() {
    }
}
