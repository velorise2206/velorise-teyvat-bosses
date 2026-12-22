package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S packet sent when the player presses Ctrl while wearing Thunder-infused leggings
 * to trigger a forward Electro Dash leaving a damage-over-time lightning trail.
 */
public record ThunderLeggingsDashPayload() {

    public static final ThunderLeggingsDashPayload INSTANCE = new ThunderLeggingsDashPayload();

    public static void encode(ThunderLeggingsDashPayload payload, FriendlyByteBuf buf) {
    }

    public static ThunderLeggingsDashPayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handleOnServer(ThunderLeggingsDashPayload payload, ServerPlayer player) {
        ThunderLeggingsHelper.tryStartDash(player);
    }
}
