package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Lightweight, distance-attenuated cinematic camera shake & impact hitstop controller
 * for AAA world bosses (Primo Geovishap roars/slams/shield-counters, Ruin Guard weakpoint
 * breaks, paralysis collapses, and heavy finishers).
 */
public final class BossCameraShake {
    private static float trauma = 0.0F;
    private static float prevTrauma = 0.0F;
    private static float tremor = 0.0F;
    private static float prevTremor = 0.0F;
    private static int tremorTicks = 0;
    private static int tremorMaxTicks = 1;
    private static float impactKick = 0.0F;
    private static float prevImpactKick = 0.0F;
    private static float phase = 0.0F;

    // Client-side impact hitstop (2–4 tick animation freeze-frame + tactile impact punch)
    private static int hitstopTicks = 0;
    private static int hitstopMaxTicks = 1;

    private BossCameraShake() {}

    /**
     * Triggers a distance-attenuated screen shake centered at {@code origin} with falloff up to {@code maxRange}.
     */
    public static void triggerAt(Vec3 origin, float intensity, double maxRange) {
        if (!TeyvatBossesConfig.get().enableCameraShake) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        double dist = mc.player.position().distanceTo(origin);
        if (dist >= maxRange) return;
        float falloff = (float) Math.pow(1.0D - (dist / maxRange), 1.35D);
        float scaled = Mth.clamp(intensity * falloff, 0.0F, 1.0F);
        trauma = Mth.clamp(Math.max(trauma, scaled), 0.0F, 1.0F);
        impactKick = Math.max(impactKick, scaled * 1.4F);
    }

    /**
     * Triggers a sustained seismic ground tremor (low-frequency rumble + vertical impact kick)
     * ideal for heavy slams, explosions, earthquakes, and roar shockwaves.
     */
    public static void triggerTremor(Vec3 origin, float intensity, int durationTicks, double maxRange) {
        if (!TeyvatBossesConfig.get().enableCameraShake) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        double dist = mc.player.position().distanceTo(origin);
        if (dist >= maxRange) return;
        float falloff = (float) Math.pow(1.0D - (dist / maxRange), 1.25D);
        float scaled = Mth.clamp(intensity * falloff, 0.0F, 1.0F);
        tremor = Math.max(tremor, scaled);
        int dur = Mth.clamp(durationTicks, 4, 30);
        if (dur >= tremorTicks) {
            tremorTicks = dur;
            tremorMaxTicks = Math.max(1, dur);
        }
        impactKick = Math.max(impactKick, scaled * 2.2F);
        trauma = Mth.clamp(Math.max(trauma, scaled * 0.72F), 0.0F, 1.0F);
    }

    /**
     * Triggers a crisp client-side impact hitstop (2–4 tick boss pose freeze + camera punch)
     * when the local player is within {@code maxRange} of {@code origin}.
     */
    public static void triggerHitstop(Vec3 origin, int ticks, float shakeIntensity, double maxRange) {
        if (!TeyvatBossesConfig.get().enableHitstop) {
            if (shakeIntensity > 0.0F) triggerAt(origin, shakeIntensity, maxRange);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        double dist = mc.player.position().distanceTo(origin);
        if (dist >= maxRange) return;
        int clamped = Mth.clamp(ticks, 1, 5);
        if (clamped >= hitstopTicks) {
            hitstopTicks = clamped;
            hitstopMaxTicks = Math.max(1, clamped);
        }
        if (shakeIntensity > 0.0F) {
            triggerAt(origin, shakeIntensity, maxRange);
        }
    }

    public static boolean isHitstopActive() {
        return hitstopTicks > 0;
    }

    public static float getHitstopIntensity() {
        if (hitstopTicks <= 0) return 0.0F;
        return Mth.clamp((float) hitstopTicks / (float) Math.max(1, hitstopMaxTicks), 0.0F, 1.0F);
    }

    public static void clientTick() {
        prevTrauma = trauma;
        prevTremor = tremor;
        prevImpactKick = impactKick;
        boolean any = false;
        if (trauma > 0.0F) {
            trauma = Math.max(0.0F, trauma - 0.055F);
            any = true;
        }
        if (impactKick > 0.0F) {
            impactKick *= 0.62F;
            if (impactKick < 0.02F) impactKick = 0.0F;
            any = true;
        }
        if (tremorTicks > 0) {
            tremorTicks--;
            float ratio = (float) tremorTicks / (float) Math.max(1, tremorMaxTicks);
            tremor *= (0.78F + 0.16F * ratio);
            if (tremor < 0.005F) {
                tremor = 0.0F;
                tremorTicks = 0;
            }
            any = true;
        } else if (tremor > 0.0F) {
            tremor = Math.max(0.0F, tremor - 0.08F);
            any = true;
        }
        if (any) {
            phase += 1.0F;
        }
        if (hitstopTicks > 0) {
            hitstopTicks--;
        }
    }

    public static boolean isActive() {
        return trauma > 0.002F || prevTrauma > 0.002F
                || tremor > 0.002F || prevTremor > 0.002F
                || impactKick > 0.01F || prevImpactKick > 0.01F;
    }

    /** Returns {yawOffsetDeg, pitchOffsetDeg, rollOffsetDeg}. */
    public static float[] computeOffsets(float partialTick) {
        float t = Mth.lerp(partialTick, prevTrauma, trauma);
        float tr = Mth.lerp(partialTick, prevTremor, tremor);
        float kick = Mth.lerp(partialTick, prevImpactKick, impactKick);
        if (t <= 0.002F && tr <= 0.002F && kick <= 0.01F) return new float[]{0.0F, 0.0F, 0.0F};
        float power = (float) Math.pow(t, 1.45D);
        float time = (phase + partialTick) * 1.95F;
        float rumble = tr * 1.65F;
        float yaw = Mth.sin(time * 2.4F) * 2.45F * power + Mth.sin(time * 1.15F) * 1.15F * rumble;
        float pitch = Mth.cos(time * 3.0F) * 2.15F * power + Mth.cos(time * 1.35F + 0.5F) * 1.05F * rumble + kick;
        float roll = Mth.sin(time * 1.85F + 0.8F) * 1.85F * power + Mth.sin(time * 1.05F) * 0.90F * rumble;
        return new float[]{
                Mth.clamp(yaw, -3.6F, 3.6F),
                Mth.clamp(pitch, -3.4F, 3.4F),
                Mth.clamp(roll, -2.6F, 2.6F)
        };
    }
}
