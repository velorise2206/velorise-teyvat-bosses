package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Thrown ceremonial Hydro Lance projectile launched by {@link HydroTulpaEntity}.
 * Uses leading-tip raycast collision so the blade embeds cleanly into solid blocks
 * with damped impact vibration, debris burst, and automatic cleanup if the host block breaks.
 */
public class HydroSpearProjectileEntity extends Projectile {
    public static final int STUCK_HOLD_TICKS = 44;
    public static final int STUCK_FADE_TICKS = 16;
    public static final int STUCK_DURATION_TICKS = STUCK_HOLD_TICKS + STUCK_FADE_TICKS;
    public static final int ENTITY_STUCK_DURATION_TICKS = 10;

    private static final EntityDataAccessor<Boolean> DATA_ENHANCED =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_STUCK_TICKS =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STUCK_YAW =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STUCK_PITCH =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SHAKE_TICKS =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> DATA_STUCK_BLOCK =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> DATA_HAS_STUCK_BLOCK =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_IMPACT_X =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_IMPACT_Y =
            SynchedEntityData.defineId(HydroSpearProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_IMPACT_Z =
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
        builder.define(DATA_SHAKE_TICKS, 0);
        builder.define(DATA_STUCK_BLOCK, BlockPos.ZERO);
        builder.define(DATA_HAS_STUCK_BLOCK, false);
        builder.define(DATA_IMPACT_X, 0.0F);
        builder.define(DATA_IMPACT_Y, 0.0F);
        builder.define(DATA_IMPACT_Z, 0.0F);
    }

    public boolean isEnhanced() { return entityData.get(DATA_ENHANCED); }
    public int getStuckTicks() { return entityData.get(DATA_STUCK_TICKS); }
    public boolean isStuck() { return getStuckTicks() > 0; }
    public float getStuckYaw() { return entityData.get(DATA_STUCK_YAW); }
    public float getStuckPitch() { return entityData.get(DATA_STUCK_PITCH); }
    public int getShakeTicks() { return entityData.get(DATA_SHAKE_TICKS); }
    public BlockPos getStuckBlockPos() { return entityData.get(DATA_STUCK_BLOCK); }
    public boolean hasStuckBlock() { return entityData.get(DATA_HAS_STUCK_BLOCK); }
    public Vec3 getImpactPos() {
        if (!hasStuckBlock() && entityData.get(DATA_IMPACT_X) == 0.0F && entityData.get(DATA_IMPACT_Y) == 0.0F && entityData.get(DATA_IMPACT_Z) == 0.0F) {
            return position();
        }
        return new Vec3(entityData.get(DATA_IMPACT_X), entityData.get(DATA_IMPACT_Y), entityData.get(DATA_IMPACT_Z));
    }

    private double getVisualScale() {
        return (isEnhanced() ? 1.35D : 1.0D) * 1.48D;
    }

