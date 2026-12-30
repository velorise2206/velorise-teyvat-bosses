package com.velorise.teyvatbosses.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * Overhauled Cryo Regisvine World Boss (Genshin Impact-faithful edition).
 *
 * <p>Core mechanics synced 1:1 with Genshin Impact gameplay:
 * <ul>
 *   <li>Dormant curled bud -> Dramatic petal-bloom Awakening shockwave at 13 blocks.</li>
 *   <li>Two-phase Cryo Weakpoint Core loop: <b>Roots Core (12U)</b> <-> <b>Corolla Core (6U)</b>
 *       with exact phase-shift alerts, 80% resistance while core is intact, 2.2x Corolla vulnerability
 *       window during head slams, and 13s collapsed Stun state (1.55x damage).</li>
 *   <li>Full moveset with 3D entities & frame-synced hitboxes: 2-pass Twin Pod Cross-Lasers hitting the floor,
 *       8-shard outward-curving Homing Cryo Darts, Single & Triple player-tracking Head Slams erupting 3D ice spikes,
 *       continuous 360° Whip Spin sector hitbox, Frost Field + 10 chasing 3D Ice Pillars, and 360° Rotary Corolla Beam.</li>
 * </ul>
 */
public class CryoRegisvineEntity extends Monster {

    public static final int STATE_DORMANT = 0;
    public static final int STATE_AWAKEN  = 1;
    public static final int STATE_COMBAT  = 2;
    public static final int STATE_STUNNED = 3;
    public static final int STATE_DEATH   = 4;

    public static final int ANIM_DORMANT          = 0;
    public static final int ANIM_AWAKEN           = 1;
    public static final int ANIM_IDLE_COMBAT      = 2;
    public static final int ANIM_ICE_BEAMS_CROSS  = 3;
    public static final int ANIM_HOMING_ICICLES   = 4;
    public static final int ANIM_FACEPLANT_SINGLE = 5;
    public static final int ANIM_FACEPLANT_TRIPLE = 6;
    public static final int ANIM_SPIN_FROST_RING  = 7;
    public static final int ANIM_BLIZZARD_CHANNEL = 8;
    public static final int ANIM_FLAIL_360        = 9;
    public static final int ANIM_HALF_FLAIL_COMBO = 10;
    public static final int ANIM_ROTARY_SPRAY     = 11;
    public static final int ANIM_STUNNED          = 12;
    public static final int ANIM_DEATH            = 13;

    public static final String[] ANIM_NAMES = {
            "dormant_buried",
            "awaken_emerge",
            "idle_combat",
            "ice_beams_cross",
            "homing_icicles",
            "faceplant_single",
            "faceplant_triple",
            "spin_frost_ring",
            "blizzard_channel",
            "flail_360",
            "half_flail_combo",
            "rotary_spray_beam",
            "stunned_paralyzed",
            "death_wither"
    };

    public static final int[] ANIM_DURATIONS_TICKS = {
            60, 44, 80, 60, 52, 58, 84, 68, 96, 68, 80, 96, 80, 52
    };

    public static final float ROOTS_SHIELD_UNITS = 12.0F;
    public static final float COROLLA_SHIELD_UNITS = 6.0F;
    private static final int STUN_DURATION_TICKS = 120; // 6.0 seconds

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ANIM_ID =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SHIELD_PROGRESS =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COROLLA_PHASE =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_INNER_RING_TICKS =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_OUTER_RING_TICKS =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_OUTER_RING_SWEEP =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ATTACK_START_YAW =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ROOT_YAW =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_RADIUS =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_X =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Y =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Z =
            SynchedEntityData.defineId(CryoRegisvineEntity.class, EntityDataSerializers.FLOAT);

    private static volatile boolean SHIELD_LISTENER_REGISTERED = false;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.velorise_teyvat_bosses.cryo_regisvine"),
            BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private Vec3 anchorPos = Vec3.ZERO;
    private boolean anchorInitialized = false;
    private int stateTicks = 0;
    private int serverAnimTick = 0;
    private int clientAnimTick = 0;
    private int lastSyncedAnimId = -1;
    private int lastSyncedEpoch = -1;
    private int attackCooldown = 26;
    private int noPlayerTicks = 0;
    private int creativeEngageTicks = 0;
    private int lastAttackAnim = -1;
    private int closeCampTicks = 0;
    private float attackStartYaw = 0.0F;
    private int innerRingTicks = 0;
    private int outerRingTicks = 0;
    private int corollaPhaseTicks = 0;
    private int unbrokenCoreTicks = 0;
    private int queuedNextAnim = -1;
    private int homingBarrageCount = 4;
    private final java.util.Map<java.util.UUID, Integer> rotaryHitCounts = new java.util.HashMap<>();
    private final java.util.Map<java.util.UUID, Integer> beamHitLastTick = new java.util.HashMap<>();
    private final java.util.List<PendingSpikeTrail> pendingSpikeTrails = new java.util.ArrayList<>();

    private static final class PendingSpikeTrail {
        final double originX, originZ;
        final float baseYawDeg;
        final float damagePerSpike;
        int step = 0;
        int cooldown = 0;
        PendingSpikeTrail(double ox, double oz, float yawDeg, float dmg) {
            this.originX = ox; this.originZ = oz; this.baseYawDeg = yawDeg; this.damagePerSpike = dmg;
        }
    }
    private float tripleSlamYaw = 0.0F;
    private boolean customDeathHandled = false;
    private final BossDamageCap damageCap = new BossDamageCap();
    private final BossShieldBreakCap shieldCap = new BossShieldBreakCap();
    private float fallbackShield = 0.0F;
    private boolean phaseShieldActive = false;
    private boolean forwardingVanillaPyro = false;
    private int lastVanillaPyroTick = -100;

