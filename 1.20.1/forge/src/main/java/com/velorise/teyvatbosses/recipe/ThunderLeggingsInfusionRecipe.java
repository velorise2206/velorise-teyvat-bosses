package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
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

    public ThunderLeggingsInfusionRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static boolean isStormBeads(ItemStack stack) {
        Item beads = TeyvatBossesItems.stormBeads();
        return beads != null && !stack.isEmpty() && stack.is(beads);
    }

    private static boolean isInfusableLeggings(ItemStack stack) {
        return !stack.isEmpty()
                && ((stack.getItem() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.LEGGINGS)
                        || (stack.getItem() instanceof Equipable eq && eq.getEquipmentSlot() == EquipmentSlot.LEGS))
                && !ThunderLeggingsHelper.hasThunderDash(stack);
    }

    private static ItemStack findLeggingsInPattern(CraftingContainer input) {
        int w = input.getWidth();
        int h = input.getHeight();
        if (w < 3) return ItemStack.EMPTY;
        int nonEmpty = 0;
        for (int i = 0; i < input.getContainerSize(); i++) {
            if (!input.getItem(i).isEmpty()) nonEmpty++;
        }
        if (nonEmpty != 3) return ItemStack.EMPTY;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c <= w - 3; c++) {
                ItemStack left = input.getItem(r * w + c);
                ItemStack center = input.getItem(r * w + c + 1);
                ItemStack right = input.getItem(r * w + c + 2);
                if (isStormBeads(left) && isInfusableLeggings(center) && isStormBeads(right)) {
                    return center;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return !findLeggingsInPattern(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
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
