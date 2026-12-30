package com.velorise.teyvatbosses.fabric;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.block.BossTrophyBlock;
import com.velorise.teyvatbosses.block.HydroMembraneBlock;
import com.velorise.teyvatbosses.block.BossTrophyBlockEntity;
import com.velorise.teyvatbosses.entity.AnemoCompanionEntity;
import com.velorise.teyvatbosses.entity.AnemoHypostasisEntity;
import com.velorise.teyvatbosses.entity.AnemoMissileProjectile;
import com.velorise.teyvatbosses.entity.AnemoTornadoEntity;
import com.velorise.teyvatbosses.entity.AnemoWindOrbEntity;
import com.velorise.teyvatbosses.entity.BossRespawnAnchorEntity;
import com.velorise.teyvatbosses.entity.CryoIceSpikeEntity;
import com.velorise.teyvatbosses.entity.CryoIcicleProjectile;
import com.velorise.teyvatbosses.entity.CryoRegisvineEntity;
import com.velorise.teyvatbosses.entity.CryoTurretEntity;
import com.velorise.teyvatbosses.entity.GeoDrillerEntity;
import com.velorise.teyvatbosses.entity.PrimoGeovishapEntity;
import com.velorise.teyvatbosses.entity.PrimoGeovishapPartEntity;
import com.velorise.teyvatbosses.entity.PrimoInfusedStoneEntity;
import com.velorise.teyvatbosses.entity.RuinGuardEntity;
import com.velorise.teyvatbosses.entity.RuinMechEntity;
import com.velorise.teyvatbosses.entity.RuinMissileProjectile;
import com.velorise.teyvatbosses.entity.RuinNautilusEntity;
import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import com.velorise.teyvatbosses.entity.RuinTorpedoProjectile;
import com.velorise.teyvatbosses.entity.TrounceBlossomEntity;
import com.velorise.teyvatbosses.entity.WindCurrentEntity;
import com.velorise.teyvatbosses.item.AnemoDoubleJumpHelper;
import com.velorise.teyvatbosses.compat.StavesBatteryDischargeHelper;
import com.velorise.teyvatbosses.item.ThunderLeggingsHelper;
import com.velorise.teyvatbosses.item.AnemoPrismCubeItem;
import com.velorise.teyvatbosses.network.AnemoDoubleJumpPayload;
import com.velorise.teyvatbosses.network.ThunderLeggingsDashPayload;
import com.velorise.teyvatbosses.item.AbyssalDivingHelper;
import com.velorise.teyvatbosses.item.MajesticHookedBeakItem;
import com.velorise.teyvatbosses.item.StormBeadsItem;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import com.velorise.teyvatbosses.item.ThunderElytraItem;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import com.velorise.teyvatbosses.item.VerdantSporeHelper;
import com.velorise.teyvatbosses.recipe.AnemoBootsInfusionRecipe;
import com.velorise.teyvatbosses.recipe.ThunderLeggingsInfusionRecipe;
import com.velorise.teyvatbosses.recipe.DivingHelmetInfusionRecipe;
import com.velorise.teyvatbosses.recipe.ThunderElytraInfusionRecipe;
import com.velorise.teyvatbosses.recipe.VerdantChestplateInfusionRecipe;
import com.velorise.teyvatbosses.item.CryoTurretPartItem;
import com.velorise.teyvatbosses.item.EternalStormBatteryItem;
import com.velorise.teyvatbosses.item.GeoDrillerPartItem;
import com.velorise.teyvatbosses.item.GeovishapArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import com.velorise.teyvatbosses.item.RuinMechPartItem;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import com.velorise.teyvatbosses.item.RuinSubPartItem;
import com.velorise.teyvatbosses.item.TeyvatBossLocatorItem;
import com.velorise.teyvatbosses.entity.FlamewindFeatherEntity;
import com.velorise.teyvatbosses.entity.GoldflameFireballEntity;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurEntity;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import com.velorise.teyvatbosses.entity.ThunderCageEntity;
import com.velorise.teyvatbosses.entity.ThunderFeatherPlumeEntity;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
import com.velorise.teyvatbosses.entity.ThunderStrikeProbeEntity;
import com.velorise.teyvatbosses.entity.HalfTulpaEntity;
import com.velorise.teyvatbosses.entity.HydroBubbleProjectileEntity;
import com.velorise.teyvatbosses.entity.HydroSkyLanceEntity;
import com.velorise.teyvatbosses.entity.HydroSpearProjectileEntity;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
import com.velorise.teyvatbosses.entity.ThunderWallEntity;
import com.velorise.teyvatbosses.item.GoldflameQucusaurCrestItem;
import com.velorise.teyvatbosses.item.JadeplumeCrestItem;
import com.velorise.teyvatbosses.network.GeoDrillerControlPayload;
import com.velorise.teyvatbosses.network.GoldflameQucusaurControlPayload;
import com.velorise.teyvatbosses.network.JadeplumeMountControlPayload;
import com.velorise.teyvatbosses.network.RuinMechSkillPayload;
import com.velorise.teyvatbosses.network.RuinSubControlPayload;
import com.velorise.teyvatbosses.registry.TeyvatBossesBlocks;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import com.velorise.teyvatbosses.registry.TeyvatBossesStructures;
import com.velorise.teyvatbosses.worldgen.FlatArenaStructure;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.BlockItem;
import com.velorise.teyvatbosses.entity.DeviceEnergyHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.material.MapColor;

public class VeloriseTeyvatBossesFabric implements ModInitializer {

