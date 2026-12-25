package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/**
 * Dendro Spore Orb (homing) and Scorched Spore Pod (parabolic AoE) launched by {@link JadeplumeTerrorshroomEntity}
 * and {@link JadeplumeMountEntity}.
 */
public class JadeplumeSporeProjectileEntity extends Projectile {

    private static final DustParticleOptions DENDRO_TRAIL_DUST =
            new DustParticleOptions(new Vector3f(0.62F, 1.00F, 0.34F), 0.72F);
    private static final DustParticleOptions DENDRO_GOLD_DUST =
            new DustParticleOptions(new Vector3f(0.95F, 1.00F, 0.42F), 0.85F);
    private static final DustParticleOptions DENDRO_BURST_DUST =
            new DustParticleOptions(new Vector3f(0.55F, 1.00F, 0.36F), 1.15F);

    private static final EntityDataAccessor<Boolean> DATA_SCORCHED =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LEAF_DART =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks = 0;
    @Nullable
    private LivingEntity homingTarget;

    public JadeplumeSporeProjectileEntity(EntityType<? extends JadeplumeSporeProjectileEntity> type, Level level) {
        super(type, level);
    }

    public JadeplumeSporeProjectileEntity(EntityType<? extends JadeplumeSporeProjectileEntity> type, Level level,
                                          LivingEntity owner, boolean scorched) {
        super(type, level);
        this.setOwner(owner);
        this.entityData.set(DATA_SCORCHED, scorched);
    }

    public boolean isScorched() { return entityData.get(DATA_SCORCHED); }
    public boolean isLeafDart() { return entityData.get(DATA_LEAF_DART); }
    public void setLeafDart(boolean leafDart) { entityData.set(DATA_LEAF_DART, leafDart); }
    public void setHomingTarget(@Nullable LivingEntity target) { this.homingTarget = target; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SCORCHED, false);
        builder.define(DATA_LEAF_DART, false);
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (lifeTicks > 110) {
            discard();
            return;
        }

        Vec3 vel = getDeltaMovement();
        if (isScorched()) {
            vel = vel.add(0.0D, -0.045D, 0.0D);
        } else if (!level().isClientSide() && homingTarget != null && homingTarget.isAlive() && lifeTicks > 6 && lifeTicks < 52) {
            Vec3 desired = homingTarget.position().add(0.0D, homingTarget.getBbHeight() * 0.55D, 0.0D)
                    .subtract(position()).normalize().scale(vel.length());
            double turn = isLeafDart() ? 0.085D : 0.105D;
            vel = vel.scale(1.0D - turn).add(desired.scale(turn));
        }

        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
            return;
        }

        setDeltaMovement(vel);
        setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);

        if (level().isClientSide()) {
            if (isScorched()) {
                level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.15D, getZ(), 0.0D, 0.01D, 0.0D);
                if (lifeTicks % 3 == 0) {
                    level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                }
                if (vel.y < -0.10D && lifeTicks % 2 == 0) {
                    level().addParticle(DENDRO_GOLD_DUST,
                            getX() + (random.nextDouble() - 0.5D) * 0.5D,
                            getY() - 0.25D,
                            getZ() + (random.nextDouble() - 0.5D) * 0.5D,
                            0.0D, -0.02D, 0.0D);
                }
            } else if (isLeafDart()) {
                level().addParticle(DENDRO_GOLD_DUST, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                if (lifeTicks % 3 == 0) {
                    level().addParticle(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                }
            } else {
                level().addParticle(DENDRO_TRAIL_DUST, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                if (lifeTicks % 2 == 0) {
                    level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                }
            }
        }
    }

    private boolean isAlliedToOwner(Entity e) {
        Entity owner = getOwner();
        if (e == null || owner == null) return false;
        if (e == owner) return true;
        Entity veh = owner.getVehicle();
        return veh != null && (e == veh || veh.hasPassenger(e));
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return !isAlliedToOwner(target) && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (!level().isClientSide() && !isAlliedToOwner(target)) {
            explodeAndDiscard((ServerLevel) level(), target);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide()) {
            explodeAndDiscard((ServerLevel) level(), null);
        }
    }

    private void explodeAndDiscard(ServerLevel sl, @Nullable Entity direct) {
        double radius = isScorched() ? 3.4D : 2.2D;
        float dmg = isScorched() ? 11.5F : 8.5F;
        Entity owner = getOwner();

        AABB box = new AABB(getX() - radius, getY() - radius, getZ() - radius,
                getX() + radius, getY() + radius, getZ() + radius);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> !isAlliedToOwner(e) && e.isAlive());
        for (LivingEntity v : victims) {
            if (v == direct || v.position().distanceTo(position()) <= radius) {
                LivingEntity livingOwner = (owner instanceof LivingEntity lo) ? lo : null;
                float scaledDmg = (livingOwner instanceof JadeplumeTerrorshroomEntity)
                        ? dmg
                        : TeyvatBossesConfig.scaleDamage(JadeplumeTerrorshroomEntity.BOSS_ID, dmg);
                StavesElementBridge.dealElementalDamage(v, livingOwner, isScorched() ? "PYRO" : "DENDRO", scaledDmg, 1.0F, false, 0.20F);
                if (isScorched()) {
                    v.igniteForSeconds(3.0F);
                } else {
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                }
            }
        }
        JadeplumeSfxHelper.playSporeImpact(sl, getX(), getY(), getZ(), isScorched(), isLeafDart());
        if (isScorched()) {
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.2D, getZ(), 18, 0.65D, 0.45D, 0.65D, 0.09D);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3D, getZ(), 8, 0.55D, 0.35D, 0.55D, 0.04D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.3D, getZ(), 10, 0.65D, 0.35D, 0.65D, 0.05D);
        } else {
            sl.sendParticles(DENDRO_BURST_DUST, getX(), getY() + 0.25D, getZ(), 14, 0.55D, 0.35D, 0.55D, 0.07D);
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 0.28D, getZ(), 10, 0.45D, 0.30D, 0.45D, 0.08D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.30D, getZ(), 5, 0.25D, 0.25D, 0.25D, 0.10D);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.2D, getZ(), 8, 0.55D, 0.35D, 0.55D, 0.07D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.3D, getZ(), 10, 0.55D, 0.35D, 0.55D, 0.05D);
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Scorched", isScorched());
        tag.putBoolean("LeafDart", isLeafDart());
        tag.putInt("LifeTicks", lifeTicks);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DATA_SCORCHED, tag.getBoolean("Scorched"));
        entityData.set(DATA_LEAF_DART, tag.getBoolean("LeafDart"));
        lifeTicks = tag.getInt("LifeTicks");
    }
}
