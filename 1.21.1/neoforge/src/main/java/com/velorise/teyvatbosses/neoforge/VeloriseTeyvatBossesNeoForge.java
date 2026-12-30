package com.velorise.teyvatbosses.neoforge;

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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.BlockItem;
import com.velorise.teyvatbosses.entity.DeviceEnergyHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TeyvatBossesConstants.MOD_ID)
public class VeloriseTeyvatBossesNeoForge {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, TeyvatBossesConstants.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TeyvatBossesConstants.MOD_ID);

    private static BlockBehaviour.Properties trophyProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> 6);
    }

    public static final DeferredHolder<StructureType<?>, StructureType<FlatArenaStructure>> FLAT_ARENA =
            STRUCTURE_TYPES.register("flat_arena", () -> () -> FlatArenaStructure.CODEC);

    public static final DeferredHolder<EntityType<?>, EntityType<CryoRegisvineEntity>> CRYO_REGISVINE =
            ENTITIES.register("cryo_regisvine", () -> EntityType.Builder.of(CryoRegisvineEntity::new, MobCategory.MONSTER)
                    .sized(5.1F, 9.3F).clientTrackingRange(12).build("cryo_regisvine"));
    public static final DeferredHolder<EntityType<?>, EntityType<CryoIcicleProjectile>> CRYO_ICICLE =
            ENTITIES.register("cryo_icicle", () -> EntityType.Builder.<CryoIcicleProjectile>of(CryoIcicleProjectile::new, MobCategory.MISC)
                    .sized(0.55F, 0.55F).fireImmune().clientTrackingRange(10).updateInterval(2).build("cryo_icicle"));
    public static final DeferredHolder<EntityType<?>, EntityType<CryoIceSpikeEntity>> CRYO_ICE_SPIKE =
            ENTITIES.register("cryo_ice_spike", () -> EntityType.Builder.<CryoIceSpikeEntity>of(CryoIceSpikeEntity::new, MobCategory.MISC)
                    .sized(1.6F, 3.6F).fireImmune().clientTrackingRange(10).updateInterval(2).build("cryo_ice_spike"));
    public static final DeferredHolder<EntityType<?>, EntityType<BossRespawnAnchorEntity>> BOSS_RESPAWN_ANCHOR =
            ENTITIES.register("boss_respawn_anchor", () -> EntityType.Builder.<BossRespawnAnchorEntity>of(BossRespawnAnchorEntity::new, MobCategory.MISC)
                    .sized(1.4F, 2.2F).fireImmune().clientTrackingRange(10).updateInterval(10).build("boss_respawn_anchor"));

    public static final DeferredHolder<EntityType<?>, EntityType<AnemoHypostasisEntity>> ANEMO_HYPOSTASIS =
            ENTITIES.register("anemo_hypostasis", () -> EntityType.Builder.of(AnemoHypostasisEntity::new, MobCategory.MONSTER)
                    .sized(3.9F, 4.8F).clientTrackingRange(14).build("anemo_hypostasis"));
    public static final DeferredHolder<EntityType<?>, EntityType<AnemoWindOrbEntity>> ANEMO_WIND_ORB =
            ENTITIES.register("anemo_wind_orb", () -> EntityType.Builder.<AnemoWindOrbEntity>of(AnemoWindOrbEntity::new, MobCategory.MISC)
                    .sized(1.2F, 1.2F).fireImmune().clientTrackingRange(12).updateInterval(2).build("anemo_wind_orb"));
    public static final DeferredHolder<EntityType<?>, EntityType<AnemoTornadoEntity>> ANEMO_TORNADO =
            ENTITIES.register("anemo_tornado", () -> EntityType.Builder.<AnemoTornadoEntity>of(AnemoTornadoEntity::new, MobCategory.MISC)
                    .sized(2.4F, 6.0F).fireImmune().clientTrackingRange(14).updateInterval(2).build("anemo_tornado"));
    public static final DeferredHolder<EntityType<?>, EntityType<AnemoMissileProjectile>> ANEMO_MISSILE =
            ENTITIES.register("anemo_missile", () -> EntityType.Builder.<AnemoMissileProjectile>of(AnemoMissileProjectile::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F).fireImmune().clientTrackingRange(12).updateInterval(2).build("anemo_missile"));
    public static final DeferredHolder<EntityType<?>, EntityType<WindCurrentEntity>> WIND_CURRENT =
            ENTITIES.register("wind_current", () -> EntityType.Builder.<WindCurrentEntity>of(WindCurrentEntity::new, MobCategory.MISC)
                    .sized(4.5F, 9.5F).fireImmune().clientTrackingRange(14).updateInterval(4).build("wind_current"));
    public static final DeferredHolder<EntityType<?>, EntityType<TrounceBlossomEntity>> TROUNCE_BLOSSOM =
            ENTITIES.register("trounce_blossom", () -> EntityType.Builder.<TrounceBlossomEntity>of(TrounceBlossomEntity::new, MobCategory.MISC)
                    .sized(1.5F, 2.2F).fireImmune().clientTrackingRange(12).updateInterval(4).build("trounce_blossom"));

    public static final DeferredHolder<EntityType<?>, EntityType<RuinGuardEntity>> RUIN_GUARD =
            ENTITIES.register("ruin_guard", () -> EntityType.Builder.of(RuinGuardEntity::new, MobCategory.MONSTER)
                    .sized(4.88F, 8.1F).clientTrackingRange(16).build("ruin_guard"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinMissileProjectile>> RUIN_MISSILE =
            ENTITIES.register("ruin_missile", () -> EntityType.Builder.<RuinMissileProjectile>of(RuinMissileProjectile::new, MobCategory.MISC)
                    .sized(0.75F, 0.75F).fireImmune().clientTrackingRange(12).updateInterval(2).build("ruin_missile"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinMechEntity>> RUIN_MECH =
            ENTITIES.register("ruin_mech", () -> EntityType.Builder.of(RuinMechEntity::new, MobCategory.MISC)
                    .sized(3.6F, 6.0F).clientTrackingRange(16).build("ruin_mech"));
    public static final DeferredHolder<EntityType<?>, EntityType<CryoTurretEntity>> CRYO_TURRET =
            ENTITIES.register("cryo_turret", () -> EntityType.Builder.of(CryoTurretEntity::new, MobCategory.MISC)
                    .sized(3.83F, 6.98F).clientTrackingRange(12).build("cryo_turret"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinNautilusEntity>> RUIN_NAUTILUS =
            ENTITIES.register("ruin_nautilus", () -> EntityType.Builder.of(RuinNautilusEntity::new, MobCategory.MONSTER)
                    .sized(4.6F, 3.8F).clientTrackingRange(16).build("ruin_nautilus"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinTorpedoProjectile>> RUIN_TORPEDO =
            ENTITIES.register("ruin_torpedo", () -> EntityType.Builder.<RuinTorpedoProjectile>of(RuinTorpedoProjectile::new, MobCategory.MISC)
                    .sized(0.7F, 0.7F).fireImmune().clientTrackingRange(12).updateInterval(2).build("ruin_torpedo"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinSubmersibleEntity>> RUIN_SUBMERSIBLE =
            ENTITIES.register("ruin_submersible", () -> EntityType.Builder.of(RuinSubmersibleEntity::new, MobCategory.MISC)
                    .sized(3.4F, 2.6F).clientTrackingRange(14).build("ruin_submersible"));
    public static final DeferredHolder<EntityType<?>, EntityType<AnemoCompanionEntity>> ANEMO_COMPANION =
            ENTITIES.register("anemo_companion", () -> EntityType.Builder.of(AnemoCompanionEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F).clientTrackingRange(12).build("anemo_companion"));
    public static final DeferredHolder<EntityType<?>, EntityType<PrimoGeovishapEntity>> PRIMO_GEOVISHAP =
            ENTITIES.register("primo_geovishap", () -> EntityType.Builder.of(PrimoGeovishapEntity::new, MobCategory.MONSTER)
                    .sized(7.04F, 6.40F).clientTrackingRange(16).build("primo_geovishap"));
    public static final DeferredHolder<EntityType<?>, EntityType<GeoDrillerEntity>> GEO_DRILLER =
            ENTITIES.register("geo_driller", () -> EntityType.Builder.of(GeoDrillerEntity::new, MobCategory.MISC)
                    .sized(2.4F, 2.1F).clientTrackingRange(14).build("geo_driller"));
    public static final DeferredHolder<EntityType<?>, EntityType<PrimoInfusedStoneEntity>> PRIMO_INFUSED_STONE =
            ENTITIES.register("primo_infused_stone", () -> EntityType.Builder.<PrimoInfusedStoneEntity>of(PrimoInfusedStoneEntity::new, MobCategory.MISC)
                    .sized(1.3F, 2.2F).fireImmune().clientTrackingRange(14).updateInterval(2).build("primo_infused_stone"));
    public static final DeferredHolder<EntityType<?>, EntityType<GoldflameQucusaurEntity>> GOLDFLAME_QUCUSAUR =
            ENTITIES.register("goldflame_qucusaur", () -> EntityType.Builder.of(GoldflameQucusaurEntity::new, MobCategory.MONSTER).sized(4.90F, 5.82F).fireImmune().clientTrackingRange(16).build("goldflame_qucusaur"));
    public static final DeferredHolder<EntityType<?>, EntityType<GoldflameQucusaurMountEntity>> GOLDFLAME_QUCUSAUR_MOUNT =
            ENTITIES.register("goldflame_qucusaur_mount", () -> EntityType.Builder.of(GoldflameQucusaurMountEntity::new, MobCategory.CREATURE).sized(4.90F, 5.82F).fireImmune().clientTrackingRange(16).build("goldflame_qucusaur_mount"));
    public static final DeferredHolder<EntityType<?>, EntityType<FlamewindFeatherEntity>> FLAMEWIND_FEATHER =
            ENTITIES.register("flamewind_feather", () -> EntityType.Builder.<FlamewindFeatherEntity>of(FlamewindFeatherEntity::new, MobCategory.MISC).sized(1.0F, 2.2F).fireImmune().clientTrackingRange(12).build("flamewind_feather"));
    public static final DeferredHolder<EntityType<?>, EntityType<GoldflameFireballEntity>> GOLDFLAME_FIREBALL =
            ENTITIES.register("goldflame_fireball", () -> EntityType.Builder.<GoldflameFireballEntity>of(GoldflameFireballEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).build("goldflame_fireball"));
    public static final DeferredHolder<EntityType<?>, EntityType<JadeplumeTerrorshroomEntity>> JADEPLUME_TERRORSHROOM =
            ENTITIES.register("jadeplume_terrorshroom", () -> EntityType.Builder.of(JadeplumeTerrorshroomEntity::new, MobCategory.MONSTER).sized(3.6F, 5.1F).clientTrackingRange(16).build("jadeplume_terrorshroom"));
    public static final DeferredHolder<EntityType<?>, EntityType<JadeplumeSporeProjectileEntity>> JADEPLUME_SPORE =
            ENTITIES.register("jadeplume_spore", () -> EntityType.Builder.<JadeplumeSporeProjectileEntity>of(JadeplumeSporeProjectileEntity::new, MobCategory.MISC).sized(0.75F, 0.75F).fireImmune().clientTrackingRange(12).build("jadeplume_spore"));
    public static final DeferredHolder<EntityType<?>, EntityType<JadeplumeMountEntity>> JADEPLUME_MOUNT =
            ENTITIES.register("jadeplume_mount", () -> EntityType.Builder.of(JadeplumeMountEntity::new, MobCategory.CREATURE).sized(3.6F, 5.1F).clientTrackingRange(16).build("jadeplume_mount"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThunderManifestationEntity>> THUNDER_MANIFESTATION =
            ENTITIES.register("thunder_manifestation", () -> EntityType.Builder.of(ThunderManifestationEntity::new, MobCategory.MONSTER).sized(5.2F, 8.4F).clientTrackingRange(16).build("thunder_manifestation"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThunderFeatherPlumeEntity>> THUNDER_FEATHER_PLUME =
            ENTITIES.register("thunder_feather_plume", () -> EntityType.Builder.<ThunderFeatherPlumeEntity>of(ThunderFeatherPlumeEntity::new, MobCategory.MISC).sized(0.65F, 0.65F).fireImmune().clientTrackingRange(12).build("thunder_feather_plume"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThunderStrikeProbeEntity>> THUNDER_STRIKE_PROBE =
            ENTITIES.register("thunder_strike_probe", () -> EntityType.Builder.<ThunderStrikeProbeEntity>of(ThunderStrikeProbeEntity::new, MobCategory.MISC).sized(0.9F, 2.2F).fireImmune().clientTrackingRange(12).build("thunder_strike_probe"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThunderCageEntity>> THUNDER_CAGE =
            ENTITIES.register("thunder_cage", () -> EntityType.Builder.<ThunderCageEntity>of(ThunderCageEntity::new, MobCategory.MISC).sized(4.6F, 3.6F).fireImmune().clientTrackingRange(12).build("thunder_cage"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThunderWallEntity>> THUNDER_WALL =
            ENTITIES.register("thunder_wall", () -> EntityType.Builder.<ThunderWallEntity>of(ThunderWallEntity::new, MobCategory.MISC).sized(4.4F, 3.8F).fireImmune().clientTrackingRange(12).build("thunder_wall"));
    public static final DeferredHolder<EntityType<?>, EntityType<HydroTulpaEntity>> HYDRO_TULPA =
            ENTITIES.register("hydro_tulpa", () -> EntityType.Builder.of(HydroTulpaEntity::new, MobCategory.MONSTER).sized(5.6F, 8.8F).clientTrackingRange(16).build("hydro_tulpa"));
    public static final DeferredHolder<EntityType<?>, EntityType<HalfTulpaEntity>> HALF_TULPA =
            ENTITIES.register("half_tulpa", () -> EntityType.Builder.of(HalfTulpaEntity::new, MobCategory.MONSTER).sized(1.1F, 1.45F).clientTrackingRange(12).build("half_tulpa"));
    public static final DeferredHolder<EntityType<?>, EntityType<HydroSpearProjectileEntity>> HYDRO_SPEAR =
            ENTITIES.register("hydro_spear", () -> EntityType.Builder.<HydroSpearProjectileEntity>of(HydroSpearProjectileEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).updateInterval(1).build("hydro_spear"));
    public static final DeferredHolder<EntityType<?>, EntityType<HydroSkyLanceEntity>> HYDRO_SKY_LANCE =
            ENTITIES.register("hydro_sky_lance", () -> EntityType.Builder.<HydroSkyLanceEntity>of(HydroSkyLanceEntity::new, MobCategory.MISC).sized(1.4F, 4.2F).fireImmune().clientTrackingRange(14).updateInterval(1).build("hydro_sky_lance"));
    public static final DeferredHolder<EntityType<?>, EntityType<HydroBubbleProjectileEntity>> HYDRO_BUBBLE =
            ENTITIES.register("hydro_bubble", () -> EntityType.Builder.<HydroBubbleProjectileEntity>of(HydroBubbleProjectileEntity::new, MobCategory.MISC).sized(0.85F, 0.85F).fireImmune().clientTrackingRange(12).build("hydro_bubble"));
    public static final DeferredHolder<EntityType<?>, EntityType<PrimoGeovishapPartEntity>> PRIMO_GEOVISHAP_PART =
            ENTITIES.register("primo_geovishap_part", () -> EntityType.Builder.<PrimoGeovishapPartEntity>of(PrimoGeovishapPartEntity::new, MobCategory.MISC)
                    .sized(3.84F, 3.52F).fireImmune().noSave().noSummon().clientTrackingRange(16).updateInterval(1).build("primo_geovishap_part"));

    // 6 3D Miniature Boss Trophy Blocks
    public static final DeferredHolder<Block, BossTrophyBlock> CRYO_REGISVINE_TROPHY =
            BLOCKS.register("cryo_regisvine_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> ANEMO_HYPOSTASIS_TROPHY =
            BLOCKS.register("anemo_hypostasis_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> RUIN_GUARD_TROPHY =
            BLOCKS.register("ruin_guard_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_RUIN_GUARD, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> RUIN_NAUTILUS_TROPHY =
            BLOCKS.register("ruin_nautilus_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_RUIN_NAUTILUS, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> PRIMO_GEOVISHAP_TROPHY =
            BLOCKS.register("primo_geovishap_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_PRIMO_GEOVISHAP, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> GOLDFLAME_QUCUSAUR_TROPHY =
            BLOCKS.register("goldflame_qucusaur_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> JADEPLUME_TERRORSHROOM_TROPHY =
            BLOCKS.register("jadeplume_terrorshroom_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> THUNDER_MANIFESTATION_TROPHY =
            BLOCKS.register("thunder_manifestation_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION, trophyProps()));
    public static final DeferredHolder<Block, BossTrophyBlock> HYDRO_TULPA_TROPHY =
            BLOCKS.register("hydro_tulpa_trophy", () -> new BossTrophyBlock(BossRespawnAnchorEntity.BOSS_HYDRO_TULPA, trophyProps()));
    public static final DeferredHolder<Block, Block> HYDRO_MEMBRANE =
            BLOCKS.register("hydro_membrane", () -> new HydroMembraneBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(-1.0F, 3600000.0F).lightLevel(s -> 7)));
    public static final DeferredHolder<Block, Block> CONDENSED_REDSTONE_BLOCK =
            BLOCKS.register("condensed_redstone_block", () -> new PoweredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK).strength(7.0F, 9.0F)));
    public static final DeferredHolder<Block, Block> ETERNAL_STORM_BATTERY_BLOCK =
            BLOCKS.register("eternal_storm_battery", () -> new PoweredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK).strength(8.0F, 12.0F).lightLevel(s -> 12)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BossTrophyBlockEntity>> BOSS_TROPHY_BE =
            BLOCK_ENTITIES.register("boss_trophy", () -> BlockEntityType.Builder.of(
                    BossTrophyBlockEntity::new,
                    CRYO_REGISVINE_TROPHY.get(), ANEMO_HYPOSTASIS_TROPHY.get(),
                    RUIN_GUARD_TROPHY.get(), RUIN_NAUTILUS_TROPHY.get(), PRIMO_GEOVISHAP_TROPHY.get(), GOLDFLAME_QUCUSAUR_TROPHY.get(), JADEPLUME_TERRORSHROOM_TROPHY.get(), THUNDER_MANIFESTATION_TROPHY.get(), HYDRO_TULPA_TROPHY.get()
            ).build(null));

    // Boss Trophy Block Items
    public static final DeferredHolder<Item, Item> CRYO_REGISVINE_TROPHY_ITEM =
            ITEMS.register("cryo_regisvine_trophy", () -> new BlockItem(CRYO_REGISVINE_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> ANEMO_HYPOSTASIS_TROPHY_ITEM =
            ITEMS.register("anemo_hypostasis_trophy", () -> new BlockItem(ANEMO_HYPOSTASIS_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> RUIN_GUARD_TROPHY_ITEM =
            ITEMS.register("ruin_guard_trophy", () -> new BlockItem(RUIN_GUARD_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> RUIN_NAUTILUS_TROPHY_ITEM =
            ITEMS.register("ruin_nautilus_trophy", () -> new BlockItem(RUIN_NAUTILUS_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> PRIMO_GEOVISHAP_TROPHY_ITEM =
            ITEMS.register("primo_geovishap_trophy", () -> new BlockItem(PRIMO_GEOVISHAP_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> GOLDFLAME_QUCUSAUR_TROPHY_ITEM =
            ITEMS.register("goldflame_qucusaur_trophy", () -> new BlockItem(GOLDFLAME_QUCUSAUR_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> JADEPLUME_TERRORSHROOM_TROPHY_ITEM =
            ITEMS.register("jadeplume_terrorshroom_trophy", () -> new BlockItem(JADEPLUME_TERRORSHROOM_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> THUNDER_MANIFESTATION_TROPHY_ITEM =
            ITEMS.register("thunder_manifestation_trophy", () -> new BlockItem(THUNDER_MANIFESTATION_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> HYDRO_TULPA_TROPHY_ITEM =
            ITEMS.register("hydro_tulpa_trophy", () -> new BlockItem(HYDRO_TULPA_TROPHY.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> HYDRO_MEMBRANE_ITEM =
            ITEMS.register("hydro_membrane", () -> new BlockItem(HYDRO_MEMBRANE.get(), new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> CONDENSED_REDSTONE_BLOCK_ITEM =
            ITEMS.register("condensed_redstone_block", () -> new BlockItem(CONDENSED_REDSTONE_BLOCK.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> ETERNAL_STORM_BATTERY =
            ITEMS.register("eternal_storm_battery", () -> new EternalStormBatteryItem(ETERNAL_STORM_BATTERY_BLOCK.get(), new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    // Modular Salvage Parts & Gear
    public static final DeferredHolder<Item, Item> RUIN_MECH_CORE =
            ITEMS.register("ruin_mech_core", () -> new RuinMechPartItem(RuinMechEntity.PART_CORE, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> RUIN_MECH_LEFT_ARM =
            ITEMS.register("ruin_mech_left_arm", () -> new RuinMechPartItem(RuinMechEntity.PART_LEFT_ARM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUIN_MECH_RIGHT_ARM =
            ITEMS.register("ruin_mech_right_arm", () -> new RuinMechPartItem(RuinMechEntity.PART_RIGHT_ARM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUIN_MECH_LEFT_LEG =
            ITEMS.register("ruin_mech_left_leg", () -> new RuinMechPartItem(RuinMechEntity.PART_LEFT_LEG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUIN_MECH_RIGHT_LEG =
            ITEMS.register("ruin_mech_right_leg", () -> new RuinMechPartItem(RuinMechEntity.PART_RIGHT_LEG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> CRYO_TURRET_ROOT =
            ITEMS.register("cryo_turret_root", () -> new CryoTurretPartItem(CryoTurretEntity.PART_ROOT, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> CRYO_TURRET_STEM =
            ITEMS.register("cryo_turret_stem", () -> new CryoTurretPartItem(CryoTurretEntity.PART_STEM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> CRYO_TURRET_COROLLA =
            ITEMS.register("cryo_turret_corolla", () -> new CryoTurretPartItem(CryoTurretEntity.PART_COROLLA, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> ANEMO_PRISM_CUBE =
            ITEMS.register("anemo_prism_cube", () -> new AnemoPrismCubeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AnemoBootsInfusionRecipe>> ANEMO_BOOTS_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("anemo_boots_infusion", () -> new SimpleCraftingRecipeSerializer<>(AnemoBootsInfusionRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DivingHelmetInfusionRecipe>> DIVING_HELMET_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("diving_helmet_infusion", () -> new SimpleCraftingRecipeSerializer<>(DivingHelmetInfusionRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<VerdantChestplateInfusionRecipe>> VERDANT_CHESTPLATE_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("verdant_chestplate_infusion", () -> new SimpleCraftingRecipeSerializer<>(VerdantChestplateInfusionRecipe::new));
    public static final DeferredHolder<Item, Item> MAJESTIC_HOOKED_BEAK =
            ITEMS.register("majestic_hooked_beak", () -> new MajesticHookedBeakItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ThunderElytraInfusionRecipe>> THUNDER_ELYTRA_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("thunder_elytra_infusion", () -> new SimpleCraftingRecipeSerializer<>(ThunderElytraInfusionRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ThunderLeggingsInfusionRecipe>> THUNDER_LEGGINGS_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("thunder_leggings_infusion", () -> new SimpleCraftingRecipeSerializer<>(ThunderLeggingsInfusionRecipe::new));
    public static final DeferredHolder<Item, Item> STORM_BEADS =
            ITEMS.register("storm_beads", () -> new StormBeadsItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> WATER_THAT_FAILED_TO_TRANSCEND =
            ITEMS.register("water_that_failed_to_transcend", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> TIDEBREAKER =
            ITEMS.register("tidebreaker", () -> new TidebreakerItem(new Item.Properties().durability(2400).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> THUNDER_ELYTRA =
            ITEMS.register("thunder_elytra", () -> new ThunderElytraItem(new Item.Properties().durability(2160).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> NAUTILUS_GEAR =
            ITEMS.register("nautilus_gear", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUIN_SUB_HULL =
            ITEMS.register("ruin_sub_hull", () -> new RuinSubPartItem(RuinSubmersibleEntity.PART_HULL, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> RUIN_SUB_PROPELLER =
            ITEMS.register("ruin_sub_propeller", () -> new RuinSubPartItem(RuinSubmersibleEntity.PART_PROPELLER, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUIN_SUB_TORPEDO_POD =
            ITEMS.register("ruin_sub_torpedo_pod", () -> new RuinSubPartItem(RuinSubmersibleEntity.PART_TORPEDO_POD, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> GEO_DRILLER_CHASSIS =
            ITEMS.register("geo_driller_chassis", () -> new GeoDrillerPartItem(GeoDrillerEntity.PART_CHASSIS, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> GEO_DRILLER_DRILL =
            ITEMS.register("geo_driller_drill", () -> new GeoDrillerPartItem(GeoDrillerEntity.PART_DRILL, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> GEO_DRILLER_ENGINE =
            ITEMS.register("geo_driller_engine", () -> new GeoDrillerPartItem(GeoDrillerEntity.PART_ENGINE, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // Primo Geovishap Primordial Jade, Geo Scale Ingot & Dragon-Scale Armor
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GEOVISHAP_ARMOR_MATERIAL =
            ARMOR_MATERIALS.register("geovishap", GeovishapArmorItem::createArmorMaterial);
    public static final DeferredHolder<Item, Item> PRIMORDIAL_JADE =
            ITEMS.register("primordial_jade", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_GEO_INGOT =
            ITEMS.register("primordial_geo_ingot", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> GEOVISHAP_HELMET =
            ITEMS.register("geovishap_helmet", () -> new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final DeferredHolder<Item, Item> GEOVISHAP_CHESTPLATE =
            ITEMS.register("geovishap_chestplate", () -> new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> GEOVISHAP_LEGGINGS =
            ITEMS.register("geovishap_leggings", () -> new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> GEOVISHAP_BOOTS =
            ITEMS.register("geovishap_boots", () -> new GeovishapArmorItem(GEOVISHAP_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Teyvat Boss Locator Compass
    public static final DeferredHolder<Item, Item> CRYO_REGISVINE_COMPASS =
            ITEMS.register("cryo_regisvine_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 0));
    public static final DeferredHolder<Item, Item> ANEMO_HYPOSTASIS_COMPASS =
            ITEMS.register("anemo_hypostasis_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 1));
    public static final DeferredHolder<Item, Item> RUIN_GUARD_COMPASS =
            ITEMS.register("ruin_guard_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 2));
    public static final DeferredHolder<Item, Item> GOLDFLAME_QUCUSAUR_CREST =
            ITEMS.register("goldflame_qucusaur_crest", () -> new GoldflameQucusaurCrestItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> GOLDFLAME_QUCUSAUR_COMPASS =
            ITEMS.register("goldflame_qucusaur_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 4));
    public static final DeferredHolder<Item, Item> GOLDFLAME_QUCUSAUR_SPAWN_EGG =
            ITEMS.register("goldflame_qucusaur_spawn_egg", () -> new DeferredSpawnEggItem(GOLDFLAME_QUCUSAUR, 0xA81E16, 0xFFAE19, new Item.Properties()));
    public static final DeferredHolder<Item, Item> JADEPLUME_CREST = ITEMS.register("jadeplume_crest",
            () -> new JadeplumeCrestItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> JADEPLUME_TERRORSHROOM_COMPASS =
            ITEMS.register("jadeplume_terrorshroom_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 5));
    public static final DeferredHolder<Item, Item> JADEPLUME_TERRORSHROOM_SPAWN_EGG =
            ITEMS.register("jadeplume_terrorshroom_spawn_egg", () -> new DeferredSpawnEggItem(JADEPLUME_TERRORSHROOM, 0x2E6F56, 0xF7C143, new Item.Properties()));
    public static final DeferredHolder<Item, Item> THUNDER_MANIFESTATION_COMPASS =
            ITEMS.register("thunder_manifestation_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 6));
    public static final DeferredHolder<Item, Item> THUNDER_MANIFESTATION_SPAWN_EGG =
            ITEMS.register("thunder_manifestation_spawn_egg", () -> new DeferredSpawnEggItem(THUNDER_MANIFESTATION, 0x3B186B, 0xD966FF, new Item.Properties()));
    public static final DeferredHolder<Item, Item> HYDRO_TULPA_COMPASS =
            ITEMS.register("hydro_tulpa_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 7));
    public static final DeferredHolder<Item, Item> HYDRO_TULPA_SPAWN_EGG =
            ITEMS.register("hydro_tulpa_spawn_egg", () -> new DeferredSpawnEggItem(HYDRO_TULPA, 0x0B3D60, 0x4CE8FF, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PRIMO_GEOVISHAP_COMPASS =
            ITEMS.register("primo_geovishap_compass", () -> new TeyvatBossLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 3));

    // 5 Boss Spawn Eggs
    public static final DeferredHolder<Item, Item> CRYO_REGISVINE_SPAWN_EGG =
            ITEMS.register("cryo_regisvine_spawn_egg", () -> new DeferredSpawnEggItem(
                    CRYO_REGISVINE, 0x1E4B7A, 0x9BE8FF, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANEMO_HYPOSTASIS_SPAWN_EGG =
            ITEMS.register("anemo_hypostasis_spawn_egg", () -> new DeferredSpawnEggItem(
                    ANEMO_HYPOSTASIS, 0x1E3B42, 0x74F9DF, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RUIN_GUARD_SPAWN_EGG =
            ITEMS.register("ruin_guard_spawn_egg", () -> new DeferredSpawnEggItem(
                    RUIN_GUARD, 0x4E3C2B, 0xFFB338, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RUIN_NAUTILUS_SPAWN_EGG =
            ITEMS.register("ruin_nautilus_spawn_egg", () -> new DeferredSpawnEggItem(
                    RUIN_NAUTILUS, 0x1A3244, 0x22D3EE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PRIMO_GEOVISHAP_SPAWN_EGG =
            ITEMS.register("primo_geovishap_spawn_egg", () -> new DeferredSpawnEggItem(
                    PRIMO_GEOVISHAP, 0x4A3828, 0xF5B841, new Item.Properties()));

    // Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_CRYO_THEME =
            SOUNDS.register("music.cryo_regisvine_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.cryo_regisvine_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_ANEMO_THEME =
            SOUNDS.register("music.anemo_hypostasis_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.anemo_hypostasis_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_RUIN_GUARD_THEME =
            SOUNDS.register("music.ruin_guard_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.ruin_guard_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_GOLDFLAME_QUCUSAUR_THEME =
            SOUNDS.register("music.goldflame_qucusaur_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.goldflame_qucusaur_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_JADEPLUME_TERRORSHROOM_THEME =
            SOUNDS.register("music.jadeplume_terrorshroom_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_THUNDER_MANIFESTATION_THEME =
            SOUNDS.register("music.thunder_manifestation_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.thunder_manifestation_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_HYDRO_TULPA_THEME =
            SOUNDS.register("music.hydro_tulpa_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.hydro_tulpa_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_GEOVISHAP_THEME =
            SOUNDS.register("music.primo_geovishap_theme", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("music.primo_geovishap_theme")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_ENGINE_HUM =
            SOUNDS.register("sfx.mech_engine_hum", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_engine_hum")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_LOCKON_BEEP =
            SOUNDS.register("sfx.mech_lockon_beep", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_lockon_beep")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_VISOR_SEAL =
            SOUNDS.register("sfx.mech_visor_seal", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_visor_seal")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_SERVO_WHIR =
            SOUNDS.register("sfx.mech_servo_whir", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_servo_whir")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_JOINT_CREAK =
            SOUNDS.register("sfx.mech_joint_creak", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_joint_creak")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_METAL_CLANK =
            SOUNDS.register("sfx.mech_metal_clank", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_metal_clank")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MECH_HYDRAULIC_HISS =
            SOUNDS.register("sfx.mech_hydraulic_hiss", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.mech_hydraulic_hiss")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_SUB_PROPELLER_HUM =
            SOUNDS.register("sfx.sub_propeller_hum", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_propeller_hum")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_SUB_SONAR_PING =
            SOUNDS.register("sfx.sub_sonar_ping", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_sonar_ping")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_SUB_TORPEDO_LAUNCH =
            SOUNDS.register("sfx.sub_torpedo_launch", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_torpedo_launch")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_SUB_BALLAST_HISS =
            SOUNDS.register("sfx.sub_ballast_hiss", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.sub_ballast_hiss")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_DRILL_ENGINE_IDLE =
            SOUNDS.register("sfx.drill_engine_idle", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.drill_engine_idle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_DRILL_BORE_SPIN =
            SOUNDS.register("sfx.drill_bore_spin", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.drill_bore_spin")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_RUIN_GUARD_SPEECH =
            SOUNDS.register("sfx.ruin_guard_speech", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.ruin_guard_speech")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_RUIN_GUARD_POWER_DOWN =
            SOUNDS.register("sfx.ruin_guard_power_down", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.ruin_guard_power_down")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_ROAR =
            SOUNDS.register("sfx.primo_geovishap_roar", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_roar")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_STEP =
            SOUNDS.register("sfx.primo_geovishap_step", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_step")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_CLAW_SWIPE =
            SOUNDS.register("sfx.primo_geovishap_claw_swipe", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_claw_swipe")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_SLAM =
            SOUNDS.register("sfx.primo_geovishap_slam", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_slam")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_BURROW =
            SOUNDS.register("sfx.primo_geovishap_burrow", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_burrow")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_EMERGE =
            SOUNDS.register("sfx.primo_geovishap_emerge", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_emerge")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_SHOWER_CHARGE =
            SOUNDS.register("sfx.primo_geovishap_shower_charge", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shower_charge")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_SHOWER_BLAST =
            SOUNDS.register("sfx.primo_geovishap_shower_blast", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shower_blast")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_SHIELD_REFLECT =
            SOUNDS.register("sfx.primo_geovishap_shield_reflect", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_shield_reflect")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_PRIMO_DEATH =
            SOUNDS.register("sfx.primo_geovishap_death", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.primo_geovishap_death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_HYDRO_HAMMER_WINDUP =
            SOUNDS.register("sfx.hydro_hammer_whirl_windup", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_windup")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_HYDRO_HAMMER_SLASH =
            SOUNDS.register("sfx.hydro_hammer_whirl_slash", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_whirl_slash")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_HYDRO_HAMMER_SLAM =
            SOUNDS.register("sfx.hydro_hammer_slam", () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id("sfx.hydro_hammer_slam")));

    // 5 Music Discs
    public static final DeferredHolder<Item, Item> MUSIC_DISC_CRYO_REGISVINE =
            ITEMS.register("music_disc_cryo_regisvine", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("cryo_regisvine_theme")))));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_ANEMO_HYPOSTASIS =
            ITEMS.register("music_disc_anemo_hypostasis", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("anemo_hypostasis_theme")))));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_RUIN_GUARD =
            ITEMS.register("music_disc_ruin_guard", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("ruin_guard_theme")))));
    public static final ResourceKey<JukeboxSong> SONG_GOLDFLAME_QUCUSAUR =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("goldflame_qucusaur_theme"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_GOLDFLAME_QUCUSAUR =
            ITEMS.register("music_disc_goldflame_qucusaur", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_GOLDFLAME_QUCUSAUR)));
    public static final ResourceKey<JukeboxSong> SONG_JADEPLUME_TERRORSHROOM =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("jadeplume_terrorshroom_theme"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_JADEPLUME_TERRORSHROOM =
            ITEMS.register("music_disc_jadeplume_terrorshroom", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_JADEPLUME_TERRORSHROOM)));
    public static final ResourceKey<JukeboxSong> SONG_THUNDER_MANIFESTATION =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("thunder_manifestation_theme"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_THUNDER_MANIFESTATION =
            ITEMS.register("music_disc_thunder_manifestation", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_THUNDER_MANIFESTATION)));
    public static final ResourceKey<JukeboxSong> SONG_HYDRO_TULPA =
            ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("hydro_tulpa_theme"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_HYDRO_TULPA =
            ITEMS.register("music_disc_hydro_tulpa", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG_HYDRO_TULPA)));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_PRIMO_GEOVISHAP =
            ITEMS.register("music_disc_primo_geovishap", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, TeyvatBossesConstants.id("primo_geovishap_theme")))));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.velorise_teyvat_bosses.main"))
                    .icon(() -> new ItemStack(PRIMO_GEOVISHAP_SPAWN_EGG.get()))
                    .displayItems((params, output) -> {
                        // 1. Boss Locator Compasses (8 World Bosses)
                        output.accept(CRYO_REGISVINE_COMPASS.get());
                        output.accept(ANEMO_HYPOSTASIS_COMPASS.get());
                        output.accept(RUIN_GUARD_COMPASS.get());
                        output.accept(PRIMO_GEOVISHAP_COMPASS.get());
                        output.accept(GOLDFLAME_QUCUSAUR_COMPASS.get());
                        output.accept(JADEPLUME_TERRORSHROOM_COMPASS.get());
                        output.accept(THUNDER_MANIFESTATION_COMPASS.get());
                        output.accept(HYDRO_TULPA_COMPASS.get());

                        // 2. Boss Spawn Eggs (8)
                        output.accept(CRYO_REGISVINE_SPAWN_EGG.get());
                        output.accept(ANEMO_HYPOSTASIS_SPAWN_EGG.get());
                        output.accept(RUIN_GUARD_SPAWN_EGG.get());
                        output.accept(RUIN_NAUTILUS_SPAWN_EGG.get());
                        output.accept(PRIMO_GEOVISHAP_SPAWN_EGG.get());
                        output.accept(GOLDFLAME_QUCUSAUR_SPAWN_EGG.get());
                        output.accept(JADEPLUME_TERRORSHROOM_SPAWN_EGG.get());
                        output.accept(THUNDER_MANIFESTATION_SPAWN_EGG.get());
                        output.accept(HYDRO_TULPA_SPAWN_EGG.get());

                        // 3. Boss Materials, Upgrades & Armor
                        output.accept(ANEMO_PRISM_CUBE.get());
                        output.accept(NAUTILUS_GEAR.get());
                        output.accept(PRIMORDIAL_JADE.get());
                        output.accept(PRIMORDIAL_GEO_INGOT.get());
                        output.accept(MAJESTIC_HOOKED_BEAK.get());
                        output.accept(STORM_BEADS.get());
                        output.accept(WATER_THAT_FAILED_TO_TRANSCEND.get());
                        output.accept(TIDEBREAKER.get());
                        output.accept(HYDRO_MEMBRANE_ITEM.get());
                        output.accept(GOLDFLAME_QUCUSAUR_CREST.get());
                        output.accept(JADEPLUME_CREST.get());
                        output.accept(THUNDER_ELYTRA.get());
                        output.accept(GEOVISHAP_HELMET.get());
                        output.accept(GEOVISHAP_CHESTPLATE.get());
                        output.accept(GEOVISHAP_LEGGINGS.get());
                        output.accept(GEOVISHAP_BOOTS.get());

                        // 4. Pilotable Mechs, Vehicles, Turrets & Fuel
                        output.accept(RUIN_MECH_CORE.get());
                        output.accept(RUIN_MECH_LEFT_ARM.get());
                        output.accept(RUIN_MECH_RIGHT_ARM.get());
                        output.accept(RUIN_MECH_LEFT_LEG.get());
                        output.accept(RUIN_MECH_RIGHT_LEG.get());
                        output.accept(CRYO_TURRET_ROOT.get());
                        output.accept(CRYO_TURRET_STEM.get());
                        output.accept(CRYO_TURRET_COROLLA.get());
                        output.accept(RUIN_SUB_HULL.get());
                        output.accept(RUIN_SUB_PROPELLER.get());
                        output.accept(RUIN_SUB_TORPEDO_POD.get());
                        output.accept(GEO_DRILLER_CHASSIS.get());
                        output.accept(GEO_DRILLER_DRILL.get());
                        output.accept(GEO_DRILLER_ENGINE.get());
                        output.accept(CONDENSED_REDSTONE_BLOCK_ITEM.get());
                        output.accept(ETERNAL_STORM_BATTERY.get());

                        // 5. Boss Trophies (8)
                        output.accept(CRYO_REGISVINE_TROPHY_ITEM.get());
                        output.accept(ANEMO_HYPOSTASIS_TROPHY_ITEM.get());
                        output.accept(RUIN_GUARD_TROPHY_ITEM.get());
                        output.accept(RUIN_NAUTILUS_TROPHY_ITEM.get());
                        output.accept(PRIMO_GEOVISHAP_TROPHY_ITEM.get());
                        output.accept(GOLDFLAME_QUCUSAUR_TROPHY_ITEM.get());
                        output.accept(JADEPLUME_TERRORSHROOM_TROPHY_ITEM.get());
                        output.accept(THUNDER_MANIFESTATION_TROPHY_ITEM.get());
                        output.accept(HYDRO_TULPA_TROPHY_ITEM.get());

                        // 6. Boss Music Discs (8 World Bosses)
                        output.accept(MUSIC_DISC_CRYO_REGISVINE.get());
                        output.accept(MUSIC_DISC_ANEMO_HYPOSTASIS.get());
                        output.accept(MUSIC_DISC_RUIN_GUARD.get());
                        output.accept(MUSIC_DISC_PRIMO_GEOVISHAP.get());
                        output.accept(MUSIC_DISC_GOLDFLAME_QUCUSAUR.get());
                        output.accept(MUSIC_DISC_JADEPLUME_TERRORSHROOM.get());
                        output.accept(MUSIC_DISC_THUNDER_MANIFESTATION.get());
                        output.accept(MUSIC_DISC_HYDRO_TULPA.get());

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
                    .build());

    public VeloriseTeyvatBossesNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        TeyvatBossesConstants.LOGGER.info("Initializing {} (NeoForge 1.21.1)", TeyvatBossesConstants.MOD_NAME);
        TeyvatBossesConfig.load();
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modContainer.registerExtensionPoint(
                    net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                    (container, parent) -> new com.velorise.teyvatbosses.client.TeyvatBossesConfigScreen(parent)
            );
        }
        ENTITIES.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ARMOR_MATERIALS.register(modEventBus);
        ITEMS.register(modEventBus);
        SOUNDS.register(modEventBus);
        TABS.register(modEventBus);
        STRUCTURE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        TeyvatBossesStructures.bind(FLAT_ARENA);
        TeyvatBossesSounds.bind(
                SOUND_MECH_ENGINE_HUM, SOUND_MECH_LOCKON_BEEP, SOUND_MECH_VISOR_SEAL,
                SOUND_MECH_SERVO_WHIR, SOUND_MECH_JOINT_CREAK, SOUND_MECH_METAL_CLANK, SOUND_MECH_HYDRAULIC_HISS,
                SOUND_SUB_PROPELLER_HUM, SOUND_SUB_SONAR_PING, SOUND_SUB_TORPEDO_LAUNCH, SOUND_SUB_BALLAST_HISS,
                SOUND_DRILL_ENGINE_IDLE, SOUND_DRILL_BORE_SPIN,
                SOUND_RUIN_GUARD_SPEECH, SOUND_RUIN_GUARD_POWER_DOWN,
                SOUND_PRIMO_ROAR, SOUND_PRIMO_STEP, SOUND_PRIMO_CLAW_SWIPE, SOUND_PRIMO_SLAM, SOUND_PRIMO_BURROW, SOUND_PRIMO_EMERGE, SOUND_PRIMO_SHOWER_CHARGE, SOUND_PRIMO_SHOWER_BLAST, SOUND_PRIMO_SHIELD_REFLECT, SOUND_PRIMO_DEATH
        );
        TeyvatBossesSounds.bindHydro(SOUND_HYDRO_HAMMER_WINDUP, SOUND_HYDRO_HAMMER_SLASH, SOUND_HYDRO_HAMMER_SLAM);
        for (String sfxKey : TeyvatBossesSounds.BOSS_SFX_KEYS) {
            var holder = SOUNDS.register(sfxKey,
                    () -> SoundEvent.createVariableRangeEvent(TeyvatBossesConstants.id(sfxKey)));
            TeyvatBossesSounds.registerDynamic(sfxKey, holder);
        }
        TeyvatBossesEntities.bind(
                CRYO_REGISVINE, CRYO_ICICLE, CRYO_ICE_SPIKE, BOSS_RESPAWN_ANCHOR,
                ANEMO_HYPOSTASIS, ANEMO_WIND_ORB, ANEMO_TORNADO, ANEMO_MISSILE, WIND_CURRENT, TROUNCE_BLOSSOM,
                RUIN_GUARD, RUIN_MISSILE, RUIN_MECH, CRYO_TURRET,
                RUIN_NAUTILUS, RUIN_TORPEDO, RUIN_SUBMERSIBLE, ANEMO_COMPANION,
                PRIMO_GEOVISHAP, GEO_DRILLER, PRIMO_INFUSED_STONE
        );
        TeyvatBossesEntities.bindPrimoPart(PRIMO_GEOVISHAP_PART);
        TeyvatBossesEntities.bindQucusaur(GOLDFLAME_QUCUSAUR, GOLDFLAME_QUCUSAUR_MOUNT, FLAMEWIND_FEATHER, GOLDFLAME_FIREBALL);
        TeyvatBossesItems.bindQucusaur(GOLDFLAME_QUCUSAUR_CREST);
        TeyvatBossesItems.bindQucusaurDisc(MUSIC_DISC_GOLDFLAME_QUCUSAUR);
        TeyvatBossesEntities.bindJadeplume(JADEPLUME_TERRORSHROOM, JADEPLUME_SPORE);
        TeyvatBossesEntities.bindJadeplumeMount(JADEPLUME_MOUNT);
        TeyvatBossesItems.bindJadeplumeCrest(JADEPLUME_CREST);
        TeyvatBossesItems.bindJadeplume(MAJESTIC_HOOKED_BEAK, MUSIC_DISC_JADEPLUME_TERRORSHROOM);
        TeyvatBossesBlocks.bindJadeplumeTrophy(JADEPLUME_TERRORSHROOM_TROPHY);
        VerdantChestplateInfusionRecipe.bindSerializer(VERDANT_CHESTPLATE_INFUSION_SERIALIZER::get);
        TeyvatBossesEntities.bindThunderManifestation(THUNDER_MANIFESTATION, THUNDER_FEATHER_PLUME, THUNDER_STRIKE_PROBE, THUNDER_CAGE, THUNDER_WALL);
        TeyvatBossesItems.bindThunderManifestation(STORM_BEADS, THUNDER_ELYTRA, MUSIC_DISC_THUNDER_MANIFESTATION);
        TeyvatBossesBlocks.bindThunderTrophy(THUNDER_MANIFESTATION_TROPHY);
        TeyvatBossesEntities.bindHydroTulpa(HYDRO_TULPA, HALF_TULPA, HYDRO_SPEAR, HYDRO_SKY_LANCE, HYDRO_BUBBLE);
        TeyvatBossesItems.bindHydroTulpa(WATER_THAT_FAILED_TO_TRANSCEND, MUSIC_DISC_HYDRO_TULPA);
        TeyvatBossesItems.bindTidebreaker(TIDEBREAKER);
        TeyvatBossesBlocks.bindHydroTulpaBlocks(HYDRO_TULPA_TROPHY, HYDRO_MEMBRANE);
        ThunderElytraInfusionRecipe.bindSerializer(THUNDER_ELYTRA_INFUSION_SERIALIZER::get);
        TeyvatBossesBlocks.bind(
                CRYO_REGISVINE_TROPHY, ANEMO_HYPOSTASIS_TROPHY,
                RUIN_GUARD_TROPHY, RUIN_NAUTILUS_TROPHY, PRIMO_GEOVISHAP_TROPHY, GOLDFLAME_QUCUSAUR_TROPHY, BOSS_TROPHY_BE
        );
        TeyvatBossesBlocks.bindCondensedRedstone(CONDENSED_REDSTONE_BLOCK);
        TeyvatBossesBlocks.bindEternalStormBattery(ETERNAL_STORM_BATTERY_BLOCK);
        TeyvatBossesItems.bindCondensedRedstone(CONDENSED_REDSTONE_BLOCK_ITEM);
        TeyvatBossesItems.bindEternalStormBattery(ETERNAL_STORM_BATTERY);
        TeyvatBossesItems.bindGeovishapGear(
                PRIMORDIAL_JADE, PRIMORDIAL_GEO_INGOT,
                GEOVISHAP_HELMET, GEOVISHAP_CHESTPLATE, GEOVISHAP_LEGGINGS, GEOVISHAP_BOOTS);
        AnemoBootsInfusionRecipe.bindSerializer(ANEMO_BOOTS_INFUSION_SERIALIZER::get);
        ThunderLeggingsInfusionRecipe.bindSerializer(THUNDER_LEGGINGS_INFUSION_SERIALIZER::get);
        DivingHelmetInfusionRecipe.bindSerializer(DIVING_HELMET_INFUSION_SERIALIZER::get);
        TeyvatBossesItems.bindNautilusGear(NAUTILUS_GEAR::get);
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent event) -> {
            float filtered = ThunderElytraHelper.filterIncomingDamage(event.getEntity(), event.getSource(), event.getAmount());
            if (filtered <= 0.0F) {
                event.setCanceled(true);
            } else if (filtered != event.getAmount()) {
                event.setAmount(filtered);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer sp) {
                AnemoDoubleJumpHelper.tickServerPlayer(sp);
                AbyssalDivingHelper.tickServerPlayer(sp);
                VerdantSporeHelper.tickServerPlayer(sp);
                ThunderElytraHelper.tickServerPlayer(sp);
                ThunderLeggingsHelper.tickServerPlayer(sp);
                StavesBatteryDischargeHelper.tickServerPlayer(sp);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getEntity().getVehicle() instanceof RuinMechEntity || event.getEntity().getVehicle() instanceof RuinSubmersibleEntity) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (event.getEntity().getVehicle() instanceof RuinMechEntity || event.getEntity().getVehicle() instanceof RuinSubmersibleEntity) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (event.getEntity().getVehicle() instanceof RuinMechEntity || event.getEntity().getVehicle() instanceof RuinSubmersibleEntity) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickBlock event) -> {
            if (event.getEntity().getVehicle() instanceof RuinMechEntity || event.getEntity().getVehicle() instanceof RuinSubmersibleEntity) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((AttackEntityEvent event) -> {
            if (event.getEntity().getVehicle() instanceof RuinMechEntity || event.getEntity().getVehicle() instanceof RuinSubmersibleEntity) {
                event.setCanceled(true);
            }
        });
        TeyvatBossesItems.bind(
                MUSIC_DISC_CRYO_REGISVINE, MUSIC_DISC_ANEMO_HYPOSTASIS, MUSIC_DISC_RUIN_GUARD,
                MUSIC_DISC_PRIMO_GEOVISHAP,
                RUIN_MECH_CORE, RUIN_MECH_LEFT_ARM, RUIN_MECH_RIGHT_ARM, RUIN_MECH_LEFT_LEG, RUIN_MECH_RIGHT_LEG,
                CRYO_TURRET_ROOT, CRYO_TURRET_STEM, CRYO_TURRET_COROLLA, ANEMO_PRISM_CUBE,
                RUIN_SUB_HULL, RUIN_SUB_PROPELLER, RUIN_SUB_TORPEDO_POD,
                GEO_DRILLER_CHASSIS, GEO_DRILLER_DRILL, GEO_DRILLER_ENGINE
        );
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(this::registerPayloads);
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                RUIN_NAUTILUS.get(),
                SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RuinNautilusEntity::checkOceanSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                GoldflameQucusaurControlPayload.TYPE,
                GoldflameQucusaurControlPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) GoldflameQucusaurControlPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                JadeplumeMountControlPayload.TYPE,
                JadeplumeMountControlPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) JadeplumeMountControlPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                GeoDrillerControlPayload.TYPE,
                GeoDrillerControlPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) GeoDrillerControlPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                AnemoDoubleJumpPayload.TYPE,
                AnemoDoubleJumpPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) AnemoDoubleJumpPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                ThunderLeggingsDashPayload.TYPE,
                ThunderLeggingsDashPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) ThunderLeggingsDashPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                RuinSubControlPayload.TYPE,
                RuinSubControlPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) RuinSubControlPayload.handleOnServer(payload, sp);
                })
        );
        event.registrar("1").playToServer(
                RuinMechSkillPayload.TYPE,
                RuinMechSkillPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().getVehicle() instanceof RuinMechEntity mech) {
                        mech.tryTriggerSkill(payload.skillId());
                    }
                })
        );
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CRYO_REGISVINE.get(), CryoRegisvineEntity.createAttributes().build());
        event.put(ANEMO_HYPOSTASIS.get(), AnemoHypostasisEntity.createAttributes().build());
        event.put(RUIN_GUARD.get(), RuinGuardEntity.createAttributes().build());
        event.put(RUIN_MECH.get(), RuinMechEntity.createAttributes().build());
        event.put(CRYO_TURRET.get(), CryoTurretEntity.createAttributes().build());
        event.put(RUIN_NAUTILUS.get(), RuinNautilusEntity.createAttributes().build());
        event.put(RUIN_SUBMERSIBLE.get(), RuinSubmersibleEntity.createAttributes().build());
        event.put(ANEMO_COMPANION.get(), AnemoCompanionEntity.createAttributes().build());
        event.put(PRIMO_GEOVISHAP.get(), PrimoGeovishapEntity.createAttributes().build());
        event.put(GEO_DRILLER.get(), GeoDrillerEntity.createAttributes().build());
        event.put(GOLDFLAME_QUCUSAUR.get(), GoldflameQucusaurEntity.createAttributes().build());
        event.put(GOLDFLAME_QUCUSAUR_MOUNT.get(), GoldflameQucusaurMountEntity.createAttributes().build());
        event.put(JADEPLUME_MOUNT.get(), JadeplumeMountEntity.createAttributes().build());
        event.put(JADEPLUME_TERRORSHROOM.get(), JadeplumeTerrorshroomEntity.createAttributes().build());
        event.put(THUNDER_MANIFESTATION.get(), ThunderManifestationEntity.createAttributes().build());
        event.put(HYDRO_TULPA.get(), HydroTulpaEntity.createAttributes().build());
        event.put(HALF_TULPA.get(), HalfTulpaEntity.createAttributes().build());
    }
}
