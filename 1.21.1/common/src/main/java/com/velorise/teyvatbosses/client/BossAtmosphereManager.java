package com.velorise.teyvatbosses.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Client-only atmospheric sky/fog tint pulse controller for boss ultimates and phase awakenings.
 * Zero server entities or network packets required; smooth fade-in, hold, and fade-out.
 */
public final class BossAtmosphereManager {
    private static final int MAX_PULSES = 8;
    private static final float MAX_TOTAL_STRENGTH = 0.46F;
    private static final List<AtmoPulse> PULSES = new ArrayList<>();
    private static ClientLevel lastLevel;

    private BossAtmosphereManager() {}

    private static final class AtmoPulse {
        final double x, y, z;
        final float tr, tg, tb;
        final float strength;
        final int maxAge;
        final double maxRange;
        int age;

        AtmoPulse(Vec3 origin, int rgb, float strength, int durationTicks, double maxRange) {
            this.x = origin.x;
            this.y = origin.y;
            this.z = origin.z;
            this.tr = ((rgb >> 16) & 0xFF) / 255.0F;
            this.tg = ((rgb >> 8) & 0xFF) / 255.0F;
            this.tb = (rgb & 0xFF) / 255.0F;
            this.strength = Mth.clamp(strength, 0.05F, MAX_TOTAL_STRENGTH);
            this.maxAge = Math.max(12, durationTicks);
            this.maxRange = Math.max(8.0D, maxRange);
        }
    }

    private static void ensureLevelFresh() {
        ClientLevel lvl = Minecraft.getInstance().level;
        if (lvl != lastLevel) {
            PULSES.clear();
            lastLevel = lvl;
        }
    }

    public static void pulse(Vec3 origin, int targetRgb, float strength, int durationTicks, double maxRange) {
        ensureLevelFresh();
        if (lastLevel == null || origin == null) return;
        // Coalesce near-duplicate pulses of the same color to avoid flicker spam on multi-tick ultimates
        for (AtmoPulse existing : PULSES) {
            float dx = (float) (existing.x - origin.x);
            float dz = (float) (existing.z - origin.z);
            if (dx * dx + dz * dz < 64.0F && existing.maxAge - existing.age > durationTicks / 2) {
                float nr = ((targetRgb >> 16) & 0xFF) / 255.0F;
                float ng = ((targetRgb >> 8) & 0xFF) / 255.0F;
                float nb = (targetRgb & 0xFF) / 255.0F;
                if (Math.abs(existing.tr - nr) < 0.08F && Math.abs(existing.tg - ng) < 0.08F && Math.abs(existing.tb - nb) < 0.08F) {
                    return;
                }
            }
        }
        if (PULSES.size() >= MAX_PULSES) {
            PULSES.remove(0);
        }
        PULSES.add(new AtmoPulse(origin, targetRgb, strength, durationTicks, maxRange));
    }

    public static void clientTick() {
        ensureLevelFresh();
        if (PULSES.isEmpty()) return;
        Iterator<AtmoPulse> it = PULSES.iterator();
        while (it.hasNext()) {
            AtmoPulse p = it.next();
            p.age++;
            if (p.age >= p.maxAge) {
                it.remove();
            }
        }
    }

    /**
     * Blends the given fog/sky RGB array (length 3, values in 0..1) toward active boss atmosphere pulses.
     * Returns {@code true} if the color array was modified.
     */
    public static boolean applyFogTint(float[] rgb, Vec3 camPos, float partialTick) {
        ensureLevelFresh();
        if (PULSES.isEmpty() || rgb == null || rgb.length < 3 || camPos == null) return false;
        float accR = 0.0F;
        float accG = 0.0F;
        float accB = 0.0F;
        float accW = 0.0F;
        for (AtmoPulse p : PULSES) {
            double dist = camPos.distanceTo(new Vec3(p.x, p.y, p.z));
            if (dist >= p.maxRange) continue;
            float distFade = (float) Math.pow(1.0D - (dist / p.maxRange), 1.3D);
            float t = p.age + partialTick;
            float fadeIn = Mth.clamp(t / 6.0F, 0.0F, 1.0F);
            float fadeOut = Mth.clamp((p.maxAge - t) / Math.min(18.0F, p.maxAge * 0.45F), 0.0F, 1.0F);
            float w = p.strength * distFade * fadeIn * fadeOut;
            if (w <= 0.002F) continue;
            accR += p.tr * w;
            accG += p.tg * w;
            accB += p.tb * w;
            accW += w;
        }
        if (accW <= 0.002F) return false;
        float blend = Math.min(MAX_TOTAL_STRENGTH, accW);
        float avgR = accR / accW;
        float avgG = accG / accW;
        float avgB = accB / accW;
        rgb[0] = Mth.lerp(blend, rgb[0], avgR);
        rgb[1] = Mth.lerp(blend, rgb[1], avgG);
        rgb[2] = Mth.lerp(blend, rgb[2], avgB);
        return true;
    }
}
