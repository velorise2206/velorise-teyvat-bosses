package com.velorise.teyvatbosses.fabric.mixin;

import com.velorise.teyvatbosses.item.TidebreakerItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Blocks Anvil combinations that attempt to apply Fire Aspect or overwrite Tidebreaker's
 * innate Hydro infusion with another elemental essence.
 */
@Mixin(value = AnvilMenu.class, priority = 900)
public abstract class TidebreakerAnvilMixin extends ItemCombinerMenu {
    @Shadow private int repairItemCountCost;
    @Shadow @Final private DataSlot cost;

    protected TidebreakerAnvilMixin(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Inject(require = 0, method = "createResult", at = @At("HEAD"), cancellable = true)
    private void velorise$blockForbiddenTidebreakerAnvil(CallbackInfo ci) {
        ItemStack left = this.inputSlots.getItem(0);
        ItemStack right = this.inputSlots.getItem(1);
        if (TidebreakerItem.isForbiddenAnvilCombination(left, right)) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            this.repairItemCountCost = 0;
            this.broadcastChanges();
            ci.cancel();
        }
    }
}
