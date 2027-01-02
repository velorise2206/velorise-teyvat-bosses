package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.entity.BossClientBridge;
import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import com.velorise.teyvatbosses.entity.ai.BossGroundNavigation;
import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;
import com.velorise.teyvatbosses.entity.ai.SmoothBossBodyControl;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Boss #9: Hydro Tulpa — Fontaine Underwater Cavern World Boss.
 * Drives all 10 synchronized clips in {@code animations/hydro_tulpa.bbmodel}:
 *   idle (2.6s), intro (3.5s), dive_teleport (2.0s), fist_strike (2.8s),
 *   spear_toss (3.3s), hammer_whirl (5.8s), sword_combo (4.6s),
 *   triple_lancestrike (6.5s), absorb_half_tulpa (4.8s), defeated (3.0s).
 *
 * <p>Combat Behavior (Genshin Impact parity):
 * Stands anchored on its swirling hydro vortex, rotating smoothly in place and
 * repositioning via {@code dive_teleport} (submerge -> underwater relocate -> erupt)
 * instead of sliding across water. Periodically summons up to 3 {@link HalfTulpaEntity}
 * minions and siphons one via {@code absorb_half_tulpa} to enter Enhanced 1.35x phase.
 */
public class HydroTulpaEntity extends PathfinderMob {

    public static final String BOSS_ID = "hydro_tulpa";

    public static final int STATE_DORMANT            = 0;
    public static final int STATE_INTRO              = 1;
    public static final int STATE_IDLE               = 2;
    public static final int STATE_FIST_STRIKE        = 3;
    public static final int STATE_SPEAR_TOSS         = 4;
    public static final int STATE_HAMMER_WHIRL       = 5;
    public static final int STATE_SWORD_COMBO        = 6;
    public static final int STATE_TRIPLE_LANCESTRIKE = 7;
    public static final int STATE_ABSORB_HALF_TULPA  = 8;
    public static final int STATE_DEFEATED           = 9;
    public static final int STATE_DIVE_TELEPORT      = 10;
    public static final int STATE_ABSORB_INTERRUPTED = 11;

    private static final double ARENA_LEASH_RADIUS = 28.0D;
    private static final double WAKE_RANGE         = 13.0D;
    private static final double AGGRO_RANGE        = 34.0D;

    private static final EntityDataAccessor<Integer> DATA_ANIM_STATE =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE_TICKS =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ENHANCED =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TELE_X =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Y =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Z =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_ABSORB_TARGET_ID =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BODY_YAW =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SPEAR_AIM_PITCH =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPEAR_AIM_YAW =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEAD_YAW =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEAD_PITCH =
            SynchedEntityData.defineId(HydroTulpaEntity.class, EntityDataSerializers.FLOAT);

    private final ServerBossEvent bossEvent;
    private final BossDamageCap damageCap = new BossDamageCap();
    private final BossReturnHomeHelper returnHelper = new BossReturnHomeHelper();
    private Vec3 arenaHome = null;
    private float savedSpawnYaw = 0.0F;
    private boolean spawnYawSaved = false;
    private int attackCooldown = 22;
    private int summonHalfCooldown = 120;
    private int tripleLanceCooldown = 0;
    private int destroyBlocksTick = 0;
    private int attacksSinceDive = 0;
    private int lastAttackState = -1;
    private int comboCycle = 0;
    private int deathTicks = 0;
    private boolean blossomSpawned = false;
    private boolean enhancedConsumedThisAttack = false;
    @Nullable
    private Vec3 diveDestination = null;
    private int queuedAttackAfterDive = -1;
    private int gazeTimer = 0;
    private float gazeTargetYaw = 0.0F;
    private float gazeTargetPitch = 0.0F;
    private float smoothHeadYaw = 0.0F;
    private float smoothHeadPitch = 0.0F;
    @Nullable
    private UUID absorbingHalfUuid = null;
    @Nullable
    private DamageSource lastDeathCause = null;
    private Vec3 swordWaveOrigin = Vec3.ZERO;
    private Vec3 swordWaveDir = new Vec3(0.0D, 0.0D, 1.0D);
    private final java.util.Set<java.util.UUID> swordWaveHitIds = new java.util.HashSet<>();
    private Vec3 hammerWaveOrigin = Vec3.ZERO;
    private Vec3 hammerWaveDir = new Vec3(0.0D, 0.0D, 1.0D);
    private boolean hammerWaveEnhanced = false;
    private final java.util.Set<java.util.UUID> hammerWaveHitIds = new java.util.HashSet<>();

    public HydroTulpaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.xpReward = 300;
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        this.bossEvent.setDarkenScreen(false);
        this.bossEvent.setVisible(false);
        this.setPersistenceRequired();
        TeyvatBossesConfig.applyBossScaling(this, BOSS_ID);
        if (!level.isClientSide()) {
            StavesElementBridge.setInnateElement(this, "HYDRO");
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 580.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public float maxUpStep() {
        return 1.5F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIM_STATE, STATE_DORMANT);
        this.entityData.define(DATA_STATE_TICKS, 0);
        this.entityData.define(DATA_ENHANCED, false);
        this.entityData.define(DATA_HAS_TARGET, false);
        this.entityData.define(DATA_TELE_X, 0.0F);
        this.entityData.define(DATA_TELE_Y, 0.0F);
        this.entityData.define(DATA_TELE_Z, 0.0F);
        this.entityData.define(DATA_ABSORB_TARGET_ID, -1);
        this.entityData.define(DATA_BODY_YAW, 0.0F);
        this.entityData.define(DATA_ANIM_EPOCH, 0);
        this.entityData.define(DATA_SPEAR_AIM_PITCH, 0.0F);
        this.entityData.define(DATA_SPEAR_AIM_YAW, 0.0F);
        this.entityData.define(DATA_HEAD_YAW, 0.0F);
        this.entityData.define(DATA_HEAD_PITCH, 0.0F);
    }

    public int getAnimState() { return entityData.get(DATA_ANIM_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }
    public boolean isEnhanced() { return entityData.get(DATA_ENHANCED); }
    public boolean hasCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public int getAbsorbTargetEntityId() { return entityData.get(DATA_ABSORB_TARGET_ID); }
    public float getSyncedBodyYaw() { return entityData.get(DATA_BODY_YAW); }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }
    public float getSyncedSpearAimPitch() { return entityData.get(DATA_SPEAR_AIM_PITCH); }
    public float getSyncedSpearAimYaw() { return entityData.get(DATA_SPEAR_AIM_YAW); }
    public float getSyncedHeadYaw() { return entityData.get(DATA_HEAD_YAW); }
    public float getSyncedHeadPitch() { return entityData.get(DATA_HEAD_PITCH); }
    public Vec3 getSyncedTelegraphPos() { return new Vec3(entityData.get(DATA_TELE_X), entityData.get(DATA_TELE_Y), entityData.get(DATA_TELE_Z)); }

    private void lockTelegraph(Vec3 pos) {
        entityData.set(DATA_TELE_X, (float) pos.x);
        entityData.set(DATA_TELE_Y, (float) pos.y);
        entityData.set(DATA_TELE_Z, (float) pos.z);
    }

    private void setAnimState(int state) {
        entityData.set(DATA_ANIM_STATE, state);
        entityData.set(DATA_STATE_TICKS, 0);
        entityData.set(DATA_ANIM_EPOCH, entityData.get(DATA_ANIM_EPOCH) + 1);
        if (state != STATE_ABSORB_HALF_TULPA) {
            entityData.set(DATA_ABSORB_TARGET_ID, -1);
        }
        if (state != STATE_SPEAR_TOSS) {
            entityData.set(DATA_SPEAR_AIM_PITCH, 0.0F);
            entityData.set(DATA_SPEAR_AIM_YAW, 0.0F);
        }
    }

