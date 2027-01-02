package com.velorise.teyvatbosses.neoforge;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.AnemoBootsClientController;
import com.velorise.teyvatbosses.client.RuinMechCameraController;
import com.velorise.teyvatbosses.client.RuinMechInputController;
import com.velorise.teyvatbosses.client.BossAfterimageHelper;
import com.velorise.teyvatbosses.client.BossAtmosphereManager;
import com.velorise.teyvatbosses.client.BossCameraShake;
import com.velorise.teyvatbosses.client.BossWorldVfxManager;
import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import com.velorise.teyvatbosses.client.TeyvatBossBarRenderer;
import net.minecraft.client.Minecraft;
import com.velorise.teyvatbosses.network.RuinMechSkillPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import com.velorise.teyvatbosses.entity.DeviceEnergyHelper;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = TeyvatBossesConstants.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class VeloriseTeyvatBossesNeoForgeClientEvents {

    private VeloriseTeyvatBossesNeoForgeClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        RuinMechCameraController.clientTick();
        RuinMechInputController.tickAndDispatch(skillId -> PacketDistributor.sendToServer(new RuinMechSkillPayload(skillId)));
        RuinSubClientController.setPacketSender(PacketDistributor::sendToServer);
        RuinSubClientController.tick(Minecraft.getInstance());
        GeoDrillerClientController.setPacketSender(PacketDistributor::sendToServer);
        GeoDrillerClientController.tick(Minecraft.getInstance());
        GoldflameQucusaurClientController.setPacketSender(PacketDistributor::sendToServer);
        GoldflameQucusaurClientController.tick(Minecraft.getInstance());
        JadeplumeMountClientController.setPacketSender(PacketDistributor::sendToServer);
        JadeplumeMountClientController.tick(Minecraft.getInstance());
        AnemoBootsClientController.setPacketSender(PacketDistributor::sendToServer);
        AnemoBootsClientController.tick(Minecraft.getInstance());
        BossCameraShake.clientTick();
        BossWorldVfxManager.clientTick();
        BossAfterimageHelper.clientTick();
        BossAtmosphereManager.clientTick();
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        // Lock all vanilla attack / item-use / pick-block / hand-swing inputs while piloting Mech, Submarine, or Geo Driller
        boolean mechOrSub = RuinMechCameraController.getPilotedMech() != null || RuinSubClientController.isPilotingSubmersible();
        boolean ridingMount = GoldflameQucusaurClientController.getRiddenMount() != null
                || JadeplumeMountClientController.getRiddenMount() != null;
        if (mechOrSub || ((GeoDrillerClientController.isPilotingDriller() || ridingMount) && (event.isAttack() || event.isUseItem()))) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        // Hide 1st-person hands and held items while sealed inside the Ruin Mech or Ruin Submersible cockpit
        if (RuinMechCameraController.getPilotedMech() != null || RuinSubClientController.isPilotingSubmersible()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (RuinMechCameraController.getPilotedMech() != null) {
            float[] off = RuinMechCameraController.computeOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        } else if (RuinSubClientController.isPilotingSubmersible()) {
            float[] off = RuinSubClientController.computeCameraOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        } else if (GeoDrillerClientController.isPilotingDriller()) {
            float[] off = GeoDrillerClientController.computeCameraOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        } else if (GoldflameQucusaurClientController.getRiddenMount() != null) {
            float[] off = GoldflameQucusaurClientController.computeCameraOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        } else if (JadeplumeMountClientController.getRiddenMount() != null) {
            float[] off = JadeplumeMountClientController.computeCameraOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        }
        if (BossCameraShake.isActive()) {
            float[] off = BossCameraShake.computeOffsets((float) event.getPartialTick());
            event.setYaw(event.getYaw() + off[0]);
            event.setPitch(event.getPitch() + off[1]);
            event.setRoll(event.getRoll() + off[2]);
        }
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        float[] rgb = new float[]{event.getRed(), event.getGreen(), event.getBlue()};
        if (BossAtmosphereManager.applyFogTint(rgb, event.getCamera().getPosition(), (float) event.getPartialTick())) {
            event.setRed(rgb[0]);
            event.setGreen(rgb[1]);
            event.setBlue(rgb[2]);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            Minecraft mc = Minecraft.getInstance();
            BossWorldVfxManager.render(
                    event.getPoseStack(),
                    mc.renderBuffers().bufferSource(),
                    event.getCamera(),
                    event.getPartialTick().getGameTimeDeltaPartialTick(true)
            );
        }
    }

    @SubscribeEvent
    public static void onCameraDistance(CalculateDetachedCameraDistanceEvent event) {
        if (RuinMechCameraController.getPilotedMech() != null) {
            event.setDistance(RuinMechCameraController.THIRD_PERSON_ZOOM);
        } else if (RuinSubClientController.isPilotingSubmersible()) {
            event.setDistance(RuinSubClientController.THIRD_PERSON_ZOOM);
        } else if (GeoDrillerClientController.isPilotingDriller()) {
            event.setDistance(GeoDrillerClientController.THIRD_PERSON_ZOOM);
        } else if (GoldflameQucusaurClientController.getRiddenMount() != null) {
            event.setDistance(GoldflameQucusaurClientController.getThirdPersonZoom());
        } else if (JadeplumeMountClientController.getRiddenMount() != null) {
            event.setDistance(JadeplumeMountClientController.getThirdPersonZoom());
        }
    }

    @SubscribeEvent
    public static void onBossBarRender(CustomizeGuiOverlayEvent.BossEventProgress event) {
        int customInc = TeyvatBossBarRenderer.tryRender(
                event.getGuiGraphics(),
                event.getBossEvent(),
                event.getX(),
                event.getY()
        );
        if (customInc > 0) {
            event.setCanceled(true);
            event.setIncrement(customInc);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        DeviceEnergyHelper.appendFuelTooltip(event.getItemStack(), event.getToolTip());
    }
}
