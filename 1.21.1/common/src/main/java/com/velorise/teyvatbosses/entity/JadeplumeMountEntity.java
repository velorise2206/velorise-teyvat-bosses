package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.item.JadeplumeCrestItem;
import com.velorise.teyvatbosses.network.JadeplumeMountControlPayload;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.UUID;

/**
 * Ridable high-speed Dendro Raptor Mount tamed directly from subdued {@link JadeplumeTerrorshroomEntity}:
 * <ul>
 *   <li>High-speed terrain traversal ({@code STEP_HEIGHT = 1.75D}) and crisp high raptor jump.</li>
 *   <li>4 Animation-Synced Combat Skills: LMB Tap Peck/Tail Whip, LMB Hold Aimed Spore Barrage,
 *       RMB Tap Furious Charge, RMB Hold 3-Wave Volatile Spore Cloud Nova, plus C-key Activated Overdrive.</li>
 *   <li>Supports 2 riders (owner driver + co-passenger) and Shift+Right-Click packing into {@link JadeplumeCrestItem}.</li>
 * </ul>
 */
public class JadeplumeMountEntity extends PathfinderMob {
    public static final float MAX_STAMINA = 200.0F;

    public static final int ACTION_NONE       = 0;
    public static final int ACTION_PECK       = 1;
    public static final int ACTION_TAIL_WHIP  = 2;
    public static final int ACTION_BARRAGE    = 3;
    public static final int ACTION_CHARGE     = 4;
    public static final int ACTION_SPORE_NOVA = 5;

    // Shared animation-sync constants (used by both server hit-frames and JadeplumeMountRenderer)
    public static final float PECK_CLIP_START_SEC    = 0.65F;
    public static final float PECK_CLIP_SPEED        = 1.60F;
    public static final int   PECK_HIT_TICK          = 11;    // 0.65 + (11/20)*1.60 = 1.53s (rapid_pecks beak impact at 1.55s)
    public static final int   PECK_DURATION_TICKS    = 18;

    public static final float TAIL_WHIP_CLIP_SPEED   = 1.25F;
    public static final int   TAIL_WHIP_HIT_TICK     = 12;    // (12/20)*1.25 = 0.75s (majestic_dance 360 spin sweep)
    public static final int   TAIL_WHIP_DURATION_TICKS = 22;  // 1.375s completes the full 360 spin

    public static final float BARRAGE_CLIP_START_SEC = 0.75F;
    public static final int   BARRAGE_CYCLE_TICKS    = 34;    // 1.70s seamless L-whip -> R-whip loop (0.75s..3.15s)
    public static final float BARRAGE_CLIP_SPEED     = 2.40F / 1.70F;
    public static final int   BARRAGE_WHIP_1_TICK    = 8;     // 1.31s (L whip at 1.30s)
    public static final int   BARRAGE_WHIP_2_TICK    = 25;    // 2.51s (R whip at 2.55s)

    public static final int   CHARGE_WINDUP_TICKS    = 4;
    public static final int   CHARGE_DURATION_TICKS  = 22;

    public static final float NOVA_CLIP_START_SEC    = 2.60F;
    public static final float NOVA_CLIP_SPEED        = 1.80F;
    public static final int   NOVA_ROAR_TICK         = 20;    // 4.40s (skyward roar at 4.45s)
    public static final int   NOVA_WAVE_1_TICK       = 24;    // 4.76s (1st slam at 4.80s)
    public static final int   NOVA_WAVE_2_TICK       = 29;    // 5.21s (2nd slam at 5.20s)
    public static final int   NOVA_WAVE_3_TICK       = 33;    // 5.57s (3rd slam at 5.60s)
    public static final int   NOVA_DURATION_TICKS    = 46;    // 6.74s recovery

    private static final DustParticleOptions DENDRO_DUST_MED   = new DustParticleOptions(new Vector3f(0.24F, 0.96F, 0.40F), 1.35F);
    private static final DustParticleOptions DENDRO_DUST_LARGE = new DustParticleOptions(new Vector3f(0.32F, 1.00F, 0.46F), 1.85F);
    private static final DustParticleOptions OVERDRIVE_DUST_MED   = new DustParticleOptions(new Vector3f(0.82F, 0.38F, 1.00F), 1.35F);
    private static final DustParticleOptions OVERDRIVE_DUST_LARGE = new DustParticleOptions(new Vector3f(0.86F, 0.44F, 1.00F), 1.85F);

    private static final EntityDataAccessor<Boolean> DATA_SPRINTING =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_OVERDRIVE =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ACTION =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STAMINA =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BANK_ROLL =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CHARGE_YAW =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_WALL_CLIMBING =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID ownerUuid;
    private boolean inputSprint = false;
    private boolean inputBarrage = false;
    private int jumpBufferTicks = 0;
    private int jumpCooldown = 0;
    private int overdriveTicks = 0;
    private int peckCooldown = 0;
    private int chargeCooldown = 0;
    private float runMomentum = 0.0F;
    private int novaCooldown = 0;
    private int comboToggle = 0;
    private Vec3 chargeDir = Vec3.ZERO;
    private final java.util.Set<UUID> chargeHitTargets = new java.util.HashSet<>();
    private float prevBankRoll = 0.0F;
    private float localBankRoll = 0.0F;
    private float clientLastYawForBank = 0.0F;
    private float lastYawForBank = 0.0F;
    private float climbPitch = 0.0F;
    private float prevClimbPitch = 0.0F;
    private boolean localWallClimbing = false;

    // Live client-side FK saddle seat state updated every frame by JadeplumeMountRenderer
    private float clientSeatX = 0.0F;
    private float clientSeatY = 3.062F;
    private float clientSeatZ = 0.09375F;
    private float clientCoSeatX = 0.0F;
    private float clientCoSeatY = 2.98F;
    private float clientCoSeatZ = 0.722F;
    private float clientSaddlePitchDeg = 0.0F;
    private float clientSaddleRollDeg = 0.0F;
    private float clientSaddleBodyYaw = 0.0F;
    private final Quaternionf clientSaddleRot = new Quaternionf();
    private long lastClientSaddleSyncMs = 0L;

