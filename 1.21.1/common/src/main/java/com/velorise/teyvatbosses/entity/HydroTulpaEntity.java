package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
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

import java.util.List;
import java.util.UUID;

/**
 * Boss #9: Hydro Tulpa — Fontaine Underwater Cavern World Boss.
 * Drives all 9 synchronized clips in {@code animations/hydro_tulpa.bbmodel}:
 *   idle (2.6s), intro (3.0s), fist_strike (4.0s), spear_toss (5.0s),
 *   hammer_whirl (8.0s), sword_combo (5.0s), triple_lancestrike (9.0s),
 *   absorb_half_tulpa (5.5s), defeated (3.0s).
 *
 * <p>Enhanced Phase Mechanic (1:1 Genshin parity):
 * Periodically summons {@link HalfTulpaEntity} minions. When Hydro Tulpa casts
 * {@code absorb_half_tulpa} and succeeds, it grows to {@code 1.35x} scale, switches
 * to Empowered BossBar &amp; boosted damage/AoE on its next Spear/Hammer/Sword skill,
 * and smoothly shrinks back to {@code 1.00x} right after that Enhanced skill completes.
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

    private final ServerBossEvent bossEvent;
    private final BossDamageCap damageCap = new BossDamageCap();
    private Vec3 arenaHome = null;
    private int attackCooldown = 34;
    private int summonHalfCooldown = 220;
    private int lastAttackState = -1;
    private int comboCycle = 0;
    private int deathTicks = 0;
    private boolean blossomSpawned = false;
    private boolean enhancedConsumedThisAttack = false;
    @Nullable
    private UUID absorbingHalfUuid = null;
    @Nullable
    private DamageSource lastDeathCause = null;

    public HydroTulpaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANIM_STATE, STATE_DORMANT);
        builder.define(DATA_STATE_TICKS, 0);
        builder.define(DATA_ENHANCED, false);
        builder.define(DATA_HAS_TARGET, false);
        builder.define(DATA_TELE_X, 0.0F);
        builder.define(DATA_TELE_Y, 0.0F);
        builder.define(DATA_TELE_Z, 0.0F);
    }

    public int getAnimState() { return entityData.get(DATA_ANIM_STATE); }
    public int getStateTicks() { return entityData.get(DATA_STATE_TICKS); }
    public boolean isEnhanced() { return entityData.get(DATA_ENHANCED); }
    public boolean hasCombatTarget() { return entityData.get(DATA_HAS_TARGET); }
    public Vec3 getSyncedTelegraphPos() { return new Vec3(entityData.get(DATA_TELE_X), entityData.get(DATA_TELE_Y), entityData.get(DATA_TELE_Z)); }

    private void lockTelegraph(Vec3 pos) {
        entityData.set(DATA_TELE_X, (float) pos.x);
        entityData.set(DATA_TELE_Y, (float) pos.y);
        entityData.set(DATA_TELE_Z, (float) pos.z);
    }

    private void setAnimState(int state) {
        entityData.set(DATA_ANIM_STATE, state);
        entityData.set(DATA_STATE_TICKS, 0);
    }

    private void setEnhanced(boolean enhanced) {
        entityData.set(DATA_ENHANCED, enhanced);
        bossEvent.setColor(enhanced ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.BLUE);
    }

    public String getActiveAnimationClip() {
        return switch (getAnimState()) {
            case STATE_INTRO              -> "intro";
            case STATE_FIST_STRIKE        -> "fist_strike";
            case STATE_SPEAR_TOSS         -> "spear_toss";
            case STATE_HAMMER_WHIRL       -> "hammer_whirl";
            case STATE_SWORD_COMBO        -> "sword_combo";
            case STATE_TRIPLE_LANCESTRIKE -> "triple_lancestrike";
            case STATE_ABSORB_HALF_TULPA  -> "absorb_half_tulpa";
            case STATE_DEFEATED           -> "defeated";
            default                       -> "idle";
        };
    }

    @Override protected int decreaseAirSupply(int currentAir) { return currentAir; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean removeWhenFarAway(double distSq) { return false; }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getAnimState() == STATE_DEFEATED) return false;
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)) return false;
        if (getAnimState() == STATE_DORMANT) {
            if (!level().isClientSide()) {
                setAnimState(STATE_INTRO);
                bossEvent.setVisible(true);
            }
            return false;
        }
        float capped = damageCap.apply(this, source, amount, false);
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
            if (tickCount % 3 == 0 && getAnimState() != STATE_DEFEATED) {
                double spread = isEnhanced() ? 1.8D : 1.3D;
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * spread,
                        getY() + 0.35D,
                        getZ() + (random.nextDouble() - 0.5D) * spread,
                        0.0D, 0.05D, 0.0D);
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        if (arenaHome == null) {
            arenaHome = position();
        }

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
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.8F, 0.65F);
            }
            if (deathTicks >= 60) {
                finishDeath(sl);
            }
            return;
        }

        bossEvent.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        Player target = findNearestTarget();
        entityData.set(DATA_HAS_TARGET, target != null);

        // Dormant state waiting for challenger
        if (st == STATE_DORMANT) {
            setDeltaMovement(Vec3.ZERO);
            bossEvent.setVisible(false);
            if (target != null && distanceTo(target) <= WAKE_RANGE) {
                setAnimState(STATE_INTRO);
                bossEvent.setVisible(true);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.6F, 0.78F);
            }
            return;
        }

        bossEvent.setVisible(target != null);

        // Intro (3.0s = 60 ticks)
        if (st == STATE_INTRO) {
            setDeltaMovement(Vec3.ZERO);
            if (target != null) facePos(target.position(), 10.0F);
            if (ticks == 18 || ticks == 36) {
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.5D, getZ(), 32, 1.6D, 1.2D, 1.6D, 0.2D);
            }
            if (ticks >= 60) {
                attackCooldown = 28;
                setAnimState(STATE_IDLE);
            }
            return;
        }

        // Arena leash check
        if (arenaHome != null && position().distanceTo(arenaHome) > ARENA_LEASH_RADIUS) {
            Vec3 back = arenaHome.subtract(position());
            Vec3 step = new Vec3(back.x, 0.0D, back.z).normalize().scale(0.32D);
            setDeltaMovement(step.x, getDeltaMovement().y, step.z);
            if (target == null && getHealth() < getMaxHealth()) {
                heal(1.5F);
            }
        }

        // Periodic Half-Tulpa summoning during combat
        if (target != null && st == STATE_IDLE) {
            if (--summonHalfCooldown <= 0) {
                summonHalfCooldown = 320;
                List<HalfTulpaEntity> existing = getNearbyHalfTulpas(sl);
                if (existing.size() < 2) {
                    spawnHalfTulpa(sl, target);
                }
            }
        }

        // Dispatch active combat states
        switch (st) {
            case STATE_FIST_STRIKE -> tickFistStrike(sl, target, ticks);
            case STATE_SPEAR_TOSS -> tickSpearToss(sl, target, ticks);
            case STATE_HAMMER_WHIRL -> tickHammerWhirl(sl, target, ticks);
            case STATE_SWORD_COMBO -> tickSwordCombo(sl, target, ticks);
            case STATE_TRIPLE_LANCESTRIKE -> tickTripleLancestrike(sl, target, ticks);
            case STATE_ABSORB_HALF_TULPA -> tickAbsorbHalfTulpa(sl, ticks);
            default -> tickIdleAndChooseAttack(sl, target);
        }
    }

    private void tickIdleAndChooseAttack(ServerLevel sl, @Nullable Player target) {
        if (attackCooldown > 0) attackCooldown--;
        if (target == null) {
            setDeltaMovement(getDeltaMovement().multiply(0.7D, 1.0D, 0.7D));
            return;
        }
        facePos(target.position(), 8.0F);
        double dist = distanceTo(target);
        if (dist > 5.8D) {
            Vec3 to = target.position().subtract(position());
            Vec3 horiz = new Vec3(to.x, 0.0D, to.z).normalize().scale(0.20D);
            setDeltaMovement(horiz.x, getDeltaMovement().y, horiz.z);
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.75D, 1.0D, 0.75D));
        }

        if (attackCooldown > 0) return;

        // If not already Enhanced and a Half-Tulpa is alive, prioritize Absorb Half-Tulpa!
        if (!isEnhanced()) {
            List<HalfTulpaEntity> halves = getNearbyHalfTulpas(sl);
            if (!halves.isEmpty() && random.nextFloat() < 0.55F) {
                HalfTulpaEntity chosen = halves.get(0);
                absorbingHalfUuid = chosen.getUUID();
                chosen.beginAbsorbedBy(this);
                setAnimState(STATE_ABSORB_HALF_TULPA);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.85F);
                return;
            }
        }

        // If Enhanced, execute one of the 3 Enhanced weapon moves (Spear / Hammer / Sword)!
        enhancedConsumedThisAttack = false;
        int next;
        if (isEnhanced()) {
            if (dist > 10.5D) {
                next = STATE_SPEAR_TOSS;
            } else {
                int[] enhPool = {STATE_HAMMER_WHIRL, STATE_SWORD_COMBO, STATE_SPEAR_TOSS};
                next = enhPool[comboCycle++ % enhPool.length];
            }
        } else {
            if (dist > 11.5D) {
                next = (comboCycle++ % 2 == 0) ? STATE_SPEAR_TOSS : STATE_TRIPLE_LANCESTRIKE;
            } else {
                int[] pool = {STATE_FIST_STRIKE, STATE_SWORD_COMBO, STATE_HAMMER_WHIRL, STATE_SPEAR_TOSS, STATE_TRIPLE_LANCESTRIKE};
                next = pool[comboCycle++ % pool.length];
                if (next == lastAttackState) {
                    next = pool[(comboCycle++) % pool.length];
                }
            }
        }
        lastAttackState = next;
        lockTelegraph(target.position());
        setAnimState(next);
    }

    // Animation #2: fist_strike (4.0s = 80 ticks, impact at tick 37 = 1.83s)
    private void tickFistStrike(ServerLevel sl, @Nullable Player target, int ticks) {
        setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
        if (ticks < 30 && target != null) {
            facePos(target.position(), 10.0F);
            lockTelegraph(position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(3.6D)));
        }
        if (ticks == 37) {
            Vec3 hitPos = position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(3.6D));
            dealHydroAoe(sl, hitPos, 4.6D, 15.0F, 0.75D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 0.5D, hitPos.z, 55, 2.0D, 0.9D, 2.0D, 0.28D);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.6F, 0.75F);
        }
        if (ticks >= 80) {
            attackCooldown = 30;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #3: spear_toss (5.0s = 100 ticks, release projectile at tick 58 = 2.90s)
    private void tickSpearToss(ServerLevel sl, @Nullable Player target, int ticks) {
        setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
        if (ticks < 55 && target != null) {
            facePos(target.position(), 10.0F);
            lockTelegraph(target.position());
        }
        if (ticks == 58) {
            boolean enh = isEnhanced();
            HydroSpearProjectileEntity spear = new HydroSpearProjectileEntity(TeyvatBossesEntities.hydroSpear(), sl, this, enh);
            Vec3 origin = position().add(0.0D, enh ? 3.8D : 2.9D, 0.0D);
            Vec3 aimPos = (target != null) ? target.getEyePosition().subtract(0.0D, 0.4D, 0.0D) : getSyncedTelegraphPos();
            Vec3 dir = aimPos.subtract(origin).normalize();
            spear.setPos(origin.x, origin.y, origin.z);
            spear.setDeltaMovement(dir.scale(enh ? 1.45D : 1.25D));
            sl.addFreshEntity(spear);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.5F, enh ? 0.75F : 0.95F);
            if (enh) enhancedConsumedThisAttack = true;
        }
        // Shrink back to 1.0x smoothly after the Enhanced spear lands!
        if (ticks == 74 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 100) {
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 34;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #4: hammer_whirl (8.0s = 160 ticks, Hit 1 t=43, Hit 2 t=65, Hit 3 Slam t=97)
    private void tickHammerWhirl(ServerLevel sl, @Nullable Player target, int ticks) {
        boolean enh = isEnhanced();
        if (ticks >= 32 && ticks <= 78 && target != null) {
            Vec3 to = target.position().subtract(position());
            Vec3 step = new Vec3(to.x, 0.0D, to.z).normalize().scale(0.18D);
            setDeltaMovement(step.x, getDeltaMovement().y, step.z);
            facePos(target.position(), 8.0F);
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
            if (ticks < 90 && target != null) facePos(target.position(), 8.0F);
        }
        if (ticks == 43 || ticks == 65) {
            double rad = enh ? 6.5D : 5.2D;
            dealHydroAoe(sl, position(), rad, enh ? 19.0F : 14.0F, 0.65D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.0D, getZ(), 60, rad * 0.5D, 0.8D, rad * 0.5D, 0.25D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.5F, 0.82F);
        } else if (ticks == 97) {
            Vec3 slamPos = position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(enh ? 4.4D : 3.5D));
            double rad = enh ? 6.8D : 5.2D;
            dealHydroAoe(sl, slamPos, rad, enh ? 24.0F : 17.0F, 1.0D);
            sl.sendParticles(ParticleTypes.SPLASH, slamPos.x, slamPos.y + 0.6D, slamPos.z, 85, rad * 0.5D, 1.2D, rad * 0.5D, 0.32D);
            sl.playSound(null, slamPos.x, slamPos.y, slamPos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4F, 0.82F);
            if (enh) enhancedConsumedThisAttack = true;
        }
        if (ticks == 132 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 160) {
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 40;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #5: sword_combo (5.0s = 100 ticks, Hit 1 rising slash t=35, Hit 2 L->R sweep t=61)
    private void tickSwordCombo(ServerLevel sl, @Nullable Player target, int ticks) {
        boolean enh = isEnhanced();
        setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
        if ((ticks < 30 || (ticks >= 44 && ticks < 56)) && target != null) {
            facePos(target.position(), 11.0F);
        }
        if (ticks == 35) {
            Vec3 hitPos = position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(enh ? 4.4D : 3.5D));
            dealHydroAoe(sl, hitPos, enh ? 5.2D : 4.2D, enh ? 20.0F : 14.5F, 0.7D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 1.2D, hitPos.z, 60, 1.8D, 1.6D, 1.8D, 0.28D);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.72F);
        } else if (ticks == 61) {
            Vec3 hitPos = position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(enh ? 4.2D : 3.2D));
            double rad = enh ? 6.4D : 5.0D;
            dealHydroAoe(sl, hitPos, rad, enh ? 23.0F : 16.5F, 0.9D);
            sl.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 0.8D, hitPos.z, 75, rad * 0.5D, 0.8D, rad * 0.5D, 0.30D);
            sl.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.6F, 0.75F);
            if (enh) enhancedConsumedThisAttack = true;
        }
        if (ticks == 84 && enhancedConsumedThisAttack) {
            setEnhanced(false);
        }
        if (ticks >= 100) {
            if (enhancedConsumedThisAttack) setEnhanced(false);
            attackCooldown = 34;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #6: triple_lancestrike (9.0s = 180 ticks, spawns 3 sky lances at t=51, detonates on slam at t=113!)
    private void tickTripleLancestrike(ServerLevel sl, @Nullable Player target, int ticks) {
        setDeltaMovement(getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
        if (ticks < 50 && target != null) {
            facePos(target.position(), 8.0F);
        }
        if (ticks == 51) {
            Vec3 center = (target != null) ? target.position() : position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(6.0D));
            for (int i = 0; i < 3; i++) {
                double ang = (Math.PI * 2.0D * i / 3.0D) + random.nextDouble() * 0.35D;
                double dist = (i == 0) ? 1.5D : 6.2D;
                Vec3 pos = new Vec3(center.x + Math.cos(ang) * dist, getY(), center.z + Math.sin(ang) * dist);
                HydroSkyLanceEntity lance = new HydroSkyLanceEntity(TeyvatBossesEntities.hydroSkyLance(), sl);
                lance.setPos(pos.x, pos.y, pos.z);
                lance.setOwner(this);
                sl.addFreshEntity(lance);
            }
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.72F);
        }
        if (ticks == 113) {
            dealHydroAoe(sl, position(), 5.5D, 20.0F, 0.95D);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.8D, getZ(), 90, 3.0D, 1.4D, 3.0D, 0.35D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.5F, 0.78F);
        }
        if (ticks >= 180) {
            attackCooldown = 44;
            setAnimState(STATE_IDLE);
        }
    }

    // Animation #7: absorb_half_tulpa (5.5s = 110 ticks; absorbs at tick 54 -> heals & enters Enhanced 1.35x!)
    private void tickAbsorbHalfTulpa(ServerLevel sl, int ticks) {
        setDeltaMovement(Vec3.ZERO);
        if (ticks % 4 == 0 && ticks < 54) {
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 0.7D, getZ(), 10, 2.2D, 0.5D, 2.2D, 0.08D);
        }
        if (ticks == 54) {
            boolean absorbed = false;
            if (absorbingHalfUuid != null && sl.getEntity(absorbingHalfUuid) instanceof HalfTulpaEntity half && half.isAlive()) {
                half.discard();
                absorbed = true;
            }
            absorbingHalfUuid = null;
            if (absorbed) {
                heal(getMaxHealth() * 0.08F);
                setEnhanced(true);
                sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.8D, getZ(), 75, 2.2D, 1.8D, 2.2D, 0.32D);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.HOSTILE, 1.6F, 0.72F);
            } else {
                // Player defeated the Half-Tulpa in time — absorb interrupted!
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.4F, 0.85F);
                attackCooldown = 36;
                setAnimState(STATE_IDLE);
                return;
            }
        }
        if (ticks >= 110) {
            attackCooldown = 18;
            setAnimState(STATE_IDLE);
        }
    }

    private void spawnHalfTulpa(ServerLevel sl, Player target) {
        double ang = random.nextDouble() * Math.PI * 2.0D;
        double dist = 7.0D + random.nextDouble() * 4.0D;
        Vec3 pos = new Vec3(getX() + Math.cos(ang) * dist, getY(), getZ() + Math.sin(ang) * dist);
        HalfTulpaEntity half = TeyvatBossesEntities.halfTulpa().create(sl);
        if (half != null) {
            half.moveTo(pos.x, pos.y, pos.z, yBodyRot, 0.0F);
            half.setParentBoss(this);
            sl.addFreshEntity(half);
            sl.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y + 0.6D, pos.z, 28, 0.8D, 0.6D, 0.8D, 0.16D);
            sl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_SPLASH, SoundSource.HOSTILE, 1.1F, 1.1F);
        }
    }

    private List<HalfTulpaEntity> getNearbyHalfTulpas(ServerLevel sl) {
        AABB box = getBoundingBox().inflate(32.0D);
        return sl.getEntitiesOfClass(HalfTulpaEntity.class, box, LivingEntity::isAlive);
    }

    private void dealHydroAoe(ServerLevel sl, Vec3 center, double radius, float baseDmg, double knockback) {
        float dmg = TeyvatBossesConfig.scaleDamage(BOSS_ID, baseDmg);
        AABB box = new AABB(center.x - radius, center.y - 2.0D, center.z - radius, center.x + radius, center.y + 4.5D, center.z + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == this || living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.position().distanceToSqr(center) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, this, "HYDRO", dmg, 1.0F, false, 0.32F);
                Vec3 push = living.position().subtract(center);
                Vec3 horiz = new Vec3(push.x, 0.0D, push.z);
                if (horiz.lengthSqr() > 1.0E-4D) {
                    horiz = horiz.normalize().scale(knockback);
                    living.push(horiz.x, 0.38D, horiz.z);
                }
            }
        }
    }

    private void finishDeath(ServerLevel sl) {
        // Clean up any lingering Half-Tulpas
        for (HalfTulpaEntity half : getNearbyHalfTulpas(sl)) {
            half.discard();
        }
        if (!blossomSpawned) {
            blossomSpawned = true;
            Vec3 dropPos = (arenaHome != null) ? arenaHome : position();
            TrounceBlossomEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_HYDRO_TULPA, dropPos.add(0.0D, 0.4D, 0.0D), yBodyRot);
            BossRespawnAnchorEntity.spawn(sl, BossRespawnAnchorEntity.BOSS_HYDRO_TULPA, dropPos, yBodyRot, BossRespawnAnchorEntity.DEFAULT_RESPAWN_TICKS);
        }
        bossEvent.removeAllPlayers();
        super.die(lastDeathCause != null ? lastDeathCause : damageSources().generic());
        discard();
    }

    @Nullable
    private Player findNearestTarget() {
        Player best = null;
        double bestDist = AGGRO_RANGE * AGGRO_RANGE;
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
}
