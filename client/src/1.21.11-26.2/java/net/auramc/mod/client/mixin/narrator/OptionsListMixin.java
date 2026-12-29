package net.auramc.mod.client.mixin.narrator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.OptionsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(OptionsList.class)
abstract class OptionsListMixin {

    @Shadow
    public abstract void addSmall(AbstractWidget first, AbstractWidget second);

    @Unique
    private static boolean auramc$isNarratorOption(OptionInstance<?> option) {
        Options options = Minecraft.getInstance().options;
        return option == options.narrator() || option == options.narratorHotkey();
    }

    @ModifyVariable(method = "addSmall([Lnet/minecraft/client/OptionInstance;)V", at = @At("HEAD"), argsOnly = true)
    private OptionInstance<?>[] auramc$withoutNarrator(OptionInstance<?>[] options) {
        return Arrays.stream(options)
                .filter(option -> !auramc$isNarratorOption(option))
                .toArray(OptionInstance[]::new);
    }

    @Inject(method = "addSmall(Lnet/minecraft/client/gui/components/AbstractWidget;Lnet/minecraft/client/OptionInstance;"
            + "Lnet/minecraft/client/gui/components/AbstractWidget;)V",
            at = @At("HEAD"), cancellable = true)
    private void auramc$skipNarratorPair(AbstractWidget first, OptionInstance<?> option, AbstractWidget second,
                                         CallbackInfo callback) {
        if (auramc$isNarratorOption(option)) {
            if (second != null) {
                addSmall(second, null);
            }
            callback.cancel();
        }
    }
}
