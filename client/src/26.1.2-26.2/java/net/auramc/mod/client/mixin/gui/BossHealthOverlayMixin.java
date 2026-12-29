package net.auramc.mod.client.mixin.gui;

import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.adapter.GuiCanvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
abstract class BossHealthOverlayMixin {

    @Unique
    private static final int AURAMC$BAR_HEIGHT = 19;

    @Unique
    private int auramc$hudRows;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void auramc$drawHud(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        auramc$hudRows = AuraClient.get().hudRenderer().draw(new GuiCanvas(graphics));
    }

    @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 12))
    private int auramc$moveBarsBelowHud(int y) {
        return y + AURAMC$BAR_HEIGHT * auramc$hudRows;
    }
}
