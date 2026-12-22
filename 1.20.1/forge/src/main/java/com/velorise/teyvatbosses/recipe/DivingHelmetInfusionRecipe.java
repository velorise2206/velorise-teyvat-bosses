package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.AbyssalDivingHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * Custom crafting recipe infusing any vanilla or modded helmet placed between two
 * Abyssal Clockwork Gears ({@code [Gear][Helmet][Gear]}) with Abyssal Diving Gear,
 * preserving all enchantments, durability, trim, and custom data.
 */
public class DivingHelmetInfusionRecipe extends CustomRecipe {

    private static Supplier<RecipeSerializer<?>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<?>> supplier) {
        serializerSupplier = supplier;
    }

    public DivingHelmetInfusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isGear(ItemStack stack) {
        Item catalyst = TeyvatBossesItems.waterThatFailedToTranscend();
        return catalyst != null && !stack.isEmpty() && stack.is(catalyst);
    }

    private static boolean isInfusableHelmet(ItemStack stack) {
        return !stack.isEmpty()
                && ((stack.getItem() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.HELMET)
                        || (stack.getItem() instanceof Equipable eq && eq.getEquipmentSlot() == EquipmentSlot.HEAD)
                        || stack.is(ItemTags.HEAD_ARMOR))
                && !AbyssalDivingHelper.hasAbyssalDiving(stack);
    }

    private static ItemStack findHelmetInPattern(CraftingInput input) {
        if (input.width() < 3 || input.ingredientCount() != 3) {
            return ItemStack.EMPTY;
        }
        for (int r = 0; r < input.height(); r++) {
            for (int c = 0; c <= input.width() - 3; c++) {
                ItemStack left = input.getItem(c, r);
                ItemStack center = input.getItem(c + 1, r);
                ItemStack right = input.getItem(c + 2, r);
                if (isGear(left) && isInfusableHelmet(center) && isGear(right)) {
                    return center;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !findHelmetInPattern(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack helmet = findHelmetInPattern(input);
        return helmet.isEmpty() ? ItemStack.EMPTY : AbyssalDivingHelper.infuseHelmet(helmet);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializerSupplier != null ? serializerSupplier.get() : null;
    }
}
