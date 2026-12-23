package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Unified Redstone-only Energy & Core Enchantment helper shared by Ruin Mech, Ruin Submersible, and Geo Driller:
 * <ul>
 *   <li>All 3 devices start at {@code 0} energy with base capacity {@code 900}.</li>
 *   <li>Redstone-only fuel values: Redstone Block = {@code 100},
 *       Condensed Redstone Block (9x Block) = {@code 900}.</li>
 *   <li>{@code core_capacity} (Lv I–III): {@code +900} max energy per level (up to {@code 3600}).</li>
 *   <li>{@code energy_conservation} (Lv I–III): {@code -15% / -30% / -45%} energy consumption.</li>
 * </ul>
 */
public final class DeviceEnergyHelper {
    public static final float BASE_MAX_ENERGY = 900.0F;
    public static final float CAPACITY_BONUS_PER_LEVEL = 900.0F;
    public static final float CONSERVATION_REDUCTION_PER_LEVEL = 0.15F;

    public static final float ENERGY_REDSTONE_BLOCK = 100.0F;
    public static final float ENERGY_CONDENSED_REDSTONE_BLOCK = 900.0F;
    public static final float ENERGY_ETERNAL_STORM_BATTERY = 3600.0F;

    public static final ResourceKey<Enchantment> ENCH_CORE_CAPACITY =
            ResourceKey.create(Registries.ENCHANTMENT, TeyvatBossesConstants.id("core_capacity"));
    public static final ResourceKey<Enchantment> ENCH_ENERGY_CONSERVATION =
            ResourceKey.create(Registries.ENCHANTMENT, TeyvatBossesConstants.id("energy_conservation"));

    public static final String TAG_HULL_HP = "VeloriseHullHp";
    public static final String TAG_HULL_MAX_HP = "VeloriseHullMaxHp";
    public static final float DISABLED_RECOVERY_RATIO = 0.25F;

    private DeviceEnergyHelper() {}

    public static float maxEnergyForLevel(int capacityLevel) {
        return BASE_MAX_ENERGY + Mth.clamp(capacityLevel, 0, 5) * CAPACITY_BONUS_PER_LEVEL;
    }

    public static int maxIntFuelForLevel(int capacityLevel) {
        return Math.round(maxEnergyForLevel(capacityLevel));
    }

    /** Scales energy cost down by -15% per conservation level (min 25% cost). */
    public static float scaleCost(float rawCost, int conservationLevel) {
        if (rawCost <= 0.0F) return 0.0F;
        float mult = Math.max(0.25F, 1.0F - Mth.clamp(conservationLevel, 0, 5) * CONSERVATION_REDUCTION_PER_LEVEL);
        return rawCost * mult;
    }

    /** Integer Unbreaking-style fuel cost scaling for Geo Driller using stochastic rounding for small costs. */
    public static int scaleIntCost(int rawCost, int conservationLevel, net.minecraft.util.RandomSource random) {
        if (rawCost <= 0 || conservationLevel <= 0) return rawCost;
        float exact = scaleCost(rawCost, conservationLevel);
        int base = (int) Math.floor(exact);
        float frac = exact - base;
        return base + (random.nextFloat() < frac ? 1 : 0);
    }

    public static boolean isCondensedRedstone(ItemStack stack) {
        Item condensed = TeyvatBossesItems.condensedRedstoneBlock();
        return condensed != null && stack.is(condensed);
    }

    public static boolean isEternalBattery(ItemStack stack) {
        Item battery = TeyvatBossesItems.eternalStormBattery();
        return battery != null && stack.is(battery);
    }

    /** Unified Redstone & Eternal Storm Battery recharge value across all devices. */
    public static float getRedstoneFuelValue(ItemStack stack) {
        if (isEternalBattery(stack)) return ENERGY_ETERNAL_STORM_BATTERY;
        if (isCondensedRedstone(stack)) return ENERGY_CONDENSED_REDSTONE_BLOCK;
        if (stack.is(Items.REDSTONE_BLOCK)) return ENERGY_REDSTONE_BLOCK;
        return 0.0F;
    }

