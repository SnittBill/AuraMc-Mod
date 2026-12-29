package net.auramc.mod.client.mixin.font;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.font.providers.BitmapProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BitmapProvider.class)
public interface BitmapProviderAccessor {

    @Accessor("image")
    NativeImage auramc$image();
}
