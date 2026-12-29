package net.auramc.mod.forge;

import net.auramc.mod.AuraMc;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AuraMc.MOD_ID)
public final class AuraForgeMod {

    public AuraForgeMod(FMLJavaModLoadingContext context) {
        ForgeLauncher.launch(context.getContainer().getModInfo());
    }
}
