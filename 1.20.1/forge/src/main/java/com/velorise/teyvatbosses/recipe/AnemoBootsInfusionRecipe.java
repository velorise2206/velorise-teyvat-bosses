package com.velorise.teyvatbosses.recipe;

import com.velorise.teyvatbosses.item.AnemoDoubleJumpHelper;
import com.velorise.teyvatbosses.item.AnemoPrismCubeItem;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * Custom crafting recipe infusing any vanilla or modded boots placed between two
 * {@link AnemoPrismCubeItem}s ({@code [Cube][Boots][Cube]}) with Windborne Double Jump,
 * preserving all enchantments, durability, trim, and custom data.
 */
public class AnemoBootsInfusionRecipe extends CustomRecipe {

    private static Supplier<RecipeSerializer<?>> serializerSupplier;

    public static void bindSerializer(Supplier<RecipeSerializer<?>> supplier) {
        serializerSupplier = supplier;
    }

    public AnemoBootsInfusionRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static boolean isCube(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof AnemoPrismCubeItem;
    }

    private static boolean isInfusableBoots(ItemStack stack) {
        return !stack.isEmpty()
                && ((stack.getItem() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.BOOTS)
                        || (stack.getItem() instanceof Equipable eq && eq.getEquipmentSlot() == EquipmentSlot.FEET))
                && !AnemoDoubleJumpHelper.hasAnemoDoubleJump(stack);
    }

    private static ItemStack findBootsInPattern(CraftingContainer input) {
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
                if (isCube(left) && isInfusableBoots(center) && isCube(right)) {
                    return center;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return !findBootsInPattern(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        ItemStack boots = findBootsInPattern(input);
        return boots.isEmpty() ? ItemStack.EMPTY : AnemoDoubleJumpHelper.infuseBoots(boots);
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
