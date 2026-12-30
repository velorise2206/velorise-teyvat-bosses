package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.entity.ai.BossGroundNavigation;
import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.joml.Vector3f;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Boss #7: Jadeplume Terrorshroom — Sumeru Dendro Forest Boss.
 * <ul>
 *   <li>Drives all 11 synchronized clips in {@code animations/jadeplume_terrorshroom.bbmodel}.</li>
 *   <li>Features authentic Genshin Impact 3-state elemental mechanics: Normal (Dendro),
 *       Activated (Fury ultimate followed by Exhausted Stun), and Scorched (Pyro flinch + Spore Pods).</li>
 *   <li>Uses 100% layered vanilla Minecraft 1.21.1 {@link SoundEvents} for native combat audio.</li>
 * </ul>
 */
public class JadeplumeTerrorshroomEntity extends PathfinderMob {

    public static final int STATE_IDLE                 = 0;
    public static final int STATE_SPAWN_ROAR           = 1;
    public static final int STATE_MAJESTIC_DANCE       = 2;
    public static final int STATE_BARRAGE              = 3;
    public static final int STATE_VOLATILE_SPORE_CLOUD = 4;
    public static final int STATE_FEATHER_SPREADING    = 5;
    public static final int STATE_FURIOUS_CHARGE       = 6;
    public static final int STATE_RAPID_PECKS          = 7;
    public static final int STATE_PROLIFERATING_SPORES = 8;
    public static final int STATE_EXHAUSTED_STUN       = 9;
    public static final int STATE_DEFEATED             = 10;
    public static final int STATE_SUBDUED              = 11;
    public static final int STATE_ACTIVATED_ROAR       = 12;

    public static final int ELEMENTAL_NORMAL    = 0;
    public static final int ELEMENTAL_ACTIVATED = 1;
    public static final int ELEMENTAL_SCORCHED  = 2;

    public static final String BOSS_ID = "jadeplume_terrorshroom";
    private static final double ARENA_LEASH_RADIUS = 24.0D;
    private static final double AGGRO_RANGE        = 28.0D;
    private static final float[] EXHAUSTED_WAKE_THRESHOLDS = { 0.75F, 0.50F, 0.25F };
    private static final DustParticleOptions DENDRO_LIME_DUST =
            new DustParticleOptions(new Vector3f(0.45F, 1.00F, 0.35F), 1.25F);
    private static final DustParticleOptions DENDRO_GOLD_DUST =
            new DustParticleOptions(new Vector3f(0.92F, 1.00F, 0.38F), 1.15F);
    private static final int CHARGE_AIM1_END       = 16;
    private static final int CHARGE_RUN1_END       = 52;
    private static final int CHARGE_PASS1_END      = 62;
    private static final int CHARGE_AIM2_END       = 78;
    private static final int CHARGE_RUN2_END       = 114;
    private static final int CHARGE_PASS2_END      = 124;
    private static boolean stavesAuraHooked = false;

