package com.velorise.teyvatbosses.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.entity.ai.BossReturnHomeHelper;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Genshin-accurate Anemo Hypostasis (Beth) World Boss.
 *
 * <p>Implements full canon combat loop:
 * <ul>
 *   <li>Invulnerable while shielded by its 8 rune-carved cubes; vulnerable during exposed core windows after attacks.</li>
 *   <li>6 signature attacks: Butterfly Winged Gust Sweep, Magic Circle Missile Volley, 3x Ground Wind Pillar Eruptions,
 *       Hurricane Tornadoes + Updrafts + Anemo Orbs, Crushing Box Clap Slam, and Vacuum Pull & Shockwave Implosion.</li>
 *   <li>Revival Phase at &le;5% HP: spawns 4 airborne Wind Crystals & 4 Updraft Wind Currents; unabsorbed crystals heal Beth.</li>
 *   <li>Spawns a Genshin-accurate {@link TrounceBlossomEntity} upon defeat at the arena center.</li>
 * </ul>
 */
public class AnemoHypostasisEntity extends Monster {

    // Boss states
    public static final int STATE_DORMANT    = 0;
    public static final int STATE_AWAKEN     = 1;
    public static final int STATE_COMBAT     = 2;
    public static final int STATE_VULNERABLE = 3;
    public static final int STATE_REVIVAL    = 4;
    public static final int STATE_DEATH      = 5;
    public static final int DEATH_DURATION_TICKS = 44;

    // Animation IDs
    public static final int ANIM_DORMANT          = 0;
    public static final int ANIM_AWAKEN           = 1;
    public static final int ANIM_IDLE             = 2;
    public static final int ANIM_VULNERABLE       = 3;
    public static final int ANIM_BUTTERFLY_SWEEP  = 4;
    public static final int ANIM_MISSILE_CIRCLE   = 5;
    public static final int ANIM_PILLAR_ERUPTION  = 6;
    public static final int ANIM_TORNADO_STORM    = 7;
    public static final int ANIM_CLAP_SLAM        = 8;
    public static final int ANIM_VACUUM_IMPLOSION = 9;
    public static final int ANIM_REVIVAL          = 10;
    public static final int ANIM_DEATH            = 11;
    public static final int ANIM_PALM_SLAM        = 12;
    public static final int ANIM_SCISSOR_SNAP     = 13;
    public static final int ANIM_CYCLONE_DRILL    = 14;

