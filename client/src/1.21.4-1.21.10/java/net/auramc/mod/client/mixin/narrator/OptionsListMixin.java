package net.auramc.mod.client.mixin.narrator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.OptionsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Arrays;

@Mixin(OptionsList.class)
abstract class OptionsListMixin {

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
}
