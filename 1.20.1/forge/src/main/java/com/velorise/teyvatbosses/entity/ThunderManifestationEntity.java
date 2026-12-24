package com.velorise.teyvatbosses.entity;


import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;
import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Boss #8: Thunder Manifestation — Aerial Electro Spirit of Amakumo Peak (The End).
 * Drives all 17 synchronized clips in {@code animations/thunder_manifestation.bbmodel}.
 */
public class ThunderManifestationEntity extends PathfinderMob {

    public static final String BOSS_ID = "thunder_manifestation";

    public static final int STATE_DORMANT            = 0;
    public static final int STATE_WAKE_UP            = 1;
    public static final int STATE_HOVER_IDLE         = 2;
    public static final int STATE_LIGHTNING_PROBES   = 3;
    public static final int STATE_LOCK_ON_ROAR       = 4;
    public static final int STATE_SLICING_STORM      = 5;
    public static final int STATE_WINGSLASH_LEFT     = 6;
    public static final int STATE_WINGSLASH_RIGHT    = 7;
    public static final int STATE_SUNDERING_PLUMES   = 8;
    public static final int STATE_WALLS_OF_LIGHTNING = 9;
    public static final int STATE_HOMING_CAGE_CAST   = 10;
    public static final int STATE_DIVE_BOMB          = 11;
    public static final int STATE_TORRENTIAL_DESCENT = 12;
    public static final int STATE_BLINK              = 13;
    public static final int STATE_DEATH_COLLAPSE     = 14;
    public static final int STATE_PROBE_ACTIVATE     = 15;
    public static final int STATE_GROUND_REPULSE     = 16;

    private static final double ARENA_LEASH_RADIUS = 30.0D;
    private static final double WAKE_RANGE         = 11.5D;
    private static final double AGGRO_RANGE        = 34.0D;
    private static final double HOVER_HEIGHT       = 1.35D;

    private static final EntityDataAccessor<Integer> DATA_ANIM_STATE =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE_TICKS =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ENRAGED =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TELE_X =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Y =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_Z =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELE_YAW =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_LOCKED_TARGET_ID =
            SynchedEntityData.defineId(ThunderManifestationEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent;
    private final BossDamageCap damageCap = new BossDamageCap();
    private Vec3 arenaHome = null;
    private int attackCooldown = 36;
    private int lastAttackState = -1;
    private int deathTicks = 0;
    private boolean blossomSpawned = false;
    private Vec3 dashDir = Vec3.ZERO;
    private Vec3 blinkTarget = Vec3.ZERO;
    private Vec3 torrentialTarget = Vec3.ZERO;
    private boolean wingslashComboQueued = false;
    private int phase1Step = 0;
    private int phase2Step = 0;
    private int pendingPostBlinkState = -1;
    @Nullable
    private DamageSource lastDeathCause = null;

    public ThunderManifestationEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.xpReward = 280;
        this.setNoGravity(true);
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
        this.bossEvent.setDarkenScreen(false);
        this.bossEvent.setVisible(false);
        this.setPersistenceRequired();
        TeyvatBossesConfig.applyBossScaling(this, BOSS_ID);
        if (!level.isClientSide()) {
            StavesElementBridge.setInnateElement(this, "ELECTRO");
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 520.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIM_STATE, STATE_DORMANT);
        this.entityData.define(DATA_STATE_TICKS, 0);
        this.entityData.define(DATA_ENRAGED, false);
        this.entityData.define(DATA_HAS_TARGET, false);
        this.entityData.define(DATA_TELE_X, 0.0F);
        this.entityData.define(DATA_TELE_Y, 0.0F);
        this.entityData.define(DATA_TELE_Z, 0.0F);
        this.entityData.define(DATA_TELE_YAW, 0.0F);
        this.entityData.define(DATA_LOCKED_TARGET_ID, -1);
    }

    public Vec3 getSyncedTelegraphPos() {
        return new Vec3(entityData.get(DATA_TELE_X), entityData.get(DATA_TELE_Y), entityData.get(DATA_TELE_Z));
    }
    public float getSyncedTelegraphYaw() { return entityData.get(DATA_TELE_YAW); }

    private void lockTelegraph(Vec3 pos, float yaw) {
        entityData.set(DATA_TELE_X, (float) pos.x);
        entityData.set(DATA_TELE_Y, (float) pos.y);
        entityData.set(DATA_TELE_Z, (float) pos.z);
        entityData.set(DATA_TELE_YAW, yaw);
    }

