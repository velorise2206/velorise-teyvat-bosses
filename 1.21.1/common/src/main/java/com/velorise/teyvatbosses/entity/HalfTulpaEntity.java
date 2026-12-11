package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Minion summoned by {@link HydroTulpaEntity} (Genshin Impact parity).
 * Prioritizes mid-range Hydro Bubble orbs while maintaining spacing, falls back to Slam
 * only at point-blank range, and stays alive up to 64 ticks when being absorbed so
 * {@link HydroTulpaEntity}'s tick-50 absorb completion triggers reliably unless killed by the player.
 */
public class HalfTulpaEntity extends PathfinderMob {

    public static final int STATE_IDLE     = 0;
    public static final int STATE_SLAM     = 1;
    public static final int STATE_BUBBLE   = 2;
    public static final int STATE_ABSORBED = 3;

    private static final EntityDataAccessor<Integer> DATA_ANIM_STATE =
            SynchedEntityData.defineId(HalfTulpaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE_TICKS =
            SynchedEntityData.defineId(HalfTulpaEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID parentBossUuid;
    private int attackCooldown = 36;
    private int lifeTicks = 0;

    public HalfTulpaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        if (!level.isClientSide()) {
            StavesElementBridge.setInnateElement(this, "HYDRO");
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANIM_STATE, STATE_IDLE);
        builder.define(DATA_STATE_TICKS, 0);
    }

    public int getAnimState() { return entityData.get(DATA_ANIM_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }

    private void setAnimState(int state) {
        entityData.set(DATA_ANIM_STATE, state);
        entityData.set(DATA_STATE_TICKS, 0);
    }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_SLAM     -> "slam";
            case STATE_BUBBLE   -> "bubble";
            case STATE_ABSORBED -> "absorbed";
            default             -> "idle";
        };
    }

    public void setParentBoss(@Nullable HydroTulpaEntity boss) {
        this.parentBossUuid = (boss != null) ? boss.getUUID() : null;
    }

    public void beginAbsorbedBy(HydroTulpaEntity boss) {
        this.parentBossUuid = boss.getUUID();
        setAnimState(STATE_ABSORBED);
    }

    @Override protected int decreaseAirSupply(int currentAir) { return currentAir; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean startRiding(Entity vehicle, boolean force) { return false; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) return false;
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (tickCount % 5 == 0) {
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * 0.7D,
                        getY() + 0.3D,
                        getZ() + (random.nextDouble() - 0.5D) * 0.7D,
                        0.0D, 0.03D, 0.0D);
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        lifeTicks++;
        if (lifeTicks > 1200 && getAnimState() != STATE_ABSORBED) {
            discard();
            return;
        }

        int st = getAnimState();
        int ticks = getStateTicks() + 1;
        entityData.set(DATA_STATE_TICKS, ticks);

        if (st == STATE_ABSORBED) {
            if (parentBossUuid != null && sl.getEntity(parentBossUuid) instanceof HydroTulpaEntity boss && boss.isAlive()) {
                Vec3 dir = boss.position().add(0.0D, 1.6D, 0.0D).subtract(position());
                double dist = dir.length();
                if (dist > 1.8D) {
                    setDeltaMovement(dir.normalize().scale(Math.min(0.24D, dist * 0.06D)));
                } else {
                    setDeltaMovement(Vec3.ZERO);
                }
                sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.6D, getZ(), 3, 0.3D, 0.3D, 0.3D, 0.05D);
            }
            // Stay alive past HydroTulpaEntity's tick-50 absorb check (safety timeout at tick 64)
            if (ticks >= 64) {
                discard();
            }
            return;
        }

        Player target = findNearestTarget();
        if (target != null) {
            facePos(target.position(), 10.0F);
        }

        if (st == STATE_SLAM) {
            setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
            if (ticks == 29) {
                double r = 3.2D;
                float dmg = TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, 12.0F);
                AABB box = new AABB(getX() - r, getY() - 1.0D, getZ() - r, getX() + r, getY() + 2.5D, getZ() + r);
                for (LivingEntity le : sl.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (le instanceof HydroTulpaEntity || le instanceof HalfTulpaEntity) continue;
                    if (le.distanceToSqr(this) <= r * r) {
                        StavesElementBridge.dealElementalDamage(le, this, "HYDRO", dmg, 1.0F, false, 0.25F);
                        Vec3 push = le.position().subtract(position()).normalize().scale(0.55D);
                        le.push(push.x, 0.32D, push.z);
                    }
                }
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.4D, getZ(), 42, 1.4D, 0.6D, 1.4D, 0.22D);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.2F, 0.9F);
            }
            if (ticks >= 56) {
                attackCooldown = 44;
                setAnimState(STATE_IDLE);
            }
            return;
        }

        if (st == STATE_BUBBLE) {
            setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
            if (ticks == 36 && target != null) {
                HydroBubbleProjectileEntity bubble = new HydroBubbleProjectileEntity(TeyvatBossesEntities.hydroBubble(), sl, this);
                Vec3 start = position().add(0.0D, 1.05D, 0.0D);
                Vec3 dir = target.getEyePosition().subtract(0.0D, 0.35D, 0.0D).subtract(start).normalize();
                bubble.setPos(start.x, start.y, start.z);
                bubble.setDeltaMovement(dir.scale(0.68D));
                sl.addFreshEntity(bubble);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 1.1F, 1.15F);
            }
            if (ticks >= 56) {
                attackCooldown = 50;
                setAnimState(STATE_IDLE);
            }
            return;
        }

        // STATE_IDLE: Genshin parity — maintain mid-range spacing (~6.5..14D) and fire Hydro Bubbles!
        if (attackCooldown > 0) attackCooldown--;
        if (target != null) {
            double dist = distanceTo(target);
            if (dist > 11.5D) {
                Vec3 to = target.position().subtract(position());
                Vec3 horiz = new Vec3(to.x, 0.0D, to.z).normalize().scale(0.14D);
                setDeltaMovement(horiz.x, getDeltaMovement().y, horiz.z);
            } else {
                setDeltaMovement(getDeltaMovement().multiply(0.70D, 1.0D, 0.70D));
            }
            if (attackCooldown <= 0) {
                if (dist <= 3.6D) {
                    setAnimState(STATE_SLAM);
                } else if (dist <= 24.0D) {
                    setAnimState(STATE_BUBBLE);
                }
            }
        }
    }

    @Nullable
    private Player findNearestTarget() {
        Player best = null;
        double bestDist = 30.0D * 30.0D;
        for (Player p : level().players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private void facePos(Vec3 target, float maxTurn) {
        double dx = target.x - getX();
        double dz = target.z - getZ();
        if (dx * dx + dz * dz < 1.0E-4D) return;
        float desired = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float next = Mth.approachDegrees(this.yBodyRot, desired, maxTurn);
        this.yBodyRot = next;
        this.setYRot(next);
        this.yHeadRot = next;
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PLAYER_SPLASH; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_SPLASH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (parentBossUuid != null) tag.putUUID("ParentBoss", parentBossUuid);
        tag.putInt("LifeTicks", lifeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("ParentBoss")) parentBossUuid = tag.getUUID("ParentBoss");
        lifeTicks = tag.getInt("LifeTicks");
    }
}
