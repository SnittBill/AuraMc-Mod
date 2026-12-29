package net.auramc.mod.forge;

import net.auramc.mod.AuraMc;
import net.auramc.mod.client.AuraClient;
import net.auramc.mod.client.ModEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;

@Mod(AuraMc.MOD_ID)
public final class AuraForgeMod {

    private static final String RELEASE_FILE = "release_file";
    private static final boolean SODIUM_LOADED = false;

    public AuraForgeMod(FMLJavaModLoadingContext context) {
        IModInfo mod = context.getContainer().getModInfo();
        AuraClient.start(new ModEnvironment(FMLPaths.GAMEDIR.get(), mod.getOwningFile().getFile().getFilePath(),
                mod.getVersion().toString(), (String) mod.getModProperties().get(RELEASE_FILE), SODIUM_LOADED));
    }
}
