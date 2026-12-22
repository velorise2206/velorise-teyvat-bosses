package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import com.velorise.teyvatbosses.network.RuinSubControlPayload;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Client-side 6-DoF submarine pilot controller, camera banking/recoil generator,
 * Alex's Caves-style 1st-person glass canopy visor overlay, and Fontaine cockpit HUD.
 */
public final class RuinSubClientController {
    public static final float THIRD_PERSON_ZOOM = 7.8F;
    private static final ResourceLocation VISOR_TEX = TeyvatBossesConstants.id("textures/gui/sub_cockpit_visor.png");
    private static final ResourceLocation HUD_TEX = TeyvatBossesConstants.id("textures/gui/ruin_sub_hud.png");
    private static final String[] COMPASS_DIRS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    private static Consumer<RuinSubControlPayload> packetSender = p -> {};
    private static boolean prevRmb = false;
    private static int lastSubId = -1;
    private static int mountGraceTicks = 0;
    private static boolean waitingForRmbRelease = false;
    private static int boostPulseTick = 0;
    private static float lastFwd = 0.0F;
    private static float lastStrafe = 0.0F;
    private static int lastVert = 0;
    private static int heartbeat = 0;

    // Smooth 1st-person cockpit camera inertia/delay, banking & recoil feedback
    private static float recoilPitch = 0.0F;
    private static float prevRecoilPitch = 0.0F;
    private static float lagYaw = 0.0F;
    private static float prevLagYaw = 0.0F;
    private static float lagPitch = 0.0F;
    private static float prevLagPitch = 0.0F;
    private static float lagRoll = 0.0F;
    private static float prevLagRoll = 0.0F;
    private static float lastPilotYaw = 0.0F;
    private static float lastPilotPitch = 0.0F;
    private static boolean hasLastPilotAngles = false;
    private static boolean targetLocked = false;
    private static float trailHpFrac = 1.0F;
    private static float trailEnFrac = 1.0F;

    private RuinSubClientController() {}

    public static void setPacketSender(Consumer<RuinSubControlPayload> sender) {
        packetSender = sender != null ? sender : p -> {};
    }

