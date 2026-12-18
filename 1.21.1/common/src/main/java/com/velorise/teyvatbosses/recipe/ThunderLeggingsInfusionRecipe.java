package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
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
 * Custom crafting recipe infusing any vanilla or modded leggings placed between two
 * Storm Beads ({@code [Storm Beads][Leggings][Storm Beads]}) with Thunder Dash,
 * preserving all enchantments, durability, trim, and custom data.
 */
public class ThunderLeggingsInfusionRecipe extends CustomRecipe {

    private static Supplier<RecipeSerializer<?>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<?>> supplier) {
        serializerSupplier = supplier;
    }

    public ThunderLeggingsInfusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isStormBeads(ItemStack stack) {
        Item beads = TeyvatBossesItems.stormBeads();
        return beads != null && !stack.isEmpty() && stack.is(beads);
    }

    private static boolean isInfusableLeggings(ItemStack stack) {
        return !stack.isEmpty()
                && ((stack.getItem() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.LEGGINGS)
                        || (stack.getItem() instanceof Equipable eq && eq.getEquipmentSlot() == EquipmentSlot.LEGS)
                        || stack.is(ItemTags.LEG_ARMOR))
                && !ThunderLeggingsHelper.hasThunderDash(stack);
    }

    private static ItemStack findLeggingsInPattern(CraftingInput input) {
        if (input.width() < 3 || input.ingredientCount() != 3) {
            return ItemStack.EMPTY;
        }
        for (int r = 0; r < input.height(); r++) {
            for (int c = 0; c <= input.width() - 3; c++) {
                ItemStack left = input.getItem(c, r);
                ItemStack center = input.getItem(c + 1, r);
                ItemStack right = input.getItem(c + 2, r);
                if (isStormBeads(left) && isInfusableLeggings(center) && isStormBeads(right)) {
                    return center;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !findLeggingsInPattern(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack legs = findLeggingsInPattern(input);
        return legs.isEmpty() ? ItemStack.EMPTY : ThunderLeggingsHelper.infuseLeggings(legs);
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
