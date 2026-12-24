package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Electro Sundering Plume dart projectile launched by {@link ThunderManifestationEntity}. */
public class ThunderFeatherPlumeEntity extends Projectile {
    private int lifeTicks = 0;

    public ThunderFeatherPlumeEntity(EntityType<? extends ThunderFeatherPlumeEntity> type, Level level) {
        super(type, level);
    }

    public ThunderFeatherPlumeEntity(EntityType<? extends ThunderFeatherPlumeEntity> type, Level level, LivingEntity owner) {
        super(type, level);
        this.setOwner(owner);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        if (++lifeTicks > 80) {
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
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (!level().isClientSide() && target instanceof LivingEntity living && target != owner) {
            LivingEntity lo = (owner instanceof LivingEntity l) ? l : null;
            float dmg = (lo instanceof ThunderManifestationEntity)
                    ? 10.0F : TeyvatBossesConfig.scaleDamage(ThunderManifestationEntity.BOSS_ID, 10.0F);
            StavesElementBridge.dealElementalDamage(living, lo, "ELECTRO", dmg, 1.0F, false, 0.25F);
            ThunderSfxHelper.playPlumeImpact(level(), getX(), getY(), getZ());
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide()) {
            ThunderSfxHelper.playPlumeImpact(level(), getX(), getY(), getZ());
            ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 8, 0.3D, 0.3D, 0.3D, 0.1D);
            discard();
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
