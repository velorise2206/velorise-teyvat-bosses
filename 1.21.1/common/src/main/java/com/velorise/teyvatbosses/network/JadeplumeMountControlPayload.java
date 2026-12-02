package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S control packet for {@link JadeplumeMountEntity}:
 * jump/glide, sprint, LMB peck/barrage, RMB charge/spore-nova, and C Activated Overdrive.
 */
public record JadeplumeMountControlPayload(int action) implements CustomPacketPayload {

    public static final int ACTION_JUMP               = 1;
    public static final int ACTION_GLIDE_START        = 2;
    public static final int ACTION_GLIDE_STOP         = 3;
    public static final int ACTION_SPRINT_START       = 4;
    public static final int ACTION_SPRINT_STOP        = 5;
    public static final int ACTION_LMB_PECK           = 6;
    public static final int ACTION_BARRAGE_START      = 7;
    public static final int ACTION_BARRAGE_STOP       = 8;
    public static final int ACTION_RMB_CHARGE         = 9;
    public static final int ACTION_RMB_SPORE_NOVA     = 10;
    public static final int ACTION_OVERDRIVE          = 11;

    public static final Type<JadeplumeMountControlPayload> TYPE =
            new Type<>(TeyvatBossesConstants.id("jadeplume_mount_control"));

    public static final StreamCodec<ByteBuf, JadeplumeMountControlPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    JadeplumeMountControlPayload::action,
                    JadeplumeMountControlPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(JadeplumeMountControlPayload payload, ServerPlayer player) {
        if (player.getVehicle() instanceof JadeplumeMountEntity mount) {
            mount.handleControlAction(payload.action(), player);
        }
    }
}
