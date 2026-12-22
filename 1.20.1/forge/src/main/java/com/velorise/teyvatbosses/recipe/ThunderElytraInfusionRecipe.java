package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Custom crafting recipe: [Storm Beads][Any Elytra][Storm Beads] -> standalone Thunder Surge Elytra (preserving enchantments &amp; name). */
public class ThunderElytraInfusionRecipe extends CustomRecipe {
    private static Supplier<RecipeSerializer<ThunderElytraInfusionRecipe>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<ThunderElytraInfusionRecipe>> s) {
        serializerSupplier = s;
    }

    public ThunderElytraInfusionRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        Item beads = TeyvatBossesItems.stormBeads();
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        int w = input.getWidth();
        int h = input.getHeight();
        if (beads == null || thunderElytra == null || w < 3) return false;
        int totalNonEmpty = 0;
        for (int i = 0; i < input.getContainerSize(); i++) {
            if (!input.getItem(i).isEmpty()) totalNonEmpty++;
        }
        if (totalNonEmpty != 3) return false;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c <= w - 3; c++) {
                ItemStack left = input.getItem(r * w + c);
                ItemStack mid = input.getItem(r * w + c + 1);
                ItemStack right = input.getItem(r * w + c + 2);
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
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        if (thunderElytra == null) return ItemStack.EMPTY;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack st = input.getItem(i);
            if (ThunderElytraHelper.isElytraItem(st) && !st.is(thunderElytra)) {
                ItemStack out = new ItemStack(thunderElytra);
                if (st.isEnchanted()) {
                    EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(st), out);
                }
                if (st.hasCustomHoverName()) {
                    out.setHoverName(st.getHoverName());
                }
                return out;
            }
        }
        return ItemStack.EMPTY;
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
