package net.auramc.mod.client.mixin.shader;

import net.auramc.mod.client.adapter.LobbyTextShader;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.ShaderProgram;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderManager.class)
abstract class ShaderManagerMixin {

    @Inject(method = "getProgram", at = @At("HEAD"), cancellable = true)
    private void auramc$replaceTextProgram(ShaderProgram shader, CallbackInfoReturnable<CompiledShaderProgram> callback) {
        if (shader == CoreShaders.RENDERTYPE_TEXT) {
            LobbyTextShader.get().activeProgram().ifPresent(callback::setReturnValue);
        }
    }
}