    public JadeplumeMountEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.addTag("VeloriseInnateChecked");
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                .add(Attributes.STEP_HEIGHT, 1.75D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPRINTING, false);
        builder.define(DATA_OVERDRIVE, false);
        builder.define(DATA_ACTION, ACTION_NONE);
        builder.define(DATA_ACTION_TICKS, 0);
        builder.define(DATA_STAMINA, MAX_STAMINA);
        builder.define(DATA_BANK_ROLL, 0.0F);
        builder.define(DATA_CHARGE_YAW, 0.0F);
        builder.define(DATA_WALL_CLIMBING, false);
    }

    public boolean isSprintingMount() { return entityData.get(DATA_SPRINTING); }
    public boolean isOverdriveActive() { return entityData.get(DATA_OVERDRIVE); }
    public int getActionState() { return entityData.get(DATA_ACTION); }
    public int getActionTicks() { return entityData.get(DATA_ACTION_TICKS); }
    public float getStamina() { return entityData.get(DATA_STAMINA); }
    public void setStamina(float v) { entityData.set(DATA_STAMINA, Mth.clamp(v, 0.0F, MAX_STAMINA)); }
    private boolean isLocallyControlled() {
        return level().isClientSide() && getControllingPassenger() instanceof Player p && p.isLocalPlayer();
    }

    public float getBankRoll() { return isLocallyControlled() ? localBankRoll : entityData.get(DATA_BANK_ROLL); }
    public float getPrevBankRoll() { return prevBankRoll; }
    public boolean isWallClimbing() {
        return level().isClientSide() ? (localWallClimbing || entityData.get(DATA_WALL_CLIMBING)) : entityData.get(DATA_WALL_CLIMBING);
    }
    public float getClimbPitch() { return climbPitch; }
    public float getPrevClimbPitch() { return prevClimbPitch; }

    public void setOwnerUuid(@Nullable UUID id) { this.ownerUuid = id; }
    @Nullable public UUID getOwnerUuid() { return ownerUuid; }
    public boolean isOwnedBy(@Nullable Player p) {
        return p != null && (ownerUuid == null || ownerUuid.equals(p.getUUID()));
    }

    public void setClientSaddleState(float sx, float sy, float sz,
                                     float coX, float coY, float coZ,
                                     float pitchDeg, float rollDeg, float bodyYaw,
                                     Quaternionf saddleRot) {
        this.clientSeatX = sx;
        this.clientSeatY = sy;
        this.clientSeatZ = sz;
        this.clientCoSeatX = coX;
        this.clientCoSeatY = coY;
        this.clientCoSeatZ = coZ;
        this.clientSaddlePitchDeg = pitchDeg;
        this.clientSaddleRollDeg = rollDeg;
        this.clientSaddleBodyYaw = bodyYaw;
        this.clientSaddleRot.set(saddleRot);
        this.lastClientSaddleSyncMs = System.currentTimeMillis();
    }

    public Quaternionf getClientSaddleRot() { return clientSaddleRot; }

    public boolean hasFreshClientSaddleSync() {
        return (System.currentTimeMillis() - this.lastClientSaddleSyncMs) <= 120L;
    }

    public float getClientSeatX() { return clientSeatX; }
    public float getClientSeatY() { return clientSeatY; }
    public float getClientSeatZ() { return clientSeatZ; }
    public float getClientCoSeatX() { return clientCoSeatX; }
    public float getClientCoSeatY() { return clientCoSeatY; }
    public float getClientCoSeatZ() { return clientCoSeatZ; }
    public float getClientSaddlePitchDeg() { return clientSaddlePitchDeg; }
    public float getClientSaddleRollDeg() { return clientSaddleRollDeg; }
    public float getClientSaddleBodyYaw() { return clientSaddleBodyYaw; }

    public void setClientSprint(boolean sprint) {
        this.inputSprint = sprint;
    }

    public void triggerClientJump() {
        this.jumpBufferTicks = 5;
    }

    public String getActiveAnimationClip() {
        int act = getActionState();
        if (act == ACTION_PECK) return "rapid_pecks";
        if (act == ACTION_TAIL_WHIP) return "majestic_dance";
        if (act == ACTION_BARRAGE) return "barrage";
        if (act == ACTION_CHARGE) return "furious_charge";
        if (act == ACTION_SPORE_NOVA) return "volatile_spore_cloud";
        if (isWallClimbing()) {
            return (isSprintingMount() || isOverdriveActive()) ? "furious_charge" : "walk";
        }
        double hSpeed = Math.hypot(getX() - xo, getZ() - zo);
        double motionH = Math.max(hSpeed, getDeltaMovement().horizontalDistance());
        if (motionH > 0.24D || (motionH > 0.13D && (isSprintingMount() || isOverdriveActive()))) {
            return "furious_charge";
        }
        if (motionH > 0.045D) {
            return "walk";
        }
        return "idle";
    }

    @Override public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }
    @Override public boolean removeWhenFarAway(double dist) { return false; }
    @Override public boolean isPushable() { return false; }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (getPassengers().size() >= 2) return false;
        if (getPassengers().isEmpty()) {
            return !(passenger instanceof Player p) || isOwnedBy(p) || p.isCreative();
        }
        return getControllingPassenger() != null;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        Entity first = getFirstPassenger();
        if (first instanceof Player p) {
            return (isOwnedBy(p) || p.isCreative()) ? p : null;
        }
        return first instanceof LivingEntity le ? le : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dims, float scale) {
        return new Vec3(0.0D, 3.142D, 0.09375D);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        if (getControllingPassenger() != null) {
            return 0.0F;
        }
        return super.tickHeadTurn(yRot, animStep);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (!hasPassenger(passenger)) return;
        // Keep positionRider strictly in yaw-only base space matching v6.2 t_saddle reference.
        // Exact per-frame bank roll, wall-climb pitch, and world-space FK torso motion are applied in LivingEntityRendererMixin.
        int seatIdx = getPassengers().indexOf(passenger);
        boolean isCoPassenger = seatIdx > 0;
        double seatH = isCoPassenger ? 2.98D : 3.062D;
        double baseZ = isCoPassenger ? 0.722D : 0.09375D;

        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double cosY = Mth.cos(yawRad);
        double sinY = Mth.sin(yawRad);
        // R_y(180 - yBodyRot) * (0, seatH, baseZ)
        double wx = baseZ * sinY;
        double wz = -baseZ * cosY;

        double riderSitOffset = 0.68D;
        callback.accept(passenger, getX() + wx, getY() + seatH - riderSitOffset, getZ() + wz);
        clampPassengerBody(passenger);
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        clampPassengerBody(passenger);
    }

    private void clampPassengerBody(Entity passenger) {
        passenger.setYBodyRot(this.yBodyRot);
        if (passenger instanceof LivingEntity le) {
            le.yBodyRotO = this.yBodyRotO;
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        inputSprint = inputBarrage = false;
        localWallClimbing = false;
        entityData.set(DATA_SPRINTING, false);
        entityData.set(DATA_WALL_CLIMBING, false);
        if (getActionState() == ACTION_BARRAGE || getActionState() == ACTION_CHARGE) {
            setAction(ACTION_NONE);
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double rightX = Mth.cos(yawRad);
        double rightZ = Mth.sin(yawRad);
        for (double s : new double[]{1.55D, -1.55D}) {
            double tx = getX() + rightX * s;
            double tz = getZ() + rightZ * s;
            BlockPos bp = BlockPos.containing(tx, getY() + 0.5D, tz);
            if (!level().getBlockState(bp).isSuffocating(level(), bp)
                    && !level().getBlockState(bp.above()).isSuffocating(level(), bp.above())) {
                return new Vec3(tx, getY() + 0.25D, tz);
            }
        }
        return new Vec3(getX(), getY() + 1.6D, getZ());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);

        // Shift + Right-Click with empty hand packs into JadeplumeCrestItem
        if (player.isShiftKeyDown() && stack.isEmpty()) {
            if (isOwnedBy(player) || player.isCreative()) {
                ItemStack crest = JadeplumeCrestItem.packFromMount(this);
                if (!player.getInventory().add(crest)) {
                    player.drop(crest, false);
                }
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.2F);
                discard();
                return InteractionResult.CONSUME;
            }
        }

        // Feed food, mushrooms, moss, or bonemeal to heal
        FoodProperties food = stack.get(DataComponents.FOOD);
        if ((food != null || isDendroHealItem(stack)) && getHealth() < getMaxHealth()) {
            if (level() instanceof ServerLevel sl) {
                float healAmt = food != null ? Math.max(12.0F, food.nutrition() * 5.0F) : 35.0F;
                heal(healAmt);
                if (!player.isCreative()) stack.shrink(1);
                sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.8D, getZ(), 6, 0.5D, 0.4D, 0.5D, 0.02D);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1.0F, 1.0F);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.SUCCESS;
        }

        if (!isVehicle()) {
            if (!isOwnedBy(player) && !player.isCreative()) {
                player.displayClientMessage(
                        Component.translatable("message.velorise_teyvat_bosses.jadeplume_mount.not_owner")
                                .withStyle(ChatFormatting.RED),
                        true);
                return InteractionResult.CONSUME;
            }
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        if (getPassengers().size() < 2 && getControllingPassenger() != null) {
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    private static boolean isDendroHealItem(ItemStack s) {
        return s.is(Items.RED_MUSHROOM) || s.is(Items.BROWN_MUSHROOM)
                || s.is(Items.MOSS_BLOCK) || s.is(Items.BONE_MEAL) || s.is(Items.SWEET_BERRIES);
    }

    private void setAction(int act) {
        entityData.set(DATA_ACTION, act);
        entityData.set(DATA_ACTION_TICKS, 0);
    }

    private DustParticleOptions themeDustMed() {
        return isOverdriveActive() ? OVERDRIVE_DUST_MED : DENDRO_DUST_MED;
    }

    private DustParticleOptions themeDustLarge() {
        return isOverdriveActive() ? OVERDRIVE_DUST_LARGE : DENDRO_DUST_LARGE;
    }

    public void handleControlAction(int action, ServerPlayer player) {
        if (getControllingPassenger() != player) return;
        switch (action) {
            case JadeplumeMountControlPayload.ACTION_JUMP -> {
                this.jumpBufferTicks = 5;
                if ((onGround() || isInWater()) && jumpCooldown <= 0) {
                    setDeltaMovement(getDeltaMovement().x, 0.82D, getDeltaMovement().z);
                    hasImpulse = true;
                    setOnGround(false);
                    jumpCooldown = 8;
                    jumpBufferTicks = 0;
                    if (level() instanceof ServerLevel sl) {
                        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.85F, 1.35F);
                        sl.sendParticles(themeDustMed(), getX(), getY() + 0.25D, getZ(), 10, 0.65D, 0.1D, 0.65D, 0.04D);
                    }
                }
            }
            case JadeplumeMountControlPayload.ACTION_SPRINT_START -> inputSprint = true;
            case JadeplumeMountControlPayload.ACTION_SPRINT_STOP -> inputSprint = false;
            case JadeplumeMountControlPayload.ACTION_LMB_PECK -> tryMeleeCleave(player);
            case JadeplumeMountControlPayload.ACTION_BARRAGE_START -> {
                inputBarrage = true;
                if (getStamina() >= 14.0F && getActionState() == ACTION_NONE) {
                    setAction(ACTION_BARRAGE);
                }
            }
            case JadeplumeMountControlPayload.ACTION_BARRAGE_STOP -> {
                inputBarrage = false;
                if (getActionState() == ACTION_BARRAGE) {
                    setAction(ACTION_NONE);
                }
            }
            case JadeplumeMountControlPayload.ACTION_RMB_CHARGE -> tryFuriousCharge(player);
            case JadeplumeMountControlPayload.ACTION_RMB_SPORE_NOVA -> trySporeNova(player);
            case JadeplumeMountControlPayload.ACTION_OVERDRIVE -> tryActivatedOverdrive(player);
            default -> {}
        }
    }

    private float damageMult() {
        return isOverdriveActive() ? 1.30F : 1.0F;
    }

    private void tryMeleeCleave(ServerPlayer player) {
        if (peckCooldown > 0 || getActionState() != ACTION_NONE) return;
        boolean tailWhip = (comboToggle++ % 2 == 1);
        peckCooldown = tailWhip ? TAIL_WHIP_DURATION_TICKS : PECK_DURATION_TICKS;
        setAction(tailWhip ? ACTION_TAIL_WHIP : ACTION_PECK);
        if (level() instanceof ServerLevel sl) {
            // Subtle windup rustle only — damage & impact VFX fire on the exact animation hit frame!
            sl.playSound(null, getX(), getY() + 1.1D, getZ(), SoundEvents.AZALEA_LEAVES_STEP,
                    SoundSource.NEUTRAL, 0.9F, tailWhip ? 0.95F : 1.35F);
        }
    }

    private void executePeckImpact(ServerLevel sl, ServerPlayer player) {
        float dmg = 12.0F * damageMult();
        double radius = 4.2D;
        Vec3 forward = Vec3.directionFromRotation(0.0F, yBodyRot);
        Vec3 center = position().add(forward.scale(3.6D));
        AABB box = new AABB(center.x - radius, center.y - 1.5D, center.z - radius,
                center.x + radius, center.y + 3.0D, center.z + radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != this && !hasPassenger(t) && t.isAlive())) {
            if (e.position().distanceTo(center) <= radius) {
                StavesElementBridge.dealPlayerElementalDamage(e, player, "DENDRO", dmg, 1.0F, false, 0.25F);
                Vec3 push = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                if (push.lengthSqr() > 1.0E-4D) {
                    push = push.normalize().scale(0.65D);
                    e.push(push.x, 0.30D, push.z);
                }
                sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * 0.6D, e.getZ(), 10, 0.4D, 0.3D, 0.4D, 0.14D);
            }
        }
        sl.playSound(null, center.x, center.y + 1.0D, center.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1.25F, 1.35F);
        sl.playSound(null, center.x, center.y + 1.0D, center.z, SoundEvents.PHANTOM_BITE, SoundSource.NEUTRAL, 1.05F, 0.82F);
        sl.playSound(null, center.x, center.y + 1.0D, center.z, SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.NEUTRAL, 1.10F, 0.88F);
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y + 0.85D, center.z, 2, 0.45D, 0.15D, 0.45D, 0.0D);
        sl.sendParticles(themeDustLarge(), center.x, center.y + 0.65D, center.z, 24, 1.35D, 0.35D, 1.35D, 0.08D);
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.80D, center.z, 14, 1.25D, 0.35D, 1.25D, 0.06D);
        sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, center.x, center.y + 0.90D, center.z, 16, 1.40D, 0.45D, 1.40D, 0.06D);
    }

    private void executeTailWhipImpact(ServerLevel sl, ServerPlayer player) {
        float dmg = 15.0F * damageMult();
        double radius = 4.8D;
        Vec3 center = position();
        AABB box = new AABB(center.x - radius, center.y - 1.5D, center.z - radius,
                center.x + radius, center.y + 3.0D, center.z + radius);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != this && !hasPassenger(t) && t.isAlive())) {
            if (e.position().distanceTo(center) <= radius) {
                StavesElementBridge.dealPlayerElementalDamage(e, player, "DENDRO", dmg, 1.0F, false, 0.25F);
                Vec3 push = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                if (push.lengthSqr() > 1.0E-4D) {
                    push = push.normalize().scale(0.95D);
                    e.push(push.x, 0.34D, push.z);
                }
            }
        }
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1.25F, 0.72F);
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 1.05F, 1.25F);
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.20F, 0.90F);
        spawnDendroRing(sl, 4.4D, 28);
        for (int i = 0; i < 4; i++) {
            double ang = (Math.PI * 0.5D) * i;
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    getX() + Math.cos(ang) * 2.8D, getY() + 0.95D, getZ() + Math.sin(ang) * 2.8D,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void tryFuriousCharge(ServerPlayer player) {
        if (chargeCooldown > 0 || getStamina() < 28.0F || getActionState() != ACTION_NONE) return;
        setStamina(getStamina() - 28.0F);
        chargeCooldown = 34;
        float cYaw = player.getYRot();
        entityData.set(DATA_CHARGE_YAW, cYaw);
        chargeDir = Vec3.directionFromRotation(0.0F, cYaw);
        chargeHitTargets.clear();
        setAction(ACTION_CHARGE);
        if (level() instanceof ServerLevel sl) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 1.05F, 1.35F);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.10F, 1.15F);
            spawnDendroRing(sl, 2.2D, 16);
        }
    }

    private void trySporeNova(ServerPlayer player) {
        if (novaCooldown > 0 || getStamina() < 45.0F || getActionState() != ACTION_NONE) return;
        setStamina(getStamina() - 45.0F);
        novaCooldown = 62;
        setAction(ACTION_SPORE_NOVA);
        if (level() instanceof ServerLevel sl) {
            // Charge-up audio only — the 3 shockwaves detonate on NOVA_WAVE_1/2/3_TICK in sync with the animation!
            sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.15F, 0.85F);
            sl.playSound(null, getX(), getY() + 1.2D, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 0.95F);
        }
    }

    private void executeSporeNovaWave(ServerLevel sl, ServerPlayer player, int waveIdx) {
        float dmg = 9.0F * damageMult();
        double rad = (waveIdx == 1) ? 5.2D : (waveIdx == 2 ? 6.4D : 7.6D);
        AABB box = getBoundingBox().inflate(rad, 3.0D, rad);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != this && !hasPassenger(t) && t.isAlive())) {
            if (e.distanceTo(this) <= rad) {
                StavesElementBridge.dealPlayerElementalDamage(e, player, "DENDRO", dmg, 1.0F, false, 0.30F);
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                Vec3 push = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                if (push.lengthSqr() > 1.0E-4D) {
                    double kb = (waveIdx == 3) ? 1.25D : 0.72D;
                    push = push.normalize().scale(kb);
                    e.push(push.x, (waveIdx == 3) ? 0.44D : 0.28D, push.z);
                }
            }
        }
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 1.25F, 0.82F + waveIdx * 0.08F);
        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.MOSS_BREAK, SoundSource.NEUTRAL, 1.30F, 0.80F);
        if (waveIdx == 3) {
            sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.85F, 1.20F);
            sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.9D, getZ(), 5, 2.4D, 0.4D, 2.4D, 0.0D);
        }
        spawnDendroRing(sl, rad, 32);
    }

    private void spawnDendroRing(ServerLevel sl, double radius, int points) {
        DustParticleOptions dust = themeDustLarge();
        for (int i = 0; i < points; i++) {
            double ang = (Math.PI * 2.0D * i) / points;
            double px = getX() + Math.cos(ang) * radius;
            double pz = getZ() + Math.sin(ang) * radius;
            sl.sendParticles(dust, px, getY() + 0.55D, pz, 2, 0.20D, 0.18D, 0.20D, 0.03D);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, px, getY() + 0.85D, pz, 2, 0.28D, 0.25D, 0.28D, 0.05D);
            if (i % 2 == 0) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, px, getY() + 0.65D, pz, 1, 0.20D, 0.20D, 0.20D, 0.04D);
            }
        }
    }

    private void tryActivatedOverdrive(ServerPlayer player) {
        if (overdriveTicks > 0 || getStamina() < 60.0F) return;
        setStamina(getStamina() - 60.0F);
        overdriveTicks = 240; // 12 seconds
        entityData.set(DATA_OVERDRIVE, true);
        if (level() instanceof ServerLevel sl) {
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.NEUTRAL, 0.65F, 1.75F);
            sl.playSound(null, getX(), getY() + 1.5D, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.2F, 1.3F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.6D, getZ(), 32, 1.2D, 0.9D, 1.2D, 0.18D);
            spawnDendroRing(sl, 3.2D, 24);
        }
        player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.jadeplume_mount.overdrive")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    @Override
    public void tick() {
        prevBankRoll = getBankRoll();
        prevClimbPitch = climbPitch;
        super.tick();
        float targetClimbPitch = isWallClimbing() ? 74.0F : 0.0F;
        climbPitch = Mth.lerp(0.26F, climbPitch, targetClimbPitch);
        if (Math.abs(climbPitch) < 0.1F && targetClimbPitch == 0.0F) {
            climbPitch = 0.0F;
        }

        if (level().isClientSide()) {
            if (isOverdriveActive() && tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        getX() + (random.nextDouble() - 0.5D) * 1.4D,
                        getY() + 0.6D + random.nextDouble() * 1.4D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.4D,
                        0.0D, 0.04D, 0.0D);
                if (tickCount % 4 == 0) {
                    level().addParticle(OVERDRIVE_DUST_MED,
                            getX() + (random.nextDouble() - 0.5D) * 1.6D,
                            getY() + 0.5D + random.nextDouble() * 1.2D,
                            getZ() + (random.nextDouble() - 0.5D) * 1.6D,
                            0.0D, 0.02D, 0.0D);
                }
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        if (peckCooldown > 0) peckCooldown--;
        if (chargeCooldown > 0) chargeCooldown--;
        if (novaCooldown > 0) novaCooldown--;
        if (overdriveTicks > 0) {
            overdriveTicks--;
            if (overdriveTicks == 0) entityData.set(DATA_OVERDRIVE, false);
        }

        // Detect vertical wall climbing on server (for multiplayer sync, sounds & stamina)
        boolean serverClimbing = isVehicle()
                && getActionState() == ACTION_NONE
                && !onGround()
                && (getY() - yo > 0.04D || getDeltaMovement().y > 0.04D)
                && hasWallBlockAhead(false);
        entityData.set(DATA_WALL_CLIMBING, serverClimbing);
        if (serverClimbing && tickCount % 5 == 0) {
            sl.playSound(null, getX(), getY() + 0.5D, getZ(), SoundEvents.MOSS_STEP, SoundSource.NEUTRAL, 1.05F, 0.92F);
            sl.playSound(null, getX(), getY() + 0.5D, getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.NEUTRAL, 0.36F, 0.98F);
        }

        // Smooth banking roll when turning at speed (zeroed while climbing vertical walls)
        float yawDelta = Mth.wrapDegrees(yBodyRot - lastYawForBank);
        lastYawForBank = yBodyRot;
        double hSpeed = getDeltaMovement().horizontalDistance();
        float targetBank = (!serverClimbing && hSpeed > 0.12D) ? Mth.clamp(-yawDelta * 2.2F, -18.0F, 18.0F) : 0.0F;
        entityData.set(DATA_BANK_ROLL, Mth.lerp(0.22F, getBankRoll(), targetBank));

        boolean sprintingNow = inputSprint && hSpeed > 0.08D && getStamina() > 2.0F;
        entityData.set(DATA_SPRINTING, sprintingNow);

        // Stamina consumption / regen
        if (sprintingNow && getActionState() != ACTION_CHARGE) {
            setStamina(getStamina() - 0.45F);
        } else if (getActionState() != ACTION_BARRAGE && getActionState() != ACTION_CHARGE) {
            setStamina(getStamina() + (isOverdriveActive() ? 1.4F : 0.95F));
        }

        // Active skill ticks (all damage & VFX synced 1:1 to animation impact frames)
        int act = getActionState();
        int ticks = getActionTicks() + 1;
        entityData.set(DATA_ACTION_TICKS, ticks);

        LivingEntity rider = getControllingPassenger();
        if (act == ACTION_PECK) {
            if (ticks == PECK_HIT_TICK && rider instanceof ServerPlayer sp) {
                executePeckImpact(sl, sp);
            }
            if (ticks >= PECK_DURATION_TICKS) {
                setAction(ACTION_NONE);
            }
        } else if (act == ACTION_TAIL_WHIP) {
            if (ticks == TAIL_WHIP_HIT_TICK && rider instanceof ServerPlayer sp) {
                executeTailWhipImpact(sl, sp);
            }
            if (ticks >= TAIL_WHIP_DURATION_TICKS) {
                setAction(ACTION_NONE);
            }
        } else if (act == ACTION_SPORE_NOVA) {
            if (ticks < NOVA_WAVE_1_TICK && ticks % 2 == 0) {
                // Swirling inward charge-up vortex
                double ang = ticks * 0.55D;
                double r = 3.2D * (1.0D - (ticks / (double) NOVA_WAVE_1_TICK) * 0.55D);
                for (int k = 0; k < 3; k++) {
                    double a = ang + k * (Math.PI * 2.0D / 3.0D);
                    sl.sendParticles(themeDustMed(),
                            getX() + Math.cos(a) * r, getY() + 0.6D + (ticks * 0.06D), getZ() + Math.sin(a) * r,
                            2, 0.15D, 0.15D, 0.15D, 0.02D);
                }
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 1.5D, getZ(), 6, 1.8D, 0.6D, 1.8D, 0.04D);
            }
            if (ticks == NOVA_ROAR_TICK) {
                sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.PHANTOM_AMBIENT, SoundSource.NEUTRAL, 1.25F, 1.45F);
                sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.20F, 0.95F);
                sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.15F, 1.25F);
            }
            if (rider instanceof ServerPlayer sp) {
                if (ticks == NOVA_WAVE_1_TICK) executeSporeNovaWave(sl, sp, 1);
                else if (ticks == NOVA_WAVE_2_TICK) executeSporeNovaWave(sl, sp, 2);
                else if (ticks == NOVA_WAVE_3_TICK) executeSporeNovaWave(sl, sp, 3);
            }
            if (ticks >= NOVA_DURATION_TICKS) {
                setAction(ACTION_NONE);
            }
        } else if (act == ACTION_CHARGE) {
            if (ticks < CHARGE_WINDUP_TICKS) {
                // Brief crouch/gather before explosive dash
                sl.sendParticles(themeDustMed(), getX(), getY() + 0.35D, getZ(), 8, 0.9D, 0.15D, 0.9D, 0.05D);
            } else {
                // Controlling client executes the actual forward dash movement in travel();
                // keep server heading aligned and only move server-side if no player is riding.
                chargeDir = Vec3.directionFromRotation(0.0F, yBodyRot);
                if (!(rider instanceof ServerPlayer)) {
                    double spd = isOverdriveActive() ? 1.12D : 0.92D;
                    setDeltaMovement(chargeDir.x * spd, getDeltaMovement().y, chargeDir.z * spd);
                    move(MoverType.SELF, getDeltaMovement());
                }

                // Lush flanking Dendro wind-rush trail every tick
                Vec3 side = new Vec3(-chargeDir.z, 0.0D, chargeDir.x).scale(1.05D);
                sl.sendParticles(themeDustMed(), getX() + side.x, getY() + 0.75D, getZ() + side.z, 2, 0.12D, 0.20D, 0.12D, 0.03D);
                sl.sendParticles(themeDustMed(), getX() - side.x, getY() + 0.75D, getZ() - side.z, 2, 0.12D, 0.20D, 0.12D, 0.03D);
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.85D, getZ(), 4, 0.7D, 0.35D, 0.7D, 0.04D);
                if (ticks % 2 == 0) {
                    sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX() - chargeDir.x * 0.8D, getY() + 0.2D, getZ() - chargeDir.z * 0.8D,
                            2, 0.35D, 0.08D, 0.35D, 0.02D);
                }
                if (ticks % 4 == 0) {
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.MOSS_STEP, SoundSource.NEUTRAL, 1.20F, 0.95F);
                    sl.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_STEP, SoundSource.NEUTRAL, 0.55F, 1.00F);
                }
                if (rider instanceof ServerPlayer sp) {
                    float dmg = 16.0F * damageMult();
                    AABB box = getBoundingBox().inflate(2.2D, 1.0D, 2.2D);
                    boolean hitAny = false;
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                            t -> t != this && !hasPassenger(t) && t.isAlive())) {
                        if (!chargeHitTargets.add(e.getUUID())) continue;
                        StavesElementBridge.dealPlayerElementalDamage(e, sp, "DENDRO", dmg, 1.0F, false, 0.25F);
                        e.push(chargeDir.x * 1.15D, 0.38D, chargeDir.z * 1.15D);
                        sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * 0.6D, e.getZ(), 10, 0.4D, 0.3D, 0.4D, 0.14D);
                        hitAny = true;
                    }
                    if (hitAny) {
                        sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.PHANTOM_BITE, SoundSource.NEUTRAL, 1.05F, 0.85F);
                        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + chargeDir.x * 1.2D, getY() + 1.0D, getZ() + chargeDir.z * 1.2D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
            if (ticks >= CHARGE_DURATION_TICKS) {
                chargeHitTargets.clear();
                setAction(ACTION_NONE);
            }
        } else if (act == ACTION_BARRAGE) {
            if (!inputBarrage || getStamina() < 14.0F || !(rider instanceof ServerPlayer sp)) {
                setAction(ACTION_NONE);
            } else {
                int tMod = (ticks - 1) % BARRAGE_CYCLE_TICKS;
                if (tMod == BARRAGE_WHIP_1_TICK || tMod == BARRAGE_WHIP_2_TICK) {
                    setStamina(getStamina() - 14.0F);
                    Vec3 look = sp.getLookAngle().normalize();
                    double mx = getX() + look.x * 3.1D;
                    double my = getY() + 4.08D;
                    double mz = getZ() + look.z * 3.1D;
                    for (int i = -1; i <= 1; i++) {
                        JadeplumeSporeProjectileEntity proj = new JadeplumeSporeProjectileEntity(
                                TeyvatBossesEntities.jadeplumeSpore(), sl, sp, false);
                        proj.setPos(mx, my, mz);
                        Vec3 dir = look.yRot((float) Math.toRadians(i * 7.5D));
                        proj.setDeltaMovement(dir.scale(1.18D));
                        sl.addFreshEntity(proj);
                    }
                    sl.playSound(null, mx, my, mz, SoundEvents.BREEZE_SHOOT, SoundSource.NEUTRAL, 0.95F, 1.30F);
                    sl.playSound(null, mx, my, mz, SoundEvents.SHULKER_SHOOT, SoundSource.NEUTRAL, 0.80F, 1.35F);
                    sl.sendParticles(themeDustMed(), mx, my, mz, 14, 0.55D, 0.35D, 0.55D, 0.06D);
                    sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, mx, my, mz, 10, 0.65D, 0.35D, 0.65D, 0.05D);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, mx, my, mz, 8, 0.50D, 0.30D, 0.50D, 0.05D);
                }
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity rider = getControllingPassenger();
        if (isAlive() && rider instanceof Player player) {
            float yaw = player.getYRot();
            this.setYRot(yaw);
            this.yRotO = this.getYRot();
            this.yBodyRot = Mth.rotLerp(0.32F, this.yBodyRot, yaw);
            this.yHeadRot = yaw;
            if (level().isClientSide()) {
                float cYawDelta = Mth.wrapDegrees(this.yBodyRot - clientLastYawForBank);
                clientLastYawForBank = this.yBodyRot;
                double cHSpeed = Math.hypot(getX() - xo, getZ() - zo);
                float targetBank = (!localWallClimbing && cHSpeed > 0.10D) ? Mth.clamp(-cYawDelta * 2.2F, -18.0F, 18.0F) : 0.0F;
                localBankRoll = Mth.lerp(0.24F, localBankRoll, targetBank);
            }

            float fwd = player.zza;
            float strafe = player.xxa * 0.55F;
            if (fwd < 0.0F) fwd *= 0.45F;

            int act = getActionState();
            boolean inHeavySkill = (act == ACTION_SPORE_NOVA || act == ACTION_BARRAGE);
            boolean inMeleeSkill = (act == ACTION_PECK || act == ACTION_TAIL_WHIP);
            boolean inSkillSlow = (act != ACTION_NONE && act != ACTION_CHARGE);
            boolean wantsMove = Math.abs(fwd) > 0.05F || Math.abs(strafe) > 0.05F;

            // Momentum ramp-up (slow start -> full stride) and immediate braking when casting skills
            if (inSkillSlow) {
                runMomentum = Math.max(0.0F, runMomentum - 0.16F);
            } else if (wantsMove) {
                float ramp = (inputSprint && getStamina() > 2.0F) ? 0.052F : 0.038F;
                runMomentum = Math.min(1.0F, runMomentum + ramp);
            } else {
                runMomentum = Math.max(0.0F, runMomentum - 0.075F);
            }
            float mCurve = runMomentum * runMomentum * (3.0F - 2.0F * runMomentum);

            double baseSpd = isOverdriveActive() ? 0.39D : 0.30D;
            double targetSpd = (!inSkillSlow && inputSprint && getStamina() > 2.0F) ? baseSpd * 1.32D : baseSpd;
            double speed = targetSpd * (0.28D + 0.72D * mCurve);
            if (inHeavySkill) {
                speed = baseSpd * 0.10D;
            } else if (inMeleeSkill) {
                speed = baseSpd * 0.18D;
            }
            this.setSpeed((float) speed);

            if (jumpCooldown > 0) jumpCooldown--;
            if (jumpBufferTicks > 0) jumpBufferTicks--;
            if (!inSkillSlow && act != ACTION_CHARGE && jumpBufferTicks > 0 && (onGround() || isInWater() || localWallClimbing) && jumpCooldown <= 0) {
                Vec3 dm = getDeltaMovement();
                if (localWallClimbing) {
                    Vec3 back = Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(-0.35D);
                    setDeltaMovement(back.x, 0.72D, back.z);
                    localWallClimbing = false;
                } else {
                    setDeltaMovement(dm.x, 0.82D, dm.z);
                }
                this.hasImpulse = true;
                this.setOnGround(false);
                this.jumpCooldown = 8;
                this.jumpBufferTicks = 0;
            }

            if (act == ACTION_CHARGE) {
                int actTicks = getActionTicks();
                if (actTicks < CHARGE_WINDUP_TICKS) {
                    runMomentum = 0.0F;
                    float lockedYaw = entityData.get(DATA_CHARGE_YAW);
                    this.setYRot(lockedYaw);
                    this.yBodyRot = Mth.rotLerp(0.45F, this.yBodyRot, lockedYaw);
                    Vec3 cur = getDeltaMovement();
                    setDeltaMovement(cur.x * 0.35D, cur.y, cur.z * 0.35D);
                    super.travel(new Vec3(0.0D, travelVector.y, 0.0D));
                } else {
                    runMomentum = 1.0F;
                    float steerYaw = Mth.rotLerp(0.10F, this.yBodyRot, player.getYRot());
                    this.setYRot(steerYaw);
                    this.yRotO = steerYaw;
                    this.yBodyRot = steerYaw;
                    this.yHeadRot = steerYaw;
                    Vec3 dashDir = Vec3.directionFromRotation(0.0F, steerYaw);
                    double spd = isOverdriveActive() ? 1.12D : 0.92D;
                    double curVy = getDeltaMovement().y;
                    double nextVy = onGround() ? Math.min(curVy, -0.04D) : Math.max(curVy - 0.08D, -1.6D);
                    setDeltaMovement(dashDir.x * spd, nextVy, dashDir.z * spd);
                    move(MoverType.SELF, getDeltaMovement());
                    calculateEntityAnimation(false);
                }
                return;
            }

            if (inSkillSlow) {
                // Strongly damp residual horizontal inertia so the mount plants its feet instead of skating during attacks
                Vec3 cur = getDeltaMovement();
                double damp = inHeavySkill ? 0.32D : 0.45D;
                setDeltaMovement(cur.x * damp, cur.y, cur.z * damp);
                super.travel(new Vec3(strafe * 0.25F, travelVector.y, fwd * 0.25F));
                return;
            }

            // Vertical wall climbing on walls >= 2 blocks tall when pushing forward
            boolean pushingWall = fwd > 0.10F && !inSkillSlow && act != ACTION_CHARGE;
            boolean tallWallAhead = pushingWall && hasWallBlockAhead(true);
            boolean anyWallAhead = pushingWall && hasWallBlockAhead(false);
            if (tallWallAhead || (localWallClimbing && anyWallAhead)) {
                localWallClimbing = true;
                Vec3 forwardDir = Vec3.directionFromRotation(0.0F, this.yBodyRot);
                Vec3 rightDir = new Vec3(-forwardDir.z, 0.0D, forwardDir.x);
                double climbVy = (inputSprint && getStamina() > 2.0F) ? 0.32D : 0.24D;
                if (isOverdriveActive()) climbVy *= 1.20D;
                // Cresting top ledge: only lower wall block remains -> boost up & forward onto the ledge
                if (!tallWallAhead) {
                    setDeltaMovement(
                            forwardDir.x * 0.48D + rightDir.x * strafe * 0.25D,
                            0.36D,
                            forwardDir.z * 0.48D + rightDir.z * strafe * 0.25D
                    );
                } else {
                    setDeltaMovement(
                            forwardDir.x * 0.22D + rightDir.x * strafe * 0.32D,
                            climbVy,
                            forwardDir.z * 0.22D + rightDir.z * strafe * 0.32D
                    );
                }
                this.setOnGround(false);
                this.fallDistance = 0.0F;
                this.move(MoverType.SELF, getDeltaMovement());
                this.calculateEntityAnimation(false);
                return;
            } else {
                localWallClimbing = false;
            }

            if (wantsMove) {
                super.travel(new Vec3(strafe, travelVector.y, fwd));
            } else {
                // Smooth inertial settle after releasing WASD
                Vec3 cur = getDeltaMovement();
                double coast = 0.76D - 0.24D * (1.0D - runMomentum);
                double nx = cur.x * coast;
                double nz = cur.z * coast;
                if (nx * nx + nz * nz < 1.0e-5D) { nx = 0.0D; nz = 0.0D; }
                setDeltaMovement(nx, cur.y, nz);
                super.travel(Vec3.ZERO);
            }
            return;
        }
        localWallClimbing = false;
        runMomentum = Math.max(0.0F, runMomentum - 0.12F);
        super.travel(travelVector);
    }

    @Override
    public boolean onClimbable() {
        return isWallClimbing() || super.onClimbable();
    }

    /**
     * Probes solid block collision shapes directly ahead of the mount's full AABB face (at any approach angle).
     * When {@code requireTwoBlocksTall} is true, requires solid blocks in BOTH the lower band (y+0.02..0.95)
     * and upper band (y+1.05..1.95) so 1-block steps still use normal step-height while >= 2-block walls trigger climbing
     * and stay latched until the mount's feet clear the top ledge.
     */
    private boolean hasWallBlockAhead(boolean requireTwoBlocksTall) {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        AABB bb = this.getBoundingBox().inflate(-0.08D, 0.0D, -0.08D);
        double dx = fwd.x * 0.45D;
        double dz = fwd.z * 0.45D;
        AABB lowSlice = new AABB(bb.minX, bb.minY + 0.02D, bb.minZ, bb.maxX, bb.minY + 0.95D, bb.maxZ).move(dx, 0.0D, dz);
        boolean lowSolid = level().getBlockCollisions(this, lowSlice).iterator().hasNext();
        if (!requireTwoBlocksTall) {
            if (lowSolid) return true;
            AABB highSlice = new AABB(bb.minX, bb.minY + 1.05D, bb.minZ, bb.maxX, bb.minY + 1.95D, bb.maxZ).move(dx, 0.0D, dz);
            return level().getBlockCollisions(this, highSlice).iterator().hasNext();
        }
        if (!lowSolid) return false;
        AABB highSlice = new AABB(bb.minX, bb.minY + 1.05D, bb.minZ, bb.maxX, bb.minY + 1.95D, bb.maxZ).move(dx, 0.0D, dz);
        return level().getBlockCollisions(this, highSlice).iterator().hasNext();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(5.0D);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
        tag.putFloat("Stamina", getStamina());
        tag.putInt("OverdriveTicks", overdriveTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
        if (tag.contains("Stamina")) setStamina(tag.getFloat("Stamina"));
        overdriveTicks = tag.getInt("OverdriveTicks");
        entityData.set(DATA_OVERDRIVE, overdriveTicks > 0);
    }
}