    private void setEnhanced(boolean enhanced) {
        entityData.set(DATA_ENHANCED, enhanced);
        bossEvent.setColor(enhanced ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.BLUE);
    }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_INTRO              -> "intro";
            case STATE_DIVE_TELEPORT      -> "dive_teleport";
            case STATE_FIST_STRIKE        -> "fist_strike";
            case STATE_SPEAR_TOSS         -> "spear_toss";
            case STATE_HAMMER_WHIRL       -> "hammer_whirl";
            case STATE_SWORD_COMBO        -> "sword_combo";
            case STATE_TRIPLE_LANCESTRIKE -> "triple_lancestrike";
            case STATE_ABSORB_HALF_TULPA  -> "absorb_half_tulpa";
            case STATE_ABSORB_INTERRUPTED -> "absorb_interrupted";
            case STATE_DEFEATED           -> "defeated";
            default                       -> "idle";
        };
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new SmoothBossBodyControl(this);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new BossGroundNavigation(this, level);
    }

    @Override protected int decreaseAirSupply(int currentAir) { return currentAir; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean removeWhenFarAway(double distSq) { return false; }
    @Override public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeLeashed(Player player) { return false; }
    @Override public boolean startRiding(Entity vehicle, boolean force) { return false; }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().equals(MobEffects.LEVITATION)
                || effect.getEffect().equals(MobEffects.POISON)
                || effect.getEffect().equals(MobEffects.WITHER)
                || effect.getEffect().equals(MobEffects.MOVEMENT_SLOWDOWN)) {
            return false;
        }
        return super.canBeAffected(effect);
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
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        BossReturnHomeHelper.clearBossBar(this.bossEvent);
        super.remove(reason);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (amount <= 0.0F || getAnimState() == STATE_DEFEATED) return false;
        if (source.getEntity() instanceof LivingEntity att
                && att.getMainHandItem().getItem() instanceof TidebreakerItem) {
            return false;
        }
        // Invulnerable while completely submerged underwater during Dive & Teleport
        if (getAnimState() == STATE_DIVE_TELEPORT && getStateTicks() >= 11 && getStateTicks() <= 25) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)
                || BossDamageCap.isEnvironmentalFireHazard(source)) {
            if (isOnFire()) clearFire();
            return false;
        }
        LivingEntity attacker = resolveAttacker(source);
        if (!level().isClientSide() && attacker != null) {
            returnHelper.reset();
            setLastHurtByMob(attacker);
            setTarget(attacker);
        }
        if (getAnimState() == STATE_DORMANT) {
            if (!level().isClientSide() && attacker != null) {
                facePos(attacker.position(), 180.0F);
                setAnimState(STATE_INTRO);
                bossEvent.setVisible(true);
            }
            return false;
        }
        // Genshin parity: Enhanced state grants +45% All DMG RES until its enhanced skill finishes
        float effectiveAmount = isEnhanced() ? amount * 0.55F : amount;
        float capped = damageCap.apply(this, source, effectiveAmount, false);
        return super.hurt(source, capped);
    }

    @Override
    public void die(DamageSource cause) {
        this.lastDeathCause = cause;
        if (getAnimState() != STATE_DEFEATED) {
            setAnimState(STATE_DEFEATED);
            setEnhanced(false);
            deathTicks = 0;
            setHealth(1.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            int cst = getAnimState();
            if (cst == STATE_DORMANT) {
                if (tickCount % 4 == 0) {
                    double ang = random.nextDouble() * Math.PI * 2.0D;
                    double r = random.nextDouble() * 1.6D;
                    BossClientBridge.spawnElementMotes(new Vec3(getX() + Math.cos(ang) * r, getY() + 0.12D, getZ() + Math.sin(ang) * r), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
                    if (tickCount % 8 == 0) {
                        BossClientBridge.spawnElementMotes(new Vec3(getX() + (random.nextDouble() - 0.5D) * 2.0D, getY() + 0.10D, getZ() + (random.nextDouble() - 0.5D) * 2.0D), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
                    }
                }
            } else if (cst == STATE_DIVE_TELEPORT) {
                int t = getStateTicks();
                if (t < 12 || t > 24) {
                    BossClientBridge.spawnElementMotes(new Vec3(getX() + (random.nextDouble() - 0.5D) * 2.4D, getY() + 0.4D, getZ() + (random.nextDouble() - 0.5D) * 2.4D), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
                } else if (tickCount % 2 == 0) {
                    BossClientBridge.spawnElementMotes(new Vec3(getX() + (random.nextDouble() - 0.5D) * 1.6D, getY() + 0.15D, getZ() + (random.nextDouble() - 0.5D) * 1.6D), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
                }
            } else if (cst == STATE_ABSORB_HALF_TULPA && getStateTicks() < 50 && tickCount % 4 == 0) {
                for (int i = 0; i < 8; i++) {
                    BossClientBridge.spawnElementMotes(new Vec3(getX() + (random.nextDouble() - 0.5D) * 4.4D, getY() + 0.4D + random.nextDouble() * 1.2D, getZ() + (random.nextDouble() - 0.5D) * 4.4D), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
                }
            } else if (tickCount % 3 == 0 && cst != STATE_DEFEATED) {
                double spread = isEnhanced() ? 1.8D : 1.3D;
                BossClientBridge.spawnElementMotes(new Vec3(getX() + (random.nextDouble() - 0.5D) * spread, getY() + 0.35D, getZ() + (random.nextDouble() - 0.5D) * spread), BossClientBridge.ELEM_HYDRO, 2, 0.95F, 0.07F);
            }
            float syncedYaw = getSyncedBodyYaw();
            this.yBodyRotO = this.yBodyRot;
            this.yBodyRot = syncedYaw;
            this.yHeadRotO = this.yHeadRot;
            this.yHeadRot = syncedYaw;
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);
        if (this.isOnFire()) {
            this.clearFire();
        }
        if (getAnimState() != STATE_DEFEATED && tickCount % 12 == 0) {
            BossDamageCap.quenchNearbyFireAndLava(sl, this, 3, 4, false);
        }
        if (arenaHome == null) {
            arenaHome = position();
        }
        if (!spawnYawSaved) {
            savedSpawnYaw = this.yBodyRot;
            entityData.set(DATA_BODY_YAW, this.yBodyRot);
            spawnYawSaved = true;
        }

        if (tripleLanceCooldown > 0) tripleLanceCooldown--;

        int st = getAnimState();
        int ticks = getStateTicks() + 1;
        entityData.set(DATA_STATE_TICKS, ticks);

        // Death dissolve sequence (3.0s = 60 ticks matching defeated animation)
        if (st == STATE_DEFEATED) {
            setDeltaMovement(Vec3.ZERO);
            bossEvent.setProgress(0.0F);
            deathTicks++;
            if (deathTicks % 3 == 0 && deathTicks <= 52) {
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.2D, getZ(), 18, 1.8D, 1.0D, 1.8D, 0.22D);
                sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.8D, getZ(), 12, 1.6D, 0.6D, 1.6D, 0.14D);
            }
            if (deathTicks == 20) {
                playWaterSurgeSfx(sl, getX(), getY(), getZ(), 1.15F, 0.88F);
            }
            if (deathTicks >= 60) {
                finishDeath(sl);
            }
            return;
        }

        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        LivingEntity target = findCombatTarget(sl);
        setTarget(target);
        entityData.set(DATA_HAS_TARGET, target != null);

        // Smooth server-side head gaze (target tracking or natural idle survey)
        if (st != STATE_DORMANT && st != STATE_DEFEATED && st != STATE_DIVE_TELEPORT) {
            double enhScale = isEnhanced() ? 1.35D : 1.0D;
            float desiredYaw = 0.0F;
            float desiredPitch = 0.0F;
            float maxStep;
            if (target != null) {
                Vec3 eye = target.getEyePosition();
                double dx = eye.x - getX();
                double dy = eye.y - (getY() + 5.1D * enhScale);
                double dz = eye.z - getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float worldYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                desiredYaw = Mth.clamp(Mth.wrapDegrees(worldYaw - this.yBodyRot), -42.0F, 42.0F);
                desiredPitch = Mth.clamp((float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG), -26.0F, 22.0F);
                maxStep = 9.0F;
            } else {
                if (--gazeTimer <= 0) {
                    gazeTimer = 45 + random.nextInt(51);
                    gazeTargetYaw = (random.nextFloat() * 2.0F - 1.0F) * 34.0F;
                    gazeTargetPitch = (random.nextFloat() * 2.0F - 1.0F) * 10.0F;
                }
                desiredYaw = gazeTargetYaw;
                desiredPitch = gazeTargetPitch;
                maxStep = 3.5F;
            }
            smoothHeadYaw = SmoothBossBodyControl.approachAngle(smoothHeadYaw, desiredYaw, maxStep);
            smoothHeadPitch += Mth.clamp(desiredPitch - smoothHeadPitch, -maxStep, maxStep) * 0.55F;
            entityData.set(DATA_HEAD_YAW, smoothHeadYaw);
            entityData.set(DATA_HEAD_PITCH, smoothHeadPitch);
        }

        // Dormant state waiting for challenger
        if (st == STATE_DORMANT) {
            setDeltaMovement(Vec3.ZERO);
            bossEvent.setVisible(false);
            if (target == null && getHealth() < getMaxHealth()) {
                setHealth(getMaxHealth());
            }
            if (target != null && distanceTo(target) <= WAKE_RANGE) {
                facePos(target.position(), 180.0F);
                setAnimState(STATE_INTRO);
                bossEvent.setVisible(true);
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.6D, getZ(), 64, 2.0D, 1.0D, 2.0D, 0.30D);
                playWaterSurgeSfx(sl, getX(), getY(), getZ(), 1.10F, 0.96F);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 1.4F, 0.75F);
            }
            return;
        }

        bossEvent.setVisible(target != null);

        // Intro (3.5s = 70 ticks)
        if (st == STATE_INTRO) {
            setDeltaMovement(Vec3.ZERO);
            if (target != null) facePos(target.position(), 18.0F);
            if (ticks == 14 || ticks == 24) {
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.8D, getZ(), 48, 2.0D, 1.6D, 2.0D, 0.25D);
                sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.2D, getZ(), 24, 1.6D, 1.0D, 1.6D, 0.14D);
            }
            if (ticks == 24) {
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 1.4F, 0.65F);
            }
            if (ticks >= 70) {
                attackCooldown = 16;
                summonHalfCooldown = 30; // Summon first Half-Tulpa quickly like Genshin intro
                setAnimState(STATE_IDLE);
            }
            return;
        }

        if (target != null) {
            returnHelper.reset();
            returnHelper.recordTargetPos(target.position());
        } else {
            double horizDist = Math.hypot(arenaHome.x - getX(), arenaHome.z - getZ());
            if (!returnHelper.isActive()) {
                returnHelper.beginSearch();
            }
            int phase = returnHelper.getPhase();
            if (phase == BossReturnHomeHelper.PHASE_SEARCH) {
                setDeltaMovement(getDeltaMovement().multiply(0.7D, 1.0D, 0.7D));
                returnHelper.tickSearch(horizDist);
                return;
            }
            BossReturnHomeHelper.tickGradualRegen(this, 0.06F);
            if (phase == BossReturnHomeHelper.PHASE_RETURN) {
                if (st != STATE_IDLE) setAnimState(STATE_IDLE);
                tickAntiTrapBlockBreak(sl, false);
                getNavigation().moveTo(arenaHome.x, arenaHome.y, arenaHome.z, 1.15D);
                if (!getNavigation().isInProgress() && horizDist > 2.5D) {
                    Vec3 back = arenaHome.subtract(position());
                    Vec3 step = new Vec3(back.x, 0.0D, back.z).normalize().scale(0.30D);
                    setDeltaMovement(step.x, getDeltaMovement().y, step.z);
                }
                returnHelper.checkReturnProgress(sl, this, arenaHome, horizDist, 2.5D);
                return;
            }
            if (phase == BossReturnHomeHelper.PHASE_SETTLE) {
                getNavigation().stop();
                setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
                entityData.set(DATA_BODY_YAW, this.yBodyRot);
                if (returnHelper.tickSettleYaw(this, savedSpawnYaw, 8.0F)) {
                    returnHelper.reset();
                    setEnhanced(false);
                    absorbingHalfUuid = null;
                    entityData.set(DATA_ABSORB_TARGET_ID, -1);
                    setHealth(getMaxHealth());
                    setAnimState(STATE_DORMANT);
                }
                return;
            }
        }

        // Arena leash check
        if (arenaHome != null && position().distanceTo(arenaHome) > ARENA_LEASH_RADIUS && st != STATE_DIVE_TELEPORT) {
            beginDiveTeleport(sl, arenaHome, -1);
            return;
        }

        // Periodic Half-Tulpa summoning (up to 3 active minions like Genshin Impact)
        if (target != null && st != STATE_ABSORB_HALF_TULPA && st != STATE_DIVE_TELEPORT
                && st != STATE_INTRO && st != STATE_DORMANT) {
            if (--summonHalfCooldown <= 0) {
                summonHalfCooldown = 230;
                List<HalfTulpaEntity> existing = getNearbyHalfTulpas(sl);
                if (existing.size() < 3) {
                    spawnHalfTulpa(sl, target);
                }
            }
        }

        // Anti-trap block breaking (matches RuinGuardEntity / GoldflameQucusaurEntity)
        if (target != null && st != STATE_DIVE_TELEPORT) {
            tickAntiTrapBlockBreak(sl, !hasLineOfSight(target));
        }

        // Dispatch active combat states
        switch (st) {
            case STATE_DIVE_TELEPORT -> tickDiveTeleport(sl, target, ticks);
            case STATE_FIST_STRIKE -> tickFistStrike(sl, target, ticks);
            case STATE_SPEAR_TOSS -> tickSpearToss(sl, target, ticks);
            case STATE_HAMMER_WHIRL -> tickHammerWhirl(sl, target, ticks);
            case STATE_SWORD_COMBO -> tickSwordCombo(sl, target, ticks);
            case STATE_TRIPLE_LANCESTRIKE -> tickTripleLancestrike(sl, target, ticks);
            case STATE_ABSORB_HALF_TULPA -> tickAbsorbHalfTulpa(sl, ticks);
            case STATE_ABSORB_INTERRUPTED -> tickAbsorbInterrupted(sl, ticks);
            default -> tickIdleAndChooseAttack(sl, target);
        }
    }

    private void tickIdleAndChooseAttack(ServerLevel sl, @Nullable LivingEntity target) {
        // Hydro Tulpa stays anchored on its vortex in combat — no awkward walking/sliding!
        getNavigation().stop();
        setDeltaMovement(getDeltaMovement().multiply(0.55D, 1.0D, 0.55D));
        if (attackCooldown > 0) attackCooldown--;
        if (target == null) return;

        // Smooth turn-in-place toward player (no 180-degree instant snaps)
        facePos(target.position(), 18.0F);
        if (attackCooldown > 0) return;

        double dist = distanceTo(target);

        // Priority 1: Absorb a living Half-Tulpa to enter Enhanced 1.35x phase
        if (!isEnhanced()) {
            List<HalfTulpaEntity> halves = getNearbyHalfTulpas(sl);
            if (!halves.isEmpty() && random.nextFloat() < 0.45F) {
                HalfTulpaEntity chosen = halves.get(0);
                absorbingHalfUuid = chosen.getUUID();
                entityData.set(DATA_ABSORB_TARGET_ID, chosen.getId());
                chosen.beginAbsorbedBy(this);
                setAnimState(STATE_ABSORB_HALF_TULPA);
                playSfx(sl, getX(), getY(), getZ(), SoundEvents.CONDUIT_ACTIVATE, 1.75F, 0.98F);
                return;
            }
        }

        // Anti-pillar & anti-hole / anti-LOS overrides (with anti-spam + dive repositioning)
        double dy = target.getY() - getY();
        boolean elevatedTarget = dy >= 3.0D;
        boolean hiddenOrBuried = !hasLineOfSight(target) || dy <= -2.0D;

        if (hiddenOrBuried) {
            if (tripleLanceCooldown <= 0 && lastAttackState != STATE_TRIPLE_LANCESTRIKE) {
                startSkill(STATE_TRIPLE_LANCESTRIKE, target);
            } else {
                Vec3 dest = computeDiveDestination(sl, target, 5.2D);
                int followUp = pickNonRepeatingSkill(new int[]{STATE_SWORD_COMBO, STATE_HAMMER_WHIRL, STATE_SPEAR_TOSS});
                beginDiveTeleport(sl, dest, followUp);
            }
            return;
        }
        if (elevatedTarget) {
            int ranged = pickNonRepeatingSkill(new int[]{STATE_SPEAR_TOSS, STATE_TRIPLE_LANCESTRIKE});
            startSkill(ranged, target);
            return;
        }

        // Genshin signature repositioning: Dive & Teleport when far, or periodically between combos
        boolean shouldDiveReposition = (dist > 13.5D && random.nextFloat() < 0.65F)
                || (attacksSinceDive >= 2 && random.nextFloat() < 0.60F);
        if (shouldDiveReposition) {
            boolean diveClose = (dist > 8.5D) || random.nextFloat() < 0.65F;
            Vec3 dest = computeDiveDestination(sl, target, diveClose ? 5.2D : 11.5D);
            int followUp;
            if (diveClose) {
                followUp = pickNonRepeatingSkill(new int[]{STATE_HAMMER_WHIRL, STATE_SWORD_COMBO, STATE_FIST_STRIKE});
            } else {
                followUp = pickNonRepeatingSkill(new int[]{STATE_SPEAR_TOSS, STATE_TRIPLE_LANCESTRIKE, STATE_SWORD_COMBO});
            }
            beginDiveTeleport(sl, dest, followUp);
            return;
        }

        // Choose distance-appropriate skill directly with strict anti-repeat guard
        int next;
        if (isEnhanced()) {
            if (dist > 10.0D) {
                next = pickNonRepeatingSkill(new int[]{STATE_SPEAR_TOSS, STATE_TRIPLE_LANCESTRIKE, STATE_HAMMER_WHIRL});
            } else if (dist > 6.2D) {
                next = pickNonRepeatingSkill(new int[]{STATE_HAMMER_WHIRL, STATE_SWORD_COMBO, STATE_SPEAR_TOSS});
            } else {
                next = pickNonRepeatingSkill(new int[]{STATE_SWORD_COMBO, STATE_HAMMER_WHIRL, STATE_FIST_STRIKE});
            }
        } else {
            if (dist > 11.0D) {
                next = pickNonRepeatingSkill(new int[]{STATE_SPEAR_TOSS, STATE_TRIPLE_LANCESTRIKE});
            } else if (dist > 6.2D) {
                next = pickNonRepeatingSkill(new int[]{STATE_SPEAR_TOSS, STATE_SWORD_COMBO, STATE_HAMMER_WHIRL});
            } else {
                next = pickNonRepeatingSkill(new int[]{STATE_FIST_STRIKE, STATE_SWORD_COMBO, STATE_HAMMER_WHIRL});
            }
        }
        if ((next == STATE_HAMMER_WHIRL || next == STATE_SWORD_COMBO) && dist > 9.5D) {
            Vec3 dest = computeDiveDestination(sl, target, 4.8D);
            beginDiveTeleport(sl, dest, next);
            return;
        }
        startSkill(next, target);
    }

    private int pickNonRepeatingSkill(int[] pool) {
        int fallback = pool[0];
        for (int attempt = 0; attempt < pool.length; attempt++) {
            int candidate = pool[comboCycle++ % pool.length];
            if (candidate == STATE_TRIPLE_LANCESTRIKE && tripleLanceCooldown > 0) {
                continue;
            }
            if (candidate != lastAttackState) {
                return candidate;
            }
            fallback = candidate;
        }
        // If all candidates were filtered by cooldown/repeat, pick first non-cooldown option
        for (int candidate : pool) {
            if (candidate != STATE_TRIPLE_LANCESTRIKE || tripleLanceCooldown <= 0) {
                return candidate;
            }
        }
        return fallback;
    }

    private void startSkill(int state, @Nullable LivingEntity target) {
        enhancedConsumedThisAttack = false;
        lastAttackState = state;
        attacksSinceDive++;
        if (state == STATE_TRIPLE_LANCESTRIKE) {
            // 130 ticks skill duration + 160 ticks post-skill cooldown (8s) so it can never be spammed
            tripleLanceCooldown = 290;
        }
        if (target != null) {
            facePos(target.position(), 35.0F);
            lockTelegraph(target.position());
        }
        setAnimState(state);
    }

    private double findSafeGroundY(ServerLevel sl, double x, double refY, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int baseY = Mth.floor(refY);
        int[] offsets = {0, 1, -1, 2, -2, 3, -3, 4, -4};
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy : offsets) {
            int y = baseY + dy;
            pos.set(bx, y - 1, bz);
            BlockState below = sl.getBlockState(pos);
            if (below.getCollisionShape(sl, pos).isEmpty()) continue;
            pos.set(bx, y, bz);
            if (!sl.getBlockState(pos).getCollisionShape(sl, pos).isEmpty()) continue;
            pos.set(bx, y + 1, bz);
            if (!sl.getBlockState(pos).getCollisionShape(sl, pos).isEmpty()) continue;
            return y;
        }
        return refY;
    }

    private Vec3 computeDiveDestination(ServerLevel sl, LivingEntity target, double desiredDist) {
        double baseAng = Math.atan2(getZ() - target.getZ(), getX() - target.getX());
        double jitter = (random.nextDouble() - 0.5D) * 1.4D;
        double ang = baseAng + jitter;
        double tx = target.getX() + Math.cos(ang) * desiredDist;
        double tz = target.getZ() + Math.sin(ang) * desiredDist;
        double refY = target.getY();
        if (arenaHome != null) {
            double dx = tx - arenaHome.x;
            double dz = tz - arenaHome.z;
            double horiz = Math.hypot(dx, dz);
            double maxR = ARENA_LEASH_RADIUS - 4.0D;
            if (horiz > maxR) {
                double scale = maxR / horiz;
                tx = arenaHome.x + dx * scale;
                tz = arenaHome.z + dz * scale;
            }
        }
        double ty = findSafeGroundY(sl, tx, refY, tz);
        return new Vec3(tx, ty, tz);
    }

    /**
     * Anti-trap block breaking (matching RuinGuardEntity / GoldflameQucusaurEntity):
     * shatters obstructing blocks intersecting the boss's hitbox when pinned against walls,
     * ceilings/bridges, or blocked from line-of-sight, respecting config and mobGriefing
     * while preserving BlockEntities, Bedrock, Obsidian, and the floor underneath.
     */
    private void tickAntiTrapBlockBreak(ServerLevel sl, boolean obstructed) {
        if (!TeyvatBossesConfig.get().enableBossBlockBreaking) return;
        if ((this.horizontalCollision || this.isInWall() || obstructed) && destroyBlocksTick <= 0) {
            destroyBlocksTick = 8;
        }
        if (destroyBlocksTick <= 0) return;
        destroyBlocksTick--;
        if (destroyBlocksTick != 0) return;
        breakIntersectingBlocks(sl, 0.45D, 0.25D);
    }

    private void breakIntersectingBlocks(ServerLevel sl, double horizInflate, double vertInflate) {
        if (!TeyvatBossesConfig.get().enableBossBlockBreaking) return;
        if (!sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        AABB box = getBoundingBox().inflate(horizInflate, vertInflate, horizInflate);
        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(getY());
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX);
        int maxY = Mth.floor(box.maxY);
        int maxZ = Mth.floor(box.maxZ);

        boolean brokeAny = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    BlockState state = sl.getBlockState(pos);
                    if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) continue;
                    float hardness = state.getDestroySpeed(sl, pos);
                    if (hardness < 0.0F || hardness >= 50.0F) continue;
                    if (sl.destroyBlock(pos, true, this)) {
                        brokeAny = true;
                    }
                }
            }
        }
        if (brokeAny) {
            sl.levelEvent(null, 1022, blockPosition(), 0);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 2.0D, getZ(), 28, 1.8D, 1.4D, 1.8D, 0.20D);
        }
    }

    private void beginDiveTeleport(ServerLevel sl, Vec3 dest, int followUpState) {
        this.diveDestination = dest;
        this.queuedAttackAfterDive = followUpState;
        this.attacksSinceDive = 0;
        setAnimState(STATE_DIVE_TELEPORT);
        sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.6D, getZ(), 54, 1.8D, 0.8D, 1.8D, 0.28D);
        playWaterSurgeSfx(sl, getX(), getY(), getZ(), 1.00F, 0.96F);
    }

    // Animation #3: dive_teleport (2.0s = 40 ticks; submerge 0..12, underwater relocate at t=18, erupt 24..40)
    private void tickDiveTeleport(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 10) {
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.3D, getZ(), 28, 1.6D, 0.4D, 1.6D, 0.12D);
        }
        if (ticks == 18 && diveDestination != null) {
            // Relocate smoothly underwater to tactical destination
            setPos(diveDestination.x, diveDestination.y, diveDestination.z);
            if (target != null) {
                facePos(target.position(), 180.0F);
            }
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.2D, getZ(), 24, 1.4D, 0.3D, 1.4D, 0.10D);
        }
        if (ticks == 25) {
            breakIntersectingBlocks(sl, 0.45D, 0.25D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.8D, getZ(), 68, 2.2D, 1.2D, 2.2D, 0.32D);
            playWaterSurgeSfx(sl, getX(), getY(), getZ(), 1.05F, 1.02F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.HOSTILE, 1.2F, 0.90F);
        }
        if (ticks > 25 && target != null) {
            facePos(target.position(), 16.0F);
        }
        if (ticks >= 40) {
            diveDestination = null;
            int queued = queuedAttackAfterDive;
            queuedAttackAfterDive = -1;
            if (queued >= 0 && target != null) {
                startSkill(queued, target);
            } else {
                attackCooldown = 10;
                setAnimState(STATE_IDLE);
            }
        }
    }

    // Animation #4: fist_strike (2.8s = 56 ticks; hit at t=26)
    private void tickFistStrike(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
        if (ticks < 22 && target != null) {
            facePos(target.position(), 18.0F);
            lockTelegraph(position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(3.4D)));
        }
        if (ticks == 26) {
            Vec3 hitPos = getSyncedTelegraphPos();
            dealHydroAoe(sl, hitPos, 4.4D, 15.0F, 0.72D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 0.6D, hitPos.z, 52, 2.0D, 1.0D, 2.0D, 0.28D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, hitPos.x, hitPos.y + 0.4D, hitPos.z, 22, 1.6D, 0.6D, 1.6D, 0.12D);
            playWaterSurgeSfx(sl, hitPos.x, hitPos.y, hitPos.z, 1.05F, 0.92F);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.2F, 0.75F);
        }
        if (ticks >= 56) {
            attackCooldown = 16;
            setAnimState(STATE_IDLE);
        }
    }

    private static final float SPEAR_REL_DEG_TO_RAD = (float) (Math.PI / 180.0D);

    /**
     * Exact deterministic 3D FK world-space grip position of {@code weapon_spear} at release
     * tick 36 ({@code t=1.80s}), mirroring {@code HydroTulpaRenderer} bone order and straight-wrist
     * shoulder+elbow aim weights ({@code torso x:-0.16, chest x:-0.16 y:-0.35, arm_r_upper x:-0.38 y:-0.65, arm_r_fore x:-0.30})
     * so spawned projectile matches the fist-held spear with zero offset.
     */
    public Vec3 computeSpearReleaseOrigin(double enhScale, float pitchDeg) {
        return computeSpearReleaseOrigin(enhScale, pitchDeg, 0.0F, this.yBodyRot);
    }

    public Vec3 computeSpearReleaseOrigin(double enhScale, float pitchDeg, float bodyYawDeg) {
        return computeSpearReleaseOrigin(enhScale, pitchDeg, 0.0F, bodyYawDeg);
    }

    public Vec3 computeSpearReleaseOrigin(double enhScale, float pitchDeg, float aimYawDeg, float bodyYawDeg) {
        double renderScale = 2.0D * enhScale;
        float pdel = pitchDeg * SPEAR_REL_DEG_TO_RAD;
        float ydel = aimYawDeg * SPEAR_REL_DEG_TO_RAD;
        Matrix4f m = new Matrix4f();
        m.rotateY((180.0F - bodyYawDeg) * SPEAR_REL_DEG_TO_RAD);
        m.scale((float) -renderScale, (float) -renderScale, (float) renderScale);
        m.translate(0.0F, -1.501F, 0.0F);
        // root
        m.translate(0.0F, 24.0F / 16.0F, 0.0F);
        // vortex_base at t=1.80s: dp = (0, 0.4, -1.0)
        m.translate(0.0F, (-2.0F - 0.4F) / 16.0F, -1.0F / 16.0F);
        // vortex_mid
        m.translate(0.0F, -8.0F / 16.0F, 0.0F);
        // torso at t=1.80s: dr = (-4, 4, -1), aim: rx -= pdel*0.16
        m.translate(0.0F, -6.5F / 16.0F, 1.0F / 16.0F);
        m.rotateZ(1.0F * SPEAR_REL_DEG_TO_RAD);
        m.rotateY(4.0F * SPEAR_REL_DEG_TO_RAD);
        m.rotateX(4.0F * SPEAR_REL_DEG_TO_RAD - pdel * 0.16F);
        // chest at t=1.80s: dr = (-4, 4, -1), aim: rx -= pdel*0.16, ry -= ydel*0.35
        m.translate(0.0F, -10.0F / 16.0F, -3.5F / 16.0F);
        m.rotateZ(1.0F * SPEAR_REL_DEG_TO_RAD);
        m.rotateY(4.0F * SPEAR_REL_DEG_TO_RAD - ydel * 0.35F);
        m.rotateX(4.0F * SPEAR_REL_DEG_TO_RAD - pdel * 0.16F);
        // arm_r_upper at t=1.80s: base rot z=-0.2618, dr = (78.0, -7.569, -18.0), aim: rx -= pdel*0.38, ry -= ydel*0.65
        m.translate(13.5F / 16.0F, -4.5F / 16.0F, 0.5F / 16.0F);
        m.rotateZ(-0.2618F + 18.0F * SPEAR_REL_DEG_TO_RAD);
        m.rotateY(-7.569F * SPEAR_REL_DEG_TO_RAD - ydel * 0.65F);
        m.rotateX(-78.0F * SPEAR_REL_DEG_TO_RAD - pdel * 0.38F);
        // arm_r_fore at t=1.80s: base rot x=-0.220, z=+0.2618, dr = (97.822, 0, 15), aim: rx -= pdel*0.30
        m.translate(0.0F, 12.2F / 16.0F, 0.0F);
        m.rotateZ(0.2618F - 15.0F * SPEAR_REL_DEG_TO_RAD);
        m.rotateX(-0.220F - 97.822F * SPEAR_REL_DEG_TO_RAD - pdel * 0.30F);
        // arm_r_hand at t=1.80s: dr = (0, 0, 0) — strictly straight wrist!
        m.translate(0.0F, 11.8F / 16.0F, 0.0F);
        // weapon_spear offset (-2.2, 4.9, -0.2)
        m.translate(-2.2F / 16.0F, 4.9F / 16.0F, -0.2F / 16.0F);
        Vector4f p = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(m);
        return position().add(p.x, p.y, p.z);
    }

    private float solveSpearAimPitchDeg(Vec3 origin, Vec3 aimPos, double speed, double gravity) {
        Vec3 toTarget = aimPos.subtract(origin);
        double horizDist = Math.hypot(toTarget.x, toTarget.z);
        double flightTicks = Mth.clamp(horizDist / speed, 1.0D, 45.0D);
        double vy = (toTarget.y / flightTicks) + 0.5D * gravity * flightTicks;
        return Mth.clamp((float) (Mth.atan2(vy, Math.max(1.0E-4D, speed)) * Mth.RAD_TO_DEG), -55.0F, 55.0F);
    }

    private float solveSpearAimYawOffsetDeg(Vec3 origin, Vec3 aimPos) {
        Vec3 toTarget = aimPos.subtract(origin);
        if (toTarget.horizontalDistanceSqr() <= 1.0E-4D) return 0.0F;
        float launchYDeg = (float) (Mth.atan2(toTarget.x, toTarget.z) * Mth.RAD_TO_DEG);
        return Mth.clamp(Mth.wrapDegrees(launchYDeg + yBodyRot), -28.0F, 28.0F);
    }

    // Animation #5: spear_toss (3.3s = 66 ticks; shoulder-held release at t=36 matching weapon_spear handoff)
    private void tickSpearToss(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        boolean enh = isEnhanced();
        double enhScale = enh ? 1.35D : 1.0D;
        double speed = enh ? 2.25D : 1.90D;
        double gravity = 0.022D;
        if (ticks < 36 && target != null) {
            facePos(target.position(), ticks < 35 ? 28.0F : 16.0F);
            lockTelegraph(target.position());
            Vec3 aimPos = target.position().add(0.0D, 0.45D, 0.0D);
            float prevPitch = getSyncedSpearAimPitch();
            float prevYaw = getSyncedSpearAimYaw();
            Vec3 origin1 = computeSpearReleaseOrigin(enhScale, prevPitch, prevYaw, this.yBodyRot);
            float pitch1 = solveSpearAimPitchDeg(origin1, aimPos, speed, gravity);
            float yaw1 = solveSpearAimYawOffsetDeg(origin1, aimPos);
            Vec3 origin2 = computeSpearReleaseOrigin(enhScale, pitch1, yaw1, this.yBodyRot);
            float aimPitch = solveSpearAimPitchDeg(origin2, aimPos, speed, gravity);
            float aimYaw = solveSpearAimYawOffsetDeg(origin2, aimPos);
            entityData.set(DATA_SPEAR_AIM_PITCH, aimPitch);
            entityData.set(DATA_SPEAR_AIM_YAW, aimYaw);
        }
        if (ticks == 10) {
            playSfx(sl, getX(), getY(), getZ(), SoundEvents.TRIDENT_RETURN, 1.55F, 1.12F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 0.75F, 1.15F);
        }
        if (ticks == 36) {
            if (target != null) {
                facePos(target.position(), 8.0F);
            }
            Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
            Vec3 aimPos = (target != null) ? target.position().add(0.0D, 0.45D, 0.0D) : getSyncedTelegraphPos().add(0.0D, 0.45D, 0.0D);
            float prevPitch = getSyncedSpearAimPitch();
            float prevYaw = getSyncedSpearAimYaw();
            Vec3 origin1 = computeSpearReleaseOrigin(enhScale, prevPitch, prevYaw, this.yBodyRot);
            float pitch1 = solveSpearAimPitchDeg(origin1, aimPos, speed, gravity);
            float yaw1 = solveSpearAimYawOffsetDeg(origin1, aimPos);
            Vec3 origin = computeSpearReleaseOrigin(enhScale, pitch1, yaw1, this.yBodyRot);
            float finalPitch = solveSpearAimPitchDeg(origin, aimPos, speed, gravity);
            float finalYaw = solveSpearAimYawOffsetDeg(origin, aimPos);
            entityData.set(DATA_SPEAR_AIM_PITCH, finalPitch);
            entityData.set(DATA_SPEAR_AIM_YAW, finalYaw);

            Vec3 toTarget = aimPos.subtract(origin);
            double horizDist = Math.hypot(toTarget.x, toTarget.z);
            double flightTicks = Mth.clamp(horizDist / speed, 1.0D, 45.0D);
            double vx = horizDist > 1.0E-4D ? (toTarget.x / horizDist) * speed : fwd.x * speed;
            double vz = horizDist > 1.0E-4D ? (toTarget.z / horizDist) * speed : fwd.z * speed;
            double vy = (toTarget.y / flightTicks) + 0.5D * gravity * flightTicks;
            float yRot = (float) (Mth.atan2(vx, vz) * Mth.RAD_TO_DEG);
            float xRot = (float) (Mth.atan2(vy, Math.hypot(vx, vz)) * Mth.RAD_TO_DEG);

            HydroSpearProjectileEntity spear = new HydroSpearProjectileEntity(TeyvatBossesEntities.hydroSpear(), sl, this, enh);
            spear.moveTo(origin.x, origin.y, origin.z, yRot, xRot);
            spear.setDeltaMovement(vx, vy, vz);
            spear.hasImpulse = true;
            sl.addFreshEntity(spear);

            sl.sendParticles(ParticleTypes.SPLASH, origin.x, origin.y, origin.z, 32, 0.75D, 0.75D, 0.75D, 0.25D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, origin.x, origin.y, origin.z, 18, 0.6D, 0.6D, 0.6D, 0.14D);
            playSfx(sl, origin.x, origin.y, origin.z, SoundEvents.TRIDENT_THROW, 1.85F, enh ? 0.90F : 1.02F);
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.HOSTILE, 1.25F, enh ? 0.85F : 1.05F);
            if (enh) enhancedConsumedThisAttack = true;
        }
        if (ticks == 54 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 66) {
            entityData.set(DATA_SPEAR_AIM_PITCH, 0.0F);
            entityData.set(DATA_SPEAR_AIM_YAW, 0.0F);
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 18;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #6: hammer_whirl (5.8s = 116 ticks; 3-hit sequence with approach glides & custom water SFX:
    // diagonal whirl #1 at t=39, diagonal whirl #2 at t=61, overhead heavy slam at t=86)
    private void tickHammerWhirl(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        boolean enh = isEnhanced();
        if (target != null && ticks >= 8 && ticks <= 31) {
            glideApproachTarget(target, enh ? 5.0D : 4.2D, 0.26D);
        } else if (target != null && ((ticks >= 32 && ticks <= 46) || (ticks >= 52 && ticks <= 68))) {
            glideApproachTarget(target, 3.6D, 0.34D);
        } else if (target != null && ticks >= 69 && ticks <= 83) {
            glideApproachTarget(target, enh ? 4.8D : 4.2D, 0.30D);
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.45D, 1.0D, 0.45D));
        }

        // Track target only during windup and overhead lift; lock yaw during fast 360-degree whirl bursts
        if ((ticks < 30 || (ticks >= 68 && ticks < 82)) && target != null) {
            facePos(target.position(), 18.0F);
            lockTelegraph(position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(enh ? 4.8D : 4.2D)));
        }

        if (ticks == 8) {
            SoundEvent windupSfx = TeyvatBossesSounds.hydroHammerWhirlWindup();
            if (windupSfx != null) {
                sl.playSound(null, getX(), getY(), getZ(), windupSfx, SoundSource.HOSTILE, 1.55F, 0.95F);
            }
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 0.9F, 0.72F);
        }
        if (ticks == 35 || ticks == 57) {
            SoundEvent slashSfx = TeyvatBossesSounds.hydroHammerWhirlSlash();
            if (slashSfx != null) {
                sl.playSound(null, getX(), getY(), getZ(), slashSfx, SoundSource.HOSTILE, 1.75F, ticks == 35 ? 0.98F : 0.86F);
            }
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.HOSTILE, 1.25F, 0.85F);
        }
        if (ticks == 39) {
            double rad = enh ? 7.6D : 6.2D;
            dealHydroAoe(sl, position(), rad, enh ? 16.0F : 12.0F, 0.62D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.9D, getZ(), 68, rad * 0.5D, 0.8D, rad * 0.5D, 0.32D);
            spawnWaterArcSpray(sl, rad, 2.3D, 250.0F, 34);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.55F, 0.74F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.4F, 0.90F);
        } else if (ticks == 61) {
            double rad = enh ? 8.2D : 6.8D;
            dealHydroAoe(sl, position(), rad, enh ? 18.0F : 13.5F, 0.72D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.0D, getZ(), 84, rad * 0.52D, 0.95D, rad * 0.52D, 0.36D);
            spawnWaterArcSpray(sl, rad, 2.6D, 265.0F, 34);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.7F, 0.64F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.55F, 0.82F);
        } else if (ticks == 86) {
            hammerWaveOrigin = position();
            hammerWaveDir = Vec3.directionFromRotation(0.0F, yBodyRot);
            hammerWaveEnhanced = enh;
            hammerWaveHitIds.clear();
            Vec3 slamPos = getSyncedTelegraphPos();
            double rad = enh ? 8.0D : 6.4D;
            dealHydroAoe(sl, slamPos, rad, enh ? 24.0F : 18.0F, 1.00D);
            sl.sendParticles(ParticleTypes.SPLASH, slamPos.x, slamPos.y + 0.7D, slamPos.z, 110, rad * 0.48D, 1.7D, rad * 0.48D, 0.38D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, slamPos.x, slamPos.y + 0.5D, slamPos.z, 46, rad * 0.38D, 0.95D, rad * 0.38D, 0.18D);
            SoundEvent slamSfx = TeyvatBossesSounds.hydroHammerSlam();
            if (slamSfx != null) {
                sl.playSound(null, slamPos.x, slamPos.y, slamPos.z, slamSfx, SoundSource.HOSTILE, 1.9F, 0.92F);
            }
            sl.playSound(null, slamPos.x, slamPos.y, slamPos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.80F);
            sl.playSound(null, slamPos.x, slamPos.y, slamPos.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.75F, 0.68F);
            if (enh) enhancedConsumedThisAttack = true;
        } else if (ticks == 89 || ticks == 92 || ticks == 95 || ticks == 98 || ticks == 101) {
            int step = (ticks - 89) / 3;
            double dist = 7.2D + step * 2.9D;
            double wx = hammerWaveOrigin.x + hammerWaveDir.x * dist;
            double wz = hammerWaveOrigin.z + hammerWaveDir.z * dist;
            double wy = findSafeGroundY(sl, wx, hammerWaveOrigin.y, wz);
            double waveRad = hammerWaveEnhanced ? 4.4D : 3.5D;
            float waveDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, hammerWaveEnhanced ? 19.0F : 14.0F);
            AABB wBox = new AABB(wx - waveRad, wy - 1.5D, wz - waveRad, wx + waveRad, wy + 3.6D, wz + waveRad);
            for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, wBox)) {
                if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
                if (!living.isAlive() || hammerWaveHitIds.contains(living.getUUID())) continue;
                if (horizDistToAABB(wx, wz, living.getBoundingBox()) > waveRad) continue;
                hammerWaveHitIds.add(living.getUUID());
                StavesElementBridge.dealElementalDamage(living, this, "HYDRO", waveDmg, 1.0F, false, 0.30F);
                BossPhysicsHelper.applyKnockbackImpulse(living, hammerWaveDir.x * 0.78D, 0.46D, hammerWaveDir.z * 0.78D, true);
            }
            playWaterSurgeSfx(sl, wx, wy, wz, 1.05F + step * 0.05F, 0.96F - step * 0.05F);
            sl.playSound(null, wx, wy, wz, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.15F, 0.92F - step * 0.05F);
            sl.playSound(null, wx, wy, wz, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.25F, 0.90F - step * 0.05F);
        }
        if (ticks == 104 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 116) {
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 20;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #7: sword_combo (4.6s = 92 ticks; diagonal sweep at t=30, giant overhead wave cleave at t=57)
    private void tickSwordCombo(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        boolean enh = isEnhanced();
        if (target != null && ticks >= 12 && ticks <= 30) {
            glideApproachTarget(target, enh ? 5.2D : 4.4D, 0.30D);
        } else if (target != null && ticks >= 38 && ticks <= 56) {
            glideApproachTarget(target, enh ? 5.6D : 4.8D, 0.34D);
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.45D, 1.0D, 0.45D));
        }
        if ((ticks < 25 || (ticks >= 36 && ticks < 52)) && target != null) {
            facePos(target.position(), 16.0F);
        }
        if (ticks == 10) {
            playSfx(sl, getX(), getY(), getZ(), SoundEvents.TRIDENT_RETURN, 1.55F, 1.04F);
        }
        if (ticks == 28 || ticks == 55) {
            SoundEvent slashSfx = TeyvatBossesSounds.hydroHammerWhirlSlash();
            if (slashSfx != null) {
                sl.playSound(null, getX(), getY(), getZ(), slashSfx, SoundSource.HOSTILE, 1.35F, ticks == 28 ? 1.15F : 0.96F);
            }
        }
        if (ticks == 30) {
            Vec3 hitPos = position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(3.6D));
            dealArcDamage(sl, enh ? 9.2D : 7.6D, 175.0F, enh ? 19.0F : 14.5F, 0.65D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 1.0D, hitPos.z, 54, 2.2D, 1.0D, 2.2D, 0.28D);
            spawnWaterArcSpray(sl, enh ? 8.2D : 6.8D, 2.6D, 175.0F, 24);
            playWaterSlashSfx(sl, hitPos.x, hitPos.y, hitPos.z, 1.10F, 0.96F);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.25F, 1.05F);
        } else if (ticks == 57) {
            swordWaveOrigin = position();
            swordWaveDir = Vec3.directionFromRotation(0.0F, yBodyRot);
            swordWaveHitIds.clear();
            Vec3 hitPos = swordWaveOrigin.add(swordWaveDir.scale(4.6D));
            lockTelegraph(hitPos);
            double rad = enh ? 5.4D : 4.4D;
            dealArcAndForwardWaveDamage(sl, hitPos, enh ? 10.6D : 8.8D, 195.0F, rad, enh ? 23.0F : 16.5F, 0.90D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 1.1D, hitPos.z, 86, rad * 0.50D, 1.5D, rad * 0.50D, 0.36D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, hitPos.x, hitPos.y + 0.8D, hitPos.z, 34, rad * 0.38D, 0.85D, rad * 0.38D, 0.16D);
            spawnWaterArcSpray(sl, enh ? 9.4D : 7.8D, 3.0D, 195.0F, 30);
            playWaterSlashSfx(sl, hitPos.x, hitPos.y, hitPos.z, 1.15F, 0.88F);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.65F, 0.72F);
            if (enh) enhancedConsumedThisAttack = true;
        } else if (ticks == 60 || ticks == 63 || ticks == 66 || ticks == 69 || ticks == 72) {
            int step = (ticks - 60) / 3;
            double dist = 6.2D + step * 2.6D;
            double wx = swordWaveOrigin.x + swordWaveDir.x * dist;
            double wz = swordWaveOrigin.z + swordWaveDir.z * dist;
            double wy = findSafeGroundY(sl, wx, swordWaveOrigin.y, wz);
            Vec3 wavePos = new Vec3(wx, wy, wz);
            double waveRad = enh ? 3.8D : 3.0D;
            float waveDmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, enh ? 16.0F : 11.5F);
            AABB wBox = new AABB(wx - waveRad, wy - 1.5D, wz - waveRad, wx + waveRad, wy + 3.2D, wz + waveRad);
            for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, wBox)) {
                if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
                if (!living.isAlive() || swordWaveHitIds.contains(living.getUUID())) continue;
                if (horizDistToAABB(wx, wz, living.getBoundingBox()) > waveRad) continue;
                swordWaveHitIds.add(living.getUUID());
                StavesElementBridge.dealElementalDamage(living, this, "HYDRO", waveDmg, 1.0F, false, 0.30F);
                BossPhysicsHelper.applyKnockbackImpulse(living, swordWaveDir.x * 0.65D, 0.38D, swordWaveDir.z * 0.65D, true);
            }
            playWaterSurgeSfx(sl, wx, wy, wz, 0.95F + step * 0.05F, 1.08F - step * 0.05F);
            sl.playSound(null, wx, wy, wz, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.05F, 0.96F - step * 0.05F);
        }
        if (ticks == 76 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 92) {
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 18;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #8: triple_lancestrike (6.5s = 130 ticks; spawns 3 sky lances at t=24, detonates all at t=86!)
    private void tickTripleLancestrike(ServerLevel sl, @Nullable LivingEntity target, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks < 82 && target != null) {
            facePos(target.position(), 12.0F);
        }
        if (ticks == 24) {
            Vec3 center = (target != null) ? target.position() : position();
            double baseAng = Math.atan2(center.z - getZ(), center.x - getX());
            double fwdX = Math.cos(baseAng);
            double fwdZ = Math.sin(baseAng);
            double perpX = -fwdZ;
            double perpZ = fwdX;
            double cx = center.x + fwdX * 1.6D;
            double cz = center.z + fwdZ * 1.6D;
            double cy = findSafeGroundY(sl, cx, center.y, cz);

            HydroSkyLanceEntity centerLance = TeyvatBossesEntities.hydroSkyLance().create(sl);
            if (centerLance != null) {
                centerLance.setOwner(this);
                centerLance.setTrackingTarget(target, 0.0D, 0.0D, 0.15D);
                centerLance.moveTo(cx, cy, cz, 0.0F, 0.0F);
                sl.addFreshEntity(centerLance);

                for (int i = 0; i < 2; i++) {
                    double sideSign = (i == 0) ? 1.0D : -1.0D;
                    double offX = perpX * (sideSign * 6.4D) - fwdX * 1.4D;
                    double offZ = perpZ * (sideSign * 6.4D) - fwdZ * 1.4D;
                    double lx = cx + offX;
                    double lz = cz + offZ;
                    double ly = findSafeGroundY(sl, lx, center.y, lz);
                    HydroSkyLanceEntity sideLance = TeyvatBossesEntities.hydroSkyLance().create(sl);
                    if (sideLance != null) {
                        sideLance.setOwner(this);
                        sideLance.setFollowLeader(centerLance, offX, offZ);
                        sideLance.moveTo(lx, ly, lz, 0.0F, 0.0F);
                        sl.addFreshEntity(sideLance);
                    }
                }
            }
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.8D, getZ(), 48, 2.0D, 0.8D, 2.0D, 0.25D);
            playSfx(sl, getX(), getY(), getZ(), SoundEvents.TRIDENT_THUNDER, 1.65F, 1.04F);
        }
        // Genshin parity: no periodic DoT while the 3 sky lances hover — damage only triggers on slam impact (tick 86)
        // Synchronized double-fist slam detonation (24 + HydroSkyLanceEntity.DETONATE_TICK(62) == 86!)
        if (ticks == 86) {
            dealHydroAoe(sl, position(), 5.5D, 20.0F, 0.95D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.9D, getZ(), 92, 3.0D, 1.5D, 3.0D, 0.36D);
            playSkyLanceImpactSfx(sl, getX(), getY(), getZ(), 1.15F, 0.92F);
        }
        if (ticks >= 130) {
            attackCooldown = 26;
            tripleLanceCooldown = 160;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #9: absorb_half_tulpa (4.8s = 96 ticks; absorbs at t=50 while HalfTulpaEntity stays alive until t=64!)
    private void tickAbsorbHalfTulpa(ServerLevel sl, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks >= 3 && ticks < 50) {
            // Immediately interrupt & stagger the moment the player shatters/kills the Half-Tulpa!
            Entity tracked = (absorbingHalfUuid != null) ? sl.getEntity(absorbingHalfUuid) : null;
            if (!(tracked instanceof HalfTulpaEntity half) || !half.isAlive()) {
                triggerAbsorbInterrupted(sl);
                return;
            }
        }
        if (ticks == 50) {
            boolean absorbed = false;
            if (absorbingHalfUuid != null && sl.getEntity(absorbingHalfUuid) instanceof HalfTulpaEntity half && half.isAlive()) {
                half.discard();
                absorbed = true;
            }
            absorbingHalfUuid = null;
            entityData.set(DATA_ABSORB_TARGET_ID, -1);
            if (absorbed) {
                heal(getMaxHealth() * 0.08F);
                setEnhanced(true);
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.8D, getZ(), 85, 2.4D, 1.8D, 2.4D, 0.34D);
                playSfx(sl, getX(), getY(), getZ(), SoundEvents.CONDUIT_ATTACK_TARGET, 1.85F, 0.88F);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 1.4F, 0.75F);
            } else {
                triggerAbsorbInterrupted(sl);
                return;
            }
        }
        if (ticks >= 96) {
            attackCooldown = 14;
            setAnimState(STATE_IDLE);
        }
    }

    private void triggerAbsorbInterrupted(ServerLevel sl) {
        absorbingHalfUuid = null;
        entityData.set(DATA_ABSORB_TARGET_ID, -1);
        sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.6D, getZ(), 64, 1.8D, 1.2D, 1.8D, 0.28D);
        sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.4D, getZ(), 28, 1.4D, 1.0D, 1.4D, 0.14D);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.5F, 0.82F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_HURT, SoundSource.HOSTILE, 1.2F, 0.78F);
        setAnimState(STATE_ABSORB_INTERRUPTED);
    }

    // Animation #11: absorb_interrupted (1.6s = 32 ticks; Ruin-Guard-style stagger & punish window)
    private void tickAbsorbInterrupted(ServerLevel sl, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks >= 32) {
            attackCooldown = 22;
            setAnimState(STATE_IDLE);
        }
    }

    private void spawnHalfTulpa(ServerLevel sl, LivingEntity target) {
        double ang = random.nextDouble() * Math.PI * 2.0D;
        double dist = 5.5D + random.nextDouble() * 3.5D;
        Vec3 pos = new Vec3(getX() + Math.cos(ang) * dist, getY(), getZ() + Math.sin(ang) * dist);
        HalfTulpaEntity half = TeyvatBossesEntities.halfTulpa().create(sl);
        if (half != null) {
            half.moveTo(pos.x, pos.y, pos.z, yBodyRot, 0.0F);
            half.setParentBoss(this);
            sl.addFreshEntity(half);
            sl.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y + 0.6D, pos.z, 36, 1.0D, 0.7D, 1.0D, 0.18D);
            playSfx(sl, pos.x, pos.y, pos.z, SoundEvents.PLAYER_SPLASH, 1.45F, 1.12F);
        }
    }

    private List<HalfTulpaEntity> getNearbyHalfTulpas(ServerLevel sl) {
        AABB box = getBoundingBox().inflate(32.0D);
        return sl.getEntitiesOfClass(HalfTulpaEntity.class, box, LivingEntity::isAlive);
    }

    private static double horizDistToAABB(double ox, double oz, AABB bb) {
        double cx = Mth.clamp(ox, bb.minX, bb.maxX);
        double cz = Mth.clamp(oz, bb.minZ, bb.maxZ);
        return Math.hypot(ox - cx, oz - cz);
    }

    private void glideApproachTarget(LivingEntity target, double desiredMinDist, double maxSpeed) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double d = Math.hypot(dx, dz);
        if (d <= desiredMinDist || d < 0.05D) {
            setDeltaMovement(getDeltaMovement().multiply(0.55D, 1.0D, 0.55D));
            return;
        }
        double nx = getX() + (dx / d) * maxSpeed;
        double nz = getZ() + (dz / d) * maxSpeed;
        if (arenaHome != null && Math.hypot(nx - arenaHome.x, nz - arenaHome.z) > ARENA_LEASH_RADIUS - 2.0D) {
            setDeltaMovement(getDeltaMovement().multiply(0.55D, 1.0D, 0.55D));
            return;
        }
        double spd = Math.min(maxSpeed, (d - desiredMinDist) * 0.35D);
        setDeltaMovement((dx / d) * spd, getDeltaMovement().y, (dz / d) * spd);
    }

    private void dealHydroAoe(ServerLevel sl, Vec3 center, double radius, float baseDmg, double knockback) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        AABB box = new AABB(center.x - radius, center.y - 2.0D, center.z - radius, center.x + radius, center.y + 4.5D, center.z + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (horizDistToAABB(center.x, center.z, living.getBoundingBox()) <= radius) {
                StavesElementBridge.dealElementalDamage(living, this, "HYDRO", dmg, 1.0F, false, 0.32F);
                Vec3 push = living.position().subtract(center);
                Vec3 horiz = new Vec3(push.x, 0.0D, push.z);
                if (horiz.lengthSqr() > 1.0E-4D) {
                    horiz = horiz.normalize().scale(knockback);
                    BossPhysicsHelper.applyKnockbackImpulse(living, horiz.x, 0.36D, horiz.z, true);
                }
            }
        }
    }

    /** Directional frontal arc hitbox for sweeping sword cleaves. */
    private void dealArcDamage(ServerLevel sl, double radius, float arcDeg, float baseDmg, double knockback) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        double cosHalfArc = Math.cos(Math.toRadians(arcDeg * 0.5D));
        AABB box = getBoundingBox().inflate(radius, 3.0D, radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            double edgeDist = horizDistToAABB(getX(), getZ(), living.getBoundingBox());
            if (edgeDist > radius) continue;
            Vec3 to = living.position().subtract(position());
            double horizDistSq = to.x * to.x + to.z * to.z;
            if (edgeDist > 2.6D && horizDistSq > 1.0E-4D) {
                double inv = 1.0D / Math.sqrt(horizDistSq);
                double dot = (to.x * inv) * forward.x + (to.z * inv) * forward.z;
                if (dot < cosHalfArc) continue;
            }
            StavesElementBridge.dealElementalDamage(living, this, "HYDRO", dmg, 1.0F, false, 0.32F);
            Vec3 horiz = new Vec3(to.x, 0.0D, to.z);
            if (horiz.lengthSqr() > 1.0E-4D) {
                horiz = horiz.normalize().scale(knockback);
                BossPhysicsHelper.applyKnockbackImpulse(living, horiz.x, 0.36D, horiz.z, true);
            }
        }
    }

    /** Combined frontal cleave arc + forward impact wave without double-hitting the same target. */
    private void dealArcAndForwardWaveDamage(ServerLevel sl, Vec3 waveCenter, double arcRadius, float arcDeg,
                                             double waveRadius, float baseDmg, double knockback) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        double cosHalfArc = Math.cos(Math.toRadians(arcDeg * 0.5D));
        double queryR = Math.max(arcRadius, waveRadius + 5.0D);
        AABB box = getBoundingBox().inflate(queryR, 3.5D, queryR);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            double edgeDist = horizDistToAABB(getX(), getZ(), living.getBoundingBox());
            Vec3 to = living.position().subtract(position());
            double horizDistSq = to.x * to.x + to.z * to.z;
            boolean inArc = edgeDist <= arcRadius && (edgeDist <= 2.6D || horizDistSq <= 1.0E-4D
                    || ((to.x / Math.sqrt(horizDistSq)) * forward.x + (to.z / Math.sqrt(horizDistSq)) * forward.z) >= cosHalfArc);
            boolean inWave = horizDistToAABB(waveCenter.x, waveCenter.z, living.getBoundingBox()) <= waveRadius;
            if (!inArc && !inWave) continue;
            StavesElementBridge.dealElementalDamage(living, this, "HYDRO", dmg, 1.0F, false, 0.32F);
            Vec3 horiz = new Vec3(to.x, 0.0D, to.z);
            if (horiz.lengthSqr() > 1.0E-4D) {
                horiz = horiz.normalize().scale(knockback);
                BossPhysicsHelper.applyKnockbackImpulse(living, horiz.x, 0.38D, horiz.z, true);
            }
        }
    }

    private void finishDeath(ServerLevel sl) {
        for (HalfTulpaEntity half : getNearbyHalfTulpas(sl)) {
            half.discard();
        }
        if (!blossomSpawned) {
            blossomSpawned = true;
            Vec3 dropPos = (arenaHome != null) ? arenaHome : position();
            TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_HYDRO_TULPA, dropPos.add(0.0D, 0.4D, 0.0D), yBodyRot);
        }
        bossEvent.removeAllPlayers();
        super.die(lastDeathCause != null ? lastDeathCause : damageSources().generic());
        discard();
    }

    private boolean isValidCombatTarget(@Nullable LivingEntity le) {
        if (le == null || !le.isAlive() || le == this
                || le instanceof HydroTulpaEntity || le instanceof HalfTulpaEntity
                || DeviceEnergyHelper.isIncapacitatedNonThreat(le)) {
            return false;
        }
        if (le instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        return le.distanceToSqr(this) <= AGGRO_RANGE * AGGRO_RANGE;
    }

    @Nullable
    private LivingEntity resolveAttacker(DamageSource source) {
        return BossPhysicsHelper.resolveCombatAttacker(source, this::isValidCombatTarget);
    }

    @Nullable
    private LivingEntity findCombatTarget(ServerLevel sl) {
        Player bestPlayer = null;
        double bestDist = AGGRO_RANGE * AGGRO_RANGE;
        for (Player p : sl.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestDist) {
                bestDist = d;
                bestPlayer = p;
            }
        }
        if (bestPlayer != null) return bestPlayer;

        LivingEntity cur = getTarget();
        if (isValidCombatTarget(cur)) return cur;

        LivingEntity lastAttacker = getLastHurtByMob();
        if (isValidCombatTarget(lastAttacker)) return lastAttacker;

        List<Mob> aggroMobs = sl.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(AGGRO_RANGE),
                m -> isValidCombatTarget(m) && m.getTarget() == this);
        Mob closestMob = null;
        double bestMobDist = AGGRO_RANGE * AGGRO_RANGE;
        for (Mob m : aggroMobs) {
            double d = m.distanceToSqr(this);
            if (d < bestMobDist) {
                bestMobDist = d;
                closestMob = m;
            }
        }
        return closestMob;
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        return 0.0F;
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
        entityData.set(DATA_BODY_YAW, next);
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PLAYER_SPLASH; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_SPLASH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (arenaHome != null) {
            tag.putDouble("HomeX", arenaHome.x);
            tag.putDouble("HomeY", arenaHome.y);
            tag.putDouble("HomeZ", arenaHome.z);
        }
        tag.putBoolean("Enhanced", isEnhanced());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            arenaHome = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
        }
        setEnhanced(tag.getBoolean("Enhanced"));
    }

    private void spawnWaterArcSpray(ServerLevel sl, double radius, double heightY, float arcDeg, int points) {
        float halfRad = (arcDeg * 0.5F) * Mth.DEG_TO_RAD;
        float baseYaw = (yBodyRot + 90.0F) * Mth.DEG_TO_RAD;
        for (int i = 0; i < points; i++) {
            float f = (float) i / Math.max(1, points - 1);
            float ang = baseYaw - halfRad + f * (halfRad * 2.0F);
            double px = getX() + Math.cos(ang) * radius;
            double pz = getZ() + Math.sin(ang) * radius;
            double py = getY() + heightY + Math.sin(f * Math.PI) * 0.8D;
            sl.sendParticles(ParticleTypes.SPLASH, px, py, pz, 4, 0.25D, 0.25D, 0.25D, 0.16D);
            if (i % 2 == 0) {
                sl.sendParticles(ParticleTypes.FALLING_WATER, px, py, pz, 2, 0.20D, 0.20D, 0.20D, 0.08D);
            }
        }
    }


    @Override
    public void push(Entity entity) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public void knockback(double strength, double x, double z) {}

    private void playSfx(ServerLevel sl, double x, double y, double z, SoundEvent sound, float vol, float pitch) {
        sl.playSound(null, x, y, z, sound, SoundSource.HOSTILE, vol, TeyvatBossesSounds.varyPitch(sl, pitch));
    }

    private void playWaterSurgeSfx(ServerLevel sl, double x, double y, double z, float scale, float pitchMul) {
        playSfx(sl, x, y, z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.25F * scale, 0.78F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.TRIDENT_RIPTIDE_3, 1.05F * scale, 0.72F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.CONDUIT_ACTIVATE, 0.65F * scale, 0.82F * pitchMul);
    }

    private void playWaterSlashSfx(ServerLevel sl, double x, double y, double z, float scale, float pitchMul) {
        playSfx(sl, x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, 1.20F * scale, 0.72F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.TRIDENT_RIPTIDE_2, 1.00F * scale, 0.92F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.GENERIC_SPLASH, 0.85F * scale, 0.88F * pitchMul);
    }

    private void playSkyLanceImpactSfx(ServerLevel sl, double x, double y, double z, float scale, float pitchMul) {
        playSfx(sl, x, y, z, SoundEvents.TRIDENT_THUNDER, 0.90F * scale, 1.08F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.25F * scale, 0.66F * pitchMul);
        playSfx(sl, x, y, z, SoundEvents.GENERIC_EXPLODE, 0.90F * scale, 0.72F * pitchMul);
    }

    @Override
    public boolean displayFireAnimation() {
        // Hide oversized vanilla fire overlay on large boss bodies while preserving internal burning & Pyro states.
        return false;
    }
}
