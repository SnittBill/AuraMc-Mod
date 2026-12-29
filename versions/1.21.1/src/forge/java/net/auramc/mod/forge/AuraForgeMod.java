package net.auramc.mod.forge;

import net.auramc.mod.AuraMc;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(AuraMc.MOD_ID)
public final class AuraForgeMod {

    public AuraForgeMod() {
        ForgeLauncher.launch(ModLoadingContext.get().getActiveContainer().getModInfo());
    }
}
