package com.velorise.teyvatbosses.entity;


import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;
import org.jetbrains.annotations.Nullable;
import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import org.joml.Vector3f;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Boss #6: Goldflame Qucusaur Tyrant (Holawaqa Ngoubou) - pure Pyro flying wyvern World Boss.
 * <ul>
 *   <li>680 base HP, 70% Pyro RES, 3-layer {@link BossDamageCap}, and custom Goldflame BossBar.</li>
 *   <li>Ground phase: 3-hit {@code wing_swipe} combo, {@code shockwave_slam}, {@code charge_drill}, {@code breath_sweep}.</li>
 *   <li>Golden Flame aerial phase (24 GU Pyro Shield): {@code takeoff_roar}, {@code feather_barrage}
 *       (spawning breakable {@link FlamewindFeatherEntity}), and {@code dive_bomb} (100% intact / 65% broken).</li>
 *   <li>Breaking the Golden Flame shield triggers {@code crash_stun} (6s vulnerable window).</li>
 * </ul>
 */
public class GoldflameQucusaurEntity extends Monster {
    public static final String BOSS_ID = "goldflame_qucusaur";

    public static final int STATE_IDLE_GROUND       = 0;
    public static final int STATE_WALK              = 1;
    public static final int STATE_WING_SWIPE        = 2;
    public static final int STATE_SHOCKWAVE_SLAM    = 3;
    public static final int STATE_CHARGE_DRILL      = 4;
    public static final int STATE_BREATH_SWEEP      = 5;
    public static final int STATE_TAKEOFF_ROAR      = 6;
    public static final int STATE_GOLDEN_FLAME_HOVER = 7;
    public static final int STATE_FEATHER_BARRAGE   = 8;
    public static final int STATE_DIVE_BOMB         = 9;
    public static final int STATE_CRASH_STUN        = 10;
    public static final int STATE_DEATH_COLLAPSE    = 11;
    public static final int STATE_DORMANT           = 12;
    public static final int STATE_WAKE_UP           = 13;
    public static final int STATE_RETURN_FLIGHT        = 14;
    public static final int STATE_SUBDUED              = 15;
    public static final int STATE_PYRO_RING_NOVA       = 16;
    public static final int STATE_AERIAL_METEOR_BARRAGE = 17;
    public static final int STATE_AERIAL_SWOOP_BREATH  = 18;
    public static final int STATE_FIREBALL_BURST       = 19;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE_TICKS =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_PYRO_SHIELD =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIVE_X =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIVE_Y =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIVE_Z =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_FEATHER_BROKEN =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TELE_X =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Y =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Z =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_YAW =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COMBAT_TARGET_ID =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BREATH_PITCH =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SMOOTH_YAW =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_FLIGHT_BANK =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_FLIGHT_PITCH =
            SynchedEntityData.defineId(GoldflameQucusaurEntity.class, EntityDataSerializers.FLOAT);

