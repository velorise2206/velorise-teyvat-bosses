package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Custom crafting recipe: [Storm Beads][Any Elytra][Storm Beads] -> Thunder Surge infused Elytra. */
public class ThunderElytraInfusionRecipe extends CustomRecipe {
    private static Supplier<RecipeSerializer<ThunderElytraInfusionRecipe>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<ThunderElytraInfusionRecipe>> s) {
        serializerSupplier = s;
    }

    public ThunderElytraInfusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        Item beads = TeyvatBossesItems.stormBeads();
        if (beads == null || input.width() < 3) return false;
        int totalNonEmpty = 0;
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) totalNonEmpty++;
        }
        if (totalNonEmpty != 3) return false;
        for (int r = 0; r < input.height(); r++) {
            for (int c = 0; c <= input.width() - 3; c++) {
                ItemStack left = input.getItem(c, r);
                ItemStack mid = input.getItem(c + 1, r);
                ItemStack right = input.getItem(c + 2, r);
                if (left.is(beads) && right.is(beads)
                        && ThunderElytraHelper.isElytraItem(mid)
                        && !ThunderElytraHelper.hasThunderSurge(mid)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (ThunderElytraHelper.isElytraItem(st)) {
                return ThunderElytraHelper.infuseElytra(st);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override public boolean canCraftInDimensions(int width, int height) { return width >= 3 && height >= 1; }
    @Override public RecipeSerializer<?> getSerializer() { return serializerSupplier.get(); }
}