    private static BlockBehaviour.Properties trophyProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> 6);
    }

    public static final EntityType<CryoRegisvineEntity> CRYO_REGISVINE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("cryo_regisvine"),
            EntityType.Builder.of(CryoRegisvineEntity::new, MobCategory.MONSTER).sized(5.1F, 9.3F).clientTrackingRange(12).build("cryo_regisvine"));
    public static final EntityType<CryoIcicleProjectile> CRYO_ICICLE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("cryo_icicle"),
            EntityType.Builder.<CryoIcicleProjectile>of(CryoIcicleProjectile::new, MobCategory.MISC).sized(0.55F, 0.55F).fireImmune().clientTrackingRange(10).updateInterval(2).build("cryo_icicle"));
    public static final EntityType<CryoIceSpikeEntity> CRYO_ICE_SPIKE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("cryo_ice_spike"),
            EntityType.Builder.<CryoIceSpikeEntity>of(CryoIceSpikeEntity::new, MobCategory.MISC).sized(1.6F, 3.6F).fireImmune().clientTrackingRange(10).updateInterval(2).build("cryo_ice_spike"));
    public static final EntityType<BossRespawnAnchorEntity> BOSS_RESPAWN_ANCHOR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("boss_respawn_anchor"),
            EntityType.Builder.<BossRespawnAnchorEntity>of(BossRespawnAnchorEntity::new, MobCategory.MISC).sized(1.4F, 2.2F).fireImmune().clientTrackingRange(10).updateInterval(10).build("boss_respawn_anchor"));

    public static final EntityType<AnemoHypostasisEntity> ANEMO_HYPOSTASIS = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("anemo_hypostasis"),
            EntityType.Builder.of(AnemoHypostasisEntity::new, MobCategory.MONSTER).sized(3.9F, 4.8F).clientTrackingRange(14).build("anemo_hypostasis"));
    public static final EntityType<AnemoWindOrbEntity> ANEMO_WIND_ORB = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("anemo_wind_orb"),
            EntityType.Builder.<AnemoWindOrbEntity>of(AnemoWindOrbEntity::new, MobCategory.MISC).sized(1.2F, 1.2F).fireImmune().clientTrackingRange(12).updateInterval(2).build("anemo_wind_orb"));
    public static final EntityType<AnemoTornadoEntity> ANEMO_TORNADO = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("anemo_tornado"),
            EntityType.Builder.<AnemoTornadoEntity>of(AnemoTornadoEntity::new, MobCategory.MISC).sized(2.4F, 6.0F).fireImmune().clientTrackingRange(14).updateInterval(2).build("anemo_tornado"));
    public static final EntityType<AnemoMissileProjectile> ANEMO_MISSILE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("anemo_missile"),
            EntityType.Builder.<AnemoMissileProjectile>of(AnemoMissileProjectile::new, MobCategory.MISC).sized(0.9F, 0.9F).fireImmune().clientTrackingRange(12).updateInterval(2).build("anemo_missile"));
    public static final EntityType<WindCurrentEntity> WIND_CURRENT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("wind_current"),
            EntityType.Builder.<WindCurrentEntity>of(WindCurrentEntity::new, MobCategory.MISC).sized(4.5F, 9.5F).fireImmune().clientTrackingRange(14).updateInterval(4).build("wind_current"));
    public static final EntityType<TrounceBlossomEntity> TROUNCE_BLOSSOM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("trounce_blossom"),
            EntityType.Builder.<TrounceBlossomEntity>of(TrounceBlossomEntity::new, MobCategory.MISC).sized(1.5F, 2.2F).fireImmune().clientTrackingRange(12).updateInterval(4).build("trounce_blossom"));

    public static final EntityType<RuinGuardEntity> RUIN_GUARD = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_guard"),
            EntityType.Builder.of(RuinGuardEntity::new, MobCategory.MONSTER).sized(4.88F, 8.1F).clientTrackingRange(16).build("ruin_guard"));
    public static final EntityType<RuinMissileProjectile> RUIN_MISSILE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_missile"),
            EntityType.Builder.<RuinMissileProjectile>of(RuinMissileProjectile::new, MobCategory.MISC).sized(0.75F, 0.75F).fireImmune().clientTrackingRange(12).updateInterval(2).build("ruin_missile"));
    public static final EntityType<RuinMechEntity> RUIN_MECH = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_mech"),
            EntityType.Builder.of(RuinMechEntity::new, MobCategory.MISC).sized(3.6F, 6.0F).clientTrackingRange(16).build("ruin_mech"));
    public static final EntityType<CryoTurretEntity> CRYO_TURRET = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("cryo_turret"),
            EntityType.Builder.of(CryoTurretEntity::new, MobCategory.MISC).sized(3.83F, 6.98F).clientTrackingRange(12).build("cryo_turret"));
    public static final EntityType<RuinNautilusEntity> RUIN_NAUTILUS = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_nautilus"),
            EntityType.Builder.of(RuinNautilusEntity::new, MobCategory.MONSTER).sized(4.6F, 3.8F).clientTrackingRange(16).build("ruin_nautilus"));
    public static final EntityType<RuinTorpedoProjectile> RUIN_TORPEDO = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_torpedo"),
            EntityType.Builder.<RuinTorpedoProjectile>of(RuinTorpedoProjectile::new, MobCategory.MISC).sized(0.7F, 0.7F).fireImmune().clientTrackingRange(12).updateInterval(2).build("ruin_torpedo"));
    public static final EntityType<RuinSubmersibleEntity> RUIN_SUBMERSIBLE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("ruin_submersible"),
            EntityType.Builder.of(RuinSubmersibleEntity::new, MobCategory.MISC).sized(3.4F, 2.6F).clientTrackingRange(14).build("ruin_submersible"));
    public static final EntityType<AnemoCompanionEntity> ANEMO_COMPANION = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("anemo_companion"),
            EntityType.Builder.of(AnemoCompanionEntity::new, MobCategory.MISC).sized(0.45F, 0.45F).clientTrackingRange(12).build("anemo_companion"));
    public static final EntityType<PrimoGeovishapEntity> PRIMO_GEOVISHAP = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("primo_geovishap"),
            EntityType.Builder.of(PrimoGeovishapEntity::new, MobCategory.MONSTER).sized(7.04F, 6.40F).clientTrackingRange(16).build("primo_geovishap"));
    public static final EntityType<GeoDrillerEntity> GEO_DRILLER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("geo_driller"),
            EntityType.Builder.of(GeoDrillerEntity::new, MobCategory.MISC).sized(2.4F, 2.1F).clientTrackingRange(14).build("geo_driller"));
    public static final EntityType<PrimoInfusedStoneEntity> PRIMO_INFUSED_STONE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("primo_infused_stone"),
            EntityType.Builder.<PrimoInfusedStoneEntity>of(PrimoInfusedStoneEntity::new, MobCategory.MISC).sized(1.3F, 2.2F).fireImmune().clientTrackingRange(14).updateInterval(2).build("primo_infused_stone"));
    public static final EntityType<GoldflameQucusaurEntity> GOLDFLAME_QUCUSAUR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("goldflame_qucusaur"),
            EntityType.Builder.of(GoldflameQucusaurEntity::new, MobCategory.MONSTER).sized(4.90F, 5.82F).fireImmune().clientTrackingRange(16).build("goldflame_qucusaur"));
    public static final EntityType<GoldflameQucusaurMountEntity> GOLDFLAME_QUCUSAUR_MOUNT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("goldflame_qucusaur_mount"),
            EntityType.Builder.of(GoldflameQucusaurMountEntity::new, MobCategory.CREATURE).sized(4.90F, 5.82F).fireImmune().clientTrackingRange(16).build("goldflame_qucusaur_mount"));
    public static final EntityType<FlamewindFeatherEntity> FLAMEWIND_FEATHER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("flamewind_feather"),
            EntityType.Builder.<FlamewindFeatherEntity>of(FlamewindFeatherEntity::new, MobCategory.MISC).sized(1.0F, 2.2F).fireImmune().clientTrackingRange(12).build("flamewind_feather"));
    public static final EntityType<GoldflameFireballEntity> GOLDFLAME_FIREBALL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("goldflame_fireball"),
            EntityType.Builder.<GoldflameFireballEntity>of(GoldflameFireballEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).build("goldflame_fireball"));
    public static final EntityType<JadeplumeTerrorshroomEntity> JADEPLUME_TERRORSHROOM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("jadeplume_terrorshroom"),
            EntityType.Builder.of(JadeplumeTerrorshroomEntity::new, MobCategory.MONSTER).sized(3.6F, 5.1F).clientTrackingRange(16).build("jadeplume_terrorshroom"));
    public static final EntityType<JadeplumeSporeProjectileEntity> JADEPLUME_SPORE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("jadeplume_spore"),
            EntityType.Builder.<JadeplumeSporeProjectileEntity>of(JadeplumeSporeProjectileEntity::new, MobCategory.MISC).sized(0.75F, 0.75F).fireImmune().clientTrackingRange(12).build("jadeplume_spore"));
    public static final EntityType<JadeplumeMountEntity> JADEPLUME_MOUNT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("jadeplume_mount"),
            EntityType.Builder.of(JadeplumeMountEntity::new, MobCategory.CREATURE).sized(3.6F, 5.1F).clientTrackingRange(16).build("jadeplume_mount"));
    public static final EntityType<ThunderManifestationEntity> THUNDER_MANIFESTATION = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("thunder_manifestation"),
            EntityType.Builder.of(ThunderManifestationEntity::new, MobCategory.MONSTER).sized(5.2F, 8.4F).clientTrackingRange(16).build("thunder_manifestation"));
    public static final EntityType<ThunderFeatherPlumeEntity> THUNDER_FEATHER_PLUME = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("thunder_feather_plume"),
            EntityType.Builder.<ThunderFeatherPlumeEntity>of(ThunderFeatherPlumeEntity::new, MobCategory.MISC).sized(0.65F, 0.65F).fireImmune().clientTrackingRange(12).build("thunder_feather_plume"));
    public static final EntityType<ThunderStrikeProbeEntity> THUNDER_STRIKE_PROBE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("thunder_strike_probe"),
            EntityType.Builder.<ThunderStrikeProbeEntity>of(ThunderStrikeProbeEntity::new, MobCategory.MISC).sized(0.9F, 2.2F).fireImmune().clientTrackingRange(12).build("thunder_strike_probe"));
    public static final EntityType<ThunderCageEntity> THUNDER_CAGE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("thunder_cage"),
            EntityType.Builder.<ThunderCageEntity>of(ThunderCageEntity::new, MobCategory.MISC).sized(4.6F, 3.6F).fireImmune().clientTrackingRange(12).build("thunder_cage"));
    public static final EntityType<ThunderWallEntity> THUNDER_WALL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("thunder_wall"),
            EntityType.Builder.<ThunderWallEntity>of(ThunderWallEntity::new, MobCategory.MISC).sized(4.4F, 3.8F).fireImmune().clientTrackingRange(12).build("thunder_wall"));
    public static final EntityType<HydroTulpaEntity> HYDRO_TULPA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("hydro_tulpa"),
            EntityType.Builder.of(HydroTulpaEntity::new, MobCategory.MONSTER).sized(5.6F, 8.8F).clientTrackingRange(16).build("hydro_tulpa"));
    public static final EntityType<HalfTulpaEntity> HALF_TULPA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("half_tulpa"),
            EntityType.Builder.of(HalfTulpaEntity::new, MobCategory.MONSTER).sized(1.1F, 1.45F).clientTrackingRange(12).build("half_tulpa"));
    public static final EntityType<HydroSpearProjectileEntity> HYDRO_SPEAR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("hydro_spear"),
            EntityType.Builder.<HydroSpearProjectileEntity>of(HydroSpearProjectileEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).updateInterval(1).build("hydro_spear"));
    public static final EntityType<HydroSkyLanceEntity> HYDRO_SKY_LANCE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("hydro_sky_lance"),
            EntityType.Builder.<HydroSkyLanceEntity>of(HydroSkyLanceEntity::new, MobCategory.MISC).sized(1.4F, 4.2F).fireImmune().clientTrackingRange(14).updateInterval(1).build("hydro_sky_lance"));
    public static final EntityType<HydroBubbleProjectileEntity> HYDRO_BUBBLE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("hydro_bubble"),
            EntityType.Builder.<HydroBubbleProjectileEntity>of(HydroBubbleProjectileEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).build("hydro_bubble"));
    public static final EntityType<PrimoGeovishapPartEntity> PRIMO_GEOVISHAP_PART = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, TeyvatBossesConstants.id("primo_geovishap_part"),
            EntityType.Builder.<PrimoGeovishapPartEntity>of(PrimoGeovishapPartEntity::new, MobCategory.MISC).sized(3.84F, 3.52F).fireImmune().noSave().noSummon().clientTrackingRange(16).updateInterval(1).build("primo_geovishap_part"));

    // 6 Boss Trophy Blocks
    public static final BossTrophyBlock CRYO_REGISVINE_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("cryo_regisvine_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE, trophyProps()));
    public static final BossTrophyBlock ANEMO_HYPOSTASIS_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("anemo_hypostasis_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS, trophyProps()));
    public static final BossTrophyBlock RUIN_GUARD_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("ruin_guard_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_RUIN_GUARD, trophyProps()));
    public static final BossTrophyBlock RUIN_NAUTILUS_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("ruin_nautilus_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_RUIN_NAUTILUS, trophyProps()));
    public static final BossTrophyBlock PRIMO_GEOVISHAP_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("primo_geovishap_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_PRIMO_GEOVISHAP, trophyProps()));
    public static final BossTrophyBlock GOLDFLAME_QUCUSAUR_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("goldflame_qucusaur_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR, trophyProps()));
    public static final BossTrophyBlock JADEPLUME_TERRORSHROOM_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("jadeplume_terrorshroom_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM, trophyProps()));
    public static final BossTrophyBlock THUNDER_MANIFESTATION_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("thunder_manifestation_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION, trophyProps()));
    public static final BossTrophyBlock HYDRO_TULPA_TROPHY = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("hydro_tulpa_trophy"),
            new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_HYDRO_TULPA, trophyProps()));
    public static final Block HYDRO_MEMBRANE = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("hydro_membrane"),
            new HydroMembraneBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(-1.0F, 3600000.0F).lightLevel(s -> 7)));
    public static final Block CONDENSED_REDSTONE_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("condensed_redstone_block"),
            new PoweredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK).strength(7.0F, 9.0F)));
    public static final Block ETERNAL_STORM_BATTERY_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK, TeyvatBossesConstants.id("eternal_storm_battery"),
            new PoweredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK).strength(8.0F, 12.0F).lightLevel(s -> 12)));

    public static final BlockEntityType<BossTrophyBlockEntity> BOSS_TROPHY_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, TeyvatBossesConstants.id("boss_trophy"),
            BlockEntityType.Builder.of(BossTrophyBlockEntity::new,
                    CRYO_REGISVINE_TROPHY, ANEMO_HYPOSTASIS_TROPHY,
                    RUIN_GUARD_TROPHY, RUIN_NAUTILUS_TROPHY, PRIMO_GEOVISHAP_TROPHY, GOLDFLAME_QUCUSAUR_TROPHY, JADEPLUME_TERRORSHROOM_TROPHY, THUNDER_MANIFESTATION_TROPHY, HYDRO_TULPA_TROPHY).build(null));

    // Trophy Block Items
    public static final Item CRYO_REGISVINE_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_regisvine_trophy"),
            new BlockItem(CRYO_REGISVINE_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item ANEMO_HYPOSTASIS_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("anemo_hypostasis_trophy"),
            new BlockItem(ANEMO_HYPOSTASIS_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item RUIN_GUARD_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_guard_trophy"),
            new BlockItem(RUIN_GUARD_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item RUIN_NAUTILUS_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_nautilus_trophy"),
            new BlockItem(RUIN_NAUTILUS_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item PRIMO_GEOVISHAP_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("primo_geovishap_trophy"),
            new BlockItem(PRIMO_GEOVISHAP_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item GOLDFLAME_QUCUSAUR_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("goldflame_qucusaur_trophy"),
            new BlockItem(GOLDFLAME_QUCUSAUR_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item JADEPLUME_TERRORSHROOM_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("jadeplume_terrorshroom_trophy"),
            new BlockItem(JADEPLUME_TERRORSHROOM_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item THUNDER_MANIFESTATION_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("thunder_manifestation_trophy"),
            new BlockItem(THUNDER_MANIFESTATION_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item HYDRO_TULPA_TROPHY_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("hydro_tulpa_trophy"),
            new BlockItem(HYDRO_TULPA_TROPHY, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item HYDRO_MEMBRANE_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("hydro_membrane"),
            new BlockItem(HYDRO_MEMBRANE, new Item.Properties().rarity(Rarity.RARE)));
    public static final Item CONDENSED_REDSTONE_BLOCK_ITEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("condensed_redstone_block"),
            new BlockItem(CONDENSED_REDSTONE_BLOCK, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item ETERNAL_STORM_BATTERY = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("eternal_storm_battery"),
            new EternalStormBatteryItem(ETERNAL_STORM_BATTERY_BLOCK, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    // Modular Salvage Parts & Gear
    public static final Item RUIN_MECH_CORE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_mech_core"),
            new RuinMechPartItem(RuinMechEntity.PART_CORE, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final Item RUIN_MECH_LEFT_ARM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_mech_left_arm"),
            new RuinMechPartItem(RuinMechEntity.PART_LEFT_ARM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item RUIN_MECH_RIGHT_ARM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_mech_right_arm"),
            new RuinMechPartItem(RuinMechEntity.PART_RIGHT_ARM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item RUIN_MECH_LEFT_LEG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_mech_left_leg"),
            new RuinMechPartItem(RuinMechEntity.PART_LEFT_LEG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item RUIN_MECH_RIGHT_LEG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_mech_right_leg"),
            new RuinMechPartItem(RuinMechEntity.PART_RIGHT_LEG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item CRYO_TURRET_ROOT = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_turret_root"),
            new CryoTurretPartItem(CryoTurretEntity.PART_ROOT, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item CRYO_TURRET_STEM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_turret_stem"),
            new CryoTurretPartItem(CryoTurretEntity.PART_STEM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item CRYO_TURRET_COROLLA = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_turret_corolla"),
            new CryoTurretPartItem(CryoTurretEntity.PART_COROLLA, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item ANEMO_PRISM_CUBE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("anemo_prism_cube"),
            new AnemoPrismCubeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RecipeSerializer<AnemoBootsInfusionRecipe> ANEMO_BOOTS_INFUSION_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, TeyvatBossesConstants.id("anemo_boots_infusion"),
            new SimpleCraftingRecipeSerializer<>(AnemoBootsInfusionRecipe::new));
    public static final RecipeSerializer<DivingHelmetInfusionRecipe> DIVING_HELMET_INFUSION_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, TeyvatBossesConstants.id("diving_helmet_infusion"),
            new SimpleCraftingRecipeSerializer<>(DivingHelmetInfusionRecipe::new));
    public static final RecipeSerializer<VerdantChestplateInfusionRecipe> VERDANT_CHESTPLATE_INFUSION_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, TeyvatBossesConstants.id("verdant_chestplate_infusion"),
            new SimpleCraftingRecipeSerializer<>(VerdantChestplateInfusionRecipe::new));
    public static final Item MAJESTIC_HOOKED_BEAK = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("majestic_hooked_beak"),
            new MajesticHookedBeakItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final RecipeSerializer<ThunderElytraInfusionRecipe> THUNDER_ELYTRA_INFUSION_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, TeyvatBossesConstants.id("thunder_elytra_infusion"),
            new SimpleCraftingRecipeSerializer<>(ThunderElytraInfusionRecipe::new));
    public static final RecipeSerializer<ThunderLeggingsInfusionRecipe> THUNDER_LEGGINGS_INFUSION_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, TeyvatBossesConstants.id("thunder_leggings_infusion"),
            new SimpleCraftingRecipeSerializer<>(ThunderLeggingsInfusionRecipe::new));
    public static final Item STORM_BEADS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("storm_beads"),
            new StormBeadsItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final Item WATER_THAT_FAILED_TO_TRANSCEND = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("water_that_failed_to_transcend"),
            new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final Item TIDEBREAKER = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("tidebreaker"),
            new TidebreakerItem(new Item.Properties().durability(2400).fireResistant().rarity(Rarity.EPIC)));
    public static final Item THUNDER_ELYTRA = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("thunder_elytra"),
            new ThunderElytraItem(new Item.Properties().durability(2160).rarity(Rarity.EPIC)));
    public static final Item NAUTILUS_GEAR = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("nautilus_gear"),
            new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final Item RUIN_SUB_HULL = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_sub_hull"),
            new RuinSubPartItem(RuinSubmersibleEntity.PART_HULL, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final Item RUIN_SUB_PROPELLER = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_sub_propeller"),
            new RuinSubPartItem(RuinSubmersibleEntity.PART_PROPELLER, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item RUIN_SUB_TORPEDO_POD = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_sub_torpedo_pod"),
            new RuinSubPartItem(RuinSubmersibleEntity.PART_TORPEDO_POD, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item GEO_DRILLER_CHASSIS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geo_driller_chassis"),
            new GeoDrillerPartItem(GeoDrillerEntity.PART_CHASSIS, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final Item GEO_DRILLER_DRILL = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geo_driller_drill"),
            new GeoDrillerPartItem(GeoDrillerEntity.PART_DRILL, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item GEO_DRILLER_ENGINE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geo_driller_engine"),
            new GeoDrillerPartItem(GeoDrillerEntity.PART_ENGINE, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // Primo Geovishap Primordial Jade, Geo Scale Ingot & Dragon-Scale Armor
    public static final Holder<ArmorMaterial> GEOVISHAP_ARMOR_MATERIAL = Registry.registerForHolder(
            BuiltInRegistries.ARMOR_MATERIAL, TeyvatBossesConstants.id("geovishap"),
            GeovishapArmorItem.createArmorMaterial());
    public static final Item PRIMORDIAL_JADE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("primordial_jade"),
            new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    public static final Item PRIMORDIAL_GEO_INGOT = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("primordial_geo_ingot"),
            new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    public static final Item GEOVISHAP_HELMET = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geovishap_helmet"),
            new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final Item GEOVISHAP_CHESTPLATE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geovishap_chestplate"),
            new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final Item GEOVISHAP_LEGGINGS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geovishap_leggings"),
            new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final Item GEOVISHAP_BOOTS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("geovishap_boots"),
            new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Teyvat Boss Locator Compass
    public static final Item CRYO_REGISVINE_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_regisvine_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 0));
    public static final Item ANEMO_HYPOSTASIS_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("anemo_hypostasis_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 1));
    public static final Item RUIN_GUARD_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_guard_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 2));
    public static final Item GOLDFLAME_QUCUSAUR_CREST = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("goldflame_qucusaur_crest"),
            new GoldflameQucusaurCrestItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final Item GOLDFLAME_QUCUSAUR_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("goldflame_qucusaur_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 4));
    public static final Item GOLDFLAME_QUCUSAUR_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("goldflame_qucusaur_spawn_egg"),
            new SpawnEggItem(GOLDFLAME_QUCUSAUR, 0xA81E16, 0xFFAE19, new Item.Properties()));
    public static final Item JADEPLUME_CREST = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("jadeplume_crest"),
            new JadeplumeCrestItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final Item JADEPLUME_TERRORSHROOM_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("jadeplume_terrorshroom_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 5));
    public static final Item JADEPLUME_TERRORSHROOM_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("jadeplume_terrorshroom_spawn_egg"),
            new SpawnEggItem(JADEPLUME_TERRORSHROOM, 0x2E6F56, 0xF7C143, new Item.Properties()));
    public static final Item THUNDER_MANIFESTATION_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("thunder_manifestation_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 6));
    public static final Item THUNDER_MANIFESTATION_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("thunder_manifestation_spawn_egg"),
            new SpawnEggItem(THUNDER_MANIFESTATION, 0x3B186B, 0xD966FF, new Item.Properties()));
    public static final Item HYDRO_TULPA_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("hydro_tulpa_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 7));
    public static final Item HYDRO_TULPA_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("hydro_tulpa_spawn_egg"),
            new SpawnEggItem(HYDRO_TULPA, 0x0B3D60, 0x4CE8FF, new Item.Properties()));
    public static final Item PRIMO_GEOVISHAP_COMPASS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("primo_geovishap_compass"),
            new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 3));

    // 5 Boss Spawn Eggs
    public static final Item CRYO_REGISVINE_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("cryo_regisvine_spawn_egg"),
            new SpawnEggItem(CRYO_REGISVINE, 0x1E4B7A, 0x9BE8FF, new Item.Properties()));
    public static final Item ANEMO_HYPOSTASIS_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("anemo_hypostasis_spawn_egg"),
            new SpawnEggItem(ANEMO_HYPOSTASIS, 0x1E3B42, 0x74F9DF, new Item.Properties()));
    public static final Item RUIN_GUARD_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_guard_spawn_egg"),
            new SpawnEggItem(RUIN_GUARD, 0x4E3C2B, 0xFFB338, new Item.Properties()));
    public static final Item RUIN_NAUTILUS_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("ruin_nautilus_spawn_egg"),
            new SpawnEggItem(RUIN_NAUTILUS, 0x1A3244, 0x22D3EE, new Item.Properties()));
    public static final Item PRIMO_GEOVISHAP_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("primo_geovishap_spawn_egg"),
            new SpawnEggItem(PRIMO_GEOVISHAP, 0x4A3828, 0xF5B841, new Item.Properties()));

    // Sounds
    public static final SoundEvent SOUND_CRYO_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.cryo_regisvine_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.cryo_regisvine_theme")));
    public static final SoundEvent SOUND_ANEMO_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.anemo_hypostasis_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.anemo_hypostasis_theme")));
    public static final SoundEvent SOUND_RUIN_GUARD_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.ruin_guard_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.ruin_guard_theme")));
    public static final SoundEvent SOUND_GOLDFLAME_QUCUSAUR_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.goldflame_qucusaur_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.goldflame_qucusaur_theme")));
    public static final SoundEvent SOUND_JADEPLUME_TERRORSHROOM_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme")));
    public static final SoundEvent SOUND_THUNDER_MANIFESTATION_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.thunder_manifestation_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.thunder_manifestation_theme")));
    public static final SoundEvent SOUND_HYDRO_TULPA_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.hydro_tulpa_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.hydro_tulpa_theme")));
    public static final SoundEvent SOUND_PRIMO_GEOVISHAP_THEME = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("music.primo_geovishap_theme"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.primo_geovishap_theme")));
    public static final SoundEvent SOUND_MECH_ENGINE_HUM = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_engine_hum"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_engine_hum")));
    public static final SoundEvent SOUND_MECH_LOCKON_BEEP = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_lockon_beep"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_lockon_beep")));
    public static final SoundEvent SOUND_MECH_VISOR_SEAL = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_visor_seal"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_visor_seal")));
    public static final SoundEvent SOUND_MECH_SERVO_WHIR = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_servo_whir"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_servo_whir")));
    public static final SoundEvent SOUND_MECH_JOINT_CREAK = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_joint_creak"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_joint_creak")));
    public static final SoundEvent SOUND_MECH_METAL_CLANK = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_metal_clank"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_metal_clank")));
    public static final SoundEvent SOUND_MECH_HYDRAULIC_HISS = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.mech_hydraulic_hiss"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_hydraulic_hiss")));
    public static final SoundEvent SOUND_SUB_PROPELLER_HUM = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.sub_propeller_hum"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_propeller_hum")));
    public static final SoundEvent SOUND_SUB_SONAR_PING = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.sub_sonar_ping"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_sonar_ping")));
    public static final SoundEvent SOUND_SUB_TORPEDO_LAUNCH = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.sub_torpedo_launch"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_torpedo_launch")));
    public static final SoundEvent SOUND_SUB_BALLAST_HISS = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.sub_ballast_hiss"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_ballast_hiss")));
    public static final SoundEvent SOUND_DRILL_ENGINE_IDLE = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.drill_engine_idle"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.drill_engine_idle")));
    public static final SoundEvent SOUND_DRILL_BORE_SPIN = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.drill_bore_spin"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.drill_bore_spin")));
    public static final SoundEvent SOUND_RUIN_GUARD_SPEECH = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.ruin_guard_speech"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.ruin_guard_speech")));
    public static final SoundEvent SOUND_RUIN_GUARD_POWER_DOWN = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.ruin_guard_power_down"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.ruin_guard_power_down")));
    public static final SoundEvent SOUND_PRIMO_ROAR = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_roar"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_roar")));
    public static final SoundEvent SOUND_PRIMO_STEP = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_step"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_step")));
    public static final SoundEvent SOUND_PRIMO_CLAW_SWIPE = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_claw_swipe"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_claw_swipe")));
    public static final SoundEvent SOUND_PRIMO_SLAM = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_slam"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_slam")));
    public static final SoundEvent SOUND_PRIMO_BURROW = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_burrow"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_burrow")));
    public static final SoundEvent SOUND_PRIMO_EMERGE = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_emerge"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_emerge")));
    public static final SoundEvent SOUND_PRIMO_SHOWER_CHARGE = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_shower_charge"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shower_charge")));
    public static final SoundEvent SOUND_PRIMO_SHOWER_BLAST = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_shower_blast"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shower_blast")));
    public static final SoundEvent SOUND_PRIMO_SHIELD_REFLECT = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_shield_reflect"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shield_reflect")));
    public static final SoundEvent SOUND_PRIMO_DEATH = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.primo_geovishap_death"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_death")));
    public static final SoundEvent SOUND_HYDRO_HAMMER_WINDUP = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_windup"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_windup")));
    public static final SoundEvent SOUND_HYDRO_HAMMER_SLASH = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_slash"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_slash")));
    public static final SoundEvent SOUND_HYDRO_HAMMER_SLAM = Registry.register(
            BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id("sfx.hydro_hammer_slam"),
            SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_slam")));

    // 5 Music Discs
    public static final Item MUSIC_DISC_CRYO_REGISVINE = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_cryo_regisvine"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("cryo_regisvine_theme")))));
    public static final Item MUSIC_DISC_ANEMO_HYPOSTASIS = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_anemo_hypostasis"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("anemo_hypostasis_theme")))));
    public static final Item MUSIC_DISC_RUIN_GUARD = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_ruin_guard"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("ruin_guard_theme")))));
    public static final ResourceKey<JukeboxSong> SONG_GOLDFLAME_QUCUSAUR =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("goldflame_qucusaur_theme"));
    public static final Item MUSIC_DISC_GOLDFLAME_QUCUSAUR = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_goldflame_qucusaur"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_GOLDFLAME_QUCUSAUR)));
    public static final ResourceKey<JukeboxSong> SONG_JADEPLUME_TERRORSHROOM =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("jadeplume_terrorshroom_theme"));
    public static final Item MUSIC_DISC_JADEPLUME_TERRORSHROOM = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_jadeplume_terrorshroom"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_JADEPLUME_TERRORSHROOM)));
    public static final ResourceKey<JukeboxSong> SONG_THUNDER_MANIFESTATION =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("thunder_manifestation_theme"));
    public static final Item MUSIC_DISC_THUNDER_MANIFESTATION = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_thunder_manifestation"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_THUNDER_MANIFESTATION)));
    public static final ResourceKey<JukeboxSong> SONG_HYDRO_TULPA =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("hydro_tulpa_theme"));
    public static final Item MUSIC_DISC_HYDRO_TULPA = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_hydro_tulpa"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_HYDRO_TULPA)));
    public static final Item MUSIC_DISC_PRIMO_GEOVISHAP = Registry.register(
            BuiltInRegistries.ITEM, TeyvatBossesConstants.id("music_disc_primo_geovishap"),
            new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("primo_geovishap_theme")))));

    public static final StructureType<FlatArenaStructure> FLAT_ARENA = Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE, TeyvatBossesConstants.id("flat_arena"),
            () -> FlatArenaStructure.CODEC);

    public static final CreativeModeTab MAIN_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            TeyvatBossesConstants.id("main"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.velorise_teyvat_bosses.main"))
                    .icon(() -> new ItemStack(PRIMO_GEOVISHAP_SPAWN_EGG))
                    .displayItems((params, output) -> {
                        // 1. Boss Locator Compasses (8 World Bosses)
                        output.accept(CRYO_REGISVINE_COMPASS);
                        output.accept(ANEMO_HYPOSTASIS_COMPASS);
                        output.accept(RUIN_GUARD_COMPASS);
                        output.accept(PRIMO_GEOVISHAP_COMPASS);
                        output.accept(GOLDFLAME_QUCUSAUR_COMPASS);
                        output.accept(JADEPLUME_TERRORSHROOM_COMPASS);
                        output.accept(THUNDER_MANIFESTATION_COMPASS);
                        output.accept(HYDRO_TULPA_COMPASS);

                        // 2. Boss Spawn Eggs (8)
                        output.accept(CRYO_REGISVINE_SPAWN_EGG);
                        output.accept(ANEMO_HYPOSTASIS_SPAWN_EGG);
                        output.accept(RUIN_GUARD_SPAWN_EGG);
                        output.accept(RUIN_NAUTILUS_SPAWN_EGG);
                        output.accept(PRIMO_GEOVISHAP_SPAWN_EGG);
                        output.accept(GOLDFLAME_QUCUSAUR_SPAWN_EGG);
                        output.accept(JADEPLUME_TERRORSHROOM_SPAWN_EGG);
                        output.accept(THUNDER_MANIFESTATION_SPAWN_EGG);
                        output.accept(HYDRO_TULPA_SPAWN_EGG);

                        // 3. Boss Materials, Upgrades & Armor
                        output.accept(ANEMO_PRISM_CUBE);
                        output.accept(NAUTILUS_GEAR);
                        output.accept(PRIMORDIAL_JADE);
                        output.accept(PRIMORDIAL_GEO_INGOT);
                        output.accept(MAJESTIC_HOOKED_BEAK);
                        output.accept(STORM_BEADS);
                        output.accept(WATER_THAT_FAILED_TO_TRANSCEND);
                        output.accept(TIDEBREAKER);
                        output.accept(HYDRO_MEMBRANE_ITEM);
                        output.accept(GOLDFLAME_QUCUSAUR_CREST);
                        output.accept(JADEPLUME_CREST);
                        output.accept(THUNDER_ELYTRA);
                        output.accept(GEOVISHAP_HELMET);
                        output.accept(GEOVISHAP_CHESTPLATE);
                        output.accept(GEOVISHAP_LEGGINGS);
                        output.accept(GEOVISHAP_BOOTS);

                        // 4. Pilotable Mechs, Vehicles, Turrets & Fuel
                        output.accept(RUIN_MECH_CORE);
                        output.accept(RUIN_MECH_LEFT_ARM);
                        output.accept(RUIN_MECH_RIGHT_ARM);
                        output.accept(RUIN_MECH_LEFT_LEG);
                        output.accept(RUIN_MECH_RIGHT_LEG);
                        output.accept(CRYO_TURRET_ROOT);
                        output.accept(CRYO_TURRET_STEM);
                        output.accept(CRYO_TURRET_COROLLA);
                        output.accept(RUIN_SUB_HULL);
                        output.accept(RUIN_SUB_PROPELLER);
                        output.accept(RUIN_SUB_TORPEDO_POD);
                        output.accept(GEO_DRILLER_CHASSIS);
                        output.accept(GEO_DRILLER_DRILL);
                        output.accept(GEO_DRILLER_ENGINE);
                        output.accept(CONDENSED_REDSTONE_BLOCK_ITEM);
                        output.accept(ETERNAL_STORM_BATTERY);

                        // 5. Boss Trophies (8)
                        output.accept(CRYO_REGISVINE_TROPHY_ITEM);
                        output.accept(ANEMO_HYPOSTASIS_TROPHY_ITEM);
                        output.accept(RUIN_GUARD_TROPHY_ITEM);
                        output.accept(RUIN_NAUTILUS_TROPHY_ITEM);
                        output.accept(PRIMO_GEOVISHAP_TROPHY_ITEM);
                        output.accept(GOLDFLAME_QUCUSAUR_TROPHY_ITEM);
                        output.accept(JADEPLUME_TERRORSHROOM_TROPHY_ITEM);
                        output.accept(THUNDER_MANIFESTATION_TROPHY_ITEM);
                        output.accept(HYDRO_TULPA_TROPHY_ITEM);

                        // 6. Boss Music Discs (8 World Bosses)
                        output.accept(MUSIC_DISC_CRYO_REGISVINE);
                        output.accept(MUSIC_DISC_ANEMO_HYPOSTASIS);
                        output.accept(MUSIC_DISC_RUIN_GUARD);
                        output.accept(MUSIC_DISC_PRIMO_GEOVISHAP);
                        output.accept(MUSIC_DISC_GOLDFLAME_QUCUSAUR);
                        output.accept(MUSIC_DISC_JADEPLUME_TERRORSHROOM);
                        output.accept(MUSIC_DISC_THUNDER_MANIFESTATION);
                        output.accept(MUSIC_DISC_HYDRO_TULPA);

                        // 7. Device Core Enchanted Books (Core Capacity I-III & Energy Conservation I-III)
                        params.holders().lookup(Registries.ENCHANTMENT).ifPresent(enchLookup -> {
                            enchLookup.get(DeviceEnergyHelper.ENCH_CORE_CAPACITY).ifPresent(holder -> {
                                for (int lvl = 1; lvl <= 3; lvl++) {
                                    output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, lvl)));
                                }
                            });
                            enchLookup.get(DeviceEnergyHelper.ENCH_ENERGY_CONSERVATION).ifPresent(holder -> {
                                for (int lvl = 1; lvl <= 3; lvl++) {
                                    output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, lvl)));
                                }
                            });
                        });
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        TeyvatBossesConstants.LOGGER.info("Initializing {} (Fabric 1.21.1)", TeyvatBossesConstants.MOD_NAME);
        TeyvatBossesConfig.load();
        TeyvatBossesEntities.bind(
                () -> CRYO_REGISVINE, () -> CRYO_ICICLE, () -> CRYO_ICE_SPIKE, () -> BOSS_RESPAWN_ANCHOR,
                () -> ANEMO_HYPOSTASIS, () -> ANEMO_WIND_ORB, () -> ANEMO_TORNADO, () -> ANEMO_MISSILE, () -> WIND_CURRENT, () -> TROUNCE_BLOSSOM,
                () -> RUIN_GUARD, () -> RUIN_MISSILE, () -> RUIN_MECH, () -> CRYO_TURRET,
                () -> RUIN_NAUTILUS, () -> RUIN_TORPEDO, () -> RUIN_SUBMERSIBLE, () -> ANEMO_COMPANION,
                () -> PRIMO_GEOVISHAP, () -> GEO_DRILLER, () -> PRIMO_INFUSED_STONE
        );
        TeyvatBossesEntities.bindPrimoPart(() -> PRIMO_GEOVISHAP_PART);
        TeyvatBossesEntities.bindQucusaur(() -> GOLDFLAME_QUCUSAUR, () -> GOLDFLAME_QUCUSAUR_MOUNT, () -> FLAMEWIND_FEATHER, () -> GOLDFLAME_FIREBALL);
        TeyvatBossesItems.bindQucusaur(() -> GOLDFLAME_QUCUSAUR_CREST);
        TeyvatBossesItems.bindQucusaurDisc(() -> MUSIC_DISC_GOLDFLAME_QUCUSAUR);
        TeyvatBossesEntities.bindJadeplume(() -> JADEPLUME_TERRORSHROOM, () -> JADEPLUME_SPORE);
        TeyvatBossesEntities.bindJadeplumeMount(() -> JADEPLUME_MOUNT);
        TeyvatBossesItems.bindJadeplumeCrest(() -> JADEPLUME_CREST);
        TeyvatBossesItems.bindJadeplume(() -> MAJESTIC_HOOKED_BEAK, () -> MUSIC_DISC_JADEPLUME_TERRORSHROOM);
        TeyvatBossesBlocks.bindJadeplumeTrophy(() -> JADEPLUME_TERRORSHROOM_TROPHY);
        VerdantChestplateInfusionRecipe.bindSerializer(() -> VERDANT_CHESTPLATE_INFUSION_SERIALIZER);
        TeyvatBossesEntities.bindThunderManifestation(() -> THUNDER_MANIFESTATION, () -> THUNDER_FEATHER_PLUME, () -> THUNDER_STRIKE_PROBE, () -> THUNDER_CAGE, () -> THUNDER_WALL);
        TeyvatBossesItems.bindThunderManifestation(() -> STORM_BEADS, () -> THUNDER_ELYTRA, () -> MUSIC_DISC_THUNDER_MANIFESTATION);
        TeyvatBossesBlocks.bindThunderTrophy(() -> THUNDER_MANIFESTATION_TROPHY);
        TeyvatBossesEntities.bindHydroTulpa(() -> HYDRO_TULPA, () -> HALF_TULPA, () -> HYDRO_SPEAR, () -> HYDRO_SKY_LANCE, () -> HYDRO_BUBBLE);
        TeyvatBossesItems.bindHydroTulpa(() -> WATER_THAT_FAILED_TO_TRANSCEND, () -> MUSIC_DISC_HYDRO_TULPA);
        TeyvatBossesItems.bindTidebreaker(() -> TIDEBREAKER);
        TeyvatBossesBlocks.bindHydroTulpaBlocks(() -> HYDRO_TULPA_TROPHY, () -> HYDRO_MEMBRANE);
        ThunderElytraInfusionRecipe.bindSerializer(() -> THUNDER_ELYTRA_INFUSION_SERIALIZER);
        TeyvatBossesBlocks.bind(
                () -> CRYO_REGISVINE_TROPHY, () -> ANEMO_HYPOSTASIS_TROPHY,
                () -> RUIN_GUARD_TROPHY, () -> RUIN_NAUTILUS_TROPHY, () -> PRIMO_GEOVISHAP_TROPHY, () -> GOLDFLAME_QUCUSAUR_TROPHY, () -> BOSS_TROPHY_BE
        );
        TeyvatBossesBlocks.bindCondensedRedstone(() -> CONDENSED_REDSTONE_BLOCK);
        TeyvatBossesBlocks.bindEternalStormBattery(() -> ETERNAL_STORM_BATTERY_BLOCK);
        TeyvatBossesItems.bindCondensedRedstone(() -> CONDENSED_REDSTONE_BLOCK_ITEM);
        TeyvatBossesItems.bindEternalStormBattery(() -> ETERNAL_STORM_BATTERY);
        TeyvatBossesItems.bindGeovishapGear(
                () -> PRIMORDIAL_JADE, () -> PRIMORDIAL_GEO_INGOT,
                () -> GEOVISHAP_HELMET, () -> GEOVISHAP_CHESTPLATE, () -> GEOVISHAP_LEGGINGS, () -> GEOVISHAP_BOOTS);
        AnemoBootsInfusionRecipe.bindSerializer(() -> ANEMO_BOOTS_INFUSION_SERIALIZER);
        ThunderLeggingsInfusionRecipe.bindSerializer(() -> THUNDER_LEGGINGS_INFUSION_SERIALIZER);
        DivingHelmetInfusionRecipe.bindSerializer(() -> DIVING_HELMET_INFUSION_SERIALIZER);
        TeyvatBossesItems.bindNautilusGear(() -> NAUTILUS_GEAR);
        TeyvatBossesStructures.bind(() -> FLAT_ARENA);
        TeyvatBossesSounds.bind(
                () -> SOUND_MECH_ENGINE_HUM, () -> SOUND_MECH_LOCKON_BEEP, () -> SOUND_MECH_VISOR_SEAL,
                () -> SOUND_MECH_SERVO_WHIR, () -> SOUND_MECH_JOINT_CREAK, () -> SOUND_MECH_METAL_CLANK, () -> SOUND_MECH_HYDRAULIC_HISS,
                () -> SOUND_SUB_PROPELLER_HUM, () -> SOUND_SUB_SONAR_PING, () -> SOUND_SUB_TORPEDO_LAUNCH, () -> SOUND_SUB_BALLAST_HISS,
                () -> SOUND_DRILL_ENGINE_IDLE, () -> SOUND_DRILL_BORE_SPIN,
                () -> SOUND_RUIN_GUARD_SPEECH, () -> SOUND_RUIN_GUARD_POWER_DOWN,
                () -> SOUND_PRIMO_ROAR, () -> SOUND_PRIMO_STEP, () -> SOUND_PRIMO_CLAW_SWIPE, () -> SOUND_PRIMO_SLAM, () -> SOUND_PRIMO_BURROW, () -> SOUND_PRIMO_EMERGE, () -> SOUND_PRIMO_SHOWER_CHARGE, () -> SOUND_PRIMO_SHOWER_BLAST, () -> SOUND_PRIMO_SHIELD_REFLECT, () -> SOUND_PRIMO_DEATH
        );
        TeyvatBossesSounds.bindHydro(() -> SOUND_HYDRO_HAMMER_WINDUP, () -> SOUND_HYDRO_HAMMER_SLASH, () -> SOUND_HYDRO_HAMMER_SLAM);
        for (String sfxKey : TeyvatBossesSounds.BOSS_SFX_KEYS) {
            SoundEvent ev = Registry.register(BuiltInRegistries.SOUND_EVENT, TeyvatBossesConstants.id(sfxKey),
                    SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id(sfxKey)));
            TeyvatBossesSounds.registerDynamic(sfxKey, () -> ev);
        }
        TeyvatBossesItems.bind(
                () -> MUSIC_DISC_CRYO_REGISVINE, () -> MUSIC_DISC_ANEMO_HYPOSTASIS, () -> MUSIC_DISC_RUIN_GUARD,
                () -> MUSIC_DISC_PRIMO_GEOVISHAP,
                () -> RUIN_MECH_CORE, () -> RUIN_MECH_LEFT_ARM, () -> RUIN_MECH_RIGHT_ARM, () -> RUIN_MECH_LEFT_LEG, () -> RUIN_MECH_RIGHT_LEG,
                () -> CRYO_TURRET_ROOT, () -> CRYO_TURRET_STEM, () -> CRYO_TURRET_COROLLA, () -> ANEMO_PRISM_CUBE,
                () -> RUIN_SUB_HULL, () -> RUIN_SUB_PROPELLER, () -> RUIN_SUB_TORPEDO_POD,
                () -> GEO_DRILLER_CHASSIS, () -> GEO_DRILLER_DRILL, () -> GEO_DRILLER_ENGINE
        );
        SpawnPlacements.register(RUIN_NAUTILUS, SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RuinNautilusEntity::checkOceanSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN),
                MobCategory.MONSTER, RUIN_NAUTILUS, 2, 1, 1);
        FabricDefaultAttributeRegistry.register(CRYO_REGISVINE, CryoRegisvineEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ANEMO_HYPOSTASIS, AnemoHypostasisEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUIN_GUARD, RuinGuardEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUIN_MECH, RuinMechEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CRYO_TURRET, CryoTurretEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUIN_NAUTILUS, RuinNautilusEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUIN_SUBMERSIBLE, RuinSubmersibleEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ANEMO_COMPANION, AnemoCompanionEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PRIMO_GEOVISHAP, PrimoGeovishapEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GEO_DRILLER, GeoDrillerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOLDFLAME_QUCUSAUR, GoldflameQucusaurEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOLDFLAME_QUCUSAUR_MOUNT, GoldflameQucusaurMountEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JADEPLUME_MOUNT, JadeplumeMountEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JADEPLUME_TERRORSHROOM, JadeplumeTerrorshroomEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(THUNDER_MANIFESTATION, ThunderManifestationEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HYDRO_TULPA, HydroTulpaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HALF_TULPA, HalfTulpaEntity.createAttributes());

        PayloadTypeRegistry.playC2S().register(RuinMechSkillPayload.TYPE, RuinMechSkillPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RuinSubControlPayload.TYPE, RuinSubControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(GeoDrillerControlPayload.TYPE, GeoDrillerControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(GoldflameQucusaurControlPayload.TYPE, GoldflameQucusaurControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(JadeplumeMountControlPayload.TYPE, JadeplumeMountControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(AnemoDoubleJumpPayload.TYPE, AnemoDoubleJumpPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AnemoDoubleJumpPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> AnemoDoubleJumpPayload.handleOnServer(payload, ctx.player())));
        PayloadTypeRegistry.playC2S().register(ThunderLeggingsDashPayload.TYPE, ThunderLeggingsDashPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ThunderLeggingsDashPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> ThunderLeggingsDashPayload.handleOnServer(payload, ctx.player())));
        EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
            net.minecraft.world.item.ItemStack chest = entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            return chest.is(THUNDER_ELYTRA) && net.minecraft.world.item.ElytraItem.isFlyEnabled(chest);
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (ThunderElytraHelper.isWearingThunderElytra(entity)
                    && source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) {
                return false;
            }
            return true;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                AnemoDoubleJumpHelper.tickServerPlayer(sp);
                AbyssalDivingHelper.tickServerPlayer(sp);
                VerdantSporeHelper.tickServerPlayer(sp);
                ThunderElytraHelper.tickServerPlayer(sp);
                ThunderLeggingsHelper.tickServerPlayer(sp);
                StavesBatteryDischargeHelper.tickServerPlayer(sp);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(RuinSubControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> RuinSubControlPayload.handleOnServer(payload, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(GoldflameQucusaurControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> GoldflameQucusaurControlPayload.handleOnServer(payload, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(JadeplumeMountControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> JadeplumeMountControlPayload.handleOnServer(payload, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(GeoDrillerControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> GeoDrillerControlPayload.handleOnServer(payload, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(RuinMechSkillPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> {
                    if (ctx.player().getVehicle() instanceof RuinMechEntity mech) {
                        mech.tryTriggerSkill(payload.skillId());
                    }
                }));
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (player.getVehicle() instanceof RuinMechEntity || player.getVehicle() instanceof RuinSubmersibleEntity) {
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (player.getVehicle() instanceof RuinMechEntity || player.getVehicle() instanceof RuinSubmersibleEntity) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.getVehicle() instanceof RuinMechEntity || player.getVehicle() instanceof RuinSubmersibleEntity) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (player.getVehicle() instanceof RuinMechEntity || player.getVehicle() instanceof RuinSubmersibleEntity) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.getVehicle() instanceof RuinMechEntity || player.getVehicle() instanceof RuinSubmersibleEntity) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}
