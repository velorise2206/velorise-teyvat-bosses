package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared rolling-window Boss Shield Break Cap preventing rapid-tick elemental weapons
 * (e.g. Arc Caster, beams, multi-hit spells) from shredding boss shields faster than
 * {@link TeyvatBossesConfig#minShieldBreakSeconds}. Works identically in both
 * {@code velorise_staves} mode and vanilla fallback mode.
 */
public final class BossShieldBreakCap {
    private static final int WINDOW_TICKS = 20;
    private static final float PER_TICK_RATIO_OF_SECOND = 0.60F;

    private static final Map<LivingEntity, BossShieldBreakCap> ACTIVE_CAPS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean preAuraHookRegistered = false;

    private boolean active = false;
    private boolean syncing = false;
    private String element = "CRYO";
    private float maxUnits = 12.0F;
    private float currentUnits = 0.0F;
    private float lastSyncedStavesUnits = 0.0F;
    private float fallbackMax = 78.0F;
    private float fallbackCurrent = 0.0F;
    private boolean absorbHealthDamage = true;
    private float passThrough = 0.15F;
    private float minBreakSeconds = 5.0F;

    private long windowStartTick = Long.MIN_VALUE;
    private float drainedInWindowRatio = 0.0F;
    private long lastDrainTick = Long.MIN_VALUE;
    private float drainedInTickRatio = 0.0F;

    private static void ensurePreAuraHook() {
        if (preAuraHookRegistered || !StavesElementBridge.isAvailable()) return;
        synchronized (BossShieldBreakCap.class) {
            if (preAuraHookRegistered) return;
            preAuraHookRegistered = true;
            StavesElementBridge.registerPreAuraListener((level, target, attacker, elem, units) -> {
                BossShieldBreakCap cap = ACTIVE_CAPS.get(target);
                if (cap == null || !cap.active || !TeyvatBossesConfig.get().enableShieldBreakCap) {
                    return true;
                }
                if (cap.element != null && elem != null && cap.element.equalsIgnoreCase(elem)) {
                    return true;
                }
                cap.syncInternal(target, false);
                return cap.hasDrainBudget(target.level().getGameTime());
            });
        }
    }

    public void activate(
            LivingEntity boss,
            String element,
            float stavesMaxUnits,
            float fallbackMaxUnits,
            boolean absorbHealthDamage,
            float passThrough,
            float minBreakSeconds
    ) {
        this.active = true;
        this.element = element;
        this.maxUnits = Math.max(0.1F, stavesMaxUnits);
        this.currentUnits = this.maxUnits;
        this.lastSyncedStavesUnits = this.maxUnits;
        this.fallbackMax = Math.max(1.0F, fallbackMaxUnits);
        this.fallbackCurrent = this.fallbackMax;
        this.absorbHealthDamage = absorbHealthDamage;
        this.passThrough = passThrough;
        this.minBreakSeconds = Math.max(0.5F, minBreakSeconds);
        this.windowStartTick = Long.MIN_VALUE;
        this.drainedInWindowRatio = 0.0F;
        this.lastDrainTick = Long.MIN_VALUE;
        this.drainedInTickRatio = 0.0F;
        if (StavesElementBridge.isAvailable()) {
            StavesElementBridge.setElementalShield(boss, element, this.maxUnits, absorbHealthDamage, passThrough);
        }
        ACTIVE_CAPS.put(boss, this);
        ensurePreAuraHook();
    }

    public void clear(LivingEntity boss) {
        this.active = false;
        this.currentUnits = 0.0F;
        this.lastSyncedStavesUnits = 0.0F;
        this.fallbackCurrent = 0.0F;
        ACTIVE_CAPS.remove(boss);
        StavesElementBridge.clearElementalShield(boss);
    }

    public void restoreProgress(LivingEntity boss, float progressRatio) {
        float p = Mth.clamp(progressRatio, 0.0F, 1.0F);
        if (p <= 0.005F) {
            clear(boss);
            return;
        }
        this.active = true;
        this.currentUnits = this.maxUnits * p;
        this.lastSyncedStavesUnits = this.currentUnits;
        this.fallbackCurrent = this.fallbackMax * p;
        if (StavesElementBridge.isAvailable()) {
            StavesElementBridge.setElementalShield(boss, element, this.currentUnits, absorbHealthDamage, passThrough);
        }
        ACTIVE_CAPS.put(boss, this);
        ensurePreAuraHook();
    }

    private void refreshWindow(long now) {
        if (windowStartTick == Long.MIN_VALUE || (now - windowStartTick) >= WINDOW_TICKS) {
            windowStartTick = now;
            drainedInWindowRatio = 0.0F;
        }
        if (lastDrainTick != now) {
            lastDrainTick = now;
            drainedInTickRatio = 0.0F;
        }
    }

    private boolean hasDrainBudget(long now) {
        if (!TeyvatBossesConfig.get().enableShieldBreakCap || minBreakSeconds <= 0.05F) {
            return true;
        }
        refreshWindow(now);
        float maxPerSecRatio = 1.0F / Math.max(0.5F, minBreakSeconds);
        float maxPerTickRatio = Math.min(maxPerSecRatio, maxPerSecRatio * PER_TICK_RATIO_OF_SECOND);
        float winRem = maxPerSecRatio - drainedInWindowRatio;
        float tickRem = maxPerTickRatio - drainedInTickRatio;
        return winRem > 0.001F && tickRem > 0.001F;
    }

    private float consumeBudget(long now, float requestedRatio) {
        if (!TeyvatBossesConfig.get().enableShieldBreakCap || minBreakSeconds <= 0.05F) {
            return requestedRatio;
        }
        refreshWindow(now);
        float maxPerSecRatio = 1.0F / Math.max(0.5F, minBreakSeconds);
        float maxPerTickRatio = Math.min(maxPerSecRatio, maxPerSecRatio * PER_TICK_RATIO_OF_SECOND);
        float winRem = Math.max(0.0F, maxPerSecRatio - drainedInWindowRatio);
        float tickRem = Math.max(0.0F, maxPerTickRatio - drainedInTickRatio);
        float allowed = Math.min(requestedRatio, Math.min(winRem, tickRem));
        drainedInWindowRatio += allowed;
        drainedInTickRatio += allowed;
        return allowed;
    }

    private boolean syncInternal(LivingEntity boss, boolean allowBreakClear) {
        if (!active || syncing) return false;
        if (!StavesElementBridge.isAvailable()) {
            return fallbackCurrent <= 0.05F;
        }
        syncing = true;
        try {
            boolean hasShield = StavesElementBridge.hasElementalShield(boss);
            float observed = hasShield ? StavesElementBridge.getRemainingShieldUnits(boss, lastSyncedStavesUnits) : 0.0F;
            float rawDeltaUnits = Math.max(0.0F, lastSyncedStavesUnits - observed);
            if (rawDeltaUnits > 1.0E-4F) {
                float allowedRatio = consumeBudget(boss.level().getGameTime(), rawDeltaUnits / maxUnits);
                currentUnits = Math.max(0.0F, currentUnits - allowedRatio * maxUnits);
            }
            if (currentUnits <= 0.005F * maxUnits) {
                if (allowBreakClear) {
                    clear(boss);
                }
                return true;
            }
            if (!hasShield || observed < currentUnits - 0.02F) {
                StavesElementBridge.setElementalShield(boss, element, currentUnits, absorbHealthDamage, passThrough);
                lastSyncedStavesUnits = currentUnits;
            } else {
                lastSyncedStavesUnits = observed;
            }
            return false;
        } finally {
            syncing = false;
        }
    }

    public boolean syncFromStavesAndCheckBreak(LivingEntity boss) {
        return syncInternal(boss, true);
    }

    public boolean applyFallbackDrain(LivingEntity boss, float rawShieldDmg) {
        if (!active || rawShieldDmg <= 0.0F) return false;
        float allowedRatio = consumeBudget(boss.level().getGameTime(), rawShieldDmg / fallbackMax);
        fallbackCurrent = Math.max(0.0F, fallbackCurrent - allowedRatio * fallbackMax);
        if (fallbackCurrent <= 0.05F) {
            clear(boss);
            return true;
        }
        return false;
    }

    /**
     * Bypasses rapid-tick throttling for deliberate boss-mechanic rewards
     * (e.g. destroying a Flamewind Feather).
     */
    public boolean applyMechanicDrain(LivingEntity boss, float fractionOfMax) {
        if (!active || fractionOfMax <= 0.0F) return false;
        float f = Mth.clamp(fractionOfMax, 0.0F, 1.0F);
        currentUnits = Math.max(0.0F, currentUnits - f * maxUnits);
        fallbackCurrent = Math.max(0.0F, fallbackCurrent - f * fallbackMax);
        if (StavesElementBridge.isAvailable() ? (currentUnits <= 0.005F * maxUnits) : (fallbackCurrent <= 0.05F)) {
            clear(boss);
            return true;
        }
        if (StavesElementBridge.isAvailable()) {
            StavesElementBridge.setElementalShield(boss, element, currentUnits, absorbHealthDamage, passThrough);
            lastSyncedStavesUnits = currentUnits;
        }
        return false;
    }

    public float getProgress() {
        if (!active) return 0.0F;
        return Mth.clamp(
                StavesElementBridge.isAvailable() ? (currentUnits / maxUnits) : (fallbackCurrent / fallbackMax),
                0.0F, 1.0F
        );
    }

    public boolean isActive() {
        return active;
    }
}
