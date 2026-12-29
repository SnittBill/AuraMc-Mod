package net.auramc.mod.client.mixin.shader;

import net.auramc.mod.client.adapter.LobbyTextShader;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
abstract class ShaderReloadMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void auramc$reloadLobbyTextShader(CallbackInfo callback) {
        LobbyTextShader.get().reload();
    }
}
