package com.velorise.teyvatbosses.fabric.mixin;

import com.velorise.teyvatbosses.item.TidebreakerItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Prevents the Enchanting Table and random enchantment rolls from offering Fire Aspect
 * on {@link TidebreakerItem}, preserving its innate Hydro infusion.
 */
@Mixin(EnchantmentHelper.class)
public abstract class TidebreakerEnchantmentMixin {

    @Inject(require = 0, method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void velorise$filterFireAspectForTidebreaker(
            int level,
            ItemStack stack,
            Stream<Holder<Enchantment>> possibleEnchantments,
            CallbackInfoReturnable<List<EnchantmentInstance>> cir
    ) {
        if (stack != null && stack.getItem() instanceof TidebreakerItem) {
            List<EnchantmentInstance> results = cir.getReturnValue();
            if (results != null && !results.isEmpty()) {
                results.removeIf(inst -> inst.enchantment.is(Enchantments.FIRE_ASPECT));
            }
        }
    }
}