    public int getAnimState() { return entityData.get(DATA_ANIM_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }
    public boolean isEnraged() { return entityData.get(DATA_ENRAGED); }
    public boolean hasCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public int getLockedTargetId() { return entityData.get(DATA_LOCKED_TARGET_ID); }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_DORMANT            -> "dormant";
            case STATE_WAKE_UP            -> "wake_up";
            case STATE_LIGHTNING_PROBES   -> "lightning_probes";
            case STATE_LOCK_ON_ROAR       -> "lock_on_roar";
            case STATE_SLICING_STORM      -> "slicing_storm";
            case STATE_WINGSLASH_LEFT     -> "wingslash_left";
            case STATE_WINGSLASH_RIGHT    -> "wingslash_right";
            case STATE_SUNDERING_PLUMES   -> "sundering_plumes";
            case STATE_WALLS_OF_LIGHTNING -> "walls_of_lightning";
            case STATE_HOMING_CAGE_CAST   -> "homing_cage_cast";
            case STATE_DIVE_BOMB          -> "dive_bomb";
            case STATE_TORRENTIAL_DESCENT -> "torrential_descent";
            case STATE_BLINK              -> "blink";
            case STATE_DEATH_COLLAPSE     -> "death_collapse";
            case STATE_PROBE_ACTIVATE     -> "probe_activate";
            case STATE_GROUND_REPULSE     -> "ground_repulse";
            default                       -> "hover_idle";
        };
    }

    private void setAnimState(int state) {
        entityData.set(DATA_ANIM_STATE, state);
        entityData.set(DATA_STATE_TICKS, 0);
    }

    public void triggerLockOnEnrage(ServerLevel sl) {
        if (isEnraged() || getAnimState() == STATE_DEATH_COLLAPSE) return;
        entityData.set(DATA_ENRAGED, true);
        LivingEntity curTarget = getTarget();
        entityData.set(DATA_LOCKED_TARGET_ID, curTarget != null ? curTarget.getId() : -1);
        bossEvent.setColor(BossEvent.BossBarColor.RED);
        setAnimState(STATE_LOCK_ON_ROAR);
        ThunderSfxHelper.playLockOnCharge(sl, getX(), getY() + 2.0D, getZ());
        Component msg = Component.translatable("message.velorise_teyvat_bosses.thunder_manifestation.locked_on")
                .withStyle(ChatFormatting.LIGHT_PURPLE);
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(this) <= AGGRO_RANGE * AGGRO_RANGE * 1.5D) {
                p.displayClientMessage(msg, true);
            }
        }
    }

    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.bossEvent.isVisible() && isAlive() && player.distanceToSqr(this) <= BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE * BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE) {
            this.bossEvent.addPlayer(player);
        }
    }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bossEvent.removePlayer(player); }

    @Override
    public void remove(RemovalReason reason) {
        BossReturnHomeHelper.clearBossBar(this.bossEvent);
        super.remove(reason);
    }
    @Override public boolean removeWhenFarAway(double dist) { return false; }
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
    public boolean hurt(DamageSource source, float amount) {
        if (getAnimState() == STATE_DEATH_COLLAPSE || isDeadOrDying()) return false;
        if (source.is(DamageTypeTags.IS_LIGHTNING)) return false;

        float capped = damageCap.apply(this, source, amount, false);
        if (capped <= 0.0F) return false;
        boolean ok = super.hurt(source, capped);
        if (ok && !level().isClientSide() && level() instanceof ServerLevel sl) {
            LivingEntity attacker = resolveAttacker(source);
            if (attacker != null) {
                setLastHurtByMob(attacker);
                setTarget(attacker);
                if (getAnimState() == STATE_DORMANT) {
                    setAnimState(STATE_WAKE_UP);
                    ThunderSfxHelper.playWakeUpCharge(sl, getX(), getY(), getZ());
                }
            }
            if (!isEnraged() && getHealth() <= getMaxHealth() * 0.72F && getAnimState() == STATE_HOVER_IDLE) {
                triggerLockOnEnrage(sl);
            }
        }
        return ok;
    }

    @Override
    public void die(DamageSource cause) {
        if (getAnimState() != STATE_DEATH_COLLAPSE) {
            this.lastDeathCause = cause;
            entityData.set(DATA_LOCKED_TARGET_ID, -1);
            setAnimState(STATE_DEATH_COLLAPSE);
            setHealth(1.0F);
            deathTicks = 0;
            if (level() instanceof ServerLevel sl) {
                ThunderSfxHelper.playDeathStart(sl, getX(), getY(), getZ());
            }
            return;
        }
        super.die(cause);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (tickCount % 3 == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        getX() + (random.nextDouble() - 0.5D) * 2.6D,
                        getY() + 1.0D + random.nextDouble() * 2.6D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.6D,
                        0.0D, 0.04D, 0.0D);
            }
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);
        if (arenaHome == null) {
            arenaHome = snapToArenaFloor(sl, position());
            if (getAnimState() == STATE_DORMANT && getY() > arenaHome.y + 0.35D) {
                setPos(arenaHome.x, arenaHome.y, arenaHome.z);
            }
        }
        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));

        if (getAnimState() == STATE_DEATH_COLLAPSE) {
            deathTicks++;
            entityData.set(DATA_STATE_TICKS, deathTicks);
            setDeltaMovement(Vec3.ZERO);
            if (deathTicks == 20) {
                ThunderSfxHelper.playDeathShatter(sl, getX(), getY(), getZ());
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0D, getZ(), 48, 2.0D, 1.5D, 2.0D, 0.25D);
            }
            if (deathTicks >= 40) {
                spawnRewardAndAnchor(sl);
                bossEvent.removeAllPlayers();
                setHealth(0.0F);
                super.die(lastDeathCause != null ? lastDeathCause : damageSources().generic());
                discard();
            }
            return;
        }

        LivingEntity target = findCombatTarget(sl);
        setTarget(target);
        entityData.set(DATA_HAS_TARGET, target != null);
        if (isEnraged()) {
            entityData.set(DATA_LOCKED_TARGET_ID, target != null ? target.getId() : -1);
        }

        int st = getAnimState();
        if (target == null) {
            if (st != STATE_DORMANT) {
                setAnimState(STATE_DORMANT);
                entityData.set(DATA_ENRAGED, false);
                entityData.set(DATA_LOCKED_TARGET_ID, -1);
                bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
            }
            bossEvent.setVisible(false);
            if (getHealth() < getMaxHealth() && tickCount % 40 == 0) {
                heal(8.0F);
            }
            hoverToward(arenaHome, 0.18D);
            entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
            return;
        }

        if (st == STATE_DORMANT) {
            bossEvent.setVisible(false);
            if (distanceToSqr(target) > WAKE_RANGE * WAKE_RANGE) {
                hoverToward(arenaHome, 0.18D);
                entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
                return;
            }
            setAnimState(STATE_WAKE_UP);
            ThunderSfxHelper.playWakeUpCharge(sl, getX(), getY(), getZ());
            return;
        }

        int ticks = getStateTicks() + 1;
        entityData.set(DATA_STATE_TICKS, ticks);

        switch (st) {
            case STATE_WAKE_UP            -> tickWakeUp(sl, target, ticks);
            case STATE_HOVER_IDLE         -> tickHoverIdle(sl, target);
            case STATE_LIGHTNING_PROBES   -> tickLightningProbes(sl, target, ticks);
            case STATE_LOCK_ON_ROAR       -> tickLockOnRoar(sl, target, ticks);
            case STATE_SLICING_STORM      -> tickSlicingStorm(sl, target, ticks);
            case STATE_WINGSLASH_LEFT,
                 STATE_WINGSLASH_RIGHT    -> tickWingslash(sl, target, ticks);
            case STATE_SUNDERING_PLUMES   -> tickSunderingPlumes(sl, target, ticks);
            case STATE_WALLS_OF_LIGHTNING -> tickWallsOfLightning(sl, target, ticks);
            case STATE_HOMING_CAGE_CAST   -> tickHomingCageCast(sl, target, ticks);
            case STATE_DIVE_BOMB          -> tickDiveBomb(sl, target, ticks);
            case STATE_TORRENTIAL_DESCENT -> tickTorrentialDescent(sl, target, ticks);
            case STATE_BLINK              -> tickBlink(sl, target, ticks);
            case STATE_PROBE_ACTIVATE     -> tickProbeActivate(sl, target, ticks);
            case STATE_GROUND_REPULSE     -> tickGroundRepulse(sl, target, ticks);
        }

        // Arena soft leash
        if (arenaHome != null && position().distanceTo(arenaHome) > ARENA_LEASH_RADIUS) {
            hoverToward(arenaHome.add(0.0D, HOVER_HEIGHT, 0.0D), 0.42D);
        }
    }

    private void tickWakeUp(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        hoverToward(arenaHome.add(0.0D, HOVER_HEIGHT, 0.0D), 0.16D);
        if (ticks == 10) {
            ThunderSfxHelper.playWakeUpStrike(sl, getX(), getY(), getZ());
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.5D, getZ(), 52, 2.2D, 2.5D, 2.2D, 0.28D);
        }
        if (ticks == 18) {
            bossEvent.setVisible(true);
            ThunderSfxHelper.playWakeUpRoar(sl, getX(), getY(), getZ());
        }
        if (ticks >= 45) {
            bossEvent.setVisible(true);
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 44;
        }
    }

    /**
     * Genshin-authentic Thunder Manifestation AI:
     * Hovers calmly & regally IN PLACE facing the player (zero continuous orbiting/strafing),
     * repositions ONLY via {@link #STATE_BLINK}, and follows a deterministic Phase 1 -> Lock-On -> Phase 2 rotation.
     */
    private void tickHoverIdle(ServerLevel sl, LivingEntity target) {
        faceTarget(target, 10.0F);
        // Calm stationary hover at anchor height (gently settle Y only, never strafe or chase continuously!)
        double desiredY = arenaHome.y + HOVER_HEIGHT;
        double dy = desiredY - getY();
        if (Math.abs(dy) > 0.25D) {
            Vec3 v = new Vec3(0.0D, Mth.clamp(dy * 0.14D, -0.18D, 0.18D), 0.0D);
            setDeltaMovement(v);
            move(MoverType.SELF, v);
        } else {
            setDeltaMovement(Vec3.ZERO);
        }

        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }

        double dist = distanceTo(target);
        int chosen;
        if (dist < 5.2D && lastAttackState != STATE_GROUND_REPULSE && random.nextFloat() < 0.55F) {
            // Close-range Genshin melee counter (00:24-00:26): Electro ground repulsion pulse
            chosen = STATE_GROUND_REPULSE;
        } else if (!isEnraged()) {
            // Phase 1 (Normal): Probe deployment -> Probe Activation shockwave -> Slicing Storm / Sundering Plumes
            if (lastAttackState == STATE_LIGHTNING_PROBES) {
                chosen = STATE_PROBE_ACTIVATE;
            } else if (phase1Step == 0) {
                chosen = STATE_LIGHTNING_PROBES;
            } else if (dist < 8.5D && lastAttackState != STATE_SLICING_STORM && lastAttackState != STATE_WINGSLASH_LEFT) {
                chosen = (phase1Step % 2 == 0) ? STATE_SLICING_STORM : STATE_WINGSLASH_LEFT;
            } else if (phase1Step % 4 == 3) {
                prepareBlinkAtCenter();
                pendingPostBlinkState = STATE_LIGHTNING_PROBES;
                chosen = STATE_BLINK;
            } else {
                chosen = STATE_SUNDERING_PLUMES;
            }
            phase1Step++;
        } else {
            // Phase 2 (Enraged / Locked-On): Deterministic Genshin rotation with calm hover pauses between moves:
            //   0: Wingslash Left->Right (close) OR Sundering Plumes (mid/far)
            //   1: Walls of Lightning (boss hovers still while clamping)
            //   2: Homing Thunder Cage (boss hovers still while 4-wall cage chases player)
            //   3: Blink to arena rim -> Dive Bomb (2 passes + comet ascent arc)
            //   4: Blink to arena center -> Torrential Descent (6 rapid tracking strikes)
            int step = phase2Step % 5;
            phase2Step++;
            switch (step) {
                case 0 -> chosen = (dist < 9.5D) ? STATE_WINGSLASH_LEFT : STATE_SUNDERING_PLUMES;
                case 1 -> chosen = STATE_WALLS_OF_LIGHTNING;
                case 2 -> chosen = STATE_HOMING_CAGE_CAST;
                case 3 -> {
                    prepareBlinkToRim(target);
                    pendingPostBlinkState = STATE_DIVE_BOMB;
                    chosen = STATE_BLINK;
                }
                default -> {
                    prepareBlinkAtCenter();
                    pendingPostBlinkState = STATE_TORRENTIAL_DESCENT;
                    chosen = STATE_BLINK;
                }
            }
        }
        lastAttackState = chosen;
        setAnimState(chosen);
    }

    private void prepareBlinkAtCenter() {
        blinkTarget = new Vec3(arenaHome.x, arenaHome.y + HOVER_HEIGHT, arenaHome.z);
    }

    private void prepareBlinkToRim(LivingEntity target) {
        double ang = Math.atan2(getZ() - target.getZ(), getX() - target.getX()) + (random.nextDouble() - 0.5D) * 0.9D;
        double r = 13.5D;
        double tx = Mth.clamp(arenaHome.x + Math.cos(ang) * r, arenaHome.x - 16.0D, arenaHome.x + 16.0D);
        double tz = Mth.clamp(arenaHome.z + Math.sin(ang) * r, arenaHome.z - 16.0D, arenaHome.z + 16.0D);
        blinkTarget = new Vec3(tx, arenaHome.y + HOVER_HEIGHT, tz);
    }

    private void tickBlink(ServerLevel sl, LivingEntity target, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 4) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 28, 1.0D, 1.2D, 1.0D, 0.2D);
            ThunderSfxHelper.playBlink(sl, getX(), getY(), getZ());
            setPos(blinkTarget.x, blinkTarget.y, blinkTarget.z);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 28, 1.0D, 1.2D, 1.0D, 0.2D);
        }
        if (ticks >= 10) {
            faceTarget(target, 180.0F);
            if (pendingPostBlinkState >= 0) {
                int next = pendingPostBlinkState;
                pendingPostBlinkState = -1;
                setAnimState(next);
            } else {
                setAnimState(STATE_HOVER_IDLE);
                attackCooldown = 30;
            }
        }
    }

    // Genshin 00:05-00:08: wing-slam at t=28 deploys 5 Electro probes around arena
    private void tickLightningProbes(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 10.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 28) {
            double baseAng = random.nextDouble() * Math.PI * 2.0D;
            for (int i = 0; i < 6; i++) {
                double ang = baseAng + (Math.PI * 2.0D * i) / 6.0D;
                double rad = (i % 2 == 0) ? 10.5D : 7.5D;
                double px = arenaHome.x + Math.cos(ang) * rad;
                double pz = arenaHome.z + Math.sin(ang) * rad;
                ThunderStrikeProbeEntity probe = new ThunderStrikeProbeEntity(TeyvatBossesEntities.thunderStrikeProbe(), sl, this);
                probe.setPos(px, arenaHome.y + 0.05D, pz);
                sl.addFreshEntity(probe);
            }
            ThunderSfxHelper.playProbesDeploy(sl, getX(), getY(), getZ());
        }
        if (ticks >= 44) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 46;
        }
    }

    // Genshin 00:14-00:16 (44t = 2.20s): wings fold inward to gather charge, then burst open with Electro shockwave
    private void tickProbeActivate(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 10.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 1) {
            lockTelegraph(new Vec3(getX(), arenaHome.y, getZ()), getYRot());
        }
        if (ticks == 6) {
            ThunderSfxHelper.playProbeActivateCharge(sl, getX(), getY() + 1.8D, getZ());
        }
        if (ticks == 22) {
            ThunderSfxHelper.playProbeActivateBurst(sl, getX(), getY(), getZ());
            dealCircleDamage(sl, position(), 8.5D, 12.0F, 1.35D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.6D, getZ(), 46, 3.6D, 1.4D, 3.6D, 0.26D);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                    getX(), arenaHome.y + 0.3D, getZ(), 28, 3.2D, 0.5D, 3.2D, 0.18D);
        }
        if (ticks >= 44) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 54;
        }
    }

    // Genshin 00:24-00:26 (32t = 1.60s): fast close-range Electro ground repulsion wave
    private void tickGroundRepulse(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 1) {
            lockTelegraph(new Vec3(getX(), arenaHome.y, getZ()), getYRot());
        }
        if (ticks == 2) {
            ThunderSfxHelper.playGroundRepulseWindup(sl, getX(), getY() + 1.4D, getZ());
        }
        if (ticks == 12) {
            ThunderSfxHelper.playGroundRepulse(sl, getX(), getY(), getZ());
            dealCircleDamage(sl, position(), 6.5D, 11.5F, 1.6D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2D, getZ(), 36, 2.8D, 0.9D, 2.8D, 0.24D);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                    getX(), arenaHome.y + 0.25D, getZ(), 22, 2.5D, 0.4D, 2.5D, 0.16D);
        }
        if (ticks >= 32) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 48;
        }
    }

    private void tickLockOnRoar(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 1) lockTelegraph(new Vec3(getX(), target.getY(), getZ()), getYRot());
        if (ticks == 20) {
            ThunderSfxHelper.playLockOnRoar(sl, getX(), getY(), getZ());
            dealCircleDamage(sl, position(), 9.0D, 14.0F, 1.4D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.5D, getZ(), 40, 3.0D, 1.5D, 3.0D, 0.25D);
        }
        if (ticks >= 36) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 36;
        }
    }

    // Genshin 00:09.6-00:12.2 (52t = 2.60s): 360 spiral windup (t=0..29) -> blazing 720 tilted slash spin (hits at t=35 & t=43!)
    private void tickSlicingStorm(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks < 30) faceTarget(target, 14.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 1) {
            lockTelegraph(new Vec3(getX(), arenaHome.y, getZ()), getYRot());
        }
        if (ticks == 12) {
            ThunderSfxHelper.playSlicingStormWindup(sl, getX(), getY() + 1.8D, getZ());
        }
        if (ticks == 35 || ticks == 43) {
            ThunderSfxHelper.playSlicingStormHit(sl, getX(), getY() + 1.8D, getZ(), ticks == 35 ? 0 : 1);
            dealCircleDamage(sl, position(), 7.5D, 11.0F, 1.1D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 32, 3.2D, 0.6D, 3.2D, 0.22D);
        }
        if (ticks >= 52) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 62;
        }
    }

    // Genshin 00:47.4-00:49.4 (40t = 2.00s): explosive 3-tick whip slash at t=17; chains Left -> Right when Enraged
    private void tickWingslash(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks < 18) {
            faceTarget(target, 14.0F);
            lockTelegraph(new Vec3(getX(), arenaHome.y, getZ()), getYRot());
        }
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 8) {
            ThunderSfxHelper.playWingslashWindup(sl, getX(), getY() + 1.8D, getZ());
        }
        if (ticks == 22) {
            ThunderSfxHelper.playWingslash(sl, getX(), getY() + 1.8D, getZ(), getAnimState() == STATE_WINGSLASH_RIGHT);
            dealConeDamage(sl, 8.0D, 80.0D, 14.0F, 1.1D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 24, 2.8D, 0.6D, 2.8D, 0.2D);
        }
        if (ticks >= 45) {
            if (isEnraged() && getAnimState() == STATE_WINGSLASH_LEFT && !wingslashComboQueued) {
                wingslashComboQueued = true;
                setAnimState(STATE_WINGSLASH_RIGHT);
                return;
            }
            wingslashComboQueued = false;
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 62;
        }
    }

    // Genshin 00:54-00:56: 6 vortex orbs materialize in a curved wing-arc and launch staggered feather darts
    private void tickSunderingPlumes(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks >= 14 && ticks <= 24 && ticks % 2 == 0) {
            int idx = (ticks - 14) / 2; // 0..5
            ThunderSfxHelper.playPlumeLaunch(sl, getX(), getY() + 1.8D, getZ(), idx);
            Vec3 forward = Vec3.directionFromRotation(0.0F, getYRot());
            Vec3 right = Vec3.directionFromRotation(0.0F, getYRot() + 90.0F);
            double arcT = (idx - 2.5D) / 2.5D; // -1.0 .. +1.0
            double lateral = arcT * 3.1D;
            double lift = 2.6D + (1.0D - arcT * arcT) * 1.15D;
            double fwdOff = 1.6D - Math.abs(arcT) * 0.55D;
            Vec3 spawnPos = position().add(right.scale(lateral)).add(forward.scale(fwdOff)).add(0.0D, lift, 0.0D);

            int shots = (isEnraged() && (idx == 1 || idx == 4)) ? 2 : 1;
            for (int s = 0; s < shots; s++) {
                float spread = (shots == 2) ? (s == 0 ? -7.5F : 7.5F) : (float) (arcT * 4.0D);
                ThunderFeatherPlumeEntity plume = new ThunderFeatherPlumeEntity(TeyvatBossesEntities.thunderFeatherPlume(), sl, this);
                plume.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(spawnPos).normalize();
                double rad = Math.toRadians(spread);
                double vx = to.x * Math.cos(rad) - to.z * Math.sin(rad);
                double vz = to.x * Math.sin(rad) + to.z * Math.cos(rad);
                plume.setDeltaMovement(new Vec3(vx, to.y, vz).normalize().scale(1.12D));
                sl.addFreshEntity(plume);
            }
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, spawnPos.x, spawnPos.y, spawnPos.z, 8, 0.25D, 0.25D, 0.25D, 0.08D);
        }
        if (ticks >= 36) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 60;
        }
    }

    // Genshin 00:58-01:03: spawns twin walls at t=14, slams inward at 0.34b/t to collide dead-center on wing clap
    private void tickWallsOfLightning(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 12.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks == 14) {
            ThunderSfxHelper.playWallsSummon(sl, target.getX(), target.getY(), target.getZ());
            Vec3 right = Vec3.directionFromRotation(0.0F, getYRot() + 90.0F);
            for (int side : new int[]{-1, 1}) {
                ThunderWallEntity wall = new ThunderWallEntity(TeyvatBossesEntities.thunderWall(), sl, this);
                Vec3 start = target.position().add(right.scale(side * 8.5D));
                wall.setPos(start.x, target.getY(), start.z);
                wall.setMoveDir(right.scale(-side * 0.34D));
                wall.setYRot(getYRot());
                sl.addFreshEntity(wall);
            }
        }
        if (ticks >= 44) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 62;
        }
    }

    // Genshin 01:04-01:10: shows lock circle under player (t=1..24) then summons Homing Thunder Cage
    private void tickHomingCageCast(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 12.0F);
        setDeltaMovement(Vec3.ZERO);
        if (ticks <= 24) {
            lockTelegraph(target.position(), getYRot());
        }
        if (ticks == 24) {
            ThunderSfxHelper.playCageCast(sl, target.getX(), target.getY(), target.getZ());
            ThunderCageEntity cage = new ThunderCageEntity(TeyvatBossesEntities.thunderCage(), sl, this, target);
            cage.setPos(target.getX(), target.getY(), target.getZ());
            sl.addFreshEntity(cage);
        }
        if (ticks >= 44) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 64;
        }
    }

    // Genshin 01:11-01:22: Pass 1 dive -> glowing purple comet ascent arc (35..43) -> Pass 2 dive + deepslate debris
    private void tickDiveBomb(ServerLevel sl, LivingEntity target, int ticks) {
        boolean lockPass1 = (ticks <= 14);
        boolean dashPass1 = (ticks >= 15 && ticks <= 34);
        boolean cometArc  = (ticks >= 35 && ticks <= 43);
        boolean lockPass2 = (ticks >= 44 && ticks <= 54);
        boolean dashPass2 = (ticks >= 55 && ticks <= 74);

        if (lockPass1 || lockPass2) {
            faceTarget(target, 18.0F);
            Vec3 to = target.position().add(0.0D, 0.8D, 0.0D).subtract(position());
            dashDir = to.lengthSqr() > 0.01D ? to.normalize() : Vec3.directionFromRotation(0.0F, getYRot());
            lockTelegraph(new Vec3(getX(), target.getY(), getZ()), getYRot());
            setDeltaMovement(Vec3.ZERO);
            if (ticks == 1 || ticks == 44) {
                ThunderSfxHelper.playDiveLock(sl, getX(), getY() + 1.5D, getZ());
            }
            if (ticks == 14 || ticks == 54) {
                ThunderSfxHelper.playDiveLaunch(sl, getX(), getY() + 1.2D, getZ());
            }
        } else if (cometArc) {
            if (ticks == 35) {
                ThunderSfxHelper.playDiveCometArc(sl, getX(), getY() + 1.6D, getZ());
            }
            // Loops upward into a violet comet sphere arc before locking Pass 2
            float arcP = (ticks - 35.0F) / 8.0F;
            double desiredY = arenaHome.y + HOVER_HEIGHT + Mth.sin(arcP * (float) Math.PI) * 3.8D;
            Vec3 away = position().subtract(target.position());
            Vec3 hAway = (away.horizontalDistanceSqr() > 0.04D)
                    ? new Vec3(away.x, 0.0D, away.z).normalize().scale(0.45D)
                    : Vec3.directionFromRotation(0.0F, getYRot() + 180.0F).scale(0.45D);
            Vec3 vel = new Vec3(hAway.x, (desiredY - getY()) * 0.45D, hAway.z);
            setDeltaMovement(vel);
            move(MoverType.SELF, vel);
            faceTarget(target, 24.0F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.6D, getZ(), 8, 0.5D, 0.5D, 0.5D, 0.12D);
        } else if (dashPass1 || dashPass2) {
            setDeltaMovement(dashDir.scale(1.02D));
            move(MoverType.SELF, getDeltaMovement());
            if (ticks % 2 == 0) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                        getX(), Math.max(arenaHome.y + 0.15D, getY() - 0.1D), getZ(), 7, 0.85D, 0.35D, 0.85D, 0.14D);
            }
            if (ticks % 3 == 0) {
                dealCircleDamage(sl, position(), 3.8D, 15.0F, 1.5D);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2D, getZ(), 14, 0.9D, 0.8D, 0.9D, 0.18D);
            }
        }
        if (ticks >= 80) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 62;
        }
    }

    // Genshin 01:23-01:31: ascends high and calls 6 rapid sequential tracking lightning circles on the player
    private void tickTorrentialDescent(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        hoverToward(new Vec3(arenaHome.x, arenaHome.y + (ticks < 68 ? 5.2D : HOVER_HEIGHT), arenaHome.z), 0.26D);
        // Lock a new strike circle every 10 ticks (10, 20, 30, 40, 50, 60) and detonate 8 ticks later (18, 28, 38, 48, 58, 68)
        if (ticks >= 10 && ticks <= 60 && ticks % 10 == 0) {
            torrentialTarget = target.position();
            lockTelegraph(torrentialTarget, getYRot());
            ThunderSfxHelper.playTorrentialLock(sl, torrentialTarget.x, torrentialTarget.y, torrentialTarget.z, (ticks - 10) / 10);
        }
        if (ticks >= 18 && ticks <= 68 && (ticks - 18) % 10 == 0) {
            ThunderSfxHelper.playTorrentialStrike(sl, torrentialTarget.x, torrentialTarget.y, torrentialTarget.z);
            dealCircleDamage(sl, torrentialTarget, 3.6D, 12.0F, 1.1D);
            for (int y = 0; y < 8; y++) {
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        torrentialTarget.x, torrentialTarget.y + y * 1.2D, torrentialTarget.z,
                        6, 0.5D, 0.3D, 0.5D, 0.12D);
            }
            for (int k = 0; k < 2; k++) {
                double a = random.nextDouble() * Math.PI * 2.0D;
                double r = 5.0D + random.nextDouble() * 10.0D;
                Vec3 stormPos = new Vec3(arenaHome.x + Math.cos(a) * r, arenaHome.y, arenaHome.z + Math.sin(a) * r);
                dealCircleDamage(sl, stormPos, 2.8D, 8.5F, 0.9D);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, stormPos.x, stormPos.y + 2.5D, stormPos.z, 18, 0.8D, 2.2D, 0.8D, 0.18D);
            }
        }
        if (ticks >= 76) {
            setAnimState(STATE_HOVER_IDLE);
            attackCooldown = 64;
        }
    }

    private void dealCircleDamage(ServerLevel sl, Vec3 center, double radius, float dmg, double knockback) {
        AABB box = new AABB(center.x - radius, center.y - 3.0D, center.z - radius,
                center.x + radius, center.y + 4.5D, center.z + radius);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity v : victims) {
            if (v.position().distanceTo(center) <= radius) {
                StavesElementBridge.dealElementalDamage(v, this, "ELECTRO", dmg, 1.0F, false, 0.25F);
                Vec3 kb = v.position().subtract(center);
                if (kb.lengthSqr() > 1.0E-4D) {
                    kb = new Vec3(kb.x, 0.0D, kb.z).normalize().scale(knockback * 0.45D);
                    v.push(kb.x, 0.30D, kb.z);
                }
            }
        }
    }

    private void dealConeDamage(ServerLevel sl, double range, double halfAngleDeg, float dmg, double knockback) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, getYRot());
        double cosMin = Math.cos(Math.toRadians(halfAngleDeg));
        AABB box = getBoundingBox().inflate(range, 3.5D, range);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity v : victims) {
            Vec3 to = v.position().subtract(position());
            double d = Math.hypot(to.x, to.z);
            if (d <= range && d > 0.05D) {
                Vec3 dir = new Vec3(to.x / d, 0.0D, to.z / d);
                if (dir.dot(forward) >= cosMin) {
                    StavesElementBridge.dealElementalDamage(v, this, "ELECTRO", dmg, 1.0F, false, 0.25F);
                    v.push(dir.x * knockback * 0.45D, 0.25D, dir.z * knockback * 0.45D);
                }
            }
        }
    }

    private void spawnRewardAndAnchor(ServerLevel sl) {
        if (blossomSpawned) return;
        blossomSpawned = true;
        Vec3 home = (arenaHome != null) ? arenaHome : position();
        TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION, home.add(0.0D, 0.4D, 0.0D), getYRot());
    }

    /**
     * Scans downward up to 8 blocks to locate the solid arena floor surface directly beneath {@code pos},
     * ensuring {@code arenaHome.y} anchors to the floor even if spawned or reloaded slightly elevated.
     */
    private Vec3 snapToArenaFloor(ServerLevel sl, Vec3 pos) {
        net.minecraft.core.BlockPos start = net.minecraft.core.BlockPos.containing(pos.x, pos.y + 0.25D, pos.z);
        for (int dy = 0; dy <= 8; dy++) {
            net.minecraft.core.BlockPos check = start.below(dy);
            net.minecraft.world.level.block.state.BlockState bs = sl.getBlockState(check);
            if (!bs.isAir() && !bs.getCollisionShape(sl, check).isEmpty()) {
                return new Vec3(pos.x, check.getY() + 1.0D, pos.z);
            }
        }
        return pos;
    }

    private void hoverToward(Vec3 dest, double speed) {
        Vec3 diff = dest.subtract(position());
        double len = diff.length();
        if (len > 0.25D) {
            Vec3 v = diff.scale(Math.min(speed, len) / len);
            setDeltaMovement(v);
            move(MoverType.SELF, v);
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
    }

    private void faceTarget(LivingEntity target, float maxTurn) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        float desired = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float next = Mth.approachDegrees(getYRot(), desired, maxTurn);
        setYRot(next);
        yBodyRot = next;
        yHeadRot = next;
    }

    private boolean isValidCombatTarget(@Nullable LivingEntity le) {
        if (le == null || !le.isAlive() || le == this || le instanceof ThunderManifestationEntity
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
        Player best = null;
        double bestDist = AGGRO_RANGE * AGGRO_RANGE;
        for (ServerPlayer p : sl.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        if (best != null) return best;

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

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(); }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (arenaHome != null) {
            tag.putDouble("HomeX", arenaHome.x);
            tag.putDouble("HomeY", arenaHome.y);
            tag.putDouble("HomeZ", arenaHome.z);
        }
        tag.putBoolean("Enraged", isEnraged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            arenaHome = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
        }
        if (tag.getBoolean("Enraged")) {
            entityData.set(DATA_ENRAGED, true);
            bossEvent.setColor(BossEvent.BossBarColor.RED);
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

    @Override
    public boolean displayFireAnimation() {
        // Hide oversized vanilla fire overlay on large boss bodies while preserving internal burning & Pyro states.
        return false;
    }
}
