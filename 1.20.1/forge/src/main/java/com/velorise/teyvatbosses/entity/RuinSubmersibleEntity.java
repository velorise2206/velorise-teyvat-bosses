package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.item.RuinSubPartItem;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Pilotable 6-DoF Underwater Submersible (Fontaine Clockwork Dreadnought with curved glass canopy).
 *
 * <p>Hydrodynamic physics inspired by Alex's Caves Submarine, Better Diving (Seamoth), and Simple Submarines:
 * <ul>
 *   <li>Client-authoritative {@link #travel(Vec3)} synced smoothly via {@code ServerboundMoveVehiclePacket}.</li>
 *   <li>True 3D look-guided pitch &amp; yaw propulsion when moving (look down + W dives smoothly; look up + W climbs).</li>
 *   <li>Comfortable free-look deadzone (&plusmn;32&deg;) when hovering so glancing around does not spin the hull.</li>
 *   <li>Independent ballast vertical control (Space / Ctrl) with Archimedes waterline buoyancy clamping.</li>
 *   <li>Hydrodynamic momentum, coasting water drag, banking roll, and live rudder/diving-fin animations.</li>
 * </ul>
 */
public class RuinSubmersibleEntity extends Mob {

    public static final int PART_HULL        = 1;
    public static final int PART_PROPELLER   = 1 << 1;
    public static final int PART_TORPEDO_POD = 1 << 2;
    public static final int FULL_PARTS       = PART_HULL | PART_PROPELLER | PART_TORPEDO_POD;

    public static final float MAX_ENERGY = 900.0F;
    public static final int MAX_TORPEDOES = 6;
    public static final int SONAR_COOLDOWN_TICKS = 28;
    public static final int DASH_COOLDOWN_TICKS = 36;
    public static final int TORPEDO_COOLDOWN_TICKS = 6;
    public static final int TORPEDO_REGEN_TICKS = 100;

    public static final int ACTION_NONE      = 0;
    public static final int ACTION_SONAR     = 1;
    public static final int ACTION_TORPEDO   = 2;
    public static final int ACTION_DASH          = 3;
    public static final int ACTION_HEADLIGHT     = 4;
    public static final int ACTION_IMPACT_LIGHT  = 5;
    public static final int ACTION_IMPACT_MEDIUM = 6;
    public static final int ACTION_IMPACT_HEAVY  = 7;

    private static final EntityDataAccessor<Integer> DATA_PARTS_MASK =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ENERGY =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_CAPACITY_LEVEL =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CONSERVATION_LEVEL =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ETERNAL_BATTERY =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TORPEDO_AMMO =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HEADLIGHT =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_HULL_PITCH =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HULL_ROLL =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_DISABLED =
            SynchedEntityData.defineId(RuinSubmersibleEntity.class, EntityDataSerializers.BOOLEAN);

    // Client-side immediate pilot inputs & smooth interpolated kinematics
    private float clientFwd = 0.0F;
    private float clientStrafe = 0.0F;
    private int clientVert = 0;
    private boolean clientBoostHeld = false;
    private int serverBoostTicks = 0;
    private int clientDashCooldown = 0;
    private int clientSonarCooldown = 0;
    private int clientTorpedoCooldown = 0;

    private float yawRate = 0.0F;
    private float engineSpool = 0.0F;
    private boolean firstPersonClampActive = false;
    private float localPitchDeg = 0.0F;
    private float prevLocalPitchDeg = 0.0F;
    private float localRollDeg = 0.0F;
    private float prevLocalRollDeg = 0.0F;
    private float localRudderDeg = 0.0F;
    private float prevLocalRudderDeg = 0.0F;
    private float localFinPitchDeg = 0.0F;
    private float prevLocalFinPitchDeg = 0.0F;
    private float propSpinAngle = 0.0F;
    private float prevPropSpinAngle = 0.0F;
    private float syncedPitchPrev = 0.0F;
    private float syncedRollPrev = 0.0F;

    // Server-side state & cooldowns
    private int sonarCooldown = 0;
    private int torpedoCooldown = 0;
    private int dashCooldown = 0;
    private int serverImpactCooldown = 0;
    private int clientImpactCooldown = 0;
    private int clientPendingImpactAction = ACTION_NONE;
    private int torpedoRegenTicks = 0;
    private double prevServerX = 0.0D;
    private double prevServerY = 0.0D;
    private double prevServerZ = 0.0D;
    private Player lastPilot = null;
    private BlockPos dynamicLightPos = null;
    private int pendingPartClankTicks = 0;
    private boolean pendingPartComplete = false;

    public RuinSubmersibleEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.setPersistenceRequired();
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 320.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D);
    }

    @Override
    public float maxUpStep() {
        return 1.2F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PARTS_MASK, FULL_PARTS);
        this.entityData.define(DATA_ENERGY, 0.0F);
        this.entityData.define(DATA_CAPACITY_LEVEL, 0);
        this.entityData.define(DATA_CONSERVATION_LEVEL, 0);
        this.entityData.define(DATA_ETERNAL_BATTERY, false);
        this.entityData.define(DATA_TORPEDO_AMMO, MAX_TORPEDOES);
        this.entityData.define(DATA_HEADLIGHT, true);
        this.entityData.define(DATA_HULL_PITCH, 0.0F);
        this.entityData.define(DATA_HULL_ROLL, 0.0F);
        this.entityData.define(DATA_DISABLED, false);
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
        entityData.set(DATA_HEADLIGHT, false);
        clearDynamicLight(sl);
        for (Entity p : List.copyOf(getPassengers())) {
            p.stopRiding();
            if (p instanceof Player pl) {
                pl.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.disabled_sub")
                        .withStyle(ChatFormatting.RED), true);
            }
        }
        playSfx(TeyvatBossesSounds.mechMetalClank(), SoundEvents.ANVIL_BREAK, 1.3F, 0.65F);
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.62F);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.1D, getZ(), 20, 0.9D, 0.6D, 0.9D, 0.05D);
        sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.0D, getZ(), 28, 1.0D, 0.7D, 1.0D, 0.12D);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0D, getZ(), 18, 0.8D, 0.5D, 0.8D, 0.12D);
    }

    public void initAssemblyChassis() {
        entityData.set(DATA_PARTS_MASK, PART_HULL);
        entityData.set(DATA_ENERGY, 0.0F);
        entityData.set(DATA_TORPEDO_AMMO, MAX_TORPEDOES);
        updateAssemblyLabel();
    }

    public void setClientPilotInputs(float fwd, float strafe, int vert, boolean boostHeld) {
        this.clientFwd = Mth.clamp(fwd, -1.0F, 1.0F);
        this.clientStrafe = Mth.clamp(strafe, -1.0F, 1.0F);
        this.clientVert = Mth.clamp(vert, -1, 1);
        this.clientBoostHeld = boostHeld;
    }

    public boolean isClientBoosting() {
        return clientBoostHeld && getEnergy() > 1.0F && isInOrOnWater();
    }

    public boolean triggerClientDash(Vec3 aimDir) {
        if (!level().isClientSide() || clientDashCooldown > 0 || getEnergy() < 14.0F || !isInOrOnWater()) {
            return false;
        }
        clientDashCooldown = DASH_COOLDOWN_TICKS;
        Vec3 dash = aimDir.lengthSqr() > 1e-4D ? aimDir.normalize() : Vec3.directionFromRotation(localPitchDeg, getYRot());
        // Clamp upward dash near waterline so we never launch into the sky
        double surfaceY = getWaterSurfaceY();
        if (dash.y > 0.0D && !Double.isNaN(surfaceY) && getY() >= surfaceY - 2.2D) {
            dash = new Vec3(dash.x, Math.min(dash.y, 0.05D), dash.z).normalize();
        }
        setDeltaMovement(getDeltaMovement().scale(0.45D).add(dash.scale(1.45D)));
        return true;
    }

    public boolean canClientFireTorpedo() {
        return clientTorpedoCooldown <= 0 && getTorpedoAmmo() > 0 && getEnergy() >= 5.0F;
    }

    public void markClientTorpedoFired() {
        clientTorpedoCooldown = TORPEDO_COOLDOWN_TICKS;
    }

    public boolean canClientTriggerSonar() {
        return clientSonarCooldown <= 0 && getEnergy() >= 8.0F;
    }

    public void markClientSonarTriggered() {
        clientSonarCooldown = SONAR_COOLDOWN_TICKS;
    }

    public int consumeClientPendingImpact() {
        int v = clientPendingImpactAction;
        clientPendingImpactAction = ACTION_NONE;
        return v;
    }

    public int getClientDashCooldown() { return clientDashCooldown; }
    public int getClientSonarCooldown() { return clientSonarCooldown; }
    public int getPartsMask() { return entityData.get(DATA_PARTS_MASK); }
    public boolean isFullyAssembled() { return (getPartsMask() & FULL_PARTS) == FULL_PARTS; }
    public boolean hasPart(int bit) { return (getPartsMask() & bit) != 0; }
    public float getEnergy() { return entityData.get(DATA_ENERGY); }
    public int getCapacityLevel() { return entityData.get(DATA_CAPACITY_LEVEL); }
    public int getConservationLevel() { return entityData.get(DATA_CONSERVATION_LEVEL); }
    public boolean hasEternalBattery() { return entityData.get(DATA_ETERNAL_BATTERY); }
    public float getMaxEnergy() { return DeviceEnergyHelper.maxEnergyForLevel(getCapacityLevel()); }

    public void setCoreEnchants(int capacityLevel, int conservationLevel) {
        entityData.set(DATA_CAPACITY_LEVEL, Mth.clamp(capacityLevel, 0, 5));
        entityData.set(DATA_CONSERVATION_LEVEL, Mth.clamp(conservationLevel, 0, 5));
    }
    public int getTorpedoAmmo() { return entityData.get(DATA_TORPEDO_AMMO); }
    public boolean isHeadlightOn() { return entityData.get(DATA_HEADLIGHT); }

    public float getHullPitchDeg() {
        return isControlledByLocalInstance() ? localPitchDeg : entityData.get(DATA_HULL_PITCH);
    }

    public float getHullPitchDeg(float partialTick) {
        if (isControlledByLocalInstance()) {
            return Mth.lerp(partialTick, prevLocalPitchDeg, localPitchDeg);
        }
        return Mth.lerp(partialTick, syncedPitchPrev, entityData.get(DATA_HULL_PITCH));
    }

    public float getHullRollDeg() {
        return isControlledByLocalInstance() ? localRollDeg : entityData.get(DATA_HULL_ROLL);
    }

    public float getHullRollDeg(float partialTick) {
        if (isControlledByLocalInstance()) {
            return Mth.lerp(partialTick, prevLocalRollDeg, localRollDeg);
        }
        return Mth.lerp(partialTick, syncedRollPrev, entityData.get(DATA_HULL_ROLL));
    }

    public float getRudderDeg(float partialTick) {
        return Mth.lerp(partialTick, prevLocalRudderDeg, localRudderDeg);
    }

    public float getFinPitchDeg(float partialTick) {
        return Mth.lerp(partialTick, prevLocalFinPitchDeg, localFinPitchDeg);
    }

    public float getPropSpinAngle() { return propSpinAngle; }

    public float getPropSpinAngle(float partialTick) {
        return Mth.lerp(partialTick, prevPropSpinAngle, propSpinAngle);
    }

    public float getEngineSpool() { return engineSpool; }
    public float getYawRate() { return yawRate; }
    public void setFirstPersonClampActive(boolean active) { this.firstPersonClampActive = active; }

    /**
     * Clamps the pilot's look angle to a realistic 180-degree front panoramic cockpit arc
     * (±90 deg yaw relative to the submarine nose, ±52 deg pitch) while in 1st-person view.
     */
    public void clampFirstPersonLook(Player pilot) {
        float relYaw = Mth.wrapDegrees(pilot.getYRot() - this.getYRot());
        float clampedYaw = Mth.clamp(relYaw, -90.0F, 90.0F);
        if (clampedYaw != relYaw) {
            float targetYaw = this.getYRot() + clampedYaw;
            pilot.setYRot(targetYaw);
            pilot.yRotO = targetYaw;
            pilot.setYHeadRot(targetYaw);
        }
        float clampedPitch = Mth.clamp(pilot.getXRot(), -52.0F, 52.0F);
        if (clampedPitch != pilot.getXRot()) {
            pilot.setXRot(clampedPitch);
            pilot.xRotO = clampedPitch;
        }
    }

    @Override
    public void onPassengerTurned(Entity entity) {
        if (firstPersonClampActive && entity instanceof Player pilot && level().isClientSide()) {
            clampFirstPersonLook(pilot);
        }
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    private void addEnergy(float delta) {
        if (hasEternalBattery()) {
            if (getEnergy() < getMaxEnergy()) entityData.set(DATA_ENERGY, getMaxEnergy());
            return;
        }
        float applied = (delta < 0.0F) ? -DeviceEnergyHelper.scaleCost(-delta, getConservationLevel()) : delta;
        entityData.set(DATA_ENERGY, Mth.clamp(getEnergy() + applied, 0.0F, getMaxEnergy()));
    }

    private void updateAssemblyLabel() {
        int c = Integer.bitCount(getPartsMask() & FULL_PARTS);
        if (c < 3) {
            setCustomName(Component.literal(c + " / 3"));
            setCustomNameVisible(true);
        } else {
            setCustomName(null);
            setCustomNameVisible(false);
        }
    }

    public boolean isInOrOnWater() {
        return isInWater() || isUnderWater()
                || level().getFluidState(blockPosition()).is(FluidTags.WATER)
                || level().getFluidState(blockPosition().below()).is(FluidTags.WATER);
    }

    /**
     * Finds the exact Y coordinate of the water surface above or around the submarine,
     * or {@code Double.NaN} if deeply submerged (> 4 blocks below surface) or on dry land.
     */
    public double getWaterSurfaceY() {
        BlockPos base = blockPosition();
        for (int dy = 0; dy <= 4; dy++) {
            BlockPos check = base.above(dy);
            FluidState fs = level().getFluidState(check);
            FluidState above = level().getFluidState(check.above());
            if (fs.is(FluidTags.WATER) && !above.is(FluidTags.WATER)) {
                return check.getY() + fs.getHeight(level(), check);
            }
        }
        return Double.NaN;
    }

    @Override protected void registerGoals() {}
    @Override public boolean removeWhenFarAway(double dist) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public void push(Entity e) {}
    @Override protected void doPush(Entity e) {}
    @Override public void push(double x, double y, double z) {}
    @Override public void knockback(double s, double x, double z) {}
    @Override protected int decreaseAirSupply(int currentAir) { return currentAir; }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunc) {
        if (!hasPassenger(passenger)) return;
        float yawRad = yBodyRot * Mth.DEG_TO_RAD;
        float pitchRad = getHullPitchDeg() * Mth.DEG_TO_RAD;
        double cosP = Mth.cos(pitchRad);
        double sinP = Mth.sin(pitchRad);
        // Seat pilot cleanly inside the enclosed pressurized cockpit canopy (separate from exterior water)
        double fwdDist = 1.82D;
        double fwdX = -Mth.sin(yawRad) * cosP * fwdDist;
        double fwdZ = Mth.cos(yawRad) * cosP * fwdDist;
        double pitchLiftY = -sinP * fwdDist * 0.70D;
        moveFunc.accept(passenger, getX() + fwdX, getY() + 0.90D + pitchLiftY, getZ() + fwdZ);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return new Vec3(getX(), getY() + getBbHeight() + 0.55D, getZ());
    }

    /**
     * Smooth client-authoritative 6-DoF hydrodynamic submarine propulsion.
     * Combines Better Diving / Seamoth 3D look-guided diving with Alex's Caves free-look &amp; waterline buoyancy.
     */
    @Override
    public void travel(Vec3 travelVector) {
        if (!isAlive()) return;
        if (isDisabled()) {
            super.travel(Vec3.ZERO);
            return;
        }
        boolean inWaterNow = isInOrOnWater();
        LivingEntity pilot = getControllingPassenger();

        if (pilot instanceof Player p && isFullyAssembled() && isControlledByLocalInstance()) {
            prevLocalPitchDeg = localPitchDeg;
            prevLocalRollDeg = localRollDeg;
            prevLocalRudderDeg = localRudderDeg;
            prevLocalFinPitchDeg = localFinPitchDeg;

            if (getEnergy() > 0.5F && inWaterNow) {
                boolean boosting = clientBoostHeld && getEnergy() > 1.0F;
                float fwdIn = Math.abs(clientFwd) > 0.01F ? clientFwd : p.zza;
                if (boosting && fwdIn <= 0.01F) fwdIn = 1.0F;
                float strafeIn = Math.abs(clientStrafe) > 0.01F ? clientStrafe : p.xxa;
                boolean thrusting = Math.abs(fwdIn) > 0.01F || Math.abs(strafeIn) > 0.01F || boosting;

                // 1. Heavy submarine yaw steering with inertial lag & free-look deadzone when idling
                float deltaYaw = Mth.wrapDegrees(p.getYRot() - getYRot());
                float targetYawRate;
                if (thrusting) {
                    float maxTurn = boosting ? 5.0F : 3.9F;
                    targetYawRate = Mth.clamp(deltaYaw * 0.16F, -maxTurn, maxTurn);
                } else {
                    float deadzone = 36.0F;
                    if (Math.abs(deltaYaw) > deadzone) {
                        float excess = (Math.abs(deltaYaw) - deadzone) * Math.signum(deltaYaw);
                        targetYawRate = Mth.clamp(excess * 0.11F, -2.8F, 2.8F);
                    } else {
                        targetYawRate = 0.0F;
                    }
                }
                yawRate = Mth.lerp(0.11F, yawRate, targetYawRate);
                float nextYaw = getYRot() + yawRate;
                setYRot(nextYaw);
                // Do NOT overwrite yRotO / yBodyRotO so Minecraft interpolates rotation smoothly every frame
                this.yBodyRot = nextYaw;
                this.yHeadRot = nextYaw;

                // 2. Heavy turbine spool-up delay (0 -> 1 over ~0.9s) before full momentum engages
                boolean anyInput = thrusting || clientVert != 0;
                if (anyInput) {
                    engineSpool = Mth.clamp(engineSpool + (boosting ? 0.055F : 0.032F), 0.0F, 1.0F);
                } else {
                    engineSpool = Math.max(0.0F, engineSpool - 0.045F);
                }
                float spoolCurve = engineSpool * engineSpool * (3.0F - 2.0F * engineSpool);

                // 3. True 3D look-guided pitch when moving forward/reverse; smooth heavy trim leveling
                float targetPitch;
                if (Math.abs(fwdIn) > 0.01F) {
                    float lookPitch = Mth.clamp(p.getXRot(), -42.0F, 42.0F);
                    targetPitch = fwdIn > 0.0F ? lookPitch : Mth.clamp(lookPitch * 0.45F, -18.0F, 18.0F);
                    targetPitch = Mth.clamp(targetPitch - clientVert * 10.0F, -44.0F, 44.0F);
                } else {
                    targetPitch = -clientVert * 14.0F;
                }
                localPitchDeg = Mth.lerp(0.09F, localPitchDeg, targetPitch);

                // 4. Compute 3D hydrodynamic thrust vector scaled by turbine spool-up curve
                float yawRad = nextYaw * Mth.DEG_TO_RAD;
                float pitchRad = localPitchDeg * Mth.DEG_TO_RAD;
                double cosP = Mth.cos(pitchRad);
                Vec3 fwd3D = new Vec3(-Mth.sin(yawRad) * cosP, -Mth.sin(pitchRad), Mth.cos(yawRad) * cosP);
                Vec3 left = new Vec3(Mth.cos(yawRad), 0.0D, Mth.sin(yawRad));

                double spoolScale = 0.16D + 0.84D * spoolCurve;
                double forwardSpeed = (fwdIn >= 0.0F ? (boosting ? 1.42D : 0.82D) : 0.46D) * spoolScale;
                double strafeSpeed = 0.36D * spoolScale;
                double ballastSpeed = 0.40D * (0.25D + 0.75D * spoolCurve);

                Vec3 wish = fwd3D.scale(fwdIn * forwardSpeed)
                        .add(left.scale(strafeIn * strafeSpeed))
                        .add(0.0D, clientVert * ballastSpeed, 0.0D);

                // 4. Archimedes waterline clamping (keeps submarine at natural periscope waterline without popping out)
                double surfaceY = getWaterSurfaceY();
                if (!Double.isNaN(surfaceY)) {
                    double maxHullY = surfaceY - 1.55D;
                    if (getY() > maxHullY && wish.y > 0.0D) {
                        wish = new Vec3(wish.x, 0.0D, wish.z);
                        // Gentle settling back to waterline
                        if (getY() > maxHullY + 0.15D) {
                            wish = wish.add(0.0D, -0.06D, 0.0D);
                        }
                    } else if (getY() > maxHullY - 0.6D && wish.y > 0.0D) {
                        double factor = Mth.clamp((maxHullY - getY()) / 0.6D, 0.0D, 1.0D);
                        wish = new Vec3(wish.x, wish.y * factor, wish.z);
                    }
                    // Auto-level nose near surface so cockpit doesn't pitch into the air
                    if (getY() >= maxHullY - 0.25D && localPitchDeg < 0.0F) {
                        localPitchDeg = Mth.lerp(0.25F, localPitchDeg, 0.0F);
                    }
                }

                // 5. Heavy momentum build-up when thrusting vs long inertial underwater drift when coasting
                Vec3 curVel = getDeltaMovement();
                Vec3 nextVel;
                if (anyInput) {
                    double accelAlpha = boosting ? (0.045D + 0.065D * spoolCurve) : (0.025D + 0.045D * spoolCurve);
                    nextVel = curVel.lerp(wish, accelAlpha);
                } else {
                    // Heavy hull inertial coasting: glides smoothly for several blocks after releasing throttle
                    double bob = Mth.sin(tickCount * 0.07F) * 0.0035D;
                    nextVel = new Vec3(curVel.x * 0.968D, curVel.y * 0.935D + bob, curVel.z * 0.968D);
                    if (nextVel.horizontalDistanceSqr() < 1.0e-5D) {
                        nextVel = new Vec3(0.0D, nextVel.y, 0.0D);
                    }
                }

                // Prevent popping above waterline during coasting/dash
                if (!Double.isNaN(surfaceY) && getY() + nextVel.y > surfaceY - 1.50D && nextVel.y > 0.0D) {
                    nextVel = new Vec3(nextVel.x, Math.max(0.0D, (surfaceY - 1.50D) - getY()) * 0.35D, nextVel.z);
                }

                Vec3 prePos = position();
                setDeltaMovement(nextVel);
                move(MoverType.SELF, nextVel);

                // Hull block-impact damage detection (light scrape, medium bump, heavy boost slam)
                if ((horizontalCollision || verticalCollision) && clientImpactCooldown <= 0) {
                    Vec3 actualMove = position().subtract(prePos);
                    double lostSpeed = nextVel.subtract(actualMove).length();
                    int impactTier = ACTION_NONE;
                    double bounce = 0.0D;
                    if (lostSpeed >= 0.44D) {
                        impactTier = ACTION_IMPACT_HEAVY;
                        bounce = -0.45D;
                    } else if (lostSpeed >= 0.28D) {
                        impactTier = ACTION_IMPACT_MEDIUM;
                        bounce = -0.35D;
                    } else if (lostSpeed >= 0.14D) {
                        impactTier = ACTION_IMPACT_LIGHT;
                        bounce = -0.25D;
                    }
                    if (impactTier != ACTION_NONE) {
                        clientPendingImpactAction = Math.max(clientPendingImpactAction, impactTier);
                        clientImpactCooldown = 12;
                        engineSpool = Math.max(0.0F, engineSpool - (impactTier == ACTION_IMPACT_HEAVY ? 0.55F : 0.25F));
                        setDeltaMovement(nextVel.scale(bounce));
                    }
                }

                // 6. Smooth banking roll, rudder deflection & pectoral diving fins
                float targetRoll = Mth.clamp(-yawRate * 2.8F - strafeIn * 9.0F, -22.0F, 22.0F);
                float targetRudder = Mth.clamp(-yawRate * 6.5F, -32.0F, 32.0F);
                float targetFin = Mth.clamp(localPitchDeg * 0.70F - clientVert * 16.0F, -32.0F, 32.0F);
                localRollDeg = Mth.lerp(0.16F, localRollDeg, targetRoll);
                localRudderDeg = Mth.lerp(0.22F, localRudderDeg, targetRudder);
                localFinPitchDeg = Mth.lerp(0.20F, localFinPitchDeg, targetFin);
            } else {
                // Out of water or out of energy: heavy grounded/sinking feel
                engineSpool = Math.max(0.0F, engineSpool - 0.08F);
                yawRate *= 0.70F;
                double vy = inWaterNow ? -0.02D : Math.max(-0.40D, getDeltaMovement().y - 0.055D);
                Vec3 damp = new Vec3(getDeltaMovement().x * 0.78D, vy, getDeltaMovement().z * 0.78D);
                setDeltaMovement(damp);
                move(MoverType.SELF, damp);
                localPitchDeg = Mth.lerp(0.12F, localPitchDeg, 0.0F);
                localRollDeg = Mth.lerp(0.12F, localRollDeg, 0.0F);
                localRudderDeg = Mth.lerp(0.15F, localRudderDeg, 0.0F);
                localFinPitchDeg = Mth.lerp(0.15F, localFinPitchDeg, 0.0F);
            }
            return;
        }

        // Unpiloted submarine on server: gentle buoyancy/gravity settling
        if (!level().isClientSide() && !isVehicle()) {
            double vy = inWaterNow ? 0.0D : Math.max(-0.35D, getDeltaMovement().y - 0.05D);
            Vec3 damp = new Vec3(getDeltaMovement().x * 0.80D, vy, getDeltaMovement().z * 0.80D);
            setDeltaMovement(damp);
            move(MoverType.SELF, damp);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FALL)) {
            return false;
        }
        if (isDisabled() && !level().isClientSide() && source.getEntity() instanceof Mob attacker && attacker.getTarget() == this) {
            attacker.setTarget(null);
        }
        if (isDisabled() && TeyvatBossesConfig.get().enableDeviceKeepOneHp && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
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
        ejectPassengers();
        if (!level().isClientSide() && level() instanceof ServerLevel sl) {
            clearDynamicLight(sl);
            if (!bypass) {
                List<ItemStack> welded = collectWeldedPartStacks(sl, false);
                DeviceEnergyHelper.explodeAndDropRandomParts(sl, this, welded, 3.0F);
                if (hasEternalBattery() && TeyvatBossesItems.eternalStormBattery() != null) {
                    spawnAtLocation(TeyvatBossesItems.eternalStormBattery());
                }
            } else {
                dropWeldedParts(sl);
            }
        }
        super.die(cause);
    }

    private List<ItemStack> collectWeldedPartStacks(ServerLevel sl, boolean saveHullHp) {
        List<ItemStack> parts = new ArrayList<>(3);
        if (hasPart(PART_HULL) && TeyvatBossesItems.ruinSubHull() != null) {
            ItemStack hullStack = new ItemStack(TeyvatBossesItems.ruinSubHull());
            DeviceEnergyHelper.applyCoreEnchants(sl, hullStack, getCapacityLevel(), getConservationLevel());
            if (saveHullHp) {
                DeviceEnergyHelper.saveHullHealth(hullStack, Math.max(1.0F, getHealth()), getMaxHealth());
            }
            parts.add(hullStack);
        }
        if (hasPart(PART_PROPELLER) && TeyvatBossesItems.ruinSubPropeller() != null) parts.add(new ItemStack(TeyvatBossesItems.ruinSubPropeller()));
        if (hasPart(PART_TORPEDO_POD) && TeyvatBossesItems.ruinSubTorpedoPod() != null) parts.add(new ItemStack(TeyvatBossesItems.ruinSubTorpedoPod()));
        return parts;
    }

    private void dropWeldedParts(ServerLevel sl) {
        for (ItemStack part : collectWeldedPartStacks(sl, true)) {
            spawnAtLocation(part);
        }
        if (hasEternalBattery() && TeyvatBossesItems.eternalStormBattery() != null) spawnAtLocation(TeyvatBossesItems.eternalStormBattery());
    }

    private void playSfx(SoundEvent primary, SoundEvent fallback, float vol, float pitch) {
        SoundEvent ev = primary != null ? primary : fallback;
        level().playSound(null, getX(), getY() + 0.9D, getZ(), ev, SoundSource.PLAYERS, vol, pitch);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        ServerLevel sl = (ServerLevel) level();

        if (player.isShiftKeyDown() && stack.getItem() instanceof PickaxeItem && !isVehicle()) {
            dropWeldedParts(sl);
            playSfx(TeyvatBossesSounds.subBallastHiss(), SoundEvents.NETHERITE_BLOCK_BREAK, 1.2F, 0.95F);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.0D, getZ(), 24, 0.9D, 0.6D, 0.9D, 0.06D);
            clearDynamicLight(sl);
            player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.ruin_sub.disassembled"), true);
            discard();
            return InteractionResult.CONSUME;
        }

        if (!isFullyAssembled()) {
            if (stack.getItem() instanceof RuinSubPartItem part) {
                int bit = part.getPartBit();
                if (!hasPart(bit)) {
                    int next = getPartsMask() | bit;
                    entityData.set(DATA_PARTS_MASK, next);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    pendingPartClankTicks = 14;
                    pendingPartComplete = (next & FULL_PARTS) == FULL_PARTS;
                    updateAssemblyLabel();
                    if (pendingPartComplete) {
                        player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.ruin_sub.assembled"), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.ruin_sub.progress", Integer.bitCount(next & FULL_PARTS), 3), true);
                    }
                    return InteractionResult.CONSUME;
                }
            }
            return InteractionResult.CONSUME;
        }

        if (DeviceEnergyHelper.isEternalBattery(stack)) {
            if (hasEternalBattery()) {
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.eternal_battery.already_installed")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
            entityData.set(DATA_ETERNAL_BATTERY, true);
            entityData.set(DATA_ENERGY, getMaxEnergy());
            playSfx(null, SoundEvents.BEACON_ACTIVATE, 1.1F, 1.30F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0D, getZ(), 28, 0.7D, 0.5D, 0.7D, 0.08D);
            player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.eternal_battery.installed")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResult.CONSUME;
        }
        float fuelGain = DeviceEnergyHelper.getRedstoneFuelValue(stack);
        if (fuelGain > 0.0F && !hasEternalBattery() && getEnergy() < getMaxEnergy() - 0.5F) {
            addEnergy(fuelGain);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            playSfx(TeyvatBossesSounds.subBallastHiss(), SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.25F);
            sl.sendParticles(ParticleTypes.GLOW, getX(), getY() + 1.0D, getZ(), 14, 0.6D, 0.4D, 0.6D, 0.04D);
            return InteractionResult.CONSUME;
        }

        if (stack.is(Items.IRON_INGOT) && getHealth() < getMaxHealth()) {
            heal(40.0F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            playSfx(TeyvatBossesSounds.mechMetalClank(), SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 1.15F);
            if (isDisabled() && getHealth() >= getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
                setDisabled(false);
                sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.15F, 1.25F);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.1D, getZ(), 16, 0.8D, 0.6D, 0.8D, 0.05D);
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.repaired_online")
                        .withStyle(ChatFormatting.GREEN), true);
            }
            return InteractionResult.CONSUME;
        }

        if (stack.is(Items.COPPER_INGOT) && getHealth() < getMaxHealth()) {
            heal(20.0F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            playSfx(TeyvatBossesSounds.mechMetalClank(), SoundEvents.IRON_GOLEM_REPAIR, 0.9F, 1.32F);
            if (isDisabled() && getHealth() >= getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
                setDisabled(false);
                sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.15F, 1.25F);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.1D, getZ(), 16, 0.8D, 0.6D, 0.8D, 0.05D);
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.repaired_online")
                        .withStyle(ChatFormatting.GREEN), true);
            }
            return InteractionResult.CONSUME;
        }

        if (!isVehicle() && !player.isSecondaryUseActive()) {
            if (isDisabled()) {
                int needHp = (int) Math.ceil(getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO);
                player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.vehicle.disabled_board_blocked",
                        (int) Math.ceil(getHealth()), needHp).withStyle(ChatFormatting.RED), true);
                sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.95F, 0.60F);
                return InteractionResult.CONSUME;
            }
            player.startRiding(this);
            playSfx(TeyvatBossesSounds.mechVisorSeal(), SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 0.90F);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public void handlePilotControl(ServerLevel sl, Player pilot, float fwdIn, float strafeIn,
                                   int vertInput, int action, Vec3 aimDir) {
        if (getControllingPassenger() != pilot) return;

        if ((action == ACTION_IMPACT_LIGHT || action == ACTION_IMPACT_MEDIUM || action == ACTION_IMPACT_HEAVY)
                && serverImpactCooldown <= 0 && !sl.noCollision(this, getBoundingBox().inflate(0.35D))) {
            float dmg = (action == ACTION_IMPACT_HEAVY) ? 26.0F : (action == ACTION_IMPACT_MEDIUM ? 12.0F : 4.0F);
            float pitch = (action == ACTION_IMPACT_HEAVY) ? 0.58F : (action == ACTION_IMPACT_MEDIUM ? 0.82F : 1.15F);
            float vol = (action == ACTION_IMPACT_HEAVY) ? 1.45F : (action == ACTION_IMPACT_MEDIUM ? 1.05F : 0.72F);
            serverImpactCooldown = 12;
            hurt(sl.damageSources().flyIntoWall(), dmg);
            playSfx(TeyvatBossesSounds.mechMetalClank(), SoundEvents.ANVIL_LAND, vol, pitch);
            int bubbleCount = (action == ACTION_IMPACT_HEAVY) ? 28 : (action == ACTION_IMPACT_MEDIUM ? 16 : 8);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.0D, getZ(), bubbleCount, 1.1D, 0.7D, 1.1D, 0.12D);
            if (action >= ACTION_IMPACT_MEDIUM) {
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.0D, getZ(),
                        action == ACTION_IMPACT_HEAVY ? 18 : 8, 0.9D, 0.6D, 0.9D, 0.18D);
            }
            if (action == ACTION_IMPACT_HEAVY) {
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.1D, getZ(), 14, 0.8D, 0.5D, 0.8D, 0.05D);
            }
            return;
        }
        if (action == ACTION_DASH && getEnergy() > 1.0F && isInOrOnWater()) {
            serverBoostTicks = 6;
            return;
        }
        if (action == ACTION_SONAR && sonarCooldown <= 0 && getEnergy() >= 8.0F) {
            addEnergy(-8.0F);
            sonarCooldown = SONAR_COOLDOWN_TICKS;
            playSfx(TeyvatBossesSounds.subSonarPing(), SoundEvents.WARDEN_SONIC_BOOM, 1.25F, 1.25F);
            AABB box = getBoundingBox().inflate(24.0D);
            boolean hitAny = false;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                    le -> le.isAlive() && le instanceof Enemy && le != this)) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                if (e.distanceToSqr(this) <= 11.5D * 11.5D) {
                    StavesElementBridge.dealPlayerElementalDamage(e, pilot, "HYDRO", 16.0F, 1.0F, false, 0.15F);
                    Vec3 push = e.position().subtract(position()).normalize();
                    e.push(push.x * 1.2D, 0.28D, push.z * 1.2D);
                    hitAny = true;
                }
            }
            if (hitAny && getTorpedoAmmo() < MAX_TORPEDOES) {
                entityData.set(DATA_TORPEDO_AMMO, Math.min(MAX_TORPEDOES, getTorpedoAmmo() + 1));
            }
            // Visible expanding sonar ring particles
            Vec3 center = position().add(0.0D, 1.3D, 0.0D);
            sl.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y, center.z, 1, 0, 0, 0, 0);
            for (int i = 0; i < 16; i++) {
                double ang = (Math.PI * 2.0D * i) / 16.0D;
                sl.sendParticles(ParticleTypes.BUBBLE_POP,
                        center.x + Math.cos(ang) * 2.8D, center.y, center.z + Math.sin(ang) * 2.8D,
                        1, Math.cos(ang) * 0.25D, 0.02D, Math.sin(ang) * 0.25D, 0.08D);
            }
            return;
        }
        if (action == ACTION_TORPEDO && torpedoCooldown <= 0 && getTorpedoAmmo() > 0 && getEnergy() >= 5.0F) {
            int ammo = getTorpedoAmmo();
            entityData.set(DATA_TORPEDO_AMMO, ammo - 1);
            addEnergy(-5.0F);
            torpedoCooldown = TORPEDO_COOLDOWN_TICKS;

            float rad = yBodyRot * Mth.DEG_TO_RAD;
            Vec3 left = new Vec3(Mth.cos(rad), 0.0D, Mth.sin(rad));
            Vec3 lookDir = aimDir.lengthSqr() > 1e-4D ? aimDir.normalize() : pilot.getLookAngle().normalize();
            Vec3 eyePos = pilot.getEyePosition();
            double side = (ammo % 2 == 0) ? 0.85D : -0.85D;
            Vec3 candidateOrigin = eyePos.add(left.scale(side)).add(lookDir.scale(1.45D)).add(0.0D, -0.25D, 0.0D);
            // Prevent spawning inside seafloor/walls when hovering low over terrain
            HitResult spawnClip = sl.clip(new ClipContext(eyePos, candidateOrigin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 origin = spawnClip.getType() == HitResult.Type.MISS ? candidateOrigin : eyePos.add(lookDir.scale(0.85D));

            // Raycast directly from the pilot's crosshair eye position (with generous server latency fallback)
            LivingEntity lock = findConeTarget(sl, eyePos, lookDir, 44.0D);
            if (lock == null) {
                lock = findConeTargetWithMargin(sl, eyePos, lookDir, 44.0D, 1.25D);
            }
            Vec3 targetPoint;
            if (lock != null) {
                targetPoint = lock.getBoundingBox().getCenter();
            } else {
                Vec3 farEnd = eyePos.add(lookDir.scale(48.0D));
                HitResult hit = sl.clip(new ClipContext(eyePos, farEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(eyePos) >= 6.25D) {
                    targetPoint = hit.getLocation();
                } else {
                    targetPoint = farEnd;
                }
            }
            Vec3 launchDir = targetPoint.subtract(origin);
            launchDir = launchDir.lengthSqr() > 1e-4D ? launchDir.normalize() : lookDir;

            // Pass pilot as owner so player receives XP/kill credit (friendlyToPlayers protects pilot & sub)
            if (lock != null) {
                RuinTorpedoProjectile.launchHoming(sl, pilot, lock, origin, launchDir.scale(1.10D), 20.0F, true);
            } else {
                RuinTorpedoProjectile.launchFreeAim(sl, pilot, origin, launchDir, 20.0F, true);
            }
            sl.sendParticles(ParticleTypes.BUBBLE_POP, origin.x, origin.y, origin.z, 8, 0.25D, 0.25D, 0.25D, 0.06D);
            playSfx(TeyvatBossesSounds.subTorpedoLaunch(), SoundEvents.CROSSBOW_SHOOT, 1.1F, 0.98F + (MAX_TORPEDOES - ammo) * 0.04F);
        }
    }

    public LivingEntity findConeTarget(Level level, Vec3 origin, Vec3 dir, double range) {
        return findConeTargetWithMargin(level, origin, dir, range, 0.75D);
    }

    private LivingEntity findConeTargetWithMargin(Level level, Vec3 origin, Vec3 dir, double range, double margin) {
        Vec3 normDir = dir.normalize();
        Vec3 endPos = origin.add(normDir.scale(range));
        HitResult blockHit = level.clip(new ClipContext(origin, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double maxDistSq = blockHit.getType() != HitResult.Type.MISS
                ? blockHit.getLocation().distanceToSqr(origin) + 1.0D
                : range * range;

        AABB searchBox = new AABB(origin, endPos).inflate(margin + 1.2D);
        LivingEntity bestHostile = null;
        double bestHostileDistSq = maxDistSq;
        LivingEntity bestPassive = null;
        double bestPassiveDistSq = maxDistSq;
        LivingEntity pilot = getControllingPassenger();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, searchBox,
                le -> le.isAlive() && le != this && le != pilot && !(le instanceof Player))) {
            boolean hostile = e instanceof Enemy;
            double effMargin = hostile ? margin : Math.min(margin, 0.35D);
            var hit = e.getBoundingBox().inflate(effMargin).clip(origin, endPos);
            if (hit.isPresent()) {
                double dSq = hit.get().distanceToSqr(origin);
                if (hostile) {
                    if (dSq < bestHostileDistSq) {
                        bestHostileDistSq = dSq;
                        bestHostile = e;
                    }
                } else if (dSq < bestPassiveDistSq) {
                    bestPassiveDistSq = dSq;
                    bestPassive = e;
                }
            }
        }
        return bestHostile != null ? bestHostile : bestPassive;
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && pendingPartClankTicks > 0 && --pendingPartClankTicks == 0 && level() instanceof ServerLevel sl) {
            playSfx(TeyvatBossesSounds.mechMetalClank(), SoundEvents.IRON_DOOR_CLOSE, 1.15F, 1.12F);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.0D, getZ(), 18, 0.8D, 0.5D, 0.8D, 0.05D);
            if (pendingPartComplete) {
                playSfx(TeyvatBossesSounds.subSonarPing(), SoundEvents.BEACON_ACTIVATE, 1.3F, 1.15F);
                pendingPartComplete = false;
            }
        }
        prevPropSpinAngle = propSpinAngle;
        syncedPitchPrev = entityData.get(DATA_HULL_PITCH);
        syncedRollPrev = entityData.get(DATA_HULL_ROLL);

        super.tick();
        setAirSupply(getMaxAirSupply());
        // Keep the pilot dry & seated inside the pressurized cockpit (never enter vanilla swimming pose!)
        if (getFirstPassenger() instanceof Player rider) {
            rider.setSwimming(false);
            rider.setSprinting(false);
            if (rider.isUsingItem()) {
                rider.stopUsingItem();
            }
            if (rider.getPose() == net.minecraft.world.entity.Pose.SWIMMING) {
                rider.setPose(net.minecraft.world.entity.Pose.STANDING);
            }
            rider.setAirSupply(rider.getMaxAirSupply());
            rider.fallDistance = 0.0F;
        }
        double speed = getDeltaMovement().length();
        // Spin gears & propeller during turbine spool-up or forward momentum
        if (isFullyAssembled() && isVehicle() && getEnergy() > 0.1F && (speed > 0.015D || engineSpool > 0.05F)) {
            propSpinAngle += (float) Math.max(speed * 1.85D, engineSpool * 0.42D);
        }

        if (level().isClientSide()) {
            if (clientDashCooldown > 0) clientDashCooldown--;
            if (clientSonarCooldown > 0) clientSonarCooldown--;
            if (clientTorpedoCooldown > 0) clientTorpedoCooldown--;
            if (clientImpactCooldown > 0) clientImpactCooldown--;
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        if (isDisabled()) {
            if (getHealth() >= getMaxHealth() * DeviceEnergyHelper.DISABLED_RECOVERY_RATIO) {
                setDisabled(false);
            } else {
                if (isVehicle()) {
                    for (Entity p : List.copyOf(getPassengers())) {
                        p.stopRiding();
                    }
                }
                if (tickCount % 10 == 0) {
                    sl.sendParticles(isInOrOnWater() ? ParticleTypes.BUBBLE_POP : ParticleTypes.LARGE_SMOKE,
                            getX(), getY() + 1.1D, getZ(), 3, 0.7D, 0.4D, 0.7D, 0.03D);
                }
                if (tickCount % 26 == 0) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0D, getZ(), 4, 0.65D, 0.45D, 0.65D, 0.08D);
                }
            }
        }

        if (sonarCooldown > 0) sonarCooldown--;
        if (torpedoCooldown > 0) torpedoCooldown--;
        if (dashCooldown > 0) dashCooldown--;
        if (serverImpactCooldown > 0) serverImpactCooldown--;

        if (getTorpedoAmmo() < MAX_TORPEDOES) {
            torpedoRegenTicks++;
            if (torpedoRegenTicks >= TORPEDO_REGEN_TICKS) {
                torpedoRegenTicks = 0;
                entityData.set(DATA_TORPEDO_AMMO, getTorpedoAmmo() + 1);
            }
        } else {
            torpedoRegenTicks = 0;
        }

        boolean inWaterNow = isInOrOnWater();
        LivingEntity pilot = getControllingPassenger();
        Player currentPilot = pilot instanceof Player p ? p : null;

        // Cleanly remove submarine-granted Night Vision when pilot dismounts
        if (lastPilot != null && lastPilot != currentPilot && lastPilot.isAlive()) {
            lastPilot.removeEffect(MobEffects.NIGHT_VISION);
        }
        lastPilot = currentPilot;

        if (currentPilot != null && isFullyAssembled()) {
            currentPilot.setAirSupply(currentPilot.getMaxAirSupply());
            boolean autoLight = inWaterNow && getEnergy() > 0.5F;
            if (isHeadlightOn() != autoLight) entityData.set(DATA_HEADLIGHT, autoLight);
            if (inWaterNow) {
                currentPilot.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
                if (autoLight) {
                    currentPilot.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
                    updateDynamicLight(sl);
                } else {
                    currentPilot.removeEffect(MobEffects.NIGHT_VISION);
                    clearDynamicLight(sl);
                }
            } else {
                currentPilot.removeEffect(MobEffects.NIGHT_VISION);
                clearDynamicLight(sl);
            }

            if (serverBoostTicks > 0) {
                serverBoostTicks--;
                if (inWaterNow && getEnergy() > 1.0F) {
                    addEnergy(-0.65F);
                    float rad = yBodyRot * Mth.DEG_TO_RAD;
                    Vec3 fwd = new Vec3(-Mth.sin(rad), 0.0D, Mth.cos(rad));
                    Vec3 tail = position().subtract(fwd.scale(3.2D)).add(0.0D, 1.25D, 0.0D);
                    if (tickCount % 2 == 0) {
                        sl.sendParticles(ParticleTypes.BUBBLE_POP, tail.x, tail.y, tail.z, 8, 0.45D, 0.40D, 0.45D, 0.08D);
                    }
                    if (tickCount % 12 == 0) {
                        playSfx(TeyvatBossesSounds.subBallastHiss(), SoundEvents.DOLPHIN_SPLASH, 0.75F, 1.12F);
                    }
                } else {
                    serverBoostTicks = 0;
                }
            }

            double dx = getX() - prevServerX;
            double dy = getY() - prevServerY;
            double dz = getZ() - prevServerZ;
            double movedSq = dx * dx + dy * dy + dz * dz;
            if (movedSq > 0.002D) {
                if (tickCount % 25 == 0) addEnergy(-0.4F);
                float rad = yBodyRot * Mth.DEG_TO_RAD;
                Vec3 fwd = new Vec3(-Mth.sin(rad), 0.0D, Mth.cos(rad));
                if (tickCount % 3 == 0) {
                    Vec3 tail = position().subtract(fwd.scale(3.3D)).add(0.0D, 1.30D, 0.0D);
                    sl.sendParticles(ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 0, -fwd.x * 0.18D, 0.02D, -fwd.z * 0.18D, 1.0D);
                }
                if (tickCount % 28 == 0) {
                    playSfx(TeyvatBossesSounds.subPropellerHum(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 0.35F, 1.05F);
                }
            }
            float syncedPitch = Mth.clamp((float) (-dy * 68.0D), -42.0F, 42.0F);
            entityData.set(DATA_HULL_PITCH, Mth.lerp(0.22F, entityData.get(DATA_HULL_PITCH), syncedPitch));
        } else {
            serverBoostTicks = 0;
            if (isHeadlightOn()) entityData.set(DATA_HEADLIGHT, false);
            clearDynamicLight(sl);
            entityData.set(DATA_HULL_PITCH, Mth.lerp(0.12F, entityData.get(DATA_HULL_PITCH), 0.0F));
            entityData.set(DATA_HULL_ROLL, Mth.lerp(0.12F, entityData.get(DATA_HULL_ROLL), 0.0F));
        }
        prevServerX = getX();
        prevServerY = getY();
        prevServerZ = getZ();
    }

    private void updateDynamicLight(ServerLevel sl) {
        if ((tickCount & 3) != 0) return;
        float yawRad = yBodyRot * Mth.DEG_TO_RAD;
        float pitchRad = getHullPitchDeg() * Mth.DEG_TO_RAD;
        double cosP = Mth.cos(pitchRad);
        Vec3 fwd = new Vec3(-Mth.sin(yawRad) * cosP, -Mth.sin(pitchRad), Mth.cos(yawRad) * cosP);
        BlockPos target = BlockPos.containing(position().add(fwd.scale(4.5D)).add(0.0D, 1.3D, 0.0D));
        if (target.equals(dynamicLightPos)) return;

        clearDynamicLight(sl);
        BlockState existing = sl.getBlockState(target);
        if (existing.is(Blocks.WATER) && sl.getFluidState(target).isSource()) {
            BlockState lightState = Blocks.LIGHT.defaultBlockState()
                    .setValue(LightBlock.LEVEL, 15)
                    .setValue(LightBlock.WATERLOGGED, true);
            sl.setBlock(target, lightState, 3);
            dynamicLightPos = target;
        }
    }

    private void clearDynamicLight(ServerLevel sl) {
        if (dynamicLightPos != null) {
            BlockState st = sl.getBlockState(dynamicLightPos);
            if (st.is(Blocks.LIGHT)) {
                sl.setBlock(dynamicLightPos,
                        st.getValue(LightBlock.WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                        3);
            }
            dynamicLightPos = null;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && level() instanceof ServerLevel sl) {
            clearDynamicLight(sl);
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PartsMask", getPartsMask());
        tag.putFloat("Energy", getEnergy());
        tag.putInt("CoreCapacity", getCapacityLevel());
        tag.putInt("EnergyConservation", getConservationLevel());
        tag.putBoolean("EternalBattery", hasEternalBattery());
        tag.putInt("TorpedoAmmo", getTorpedoAmmo());
        tag.putBoolean("Headlight", isHeadlightOn());
        tag.putBoolean("VehicleDisabled", isDisabled());
        if (dynamicLightPos != null) {
            tag.putLong("DynamicLightPos", dynamicLightPos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("PartsMask")) entityData.set(DATA_PARTS_MASK, tag.getInt("PartsMask"));
        if (tag.contains("CoreCapacity")) entityData.set(DATA_CAPACITY_LEVEL, Mth.clamp(tag.getInt("CoreCapacity"), 0, 5));
        if (tag.contains("EnergyConservation")) entityData.set(DATA_CONSERVATION_LEVEL, Mth.clamp(tag.getInt("EnergyConservation"), 0, 5));
        if (tag.contains("EternalBattery")) entityData.set(DATA_ETERNAL_BATTERY, tag.getBoolean("EternalBattery"));
        if (tag.contains("Energy")) entityData.set(DATA_ENERGY, Mth.clamp(tag.getFloat("Energy"), 0.0F, getMaxEnergy()));
        if (tag.contains("TorpedoAmmo")) entityData.set(DATA_TORPEDO_AMMO, tag.getInt("TorpedoAmmo"));
        if (tag.contains("Headlight")) entityData.set(DATA_HEADLIGHT, tag.getBoolean("Headlight"));
        if (tag.contains("VehicleDisabled")) entityData.set(DATA_DISABLED, tag.getBoolean("VehicleDisabled"));
        dynamicLightPos = tag.contains("DynamicLightPos") ? BlockPos.of(tag.getLong("DynamicLightPos")) : null;
        updateAssemblyLabel();
    }
}
