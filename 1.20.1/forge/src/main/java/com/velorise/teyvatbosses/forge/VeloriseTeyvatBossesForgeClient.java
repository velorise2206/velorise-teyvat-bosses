package com.velorise.teyvatbosses.forge;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.AnemoCompanionRenderer;
import com.velorise.teyvatbosses.client.AnemoHypostasisRenderer;
import com.velorise.teyvatbosses.client.AnemoMissileRenderer;
import com.velorise.teyvatbosses.client.AnemoTornadoRenderer;
import com.velorise.teyvatbosses.client.AnemoWindOrbRenderer;
import com.velorise.teyvatbosses.client.BossCameraShake;
import com.velorise.teyvatbosses.client.BossRespawnAnchorRenderer;
import com.velorise.teyvatbosses.client.BossTrophyRenderer;
import com.velorise.teyvatbosses.client.CryoIceSpikeRenderer;
import com.velorise.teyvatbosses.client.CryoIcicleRenderer;
import com.velorise.teyvatbosses.client.CryoRegisvineRenderer;
import com.velorise.teyvatbosses.client.CryoTurretRenderer;
import com.velorise.teyvatbosses.client.FlamewindFeatherRenderer;
import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.GeoDrillerRenderer;
import com.velorise.teyvatbosses.client.GoldflameFireballRenderer;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurMountRenderer;
import com.velorise.teyvatbosses.client.GoldflameQucusaurRenderer;
import com.velorise.teyvatbosses.client.HalfTulpaRenderer;
import com.velorise.teyvatbosses.client.HydroBubbleRenderer;
import com.velorise.teyvatbosses.client.HydroSkyLanceRenderer;
import com.velorise.teyvatbosses.client.HydroSpearRenderer;
import com.velorise.teyvatbosses.client.HydroTulpaRenderer;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountRenderer;
import com.velorise.teyvatbosses.client.JadeplumeSporeProjectileRenderer;
import com.velorise.teyvatbosses.client.JadeplumeTerrorshroomRenderer;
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
import com.velorise.teyvatbosses.client.TeyvatBossesKeybinds;
import com.velorise.teyvatbosses.client.ThunderCageRenderer;
import com.velorise.teyvatbosses.client.ThunderElytraLayer;
import com.velorise.teyvatbosses.client.ThunderFeatherPlumeRenderer;
import com.velorise.teyvatbosses.client.ThunderManifestationRenderer;
import com.velorise.teyvatbosses.client.ThunderStrikeProbeRenderer;
import com.velorise.teyvatbosses.client.ThunderWallRenderer;
import com.velorise.teyvatbosses.client.TrounceBlossomRenderer;
import com.velorise.teyvatbosses.client.WindCurrentRenderer;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.CryoRegisvineModel;
import com.velorise.teyvatbosses.client.model.CryoWeakpointCoreModel;
import com.velorise.teyvatbosses.client.model.DepthMineModel;
import com.velorise.teyvatbosses.client.model.GeoDrillerModel;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.client.model.HalfTulpaModel;
import com.velorise.teyvatbosses.client.model.HydroBubbleModel;
import com.velorise.teyvatbosses.client.model.HydroSkyLanceModel;
import com.velorise.teyvatbosses.client.model.HydroSpearModel;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.client.model.JadeplumeSporeModel;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapModel;
import com.velorise.teyvatbosses.client.model.PrimoInfusedStoneModel;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.client.model.RuinNautilusModel;
import com.velorise.teyvatbosses.client.model.RuinTorpedoModel;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.client.model.ThunderElytraModel;
import com.velorise.teyvatbosses.client.model.ThunderFeatherPlumeModel;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.client.model.ThunderStrikeProbeModel;
import com.velorise.teyvatbosses.client.model.ThunderWallAnchorModel;
import com.velorise.teyvatbosses.client.model.TrounceBlossomModel;
import com.velorise.teyvatbosses.entity.BossClientBridge;
import com.velorise.teyvatbosses.item.TeyvatBossLocatorItem;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = TeyvatBossesConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VeloriseTeyvatBossesForgeClient {

    private VeloriseTeyvatBossesForgeClient() {}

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
        for (String skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer pr) {
                pr.addLayer(new ThunderElytraLayer<>(pr, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.CRYO_REGISVINE.get(), CryoRegisvineRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.CRYO_ICICLE.get(), CryoIcicleRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.CRYO_ICE_SPIKE.get(), CryoIceSpikeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.BOSS_RESPAWN_ANCHOR.get(), BossRespawnAnchorRenderer::new);

        event.registerEntityRenderer(VeloriseTeyvatBossesForge.ANEMO_HYPOSTASIS.get(), AnemoHypostasisRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.ANEMO_WIND_ORB.get(), AnemoWindOrbRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.ANEMO_TORNADO.get(), AnemoTornadoRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.ANEMO_MISSILE.get(), AnemoMissileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.WIND_CURRENT.get(), WindCurrentRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.TROUNCE_BLOSSOM.get(), TrounceBlossomRenderer::new);

        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_GUARD.get(), RuinGuardRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_MISSILE.get(), RuinMissileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_MECH.get(), RuinMechRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.CRYO_TURRET.get(), CryoTurretRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_NAUTILUS.get(), RuinNautilusRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_TORPEDO.get(), RuinTorpedoRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.RUIN_SUBMERSIBLE.get(), RuinSubmersibleRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.ANEMO_COMPANION.get(), AnemoCompanionRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.PRIMO_GEOVISHAP.get(), PrimoGeovishapRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.GEO_DRILLER.get(), GeoDrillerRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.PRIMO_INFUSED_STONE.get(), PrimoInfusedStoneRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.PRIMO_GEOVISHAP_PART.get(), PrimoGeovishapPartRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.GOLDFLAME_QUCUSAUR.get(), GoldflameQucusaurRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.GOLDFLAME_QUCUSAUR_MOUNT.get(), GoldflameQucusaurMountRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.FLAMEWIND_FEATHER.get(), FlamewindFeatherRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.GOLDFLAME_FIREBALL.get(), GoldflameFireballRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.JADEPLUME_TERRORSHROOM.get(), JadeplumeTerrorshroomRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.JADEPLUME_SPORE.get(), JadeplumeSporeProjectileRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.JADEPLUME_MOUNT.get(), JadeplumeMountRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.THUNDER_MANIFESTATION.get(), ThunderManifestationRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.THUNDER_FEATHER_PLUME.get(), ThunderFeatherPlumeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.THUNDER_STRIKE_PROBE.get(), ThunderStrikeProbeRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.THUNDER_CAGE.get(), ThunderCageRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.THUNDER_WALL.get(), ThunderWallRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.HYDRO_TULPA.get(), HydroTulpaRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.HALF_TULPA.get(), HalfTulpaRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.HYDRO_SPEAR.get(), HydroSpearRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.HYDRO_SKY_LANCE.get(), HydroSkyLanceRenderer::new);
        event.registerEntityRenderer(VeloriseTeyvatBossesForge.HYDRO_BUBBLE.get(), HydroBubbleRenderer::new);

        event.registerBlockEntityRenderer(VeloriseTeyvatBossesForge.BOSS_TROPHY_BE.get(), BossTrophyRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        BossClientBridge.setShakeHandler(BossCameraShake::triggerAt);
        event.enqueueWork(() -> {
            CompassItemPropertyFunction bossCompassProp = new CompassItemPropertyFunction(
                    (level, stack, entity) -> TeyvatBossLocatorItem.getLockedTarget(stack));
            ItemBlockRenderTypes.setRenderLayer(VeloriseTeyvatBossesForge.HYDRO_MEMBRANE.get(), RenderType.translucent());
            ResourceLocation angleProp = new ResourceLocation("minecraft", "angle");
            for (Item compass : new Item[]{
                    VeloriseTeyvatBossesForge.CRYO_REGISVINE_COMPASS.get(),
                    VeloriseTeyvatBossesForge.ANEMO_HYPOSTASIS_COMPASS.get(),
                    VeloriseTeyvatBossesForge.RUIN_GUARD_COMPASS.get(),
                    VeloriseTeyvatBossesForge.PRIMO_GEOVISHAP_COMPASS.get(),
                    VeloriseTeyvatBossesForge.GOLDFLAME_QUCUSAUR_COMPASS.get(),
                    VeloriseTeyvatBossesForge.JADEPLUME_TERRORSHROOM_COMPASS.get(),
                    VeloriseTeyvatBossesForge.THUNDER_MANIFESTATION_COMPASS.get(),
                    VeloriseTeyvatBossesForge.HYDRO_TULPA_COMPASS.get()
            }) {
                ItemProperties.register(compass, angleProp, bossCompassProp);
            }
            ItemProperties.register(
                    VeloriseTeyvatBossesForge.TIDEBREAKER.get(),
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
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ruin_mech_hud", (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
            RuinMechCockpitHud.render(guiGraphics, partialTick);
            RuinSubClientController.renderHud(guiGraphics);
            GeoDrillerClientController.renderHud(guiGraphics);
            GoldflameQucusaurClientController.renderHud(guiGraphics);
            JadeplumeMountClientController.renderHud(guiGraphics);
        });
    }
}
