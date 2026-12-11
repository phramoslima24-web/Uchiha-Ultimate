package br.com.uchihaultimate.client;

import br.com.uchihaultimate.UchihaUltimate;
import br.com.uchihaultimate.UuRegistry;
import br.com.uchihaultimate.entity.ObitoNpcEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.entity.EntityType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Registra o renderer exclusivamente no EntityType tipado do Obito.
 *
 * Importante: nunca procurar a entidade por ResourceLocation e fazer cast
 * de EntityType<?>. Se o ID estiver ausente ou apontar para outro tipo,
 * esse cast pode associar o renderer do Obito a uma entidade vanilla
 * (por exemplo, minecraft:pig), causando ClassCastException durante o render.
 */
@Mod.EventBusSubscriber(modid = UchihaUltimate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class UuClient {
    private static final Logger LOGGER = LogManager.getLogger();

    private UuClient() {}

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        RegistryObject<EntityType<ObitoNpcEntity>> obitoRegistry = UuRegistry.OBITO_NPC;

        if (obitoRegistry == null || !obitoRegistry.isPresent()) {
            LOGGER.error("Uchiha Ultimate: RegistryObject de obito_npc ainda não está registrado. " +
                    "O renderer do Obito não será associado a nenhuma outra entidade.");
            return;
        }

        EntityType<ObitoNpcEntity> obitoType = obitoRegistry.get();
        event.registerEntityRenderer(obitoType, ObitoNpcRenderer::new);
        LOGGER.info("Renderer do Obito registrado para {}", obitoType);
    }
}
