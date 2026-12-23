package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.item.RuinMechPartItem;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Pilotable Ruin Mech assembled outdoors from 5 Ruin Guard salvage parts:
 * Core, Left Arm, Right Arm, Left Leg, Right Leg.
 *
 * <p>Upgraded features:
 * <ul>
 *   <li><b>10-Block Redstone Battery:</b> Holds up to 10 Redstone Blocks (1000 Energy, 100 per block)
 *       loaded through the animated rear reactor hatch ({@code ANIM_RECHARGE_BACK}).</li>
 *   <li><b>Full Ruin Guard Boss Moveset (6 Skills):</b> Double Clap, 3-Hit Heavy Combo, Stomp Shockwave,
 *       Steerable Cyclone Whirlwind Spin, Leap Slam, and 6-Missile Homing Barrage.</li>
 *   <li><b>Authentic 48-Tick Heavy Stride Rhythm:</b> Synced footstep sounds, dust clouds, and camera thump
 *       matching {@code walk_combat} (24 ticks per step).</li>
 *   <li><b>Zero Action-Bar Text Spam:</b> All telemetry (HP, Armor, 10-cell Battery, Skill Cooldowns) is
 *       displayed by the client pixel-art Cockpit Visor HUD.</li>
 * </ul>
 */
public class RuinMechEntity extends Mob implements PlayerRideableJumping {

    public static final int PART_CORE      = 1;
    public static final int PART_LEFT_ARM  = 1 << 1;
    public static final int PART_RIGHT_ARM = 1 << 2;
    public static final int PART_LEFT_LEG  = 1 << 3;
    public static final int PART_RIGHT_LEG = 1 << 4;
    public static final int FULL_PARTS     = PART_CORE | PART_LEFT_ARM | PART_RIGHT_ARM | PART_LEFT_LEG | PART_RIGHT_LEG;

    // Animation IDs
    public static final int ANIM_DORMANT         = 0;
    public static final int ANIM_AWAKEN          = 1;
    public static final int ANIM_IDLE            = 2;
    public static final int ANIM_WALK            = 3;
    public static final int ANIM_DOUBLE_CLAP     = 4;
    public static final int ANIM_STOMP           = 5;
    public static final int ANIM_LEAP_SLAM       = 6;
    public static final int ANIM_MISSILE_SALVO   = 7;
    public static final int ANIM_ENTER_COCKPIT   = 8;
    public static final int ANIM_RECHARGE_BACK   = 9;
    public static final int ANIM_MELEE_3HIT      = 10;
    public static final int ANIM_CYCLONE_WINDUP  = 11;
    public static final int ANIM_CYCLONE_ACTIVE  = 12;
    public static final int ANIM_CYCLONE_RECOVER = 13;
    public static final int ANIM_BOOST_LEAP      = 14;
    public static final int ANIM_SUPER_LEAP      = 15;
    public static final int ANIM_TWO_HAND_SLAM   = 16;

    // 6 Combat Skills + Lock-On + Space Mobility Leap (used by C2S RuinMechSkillPayload & HUD)
    public static final int SKILL_DOUBLE_CLAP = 1;
    public static final int SKILL_MELEE_3HIT  = 2;
    public static final int SKILL_STOMP       = 3;
    public static final int SKILL_CYCLONE     = 4;
    public static final int SKILL_LEAP_SLAM   = 5;
    public static final int SKILL_MISSILES    = 6;
    public static final int SKILL_TOGGLE_LOCK = 7;
    public static final int SKILL_BOOST_LEAP  = 8;
    public static final int SKILL_SUPER_LEAP    = 9;
    public static final int SKILL_TWO_HAND_SLAM = 10;

    // 10 Redstone Blocks max (100 energy per block = 1000 max energy)
    public static final int   MAX_REDSTONE_CELLS = 9;
    public static final float ENERGY_PER_BLOCK   = 100.0F;
    public static final float MAX_ENERGY         = MAX_REDSTONE_CELLS * ENERGY_PER_BLOCK;
    public static final float MAX_ARMOR          = 100.0F;
    public static final int   MAX_MISSILE_AMMO   = 6;
    public static final float ENERGY_PER_MISSILE = 4.0F;
    private static final int  PASSIVE_MISSILE_REGEN_TICKS = 180;

