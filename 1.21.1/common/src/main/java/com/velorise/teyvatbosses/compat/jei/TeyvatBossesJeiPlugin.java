package com.velorise.teyvatbosses.compat.jei;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.item.AbyssalDivingHelper;
import com.velorise.teyvatbosses.item.VerdantSporeHelper;
import com.velorise.teyvatbosses.item.AnemoDoubleJumpHelper;
import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Equipable;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JEI Information &amp; Custom Recipe Display Plugin for Velorise: Teyvat Bosses
 * (shared across NeoForge 1.21.1 &amp; Fabric 1.21.1).
 *
 * <p>Registers:
 * <ul>
 *   <li>Crafting grid previews for {@code [Anemo Prism Cube][Boots][Anemo Prism Cube]} Windborne Double Jump infusion.</li>
 *   <li>Drop sources, outdoor assembly instructions, and control guides for all modular vehicles,
 *       turrets, companions, armor sets, Goldflame Qucusaur mount items, fuel blocks, and boss music discs.</li>
 * </ul>
 */
@JeiPlugin
public final class TeyvatBossesJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = TeyvatBossesConstants.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 0. Register visible Crafting Table recipes for the custom Anemo Boots Infusion ([Cube][Boots][Cube])
        registerAnemoBootsInfusionPreviews(registration);
        registerDivingHelmetInfusionPreviews(registration);
        registerVerdantChestplateInfusionPreviews(registration);
        registerThunderLeggingsInfusionPreviews(registration);
        registerThunderElytraInfusionPreviews(registration);

        // 1. Ruin Submersible (3 modular parts)
        addInfo(registration, TeyvatBossesItems.nautilusGear(), "jei.velorise_teyvat_bosses.nautilus_gear");
        addInfo(registration, TeyvatBossesItems.ruinSubHull(), "jei.velorise_teyvat_bosses.ruin_sub");
        addInfo(registration, TeyvatBossesItems.ruinSubPropeller(), "jei.velorise_teyvat_bosses.ruin_sub");
        addInfo(registration, TeyvatBossesItems.ruinSubTorpedoPod(), "jei.velorise_teyvat_bosses.ruin_sub");

        // 2. Pilotable Ruin Mech (5 modular parts)
        addInfo(registration, TeyvatBossesItems.mechCore(), "jei.velorise_teyvat_bosses.ruin_mech");
        addInfo(registration, TeyvatBossesItems.mechLeftArm(), "jei.velorise_teyvat_bosses.ruin_mech");
        addInfo(registration, TeyvatBossesItems.mechRightArm(), "jei.velorise_teyvat_bosses.ruin_mech");
        addInfo(registration, TeyvatBossesItems.mechLeftLeg(), "jei.velorise_teyvat_bosses.ruin_mech");
        addInfo(registration, TeyvatBossesItems.mechRightLeg(), "jei.velorise_teyvat_bosses.ruin_mech");

        // 3. Cryo Turret (3 modular parts)
        addInfo(registration, TeyvatBossesItems.cryoTurretRoot(), "jei.velorise_teyvat_bosses.cryo_turret");
        addInfo(registration, TeyvatBossesItems.cryoTurretStem(), "jei.velorise_teyvat_bosses.cryo_turret");
        addInfo(registration, TeyvatBossesItems.cryoTurretCorolla(), "jei.velorise_teyvat_bosses.cryo_turret");

        // 4. Anemo Cube Companion (8 cubes assembled on 1 block) & Anemo Boots Infusion
        addInfo(registration, TeyvatBossesItems.anemoPrismCube(), "jei.velorise_teyvat_bosses.anemo_cube");

        // 5. Geo Tunnel Driller (crafted from Primordial Jade + 1-2 vanilla Chests)
        addInfo(registration, TeyvatBossesItems.geoDrillerChassis(), "jei.velorise_teyvat_bosses.geo_driller");
        addInfo(registration, TeyvatBossesItems.geoDrillerDrill(), "jei.velorise_teyvat_bosses.geo_driller");
        addInfo(registration, TeyvatBossesItems.geoDrillerEngine(), "jei.velorise_teyvat_bosses.geo_driller");

        // 6. Primordial Jade, Geo Scale Ingot & Primo Geovishap Dragon-Scale Armor
        addInfo(registration, TeyvatBossesItems.primordialJade(), "jei.velorise_teyvat_bosses.primordial_jade");
        addInfo(registration, TeyvatBossesItems.primordialGeoIngot(), "jei.velorise_teyvat_bosses.geovishap_armor");
        addInfo(registration, TeyvatBossesItems.geovishapHelmet(), "jei.velorise_teyvat_bosses.geovishap_armor");
        addInfo(registration, TeyvatBossesItems.geovishapChestplate(), "jei.velorise_teyvat_bosses.geovishap_armor");
        addInfo(registration, TeyvatBossesItems.geovishapLeggings(), "jei.velorise_teyvat_bosses.geovishap_armor");
        addInfo(registration, TeyvatBossesItems.geovishapBoots(), "jei.velorise_teyvat_bosses.geovishap_armor");

        // 7. Goldflame Qucusaur Mount Egg & Crest
        addInfo(registration, TeyvatBossesItems.goldflameQucusaurCrest(), "jei.velorise_teyvat_bosses.goldflame_crest");

        // 7b. Jadeplume Terrorshroom Majestic Hooked Beak & Verdant Spore Chestplate Infusion
        addInfo(registration, TeyvatBossesItems.majesticHookedBeak(), "jei.velorise_teyvat_bosses.majestic_hooked_beak");

        // 7c. Thunder Manifestation Storm Beads & Thunder Surge Elytra
        addInfo(registration, TeyvatBossesItems.stormBeads(), "jei.velorise_teyvat_bosses.storm_beads");
        addInfo(registration, TeyvatBossesItems.thunderElytra(), "jei.velorise_teyvat_bosses.storm_beads");

        // 7d. Hydro Tulpa drops -> Abyssal Diving Helmet Infusion
        addInfo(registration, TeyvatBossesItems.waterThatFailedToTranscend(), "jei.velorise_teyvat_bosses.water_that_failed_to_transcend");
        addInfo(registration, TeyvatBossesItems.tidebreaker(), "jei.velorise_teyvat_bosses.tidebreaker");

        // 8. High-Density Vehicle Fuel Block
        addInfo(registration, TeyvatBossesItems.condensedRedstoneBlock(), "jei.velorise_teyvat_bosses.condensed_redstone");
        addInfo(registration, TeyvatBossesItems.eternalStormBattery(), "jei.velorise_teyvat_bosses.eternal_storm_battery");

        // 9. All 8 Boss Music Discs
        addInfo(registration, TeyvatBossesItems.anemoDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.cryoDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.ruinGuardDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.primoGeovishapDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.goldflameQucusaurDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.jadeplumeDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.thunderManifestationDisc(), "jei.velorise_teyvat_bosses.music_discs");
        addInfo(registration, TeyvatBossesItems.hydroTulpaDisc(), "jei.velorise_teyvat_bosses.music_discs");
    }

    private static List<Item> collectSlotArmors(ArmorItem.Type armorType, EquipmentSlot slot, net.minecraft.tags.TagKey<Item> tag, Item... priorityItems) {
        List<Item> list = new ArrayList<>();
        for (Item it : priorityItems) {
            if (it != null && !list.contains(it)) list.add(it);
        }
        for (Item it : BuiltInRegistries.ITEM) {
            if (list.size() >= 24) break;
            if (list.contains(it)) continue;
            ItemStack probe = new ItemStack(it);
            boolean match = (it instanceof ArmorItem a && a.getType() == armorType)
                    || (it instanceof Equipable eq && eq.getEquipmentSlot() == slot && !(it instanceof ElytraItem))
                    || probe.is(tag);
            if (match) list.add(it);
        }
        return list;
    }

    private static void registerDivingHelmetInfusionPreviews(IRecipeRegistration registration) {
        Item catalyst = TeyvatBossesItems.waterThatFailedToTranscend();
        if (catalyst == null) return;
        List<Item> helmets = collectSlotArmors(ArmorItem.Type.HELMET, EquipmentSlot.HEAD, ItemTags.HEAD_ARMOR,
                Items.IRON_HELMET, Items.DIAMOND_HELMET, Items.NETHERITE_HELMET, Items.TURTLE_HELMET, TeyvatBossesItems.geovishapHelmet());
        List<RecipeHolder<CraftingRecipe>> holders = new ArrayList<>();
        int idx = 0;
        for (Item helm : helmets) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(
                    Map.of('G', Ingredient.of(catalyst), 'H', Ingredient.of(helm)),
                    List.of("GHG")
            );
            ItemStack out = AbyssalDivingHelper.infuseHelmet(new ItemStack(helm));
            holders.add(new RecipeHolder<>(TeyvatBossesConstants.id("jei_diving_helmet_infusion_" + (idx++)),
                    new ShapedRecipe("diving_helmet_infusion", CraftingBookCategory.EQUIPMENT, pattern, out)));
        }
        if (!holders.isEmpty()) registration.addRecipes(RecipeTypes.CRAFTING, holders);
    }

    private static void registerVerdantChestplateInfusionPreviews(IRecipeRegistration registration) {
        Item beak = TeyvatBossesItems.majesticHookedBeak();
        if (beak == null) return;
        List<Item> chests = collectSlotArmors(ArmorItem.Type.CHESTPLATE, EquipmentSlot.CHEST, ItemTags.CHEST_ARMOR,
                Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE, TeyvatBossesItems.geovishapChestplate());
        List<RecipeHolder<CraftingRecipe>> holders = new ArrayList<>();
        int idx = 0;
        for (Item chest : chests) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(
                    Map.of('B', Ingredient.of(beak), 'C', Ingredient.of(chest)),
                    List.of("BCB")
            );
            ItemStack out = VerdantSporeHelper.infuseChestplate(new ItemStack(chest));
            holders.add(new RecipeHolder<>(TeyvatBossesConstants.id("jei_verdant_chestplate_infusion_" + (idx++)),
                    new ShapedRecipe("verdant_chestplate_infusion", CraftingBookCategory.EQUIPMENT, pattern, out)));
        }
        if (!holders.isEmpty()) registration.addRecipes(RecipeTypes.CRAFTING, holders);
    }

    private static void registerAnemoBootsInfusionPreviews(IRecipeRegistration registration) {
        Item cube = TeyvatBossesItems.anemoPrismCube();
        if (cube == null) return;
        List<Item> bootsList = collectSlotArmors(ArmorItem.Type.BOOTS, EquipmentSlot.FEET, ItemTags.FOOT_ARMOR,
                Items.IRON_BOOTS, Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS, TeyvatBossesItems.geovishapBoots());
        List<RecipeHolder<CraftingRecipe>> holders = new ArrayList<>();
        int idx = 0;
        for (Item boots : bootsList) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(
                    Map.of('C', Ingredient.of(cube), 'B', Ingredient.of(boots)),
                    List.of("CBC")
            );
            ItemStack out = AnemoDoubleJumpHelper.infuseBoots(new ItemStack(boots));
            holders.add(new RecipeHolder<>(TeyvatBossesConstants.id("jei_anemo_boots_infusion_" + (idx++)),
                    new ShapedRecipe("anemo_boots_infusion", CraftingBookCategory.EQUIPMENT, pattern, out)));
        }
        if (!holders.isEmpty()) registration.addRecipes(RecipeTypes.CRAFTING, holders);
    }

    private static void registerThunderLeggingsInfusionPreviews(IRecipeRegistration registration) {
        Item beads = TeyvatBossesItems.stormBeads();
        if (beads == null) return;
        List<Item> legsList = collectSlotArmors(ArmorItem.Type.LEGGINGS, EquipmentSlot.LEGS, ItemTags.LEG_ARMOR,
                Items.IRON_LEGGINGS, Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS, TeyvatBossesItems.geovishapLeggings());
        List<RecipeHolder<CraftingRecipe>> holders = new ArrayList<>();
        int idx = 0;
        for (Item legs : legsList) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(
                    Map.of('S', Ingredient.of(beads), 'L', Ingredient.of(legs)),
                    List.of("SLS")
            );
            ItemStack out = ThunderLeggingsHelper.infuseLeggings(new ItemStack(legs));
            holders.add(new RecipeHolder<>(TeyvatBossesConstants.id("jei_thunder_leggings_infusion_" + (idx++)),
                    new ShapedRecipe("thunder_leggings_infusion", CraftingBookCategory.EQUIPMENT, pattern, out)));
        }
        if (!holders.isEmpty()) registration.addRecipes(RecipeTypes.CRAFTING, holders);
    }

    private static void registerThunderElytraInfusionPreviews(IRecipeRegistration registration) {
        Item beads = TeyvatBossesItems.stormBeads();
        Item thunderElytra = TeyvatBossesItems.thunderElytra();
        if (beads == null || thunderElytra == null) return;
        ShapedRecipePattern pat = ShapedRecipePattern.of(
                Map.of('S', Ingredient.of(beads), 'E', Ingredient.of(Items.ELYTRA)),
                List.of("SES")
        );
        List<RecipeHolder<CraftingRecipe>> holders = List.of(
                new RecipeHolder<>(TeyvatBossesConstants.id("jei_thunder_elytra_infusion_0"),
                        new ShapedRecipe("thunder_elytra_infusion", CraftingBookCategory.EQUIPMENT, pat,
                                new ItemStack(thunderElytra)))
        );
        registration.addRecipes(RecipeTypes.CRAFTING, holders);
    }

    private static void addInfo(IRecipeRegistration reg, Item item, String key) {
        if (item != null) {
            reg.addIngredientInfo(item, Component.translatable(key));
        }
    }
}
