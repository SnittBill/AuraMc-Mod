package net.auramc.mod.client.mixin.pack;

import net.auramc.mod.client.AuraClient;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Options.class)
abstract class OptionsMixin {

    @Shadow
    public List<String> resourcePacks;

    @Shadow
    public boolean onboardAccessibility;

    @Inject(method = "loadSelectedResourcePacks", at = @At("HEAD"))
    private void auramc$prepareStartup(PackRepository repository, CallbackInfo callback) {
        AuraClient.get().packController().prepareStartup(resourcePacks);
        onboardAccessibility = false;
    }

    @Inject(method = "updateResourcePacks", at = @At("HEAD"))
    private void auramc$rememberSelection(PackRepository repository, CallbackInfo callback) {
        AuraClient.get().packController().onSelectionChanged(repository, resourcePacks);
    }
}
