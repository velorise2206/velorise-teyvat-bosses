package com.velorise.teyvatbosses.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Shared 1.20.1 ItemStack NBT helper replacing 1.21.1 {@code DataComponents.CUSTOM_DATA}
 * and {@code DataComponents.LORE}.
 */
public final class ItemNbtCompat {
    private ItemNbtCompat() {}

    public static boolean getBoolean(ItemStack stack, String key) {
        if (stack == null || stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(key);
    }

    public static void putBoolean(ItemStack stack, String key, boolean value) {
        if (stack == null || stack.isEmpty()) return;
        stack.getOrCreateTag().putBoolean(key, value);
    }

    public static void appendLoreLine(ItemStack stack, Component line) {
        if (stack == null || stack.isEmpty() || line == null) return;
        CompoundTag display = stack.getOrCreateTagElement("display");
        ListTag lore = display.getList("Lore", Tag.TAG_STRING);
        lore.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        display.put("Lore", lore);
    }
}