    private static final float MAX_PYRO_SHIELD = 240.0F; // Represents 24 GU Golden Flame Ward
    private static final float STAVES_PYRO_SHIELD_UNITS = 12.0F;
    private static boolean SHIELD_LISTENER_REGISTERED = false;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.velorise_teyvat_bosses.goldflame_qucusaur").withStyle(ChatFormatting.GOLD),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.PROGRESS
    );
    private final BossDamageCap damageCap = new BossDamageCap();
    private final BossShieldBreakCap shieldCap = new BossShieldBreakCap();

    private Vec3 homePos;
    private Vec3 attackDir = new Vec3(0.0D, 0.0D, 1.0D);
    private Vec3 diveTarget;
    private int animEpochCounter = 0;
    private static final int SUBDUED_DESPAWN_TICKS = 6000;
    private int subduedTicks = 0;
    private int attackCooldown = 40;
    private int lastGroundAttack = -1;
    private int lastAerialAttack = -1;
    private int aerialCycleStep = 0;
    private int breathCooldown = 0;
    private int novaCooldown = 0;
    private Vec3 swoopDir = new Vec3(0.0D, 0.0D, 1.0D);
    private @Nullable Vec3 clientMouthOffset;
    private @Nullable Vec3 clientMouthDir;

    public void updateClientMouthTransform(Vec3 mouthOffset, Vec3 mouthDir) {
        this.clientMouthOffset = mouthOffset;
        this.clientMouthDir = mouthDir.lengthSqr() > 1e-6D ? mouthDir.normalize() : null;
    }
    private int aerialPhaseCount = 0;
    private int aerialTimer = 0;
    private boolean featherDestroyedThisCycle = false;
    private int deathAnimTicks = 0;
    private boolean blossomSpawned = false;
    private DamageSource lastDeathCause;
    private int idleOutOfCombatTicks = 0;
    private int destroyBlocksTick = 0;
    private Vec3 lastTrackPos = Vec3.ZERO;
    private int stuckTicks = 0;
    private float yawAngularVel = 0.0F;
    private Vec3 flightVel = Vec3.ZERO;
    private int aerialOrbitDir = 1;
    private int swoopOrbitDir = 1;
    private float clientFlightBank = 0.0F;
    private float prevFlightBank = 0.0F;
    private float clientFlightPitch = 0.0F;
    private float prevFlightPitch = 0.0F;

    public GoldflameQucusaurEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.xpReward = 220;
        this.setPersistenceRequired();
        TeyvatBossesConfig.applyBossScaling(this, BOSS_ID);
        this.bossEvent.setVisible(false);
        ensureShieldBreakListener();
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        // Custom heavy body rotation control: prevents vanilla Mob from snapping yBodyRot
        // to horizontal orbit/movement velocity while turning toward the player.
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                // Intentionally handled by smooth inertia yaw sync in tick()
            }
        };
    }

    private static void ensureShieldBreakListener() {
        if (!SHIELD_LISTENER_REGISTERED) {
            SHIELD_LISTENER_REGISTERED = true;
            StavesElementBridge.registerShieldBreakListener((level, target, attacker, shieldElem, breakerElem) -> {
                if (target instanceof GoldflameQucusaurEntity boss && boss.isAlive() && boss.isGoldenFlameActive()) {
                    if (boss.shieldCap.syncFromStavesAndCheckBreak(boss)) {
                        boss.triggerCrashStun();
                    } else {
                        boss.entityData.set(DATA_PYRO_SHIELD, boss.shieldCap.getProgress() * MAX_PYRO_SHIELD);
                    }
                }
            });
        }
    }

    private void activateGoldenFlameShield() {
        entityData.set(DATA_PYRO_SHIELD, MAX_PYRO_SHIELD);
        shieldCap.activate(this, "PYRO", STAVES_PYRO_SHIELD_UNITS, MAX_PYRO_SHIELD, true, 0.15F,
                TeyvatBossesConfig.get().minShieldBreakSeconds);
    }

    private void clearGoldenFlameShield() {
        entityData.set(DATA_PYRO_SHIELD, 0.0F);
        shieldCap.clear(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 680.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public float maxUpStep() {
        return 1.75F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_DORMANT);
        this.entityData.define(DATA_STATE_TICKS, 0);
        this.entityData.define(DATA_PYRO_SHIELD, 0.0F);
        this.entityData.define(DATA_DIVE_X, 0.0F);
        this.entityData.define(DATA_DIVE_Y, 0.0F);
        this.entityData.define(DATA_DIVE_Z, 0.0F);
        this.entityData.define(DATA_FEATHER_BROKEN, false);
        this.entityData.define(DATA_TELE_X, 0.0F);
        this.entityData.define(DATA_TELE_Y, 0.0F);
        this.entityData.define(DATA_TELE_Z, 0.0F);
        this.entityData.define(DATA_TELE_YAW, 0.0F);
        this.entityData.define(DATA_HAS_TARGET, false);
        this.entityData.define(DATA_COMBAT_TARGET_ID, -1);
        this.entityData.define(DATA_BREATH_PITCH, 8.0F);
        this.entityData.define(DATA_SMOOTH_YAW, 0.0F);
        this.entityData.define(DATA_ANIM_EPOCH, 0);
        this.entityData.define(DATA_FLIGHT_BANK, 0.0F);
        this.entityData.define(DATA_FLIGHT_PITCH, 0.0F);
    }

    public int getAnimState() { return entityData.get(DATA_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }
    public float getFlightBank() { return level().isClientSide() ? clientFlightBank : entityData.get(DATA_FLIGHT_BANK); }
    public float getFlightPitch() { return level().isClientSide() ? clientFlightPitch : entityData.get(DATA_FLIGHT_PITCH); }
    public float getPrevFlightBank() { return prevFlightBank; }
    public float getPrevFlightPitch() { return prevFlightPitch; }
    public @Nullable Vec3 getClientMouthOffset() { return clientMouthOffset; }
    public @Nullable Vec3 getClientMouthDir() { return clientMouthDir; }
    public float getPyroShield() { return entityData.get(DATA_PYRO_SHIELD); }
    public float getPyroShieldProgress() { return Mth.clamp(getPyroShield() / MAX_PYRO_SHIELD, 0.0F, 1.0F); }
    public boolean isGoldenFlameActive() { return getPyroShield() > 0.0F; }
    public Vec3 getSyncedDiveTarget() { return new Vec3(entityData.get(DATA_DIVE_X), entityData.get(DATA_DIVE_Y), entityData.get(DATA_DIVE_Z)); }
    public boolean isFeatherBrokenThisCycle() { return entityData.get(DATA_FEATHER_BROKEN); }
    public Vec3 getSyncedTelegraphPos() { return new Vec3(entityData.get(DATA_TELE_X), entityData.get(DATA_TELE_Y), entityData.get(DATA_TELE_Z)); }
    public float getSyncedTelegraphYaw() { return entityData.get(DATA_TELE_YAW); }
    public boolean hasCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public int getCombatTargetId() { return entityData.get(DATA_COMBAT_TARGET_ID); }
    public float getSyncedBreathPitch() { return entityData.get(DATA_BREATH_PITCH); }
    private void lockTelegraphHere(float yawDeg) {
        entityData.set(DATA_TELE_X, (float) getX());
        entityData.set(DATA_TELE_Y, (float) getY());
        entityData.set(DATA_TELE_Z, (float) getZ());
        entityData.set(DATA_TELE_YAW, yawDeg);
    }
    private void setSyncedDiveTarget(Vec3 tgt) {
        this.diveTarget = tgt;
        entityData.set(DATA_DIVE_X, (float) tgt.x);
        entityData.set(DATA_DIVE_Y, (float) tgt.y);
        entityData.set(DATA_DIVE_Z, (float) tgt.z);
    }
    public boolean isDormant() { return getAnimState() == STATE_DORMANT; }

    public boolean isAirborneState() {
        int st = getAnimState();
        return st == STATE_TAKEOFF_ROAR
                || st == STATE_GOLDEN_FLAME_HOVER
                || st == STATE_FEATHER_BARRAGE
                || st == STATE_DIVE_BOMB
                || st == STATE_RETURN_FLIGHT
                || st == STATE_AERIAL_METEOR_BARRAGE
                || st == STATE_AERIAL_SWOOP_BREATH;
    }

    private void setState(int next) {
        boolean wasAirborne = isAirborneState();
        animEpochCounter++;
        entityData.set(DATA_ANIM_EPOCH, animEpochCounter);
        entityData.set(DATA_STATE, next);
        entityData.set(DATA_STATE_TICKS, 0);
        boolean nowAirborne = isAirborneState();
        setNoGravity(nowAirborne);
        if (!nowAirborne) {
            flightVel = Vec3.ZERO;
        } else if (!wasAirborne) {
            flightVel = getDeltaMovement();
        }
        if (next == STATE_SHOCKWAVE_SLAM || next == STATE_CHARGE_DRILL
                || next == STATE_WING_SWIPE || next == STATE_BREATH_SWEEP || next == STATE_PYRO_RING_NOVA) {
            float yaw = (next == STATE_CHARGE_DRILL && attackDir.lengthSqr() > 1e-4D)
                    ? (float) (Mth.atan2(attackDir.z, attackDir.x) * (180.0D / Math.PI)) - 90.0F
                    : getYRot();
            lockTelegraphHere(yaw);
        }
    }

    private Vec3 getMouthSpawnPos(double forwardDist, double yOffset) {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
        return position().add(fwd.x * forwardDist, yOffset, fwd.z * forwardDist);
    }

    /**
     * Computes the world-space rotated beak tip position matching {@code GoldflameQucusaurRenderer}'s
     * 5-bone neck + head tracking yaw/pitch so fireballs and muzzle flame bursts spawn strictly from
     * the visual mouth even when the dragon cranes its head downward or sideways in flight.
     */
    private Vec3 getRotatedMouthSpawnPos(@Nullable LivingEntity target,
                                         double neckBaseFwd, double neckBaseY, double neckReach,
                                         boolean airborne) {
        float bodyYaw = this.yBodyRot;
        Vec3 bodyFwd = Vec3.directionFromRotation(0.0F, bodyYaw);
        Vec3 neckBase = position().add(bodyFwd.x * neckBaseFwd, neckBaseY, bodyFwd.z * neckBaseFwd);
        float relYaw = 0.0F;
        float relPitch = 0.0F;
        if (target != null) {
            double dx = target.getX() - getX();
            double dy = target.getEyeY() - (getY() + 4.4D);
            double dz = target.getZ() - getZ();
            double horiz = Math.max(0.5D, Math.hypot(dx, dz));
            float aimYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float rawPitch = (float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG);
            float maxYaw = airborne ? 55.0F : 48.0F;
            float minPitch = airborne ? -45.0F : -35.0F;
            float maxPitch = airborne ? 58.0F : 38.0F;
            relYaw = Mth.clamp(Mth.wrapDegrees(aimYaw - bodyYaw), -maxYaw, maxYaw);
            relPitch = Mth.clamp(rawPitch, minPitch, maxPitch);
        }
        // Analytical arc of the 5-bone neck+head chain from neckBase toward (bodyYaw + relYaw, relPitch)
        Vec3 headDir = Vec3.directionFromRotation(relPitch, bodyYaw + relYaw);
        return neckBase.add(headDir.scale(neckReach));
    }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_WALK -> "walk";
            case STATE_WING_SWIPE -> "wing_swipe";
            case STATE_SHOCKWAVE_SLAM, STATE_PYRO_RING_NOVA -> "shockwave_slam";
            case STATE_CHARGE_DRILL -> "charge_drill";
            case STATE_BREATH_SWEEP -> "breath_sweep";
            case STATE_FIREBALL_BURST -> "mount_fireball_spit";
            case STATE_TAKEOFF_ROAR -> "takeoff_roar";
            case STATE_GOLDEN_FLAME_HOVER, STATE_AERIAL_METEOR_BARRAGE -> isGoldenFlameActive() ? "golden_flame_idle" : "fly_hover";
            case STATE_FEATHER_BARRAGE -> "feather_barrage";
            case STATE_AERIAL_SWOOP_BREATH -> "mount_breath_air";
            case STATE_DIVE_BOMB -> "dive_bomb";
            case STATE_CRASH_STUN -> "crash_stun";
            case STATE_DEATH_COLLAPSE -> "death_collapse";
            case STATE_DORMANT -> "dormant_sleep";
            case STATE_WAKE_UP -> "wake_up";
            case STATE_RETURN_FLIGHT -> "fly_hover";
            case STATE_SUBDUED -> "crash_stun";
            default -> "idle_ground";
        };
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.bossEvent.isVisible() && isAlive() && player.distanceToSqr(this) <= BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE * BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        BossReturnHomeHelper.clearBossBar(this.bossEvent);
        super.remove(reason);
    }

    public void onFlamewindFeatherDestroyed(Vec3 featherPos) {
        featherDestroyedThisCycle = true;
        entityData.set(DATA_FEATHER_BROKEN, true);
        if (isGoldenFlameActive()) {
            if (shieldCap.applyMechanicDrain(this, 1.0F / 3.0F)) {
                triggerCrashStun();
            } else {
                entityData.set(DATA_PYRO_SHIELD, shieldCap.getProgress() * MAX_PYRO_SHIELD);
            }
        }
    }

    private void triggerCrashStun() {
        clearGoldenFlameShield();
        setState(STATE_CRASH_STUN);
        setDeltaMovement(0.0D, -0.8D, 0.0D);
        if (level() instanceof ServerLevel sl) {
            playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_shield_shatter", SoundEvents.GENERIC_EXPLODE, 1.85F, 0.96F);
            sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.5D, getZ(), 32, 1.8D, 1.2D, 1.8D, 0.08D);
        }
        BossClientBridge.triggerCameraShake(position(), 0.75F, 28.0D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int st = getAnimState();
        if (st == STATE_DEATH_COLLAPSE) return false;
        if (st == STATE_SUBDUED) {
            if (level() instanceof ServerLevel sl && source.getEntity() instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == this) {
                DeviceEnergyHelper.clearAggroTargeting(sl, this, 64.0D);
            }
            // Subdued dragon waits at 1 HP to be tamed & mounted; only /kill bypasses
            return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
        }
        LivingEntity attacker = resolveAttacker(source);
        if (!level().isClientSide() && attacker != null && !DeviceEnergyHelper.isIncapacitatedNonThreat(attacker)) {
            setLastHurtByMob(attacker);
            setTarget(attacker);
            if (st == STATE_DORMANT) {
                triggerWakeUp((ServerLevel) level());
            }
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 0.30F; // 70% Pyro RES
        }
        if (isGoldenFlameActive() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            boolean isSnowball = source.getDirectEntity() instanceof Snowball;
            boolean isTrident = source.getDirectEntity() instanceof ThrownTrident;
            boolean isColdOrWet = source.is(DamageTypeTags.IS_DROWNING)
                    || source.is(DamageTypeTags.IS_FREEZING)
                    || isSnowball
                    || isTrident;
            if (isColdOrWet && level() instanceof ServerLevel sl) {
                sl.playSound(null, getX(), getY() + 2.5D, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.9F, 1.25F);
                sl.sendParticles(isSnowball ? ParticleTypes.SNOWFLAKE : ParticleTypes.SPLASH,
                        getX(), getY() + 2.5D, getZ(), 14, 1.4D, 1.2D, 1.4D, 0.08D);
                sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 2.6D, getZ(), 8, 1.1D, 0.9D, 1.1D, 0.04D);
            }
            if (StavesElementBridge.isAvailable() && StavesElementBridge.hasElementalShield(this)) {
                String imbuedSwordElem = StavesElementBridge.resolveImbuedSwordElement(this, source);
                if (isColdOrWet) {
                    LivingEntity atk = source.getEntity() instanceof LivingEntity le ? le : null;
                    String elem = (source.is(DamageTypeTags.IS_FREEZING) || isSnowball) ? "CRYO" : "HYDRO";
                    float gu = isSnowball ? 2.0F : (isTrident ? 2.5F : 1.5F);
                    StavesElementBridge.applyElementalAura(this, atk, elem, gu, true);
                }
                float chipDmg = isSnowball ? 0.0F : Math.min(amount * 0.15F, Math.max(0.0F, getHealth() - 2.0F));
                boolean hurt = isSnowball || super.hurt(source, chipDmg);
                if (hurt && imbuedSwordElem != null && !level().isClientSide() && isAlive()
                        && isGoldenFlameActive() && StavesElementBridge.hasElementalShield(this)) {
                    StavesElementBridge.applyImbuedSwordShieldDrain(this, source, imbuedSwordElem, 1.0F);
                }
                if (isGoldenFlameActive()) {
                    if (shieldCap.syncFromStavesAndCheckBreak(this)) {
                        triggerCrashStun();
                    } else {
                        entityData.set(DATA_PYRO_SHIELD, shieldCap.getProgress() * MAX_PYRO_SHIELD);
                    }
                }
                return hurt;
            }
            float shieldHit = isColdOrWet
                    ? Math.max(18.0F, amount * 2.2F)
                    : Math.max(8.0F, amount * 0.85F);
            if (shieldCap.applyFallbackDrain(this, shieldHit)) {
                triggerCrashStun();
            } else {
                entityData.set(DATA_PYRO_SHIELD, shieldCap.getProgress() * MAX_PYRO_SHIELD);
            }
            return true;
        }
        boolean vulnerable = st == STATE_CRASH_STUN;
        float capped = damageCap.apply(this, source, vulnerable ? amount * 1.25F : amount, vulnerable);
        if (capped <= 0.0F) return false;
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && getHealth() - capped <= 1.0F) {
            enterSubduedState();
            return true;
        }
        return super.hurt(source, capped);
    }

    private void enterSubduedState() {
        setHealth(1.0F);
        subduedTicks = 0;
        setState(STATE_SUBDUED);
        clearGoldenFlameShield();
        setNoGravity(false);
        bossEvent.setProgress(0.0F);
        bossEvent.setVisible(false);
        setCustomName(Component.literal("Goldflame Qucusaur Tyrant [Right-Click to Tame & Ride]")
                .withStyle(ChatFormatting.GOLD));
        setCustomNameVisible(true);
        if (level() instanceof ServerLevel sl) {
            DeviceEnergyHelper.clearAggroTargeting(sl, this, 64.0D);
            if (!blossomSpawned) {
                blossomSpawned = true;
                TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR,
                        homePos != null ? homePos : position(), getYRot());
            }
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.1F, 1.25F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.3F, 1.1F);
            sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.2D, getZ(), 14, 1.4D, 0.8D, 1.4D, 0.03D);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.2D, getZ(), 32, 1.8D, 0.8D, 1.8D, 0.08D);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getAnimState() == STATE_SUBDUED) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (level() instanceof ServerLevel sl) {
                GoldflameQucusaurMountEntity mount = new GoldflameQucusaurMountEntity(
                        TeyvatBossesEntities.goldflameQucusaurMount(), sl);
                mount.setPos(getX(), getY() + 0.1D, getZ());
                mount.setYRot(getYRot());
                mount.yBodyRot = yBodyRot;
                mount.yHeadRot = yHeadRot;
                mount.setOwnerUuid(player.getUUID());
                mount.setSaddled(true);
                mount.setHealth(mount.getMaxHealth());
                sl.addFreshEntity(mount);
                player.startRiding(mount);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.3F, 1.35F);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 1.1F, 1.1F);
                sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.2D, getZ(), 20, 1.5D, 1.0D, 1.5D, 0.04D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4D, getZ(), 36, 1.6D, 0.9D, 1.6D, 0.10D);
                player.displayClientMessage(Component.literal("You tamed the Goldflame Qucusaur Tyrant!")
                        .withStyle(ChatFormatting.GOLD), true);
                discard();
                return InteractionResult.CONSUME;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void die(DamageSource cause) {
        if (!cause.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && getAnimState() != STATE_SUBDUED) {
            enterSubduedState();
            return;
        }
        if (getAnimState() != STATE_DEATH_COLLAPSE) {
            this.lastDeathCause = cause;
            setState(STATE_DEATH_COLLAPSE);
            clearGoldenFlameShield();
            setNoGravity(false);
            setHealth(1.0F);
            deathAnimTicks = 0;
            if (level() instanceof ServerLevel sl) {
                playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.8F, 0.78F);
            }
            return;
        }
        super.die(cause);
    }

    @Override
    public void tick() {
        super.tick();
        if (homePos == null) {
            homePos = position();
        }
        if (level().isClientSide()) {
            // Heavy, jitter-free client body yaw & flight attitude interpolation from synced server state
            prevFlightBank = clientFlightBank;
            prevFlightPitch = clientFlightPitch;
            float syncedBank = entityData.get(DATA_FLIGHT_BANK);
            float syncedPitch = entityData.get(DATA_FLIGHT_PITCH);
            float targetBodyYaw = entityData.get(DATA_SMOOTH_YAW);
            if (tickCount <= 2) {
                yBodyRot = targetBodyYaw;
                yBodyRotO = targetBodyYaw;
                clientFlightBank = syncedBank;
                prevFlightBank = syncedBank;
                clientFlightPitch = syncedPitch;
                prevFlightPitch = syncedPitch;
            } else {
                yBodyRot = Mth.rotLerp(0.32F, yBodyRot, targetBodyYaw);
                clientFlightBank = Mth.lerp(0.32F, clientFlightBank, syncedBank);
                clientFlightPitch = Mth.lerp(0.32F, clientFlightPitch, syncedPitch);
            }
            yHeadRot = yBodyRot;
            setYRot(yBodyRot);
            float yawRate = Math.abs(Mth.wrapDegrees(yBodyRot - yBodyRotO));
            if (onGround() && !isAirborneState() && yawRate > 0.55F) {
                this.walkAnimation.update(Math.min(0.55F, yawRate * 0.15F), 0.35F);
            }

            if (isGoldenFlameActive() && tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.FLAME,
                        getX() + (random.nextDouble() - 0.5D) * 2.7D,
                        getY() + 1.0D + random.nextDouble() * 2.4D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.7D,
                        0.0D, 0.06D, 0.0D);
            }
            int clState = getAnimState();
            int stTicks = getStateTicks();
            if (clState == STATE_SUBDUED && tickCount % 16 == 0) {
                level().addParticle(ParticleTypes.HEART, getX() + (random.nextDouble() - 0.5D) * 2.2D, getY() + 1.8D + random.nextDouble() * 0.8D, getZ() + (random.nextDouble() - 0.5D) * 2.2D, 0.0D, 0.02D, 0.0D);
                for (int i = 0; i < 3; i++) {
                    level().addParticle(ParticleTypes.FLAME, getX() + (random.nextDouble() - 0.5D) * 2.4D, getY() + 0.7D + random.nextDouble() * 0.7D, getZ() + (random.nextDouble() - 0.5D) * 2.4D, 0.0D, 0.03D, 0.0D);
                }
            } else if (clState == STATE_FIREBALL_BURST && stTicks >= 2 && stTicks <= 10 && stTicks % 2 == 0) {
                Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
                Vec3 mouth = (clientMouthOffset != null)
                        ? position().add(clientMouthOffset)
                        : position().add(fwd.x * 4.55D, 4.80D, fwd.z * 4.55D);
                level().addParticle(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z,
                        (random.nextDouble() - 0.5D) * 0.12D, 0.06D + random.nextDouble() * 0.06D, (random.nextDouble() - 0.5D) * 0.12D);
                level().addParticle(ParticleTypes.LAVA, mouth.x, mouth.y, mouth.z, 0.0D, 0.04D, 0.0D);
            } else if (clState == STATE_BREATH_SWEEP) {
                if (stTicks >= 6 && stTicks < 32 && stTicks % 2 == 0) {
                    Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
                    Vec3 mouth = (clientMouthOffset != null)
                            ? position().add(clientMouthOffset)
                            : position().add(fwd.x * 4.65D, 4.90D, fwd.z * 4.65D);
                    level().addParticle(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z,
                            (random.nextDouble() - 0.5D) * 0.14D, 0.06D + random.nextDouble() * 0.08D, (random.nextDouble() - 0.5D) * 0.14D);
                    level().addParticle(ParticleTypes.LAVA, mouth.x, mouth.y, mouth.z, 0.0D, 0.05D, 0.0D);
                }
            } else if (clState == STATE_AERIAL_METEOR_BARRAGE && stTicks >= 20 && stTicks <= 64 && stTicks % 2 == 0) {
                if (clientMouthOffset != null) {
                    Vec3 mouth = position().add(clientMouthOffset);
                    Vec3 dir = clientMouthDir != null ? clientMouthDir : Vec3.directionFromRotation(0.0F, yBodyRot);
                    level().addParticle(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z,
                            dir.x * 0.18D + (random.nextDouble() - 0.5D) * 0.08D,
                            dir.y * 0.18D + 0.02D,
                            dir.z * 0.18D + (random.nextDouble() - 0.5D) * 0.08D);
                    if (stTicks % 4 == 0) {
                        level().addParticle(ParticleTypes.LAVA, mouth.x, mouth.y, mouth.z, 0.0D, 0.02D, 0.0D);
                    }
                }
            } else if (clState == STATE_FEATHER_BARRAGE && stTicks >= 20 && stTicks <= 31 && stTicks % 2 == 0) {
                if (clientMouthOffset != null) {
                    Vec3 mouth = position().add(clientMouthOffset);
                    Vec3 dir = clientMouthDir != null ? clientMouthDir : Vec3.directionFromRotation(0.0F, yBodyRot);
                    level().addParticle(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z,
                            dir.x * 0.20D + (random.nextDouble() - 0.5D) * 0.08D,
                            dir.y * 0.20D + 0.02D,
                            dir.z * 0.20D + (random.nextDouble() - 0.5D) * 0.08D);
                }
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        entityData.set(DATA_SMOOTH_YAW, yBodyRot);
        int st = getAnimState();
        int ticks = getStateTicks() + 1;
        entityData.set(DATA_STATE_TICKS, ticks);

        if (st == STATE_SUBDUED) {
            getNavigation().stop();
            setNoGravity(false);
            setDeltaMovement(0.0D, onGround() ? 0.0D : -0.35D, 0.0D);
            if (getHealth() < 1.0F) setHealth(1.0F);
            BossReturnHomeHelper.clearBossBar(bossEvent);
            subduedTicks++;
            if (subduedTicks >= SUBDUED_DESPAWN_TICKS) {
                sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 0.9F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.4D, getZ(), 24, 1.4D, 0.8D, 1.4D, 0.05D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4D, getZ(), 18, 1.3D, 0.8D, 1.3D, 0.05D);
                discard();
                return;
            }
            return;
        }
        if (st == STATE_DEATH_COLLAPSE) {
            BossReturnHomeHelper.clearBossBar(bossEvent);
            setNoGravity(false);
            setDeltaMovement(0.0D, onGround() ? 0.0D : -0.35D, 0.0D);
            deathAnimTicks++;
            if (deathAnimTicks >= 48) {
                if (!blossomSpawned && (lastDeathCause == null || !lastDeathCause.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
                    blossomSpawned = true;
                    TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR,
                            homePos != null ? homePos : position(), getYRot());
                }
                bossEvent.removeAllPlayers();
                setHealth(0.0F);
                super.die(lastDeathCause != null ? lastDeathCause : damageSources().generic());
                discard();
            }
            return;
        }

        if (isGoldenFlameActive() && StavesElementBridge.isAvailable()) {
            if (!shieldCap.isActive()) {
                shieldCap.activate(this, "PYRO", STAVES_PYRO_SHIELD_UNITS, MAX_PYRO_SHIELD, true, 0.15F,
                        TeyvatBossesConfig.get().minShieldBreakSeconds);
                shieldCap.restoreProgress(this, getPyroShieldProgress());
            }
            if (shieldCap.syncFromStavesAndCheckBreak(this)) {
                triggerCrashStun();
            } else {
                entityData.set(DATA_PYRO_SHIELD, shieldCap.getProgress() * MAX_PYRO_SHIELD);
            }
        }
        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        bossEvent.setColor(isGoldenFlameActive() ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.RED);
        bossEvent.setVisible(st != STATE_DORMANT && st != STATE_SUBDUED);
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);

        LivingEntity target = findCombatTarget(sl);
        setTarget(target);
        entityData.set(DATA_HAS_TARGET, target != null);
        entityData.set(DATA_COMBAT_TARGET_ID, target != null ? target.getId() : -1);

        if (st == STATE_DORMANT) {
            getNavigation().stop();
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            tickDormant(sl, target);
            return;
        }
        if (st == STATE_WAKE_UP) {
            tickWakeUp(sl, target, ticks);
            return;
        }

        if (st != STATE_CRASH_STUN && st != STATE_RETURN_FLIGHT) {
            tickAntiTrapBlockBreak(sl, st == STATE_CHARGE_DRILL);
        }

        if (attackCooldown > 0) attackCooldown--;
        if (breathCooldown > 0) breathCooldown--;
        if (novaCooldown > 0) novaCooldown--;

        // Safety guard: never allow Golden Flame Pyro Shield to stay active during ground states
        if (isGoldenFlameActive() && !isAirborneState() && st != STATE_CRASH_STUN
                && (st == STATE_IDLE_GROUND || st == STATE_WALK)) {
            if (target != null && aerialTimer < 860) {
                setState(STATE_TAKEOFF_ROAR);
                playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.8F, 1.00F);
                return;
            } else {
                clearGoldenFlameShield();
            }
        }

        // Abort airborne combat and return cleanly if target dies or leaves range
        if (target != null) {
            if (isAirborneState()) {
                idleOutOfCombatTicks = 0;
            }
        } else if (isAirborneState() && st != STATE_RETURN_FLIGHT) {
            idleOutOfCombatTicks++;
            if (idleOutOfCombatTicks >= 25) {
                clearGoldenFlameShield();
                aerialTimer = 0;
                featherDestroyedThisCycle = false;
                entityData.set(DATA_FEATHER_BROKEN, false);
                idleOutOfCombatTicks = 0;
                setState(STATE_RETURN_FLIGHT);
                playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.5F, 0.94F);
                return;
            }
        }

        // Trigger Golden Flame Aerial Phase at 75% and 35% HP (only when engaged with a target)
        float hpPct = getHealth() / getMaxHealth();
        if (target != null && !isAirborneState() && st != STATE_CRASH_STUN && (st == STATE_IDLE_GROUND || st == STATE_WALK)) {
            if ((aerialPhaseCount == 0 && hpPct <= 0.75F) || (aerialPhaseCount == 1 && hpPct <= 0.35F)) {
                aerialPhaseCount++;
                aerialTimer = 0;
                aerialCycleStep = 0;
                lastAerialAttack = -1;
                featherDestroyedThisCycle = false;
                entityData.set(DATA_FEATHER_BROKEN, false);
                activateGoldenFlameShield();
                setState(STATE_TAKEOFF_ROAR);
                playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.9F, 0.96F);
                return;
            }
        }

        switch (st) {
            case STATE_IDLE_GROUND, STATE_WALK -> tickGroundLocomotion(sl, target);
            case STATE_WING_SWIPE -> tickWingSwipe(sl, target, ticks);
            case STATE_SHOCKWAVE_SLAM -> tickShockwaveSlam(sl, ticks);
            case STATE_PYRO_RING_NOVA -> tickPyroRingNova(sl, ticks);
            case STATE_CHARGE_DRILL -> tickChargeDrill(sl, target, ticks);
            case STATE_BREATH_SWEEP -> tickBreathSweep(sl, target, ticks);
            case STATE_FIREBALL_BURST -> tickFireballBurst(sl, target, ticks);
            case STATE_TAKEOFF_ROAR -> tickTakeoffRoar(sl, target, ticks);
            case STATE_GOLDEN_FLAME_HOVER -> tickGoldenFlameHover(sl, target, ticks);
            case STATE_FEATHER_BARRAGE -> tickFeatherBarrage(sl, target, ticks);
            case STATE_AERIAL_METEOR_BARRAGE -> tickAerialMeteorBarrage(sl, target, ticks);
            case STATE_AERIAL_SWOOP_BREATH -> tickAerialSwoopBreath(sl, target, ticks);
            case STATE_DIVE_BOMB -> tickDiveBomb(sl, target, ticks);
            case STATE_RETURN_FLIGHT -> tickReturnFlight(sl, target, ticks);
            case STATE_CRASH_STUN -> {
                setDeltaMovement(0.0D, onGround() ? 0.0D : -0.35D, 0.0D);
                if (ticks >= 120) {
                    setState(STATE_IDLE_GROUND);
                    attackCooldown = 25;
                }
            }
            default -> setState(STATE_IDLE_GROUND);
        }
        updateFlightAttitude(getAnimState());
    }

    private void updateFlightAttitude(int st) {
        float curBank = entityData.get(DATA_FLIGHT_BANK);
        float curPitch = entityData.get(DATA_FLIGHT_PITCH);
        if (isAirborneState()) {
            Vec3 flatFwd = Vec3.directionFromRotation(0.0F, yBodyRot);
            Vec3 right = new Vec3(-flatFwd.z, 0.0D, flatFwd.x);
            double rightSpeed = flightVel.dot(right);
            boolean suppressPitch = (st == STATE_DIVE_BOMB || st == STATE_TAKEOFF_ROAR);
            float maxBank = (st == STATE_AERIAL_SWOOP_BREATH) ? 14.0F : 20.0F;
            float maxPitch = (st == STATE_AERIAL_SWOOP_BREATH) ? 12.0F : 18.0F;
            float bankTarget = Mth.clamp((float) (-rightSpeed * 28.0D) - yawAngularVel * 2.2F, -maxBank, maxBank);
            float pitchTarget = suppressPitch ? 0.0F : Mth.clamp((float) (-flightVel.y * 30.0D), -maxPitch, maxPitch);
            entityData.set(DATA_FLIGHT_BANK, Mth.lerp(0.18F, curBank, bankTarget));
            entityData.set(DATA_FLIGHT_PITCH, Mth.lerp(0.16F, curPitch, pitchTarget));
        } else {
            float nextBank = Mth.lerp(0.24F, curBank, 0.0F);
            float nextPitch = Mth.lerp(0.24F, curPitch, 0.0F);
            entityData.set(DATA_FLIGHT_BANK, Math.abs(nextBank) < 0.05F ? 0.0F : nextBank);
            entityData.set(DATA_FLIGHT_PITCH, Math.abs(nextPitch) < 0.05F ? 0.0F : nextPitch);
        }
    }

    private void steerFlightVelocity(Vec3 desiredVel, double accelRate, double maxDeltaPerTick) {
        Vec3 diff = desiredVel.subtract(flightVel);
        Vec3 step = diff.scale(accelRate);
        double stepLen = step.length();
        if (stepLen > maxDeltaPerTick && stepLen > 1e-6D) {
            step = step.scale(maxDeltaPerTick / stepLen);
        }
        flightVel = flightVel.add(step);
        double maxSpd = 1.75D;
        if (flightVel.lengthSqr() > maxSpd * maxSpd) {
            flightVel = flightVel.normalize().scale(maxSpd);
        }
        setDeltaMovement(flightVel);
    }

    private Vec3 computeAerialStandoffPos(@Nullable LivingEntity target, double desiredDist,
                                          double minAboveHome, double altAboveTarget,
                                          int orbitSign, double leadAngleRad) {
        Vec3 center = homePos != null ? homePos : position();
        Vec3 anchor = target != null ? target.position() : center;
        double rx = getX() - anchor.x;
        double rz = getZ() - anchor.z;
        if (rx * rx + rz * rz < 0.25D) {
            Vec3 back = Vec3.directionFromRotation(0.0F, getYRot() + 180.0F);
            rx = back.x * desiredDist;
            rz = back.z * desiredDist;
        }
        double curAngle = Math.atan2(rz, rx);
        double targetAngle = curAngle + orbitSign * leadAngleRad;
        double tx = anchor.x + Math.cos(targetAngle) * desiredDist;
        double tz = anchor.z + Math.sin(targetAngle) * desiredDist;

        final double maxArenaR = 20.0D;
        double hx = tx - center.x;
        double hz = tz - center.z;
        double hd = Math.hypot(hx, hz);
        if (hd > maxArenaR) {
            tx = center.x + (hx / hd) * maxArenaR;
            tz = center.z + (hz / hd) * maxArenaR;
            double distToTarget = Math.hypot(tx - anchor.x, tz - anchor.z);
            if (target != null && distToTarget < 7.5D) {
                double ax = center.x - anchor.x;
                double az = center.z - anchor.z;
                double al = Math.hypot(ax, az);
                if (al > 1e-3D) {
                    Vec3 perp = new Vec3(-az / al * orbitSign, 0.0D, ax / al * orbitSign);
                    Vec3 biased = new Vec3(tx, 0.0D, tz).add(perp.scale(4.5D)).add(ax / al * 3.0D, 0.0D, az / al * 3.0D);
                    double bhx = biased.x - center.x;
                    double bhz = biased.z - center.z;
                    double bhd = Math.hypot(bhx, bhz);
                    if (bhd > maxArenaR) {
                        tx = center.x + (bhx / bhd) * maxArenaR;
                        tz = center.z + (bhz / bhd) * maxArenaR;
                    } else {
                        tx = biased.x;
                        tz = biased.z;
                    }
                }
            }
        }
        double targetY = Mth.clamp(Math.max(center.y + minAboveHome, anchor.y + altAboveTarget),
                center.y + 4.5D, center.y + 13.5D);
        return new Vec3(tx, targetY, tz);
    }

    private int chooseContinuousOrbitSign(LivingEntity target) {
        double rx = getX() - target.getX();
        double rz = getZ() - target.getZ();
        double cross = rx * flightVel.z - rz * flightVel.x;
        if (Math.abs(cross) > 0.35D) {
            return cross > 0.0D ? 1 : -1;
        }
        return aerialOrbitDir;
    }

    private boolean isValidCombatTarget(@Nullable LivingEntity le) {
        if (le == null || !le.isAlive() || le == this || le instanceof GoldflameQucusaurEntity
                || DeviceEnergyHelper.isIncapacitatedNonThreat(le)) {
            return false;
        }
        if (le instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        return le.distanceToSqr(this) <= 42.0D * 42.0D;
    }

    @Nullable
    private LivingEntity resolveAttacker(DamageSource source) {
        return BossPhysicsHelper.resolveCombatAttacker(source, this::isValidCombatTarget);
    }

    @Nullable
    private LivingEntity findCombatTarget(ServerLevel sl) {
        Player nearestPlayer = sl.getNearestPlayer(getX(), getY(), getZ(), 42.0D,
                e -> e instanceof Player p && !p.isCreative() && !p.isSpectator() && p.isAlive());
        if (nearestPlayer != null) return nearestPlayer;

        LivingEntity cur = getTarget();
        if (isValidCombatTarget(cur)) return cur;

        LivingEntity lastAttacker = getLastHurtByMob();
        if (isValidCombatTarget(lastAttacker)) return lastAttacker;

        List<Mob> aggroMobs = sl.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(40.0D),
                m -> isValidCombatTarget(m) && m.getTarget() == this);
        Mob closestMob = null;
        double bestMobDist = 42.0D * 42.0D;
        for (Mob m : aggroMobs) {
            double d = m.distanceToSqr(this);
            if (d < bestMobDist) {
                bestMobDist = d;
                closestMob = m;
            }
        }
        return closestMob;
    }

    private void triggerWakeUp(ServerLevel sl) {
        if (getAnimState() != STATE_DORMANT) return;
        idleOutOfCombatTicks = 0;
        setState(STATE_WAKE_UP);
        bossEvent.setVisible(true);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.2F, 0.85F);
    }

    private void tickDormant(ServerLevel sl, LivingEntity target) {
        setDeltaMovement(0.0D, onGround() ? 0.0D : -0.35D, 0.0D);
        bossEvent.setVisible(false);
        if (target != null && distanceToSqr(target) <= 16.0D * 16.0D) {
            triggerWakeUp(sl);
        }
    }

    private void tickWakeUp(ServerLevel sl, LivingEntity target, int ticks) {
        setDeltaMovement(0.0D, onGround() ? 0.0D : -0.35D, 0.0D);
        if (target != null && ticks >= 10) {
            faceTarget(target.position(), 6.0F);
        }
        if (ticks == 20) { // 1.0s roar peak
            playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.85F, 0.94F);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4D, getZ(), 28, 2.2D, 0.8D, 2.2D, 0.10D);
            BossClientBridge.triggerCameraShake(position(), 0.55F, 26.0D);
        }
        if (ticks >= 36) { // 1.8s clip duration
            setState(STATE_IDLE_GROUND);
            attackCooldown = 18;
        }
    }

    /**
     * Smooth aerial return-home flight: ascends above terrain, glides directly over {@code homePos},
     * and lands cleanly on the arena pedestal without digging through hills or getting stuck below grade.
     */
    private void tickReturnFlight(ServerLevel sl, LivingEntity target, int ticks) {
        if (homePos == null) {
            setState(STATE_IDLE_GROUND);
            return;
        }
        // Re-engage if a player walks back into close combat range
        if (target != null && distanceToSqr(target) <= 24.0D * 24.0D) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 16;
            return;
        }

        // Heal gently while flying back out of combat
        if (ticks % 20 == 0 && getHealth() < getMaxHealth()) {
            heal(getMaxHealth() * 0.05F);
        }

        double dx = homePos.x - getX();
        double dz = homePos.z - getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        if (horizDist > 2.5D) {
            // Fly over any hill/wall: cruise at least 6 blocks above homePos (or climb if below it)
            double cruiseY = Math.max(homePos.y + 6.5D, getY() < homePos.y + 3.0D ? homePos.y + 6.5D : getY());
            double dy = cruiseY - getY();
            double vx = (dx / horizDist) * 0.58D;
            double vz = (dz / horizDist) * 0.58D;
            double vy = Mth.clamp(dy * 0.18D, -0.35D, 0.52D);
            steerFlightVelocity(new Vec3(vx, vy, vz), 0.13D, 0.060D);
            faceTarget(homePos, 10.0F);
        } else {
            // Directly above homePos -> descend smoothly to land on the pedestal
            double dy = homePos.y - getY();
            if (Math.abs(dy) <= 1.2D || onGround()) {
                flightVel = Vec3.ZERO;
                setDeltaMovement(0.0D, 0.0D, 0.0D);
                setState(STATE_IDLE_GROUND);
                return;
            }
            steerFlightVelocity(new Vec3(dx * 0.24D, Mth.clamp(dy * 0.20D, -0.38D, 0.30D), dz * 0.24D), 0.18D, 0.070D);
        }

        if (ticks % 18 == 0) {
            playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.15F, 1.06F);
        }

        // Safety fallback if somehow trapped under a solid ceiling for > 11 seconds
        if (ticks >= 220) {
            teleportTo(homePos.x, homePos.y + 0.5D, homePos.z);
            setDeltaMovement(0.0D, 0.0D, 0.0D);
            setState(STATE_IDLE_GROUND);
        }
    }

    private void tickGroundLocomotion(ServerLevel sl, LivingEntity target) {
        if (target == null) {
            if (homePos != null && position().distanceToSqr(homePos) > 16.0D) {
                getNavigation().stop();
                stuckTicks = 0;
                setState(STATE_RETURN_FLIGHT);
                playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.55F, 1.04F);
            } else {
                getNavigation().stop();
                setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
                if (getAnimState() != STATE_IDLE_GROUND) setState(STATE_IDLE_GROUND);
                idleOutOfCombatTicks++;
                if (idleOutOfCombatTicks % 20 == 0 && getHealth() < getMaxHealth()) {
                    heal(getMaxHealth() * 0.05F);
                }
                if (idleOutOfCombatTicks >= 160) {
                    idleOutOfCombatTicks = 0;
                    aerialPhaseCount = 0;
                    clearGoldenFlameShield();
                    setState(STATE_DORMANT);
                    bossEvent.setVisible(false);
                }
            }
            return;
        }
        idleOutOfCombatTicks = 0;

        faceTarget(target.position(), 8.0F);
        double dist = distanceTo(target);
        if (attackCooldown <= 0) {
            double dyAbove = target.getY() - getY();
            if (dyAbove >= 3.5D) {
                // Anti-pillar-cheese: use dedicated animated fireball burst state or dive bomb
                if (random.nextFloat() < 0.50F) {
                    lastGroundAttack = STATE_FIREBALL_BURST;
                    setState(STATE_FIREBALL_BURST);
                } else {
                    setSyncedDiveTarget(target.position());
                    setState(STATE_DIVE_BOMB);
                    playSfx(sl, getX(), getY() + 1.8D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.65F, 0.96F);
                }
                return;
            }
            attackDir = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            int chosen;
            if (dist < 7.5D) {
                int[] pool = (novaCooldown <= 0)
                        ? new int[]{STATE_WING_SWIPE, STATE_SHOCKWAVE_SLAM, STATE_PYRO_RING_NOVA}
                        : new int[]{STATE_WING_SWIPE, STATE_SHOCKWAVE_SLAM};
                chosen = pickNonRepeatGroundAttack(pool);
            } else if (dist < 16.0D) {
                if (breathCooldown <= 0 && novaCooldown <= 0) {
                    chosen = pickNonRepeatGroundAttack(new int[]{STATE_BREATH_SWEEP, STATE_CHARGE_DRILL, STATE_PYRO_RING_NOVA, STATE_FIREBALL_BURST});
                } else if (breathCooldown <= 0) {
                    chosen = pickNonRepeatGroundAttack(new int[]{STATE_BREATH_SWEEP, STATE_CHARGE_DRILL, STATE_FIREBALL_BURST});
                } else if (novaCooldown <= 0) {
                    chosen = pickNonRepeatGroundAttack(new int[]{STATE_CHARGE_DRILL, STATE_PYRO_RING_NOVA, STATE_FIREBALL_BURST});
                } else {
                    chosen = pickNonRepeatGroundAttack(new int[]{STATE_CHARGE_DRILL, STATE_FIREBALL_BURST, STATE_WING_SWIPE});
                }
            } else {
                chosen = pickNonRepeatGroundAttack(new int[]{STATE_FIREBALL_BURST, STATE_CHARGE_DRILL});
            }
            lastGroundAttack = chosen;
            if (chosen == STATE_BREATH_SWEEP) {
                breathCooldown = 180; // 9s dedicated cooldown
            } else if (chosen == STATE_PYRO_RING_NOVA) {
                novaCooldown = 180;   // 9s dedicated cooldown
            }
            setState(chosen);
            return;
        }

        if (dist > 5.5D) {
            moveToward(target.position(), 0.30D);
            if (getAnimState() != STATE_WALK) setState(STATE_WALK);
        } else {
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            if (getAnimState() != STATE_IDLE_GROUND) setState(STATE_IDLE_GROUND);
        }
    }

    private int pickNonRepeatGroundAttack(int[] pool) {
        int[] filtered = new int[pool.length];
        int count = 0;
        for (int cand : pool) {
            if (cand != lastGroundAttack) {
                filtered[count++] = cand;
            }
        }
        return count > 0 ? filtered[random.nextInt(count)] : pool[random.nextInt(pool.length)];
    }

    private void tickWingSwipe(ServerLevel sl, LivingEntity target, int ticks) {
        // Extended +0.75s (+15 tick) anticipation windup for deliberate, readable 3-hit combo:
        // Hit 1: tick 30 (1.50s), Hit 2: tick 53 (2.65s), Hit 3 Cyclone Dash: ticks 75..86 (3.75..4.30s)
        if (target != null && (ticks <= 16 || (ticks >= 31 && ticks <= 36) || (ticks >= 54 && ticks <= 60))) {
            faceTarget(target.position(), 14.0F);
            Vec3 to = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.lengthSqr() > 1e-4D) {
                attackDir = to.normalize();
            }
        }
        if (ticks == 17 || ticks == 37 || ticks == 61) {
            lockTelegraphHere(getYRot());
        }
        if (ticks == 22 || ticks == 45) {
            sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 0.9F, 1.15F);
        }
        if (ticks == 30 || ticks == 53) {
            dealConePyroDamage(sl, 7.6D, 110.0F, 11.5F);
            playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 1.10F);
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, 0.72F);
            Vec3 fwd = Vec3.directionFromRotation(0.0F, getSyncedTelegraphYaw());
            sl.sendParticles(ParticleTypes.FLAME, getX() + fwd.x * 4.2D, getY() + 1.2D, getZ() + fwd.z * 4.2D, 28, 2.4D, 0.6D, 2.4D, 0.14D);
            BossClientBridge.triggerCameraShake(position(), 0.36F, 22.0D);
        } else if (ticks >= 75 && ticks <= 86) {
            double dashSpeed = (target != null && distanceToSqr(target) < 12.25D) ? 0.45D : 0.82D;
            setDeltaMovement(attackDir.x * dashSpeed, ticks < 81 ? 0.12D : -0.15D, attackDir.z * dashSpeed);
            if (ticks == 78 || ticks == 84) {
                dealRadialPyroDamage(sl, position(), 6.8D, 14.0F, 1.35D);
                sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.25F, 0.85F);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.2D, getZ(), 34, 2.4D, 0.6D, 2.4D, 0.15D);
                if (ticks == 78) {
                    BossClientBridge.triggerCameraShake(position(), 0.62F, 26.0D);
                }
            }
        } else {
            setDeltaMovement(getDeltaMovement().scale(0.75D));
        }
        if (ticks >= 92) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 36;
        }
    }

    private void tickFireballBurst(ServerLevel sl, LivingEntity target, int ticks) {
        setDeltaMovement(getDeltaMovement().scale(0.70D));
        if (target != null && ticks <= 11) {
            faceTarget(target.position(), 12.0F);
        }
        if (ticks == 4) {
            sl.playSound(null, getX(), getY() + 3.2D, getZ(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.15F, 1.05F);
        }
        if (ticks == 11 && target != null) {
            Vec3 mouth = getRotatedMouthSpawnPos(target, 1.45D, 4.55D, 3.10D, false);
            Vec3 aim = target.position().add(0.0D, 0.9D, 0.0D).subtract(mouth).normalize();
            float fbDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, 11.5F);
            for (int i = -1; i <= 1; i++) {
                Vec3 spreadDir = aim.yRot((float) Math.toRadians(i * 10.0D));
                GoldflameFireballEntity.spawn(sl, this, mouth, spreadDir, 1.58F, fbDmg, 2.3F, false);
            }
            sl.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 22, 0.35D, 0.35D, 0.35D, 0.09D);
            sl.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.80F);
        }
        if (ticks >= 22) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 34;
        }
    }

    private void tickShockwaveSlam(ServerLevel sl, int ticks) {
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        if (ticks == 18) {
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.15F, 0.85F);
        }
        if (ticks == 31) { // 1.55s impact (+0.75s windup)
            dealRadialPyroDamage(sl, position(), 9.0D, 15.0F, 1.35D);
            StavesElementBridge.applyPyroEnvironment(sl, position(), 5.0D);
            playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_flame_dive_impact", SoundEvents.GENERIC_EXPLODE, 1.8F, 0.96F);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5D, getZ(), 64, 4.2D, 0.5D, 4.2D, 0.20D);
            sl.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.8D, getZ(), 24, 3.6D, 0.6D, 3.6D, 0.12D);
            BossClientBridge.triggerCameraShake(position(), 0.75F, 28.0D);
        }
        if (ticks >= 46) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 36;
        }
    }

    private void tickPyroRingNova(ServerLevel sl, int ticks) {
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        if (ticks == 16) {
            playSfx(sl, getX(), getY() + 2.0D, getZ(), "sfx.goldflame_vortex_charge", SoundEvents.ENDER_DRAGON_GROWL, 1.55F, 1.06F);
        }
        if (ticks == 31 || ticks == 41 || ticks == 51) {
            int wave = (ticks - 31) / 10;
            double rMin = wave == 0 ? 0.0D : (wave == 1 ? 4.2D : 8.4D);
            double rMax = wave == 0 ? 4.8D : (wave == 1 ? 9.0D : 13.2D);
            float waveDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, 12.0F + wave * 1.5F);
            AABB box = new AABB(getX() - rMax, getY() - 2.0D, getZ() - rMax, getX() + rMax, getY() + 4.0D, getZ() + rMax);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le != this && le.isAlive())) {
                double dx = e.getX() - getX();
                double dz = e.getZ() - getZ();
                double dSq = dx * dx + dz * dz;
                if (dSq >= rMin * rMin && dSq <= rMax * rMax && Math.abs(e.getY() - getY()) <= 3.0D) {
                    StavesElementBridge.dealElementalDamage(e, this, "PYRO", waveDmg, 1.0F, false, 0.25F);
                    e.setSecondsOnFire(4);
                    double len = Math.max(0.1D, Math.sqrt(dSq));
                    e.push((dx / len) * 1.1D, 0.45D, (dz / len) * 1.1D);
                }
            }
            int ringPts = 28 + wave * 12;
            double midR = (rMin + rMax) * 0.5D;
            for (int i = 0; i < ringPts; i++) {
                double a = (Math.PI * 2.0D * i) / ringPts;
                double px = getX() + Math.cos(a) * midR;
                double pz = getZ() + Math.sin(a) * midR;
                sl.sendParticles(ParticleTypes.FLAME, px, getY() + 0.35D, pz, 3, 0.3D, 0.8D, 0.3D, 0.08D);
                if (i % 3 == 0) {
                    sl.sendParticles(ParticleTypes.LAVA, px, getY() + 0.45D, pz, 1, 0.2D, 0.4D, 0.2D, 0.05D);
                }
            }
            StavesElementBridge.applyPyroEnvironment(sl, position(), 4.5D + wave * 1.5D);
            playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_flame_dive_impact", SoundEvents.GENERIC_EXPLODE, 1.65F, 1.02F - wave * 0.10F);
            BossClientBridge.triggerCameraShake(position(), 0.55F + wave * 0.12F, 26.0D);
        }
        if (ticks >= 62) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 40;
        }
    }

    private void tickChargeDrill(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks <= 18 && target != null) {
            // Aim at the player during extended windup, then lock the lane 0.45s before launching
            Vec3 to = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.lengthSqr() > 1e-4D) {
                attackDir = to.normalize();
                float yaw = (float) (Mth.atan2(attackDir.z, attackDir.x) * (180.0D / Math.PI)) - 90.0F;
                faceTarget(target.position(), 18.0F);
                lockTelegraphHere(yaw);
            }
        }
        if (ticks == 24) {
            playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_vortex_charge", SoundEvents.FIRECHARGE_USE, 1.7F, 0.94F);
        }
        if (ticks >= 27 && ticks <= 43) {
            double vy = getDeltaMovement().y;
            if (target != null) {
                double dy = target.getY() - getY();
                if (dy > 1.0D) {
                    vy = Mth.clamp(dy * 0.14D, 0.08D, 0.36D);
                } else if (!onGround()) {
                    vy = Math.max(-0.25D, vy - 0.04D);
                }
            }
            setDeltaMovement(attackDir.x * 1.18D, vy, attackDir.z * 1.18D);
            if (ticks % 4 == 0) {
                dealRadialPyroDamage(sl, position(), 4.2D, 12.0F, 0.9D);
                StavesElementBridge.applyPyroEnvironment(sl, position(), 2.8D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4D, getZ(), 22, 1.4D, 0.9D, 1.4D, 0.12D);
            }
        } else {
            setDeltaMovement(getDeltaMovement().scale(0.7D));
        }
        if (ticks >= 49) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 38;
        }
    }

    private void tickBreathSweep(ServerLevel sl, LivingEntity target, int ticks) {
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        Vec3 fwdFlat = Vec3.directionFromRotation(0.0F, getYRot());
        Vec3 mouthOrigin = position().add(fwdFlat.x * 3.6D, 3.15D, fwdFlat.z * 3.6D);
        if (target != null) {
            // Continuously track target yaw & vertical elevation so breath aims at the player, not a fixed ground angle
            faceTarget(target.position(), ticks < 32 ? 14.0F : 7.5F);
            if (ticks <= 24) {
                lockTelegraphHere(getYRot());
            }
            Vec3 aimPoint = target.getEyePosition().subtract(0.0D, 0.35D, 0.0D);
            Vec3 toTarget = aimPoint.subtract(mouthOrigin);
            double horiz = Math.max(0.75D, Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z));
            float desiredPitch = Mth.clamp((float) (-Math.toDegrees(Math.atan2(toTarget.y, horiz))), -35.0F, 35.0F);
            float nextPitch = Mth.lerp(0.35F, getSyncedBreathPitch(), desiredPitch);
            entityData.set(DATA_BREATH_PITCH, nextPitch);
        }
        if (ticks == 22) {
            sl.playSound(null, getX(), getY() + 3.4D, getZ(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.35F, 0.72F);
        }
        if (ticks == 32) {
            sl.playSound(null, getX(), getY() + 3.4D, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.35F, 1.15F);
        }
        if (ticks >= 32 && ticks <= 59 && (ticks - 32) % 8 == 0) {
            float progress = Mth.clamp((ticks - 32) / 27.0F, 0.0F, 1.0F);
            float sweepYaw = getYRot() + Mth.lerp(progress, -16.0F, 16.0F);
            float pitch = getSyncedBreathPitch();
            Vec3 dir = Vec3.directionFromRotation(pitch, sweepYaw).normalize();
            dealBreathStreamDamage(sl, mouthOrigin, dir, 1.5D, 16.0D, 2.0D, 2.2D, 7.5F + progress * 3.5F, -Double.MAX_VALUE);
            StavesElementBridge.applyPyroEnvironment(sl, mouthOrigin.add(dir.scale(5.5D)), 2.0D);
            StavesElementBridge.applyPyroEnvironment(sl, mouthOrigin.add(dir.scale(11.5D)), 2.0D);
            net.minecraft.world.phys.BlockHitResult hit = sl.clip(new net.minecraft.world.level.ClipContext(
                    mouthOrigin, mouthOrigin.add(dir.scale(16.0D)),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.ANY, this));
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                StavesElementBridge.applyPyroEnvironment(sl, hit.getLocation(), 2.2D);
            }
        }
        if (ticks >= 72) {
            setState(STATE_IDLE_GROUND);
            attackCooldown = 42;
        }
    }

    private void tickTakeoffRoar(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks < 10) {
            flightVel = Vec3.ZERO;
            setDeltaMovement(0.0D, onGround() ? 0.0D : getDeltaMovement().y, 0.0D);
            if (target != null) faceTarget(target.position(), 7.0F);
        } else if (ticks <= 28) {
            double outX = 0.0D;
            double outZ = 0.0D;
            if (target != null && distanceTo(target) < 8.5D) {
                Vec3 away = position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
                if (away.lengthSqr() > 1e-4D) {
                    away = away.normalize().scale(0.24D);
                    outX = away.x;
                    outZ = away.z;
                }
            }
            steerFlightVelocity(new Vec3(outX, 0.48D, outZ), 0.24D, 0.11D);
            if (target != null) faceTarget(target.position(), 7.0F);
        } else {
            steerFlightVelocity(new Vec3(flightVel.x * 0.88D, 0.08D, flightVel.z * 0.88D), 0.16D, 0.065D);
            if (target != null) faceTarget(target.position(), 7.0F);
        }
        if (ticks == 10) {
            playSfx(sl, getX(), getY() + 2.0D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.8F, 0.86F);
            sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.45F, 0.78F);
        }
        if (ticks == 16 && target != null) {
            dealRadialPyroDamage(sl, position(), 6.5D, 10.0F, 1.2D);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5D, getZ(), 44, 2.8D, 0.7D, 2.8D, 0.16D);
            sl.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.8D, getZ(), 12, 2.0D, 0.5D, 2.0D, 0.10D);
            playSfx(sl, getX(), getY() + 2.5D, getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.9F, 1.06F);
            BossClientBridge.triggerCameraShake(position(), 0.55F, 28.0D);
        }
        if (ticks >= 33) {
            setState(STATE_GOLDEN_FLAME_HOVER);
        }
    }

    private void tickGoldenFlameHover(ServerLevel sl, LivingEntity target, int ticks) {
        aerialTimer++;
        Vec3 center = homePos != null ? homePos : position();
        Vec3 vantage = computeAerialStandoffPos(target, 11.5D, 8.2D, 7.2D, aerialOrbitDir, 0.48D);
        Vec3 toVantage = vantage.subtract(position());
        double hLen = Math.hypot(toVantage.x, toVantage.z);
        double hSpd = Math.min(0.48D, hLen * 0.14D);
        double vx = hLen > 1e-4D ? (toVantage.x / hLen) * hSpd : 0.0D;
        double vz = hLen > 1e-4D ? (toVantage.z / hLen) * hSpd : 0.0D;
        double vy = Mth.clamp(toVantage.y * 0.14D, -0.32D, 0.34D);
        steerFlightVelocity(new Vec3(vx, vy, vz), 0.12D, 0.055D);
        if (target != null) {
            faceTarget(target.position(), 8.0F);
        }
        if (target == null) {
            return;
        }
        if (aerialTimer >= 960 || !isGoldenFlameActive()) {
            // End Golden Flame phase cleanly with a final dive
            clearGoldenFlameShield();
            setSyncedDiveTarget(target != null ? target.position() : center);
            setState(STATE_DIVE_BOMB);
            return;
        }
        if (ticks >= 32) {
            int nextAerial;
            if (aerialCycleStep == 0) {
                // Always open aerial phase with Feather Barrage so players can break the Flamewind Feather
                nextAerial = STATE_FEATHER_BARRAGE;
            } else {
                int[] aerialPool = new int[]{
                        STATE_AERIAL_METEOR_BARRAGE,
                        STATE_AERIAL_SWOOP_BREATH,
                        STATE_DIVE_BOMB,
                        STATE_FEATHER_BARRAGE
                };
                int[] alt = new int[aerialPool.length];
                int count = 0;
                for (int cand : aerialPool) {
                    if (cand != lastAerialAttack) {
                        alt[count++] = cand;
                    }
                }
                nextAerial = count > 0 ? alt[random.nextInt(count)] : STATE_AERIAL_METEOR_BARRAGE;
            }
            aerialCycleStep++;
            lastAerialAttack = nextAerial;
            if (nextAerial != STATE_AERIAL_SWOOP_BREATH && random.nextFloat() < 0.35F) {
                aerialOrbitDir = -aerialOrbitDir;
            }
            if (nextAerial == STATE_DIVE_BOMB) {
                Vec3 divePos = target != null ? target.position() : center;
                List<FlamewindFeatherEntity> feathers = sl.getEntitiesOfClass(
                        FlamewindFeatherEntity.class,
                        getBoundingBox().inflate(32.0D),
                        Entity::isAlive
                );
                if (!feathers.isEmpty()) {
                    divePos = feathers.get(0).position();
                }
                setSyncedDiveTarget(divePos);
            } else if (nextAerial == STATE_AERIAL_SWOOP_BREATH && target != null) {
                swoopOrbitDir = chooseContinuousOrbitSign(target);
                Vec3 horiz = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                swoopDir = horiz.lengthSqr() > 1e-4D ? horiz.normalize() : Vec3.directionFromRotation(0.0F, getYRot());
            }
            setState(nextAerial);
        }
    }

    private void tickFeatherBarrage(ServerLevel sl, LivingEntity target, int ticks) {
        Vec3 vantage = computeAerialStandoffPos(target, 11.5D, 8.4D, 7.4D, aerialOrbitDir, 0.18D);
        Vec3 toVantage = vantage.subtract(position());
        double hLen = Math.hypot(toVantage.x, toVantage.z);
        double hSpd = Math.min(0.24D, hLen * 0.10D);
        double vx = hLen > 1e-4D ? (toVantage.x / hLen) * hSpd : 0.0D;
        double vz = hLen > 1e-4D ? (toVantage.z / hLen) * hSpd : 0.0D;
        double vy = Mth.clamp(toVantage.y * 0.12D, -0.22D, 0.24D);
        steerFlightVelocity(new Vec3(vx, vy, vz), 0.10D, 0.045D);
        if (target != null) faceTarget(target.position(), 10.0F);
        if (ticks == 8) {
            playSfx(sl, getX(), getY() + 2.8D, getZ(), "sfx.goldflame_feather_stake", SoundEvents.AMETHYST_BLOCK_CHIME, 1.55F, 0.96F);
        }
        if (ticks == 16) {
            sl.playSound(null, getX(), getY() + 2.5D, getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.25F, 1.15F);
        }
        if (ticks == 18 && target != null) {
            // First 5-way radial flame-feather volley before planting Flamewind Feather
            Vec3 mouth = getRotatedMouthSpawnPos(target, 1.15D, 6.05D, 2.95D, true);
            Vec3 aim = target.position().add(0.0D, 1.0D, 0.0D).subtract(mouth).normalize();
            float fbDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, 10.5F);
            for (int i = -2; i <= 2; i++) {
                Vec3 spread = aim.yRot((float) Math.toRadians(i * 12.0D));
                GoldflameFireballEntity.spawn(sl, this, mouth, spread, 1.42F, fbDmg, 2.0F, false);
            }
            sl.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 20, 0.45D, 0.45D, 0.45D, 0.10D);
            sl.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.45F, 1.02F);
        }
        if (ticks == 29) { // +0.75s windup (1.45s)
            if (target != null) {
                Vec3 dropPos = target.position().add((random.nextDouble() - 0.5D) * 6.0D, 0.0D, (random.nextDouble() - 0.5D) * 6.0D);
                FlamewindFeatherEntity.spawn(sl, this, dropPos);
                Vec3 mouth = getRotatedMouthSpawnPos(target, 1.15D, 6.05D, 2.95D, true);
                Vec3 aim = target.position().add(0.0D, 1.0D, 0.0D).subtract(mouth).normalize();
                float fbDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, 12.0F);
                for (int i = -2; i <= 2; i++) {
                    Vec3 spread = aim.yRot((float) Math.toRadians(i * 10.0D));
                    GoldflameFireballEntity.spawn(sl, this, mouth, spread, 1.48F, fbDmg, 2.5F, false);
                }
                sl.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 26, 0.45D, 0.45D, 0.45D, 0.10D);
                playSfx(sl, mouth.x, mouth.y, mouth.z, "sfx.goldflame_feather_stake", SoundEvents.BLAZE_SHOOT, 1.75F, 1.02F);
                BossClientBridge.triggerCameraShake(position(), 0.35F, 26.0D);
            }
        }
        if (ticks >= 46) {
            setState(isGoldenFlameActive() ? STATE_GOLDEN_FLAME_HOVER : STATE_IDLE_GROUND);
        }
    }

    private void tickAerialMeteorBarrage(ServerLevel sl, LivingEntity target, int ticks) {
        aerialTimer++;
        Vec3 vantage = computeAerialStandoffPos(target, 12.5D, 10.2D, 9.2D, aerialOrbitDir, 0.52D);
        Vec3 toVantage = vantage.subtract(position());
        double hLen = Math.hypot(toVantage.x, toVantage.z);
        double hSpd = Math.min(0.48D, hLen * 0.14D);
        double vx = hLen > 1e-4D ? (toVantage.x / hLen) * hSpd : 0.0D;
        double vz = hLen > 1e-4D ? (toVantage.z / hLen) * hSpd : 0.0D;
        double vy = Mth.clamp(toVantage.y * 0.14D, -0.28D, 0.32D);
        steerFlightVelocity(new Vec3(vx, vy, vz), 0.11D, 0.050D);
        if (target != null) faceTarget(target.position(), 12.0F);
        if (ticks == 12) {
            sl.playSound(null, getX(), getY() + 3.0D, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.45F, 1.25F);
        }
        if (ticks >= 25 && ticks <= 61 && (ticks - 25) % 9 == 0 && target != null) {
            int shotIdx = (ticks - 25) / 9;
            Vec3 mouth = getRotatedMouthSpawnPos(target, 1.10D, 5.65D, 2.85D, true);
            Vec3 lead = target.getDeltaMovement().scale(shotIdx % 2 == 1 ? 9.0D : 2.5D);
            Vec3 aimPoint = target.position().add(lead.x + (random.nextDouble() - 0.5D) * 2.2D, 0.6D, lead.z + (random.nextDouble() - 0.5D) * 2.2D);
            Vec3 dir = aimPoint.subtract(mouth).normalize();
            float meteorDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, 13.5F);
            GoldflameFireballEntity.spawn(sl, this, mouth, dir, 1.38F, meteorDmg, 3.2F, true);
            sl.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 20, 0.45D, 0.45D, 0.45D, 0.10D);
            sl.sendParticles(ParticleTypes.LAVA, mouth.x, mouth.y, mouth.z, 6, 0.3D, 0.3D, 0.3D, 0.06D);
            sl.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.72F + shotIdx * 0.05F);
        }
        if (ticks >= 72) {
            setState(isGoldenFlameActive() ? STATE_GOLDEN_FLAME_HOVER : STATE_IDLE_GROUND);
        }
    }

    private void tickAerialSwoopBreath(ServerLevel sl, LivingEntity target, int ticks) {
        aerialTimer++;
        Vec3 center = homePos != null ? homePos : position();
        if (ticks < 25) {
            // Smoothly descend onto optimal standoff firing arc around the target (never plunging onto their head)
            Vec3 vantage = computeAerialStandoffPos(target, 11.0D, 5.0D, 4.4D, swoopOrbitDir, 0.36D);
            Vec3 toVantage = vantage.subtract(position());
            double hLen = Math.hypot(toVantage.x, toVantage.z);
            double hSpd = Math.min(0.52D, hLen * 0.15D);
            double vx = hLen > 1e-4D ? (toVantage.x / hLen) * hSpd : 0.0D;
            double vz = hLen > 1e-4D ? (toVantage.z / hLen) * hSpd : 0.0D;
            double vy = Mth.clamp(toVantage.y * 0.16D, -0.38D, 0.30D);
            steerFlightVelocity(new Vec3(vx, vy, vz), 0.14D, 0.065D);
            Vec3 mouthPre = getMouthSpawnPos(2.80D, 3.06D);
            float prePitch = 28.0F;
            if (target != null) {
                faceTarget(target.position(), 8.5F);
                Vec3 toT = target.position().add(0.0D, 0.9D, 0.0D).subtract(mouthPre);
                double hDist = Math.max(0.75D, Math.sqrt(toT.x * toT.x + toT.z * toT.z));
                prePitch = Mth.clamp((float) (-Math.toDegrees(Math.atan2(toT.y, hDist))), -15.0F, 52.0F);
            }
            entityData.set(DATA_BREATH_PITCH, Mth.lerp(0.30F, getSyncedBreathPitch(), prePitch));
            if (ticks == 16) {
                sl.playSound(null, getX(), getY() + 2.5D, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.4F, 1.08F);
            }
        } else if (ticks <= 62) {
            if (target != null) {
                // Sweeping tangential orbit holding optimal 9.5..12.5m standoff distance so breath connects reliably
                Vec3 fromTarget = new Vec3(getX() - target.getX(), 0.0D, getZ() - target.getZ());
                if (fromTarget.lengthSqr() < 0.04D) {
                    fromTarget = Vec3.directionFromRotation(0.0F, getYRot() + 180.0F).multiply(1.0D, 0.0D, 1.0D);
                }
                double curDist = fromTarget.length();
                Vec3 radialOut = fromTarget.scale(1.0D / curDist);
                Vec3 tangent = new Vec3(-radialOut.z * swoopOrbitDir, 0.0D, radialOut.x * swoopOrbitDir);

                double radialSpd;
                if (curDist < 9.5D) {
                    radialSpd = Mth.clamp((10.8D - curDist) * 0.16D, 0.0D, 0.38D);
                } else if (curDist > 12.5D) {
                    radialSpd = Mth.clamp((10.8D - curDist) * 0.12D, -0.32D, 0.0D);
                } else {
                    radialSpd = (10.8D - curDist) * 0.06D;
                }
                Vec3 horizDesired = tangent.scale(0.36D).add(radialOut.scale(radialSpd));

                Vec3 fromHome = new Vec3(getX() - center.x, 0.0D, getZ() - center.z);
                if (fromHome.length() > 18.5D) {
                    horizDesired = horizDesired.add(fromHome.normalize().scale(-0.24D));
                    if (horizDesired.dot(fromHome) > 0.10D) {
                        swoopOrbitDir = -swoopOrbitDir;
                    }
                }
                double desiredY = Mth.clamp(Math.max(center.y + 5.0D, target.getY() + 4.4D), center.y + 4.8D, center.y + 10.5D);
                double vy = Mth.clamp((desiredY - getY()) * 0.14D, -0.24D, 0.24D);
                steerFlightVelocity(new Vec3(horizDesired.x, vy, horizDesired.z), 0.15D, 0.065D);

                Vec3 mouth = getMouthSpawnPos(2.80D, 3.06D);
                faceTarget(target.position(), 8.5F);
                Vec3 toT = target.position().add(0.0D, 0.9D, 0.0D).subtract(mouth);
                double hDist = Math.max(0.75D, Math.sqrt(toT.x * toT.x + toT.z * toT.z));
                float aimPitch = Mth.clamp((float) (-Math.toDegrees(Math.atan2(toT.y, hDist))), -15.0F, 52.0F);
                entityData.set(DATA_BREATH_PITCH, Mth.lerp(0.32F, getSyncedBreathPitch(), aimPitch));

                if ((ticks - 25) % 6 == 0) {
                    float livePitch = getSyncedBreathPitch();
                    Vec3 dir = Vec3.directionFromRotation(livePitch, getYRot()).normalize();
                    dealBreathStreamDamage(sl, mouth, dir, 1.5D, 17.5D, 1.8D, 2.6D, 7.5F, Math.min(center.y, target.getY()) - 1.5D);
                    net.minecraft.world.phys.BlockHitResult hit = sl.clip(new net.minecraft.world.level.ClipContext(
                            mouth, mouth.add(dir.scale(17.5D)),
                            net.minecraft.world.level.ClipContext.Block.COLLIDER,
                            net.minecraft.world.level.ClipContext.Fluid.ANY, this));
                    if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                        StavesElementBridge.applyPyroEnvironment(sl, hit.getLocation(), 2.4D);
                    }
                }
            } else {
                steerFlightVelocity(new Vec3(flightVel.x * 0.92D, 0.05D, flightVel.z * 0.92D), 0.12D, 0.05D);
            }
            if (ticks % 12 == 0) {
                playSfx(sl, getX(), getY() + 2.5D, getZ(), "sfx.goldflame_heavy_wingbeat", SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 1.04F);
            }
        } else {
            steerFlightVelocity(new Vec3(flightVel.x * 0.88D, 0.30D, flightVel.z * 0.88D), 0.16D, 0.065D);
        }
        if (ticks >= 70) {
            setState(isGoldenFlameActive() ? STATE_GOLDEN_FLAME_HOVER : STATE_IDLE_GROUND);
        }
    }

    private void tickDiveBomb(ServerLevel sl, LivingEntity target, int ticks) {
        Vec3 tgt = diveTarget != null ? diveTarget : (homePos != null ? homePos : position());
        if (ticks < 26) { // +0.75s (+15 tick) clear dive-target warning on ground
            steerFlightVelocity(new Vec3(0.0D, ticks < 14 ? 0.24D : 0.04D, 0.0D), 0.14D, 0.065D);
            faceTarget(tgt, 12.0F);
            if (ticks == 18) {
                playSfx(sl, getX(), getY() + 2.0D, getZ(), "sfx.goldflame_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.75F, 0.88F);
            }
        } else if (ticks <= 44) {
            if (ticks == 26) {
                playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.goldflame_vortex_charge", SoundEvents.FIRECHARGE_USE, 1.85F, 0.84F);
            }
            Vec3 dir = tgt.subtract(position());
            if (dir.lengthSqr() > 1.5D && !onGround()) {
                steerFlightVelocity(dir.normalize().scale(1.65D), 0.38D, 0.45D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.8D, getZ(), 10, 0.9D, 0.9D, 0.9D, 0.08D);
                sl.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1.5D, getZ(), 3, 0.5D, 0.5D, 0.5D, 0.04D);
            } else {
                List<FlamewindFeatherEntity> hitFeathers = sl.getEntitiesOfClass(
                        FlamewindFeatherEntity.class,
                        getBoundingBox().inflate(5.5D),
                        Entity::isAlive
                );
                boolean detonatedStake = !hitFeathers.isEmpty();
                if (detonatedStake) {
                    for (FlamewindFeatherEntity f : hitFeathers) {
                        f.discard();
                    }
                }
                float dmg = detonatedStake ? 26.0F : (featherDestroyedThisCycle ? 15.0F : 24.0F);
                float rad = detonatedStake ? 9.0F : (featherDestroyedThisCycle ? 5.5F : 8.0F);
                dealRadialPyroDamage(sl, position(), rad, dmg, detonatedStake ? 1.75D : 1.5D);
                StavesElementBridge.applyPyroEnvironment(sl, position(), Math.min(rad, 5.5D));
                playSfx(sl, getX(), getY(), getZ(), "sfx.goldflame_flame_dive_impact", SoundEvents.GENERIC_EXPLODE, 2.0F, detonatedStake ? 0.88F : 0.98F);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5D, getZ(), detonatedStake ? 90 : 60, rad * 0.45D, 0.8D, rad * 0.45D, 0.20D);
                if (detonatedStake) {
                    for (int h = 1; h <= 10; h++) {
                        sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + h * 1.1D, getZ(), 10, 0.85D, 0.35D, 0.85D, 0.12D);
                        sl.sendParticles(ParticleTypes.LAVA, getX(), getY() + h * 1.1D, getZ(), 3, 0.65D, 0.35D, 0.65D, 0.06D);
                    }
                }
                BossClientBridge.triggerCameraShake(position(), detonatedStake ? 1.10F : 0.95F, 34.0D);
                // Shatter player-built pillars if impact is elevated above the arena floor
                if (TeyvatBossesConfig.get().enableBossBlockBreaking
                        && sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
                        && (homePos == null || getY() > homePos.y + 1.5D)) {
                    BlockPos.MutableBlockPos bpos = new BlockPos.MutableBlockPos();
                    int cx = Mth.floor(getX()), cy = Mth.floor(getY()), cz = Mth.floor(getZ());
                    int floorMinY = homePos != null ? Mth.floor(homePos.y) + 1 : cy - 3;
                    for (int bx = cx - 2; bx <= cx + 2; bx++) {
                        for (int by = Math.max(floorMinY, cy - 3); by <= cy + 2; by++) {
                            for (int bz = cz - 2; bz <= cz + 2; bz++) {
                                bpos.set(bx, by, bz);
                                net.minecraft.world.level.block.state.BlockState bs = sl.getBlockState(bpos);
                                if (bs.isAir() || !bs.getFluidState().isEmpty() || bs.hasBlockEntity()) continue;
                                float h = bs.getDestroySpeed(sl, bpos);
                                if (h >= 0.0F && h < 50.0F) {
                                    sl.destroyBlock(bpos, true, this);
                                }
                            }
                        }
                    }
                }
                featherDestroyedThisCycle = false;
                if (target != null && isGoldenFlameActive() && aerialTimer < 860) {
                    setState(STATE_TAKEOFF_ROAR);
                } else {
                    clearGoldenFlameShield();
                    aerialTimer = 0;
                    flightVel = Vec3.ZERO;
                    setDeltaMovement(0.0D, 0.0D, 0.0D);
                    setState(STATE_IDLE_GROUND);
                    attackCooldown = 45;
                }
            }
        } else {
            setState(isGoldenFlameActive() ? STATE_GOLDEN_FLAME_HOVER : STATE_IDLE_GROUND);
        }
    }

    /**
     * Anti-trap block breaking (matching RuinGuardEntity): shatters obstructing blocks
     * intersecting the wyvern's hitbox when pinned against walls or charging, respecting
     * config and mobGriefing while preserving chests, Bedrock, Obsidian, and the floor.
     */
    private void tickAntiTrapBlockBreak(ServerLevel sl, boolean immediateCharge) {
        if (!TeyvatBossesConfig.get().enableBossBlockBreaking) return;
        boolean stuck = (stuckTicks >= 12);
        if ((this.horizontalCollision || this.isInWall() || stuck) && destroyBlocksTick <= 0) {
            destroyBlocksTick = (immediateCharge || stuck) ? 1 : 6;
        }
        if (destroyBlocksTick <= 0) return;
        destroyBlocksTick--;
        if (destroyBlocksTick != 0) return;
        if (!sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return;

        Vec3 fwd = Vec3.directionFromRotation(0.0F, getYRot()).scale(0.75D);
        AABB box = getBoundingBox().inflate(0.55D, 0.05D, 0.55D).expandTowards(fwd.x, 0.0D, fwd.z);
        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(getY());
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX);
        int maxY = Mth.floor(box.maxY);
        int maxZ = Mth.floor(box.maxZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    net.minecraft.world.level.block.state.BlockState state = sl.getBlockState(pos);
                    if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) continue;
                    float hardness = state.getDestroySpeed(sl, pos);
                    if (hardness < 0.0F || hardness >= 50.0F) continue;
                    sl.destroyBlock(pos, true, this);
                }
            }
        }
        stuckTicks = 0;
    }

    private void moveToward(Vec3 pos, double speed) {
        // Track actual movement to detect being pinned against pillars/gates
        if (position().distanceToSqr(lastTrackPos) < 0.015D) {
            stuckTicks++;
        } else {
            stuckTicks = 0;
        }
        lastTrackPos = position();

        // Heavy mech-like locomotion: pivot in place before striding forward (eliminates sideways skating)
        Vec3 dir = pos.subtract(position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() > 0.01D) {
            dir = dir.normalize();
            float desiredYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0D / Math.PI)) - 90.0F;
            float yawDiff = Math.abs(Mth.wrapDegrees(desiredYaw - yBodyRot));
            faceTarget(pos, 3.6F);
            if (yawDiff > 28.0F) {
                getNavigation().stop();
                Vec3 dm = getDeltaMovement();
                setDeltaMovement(dm.x * 0.52D, dm.y, dm.z * 0.52D);
                return;
            }
            double alignScale = Mth.clamp(Math.cos(Math.toRadians(yawDiff)), 0.35D, 1.0D);
            if (tickCount % 8 == 0 || getNavigation().isDone()) {
                getNavigation().moveTo(pos.x, pos.y, pos.z, 0.84D * alignScale);
            }
            if (getNavigation().isDone() || stuckTicks >= 6) {
                double vy = getDeltaMovement().y;
                if (onGround() && (horizontalCollision || stuckTicks >= 10)) {
                    vy = 0.54D;
                }
                Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
                double stepSpd = Math.min(speed, 0.21D) * alignScale;
                setDeltaMovement(fwd.x * stepSpd, vy, fwd.z * stepSpd);
            }
        }
    }

    private void faceTarget(Vec3 pos, float maxTurnDeg) {
        double dx = pos.x - getX();
        double dz = pos.z - getZ();
        if (dx * dx + dz * dz < 0.04D) {
            yawAngularVel *= 0.65F;
            entityData.set(DATA_SMOOTH_YAW, yBodyRot);
            return;
        }
        float desired = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float diff = Mth.wrapDegrees(desired - yBodyRot);
        if (Math.abs(diff) < 1.8F) {
            // Deadzone prevents micro-oscillation / twitching when facing the player
            yawAngularVel *= 0.55F;
        } else {
            // Heavy boss rotational inertia: allow faster tracking during active combo/aim transitions
            int curSt = getAnimState();
            boolean combatAim = (curSt == STATE_WING_SWIPE || curSt == STATE_CHARGE_DRILL || curSt == STATE_FIREBALL_BURST);
            boolean aerialBreathAim = (curSt == STATE_AERIAL_SWOOP_BREATH);
            float baseCap = aerialBreathAim ? 7.5F : (isAirborneState() ? 5.2F : (combatAim ? 5.6F : 3.2F));
            float cap = Math.min(maxTurnDeg, baseCap);
            float accel = (combatAim || aerialBreathAim) ? 0.90F : 0.48F;
            float gain = (combatAim || aerialBreathAim) ? 0.20F : 0.14F;
            float desiredVel = Mth.clamp(diff * gain, -cap, cap);
            yawAngularVel = Mth.clamp(yawAngularVel + Mth.clamp(desiredVel - yawAngularVel, -accel, accel), -cap, cap);
        }
        float next = Mth.wrapDegrees(yBodyRot + yawAngularVel);
        setYRot(next);
        yBodyRot = next;
        yHeadRot = next;
        entityData.set(DATA_SMOOTH_YAW, next);
    }

    /**
     * Single-hit-per-pulse flame breath damage along the jet ray: guarantees each target is damaged
     * at most once per pulse and applies only light grounded pushback (zero sky-launch knockback).
     */
    private void dealBreathStreamDamage(ServerLevel sl, Vec3 origin, Vec3 dir,
                                        double startDist, double maxDist, double step,
                                        double radius, float baseDmg, double minY) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        java.util.Set<java.util.UUID> hitThisPulse = new java.util.HashSet<>();
        double r2 = radius * radius;
        for (double d = startDist; d <= maxDist; d += step) {
            Vec3 pt = origin.add(dir.scale(d));
            if (pt.y < minY) break;
            AABB box = new AABB(pt.x - radius, pt.y - 1.6D, pt.z - radius,
                    pt.x + radius, pt.y + 2.4D, pt.z + radius);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                    t -> t != this && t.isAlive() && t.position().distanceToSqr(pt) <= r2)) {
                if (!hitThisPulse.add(e.getUUID())) continue;
                boolean canNudge = e.hurtTime <= 2;
                StavesElementBridge.dealElementalDamage(e, this, "PYRO", dmg, 1.0F, false, 0.05F);
                e.setRemainingFireTicks(Math.max(e.getRemainingFireTicks(), 80));
                if (canNudge) {
                    // Light grounded flame pressure only — never launch target upward
                    Vec3 dm = e.getDeltaMovement();
                    double horizLen = Math.hypot(dir.x, dir.z);
                    double hx = horizLen > 1e-3D ? (dir.x / horizLen) * 0.10D : 0.0D;
                    double hz = horizLen > 1e-3D ? (dir.z / horizLen) * 0.10D : 0.0D;
                    if (!BossPhysicsHelper.isBossEntity(e)) {
                        e.setDeltaMovement(dm.x * 0.65D + hx, Math.min(dm.y, 0.10D), dm.z * 0.65D + hz);
                        e.hurtMarked = true;
                    }
                }
            }
        }
    }

    private void dealRadialPyroDamage(ServerLevel sl, Vec3 center, double radius, float baseDmg, double kb) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        AABB box = new AABB(center.x - radius, center.y - 2.0D, center.z - radius,
                center.x + radius, center.y + 4.0D, center.z + radius);
        List<LivingEntity> list = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive()
                        && e.position().distanceToSqr(center) <= radius * radius);
        for (LivingEntity e : list) {
            boolean canPush = e.hurtTime <= 2;
            StavesElementBridge.dealElementalDamage(e, this, "PYRO", dmg, 1.0F, false, 0.25F);
            e.setRemainingFireTicks(Math.max(e.getRemainingFireTicks(), 80));
            if (canPush && kb > 0.0D) {
                Vec3 push = e.position().subtract(center).multiply(1.0D, 0.0D, 1.0D);
                if (push.lengthSqr() > 1e-4D) {
                    push = push.normalize().scale(kb);
                    e.push(push.x, 0.32D, push.z);
                    Vec3 dm = e.getDeltaMovement();
                    if (dm.y > 0.48D && !BossPhysicsHelper.isBossEntity(e)) {
                        e.setDeltaMovement(dm.x, 0.48D, dm.z);
                    }
                }
            }
        }
    }

    private void dealConePyroDamage(ServerLevel sl, double radius, float halfAngleDeg, float baseDmg) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        Vec3 forward = Vec3.directionFromRotation(0.0F, getSyncedTelegraphYaw()).normalize();
        double cosLim = Math.cos(Math.toRadians(halfAngleDeg));
        AABB box = getBoundingBox().inflate(radius, 3.0D, radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != this && t.isAlive())) {
            Vec3 to = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            double horizDist = to.length();
            boolean inCloseBodySweep = horizDist <= 4.2D;
            boolean inCone = horizDist <= radius && horizDist > 1e-2D && to.scale(1.0D / horizDist).dot(forward) >= cosLim;
            if (inCloseBodySweep || inCone) {
                StavesElementBridge.dealElementalDamage(e, this, "PYRO", dmg, 1.0F, false, 0.20F);
                e.setRemainingFireTicks(50);
                Vec3 pushDir = horizDist > 1e-2D ? to.scale(1.0D / horizDist) : forward;
                Vec3 push = pushDir.scale(0.95D);
                e.push(push.x, 0.35D, push.z);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (homePos != null) {
            tag.putDouble("HomeX", homePos.x);
            tag.putDouble("HomeY", homePos.y);
            tag.putDouble("HomeZ", homePos.z);
        }
        tag.putInt("AerialPhaseCount", aerialPhaseCount);
        tag.putFloat("PyroShield", getPyroShield());
        tag.putBoolean("Dormant", getAnimState() == STATE_DORMANT);
        tag.putBoolean("Subdued", getAnimState() == STATE_SUBDUED);
        tag.putInt("SubduedTicks", subduedTicks);
        tag.putBoolean("BlossomSpawned", blossomSpawned);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            homePos = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
        }
        aerialPhaseCount = tag.getInt("AerialPhaseCount");
        entityData.set(DATA_PYRO_SHIELD, tag.getFloat("PyroShield"));
        blossomSpawned = tag.getBoolean("BlossomSpawned");
        subduedTicks = tag.getInt("SubduedTicks");
        if (tag.getBoolean("Subdued")) {
            entityData.set(DATA_STATE, STATE_SUBDUED);
            entityData.set(DATA_PYRO_SHIELD, 0.0F);
            setNoGravity(false);
            bossEvent.setVisible(false);
        } else if (tag.contains("Dormant")) {
            boolean dormant = tag.getBoolean("Dormant");
            if (!dormant && getPyroShield() > 0.0F) {
                entityData.set(DATA_STATE, STATE_GOLDEN_FLAME_HOVER);
                setNoGravity(true);
            } else {
                entityData.set(DATA_STATE, dormant ? STATE_DORMANT : STATE_IDLE_GROUND);
                if (dormant) {
                    entityData.set(DATA_PYRO_SHIELD, 0.0F);
                }
            }
            bossEvent.setVisible(!dormant);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().equals(MobEffects.LEVITATION)) {
            return false;
        }
        if (effect.getEffect().equals(MobEffects.MOVEMENT_SLOWDOWN) && effect.getAmplifier() >= 3) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    protected int decreaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(7.0D);
    }

    /**
     * Ice-and-Fire style roaring volumetric dragon fire particle stream (no solid cone mesh).
     * Emits pressurized core flame jets, expanding gold-to-crimson billowy fire clouds,
     * arcing lava embers, trailing smoke, and a block-impact splash along the live aim ray.
     */
    public static void spawnIceAndFireBreathParticles(Entity source, Vec3 mouth, Vec3 dir,
                                                      double maxRange, float cloudScale, float heatFactor) {
        float heat = Mth.clamp(heatFactor, 0.0F, 1.0F);
        float dynScale = cloudScale * (1.0F + heat * 0.35F);
        Level lvl = source.level();
        RandomSource rnd = lvl.getRandom();
        Vec3 end = mouth.add(dir.scale(maxRange));
        HitResult hit = lvl.clip(new ClipContext(mouth, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
        double reach = (hit.getType() == HitResult.Type.BLOCK)
                ? Math.max(1.2D, mouth.distanceTo(hit.getLocation()))
                : maxRange;

        // Orthonormal basis perpendicular to the breath jet for realistic conical spread
        Vec3 upRef = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = dir.cross(upRef).normalize();
        Vec3 up = right.cross(dir).normalize();

        // 1. High-velocity pressurized core flame stream (intensifies with heat)
        int coreCount = 14 + (int) (heat * 10.0F);
        for (int i = 0; i < coreCount; i++) {
            double jitterR = 0.14D + rnd.nextDouble() * 0.16D;
            double ang = rnd.nextDouble() * Math.PI * 2.0D;
            Vec3 off = right.scale(Math.cos(ang) * jitterR).add(up.scale(Math.sin(ang) * jitterR));
            double spd = (0.78D + rnd.nextDouble() * 0.62D) * Math.min(1.0D, reach / 10.0D + 0.35D);
            double spread = 0.09D + rnd.nextDouble() * 0.08D;
            Vec3 vel = dir.scale(spd)
                    .add(right.scale((rnd.nextDouble() - 0.5D) * spread))
                    .add(up.scale((rnd.nextDouble() - 0.5D) * spread));
            lvl.addParticle(ParticleTypes.FLAME,
                    mouth.x + off.x, mouth.y + off.y, mouth.z + off.z,
                    vel.x, vel.y, vel.z);
        }

        // 2. Expanding volumetric fire puffs (shifts brighter white-gold as heat ramps up)
        DustColorTransitionOptions goldToCrimson = new DustColorTransitionOptions(
                new Vector3f(1.0F, Mth.lerp(heat, 0.86F, 0.98F), Mth.lerp(heat, 0.26F, 0.72F)),
                new Vector3f(Mth.lerp(heat, 0.88F, 1.0F), Mth.lerp(heat, 0.16F, 0.42F), Mth.lerp(heat, 0.03F, 0.10F)),
                Math.min(4.0F, 2.8F * dynScale));
        DustColorTransitionOptions coreToOrange = new DustColorTransitionOptions(
                new Vector3f(1.0F, 0.98F, Mth.lerp(heat, 0.65F, 0.95F)),
                new Vector3f(1.0F, Mth.lerp(heat, 0.45F, 0.72F), Mth.lerp(heat, 0.06F, 0.20F)),
                Math.min(4.0F, 2.2F * dynScale));

        int cloudCount = 11 + (int) (heat * 6.0F);
        for (int i = 0; i < cloudCount; i++) {
            double frac = (i + rnd.nextDouble()) / (double) cloudCount;
            double dist = 0.6D + frac * (reach - 0.6D);
            double coneR = (0.16D + frac * 1.45D) * dynScale;
            double ang = rnd.nextDouble() * Math.PI * 2.0D;
            double rad = Math.sqrt(rnd.nextDouble()) * coneR;
            Vec3 pt = mouth.add(dir.scale(dist))
                    .add(right.scale(Math.cos(ang) * rad))
                    .add(up.scale(Math.sin(ang) * rad));
            DustColorTransitionOptions opt = (frac < 0.35D && (i & 1) == 0) ? coreToOrange : goldToCrimson;
            lvl.addParticle(opt, pt.x, pt.y, pt.z,
                    dir.x * 0.18D, dir.y * 0.18D + 0.04D, dir.z * 0.18D);
        }

        // 2b. Superheated white-blue plasma core sparks at high continuous heat (>55%)
        if (heat > 0.55F) {
            int hotCount = 2 + (int) ((heat - 0.55F) * 10.0F);
            for (int i = 0; i < hotCount; i++) {
                double spd = 0.95D + rnd.nextDouble() * 0.55D;
                lvl.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        mouth.x + (rnd.nextDouble() - 0.5D) * 0.25D,
                        mouth.y + (rnd.nextDouble() - 0.5D) * 0.25D,
                        mouth.z + (rnd.nextDouble() - 0.5D) * 0.25D,
                        dir.x * spd, dir.y * spd, dir.z * spd);
            }
        }

        // 3. Swirling outer embers, sparks, and billowing heat smoke
        for (int i = 0; i < 6; i++) {
            double frac = 0.15D + rnd.nextDouble() * 0.85D;
            double dist = frac * reach;
            double coneR = (0.25D + frac * 1.35D) * cloudScale;
            Vec3 pt = mouth.add(dir.scale(dist))
                    .add(right.scale((rnd.nextDouble() - 0.5D) * coneR * 2.0D))
                    .add(up.scale((rnd.nextDouble() - 0.5D) * coneR * 2.0D));
            lvl.addParticle(ParticleTypes.SMALL_FLAME, pt.x, pt.y, pt.z,
                    dir.x * 0.35D, dir.y * 0.35D + 0.05D, dir.z * 0.35D);
        }
        for (int i = 0; i < 3; i++) {
            double frac = 0.25D + rnd.nextDouble() * 0.75D;
            Vec3 pt = mouth.add(dir.scale(frac * reach));
            lvl.addParticle(ParticleTypes.LAVA, pt.x, pt.y, pt.z,
                    dir.x * 0.25D, 0.08D, dir.z * 0.25D);
        }
        for (int i = 0; i < 3; i++) {
            double frac = 0.45D + rnd.nextDouble() * 0.55D;
            double coneR = (0.35D + frac * 1.40D) * cloudScale;
            Vec3 pt = mouth.add(dir.scale(frac * reach))
                    .add(right.scale((rnd.nextDouble() - 0.5D) * coneR * 1.8D))
                    .add(up.scale((rnd.nextDouble() - 0.5D) * coneR * 1.8D));
            lvl.addParticle(ParticleTypes.LARGE_SMOKE, pt.x, pt.y, pt.z,
                    dir.x * 0.12D, 0.07D + rnd.nextDouble() * 0.05D, dir.z * 0.12D);
        }

        // 4. Fiery surface impact splash when the breath hits terrain or walls
        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 hp = hit.getLocation().subtract(dir.scale(0.25D));
            for (int i = 0; i < 7; i++) {
                lvl.addParticle(ParticleTypes.FLAME,
                        hp.x + (rnd.nextDouble() - 0.5D) * 0.9D,
                        hp.y + (rnd.nextDouble() - 0.5D) * 0.6D,
                        hp.z + (rnd.nextDouble() - 0.5D) * 0.9D,
                        (rnd.nextDouble() - 0.5D) * 0.26D,
                        0.08D + rnd.nextDouble() * 0.18D,
                        (rnd.nextDouble() - 0.5D) * 0.26D);
            }
            for (int i = 0; i < 3; i++) {
                lvl.addParticle(goldToCrimson,
                        hp.x + (rnd.nextDouble() - 0.5D) * 1.2D,
                        hp.y + rnd.nextDouble() * 0.7D,
                        hp.z + (rnd.nextDouble() - 0.5D) * 1.2D,
                        0.0D, 0.06D, 0.0D);
            }
        }
    }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public void push(Entity entity) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public void knockback(double strength, double x, double z) {}

    private void playSfx(ServerLevel sl, double x, double y, double z, String key, SoundEvent fallback, float vol, float pitch) {
        sl.playSound(null, x, y, z, TeyvatBossesSounds.getOr(key, fallback), SoundSource.HOSTILE, vol, TeyvatBossesSounds.varyPitch(sl, pitch));
    }

    @Override
    public boolean displayFireAnimation() {
        // Hide oversized vanilla fire overlay on large boss bodies while preserving internal burning & Pyro states.
        return false;
    }
}
