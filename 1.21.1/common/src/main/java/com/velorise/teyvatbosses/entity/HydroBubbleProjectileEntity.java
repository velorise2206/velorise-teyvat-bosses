package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Gently homing Hydro Bubble projectile launched by {@link HalfTulpaEntity}. */
public class HydroBubbleProjectileEntity extends Projectile {
    private int lifeTicks = 0;

    public HydroBubbleProjectileEntity(EntityType<? extends HydroBubbleProjectileEntity> type, Level level) {
        super(type, level);
    }

    public HydroBubbleProjectileEntity(EntityType<? extends HydroBubbleProjectileEntity> type, Level level, LivingEntity owner) {
        super(type, level);
        this.setOwner(owner);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        if (++lifeTicks > 110) {
            discard();
            return;
        }
        if (!level().isClientSide() && lifeTicks < 60) {
            Player nearest = level().getNearestPlayer(this, 22.0D);
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                Vec3 desired = nearest.getEyePosition().subtract(0.0D, 0.35D, 0.0D).subtract(position()).normalize().scale(0.38D);
                Vec3 cur = getDeltaMovement();
                setDeltaMovement(cur.lerp(desired, 0.075D));
            }
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        if (level().isClientSide() && tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.BUBBLE_POP, getX(), getY(), getZ(), 0.0D, 0.03D, 0.0D);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof HydroTulpaEntity || target instanceof HalfTulpaEntity) return false;
        return super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (!level().isClientSide() && target instanceof LivingEntity living && target != owner) {
            LivingEntity lo = (owner instanceof LivingEntity l) ? l : null;
            float dmg = TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, 10.0F);
            StavesElementBridge.dealElementalDamage(living, lo, "HYDRO", dmg, 1.0F, false, 0.25F);
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0));
            ((ServerLevel) level()).sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY(), getZ(), 20, 0.5D, 0.5D, 0.5D, 0.12D);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.HOSTILE, 1.1F, 0.9F);
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide()) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY(), getZ(), 14, 0.35D, 0.35D, 0.35D, 0.08D);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.HOSTILE, 0.9F, 1.1F);
            discard();
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
