package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S control packet for {@link JadeplumeMountEntity}:
 * jump, sprint, LMB peck/barrage, RMB charge/spore-nova, and C Activated Overdrive.
 */
public record JadeplumeMountControlPayload(int action) {

    public static final int ACTION_JUMP               = 1;
    public static final int ACTION_SPRINT_START       = 4;
    public static final int ACTION_SPRINT_STOP        = 5;
    public static final int ACTION_LMB_PECK           = 6;
    public static final int ACTION_BARRAGE_START      = 7;
    public static final int ACTION_BARRAGE_STOP       = 8;
    public static final int ACTION_RMB_CHARGE         = 9;
    public static final int ACTION_RMB_SPORE_NOVA     = 10;
    public static final int ACTION_OVERDRIVE          = 11;

    public static void encode(JadeplumeMountControlPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.action);
    }

    public static JadeplumeMountControlPayload decode(FriendlyByteBuf buf) {
        return new JadeplumeMountControlPayload(buf.readVarInt());
    }

    public static void handleOnServer(JadeplumeMountControlPayload payload, ServerPlayer player) {
        if (player.getVehicle() instanceof JadeplumeMountEntity mount) {
            mount.handleControlAction(payload.action(), player);
        }
    }
}
