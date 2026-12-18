package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Custom crafting recipe: [Storm Beads][Any Elytra][Storm Beads] -> standalone Thunder Surge Elytra (preserving enchantments & name). */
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
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        if (beads == null || thunderElytra == null || input.width() < 3) return false;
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
                        && !mid.is(thunderElytra)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        if (thunderElytra == null) return ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (ThunderElytraHelper.isElytraItem(st) && !st.is(thunderElytra)) {
                ItemStack out = new ItemStack(thunderElytra);
                if (st.has(DataComponents.ENCHANTMENTS)) {
                    out.set(DataComponents.ENCHANTMENTS, st.get(DataComponents.ENCHANTMENTS));
                }
                if (st.has(DataComponents.CUSTOM_NAME)) {
                    out.set(DataComponents.CUSTOM_NAME, st.get(DataComponents.CUSTOM_NAME));
                }
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override public boolean canCraftInDimensions(int width, int height) { return width >= 3 && height >= 1; }
    @Override public RecipeSerializer<?> getSerializer() { return serializerSupplier.get(); }
}