    @Override
    public void tick() {
        super.tick();
        int stuck = getStuckTicks();
        if (stuck > 0) {
            int shake = getShakeTicks();
            if (level().isClientSide()) {
                Vec3 imp = getImpactPos();
                if (stuck >= (hasStuckBlock() ? STUCK_HOLD_TICKS : 2)) {
                    for (int i = 0; i < 4; i++) {
                        level().addParticle(ParticleTypes.SPLASH,
                                imp.x + (random.nextDouble() - 0.5D) * 1.8D,
                                imp.y + 0.2D + random.nextDouble() * 1.2D,
                                imp.z + (random.nextDouble() - 0.5D) * 1.8D,
                                0.0D, 0.14D, 0.0D);
                    }
                }
            } else {
                ServerLevel sl = (ServerLevel) level();
                if (shake > 0) {
                    entityData.set(DATA_SHAKE_TICKS, shake - 1);
                }
                if (hasStuckBlock()) {
                    BlockPos host = getStuckBlockPos();
                    if (sl.getBlockState(host).getCollisionShape(sl, host).isEmpty()) {
                        Vec3 imp = getImpactPos();
                        sl.sendParticles(ParticleTypes.SPLASH, imp.x, imp.y + 0.4D, imp.z, 22, 0.8D, 0.6D, 0.8D, 0.16D);
                        discard();
                        return;
                    }
                }
                int maxStuck = hasStuckBlock() ? STUCK_DURATION_TICKS : ENTITY_STUCK_DURATION_TICKS;
                if (stuck >= maxStuck) {
                    Vec3 imp = getImpactPos();
                    sl.sendParticles(ParticleTypes.SPLASH, imp.x, imp.y + 0.6D, imp.z, 24, 1.0D, 0.8D, 1.0D, 0.16D);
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

        Vec3 v = getDeltaMovement();
        Vec3 dir = v.lengthSqr() > 1.0E-4D ? v.normalize() : Vec3.directionFromRotation(-getXRot(), getYRot());
        double s = getVisualScale();
        double tipLead = 3.65D * s;

        // 1. Check entity hits along shaft + tip path first
        Vec3 start = position();
        Vec3 end = start.add(v);
        EntityHitResult entHit = ProjectileUtil.getEntityHitResult(
                level(), this, start, end.add(dir.scale(tipLead * 0.85D)),
                getBoundingBox().expandTowards(v.add(dir.scale(tipLead * 0.85D))).inflate(0.55D),
                this::canHitEntity);
        if (entHit != null) {
            onHitEntity(entHit);
            return;
        }

        // 2. Check solid block impact at the leading blade tip so the spear embeds cleanly tip-first
        Vec3 tipStart = start.add(dir.scale(tipLead));
        Vec3 tipEnd = end.add(dir.scale(tipLead));
        BlockHitResult blockHit = level().clip(new ClipContext(
                tipStart, tipEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            onHitBlock(blockHit);
            return;
        }

        setPos(end.x, end.y, end.z);
        setDeltaMovement(v.x, v.y - 0.022D, v.z);
        if (v.lengthSqr() > 1.0E-4D) {
            setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
            setXRot((float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))));
        }

        if (level().isClientSide()) {
            for (int i = 0; i < 3; i++) {
                double along = (i / 2.0D) * (1.60D * s);
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + dir.x * along + (random.nextDouble() - 0.5D) * 0.40D,
                        getY() + dir.y * along + (random.nextDouble() - 0.5D) * 0.40D,
                        getZ() + dir.z * along + (random.nextDouble() - 0.5D) * 0.40D,
                        -v.x * 0.14D, 0.05D, -v.z * 0.14D);
            }
            level().addParticle(ParticleTypes.FALLING_WATER, getX(), getY(), getZ(), 0.0D, -0.05D, 0.0D);
            level().addParticle(ParticleTypes.BUBBLE_POP, getX() + dir.x * s, getY() + dir.y * s, getZ() + dir.z * s, 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof HydroTulpaEntity || target instanceof HalfTulpaEntity) return false;
        return super.canHitEntity(target);
    }

    private void detonate(Vec3 impactPos, @Nullable BlockPos stuckBlock, @Nullable BlockState hitState) {
        if (level().isClientSide() || isStuck()) return;
        ServerLevel sl = (ServerLevel) level();
        boolean enh = isEnhanced();
        double radius = enh ? 5.2D : 3.4D;
        float baseDmg = enh ? 22.0F : 14.0F;
        Entity owner = getOwner();
        LivingEntity lo = (owner instanceof LivingEntity l) ? l : null;
        float dmg = TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, baseDmg);

        Vec3 v = getDeltaMovement();
        float yDeg = v.lengthSqr() > 1.0E-4D ? (float) Math.toDegrees(Math.atan2(v.x, v.z)) : getYRot();
        float pDeg = v.lengthSqr() > 1.0E-4D ? (float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))) : -28.0F;
        Vec3 dir = v.lengthSqr() > 1.0E-4D ? v.normalize() : Vec3.directionFromRotation(-pDeg, yDeg);

        entityData.set(DATA_STUCK_YAW, yDeg);
        entityData.set(DATA_STUCK_PITCH, pDeg);

        double s = getVisualScale();
        double tipLead = 3.65D * s;
        double embedDepth = 1.15D * s;

