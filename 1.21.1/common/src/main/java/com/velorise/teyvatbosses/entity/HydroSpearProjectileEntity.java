package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Thrown Tidebreaker-styled Hydro Spear projectile launched by {@link HydroTulpaEntity}.
 * On impact, triggers AoE Hydro damage and briefly embeds into the ground (16 ticks)
 * while erupting a 3D Genshin-style water splash crown before dissolving into spray.
 */
public class HydroSpearProjectileEntity extends Projectile {
    public static final int STUCK_HOLD_TICKS = 10;
    public static final int STUCK_FADE_TICKS = 14;
    public static final int STUCK_DURATION_TICKS = STUCK_HOLD_TICKS + STUCK_FADE_TICKS;

    private static final EntityDataAccessor<Boolean> DATA_ENHANCED =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_STUCK_TICKS =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STUCK_YAW =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STUCK_PITCH =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);

    private int lifeTicks = 0;

    public HydroSpearProjectileEntity(EntityType<? extends HydroSpearProjectileEntity> type, Level level) {
        super(type, level);
    }

    public HydroSpearProjectileEntity(EntityType<? extends HydroSpearProjectileEntity> type, Level level, LivingEntity owner, boolean enhanced) {
        super(type, level);
        this.setOwner(owner);
        this.entityData.set(DATA_ENHANCED, enhanced);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ENHANCED, false);
        builder.define(DATA_STUCK_TICKS, 0);
        builder.define(DATA_STUCK_YAW, 0.0F);
        builder.define(DATA_STUCK_PITCH, -25.0F);
    }

    public boolean isEnhanced() {
        return entityData.get(DATA_ENHANCED);
    }

    public int getStuckTicks() {
        return entityData.get(DATA_STUCK_TICKS);
    }

    public boolean isStuck() {
        return getStuckTicks() > 0;
    }

    public float getStuckYaw() {
        return entityData.get(DATA_STUCK_YAW);
    }

    public float getStuckPitch() {
        return entityData.get(DATA_STUCK_PITCH);
    }

    @Override
    public void tick() {
        super.tick();
        int stuck = getStuckTicks();
        if (stuck > 0) {
            if (level().isClientSide()) {
                if (stuck >= 10) {
                    for (int i = 0; i < 4; i++) {
                        level().addParticle(ParticleTypes.SPLASH,
                                getX() + (random.nextDouble() - 0.5D) * 2.2D,
                                getY() + 0.4D + random.nextDouble() * 2.0D,
                                getZ() + (random.nextDouble() - 0.5D) * 2.2D,
                                0.0D, 0.14D, 0.0D);
                    }
                }
            } else {
                if (stuck >= STUCK_DURATION_TICKS) {
                    ServerLevel sl = (ServerLevel) level();
                    sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.8D, getZ(), 24, 1.0D, 0.8D, 1.0D, 0.16D);
                    discard();
                    return;
                }
                entityData.set(DATA_STUCK_TICKS, stuck + 1);
            }
            return;
        }

        if (++lifeTicks > 90) {
            discard();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        setDeltaMovement(v.x, v.y - 0.015D, v.z);
        if (level().isClientSide()) {
            for (int i = 0; i < 2; i++) {
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * 0.45D,
                        getY() + (random.nextDouble() - 0.5D) * 0.45D,
                        getZ() + (random.nextDouble() - 0.5D) * 0.45D,
                        -v.x * 0.15D, 0.05D, -v.z * 0.15D);
            }
            level().addParticle(ParticleTypes.FALLING_WATER, getX(), getY(), getZ(), 0.0D, -0.05D, 0.0D);
            if (tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.BUBBLE_POP, getX(), getY(), getZ(), 0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof HydroTulpaEntity || target instanceof HalfTulpaEntity) return false;
        return super.canHitEntity(target);
    }

    private void detonate(Vec3 impactPos) {
        if (level().isClientSide() || isStuck()) return;
        ServerLevel sl = (ServerLevel) level();
        boolean enh = isEnhanced();
        double radius = enh ? 5.2D : 3.4D;
        float baseDmg = enh ? 22.0F : 14.0F;
        Entity owner = getOwner();
        LivingEntity lo = (owner instanceof LivingEntity l) ? l : null;
        float dmg = TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, baseDmg);

        Vec3 v = getDeltaMovement();
        float yDeg = v.lengthSqr() > 1.0E-4D ? (float) Math.toDegrees(Math.atan2(v.x, v.z)) : 0.0F;
        float pDeg = v.lengthSqr() > 1.0E-4D ? (float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))) : -28.0F;
        entityData.set(DATA_STUCK_YAW, yDeg);
        entityData.set(DATA_STUCK_PITCH, pDeg);
        entityData.set(DATA_STUCK_TICKS, 1);
        setPos(impactPos.x, impactPos.y, impactPos.z);
        setDeltaMovement(Vec3.ZERO);

        AABB box = new AABB(getX() - radius, getY() - 2.0D, getZ() - radius, getX() + radius, getY() + 3.0D, getZ() + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == owner || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.distanceToSqr(this) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, lo, "HYDRO", dmg, 1.0F, false, 0.30F);
                Vec3 push = living.position().subtract(position()).normalize().scale(enh ? 0.85D : 0.55D);
                living.push(push.x, 0.32D, push.z);
            }
        }
        sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.5D, getZ(), enh ? 96 : 54, radius * 0.48D, 1.2D, radius * 0.48D, 0.32D);
        sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.7D, getZ(), enh ? 42 : 24, radius * 0.38D, 0.8D, radius * 0.38D, 0.16D);
        sl.sendParticles(ParticleTypes.FALLING_WATER, getX(), getY() + 1.4D, getZ(), enh ? 36 : 20, radius * 0.40D, 1.1D, radius * 0.40D, 0.10D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, enh ? 1.6F : 1.2F, enh ? 0.72F : 0.95F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, enh ? 1.4F : 1.0F, enh ? 0.80F : 1.05F);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        detonate(result.getLocation());
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        detonate(result.getLocation());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_ENHANCED, tag.getBoolean("Enhanced"));
        entityData.set(DATA_STUCK_TICKS, tag.getInt("StuckTicks"));
        entityData.set(DATA_STUCK_YAW, tag.getFloat("StuckYaw"));
        entityData.set(DATA_STUCK_PITCH, tag.getFloat("StuckPitch"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Enhanced", isEnhanced());
        tag.putInt("StuckTicks", getStuckTicks());
        tag.putFloat("StuckYaw", getStuckYaw());
        tag.putFloat("StuckPitch", getStuckPitch());
    }
}
