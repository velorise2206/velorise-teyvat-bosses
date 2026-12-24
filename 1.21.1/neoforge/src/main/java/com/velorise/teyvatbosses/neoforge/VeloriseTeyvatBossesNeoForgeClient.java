package com.velorise.teyvatbosses.neoforge;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.AnemoCompanionRenderer;
import com.velorise.teyvatbosses.client.AnemoHypostasisRenderer;
import com.velorise.teyvatbosses.client.AnemoMissileRenderer;
import com.velorise.teyvatbosses.client.AnemoTornadoRenderer;
import com.velorise.teyvatbosses.client.AnemoWindOrbRenderer;
import com.velorise.teyvatbosses.client.BossCameraShake;
import com.velorise.teyvatbosses.client.BossRespawnAnchorRenderer;
import com.velorise.teyvatbosses.entity.BossClientBridge;
import com.velorise.teyvatbosses.client.BossTrophyRenderer;
import com.velorise.teyvatbosses.client.CryoIceSpikeRenderer;
import com.velorise.teyvatbosses.client.CryoIcicleRenderer;
import com.velorise.teyvatbosses.client.CryoRegisvineRenderer;
import com.velorise.teyvatbosses.client.CryoTurretRenderer;
import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.FlamewindFeatherRenderer;
import com.velorise.teyvatbosses.client.GeoDrillerRenderer;
import com.velorise.teyvatbosses.client.GoldflameFireballRenderer;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurMountRenderer;
import com.velorise.teyvatbosses.client.GoldflameQucusaurRenderer;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.client.JadeplumeSporeProjectileRenderer;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountRenderer;
import com.velorise.teyvatbosses.client.JadeplumeTerrorshroomRenderer;
import com.velorise.teyvatbosses.client.ThunderCageRenderer;
import com.velorise.teyvatbosses.client.ThunderElytraLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import com.velorise.teyvatbosses.client.ThunderFeatherPlumeRenderer;
import com.velorise.teyvatbosses.client.ThunderManifestationRenderer;
import com.velorise.teyvatbosses.client.ThunderStrikeProbeRenderer;
import com.velorise.teyvatbosses.client.HalfTulpaRenderer;
import com.velorise.teyvatbosses.client.HydroBubbleRenderer;
import com.velorise.teyvatbosses.client.HydroSkyLanceRenderer;
import com.velorise.teyvatbosses.client.HydroSpearRenderer;
import com.velorise.teyvatbosses.client.HydroTulpaRenderer;
import com.velorise.teyvatbosses.client.ThunderWallRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import com.velorise.teyvatbosses.client.model.JadeplumeSporeModel;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.client.model.ThunderFeatherPlumeModel;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.client.model.ThunderElytraModel;
import com.velorise.teyvatbosses.client.model.HalfTulpaModel;
import com.velorise.teyvatbosses.client.model.HydroBubbleModel;
import com.velorise.teyvatbosses.client.model.HydroSkyLanceModel;
import com.velorise.teyvatbosses.client.model.HydroSpearModel;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.client.model.ThunderStrikeProbeModel;
import com.velorise.teyvatbosses.client.model.ThunderWallAnchorModel;
import com.velorise.teyvatbosses.client.PrimoGeovishapPartRenderer;
import com.velorise.teyvatbosses.client.PrimoGeovishapRenderer;
import com.velorise.teyvatbosses.client.PrimoInfusedStoneRenderer;
import com.velorise.teyvatbosses.client.RuinGuardRenderer;
import com.velorise.teyvatbosses.client.RuinMechCockpitHud;
import com.velorise.teyvatbosses.client.RuinMechRenderer;
import com.velorise.teyvatbosses.client.RuinMissileRenderer;
import com.velorise.teyvatbosses.client.RuinNautilusRenderer;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import com.velorise.teyvatbosses.client.RuinSubmersibleRenderer;
import com.velorise.teyvatbosses.client.RuinTorpedoRenderer;
import com.velorise.teyvatbosses.client.TrounceBlossomRenderer;
import com.velorise.teyvatbosses.client.WindCurrentRenderer;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.CryoRegisvineModel;
import com.velorise.teyvatbosses.client.model.CryoWeakpointCoreModel;
import com.velorise.teyvatbosses.client.model.DepthMineModel;
import com.velorise.teyvatbosses.client.model.GeoDrillerModel;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapModel;
import com.velorise.teyvatbosses.client.model.PrimoInfusedStoneModel;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.client.model.RuinNautilusModel;
import com.velorise.teyvatbosses.client.model.RuinTorpedoModel;
import com.velorise.teyvatbosses.client.model.TrounceBlossomModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.velorise.teyvatbosses.item.TeyvatBossLocatorItem;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import com.velorise.teyvatbosses.client.TeyvatBossesKeybinds;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = TeyvatBossesConstants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VeloriseTeyvatBossesNeoForgeClient {

    private VeloriseTeyvatBossesNeoForgeClient() {}

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        TeyvatBossesKeybinds.all().forEach(event::register);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CryoRegisvineModel.LAYER_LOCATION, CryoRegisvineModel::createBodyLayer);
        event.registerLayerDefinition(CryoRegisvineModel.LAYER_LOCATION_EMISSIVE, CryoRegisvineModel::createEmissiveLayer);
        event.registerLayerDefinition(CryoWeakpointCoreModel.LAYER_LOCATION, CryoWeakpointCoreModel::createBodyLayer);
        event.registerLayerDefinition(CryoWeakpointCoreModel.LAYER_LOCATION_EMISSIVE, CryoWeakpointCoreModel::createEmissiveLayer);
        event.registerLayerDefinition(AnemoHypostasisModel.LAYER_LOCATION, AnemoHypostasisModel::createBodyLayer);
        event.registerLayerDefinition(TrounceBlossomModel.LAYER_LOCATION, TrounceBlossomModel::createBodyLayer);
        event.registerLayerDefinition(RuinGuardModel.LAYER_LOCATION, RuinGuardModel::createBodyLayer);
        event.registerLayerDefinition(RuinNautilusModel.LAYER_LOCATION, RuinNautilusModel::createBodyLayer);
        event.registerLayerDefinition(RuinTorpedoModel.LAYER_LOCATION, RuinTorpedoModel::createBodyLayer);
        event.registerLayerDefinition(DepthMineModel.LAYER_LOCATION, DepthMineModel::createBodyLayer);
        event.registerLayerDefinition(PrimoGeovishapModel.LAYER_LOCATION, PrimoGeovishapModel::createBodyLayer);
        event.registerLayerDefinition(PrimoGeovishapModel.LAYER_LOCATION_EMISSIVE, PrimoGeovishapModel::createEmissiveLayer);
        event.registerLayerDefinition(GeoDrillerModel.LAYER_LOCATION, GeoDrillerModel::createBodyLayer);
        event.registerLayerDefinition(PrimoInfusedStoneModel.LAYER_LOCATION, PrimoInfusedStoneModel::createBodyLayer);
        event.registerLayerDefinition(GoldflameQucusaurModel.LAYER_LOCATION, GoldflameQucusaurModel::createBodyLayer);
        event.registerLayerDefinition(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE, GoldflameQucusaurModel::createEmissiveLayer);
        event.registerLayerDefinition(JadeplumeTerrorshroomModel.LAYER_LOCATION, JadeplumeTerrorshroomModel::createBodyLayer);
        event.registerLayerDefinition(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE, JadeplumeTerrorshroomModel::createEmissiveLayer);
        event.registerLayerDefinition(JadeplumeSporeModel.LAYER_LOCATION, JadeplumeSporeModel::createBodyLayer);
        event.registerLayerDefinition(ThunderManifestationModel.LAYER_LOCATION, ThunderManifestationModel::createBodyLayer);
        event.registerLayerDefinition(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE, ThunderManifestationModel::createEmissiveLayer);
        event.registerLayerDefinition(ThunderElytraModel.LAYER_LOCATION, ThunderElytraModel::createBodyLayer);
        event.registerLayerDefinition(ThunderElytraModel.LAYER_LOCATION_EMISSIVE, ThunderElytraModel::createEmissiveLayer);
        event.registerLayerDefinition(ThunderCagePillarModel.LAYER_LOCATION, ThunderCagePillarModel::createBodyLayer);
        event.registerLayerDefinition(ThunderFeatherPlumeModel.LAYER_LOCATION, ThunderFeatherPlumeModel::createBodyLayer);
        event.registerLayerDefinition(ThunderStrikeProbeModel.LAYER_LOCATION, ThunderStrikeProbeModel::createBodyLayer);
        event.registerLayerDefinition(ThunderWallAnchorModel.LAYER_LOCATION, ThunderWallAnchorModel::createBodyLayer);
        event.registerLayerDefinition(HydroTulpaModel.LAYER_LOCATION, HydroTulpaModel::createBodyLayer);
        event.registerLayerDefinition(HydroTulpaModel.LAYER_LOCATION_EMISSIVE, HydroTulpaModel::createEmissiveLayer);
        event.registerLayerDefinition(HalfTulpaModel.LAYER_LOCATION, HalfTulpaModel::createBodyLayer);
        event.registerLayerDefinition(HalfTulpaModel.LAYER_LOCATION_EMISSIVE, HalfTulpaModel::createEmissiveLayer);
        event.registerLayerDefinition(HydroSpearModel.LAYER_LOCATION, HydroSpearModel::createBodyLayer);
        event.registerLayerDefinition(HydroSkyLanceModel.LAYER_LOCATION, HydroSkyLanceModel::createBodyLayer);
        event.registerLayerDefinition(HydroBubbleModel.LAYER_LOCATION, HydroBubbleModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer pr) {
                pr.addLayer(new ThunderElytraLayer<>(pr, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.CRYO_REGISVINE.get(), CryoRegisvineRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.CRYO_ICICLE.get(), CryoIcicleRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.CRYO_ICE_SPIKE.get(), CryoIceSpikeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.BOSS_RESPAWN_ANCHOR.get(), BossRespawnAnchorRenderer::new);

        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.ANEMO_HYPOSTASIS.get(), AnemoHypostasisRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.ANEMO_WIND_ORB.get(), AnemoWindOrbRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.ANEMO_TORNADO.get(), AnemoTornadoRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.ANEMO_MISSILE.get(), AnemoMissileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.WIND_CURRENT.get(), WindCurrentRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.TROUNCE_BLOSSOM.get(), TrounceBlossomRenderer::new);

        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_GUARD.get(), RuinGuardRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_MISSILE.get(), RuinMissileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_MECH.get(), RuinMechRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.CRYO_TURRET.get(), CryoTurretRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_NAUTILUS.get(), RuinNautilusRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_TORPEDO.get(), RuinTorpedoRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.RUIN_SUBMERSIBLE.get(), RuinSubmersibleRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.ANEMO_COMPANION.get(), AnemoCompanionRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.PRIMO_GEOVISHAP.get(), PrimoGeovishapRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.GEO_DRILLER.get(), GeoDrillerRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.PRIMO_INFUSED_STONE.get(), PrimoInfusedStoneRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.PRIMO_GEOVISHAP_PART.get(), PrimoGeovishapPartRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.GOLDFLAME_QUCUSAUR.get(), GoldflameQucusaurRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.GOLDFLAME_QUCUSAUR_MOUNT.get(), GoldflameQucusaurMountRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.FLAMEWIND_FEATHER.get(), FlamewindFeatherRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.GOLDFLAME_FIREBALL.get(), GoldflameFireballRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.JADEPLUME_TERRORSHROOM.get(), JadeplumeTerrorshroomRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.JADEPLUME_SPORE.get(), JadeplumeSporeProjectileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.JADEPLUME_MOUNT.get(), JadeplumeMountRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.THUNDER_MANIFESTATION.get(), ThunderManifestationRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.THUNDER_FEATHER_PLUME.get(), ThunderFeatherPlumeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.THUNDER_STRIKE_PROBE.get(), ThunderStrikeProbeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.THUNDER_CAGE.get(), ThunderCageRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.THUNDER_WALL.get(), ThunderWallRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.HYDRO_TULPA.get(), HydroTulpaRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.HALF_TULPA.get(), HalfTulpaRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.HYDRO_SPEAR.get(), HydroSpearRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.HYDRO_SKY_LANCE.get(), HydroSkyLanceRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesNeoForge.HYDRO_BUBBLE.get(), HydroBubbleRenderer::new);

        event.registerBlockEntityRenderer(VeloriseTeyvatBossesNeoForge.BOSS_TROPHY_BE.get(), BossTrophyRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        BossClientBridge.setShakeHandler(BossCameraShake::triggerAt);
        event.enqueueWork(() -> {
            CompassItemPropertyFunction bossCompassProp = new CompassItemPropertyFunction(
                    (level, stack, entity) -> TeyvatBossLocatorItem.getLockedTarget(stack));
            ItemBlockRenderTypes.setRenderLayer(VeloriseTeyvatBossesNeoForge.HYDRO_MEMBRANE.get(), RenderType.translucent());
            for (Item compass : new Item[]{
                    VeloriseTeyvatBossesNeoForge.CRYO_REGISVINE_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.ANEMO_HYPOSTASIS_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.RUIN_GUARD_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.PRIMO_GEOVISHAP_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.GOLDFLAME_QUCUSAUR_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.JADEPLUME_TERRORSHROOM_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.THUNDER_MANIFESTATION_COMPASS.get(),
                    VeloriseTeyvatBossesNeoForge.HYDRO_TULPA_COMPASS.get()
            }) {
                ItemProperties.register(compass, ResourceLocation.withDefaultNamespace("angle"), bossCompassProp);
            }
            ItemProperties.register(
                    VeloriseTeyvatBossesNeoForge.TIDEBREAKER.get(),
                    TeyvatBossesConstants.id("hammer_form"),
                    (stack, level, entity, seed) -> TidebreakerItem.isHammerForm(stack) ? 1.0F : 0.0F
            );
        });
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BedrockAnimationLoader.INSTANCE);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(TeyvatBossesConstants.id("ruin_mech_hud"), (gui, delta) -> {
            RuinMechCockpitHud.render(gui, delta.getGameTimeDeltaPartialTick(false));
            RuinSubClientController.renderHud(gui);
            GeoDrillerClientController.renderHud(gui);
            GoldflameQucusaurClientController.renderHud(gui);
            JadeplumeMountClientController.renderHud(gui);
        });
    }
}