    private static final EntityDataAccessor<Integer> DATA_BOSS_STATE =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_TARGET =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ANIM_ID =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_TELEGRAPH_ACTIVE =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_X =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Y =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TELEGRAPH_Z =
            SynchedEntityData.defineId(AnemoHypostasisEntity.class, EntityDataSerializers.FLOAT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.velorise_teyvat_bosses.anemo_hypostasis"),
            BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private Vec3 arenaCenter = Vec3.ZERO;
    private boolean arenaInit = false;
    private static final double ARENA_SOFT_LEASH_RADIUS = 48.0D;
    private static final double MODEL_UNIT_TO_BLOCK = 1.875D / 16.0D;
    // Exact visual divider notch positions on anemo_hypostasis_overlay.png (182px fill bar)
    private static final float[] VULNERABLE_NOTCH_FRACTIONS = {
            155.0F / 182.0F,
            125.0F / 182.0F,
             91.0F / 182.0F,
             58.0F / 182.0F,
             28.0F / 182.0F
    };
    private float savedSpawnYaw = 0.0F;
    private float vulnerableWakeHp = -1.0F;

    private int stateTick = 0;
    private int noTargetTicks = 0;
    private int attackCooldown = 30;
    private int lastAttackAnim = -1;
    private int prevAttackAnim = -1;
    private Vec3 drillDir = Vec3.ZERO;
    private final Set<UUID> drillHitTargets = new HashSet<>();
    private int attacksSinceTornado = 0;
    private boolean phase2Announced = false;
    private boolean revivalUsed = false;
    private final BossDamageCap damageCap = new BossDamageCap();
    private final BossReturnHomeHelper returnHelper = new BossReturnHomeHelper();
    private boolean customDeathHandled = false;
    private int revivalCrystalsRemaining = 0;
    private int pendingRecallOrbs = 0;

    private Vec3 moveTarget = null;
    private Vec3 telegraphPos = Vec3.ZERO;

    // Client-side smooth animation tick (zero 20-FPS network jitter)
    private int clientAnimTick = 0;
    private int lastSyncedAnimId = -1;
    private int lastSyncedEpoch = -1;

    private boolean innateAnemoSynced = false;

    public AnemoHypostasisEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        TeyvatBossesConfig.applyBossScaling(this, "anemo_hypostasis");
        this.xpReward = 450;
        this.setNoGravity(true);
        this.noPhysics = false;
        this.addTag("VeloriseInnateChecked");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 420.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HAS_TARGET, false);
        builder.define(DATA_BOSS_STATE, STATE_DORMANT);
        builder.define(DATA_ANIM_ID, ANIM_DORMANT);
        builder.define(DATA_ANIM_EPOCH, 0);
        builder.define(DATA_TELEGRAPH_ACTIVE, false);
        builder.define(DATA_TELEGRAPH_X, 0.0F);
        builder.define(DATA_TELEGRAPH_Y, 0.0F);
        builder.define(DATA_TELEGRAPH_Z, 0.0F);
    }

    @Override
    protected void registerGoals() {
        // Custom deterministic Genshin boss state machine drives all movement and attacks.
    }

    public int getBossState() { return entityData.get(DATA_BOSS_STATE); }
    public boolean hasActiveCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public int getAnimId() { return entityData.get(DATA_ANIM_ID); }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }
    public int getAnimTick() { return level().isClientSide() ? clientAnimTick : stateTick; }
    public boolean isTelegraphActive() { return entityData.get(DATA_TELEGRAPH_ACTIVE); }
    public Vec3 getTelegraphPos() {
        return new Vec3(entityData.get(DATA_TELEGRAPH_X), entityData.get(DATA_TELEGRAPH_Y), entityData.get(DATA_TELEGRAPH_Z));
    }

    public String getCurrentAnimName() {
        return switch (getAnimId()) {
            case ANIM_DORMANT -> "dormant";
            case ANIM_AWAKEN -> "awaken";
            case ANIM_VULNERABLE -> "vulnerable";
            case ANIM_BUTTERFLY_SWEEP -> "butterfly_sweep";
            case ANIM_MISSILE_CIRCLE -> "missile_circle";
            case ANIM_PILLAR_ERUPTION -> "pillar_eruption";
            case ANIM_TORNADO_STORM -> "tornado_storm";
            case ANIM_CLAP_SLAM -> "clap_slam";
            case ANIM_VACUUM_IMPLOSION -> "vacuum_implosion";
            case ANIM_REVIVAL -> "revival";
            case ANIM_DEATH -> "death";
            case ANIM_PALM_SLAM -> "palm_slam";
            case ANIM_SCISSOR_SNAP -> "scissor_snap";
            case ANIM_CYCLONE_DRILL -> "cyclone_drill";
            default -> "idle";
        };
    }

    public boolean isPhase2() { return getHealth() <= getMaxHealth() * 0.50F; }

    public boolean isCoreExposed() {
        return getBossState() == STATE_VULNERABLE;
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public boolean removeWhenFarAway(double dist) { return false; }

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

    private void transitionTo(int newState, int newAnim) {
        entityData.set(DATA_BOSS_STATE, newState);
        entityData.set(DATA_ANIM_ID, newAnim);
        entityData.set(DATA_ANIM_EPOCH, getAnimEpoch() + 1);
        entityData.set(DATA_TELEGRAPH_ACTIVE, false);
        stateTick = 0;
        if (newState == STATE_VULNERABLE) {
            float maxHp = getMaxHealth();
            float ratio = maxHp > 0.0F ? (getHealth() / maxHp) : 0.0F;
            float nextWake = -1.0F;
            for (float notch : VULNERABLE_NOTCH_FRACTIONS) {
                if (notch < ratio - 0.015F) {
                    nextWake = maxHp * notch;
                    break;
                }
            }
            this.vulnerableWakeHp = nextWake;
        } else {
            this.vulnerableWakeHp = -1.0F;
        }
    }

    private void wakeFromVulnerable(ServerLevel sl) {
        this.vulnerableWakeHp = -1.0F;
        sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.15F, 1.25F);
        playSfx(sl, getX(), getY() + 1.6D, getZ(), "sfx.anemo_cube_shift_chime", SoundEvents.AMETHYST_BLOCK_CHIME, 1.45F, 1.08F);
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.6D, getZ(), 18, 0.9D, 0.9D, 0.9D, 0.10D);
        sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.6D, getZ(), 10, 0.8D, 0.6D, 0.8D, 0.08D);
        transitionTo(STATE_COMBAT, ANIM_IDLE);
        attackCooldown = isPhase2() ? 14 : 20;
    }

    private void setTelegraph(Vec3 pos) {
        telegraphPos = pos;
        entityData.set(DATA_TELEGRAPH_X, (float) pos.x);
        entityData.set(DATA_TELEGRAPH_Y, (float) pos.y);
        entityData.set(DATA_TELEGRAPH_Z, (float) pos.z);
        entityData.set(DATA_TELEGRAPH_ACTIVE, true);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL)) return false;
        if (BossDamageCap.isEnvironmentalFireHazard(source)) {
            if (isOnFire()) clearFire();
            return false;
        }
        int st = getBossState();
        if (st == STATE_DEATH || st == STATE_AWAKEN || st == STATE_REVIVAL) {
            return false;
        }
        if (returnHelper.isHardReset()) return false;
        if (!level().isClientSide()) {
            LivingEntity attacker = BossPhysicsHelper.resolveCombatAttacker(source, this::isValidCombatTarget);
            if (attacker != null) {
                if (returnHelper.isActive()) {
                    returnHelper.reset();
                }
                setLastHurtByMob(attacker);
                setTarget(attacker);
            }
            if (st == STATE_DORMANT) {
                awaken((ServerLevel) level());
                return false;
            }
        }
        // Canon Hypostasis mechanic: Invulnerable while protected by the 8 outer shell cubes!
        if (st != STATE_VULNERABLE && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!level().isClientSide() && level() instanceof ServerLevel sl) {
                sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.85F, 1.45F);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.8D, getZ(), 6, 0.7D, 0.7D, 0.7D, 0.05D);
            }
            return false;
        }

        // Trigger Revival Phase when HP would drop to <= 5% for the first time!
        float revivalThreshold = getMaxHealth() * 0.05F;
        if (!revivalUsed && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                && (getHealth() - amount) <= revivalThreshold) {
            setHealth(Math.max(2.0F, revivalThreshold));
            if (!level().isClientSide() && level() instanceof ServerLevel sl) {
                enterRevivalPhase(sl);
            }
            return true;
        }

        amount = damageCap.apply(this, source, amount, isCoreExposed());
        if (amount <= 0.0F) return false;
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide() && level() instanceof ServerLevel sl
                && isAlive() && getBossState() == STATE_VULNERABLE
                && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                && vulnerableWakeHp > 0.0F && getHealth() <= vulnerableWakeHp) {
            wakeFromVulnerable(sl);
        }
        return damaged;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= DEATH_DURATION_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void die(DamageSource cause) {
        if (!level().isClientSide() && !customDeathHandled) {
            customDeathHandled = true;
            transitionTo(STATE_DEATH, ANIM_DEATH);
            if (level() instanceof ServerLevel sl) {
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BREEZE_DEATH, SoundSource.HOSTILE, 1.5F, 0.75F);
                playSfx(sl, getX(), getY(), getZ(), "sfx.anemo_crystal_shatter", SoundEvents.AMETHYST_CLUSTER_BREAK, 1.95F, 0.90F);
                sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, getX(), getY() + 1.5D, getZ(), 3, 0.8D, 0.8D, 0.8D, 0.0D);
                sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5D, getZ(), 75, 2.2D, 1.8D, 2.2D, 0.14D);
                if (!cause.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                    Vec3 spawnPos = arenaInit ? arenaCenter : position();
                    TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS, spawnPos, savedSpawnYaw);
                }
            }
        }
        super.die(cause);
    }

    private void awaken(ServerLevel sl) {
        StavesElementBridge.setInnateElement(this, "ANEMO");
        transitionTo(STATE_AWAKEN, ANIM_AWAKEN);
        playSfx(sl, getX(), getY(), getZ(), "sfx.anemo_cube_shift_chime", SoundEvents.BEACON_ACTIVATE, 1.65F, 1.02F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.3F, 0.9F);
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5D, getZ(), 45, 1.8D, 1.5D, 1.8D, 0.12D);
    }

    private void enterRevivalPhase(ServerLevel sl) {
        revivalUsed = true;
        transitionTo(STATE_REVIVAL, ANIM_REVIVAL);
        moveTarget = arenaCenter;
        revivalCrystalsRemaining = 4;

        playSfx(sl, getX(), getY(), getZ(), "sfx.anemo_cube_shift_chime", SoundEvents.BEACON_POWER_SELECT, 1.75F, 1.12F);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.4F, 0.85F);

        // Broadcast Genshin-accurate revival prompt to all nearby players
        for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(36.0D))) {
            p.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.anemo_hypostasis.revival")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
        }

        // Spawn 4 airborne Wind Crystals + 4 Updraft Wind Currents symmetrically around arena!
        for (int i = 0; i < 4; i++) {
            double ang = (Math.PI * 0.5D * i) + Math.PI * 0.25D;
            double ox = arenaCenter.x + Math.cos(ang) * 9.5D;
            double oz = arenaCenter.z + Math.sin(ang) * 9.5D;
            AnemoWindOrbEntity.spawn(sl, ox, arenaCenter.y + 4.4D, oz, getUUID(), true, 340);

            double wx = arenaCenter.x + Math.cos(ang + 0.35D) * 7.5D;
            double wz = arenaCenter.z + Math.sin(ang + 0.35D) * 7.5D;
            WindCurrentEntity.spawn(sl, wx, arenaCenter.y, wz, 2.7F, 9.5F, 320);
        }
    }

    public void onOrbAbsorbedByPlayer(AnemoWindOrbEntity orb) {
        if (orb.isRevivalCrystal() && getBossState() == STATE_REVIVAL) {
            revivalCrystalsRemaining = Math.max(0, revivalCrystalsRemaining - 1);
            if (revivalCrystalsRemaining == 0 && level() instanceof ServerLevel sl) {
                for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(36.0D))) {
                    p.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.anemo_hypostasis.revival_prevented")
                            .withStyle(ChatFormatting.GREEN), true);
                }
                // All 4 absorbed -> immediately drop vulnerable at low HP for finishing blow!
                transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
            }
        }
    }

    public void onOrbRecalledToBoss(AnemoWindOrbEntity orb) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (orb.isRevivalCrystal()) {
            // Each unabsorbed Wind Crystal heals 12% Max HP!
            heal(getMaxHealth() * 0.12F);
            playSfx(sl, getX(), getY(), getZ(), "sfx.anemo_crystal_shatter", SoundEvents.BEACON_ACTIVATE, 1.45F, 1.18F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.8D, getZ(), 18, 1.1D, 1.1D, 1.1D, 0.08D);
        } else {
            // Tornado Anemo Orb recalled -> bonus shockwave!
            pendingRecallOrbs++;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            LivingEntity curTarget = getTarget();
            boolean fighting = curTarget != null && curTarget.isAlive() && !curTarget.isRemoved();
            if (entityData.get(DATA_HAS_TARGET) != fighting) entityData.set(DATA_HAS_TARGET, fighting);
        }
        if (!arenaInit) {
            arenaCenter = position();
            savedSpawnYaw = getYRot();
            arenaInit = true;
        }
        // Arena Soft-Leash: smoothly fly back to arenaCenter instead of instant teleport
        if (!level().isClientSide() && arenaInit && isAlive() && getBossState() == STATE_COMBAT) {
            double hDist = Math.hypot(getX() - arenaCenter.x, getZ() - arenaCenter.z);
            if (hDist > ARENA_SOFT_LEASH_RADIUS && !returnHelper.isHardReset()) {
                setTarget(null);
                returnHelper.beginReturn(true, hDist);
            }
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
            if (curId == ANIM_CYCLONE_DRILL && clientAnimTick >= 26 && clientAnimTick <= 44) {
                for (int i = 0; i < 4; i++) {
                    level().addParticle(ParticleTypes.END_ROD, getX() + (random.nextDouble() - 0.5D) * 2.2D, getY() + 1.1D + random.nextDouble() * 1.8D, getZ() + (random.nextDouble() - 0.5D) * 2.2D, 0.0D, 0.08D, 0.0D);
                    level().addParticle(ParticleTypes.CLOUD, getX() + (random.nextDouble() - 0.5D) * 2.0D, getY() + 1.0D + random.nextDouble() * 1.6D, getZ() + (random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.06D, 0.0D);
                }
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        BossReturnHomeHelper.syncBossBarRange(sl, this, bossEvent, BossReturnHomeHelper.DEFAULT_BOSS_BAR_RANGE);
        if (!innateAnemoSynced) {
            innateAnemoSynced = true;
            StavesElementBridge.setInnateElement(this, "ANEMO");
        }
        stateTick++;
        setDeltaMovement(Vec3.ZERO);

        // Smooth glide toward moveTarget if set
        if (moveTarget != null) {
            Vec3 delta = moveTarget.subtract(position());
            double d = delta.length();
            if (d > 0.18D) {
                Vec3 step = delta.scale(Math.min(0.45D, d) / d);
                setPos(getX() + step.x, arenaCenter.y, getZ() + step.z);
            } else {
                setPos(moveTarget.x, arenaCenter.y, moveTarget.z);
                moveTarget = null;
            }
        }

        int st = getBossState();
        if (st == STATE_DEATH) {
            setDeltaMovement(Vec3.ZERO);
            bossEvent.setVisible(false);
            return;
        }

        LivingEntity nearest = findCombatTarget(sl);

        if (st == STATE_DORMANT) {
            bossEvent.setVisible(false);
            if (nearest != null && nearest.distanceToSqr(this) <= 10.5D * 10.5D) {
                setTarget(nearest);
                awaken(sl);
            }
            return;
        }

        bossEvent.setVisible(true);
        updateBossBar();

        double homeDist = arenaInit ? Math.hypot(getX() - arenaCenter.x, getZ() - arenaCenter.z) : 0.0D;
        if (st == STATE_COMBAT && returnHelper.isActive()) {
            if (!returnHelper.isHardReset() && nearest != null && homeDist <= ARENA_SOFT_LEASH_RADIUS) {
                returnHelper.reset();
            } else {
                tickReturnHome(sl);
                return;
            }
        }
        if (nearest == null) {
            setTarget(null);
            entityData.set(DATA_TELEGRAPH_ACTIVE, false);
            if (st != STATE_COMBAT) {
                transitionTo(STATE_COMBAT, ANIM_IDLE);
            }
            returnHelper.beginSearch();
            tickReturnHome(sl);
            return;
        }
        noTargetTicks = 0;
        returnHelper.recordTargetPos(nearest.position());
        setTarget(nearest);
        if (shouldTrackTargetYaw()) {
            faceTarget(nearest);
        }

        if (!phase2Announced && st == STATE_COMBAT && isPhase2()) {
            phase2Announced = true;
            playSfx(sl, getX(), getY() + 2.0D, getZ(), "sfx.anemo_tornado_roar", SoundEvents.BREEZE_WHIRL, 1.9F, 0.88F);
            sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.2F, 1.25F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, getX(), getY() + 2.0D, getZ(), 5, 2.2D, 1.2D, 2.2D, 0.0D);
            BossClientBridge.triggerCameraShake(position(), 0.65F, 28.0D);
        }

        switch (st) {
            case STATE_AWAKEN -> {
                if (stateTick >= 48) {
                    transitionTo(STATE_COMBAT, ANIM_IDLE);
                    attackCooldown = 20;
                }
            }
            case STATE_VULNERABLE -> {
                if (vulnerableWakeHp > 0.0F && getHealth() <= vulnerableWakeHp) {
                    wakeFromVulnerable(sl);
                    break;
                }
                int vulnLimit = isPhase2() ? 92 : 125;
                if (stateTick >= vulnLimit) {
                    playSfx(sl, getX(), getY(), getZ(), "sfx.anemo_cube_shift_chime", SoundEvents.AMETHYST_BLOCK_CHIME, 1.35F, 0.94F);
                    transitionTo(STATE_COMBAT, ANIM_IDLE);
                    attackCooldown = isPhase2() ? 18 : 28;
                }
            }
            case STATE_REVIVAL -> tickRevival(sl);
            case STATE_COMBAT -> tickCombat(sl, nearest);
        }
    }

    private void tickReturnHome(ServerLevel sl) {
        double hDist = Math.hypot(getX() - arenaCenter.x, getZ() - arenaCenter.z);
        int phase = returnHelper.getPhase();
        if (phase == BossReturnHomeHelper.PHASE_SEARCH) {
            if (getAnimId() != ANIM_IDLE) transitionTo(STATE_COMBAT, ANIM_IDLE);
            moveTarget = null;
            setDeltaMovement(getDeltaMovement().scale(0.80D));
            Vec3 lastPos = returnHelper.getLastKnownTargetPos();
            if (lastPos != null) {
                float lookYaw = (float) (Math.atan2(lastPos.z - getZ(), lastPos.x - getX()) * (180.0D / Math.PI)) - 90.0F;
                float ny = Mth.approachDegrees(getYRot(), lookYaw, 4.5F);
                setYRot(ny); yBodyRot = ny; yHeadRot = ny;
            }
            returnHelper.tickSearch(hDist);
            return;
        }
        BossReturnHomeHelper.tickGradualRegen(this, 0.06F);
        if (phase == BossReturnHomeHelper.PHASE_RETURN) {
            if (getAnimId() != ANIM_IDLE) transitionTo(STATE_COMBAT, ANIM_IDLE);
            Vec3 homeHover = new Vec3(arenaCenter.x, arenaCenter.y + 1.8D, arenaCenter.z);
            moveTarget = homeHover;
            Vec3 toHome = homeHover.subtract(position());
            if (toHome.lengthSqr() > 0.04D) {
                setDeltaMovement(toHome.normalize().scale(Math.min(0.40D, toHome.length() * 0.25D)));
                float flyYaw = (float) (Math.atan2(toHome.z, toHome.x) * (180.0D / Math.PI)) - 90.0F;
                float ny = Mth.approachDegrees(getYRot(), flyYaw, 7.0F);
                setYRot(ny); yBodyRot = ny; yHeadRot = ny;
            }
            returnHelper.checkReturnProgress(sl, this, arenaCenter, hDist, 2.5D);
            return;
        }
        if (phase == BossReturnHomeHelper.PHASE_SETTLE) {
            moveTarget = null;
            Vec3 toBase = arenaCenter.subtract(position());
            setDeltaMovement(toBase.scale(0.18D));
            if (returnHelper.tickSettleYaw(this, savedSpawnYaw, 6.5F)) {
                returnHelper.reset();
                noTargetTicks = 0;
                setDeltaMovement(Vec3.ZERO);
                setHealth(getMaxHealth());
                revivalUsed = false;
                entityData.set(DATA_TELEGRAPH_ACTIVE, false);
                for (AnemoTornadoEntity t : sl.getEntitiesOfClass(AnemoTornadoEntity.class, getBoundingBox().inflate(56.0D))) t.discard();
                for (AnemoWindOrbEntity o : sl.getEntitiesOfClass(AnemoWindOrbEntity.class, getBoundingBox().inflate(56.0D))) o.discard();
                for (WindCurrentEntity w : sl.getEntitiesOfClass(WindCurrentEntity.class, getBoundingBox().inflate(56.0D))) w.discard();
                for (AnemoMissileProjectile m : sl.getEntitiesOfClass(AnemoMissileProjectile.class, getBoundingBox().inflate(56.0D))) m.discard();
                bossEvent.setVisible(false);
                transitionTo(STATE_DORMANT, ANIM_DORMANT);
            }
        }
    }

    private boolean shouldTrackTargetYaw() {
        if (getBossState() != STATE_COMBAT) return true;
        int anim = getAnimId();
        if (anim == ANIM_PALM_SLAM && stateTick >= 18 && stateTick <= 56) return false;
        if (anim == ANIM_SCISSOR_SNAP && ((stateTick >= 26 && stateTick <= 42) || (stateTick >= 54 && stateTick <= 66))) return false;
        if (anim == ANIM_CYCLONE_DRILL && stateTick >= 20 && stateTick <= 52) return false;
        return true;
    }

    private void faceTarget(LivingEntity target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        float targetYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float newYaw = Mth.approachDegrees(getYRot(), targetYaw, 8.5F);
        setYRot(newYaw);
        yBodyRot = newYaw;
        yHeadRot = newYaw;
    }

    private void tickRevival(ServerLevel sl) {
        // After 14s (280 ticks), recall any surviving Wind Crystals
        if (stateTick == 280) {
            List<AnemoWindOrbEntity> orbs = sl.getEntitiesOfClass(AnemoWindOrbEntity.class,
                    getBoundingBox().inflate(32.0D), o -> o.isRevivalCrystal() && getUUID().equals(o.getOwnerUuid()));
            for (AnemoWindOrbEntity o : orbs) {
                o.startRecall(position().add(0.0D, 2.2D, 0.0D));
            }
        }
        if (stateTick >= 335) {
            // If healed by crystals, allow another revival if player didn't finish; otherwise back to combat
            transitionTo(STATE_COMBAT, ANIM_IDLE);
            attackCooldown = 25;
        }
    }

    private void tickCombat(ServerLevel sl, LivingEntity target) {
        int anim = getAnimId();
        if (anim == ANIM_IDLE) {
            // Gently float near arena center
            if (position().distanceToSqr(arenaCenter) > 100.0D && moveTarget == null) {
                moveTarget = arenaCenter;
            }
            if (--attackCooldown <= 0) {
                chooseNextAttack(sl, target);
            }
            return;
        }

        switch (anim) {
            case ANIM_BUTTERFLY_SWEEP -> tickButterflySweep(sl, target);
            case ANIM_MISSILE_CIRCLE -> tickMissileCircle(sl, target);
            case ANIM_PILLAR_ERUPTION -> tickPillarEruption(sl, target);
            case ANIM_TORNADO_STORM -> tickTornadoStorm(sl);
            case ANIM_CLAP_SLAM -> tickClapSlam(sl, target);
            case ANIM_VACUUM_IMPLOSION -> tickVacuumImplosion(sl);
            case ANIM_PALM_SLAM -> tickPalmSlam(sl, target);
            case ANIM_SCISSOR_SNAP -> tickScissorSnap(sl, target);
            case ANIM_CYCLONE_DRILL -> tickCycloneDrill(sl, target);
            default -> transitionTo(STATE_COMBAT, ANIM_IDLE);
        }
    }

    private Vec3 clampArenaPos(Vec3 pos, double maxRadius) {
        double dx = pos.x - arenaCenter.x;
        double dz = pos.z - arenaCenter.z;
        double h = Math.hypot(dx, dz);
        if (h > maxRadius && h > 1.0E-4D) {
            double sc = maxRadius / h;
            return new Vec3(arenaCenter.x + dx * sc, arenaCenter.y, arenaCenter.z + dz * sc);
        }
        return new Vec3(pos.x, arenaCenter.y, pos.z);
    }

    private void chooseNextAttack(ServerLevel sl, LivingEntity target) {
        attacksSinceTornado++;
        double dist = distanceTo(target);
        int chosen;
        if (attacksSinceTornado >= (isPhase2() ? 4 : 5)) {
            chosen = ANIM_TORNADO_STORM;
            attacksSinceTornado = 0;
        } else {
            int[] pool = dist <= 9.0D
                    ? new int[]{ANIM_PALM_SLAM, ANIM_SCISSOR_SNAP, ANIM_CLAP_SLAM, ANIM_VACUUM_IMPLOSION, ANIM_PILLAR_ERUPTION, ANIM_BUTTERFLY_SWEEP}
                    : new int[]{ANIM_CYCLONE_DRILL, ANIM_PALM_SLAM, ANIM_SCISSOR_SNAP, ANIM_BUTTERFLY_SWEEP, ANIM_MISSILE_CIRCLE, ANIM_PILLAR_ERUPTION};
            int[] alt = new int[pool.length];
            int altCount = 0;
            for (int cand : pool) {
                if (cand != lastAttackAnim && cand != prevAttackAnim) {
                    alt[altCount++] = cand;
                }
            }
            if (altCount == 0) {
                for (int cand : pool) {
                    if (cand != lastAttackAnim) {
                        alt[altCount++] = cand;
                    }
                }
            }
            chosen = altCount > 0 ? alt[random.nextInt(altCount)] : pool[random.nextInt(pool.length)];
        }
        prevAttackAnim = lastAttackAnim;
        lastAttackAnim = chosen;

        if (chosen == ANIM_TORNADO_STORM || chosen == ANIM_VACUUM_IMPLOSION) {
            moveTarget = arenaCenter;
        } else if (chosen == ANIM_CLAP_SLAM || chosen == ANIM_PALM_SLAM) {
            moveTarget = clampArenaPos(target.position(), 14.0D);
        } else if (chosen == ANIM_SCISSOR_SNAP) {
            Vec3 fromTarget = position().subtract(target.position());
            Vec3 horiz = new Vec3(fromTarget.x, 0.0D, fromTarget.z);
            Vec3 dir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : Vec3.directionFromRotation(0.0F, yBodyRot).scale(-1.0D);
            moveTarget = clampArenaPos(target.position().add(dir.scale(5.0D)), 14.0D);
        } else if (chosen == ANIM_CYCLONE_DRILL) {
            moveTarget = null;
            drillHitTargets.clear();
        }

        transitionTo(STATE_COMBAT, chosen);
        playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.anemo_vacuum_pull", SoundEvents.BREEZE_INHALE, 1.45F, 1.06F);
    }

    private void tickButterflySweep(ServerLevel sl, LivingEntity target) {
        if (stateTick == 26 || stateTick == 46 || stateTick == 66) {
            Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
            Vec3 origin = position().add(fwd.scale(-3.2D * MODEL_UNIT_TO_BLOCK)).add(0.0D, 52.0D * MODEL_UNIT_TO_BLOCK, 0.0D);
            Vec3 dir = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D).subtract(origin).normalize();
            boolean p2 = isPhase2();
            double spd = p2 ? 1.22D : 1.05D;
            float dmg = p2 ? 14.0F : 12.0F;
            AnemoMissileProjectile.launch(sl, this, origin, dir.scale(spd), dmg, AnemoMissileProjectile.KIND_WIND_BLADE);
            if (p2) {
                float rad = (float) Math.toRadians(14.0D);
                AnemoMissileProjectile.launch(sl, this, origin, dir.yRot(rad).scale(spd), dmg * 0.85F, AnemoMissileProjectile.KIND_WIND_BLADE);
                AnemoMissileProjectile.launch(sl, this, origin, dir.yRot(-rad).scale(spd), dmg * 0.85F, AnemoMissileProjectile.KIND_WIND_BLADE);
            }
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.85F);
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 1.2F, 1.05F);
        }
        if (stateTick >= 90) {
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    private void tickMissileCircle(ServerLevel sl, LivingEntity target) {
        int interval = isPhase2() ? 11 : 16;
        if (stateTick >= 36 && stateTick <= 116 && (stateTick - 36) % interval == 0) {
            double coreY = (48.0D - Math.sin((stateTick / 20.0D) * 2.5D) * 1.5D) * MODEL_UNIT_TO_BLOCK;
            Vec3 origin = position().add(0.0D, coreY, 0.0D);
            Vec3 dir = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D).subtract(origin).normalize();
            double spd = isPhase2() ? 1.40D : 1.22D;
            AnemoMissileProjectile.launch(sl, this, origin, dir.scale(spd), isPhase2() ? 11.0F : 9.5F, AnemoMissileProjectile.KIND_ORB_BOLT);
            sl.playSound(null, origin.x, origin.y, origin.z, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 1.15F, 1.35F);
        }
        if (stateTick >= 140) {
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    private void tickPillarEruption(ServerLevel sl, LivingEntity target) {
        boolean p2 = isPhase2();
        boolean telegraphNow = p2
                ? (stateTick == 12 || stateTick == 36 || stateTick == 60 || stateTick == 84)
                : (stateTick == 12 || stateTick == 42 || stateTick == 72);
        boolean eruptNow = p2
                ? (stateTick == 28 || stateTick == 52 || stateTick == 76 || stateTick == 100)
                : (stateTick == 30 || stateTick == 60 || stateTick == 90);
        if (telegraphNow) {
            setTelegraph(new Vec3(target.getX(), arenaCenter.y, target.getZ()));
            playSfx(sl, telegraphPos.x, telegraphPos.y, telegraphPos.z, "sfx.anemo_cube_shift_chime", SoundEvents.AMETHYST_BLOCK_CHIME, 1.35F, 1.18F);
        }
        if (eruptNow) {
            entityData.set(DATA_TELEGRAPH_ACTIVE, false);
            playSfx(sl, telegraphPos.x, telegraphPos.y, telegraphPos.z, "sfx.anemo_crystal_shatter", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.75F, 0.96F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, telegraphPos.x, telegraphPos.y + 0.8D, telegraphPos.z, 2, 0.5D, 0.8D, 0.5D, 0.0D);
            sl.sendParticles(ParticleTypes.END_ROD, telegraphPos.x, telegraphPos.y + 1.2D, telegraphPos.z, 26, 1.4D, 1.8D, 1.4D, 0.12D);

            double r = p2 ? 3.7D : 3.2D;
            AABB blast = new AABB(telegraphPos.x - r, telegraphPos.y - 0.5D, telegraphPos.z - r,
                    telegraphPos.x + r, telegraphPos.y + 4.5D, telegraphPos.z + r);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, blast, this::isValidCombatTarget)) {
                StavesElementBridge.dealElementalDamage(p, this, "ANEMO", p2 ? 25.0F : 22.0F, 1.0F, false, 0.30F);
                p.setDeltaMovement(p.getDeltaMovement().x, 0.72D, p.getDeltaMovement().z);
                p.hurtMarked = true;
            }
        }
        if (stateTick >= (p2 ? 110 : 100)) {
            transitionTo(STATE_COMBAT, ANIM_IDLE);
            attackCooldown = p2 ? 16 : 25;
        }
    }

    private void tickTornadoStorm(ServerLevel sl) {
        if (stateTick == 35) {
            playSfx(sl, getX(), getY() + 3.0D, getZ(), "sfx.anemo_tornado_roar", SoundEvents.BREEZE_WHIRL, 1.9F, 0.94F);
            boolean p2 = isPhase2();
            int count = p2 ? 8 : 6;
            float speedMul = p2 ? 1.25F : 1.0F;
            for (int i = 0; i < count; i++) {
                float ang = (float) (i * (Math.PI * 2.0D / count));
                float rad = (i % 2 == 0) ? 7.5F : 12.5F;
                float spd = ((i % 2 == 0) ? 0.048F : -0.036F) * speedMul;
                AnemoTornadoEntity.spawn(sl, arenaCenter, getUUID(), rad, ang, spd, 215, true);
            }
            for (int i = 0; i < 3; i++) {
                double ang = i * (Math.PI * 2.0D / 3.0D) + 0.5D;
                WindCurrentEntity.spawn(sl, arenaCenter.x + Math.cos(ang) * 10.5D, arenaCenter.y,
                        arenaCenter.z + Math.sin(ang) * 10.5D, 2.5F, 9.0F, 250);
            }
        }
        if (stateTick >= 280) {
            transitionTo(STATE_COMBAT, ANIM_IDLE);
            attackCooldown = 30;
        }
    }

    private void tickClapSlam(ServerLevel sl, LivingEntity target) {
        // Snap impact at tick 38 (1.9s)
        if (stateTick == 38) {
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.35F, 0.95F);
            playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.anemo_gale_clap", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.95F, 0.96F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, getX(), getY() + 1.8D, getZ(), 3, 1.2D, 1.0D, 1.2D, 0.0D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.6D, getZ(), 40, 2.4D, 1.5D, 2.4D, 0.14D);

            boolean p2 = isPhase2();
            double cr = p2 ? 4.8D : 4.0D;
            AABB crushBox = new AABB(getX() - cr, getY() - 0.5D, getZ() - cr,
                    getX() + cr, getY() + 4.2D, getZ() + cr);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, crushBox, this::isValidCombatTarget)) {
                StavesElementBridge.dealElementalDamage(p, this, "ANEMO", p2 ? 36.0F : 30.0F, 1.5F, true, 0.35F);
                Vec3 push = p.position().subtract(position()).normalize().scale(1.1D);
                p.setDeltaMovement(push.x, 0.45D, push.z);
                p.hurtMarked = true;
            }
        }
        if (stateTick >= 90) {
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    private void tickVacuumImplosion(ServerLevel sl) {
        if (stateTick == 14) {
            // Recall any leftover Tornado Anemo Orbs in the arena!
            List<AnemoWindOrbEntity> orbs = sl.getEntitiesOfClass(AnemoWindOrbEntity.class,
                    getBoundingBox().inflate(28.0D), o -> !o.isRevivalCrystal() && getUUID().equals(o.getOwnerUuid()));
            for (AnemoWindOrbEntity o : orbs) {
                o.startRecall(position().add(0.0D, 2.0D, 0.0D));
            }
        }
        // Continuous suction pull during ticks 12..68
        if (stateTick >= 12 && stateTick <= 68) {
            AABB pullArea = new AABB(getX() - 14.0D, getY() - 2.0D, getZ() - 14.0D,
                    getX() + 14.0D, getY() + 6.0D, getZ() + 14.0D);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, pullArea, this::isValidCombatTarget)) {
                Vec3 toBoss = position().subtract(p.position());
                double dist = toBoss.length();
                if (dist > 2.4D && dist < 14.0D) {
                    Vec3 pull = toBoss.scale((isPhase2() ? 0.15D : 0.11D) / dist);
                    p.setDeltaMovement(p.getDeltaMovement().add(pull.x, 0.0D, pull.z));
                    p.hurtMarked = true;
                }
            }
            if (stateTick % 12 == 0) {
                playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.anemo_vacuum_pull", SoundEvents.BREEZE_INHALE, 1.25F, 0.92F);
            }
        }
        // Main shockwave at tick 70 (+ bonus waves from recalled orbs at ticks 88, 106)
        if (stateTick == 70 || (isPhase2() && stateTick == 88) || (pendingRecallOrbs > 0 && (stateTick == 88 || stateTick == 106))) {
            if (stateTick > 70) pendingRecallOrbs--;
            playSfx(sl, getX(), getY() + 1.5D, getZ(), "sfx.anemo_gale_clap", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.95F, 0.86F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, getX(), getY() + 1.5D, getZ(), 4, 2.5D, 1.0D, 2.5D, 0.0D);
            AABB blast = new AABB(getX() - 8.5D, getY() - 1.0D, getZ() - 8.5D, getX() + 8.5D, getY() + 5.0D, getZ() + 8.5D);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, blast, this::isValidCombatTarget)) {
                StavesElementBridge.dealElementalDamage(p, this, "ANEMO", 24.5F, 1.0F, false, 0.30F);
                Vec3 push = p.position().subtract(position()).normalize().scale(1.25D);
                p.setDeltaMovement(push.x, 0.52D, push.z);
                p.hurtMarked = true;
            }
        }
        if (stateTick >= 130) {
            pendingRecallOrbs = 0;
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }


    // Attack 7: Giant Wind Palm Slam (4.4s = 88 ticks; overhead hover -> slam at t=36 -> P2 outer ring at t=50)
    private void tickPalmSlam(ServerLevel sl, LivingEntity target) {
        boolean p2 = isPhase2();
        if (stateTick >= 1 && stateTick <= 17) {
            double hDist = Math.hypot(target.getX() - getX(), target.getZ() - getZ());
            if (hDist > 1.8D) {
                moveTarget = clampArenaPos(target.position(), 14.0D);
            } else {
                moveTarget = null;
            }
        }
        if (stateTick == 18) {
            moveTarget = null;
            setTelegraph(new Vec3(getX(), arenaCenter.y, getZ()));
            playSfx(sl, getX(), arenaCenter.y + 0.5D, getZ(), "sfx.anemo_cube_shift_chime", SoundEvents.AMETHYST_BLOCK_CHIME, 1.45F, 1.04F);
        }
        if (stateTick == 36) {
            entityData.set(DATA_TELEGRAPH_ACTIVE, false);
            Vec3 center = new Vec3(getX(), arenaCenter.y, getZ());
            double r = p2 ? 6.0D : 5.2D;
            sl.playSound(null, center.x, center.y + 0.8D, center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.45F, 0.78F);
            playSfx(sl, center.x, center.y + 0.8D, center.z, "sfx.anemo_gale_clap", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2.0F, 0.88F);
            sl.playSound(null, center.x, center.y + 0.4D, center.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.70F, 0.65F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, center.x, center.y + 0.9D, center.z, 4, 1.4D, 0.5D, 1.4D, 0.0D);
            sl.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.8D, center.z, 48, r * 0.52D, 0.6D, r * 0.52D, 0.20D);
            sl.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.4D, center.z, 28, r * 0.45D, 0.25D, r * 0.45D, 0.16D);

            AABB blast = new AABB(center.x - r, center.y - 0.5D, center.z - r, center.x + r, center.y + 4.5D, center.z + r);
            float dmg = p2 ? 34.0F : 28.0F;
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, blast, this::isValidCombatTarget)) {
                double h = Math.hypot(p.getX() - center.x, p.getZ() - center.z);
                if (h <= r) {
                    StavesElementBridge.dealElementalDamage(p, this, "ANEMO", dmg, 1.5F, true, 0.35F);
                    Vec3 diff = new Vec3(p.getX() - center.x, 0.0D, p.getZ() - center.z);
                    Vec3 push = (diff.lengthSqr() > 1.0E-4D ? diff.normalize() : Vec3.directionFromRotation(0.0F, yBodyRot)).scale(1.15D);
                    BossPhysicsHelper.applyKnockbackImpulse(p, push.x, 0.52D, push.z, true);
                }
            }
        }
        if (p2 && stateTick == 50) {
            Vec3 center = new Vec3(getX(), arenaCenter.y, getZ());
            double rIn = 4.0D;
            double rOut = 8.8D;
            sl.playSound(null, center.x, center.y + 0.8D, center.z, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.45F, 0.92F);
            sl.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.6D, center.z, 36, rOut * 0.6D, 0.4D, rOut * 0.6D, 0.16D);
            AABB outer = new AABB(center.x - rOut, center.y - 0.5D, center.z - rOut, center.x + rOut, center.y + 3.8D, center.z + rOut);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, outer, this::isValidCombatTarget)) {
                double h = Math.hypot(p.getX() - center.x, p.getZ() - center.z);
                if (h >= rIn && h <= rOut) {
                    StavesElementBridge.dealElementalDamage(p, this, "ANEMO", 18.0F, 1.0F, false, 0.30F);
                    Vec3 push = new Vec3(p.getX() - center.x, 0.0D, p.getZ() - center.z).normalize().scale(0.85D);
                    BossPhysicsHelper.applyKnockbackImpulse(p, push.x, 0.42D, push.z, true);
                }
            }
        }
        if (stateTick >= 88) {
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    // Attack 8: Twin X-Shear Scissor Snap (4.6s = 92 ticks; double-snip at t=34 & t=60)
    private void tickScissorSnap(ServerLevel sl, LivingEntity target) {
        boolean p2 = isPhase2();
        if (stateTick >= 1 && stateTick <= 19) {
            Vec3 fromTarget = position().subtract(target.position());
            Vec3 horiz = new Vec3(fromTarget.x, 0.0D, fromTarget.z);
            Vec3 dir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : Vec3.directionFromRotation(0.0F, yBodyRot).scale(-1.0D);
            moveTarget = clampArenaPos(target.position().add(dir.scale(5.2D)), 14.0D);
        }
        if (stateTick == 20 || stateTick == 48) {
            moveTarget = null;
            Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
            setTelegraph(new Vec3(getX() + fwd.x * 4.5D, arenaCenter.y, getZ() + fwd.z * 4.5D));
            sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 1.3F, stateTick == 20 ? 1.15F : 1.32F);
            playSfx(sl, telegraphPos.x, telegraphPos.y + 0.5D, telegraphPos.z, "sfx.anemo_cube_shift_chime", SoundEvents.AMETHYST_BLOCK_CHIME, 1.35F, 1.16F);
        }
        if (stateTick == 34 || stateTick == 60) {
            boolean second = (stateTick == 60);
            entityData.set(DATA_TELEGRAPH_ACTIVE, false);
            Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
            Vec3 strikePos = new Vec3(telegraphPos.x, arenaCenter.y, telegraphPos.z);

            sl.playSound(null, strikePos.x, strikePos.y + 1.8D, strikePos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.55F, second ? 1.02F : 1.15F);
            sl.playSound(null, strikePos.x, strikePos.y + 1.8D, strikePos.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.75F, second ? 1.55F : 1.70F);
            playSfx(sl, strikePos.x, strikePos.y + 1.8D, strikePos.z, "sfx.anemo_gale_clap", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.8F, second ? 1.04F : 1.14F);
            sl.sendParticles(ParticleTypes.END_ROD, strikePos.x, strikePos.y + 2.0D, strikePos.z, 34, 2.2D, 1.0D, 2.2D, 0.16D);
            sl.sendParticles(ParticleTypes.CLOUD, strikePos.x, strikePos.y + 1.8D, strikePos.z, 18, 1.8D, 0.6D, 1.8D, 0.12D);

            double hitR = p2 ? 5.2D : 4.6D;
            double coneR = 8.2D;
            double cosHalf = Math.cos(Math.toRadians(57.5D));
            float dmg = p2 ? 29.0F : 24.0F;
            AABB box = getBoundingBox().inflate(coneR + 1.0D, 4.0D, coneR + 1.0D);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, box, this::isValidCombatTarget)) {
                if (p.getY() < arenaCenter.y - 1.0D || p.getY() > arenaCenter.y + 4.8D) continue;
                boolean inCircle = Math.hypot(p.getX() - strikePos.x, p.getZ() - strikePos.z) <= hitR;
                Vec3 to = new Vec3(p.getX() - getX(), 0.0D, p.getZ() - getZ());
                double h = to.length();
                boolean inCone = h <= coneR && (h < 1.2D || (to.x / h) * fwd.x + (to.z / h) * fwd.z >= cosHalf);
                if (inCircle || inCone) {
                    StavesElementBridge.dealElementalDamage(p, this, "ANEMO", dmg, 1.2F, true, 0.32F);
                    Vec3 push = (h > 1.0E-4D ? to.scale(1.0D / h) : fwd).scale(0.95D);
                    BossPhysicsHelper.applyKnockbackImpulse(p, push.x, 0.40D, push.z, true);
                }
            }

            double coreY = (21.0D - Math.sin((stateTick / 20.0D) * 3.0D) * 1.4D) * MODEL_UNIT_TO_BLOCK;
            Vec3 origin = position().add(0.0D, coreY, 0.0D);
            double spd = p2 ? 1.32D : 1.15D;
            float projDmg = p2 ? 13.0F : 11.0F;
            AnemoMissileProjectile.launch(sl, this, origin, fwd.scale(spd), projDmg, AnemoMissileProjectile.KIND_WIND_BLADE);
            if (p2 && second) {
                float sideRad = (float) Math.toRadians(15.0D);
                AnemoMissileProjectile.launch(sl, this, origin, fwd.yRot(sideRad).scale(spd), projDmg * 0.9F, AnemoMissileProjectile.KIND_WIND_BLADE);
                AnemoMissileProjectile.launch(sl, this, origin, fwd.yRot(-sideRad).scale(spd), projDmg * 0.9F, AnemoMissileProjectile.KIND_WIND_BLADE);
            }
        }
        if (stateTick >= 92) {
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    // Attack 9: Cyclone Vortex Drill Dash (4.0s = 80 ticks; charge t=26..44 -> brake nova at t=44)
    private void tickCycloneDrill(ServerLevel sl, LivingEntity target) {
        boolean p2 = isPhase2();
        if (stateTick >= 10 && stateTick <= 20) {
            Vec3 to = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
            drillDir = to.lengthSqr() > 1.0E-4D ? to.normalize() : Vec3.directionFromRotation(0.0F, this.yBodyRot);
            Vec3 endPos = clampArenaPos(position().add(drillDir.scale(15.0D)), 16.0D);
            setTelegraph(endPos);
            if (stateTick == 10 || stateTick == 15) {
                playSfx(sl, getX(), getY() + 1.8D, getZ(), "sfx.anemo_vacuum_pull", SoundEvents.BREEZE_INHALE, 1.55F, stateTick == 10 ? 0.96F : 1.14F);
            }
            if (stateTick == 20) {
                drillHitTargets.clear();
            }
        }
        if (stateTick >= 26 && stateTick <= 44) {
            if (drillDir.lengthSqr() < 1.0E-4D) {
                drillDir = Vec3.directionFromRotation(0.0F, this.yBodyRot);
            }
            double nx = getX() + drillDir.x * 0.88D;
            double nz = getZ() + drillDir.z * 0.88D;
            if (Math.hypot(nx - arenaCenter.x, nz - arenaCenter.z) <= 17.5D) {
                setPos(nx, arenaCenter.y, nz);
            }
            if (stateTick % 4 == 0) {
                playSfx(sl, getX(), getY() + 1.8D, getZ(), "sfx.anemo_tornado_roar", SoundEvents.BREEZE_WHIRL, 1.65F, 1.08F);
            }

            float dashDmg = p2 ? 28.0F : 23.0F;
            Vec3 side = new Vec3(-drillDir.z, 0.0D, drillDir.x);
            AABB sweep = getBoundingBox().inflate(3.4D, 2.5D, 3.4D);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, sweep, this::isValidCombatTarget)) {
                if (drillHitTargets.contains(p.getUUID())) continue;
                if (Math.hypot(p.getX() - getX(), p.getZ() - getZ()) <= 3.4D) {
                    drillHitTargets.add(p.getUUID());
                    StavesElementBridge.dealElementalDamage(p, this, "ANEMO", dashDmg, 1.3F, true, 0.34F);
                    double sign = ((p.getX() - getX()) * side.x + (p.getZ() - getZ()) * side.z) >= 0.0D ? 1.0D : -1.0D;
                    Vec3 fling = drillDir.scale(0.65D).add(side.scale(sign * 0.90D));
                    BossPhysicsHelper.applyKnockbackImpulse(p, fling.x, 0.48D, fling.z, true);
                }
            }
        }
        if (stateTick == 44) {
            entityData.set(DATA_TELEGRAPH_ACTIVE, false);
            double novaR = p2 ? 6.2D : 4.5D;
            playSfx(sl, getX(), getY() + 1.6D, getZ(), "sfx.anemo_crystal_shatter", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.95F, 0.94F);
            sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.25F, 1.05F);
            sl.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, getX(), getY() + 1.6D, getZ(), 4, 1.6D, 0.8D, 1.6D, 0.0D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.6D, getZ(), 40, novaR * 0.55D, 0.9D, novaR * 0.55D, 0.20D);
            float novaDmg = p2 ? 22.0F : 16.0F;
            AABB blast = new AABB(getX() - novaR, arenaCenter.y - 0.8D, getZ() - novaR, getX() + novaR, arenaCenter.y + 4.5D, getZ() + novaR);
            for (LivingEntity p : sl.getEntitiesOfClass(LivingEntity.class, blast, this::isValidCombatTarget)) {
                if (Math.hypot(p.getX() - getX(), p.getZ() - getZ()) <= novaR) {
                    float applied = drillHitTargets.contains(p.getUUID()) ? 12.0F : novaDmg;
                    StavesElementBridge.dealElementalDamage(p, this, "ANEMO", applied, 1.0F, false, 0.30F);
                    Vec3 diff = new Vec3(p.getX() - getX(), 0.0D, p.getZ() - getZ());
                    Vec3 push = (diff.lengthSqr() > 1.0E-4D ? diff.normalize() : drillDir).scale(1.10D);
                    BossPhysicsHelper.applyKnockbackImpulse(p, push.x, 0.45D, push.z, true);
                }
            }
        }
        if (stateTick >= 80) {
            drillHitTargets.clear();
            transitionTo(STATE_VULNERABLE, ANIM_VULNERABLE);
        }
    }

    private boolean isValidCombatTarget(LivingEntity le) {
        if (le == null || !le.isAlive() || le == this || le instanceof AnemoHypostasisEntity
                || DeviceEnergyHelper.isIncapacitatedNonThreat(le)) return false;
        if (le instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return le.distanceToSqr(this) <= 34.0D * 34.0D;
    }

    private LivingEntity findCombatTarget(ServerLevel sl) {
        Player nearestPlayer = sl.getNearestPlayer(getX(), getY(), getZ(), 32.0D,
                e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (nearestPlayer != null) return nearestPlayer;
        if (isValidCombatTarget(getTarget())) return getTarget();
        if (isValidCombatTarget(getLastHurtByMob())) return getLastHurtByMob();
        List<Mob> aggroMobs = sl.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(28.0D),
                m -> isValidCombatTarget(m) && m.getTarget() == this);
        return aggroMobs.isEmpty() ? null : aggroMobs.get(0);
    }

    private void updateBossBar() {
        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        Component base = Component.translatable("entity.velorise_teyvat_bosses.anemo_hypostasis");
        int st = getBossState();
        if (st == STATE_VULNERABLE) {
            bossEvent.setColor(BossEvent.BossBarColor.WHITE);
            bossEvent.setName(base.copy().append(Component.literal(" — Core Exposed")));
        } else if (st == STATE_REVIVAL) {
            bossEvent.setColor(BossEvent.BossBarColor.BLUE);
            bossEvent.setName(base.copy().append(Component.literal(String.format(Locale.ROOT, " — Revival [%d Crystals]", revivalCrystalsRemaining))));
        } else {
            bossEvent.setColor(BossEvent.BossBarColor.GREEN);
            bossEvent.setName(base.copy().append(Component.literal(" — Beth")));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ArenaInit", arenaInit);
        tag.putDouble("AX", arenaCenter.x);
        tag.putDouble("AY", arenaCenter.y);
        tag.putDouble("AZ", arenaCenter.z);
        tag.putFloat("SavedYaw", savedSpawnYaw);
        tag.putBoolean("RevivalUsed", revivalUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("ArenaInit")) {
            arenaInit = true;
            arenaCenter = new Vec3(tag.getDouble("AX"), tag.getDouble("AY"), tag.getDouble("AZ"));
            savedSpawnYaw = tag.getFloat("SavedYaw");
            setPos(arenaCenter.x, arenaCenter.y, arenaCenter.z);
            setYRot(savedSpawnYaw);
            yBodyRot = savedSpawnYaw;
            yHeadRot = savedSpawnYaw;
        }
        entityData.set(DATA_BOSS_STATE, STATE_DORMANT);
        entityData.set(DATA_ANIM_ID, ANIM_DORMANT);
        revivalUsed = false;
        vulnerableWakeHp = -1.0F;
        bossEvent.setVisible(false);
        setHealth(getMaxHealth());
        setDeltaMovement(Vec3.ZERO);
        returnHelper.reset();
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
    protected int decreaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(8.5D);
    }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public void push(Entity entity) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void doPush(Entity entity) {}

    private void playSfx(ServerLevel sl, double x, double y, double z, String key, SoundEvent fallback, float vol, float pitch) {
        sl.playSound(null, x, y, z, TeyvatBossesSounds.getOr(key, fallback), SoundSource.HOSTILE, vol, TeyvatBossesSounds.varyPitch(sl, pitch));
    }

    @Override
    public boolean displayFireAnimation() {
        // Hide oversized vanilla fire overlay on large boss bodies while preserving internal burning & Pyro states.
        return false;
    }
}
