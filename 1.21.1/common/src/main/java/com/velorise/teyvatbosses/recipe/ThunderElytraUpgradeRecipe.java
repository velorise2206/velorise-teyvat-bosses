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

/** Custom crafting recipe: 4 Storm Beads around an Elytra -> standalone Thunder Surge Elytra item. */
public class ThunderElytraUpgradeRecipe extends CustomRecipe {
    private static Supplier<RecipeSerializer<ThunderElytraUpgradeRecipe>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<ThunderElytraUpgradeRecipe>> s) {
        serializerSupplier = s;
    }

    public ThunderElytraUpgradeRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        Item beads = TeyvatBossesItems.stormBeads();
        if (beads == null || input.width() < 3 || input.height() < 3) return false;
        ItemStack mid = input.getItem(1, 1);
        if (!ThunderElytraHelper.isElytraItem(mid) || mid.is(TeyvatBossesItems.thunderElytra())) return false;
        int beadCount = 0;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (r == 1 && c == 1) continue;
                ItemStack s = input.getItem(c, r);
                boolean cardinal = (r == 1 || c == 1);
                if (cardinal) {
                    if (!s.is(beads)) return false;
                    beadCount++;
                } else if (!s.isEmpty()) {
                    return false;
                }
            }
        }
        return beadCount == 4;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        if (thunderElytra == null) return ItemStack.EMPTY;
        ItemStack mid = input.getItem(1, 1);
        ItemStack out = new ItemStack(thunderElytra);
        if (mid.has(DataComponents.ENCHANTMENTS)) {
            out.set(DataComponents.ENCHANTMENTS, mid.get(DataComponents.ENCHANTMENTS));
        }
        if (mid.has(DataComponents.CUSTOM_NAME)) {
            out.set(DataComponents.CUSTOM_NAME, mid.get(DataComponents.CUSTOM_NAME));
        }
        return out;
    }

    @Override public boolean canCraftInDimensions(int width, int height) { return width >= 3 && height >= 3; }
    @Override public RecipeSerializer<?> getSerializer() { return serializerSupplier.get(); }
}
