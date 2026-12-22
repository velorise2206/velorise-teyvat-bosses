package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * C2S network payload carrying full 6-DoF movement inputs (forward, strafe, vertical),
 * combat/utility actions, and aim vector for {@link RuinSubmersibleEntity}.
 */
public record RuinSubControlPayload(
        float forwardInput,
        float strafeInput,
        int verticalInput,
        int action,
        float aimX,
        float aimY,
        float aimZ
) {

    public static void encode(RuinSubControlPayload msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.forwardInput);
        buf.writeFloat(msg.strafeInput);
        buf.writeVarInt(msg.verticalInput);
        buf.writeVarInt(msg.action);
        buf.writeFloat(msg.aimX);
        buf.writeFloat(msg.aimY);
        buf.writeFloat(msg.aimZ);
    }

    public static RuinSubControlPayload decode(FriendlyByteBuf buf) {
        return new RuinSubControlPayload(
                buf.readFloat(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat()
        );
    }

    public static void handleOnServer(RuinSubControlPayload payload, ServerPlayer player) {
        if (player != null && player.getVehicle() instanceof RuinSubmersibleEntity sub
                && player.level() instanceof ServerLevel sl) {
            sub.handlePilotControl(sl, player, payload.forwardInput, payload.strafeInput,
                    payload.verticalInput, payload.action,
                    new Vec3(payload.aimX, payload.aimY, payload.aimZ));
        }
    }
}