    public static int getRedstoneIntFuelValue(ItemStack stack) {
        if (isEternalBattery(stack)) return 3600;
        if (isCondensedRedstone(stack)) return 900;
        if (stack.is(Items.REDSTONE_BLOCK)) return 100;
        return 0;
    }

    public static int getCapacityLevel(Level level, ItemStack stack) {
        return getEnchantLevel(level, stack, ENCH_CORE_CAPACITY);
    }

    public static int getConservationLevel(Level level, ItemStack stack) {
        return getEnchantLevel(level, stack, ENCH_ENERGY_CONSERVATION);
    }

    private static int getEnchantLevel(Level level, ItemStack stack, ResourceKey<Enchantment> key) {
        if (level == null || stack.isEmpty()) return 0;
        Optional<Holder.Reference<Enchantment>> holder = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(key);
        return holder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, stack)).orElse(0);
    }

    /** Re-applies saved core enchantments onto the dropped core ItemStack when dismantling a device. */
    public static void applyCoreEnchants(Level level, ItemStack stack, int capacityLevel, int conservationLevel) {
        if (level == null || stack.isEmpty()) return;
        var reg = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        if (capacityLevel > 0) {
            reg.getHolder(ENCH_CORE_CAPACITY).ifPresent(h -> stack.enchant(h, capacityLevel));
        }
        if (conservationLevel > 0) {
            reg.getHolder(ENCH_ENERGY_CONSERVATION).ifPresent(h -> stack.enchant(h, conservationLevel));
        }
    }

    /** Saves damaged vehicle hull HP onto its dropped core/hull/chassis ItemStack so reassembly preserves wear. */
    public static void saveHullHealth(ItemStack stack, float currentHp, float maxHp) {
        if (stack.isEmpty() || maxHp <= 0.0F) return;
        if (currentHp >= maxHp - 0.5F) return;
        float clamped = Mth.clamp(currentHp, 1.0F, maxHp);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putFloat(TAG_HULL_HP, clamped);
            tag.putFloat(TAG_HULL_MAX_HP, maxHp);
        });
    }

    /** Reads saved hull HP from a core/hull/chassis ItemStack, or returns -1.0F if untouched/full. */
    public static float readSavedHullHealth(ItemStack stack, float defaultMaxHp) {
        if (stack.isEmpty()) return -1.0F;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(TAG_HULL_HP)) return -1.0F;
        return Mth.clamp(data.copyTag().getFloat(TAG_HULL_HP), 1.0F, defaultMaxHp);
    }

    /** Appends concise energy capacity tooltip onto Redstone Block (100), Condensed Redstone (900), and Eternal Storm Battery (Infinite). */
    public static void appendFuelTooltip(ItemStack stack, List<Component> tooltip) {
        if (stack.isEmpty()) return;
        if (isEternalBattery(stack)) {
            tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.fuel_energy_infinite")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (isCondensedRedstone(stack)) {
            tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.fuel_energy", 900)
                    .withStyle(ChatFormatting.RED));
        } else if (stack.is(Items.REDSTONE_BLOCK)) {
            tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.fuel_energy", 100)
                    .withStyle(ChatFormatting.RED));
        }
    }

    /** Appends color-coded hull integrity tooltip lines onto a damaged core/hull/chassis ItemStack. */
    public static void appendHullTooltip(ItemStack stack, List<Component> tooltip) {
        if (stack.isEmpty()) return;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(TAG_HULL_HP)) return;
        CompoundTag tag = data.copyTag();
        float hp = tag.getFloat(TAG_HULL_HP);
        float maxHp = Math.max(1.0F, tag.getFloat(TAG_HULL_MAX_HP));
        int hpInt = Math.max(1, Math.round(hp));
        int maxInt = Math.round(maxHp);
        float ratio = hp / maxHp;
        ChatFormatting col = ratio < DISABLED_RECOVERY_RATIO
                ? ChatFormatting.RED
                : (ratio < 0.65F ? ChatFormatting.YELLOW : ChatFormatting.GREEN);
        tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.hull_integrity", hpInt, maxInt).withStyle(col));
        if (ratio < DISABLED_RECOVERY_RATIO) {
            tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.hull_disabled_hint").withStyle(ChatFormatting.RED));
        }
    }

    /**
     * Triggers a catastrophic explosion when a mechanical device reaches 0 HP with
     * {@code enableDeviceKeepOneHp == false}, scattering a random subset of
     * {@code 1 .. max(1, parts.size() - 1)} welded parts.
     */
    public static void explodeAndDropRandomParts(ServerLevel sl, Entity device, List<ItemStack> weldedParts, float blastRadius) {
        if (sl == null || device == null) return;
        double cx = device.getX();
        double cy = device.getY() + device.getBbHeight() * 0.5D;
        double cz = device.getZ();

        Level.ExplosionInteraction interaction = sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                ? Level.ExplosionInteraction.MOB
                : Level.ExplosionInteraction.NONE;
        sl.explode(device, cx, cy, cz, blastRadius, false, interaction);
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 28, 0.9D, 0.7D, 0.9D, 0.14D);
        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 20, 0.9D, 0.7D, 0.9D, 0.06D);

        if (weldedParts == null || weldedParts.isEmpty()) return;
        List<ItemStack> pool = new ArrayList<>(weldedParts);
        int maxDrop = Math.max(1, pool.size() - 1);
        int dropCount = 1 + sl.getRandom().nextInt(maxDrop);

        for (int i = pool.size() - 1; i > 0; i--) {
            int j = sl.getRandom().nextInt(i + 1);
            ItemStack tmp = pool.get(i);
            pool.set(i, pool.get(j));
            pool.set(j, tmp);
        }
        for (int i = 0; i < dropCount; i++) {
            ItemStack stack = pool.get(i);
            if (!stack.isEmpty()) {
                var itemEnt = device.spawnAtLocation(stack);
                if (itemEnt != null) {
                    double ang = sl.getRandom().nextDouble() * Math.PI * 2.0D;
                    double spd = 0.16D + sl.getRandom().nextDouble() * 0.14D;
                    itemEnt.setDeltaMovement(Math.cos(ang) * spd, 0.28D + sl.getRandom().nextDouble() * 0.14D, Math.sin(ang) * spd);
                }
            }
        }
    }

    /**
     * Returns true when a tameable boss is subdued at 1 HP or a mechanical vehicle
     * is disabled at 1 HP, meaning it must not be treated as a combat threat or
     * targeted by bosses/mobs.
     */
    public static boolean isIncapacitatedNonThreat(Entity entity) {
        if (entity == null) return false;
        if (entity instanceof GeoDrillerEntity driller && driller.isDisabled()) return true;
        if (entity instanceof RuinMechEntity mech && mech.isDisabled()) return true;
        if (entity instanceof RuinSubmersibleEntity sub && sub.isDisabled()) return true;
        if (entity instanceof GoldflameQucusaurEntity dragon
                && dragon.getAnimState() == GoldflameQucusaurEntity.STATE_SUBDUED) return true;
        if (entity instanceof JadeplumeTerrorshroomEntity shroom
                && shroom.getAnimState() == JadeplumeTerrorshroomEntity.STATE_SUBDUED) return true;
        return false;
    }

    /**
     * Clears aggro on an incapacitated 1 HP pet/vehicle itself and strips it from
     * every nearby mob/boss currently targeting or retaliating against it.
     */
    public static void clearAggroTargeting(ServerLevel sl, Mob self, double radius) {
        if (self == null) return;
        self.setTarget(null);
        self.setLastHurtByMob(null);
        self.setLastHurtMob(null);
        if (sl == null) return;
        for (Mob mob : sl.getEntitiesOfClass(Mob.class, self.getBoundingBox().inflate(radius))) {
            if (mob == self) continue;
            if (mob.getTarget() == self) {
                mob.setTarget(null);
            }
            if (mob.getLastHurtByMob() == self) {
                mob.setLastHurtByMob(null);
            }
            if (mob.getLastHurtMob() == self) {
                mob.setLastHurtMob(null);
            }
        }
    }
}
