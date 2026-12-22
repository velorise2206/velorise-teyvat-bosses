package com.velorise.teyvatbosses.item;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Tidebreaker — 2-in-1 transforming Hydro Tulpa boss weapon (Hydro Sword <-> Hydro Hammer-Pickaxe).
 *
 * <ul>
 *   <li><b>Shift + Right-Click</b>: Switch instantaneously between Sword Form and Hammer Form while
 *       preserving durability and all weapon/pickaxe enchantments.</li>
 *   <li><b>Sword Form — Right-Click while wet or Hydro-afflicted</b>: Perform a rapid Hydro Dash forward
 *       along the look vector with bubble/splash wake (1.5s cooldown).</li>
 *   <li><b>Hammer Form — Right-Click</b>: Perform a heavy Hydro Ground Slam AoE that deals heavy
 *       impact damage, launches nearby enemies, and applies a strong Hydro aura (3.5s cooldown).</li>
 *   <li><b>Hammer Form Mining</b>: Functions as a Netherite-tier pickaxe (Efficiency, Fortune, Silk Touch
 *       supported) with heavy knockback melee strikes and boosted mining speed.</li>
 *   <li><b>Velorise's Staves Integration</b>: Innately carries {@code VeloriseImbued = "HYDRO"} so
 *       Velorise's Staves handles full-charge Hydro infusion, elemental reaction damage multipliers,
 *       and blocks conflicting Fire Aspect / non-Hydro elemental imbuing.</li>
 * </ul>
 */
public class TidebreakerItem extends SwordItem {

    public static final String TAG_FORM = "tidebreaker_form";
    public static final String TAG_VELORISE_IMBUED = "VeloriseImbued";
    public static final String INNATE_ELEMENT = "HYDRO";
    private static final String STAVES_ELEMENT_ITEM_CLASS = "com.velorise.staves.item.ElementItem";
    public static final byte FORM_SWORD = 0;
    public static final byte FORM_HAMMER = 1;

    private static final int DASH_COOLDOWN_TICKS = 30;
    private static final int SLAM_COOLDOWN_TICKS = 70;
    private static final int SWITCH_COOLDOWN_TICKS = 6;

    private static final float SWORD_HYDRO_GAUGE = 1.0F;
    private static final float HAMMER_HYDRO_GAUGE = 1.5F;
    private static final float SLAM_HYDRO_GAUGE = 2.0F;

    private final Multimap<Attribute, AttributeModifier> swordModifiers;
    private final Multimap<Attribute, AttributeModifier> hammerModifiers;

