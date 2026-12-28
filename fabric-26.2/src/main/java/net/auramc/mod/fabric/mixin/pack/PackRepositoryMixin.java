package net.auramc.mod.fabric.mixin.pack;

import net.auramc.mod.fabric.AuraClient;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {

    @Shadow
    private List<Pack> selected;

    @Inject(method = "openAllSelected", at = @At("RETURN"), cancellable = true)
    private void auramc$openArchives(CallbackInfoReturnable<List<PackResources>> callback) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && (Object) this == minecraft.getResourcePackRepository()) {
            callback.setReturnValue(AuraClient.get().packController().openSelected(selected, callback.getReturnValue()));
        }
    }
}
