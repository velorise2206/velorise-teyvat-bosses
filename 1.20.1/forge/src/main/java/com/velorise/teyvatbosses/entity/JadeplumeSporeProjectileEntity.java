package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

    public static final int MAX_PLANTED_TICKS = 90;

    private static final EntityDataAccessor<Boolean> DATA_SCORCHED =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LEAF_DART =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PLANTED =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_PLANTED_TICKS =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ORBITAL =
            SynchedEntityData.defineId(JadeplumeSporeProjectileEntity.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks = 0;
    private int plantedTicks = 0;
    private Vec3 orbitalTargetPos = Vec3.ZERO;
    private boolean orbitalDescending = false;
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
    public boolean isPlanted() { return entityData.get(DATA_PLANTED); }
    public int getPlantedTicks() { return entityData.get(DATA_PLANTED_TICKS); }
    public boolean isOrbital() { return entityData.get(DATA_ORBITAL); }
    public void setLeafDart(boolean leafDart) { entityData.set(DATA_LEAF_DART, leafDart); }
    public void setHomingTarget(@Nullable LivingEntity target) { this.homingTarget = target; }

    public void setOrbital(boolean orbital, Vec3 targetPos) {
        entityData.set(DATA_ORBITAL, orbital);
        this.orbitalTargetPos = targetPos;
        this.orbitalDescending = false;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_SCORCHED, false);
        this.entityData.define(DATA_LEAF_DART, false);
        this.entityData.define(DATA_PLANTED, false);
        this.entityData.define(DATA_PLANTED_TICKS, 0);
        this.entityData.define(DATA_ORBITAL, false);
    }

    @Override
    public boolean isPickable() {
        return isPlanted();
    }

    @Override
    public float getPickRadius() {
        return isPlanted() ? 0.55F : super.getPickRadius();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!isPlanted() || isAlliedToOwner(source.getEntity())) {
            return false;
        }
        if (!level().isClientSide() && level() instanceof ServerLevel sl) {
            JadeplumeSfxHelper.playSporePodDestroyed(sl, getX(), getY(), getZ());
            sl.sendParticles(DENDRO_BURST_DUST, getX(), getY() + 0.35D, getZ(), 14, 0.45D, 0.35D, 0.45D, 0.08D);
            sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.30D, getZ(), 8, 0.35D, 0.25D, 0.35D, 0.04D);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.35D, getZ(), 10, 0.45D, 0.35D, 0.45D, 0.06D);
            if (source.getEntity() instanceof Player p) {
                p.displayClientMessage(Component.literal("Spore Pod Destroyed").withStyle(ChatFormatting.GREEN), true);
            }
            discard();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (isPlanted()) {
            if (!level().isClientSide()) {
                plantedTicks++;
                entityData.set(DATA_PLANTED_TICKS, plantedTicks);
                if (plantedTicks >= MAX_PLANTED_TICKS) {
                    explodeAndDiscard((ServerLevel) level(), null);
                }
            } else {
                int pt = getPlantedTicks();
                if (tickCount % 3 == 0) {
                    level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR,
                            getX() + (random.nextDouble() - 0.5D) * 0.65D,
                            getY() + 0.25D,
                            getZ() + (random.nextDouble() - 0.5D) * 0.65D,
                            0.0D, 0.04D, 0.0D);
                }
                if (pt >= 55 && tickCount % 2 == 0) {
                    level().addParticle(DENDRO_GOLD_DUST,
                            getX() + (random.nextDouble() - 0.5D) * 0.7D,
                            getY() + 0.35D,
                            getZ() + (random.nextDouble() - 0.5D) * 0.7D,
                            0.0D, 0.08D, 0.0D);
                    level().addParticle(ParticleTypes.FLAME,
                            getX() + (random.nextDouble() - 0.5D) * 0.4D,
                            getY() + 0.30D,
                            getZ() + (random.nextDouble() - 0.5D) * 0.4D,
                            0.0D, 0.05D, 0.0D);
                }
            }
            return;
        }

        lifeTicks++;
        if (lifeTicks > 110) {
            discard();
            return;
        }

        Vec3 vel = getDeltaMovement();
        if (isOrbital()) {
            if (lifeTicks <= 14) {
                vel = vel.scale(0.97D);
                setDeltaMovement(vel);
                setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);
                if (level().isClientSide()) {
                    level().addParticle(DENDRO_GOLD_DUST, getX(), getY() + 0.2D, getZ(), 0.0D, -0.05D, 0.0D);
                    level().addParticle(ParticleTypes.END_ROD, getX(), getY() + 0.1D, getZ(), 0.0D, -0.08D, 0.0D);
                }
                return;
            }
            if (!level().isClientSide() && !orbitalDescending && lifeTicks == 15) {
                orbitalDescending = true;
                Vec3 divePos = new Vec3(orbitalTargetPos.x, orbitalTargetPos.y + 11.5D, orbitalTargetPos.z);
                setPos(divePos.x, divePos.y, divePos.z);
                vel = new Vec3(0.0D, -1.28D, 0.0D);
                setDeltaMovement(vel);
                this.hasImpulse = true;
                if (level() instanceof ServerLevel sl) {
                    JadeplumeSfxHelper.playOrbitalSpearDive(sl, divePos.x, divePos.y, divePos.z);
                    sl.sendParticles(DENDRO_GOLD_DUST, divePos.x, divePos.y, divePos.z, 8, 0.35D, 0.35D, 0.35D, 0.08D);
                    sl.sendParticles(ParticleTypes.END_ROD, divePos.x, divePos.y, divePos.z, 4, 0.25D, 0.25D, 0.25D, 0.05D);
                }
            }
        } else if (isScorched()) {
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
            } else if (isLeafDart() || isOrbital()) {
                level().addParticle(DENDRO_GOLD_DUST, getX(), getY() + 0.18D, getZ(), 0.0D, 0.01D, 0.0D);
                if (isOrbital()) {
                    level().addParticle(ParticleTypes.END_ROD, getX(), getY() + 0.18D, getZ(), 0.0D, 0.02D, 0.0D);
                } else if (lifeTicks % 3 == 0) {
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
        if (!level().isClientSide() && level() instanceof ServerLevel sl) {
            if (isScorched() && !isPlanted()) {
                Vec3 land = result.getLocation().add(0.0D, 0.05D, 0.0D);
                setPos(land.x, land.y, land.z);
                setDeltaMovement(Vec3.ZERO);
                this.hasImpulse = true;
                plantedTicks = 0;
                entityData.set(DATA_PLANTED, true);
                entityData.set(DATA_PLANTED_TICKS, 0);
                JadeplumeSfxHelper.playSporePodPlant(sl, land.x, land.y, land.z);
                sl.sendParticles(DENDRO_BURST_DUST, land.x, land.y + 0.2D, land.z, 10, 0.45D, 0.2D, 0.45D, 0.04D);
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, land.x, land.y + 0.25D, land.z, 8, 0.45D, 0.25D, 0.45D, 0.04D);
                return;
            }
            explodeAndDiscard(sl, null);
        }
    }

    private void explodeAndDiscard(ServerLevel sl, @Nullable Entity direct) {
        boolean plantedBlast = isPlanted();
        double radius = plantedBlast ? 3.8D : (isScorched() ? 3.4D : (isOrbital() ? 2.8D : 2.2D));
        float dmg = plantedBlast ? 10.5F : (isScorched() ? 11.5F : (isOrbital() ? 10.0F : 8.5F));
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
                String elem = (isScorched() && !plantedBlast) ? "PYRO" : "DENDRO";
                StavesElementBridge.dealElementalDamage(v, livingOwner, elem, scaledDmg, 1.0F, false, 0.20F);
                if (isScorched() && !plantedBlast) {
                    v.setSecondsOnFire(3);
                } else {
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                }
            }
        }
        JadeplumeSfxHelper.playSporeImpact(sl, getX(), getY(), getZ(), isScorched() && !plantedBlast, isLeafDart() || isOrbital());
        if (isScorched() && !plantedBlast) {
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.2D, getZ(), 18, 0.65D, 0.45D, 0.65D, 0.09D);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3D, getZ(), 8, 0.55D, 0.35D, 0.55D, 0.04D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.3D, getZ(), 10, 0.65D, 0.35D, 0.65D, 0.05D);
        } else {
            sl.sendParticles(DENDRO_BURST_DUST, getX(), getY() + 0.25D, getZ(), plantedBlast ? 24 : 14, plantedBlast ? 1.15D : 0.55D, 0.40D, plantedBlast ? 1.15D : 0.55D, 0.08D);
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 0.28D, getZ(), plantedBlast ? 18 : 10, plantedBlast ? 1.0D : 0.45D, 0.35D, plantedBlast ? 1.0D : 0.45D, 0.09D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.30D, getZ(), isOrbital() ? 10 : 5, 0.35D, 0.35D, 0.35D, 0.12D);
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
        tag.putBoolean("Planted", isPlanted());
        tag.putInt("PlantedTicks", plantedTicks);
        tag.putBoolean("Orbital", isOrbital());
        tag.putDouble("OrbX", orbitalTargetPos.x);
        tag.putDouble("OrbY", orbitalTargetPos.y);
        tag.putDouble("OrbZ", orbitalTargetPos.z);
        tag.putBoolean("OrbDesc", orbitalDescending);
        tag.putInt("LifeTicks", lifeTicks);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DATA_SCORCHED, tag.getBoolean("Scorched"));
        entityData.set(DATA_LEAF_DART, tag.getBoolean("LeafDart"));
        entityData.set(DATA_PLANTED, tag.getBoolean("Planted"));
        plantedTicks = tag.getInt("PlantedTicks");
        entityData.set(DATA_PLANTED_TICKS, plantedTicks);
        entityData.set(DATA_ORBITAL, tag.getBoolean("Orbital"));
        orbitalTargetPos = new Vec3(tag.getDouble("OrbX"), tag.getDouble("OrbY"), tag.getDouble("OrbZ"));
        orbitalDescending = tag.getBoolean("OrbDesc");
        lifeTicks = tag.getInt("LifeTicks");
    }
}