    public TidebreakerItem(Properties properties) {
        super(Tiers.NETHERITE, 4, -2.4F, properties);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> swordBuilder = ImmutableMultimap.builder();
        swordBuilder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 8.0D, AttributeModifier.Operation.ADDITION));
        swordBuilder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.4D, AttributeModifier.Operation.ADDITION));
        this.swordModifiers = swordBuilder.build();

        ImmutableMultimap.Builder<Attribute, AttributeModifier> hammerBuilder = ImmutableMultimap.builder();
        hammerBuilder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 10.5D, AttributeModifier.Operation.ADDITION));
        hammerBuilder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -3.05D, AttributeModifier.Operation.ADDITION));
        this.hammerModifiers = hammerBuilder.build();
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        ensureInnateHydro(stack);
        return stack;
    }

    public static void ensureInnateHydro(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        CompoundTag tag = stack.getOrCreateTag();
        if (!INNATE_ELEMENT.equals(tag.getString(TAG_VELORISE_IMBUED))) {
            tag.putString(TAG_VELORISE_IMBUED, INNATE_ELEMENT);
        }
    }

    public static boolean hasFireAspect(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, stack) > 0) {
            return true;
        }
        if (stack.is(Items.ENCHANTED_BOOK)) {
            var stored = EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(stack));
            return stored.getOrDefault(Enchantments.FIRE_ASPECT, 0) > 0;
        }
        return false;
    }

    public static boolean isStavesElementItem(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Class<?> cls = stack.getItem().getClass();
        while (cls != null) {
            if (STAVES_ELEMENT_ITEM_CLASS.equals(cls.getName())) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    public static boolean isForbiddenAnvilCombination(@Nullable ItemStack left, @Nullable ItemStack right) {
        if (left == null || left.isEmpty() || right == null || right.isEmpty()) return false;
        if (left.getItem() instanceof TidebreakerItem) {
            if (hasFireAspect(right) || isStavesElementItem(right)) {
                return true;
            }
        }
        if (right.getItem() instanceof TidebreakerItem) {
            if (hasFireAspect(left)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND) {
            return isHammerForm(stack) ? this.hammerModifiers : this.swordModifiers;
        }
        return super.getAttributeModifiers(slot, stack);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isHammerForm(stack)) {
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE) ? 10.0F : 1.0F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (isHammerForm(stack)) {
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE) && TierSortingRegistry.isCorrectTierForDrops(Tiers.NETHERITE, state);
        }
        return super.isCorrectToolForDrops(stack, state);
    }

    public static boolean isHammerForm(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getByte(TAG_FORM) == FORM_HAMMER;
    }

    public static void setHammerForm(ItemStack stack, boolean hammer) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putByte(TAG_FORM, hammer ? FORM_HAMMER : FORM_SWORD);
        tag.putString(TAG_VELORISE_IMBUED, INNATE_ELEMENT);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide()) {
            ensureInnateHydro(stack);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        ensureInnateHydro(stack);
        super.onCraftedBy(stack, level, player);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift + Right-Click: Transform between Sword Form and Hammer Form anywhere
        if (player.isShiftKeyDown()) {
            boolean toHammer = !isHammerForm(stack);
            if (!level.isClientSide()) {
                setHammerForm(stack, toHammer);
                player.getCooldowns().addCooldown(this, SWITCH_COOLDOWN_TICKS);

                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(
                            ParticleTypes.SPLASH,
                            player.getX(), player.getY() + 1.1D, player.getZ(),
                            18, 0.45D, 0.35D, 0.45D, 0.15D
                    );
                    sl.sendParticles(
                            ParticleTypes.BUBBLE_POP,
                            player.getX(), player.getY() + 1.1D, player.getZ(),
                            10, 0.35D, 0.30D, 0.35D, 0.08D
                    );
                }
                level.playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.9F, toHammer ? 0.78F : 1.18F
                );
                level.playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, toHammer ? 0.82F : 1.25F
                );
                player.displayClientMessage(
                        Component.translatable(toHammer
                                ? "message.velorise_teyvat_bosses.tidebreaker.hammer_form"
                                : "message.velorise_teyvat_bosses.tidebreaker.sword_form")
                                .withStyle(toHammer ? ChatFormatting.AQUA : ChatFormatting.BLUE),
                        true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        // Hammer Form + Right-Click: Heavy Hydro Ground Slam AoE
        if (isHammerForm(stack)) {
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }
            performHammerSlam(level, player, hand, stack);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        // Sword Form + Right-Click while wet (water/rain/bubble) or afflicted with Hydro aura: Hydro Dash
        boolean canDash = player.isInWaterRainOrBubble()
                || player.isSwimming()
                || StavesElementBridge.hasElementalAura(player, "HYDRO");
        if (canDash) {
            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }
            Vec3 look = player.getLookAngle().normalize();
            Vec3 dashVel = look.scale(1.65D);
            player.setDeltaMovement(dashVel.x, Math.max(dashVel.y, -0.35D), dashVel.z);
            player.hurtMarked = true;
            player.resetFallDistance();
            player.startAutoSpinAttack(12, 6.0F, stack);

            if (!level.isClientSide()) {
                player.getCooldowns().addCooldown(this, DASH_COOLDOWN_TICKS);
                EquipmentSlot slot = (hand == InteractionHand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(slot));

                if (level instanceof ServerLevel sl) {
                    for (int i = 0; i < 6; i++) {
                        double back = i * 0.35D;
                        sl.sendParticles(
                                ParticleTypes.BUBBLE,
                                player.getX() - look.x * back,
                                player.getY() + 0.9D - look.y * back,
                                player.getZ() - look.z * back,
                                6, 0.35D, 0.30D, 0.35D, 0.10D
                        );
                    }
                    sl.sendParticles(
                            ParticleTypes.SPLASH,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            28, 0.55D, 0.45D, 0.55D, 0.25D
                    );
                }
                level.playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.TRIDENT_RIPTIDE_2, SoundSource.PLAYERS, 1.0F, 1.08F
                );
                level.playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.95F, 1.12F
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return InteractionResultHolder.pass(stack);
    }

    private void performHammerSlam(Level level, Player player, InteractionHand hand, ItemStack stack) {
        boolean airborne = !player.onGround() || player.fallDistance > 1.0F;
        double radius = airborne ? 5.0D : 4.5D;
        float slamDamage = airborne ? 15.5F : 12.0F;

        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0D, look.z);
        if (horiz.lengthSqr() < 1.0E-4D) {
            horiz = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            horiz = horiz.normalize();
        }
        Vec3 impact = new Vec3(
                player.getX() + horiz.x * 2.2D,
                player.getY() + 0.15D,
                player.getZ() + horiz.z * 2.2D
        );

        player.swing(hand, true);
        if (airborne) {
            Vec3 curVel = player.getDeltaMovement();
            player.setDeltaMovement(curVel.x * 0.65D, Math.min(curVel.y, -0.55D), curVel.z * 0.65D);
            player.hurtMarked = true;
            player.resetFallDistance();
        }

        if (level.isClientSide()) return;

        player.getCooldowns().addCooldown(this, SLAM_COOLDOWN_TICKS);
        EquipmentSlot slot = (hand == InteractionHand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(slot));

        AABB box = new AABB(
                impact.x - radius, impact.y - 2.5D, impact.z - radius,
                impact.x + radius, impact.y + 3.5D, impact.z + radius
        );
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (e == player || !e.isAlive() || e.isSpectator()) return false;
            if (e.isAlliedTo(player)) return false;
            if (e instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID())) return false;
            double dx = e.getX() - impact.x;
            double dz = e.getZ() - impact.z;
            double dy = Math.abs(e.getY() - impact.y);
            return (dx * dx + dz * dz) <= (radius * radius) && dy <= 3.5D;
        });

        for (LivingEntity target : targets) {
            target.invulnerableTime = 0;
            boolean dealt = StavesElementBridge.dealPlayerElementalDamage(
                    target, player, "HYDRO", slamDamage, SLAM_HYDRO_GAUGE, true
            );
            if (!dealt) continue;
            Vec3 push = target.position().subtract(impact);
            double dist = Math.sqrt(push.x * push.x + push.z * push.z);
            double nx = dist > 1.0E-4D ? (push.x / dist) : horiz.x;
            double nz = dist > 1.0E-4D ? (push.z / dist) : horiz.z;
            target.push(nx * 0.78D, airborne ? 0.50D : 0.40D, nz * 0.78D);
            target.hurtMarked = true;
        }

        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y + 0.35D, impact.z, 2, 0.35D, 0.15D, 0.35D, 0.0D);
            sl.sendParticles(ParticleTypes.SPLASH, impact.x, impact.y + 0.45D, impact.z, 46, 1.4D, 0.45D, 1.4D, 0.30D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, impact.x, impact.y + 0.40D, impact.z, 24, 1.2D, 0.35D, 1.2D, 0.14D);

            int ringPoints = 24;
            for (int i = 0; i < ringPoints; i++) {
                double angle = (Math.PI * 2.0D * i) / ringPoints;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double innerR = radius * 0.52D;
                double outerR = radius * 0.92D;
                sl.sendParticles(
                        ParticleTypes.SPLASH,
                        impact.x + cos * innerR, impact.y + 0.25D, impact.z + sin * innerR,
                        3, 0.12D, 0.20D, 0.12D, 0.18D
                );
                sl.sendParticles(
                        ParticleTypes.CLOUD,
                        impact.x + cos * outerR, impact.y + 0.18D, impact.z + sin * outerR,
                        1, 0.08D, 0.06D, 0.08D, 0.04D
                );
                sl.sendParticles(
                        ParticleTypes.FALLING_WATER,
                        impact.x + cos * outerR, impact.y + 0.90D, impact.z + sin * outerR,
                        2, 0.15D, 0.25D, 0.15D, 0.05D
                );
            }
        }

        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.74F);
        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.55F, 0.55F);
        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.15F, 0.68F);
    }

    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        if (target instanceof LivingEntity living && StavesElementBridge.isElementImmune(living, "HYDRO")) {
            if (!living.level().isClientSide()) {
                LivingEntity attacker = (damageSource.getEntity() instanceof LivingEntity le) ? le : null;
                float gauge = (attacker != null && isHammerForm(attacker.getMainHandItem()))
                        ? HAMMER_HYDRO_GAUGE
                        : SWORD_HYDRO_GAUGE;
                StavesElementBridge.triggerImmuneFeedback(living, attacker, "HYDRO", gauge);
            }
            // Cancel all melee damage (including Sharpness bonus) against Hydro-immune entities
            return -(damage + 64.0F);
        }
        return 0.0F;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (StavesElementBridge.isElementImmune(target, "HYDRO")) {
            return false;
        }
        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        if (attacker.level() instanceof ServerLevel sl) {
            boolean hammer = isHammerForm(stack);
            // When Velorise's Staves is loaded, its imbued-sword hook already applies Hydro aura and
            // elemental reaction multipliers during player melee hurt(), so skip redundant re-application.
            if (!(StavesElementBridge.isAvailable() && attacker instanceof Player)) {
                StavesElementBridge.applyElementalAura(
                        target, attacker, INNATE_ELEMENT, hammer ? HAMMER_HYDRO_GAUGE : SWORD_HYDRO_GAUGE, false
                );
            }

            if (hammer) {
                // Heavy Hammer knockback & splash shockwave
                Vec3 dir = target.position().subtract(attacker.position());
                double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
                if (horiz > 1.0E-4D) {
                    target.push((dir.x / horiz) * 0.55D, 0.24D, (dir.z / horiz) * 0.55D);
                    target.hurtMarked = true;
                }
                sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.9D, target.getZ(), 18, 0.45D, 0.35D, 0.45D, 0.18D);
                sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.95F, 0.80F);
            } else {
                // Hydro Sword splash burst (bonus surge when wet/in water)
                sl.sendParticles(ParticleTypes.BUBBLE_POP, target.getX(), target.getY() + 1.0D, target.getZ(), 10, 0.35D, 0.30D, 0.35D, 0.10D);
                if (attacker.isInWaterOrRain() || target.isInWaterOrRain()) {
                    sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 1.0D, target.getZ(), 16, 0.40D, 0.35D, 0.40D, 0.16D);
                }
            }
        }
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        boolean result = super.mineBlock(stack, level, state, pos, miningEntity);
        if (!level.isClientSide() && isHammerForm(stack) && state.getDestroySpeed(level, pos) > 0.0F && level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.08D);
        }
        return result;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        // Allow breaking blocks in Creative while in Hammer Form; behave like a sword in Sword Form
        ItemStack stack = player.getMainHandItem();
        return !player.isCreative() || isHammerForm(stack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        Item waterDrop = TeyvatBossesItems.waterThatFailedToTranscend();
        if (waterDrop != null && repair.is(waterDrop)) return true;
        return repair.is(Items.NETHERITE_INGOT) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public int getEnchantmentValue() {
        return 18;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        boolean hammer = isHammerForm(stack);
        tooltipComponents.add(Component.translatable(hammer
                ? "tooltip.velorise_teyvat_bosses.tidebreaker.mode_hammer"
                : "tooltip.velorise_teyvat_bosses.tidebreaker.mode_sword")
                .withStyle(hammer ? ChatFormatting.AQUA : ChatFormatting.BLUE));
        tooltipComponents.add(Component.translatable("tooltip.velorise_teyvat_bosses.tidebreaker.switch")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.velorise_teyvat_bosses.tidebreaker.sword_skill")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltipComponents.add(Component.translatable("tooltip.velorise_teyvat_bosses.tidebreaker.hammer_skill")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltipComponents.add(Component.translatable("tooltip.velorise_teyvat_bosses.tidebreaker.hydro_aura")
                .withStyle(ChatFormatting.AQUA));
    }
}
