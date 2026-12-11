package com.uchihaultimate.network;

import com.uchihaultimate.UchihaUltimate;
import com.uchihaultimate.core.EyeData;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Canal de rede UNICO do addon (eyes + habilidades do Mangekyou). Ids de mensagem fixos e sem repeticao. */
public final class UUNetwork {
    private UUNetwork() {}

    public static final String VERSION = "3";

    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(UchihaUltimate.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private static boolean registered;

    /** Registra TODOS os pacotes (chamado uma vez no FMLCommonSetupEvent). */
    public static synchronized void register() {
        if (registered) return;
        registered = true;
        int id = 0;
        CH.registerMessage(id++, EyesSyncPacket.class, EyesSyncPacket::encode, EyesSyncPacket::decode, EyesSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(id++, EyeProcedurePacket.class, EyeProcedurePacket::encode, EyeProcedurePacket::decode, EyeProcedurePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(id++, RemoveEyePacket.class, RemoveEyePacket::encode, RemoveEyePacket::decode, RemoveEyePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(id++, InstallEyePacket.class, InstallEyePacket::encode, InstallEyePacket::decode, InstallEyePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(id++, com.uchihaultimate.mangekyou.LearnJutsuPacket.class,
                com.uchihaultimate.mangekyou.LearnJutsuPacket::encode, com.uchihaultimate.mangekyou.LearnJutsuPacket::decode,
                com.uchihaultimate.mangekyou.LearnJutsuPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(id++, com.uchihaultimate.mangekyou.SusanooActionPacket.class,
                com.uchihaultimate.mangekyou.SusanooActionPacket::encode, com.uchihaultimate.mangekyou.SusanooActionPacket::decode,
                com.uchihaultimate.mangekyou.SusanooActionPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(id++, com.uchihaultimate.mangekyou.UseJutsuPacket.class,
                com.uchihaultimate.mangekyou.UseJutsuPacket::encode, com.uchihaultimate.mangekyou.UseJutsuPacket::decode,
                com.uchihaultimate.mangekyou.UseJutsuPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    // ------------------------------------------------------------------ pacotes de olhos

    /** Servidor -> cliente: estado central dos olhos de um jogador (para ele mesmo e para quem o enxerga). */
    public static final class EyesSyncPacket {
        private final UUID player;
        private final EyeData data;

        public EyesSyncPacket(UUID player, EyeData data) {
            this.player = player;
            this.data = data;
        }

        public static void encode(EyesSyncPacket m, FriendlyByteBuf buf) {
            buf.writeUUID(m.player);
            buf.writeNbt(m.data.toTag());
        }

        public static EyesSyncPacket decode(FriendlyByteBuf buf) {
            UUID id = buf.readUUID();
            return new EyesSyncPacket(id, EyeData.fromTag(buf.readNbt()));
        }

        public static void handle(EyesSyncPacket m, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> com.uchihaultimate.eyes.ClientEyeCache.put(m.player, m.data));
            c.setPacketHandled(true);
        }
    }
}