    public static boolean isPilotingSubmersible() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getVehicle() instanceof RuinSubmersibleEntity;
    }

    public static RuinSubmersibleEntity getPilotedSubmersible() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof RuinSubmersibleEntity sub) {
            return sub;
        }
        return null;
    }

    public static float[] computeCameraOffsets(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        RuinSubmersibleEntity sub = getPilotedSubmersible();
        if (sub == null) {
            return new float[]{0.0F, 0.0F, 0.0F};
        }
        float pitchOff = Mth.lerp(partialTick, prevRecoilPitch, recoilPitch);
        float yawOff = 0.0F;
        float rollOff = 0.0F;
        if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            yawOff = Mth.lerp(partialTick, prevLagYaw, lagYaw);
            pitchOff += Mth.lerp(partialTick, prevLagPitch, lagPitch);
            rollOff = Mth.lerp(partialTick, prevLagRoll, lagRoll);
            float spool = sub.getEngineSpool();
            if (spool > 0.05F && spool < 0.92F) {
                float t = sub.tickCount + partialTick;
                float amp = Mth.sin(spool * Mth.PI) * 0.35F;
                pitchOff += Mth.sin(t * 2.4F) * amp;
                rollOff += Mth.cos(t * 2.9F) * amp * 1.15F;
            }
        }
        return new float[]{yawOff, pitchOff, rollOff};
    }

    public static void tick(Minecraft mc) {
        prevRecoilPitch = recoilPitch;
        recoilPitch *= 0.68F;
        if (Math.abs(recoilPitch) < 0.02F) recoilPitch = 0.0F;

        prevLagYaw = lagYaw;
        prevLagPitch = lagPitch;
        prevLagRoll = lagRoll;

        if (mc.player == null || mc.screen != null || !(mc.player.getVehicle() instanceof RuinSubmersibleEntity sub)) {
            prevRmb = false;
            lastSubId = -1;
            mountGraceTicks = 0;
            waitingForRmbRelease = false;
            boostPulseTick = 0;
            lastFwd = 0.0F;
            lastStrafe = 0.0F;
            lastVert = 0;
            heartbeat = 0;
            lagYaw = prevLagYaw = 0.0F;
            lagPitch = prevLagPitch = 0.0F;
            lagRoll = prevLagRoll = 0.0F;
            hasLastPilotAngles = false;
            targetLocked = false;
            trailHpFrac = 1.0F;
            trailEnFrac = 1.0F;
            return;
        }

        // Keep pilot locked out of vanilla swimming/sprinting/item-use states while diving with CTRL
        mc.player.setSwimming(false);
        mc.player.setSprinting(false);
        if (mc.player.isUsingItem()) {
            mc.player.stopUsingItem();
        }

        // Enforce 180-deg cockpit look clamp (±90 deg yaw, ±52 deg pitch) & weighty camera inertia in 1st-person
        boolean firstPerson = mc.options.getCameraType() == CameraType.FIRST_PERSON;
        sub.setFirstPersonClampActive(firstPerson);
        if (firstPerson) {
            sub.clampFirstPersonLook(mc.player);
            float curYaw = mc.player.getYRot();
            float curPitch = mc.player.getXRot();
            if (!hasLastPilotAngles || sub.getId() != lastSubId) {
                lastPilotYaw = curYaw;
                lastPilotPitch = curPitch;
                hasLastPilotAngles = true;
            }
            float dYaw = Mth.wrapDegrees(curYaw - lastPilotYaw);
            float dPitch = curPitch - lastPilotPitch;
            lastPilotYaw = curYaw;
            lastPilotPitch = curPitch;

            float targetLagYaw = Mth.clamp(-dYaw * 0.42F - sub.getYawRate() * 1.35F, -12.0F, 12.0F);
            float targetLagPitch = Mth.clamp(-dPitch * 0.34F + sub.getHullPitchDeg() * 0.14F, -8.5F, 8.5F);
            float targetLagRoll = Mth.clamp(sub.getHullRollDeg() * 0.34F - dYaw * 0.16F, -8.5F, 8.5F);

            lagYaw = Mth.lerp(0.20F, lagYaw, targetLagYaw);
            lagPitch = Mth.lerp(0.20F, lagPitch, targetLagPitch);
            lagRoll = Mth.lerp(0.18F, lagRoll, targetLagRoll);
        } else {
            lagYaw = Mth.lerp(0.28F, lagYaw, 0.0F);
            lagPitch = Mth.lerp(0.28F, lagPitch, 0.0F);
            lagRoll = Mth.lerp(0.28F, lagRoll, 0.0F);
            hasLastPilotAngles = false;
        }
        long win = mc.getWindow().getWindow();
        float fwd = (mc.options.keyUp.isDown() ? 1.0F : 0.0F) - (mc.options.keyDown.isDown() ? 1.0F : 0.0F);
        float strafe = (mc.options.keyLeft.isDown() ? 1.0F : 0.0F) - (mc.options.keyRight.isDown() ? 1.0F : 0.0F);
        boolean space = mc.options.keyJump.isDown();
        boolean ctrl = mc.options.keySprint.isDown();
        int vert = (space ? 1 : 0) - (ctrl ? 1 : 0);

        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (sub.getId() != lastSubId) {
            lastSubId = sub.getId();
            mountGraceTicks = 8;
            waitingForRmbRelease = true;
            prevRmb = false;
        }
        if (mountGraceTicks > 0) mountGraceTicks--;
        if (waitingForRmbRelease) {
            if (!rmb) waitingForRmbRelease = false;
            rmb = false;
        } else if (mountGraceTicks > 0) {
            rmb = false;
        }
        boolean keyR = TeyvatBossesKeybinds.isDown(TeyvatBossesKeybinds.VEHICLE_ACTION);

        boolean boostHeld = keyR && sub.getEnergy() > 1.0F && sub.isInOrOnWater();
        sub.setClientPilotInputs(fwd, strafe, vert, boostHeld);

        int action = RuinSubmersibleEntity.ACTION_NONE;
        if (lmb && sub.canClientFireTorpedo()) {
            action = RuinSubmersibleEntity.ACTION_TORPEDO;
            sub.markClientTorpedoFired();
            recoilPitch = -1.5F;
        } else if (rmb && !prevRmb && sub.canClientTriggerSonar()) {
            action = RuinSubmersibleEntity.ACTION_SONAR;
            sub.markClientSonarTriggered();
            recoilPitch = -1.1F;
        } else if (boostHeld) {
            if (boostPulseTick <= 0) {
                action = RuinSubmersibleEntity.ACTION_DASH;
                boostPulseTick = 3;
            } else {
                boostPulseTick--;
            }
        } else {
            boostPulseTick = 0;
        }

        prevRmb = rmb;
        Vec3 aim = mc.player.getLookAngle();

        if (mc.level != null && (sub.tickCount & 1) == 0) {
            Vec3 eyePos = mc.player.getEyePosition();
            LivingEntity lock = sub.findConeTarget(mc.level, eyePos, aim, 42.0D);
            targetLocked = lock != null;
        }

        boolean inputChanged = (fwd != lastFwd || strafe != lastStrafe || vert != lastVert);
        boolean moving = (fwd != 0.0F || strafe != 0.0F || vert != 0);
        heartbeat++;

        int impactAction = sub.consumeClientPendingImpact();
        if (impactAction != RuinSubmersibleEntity.ACTION_NONE) {
            recoilPitch = (impactAction == RuinSubmersibleEntity.ACTION_IMPACT_HEAVY) ? -4.2F
                    : (impactAction == RuinSubmersibleEntity.ACTION_IMPACT_MEDIUM ? -2.4F : -1.1F);
            packetSender.accept(new RuinSubControlPayload(fwd, strafe, vert, impactAction, (float) aim.x, (float) aim.y, (float) aim.z));
        }

        if (inputChanged || action != RuinSubmersibleEntity.ACTION_NONE || (moving && heartbeat >= 5)) {
            lastFwd = fwd;
            lastStrafe = strafe;
            lastVert = vert;
            heartbeat = 0;
            packetSender.accept(new RuinSubControlPayload(fwd, strafe, vert, action, (float) aim.x, (float) aim.y, (float) aim.z));
        }
    }

    public static void renderHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !(mc.player.getVehicle() instanceof RuinSubmersibleEntity sub)) {
            return;
        }
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int cx = sw / 2;

        // Exact vanilla Minecraft crosshair center pixel: (sw - 15) / 2 + 7
        int crossX = (sw - 15) / 2 + 7;
        int crossY = (sh - 15) / 2 + 7;

        // 1st-person Fontaine curved glass canopy overlay + pixel-aligned reticle
        if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            g.blit(VISOR_TEX, 0, 0, 0.0F, 0.0F, sw, sh, sw, sh);
            RenderSystem.disableBlend();

            // Pixel-perfect symmetric corner brackets centered strictly on vanilla '+' crosshair
            int retCol = targetLocked ? 0xFFF59E0B : 0xAA22D3EE;
            int r = targetLocked ? 11 : 8;
            // Top-left corner
            g.fill(crossX - r, crossY - r, crossX - r + 4, crossY - r + 1, retCol);
            g.fill(crossX - r, crossY - r, crossX - r + 1, crossY - r + 4, retCol);
            // Top-right corner
            g.fill(crossX + r - 3, crossY - r, crossX + r + 1, crossY - r + 1, retCol);
            g.fill(crossX + r, crossY - r, crossX + r + 1, crossY - r + 4, retCol);
            // Bottom-left corner
            g.fill(crossX - r, crossY + r, crossX - r + 4, crossY + r + 1, retCol);
            g.fill(crossX - r, crossY + r - 3, crossX - r + 1, crossY + r + 1, retCol);
            // Bottom-right corner
            g.fill(crossX + r - 3, crossY + r, crossX + r + 1, crossY + r + 1, retCol);
            g.fill(crossX + r, crossY + r - 3, crossX + r + 1, crossY + r + 1, retCol);

            if (targetLocked) {
                g.drawCenteredString(mc.font, Component.translatable("hud.velorise_teyvat_bosses.sub.lock"), crossX, crossY + 15, 0xFFFBBF24);
            }
            int pitchInt = Math.round(-sub.getHullPitchDeg());
            if (Math.abs(pitchInt) >= 3) {
                String pTxt = (pitchInt > 0 ? "+" : "") + pitchInt + "\u00B0";
                g.drawString(mc.font, pTxt, crossX + 16, crossY - 3, 0xCC67E8F9, false);
            }
        }

        RenderSystem.enableBlend();

        // Fontaine Bottom-Left Telemetry Panel with layered glass-and-brass pressure gauges
        int panelX = 6;
        int panelW = 148;
        int panelH = 54;
        int panelY = sh - panelH - 6;
        drawFontainePanel(g, panelX, panelY, panelW, panelH, 0xFF38BDF8);

        long nowMs = System.currentTimeMillis();
        float animPhase = (nowMs % 2400L) / 2400.0F;
        float pulse = 0.5F + 0.5F * Mth.sin((nowMs % 900L) / 900.0F * Mth.TWO_PI);

        float hpFrac = Mth.clamp(sub.getHealth() / Math.max(1.0F, sub.getMaxHealth()), 0.0F, 1.0F);
        trailHpFrac = hpFrac < trailHpFrac ? Mth.lerp(0.08F, trailHpFrac, hpFrac) : hpFrac;
        int hpPct = Math.round(hpFrac * 100.0F);
        boolean hpCrit = hpPct <= 25;
        g.blit(HUD_TEX, panelX + 5, panelY + 4, 0, 0, 14, 14, 256, 128);
        drawFontaineGauge(g, panelX + 21, panelY + 4, 0, hpCrit ? 80 : 64, hpFrac, trailHpFrac,
                hpCrit ? 0xAAFF7A70 : 0x88E0FCFF, animPhase, hpCrit ? pulse : 0.0F, 0xFFEF4444);
        g.drawString(mc.font, hpPct + "%", panelX + 117, panelY + 7, hpCrit ? 0xFFFF8888 : 0xFFA5F3FC, true);

        float enFrac = Mth.clamp(sub.getEnergy() / Math.max(1.0F, sub.getMaxEnergy()), 0.0F, 1.0F);
        boolean eternal = sub.hasEternalBattery();
        float shownEn = eternal ? 1.0F : enFrac;
        trailEnFrac = shownEn < trailEnFrac ? Mth.lerp(0.10F, trailEnFrac, shownEn) : shownEn;
        int enPct = Math.round(enFrac * 100.0F);
        boolean enLow = !eternal && enPct <= 15;
        boolean boostingNowHud = sub.isClientBoosting();
        g.blit(HUD_TEX, panelX + 5, panelY + 21, 32, 0, 14, 14, 256, 128);
        drawFontaineGauge(g, panelX + 21, panelY + 21, 104, eternal ? 80 : 64, shownEn, trailEnFrac,
                eternal ? 0x99F5D0FE : 0x88FEF08A, (animPhase + 0.35F) % 1.0F,
                enLow ? pulse : (boostingNowHud ? pulse * 0.85F : 0.0F),
                enLow ? 0xFFF59E0B : 0xFF38BDF8);
        g.drawString(mc.font, eternal ? "∞" : (enPct + "%"), panelX + 117, panelY + 24,
                eternal ? 0xFFE8B4FF : (enLow ? 0xFFFF9E64 : 0xFFFCD34D), true);

        int speedKt = Math.round((float) (sub.getDeltaMovement().length() * 20.0D * 1.94D));
        float normYaw = ((sub.getYRot() % 360.0F) + 360.0F) % 360.0F;
        String heading = COMPASS_DIRS[Math.round(normYaw / 45.0F) & 7];
        g.blit(HUD_TEX, panelX + 5, panelY + 37, 16, 0, 14, 14, 256, 128);
        g.drawString(mc.font, "Y:" + (int) sub.getY() + "  " + speedKt + "kt  " + heading, panelX + 22, panelY + 40, 0xFFC8DCEB, true);

        // Compact Bottom-Right Icon Dock (6 Torpedo Pips + 3 Bordered Skill Icons -> ZERO text overlap!)
        int slotSize = 20;
        int gap = 3;
        int dockW = 3 * slotSize + 2 * gap + 10; // 76px wide, identical to RuinMechCockpitHud
        int dockH = 44;
        int dockX = sw - dockW - 6;
        int dockY = sh - dockH - 6;
        drawFontainePanel(g, dockX, dockY, dockW, dockH, 0xFFF59E0B);

        int ammo = sub.getTorpedoAmmo();
        for (int i = 0; i < RuinSubmersibleEntity.MAX_TORPEDOES; i++) {
            int px = dockX + 8 + i * 10;
            int py = dockY + 4;
            int u = (i < ammo) ? (targetLocked ? 64 : 48) : 56;
            g.blit(HUD_TEX, px, py, u, 2, 6, 10, 256, 128);
        }

        boolean torpReady = sub.canClientFireTorpedo();
        boolean sonarReady = sub.canClientTriggerSonar();
        boolean boostingNow = sub.isClientBoosting();
        boolean boostReady = sub.getEnergy() > 1.0F && sub.isInOrOnWater();

        String boostKey = TeyvatBossesKeybinds.VEHICLE_ACTION.getTranslatedKeyMessage().getString();
        if (boostKey.length() > 2) boostKey = boostKey.substring(0, 2).toUpperCase(java.util.Locale.ROOT);
        String[] badges = {"L", "R", boostKey};
        boolean[] ready = {torpReady, sonarReady, boostReady};
        int[] badgeColors = {0xFFFCD34D, 0xFF67E8F9, boostingNow ? 0xFF22D3EE : 0xFFFCD34D};

        for (int i = 0; i < 3; i++) {
            int sx = dockX + 5 + i * (slotSize + gap);
            int sy = dockY + 18;
            g.blit(HUD_TEX, sx, sy, i * 24, 24, 20, 20, 256, 128);
            if (!ready[i]) {
                g.fill(sx, sy, sx + 20, sy + 20, 0x99000000);
            } else if (i == 2 && boostingNow) {
                g.fill(sx + 1, sy + 1, sx + 19, sy + 19, 0x5522D3EE);
            } else if (i == 0 && targetLocked) {
                g.renderOutline(sx, sy, 20, 20, 0xFFFBBF24);
            }
            String lbl = badges[i];
            int lw = mc.font.width(lbl);
            g.fill(sx + 20 - lw - 2, sy + 11, sx + 20, sy + 20, 0xCC0A1420);
            g.drawString(mc.font, lbl, sx + 19 - lw, sy + 12, badgeColors[i], false);
        }

        RenderSystem.disableBlend();
    }

    private static void drawFontainePanel(GuiGraphics g, int x, int y, int w, int h, int accentCol) {
        // Deep oceanic glass backdrop + subtle inner bezel
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xD206111B);
        g.renderOutline(x, y, w, h, 0xFF0C1D2B);
        g.renderOutline(x + 1, y + 1, w - 2, h - 2, (accentCol & 0x00FFFFFF) | 0x66000000);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x33A5F3FC);
        // Fontaine burnished-brass corner brackets
        int brass = 0xFFE6BA65;
        int brassDk = 0xFF8C6126;
        // Top-left
        g.fill(x, y, x + 5, y + 1, brass);
        g.fill(x, y, x + 1, y + 5, brass);
        g.fill(x + 1, y + 1, x + 2, y + 2, brassDk);
        // Top-right
        g.fill(x + w - 5, y, x + w, y + 1, brass);
        g.fill(x + w - 1, y, x + w, y + 5, brass);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, brassDk);
        // Bottom-left
        g.fill(x, y + h - 1, x + 5, y + h, brass);
        g.fill(x, y + h - 5, x + 1, y + h, brass);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, brassDk);
        // Bottom-right
        g.fill(x + w - 5, y + h - 1, x + w, y + h, brass);
        g.fill(x + w - 1, y + h - 5, x + w, y + h, brass);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, brassDk);
    }

    private static void drawFontaineGauge(GuiGraphics g, int x, int y, int baseU, int fillV,
                                          float pct, float trailPct, int trailCol,
                                          float shimmerPhase, float alertPulse, int alertRgb) {
        final int gw = 92;
        final int gh = 14;
        final int innerX = 3;
        final int innerW = 86;

        // 1. Dark recessed glass channel background
        g.blit(HUD_TEX, x, y, baseU, 48, gw, gh, 256, 128);

        // 2. Smooth trailing damage / drain lag bar
        int fillW = Math.round(innerW * Mth.clamp(pct, 0.0F, 1.0F));
        int trailW = Math.round(innerW * Mth.clamp(trailPct, 0.0F, 1.0F));
        if (trailW > fillW) {
            g.fill(x + innerX + fillW, y + 3, x + innerX + trailW, y + 11, trailCol);
        }

        // 3. Rich 3D glass-tube fill clipped strictly inside the inner window
        if (fillW > 0) {
            g.blit(HUD_TEX, x + innerX, y + 3, baseU + innerX, fillV + 3, fillW, 8, 256, 128);
            // Live traveling specular shimmer gliding across the filled portion
            int sheenCenter = Math.round(shimmerPhase * (innerW + 24)) - 12;
            int sx0 = Math.max(0, sheenCenter - 6);
            int sx1 = Math.min(fillW, sheenCenter + 6);
            if (sx1 > sx0) {
                g.fill(x + innerX + sx0, y + 3, x + innerX + sx1, y + 6, 0x38FFFFFF);
                int core0 = Math.max(0, sheenCenter - 2);
                int core1 = Math.min(fillW, sheenCenter + 2);
                if (core1 > core0) {
                    g.fill(x + innerX + core0, y + 3, x + innerX + core1, y + 10, 0x2CFFFFFF);
                }
            }
            // Crisp glowing leading meniscus at the right edge of the liquid/energy
            if (fillW < innerW) {
                g.fill(x + innerX + fillW - 1, y + 3, x + innerX + fillW, y + 11, 0xBBFFFFFF);
            }
        }

        // 4. Ornate Fontaine brass/verdigris bezel + glass highlight + gauge ticks OVER the fill
        g.blit(HUD_TEX, x, y, baseU, 96, gw, gh, 256, 128);

        // 5. Optional pulsing glow border on low HP / low energy / boost overdrive
        if (alertPulse > 0.02F) {
            int alpha = Mth.clamp(Math.round(alertPulse * 150.0F), 0, 150);
            int pulseCol = (alpha << 24) | (alertRgb & 0x00FFFFFF);
            g.renderOutline(x, y, gw, gh, pulseCol);
        }
    }
}
