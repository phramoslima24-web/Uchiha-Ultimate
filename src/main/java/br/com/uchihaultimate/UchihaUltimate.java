package br.com.uchihaultimate;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(UchihaUltimate.MODID)
public final class UchihaUltimate {
    public static final String MODID = "uchiha_ultimate";

    public UchihaUltimate() {
        UuRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
