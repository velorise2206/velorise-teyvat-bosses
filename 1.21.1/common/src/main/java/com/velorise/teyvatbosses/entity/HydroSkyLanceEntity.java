package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Giant vertical Hydro Sky Lance summoned during {@link HydroTulpaEntity}'s Triple Lancestrike:
 *   Ticks 0..54:  Hovers suspended in mid-air above the ground telegraph while Hydro Tulpa holds both arms raised
 *   Ticks 54..62: Plummets straight down in lockstep as Hydro Tulpa slams both arms downward (boss ticks 78..86)
 *   Tick 62:      Synchronized ground impale + 100% ATK Hydro detonation (boss tick 86)
 *   Ticks 63..82: Briefly impaled in the ground while shockwave expands, then dissolves
 */
public class HydroSkyLanceEntity extends Entity {
    public static final int TRACK_END_TICK = 40;
    public static final int PLUNGE_START_TICK = 54;
    public static final int IMPACT_TICK = 62;
    public static final int DROP_TICK = IMPACT_TICK;
    public static final int DETONATE_TICK = IMPACT_TICK;
    public static final int HOLD_AFTER_IMPACT_TICKS = 10;
    public static final int FADE_OUT_TICKS = 14;
    public static final int MAX_LIFE_TICKS = IMPACT_TICK + HOLD_AFTER_IMPACT_TICKS + FADE_OUT_TICKS;

    private static final EntityDataAccessor<Integer> DATA_AGE =
            SynchedEntityData.defineId(HydroSkyLanceEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;
    @Nullable
    private UUID targetUuid;
    @Nullable
    private UUID leaderLanceUuid;
    private double formationOffX = 0.0D;
    private double formationOffZ = 0.0D;
    private double trackSpeed = 0.15D;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private int lerpSteps = 0;

    public HydroSkyLanceEntity(EntityType<? extends HydroSkyLanceEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.ownerUuid = owner != null ? owner.getUUID() : null;
    }

    public void setTrackingTarget(@Nullable LivingEntity target, double offX, double offZ, double maxSpeed) {
        this.targetUuid = target != null ? target.getUUID() : null;
        this.leaderLanceUuid = null;
        this.formationOffX = offX;
        this.formationOffZ = offZ;
        this.trackSpeed = maxSpeed;
    }

    public void setFollowLeader(@Nullable HydroSkyLanceEntity leader, double offX, double offZ) {
        this.leaderLanceUuid = leader != null ? leader.getUUID() : null;
        this.targetUuid = null;
        this.formationOffX = offX;
        this.formationOffZ = offZ;
        this.trackSpeed = 0.35D;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpSteps = Math.max(1, steps);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_AGE, 0);
    }

