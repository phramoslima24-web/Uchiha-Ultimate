package br.com.uchihaultimate.client;

import br.com.uchihaultimate.UchihaUltimate;
import br.com.uchihaultimate.UuRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UchihaUltimate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class UuClient {
    private UuClient() {}

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(UuRegistry.OBITO_NPC.get(), ObitoNpcRenderer::new);
    }
}
