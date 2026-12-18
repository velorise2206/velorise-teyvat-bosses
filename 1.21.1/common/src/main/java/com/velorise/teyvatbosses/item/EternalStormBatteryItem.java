package com.velorise.teyvatbosses.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Eternal Storm Battery: crafted by infusing a Condensed Redstone Block with 2x Storm Beads
 * dropped by the Thunder Manifestation. Instantly recharges any Ruin Mech, Ruin Submersible,
 * or Geo Tunnel Driller to 100% energy without ever being consumed.
 */
public class EternalStormBatteryItem extends BlockItem {
    public EternalStormBatteryItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.eternal_storm_battery.1")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.eternal_storm_battery.2")
                .withStyle(ChatFormatting.GRAY));
    }
}
