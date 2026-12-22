package com.velorise.teyvatbosses.network;

import com.velorise.teyvatbosses.entity.RuinMechEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S payload sent when a pilot triggers one of the Ruin Mech combat skills.
 */
public record RuinMechSkillPayload(int skillId) {

    public static void encode(RuinMechSkillPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.skillId);
    }

    public static RuinMechSkillPayload decode(FriendlyByteBuf buf) {
        return new RuinMechSkillPayload(buf.readVarInt());
    }

    public static void handleOnServer(RuinMechSkillPayload payload, ServerPlayer player) {
        if (player.getVehicle() instanceof RuinMechEntity mech) {
            mech.tryTriggerSkill(payload.skillId());
        }
    }
}