    private static final EntityDataAccessor<Integer> DATA_PARTS_MASK =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_ID =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_EPOCH =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ENERGY =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ARMOR =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COOLDOWN =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LOCKED_TARGET_ID =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HARD_LOCKED =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_LEAP_SX =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LEAP_SY =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LEAP_SZ =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LEAP_TX =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LEAP_TY =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LEAP_TZ =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_MISSILE_AMMO =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CAPACITY_LEVEL =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CONSERVATION_LEVEL =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ETERNAL_BATTERY =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.BOOLEAN);
    public static final byte RECHARGE_REDSTONE  = 0;
    public static final byte RECHARGE_CONDENSED = 1;
    public static final byte RECHARGE_ETERNAL   = 2;

    private static final EntityDataAccessor<Byte> DATA_RECHARGE_KIND =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_DISABLED =
            SynchedEntityData.defineId(RuinMechEntity.class, EntityDataSerializers.BOOLEAN);
    private float pendingRechargeAmount = ENERGY_PER_BLOCK;

    private int serverAnimTick = 0;
    private int clientAnimTick = 0;
    private int lastSyncedAnimId = -1;
    private int lastSyncedEpoch = -1;
    private int actionCooldown = 0;
    private boolean lastPilotSwinging = false;
    private Vec3 leapStart = Vec3.ZERO;
    private Vec3 leapTarget = Vec3.ZERO;
    private double prevServerX = 0.0D;
    private double prevServerZ = 0.0D;
    private float prevServerYaw = 0.0F;
    private int walkGraceTicks = 0;
    private float serverWalkAnimSec = 0.0F;
    private int lastServerLiftHalf = -1;
    private int lastServerStepHalf = -1;
    private int salvoShotsRemaining = 0;
    private int missileRegenTimer = 0;
    private int pendingPartClankTicks = 0;
    private boolean pendingPartComplete = false;
    private int cycloneHitCounter = 0;
    private double smoothCoreSide = 0.0D;
    private double smoothCoreY = 0.0D;
    private double smoothCoreFwd = 0.0D;
    private float walkMomentum = 0.0F;

    public RuinMechEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 360.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public float maxUpStep() {
        return 2.0F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PARTS_MASK, FULL_PARTS);
        this.entityData.define(DATA_ANIM_ID, ANIM_DORMANT);
        this.entityData.define(DATA_ANIM_EPOCH, 0);
        this.entityData.define(DATA_ENERGY, 0.0F);
        this.entityData.define(DATA_ARMOR, MAX_ARMOR);
        this.entityData.define(DATA_COOLDOWN, 0);
        this.entityData.define(DATA_LOCKED_TARGET_ID, -1);
        this.entityData.define(DATA_HARD_LOCKED, false);
        this.entityData.define(DATA_LEAP_SX, 0.0F);
        this.entityData.define(DATA_LEAP_SY, 0.0F);
        this.entityData.define(DATA_LEAP_SZ, 0.0F);
        this.entityData.define(DATA_LEAP_TX, 0.0F);
        this.entityData.define(DATA_LEAP_TY, 0.0F);
        this.entityData.define(DATA_LEAP_TZ, 0.0F);
        this.entityData.define(DATA_MISSILE_AMMO, MAX_MISSILE_AMMO);
        this.entityData.define(DATA_CAPACITY_LEVEL, 0);
        this.entityData.define(DATA_CONSERVATION_LEVEL, 0);
        this.entityData.define(DATA_ETERNAL_BATTERY, false);
        this.entityData.define(DATA_RECHARGE_KIND, RECHARGE_REDSTONE);
        this.entityData.define(DATA_DISABLED, false);
    }

    public void initAssemblyChassis() {
        entityData.set(DATA_PARTS_MASK, PART_CORE);
        entityData.set(DATA_ENERGY, 0.0F);
        entityData.set(DATA_MISSILE_AMMO, 0);
        entityData.set(DATA_ARMOR, MAX_ARMOR);
        playAnim(ANIM_DORMANT);
        updateAssemblyLabel();
    }

    public boolean isDisabled() { return entityData.get(DATA_DISABLED); }
    public void setDisabled(boolean disabled) { entityData.set(DATA_DISABLED, disabled); }

    public void restoreHullHealth(float savedHp) {
        float clamped = Mth.clamp(savedHp, 1.0F, getMaxHealth());
        setHealth(clamped);
        if (clamped < getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
            setDisabled(true);
        }
    }

    private void enterDisabledState(ServerLevel sl) {
        setHealth(1.0F);
        setDisabled(true);
        DeviceEnergyHelper.clearAggroTargeting(sl, this, 64.0D);
        for (Entity p : List.copyOf(getPassengers())) {
            p.setInvisible(false);
            p.stopRiding();
            if (p instanceof Player pl) {
                pl.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.disabled_mech")
                        .withStyle(ChatFormatting.RED), true);
            }
        }
        playAnim(ANIM_DORMANT);
        sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.ANVIL_BREAK, SoundSource.PLAYERS, 1.25F, 0.72F);
        sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.65F);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.9D, getZ(), 24, 0.9D, 0.9D, 0.9D, 0.05D);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0D, getZ(), 22, 0.8D, 0.9D, 0.8D, 0.14D);
    }

    public int getPartsMask() { return entityData.get(DATA_PARTS_MASK); }
    public boolean isFullyAssembled() { return (getPartsMask() & FULL_PARTS) == FULL_PARTS; }
    public boolean hasPart(int bit) { return (getPartsMask() & bit) != 0; }
    public int getAnimId() { return entityData.get(DATA_ANIM_ID); }
    public int getAnimEpoch() { return entityData.get(DATA_ANIM_EPOCH); }
    public int getAnimTick() { return level().isClientSide() ? clientAnimTick : serverAnimTick; }
    public float getEnergy() { return entityData.get(DATA_ENERGY); }
    public float getArmorIntegrity() { return entityData.get(DATA_ARMOR); }
    public int getActionCooldown() { return entityData.get(DATA_COOLDOWN); }
    public int getLockedTargetId() { return entityData.get(DATA_LOCKED_TARGET_ID); }
    public boolean isHardLocked() { return entityData.get(DATA_HARD_LOCKED); }
    public int getMissileAmmo() { return entityData.get(DATA_MISSILE_AMMO); }
    public int getCapacityLevel() { return entityData.get(DATA_CAPACITY_LEVEL); }
    public int getConservationLevel() { return entityData.get(DATA_CONSERVATION_LEVEL); }
    public boolean hasEternalBattery() { return entityData.get(DATA_ETERNAL_BATTERY); }
    public byte getRechargeKind() { return entityData.get(DATA_RECHARGE_KIND); }
    public boolean isRechargingCondensed() { return entityData.get(DATA_RECHARGE_KIND) == RECHARGE_CONDENSED; }
    public boolean isRechargingEternal() { return entityData.get(DATA_RECHARGE_KIND) == RECHARGE_ETERNAL; }
    public float getMaxEnergy() { return DeviceEnergyHelper.maxEnergyForLevel(getCapacityLevel()); }
    public int getMaxRedstoneCells() { return Math.max(9, Math.round(getMaxEnergy() / ENERGY_PER_BLOCK)); }

    public void setCoreEnchants(int capacityLevel, int conservationLevel) {
        entityData.set(DATA_CAPACITY_LEVEL, Mth.clamp(capacityLevel, 0, 5));
        entityData.set(DATA_CONSERVATION_LEVEL, Mth.clamp(conservationLevel, 0, 5));
    }

    public String getBaseClipName() {
        return switch (getAnimId()) {
            case ANIM_DORMANT, ANIM_RECHARGE_BACK -> "dormant_kneeling";
            case ANIM_AWAKEN -> "awaken_bootup";
            case ANIM_WALK -> "walk_combat";
            case ANIM_DOUBLE_CLAP -> "double_clap";
            case ANIM_MELEE_3HIT -> "melee_combo_3hit";
            case ANIM_STOMP -> "stomp_shockwave";
            case ANIM_CYCLONE_WINDUP -> "cyclone_spin_windup";
            case ANIM_CYCLONE_ACTIVE -> "cyclone_spin_active";
            case ANIM_CYCLONE_RECOVER -> "cyclone_spin_recovery";
            case ANIM_LEAP_SLAM -> "leap_slam";
            case ANIM_BOOST_LEAP, ANIM_SUPER_LEAP -> "mobility_leap";
            case ANIM_MISSILE_SALVO -> "missile_barrage";
            case ANIM_TWO_HAND_SLAM -> "two_hand_ground_slam";
            default -> "idle_combat";
        };
    }

    private void playAnim(int animId) {
        entityData.set(DATA_ANIM_ID, animId);
        entityData.set(DATA_ANIM_EPOCH, entityData.get(DATA_ANIM_EPOCH) + 1);
        serverAnimTick = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (level().isClientSide() && DATA_ANIM_EPOCH.equals(key)) {
            lastSyncedAnimId = getAnimId();
            lastSyncedEpoch = getAnimEpoch();
            clientAnimTick = 0;
        }
    }

    @Override protected void registerGoals() {}
    @Override public boolean removeWhenFarAway(double dist) { return false; }
    @Override public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}
    @Override protected void doPush(Entity entity) {}
    @Override public void push(double x, double y, double z) {}
    @Override public void knockback(double strength, double x, double z) {}

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && !isVehicle() && source.getEntity() instanceof Player p
                && p.isSecondaryUseActive() && p.getMainHandItem().getItem() instanceof PickaxeItem
                && level() instanceof ServerLevel sl) {
            dismantleAndDropParts(sl);
            return true;
        }
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) {
            return false;
        }
        if (source.getEntity() != null && this.hasPassenger(source.getEntity())) {
            return false;
        }
        if (isDisabled() && !level().isClientSide() && source.getEntity() instanceof Mob attacker && attacker.getTarget() == this) {
            attacker.setTarget(null);
        }
        if (isDisabled() && TeyvatBossesConfig.get().enableDeviceKeepOneHp && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        float armor = getArmorIntegrity();
        boolean bypassArmor = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.BYPASSES_ARMOR);
        if (armor > 0.0F && !bypassArmor) {
            // Heavy ancient alloy plating deflects bare-hand / weak spam hits (< 4.5 raw dmg) with 0 armor & HP loss
            if (amount < 4.5F) {
                if (!level().isClientSide() && level() instanceof ServerLevel sl) {
                    sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.45F, 1.65F);
                    sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 2.0D, getZ(), 4, 0.55D, 0.55D, 0.55D, 0.08D);
                }
                return false;
            }
            float absorbed = amount * 0.55F;
            amount -= absorbed;
            float armorWear = Math.max(0.25F, (absorbed - 1.5F) * 0.22F);
            entityData.set(DATA_ARMOR, Math.max(0.0F, armor - armorWear));
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource cause) {
        boolean bypass = cause.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!bypass && TeyvatBossesConfig.get().enableDeviceKeepOneHp) {
            if (!level().isClientSide() && level() instanceof ServerLevel sl) {
                enterDisabledState(sl);
            } else {
                setHealth(1.0F);
            }
            return;
        }
        for (Entity p : List.copyOf(getPassengers())) {
            p.setInvisible(false);
            p.stopRiding();
        }
        if (!level().isClientSide() && level() instanceof ServerLevel sl) {
            List<ItemStack> welded = new ArrayList<>(5);
            if (hasPart(PART_CORE) && TeyvatBossesItems.mechCore() != null) {
                ItemStack coreStack = new ItemStack(TeyvatBossesItems.mechCore());
                DeviceEnergyHelper.applyCoreEnchants(sl, coreStack, getCapacityLevel(), getConservationLevel());
                if (bypass) {
                    DeviceEnergyHelper.saveHullHealth(coreStack, Math.max(1.0F, getHealth()), getMaxHealth());
                }
                welded.add(coreStack);
            }
            if (hasPart(PART_LEFT_ARM) && TeyvatBossesItems.mechLeftArm() != null) welded.add(new ItemStack(TeyvatBossesItems.mechLeftArm()));
            if (hasPart(PART_RIGHT_ARM) && TeyvatBossesItems.mechRightArm() != null) welded.add(new ItemStack(TeyvatBossesItems.mechRightArm()));
            if (hasPart(PART_LEFT_LEG) && TeyvatBossesItems.mechLeftLeg() != null) welded.add(new ItemStack(TeyvatBossesItems.mechLeftLeg()));
            if (hasPart(PART_RIGHT_LEG) && TeyvatBossesItems.mechRightLeg() != null) welded.add(new ItemStack(TeyvatBossesItems.mechRightLeg()));
            if (!bypass) {
                DeviceEnergyHelper.explodeAndDropRandomParts(sl, this, welded, 3.5F);
            } else {
                for (ItemStack part : welded) spawnAtLocation(part);
            }
            if (hasEternalBattery() && TeyvatBossesItems.eternalStormBattery() != null) spawnAtLocation(TeyvatBossesItems.eternalStormBattery());
        }
        super.die(cause);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        passenger.setInvisible(false);
        super.removePassenger(passenger);
        if (!level().isClientSide() && isFullyAssembled()) {
            playAnim(ANIM_DORMANT);
        }
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        float rad = this.yBodyRot * Mth.DEG_TO_RAD;
        double targetY = 0.0D;
        double targetFwd = 0.0D;
        double targetSide = 0.0D;
        int anim = getAnimId();
        if (level().isClientSide() && anim != ANIM_IDLE && anim != ANIM_DORMANT) {
            float[] core = new float[6];
            com.velorise.teyvatbosses.client.model.RuinGuardAnimations.sampleCoreMotion(
                    getBaseClipName(), getAnimTick() / 20.0F, core);
            double pxToBlock = 1.68D / 16.0D;
            targetSide = Mth.clamp(core[0] * pxToBlock, -0.52D, 0.52D);
            targetY    = Mth.clamp(core[1] * pxToBlock, -1.58D, 0.82D);
            double pitchRad = Mth.clamp((core[3] - 7.0F) * Mth.DEG_TO_RAD, -0.55F, 0.85F);
            targetFwd  = Mth.clamp((-core[2] * pxToBlock) + Math.sin(pitchRad) * 0.78D, -0.68D, 1.02D);
        }
        double blend = (anim == ANIM_IDLE || anim == ANIM_DORMANT) ? 0.22D : 0.42D;
        smoothCoreSide = Mth.lerp(blend, smoothCoreSide, targetSide);
        smoothCoreY    = Mth.lerp(blend, smoothCoreY, targetY);
        smoothCoreFwd  = Mth.lerp(blend, smoothCoreFwd, targetFwd);
        // Place pilot slightly ahead of the eye lens plane (Y ~4.87b, fwd ~1.58b at MECH_SCALE=1.68) so 1st-person view is never occluded
        double fwdDist = 1.58D + smoothCoreFwd;
        double fwdX = -Math.sin(rad) * fwdDist + Math.cos(rad) * smoothCoreSide;
        double fwdZ =  Math.cos(rad) * fwdDist + Math.sin(rad) * smoothCoreSide;
        if (passenger instanceof Player pilot && pilot.isUsingItem()) {
            pilot.stopUsingItem();
        }
        callback.accept(passenger, getX() + fwdX, getY() + 3.25D + smoothCoreY, getZ() + fwdZ);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = getFirstPassenger();
        return first instanceof LivingEntity le ? le : null;
    }

    private void updateAssemblyLabel() {
        int count = Integer.bitCount(getPartsMask() & FULL_PARTS);
        if (count < 5) {
            setCustomName(Component.literal(count + " / 5"));
            setCustomNameVisible(true);
        } else {
            setCustomName(null);
            setCustomNameVisible(false);
        }
    }

    /**
     * Triggers one of the 6 Ruin Guard combat skills on the server (called from C2S packet, mouse swing, or jump bar).
     */
    public boolean tryTriggerSkill(int skillId) {
        if (level().isClientSide() || !isFullyAssembled()) return false;
        if (skillId == SKILL_TOGGLE_LOCK && level() instanceof ServerLevel sl) {
            toggleHardLock(sl);
            return true;
        }
        if (actionCooldown > 0) return false;
        int anim = getAnimId();
        if (anim != ANIM_IDLE && anim != ANIM_WALK) return false;

        float energy = getEnergy();
        return switch (skillId) {
            case SKILL_DOUBLE_CLAP -> {
                if (energy < 12.0F) yield false;
                consumeEnergy(12.0F);
                faceHardLockedTarget();
                playAnim(ANIM_DOUBLE_CLAP);
                setCooldown(42);
                yield true;
            }
            case SKILL_MELEE_3HIT -> {
                if (energy < 22.0F) yield false;
                consumeEnergy(22.0F);
                faceHardLockedTarget();
                playAnim(ANIM_MELEE_3HIT);
                setCooldown(154);
                yield true;
            }
            case SKILL_STOMP -> {
                if (energy < 15.0F) yield false;
                consumeEnergy(15.0F);
                playAnim(ANIM_STOMP);
                setCooldown(38);
                yield true;
            }
            case SKILL_TWO_HAND_SLAM -> {
                if (energy < 28.0F) yield false;
                consumeEnergy(28.0F);
                faceHardLockedTarget();
                playAnim(ANIM_TWO_HAND_SLAM);
                setCooldown(50);
                yield true;
            }
            case SKILL_CYCLONE -> {
                if (energy < 30.0F) yield false;
                consumeEnergy(30.0F);
                playAnim(ANIM_CYCLONE_WINDUP);
                setCooldown(152);
                yield true;
            }
            case SKILL_LEAP_SLAM -> {
                if (energy < 18.0F) yield false;
                consumeEnergy(18.0F);
                LivingEntity locked = getHardLockedEntity();
                float aimYaw;
                leapStart = position();
                if (locked != null && locked.distanceToSqr(this) <= 15.0D * 15.0D) {
                    double dx = locked.getX() - getX();
                    double dz = locked.getZ() - getZ();
                    aimYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                    leapTarget = locked.position();
                } else {
                    aimYaw = (getControllingPassenger() instanceof Player p) ? p.getYRot() : getYRot();
                    leapTarget = findExplorationLanding(aimYaw, 11.0D);
                }
                this.setYRot(aimYaw);
                this.yBodyRot = aimYaw;
                this.yHeadRot = aimYaw;
                entityData.set(DATA_LEAP_SX, (float) leapStart.x);
                entityData.set(DATA_LEAP_SY, (float) leapStart.y);
                entityData.set(DATA_LEAP_SZ, (float) leapStart.z);
                entityData.set(DATA_LEAP_TX, (float) leapTarget.x);
                entityData.set(DATA_LEAP_TY, (float) leapTarget.y);
                entityData.set(DATA_LEAP_TZ, (float) leapTarget.z);
                playAnim(ANIM_LEAP_SLAM);
                setCooldown(76);
                yield true;
            }
            case SKILL_BOOST_LEAP -> {
                if (energy < 8.0F) yield false;
                consumeEnergy(8.0F);
                float aimYaw = (getControllingPassenger() instanceof Player p) ? p.getYRot() : getYRot();
                leapStart = position();
                leapTarget = findExplorationLanding(aimYaw, 14.0D);
                this.setYRot(aimYaw);
                this.yBodyRot = aimYaw;
                this.yHeadRot = aimYaw;
                entityData.set(DATA_LEAP_SX, (float) leapStart.x);
                entityData.set(DATA_LEAP_SY, (float) leapStart.y);
                entityData.set(DATA_LEAP_SZ, (float) leapStart.z);
                entityData.set(DATA_LEAP_TX, (float) leapTarget.x);
                entityData.set(DATA_LEAP_TY, (float) leapTarget.y);
                entityData.set(DATA_LEAP_TZ, (float) leapTarget.z);
                playAnim(ANIM_BOOST_LEAP);
                setCooldown(40);
                yield true;
            }
            case SKILL_SUPER_LEAP -> {
                if (energy < 16.0F) yield false;
                consumeEnergy(16.0F);
                float aimYaw = (getControllingPassenger() instanceof Player p) ? p.getYRot() : getYRot();
                leapStart = position();
                leapTarget = findExplorationLanding(aimYaw, 36.0D, 12, 22);
                this.setYRot(aimYaw);
                this.yBodyRot = aimYaw;
                this.yHeadRot = aimYaw;
                entityData.set(DATA_LEAP_SX, (float) leapStart.x);
                entityData.set(DATA_LEAP_SY, (float) leapStart.y);
                entityData.set(DATA_LEAP_SZ, (float) leapStart.z);
                entityData.set(DATA_LEAP_TX, (float) leapTarget.x);
                entityData.set(DATA_LEAP_TY, (float) leapTarget.y);
                entityData.set(DATA_LEAP_TZ, (float) leapTarget.z);
                playAnim(ANIM_SUPER_LEAP);
                setCooldown(52);
                yield true;
            }
            case SKILL_MISSILES -> {
                int loaded = getMissileAmmo();
                if (loaded <= 0 || energy < ENERGY_PER_MISSILE) yield false;
                int shots = Math.min(loaded, (int) (energy / ENERGY_PER_MISSILE));
                if (shots <= 0) yield false;
                consumeEnergy(shots * ENERGY_PER_MISSILE);
                entityData.set(DATA_MISSILE_AMMO, loaded - shots);
                salvoShotsRemaining = shots;
                missileRegenTimer = 0;
                faceHardLockedTarget();
                playAnim(ANIM_MISSILE_SALVO);
                setCooldown(38 + shots * 3);
                yield true;
            }
            default -> false;
        };
    }

    private void playMechSfx(ServerLevel sl, @Nullable SoundEvent sfx, double y, float volume, float pitch) {
        if (sfx != null) {
            sl.playSound(null, getX(), y, getZ(), sfx, SoundSource.PLAYERS, volume, pitch);
        }
    }

    private void consumeEnergy(float amt) {
        if (hasEternalBattery()) {
            if (getEnergy() < getMaxEnergy()) entityData.set(DATA_ENERGY, getMaxEnergy());
            return;
        }
        float scaled = DeviceEnergyHelper.scaleCost(amt, getConservationLevel());
        entityData.set(DATA_ENERGY, Math.max(0.0F, getEnergy() - scaled));
    }

    private void setCooldown(int ticks) {
        actionCooldown = ticks;
        entityData.set(DATA_COOLDOWN, ticks);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // Shift + Right-click with Pickaxe dismantles the mech cleanly (partial or full) and returns all welded parts
        if (player.isSecondaryUseActive() && stack.getItem() instanceof PickaxeItem && !isVehicle()) {
            if (!level().isClientSide() && level() instanceof ServerLevel sl) {
                dismantleAndDropParts(sl);
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (level().isClientSide()) {
            return player.isSecondaryUseActive() ? InteractionResult.PASS : InteractionResult.SUCCESS;
        }
        ServerLevel sl = (ServerLevel) level();

        // 1. Outdoor 5-part assembly welding
        if (!isFullyAssembled()) {
            if (stack.getItem() instanceof RuinMechPartItem partItem) {
                int bit = partItem.getPartBit();
                if (!hasPart(bit)) {
                    int nextMask = getPartsMask() | bit;
                    entityData.set(DATA_PARTS_MASK, nextMask);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    // Wait 14 ticks for PartInstallAnimator slide-in before playing crisp mechanical seat clank
                    pendingPartClankTicks = 14;
                    pendingPartComplete = (nextMask & FULL_PARTS) == FULL_PARTS;
                    updateAssemblyLabel();
                    if (pendingPartComplete) {
                        entityData.set(DATA_ENERGY, 0.0F);
                        entityData.set(DATA_MISSILE_AMMO, MAX_MISSILE_AMMO);
                        playAnim(ANIM_DORMANT);
                    }
                    return InteractionResult.CONSUME;
                }
            }
            return InteractionResult.CONSUME;
        }

        // 2. Iron Ingot / Iron Block -> Repair HP + Armor Integrity
        if (stack.is(Items.IRON_INGOT) || stack.is(Items.IRON_BLOCK)) {
            boolean isBlock = stack.is(Items.IRON_BLOCK);
            if (getHealth() < getMaxHealth() || getArmorIntegrity() < MAX_ARMOR) {
                heal(isBlock ? 180.0F : 45.0F);
                entityData.set(DATA_ARMOR, Math.min(MAX_ARMOR, getArmorIntegrity() + (isBlock ? 60.0F : 15.0F)));
                if (!player.getAbilities().instabuild) stack.shrink(1);
                sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.3F, 1.05F);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 2.0D, getZ(), 20, 1.0D, 1.0D, 1.0D, 0.10D);
                if (isDisabled() && getHealth() >= getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
                    setDisabled(false);
                    sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.15F, 1.25F);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2.0D, getZ(), 18, 0.9D, 0.9D, 0.9D, 0.05D);
                    player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.repaired_online")
                            .withStyle(ChatFormatting.GREEN), true);
                }
                return InteractionResult.CONSUME;
            }
        }

        // 3. Permanent Eternal Storm Battery installation OR Redstone Energy Recharge
        if (DeviceEnergyHelper.isEternalBattery(stack)) {
            if (hasEternalBattery()) {
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.eternal_battery.already_installed")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
            entityData.set(DATA_ETERNAL_BATTERY, true);
            entityData.set(DATA_ENERGY, getMaxEnergy());
            entityData.set(DATA_RECHARGE_KIND, RECHARGE_ETERNAL);
            if (getAnimId() != ANIM_RECHARGE_BACK) {
                pendingRechargeAmount = 0.0F;
                playAnim(ANIM_RECHARGE_BACK);
            }
            sl.playSound(null, getX(), getY() + 2.2D, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.3F, 1.25F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.2D, getZ(), 32, 0.9D, 1.0D, 0.9D, 0.10D);
            player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.eternal_battery.installed")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResult.CONSUME;
        }
        float fuelVal = DeviceEnergyHelper.getRedstoneFuelValue(stack);
        if (fuelVal > 0.0F && !hasEternalBattery()) {
            float maxE = getMaxEnergy();
            if (getEnergy() < maxE - 0.5F && getAnimId() != ANIM_RECHARGE_BACK) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                pendingRechargeAmount = fuelVal;
                entityData.set(DATA_RECHARGE_KIND, DeviceEnergyHelper.isCondensedRedstone(stack) ? RECHARGE_CONDENSED : RECHARGE_REDSTONE);
                playAnim(ANIM_RECHARGE_BACK);
                sl.playSound(null, getX(), getY() + 2.2D, getZ(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.3F, 0.70F);
                return InteractionResult.CONSUME;
            }
        }

        // 4. Mount cockpit (requires online hull & energy > 0; never mount while holding Shift to avoid instant dismount glitch)
        if (!isVehicle() && !player.isSecondaryUseActive()) {
            if (isDisabled()) {
                int needHp = (int) Math.ceil(getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO);
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.disabled_board_blocked",
                        (int) Math.ceil(getHealth()), needHp).withStyle(ChatFormatting.RED), true);
                sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.95F, 0.60F);
                return InteractionResult.CONSUME;
            }
            if (getEnergy() <= 0.1F) {
                sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 0.65F);
                return InteractionResult.CONSUME;
            }
            if (getAnimId() != ANIM_AWAKEN && getAnimId() != ANIM_RECHARGE_BACK) {
                playAnim(ANIM_ENTER_COCKPIT);
                player.startRiding(this);
                player.setInvisible(true);
                SoundEvent seal = TeyvatBossesSounds.mechVisorSeal();
                sl.playSound(null, getX(), getY() + 2.4D, getZ(), seal != null ? seal : SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.15F, 1.0F);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }


    private void dismantleAndDropParts(ServerLevel sl) {
        if (hasPart(PART_CORE) && TeyvatBossesItems.mechCore() != null) {
            ItemStack coreStack = new ItemStack(TeyvatBossesItems.mechCore());
            DeviceEnergyHelper.applyCoreEnchants(sl, coreStack, getCapacityLevel(), getConservationLevel());
            DeviceEnergyHelper.saveHullHealth(coreStack, getHealth(), getMaxHealth());
            spawnAtLocation(coreStack);
        }
        if (hasPart(PART_LEFT_ARM) && TeyvatBossesItems.mechLeftArm() != null)
            spawnAtLocation(new ItemStack(TeyvatBossesItems.mechLeftArm()));
        if (hasPart(PART_RIGHT_ARM) && TeyvatBossesItems.mechRightArm() != null)
            spawnAtLocation(new ItemStack(TeyvatBossesItems.mechRightArm()));
        if (hasPart(PART_LEFT_LEG) && TeyvatBossesItems.mechLeftLeg() != null)
            spawnAtLocation(new ItemStack(TeyvatBossesItems.mechLeftLeg()));
        if (hasPart(PART_RIGHT_LEG) && TeyvatBossesItems.mechRightLeg() != null)
            spawnAtLocation(new ItemStack(TeyvatBossesItems.mechRightLeg()));
        if (hasEternalBattery() && TeyvatBossesItems.eternalStormBattery() != null)
            spawnAtLocation(new ItemStack(TeyvatBossesItems.eternalStormBattery()));
        sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.ANVIL_BREAK, SoundSource.PLAYERS, 1.15F, 0.85F);
        sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.6D, getZ(), 24, 1.0D, 1.2D, 1.0D, 0.06D);
        sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.6D, getZ(), 18, 0.9D, 1.0D, 0.9D, 0.12D);
        discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && pendingPartClankTicks > 0 && --pendingPartClankTicks == 0 && level() instanceof ServerLevel sl) {
            SoundEvent clank = TeyvatBossesSounds.mechMetalClank();
            sl.playSound(null, getX(), getY() + 1.8D, getZ(), clank != null ? clank : SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.35F, pendingPartComplete ? 0.78F : 0.92F);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.8D, getZ(), 18, 0.8D, 0.8D, 0.8D, 0.05D);
            sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.8D, getZ(), 14, 0.8D, 0.8D, 0.8D, 0.10D);
            pendingPartComplete = false;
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
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        if (isDisabled()) {
            if (getHealth() >= getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
                setDisabled(false);
            } else {
                if (isVehicle()) {
                    for (Entity p : List.copyOf(getPassengers())) {
                        p.setInvisible(false);
                        p.stopRiding();
                    }
                }
                if (tickCount % 10 == 0) {
                    sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 2.2D, getZ(), 2, 0.65D, 0.55D, 0.65D, 0.02D);
                }
                if (tickCount % 26 == 0) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0D, getZ(), 5, 0.70D, 0.60D, 0.70D, 0.08D);
                }
            }
        }
        serverAnimTick++;
        // Auto-unstuck if giant mech chassis ever clips into solid terrain walls
        if (tickCount % 5 == 0 && getAnimId() != ANIM_LEAP_SLAM && getAnimId() != ANIM_BOOST_LEAP && getAnimId() != ANIM_SUPER_LEAP && !(getAnimId() == ANIM_MELEE_3HIT && serverAnimTick >= 85 && serverAnimTick <= 110) && isInWall()) {
            tryUnstuckFromTerrain(sl);
        }
        if (actionCooldown > 0) {
            actionCooldown--;
            entityData.set(DATA_COOLDOWN, actionCooldown);
        }

        int anim = getAnimId();
        int t = serverAnimTick;

        // 58-tick (2.9s) AAA Mechanical Rear-Reactor Redstone Block Reload (+100 Energy = 1 cell)
        if (anim == ANIM_RECHARGE_BACK) {
            // Compute TRUE back reactor world position (Mojang forward = (-sin, cos), so BACK = (+sin, -cos))
            float rad = this.yBodyRot * Mth.DEG_TO_RAD;
            double bx = getX() + Math.sin(rad) * 1.15D;
            double by = getY() + 1.85D;
            double bz = getZ() - Math.cos(rad) * 1.15D;

            if (t == 3) {
                // Phase 1: Hydraulic kneel depressurization hiss + white steam vent
                sl.playSound(null, bx, by, bz, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.2F, 0.52F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), by, 0.85F, 0.90F);
                sl.sendParticles(ParticleTypes.CLOUD, bx, by, bz, 12, 0.45D, 0.25D, 0.45D, 0.05D);
            } else if (t == 13) {
                // Phase 2: Armored shrouds split + rear reactor hatch unlatches
                sl.playSound(null, bx, by, bz, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 1.4F, 0.54F);
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, bx, by, bz, 6, 0.25D, 0.20D, 0.25D, 0.02D);
            } else if (t == 27) {
                // Phase 3a: Magnetic alignment hum at reactor rim
                sl.playSound(null, bx, by, bz, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 0.72F);
                sl.sendParticles(DustParticleOptions.REDSTONE, bx, by, bz, 10, 0.25D, 0.25D, 0.25D, 0.02D);
            } else if (t == 36) {
                // Phase 3b: Hydraulic lock-in slam -> +100 Energy + redstone/gold spark burst
                float nextE = Math.min(getMaxEnergy(), getEnergy() + pendingRechargeAmount);
                entityData.set(DATA_ENERGY, nextE);
                pendingRechargeAmount = ENERGY_PER_BLOCK;
                sl.playSound(null, bx, by, bz, SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1.35F, 0.72F);
                sl.playSound(null, bx, by, bz, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.4F, 1.15F);
                sl.sendParticles(DustParticleOptions.REDSTONE, bx, by, bz, 28, 0.45D, 0.40D, 0.45D, 0.08D);
                sl.sendParticles(ParticleTypes.END_ROD, bx, by, bz, 14, 0.35D, 0.35D, 0.35D, 0.07D);
            } else if (t == 46) {
                // Phase 4: Rear hatch slams shut + pressure seal steam puff
                sl.playSound(null, bx, by, bz, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.35F, 0.50F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), by, 1.05F, 0.84F);
                sl.playSound(null, bx, by, bz, SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1.1F, 0.58F);
                sl.sendParticles(ParticleTypes.CLOUD, bx, by, bz, 10, 0.40D, 0.20D, 0.40D, 0.04D);
            }
            if (t >= 58) {
                playAnim(isVehicle() ? ANIM_IDLE : ANIM_DORMANT);
            }
            return;
        }

        if (anim == ANIM_AWAKEN && t >= 52) {
            playAnim(ANIM_IDLE);
            return;
        }
        if (anim == ANIM_ENTER_COCKPIT && t >= 26) {
            playAnim(ANIM_IDLE);
            return;
        }
        // Fix relog-while-seated bug: world reload resets ANIM_ID to ANIM_DORMANT even while pilot is seated
        if (isVehicle() && isFullyAssembled() && anim == ANIM_DORMANT) {
            playAnim(ANIM_IDLE);
            anim = ANIM_IDLE;
        }

        // Slow passive missile pod recharge (1 missile per 9s while powered) so flying enemies never soft-lock the mech
        if (isFullyAssembled() && getEnergy() > 0.1F && getMissileAmmo() < MAX_MISSILE_AMMO && anim != ANIM_MISSILE_SALVO) {
            if (++missileRegenTimer >= PASSIVE_MISSILE_REGEN_TICKS) {
                missileRegenTimer = 0;
                rechargeMissileAmmo(sl, 1);
            }
        } else {
            missileRegenTimer = 0;
        }

        // Damage smoke & electric sparks when Armor < 30%
        if (isFullyAssembled() && getArmorIntegrity() < 30.0F && tickCount % 4 == 0) {
            boolean crit = getArmorIntegrity() <= 0.5F;
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 2.6D, getZ(), crit ? 3 : 1, 0.75D, 0.45D, 0.75D, 0.02D);
            if (tickCount % 8 == 0) {
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.3D, getZ(), crit ? 8 : 4, 0.85D, 0.55D, 0.85D, 0.08D);
            }
        }

        LivingEntity pilot = getControllingPassenger();
        if (pilot instanceof Player player) {
            if (!player.isInvisible()) player.setInvisible(true);

            // Continuous low mechanical engine hum while piloted
            if (tickCount % 26 == 0) {
                SoundEvent hum = TeyvatBossesSounds.mechEngineHum();
                if (hum != null) {
                    float pitch = (anim == ANIM_WALK || anim == ANIM_CYCLONE_ACTIVE) ? 1.10F : 0.96F;
                    sl.playSound(null, getX(), getY() + 2.0D, getZ(), hum, SoundSource.PLAYERS, 0.36F, pitch);
                }
            }

            // Hard-lock validation or soft aim-cone preview (every 3 ticks)
            if (tickCount % 3 == 0) {
                if (isHardLocked()) {
                    Entity cur = sl.getEntity(getLockedTargetId());
                    if (!(cur instanceof LivingEntity le) || !le.isAlive() || le.distanceToSqr(this) > 42.0D * 42.0D) {
                        entityData.set(DATA_HARD_LOCKED, false);
                        entityData.set(DATA_LOCKED_TARGET_ID, -1);
                    }
                } else {
                    LivingEntity aimed = findAimedHostile(sl, player, 34.0D);
                    entityData.set(DATA_LOCKED_TARGET_ID, aimed != null ? aimed.getId() : -1);
                }
            }

            // Server-side movement & pivot-turn detection (travel() runs on controlling client, so server detects displacement here!)
            if (anim == ANIM_IDLE || anim == ANIM_WALK) {
                double dx = getX() - prevServerX;
                double dz = getZ() - prevServerZ;
                double movedSq = dx * dx + dz * dz;
                float yawMoved = Math.abs(Mth.wrapDegrees(getYRot() - prevServerYaw));
                if (movedSq > 0.00018D || yawMoved > 0.85F) {
                    walkGraceTicks = 7;
                } else if (walkGraceTicks > 0) {
                    walkGraceTicks--;
                }

                if (walkGraceTicks > 0) {
                    if (anim != ANIM_WALK) {
                        playAnim(ANIM_WALK);
                        anim = ANIM_WALK;
                        lastServerLiftHalf = (int) Math.floor(serverWalkAnimSec / 1.20F);
                        lastServerStepHalf = (int) Math.floor((serverWalkAnimSec + 0.60F) / 1.20F);
                    }
                    double distMoved = Math.sqrt(movedSq);
                    if (distMoved > 2.0D) distMoved = 0.0D;
                    float distAdvance = (float) (distMoved / 2.42D);
                    if (!onGround()) {
                        distAdvance *= 0.30F;
                    }
                    float pivotFloor = (movedSq > 0.00018D || yawMoved > 0.85F) ? (0.85F / 20.0F) : 0.0F;
                    float stepAdvance = Math.min(3.25F / 20.0F, Math.max(distAdvance, pivotFloor));
                    serverWalkAnimSec += stepAdvance;

                    int liftHalf = (int) Math.floor(serverWalkAnimSec / 1.20F);
                    int stepHalf = (int) Math.floor((serverWalkAnimSec + 0.60F) / 1.20F);
                    if (liftHalf != lastServerLiftHalf) {
                        lastServerLiftHalf = liftHalf;
                        playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 1.7D, 0.58F, 0.94F);
                        playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.4D, 0.50F, 0.88F);
                    }
                    if (stepHalf != lastServerStepHalf) {
                        lastServerStepHalf = stepHalf;
                        boolean stepping = movedSq > 0.00018D;
                        float speedRatio = Mth.clamp((float) (distMoved / 0.36D), 0.0F, 1.0F);
                        float stepPitch = 0.44F + speedRatio * 0.10F;
                        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, stepping ? 1.45F : 0.95F, stepPitch);
                        playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.3D, stepping ? 0.85F : 0.52F, 0.85F + speedRatio * 0.08F);
                        if (stepping) {
                            playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.6D, 0.48F, 0.95F + speedRatio * 0.08F);
                        }
                        sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.12D, getZ(), stepping ? 10 : 4, 0.75D, 0.06D, 0.75D, 0.025D);
                        if (stepping) {
                            sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.18D, getZ(), 6, 0.55D, 0.08D, 0.55D, 0.06D);
                        }
                    }
                } else if (anim == ANIM_WALK) {
                    playAnim(ANIM_IDLE);
                    anim = ANIM_IDLE;
                    lastServerLiftHalf = -1;
                    lastServerStepHalf = -1;
                }
            } else {
                walkGraceTicks = 0;
                lastServerLiftHalf = -1;
                lastServerStepHalf = -1;
            }
            prevServerX = getX();
            prevServerZ = getZ();
            prevServerYaw = getYRot();

            // Gentle passive drain (-0.5 energy per 2s -> 10 Redstone Blocks = ~66 minutes idle / ~25 min combat)
            if (tickCount % 40 == 0) {
                float e = Math.max(0.0F, getEnergy() - 0.5F);
                entityData.set(DATA_ENERGY, e);
                if (e <= 0.0F) {
                    sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.6F);
                    player.stopRiding();
                    return;
                }
            }

            // All 6 skills are dispatched cleanly via LMB/RMB Tap, Double-Tap, and Hold gestures (RuinMechSkillPayload)
        }

        if (pilot == null) {
            if (getLockedTargetId() != -1) entityData.set(DATA_LOCKED_TARGET_ID, -1);
            if (isHardLocked()) entityData.set(DATA_HARD_LOCKED, false);
            prevServerX = getX();
            prevServerZ = getZ();
            prevServerYaw = getYRot();
            walkGraceTicks = 0;
        }

        // Execute all 6 Ruin Guard Boss Combat Skills + Space Mobility Long Jump
        if (anim == ANIM_TWO_HAND_SLAM) {
            if (t == 2) {
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 2.2D, 1.05F, 0.72F);
                sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.4F, 0.55F);
            } else if (t == 14) {
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 3.2D, getZ(), 14, 0.7D, 0.4D, 0.7D, 0.12D);
            } else if (t == 21) { // Exact 1.05s two-handed seismic slam impact!
                Vec3 fwd = Vec3.directionFromRotation(0.0F, getYRot()).scale(1.8D);
                Vec3 center = new Vec3(getX() + fwd.x, getY(), getZ() + fwd.z);
                double radius = 7.2D;
                AABB quake = new AABB(center.x - radius, center.y - 5.0D, center.z - radius,
                        center.x + radius, center.y + 3.8D, center.z + radius);
                Player rider = getControllingPassenger() instanceof Player p ? p : null;
                boolean hitAny = false;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, quake,
                        le -> le != this && le != rider && le.isAlive() && !isPassengerOfSameVehicle(le))) {
                    double dx = e.getX() - center.x;
                    double dz = e.getZ() - center.z;
                    if (dx * dx + dz * dz > radius * radius) continue;
                    DamageSource src = rider != null ? sl.damageSources().playerAttack(rider) : sl.damageSources().mobAttack(this);
                    if (e.hurt(src, 36.0F)) hitAny = true;
                    Vec3 push = new Vec3(dx, 0.0D, dz);
                    if (push.lengthSqr() > 1e-4D) push = push.normalize().scale(0.85D);
                    e.setDeltaMovement(push.x, 0.96D, push.z);
                    e.hurtMarked = true;
                }
                if (hitAny) rechargeMissileAmmo(sl, 2);
                sl.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.8F, 0.54F);
                sl.playSound(null, center.x, center.y, center.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.45F, 0.48F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), center.y + 0.5D, 1.25F, 0.72F);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y + 0.5D, center.z, 2, 1.2D, 0.3D, 1.2D, 0.0D);
                sl.sendParticles(ParticleTypes.POOF, center.x, center.y + 0.2D, center.z, 36, 3.2D, 0.25D, 3.2D, 0.08D);
                sl.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.6D, center.z, 24, 2.4D, 0.6D, 2.4D, 0.16D);
                BossClientBridge.triggerCameraShake(center, 0.85F, 26.0D);
            }
            if (t >= 48) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_DOUBLE_CLAP) {
            if (t == 4) {
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 2.0D, 0.85F, 0.95F);
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 2.0D, 0.72F, 0.88F);
            } else if (t == 23) {
                if (dealFrontAoE(sl, 5.8D, 30.0F, 1.35D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.78F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 1.8D, 1.15F, 0.80F);
                sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.6D, getZ(), 2, 1.2D, 0.5D, 1.2D, 0.01D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.8D, getZ(), 14, 1.1D, 0.6D, 1.1D, 0.14D);
            }
            if (t >= 44) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_MELEE_3HIT) {
            // Frame-accurate sync with melee_combo_3hit (7.80s = 156 ticks):
            // Clap @ t=8, Hit 1 Forehand @ t=43 (2.15s), Hit 2 Backhand @ t=64 (3.20s), Leap t=82..103, Superhero Slam @ t=104 (5.20s)
            if (t == 8) {
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 2.0D, 1.05F, 0.82F);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.1D, getZ(), 10, 0.45D, 0.25D, 0.45D, 0.10D);
            } else if (t == 35 || t == 56 || t == 78) {
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 2.0D, 0.82F, t == 78 ? 0.82F : 1.02F);
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.8D, 0.68F, 0.85F);
            }
            if (t == 44) {
                if (dealFrontAoE(sl, 5.2D, 22.0F, 0.95D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.4F, 0.65F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 1.8D, 0.90F, 0.95F);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 1.8D, getZ(), 3, 1.4D, 0.4D, 1.4D, 0.01D);
            } else if (t == 64) {
                if (dealFrontAoE(sl, 5.5D, 26.0F, 1.25D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY() + 1.8D, getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.5F, 0.55F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 1.8D, 1.00F, 0.85F);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 1.5D, getZ(), 4, 1.5D, 0.4D, 1.5D, 0.01D);
            } else if (t == 85) {
                // Crouch takeoff @ 4.05s -> compute synced parabolic leap arc for Hit 3 Finisher Slam
                LivingEntity locked = getHardLockedEntity();
                float aimYaw;
                leapStart = position();
                if (locked != null && locked.distanceToSqr(this) <= 10.0D * 10.0D) {
                    double dx = locked.getX() - getX();
                    double dz = locked.getZ() - getZ();
                    aimYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                    leapTarget = locked.position();
                } else {
                    aimYaw = (getControllingPassenger() instanceof Player p) ? p.getYRot() : getYRot();
                    leapTarget = findExplorationLanding(aimYaw, 5.5D);
                }
                this.setYRot(aimYaw);
                this.yBodyRot = aimYaw;
                this.yHeadRot = aimYaw;
                entityData.set(DATA_LEAP_SX, (float) leapStart.x);
                entityData.set(DATA_LEAP_SY, (float) leapStart.y);
                entityData.set(DATA_LEAP_SZ, (float) leapStart.z);
                entityData.set(DATA_LEAP_TX, (float) leapTarget.x);
                entityData.set(DATA_LEAP_TY, (float) leapTarget.y);
                entityData.set(DATA_LEAP_TZ, (float) leapTarget.z);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.5F, 0.48F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.5D, 1.05F, 0.92F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.15D, getZ(), 14, 0.85D, 0.1D, 0.85D, 0.05D);
            } else if (t >= 86 && t <= 107) {
                float f = (t - 86) / 21.0F;
                float sf = f * f * (3.0F - 2.0F * f);
                double shaped = Math.sin(Math.pow(f, 0.72D) * Math.PI);
                double arcY = Math.pow(Math.max(0.0D, shaped), 0.85D) * 5.0D;
                moveLeapStep(Mth.lerp(sf, leapStart.x, leapTarget.x), Mth.lerp(f, leapStart.y, leapTarget.y) + arcY, Mth.lerp(sf, leapStart.z, leapTarget.z));
            } else if (t == 108) {
                finishLeapLanding(leapTarget.x, leapTarget.y, leapTarget.z);
                if (dealFrontAoE(sl, 6.6D, 38.0F, 1.55D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.6F, 0.60F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 1.0D, 1.20F, 0.72F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 1.0D, 0.95F, 0.85F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.18D, getZ(), 28, 2.4D, 0.12D, 2.4D, 0.09D);
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.25D, getZ(), 18, 1.8D, 0.15D, 1.8D, 0.08D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.30D, getZ(), 22, 2.0D, 0.20D, 2.0D, 0.18D);
            }
            if (t >= 156) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_STOMP) {
            if (t == 5) {
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.3D, 0.80F, 0.82F);
            } else if (t == 20) {
                if (dealRadialAoE(sl, 5.8D, 26.0F, 1.20D, 0.54D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.4F, 0.65F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.3D, 1.10F, 0.76F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.5D, 0.88F, 0.88F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.3D, getZ(), 28, 2.3D, 0.2D, 2.3D, 0.08D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.3D, getZ(), 16, 1.8D, 0.25D, 1.8D, 0.12D);
            }
            if (t >= 38) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_CYCLONE_WINDUP) {
            if (t == 1) {
                sl.playSound(null, getX(), getY() + 2.0D, getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.4F, 0.55F);
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 2.0D, 1.05F, 1.12F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 2.0D, 0.90F, 0.95F);
            }
            if (t >= 28) playAnim(ANIM_CYCLONE_ACTIVE);
        } else if (anim == ANIM_CYCLONE_ACTIVE) {
            // 4 full high-speed spin revolutions (80 ticks), steerable with WASD!
            if (t % 10 == 0) {
                // Matches outstretched arm-tip sweep at MECH_SCALE 1.68 (~5.35 blk fingertips + 0.30 blk target margin)
                if (dealRadialAoE(sl, 5.65D, 14.0F, 0.95D, 0.32D) && (++cycloneHitCounter % 2 == 1)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY() + 2.2D, getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 0.55F);
                if (t % 20 == 0) {
                    playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 2.2D, 0.85F, 1.25F);
                }
                sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 2.1D, getZ(), 16, 3.0D, 0.45D, 3.0D, 0.09D);
            }
            if (t >= 80) playAnim(ANIM_CYCLONE_RECOVER);
        } else if (anim == ANIM_CYCLONE_RECOVER) {
            if (t == 8) {
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 1.8D, 0.80F, 0.85F);
            } else if (t == 20) {
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.3F, 0.48F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.5D, 0.95F, 0.82F);
            }
            if (t >= 44) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_MISSILE_SALVO) {
            if (t == 2) {
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 2.8D, 0.95F, 1.05F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 2.8D, 0.78F, 1.08F);
            }
            if (t == 16 && salvoShotsRemaining > 0) {
                // Launch all loaded missiles (up to 6) in ONE simultaneous pop-out burst;
                // each pair decelerates mid-air and ignites sequentially (Pair 1 -> Pair 2 -> Pair 3)
                Entity lockedEnt = getLockedTargetId() != -1 ? sl.getEntity(getLockedTargetId()) : null;
                LivingEntity lock = (lockedEnt instanceof LivingEntity le && le.isAlive()) ? le : null;
                // Exact model-space nozzle mouths for the 6 back launcher pods scaled by MECH_SCALE (1.68)
                // (back_cone_ur, back_cone_ul, back_cone_mr, back_cone_ml, back_cone_lr, back_cone_ll)
                double mechScale = 1.68D;
                double[][] podNozzles = {
                    { 0.5511D, 3.2028D, -0.9638D}, {-0.5511D, 3.2028D, -0.9638D},
                    { 0.7259D, 2.3223D, -1.1520D}, {-0.7259D, 2.3223D, -1.1520D},
                    { 0.5006D, 1.5905D, -0.9526D}, {-0.5006D, 1.5905D, -0.9526D}
                };
                double[][] podDirs = {
                    { 0.26D, 0.46D, -0.54D}, {-0.26D, 0.46D, -0.54D},
                    { 0.38D, 0.30D, -0.60D}, {-0.38D, 0.30D, -0.60D},
                    { 0.30D, 0.18D, -0.56D}, {-0.30D, 0.18D, -0.56D}
                };
                float rad = getYRot() * Mth.DEG_TO_RAD;
                Vec3 right = new Vec3(Math.cos(rad), 0.0D, Math.sin(rad));
                Vec3 fwd = Vec3.directionFromRotation(0.0F, getYRot());
                Vec3 aimDir = (getControllingPassenger() instanceof Player p) ? p.getLookAngle().normalize() : fwd;
                Vec3 eyeStart = (getControllingPassenger() instanceof Player p) ? p.getEyePosition() : position().add(0.0D, 5.25D, 0.0D);
                Vec3 aimPoint = eyeStart.add(aimDir.scale(42.0D));

                int count = Math.min(salvoShotsRemaining, 6);
                for (int idx = 0; idx < count; idx++) {
                    double[] off = podNozzles[idx];
                    double[] dir = podDirs[idx];
                    int pairIdx = idx / 2; // 0, 1, 2 -> 3 staggered pairs (upper -> mid -> lower back pods)
                    int delayTicks = 2 + pairIdx * 7; // Pair 1: +2t, Pair 2: +9t, Pair 3: +16t
                    Vec3 origin = position()
                            .add(right.scale(off[0] * mechScale))
                            .add(fwd.scale(off[2] * mechScale))
                            .add(0.0D, off[1] * mechScale, 0.0D);
                    Vec3 vel = right.scale(dir[0])
                            .add(fwd.scale(dir[2]))
                            .add(0.0D, dir[1], 0.0D);
                    if (lock != null) {
                        RuinMissileProjectile.launch(sl, this, lock, origin, vel, 16.0F, delayTicks, false);
                    } else {
                        RuinMissileProjectile.launchFreeAim(sl, this, aimPoint, origin, vel, 16.0F, delayTicks, false);
                    }
                    sl.sendParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 8, 0.12D, 0.12D, 0.12D, 0.05D);
                    sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, origin.x, origin.y, origin.z, 4, 0.08D, 0.10D, 0.08D, 0.02D);
                }
                sl.playSound(null, getX(), getY() + 3.5D, getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.25F, 0.85F);
            }
            if (t >= 38) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_LEAP_SLAM) {
            // Exact sync with leap_slam clip (3.90s = 78 ticks): crouch 0..16, airborne 17..35, GORILLA SLAM @ tick 36 (1.80s), recover 53..78
            if (t == 8) {
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.4D, 0.90F, 0.78F);
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 1.6D, 0.85F, 0.86F);
            } else if (t >= 17 && t <= 35) {
                if (t == 17) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.65F, 0.46F);
                    playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.5D, 1.10F, 0.88F);
                    sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.15D, getZ(), 16, 0.9D, 0.1D, 0.9D, 0.05D);
                }
                float f = (t - 17) / 18.0F;
                float sf = f * f * (3.0F - 2.0F * f);
                double shaped = Math.sin(Math.pow(f, 0.80D) * Math.PI);
                double arcY = Math.pow(Math.max(0.0D, shaped), 0.90D) * 5.0D;
                double nx = Mth.lerp(sf, leapStart.x, leapTarget.x);
                double nz = Mth.lerp(sf, leapStart.z, leapTarget.z);
                double ny = Mth.lerp(f, leapStart.y, leapTarget.y) + arcY;
                moveLeapStep(nx, ny, nz);
            } else if (t == 36) {
                finishLeapLanding(leapTarget.x, leapTarget.y, leapTarget.z);
                if (dealRadialAoE(sl, 7.0D, 40.0F, 1.60D, 0.72D)) rechargeMissileAmmo(sl, 1);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.85F, 0.52F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.4D, 1.30F, 0.72F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.6D, 1.05F, 0.82F);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5D, getZ(), 1, 0.6D, 0.2D, 0.6D, 0.01D);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.25D, getZ(), 32, 2.8D, 0.2D, 2.8D, 0.09D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.35D, getZ(), 22, 2.2D, 0.3D, 2.2D, 0.16D);
            } else if (t == 53) {
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.5D, 0.85F, 0.84F);
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 1.8D, 0.78F, 0.90F);
            }
            if (t >= 78) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_BOOST_LEAP) {
            // Space bar non-combat Mobility Long Jump (38 ticks = 1.90s): coil 0..5, flight 6..22, heavy landing @ 23 (zero damage), recover 24..38
            if (t == 2) {
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 1.4D, 0.75F, 1.08F);
            } else if (t >= 6 && t <= 22) {
                if (t == 6) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.35F, 0.52F);
                    playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.5D, 1.05F, 1.05F);
                    sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.15D, getZ(), 14, 0.8D, 0.1D, 0.8D, 0.05D);
                    sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.3D, getZ(), 10, 0.5D, 0.15D, 0.5D, 0.06D);
                }
                float f = (t - 6) / 16.0F;
                float sf = f * f * (3.0F - 2.0F * f);
                double arcY = Math.sin(f * Math.PI) * 4.2D;
                double nx = Mth.lerp(sf, leapStart.x, leapTarget.x);
                double nz = Mth.lerp(sf, leapStart.z, leapTarget.z);
                double ny = Mth.lerp(f, leapStart.y, leapTarget.y) + arcY;
                moveLeapStep(nx, ny, nz);
            } else if (t == 23) {
                finishLeapLanding(leapTarget.x, leapTarget.y, leapTarget.z);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.55F, 0.44F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.3D, 1.05F, 0.80F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.6D, 0.90F, 0.90F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.18D, getZ(), 20, 1.6D, 0.15D, 1.6D, 0.06D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.22D, getZ(), 10, 1.1D, 0.2D, 1.1D, 0.10D);
            } else if (t == 30) {
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.4D, 0.65F, 0.92F);
            }
            if (t >= 38) playAnim(ANIM_IDLE);
        } else if (anim == ANIM_SUPER_LEAP) {
            // Hold-Space Supercharged Boost Leap (46 ticks): coil 0..5, high 36-block thruster flight 6..30, heavy landing @ 31 (zero damage), recover 32..46
            if (t == 2) {
                playMechSfx(sl, TeyvatBossesSounds.mechServoWhir(), getY() + 1.4D, 0.95F, 0.85F);
            } else if (t >= 6 && t <= 30) {
                if (t == 6) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.75F, 0.42F);
                    sl.playSound(null, getX(), getY() + 0.5D, getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.15F, 0.72F);
                    playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.5D, 1.35F, 0.82F);
                    sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2D, getZ(), 26, 1.3D, 0.15D, 1.3D, 0.08D);
                    sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.3D, getZ(), 24, 0.75D, 0.25D, 0.75D, 0.10D);
                } else if (t % 2 == 0) {
                    sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.4D, getZ(), 6, 0.35D, 0.15D, 0.35D, 0.04D);
                    sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.3D, getZ(), 2, 0.25D, 0.10D, 0.25D, 0.02D);
                }
                float f = (t - 6) / 24.0F;
                float sf = f * f * (3.0F - 2.0F * f);
                double arcY = Math.sin(f * Math.PI) * 8.8D;
                double nx = Mth.lerp(sf, leapStart.x, leapTarget.x);
                double nz = Mth.lerp(sf, leapStart.z, leapTarget.z);
                double ny = Mth.lerp(f, leapStart.y, leapTarget.y) + arcY;
                moveLeapStep(nx, ny, nz);
            } else if (t == 31) {
                finishLeapLanding(leapTarget.x, leapTarget.y, leapTarget.z);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.PLAYERS, 1.85F, 0.38F);
                playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 0.3D, 1.30F, 0.72F);
                playMechSfx(sl, TeyvatBossesSounds.mechHydraulicHiss(), getY() + 0.6D, 1.15F, 0.80F);
                sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2D, getZ(), 30, 2.2D, 0.18D, 2.2D, 0.08D);
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.25D, getZ(), 16, 1.5D, 0.25D, 1.5D, 0.12D);
            } else if (t == 38) {
                playMechSfx(sl, TeyvatBossesSounds.mechJointCreak(), getY() + 1.4D, 0.78F, 0.86F);
            }
            if (t >= 46) playAnim(ANIM_IDLE);
        }
    }

    /**
     * Advances a parabolic leap step using swept-AABB collision so Ruin Mech
     * never clips through walls, pillars, roofs, or ceilings on server or client.
     */
    private void moveLeapStep(double nx, double ny, double nz) {
        Vec3 delta = new Vec3(nx - getX(), ny - getY(), nz - getZ());
        this.move(MoverType.SELF, delta);
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
    }

    /**
     * Settles Ruin Mech onto the ground on the landing tick using collision-aware
     * movement instead of teleporting through walls into leapTarget.
     */
    private void finishLeapLanding(double tx, double ty, double tz) {
        Vec3 toTarget = new Vec3(tx - getX(), ty - getY(), tz - getZ());
        if (toTarget.horizontalDistanceSqr() > 2.25D) {
            this.move(MoverType.SELF, new Vec3(0.0D, Math.min(-0.5D, ty - getY()), 0.0D));
        } else {
            this.move(MoverType.SELF, toTarget);
        }
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isDisabled()) {
            super.travel(Vec3.ZERO);
            return;
        }
        int anim = getAnimId();
        // Controlling client must execute the exact same parabolic leap arc so vehicle position sync never rubber-bands!
        if ((anim == ANIM_LEAP_SLAM || anim == ANIM_BOOST_LEAP || anim == ANIM_SUPER_LEAP || (anim == ANIM_MELEE_3HIT && getAnimTick() >= 86 && getAnimTick() <= 108)) && level().isClientSide() && isVehicle()) {
            int t = getAnimTick();
            double sx = entityData.get(DATA_LEAP_SX);
            double sy = entityData.get(DATA_LEAP_SY);
            double sz = entityData.get(DATA_LEAP_SZ);
            double tx = entityData.get(DATA_LEAP_TX);
            double ty = entityData.get(DATA_LEAP_TY);
            double tz = entityData.get(DATA_LEAP_TZ);
            if (anim == ANIM_MELEE_3HIT) {
                if (t >= 86 && t <= 107) {
                    float f = (t - 86) / 21.0F;
                    float sf = f * f * (3.0F - 2.0F * f);
                    double shaped = Math.sin(Math.pow(f, 0.72D) * Math.PI);
                    double arcY = Math.pow(Math.max(0.0D, shaped), 0.85D) * 5.0D;
                    moveLeapStep(Mth.lerp(sf, sx, tx), Mth.lerp(f, sy, ty) + arcY, Mth.lerp(sf, sz, tz));
                    return;
                } else if (t == 108) {
                    finishLeapLanding(tx, ty, tz);
                    return;
                }
            } else if (anim == ANIM_LEAP_SLAM) {
                if (t >= 17 && t <= 35) {
                    float f = (t - 17) / 18.0F;
                    float sf = f * f * (3.0F - 2.0F * f);
                    double shaped = Math.sin(Math.pow(f, 0.80D) * Math.PI);
                    double arcY = Math.pow(Math.max(0.0D, shaped), 0.90D) * 5.0D;
                    moveLeapStep(Mth.lerp(sf, sx, tx), Mth.lerp(f, sy, ty) + arcY, Mth.lerp(sf, sz, tz));
                    return;
                } else if (t == 36) {
                    finishLeapLanding(tx, ty, tz);
                    return;
                }
            } else if (anim == ANIM_BOOST_LEAP) {
                if (t >= 6 && t <= 22) {
                    float f = (t - 6) / 16.0F;
                    float sf = f * f * (3.0F - 2.0F * f);
                    double arcY = Math.sin(f * Math.PI) * 4.2D;
                    moveLeapStep(Mth.lerp(sf, sx, tx), Mth.lerp(f, sy, ty) + arcY, Mth.lerp(sf, sz, tz));
                    return;
                } else if (t == 23) {
                    finishLeapLanding(tx, ty, tz);
                    return;
                }
            } else {
                if (t >= 6 && t <= 30) {
                    float f = (t - 6) / 24.0F;
                    float sf = f * f * (3.0F - 2.0F * f);
                    double arcY = Math.sin(f * Math.PI) * 8.8D;
                    moveLeapStep(Mth.lerp(sf, sx, tx), Mth.lerp(f, sy, ty) + arcY, Mth.lerp(sf, sz, tz));
                    return;
                } else if (t == 31) {
                    finishLeapLanding(tx, ty, tz);
                    return;
                }
            }
        }
        boolean canMove = (anim == ANIM_IDLE || anim == ANIM_WALK || anim == ANIM_CYCLONE_ACTIVE);
        if (isAlive() && isVehicle() && getControllingPassenger() instanceof Player pilot && canMove) {
            // 1. Heavy mechanical turn-rate limit matching original RuinGuardEntity (4.2 deg/tick, 6.2 during cyclone)
            float maxTurn = (anim == ANIM_CYCLONE_ACTIVE) ? 6.2F : 4.2F;
            float targetYaw = pilot.getYRot();
            float yawDelta = Mth.wrapDegrees(targetYaw - this.getYRot());
            float clampedTurn = Mth.clamp(yawDelta, -maxTurn, maxTurn);
            this.yRotO = this.getYRot();
            this.setYRot(this.getYRot() + clampedTurn);
            this.setXRot(Mth.clamp(pilot.getXRot() * 0.45F, -25.0F, 25.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot() + Mth.clamp(Mth.wrapDegrees(targetYaw - this.getYRot()), -38.0F, 38.0F);

            float side = pilot.xxa * 0.45F;
            float fwd = pilot.zza;
            if (fwd < 0.0F) fwd *= 0.55F;

            boolean wantsMove = Math.abs(fwd) > 0.05F || Math.abs(side) > 0.05F;
            boolean needsPivotStep = (anim == ANIM_WALK) ? (Math.abs(yawDelta) > 7.5F) : (Math.abs(yawDelta) > 15.0F);

            // 2-stage sustained walking momentum: weighty startup (0..0.35), then continuous stride overdrive up to 2.55x speed (~4s ramp)
            if (wantsMove) {
                walkMomentum = Math.min(1.0F, walkMomentum + 0.014F);
            } else {
                walkMomentum = Math.max(0.0F, walkMomentum - 0.055F);
            }
            float mCurve = walkMomentum * walkMomentum * (3.0F - 2.0F * walkMomentum);

            if (anim == ANIM_CYCLONE_ACTIVE) {
                this.setSpeed(0.085F + 0.135F * mCurve);
                super.travel(new Vec3(side, travelVector.y, fwd));
                if (level() instanceof ServerLevel sl && (this.tickCount % 2 == 0)) {
                    breakSurroundingBlocks(sl, true);
                }
                return;
            }

            // 2. Smoothly blend from heavy stepped startup into continuous silky-smooth high-speed cruise
            //    (eliminates stop-start stuttering when moving fast!)
            int stepTick = getAnimTick();
            double stepPhase = (stepTick % 24) / 24.0D;
            double heavyStride;
            if (stepPhase >= 0.46D && stepPhase <= 0.66D) {
                heavyStride = 0.022D;
            } else if (stepPhase < 0.46D) {
                heavyStride = 0.046D + 0.024D * Math.sin((stepPhase / 0.46D) * Math.PI);
            } else {
                heavyStride = 0.048D + 0.022D * Math.sin(((stepPhase - 0.66D) / 0.34D) * Math.PI);
            }
            double smoothCruise = 0.064D + 0.004D * Math.sin(stepPhase * Math.PI * 2.0D);
            double cruiseBlend = Mth.clamp((walkMomentum - 0.20F) / 0.45F, 0.0F, 1.0F);
            double strideSpeed = Mth.lerp(cruiseBlend, heavyStride, smoothCruise);

            double momentumScale;
            if (walkMomentum <= 0.35F) {
                float p = walkMomentum / 0.35F;
                momentumScale = 0.35D + 0.90D * (p * p * (3.0F - 2.0F * p));
            } else {
                float p = (walkMomentum - 0.35F) / 0.65F;
                momentumScale = 1.25D + 1.30D * (p * p * (3.0F - 2.0F * p));
            }

            if (wantsMove) {
                this.setSpeed((float) (strideSpeed * momentumScale));
                super.travel(new Vec3(side, travelVector.y, fwd));
                if (level() instanceof ServerLevel sl && (this.tickCount % 2 == 0 || this.horizontalCollision || this.isInWall())) {
                    breakSurroundingBlocks(sl, false);
                }
            } else {
                // Heavy inertial settle when releasing WASD (coasts slightly instead of snapping dead)
                Vec3 cur = getDeltaMovement();
                double decel = 0.72D - 0.28D * (1.0D - walkMomentum);
                double nx = cur.x * decel;
                double nz = cur.z * decel;
                if (nx * nx + nz * nz < 1.0e-5D) { nx = 0.0D; nz = 0.0D; }
                setDeltaMovement(nx, cur.y, nz);
                super.travel(Vec3.ZERO);
            }

            if (!level().isClientSide()) {
                boolean activeWalk = wantsMove || needsPivotStep;
                if (activeWalk && anim != ANIM_WALK) {
                    playAnim(ANIM_WALK);
                } else if (!activeWalk && anim == ANIM_WALK) {
                    playAnim(ANIM_IDLE);
                }

            }
            return;
        }
        walkMomentum = Math.max(0.0F, walkMomentum - 0.12F);
        super.travel(Vec3.ZERO);
    }

    /**
     * Breaks obstructing surrounding blocks while the giant piloted Ruin Mech moves.
     * Preserves the floor directly underneath its feet, Bedrock/Obsidian/Ancient Debris, fluids, and BlockEntities (chests, etc.).
     */
    private void breakSurroundingBlocks(ServerLevel sl, boolean fullRadius) {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.getYRot()).scale(fullRadius ? 0.0D : 0.65D);
        AABB box = getBoundingBox().move(fwd).inflate(fullRadius ? 0.85D : 0.45D, 0.05D, fullRadius ? 0.85D : 0.45D);
        int footY = Mth.floor(getY());
        int minX = Mth.floor(box.minX);
        int maxX = Mth.floor(box.maxX);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.floor(box.maxZ);
        int maxY = Mth.floor(box.maxY);

        boolean blocked = this.horizontalCollision || this.isInWall() || fullRadius;
        int broken = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = footY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    net.minecraft.world.level.block.state.BlockState state = sl.getBlockState(pos);
                    if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) continue;
                    float hardness = state.getDestroySpeed(sl, pos);
                    if (hardness < 0.0F || hardness >= 50.0F) continue;
                    // At foot level (y == footY), preserve gentle 1-block ground steps unless colliding/wall-blocked or soft foliage/wood
                    if (y == footY && !blocked) {
                        boolean softOrWood = !state.blocksMotion()
                                || state.is(net.minecraft.tags.BlockTags.LEAVES)
                                || state.is(net.minecraft.tags.BlockTags.LOGS)
                                || state.is(net.minecraft.tags.BlockTags.FENCES)
                                || state.is(net.minecraft.tags.BlockTags.WALLS)
                                || state.is(net.minecraft.tags.BlockTags.WOODEN_DOORS)
                                || hardness <= 0.6F;
                        if (!softOrWood) continue;
                    }
                    if (sl.destroyBlock(pos, true, this)) {
                        broken++;
                        if (broken >= 28) break;
                    }
                }
                if (broken >= 28) break;
            }
            if (broken >= 28) break;
        }
        if (broken > 0 && this.tickCount % 4 == 0) {
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.75F, 0.68F);
        }
    }

    /**
     * Finds a safe terrain landing point along the pilot's look direction for exploration leaps
     * (crosses rivers/ravines, climbs cliffs up to +6 blocks, or drops into valleys down to -12 blocks).
     */
    private Vec3 findExplorationLanding(float yawDeg, double maxDist) {
        return findExplorationLanding(yawDeg, maxDist, 7, 14);
    }

    private Vec3 findExplorationLanding(float yawDeg, double maxDist, int maxClimb, int maxDrop) {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, yawDeg);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int startY = Mth.floor(getY()) + maxClimb;
        int minY = Math.max(level().getMinBuildHeight() + 2, Mth.floor(getY()) - maxDrop);
        for (double dist = maxDist; dist >= 3.0D; dist -= 1.0D) {
            int bx = Mth.floor(getX() + fwd.x * dist);
            int bz = Mth.floor(getZ() + fwd.z * dist);
            cursor.set(bx, Mth.floor(getY()), bz);
            if (!level().isLoaded(cursor)) {
                continue;
            }
            for (int y = startY; y >= minY; y--) {
                cursor.set(bx, y - 1, bz);
                if (!level().getBlockState(cursor).blocksMotion()) {
                    continue;
                }
                // Fast-reject buried columns before checking full 3x3x4 mech volume
                cursor.set(bx, y, bz);
                if (level().getBlockState(cursor).blocksMotion()) {
                    continue;
                }
                if (hasMechClearance(bx, y, bz, cursor)) {
                    return new Vec3(bx + 0.5D, y, bz + 0.5D);
                }
            }
        }
        return position();
    }

    private boolean hasMechClearance(int bx, int y, int bz) {
        return hasMechClearance(bx, y, bz, new BlockPos.MutableBlockPos());
    }

    private boolean hasMechClearance(int bx, int y, int bz, BlockPos.MutableBlockPos cursor) {
        for (int dy = 0; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    cursor.set(bx + dx, y + dy, bz + dz);
                    if (level().getBlockState(cursor).blocksMotion()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void tryUnstuckFromTerrain(ServerLevel sl) {
        BlockPos base = blockPosition();
        for (int r = 1; r <= 2; r++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) != r && Math.abs(dz) != r && dy == 0) continue;
                        int cx = base.getX() + dx;
                        int cy = base.getY() + dy;
                        int cz = base.getZ() + dz;
                        if (hasMechClearance(cx, cy, cz)) {
                            setPos(cx + 0.5D, cy, cz + 0.5D);
                            setDeltaMovement(Vec3.ZERO);
                            return;
                        }
                    }
                }
            }
        }
    }

    // PlayerRideableJumping: Space bar still works as convenient shortcut for Stomp (tap) / Leap Slam (hold)
    @Override public void onPlayerJump(int jumpPower) {}
    @Override public boolean canJump() {
        return false;
    }

    @Override
    public void handleStartJump(int jumpPower) {
        if (level().isClientSide() || !canJump()) return;
        tryTriggerSkill(jumpPower >= 55 ? SKILL_LEAP_SLAM : SKILL_STOMP);
    }

    @Override public void handleStopJump() {}

    private void rechargeMissileAmmo(ServerLevel sl, int amount) {
        int cur = getMissileAmmo();
        if (cur >= MAX_MISSILE_AMMO) return;
        int next = Math.min(MAX_MISSILE_AMMO, cur + amount);
        entityData.set(DATA_MISSILE_AMMO, next);
        playMechSfx(sl, TeyvatBossesSounds.mechMetalClank(), getY() + 2.8D, 0.45F, 1.35F + next * 0.04F);
    }

    private boolean dealFrontAoE(ServerLevel sl, double radius, float dmg, double kb) {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, getYRot());
        Vec3 center = position().add(fwd.scale(2.8D));
        AABB box = new AABB(center.x - radius, center.y - 1.5D, center.z - radius, center.x + radius, center.y + 4.0D, center.z + radius);
        LivingEntity pilot = getControllingPassenger();
        boolean hitAny = false;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && le != pilot)) {
            StavesElementBridge.dealElementalDamage(e, pilot != null ? pilot : this, "PHYSICAL", dmg, 0.0F, true, 0.22F);
            e.push(fwd.x * kb, 0.48D, fwd.z * kb);
            hitAny = true;
        }
        return hitAny;
    }

    private boolean dealRadialAoE(ServerLevel sl, double radius, float dmg, double kb, double lift) {
        AABB box = getBoundingBox().inflate(radius, 3.0D, radius);
        LivingEntity pilot = getControllingPassenger();
        boolean hitAny = false;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le != this && le != pilot)) {
            Vec3 to = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.lengthSqr() <= radius * radius) {
                StavesElementBridge.dealElementalDamage(e, pilot != null ? pilot : this, "PHYSICAL", dmg, 0.0F, true, 0.25F);
                if (to.lengthSqr() > 1e-4D) {
                    Vec3 p = to.normalize().scale(kb);
                    e.push(p.x, lift, p.z);
                }
                hitAny = true;
            }
        }
        return hitAny;
    }



    private void toggleHardLock(ServerLevel sl) {
        if (isHardLocked()) {
            entityData.set(DATA_HARD_LOCKED, false);
            entityData.set(DATA_LOCKED_TARGET_ID, -1);
            SoundEvent beep = TeyvatBossesSounds.mechLockonBeep();
            if (beep != null) sl.playSound(null, getX(), getY() + 2.4D, getZ(), beep, SoundSource.PLAYERS, 0.55F, 0.72F);
            return;
        }
        LivingEntity target = null;
        if (getControllingPassenger() instanceof Player pilot) {
            target = findAimedHostile(sl, pilot, 38.0D);
        }

        if (target != null) {
            entityData.set(DATA_LOCKED_TARGET_ID, target.getId());
            entityData.set(DATA_HARD_LOCKED, true);
            SoundEvent beep = TeyvatBossesSounds.mechLockonBeep();
            if (beep != null) sl.playSound(null, getX(), getY() + 2.4D, getZ(), beep, SoundSource.PLAYERS, 0.75F, 1.45F);
        }
    }

    @Nullable
    private LivingEntity getHardLockedEntity() {
        if (!isHardLocked() || !(level() instanceof ServerLevel sl)) return null;
        Entity e = sl.getEntity(getLockedTargetId());
        return (e instanceof LivingEntity le && le.isAlive()) ? le : null;
    }

    private void faceHardLockedTarget() {
        LivingEntity locked = getHardLockedEntity();
        if (locked != null) {
            double dx = locked.getX() - getX();
            double dz = locked.getZ() - getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
    }

    @Nullable
    private LivingEntity findAimedHostile(ServerLevel sl, Player pilot, double range) {
        Vec3 eyePos = pilot.getEyePosition();
        Vec3 look = pilot.getLookAngle().normalize();
        Vec3 endPos = eyePos.add(look.scale(range));

        // Clamp ray distance to first solid block hit so we never lock through walls
        HitResult blockHit = sl.clip(new ClipContext(eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double maxDistSq = blockHit.getType() != HitResult.Type.MISS
                ? blockHit.getLocation().distanceToSqr(eyePos)
                : range * range;

        AABB searchBox = new AABB(eyePos, endPos).inflate(1.5D);
        LivingEntity best = null;
        double bestDistSq = maxDistSq;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, searchBox,
                le -> le.isAlive() && le != this && le != pilot && !(le instanceof RuinMechEntity))) {
            // Strict crosshair intersection (tiny 0.25-block tolerance for responsive reticle feel)
            var hit = e.getBoundingBox().inflate(0.25D).clip(eyePos, endPos);
            if (hit.isPresent()) {
                double dSq = hit.get().distanceToSqr(eyePos);
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    best = e;
                }
            }
        }
        return best;
    }
    @Nullable
    private LivingEntity findNearestHostile(ServerLevel sl, double range) {
        AABB box = getBoundingBox().inflate(range, 10.0D, range);
        LivingEntity best = null;
        double bestSq = range * range;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, le -> le.isAlive() && le instanceof Enemy && le != this)) {
            double d = e.distanceToSqr(this);
            if (d < bestSq) { bestSq = d; best = e; }
        }
        return best;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PartsMask", getPartsMask());
        tag.putFloat("MechEnergy", getEnergy());
        tag.putFloat("MechArmor", getArmorIntegrity());
        tag.putInt("MechMissiles", getMissileAmmo());
        tag.putInt("CoreCapacity", getCapacityLevel());
        tag.putInt("EnergyConservation", getConservationLevel());
        tag.putBoolean("EternalBattery", hasEternalBattery());
        tag.putBoolean("VehicleDisabled", isDisabled());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("PartsMask")) entityData.set(DATA_PARTS_MASK, tag.getInt("PartsMask"));
        if (tag.contains("CoreCapacity")) entityData.set(DATA_CAPACITY_LEVEL, Mth.clamp(tag.getInt("CoreCapacity"), 0, 5));
        if (tag.contains("EnergyConservation")) entityData.set(DATA_CONSERVATION_LEVEL, Mth.clamp(tag.getInt("EnergyConservation"), 0, 5));
        if (tag.contains("EternalBattery")) entityData.set(DATA_ETERNAL_BATTERY, tag.getBoolean("EternalBattery"));
        if (tag.contains("VehicleDisabled")) entityData.set(DATA_DISABLED, tag.getBoolean("VehicleDisabled"));
        if (tag.contains("MechEnergy")) entityData.set(DATA_ENERGY, Mth.clamp(tag.getFloat("MechEnergy"), 0.0F, getMaxEnergy()));
        if (tag.contains("MechArmor")) entityData.set(DATA_ARMOR, tag.getFloat("MechArmor"));
        if (tag.contains("MechMissiles")) entityData.set(DATA_MISSILE_AMMO, Mth.clamp(tag.getInt("MechMissiles"), 0, MAX_MISSILE_AMMO));
        updateAssemblyLabel();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(4.5D);
    }
}
