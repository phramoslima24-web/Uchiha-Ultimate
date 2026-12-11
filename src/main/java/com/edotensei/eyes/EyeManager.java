package com.edotensei.eyes;

import com.edotensei.EdoTenseiAddon;
import com.edotensei.entity.CorpseEntity;
import com.edotensei.entity.HokageEntity;
import com.edotensei.network.EyeProcedurePacket;
import com.edotensei.network.EyesSyncPacket;
import com.edotensei.network.ModNetwork;
import br.com.uchihaultimate.kamui.KamuiRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

/**
 * Logica de SERVIDOR do sistema de olhos: extracao em cadaveres, retirada dos proprios olhos,
 * instalacao/substituicao e a ponte que liga/desliga os poderes originais do Narutoto.
 * Toda validacao acontece aqui; o cliente so envia pedidos.
 */
public final class EyeManager {
    private EyeManager() {}

    public static final int REMOVE_TICKS = 60;
    public static final String CORPSE_MASK_TAG = "edotensei_eyes_extracted";
    /** Marca o corpo de um ninja que estava revivido pelo Edo Tensei: nao permite extrair olhos (evita duplicacao). */
    public static final String REVIVED_CORPSE_TAG = "edotensei_revived_corpse";

    private static final Map<UUID, Removal> REMOVALS = new HashMap<>();

    private static final class Removal {
        final EyeSide side;
        int ticksLeft;

        Removal(EyeSide side, int ticksLeft) {
            this.side = side;
            this.ticksLeft = ticksLeft;
        }
    }

    // ------------------------------------------------------------------ sincronizacao

    public static void syncToSelfAndTrackers(ServerPlayer player, PlayerEyes eyes) {
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new EyesSyncPacket(player.getUUID(), eyes.left, eyes.right));
    }

    public static void syncTo(ServerPlayer viewer, ServerPlayer target) {
        PlayerEyes eyes = PlayerEyes.load(target);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                new EyesSyncPacket(target.getUUID(), eyes.left, eyes.right));
    }

    private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static Component eyeName(Eye eye) {
        return Component.translatable("eye.edotensei." + eye.type.id);
    }

    private static Component sideName(EyeSide side) {
        return Component.translatable("eye_side.edotensei." + side.id);
    }

    // ------------------------------------------------------------------ extracao em cadaveres

    /** Retorna true se o evento de interacao deve ser consumido (o alvo e um cadaver). */
    public static boolean extractFromCorpse(ServerPlayer player, Entity corpse) {
        String entityId;
        int mask;
        if (corpse instanceof CorpseEntity c) {
            // Corpo de um ninja revivido pelo Edo Tensei nao tem olhos para extrair (mesma regra dos Hokages invocados)
            if (c.getPersistentData().getBoolean(REVIVED_CORPSE_TAG)) {
                player.displayClientMessage(Component.translatable("message.edotensei.eye_corpse_none"), true);
                return true;
