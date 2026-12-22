package com.velorise.teyvatbosses.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

/**
 * Shared helper for helmets infused with Hydro Tulpa's Water That Failed to Transcend
 * ({@code [Catalyst][Helmet][Catalyst]}) in a Crafting Table, granting permanent Water Breathing
 * and clear deep-sea Conduit vision on any vanilla or modded helmet via {@link DataComponents#CUSTOM_DATA}.
 */
public final class AbyssalDivingHelper {

    public static final String TAG_ABYSSAL_DIVING = "AbyssalDivingHelmet";

    private AbyssalDivingHelper() {}

    public static boolean hasAbyssalDiving(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return cd.copyTag().getBoolean(TAG_ABYSSAL_DIVING);
    }

    public static boolean isWearingInfusedHelmet(LivingEntity entity) {
        return entity != null && hasAbyssalDiving(entity.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static ItemStack infuseHelmet(ItemStack helmet) {
        ItemStack out = helmet.copyWithCount(1);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> tag.putBoolean(TAG_ABYSSAL_DIVING, true));
        ItemLore currentLore = out.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        Component line = Component.translatable("tooltip.velorise_teyvat_bosses.abyssal_diving_helmet")
                .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false));
        out.set(DataComponents.LORE, currentLore.withLineAdded(line));
        return out;
    }

    public static void tickServerPlayer(ServerPlayer player) {
        if (!isWearingInfusedHelmet(player)) return;
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 220, 0, true, false, true));
            if (player.isInWater() || player.isUnderWater()) {
                player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 220, 0, true, false, true));
            }
        }
    }
}