        // If hitting an entity directly, project forward (or straight down) to embed into nearby ground
        // instead of floating horizontally through mid-air.
        Vec3 embedTarget = impactPos;
        if (stuckBlock == null) {
            BlockHitResult groundHit = sl.clip(new ClipContext(
                    impactPos, impactPos.add(dir.scale(4.5D)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (groundHit.getType() != HitResult.Type.BLOCK) {
                groundHit = sl.clip(new ClipContext(
                        impactPos, impactPos.add(0.0D, -3.5D, 0.0D),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            }
            if (groundHit.getType() == HitResult.Type.BLOCK) {
                stuckBlock = groundHit.getBlockPos();
                hitState = sl.getBlockState(stuckBlock);
                embedTarget = groundHit.getLocation();
            }
        }

        entityData.set(DATA_IMPACT_X, (float) embedTarget.x);
        entityData.set(DATA_IMPACT_Y, (float) embedTarget.y);
        entityData.set(DATA_IMPACT_Z, (float) embedTarget.z);

        if (stuckBlock != null && hitState != null) {
            Vec3 embeddedPos = embedTarget.subtract(dir.scale(tipLead - embedDepth));
            entityData.set(DATA_STUCK_BLOCK, stuckBlock);
            entityData.set(DATA_HAS_STUCK_BLOCK, true);
            entityData.set(DATA_SHAKE_TICKS, 6);
            setPos(embeddedPos.x, embeddedPos.y, embeddedPos.z);

            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, hitState),
                    embedTarget.x, embedTarget.y + 0.1D, embedTarget.z, 28, 0.35D, 0.2D, 0.35D, 0.22D);
            sl.playSound(null, embedTarget.x, embedTarget.y, embedTarget.z,
                    SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.55F, enh ? 0.72F : 0.90F);
            sl.playSound(null, embedTarget.x, embedTarget.y, embedTarget.z,
                    hitState.getSoundType().getBreakSound(), SoundSource.HOSTILE, 1.1F, 0.85F);
        } else {
            // Pure mid-air hit with no nearby solid block: pull grip back so blade tip meets impact and shatter fast
            Vec3 midAirPos = impactPos.subtract(dir.scale(tipLead * 0.72D));
            entityData.set(DATA_HAS_STUCK_BLOCK, false);
            entityData.set(DATA_SHAKE_TICKS, 0);
            setPos(midAirPos.x, midAirPos.y, midAirPos.z);
        }
        entityData.set(DATA_STUCK_TICKS, 1);
        setDeltaMovement(Vec3.ZERO);

        Vec3 burstPos = embedTarget;
        AABB box = new AABB(burstPos.x - radius, burstPos.y - 2.0D, burstPos.z - radius,
                burstPos.x + radius, burstPos.y + 3.0D, burstPos.z + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == owner || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.position().distanceToSqr(burstPos) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, lo, "HYDRO", dmg, 1.0F, false, 0.30F);
                Vec3 push = living.position().subtract(burstPos);
                if (push.lengthSqr() > 1.0E-4D) {
                    push = push.normalize().scale(enh ? 0.85D : 0.55D);
                    living.push(push.x, 0.32D, push.z);
                }
            }
        }
        sl.sendParticles(ParticleTypes.SPLASH, burstPos.x, burstPos.y + 0.5D, burstPos.z, enh ? 96 : 54, radius * 0.48D, 1.2D, radius * 0.48D, 0.32D);
        sl.sendParticles(ParticleTypes.BUBBLE_POP, burstPos.x, burstPos.y + 0.7D, burstPos.z, enh ? 42 : 24, radius * 0.38D, 0.8D, radius * 0.38D, 0.16D);
        sl.sendParticles(ParticleTypes.FALLING_WATER, burstPos.x, burstPos.y + 1.4D, burstPos.z, enh ? 36 : 20, radius * 0.40D, 1.1D, radius * 0.40D, 0.10D);
        sl.playSound(null, burstPos.x, burstPos.y, burstPos.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, enh ? 1.6F : 1.2F, enh ? 0.72F : 0.95F);
        sl.playSound(null, burstPos.x, burstPos.y, burstPos.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, enh ? 1.4F : 1.0F, enh ? 0.80F : 1.05F);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        detonate(result.getLocation(), null, null);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        BlockPos pos = result.getBlockPos();
        BlockState state = level().getBlockState(pos);
        detonate(result.getLocation(), pos, state);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_ENHANCED, tag.getBoolean("Enhanced"));
        entityData.set(DATA_STUCK_TICKS, tag.getInt("StuckTicks"));
        entityData.set(DATA_STUCK_YAW, tag.getFloat("StuckYaw"));
        entityData.set(DATA_STUCK_PITCH, tag.getFloat("StuckPitch"));
        entityData.set(DATA_SHAKE_TICKS, tag.getInt("ShakeTicks"));
        entityData.set(DATA_HAS_STUCK_BLOCK, tag.getBoolean("HasStuckBlock"));
        if (tag.contains("StuckBlockX")) {
            entityData.set(DATA_STUCK_BLOCK, new BlockPos(
                    tag.getInt("StuckBlockX"), tag.getInt("StuckBlockY"), tag.getInt("StuckBlockZ")));
        }
        entityData.set(DATA_IMPACT_X, tag.getFloat("ImpactX"));
        entityData.set(DATA_IMPACT_Y, tag.getFloat("ImpactY"));
        entityData.set(DATA_IMPACT_Z, tag.getFloat("ImpactZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Enhanced", isEnhanced());
        tag.putInt("StuckTicks", getStuckTicks());
        tag.putFloat("StuckYaw", getStuckYaw());
        tag.putFloat("StuckPitch", getStuckPitch());
        tag.putInt("ShakeTicks", getShakeTicks());
        tag.putBoolean("HasStuckBlock", hasStuckBlock());
        BlockPos bp = getStuckBlockPos();
        tag.putInt("StuckBlockX", bp.getX());
        tag.putInt("StuckBlockY", bp.getY());
        tag.putInt("StuckBlockZ", bp.getZ());
        tag.putFloat("ImpactX", entityData.get(DATA_IMPACT_X));
        tag.putFloat("ImpactY", entityData.get(DATA_IMPACT_Y));
        tag.putFloat("ImpactZ", entityData.get(DATA_IMPACT_Z));
    }
}
