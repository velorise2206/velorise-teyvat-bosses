package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.item.AnemoDoubleJumpHelper;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import com.velorise.teyvatbosses.network.AnemoDoubleJumpPayload;
import com.velorise.teyvatbosses.network.ThunderLeggingsDashPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Client-side controller detecting mid-air jump presses while wearing {@link AnemoBootsItem}
 * and applying an immediate responsive wind boost before notifying the server.
 */
public final class AnemoBootsClientController {

    private static Consumer<CustomPacketPayload> packetSender;
    private static boolean wasJumpDown = false;
    private static boolean wasSprintDown = false;
    private static int airJumpsRemaining = 1;
    private static int airborneTicks = 0;
    private static int thunderDashClientCd = 0;

    private AnemoBootsClientController() {}

    public static void setPacketSender(Consumer<CustomPacketPayload> sender) {
        packetSender = sender;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            wasJumpDown = false;
            wasSprintDown = false;
            airJumpsRemaining = 1;
            airborneTicks = 0;
            thunderDashClientCd = 0;
            return;
        }
        if (thunderDashClientCd > 0) thunderDashClientCd--;

        LocalPlayer player = mc.player;
        boolean jumpDown = mc.options.keyJump.isDown();
        boolean sprintDown = mc.options.keySprint.isDown();
        // Thunder Surge Elytra: Sprint (Ctrl) pressed mid-glide triggers Electro Dash Boost
        if (player.isFallFlying() && ThunderElytraHelper.isWearingThunderElytra(player)) {
            if (sprintDown && !wasSprintDown && packetSender != null) {
                packetSender.accept(AnemoDoubleJumpPayload.INSTANCE);
            }
            wasSprintDown = sprintDown;
            wasJumpDown = jumpDown;
            return;
        }
        // Thunder Leggings: Sprint (Ctrl) triggers a long forward Electro Dash with lingering DoT trail
        if (sprintDown && !wasSprintDown && mc.screen == null
                && !player.isPassenger() && !player.isFallFlying()
                && ThunderLeggingsHelper.isWearingInfusedLeggings(player)) {
            if (thunderDashClientCd <= 0) {
                thunderDashClientCd = ThunderLeggingsHelper.COOLDOWN_TICKS;
                Vec3 look = player.getLookAngle();
                Vec3 horiz = new Vec3(look.x, 0.0D, look.z);
                if (horiz.lengthSqr() > 1e-4D) {
                    horiz = horiz.normalize();
                    double lift = player.onGround() ? 0.14D : Math.max(0.04D, player.getDeltaMovement().y * 0.25D);
                    player.setDeltaMovement(horiz.x * 1.65D, lift, horiz.z * 1.65D);
                    player.hasImpulse = true;
                    player.fallDistance = 0.0F;
                }
            }
            if (packetSender != null) {
                packetSender.accept(ThunderLeggingsDashPayload.INSTANCE);
            }
        }
        wasSprintDown = sprintDown;
        if (player.onGround() || player.isInWater() || player.isInLava()
                || player.onClimbable() || player.getAbilities().flying || player.isPassenger()) {
            airJumpsRemaining = 1;
            airborneTicks = 0;
            wasJumpDown = jumpDown;
            return;
        }

        airborneTicks++;
        if (jumpDown && !wasJumpDown && airborneTicks >= 2 && airJumpsRemaining > 0
                && !player.isFallFlying() && AnemoDoubleJumpHelper.isWearingInfusedBoots(player) && mc.screen == null) {
            airJumpsRemaining--;
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 1.12D, 0.56D, v.z * 1.12D);
            player.hasImpulse = true;
            player.fallDistance = 0.0F;

            double baseY = player.getY() + 0.1D;
            for (int i = 0; i < 10; i++) {
                double ang = (Math.PI * 2.0D * i) / 10.0D;
                mc.level.addParticle(ParticleTypes.CLOUD,
                        player.getX() + Math.cos(ang) * 0.35D, baseY, player.getZ() + Math.sin(ang) * 0.35D,
                        Math.cos(ang) * 0.06D, 0.01D, Math.sin(ang) * 0.06D);
            }

            if (packetSender != null) {
                packetSender.accept(new AnemoDoubleJumpPayload());
            }
        }
        wasJumpDown = jumpDown;
    }
}
