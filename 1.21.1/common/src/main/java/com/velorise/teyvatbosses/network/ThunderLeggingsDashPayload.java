package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S packet sent when the player presses Ctrl while wearing Thunder-infused leggings
 * to trigger a forward Electro Dash leaving a damage-over-time lightning trail.
 */
public record ThunderLeggingsDashPayload() implements CustomPacketPayload {

    public static final ThunderLeggingsDashPayload INSTANCE = new ThunderLeggingsDashPayload();

    public static final Type<ThunderLeggingsDashPayload> TYPE =
            new Type<>(TeyvatBossesConstants.id("thunder_leggings_dash"));

    public static final StreamCodec<ByteBuf, ThunderLeggingsDashPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ThunderLeggingsDashPayload payload, ServerPlayer player) {
        ThunderLeggingsHelper.tryStartDash(player);
    }
}
