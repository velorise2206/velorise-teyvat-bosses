package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.item.JadeplumeCrestItem;
import com.velorise.teyvatbosses.network.JadeplumeMountControlPayload;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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

import java.util.List;
import java.util.UUID;

/**
 * Ridable high-speed Dendro Raptor Mount tamed directly from subdued {@link JadeplumeTerrorshroomEntity}:
 * <ul>
 *   <li>High-speed terrain traversal ({@code STEP_HEIGHT = 1.75D}), high raptor jump, and mid-air feather-glide.</li>
 *   <li>4 Combat Skills: LMB Tap Peck/Tail Cleave, LMB Hold Aimed Spore Barrage, RMB Tap Furious Charge,
 *       RMB Hold Volatile Spore Cloud Nova, plus C-key Activated Overdrive (+35% speed, +30% DMG, purple glow).</li>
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

    private static final EntityDataAccessor<Boolean> DATA_SPRINTING =
            SynchedEntityData.defineId(JadeplumeMountEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_GLIDING =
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

    @Nullable
    private UUID ownerUuid;
    private boolean inputGlide = false;
    private boolean inputSprint = false;
    private boolean inputBarrage = false;
    private int jumpBufferTicks = 0;
    private int jumpCooldown = 0;
    private int overdriveTicks = 0;
    private int peckCooldown = 0;
    private int chargeCooldown = 0;
    private int novaCooldown = 0;
    private int comboToggle = 0;
    private Vec3 chargeDir = Vec3.ZERO;
    private float prevBankRoll = 0.0F;
    private float lastYawForBank = 0.0F;

    // Live client-side FK saddle offset updated every frame by JadeplumeMountRenderer
    private float clientSaddleDx = 0.0F;
    private float clientSaddleDy = 0.0F;
    private float clientSaddleDz = 0.0F;
    private float clientSaddlePitchDeg = 0.0F;
    private float clientSaddleRollDeg = 0.0F;

    public JadeplumeMountEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                .add(Attributes.STEP_HEIGHT, 1.75D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPRINTING, false);
        builder.define(DATA_GLIDING, false);
        builder.define(DATA_OVERDRIVE, false);
        builder.define(DATA_ACTION, ACTION_NONE);
        builder.define(DATA_ACTION_TICKS, 0);
        builder.define(DATA_STAMINA, MAX_STAMINA);
        builder.define(DATA_BANK_ROLL, 0.0F);
    }

    public boolean isSprintingMount() { return entityData.get(DATA_SPRINTING); }
    public boolean isGlidingMount() { return entityData.get(DATA_GLIDING); }
    public boolean isOverdriveActive() { return entityData.get(DATA_OVERDRIVE); }
    public int getActionState() { return entityData.get(DATA_ACTION); }
    public int getActionTicks() { return entityData.get(DATA_ACTION_TICKS); }
    public float getStamina() { return entityData.get(DATA_STAMINA); }
    public void setStamina(float v) { entityData.set(DATA_STAMINA, Mth.clamp(v, 0.0F, MAX_STAMINA)); }
    public float getBankRoll() { return entityData.get(DATA_BANK_ROLL); }
    public float getPrevBankRoll() { return prevBankRoll; }

    public void setOwnerUuid(@Nullable UUID id) { this.ownerUuid = id; }
    @Nullable public UUID getOwnerUuid() { return ownerUuid; }
    public boolean isOwnedBy(@Nullable Player p) {
        return p != null && (ownerUuid == null || ownerUuid.equals(p.getUUID()));
    }

    public void setClientSaddleSync(float dx, float dy, float dz, float pitchDeg, float rollDeg) {
        this.clientSaddleDx = dx;
        this.clientSaddleDy = dy;
        this.clientSaddleDz = dz;
        this.clientSaddlePitchDeg = pitchDeg;
        this.clientSaddleRollDeg = rollDeg;
    }

    public float getClientSaddleDx() { return clientSaddleDx; }
    public float getClientSaddleDy() { return clientSaddleDy; }
    public float getClientSaddleDz() { return clientSaddleDz; }
    public float getClientSaddlePitchDeg() { return clientSaddlePitchDeg; }
    public float getClientSaddleRollDeg() { return clientSaddleRollDeg; }

    public void setClientInputs(boolean glide, boolean sprint) {
        this.inputGlide = glide;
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
        double hSpeed = Math.hypot(getX() - xo, getZ() - zo);
        double motionH = Math.max(hSpeed, getDeltaMovement().horizontalDistance());
        if (motionH > 0.28D || (motionH > 0.14D && (isSprinting() || isOverdriveActive()))) {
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
        return new Vec3(0.0D, 1.59D, 0.04D);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (!hasPassenger(passenger)) return;
        int seatIdx = getPassengers().indexOf(passenger);
        boolean isCoPassenger = seatIdx > 0;
        double seatH = isCoPassenger ? 1.52D : 1.59D;
        double seatFwd = isCoPassenger ? -0.62D : 0.05D;

        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double cosY = Mth.cos(yawRad);
        double sinY = Mth.sin(yawRad);
        double bankRad = getBankRoll() * Mth.DEG_TO_RAD;
        double bankSide = seatH * Math.sin(bankRad);
        double bankY = seatH * Math.cos(bankRad);

        double riderSitOffset = 0.56D;
        double px = getX() - sinY * seatFwd + cosY * bankSide;
        double py = getY() + bankY - riderSitOffset;
        double pz = getZ() + cosY * seatFwd + sinY * bankSide;
        callback.accept(passenger, px, py, pz);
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
        inputGlide = inputSprint = inputBarrage = false;
        entityData.set(DATA_SPRINTING, false);
        entityData.set(DATA_GLIDING, false);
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

    public void handleControlAction(int action, ServerPlayer player) {
        if (getControllingPassenger() != player) return;
        switch (action) {
            case JadeplumeMountControlPayload.ACTION_JUMP -> {
                this.jumpBufferTicks = 5;
                if (onGround() || isInWater()) {
                    setDeltaMovement(getDeltaMovement().x, 0.82D, getDeltaMovement().z);
                    hasImpulse = true;
                    setOnGround(false);
                    jumpCooldown = 8;
                    jumpBufferTicks = 0;
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.9F, 1.35F);
                }
            }
            case JadeplumeMountControlPayload.ACTION_GLIDE_START -> inputGlide = true;
            case JadeplumeMountControlPayload.ACTION_GLIDE_STOP -> inputGlide = false;
            case JadeplumeMountControlPayload.ACTION_SPRINT_START -> inputSprint = true;
            case JadeplumeMountControlPayload.ACTION_SPRINT_STOP -> inputSprint = false;
            case JadeplumeMountControlPayload.ACTION_LMB_PECK -> tryMeleeCleave(player);
            case JadeplumeMountControlPayload.ACTION_BARRAGE_START -> {
                inputBarrage = true;
                if (getStamina() >= 10.0F && getActionState() == ACTION_NONE) {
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
        if (peckCooldown > 0 || getActionState() == ACTION_CHARGE || getActionState() == ACTION_SPORE_NOVA) return;
        peckCooldown = 14;
        boolean tailWhip = (comboToggle++ % 2 == 1);
        setAction(tailWhip ? ACTION_TAIL_WHIP : ACTION_PECK);
        if (level() instanceof ServerLevel sl) {
            float dmg = (tailWhip ? 15.0F : 12.0F) * damageMult();
            double radius = tailWhip ? 4.8D : 4.2D;
            Vec3 center = tailWhip ? position() : position().add(Vec3.directionFromRotation(0.0F, yBodyRot).scale(2.4D));
            AABB box = new AABB(center.x - radius, center.y - 1.5D, center.z - radius,
                    center.x + radius, center.y + 3.0D, center.z + radius);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                    t -> t != this && !hasPassenger(t) && t.isAlive())) {
                if (e.position().distanceTo(center) <= radius) {
                    StavesElementBridge.dealElementalDamage(e, player, "DENDRO", dmg, 1.0F, false, 0.25F);
                    Vec3 push = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                    if (push.lengthSqr() > 1.0E-4D) {
                        push = push.normalize().scale(tailWhip ? 0.95D : 0.65D);
                        e.push(push.x, 0.30D, push.z);
                    }
                }
            }
            sl.playSound(null, getX(), getY() + 1.0D, getZ(),
                    tailWhip ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.RAVAGER_ATTACK,
                    SoundSource.NEUTRAL, 1.1F, tailWhip ? 0.85F : 1.35F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.9D, center.z, 14, 1.4D, 0.4D, 1.4D, 0.06D);
        }
    }

    private void tryFuriousCharge(ServerPlayer player) {
        if (chargeCooldown > 0 || getStamina() < 28.0F) return;
        setStamina(getStamina() - 28.0F);
        chargeCooldown = 32;
        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0D, look.z);
        chargeDir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : Vec3.directionFromRotation(0.0F, yBodyRot);
        setAction(ACTION_CHARGE);
        if (level() instanceof ServerLevel sl) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 1.05F, 1.35F);
        }
    }

    private void trySporeNova(ServerPlayer player) {
        if (novaCooldown > 0 || getStamina() < 45.0F) return;
        setStamina(getStamina() - 45.0F);
        novaCooldown = 55;
        setAction(ACTION_SPORE_NOVA);
        if (level() instanceof ServerLevel sl) {
            float dmg = 22.0F * damageMult();
            double rad = 7.0D;
            AABB box = getBoundingBox().inflate(rad, 3.0D, rad);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                    t -> t != this && !hasPassenger(t) && t.isAlive())) {
                if (e.distanceTo(this) <= rad) {
                    StavesElementBridge.dealElementalDamage(e, player, "DENDRO", dmg, 1.0F, false, 0.30F);
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                    Vec3 push = e.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
                    if (push.lengthSqr() > 1.0E-4D) {
                        push = push.normalize().scale(1.25D);
                        e.push(push.x, 0.42D, push.z);
                    }
                }
            }
            sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.9F, 1.25F);
            sl.playSound(null, getX(), getY() + 1.0D, getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.3F, 0.9F);
            for (int i = 0; i < 28; i++) {
                double ang = (Math.PI * 2.0D * i) / 28.0D;
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                        getX() + Math.cos(ang) * 5.0D, getY() + 0.8D, getZ() + Math.sin(ang) * 5.0D,
                        2, 0.3D, 0.3D, 0.3D, 0.05D);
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
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.6D, getZ(), 28, 1.2D, 0.9D, 1.2D, 0.18D);
        }
        player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.jadeplume_mount.overdrive")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    @Override
    public void tick() {
        super.tick();
        prevBankRoll = getBankRoll();

        if (level().isClientSide()) {
            if (isOverdriveActive() && tickCount % 3 == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        getX() + (random.nextDouble() - 0.5D) * 1.4D,
                        getY() + 0.6D + random.nextDouble() * 1.4D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.4D,
                        0.0D, 0.04D, 0.0D);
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

        // Smooth banking roll when turning at speed
        float yawDelta = Mth.wrapDegrees(yBodyRot - lastYawForBank);
        lastYawForBank = yBodyRot;
        double hSpeed = getDeltaMovement().horizontalDistance();
        float targetBank = (hSpeed > 0.12D) ? Mth.clamp(-yawDelta * 2.2F, -18.0F, 18.0F) : 0.0F;
        entityData.set(DATA_BANK_ROLL, Mth.lerp(0.22F, getBankRoll(), targetBank));

        boolean glidingNow = !onGround() && inputGlide && getDeltaMovement().y < 0.0D;
        entityData.set(DATA_GLIDING, glidingNow);
        boolean sprintingNow = inputSprint && hSpeed > 0.08D && getStamina() > 2.0F;
        entityData.set(DATA_SPRINTING, sprintingNow);

        // Stamina consumption / regen
        if (sprintingNow && getActionState() != ACTION_CHARGE) {
            setStamina(getStamina() - 0.45F);
        } else if (getActionState() != ACTION_BARRAGE && getActionState() != ACTION_CHARGE) {
            setStamina(getStamina() + (isOverdriveActive() ? 1.4F : 0.95F));
        }

        // Active skill ticks
        int act = getActionState();
        int ticks = getActionTicks() + 1;
        entityData.set(DATA_ACTION_TICKS, ticks);

        LivingEntity rider = getControllingPassenger();
        if (act == ACTION_PECK && ticks >= 18) {
            setAction(ACTION_NONE);
        } else if (act == ACTION_TAIL_WHIP && ticks >= 22) {
            setAction(ACTION_NONE);
        } else if (act == ACTION_SPORE_NOVA && ticks >= 28) {
            setAction(ACTION_NONE);
        } else if (act == ACTION_CHARGE) {
            double spd = isOverdriveActive() ? 1.45D : 1.22D;
            setDeltaMovement(chargeDir.x * spd, getDeltaMovement().y, chargeDir.z * spd);
            move(MoverType.SELF, getDeltaMovement());
            if (ticks % 3 == 0 && rider instanceof ServerPlayer sp) {
                float dmg = 16.0F * damageMult();
                AABB box = getBoundingBox().inflate(2.2D, 1.0D, 2.2D);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box,
                        t -> t != this && !hasPassenger(t) && t.isAlive())) {
                    StavesElementBridge.dealElementalDamage(e, sp, "DENDRO", dmg, 1.0F, false, 0.25F);
                    e.push(chargeDir.x * 1.15D, 0.38D, chargeDir.z * 1.15D);
                }
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.5D, getZ(), 6, 0.6D, 0.2D, 0.6D, 0.04D);
            }
            if (ticks >= 18) {
                setAction(ACTION_NONE);
            }
        } else if (act == ACTION_BARRAGE) {
            if (!inputBarrage || getStamina() < 6.0F || !(rider instanceof ServerPlayer sp)) {
                setAction(ACTION_NONE);
            } else if (ticks % 8 == 1) {
                setStamina(getStamina() - 7.0F);
                Vec3 look = sp.getLookAngle().normalize();
                for (int i = -1; i <= 1; i++) {
                    JadeplumeSporeProjectileEntity proj = new JadeplumeSporeProjectileEntity(
                            TeyvatBossesEntities.jadeplumeSpore(), sl, sp, false);
                    proj.setPos(getX() + look.x * 1.4D, getY() + 1.85D, getZ() + look.z * 1.4D);
                    Vec3 dir = look.yRot((float) Math.toRadians(i * 7.5D));
                    proj.setDeltaMovement(dir.scale(1.15D));
                    sl.addFreshEntity(proj);
                }
                sl.playSound(null, getX(), getY() + 1.6D, getZ(), SoundEvents.BREEZE_SHOOT, SoundSource.NEUTRAL, 0.9F, 1.35F);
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

            float fwd = player.zza;
            float strafe = player.xxa * 0.55F;
            if (fwd < 0.0F) fwd *= 0.45F;

            double baseSpd = isOverdriveActive() ? 0.56D : 0.42D;
            double speed = (inputSprint && getStamina() > 2.0F) ? baseSpd * 1.42D : baseSpd;
            this.setSpeed((float) speed);

            if (jumpCooldown > 0) jumpCooldown--;
            if (jumpBufferTicks > 0) jumpBufferTicks--;
            boolean wantsJump = jumpBufferTicks > 0 || (level().isClientSide() && inputGlide);
            if (wantsJump && (onGround() || isInWater()) && jumpCooldown <= 0) {
                Vec3 dm = getDeltaMovement();
                setDeltaMovement(dm.x, 0.82D, dm.z);
                this.hasImpulse = true;
                this.setOnGround(false);
                this.jumpCooldown = 8;
                this.jumpBufferTicks = 0;
            }

            if (getActionState() != ACTION_CHARGE) {
                super.travel(new Vec3(strafe, travelVector.y, fwd));
            }

            // Gentle feather-glide when holding Space while falling
            if (!onGround() && inputGlide && getDeltaMovement().y < -0.10D) {
                Vec3 v = getDeltaMovement();
                setDeltaMovement(v.x * 1.02D, Math.max(v.y, -0.12D), v.z * 1.02D);
            }
            return;
        }
        super.travel(travelVector);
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