    public CryoRegisvineEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        TeyvatBossesConfig.applyBossScaling(this, "cryo_regisvine");
        this.xpReward = 600;
        this.setPersistenceRequired();
        this.addTag("VeloriseInnateChecked");
        ensureShieldBreakListener();
    }

    private static void ensureShieldBreakListener() {
        if (!SHIELD_LISTENER_REGISTERED && StavesElementBridge.isAvailable()) {
            SHIELD_LISTENER_REGISTERED = true;
            StavesElementBridge.registerShieldBreakListener((level, target, attacker, shieldElem, breakerElem) -> {
                if (target instanceof CryoRegisvineEntity boss && boss.isAlive() && boss.phaseShieldActive
                        && (boss.getBossState() == STATE_COMBAT || boss.getBossState() == STATE_AWAKEN)) {
                    if (boss.shieldCap.syncFromStavesAndCheckBreak(boss)) {
                        boss.onCorollaShieldBroken(level);
                    } else {
                        boss.entityData.set(DATA_SHIELD_PROGRESS, boss.shieldCap.getProgress());
                    }
                }
            });
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 520.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, 22.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HAS_TARGET, false);
        builder.define(DATA_STATE, STATE_DORMANT);
        builder.define(DATA_ANIM_ID, ANIM_DORMANT);
        builder.define(DATA_ANIM_EPOCH, 0);
        builder.define(DATA_SHIELD_PROGRESS, 0.0F);
        builder.define(DATA_COROLLA_PHASE, 0);
        builder.define(DATA_INNER_RING_TICKS, 0);
        builder.define(DATA_OUTER_RING_TICKS, 0);
        builder.define(DATA_OUTER_RING_SWEEP, 0.0F);
        builder.define(DATA_ATTACK_START_YAW, 0.0F);
        builder.define(DATA_ROOT_YAW, 0.0F);
        builder.define(DATA_TELEGRAPH_RADIUS, 0.0F);
        builder.define(DATA_TELEGRAPH_X, 0.0F);
        builder.define(DATA_TELEGRAPH_Y, 0.0F);
        builder.define(DATA_TELEGRAPH_Z, 0.0F);
    }

    public int getBossState() { return entityData.get(DATA_STATE); }
    public boolean hasActiveCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public int getAnimId() { return entityData.get(DATA_ANIM_ID); }
    public int getAnimTick() { return level().isClientSide() ? clientAnimTick : serverAnimTick; }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }
    public float getShieldProgress() { return entityData.get(DATA_SHIELD_PROGRESS); }
    public int getCorollaPhase() { return entityData.get(DATA_COROLLA_PHASE); }
    public float getRootYaw() { return entityData.get(DATA_ROOT_YAW); }
    public int getInnerRingTicks() { return entityData.get(DATA_INNER_RING_TICKS); }
    public int getOuterRingTicks() { return entityData.get(DATA_OUTER_RING_TICKS); }
    public float getOuterRingSweep() { return entityData.get(DATA_OUTER_RING_SWEEP); }
    public float getAttackStartYaw() { return entityData.get(DATA_ATTACK_START_YAW); }
    private void setAttackStartYaw(float yaw) {
        this.attackStartYaw = yaw;
        this.entityData.set(DATA_ATTACK_START_YAW, yaw);
    }
    public float getTelegraphRadius() { return entityData.get(DATA_TELEGRAPH_RADIUS); }
    public Vec3 getTelegraphPos() {
        return new Vec3(entityData.get(DATA_TELEGRAPH_X), entityData.get(DATA_TELEGRAPH_Y), entityData.get(DATA_TELEGRAPH_Z));
    }

    private void setTelegraph(Vec3 pos, float radius) {
        entityData.set(DATA_TELEGRAPH_X, (float) pos.x);
        entityData.set(DATA_TELEGRAPH_Y, (float) pos.y);
        entityData.set(DATA_TELEGRAPH_Z, (float) pos.z);
        entityData.set(DATA_TELEGRAPH_RADIUS, radius);
    }

    private void setForwardTelegraph(float yawDeg, double forwardDist, float radius) {
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 center = position().add(-Math.sin(rad) * forwardDist, 0.0D, Math.cos(rad) * forwardDist);
        setTelegraph(center, radius);
    }

    private void clearTelegraph() {
        entityData.set(DATA_TELEGRAPH_RADIUS, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (level().isClientSide() && (DATA_ANIM_EPOCH.equals(key) || DATA_ANIM_ID.equals(key))) {
            lastSyncedAnimId = getAnimId();
            lastSyncedEpoch = getAnimEpoch();
            clientAnimTick = 0;
        }
    }

    public String getCurrentAnimName() {
        int id = getAnimId();
        return (id >= 0 && id < ANIM_NAMES.length) ? ANIM_NAMES[id] : "idle_combat";
    }

    private void transitionTo(int newState, int animId) {
        entityData.set(DATA_STATE, newState);
        entityData.set(DATA_ANIM_ID, animId);
        entityData.set(DATA_ANIM_EPOCH, entityData.get(DATA_ANIM_EPOCH) + 1);
        clearTelegraph();
        serverAnimTick = 0;
        stateTicks = 0;
    }

    private void playAnim(int animId) {
        entityData.set(DATA_ANIM_ID, animId);
        entityData.set(DATA_ANIM_EPOCH, entityData.get(DATA_ANIM_EPOCH) + 1);
        clearTelegraph();
        serverAnimTick = 0;
    }

    private void applyPhaseShield() {
        boolean isRoots = (getCorollaPhase() == 0);
        float shieldUnits = isRoots ? ROOTS_SHIELD_UNITS : COROLLA_SHIELD_UNITS;
        float minSec = TeyvatBossesConfig.get().minShieldBreakSeconds * (isRoots ? 1.0F : 0.70F);
        shieldCap.activate(this, "CRYO", shieldUnits, shieldUnits * 6.5F, true, 0.15F, minSec);
        fallbackShield = StavesElementBridge.isAvailable() ? 0.0F : shieldUnits * 6.5F;
        phaseShieldActive = true;
        entityData.set(DATA_SHIELD_PROGRESS, 1.0F);
    }

    private void notifyNearbyPlayers(ServerLevel sl, String translationKey) {
        Component msg = Component.translatable(translationKey).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD);
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(this) <= 38.0D * 38.0D) {
                sp.displayClientMessage(msg, true);
            }
        }
    }

    public void onCorollaShieldBroken(ServerLevel level) {
        if (!phaseShieldActive && getBossState() == STATE_STUNNED) return;
        phaseShieldActive = false;
        fallbackShield = 0.0F;
        shieldCap.clear(this);
        transitionTo(STATE_STUNNED, ANIM_STUNNED);
        entityData.set(DATA_SHIELD_PROGRESS, 0.0F);
        playSfx(level, getX(), getY(), getZ(), "sfx.cryo_core_break", SoundEvents.WITHER_BREAK_BLOCK, 1.9F, 0.96F);
        playSfx(level, getX(), getY(), getZ(), "sfx.cryo_ice_spike_shatter", SoundEvents.GLASS_BREAK, 1.95F, 0.88F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.5F, 0.65F);
        level.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 2.4D, getZ(), 72, 2.6D, 2.0D, 2.6D, 0.15D);
        level.sendParticles(ParticleTypes.ITEM_SNOWBALL, getX(), getY() + 1.6D, getZ(), 36, 2.2D, 1.2D, 2.2D, 0.18D);
        notifyNearbyPlayers(level, "message.velorise_teyvat_bosses.cryo_regisvine.core_broken");
    }

    private boolean isCorollaVulnerableWindow() {
        if (getCorollaPhase() != 1) return false;
        int anim = getAnimId();
        int t = serverAnimTick;
        if (anim == ANIM_FACEPLANT_SINGLE && t >= 20 && t <= 40) return true;
        if (anim == ANIM_FACEPLANT_TRIPLE && ((t >= 16 && t <= 23) || (t >= 36 && t <= 43) || (t >= 56 && t <= 70))) return true;
        return anim == ANIM_HALF_FLAIL_COMBO && t >= 58 && t <= 70;
    }

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) { return false; }

    @Override
    protected boolean shouldDespawnInPeaceful() { return false; }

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

    private boolean isVanillaFireHit(DamageSource source) {
        if (BossDamageCap.isEnvironmentalFireHazard(source)) return false;
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return true;
        if (source.getDirectEntity() != null && source.getDirectEntity().isOnFire()) return true;
        if (source.getEntity() instanceof LivingEntity le) {
            var reg = level().registryAccess().registry(net.minecraft.core.registries.Registries.ENCHANTMENT).orElse(null);
            if (reg != null) {
                var fireAspect = reg.getHolder(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT).orElse(null);
                if (fireAspect != null && net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(fireAspect, le.getMainHandItem()) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL) || BossDamageCap.isEnvironmentalFireHazard(source)) {
            if (isOnFire()) clearFire();
            return false;
        }
        int st = getBossState();
        if (st == STATE_DEATH || st == STATE_AWAKEN) return false;
        if (!level().isClientSide()) {
            boolean creativeAttacker = (source.getEntity() instanceof Player cp && cp.isCreative())
                    || (source.getDirectEntity() instanceof Player cp2 && cp2.isCreative());
            if (creativeAttacker) {
                creativeEngageTicks = 240; // 12s active Creative testing engagement
                noPlayerTicks = 0;
            }
            LivingEntity attacker = BossPhysicsHelper.resolveCombatAttacker(source, this::isValidCombatTarget);
            if (attacker != null) {
                setLastHurtByMob(attacker);
                setTarget(attacker);
            }
            if (st == STATE_DORMANT) {
                awaken((ServerLevel) level());
                return false;
            }
        }
        String imbuedSwordElem = null;
        if (st == STATE_STUNNED) {
            amount *= 1.55F;
        } else if (StavesElementBridge.isAvailable()) {
            if (StavesElementBridge.hasElementalShield(this)) {
                imbuedSwordElem = StavesElementBridge.resolveImbuedSwordElement(this, source);
                if (imbuedSwordElem == null && !level().isClientSide() && !forwardingVanillaPyro && isVanillaFireHit(source)) {
                    clearFire();
                    if ((tickCount - lastVanillaPyroTick) >= 20) {
                        lastVanillaPyroTick = tickCount;
                        if (level() instanceof ServerLevel sl) {
                            sl.playSound(null, getX(), getY() + 1.4D, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.75F, 1.35F);
                            sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.5D, getZ(), 8, 0.8D, 0.6D, 0.8D, 0.04D);
                        }
                        LivingEntity atk = source.getEntity() instanceof LivingEntity le ? le : null;
                        float gauge = isCorollaVulnerableWindow() ? 0.75F : 0.45F;
                        forwardingVanillaPyro = true;
                        try {
                            StavesElementBridge.dealElementalDamage(this, atk, "PYRO", 1.5F, gauge, true, 0.0F);
                        } finally {
                            forwardingVanillaPyro = false;
                        }
                        if (level() instanceof ServerLevel sl) {
                            if (phaseShieldActive && shieldCap.syncFromStavesAndCheckBreak(this)) {
                                onCorollaShieldBroken(sl);
                            } else {
                                entityData.set(DATA_SHIELD_PROGRESS, shieldCap.getProgress());
                            }
                        }
                    }
                }
                amount *= 0.20F;
            }
        } else if (fallbackShield > 0.0F) {
            boolean fireHit = isVanillaFireHit(source);
            if (fireHit && !level().isClientSide()) {
                clearFire();
                if ((tickCount - lastVanillaPyroTick) >= 20) {
                    lastVanillaPyroTick = tickCount;
                    if (level() instanceof ServerLevel sl) {
                        sl.playSound(null, getX(), getY() + 1.4D, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.75F, 1.35F);
                        sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.5D, getZ(), 8, 0.8D, 0.6D, 0.8D, 0.04D);
                    }
                }
            }
            float shieldMult = fireHit ? 1.35F : 0.65F;
            if (isCorollaVulnerableWindow()) {
                shieldMult *= 1.8F;
            }
            float maxShield = ((getCorollaPhase() == 0) ? ROOTS_SHIELD_UNITS : COROLLA_SHIELD_UNITS) * 6.5F;
            if (shieldCap.applyFallbackDrain(this, amount * shieldMult)) {
                fallbackShield = 0.0F;
                if (level() instanceof ServerLevel sl) {
                    onCorollaShieldBroken(sl);
                }
            } else {
                float p = shieldCap.getProgress();
                fallbackShield = p * maxShield;
                entityData.set(DATA_SHIELD_PROGRESS, p);
            }
            amount *= 0.20F;
        }
        if (!level().isClientSide() && isOnFire()) {
            clearFire();
        }
        amount = damageCap.apply(this, source, amount, st == STATE_STUNNED);
        if (amount <= 0.0F) return false;
        boolean hurt = super.hurt(source, amount);
        if (hurt && imbuedSwordElem != null && !level().isClientSide() && isAlive()
                && getBossState() != STATE_STUNNED && StavesElementBridge.hasElementalShield(this)) {
            float gauge = isCorollaVulnerableWindow() ? 1.35F : 1.0F;
            if (StavesElementBridge.applyImbuedSwordShieldDrain(this, source, imbuedSwordElem, gauge)) {
                if (phaseShieldActive && shieldCap.syncFromStavesAndCheckBreak(this) && level() instanceof ServerLevel sl) {
                    onCorollaShieldBroken(sl);
                } else {
                    entityData.set(DATA_SHIELD_PROGRESS, shieldCap.getProgress());
                }
            }
        } else if (!level().isClientSide() && isAlive() && getBossState() == STATE_COMBAT
                && phaseShieldActive && StavesElementBridge.isAvailable()) {
            if (shieldCap.syncFromStavesAndCheckBreak(this) && level() instanceof ServerLevel sl) {
                onCorollaShieldBroken(sl);
            } else {
                entityData.set(DATA_SHIELD_PROGRESS, shieldCap.getProgress());
            }
        }
        return hurt;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= ANIM_DURATIONS_TICKS[ANIM_DEATH] && !this.level().isClientSide() && !this.isRemoved()) {
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void die(DamageSource cause) {
        if (!level().isClientSide() && !customDeathHandled) {
            customDeathHandled = true;
            phaseShieldActive = false;
            shieldCap.clear(this);
            transitionTo(STATE_DEATH, ANIM_DEATH);
            if (level() instanceof ServerLevel sl) {
                playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_ice_spike_shatter", SoundEvents.GLASS_BREAK, 1.9F, 0.82F);
                sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 2.5D, getZ(), 65, 2.5D, 2.0D, 2.5D, 0.12D);
                if (!cause.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                    TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE, anchorInitialized ? anchorPos : position(), getRootYaw());
                }
            }
        }
        super.die(cause);
    }

    private void awaken(ServerLevel sl) {
        entityData.set(DATA_COROLLA_PHASE, 0);
        phaseShieldActive = false;
        transitionTo(STATE_AWAKEN, ANIM_AWAKEN);
        entityData.set(DATA_SHIELD_PROGRESS, 1.0F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.3F, 1.25F);
        playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_ice_crack", SoundEvents.AMETHYST_BLOCK_CHIME, 1.65F, 0.96F);
        sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.4D, getZ(), 54, 2.2D, 1.6D, 2.2D, 0.12D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isOnFire()) clearFire();
        if (!level().isClientSide()) {
            LivingEntity curTarget = getTarget();
            boolean fighting = curTarget != null && curTarget.isAlive() && !curTarget.isRemoved();
            if (entityData.get(DATA_HAS_TARGET) != fighting) entityData.set(DATA_HAS_TARGET, fighting);
        }
        if (!anchorInitialized) {
            anchorPos = position();
            if (!level().isClientSide()) {
                entityData.set(DATA_ROOT_YAW, getYRot());
            }
            anchorInitialized = true;
        }
        setDeltaMovement(Vec3.ZERO);
        if (position().distanceToSqr(anchorPos) > 0.01D) {
            setPos(anchorPos.x, anchorPos.y, anchorPos.z);
        }

        if (level().isClientSide()) {
            int curId = getAnimId();
            int curEp = getAnimEpoch();
            if (curId != lastSyncedAnimId || curEp != lastSyncedEpoch) {
                lastSyncedAnimId = curId;
                lastSyncedEpoch = curEp;
                clientAnimTick = 0;
            } else {
                clientAnimTick++;
            }
            int cst = getBossState();
            if (cst == STATE_DORMANT && tickCount % 8 == 0) {
                for (int i = 0; i < 4; i++) {
                    level().addParticle(ParticleTypes.SNOWFLAKE, getX() + (random.nextDouble() - 0.5D) * 2.6D, getY() + 0.3D + random.nextDouble() * 0.7D, getZ() + (random.nextDouble() - 0.5D) * 2.6D, 0.0D, 0.015D, 0.0D);
                }
            } else if (cst == STATE_STUNNED && clientAnimTick % 12 == 0) {
                for (int i = 0; i < 5; i++) {
                    level().addParticle(ParticleTypes.SNOWFLAKE, getX() + (random.nextDouble() - 0.5D) * 3.2D, getY() + 0.6D + random.nextDouble() * 0.8D, getZ() + (random.nextDouble() - 0.5D) * 3.2D, 0.0D, 0.012D, 0.0D);
                }
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);
        stateTicks++;
        serverAnimTick++;
        if (creativeEngageTicks > 0) creativeEngageTicks--;

        int st = getBossState();
        updateBossBar(st);

        tickPendingSpikeTrails(sl);
        tickCryoInfusedOuterRing(sl);

        if (st == STATE_DEATH) {
            bossEvent.setVisible(false);
            if (stateTicks >= ANIM_DURATIONS_TICKS[ANIM_DEATH] + 2) discard();
            return;
        }
        if (tickCount % 10 == 0) {
            BossDamageCap.quenchNearbyFireAndLava(sl, this, 4, 4, true);
        }

        LivingEntity nearest = findActiveTarget(sl, 34.0D);

        if (st == STATE_DORMANT) {
            bossEvent.setVisible(false);
            if (nearest != null && nearest.distanceToSqr(this) <= 169.0D) { // 13 blocks
                awaken(sl);
            }
            return;
        }

        bossEvent.setVisible(true);

        // Process Awaken, Stunned, and Shield Sync BEFORE nearest==null so Creative testing can wake, break core, and cycle phases cleanly
        if (st == STATE_AWAKEN) {
            LivingEntity lookTarget = nearest != null ? nearest : findNearestCreativePlayer(sl, 34.0D);
            if (lookTarget != null) {
                faceTarget(lookTarget, 14.0F);
            }
            if (stateTicks == 15) {
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.35F, 1.18F);
                spawnFrostShockwaveParticles(sl, 6.5D, 36);
            }
            if (stateTicks >= ANIM_DURATIONS_TICKS[ANIM_AWAKEN]) {
                applyPhaseShield();
                transitionTo(STATE_COMBAT, ANIM_IDLE_COMBAT);
                attackCooldown = 36;
            }
            return;
        }

        if (st == STATE_STUNNED) {
            if (stateTicks >= STUN_DURATION_TICKS) {
                int nextPhase = (getCorollaPhase() + 1) % 2;
                entityData.set(DATA_COROLLA_PHASE, nextPhase);
                applyPhaseShield();
                corollaPhaseTicks = 0;
                unbrokenCoreTicks = 0;
                if (nearest != null) {
                    faceTarget(nearest, 180.0F);
                    setAttackStartYaw(getYRot());
                    if (nextPhase == 1) {
                        notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.cryo_regisvine.corolla_converge");
                        queuedNextAnim = ANIM_ROTARY_SPRAY;
                        transitionTo(STATE_COMBAT, ANIM_FLAIL_360);
                    } else {
                        notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.cryo_regisvine.roots_reformed");
                        queuedNextAnim = -1;
                        transitionTo(STATE_COMBAT, ANIM_SPIN_FROST_RING);
                    }
                    attackCooldown = 44;
                } else {
                    notifyNearbyPlayers(sl, nextPhase == 1
                            ? "message.velorise_teyvat_bosses.cryo_regisvine.corolla_converge"
                            : "message.velorise_teyvat_bosses.cryo_regisvine.roots_reformed");
                    queuedNextAnim = -1;
                    transitionTo(STATE_COMBAT, ANIM_IDLE_COMBAT);
                    attackCooldown = 36;
                }
                playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_ice_crack", SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.92F);
            }
            return;
        }

        if (StavesElementBridge.isAvailable()) {
            if (phaseShieldActive) {
                if (shieldCap.syncFromStavesAndCheckBreak(this)) {
                    onCorollaShieldBroken(sl);
                    return;
                }
                entityData.set(DATA_SHIELD_PROGRESS, shieldCap.getProgress());
            }
        } else if (phaseShieldActive && !shieldCap.isActive()) {
            fallbackShield = 0.0F;
            onCorollaShieldBroken(sl);
            return;
        }

        if (nearest == null) {
            if (creativeEngageTicks > 0) {
                noPlayerTicks = 0;
                bossEvent.setVisible(true);
                setTarget(null);
                clearTelegraph();
                if (getAnimId() != ANIM_IDLE_COMBAT && serverAnimTick >= ANIM_DURATIONS_TICKS[getAnimId()]) {
                    playAnim(ANIM_IDLE_COMBAT);
                }
                Player cp = findNearestCreativePlayer(sl, 34.0D);
                if (cp != null) {
                    faceTarget(cp, 8.0F);
                }
                return;
            }
            setTarget(null);
            clearTelegraph();
            if (noPlayerTicks == 0 && st != STATE_DORMANT) {
                for (CryoIceSpikeEntity sp : sl.getEntitiesOfClass(CryoIceSpikeEntity.class, getBoundingBox().inflate(56.0D))) sp.discard();
                for (CryoIcicleProjectile ic : sl.getEntitiesOfClass(CryoIcicleProjectile.class, getBoundingBox().inflate(56.0D))) ic.discard();
            }
            noPlayerTicks++;
            if (noPlayerTicks >= 40 && noPlayerTicks < 160) {
                BossReturnHomeHelper.tickGradualRegen(this, 0.08F);
                bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
                if (noPlayerTicks % 8 == 0) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.2D, getZ(), 6, 1.2D, 0.6D, 1.2D, 0.02D);
                }
            }
            if (noPlayerTicks >= 160) {
                noPlayerTicks = 0;
                setHealth(getMaxHealth());
                phaseShieldActive = false;
                shieldCap.clear(this);
                fallbackShield = 0.0F;
                entityData.set(DATA_SHIELD_PROGRESS, 0.0F);
                clearTelegraph();
                for (CryoIceSpikeEntity sp : sl.getEntitiesOfClass(CryoIceSpikeEntity.class, getBoundingBox().inflate(56.0D))) sp.discard();
                for (CryoIcicleProjectile ic : sl.getEntitiesOfClass(CryoIcicleProjectile.class, getBoundingBox().inflate(56.0D))) ic.discard();
                bossEvent.setVisible(false);
                transitionTo(STATE_DORMANT, ANIM_DORMANT);
            }
            return;
        } else {
            noPlayerTicks = 0;
        }

        double distSq = nearest.distanceToSqr(this);
        if (distSq < 42.25D) { // within 6.5 blocks
            closeCampTicks++;
        } else {
            closeCampTicks = Math.max(0, closeCampTicks - 2);
        }

        int anim = getAnimId();
        int aTick = serverAnimTick;

        unbrokenCoreTicks++;
        if (getCorollaPhase() == 1) {
            corollaPhaseTicks++;
            // Genshin parity: if Corolla Core is not broken after a long period (45s = 900 ticks), return to Roots Phase
            if (corollaPhaseTicks >= 900 && anim == ANIM_IDLE_COMBAT) {
                corollaPhaseTicks = 0;
                unbrokenCoreTicks = 0;
                queuedNextAnim = -1;
                entityData.set(DATA_COROLLA_PHASE, 0);
                applyPhaseShield();
                notifyNearbyPlayers(sl, "message.velorise_teyvat_bosses.cryo_regisvine.roots_reformed");
                playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_ice_crack", SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.92F);
                setAttackStartYaw(getYRot());
                playAnim(ANIM_SPIN_FROST_RING);
                return;
            }
        }

        if (anim == ANIM_IDLE_COMBAT) {
            faceTarget(nearest, 9.0F);
            if (attackCooldown > 0) {
                attackCooldown--;
            } else {
                pickNextAttack(nearest);
            }
        } else {
            executeAttackTick(sl, nearest, anim, aTick);
            if (aTick >= ANIM_DURATIONS_TICKS[anim]) {
                if (queuedNextAnim >= 0) {
                    int next = queuedNextAnim;
                    queuedNextAnim = -1;
                    faceTarget(nearest, 180.0F);
                    setAttackStartYaw(getYRot());
                    lastAttackAnim = next;
                    playAnim(next);
                } else {
                    playAnim(ANIM_IDLE_COMBAT);
                    int phaseBonus = (getCorollaPhase() == 1) ? 6 : 0;
                    attackCooldown = Math.max(52, 58 - phaseBonus) + random.nextInt(24);
                }
            }
        }
    }

    private void pickNextAttack(LivingEntity target) {
        double dist = Math.sqrt(target.distanceToSqr(this));
        double targetYaw = Math.toDegrees(Math.atan2(-(target.getX() - getX()), target.getZ() - getZ()));
        float yawDiff = Math.abs(Mth.wrapDegrees((float) targetYaw - getYRot()));
        int chosen;

        // 1. Genshin Half Flail punish if player circles behind the Regisvine at melee range
        if (yawDiff > 115.0F && dist < 8.8D && lastAttackAnim != ANIM_HALF_FLAIL_COMBO) {
            chosen = ANIM_HALF_FLAIL_COMBO;
        }
        // 2. Long unbroken core (> 21s) -> mandatory Spin -> Blizzard combo (or direct Blizzard if far outside spin reach)
        else if (unbrokenCoreTicks >= 420 && lastAttackAnim != ANIM_BLIZZARD_CHANNEL) {
            unbrokenCoreTicks = 0;
            if (dist <= 11.0D) {
                queuedNextAnim = ANIM_BLIZZARD_CHANNEL;
                chosen = ANIM_SPIN_FROST_RING;
            } else {
                chosen = ANIM_BLIZZARD_CHANNEL;
            }
        }
        // 3. Reactive anti-camp punish only while player is actually hugging the roots
        else if (closeCampTicks >= 70 && dist < 8.5D && lastAttackAnim != ANIM_FLAIL_360) {
            closeCampTicks = 0;
            chosen = random.nextBoolean() ? ANIM_FLAIL_360 : ANIM_SPIN_FROST_RING;
        } else {
            int[] pool;
            if (getCorollaPhase() == 1) {
                if (dist < 8.5D) {
                    // Close melee band (< 8.5 blocks): slams, flails, spin
                    pool = new int[]{ANIM_FACEPLANT_TRIPLE, ANIM_FLAIL_360, ANIM_HALF_FLAIL_COMBO, ANIM_SPIN_FROST_RING};
                } else if (dist < 14.5D) {
                    // Mid range (8.5 - 14.5 blocks): rotary spray, beams, icicles, triple slam spike trails
                    boolean inFrozenOuterRing = outerRingTicks > 0 && dist <= 17.5D;
                    pool = inFrozenOuterRing
                            ? new int[]{ANIM_ICE_BEAMS_CROSS, ANIM_HOMING_ICICLES, ANIM_ROTARY_SPRAY}
                            : new int[]{ANIM_ROTARY_SPRAY, ANIM_ICE_BEAMS_CROSS, ANIM_FACEPLANT_TRIPLE, ANIM_HOMING_ICICLES};
                } else if (dist <= 18.5D) {
                    // Far range (14.5 - 18.5 blocks): strictly ranged attacks within beam/homing reach
                    pool = new int[]{ANIM_ROTARY_SPRAY, ANIM_ICE_BEAMS_CROSS, ANIM_HOMING_ICICLES};
                } else {
                    // Ultra-far (> 18.5 blocks): homing icicles & arena-wide chasing blizzard pillars
                    pool = new int[]{ANIM_HOMING_ICICLES, ANIM_BLIZZARD_CHANNEL};
                }
            } else {
                if (dist < 8.5D) {
                    // Roots Phase close melee band (< 8.5 blocks): slams, flails, spin
                    pool = new int[]{ANIM_FACEPLANT_SINGLE, ANIM_SPIN_FROST_RING, ANIM_HALF_FLAIL_COMBO, ANIM_FACEPLANT_TRIPLE, ANIM_FLAIL_360};
                } else if (dist < 14.5D) {
                    // Roots Phase mid range (8.5 - 14.5 blocks): beams, icicles, slam spike trails
                    pool = new int[]{ANIM_ICE_BEAMS_CROSS, ANIM_HOMING_ICICLES, ANIM_FACEPLANT_SINGLE, ANIM_FACEPLANT_TRIPLE};
                } else if (dist <= 18.5D) {
                    // Roots Phase far range (14.5 - 18.5 blocks): strictly ranged attacks
                    pool = new int[]{ANIM_ICE_BEAMS_CROSS, ANIM_HOMING_ICICLES, ANIM_BLIZZARD_CHANNEL};
                } else {
                    // Ultra-far (> 18.5 blocks): homing icicles & arena-wide chasing blizzard pillars
                    pool = new int[]{ANIM_HOMING_ICICLES, ANIM_BLIZZARD_CHANNEL};
                }
            }
            chosen = pool[random.nextInt(pool.length)];
            if (chosen == lastAttackAnim && pool.length > 1) {
                int[] alt = new int[pool.length];
                int altCount = 0;
                for (int cand : pool) {
                    if (cand != lastAttackAnim) {
                        alt[altCount++] = cand;
                    }
                }
                if (altCount > 0) {
                    chosen = alt[random.nextInt(altCount)];
                }
            }
            // Genshin parity: precede Blizzard with Spin only when player is near spin reach
            if (chosen == ANIM_BLIZZARD_CHANNEL && dist <= 11.0D) {
                queuedNextAnim = ANIM_BLIZZARD_CHANNEL;
                chosen = ANIM_SPIN_FROST_RING;
            }
        }
        if (chosen == ANIM_HOMING_ICICLES) {
            int[] counts = {2, 4, 6};
            homingBarrageCount = counts[random.nextInt(counts.length)];
        }
        lastAttackAnim = chosen;
        faceTarget(target, 180.0F);
        setAttackStartYaw(getYRot());
        tripleSlamYaw = getYRot();
        playAnim(chosen);
    }

    /**
     * All impact ticks strictly synced 1:1 with animations and 3D CryoIceSpike / CryoIcicle / Beam VFX.
     */
    private void executeAttackTick(ServerLevel sl, LivingEntity target, int anim, int t) {
        switch (anim) {
            case ANIM_FACEPLANT_SINGLE -> {
                if (t < 14) faceTarget(target, 10.0F);
                if (t >= 4 && t <= 14) setForwardTelegraph(getYRot(), 4.5D, 4.2F);
                if (t == 12 || t == 16) spawnSlamTelegraph(sl, getYRot(), 4.5D, 4.0D);
                if (t == 21) {
                    clearTelegraph();
                    impactSlamAtYaw(sl, getYRot(), 4.5D, 4.2D, 32.0F, 6);
                }
            }
            case ANIM_FACEPLANT_TRIPLE -> {
                if (t < 11) {
                    faceTarget(target, 12.0F);
                    tripleSlamYaw = getYRot();
                } else if (t >= 24 && t < 33) {
                    faceTarget(target, 10.0F);
                    tripleSlamYaw = getYRot();
                } else if (t >= 44 && t < 53) {
                    faceTarget(target, 10.0F);
                    tripleSlamYaw = getYRot();
                }
                if (t >= 4 && t <= 12) setForwardTelegraph(tripleSlamYaw, 4.4D, 3.9F);
                if (t == 12) spawnSlamTelegraph(sl, tripleSlamYaw, 4.4D, 3.8D);
                if (t == 17) {
                    clearTelegraph();
                    impactSlamAtYaw(sl, tripleSlamYaw, 4.4D, 3.9D, 27.0F, 4);
                }
                if (t >= 24 && t <= 32) setForwardTelegraph(tripleSlamYaw, 4.6D, 4.1F);
                if (t == 32) spawnSlamTelegraph(sl, tripleSlamYaw, 4.6D, 4.0D);
                if (t == 37) {
                    clearTelegraph();
                    impactSlamAtYaw(sl, tripleSlamYaw, 4.6D, 4.1D, 29.0F, 5);
                }
                if (t >= 44 && t <= 52) setForwardTelegraph(tripleSlamYaw, 4.8D, 4.5F);
                if (t == 52) spawnSlamTelegraph(sl, tripleSlamYaw, 4.8D, 4.4D);
                if (t == 57) {
                    clearTelegraph();
                    impactSlamAtYaw(sl, tripleSlamYaw, 4.8D, 4.5D, 34.0F, 7);
                }
            }
            case ANIM_FLAIL_360 -> {
                if (t == 1) setTelegraph(position(), 8.8F);
                if (t == 9) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2F, 0.78F);
                }
                if (t == 13) clearTelegraph();
                if (t == 13 || t == 22 || t == 32) {
                    playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_root_whip", SoundEvents.PLAYER_ATTACK_SWEEP, 1.85F, 0.88F + (t - 13) * 0.008F);
                }
                // Genshin-accurate rapid 3-revolution 1080° whip spin (ticks 13..41)
                if (t >= 13 && t <= 41 && t % 2 == 0) {
                    float prog = (t - 13) / 28.0F;
                    float sweepYaw = attackStartYaw - prog * 1080.0F;
                    sweepSectorHitbox(sl, sweepYaw, 8.8D, 62.0F, 22.5F, 1.05D);
                }
            }
            case ANIM_HALF_FLAIL_COMBO -> {
                if (t < 11 || (t > 24 && t < 31) || (t > 44 && t < 53)) faceTarget(target, 11.0F);
                if (t == 19 || t == 37) arcSweepInFront(sl, 8.6D, 23.0F);
                if (t >= 44 && t <= 53) setForwardTelegraph(getYRot(), 4.5D, 4.4F);
                if (t == 53) spawnSlamTelegraph(sl, getYRot(), 4.5D, 4.2D);
                if (t == 59) {
                    clearTelegraph();
                    impactSlamAtYaw(sl, getYRot(), 4.5D, 4.4D, 34.0F, 6);
                }
            }
            case ANIM_SPIN_FROST_RING -> {
                if (t == 1) setTelegraph(position(), 9.6F);
                // Genshin-accurate rapid 3-revolution frost spin (ticks 12..39)
                if (t == 16) {
                    clearTelegraph();
                    innerRingTicks = 180; // 8.0s Cryo-infused inner ground (30% ATK/s)
                    entityData.set(DATA_INNER_RING_TICKS, innerRingTicks);
                    ringAoE(sl, 9.6D, 32.0F, 1.35D); // 100% ATK + knockback
                    spawnSpikeRing(sl, 6.8D, 8, 13.0F, 0.95F);
                }
                if (t == 26) {
                    ringAoE(sl, 10.2D, 23.0F, 1.15D);
                }
                if (t == 36) {
                    ringAoE(sl, 10.8D, 26.0F, 1.35D);
                }
            }
            case ANIM_ICE_BEAMS_CROSS -> {
                if (t < 12) faceTarget(target, 11.0F);
                if (t == 10 || t == 34) {
                    beamHitLastTick.clear();
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.1F, 1.4F);
                }
                if (t == 16 || t == 38) {
                    playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_frost_beam_hum", SoundEvents.BEACON_ACTIVATE, 1.75F, 1.04F);
                }
                // Pass 1 (ticks 16..33) & Pass 2 (ticks 38..55): exact 3D bone-anchored twin lash beams,
                // checked every tick (with 0.5-tick sub-step) and per-target 4-tick cooldown for gap-free accuracy.
                boolean pass1 = (t >= 16 && t <= 33);
                boolean pass2 = (t >= 38 && t <= 55);
                if (pass1 || pass2) {
                    float dmg = pass1 ? 16.0F : 17.0F;
                    boolean spawnFx = (t % 2 == 0);
                    Vec3[] segR = computeBoneLaserSegment(ANIM_ICE_BEAMS_CROSS, true, (float) t);
                    Vec3[] segL = computeBoneLaserSegment(ANIM_ICE_BEAMS_CROSS, false, (float) t);
                    applyBoneLaserSegmentDamage(sl, segR[0], segR[1], 0.90D, dmg, false, spawnFx);
                    applyBoneLaserSegmentDamage(sl, segL[0], segL[1], 0.90D, dmg, false, spawnFx);
                    if ((pass1 && t > 16) || (pass2 && t > 38)) {
                        Vec3[] midR = computeBoneLaserSegment(ANIM_ICE_BEAMS_CROSS, true, t - 0.5F);
                        Vec3[] midL = computeBoneLaserSegment(ANIM_ICE_BEAMS_CROSS, false, t - 0.5F);
                        applyBoneLaserSegmentDamage(sl, midR[0], midR[1], 0.90D, dmg, false, false);
                        applyBoneLaserSegmentDamage(sl, midL[0], midL[1], 0.90D, dmg, false, false);
                    }
                }
            }
            case ANIM_ROTARY_SPRAY -> {
                if (t < 14) {
                    faceTarget(target, 12.0F);
                    setAttackStartYaw(getYRot());
                }
                if (t == 10) {
                    rotaryHitCounts.clear();
                    beamHitLastTick.clear();
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.3F, 1.15F);
                }
                if (t == 16) {
                    outerRingTicks = 230; // ~3.5s sweep + 8.0s persistent Cryo-infused outer arena ring
                    entityData.set(DATA_OUTER_RING_TICKS, outerRingTicks);
                    entityData.set(DATA_OUTER_RING_SWEEP, 0.0F);
                    playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_frost_beam_hum", SoundEvents.BEACON_POWER_SELECT, 1.85F, 0.96F);
                }
                if (t >= 16 && t <= 85) {
                    // Sync ground ring sweep progress 1:1 with the active laser sweep window (0.80s..4.10s)
                    float startDeg = sampleAnimCurve(ROT_ST1_T, ROT_ST1_Y, ROT_ST1_I, 0.80F);
                    float curDeg = sampleAnimCurve(ROT_ST1_T, ROT_ST1_Y, ROT_ST1_I, t / 20.0F);
                    float stemYawProgress = Mth.clamp((startDeg - curDeg) / (360.0F + startDeg), 0.0F, 1.0F);
                    entityData.set(DATA_OUTER_RING_SWEEP, stemYawProgress);
                    boolean spawnFx = (t % 2 == 0);
                    Vec3[] seg = computeBoneLaserSegment(ANIM_ROTARY_SPRAY, true, (float) t);
                    applyBoneLaserSegmentDamage(sl, seg[0], seg[1], 0.95D, 16.0F, true, spawnFx);
                    if (t > 16) {
                        Vec3[] midSeg = computeBoneLaserSegment(ANIM_ROTARY_SPRAY, true, t - 0.5F);
                        applyBoneLaserSegmentDamage(sl, midSeg[0], midSeg[1], 0.95D, 16.0F, true, false);
                    }
                }
            }
            case ANIM_HOMING_ICICLES -> {
                faceTarget(target, 11.0F);
                // 2, 4, or 6 barrages (2 darts per barrage = 4, 8, or 12 darts) alternating left/right stamen pods
                int maxIdx = homingBarrageCount * 2;
                if (t >= 14 && (t - 14) % 3 == 0 && (t - 14) / 3 < maxIdx) {
                    int idx = (t - 14) / 3;
                    double side = (idx % 2 == 0) ? 2.5D : -2.5D;
                    float rad = getYRot() * Mth.DEG_TO_RAD;
                    Vec3 right = new Vec3(Math.cos(rad), 0.0D, Math.sin(rad));
                    Vec3 forward = new Vec3(-Math.sin(rad), 0.0D, Math.cos(rad));
                    Vec3 origin = position().add(right.scale(side)).add(0.0D, 4.9D, 0.0D);
                    // Launch outward + slightly up so it curves gracefully into the player like Genshin
                    Vec3 initialVel = right.scale(side * 0.15D).add(forward.scale(0.24D)).add(0.0D, 0.19D, 0.0D);
                    CryoIcicleProjectile.spawn(sl, this, target, origin, initialVel, 12.5F);
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, origin.x, origin.y, origin.z, 8, 0.25D, 0.25D, 0.25D, 0.04D);
                    sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.SNOW_GOLEM_SHOOT, SoundSource.HOSTILE, 0.95F, 1.38F);
                }
            }
            case ANIM_BLIZZARD_CHANNEL -> {
                faceTarget(target, 6.0F);
                if (t == 10) {
                    playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_frost_beam_hum", SoundEvents.ELDER_GUARDIAN_CURSE, 1.35F, 1.12F);
                    spawnFrostShockwaveParticles(sl, 12.0D, 48);
                }
                if (t % 4 == 0 && t >= 12 && t <= 86) {
                    // Ambient arena frost field mist
                    double ang = random.nextDouble() * Math.PI * 2.0D;
                    double rad = 3.0D + random.nextDouble() * 11.0D;
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, getX() + Math.cos(ang) * rad, getY() + 0.25D, getZ() + Math.sin(ang) * rad,
                            3, 0.6D, 0.1D, 0.6D, 0.02D);
                }
                // Chasing 3D Cryo Ice Bolts aimed at current position + ahead of movement (never near base, occasional random arena bolt)
                if (t >= 14 && t <= 86 && (t - 14) % 8 == 0) {
                    boolean isRandom = random.nextFloat() < 0.22F;
                    double px, pz;
                    if (isRandom) {
                        double ang = random.nextDouble() * Math.PI * 2.0D;
                        double r = 6.5D + random.nextDouble() * 9.0D;
                        px = getX() + Math.cos(ang) * r;
                        pz = getZ() + Math.sin(ang) * r;
                    } else {
                        // Alternate between player's exact position and slightly ahead of movement vector
                        boolean leadAim = ((t - 14) / 8) % 2 == 1;
                        Vec3 lead = leadAim ? target.getDeltaMovement().scale(7.5D) : Vec3.ZERO;
                        px = target.getX() + lead.x + (random.nextDouble() - 0.5D) * 1.2D;
                        pz = target.getZ() + lead.z + (random.nextDouble() - 0.5D) * 1.2D;
                    }
                    // Enforce Genshin rule: ice bolts NEVER spawn near the Regisvine's base (min 5.2 blocks)
                    double dxB = px - getX(), dzB = pz - getZ();
                    double dB = Math.sqrt(dxB * dxB + dzB * dzB);
                    if (dB < 5.2D) {
                        double ang = dB > 0.01D ? Math.atan2(dzB, dxB) : random.nextDouble() * Math.PI * 2.0D;
                        px = getX() + Math.cos(ang) * 5.2D;
                        pz = getZ() + Math.sin(ang) * 5.2D;
                    }
                    double py = Math.min(target.getY(), getY() + 0.5D);
                    CryoIceSpikeEntity.spawnPillar(sl, this, px, py, pz, 16.0F, 1.05F + random.nextFloat() * 0.18F);
                }
            }
            default -> {}
        }
    }

    private void spawnFrostShockwaveParticles(ServerLevel sl, double radius, int count) {
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count;
            sl.sendParticles(ParticleTypes.SNOWFLAKE,
                    getX() + Math.cos(ang) * radius, getY() + 0.35D, getZ() + Math.sin(ang) * radius,
                    2, 0.2D, 0.15D, 0.2D, 0.04D);
        }
    }

    private void spawnSlamTelegraph(ServerLevel sl, float yawDeg, double forwardDist, double radius) {
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 center = position().add(-Math.sin(rad) * forwardDist, 0.15D, Math.cos(rad) * forwardDist);
        for (int i = 0; i < 24; i++) {
            double ang = (Math.PI * 2.0D * i) / 24.0D;
            sl.sendParticles(ParticleTypes.SNOWFLAKE,
                    center.x + Math.cos(ang) * radius, center.y, center.z + Math.sin(ang) * radius,
                    1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        playSfx(sl, center.x, center.y, center.z, "sfx.cryo_ice_crack", SoundEvents.AMETHYST_BLOCK_CHIME, 1.15F, 1.12F);
    }

    private void impactSlamAtYaw(ServerLevel sl, float yawDeg, double forwardDist, double radius, float dmg, int spikeCount) {
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 center = position().add(-Math.sin(rad) * forwardDist, 0.5D, Math.cos(rad) * forwardDist);
        sl.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + 0.4D, center.z, 48, radius * 0.55D, 0.6D, radius * 0.55D, 0.11D);
        sl.sendParticles(ParticleTypes.ITEM_SNOWBALL, center.x, center.y + 0.4D, center.z, 24, radius * 0.45D, 0.5D, radius * 0.45D, 0.14D);
        sl.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.5D, center.z, 3, 0.6D, 0.2D, 0.6D, 0.01D);
        sl.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.72F);
        playSfx(sl, center.x, center.y, center.z, "sfx.cryo_ice_spike_shatter", SoundEvents.GLASS_BREAK, 1.75F, 0.96F);

        // Genshin-accurate Faceplant: erupt 3 fanning sequential trails of 3D ice spikes traveling outward (-26, 0, +26 deg), 50% ATK each!
        pendingSpikeTrails.add(new PendingSpikeTrail(center.x, center.z, yawDeg, dmg * 0.50F));
        // Plus 3 immediate impact-crown shards right at the slam crater
        for (int i = 0; i < 3; i++) {
            double ang = (Math.PI * 2.0D * i) / 3.0D + rad;
            double sx = center.x + Math.cos(ang) * (radius * 0.52D);
            double sz = center.z + Math.sin(ang) * (radius * 0.52D);
            CryoIceSpikeEntity.spawnSlamSpike(sl, this, sx, getY(), sz, 0.0F, 0.78F + random.nextFloat() * 0.22F, (float) Math.toDegrees(ang));
        }

        AABB box = new AABB(center.x - radius, center.y - 1.5D, center.z - radius, center.x + radius, center.y + 3.2D, center.z + radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            if (e.position().distanceToSqr(center) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.20F);
            }
        }
    }

    private void spawnSpikeRing(ServerLevel sl, double radius, int count, float dmg, float scale) {
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count;
            double sx = getX() + Math.cos(ang) * radius;
            double sz = getZ() + Math.sin(ang) * radius;
            CryoIceSpikeEntity.spawnSlamSpike(sl, this, sx, getY(), sz, dmg, scale, (float) Math.toDegrees(ang));
        }
    }

    private void sweepSectorHitbox(ServerLevel sl, float sweepYawDeg, double radius, float halfConeDeg, float dmg, double pushStrength) {
        float rad = sweepYawDeg * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Math.sin(rad), 0.0D, Math.cos(rad));
        double cosThresh = Math.cos(halfConeDeg * Mth.DEG_TO_RAD);

        // Sweeping frost particles along the whipping head arc
        Vec3 tip = position().add(forward.scale(radius * 0.78D)).add(0.0D, 0.9D, 0.0D);
        sl.sendParticles(ParticleTypes.SNOWFLAKE, tip.x, tip.y, tip.z, 8, 0.55D, 0.35D, 0.55D, 0.05D);

        AABB box = getBoundingBox().inflate(radius, 2.5D, radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            Vec3 to = e.position().subtract(position());
            double hDistSq = to.horizontalDistanceSqr();
            if (hDistSq <= radius * radius && hDistSq > 0.25D) {
                Vec3 hDir = new Vec3(to.x, 0.0D, to.z).normalize();
                if (hDir.dot(forward) >= cosThresh) {
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.25F);
                    Vec3 push = hDir.scale(pushStrength);
                    e.push(push.x, 0.35D, push.z);
                }
            }
        }
    }

    private void ringAoE(ServerLevel sl, double radius, float dmg, double pushStrength) {
        for (int i = 0; i < 42; i++) {
            double ang = (Math.PI * 2.0D * i) / 42.0D;
            sl.sendParticles(ParticleTypes.SNOWFLAKE, getX() + Math.cos(ang) * radius * 0.8D, getY() + 0.8D, getZ() + Math.sin(ang) * radius * 0.8D, 2, 0.2D, 0.2D, 0.2D, 0.06D);
        }
        playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_root_whip", SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.84F);
        AABB box = getBoundingBox().inflate(radius, 2.5D, radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            if (e.distanceToSqr(this) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.25F);
                Vec3 push = e.position().subtract(position()).normalize().scale(pushStrength);
                e.push(push.x, 0.38D, push.z);
            }
        }
    }

    private void arcSweepInFront(ServerLevel sl, double radius, float dmg) {
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Math.sin(rad), 0.0D, Math.cos(rad));
        playSfx(sl, getX(), getY(), getZ(), "sfx.cryo_root_whip", SoundEvents.PLAYER_ATTACK_SWEEP, 1.7F, 0.94F);
        AABB box = getBoundingBox().inflate(radius, 2.5D, radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            Vec3 to = e.position().subtract(position());
            if (to.horizontalDistanceSqr() <= radius * radius && to.normalize().dot(forward) > 0.1D) {
                StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.25F);
            }
        }
    }

    private void sweepBeamRay(ServerLevel sl, float yawDeg, double length, float dmg) {
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 dir = new Vec3(-Math.sin(rad), 0.0D, Math.cos(rad));
        Vec3 start = position().add(0.0D, 1.2D, 0.0D);
        // Ground-scorch frost crystal shatter trail along the beam path
        for (double step = 3.0D; step <= length; step += 2.2D) {
            Vec3 pt = start.add(dir.scale(step));
            sl.sendParticles(ParticleTypes.SNOWFLAKE, pt.x, getY() + 0.25D, pt.z, 3, 0.25D, 0.2D, 0.25D, 0.04D);
            if (step > 8.0D) {
                sl.sendParticles(ParticleTypes.ITEM_SNOWBALL, pt.x, getY() + 0.2D, pt.z, 1, 0.2D, 0.2D, 0.2D, 0.06D);
            }
        }
        AABB sweepBox = getBoundingBox().inflate(length, 3.0D, length);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, sweepBox, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            Vec3 mid = e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D);
            double proj = mid.subtract(start).dot(dir);
            if (proj > 1.0D && proj <= length) {
                if (mid.distanceToSqr(start.add(dir.scale(proj))) <= 2.4D) {
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.20F);
                }
            }
        }
    }

    private void updateBossBar(int st) {
        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        if (st == STATE_STUNNED) {
            int secsLeft = Math.max(1, (STUN_DURATION_TICKS - stateTicks + 19) / 20);
            bossEvent.setColor(BossEvent.BossBarColor.WHITE);
            bossEvent.setName(Component.translatable("entity.velorise_teyvat_bosses.cryo_regisvine")
                    .append(Component.literal(String.format(Locale.ROOT, " — STUNNED (%ds | 1.55x DMG)", secsLeft))));
        } else {
            bossEvent.setColor(BossEvent.BossBarColor.BLUE);
            float prog = getShieldProgress();
            int pct = prog > 0.0F ? Mth.clamp((int) Math.ceil(prog * 100.0F), 1, 100) : 0;
            String phase = getCorollaPhase() == 0 ? "Roots Core" : "Corolla Core";
            bossEvent.setName(Component.translatable("entity.velorise_teyvat_bosses.cryo_regisvine")
                    .append(Component.literal(String.format(Locale.ROOT, " [%s: %d%%]", phase, pct))));
        }
    }

    @org.jetbrains.annotations.Nullable
    private Player findNearestCreativePlayer(ServerLevel sl, double range) {
        double maxDistSq = range * range;
        Player best = null;
        double bestDistSq = maxDistSq;
        for (Player p : sl.players()) {
            if (!p.isAlive() || p.isSpectator() || !p.isCreative()) continue;
            double dSq = p.distanceToSqr(this);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                best = p;
            }
        }
        return best;
    }

    private LivingEntity findActiveTarget(ServerLevel sl, double range) {
        double maxDistSq = range * range;
        LivingEntity current = getTarget();
        if (current != null && current.isAlive() && current != this && !(current instanceof CryoRegisvineEntity)
                && !DeviceEnergyHelper.isIncapacitatedNonThreat(current)
                && !(current instanceof Player p && (p.isCreative() || p.isSpectator()))
                && current.distanceToSqr(this) <= maxDistSq) {
            return current;
        }
        LivingEntity lastAttacker = getLastHurtByMob();
        if (lastAttacker != null && lastAttacker.isAlive() && lastAttacker != this && !(lastAttacker instanceof CryoRegisvineEntity)
                && !DeviceEnergyHelper.isIncapacitatedNonThreat(lastAttacker)
                && !(lastAttacker instanceof Player p && (p.isCreative() || p.isSpectator()))
                && lastAttacker.distanceToSqr(this) <= maxDistSq) {
            setTarget(lastAttacker);
            return lastAttacker;
        }
        Player best = null;
        double bestDistSq = maxDistSq;
        for (Player p : sl.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
            double dSq = p.distanceToSqr(this);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                best = p;
            }
        }
        if (best != null) setTarget(best);
        return best;
    }

    private void faceTarget(Entity target, float maxStepDeg) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float nextYaw = Mth.approachDegrees(getYRot(), targetYaw, maxStepDeg);
        setYRot(nextYaw);
        yBodyRot = nextYaw;
        yHeadRot = nextYaw;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("AnchorX", anchorPos.x);
        tag.putDouble("AnchorY", anchorPos.y);
        tag.putDouble("AnchorZ", anchorPos.z);
        tag.putBoolean("AnchorInit", anchorInitialized);
        tag.putInt("CorollaPhase", getCorollaPhase());
        tag.putFloat("RootYaw", getRootYaw());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("AnchorInit")) {
            anchorPos = new Vec3(tag.getDouble("AnchorX"), tag.getDouble("AnchorY"), tag.getDouble("AnchorZ"));
            anchorInitialized = true;
            setPos(anchorPos.x, anchorPos.y, anchorPos.z);
        }
        entityData.set(DATA_STATE, STATE_DORMANT);
        entityData.set(DATA_ANIM_ID, ANIM_DORMANT);
        entityData.set(DATA_COROLLA_PHASE, 0);
        if (tag.contains("RootYaw")) entityData.set(DATA_ROOT_YAW, tag.getFloat("RootYaw"));
        bossEvent.setVisible(false);
        setHealth(getMaxHealth());
        setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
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
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(8.5D);
    }

    private void tickPendingSpikeTrails(ServerLevel sl) {
        if (pendingSpikeTrails.isEmpty()) return;
        float[] fanOffsets = { -26.0F, 0.0F, 26.0F };
        java.util.Iterator<PendingSpikeTrail> it = pendingSpikeTrails.iterator();
        while (it.hasNext()) {
            PendingSpikeTrail trail = it.next();
            if (trail.cooldown > 0) {
                trail.cooldown--;
                continue;
            }
            double dist = 2.8D + trail.step * 2.25D;
            float spikeScale = 0.85F + trail.step * 0.09F;
            for (float fan : fanOffsets) {
                float rayRad = (trail.baseYawDeg + fan) * Mth.DEG_TO_RAD;
                double sx = trail.originX - Math.sin(rayRad) * dist;
                double sz = trail.originZ + Math.cos(rayRad) * dist;
                CryoIceSpikeEntity.spawnSlamSpike(sl, this, sx, getY(), sz, trail.damagePerSpike, spikeScale, trail.baseYawDeg + fan);
            }
            playSfx(sl, trail.originX, getY(), trail.originZ, "sfx.cryo_ice_crack", SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.04F + trail.step * 0.06F);
            trail.step++;
            trail.cooldown = 2;
            if (trail.step >= 5) {
                it.remove();
            }
        }
    }

    private void tickCryoInfusedOuterRing(ServerLevel sl) {
        if (innerRingTicks > 0) {
            innerRingTicks--;
            entityData.set(DATA_INNER_RING_TICKS, innerRingTicks);
            // Hollow frost ring: inner half (r < 4.8 blocks near boss) is a safe zone; Cryo ground covers r = 4.8 .. 9.6 blocks
            if (innerRingTicks % 4 == 0) {
                for (int i = 0; i < 5; i++) {
                    double ang = random.nextDouble() * Math.PI * 2.0D;
                    double rad = 4.8D + random.nextDouble() * 4.8D;
                    sl.sendParticles(ParticleTypes.SNOWFLAKE,
                            getX() + Math.cos(ang) * rad, getY() + 0.20D, getZ() + Math.sin(ang) * rad,
                            1, 0.2D, 0.08D, 0.2D, 0.015D);
                }
            }
            // Spin Cryo-infused hollow ring (r = 4.8 .. 9.6): 30% ATK (9.6F) every 1.0s (20 ticks)
            if (innerRingTicks % 20 == 0) {
                AABB innerBox = new AABB(getX() - 9.8D, getY() - 2.0D, getZ() - 9.8D, getX() + 9.8D, getY() + 3.0D, getZ() + 9.8D);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, innerBox, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
                    double dx = e.getX() - getX(), dz = e.getZ() - getZ();
                    double distSq = dx * dx + dz * dz;
                    if (distSq >= 4.8D * 4.8D && distSq <= 9.6D * 9.6D && Math.abs(e.getY() - getY()) <= 2.2D) {
                        StavesElementBridge.dealElementalDamage(e, this, "CRYO", 9.6F, 1.0F, false, 0.0F);
                    }
                }
            }
        }
        if (outerRingTicks <= 0) return;
        outerRingTicks--;
        entityData.set(DATA_OUTER_RING_TICKS, outerRingTicks);
        if (outerRingTicks == 0) {
            entityData.set(DATA_OUTER_RING_SWEEP, 0.0F);
            return;
        }
        // Ambient icy mist rising from the Cryo-infused outer ring (r = 7.5 .. 17.5 blocks)
        if (outerRingTicks % 3 == 0) {
            float sweep = entityData.get(DATA_OUTER_RING_SWEEP);
            int count = Math.max(2, (int) (8 * sweep));
            for (int i = 0; i < count; i++) {
                double ang = random.nextDouble() * Math.PI * 2.0D;
                double rad = 7.5D + random.nextDouble() * 10.0D;
                sl.sendParticles(ParticleTypes.SNOWFLAKE,
                        getX() + Math.cos(ang) * rad, getY() + 0.22D, getZ() + Math.sin(ang) * rad,
                        1, 0.25D, 0.08D, 0.25D, 0.015D);
            }
        }
        // Genshin-accurate 30% ATK (9.6F) Cryo DMG every 1.0s (20 ticks) to players stepping on the outer ring!
        if (outerRingTicks % 20 == 0) {
            AABB arenaBox = new AABB(getX() - 18.0D, getY() - 2.0D, getZ() - 18.0D, getX() + 18.0D, getY() + 3.0D, getZ() + 18.0D);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, arenaBox, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
                double dx = e.getX() - getX();
                double dz = e.getZ() - getZ();
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist >= 7.5D && dist <= 17.5D && Math.abs(e.getY() - getY()) <= 2.2D) {
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", 9.6F, 1.0F, false, 0.0F);
                }
            }
        }
    }

    private void sweepRotaryBeamWithDecay(ServerLevel sl, float beamYawDeg, double maxRange, float baseDmg) {
        float rad = beamYawDeg * Mth.DEG_TO_RAD;
        double dirX = -Math.sin(rad);
        double dirZ = Math.cos(rad);
        AABB box = new AABB(getX() - maxRange, getY() - 2.0D, getZ() - maxRange, getX() + maxRange, getY() + 6.0D, getZ() + maxRange);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            double rx = e.getX() - getX();
            double rz = e.getZ() - getZ();
            double proj = rx * dirX + rz * dirZ;
            if (proj >= 1.5D && proj <= maxRange) {
                double perp = Math.abs(rx * (-dirZ) + rz * dirX);
                if (perp <= 1.65D && Math.abs(e.getY() - getY()) <= 3.5D) {
                    int hits = rotaryHitCounts.getOrDefault(e.getUUID(), 0);
                    float seqMult = hits == 0 ? 1.0F : (hits == 1 ? 0.75F : (hits == 2 ? 0.55F : 0.40F));
                    rotaryHitCounts.put(e.getUUID(), hits + 1);
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", baseDmg * seqMult, 1.0F, false, 0.12F);
                }
            }
        }
    }

    // =========================================================================
    // Exact 3D Bone-Anchored Laser Forward Kinematics (matches CryoRegisvineRenderer 1:1)
    // =========================================================================
    private static final double LASER_MODEL_SCALE = 2.4D;

    // ice_beams_cross keyframes (from cryo_regisvine_boss.animation.json)
    private static final float[] IBC_ST1_T = {0.00F, 0.45F, 0.75F, 0.85F, 1.30F, 1.65F, 1.85F, 1.95F, 2.40F, 2.75F, 3.00F};
    private static final float[] IBC_ST1_X = {0.00F, -12.00F, 12.00F, 16.00F, 18.00F, 14.00F, 2.00F, 14.00F, 18.00F, 14.00F, 0.00F};
    private static final float[] IBC_ST2_X = {0.00F, -10.00F, 9.00F, 12.00F, 14.00F, 11.00F, 2.00F, 11.00F, 14.00F, 11.00F, 0.00F};
    private static final float[] IBC_ST3_X = {0.00F, -8.00F, 7.00F, 10.00F, 11.00F, 9.00F, 1.00F, 9.00F, 11.00F, 9.00F, 0.00F};
    private static final float[] IBC_NCK_X = {0.00F, -6.00F, 5.00F, 8.00F, 9.00F, 7.00F, 1.00F, 7.00F, 9.00F, 7.00F, 0.00F};
    private static final float[] IBC_COR_X = {0.00F, -8.00F, -14.00F, -18.00F, -22.00F, -18.00F, -8.00F, -18.00F, -22.00F, -18.00F, 0.00F};
    private static final int[]   IBC_ST_I  = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

    private static final float[] IBC_LB_T  = {0.00F, 0.45F, 0.80F, 1.25F, 1.65F, 1.90F, 2.35F, 2.75F, 3.00F};
    private static final float[] IBC_LBR_Y = {0.00F, 36.00F, 42.00F, -8.00F, -52.00F, -46.00F, 4.00F, 44.00F, 0.00F};
    private static final float[] IBC_LBR_Z = {0.00F, 38.00F, 40.00F, 12.00F, -16.00F, -10.00F, 16.00F, 34.00F, 0.00F};
    private static final int[]   IBC_LB_I  = {0, 0, 0, 0, 0, 0, 0, 0, 0};

    private static final float[] IBC_LM_T  = {0.00F, 0.52F, 0.88F, 1.35F, 1.72F, 2.00F, 2.45F, 2.82F, 3.00F};
    private static final float[] IBC_LMR_Y = {0.00F, 14.00F, 18.00F, -18.00F, -24.00F, -16.00F, 18.00F, 14.00F, 0.00F};
    private static final float[] IBC_LMR_Z = {0.00F, 12.00F, 16.00F, -8.00F, -14.00F, -6.00F, 10.00F, 10.00F, 0.00F};
    private static final int[]   IBC_LM_I  = {0, 0, 0, 0, 0, 0, 0, 0, 0};

    private static final float[] IBC_LT_T  = {0.00F, 0.85F, 1.65F, 1.95F, 2.75F, 3.00F};
    private static final float[] IBC_LT_X  = {0.00F, 16.00F, 22.00F, 18.00F, 22.00F, 0.00F};
    private static final float[] IBC_LTR_Y = {0.00F, 8.00F, -12.00F, -10.00F, 12.00F, 0.00F};
    private static final int[]   IBC_LT_I  = {0, 0, 0, 0, 0, 0};

    // rotary_spray_beam keyframes (from cryo_regisvine_boss.animation.json)
    private static final float[] ROT_ST1_T = {0.00F, 0.45F, 0.70F, 4.10F, 4.80F};
    private static final float[] ROT_ST1_X = {0.00F, -10.00F, 14.00F, 14.00F, 0.00F};
    private static final float[] ROT_ST1_Y = {0.00F, 0.00F, 0.00F, -360.00F, -360.00F};
    private static final float[] ROT_ST2_X = {0.00F, -6.00F, 10.00F, 10.00F, 0.00F};
    private static final float[] ROT_ST3_X = {0.00F, -4.00F, 8.00F, 8.00F, 0.00F};
    private static final float[] ROT_NCK_X = {0.00F, -3.00F, 6.00F, 6.00F, 0.00F};
    private static final int[]   ROT_ST1_I = {0, 0, 1, 1, 0};

    private static final float[] ROT_COR_T = {0.00F, 0.45F, 0.70F, 0.82F, 1.60F, 2.40F, 3.20F, 4.10F, 4.80F};
    private static final float[] ROT_COR_X = {0.00F, -10.00F, -16.00F, -21.00F, -16.00F, -19.00F, -16.00F, -18.00F, 0.00F};
    private static final int[]   ROT_COR_I = {0, 0, 0, 0, 0, 0, 0, 0, 0};

    private static float sampleAnimCurve(float[] times, float[] vals, int[] interps, float t) {
        if (t <= times[0]) return vals[0];
        int last = times.length - 1;
        if (t >= times[last]) return vals[last];
        int i = 0;
        while (i + 1 < times.length && times[i + 1] < t) i++;
        float dt = Math.max(1e-5F, times[i + 1] - times[i]);
        float u = (t - times[i]) / dt;
        if (interps[i] == 1 || interps[i + 1] == 1) {
            return vals[i] + (vals[i + 1] - vals[i]) * u;
        }
        float p1 = vals[i];
        float p2 = vals[i + 1];
        float sec = (p2 - p1) / dt;
        if (Math.abs(sec) < 1e-4F) return p1;
        float m1 = (i > 0) ? (vals[i + 1] - vals[i - 1]) / Math.max(1e-4F, times[i + 1] - times[i - 1]) : sec;
        float m2 = (i + 2 < vals.length) ? (vals[i + 2] - vals[i]) / Math.max(1e-4F, times[i + 2] - times[i]) : sec;
        if (m1 * sec <= 0.0F) m1 = 0.0F;
        if (m2 * sec <= 0.0F) m2 = 0.0F;
        float maxSlope = Math.abs(sec) * 2.2F;
        m1 = Math.max(-maxSlope, Math.min(maxSlope, m1)) * dt;
        m2 = Math.max(-maxSlope, Math.min(maxSlope, m2)) * dt;
        float u2 = u * u;
        float u3 = u2 * u;
        return (2.0F * u3 - 3.0F * u2 + 1.0F) * p1
                + (u3 - 2.0F * u2 + u) * m1
                + (-2.0F * u3 + 3.0F * u2) * p2
                + (u3 - u2) * m2;
    }

    private static void mat4Mul(double[] a, double[] b, double[] out) {
        for (int r = 0; r < 4; r++) {
            int ro = r * 4;
            for (int c = 0; c < 4; c++) {
                out[ro + c] = a[ro] * b[c] + a[ro + 1] * b[4 + c] + a[ro + 2] * b[8 + c] + a[ro + 3] * b[12 + c];
            }
        }
    }

    private static void mat4ApplyPart(double[] cur, double px, double py, double pz, double rx, double ry, double rz) {
        // ModelPart.translateAndRotate: T(p/16) * Rz(rz) * Ry(ry) * Rx(rx)
        double cx = Math.cos(rx), sx = Math.sin(rx);
        double cy = Math.cos(ry), sy = Math.sin(ry);
        double cz = Math.cos(rz), sz = Math.sin(rz);
        double[] p = {
                cz * cy,  cz * sy * sx - sz * cx,  cz * sy * cx + sz * sx,  px / 16.0D,
                sz * cy,  sz * sy * sx + cz * cx,  sz * sy * cx - cz * sx,  py / 16.0D,
                -sy,      cy * sx,                 cy * cx,                 pz / 16.0D,
                0.0D,     0.0D,                    0.0D,                    1.0D
        };
        double[] tmp = new double[16];
        mat4Mul(cur, p, tmp);
        System.arraycopy(tmp, 0, cur, 0, 16);
    }

    private Vec3[] computeBoneLaserSegment(int animId, boolean rightLash, float animTickF) {
        float sec = animTickF / 20.0F;
        double rootYawRad = Math.toRadians(180.0F - getRootYaw());
        double stemDeltaRad = Math.toRadians(Mth.wrapDegrees(getYRot() - getRootYaw()));

        // Base renderer transform: Ry(180 - rootYaw) * Scale(-2.4, -2.4, 2.4) * T(0, -1.501, 0)
        double cy = Math.cos(rootYawRad), sy = Math.sin(rootYawRad);
        double[] m = {
                -cy * LASER_MODEL_SCALE, 0.0D, sy * LASER_MODEL_SCALE, 0.0D,
                0.0D, -LASER_MODEL_SCALE, 0.0D, 1.501D * LASER_MODEL_SCALE,
                sy * LASER_MODEL_SCALE, 0.0D, cy * LASER_MODEL_SCALE, 0.0D,
                0.0D, 0.0D, 0.0D, 1.0D
        };

        // root -> root_base
        mat4ApplyPart(m, 0.0D, 24.0D, 0.0D, 0.0D, 0.0D, 0.0D);

        double beamLen;
        if (animId == ANIM_ICE_BEAMS_CROSS) {
            beamLen = 16.5D;
            double st1X = Math.toRadians(sampleAnimCurve(IBC_ST1_T, IBC_ST1_X, IBC_ST_I, sec));
            double st2X = Math.toRadians(sampleAnimCurve(IBC_ST1_T, IBC_ST2_X, IBC_ST_I, sec));
            double st3X = Math.toRadians(sampleAnimCurve(IBC_ST1_T, IBC_ST3_X, IBC_ST_I, sec));
            double nckX = Math.toRadians(sampleAnimCurve(IBC_ST1_T, IBC_NCK_X, IBC_ST_I, sec));
            double corX = Math.toRadians(sampleAnimCurve(IBC_ST1_T, IBC_COR_X, IBC_ST_I, sec));
            mat4ApplyPart(m, 0.0D, -8.0D, 0.0D, st1X, stemDeltaRad, 0.0D);
            mat4ApplyPart(m, 0.0D, -10.0D, 3.7D, st2X, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -11.6D, 5.3D, st3X, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -13.3D, -7.0D, nckX, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -1.1D, -6.0D, corX, 0.0D, 0.0D);

            double sgn = rightLash ? 1.0D : -1.0D;
            double lbY = Math.toRadians(sgn * sampleAnimCurve(IBC_LB_T, IBC_LBR_Y, IBC_LB_I, sec));
            double lbZ = Math.toRadians(sgn * sampleAnimCurve(IBC_LB_T, IBC_LBR_Z, IBC_LB_I, sec));
            double lmY = Math.toRadians(sgn * sampleAnimCurve(IBC_LM_T, IBC_LMR_Y, IBC_LM_I, sec));
            double lmZ = Math.toRadians(sgn * sampleAnimCurve(IBC_LM_T, IBC_LMR_Z, IBC_LM_I, sec));
            double ltX = Math.toRadians(sampleAnimCurve(IBC_LT_T, IBC_LT_X, IBC_LT_I, sec));
            double ltY = Math.toRadians(sgn * sampleAnimCurve(IBC_LT_T, IBC_LTR_Y, IBC_LT_I, sec));

            mat4ApplyPart(m, 6.0D * sgn, 0.0D, 2.0D, 0.0D, lbY, lbZ);
            mat4ApplyPart(m, 12.0D * sgn, -1.0D, 0.0D, 0.0D, lmY, lmZ);
            mat4ApplyPart(m, 12.0D * sgn, -2.0D, 0.0D, ltX, ltY, 0.0D);
            mat4ApplyPart(m, 4.0D * sgn, -1.0D, -1.0D, 0.0D, 0.0D, 0.0D);
        } else {
            beamLen = 17.5D;
            double st1X = Math.toRadians(sampleAnimCurve(ROT_ST1_T, ROT_ST1_X, ROT_ST1_I, sec));
            double st1Y = Math.toRadians(sampleAnimCurve(ROT_ST1_T, ROT_ST1_Y, ROT_ST1_I, sec)) + stemDeltaRad;
            double st2X = Math.toRadians(sampleAnimCurve(ROT_ST1_T, ROT_ST2_X, ROT_ST1_I, sec));
            double st3X = Math.toRadians(sampleAnimCurve(ROT_ST1_T, ROT_ST3_X, ROT_ST1_I, sec));
            double nckX = Math.toRadians(sampleAnimCurve(ROT_ST1_T, ROT_NCK_X, ROT_ST1_I, sec));
            double corX = Math.toRadians(sampleAnimCurve(ROT_COR_T, ROT_COR_X, ROT_COR_I, sec));
            mat4ApplyPart(m, 0.0D, -8.0D, 0.0D, st1X, st1Y, 0.0D);
            mat4ApplyPart(m, 0.0D, -10.0D, 3.7D, st2X, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -11.6D, 5.3D, st3X, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -13.3D, -7.0D, nckX, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, -1.1D, -6.0D, corX, 0.0D, 0.0D);
            mat4ApplyPart(m, 0.0D, 0.0D, -7.0D, 0.0D, 0.0D, 0.0D);
        }

        // Local origin (0,0,0) and local forward (0,0,-1)
        Vec3 localOrigin = new Vec3(m[3], m[7], m[11]);
        Vec3 rawDir = new Vec3(-m[2], -m[6], -m[10]);
        rawDir = rawDir.lengthSqr() < 1e-6D ? new Vec3(0.0D, 0.0D, -1.0D) : rawDir.normalize();
        double hLen = Math.hypot(rawDir.x, rawDir.z);
        double hx = (hLen < 1e-4D) ? 0.0D : (rawDir.x / hLen);
        double hz = (hLen < 1e-4D) ? 1.0D : (rawDir.z / hLen);
        Vec3 localEnd = new Vec3(localOrigin.x + hx * beamLen, 0.18D, localOrigin.z + hz * beamLen);
        return new Vec3[]{position().add(localOrigin), position().add(localEnd)};
    }

    private static double distSqSegmentToAABB(Vec3 a, Vec3 b, AABB box) {
        Vec3 ab = b.subtract(a);
        double abLenSq = ab.lengthSqr();
        if (abLenSq < 1e-8D) {
            double cx = Mth.clamp(a.x, box.minX, box.maxX);
            double cy = Mth.clamp(a.y, box.minY, box.maxY);
            double cz = Mth.clamp(a.z, box.minZ, box.maxZ);
            return a.distanceToSqr(cx, cy, cz);
        }
        double px = (box.minX + box.maxX) * 0.5D;
        double py = (box.minY + box.maxY) * 0.5D;
        double pz = (box.minZ + box.maxZ) * 0.5D;
        double bestDistSq = Double.MAX_VALUE;
        for (int iter = 0; iter < 3; iter++) {
            double t = Mth.clamp(((px - a.x) * ab.x + (py - a.y) * ab.y + (pz - a.z) * ab.z) / abLenSq, 0.0D, 1.0D);
            double sx = a.x + ab.x * t;
            double sy = a.y + ab.y * t;
            double sz = a.z + ab.z * t;
            px = Mth.clamp(sx, box.minX, box.maxX);
            py = Mth.clamp(sy, box.minY, box.maxY);
            pz = Mth.clamp(sz, box.minZ, box.maxZ);
            double dx = sx - px, dy = sy - py, dz = sz - pz;
            double dSq = dx * dx + dy * dy + dz * dz;
            if (dSq < bestDistSq) bestDistSq = dSq;
            if (bestDistSq <= 1e-6D) return 0.0D;
        }
        return bestDistSq;
    }

    private void applyBoneLaserSegmentDamage(ServerLevel sl, Vec3 start, Vec3 end, double radius, float dmg, boolean useRotaryDecay, boolean spawnParticles) {
        if (spawnParticles) {
            Vec3 delta = end.subtract(start);
            for (int step = 2; step <= 8; step++) {
                double frac = step / 8.0D;
                Vec3 pt = start.add(delta.scale(frac));
                if (step % 2 == 0) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, pt.x, Math.max(getY() + 0.25D, pt.y), pt.z, 2, 0.20D, 0.15D, 0.20D, 0.03D);
                }
            }
            sl.sendParticles(ParticleTypes.ITEM_SNOWBALL, end.x, getY() + 0.22D, end.z, 2, 0.25D, 0.18D, 0.25D, 0.05D);
        }
        double minX = Math.min(start.x, end.x) - radius - 1.0D;
        double minY = Math.min(start.y, end.y) - radius - 1.0D;
        double minZ = Math.min(start.z, end.z) - radius - 1.0D;
        double maxX = Math.max(start.x, end.x) + radius + 1.0D;
        double maxY = Math.max(start.y, end.y) + radius + 1.0D;
        double maxZ = Math.max(start.z, end.z) + radius + 1.0D;
        double radSq = radius * radius;
        AABB queryBox = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, queryBox, le -> le.isAlive() && le != this && !(le instanceof CryoRegisvineEntity))) {
            Integer lastHit = beamHitLastTick.get(e.getUUID());
            if (lastHit != null && (this.tickCount - lastHit) < 4) continue;
            if (distSqSegmentToAABB(start, end, e.getBoundingBox()) <= radSq) {
                beamHitLastTick.put(e.getUUID(), this.tickCount);
                if (useRotaryDecay) {
                    int hits = rotaryHitCounts.getOrDefault(e.getUUID(), 0);
                    float seqMult = hits == 0 ? 1.0F : (hits == 1 ? 0.75F : (hits == 2 ? 0.55F : 0.40F));
                    rotaryHitCounts.put(e.getUUID(), hits + 1);
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg * seqMult, 1.0F, false, 0.12F);
                } else {
                    StavesElementBridge.dealElementalDamage(e, this, "CRYO", dmg, 1.0F, false, 0.20F);
                }
            }
        }
    }

    private boolean isValidCombatTarget(LivingEntity le) {
        if (le == null || !le.isAlive() || le == this || le instanceof CryoRegisvineEntity
                || DeviceEnergyHelper.isIncapacitatedNonThreat(le)) {
            return false;
        }
        if (le instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        return le.distanceToSqr(this) <= 34.0D * 34.0D;
    }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public void push(Entity entity) {}

    @Override
    public void push(double x, double y, double z) {}

    private void playSfx(Level lvl, double x, double y, double z, String key, SoundEvent fallback, float vol, float pitch) {
        lvl.playSound(null, x, y, z, TeyvatBossesSounds.getOr(key, fallback), SoundSource.HOSTILE, vol, TeyvatBossesSounds.varyPitch(lvl, pitch));
    }

    @Override
    public boolean displayFireAnimation() {
        // Hide oversized vanilla fire overlay on large boss bodies while preserving internal burning & Pyro states.
        return false;
    }
}
