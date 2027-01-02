package com.velorise.teyvatbosses.fabric;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.AnemoBootsClientController;
import com.velorise.teyvatbosses.client.AnemoCompanionRenderer;
import com.velorise.teyvatbosses.client.AnemoHypostasisRenderer;
import com.velorise.teyvatbosses.client.AnemoMissileRenderer;
import com.velorise.teyvatbosses.client.AnemoTornadoRenderer;
import com.velorise.teyvatbosses.client.AnemoWindOrbRenderer;
import com.velorise.teyvatbosses.client.BossRespawnAnchorRenderer;
import com.velorise.teyvatbosses.client.BossTrophyRenderer;
import com.velorise.teyvatbosses.client.CryoIceSpikeRenderer;
import com.velorise.teyvatbosses.client.CryoIcicleRenderer;
import com.velorise.teyvatbosses.client.CryoRegisvineRenderer;
import com.velorise.teyvatbosses.client.CryoTurretRenderer;
import com.velorise.teyvatbosses.client.BossAfterimageHelper;
import com.velorise.teyvatbosses.client.BossAtmosphereManager;
import com.velorise.teyvatbosses.client.BossCameraShake;
import com.velorise.teyvatbosses.client.BossWorldVfxManager;
import com.velorise.teyvatbosses.entity.BossClientBridge;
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
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.velorise.teyvatbosses.client.ThunderFeatherPlumeRenderer;
import com.velorise.teyvatbosses.client.ThunderManifestationRenderer;
import com.velorise.teyvatbosses.client.ThunderStrikeProbeRenderer;
import com.velorise.teyvatbosses.client.HalfTulpaRenderer;
import com.velorise.teyvatbosses.client.HydroBubbleRenderer;
import com.velorise.teyvatbosses.client.HydroSkyLanceRenderer;
import com.velorise.teyvatbosses.client.HydroSpearRenderer;
import com.velorise.teyvatbosses.client.HydroTulpaRenderer;
import com.velorise.teyvatbosses.client.ThunderWallRenderer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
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
import com.velorise.teyvatbosses.client.RuinMechCameraController;
import com.velorise.teyvatbosses.client.RuinMechCockpitHud;
import com.velorise.teyvatbosses.client.RuinMechInputController;
import com.velorise.teyvatbosses.client.RuinMechRenderer;
import com.velorise.teyvatbosses.client.RuinMissileRenderer;
import com.velorise.teyvatbosses.client.RuinNautilusRenderer;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import com.velorise.teyvatbosses.client.TeyvatBossesKeybinds;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.velorise.teyvatbosses.client.RuinSubmersibleRenderer;
import com.velorise.teyvatbosses.client.RuinTorpedoRenderer;
import com.velorise.teyvatbosses.client.TrounceBlossomRenderer;
import com.velorise.teyvatbosses.client.WindCurrentRenderer;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.CryoRegisvineModel;
import com.velorise.teyvatbosses.client.model.DepthMineModel;
import com.velorise.teyvatbosses.client.model.GeoDrillerModel;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapModel;
import com.velorise.teyvatbosses.client.model.PrimoInfusedStoneModel;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.client.model.RuinNautilusModel;
import com.velorise.teyvatbosses.client.model.RuinTorpedoModel;
import com.velorise.teyvatbosses.client.model.TrounceBlossomModel;
import com.velorise.teyvatbosses.network.RuinMechSkillPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import com.velorise.teyvatbosses.entity.DeviceEnergyHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import com.velorise.teyvatbosses.item.TeyvatBossLocatorItem;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class VeloriseTeyvatBossesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BossClientBridge.setShakeHandler(BossCameraShake::triggerAt);
        BossClientBridge.setMoteHandler(BossWorldVfxManager::spawnElementMotes);
        TeyvatBossesKeybinds.all().forEach(KeyBindingHelper::registerKeyBinding);
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return BedrockAnimationLoader.RELOAD_ID;
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                BedrockAnimationLoader.INSTANCE.onResourceManagerReload(resourceManager);
            }
        });
        EntityModelLayerRegistry.registerModelLayer(CryoRegisvineModel.LAYER_LOCATION, CryoRegisvineModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CryoRegisvineModel.LAYER_LOCATION_EMISSIVE, CryoRegisvineModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(AnemoHypostasisModel.LAYER_LOCATION, AnemoHypostasisModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(TrounceBlossomModel.LAYER_LOCATION, TrounceBlossomModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RuinGuardModel.LAYER_LOCATION, RuinGuardModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RuinNautilusModel.LAYER_LOCATION, RuinNautilusModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RuinTorpedoModel.LAYER_LOCATION, RuinTorpedoModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(DepthMineModel.LAYER_LOCATION, DepthMineModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PrimoGeovishapModel.LAYER_LOCATION, PrimoGeovishapModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PrimoGeovishapModel.LAYER_LOCATION_EMISSIVE, PrimoGeovishapModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(GeoDrillerModel.LAYER_LOCATION, GeoDrillerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(PrimoInfusedStoneModel.LAYER_LOCATION, PrimoInfusedStoneModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(GoldflameQucusaurModel.LAYER_LOCATION, GoldflameQucusaurModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE, GoldflameQucusaurModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION, JadeplumeTerrorshroomModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE, JadeplumeTerrorshroomModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(JadeplumeSporeModel.LAYER_LOCATION, JadeplumeSporeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderManifestationModel.LAYER_LOCATION, ThunderManifestationModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE, ThunderManifestationModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderElytraModel.LAYER_LOCATION, ThunderElytraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderElytraModel.LAYER_LOCATION_EMISSIVE, ThunderElytraModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderCagePillarModel.LAYER_LOCATION, ThunderCagePillarModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderFeatherPlumeModel.LAYER_LOCATION, ThunderFeatherPlumeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderStrikeProbeModel.LAYER_LOCATION, ThunderStrikeProbeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ThunderWallAnchorModel.LAYER_LOCATION, ThunderWallAnchorModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HydroTulpaModel.LAYER_LOCATION, HydroTulpaModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE, HydroTulpaModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(HalfTulpaModel.LAYER_LOCATION, HalfTulpaModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HalfTulpaModel.LAYER_LOCATION_EMISSIVE, HalfTulpaModel::createEmissiveLayer);
        EntityModelLayerRegistry.registerModelLayer(HydroSpearModel.LAYER_LOCATION, HydroSpearModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HydroSkyLanceModel.LAYER_LOCATION, HydroSkyLanceModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HydroBubbleModel.LAYER_LOCATION, HydroBubbleModel::createBodyLayer);

        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.CRYO_REGISVINE, CryoRegisvineRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.CRYO_ICICLE, CryoIcicleRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.CRYO_ICE_SPIKE, CryoIceSpikeRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.BOSS_RESPAWN_ANCHOR, BossRespawnAnchorRenderer::new);

        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.ANEMO_HYPOSTASIS, AnemoHypostasisRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.ANEMO_WIND_ORB, AnemoWindOrbRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.ANEMO_TORNADO, AnemoTornadoRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.ANEMO_MISSILE, AnemoMissileRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.WIND_CURRENT, WindCurrentRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.TROUNCE_BLOSSOM, TrounceBlossomRenderer::new);

        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_GUARD, RuinGuardRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_MISSILE, RuinMissileRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_MECH, RuinMechRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.CRYO_TURRET, CryoTurretRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_NAUTILUS, RuinNautilusRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_TORPEDO, RuinTorpedoRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.RUIN_SUBMERSIBLE, RuinSubmersibleRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.ANEMO_COMPANION, AnemoCompanionRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.PRIMO_GEOVISHAP, PrimoGeovishapRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.GEO_DRILLER, GeoDrillerRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.PRIMO_INFUSED_STONE, PrimoInfusedStoneRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.PRIMO_GEOVISHAP_PART, PrimoGeovishapPartRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.GOLDFLAME_QUCUSAUR, GoldflameQucusaurRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.GOLDFLAME_QUCUSAUR_MOUNT, GoldflameQucusaurMountRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.FLAMEWIND_FEATHER, FlamewindFeatherRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.GOLDFLAME_FIREBALL, GoldflameFireballRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.JADEPLUME_TERRORSHROOM, JadeplumeTerrorshroomRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.JADEPLUME_SPORE, JadeplumeSporeProjectileRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.JADEPLUME_MOUNT, JadeplumeMountRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.THUNDER_MANIFESTATION, ThunderManifestationRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.THUNDER_FEATHER_PLUME, ThunderFeatherPlumeRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.THUNDER_STRIKE_PROBE, ThunderStrikeProbeRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.THUNDER_CAGE, ThunderCageRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.THUNDER_WALL, ThunderWallRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.HYDRO_TULPA, HydroTulpaRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.HALF_TULPA, HalfTulpaRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.HYDRO_SPEAR, HydroSpearRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.HYDRO_SKY_LANCE, HydroSkyLanceRenderer::new);
        EntityRendererRegistry.register(VeloriseTeyvatBossesFabric.HYDRO_BUBBLE, HydroBubbleRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(VeloriseTeyvatBossesFabric.HYDRO_MEMBRANE, RenderType.translucent());
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer pr) {
                registrationHelper.register(new ThunderElytraLayer<>(pr, context.getModelSet()));
            }
        });

        BlockEntityRenderers.register(VeloriseTeyvatBossesFabric.BOSS_TROPHY_BE, BossTrophyRenderer::new);

        CompassItemPropertyFunction bossCompassProp = new CompassItemPropertyFunction(
                (level, stack, entity) -> TeyvatBossLocatorItem.getLockedTarget(stack));
        for (Item compass : new Item[]{
                VeloriseTeyvatBossesFabric.CRYO_REGISVINE_COMPASS,
                VeloriseTeyvatBossesFabric.ANEMO_HYPOSTASIS_COMPASS,
                VeloriseTeyvatBossesFabric.RUIN_GUARD_COMPASS,
                VeloriseTeyvatBossesFabric.PRIMO_GEOVISHAP_COMPASS,
                VeloriseTeyvatBossesFabric.GOLDFLAME_QUCUSAUR_COMPASS,
                VeloriseTeyvatBossesFabric.JADEPLUME_TERRORSHROOM_COMPASS,
                VeloriseTeyvatBossesFabric.THUNDER_MANIFESTATION_COMPASS,
                VeloriseTeyvatBossesFabric.HYDRO_TULPA_COMPASS
        }) {
            ItemProperties.register(compass, ResourceLocation.withDefaultNamespace("angle"), bossCompassProp);
        }
        ItemProperties.register(
                VeloriseTeyvatBossesFabric.TIDEBREAKER,
                TeyvatBossesConstants.id("hammer_form"),
                (stack, level, entity, seed) -> TidebreakerItem.isHammerForm(stack) ? 1.0F : 0.0F
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            RuinMechCameraController.clientTick();
            RuinMechInputController.tickAndDispatch(skillId -> ClientPlayNetworking.send(new RuinMechSkillPayload(skillId)));
            RuinSubClientController.setPacketSender(ClientPlayNetworking::send);
            RuinSubClientController.tick(client);
            GeoDrillerClientController.setPacketSender(ClientPlayNetworking::send);
            GeoDrillerClientController.tick(client);
            GoldflameQucusaurClientController.setPacketSender(ClientPlayNetworking::send);
            GoldflameQucusaurClientController.tick(client);
            JadeplumeMountClientController.setPacketSender(ClientPlayNetworking::send);
            JadeplumeMountClientController.tick(client);
            AnemoBootsClientController.setPacketSender(ClientPlayNetworking::send);
            AnemoBootsClientController.tick(client);
            BossCameraShake.clientTick();
            BossWorldVfxManager.clientTick();
            BossAfterimageHelper.clientTick();
            BossAtmosphereManager.clientTick();
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            if (ctx.matrixStack() != null) {
                BossWorldVfxManager.render(
                        ctx.matrixStack(),
                        net.minecraft.client.Minecraft.getInstance().renderBuffers().bufferSource(),
                        ctx.camera(),
                        ctx.tickCounter().getGameTimeDeltaPartialTick(true)
                );
            }
        });
        HudRenderCallback.EVENT.register((gui, deltaTracker) -> {
            RuinMechCockpitHud.render(gui, deltaTracker.getGameTimeDeltaPartialTick(false));
            RuinSubClientController.renderHud(gui);
            GeoDrillerClientController.renderHud(gui);
            GoldflameQucusaurClientController.renderHud(gui);
            JadeplumeMountClientController.renderHud(gui);
        });
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) ->
                DeviceEnergyHelper.appendFuelTooltip(stack, lines));
    }
}
