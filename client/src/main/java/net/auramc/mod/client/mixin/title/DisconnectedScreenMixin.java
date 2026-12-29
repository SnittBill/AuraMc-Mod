package net.auramc.mod.client.mixin.title;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DisconnectedScreen.class)
abstract class DisconnectedScreenMixin {

    @Shadow
    @Final
    private Component buttonText;

    @Redirect(method = "init", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/gui/screens/DisconnectedScreen;"
                    + "buttonText:Lnet/minecraft/network/chat/Component;"))
    private Component auramc$nameTitleScreen(DisconnectedScreen screen) {
        boolean leadsToServerList = buttonText.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("gui.toMenu");
        return leadsToServerList ? Component.translatable("gui.toTitle") : buttonText;
    }
}
