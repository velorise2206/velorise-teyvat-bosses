package com.velorise.teyvatbosses.enchantment;

import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.function.Supplier;

/**
 * Forge 1.20.1 Java enchantments replacing the 1.21.1 data-driven {@code core_capacity}
 * and {@code energy_conservation} enchantments for Khaenri'ah &amp; Teyvat device cores.
 */
public final class DeviceCoreEnchantments {

    public static final EnchantmentCategory DEVICE_CORE_CATEGORY = EnchantmentCategory.create(
            "velorise_device_core",
            DeviceCoreEnchantments::isDeviceCoreItem
    );

    private static Supplier<Enchantment> coreCapacity;
    private static Supplier<Enchantment> energyConservation;

    private DeviceCoreEnchantments() {}

    public static void bind(Supplier<Enchantment> capacity, Supplier<Enchantment> conservation) {
        coreCapacity = capacity;
        energyConservation = conservation;
    }

    public static Enchantment coreCapacity() {
        return coreCapacity != null ? coreCapacity.get() : null;
    }

    public static Enchantment energyConservation() {
        return energyConservation != null ? energyConservation.get() : null;
    }

    public static boolean isDeviceCoreItem(Item item) {
        if (item == null) return false;
        return item == TeyvatBossesItems.ruinMechCore()
                || item == TeyvatBossesItems.ruinSubHull()
                || item == TeyvatBossesItems.geoDrillerChassis();
    }

    /** Core Capacity I-III: +900 max Redstone energy per level (base 12, +12/lvl; max 42, +15/lvl). */
    public static class CoreCapacityEnchantment extends Enchantment {
        public CoreCapacityEnchantment() {
            super(Rarity.UNCOMMON, DEVICE_CORE_CATEGORY, EquipmentSlot.values());
        }

        @Override
        public int getMaxLevel() {
            return 3;
        }

        @Override
        public int getMinCost(int level) {
            return 12 + (level - 1) * 12;
        }

        @Override
        public int getMaxCost(int level) {
            return 42 + (level - 1) * 15;
        }
    }

    /** Energy Conservation I-III: -15% energy cost per level (base 10, +10/lvl; max 40, +12/lvl). */
    public static class EnergyConservationEnchantment extends Enchantment {
        public EnergyConservationEnchantment() {
            super(Rarity.UNCOMMON, DEVICE_CORE_CATEGORY, EquipmentSlot.values());
        }

        @Override
        public int getMaxLevel() {
            return 3;
        }

        @Override
        public int getMinCost(int level) {
            return 10 + (level - 1) * 10;
        }

        @Override
        public int getMaxCost(int level) {
            return 40 + (level - 1) * 12;
        }
    }
}
