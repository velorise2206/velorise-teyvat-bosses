package com.velorise.teyvatbosses.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Shared knockback resistance, impulse scaling, and mounted-attacker resolution
 * helpers for all world bosses in Velorise: Teyvat Bosses.
 */
public final class BossPhysicsHelper {
    private BossPhysicsHelper() {}

    /**
     * Returns {@code true} for all 9 world boss entities so direct velocity pushes,
     * projectile impulses, and knockback waves never displace or slide them.
     */
    public static boolean isBossEntity(@Nullable Entity e) {
        return e instanceof AnemoHypostasisEntity
                || e instanceof CryoRegisvineEntity
                || e instanceof GoldflameQucusaurEntity
                || e instanceof HydroTulpaEntity
                || e instanceof JadeplumeTerrorshroomEntity
                || e instanceof PrimoGeovishapEntity
                || e instanceof RuinGuardEntity
                || e instanceof RuinNautilusEntity
                || e instanceof ThunderManifestationEntity;
    }

    /**
     * Applies a velocity impulse to {@code target} respecting {@link Attributes#KNOCKBACK_RESISTANCE}
     * and ignoring all world boss entities completely.
     */
    public static void applyKnockbackImpulse(@Nullable LivingEntity target, double dx, double dy, double dz, boolean additive) {
        if (target == null || isBossEntity(target)) return;
        double kbResist = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double scale = Mth.clamp(1.0D - kbResist, 0.0D, 1.0D);
        if (scale <= 1.0E-3D) return;
        if (additive) {
            target.setDeltaMovement(target.getDeltaMovement().add(dx * scale, dy * scale, dz * scale));
        } else {
            target.setDeltaMovement(dx * scale, dy * scale, dz * scale);
        }
        target.hurtMarked = true;
    }

    /**
     * Resolves a valid combat attacker from a {@link DamageSource}, falling back to
     * {@link Entity#getVehicle()} when a non-targetable rider (e.g. a Creative-mode player)
     * attacks from a tameable mount or vehicle.
     */
    @Nullable
    public static LivingEntity resolveCombatAttacker(DamageSource source, Predicate<LivingEntity> isValid) {
        Entity direct = source.getEntity();
        if (direct instanceof LivingEntity le) {
            if (isValid.test(le)) return le;
            if (le.getVehicle() instanceof LivingEntity veh && isValid.test(veh)) return veh;
        }
        Entity immediate = source.getDirectEntity();
        if (immediate instanceof LivingEntity le) {
            if (isValid.test(le)) return le;
            if (le.getVehicle() instanceof LivingEntity veh && isValid.test(veh)) return veh;
        }
        return null;
    }
}
