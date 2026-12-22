package com.velorise.teyvatbosses.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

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
}
