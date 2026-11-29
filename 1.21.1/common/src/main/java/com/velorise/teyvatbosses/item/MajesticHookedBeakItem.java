package com.velorise.teyvatbosses.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Signature Trounce Blossom drop from Jadeplume Terrorshroom used to infuse any Chestplate
 * with Verdant Spore vitality ({@code [Beak][Chestplate][Beak]}).
 */
public class MajesticHookedBeakItem extends Item {
    public MajesticHookedBeakItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.majestic_hooked_beak")
                .withStyle(ChatFormatting.GREEN));
    }
}
