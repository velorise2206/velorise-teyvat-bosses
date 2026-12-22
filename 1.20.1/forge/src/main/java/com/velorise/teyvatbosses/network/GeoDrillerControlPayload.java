package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.entity.GeoDrillerEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S control packet for {@link GeoDrillerEntity}:
 * toggle drill (LMB), forward drill surge (RMB), cycle pitch mode Level/Down/Up (Space),
 * toggle headlight (F), toggle auto-pave (B).
 */
public record GeoDrillerControlPayload(int action) {
    public static final int ACTION_TOGGLE_DRILL = 1;
    public static final int ACTION_CYCLE_PITCH  = 2;
    public static final int ACTION_TOGGLE_PAVE  = 4;
    public static final int ACTION_DRILL_SURGE  = 5;
    public static final int ACTION_OPEN_CARGO   = 6;

    public static void encode(GeoDrillerControlPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.action);
    }

    public static GeoDrillerControlPayload decode(FriendlyByteBuf buf) {
        return new GeoDrillerControlPayload(buf.readVarInt());
    }

    public static void handleOnServer(GeoDrillerControlPayload payload, ServerPlayer player) {
        if (player.getVehicle() instanceof GeoDrillerEntity driller) {
            driller.handleControlAction(payload.action(), player);
        }
    }
}
