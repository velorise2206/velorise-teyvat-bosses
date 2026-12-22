package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Forge 1.20.1 {@link SimpleChannel} registering all 7 C2S gameplay/mount/mech packets.
 */
public final class TeyvatBossesNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            TeyvatBossesConstants.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private TeyvatBossesNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        int id = 0;

        CHANNEL.registerMessage(id++, AnemoDoubleJumpPayload.class,
                AnemoDoubleJumpPayload::encode,
                AnemoDoubleJumpPayload::decode,
                wrapC2S(AnemoDoubleJumpPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, ThunderLeggingsDashPayload.class,
                ThunderLeggingsDashPayload::encode,
                ThunderLeggingsDashPayload::decode,
                wrapC2S(ThunderLeggingsDashPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, GeoDrillerControlPayload.class,
                GeoDrillerControlPayload::encode,
                GeoDrillerControlPayload::decode,
                wrapC2S(GeoDrillerControlPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, GoldflameQucusaurControlPayload.class,
                GoldflameQucusaurControlPayload::encode,
                GoldflameQucusaurControlPayload::decode,
                wrapC2S(GoldflameQucusaurControlPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, JadeplumeMountControlPayload.class,
                JadeplumeMountControlPayload::encode,
                JadeplumeMountControlPayload::decode,
                wrapC2S(JadeplumeMountControlPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, RuinMechSkillPayload.class,
                RuinMechSkillPayload::encode,
                RuinMechSkillPayload::decode,
                wrapC2S(RuinMechSkillPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, RuinSubControlPayload.class,
                RuinSubControlPayload::encode,
                RuinSubControlPayload::decode,
                wrapC2S(RuinSubControlPayload::handleOnServer),
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    private static <T> BiConsumer<T, Supplier<NetworkEvent.Context>> wrapC2S(BiConsumer<T, ServerPlayer> handler) {
        return (msg, ctxSup) -> {
            NetworkEvent.Context ctx = ctxSup.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) {
                    handler.accept(msg, sender);
                }
            });
            ctx.setPacketHandled(true);
        };
    }
}