    private static final EntityDataAccessor<Integer> DATA_ANIM_STATE =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE_TICKS =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ELEMENTAL_STATE =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_X =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Y =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Z =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_YAW =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(JadeplumeTerrorshroomEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent;
    private final BossDamageCap damageCap = new BossDamageCap();
    private final BossReturnHomeHelper returnHelper = new BossReturnHomeHelper();
    private Vec3 arenaHome = null;
    private float savedSpawnYaw = 0.0F;
    private float yawAngularVel = 0.0F;
    private boolean spawnYawSaved = false;
    private boolean awakened = false;
    private static final int SUBDUED_DESPAWN_TICKS = 6000;
    private int subduedTicks = 0;
    private int attackCooldown = 30;
    private int lastAttackState = -1;
    private int furyGauge = 0; // 0..100 -> triggers Activated Fury at 100
    private int scorchedCooldownTicks = 0; // 18s (360t) cooldown per Genshin Wiki
    private float exhaustedWakeHp = -1.0F;
    private boolean currentAttackIsFury = false;
    private boolean blossomSpawned = false;
    private int deathTicks = 0;
    @Nullable
    private DamageSource lastDeathCause = null;
    private float lockedAttackYaw = 0.0F;
    private Vec3 chargeDir = Vec3.ZERO;
    private int chargeStuckTicks = 0;
    private final Set<UUID> chargeHitTargets = new HashSet<>();
    private boolean pendingActivatedRoar = false;
    private boolean pendingScorched = false;

    public JadeplumeTerrorshroomEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.xpReward = 240;
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);
        this.bossEvent.setDarkenScreen(false);
        this.bossEvent.setVisible(false);
        this.setPersistenceRequired();
        TeyvatBossesConfig.applyBossScaling(this, BOSS_ID);
        ensureStavesAuraHook();
    }

    private static void ensureStavesAuraHook() {
        if (stavesAuraHooked) return;
        stavesAuraHooked = true;
        StavesElementBridge.registerPreAuraListener((level, target, attacker, element, gaugeUnits) -> {
            if (target instanceof JadeplumeTerrorshroomEntity boss && boss.isAlive()
                    && boss.getAnimState() != STATE_EXHAUSTED_STUN
                    && boss.getAnimState() != STATE_DEFEATED) {
                if ("PYRO".equalsIgnoreCase(element)) {
                    boss.triggerScorchedState(level);
                } else if ("ELECTRO".equalsIgnoreCase(element) || "QUICKEN".equalsIgnoreCase(element)) {
                    boss.addFuryGauge(level, 34);
                }
            }
            return true;
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 460.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 42.0D);
    }

    @Override
    public float maxUpStep() {
        return 1.5F;
    }

    private void notifyNearbyPlayers(ServerLevel sl, String langKey, ChatFormatting color) {
        Component msg = Component.translatable(langKey).withStyle(color);
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(this) <= AGGRO_RANGE * AGGRO_RANGE * 1.5D) {
                p.displayClientMessage(msg, true);
            }
        }
    }

    private void triggerScorchedState(ServerLevel sl) {
        // Pyro drains Fury progress; Scorched cannot override Activated and has an 18s (360t) cooldown
        if (getElementalState() == ELEMENTAL_NORMAL && furyGauge > 0) {
            furyGauge = Math.max(0, furyGauge - 30);
        }
        if (getElementalState() != ELEMENTAL_NORMAL || scorchedCooldownTicks > 0) return;
        if (getAnimState() != STATE_IDLE) {
            pendingScorched = true;
            return;
        }
        executeScorchedTransition(sl);
    }

    private void executeScorchedTransition(ServerLevel sl) {
        pendingScorched = false;
        furyGauge = 0;
        scorchedCooldownTicks = 360;
        setElementalState(ELEMENTAL_SCORCHED);
        setAnimState(STATE_PROLIFERATING_SPORES);
        lockTelegraph(position(), getYRot());
        JadeplumeSfxHelper.playScorchedIgnition(sl, getX(), getY(), getZ());
        notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.jadeplume_terrorshroom.scorched", ChatFormatting.GOLD);
    }

    private void addFuryGauge(ServerLevel sl, int delta) {
        if (getElementalState() != ELEMENTAL_NORMAL) return;
        furyGauge += delta;
        if (furyGauge >= 100) {
            furyGauge = 100;
            pendingScorched = false;
            setElementalState(ELEMENTAL_ACTIVATED);
            if (getAnimState() == STATE_IDLE) {
                pendingActivatedRoar = false;
                setAnimState(STATE_ACTIVATED_ROAR);
                JadeplumeSfxHelper.playActivatedRoarCharge(sl, getX(), getY(), getZ());
            } else {
                pendingActivatedRoar = true;
            }
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.2D, getZ(), 28, 1.4D, 1.2D, 1.4D, 0.2D);
            notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.jadeplume_terrorshroom.activated", ChatFormatting.LIGHT_PURPLE);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIM_STATE, STATE_IDLE);
        this.entityData.define(DATA_STATE_TICKS, 0);
        this.entityData.define(DATA_ELEMENTAL_STATE, ELEMENTAL_NORMAL);
        this.entityData.define(DATA_HAS_TARGET, false);
        this.entityData.define(DATA_TELEGRAPH_X, 0.0F);
        this.entityData.define(DATA_TELEGRAPH_Y, 0.0F);
        this.entityData.define(DATA_TELEGRAPH_Z, 0.0F);
        this.entityData.define(DATA_TELEGRAPH_YAW, 0.0F);
        this.entityData.define(DATA_ANIM_EPOCH, 0);
    }

    public int getAnimState() { return entityData.get(DATA_ANIM_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }
    public int getElementalState() { return entityData.get(DATA_ELEMENTAL_STATE); }
    public boolean hasCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public Vec3 getSyncedTelegraphPos() {
        return new Vec3(entityData.get(DATA_TELEGRAPH_X), entityData.get(DATA_TELEGRAPH_Y), entityData.get(DATA_TELEGRAPH_Z));
    }
    public float getSyncedTelegraphYaw() { return entityData.get(DATA_TELEGRAPH_YAW); }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }

    public boolean isActivelyCharging() {
        if (getAnimState() != STATE_FURIOUS_CHARGE) return false;
        int t = getStateTicks();
        boolean isFury = (getElementalState() == ELEMENTAL_ACTIVATED);
        return (t > CHARGE_AIM1_END && t <= CHARGE_RUN1_END)
                || (isFury && t > CHARGE_AIM2_END && t <= CHARGE_RUN2_END);
    }

    public boolean isPreparingCharge() {
        if (getAnimState() != STATE_FURIOUS_CHARGE) return false;
        int t = getStateTicks();
        boolean isFury = (getElementalState() == ELEMENTAL_ACTIVATED);
        return (t <= CHARGE_AIM1_END)
                || (isFury && t > CHARGE_PASS1_END && t <= CHARGE_AIM2_END);
    }

    public boolean isBrakingCharge() {
        if (getAnimState() != STATE_FURIOUS_CHARGE) return false;
        int t = getStateTicks();
        // Pass 1 turnaround and normal single-pass charge use charge_brake;
        // Fury Pass 2 transitions directly from furious_charge sprint into exhausted_stun trip-collapse.
        return (t > CHARGE_RUN1_END && t <= CHARGE_PASS1_END);
    }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_SPAWN_ROAR           -> "spawn_roar";
            case STATE_MAJESTIC_DANCE       -> "majestic_dance";
            case STATE_BARRAGE              -> "barrage";
            case STATE_VOLATILE_SPORE_CLOUD -> "volatile_spore_cloud";
            case STATE_FEATHER_SPREADING    -> "feather_spreading";
            case STATE_FURIOUS_CHARGE       -> isActivelyCharging() ? "furious_charge"
                    : (isBrakingCharge() ? "charge_brake" : "charge_prepare");
            case STATE_RAPID_PECKS          -> "rapid_pecks";
            case STATE_PROLIFERATING_SPORES -> "proliferating_spores";
            case STATE_EXHAUSTED_STUN, STATE_SUBDUED -> "exhausted_stun";
            case STATE_DEFEATED             -> "defeated";
            case STATE_ACTIVATED_ROAR       -> "activated_roar";
            default                         -> "idle";
        };
    }

    private void setAnimState(int state) {
        entityData.set(DATA_ANIM_STATE, state);
        entityData.set(DATA_STATE_TICKS, 0);
        entityData.set(DATA_ANIM_EPOCH, entityData.get(DATA_ANIM_EPOCH) + 1);
        if (state == STATE_FURIOUS_CHARGE) {
            chargeStuckTicks = 0;
            chargeHitTargets.clear();
        }
        if (state != STATE_EXHAUSTED_STUN) {
            exhaustedWakeHp = -1.0F;
        }
    }

    private void setElementalState(int elem) {
        entityData.set(DATA_ELEMENTAL_STATE, elem);
        BossEvent.BossBarColor col = switch (elem) {
            case ELEMENTAL_ACTIVATED -> BossEvent.BossBarColor.PURPLE;
            case ELEMENTAL_SCORCHED  -> BossEvent.BossBarColor.RED;
            default                  -> BossEvent.BossBarColor.GREEN;
        };
        bossEvent.setColor(col);
    }

    private void lockTelegraph(Vec3 pos, float yaw) {
        this.lockedAttackYaw = yaw;
        entityData.set(DATA_TELEGRAPH_X, (float) pos.x);
        entityData.set(DATA_TELEGRAPH_Y, (float) pos.y);
        entityData.set(DATA_TELEGRAPH_Z, (float) pos.z);
        entityData.set(DATA_TELEGRAPH_YAW, yaw);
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

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new BossGroundNavigation(this, level);
    }

    @Override
    public boolean removeWhenFarAway(double dist) { return false; }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canBeLeashed(Player player) { return false; }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) { return false; }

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
        if (getAnimState() == STATE_SUBDUED && level() instanceof ServerLevel sl && source.getEntity() instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == this) {
            DeviceEnergyHelper.clearAggroTargeting(sl, this, 64.0D);
        }
        if (getAnimState() == STATE_DEFEATED || getAnimState() == STATE_SUBDUED || isDeadOrDying()) return false;
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) return false;

        boolean vulnerable = (getAnimState() == STATE_EXHAUSTED_STUN);
        float rawDmg = vulnerable ? amount * 1.40F : amount;
        float finalDmg = damageCap.apply(this, source, rawDmg, vulnerable);
        if (finalDmg <= 0.0F) return false;

        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && getHealth() - finalDmg <= 1.0F) {
            enterSubduedState();
            return true;
        }
        boolean ok = super.hurt(source, finalDmg);
        if (!ok || level().isClientSide()) return ok;
        LivingEntity attacker = resolveAttacker(source);
        if (attacker != null && !DeviceEnergyHelper.isIncapacitatedNonThreat(attacker)) {
            returnHelper.reset();
            setLastHurtByMob(attacker);
            setTarget(attacker);
        }

        // HP-threshold early wake-up during Exhausted Stun (75%, 50%, 25%)
        if (vulnerable && getAnimState() == STATE_EXHAUSTED_STUN
                && exhaustedWakeHp > 0.0F && getHealth() <= exhaustedWakeHp
                && level() instanceof ServerLevel slWake) {
            wakeFromExhaustedStun(slWake);
            return true;
        }

        // Elemental reaction checks when in Normal combat state
        if (!vulnerable && getAnimState() != STATE_DEFEATED && level() instanceof ServerLevel sl) {
            boolean isPyro = source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION);
            boolean isElectro = source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypeTags.WITCH_RESISTANT_TO);

            if (isPyro && getElementalState() != ELEMENTAL_SCORCHED) {
                triggerScorchedState(sl);
            } else if (getElementalState() == ELEMENTAL_NORMAL) {
                int gain = isElectro ? 34 : Math.max(10, (int) (finalDmg * 1.15F));
                addFuryGauge(sl, gain);
                if (furyGauge >= 40 && getElementalState() == ELEMENTAL_NORMAL) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0D, getZ(), 6, 1.0D, 0.9D, 1.0D, 0.08D);
                }
            }
        }
        return true;
    }

    private void enterSubduedState() {
        setHealth(1.0F);
        subduedTicks = 0;
        setAnimState(STATE_SUBDUED);
        setElementalState(ELEMENTAL_NORMAL);
        furyGauge = 0;
        bossEvent.setProgress(0.0F);
        bossEvent.setVisible(false);
        setCustomName(Component.literal("Jadeplume Terrorshroom [Right-Click to Tame & Ride]").withStyle(ChatFormatting.GREEN));
        setCustomNameVisible(true);
        if (level() instanceof ServerLevel sl) {
            DeviceEnergyHelper.clearAggroTargeting(sl, this, 64.0D);
            spawnRewardAndAnchor(sl);
            JadeplumeSfxHelper.playSubdueTame(sl, getX(), getY(), getZ(), false);
            sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.0D, getZ(), 14, 1.4D, 0.8D, 1.4D, 0.03D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.4D, getZ(), 28, 1.6D, 0.8D, 1.6D, 0.06D);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getAnimState() == STATE_SUBDUED) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (level() instanceof ServerLevel sl) {
                JadeplumeMountEntity mount = new JadeplumeMountEntity(TeyvatBossesEntities.jadeplumeMount(), sl);
                mount.setPos(getX(), getY() + 0.1D, getZ());
                mount.setYRot(getYRot());
                mount.yBodyRot = yBodyRot;
                mount.yHeadRot = yHeadRot;
                mount.setOwnerUuid(player.getUUID());
                mount.setHealth(mount.getMaxHealth());
                sl.addFreshEntity(mount);
                player.startRiding(mount);
                JadeplumeSfxHelper.playSubdueTame(sl, getX(), getY(), getZ(), true);
                sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.0D, getZ(), 20, 1.4D, 0.9D, 1.4D, 0.04D);
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.jadeplume_mount.tamed")
                        .withStyle(ChatFormatting.GREEN), true);
                bossEvent.removeAllPlayers();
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
        if (getAnimState() != STATE_DEFEATED) {
            this.lastDeathCause = cause;
            setAnimState(STATE_DEFEATED);
            setElementalState(ELEMENTAL_NORMAL);
            setHealth(1.0F);
            deathTicks = 0;
            if (level() instanceof ServerLevel sl) {
                playDeathSound(sl);
            }
            return;
        }
        super.die(cause);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            float yawRate = Math.abs(Mth.wrapDegrees(yBodyRot - yBodyRotO));
            if (onGround() && yawRate > 0.55F) {
                this.walkAnimation.update(Math.min(0.55F, yawRate * 0.15F), 0.35F);
            }
            spawnClientAmbientParticles();
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        if (arenaHome == null) {
            arenaHome = position();
        }
        if (!spawnYawSaved) {
            savedSpawnYaw = getYRot();
            spawnYawSaved = true;
        }

        if (scorchedCooldownTicks > 0) scorchedCooldownTicks--;
        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));

        if (getAnimState() == STATE_SUBDUED) {
            getNavigation().stop();
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            BossReturnHomeHelper.clearBossBar(bossEvent);
            entityData.set(DATA_HAS_TARGET, false);
            entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
            subduedTicks++;
            if (subduedTicks >= SUBDUED_DESPAWN_TICKS) {
                sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.1F, 0.85F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.2D, getZ(), 24, 1.3D, 0.7D, 1.3D, 0.05D);
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.4D, getZ(), 20, 1.2D, 0.7D, 1.2D, 0.04D);
                discard();
                return;
            }
            if (tickCount % 25 == 0) {
                // Hearts now spawned client-side via spawnClientAmbientParticles()
            }
            return;
        }

        // Handle Defeated Collapse sequence (76 ticks = 3.80s animation)
        if (getAnimState() == STATE_DEFEATED) {
            BossReturnHomeHelper.clearBossBar(bossEvent);
            deathTicks++;
            entityData.set(DATA_STATE_TICKS, deathTicks);
            setDeltaMovement(Vec3.ZERO);
            if (deathTicks == 38) {
                JadeplumeSfxHelper.playDeathCollapse(sl, getX(), getY(), getZ());
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.2D, getZ(), 40, 2.0D, 0.8D, 2.0D, 0.08D);
            }
            if (deathTicks >= 76) {
                if (lastDeathCause == null || !lastDeathCause.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                    spawnRewardAndAnchor(sl);
                }
                bossEvent.removeAllPlayers();
                setHealth(0.0F);
                super.die(lastDeathCause != null ? lastDeathCause : damageSources().generic());
                discard();
            }
            return;
        }

        // Acquire nearest survival/adventure player or hostile/provoked mob within arena range
        LivingEntity target = findCombatTarget(sl);
        setTarget(target);
        entityData.set(DATA_HAS_TARGET, target != null);
        bossEvent.setVisible(target != null);
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);

        if (target == null) {
            double horizDist = Math.hypot(arenaHome.x - getX(), arenaHome.z - getZ());
            if (!returnHelper.isActive()) {
                returnHelper.beginSearch();
            }
            int phase = returnHelper.getPhase();
            if (phase == BossReturnHomeHelper.PHASE_SEARCH) {
                setDeltaMovement(getDeltaMovement().multiply(0.75D, 1.0D, 0.75D));
                returnHelper.tickSearch(horizDist);
                entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
                return;
            }
            BossReturnHomeHelper.tickGradualRegen(this, 0.06F);
            if (phase == BossReturnHomeHelper.PHASE_RETURN) {
                if (getAnimState() != STATE_IDLE) {
                    setAnimState(STATE_IDLE);
                    setElementalState(ELEMENTAL_NORMAL);
                    furyGauge = 0;
                }
                getNavigation().moveTo(arenaHome.x, arenaHome.y, arenaHome.z, 1.15D);
                if (!getNavigation().isInProgress() && horizDist > 3.5D) {
                    moveToward(arenaHome, 0.26D);
                }
                returnHelper.checkReturnProgress(sl, this, arenaHome, horizDist, 3.5D);
                entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
                return;
            }
            if (phase == BossReturnHomeHelper.PHASE_SETTLE) {
                getNavigation().stop();
                setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
                if (returnHelper.tickSettleYaw(this, savedSpawnYaw, 8.0F)) {
                    returnHelper.reset();
                    setElementalState(ELEMENTAL_NORMAL);
                    furyGauge = 0;
                }
                entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
                return;
            }
            entityData.set(DATA_STATE_TICKS, getStateTicks() + 1);
            return;
        }
        returnHelper.reset();
        returnHelper.recordTargetPos(target.position());

        // First aggro -> Spawn Roar!
        if (!awakened) {
            awakened = true;
            setAnimState(STATE_SPAWN_ROAR);
            JadeplumeSfxHelper.playSpawnRoarWindup(sl, getX(), getY(), getZ());
            return;
        }

        int st = getAnimState();
        int ticks = getStateTicks() + 1;
        entityData.set(DATA_STATE_TICKS, ticks);

        switch (st) {
            case STATE_IDLE -> tickIdle(sl, target);
            case STATE_SPAWN_ROAR -> tickSpawnRoar(sl, target, ticks);
            case STATE_ACTIVATED_ROAR -> tickActivatedRoar(sl, target, ticks);
            case STATE_MAJESTIC_DANCE -> tickMajesticDance(sl, target, ticks);
            case STATE_BARRAGE -> tickBarrage(sl, target, ticks);
            case STATE_VOLATILE_SPORE_CLOUD -> tickVolatileSporeCloud(sl, target, ticks);
            case STATE_FEATHER_SPREADING -> tickFeatherSpreading(sl, target, ticks);
            case STATE_FURIOUS_CHARGE -> tickFuriousCharge(sl, target, ticks);
            case STATE_RAPID_PECKS -> tickRapidPecks(sl, target, ticks);
            case STATE_PROLIFERATING_SPORES -> tickProliferatingSpores(sl, target, ticks);
            case STATE_EXHAUSTED_STUN -> tickExhaustedStun(sl, ticks);
        }

        // Soft arena tether so boss stays inside its Sumeru sanctuary
        if (st != STATE_FURIOUS_CHARGE && arenaHome != null && position().distanceTo(arenaHome) > ARENA_LEASH_RADIUS) {
            Vec3 pull = arenaHome.subtract(position()).normalize().scale(0.35D);
            setDeltaMovement(pull.x, getDeltaMovement().y, pull.z);
        }
    }

    private void tickIdle(ServerLevel sl, LivingEntity target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float yawDiff = Math.abs(Mth.wrapDegrees(desiredYaw - yBodyRot));
        faceTarget(target, 3.6F);
        double dist = distanceTo(target);
        if (yawDiff > 28.0F) {
            // Pivot heavily in place before striding forward — no sideways sliding
            getNavigation().stop();
            Vec3 dm = getDeltaMovement();
            setDeltaMovement(dm.x * 0.52D, dm.y, dm.z * 0.52D);
        } else if (dist > 4.8D) {
            double alignScale = Mth.clamp(Math.cos(Math.toRadians(yawDiff)), 0.35D, 1.0D);
            if (!getNavigation().isInProgress() || tickCount % 10 == 0) {
                getNavigation().moveTo(target, 0.84D * alignScale);
            }
            if (!getNavigation().isInProgress()) {
                moveToward(target.position(), 0.20D * alignScale);
            }
            if (tickCount % 12 == 0) {
                JadeplumeSfxHelper.playFootstep(sl, getX(), getY(), getZ(), false);
            }
        } else {
            getNavigation().stop();
            Vec3 dm = getDeltaMovement();
            double nx = Math.abs(dm.x) < 0.01D ? 0.0D : dm.x * 0.32D;
            double nz = Math.abs(dm.z) < 0.01D ? 0.0D : dm.z * 0.32D;
            setDeltaMovement(nx, dm.y, nz);
        }

        // Flush queued state transitions reliably before choosing the next attack
        if (pendingActivatedRoar && getElementalState() == ELEMENTAL_ACTIVATED) {
            pendingActivatedRoar = false;
            setAnimState(STATE_ACTIVATED_ROAR);
            JadeplumeSfxHelper.playActivatedRoarCharge(sl, getX(), getY(), getZ());
            return;
        }
        if (pendingScorched && getElementalState() == ELEMENTAL_NORMAL && scorchedCooldownTicks <= 0) {
            executeScorchedTransition(sl);
            return;
        }

        if (dist <= 5.6D && attackCooldown > 14) {
            attackCooldown--;
        }
        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }

        double dy = target.getY() - getY();
        boolean elevatedTarget = dy >= 3.0D;
        boolean hiddenOrBuried = !hasLineOfSight(target) || dy <= -2.0D;

        // If Activated Fury gauge is full, launch one of the 3 Activated Fury Ultimates!
        if (getElementalState() == ELEMENTAL_ACTIVATED) {
            currentAttackIsFury = true;
            int nextState;
            if (elevatedTarget || hiddenOrBuried) {
                nextState = STATE_FEATHER_SPREADING;
            } else {
                int pick = random.nextInt(3);
                nextState = switch (pick) {
                    case 0 -> STATE_FEATHER_SPREADING;
                    case 1 -> STATE_FURIOUS_CHARGE;
                    default -> STATE_RAPID_PECKS;
                };
            }
            setAnimState(nextState);
            lockTelegraph(position(), getYRot());
            if (nextState == STATE_FURIOUS_CHARGE) {
                Vec3 dir = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
                chargeDir = dir.lengthSqr() > 0.01D ? dir.normalize() : Vec3.directionFromRotation(0.0F, getYRot());
            }
            return;
        }

        // Normal attack rotation based on distance + anti-pillar/anti-hole overrides
        currentAttackIsFury = false;
        int chosen;
        if (elevatedTarget) {
            chosen = STATE_BARRAGE;
        } else if (hiddenOrBuried) {
            chosen = (lastAttackState == STATE_VOLATILE_SPORE_CLOUD) ? STATE_BARRAGE : STATE_VOLATILE_SPORE_CLOUD;
        } else if (dist < 7.5D) {
            // Anti-flank check: if player circles behind the boss, immediately punish with 360 Tail Whip or Spore Cloud!
            Vec3 fwd = Vec3.directionFromRotation(0.0F, getYRot());
            Vec3 toTarget = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ()).normalize();
            boolean flanked = fwd.dot(toTarget) < -0.15D;
            float r = random.nextFloat();
            if (flanked) {
                chosen = (lastAttackState == STATE_MAJESTIC_DANCE) ? STATE_VOLATILE_SPORE_CLOUD : STATE_MAJESTIC_DANCE;
            } else if (r < 0.22F && lastAttackState != STATE_BARRAGE) {
                chosen = STATE_BARRAGE;
            } else {
                chosen = (lastAttackState == STATE_MAJESTIC_DANCE) ? STATE_VOLATILE_SPORE_CLOUD : STATE_MAJESTIC_DANCE;
            }
        } else if (dist < 14.0D) {
            float r = random.nextFloat();
            if (r < 0.50F && lastAttackState != STATE_MAJESTIC_DANCE) {
                chosen = STATE_MAJESTIC_DANCE;
            } else if (r < 0.85F) {
                chosen = STATE_BARRAGE;
            } else {
                chosen = (lastAttackState == STATE_FURIOUS_CHARGE) ? STATE_BARRAGE : STATE_FURIOUS_CHARGE;
            }
        } else {
            chosen = (random.nextFloat() < 0.25F && lastAttackState != STATE_FURIOUS_CHARGE)
                    ? STATE_FURIOUS_CHARGE : STATE_BARRAGE;
        }
        lastAttackState = chosen;
        setAnimState(chosen);
        lockTelegraph(position(), getYRot());
        if (chosen == STATE_FURIOUS_CHARGE) {
            Vec3 dir = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
            chargeDir = dir.lengthSqr() > 0.01D ? dir.normalize() : Vec3.directionFromRotation(0.0F, getYRot());
        }
    }

    private void tickSpawnRoar(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        if (ticks == 22) {
            JadeplumeSfxHelper.playSpawnRoar(sl, getX(), getY(), getZ());
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 2.5D, getZ(), 28, 1.5D, 1.0D, 1.5D, 0.05D);
        }
        if (ticks >= 56) {
            setAnimState(STATE_IDLE);
            attackCooldown = 36;
        }
    }

    private void tickActivatedRoar(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 16.0F);
        if (ticks == 10) {
            JadeplumeSfxHelper.playActivatedRoar(sl, getX(), getY(), getZ());
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.4D, getZ(), 24, 1.5D, 1.2D, 1.5D, 0.22D);
        }
        if (ticks >= 40) {
            setAnimState(STATE_IDLE);
            attackCooldown = 14;
        }
    }

    // 3-hit combo synced to majestic_dance.bbmodel (6.20s / 124t): Tail Whip 360 (t=18) -> Head Slam (t=48) -> High Leap (t=72) & Stomp (t=90)
    private void tickMajesticDance(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks < 14 || (ticks >= 28 && ticks < 44)) {
            faceTarget(target, 12.0F);
            lockTelegraph(position(), getYRot());
        } else if (ticks == 58) {
            // Lock a fixed target ground zone for the 3rd-hit leap slam (does not follow the boss's feet)
            Vec3 rawDelta = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
            double dist = rawDelta.length();
            double maxLeapDist = 11.5D;
            Vec3 clamped = (dist > maxLeapDist && dist > 1.0E-4D)
                    ? position().add(rawDelta.scale(maxLeapDist / dist))
                    : target.position();
            double groundY = findSafeGroundY(sl, clamped.x, Math.min(getY(), target.getY()), clamped.z);
            Vec3 fixedLanding = new Vec3(clamped.x, groundY, clamped.z);
            float yawToLanding = (dist > 1.0E-4D)
                    ? (float) (Math.toDegrees(Math.atan2(rawDelta.z, rawDelta.x)) - 90.0D)
                    : getYRot();
            lockTelegraph(fixedLanding, yawToLanding);
            faceTarget(target, 18.0F);
        } else if (ticks > 58 && ticks < 72) {
            Vec3 lockedPos = getSyncedTelegraphPos();
            double dx = lockedPos.x - getX();
            double dz = lockedPos.z - getZ();
            if (dx * dx + dz * dz > 1.0E-4D) {
                float desired = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
                float next = Mth.approachDegrees(getYRot(), desired, 14.0F);
                setYRot(next);
                yBodyRot = next;
                yHeadRot = next;
            }
        }
        if (ticks == 12) {
            JadeplumeSfxHelper.playTailWhipWindup(sl, getX(), getY(), getZ());
        } else if (ticks == 18) {
            JadeplumeSfxHelper.playTailWhipSlash(sl, getX(), getY(), getZ());
            dealCircleDamage(sl, position(), 6.2D, 12.0F, 1.2D, false);
            spawnDendroShockwaveRing(sl, 5.5D, 22);
        } else if (ticks == 42) {
            JadeplumeSfxHelper.playBeakCleaveWindup(sl, getX(), getY(), getZ(), 0.0F);
        } else if (ticks == 48) {
            JadeplumeSfxHelper.playBeakCleaveImpact(sl, getX(), getY(), getZ(), 0.0F);
            JadeplumeSfxHelper.playMajesticFissureCrack(sl, getX(), getY(), getZ());
            dealConeDamage(sl, 5.8D, 75.0D, 13.5F, 0.9D);
            Vec3 fDir = Vec3.directionFromRotation(0.0F, lockedAttackYaw);
            Vec3 f = fDir.scale(3.0D);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX() + f.x, getY() + 0.6D, getZ() + f.z, 18, 1.2D, 0.3D, 1.2D, 0.08D);
            for (int step = 1; step <= 6; step++) {
                double d = step * 0.95D;
                sl.sendParticles(DENDRO_LIME_DUST, getX() + fDir.x * d, getY() + 0.25D, getZ() + fDir.z * d, 3, 0.25D, 0.1D, 0.25D, 0.02D);
                sl.sendParticles(DENDRO_GOLD_DUST, getX() + fDir.x * d, getY() + 0.30D, getZ() + fDir.z * d, 2, 0.20D, 0.1D, 0.20D, 0.03D);
            }
        } else if (ticks == 72) {
            // High vertical leap directly toward the locked target ground zone (drag-compensated 18t arc)
            Vec3 fixedLanding = getSyncedTelegraphPos();
            Vec3 horiz = new Vec3(fixedLanding.x - getX(), 0.0D, fixedLanding.z - getZ());
            if (horiz.lengthSqr() > 0.1D) {
                horiz = horiz.normalize().scale(Math.min(1.42D, horiz.length() / 9.05D));
            }
            setDeltaMovement(horiz.x, 0.68D, horiz.z);
            JadeplumeSfxHelper.playLeapTakeoff(sl, getX(), getY(), getZ());
            sl.sendParticles(DENDRO_LIME_DUST, getX(), getY() + 0.5D, getZ(), 14, 1.1D, 0.3D, 1.1D, 0.06D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.8D, getZ(), 12, 1.0D, 0.4D, 1.0D, 0.06D);
        } else if (ticks == 90) {
            Vec3 slamPos = getSyncedTelegraphPos();
            JadeplumeSfxHelper.playLeapSlamImpact(sl, slamPos.x, slamPos.y, slamPos.z);
            dealCircleDamage(sl, slamPos, 6.8D, 16.0F, 1.4D, true);
            spawnDendroShockwaveRingAt(sl, slamPos, 6.5D, 30);
            sl.sendParticles(DENDRO_GOLD_DUST, slamPos.x, slamPos.y + 0.6D, slamPos.z, 22, 2.6D, 0.4D, 2.6D, 0.08D);
            sl.sendParticles(DENDRO_LIME_DUST, slamPos.x, slamPos.y + 0.4D, slamPos.z, 20, 2.8D, 0.3D, 2.8D, 0.08D);
            sl.sendParticles(ParticleTypes.EXPLOSION, slamPos.x, slamPos.y + 0.5D, slamPos.z, 6, 2.2D, 0.2D, 2.2D, 0.0D);
        }
        if (ticks >= 124) {
            setAnimState(STATE_IDLE);
            attackCooldown = 48;
        }
    }

    // 4-volley barrage synced to barrage.bbmodel (6.80s / 136t): L whip (t=26), R whip (t=51), sweep (t=73), high leap (t=86) & sky-launch orbital spears (t=101)
    private void tickBarrage(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 14.0F);
        if (ticks == 26 || ticks == 51 || ticks == 73) {
            int volleyIdx = (ticks == 26) ? 0 : (ticks == 51 ? 1 : 2);
            JadeplumeSfxHelper.playBarrageWhipLaunch(sl, getX(), getY(), getZ(), volleyIdx);
            float sideOff = (volleyIdx == 0) ? -1.4F : (volleyIdx == 1 ? 1.4F : 0.0F);
            for (int i = 0; i < 4; i++) {
                float spread = (i - 1.5F) * 14.0F;
                spawnSporeProjectile(sl, target, spread, false, true, sideOff);
            }
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 3.0D, getZ(), 14, 1.3D, 0.6D, 1.3D, 0.08D);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2.8D, getZ(), 10, 1.2D, 0.5D, 1.2D, 0.06D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 3.1D, getZ(), 12, 1.4D, 0.6D, 1.4D, 0.06D);
        } else if (ticks == 101) {
            JadeplumeSfxHelper.playBarrageWhipLaunch(sl, getX(), getY(), getZ(), 3);
            Vec3 predCenter = target.position().add(target.getDeltaMovement().multiply(8.0D, 0.0D, 8.0D));
            Vec3 back = Vec3.directionFromRotation(0.0F, getYRot()).scale(-0.7D);
            for (int i = 0; i < 5; i++) {
                double ang = (Math.PI * 2.0D * i) / 5.0D;
                double rad = (i == 0) ? 0.0D : 2.35D;
                double lx = predCenter.x + Math.cos(ang) * rad;
                double lz = predCenter.z + Math.sin(ang) * rad;
                double ly = findSafeGroundY(sl, lx, target.getY(), lz);
                JadeplumeSporeProjectileEntity proj = new JadeplumeSporeProjectileEntity(
                        TeyvatBossesEntities.jadeplumeSpore(), sl, this, false);
                proj.setLeafDart(true);
                proj.setOrbital(true, new Vec3(lx, ly, lz));
                double ox = Math.cos(ang) * 0.55D;
                double oz = Math.sin(ang) * 0.55D;
                proj.setPos(getX() + back.x + ox, getY() + 3.6D, getZ() + back.z + oz);
                proj.setDeltaMovement(new Vec3(ox * 0.22D, 1.22D + (i % 2) * 0.08D, oz * 0.22D));
                proj.setHomingTarget(null);
                sl.addFreshEntity(proj);
            }
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 3.6D, getZ(), 24, 1.1D, 1.2D, 1.1D, 0.12D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 3.8D, getZ(), 14, 0.7D, 1.4D, 0.7D, 0.10D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 3.2D, getZ(), 16, 1.2D, 0.9D, 1.2D, 0.08D);
        }
        if (ticks == 86) {
            setDeltaMovement(0.0D, 0.62D, 0.0D);
            JadeplumeSfxHelper.playLeapTakeoff(sl, getX(), getY(), getZ());
            sl.sendParticles(DENDRO_LIME_DUST, getX(), getY() + 0.4D, getZ(), 14, 1.0D, 0.3D, 1.0D, 0.06D);
            sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3D, getZ(), 8, 0.9D, 0.2D, 0.9D, 0.04D);
        }
        if (ticks >= 136) {
            setAnimState(STATE_IDLE);
            attackCooldown = 52;
        }
    }

    // Low spore shake (0..32) -> tall peacock charge (32..88) -> skyward roar (t=89) -> 3 AoE bursts (t=96, 104, 112) synced to 7.20s / 144t
    private void tickVolatileSporeCloud(ServerLevel sl, LivingEntity target, int ticks) {
        if (ticks < 88) {
            faceTarget(target, 8.0F);
            lockTelegraph(position(), getYRot());
            if (ticks % 4 == 0) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.6D, getZ(), 10, 2.2D, 0.8D, 2.2D, 0.04D);
                if (ticks >= 16) {
                    sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 1.1D, getZ(), 8, 2.4D, 0.5D, 2.4D, 0.05D);
                }
            }
            if (ticks >= 16 && ticks % 16 == 0) {
                JadeplumeSfxHelper.playSporeCloudChargeTick(sl, getX(), getY(), getZ(), ticks / 88.0F);
            }
        }
        if (ticks == 89) {
            JadeplumeSfxHelper.playSporeCloudRoar(sl, getX(), getY(), getZ());
        }
        if (ticks == 96 || ticks == 104 || ticks == 112) {
            int waveIdx = (ticks == 96) ? 0 : (ticks == 104 ? 1 : 2);
            JadeplumeSfxHelper.playSporeCloudPulse(sl, getX(), getY(), getZ(), waveIdx);
            double waveRadius = (ticks == 96) ? 6.2D : (ticks == 104 ? 7.6D : 8.8D);
            dealCircleDamage(sl, position(), waveRadius, 9.0F, 1.1D, ticks == 112);
            spawnDendroShockwaveRing(sl, waveRadius, 28);
            sl.sendParticles(DENDRO_LIME_DUST, getX(), getY() + 1.2D, getZ(), 22, 3.2D, 0.8D, 3.2D, 0.09D);
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 0.9D, getZ(), 18, 2.8D, 0.6D, 2.8D, 0.08D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.5D, getZ(), 20, 3.0D, 0.9D, 3.0D, 0.07D);
        }
        if (ticks >= 144) {
            setAnimState(STATE_IDLE);
            attackCooldown = 58;
        }
    }

    private void spawnDendroShockwaveRing(ServerLevel sl, double radius, int points) {
        spawnDendroShockwaveRingAt(sl, position(), radius, points);
    }

    private void spawnDendroShockwaveRingAt(ServerLevel sl, Vec3 center, double radius, int points) {
        for (int r = 0; r < points; r++) {
            double ang = (Math.PI * 2.0D * r) / points;
            double px = center.x + Math.cos(ang) * radius;
            double pz = center.z + Math.sin(ang) * radius;
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, px, center.y + 0.5D, pz, 2, 0.25D, 0.2D, 0.25D, 0.04D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, px, center.y + 0.9D, pz, 2, 0.3D, 0.3D, 0.3D, 0.05D);
        }
    }

    private double findSafeGroundY(ServerLevel sl, double x, double refY, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int startY = Mth.floor(refY) + 4;
        for (int y = startY; y >= startY - 12; y--) {
            BlockPos bp = new BlockPos(bx, y, bz);
            if (!sl.getBlockState(bp).getCollisionShape(sl, bp).isEmpty()
                    && sl.getBlockState(bp.above()).getCollisionShape(sl, bp.above()).isEmpty()) {
                return y + 1.0D;
            }
        }
        return refY;
    }

    // Activated Fury #1: 4.0s cocoon charge -> snap open roar (t=84) -> rhythmic orb storm (t=96..196) -> Exhausted Stun (11.40s / 228t)
    private void tickFeatherSpreading(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 12.0F);
        if (ticks >= 16 && ticks <= 76 && ticks % 20 == 0) {
            JadeplumeSfxHelper.playFeatherCocoonCharge(sl, getX(), getY(), getZ(), ticks / 84.0F);
        }
        if (ticks == 84) {
            JadeplumeSfxHelper.playFeatherSnapOpen(sl, getX(), getY(), getZ());
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 2.2D, getZ(), 24, 2.2D, 1.1D, 2.2D, 0.12D);
            sl.sendParticles(DENDRO_LIME_DUST, getX(), getY() + 2.0D, getZ(), 20, 2.0D, 1.0D, 2.0D, 0.10D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 2.4D, getZ(), 24, 2.4D, 1.2D, 2.4D, 0.08D);
        }
        if (ticks >= 96 && ticks <= 196 && ticks % 8 == 0) {
            int volleyIdx = (ticks - 96) / 8;
            JadeplumeSfxHelper.playFeatherOrbVolley(sl, getX(), getY(), getZ(), volleyIdx);
            float baseAng = ((ticks - 96) * 9.0F) - 90.0F;
            spawnSporeProjectile(sl, target, baseAng, false, false, -1.6F);
            spawnSporeProjectile(sl, target, -baseAng, false, false, 1.6F);
            sl.sendParticles(DENDRO_LIME_DUST, getX(), getY() + 2.4D, getZ(), 10, 1.5D, 0.8D, 1.5D, 0.08D);
            sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 2.4D, getZ(), 8, 1.3D, 0.7D, 1.3D, 0.08D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.2D, getZ(), 8, 1.4D, 0.8D, 1.4D, 0.12D);
        }
        if (ticks >= 228) {
            enterExhaustedStun(sl);
        }
    }

    // Activated Fury #2: tight 2-pass raptor charge (124t fury, 62t normal) -> direct collapse into Exhausted Stun
    private void tickFuriousCharge(ServerLevel sl, LivingEntity target, int ticks) {
        getNavigation().stop();
        boolean chargingPass1 = (ticks > CHARGE_AIM1_END && ticks <= CHARGE_RUN1_END);
        boolean chargingPass2 = (currentAttackIsFury && ticks > CHARGE_AIM2_END && ticks <= CHARGE_RUN2_END);
        boolean aiming = (ticks <= CHARGE_AIM1_END)
                || (currentAttackIsFury && ticks > CHARGE_PASS1_END && ticks <= CHARGE_AIM2_END);
        boolean braking = (ticks > CHARGE_RUN1_END && ticks <= CHARGE_PASS1_END);

        if (aiming) {
            chargeStuckTicks = 0;
            Vec3 dm = getDeltaMovement();
            setDeltaMovement(dm.x * 0.40D, dm.y, dm.z * 0.40D);
            double dx = target.getX() - getX();
            double dz = target.getZ() - getZ();
            if (dx * dx + dz * dz > 0.04D) {
                float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
                float nextYaw = Mth.approachDegrees(getYRot(), desiredYaw, 20.0F);
                setYRot(nextYaw);
                yBodyRot = nextYaw;
                yHeadRot = nextYaw;
                yawAngularVel = 0.0F;
            }
            Vec3 lead = target.position().add(target.getDeltaMovement().multiply(3.0D, 0.0D, 3.0D));
            Vec3 rawDir = new Vec3(lead.x - getX(), 0.0D, lead.z - getZ());
            chargeDir = rawDir.lengthSqr() > 0.01D ? rawDir.normalize() : Vec3.directionFromRotation(0.0F, getYRot());
            float dirYaw = (float) (Math.toDegrees(Math.atan2(chargeDir.z, chargeDir.x)) - 90.0D);
            lockTelegraph(position(), dirYaw);
            if (ticks == 7 || ticks == 69) {
                JadeplumeSfxHelper.playChargePrepareScrape(sl, getX(), getY(), getZ(), false);
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.2D, getZ(), 6, 0.65D, 0.15D, 0.65D, 0.03D);
            } else if (ticks == 13 || ticks == 75) {
                chargeHitTargets.clear();
                JadeplumeSfxHelper.playChargePrepareScrape(sl, getX(), getY(), getZ(), true);
                sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 0.3D, getZ(), 8, 0.75D, 0.2D, 0.75D, 0.05D);
            }
        } else if (chargingPass1 || chargingPass2) {
            if (ticks == CHARGE_AIM1_END + 1 || ticks == CHARGE_AIM2_END + 1) {
                chargeHitTargets.clear();
                JadeplumeSfxHelper.playChargeLaunch(sl, getX(), getY(), getZ());
            }
            if (chargeDir.lengthSqr() < 0.01D) {
                chargeDir = Vec3.directionFromRotation(0.0F, getYRot());
            }
            float dirYaw = (float) (Math.toDegrees(Math.atan2(chargeDir.z, chargeDir.x)) - 90.0D);
            float nextYaw = Mth.approachDegrees(getYRot(), dirYaw, 28.0F);
            setYRot(nextYaw);
            yBodyRot = nextYaw;
            yHeadRot = nextYaw;
            yawAngularVel = 0.0F;

            double spd = currentAttackIsFury ? 0.66D : 0.58D;
            setDeltaMovement(chargeDir.x * spd, getDeltaMovement().y, chargeDir.z * spd);

            double moved = Math.hypot(getX() - xo, getZ() - zo);
            if (this.horizontalCollision || moved < 0.14D) {
                chargeStuckTicks++;
            } else {
                chargeStuckTicks = 0;
            }
            boolean outOfArena = arenaHome != null
                    && position().distanceTo(arenaHome) > ARENA_LEASH_RADIUS - 1.5D
                    && chargeDir.dot(position().subtract(arenaHome)) > 0.0D;
            if (chargeStuckTicks >= 4 || outOfArena) {
                chargeStuckTicks = 0;
                setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
                JadeplumeSfxHelper.playChargeSkidBrake(sl, getX(), getY(), getZ());
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.35D, getZ(), 8, 0.6D, 0.2D, 0.6D, 0.04D);
                int runEnd = chargingPass1 ? CHARGE_RUN1_END : CHARGE_RUN2_END;
                entityData.set(DATA_STATE_TICKS, runEnd);
                return;
            }

            // Detached world-space running wake is rendered client-side via spawnClientAmbientParticles()
            if (ticks % 5 == 0) {
                JadeplumeSfxHelper.playFootstep(sl, getX(), getY(), getZ(), true);
            }
            // Forward-offset single-hit-per-pass collision sweep
            Vec3 hitCenter = position().add(chargeDir.scale(1.4D));
            double hitR = 3.0D;
            AABB hitBox = new AABB(hitCenter.x - hitR, hitCenter.y - 1.5D, hitCenter.z - hitR,
                    hitCenter.x + hitR, hitCenter.y + 3.8D, hitCenter.z + hitR);
            List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, hitBox,
                    e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
            for (LivingEntity v : victims) {
                if (chargeHitTargets.add(v.getUUID())) {
                    StavesElementBridge.dealElementalDamage(v, this, "DENDRO", 15.0F, 1.0F, false, 0.25F);
                    v.push(chargeDir.x * 0.85D, 0.36D, chargeDir.z * 0.85D);
                    JadeplumeSfxHelper.playChargeHitImpact(sl, v.getX(), v.getY(), v.getZ());
                    sl.sendParticles(DENDRO_GOLD_DUST, v.getX(), v.getY() + 1.0D, v.getZ(), 10, 0.55D, 0.45D, 0.55D, 0.10D);
                    sl.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 1.0D, v.getZ(), 8, 0.45D, 0.45D, 0.45D, 0.12D);
                }
            }
        } else if (braking) {
            Vec3 dm = getDeltaMovement();
            setDeltaMovement(dm.x * 0.45D, dm.y, dm.z * 0.45D);
            if (ticks == CHARGE_RUN1_END + 1) {
                JadeplumeSfxHelper.playChargeSkidBrake(sl, getX(), getY(), getZ());
                sl.sendParticles(DENDRO_GOLD_DUST, getX(), getY() + 0.35D, getZ(), 10, 0.9D, 0.25D, 0.9D, 0.06D);
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.30D, getZ(), 6, 0.8D, 0.2D, 0.8D, 0.04D);
            }
        }

        int endTick = currentAttackIsFury ? CHARGE_RUN2_END : CHARGE_PASS1_END;
        if (ticks >= endTick) {
            chargeStuckTicks = 0;
            if (currentAttackIsFury) {
                enterExhaustedStun(sl);
            } else {
                setAnimState(STATE_IDLE);
                attackCooldown = 46;
            }
        }
    }

    // Activated Fury #3: 4 ferocious crescent beak slams (5.40s / 108t, strikes at 31, 47, 63, 79) -> Exhausted Stun
    private void tickRapidPecks(ServerLevel sl, LivingEntity target, int ticks) {
        boolean lockedWindow = (ticks >= 25 && ticks <= 31) || (ticks >= 41 && ticks <= 47)
                || (ticks >= 57 && ticks <= 63) || (ticks >= 73 && ticks <= 79);
        if (ticks < 80) {
            if (!lockedWindow) {
                faceTarget(target, 18.0F);
                lockTelegraph(position(), getYRot());
            } else {
                lockTelegraph(position(), lockedAttackYaw);
            }
            boolean peckLunge = (ticks >= 24 && ticks <= 30) || (ticks >= 40 && ticks <= 46)
                    || (ticks >= 56 && ticks <= 62) || (ticks >= 72 && ticks <= 78);
            if (distanceTo(target) > 2.6D && ticks >= 18) {
                moveToward(target.position(), peckLunge ? 0.52D : 0.34D);
                if (ticks % 8 == 0) {
                    JadeplumeSfxHelper.playFootstep(sl, getX(), getY(), getZ(), true);
                    sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.18D, getZ(), 2, 0.45D, 0.08D, 0.45D, 0.02D);
                }
            }
        }
        if (ticks == 25 || ticks == 41 || ticks == 57 || ticks == 73) {
            float pBoost = (ticks == 73) ? 0.15F : ((ticks - 25) / 16.0F) * 0.05F;
            JadeplumeSfxHelper.playBeakCleaveWindup(sl, getX(), getY(), getZ(), pBoost);
        }
        if (ticks == 31 || ticks == 47 || ticks == 63 || ticks == 79) {
            float pBoost = (ticks == 79) ? -0.06F : ((ticks == 63) ? 0.08F : 0.02F);
            JadeplumeSfxHelper.playBeakCleaveImpact(sl, getX(), getY(), getZ(), pBoost);
            dealConeDamage(sl, 5.8D, 95.0D, (ticks == 79) ? 15.5F : 13.0F, (ticks == 79) ? 1.25D : 0.9D);
            Vec3 f = Vec3.directionFromRotation(0.0F, lockedAttackYaw).scale(2.8D);
            sl.sendParticles(DENDRO_GOLD_DUST, getX() + f.x, getY() + 0.65D, getZ() + f.z, 12, 0.9D, 0.3D, 0.9D, 0.10D);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX() + f.x, getY() + 0.7D, getZ() + f.z, 8, 0.8D, 0.3D, 0.8D, 0.08D);
            sl.sendParticles(ParticleTypes.CRIT, getX() + f.x, getY() + 0.6D, getZ() + f.z, 12, 0.8D, 0.2D, 0.8D, 0.12D);
        }
        if (ticks >= 108) {
            enterExhaustedStun(sl);
        }
    }

    // Scorched reaction: flinch + fling 3 destructible planted Scorched Spore Pods (4.80s / 96t)
    private void tickProliferatingSpores(ServerLevel sl, LivingEntity target, int ticks) {
        faceTarget(target, 10.0F);
        if (ticks == 34 || ticks == 48 || ticks == 62) {
            int idx = (ticks == 34) ? 0 : (ticks == 48 ? 1 : 2);
            JadeplumeSfxHelper.playScorchedPodFling(sl, getX(), getY(), getZ(), idx);
            float spread = (idx == 0) ? -36.0F : (idx == 1 ? 0.0F : 36.0F);
            spawnScorchedPlantedPod(sl, target, spread, (idx - 1) * 1.1F, 5.5D + idx * 1.1D);
        }
        if (ticks >= 96) {
            setElementalState(ELEMENTAL_NORMAL);
            setAnimState(STATE_IDLE);
            attackCooldown = 50;
        }
    }

    private void spawnScorchedPlantedPod(ServerLevel sl, LivingEntity target, float yawOffsetDeg, float sideOffset, double targetDist) {
        JadeplumeSporeProjectileEntity proj = new JadeplumeSporeProjectileEntity(
                TeyvatBossesEntities.jadeplumeSpore(), sl, this, true);
        Vec3 right = Vec3.directionFromRotation(0.0F, getYRot() + 90.0F);
        Vec3 back = Vec3.directionFromRotation(0.0F, getYRot()).scale(-0.65D);
        proj.setPos(getX() + right.x * sideOffset + back.x, getY() + 3.0D, getZ() + right.z * sideOffset + back.z);
        Vec3 to = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
        float baseYaw = to.lengthSqr() > 0.04D
                ? (float) Math.toDegrees(Math.atan2(-to.x, to.z)) + yawOffsetDeg
                : getYRot() + yawOffsetDeg;
        double rad = Math.toRadians(baseYaw);
        double dist = Mth.clamp(targetDist, 5.5D, 8.5D);
        double flightTicks = 22.0D;
        double gravity = 0.045D;
        double vx = (-Math.sin(rad) * dist) / flightTicks;
        double vz = (Math.cos(rad) * dist) / flightTicks;
        double vy = 0.5D * gravity * flightTicks - (3.0D / flightTicks);
        proj.setDeltaMovement(new Vec3(vx, Mth.clamp(vy, 0.34D, 0.72D), vz));
        proj.setHomingTarget(null);
        sl.addFreshEntity(proj);
    }

    private void enterExhaustedStun(ServerLevel sl) {
        furyGauge = 0;
        pendingActivatedRoar = false;
        setElementalState(ELEMENTAL_NORMAL);
        setAnimState(STATE_EXHAUSTED_STUN);
        float maxHp = getMaxHealth();
        float ratio = maxHp > 0.0F ? (getHealth() / maxHp) : 0.0F;
        float nextWake = -1.0F;
        for (float threshold : EXHAUSTED_WAKE_THRESHOLDS) {
            if (threshold < ratio - 0.015F) {
                nextWake = maxHp * threshold;
                break;
            }
        }
        this.exhaustedWakeHp = nextWake;
        JadeplumeSfxHelper.playExhaustedCollapse(sl, getX(), getY(), getZ());
        sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.0D, getZ(), 24, 1.6D, 0.6D, 1.6D, 0.04D);
        notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.jadeplume_terrorshroom.exhausted", ChatFormatting.GREEN);
    }

    private void wakeFromExhaustedStun(ServerLevel sl) {
        this.exhaustedWakeHp = -1.0F;
        JadeplumeSfxHelper.playExhaustedWakeUp(sl, getX(), getY(), getZ());
        sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.4D, getZ(), 22, 1.4D, 0.8D, 1.4D, 0.08D);
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.2D, getZ(), 16, 1.3D, 0.7D, 1.3D, 0.06D);
        sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 10, 1.0D, 0.5D, 1.0D, 0.05D);
        setAnimState(STATE_IDLE);
        attackCooldown = 16;
    }

    private void tickExhaustedStun(ServerLevel sl, int ticks) {
        if (exhaustedWakeHp > 0.0F && getHealth() <= exhaustedWakeHp) {
            wakeFromExhaustedStun(sl);
            return;
        }
        getNavigation().stop();
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        if (ticks >= 180) {
            setAnimState(STATE_IDLE);
            attackCooldown = 40;
        }
    }

    private void spawnSporeProjectile(ServerLevel sl, LivingEntity target, float yawOffsetDeg, boolean scorched, boolean leafDart, float sideOffset) {
        JadeplumeSporeProjectileEntity proj = new JadeplumeSporeProjectileEntity(
                TeyvatBossesEntities.jadeplumeSpore(), sl, this, scorched);
        proj.setLeafDart(leafDart && !scorched);
        Vec3 right = Vec3.directionFromRotation(0.0F, getYRot() + 90.0F);
        Vec3 back = Vec3.directionFromRotation(0.0F, getYRot()).scale(-0.65D);
        double spawnY = getY() + (scorched ? 2.9D : 3.5D);
        proj.setPos(getX() + right.x * sideOffset + back.x, spawnY, getZ() + right.z * sideOffset + back.z);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(proj.position());
        double horiz = Math.max(0.1D, Math.hypot(to.x, to.z));
        if (scorched) {
            // Solve ballistic parabolic arc toward the player's zone with lateral fan spread
            double flightTicks = Mth.clamp(horiz / 0.58D, 12.0D, 32.0D);
            double gravity = 0.045D;
            double baseYaw = Math.toDegrees(Math.atan2(-to.x, to.z)) + yawOffsetDeg;
            double rad = Math.toRadians(baseYaw);
            double hSpeed = Mth.clamp(horiz / flightTicks, 0.32D, 0.78D);
            double vx = -Math.sin(rad) * hSpeed;
            double vz = Math.cos(rad) * hSpeed;
            double vy = Mth.clamp((to.y + 0.5D * gravity * flightTicks * flightTicks) / flightTicks, 0.25D, 0.82D);
            proj.setDeltaMovement(new Vec3(vx, vy, vz));
            proj.setHomingTarget(null);
        } else {
            float baseYaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z)) + yawOffsetDeg;
            double rad = Math.toRadians(baseYaw);
            double vx = -Math.sin(rad);
            double vz = Math.cos(rad);
            double vy = Mth.clamp(to.y / horiz, -0.35D, 0.35D);
            double speed = leafDart ? 0.84D : 0.76D;
            proj.setDeltaMovement(new Vec3(vx, vy, vz).normalize().scale(speed));
            proj.setHomingTarget(target);
        }
        sl.addFreshEntity(proj);
    }

    private void dealCircleDamage(ServerLevel sl, Vec3 center, double radius, float dmg, double knockback, boolean poison) {
        AABB box = new AABB(center.x - radius, center.y - 2.0D, center.z - radius,
                center.x + radius, center.y + 4.0D, center.z + radius);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity v : victims) {
            if (v.position().distanceTo(center) <= radius) {
                StavesElementBridge.dealElementalDamage(v, this, "DENDRO", dmg, 1.0F, false, 0.25F);
                Vec3 kb = v.position().subtract(center);
                if (kb.lengthSqr() > 1.0E-4D) {
                    kb = new Vec3(kb.x, 0.0D, kb.z).normalize().scale(knockback * 0.45D);
                    v.push(kb.x, 0.28D, kb.z);
                }
                if (poison) {
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                }
            }
        }
    }

    private void dealConeDamage(ServerLevel sl, double range, double halfAngleDeg, float dmg, double knockback) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, lockedAttackYaw);
        double cosMin = Math.cos(Math.toRadians(halfAngleDeg));
        AABB box = getBoundingBox().inflate(range, 2.5D, range);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity v : victims) {
            Vec3 to = v.position().subtract(position());
            double d = Math.hypot(to.x, to.z);
            if (d <= range && d > 0.05D) {
                Vec3 dir = new Vec3(to.x / d, 0.0D, to.z / d);
                if (dir.dot(forward) >= cosMin) {
                    StavesElementBridge.dealElementalDamage(v, this, "DENDRO", dmg, 1.0F, false, 0.25F);
                    v.push(dir.x * knockback * 0.45D, 0.24D, dir.z * knockback * 0.45D);
                }
            }
        }
    }

    private void spawnRewardAndAnchor(ServerLevel sl) {
        if (blossomSpawned) return;
        blossomSpawned = true;
        Vec3 home = (arenaHome != null) ? arenaHome : position();
        int surfY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(home).getX(), BlockPos.containing(home).getZ());
        Vec3 safePos = new Vec3(home.x, Math.max(home.y, surfY), home.z);
        TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM, safePos.add(0.0D, 0.2D, 0.0D), getYRot());
    }

    private void faceTarget(LivingEntity target, float maxTurn) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        if (dx * dx + dz * dz < 0.04D) {
            yawAngularVel *= 0.60F;
            return;
        }
        float desired = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float diff = Mth.wrapDegrees(desired - yBodyRot);
        if (Math.abs(diff) < 1.8F) {
            yawAngularVel *= 0.55F;
        } else {
            float cap = Math.min(maxTurn, 4.2F);
            float desiredVel = Mth.clamp(diff * 0.16F, -cap, cap);
            yawAngularVel = Mth.clamp(yawAngularVel + Mth.clamp(desiredVel - yawAngularVel, -0.55F, 0.55F), -cap, cap);
        }
        float next = Mth.wrapDegrees(yBodyRot + yawAngularVel);
        setYRot(next);
        yBodyRot = next;
        yHeadRot = next;
    }

    private void moveToward(Vec3 dest, double speed) {
        Vec3 diff = dest.subtract(position());
        double horiz = Math.hypot(diff.x, diff.z);
        if (horiz > 0.25D) {
            double clamped = Math.min(speed, 0.22D);
            Vec3 fwd = Vec3.directionFromRotation(0.0F, yBodyRot);
            setDeltaMovement(fwd.x * clamped, getDeltaMovement().y, fwd.z * clamped);
        }
    }

    private boolean isValidCombatTarget(@Nullable LivingEntity le) {
        if (le == null || !le.isAlive() || le == this || le instanceof JadeplumeTerrorshroomEntity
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
        List<ServerPlayer> players = sl.players();
        Player best = null;
        double bestDist = AGGRO_RANGE * AGGRO_RANGE;
        for (ServerPlayer p : players) {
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

    private void playDeathSound(ServerLevel sl) {
        JadeplumeSfxHelper.playDeathStart(sl, getX(), getY(), getZ());
    }

    private void spawnClientAmbientParticles() {
        if (tickCount % 4 == 0) {
            int el = getElementalState();
            if (el == ELEMENTAL_ACTIVATED) {
                level().addParticle(DENDRO_LIME_DUST,
                        getX() + (random.nextDouble() - 0.5D) * 2.8D,
                        getY() + 0.9D + random.nextDouble() * 2.4D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.8D,
                        0.0D, 0.05D, 0.0D);
                level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        getX() + (random.nextDouble() - 0.5D) * 2.6D,
                        getY() + 1.0D + random.nextDouble() * 2.4D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.6D,
                        0.0D, 0.04D, 0.0D);
            } else if (el == ELEMENTAL_SCORCHED) {
                level().addParticle(ParticleTypes.FLAME,
                        getX() + (random.nextDouble() - 0.5D) * 2.4D,
                        getY() + 0.8D + random.nextDouble() * 2.2D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.4D,
                        0.0D, 0.05D, 0.0D);
                if (tickCount % 8 == 0) {
                    level().addParticle(ParticleTypes.SMOKE,
                            getX() + (random.nextDouble() - 0.5D) * 2.2D,
                            getY() + 1.2D + random.nextDouble() * 1.8D,
                            getZ() + (random.nextDouble() - 0.5D) * 2.2D,
                            0.0D, 0.04D, 0.0D);
                }
            } else {
                level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR,
                        getX() + (random.nextDouble() - 0.5D) * 2.8D,
                        getY() + 1.2D + random.nextDouble() * 2.0D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.8D,
                        0.0D, 0.02D, 0.0D);
                if (tickCount % 12 == 0) {
                    level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                            getX() + (random.nextDouble() - 0.5D) * 2.4D,
                            getY() + 1.0D + random.nextDouble() * 1.6D,
                            getZ() + (random.nextDouble() - 0.5D) * 2.4D,
                            0.0D, 0.02D, 0.0D);
                }
            }
        }
        int st = getAnimState();
        int stTicks = getStateTicks();
        int el = getElementalState();
        if (st == STATE_SUBDUED && tickCount % 25 == 0) {
            level().addParticle(ParticleTypes.HEART,
                    getX() + (random.nextDouble() - 0.5D) * 1.6D,
                    getY() + 1.6D + random.nextDouble() * 0.6D,
                    getZ() + (random.nextDouble() - 0.5D) * 1.6D,
                    0.0D, 0.02D, 0.0D);
        } else if (st == STATE_VOLATILE_SPORE_CLOUD && stTicks >= 114 && stTicks <= 136 && stTicks % 4 == 0) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(DENDRO_GOLD_DUST,
                        getX() + (random.nextDouble() - 0.5D) * 8.4D,
                        getY() + 0.15D + random.nextDouble() * 0.5D,
                        getZ() + (random.nextDouble() - 0.5D) * 8.4D,
                        0.0D, 0.02D, 0.0D);
                level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR,
                        getX() + (random.nextDouble() - 0.5D) * 8.0D,
                        getY() + 0.3D + random.nextDouble() * 0.8D,
                        getZ() + (random.nextDouble() - 0.5D) * 8.0D,
                        0.0D, 0.03D, 0.0D);
            }
        } else if (st == STATE_FEATHER_SPREADING && stTicks >= 12 && stTicks <= 82 && stTicks % 4 == 0) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(DENDRO_LIME_DUST,
                        getX() + (random.nextDouble() - 0.5D) * 3.2D,
                        getY() + 1.2D + random.nextDouble() * 1.8D,
                        getZ() + (random.nextDouble() - 0.5D) * 3.2D,
                        0.0D, 0.05D, 0.0D);
                level().addParticle(DENDRO_GOLD_DUST,
                        getX() + (random.nextDouble() - 0.5D) * 2.4D,
                        getY() + 1.4D + random.nextDouble() * 1.6D,
                        getZ() + (random.nextDouble() - 0.5D) * 2.4D,
                        0.0D, 0.04D, 0.0D);
            }
        } else if (st == STATE_FURIOUS_CHARGE) {
            boolean runPass1 = (stTicks > CHARGE_AIM1_END && stTicks <= CHARGE_RUN1_END);
            boolean runPass2 = (el == ELEMENTAL_ACTIVATED && stTicks > CHARGE_AIM2_END && stTicks <= CHARGE_RUN2_END);
            if (runPass1 || runPass2) {
                Vec3 back = Vec3.directionFromRotation(0.0F, yBodyRot).scale(-1.5D);
                for (int i = 0; i < 2; i++) {
                    level().addParticle(DENDRO_LIME_DUST,
                            getX() + back.x + (random.nextDouble() - 0.5D) * 1.4D,
                            getY() + 0.5D + random.nextDouble() * 0.6D,
                            getZ() + back.z + (random.nextDouble() - 0.5D) * 1.4D,
                            0.0D, 0.03D, 0.0D);
                    level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR,
                            getX() + back.x + (random.nextDouble() - 0.5D) * 1.2D,
                            getY() + 0.6D + random.nextDouble() * 0.5D,
                            getZ() + back.z + (random.nextDouble() - 0.5D) * 1.2D,
                            0.0D, 0.03D, 0.0D);
                }
                if (stTicks % 3 == 0) {
                    level().addParticle(DENDRO_GOLD_DUST,
                            getX() + back.x * 0.8D + (random.nextDouble() - 0.5D) * 1.2D,
                            getY() + 0.25D,
                            getZ() + back.z * 0.8D + (random.nextDouble() - 0.5D) * 1.2D,
                            0.0D, 0.04D, 0.0D);
                    level().addParticle(ParticleTypes.CLOUD,
                            getX() + back.x * 0.6D + (random.nextDouble() - 0.5D) * 1.0D,
                            getY() + 0.22D,
                            getZ() + back.z * 0.6D + (random.nextDouble() - 0.5D) * 1.0D,
                            0.0D, 0.02D, 0.0D);
                }
                if (stTicks % 5 == 0) {
                    level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            getX() + back.x * 0.6D + (random.nextDouble() - 0.5D) * 1.0D,
                            getY() + 0.28D,
                            getZ() + back.z * 0.6D + (random.nextDouble() - 0.5D) * 1.0D,
                            0.0D, 0.02D, 0.0D);
                    level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                            getX() + back.x * 0.7D + (random.nextDouble() - 0.5D) * 1.2D,
                            getY() + 0.4D,
                            getZ() + back.z * 0.7D + (random.nextDouble() - 0.5D) * 1.2D,
                            0.0D, 0.04D, 0.0D);
                }
            } else if (stTicks > CHARGE_RUN1_END && stTicks <= CHARGE_PASS1_END && stTicks % 3 == 0) {
                for (int i = 0; i < 2; i++) {
                    level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            getX() + (random.nextDouble() - 0.5D) * 1.0D,
                            getY() + 0.25D,
                            getZ() + (random.nextDouble() - 0.5D) * 1.0D,
                            0.0D, 0.03D, 0.0D);
                }
            }
        } else if (st == STATE_EXHAUSTED_STUN && stTicks % 16 == 0) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.SMOKE,
                        getX() + (random.nextDouble() - 0.5D) * 1.4D,
                        getY() + 1.0D + random.nextDouble() * 0.5D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.4D,
                        0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PHANTOM_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Subdued", getAnimState() == STATE_SUBDUED);
        tag.putInt("SubduedTicks", subduedTicks);
        tag.putBoolean("BlossomSpawned", blossomSpawned);
        super.addAdditionalSaveData(tag);
        if (arenaHome != null) {
            tag.putDouble("HomeX", arenaHome.x);
            tag.putDouble("HomeY", arenaHome.y);
            tag.putDouble("HomeZ", arenaHome.z);
        }
        tag.putBoolean("Awakened", awakened);
        tag.putInt("FuryGauge", furyGauge);
        tag.putInt("ElementalState", getElementalState());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        blossomSpawned = tag.getBoolean("BlossomSpawned");
        subduedTicks = tag.getInt("SubduedTicks");
        if (tag.getBoolean("Subdued")) {
            entityData.set(DATA_ANIM_STATE, STATE_SUBDUED);
            bossEvent.setVisible(false);
        }
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            arenaHome = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
        }
        awakened = tag.getBoolean("Awakened");
        furyGauge = tag.getInt("FuryGauge");
        setElementalState(tag.getInt("ElementalState"));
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
