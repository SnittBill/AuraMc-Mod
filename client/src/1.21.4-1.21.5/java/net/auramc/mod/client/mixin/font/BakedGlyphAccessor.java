package net.auramc.mod.client.mixin.font;

import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BakedGlyph.class)
public interface BakedGlyphAccessor {

    @Accessor("up")
    float auramc$up();

    @Accessor("down")
    float auramc$down();
}