    public int getLanceAge() {
        return entityData.get(DATA_AGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (lerpSteps > 0) {
                double nx = getX() + (lerpX - getX()) / lerpSteps;
                double ny = getY() + (lerpY - getY()) / lerpSteps;
                double nz = getZ() + (lerpZ - getZ()) / lerpSteps;
                lerpSteps--;
                setPos(nx, ny, nz);
            }
            int age = getLanceAge();
            if (age < PLUNGE_START_TICK && tickCount % 2 == 0) {
                // Dripping water droplets from the lance hovering high in mid-air
                level().addParticle(ParticleTypes.FALLING_WATER,
                        getX() + (random.nextDouble() - 0.5D) * 1.1D,
                        getY() + 7.4D + random.nextDouble() * 2.2D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.1D,
                        0.0D, -0.05D, 0.0D);
                if (tickCount % 4 == 0) {
                    level().addParticle(ParticleTypes.SPLASH,
                            getX() + (random.nextDouble() - 0.5D) * 1.4D,
                            getY() + 8.0D + random.nextDouble() * 1.4D,
                            getZ() + (random.nextDouble() - 0.5D) * 1.4D,
                            0.0D, 0.04D, 0.0D);
                }
            } else if (age >= PLUNGE_START_TICK && age < IMPACT_TICK) {
                float f = (age - PLUNGE_START_TICK) / (float) (IMPACT_TICK - PLUNGE_START_TICK);
                double curY = getY() + 9.0D * (1.0D - f * f * f);
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * 1.0D,
                        curY + 1.2D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.0D,
                        0.0D, 0.14D, 0.0D);
            } else if (age >= IMPACT_TICK && age < MAX_LIFE_TICKS && tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * 1.6D,
                        getY() + random.nextDouble() * 3.0D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.6D,
                        0.0D, 0.09D, 0.0D);
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        int age = getLanceAge() + 1;
        entityData.set(DATA_AGE, age);

        if (age <= TRACK_END_TICK) {
            if (leaderLanceUuid != null) {
                Entity leader = sl.getEntity(leaderLanceUuid);
                if (leader instanceof HydroSkyLanceEntity lead && lead.isAlive()) {
                    double goalX = lead.getX() + formationOffX;
                    double goalZ = lead.getZ() + formationOffZ;
                    double dx = goalX - getX();
                    double dz = goalZ - getZ();
                    double dist = Math.hypot(dx, dz);
                    if (dist > 0.02D) {
                        double step = Math.min(dist, trackSpeed);
                        double nx = getX() + (dx / dist) * step;
                        double nz = getZ() + (dz / dist) * step;
                        double ny = findSafeGroundY(sl, nx, lead.getY(), nz);
                        setPos(nx, ny, nz);
                    }
                }
            } else if (targetUuid != null) {
                Entity t = sl.getEntity(targetUuid);
                if (t instanceof LivingEntity target && target.isAlive()
                        && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                    double goalX = target.getX() + formationOffX;
                    double goalZ = target.getZ() + formationOffZ;
                    double dx = goalX - getX();
                    double dz = goalZ - getZ();
                    double dist = Math.hypot(dx, dz);
                    if (dist > 0.05D) {
                        double ease = (age > TRACK_END_TICK - 8)
                                ? Mth.clamp((TRACK_END_TICK - age + 1) / 9.0D, 0.25D, 1.0D)
                                : 1.0D;
                        double step = Math.min(dist, trackSpeed * ease);
                        double nx = getX() + (dx / dist) * step;
                        double nz = getZ() + (dz / dist) * step;
                        double ny = findSafeGroundY(sl, nx, target.getY(), nz);
                        setPos(nx, ny, nz);
                    }
                }
            }
        }

        if (age == TRACK_END_TICK) {
            float vol = (leaderLanceUuid == null) ? 0.95F : 0.35F;
            sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, vol, 1.25F);
        } else if (age == PLUNGE_START_TICK) {
            sl.playSound(null, getX(), getY() + 8.0D, getZ(), SoundEvents.TRIDENT_THROW.value(), SoundSource.HOSTILE, 1.15F, 0.85F);
        } else if (age == IMPACT_TICK) {
            dealAoe(sl, 5.4D, 24.0F, true);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.0D, getZ(), 85, 2.6D, 1.8D, 2.6D, 0.35D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.2D, getZ(), 44, 2.2D, 1.4D, 2.2D, 0.16D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.2F, 0.95F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4F, 0.85F);
        } else if (age >= MAX_LIFE_TICKS) {
            discard();
        }
    }

    private void dealAoe(ServerLevel sl, double radius, float baseDmg, boolean heavyKnockback) {
        LivingEntity owner = (ownerUuid != null && sl.getEntity(ownerUuid) instanceof LivingEntity le) ? le : null;
        float dmg = TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, baseDmg);
        AABB box = new AABB(getX() - radius, getY() - 2.0D, getZ() - radius, getX() + radius, getY() + 6.0D, getZ() + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.distanceToSqr(this) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, owner, "HYDRO", dmg, 1.0F, false, 0.35F);
                if (heavyKnockback) {
                    Vec3 push = living.position().subtract(position()).normalize().scale(0.95D);
                    living.push(push.x, 0.45D, push.z);
                }
            }
        }
    }

    private static double findSafeGroundY(ServerLevel sl, double x, double refY, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int baseY = Mth.floor(refY);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 4; dy >= -4; dy--) {
            int y = baseY + dy;
            pos.set(bx, y - 1, bz);
            if (sl.getBlockState(pos).getCollisionShape(sl, pos).isEmpty()) continue;
            pos.set(bx, y, bz);
            if (!sl.getBlockState(pos).getCollisionShape(sl, pos).isEmpty()) continue;
            return y;
        }
        return refY;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_AGE, tag.getInt("LanceAge"));
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
        if (tag.hasUUID("TargetUuid")) targetUuid = tag.getUUID("TargetUuid");
        if (tag.hasUUID("LeaderLanceUuid")) leaderLanceUuid = tag.getUUID("LeaderLanceUuid");
        if (tag.contains("FormOffX")) formationOffX = tag.getDouble("FormOffX");
        if (tag.contains("FormOffZ")) formationOffZ = tag.getDouble("FormOffZ");
        if (tag.contains("TrackSpeed")) trackSpeed = tag.getDouble("TrackSpeed");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LanceAge", getLanceAge());
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
        if (targetUuid != null) tag.putUUID("TargetUuid", targetUuid);
        if (leaderLanceUuid != null) tag.putUUID("LeaderLanceUuid", leaderLanceUuid);
        tag.putDouble("FormOffX", formationOffX);
        tag.putDouble("FormOffZ", formationOffZ);
        tag.putDouble("TrackSpeed", trackSpeed);
    }
}
