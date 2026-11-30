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

/** Thrown crystalline Hydro Spear projectile launched by {@link HydroTulpaEntity}. */
public class HydroSpearProjectileEntity extends Projectile {
    private static final EntityDataAccessor<Boolean> DATA_ENHANCED =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.BOOLEAN);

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
    }

    public boolean isEnhanced() {
        return entityData.get(DATA_ENHANCED);
    }

    @Override
    public void tick() {
        super.tick();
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
            level().addParticle(ParticleTypes.SPLASH, getX(), getY(), getZ(), 0.0D, 0.02D, 0.0D);
            if (tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.BUBBLE_POP, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof HydroTulpaEntity || target instanceof HalfTulpaEntity) return false;
        return super.canHitEntity(target);
    }

    private void detonate() {
        if (level().isClientSide()) return;
        ServerLevel sl = (ServerLevel) level();
        boolean enh = isEnhanced();
        double radius = enh ? 5.2D : 3.4D;
        float baseDmg = enh ? 22.0F : 14.0F;
        Entity owner = getOwner();
        LivingEntity lo = (owner instanceof LivingEntity l) ? l : null;
        float dmg = (lo instanceof HydroTulpaEntity)
                ? baseDmg : TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, baseDmg);

        AABB box = new AABB(getX() - radius, getY() - 2.0D, getZ() - radius, getX() + radius, getY() + 3.0D, getZ() + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == owner || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.distanceToSqr(this) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, lo, "HYDRO", dmg, 1.0F, false, 0.30F);
                Vec3 push = living.position().subtract(position()).normalize().scale(enh ? 0.85D : 0.55D);
                living.push(push.x, 0.32D, push.z);
            }
        }
        sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.4D, getZ(), enh ? 64 : 36, radius * 0.45D, 0.8D, radius * 0.45D, 0.25D);
        sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.6D, getZ(), enh ? 32 : 18, radius * 0.35D, 0.6D, radius * 0.35D, 0.12D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, enh ? 1.6F : 1.2F, enh ? 0.72F : 0.95F);
        discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        detonate();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        detonate();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_ENHANCED, tag.getBoolean("Enhanced"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Enhanced", isEnhanced());
    }
}
