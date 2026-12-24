package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.block.BossTrophyBlock;
import com.velorise.teyvatbosses.block.BossTrophyBlockEntity;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.client.model.CryoRegisvineAnimations;
import com.velorise.teyvatbosses.client.model.CryoRegisvineModel;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapAnimations;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapModel;
import com.velorise.teyvatbosses.client.model.RuinGuardAnimations;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.client.model.RuinNautilusAnimations;
import com.velorise.teyvatbosses.client.model.RuinNautilusModel;
import com.velorise.teyvatbosses.entity.BossRespawnAnchorEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Renders 3D Miniature Boss Trophies atop an ornate multi-tiered pixel-art textured basalt pedestal
 * with beveled elemental trim frames, a riveted brushed-metal front nameplate, and 4 glowing
 * faceted corner crystal pillars.
 */
public class BossTrophyRenderer implements BlockEntityRenderer<BossTrophyBlockEntity> {

    private static final ResourceLocation TEX_CRYO = TeyvatBossesConstants.id("textures/entity/cryo_regisvine_boss.png");
    private static final ResourceLocation TEX_CRYO_EM = TeyvatBossesConstants.id("textures/entity/cryo_regisvine_boss_emissive.png");
    private static final ResourceLocation TEX_ANEMO = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");
    private static final ResourceLocation TEX_ANEMO_EM = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis_emissive.png");
    private static final ResourceLocation TEX_RUIN = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss.png");
    private static final ResourceLocation TEX_RUIN_EM = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss_emissive.png");
    private static final ResourceLocation TEX_NAUTILUS = TeyvatBossesConstants.id("textures/entity/ruin_nautilus_boss.png");
    private static final ResourceLocation TEX_NAUTILUS_EM = TeyvatBossesConstants.id("textures/entity/ruin_nautilus_boss_emissive.png");
    private static final ResourceLocation TEX_PRIMO = TeyvatBossesConstants.id("textures/entity/primo_geovishap_boss.png");
    private static final ResourceLocation TEX_PRIMO_EM = TeyvatBossesConstants.id("textures/entity/primo_geovishap_boss_emissive.png");
    private static final ResourceLocation TEX_GOLDFLAME = TeyvatBossesConstants.id("textures/entity/goldflame_qucusaur.png");
    private static final ResourceLocation TEX_GOLDFLAME_EM = TeyvatBossesConstants.id("textures/entity/goldflame_qucusaur_emissive.png");
    private static final ResourceLocation TEX_JADEPLUME = TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom.png");
    private static final ResourceLocation TEX_JADEPLUME_EM = TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom_emissive.png");
    private static final ResourceLocation TEX_THUNDER = TeyvatBossesConstants.id("textures/entity/thunder_manifestation.png");
    private static final ResourceLocation TEX_THUNDER_EM = TeyvatBossesConstants.id("textures/entity/thunder_manifestation_emissive.png");
    private static final ResourceLocation TEX_HYDRO_TULPA = TeyvatBossesConstants.id("textures/entity/hydro_tulpa.png");
    private static final ResourceLocation TEX_HYDRO_TULPA_EM = TeyvatBossesConstants.id("textures/entity/hydro_tulpa_emissive.png");

    private static final ResourceLocation PED_CRYO = TeyvatBossesConstants.id("textures/block/trophy_pedestal_cryo_regisvine.png");
    private static final ResourceLocation PED_ANEMO = TeyvatBossesConstants.id("textures/block/trophy_pedestal_anemo_hypostasis.png");
    private static final ResourceLocation PED_RUIN = TeyvatBossesConstants.id("textures/block/trophy_pedestal_ruin_guard.png");
    private static final ResourceLocation PED_NAUTILUS = TeyvatBossesConstants.id("textures/block/trophy_pedestal_ruin_nautilus.png");
    private static final ResourceLocation PED_PRIMO = TeyvatBossesConstants.id("textures/block/trophy_pedestal_primo_geovishap.png");
    private static final ResourceLocation PED_GOLDFLAME = TeyvatBossesConstants.id("textures/block/trophy_pedestal_goldflame_qucusaur.png");
    private static final ResourceLocation PED_JADEPLUME = TeyvatBossesConstants.id("textures/block/trophy_pedestal_jadeplume_terrorshroom.png");
    private static final ResourceLocation PED_THUNDER = TeyvatBossesConstants.id("textures/block/trophy_pedestal_thunder_manifestation.png");
    private static final ResourceLocation PED_HYDRO_TULPA = TeyvatBossesConstants.id("textures/block/trophy_pedestal_hydro_tulpa.png");

    private final CryoRegisvineModel<Entity> cryoModel;
    private final CryoRegisvineModel<Entity> cryoEmissiveModel;
    private final AnemoHypostasisModel<Entity> anemoModel;
    private final RuinGuardModel<Entity> ruinModel;
    private final RuinNautilusModel<Entity> nautilusModel;
    private final PrimoGeovishapModel<Entity> primoModel;
    private final PrimoGeovishapModel<Entity> primoEmissiveModel;
    private final GoldflameQucusaurModel<Entity> goldflameModel;
    private final GoldflameQucusaurModel<Entity> goldflameEmissiveModel;
    private final JadeplumeTerrorshroomModel<Entity> jadeplumeModel;
    private final JadeplumeTerrorshroomModel<Entity> jadeplumeEmissiveModel;
    private final ThunderManifestationModel<Entity> thunderModel;
    private final ThunderManifestationModel<Entity> thunderEmissiveModel;
    private final HydroTulpaModel<Entity> hydroTulpaModel;
    private final HydroTulpaModel<Entity> hydroTulpaEmissiveModel;

    public BossTrophyRenderer(BlockEntityRendererProvider.Context ctx) {
        this.cryoModel = new CryoRegisvineModel<>(ctx.bakeLayer(CryoRegisvineModel.LAYER_LOCATION));
        this.cryoEmissiveModel = new CryoRegisvineModel<>(ctx.bakeLayer(CryoRegisvineModel.LAYER_LOCATION_EMISSIVE));
        this.anemoModel = new AnemoHypostasisModel<>(ctx.bakeLayer(AnemoHypostasisModel.LAYER_LOCATION));
        this.ruinModel = new RuinGuardModel<>(ctx.bakeLayer(RuinGuardModel.LAYER_LOCATION));
        this.nautilusModel = new RuinNautilusModel<>(ctx.bakeLayer(RuinNautilusModel.LAYER_LOCATION));
        this.primoModel = new PrimoGeovishapModel<>(ctx.bakeLayer(PrimoGeovishapModel.LAYER_LOCATION));
        this.primoEmissiveModel = new PrimoGeovishapModel<>(ctx.bakeLayer(PrimoGeovishapModel.LAYER_LOCATION_EMISSIVE));
        this.goldflameModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION));
        this.goldflameEmissiveModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE));
        this.jadeplumeModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.jadeplumeEmissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.thunderModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION));
        this.thunderEmissiveModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE));
        this.hydroTulpaModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION));
        this.hydroTulpaEmissiveModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE));

        CryoRegisvineAnimations.apply(cryoModel, "idle_combat", 0.0F);
        for (String beam : new String[]{"rotary_beam", "lash_beam_r", "lash_beam_l", "frost_ring"}) {
            if (cryoModel.getBone(beam) != null) cryoModel.getBone(beam).visible = false;
        }
        this.cryoEmissiveModel.copyPoseFrom(this.cryoModel);
        anemoModel.resetPose();
        for (int i = 0; i < 4; i++) {
            if (anemoModel.getBone("mini_" + i) != null) anemoModel.getBone("mini_" + i).visible = false;
        }
        RuinGuardAnimations.apply(ruinModel, "idle_combat", 0.0F);
        RuinNautilusAnimations.apply(nautilusModel, "idle_hover", 0.0F, false);
        if (nautilusModel.getBone("sub_cockpit_glass") != null) nautilusModel.getBone("sub_cockpit_glass").visible = false;
        PrimoGeovishapAnimations.apply(primoModel, "idle", 0.0F);
        this.primoEmissiveModel.copyPoseFrom(this.primoModel);
        this.goldflameModel.resetPose(false);
        this.goldflameEmissiveModel.resetPose(false);
        this.jadeplumeModel.resetPose();
        this.jadeplumeEmissiveModel.resetPose();
        this.thunderModel.resetPose();
        this.thunderEmissiveModel.resetPose();
        this.hydroTulpaModel.resetPose();
        this.hydroTulpaEmissiveModel.resetPose();
    }

    @Override
    public void render(BossTrophyBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buf, int packedLight, int packedOverlay) {
        if (!(be.getBlockState().getBlock() instanceof BossTrophyBlock block)) return;
        int kind = block.getBossKind();
        Direction facing = be.getBlockState().getValue(BossTrophyBlock.FACING);
        float rotY = -facing.toYRot();
        float pulse = be.getLevel() != null
                ? 0.90F + 0.10F * Mth.sin((be.getLevel().getGameTime() + partialTicks) * 0.08F)
                : 1.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotY));

        drawTexturedVipPedestal(poseStack, buf, kind, packedLight, pulse);

        poseStack.translate(0.0D, 0.530D, 0.0D);
        switch (kind) {
            case BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE -> {
                poseStack.scale(-0.165F, -0.165F, 0.165F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                cryoModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutout(TEX_CRYO)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                cryoEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_CRYO_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS -> {
                poseStack.translate(0.0D, 0.14D, 0.0D);
                poseStack.scale(-0.24F, -0.24F, 0.24F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                anemoModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_ANEMO)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                anemoModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.eyes(TEX_ANEMO_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_RUIN_GUARD -> {
                poseStack.scale(-0.235F, -0.235F, 0.235F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                ruinModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_RUIN)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                ruinModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.eyes(TEX_RUIN_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 0.2196F, 0.1882F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_RUIN_NAUTILUS -> {
                poseStack.translate(0.0D, 0.10D, 0.0D);
                poseStack.mulPose(Axis.YP.rotationDegrees(28.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-10.0F));
                poseStack.scale(-0.255F, -0.255F, 0.255F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                nautilusModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_NAUTILUS)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                nautilusModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.eyes(TEX_NAUTILUS_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR -> {
                poseStack.translate(0.0D, 0.08D, 0.0D);
                poseStack.scale(-0.1425F, -0.1425F, 0.1425F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                goldflameModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_GOLDFLAME)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                goldflameEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_GOLDFLAME_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM -> {
                poseStack.scale(-0.195F, -0.195F, 0.195F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                jadeplumeModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_JADEPLUME)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                jadeplumeEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_JADEPLUME_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION -> {
                poseStack.scale(-0.165F, -0.165F, 0.165F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                thunderModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_THUNDER)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                thunderEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_THUNDER_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            case BossRespawnAnchorEntity.BOSS_HYDRO_TULPA -> {
                poseStack.scale(-0.2635F, -0.2635F, 0.2635F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                hydroTulpaModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutoutNoCull(TEX_HYDRO_TULPA)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                hydroTulpaEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_HYDRO_TULPA_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.4863F, 0.9216F, 1.0F, 0.8784F);
            }
            default -> {
                poseStack.scale(-0.195F, -0.195F, 0.195F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                primoModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.entityCutout(TEX_PRIMO)), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                primoEmissiveModel.renderToBuffer(poseStack, buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEX_PRIMO_EM)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 0.7294F, 0.1804F, 1.0F);
            }
        }
        poseStack.popPose();
    }

    private static ResourceLocation pedestalTextureFor(int kind) {
        return switch (kind) {
            case BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE -> PED_CRYO;
            case BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS -> PED_ANEMO;
            case BossRespawnAnchorEntity.BOSS_RUIN_GUARD -> PED_RUIN;
            case BossRespawnAnchorEntity.BOSS_RUIN_NAUTILUS -> PED_NAUTILUS;
            case BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR -> PED_GOLDFLAME;
            case BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM -> PED_JADEPLUME;
            case BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION -> PED_THUNDER;
            case BossRespawnAnchorEntity.BOSS_HYDRO_TULPA -> PED_HYDRO_TULPA;
            default -> PED_PRIMO;
        };
    }

    /**
     * Renders the 4-tier pixel-art textured VIP pedestal using a 64x64 per-element texture atlas:
     *   (0,0)-(16,16)   Chiseled basalt brick sides     (16,0)-(32,16)  Chiseled stone top slab
     *   (32,0)-(48,16)  Beveled elemental trim frame    (48,0)-(64,16)  Faceted corner crystal pillar
     *   (0,16)-(24,32)  Riveted metal nameplate plaque  (24,16)-(40,32) Recessed elemental side panel
     *   (40,16)-(56,32) Top statue stage inlay cap
     */
    private static void drawTexturedVipPedestal(PoseStack poseStack, MultiBufferSource buf, int kind, int packedLight, float pulse) {
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(pedestalTextureFor(kind)));
        int glow = Mth.clamp((int) (255 * pulse), 215, 255);

        // Tier 1: Wide chiseled dark stone base + lower elemental trim rail + stepped stone ledge
        drawTexturedBox(vc, pose, -0.48F, 0.000F, -0.48F, 0.48F, 0.105F, 0.48F, 0, 0, 16, 16, 16, 0, 32, 16, packedLight, 255);
        drawTexturedBox(vc, pose, -0.465F, 0.105F, -0.465F, 0.465F, 0.140F, 0.465F, 32, 0, 48, 16, 32, 0, 48, 16, LightTexture.FULL_BRIGHT, glow);
        drawTexturedBox(vc, pose, -0.405F, 0.140F, -0.405F, 0.405F, 0.215F, 0.405F, 0, 0, 16, 16, 16, 0, 32, 16, packedLight, 255);

        // 4 Glowing Faceted Corner Crystal Pillars
        float[] corners = {-0.405F, 0.405F};
        for (float cx : corners) {
            for (float cz : corners) {
                drawTexturedBox(vc, pose, cx - 0.062F, 0.105F, cz - 0.062F, cx + 0.062F, 0.145F, cz + 0.062F, 0, 0, 16, 16, 16, 0, 32, 16, packedLight, 255);
                drawTexturedBox(vc, pose, cx - 0.054F, 0.145F, cz - 0.054F, cx + 0.054F, 0.275F, cz + 0.054F, 48, 0, 64, 16, 48, 0, 64, 16, LightTexture.FULL_BRIGHT, glow);
                drawTexturedBox(vc, pose, cx - 0.042F, 0.275F, cz - 0.042F, cx + 0.042F, 0.295F, cz + 0.042F, 48, 0, 64, 16, 48, 0, 64, 16, LightTexture.FULL_BRIGHT, 255);
            }
        }

        // Tier 2: Recessed dark stone body with elemental panels + 4 vertical corner trim posts + upper frame
        drawTexturedBox(vc, pose, -0.335F, 0.215F, -0.335F, 0.335F, 0.365F, 0.335F, 24, 16, 40, 32, 16, 0, 32, 16, packedLight, 255);
        float[] posts = {-0.335F, 0.335F};
        for (float px : posts) {
            for (float pz : posts) {
                drawTexturedBox(vc, pose, px - 0.032F, 0.215F, pz - 0.032F, px + 0.032F, 0.370F, pz + 0.032F, 32, 0, 48, 16, 32, 0, 48, 16, LightTexture.FULL_BRIGHT, glow);
            }
        }
        drawTexturedBox(vc, pose, -0.365F, 0.355F, -0.365F, 0.365F, 0.395F, 0.365F, 32, 0, 48, 16, 32, 0, 48, 16, LightTexture.FULL_BRIGHT, glow);

        // Front Riveted Brushed-Metal Nameplate Plaque (-Z front)
        drawTexturedBox(vc, pose, -0.175F, 0.235F, -0.362F, 0.175F, 0.330F, -0.332F, 0, 16, 24, 32, 0, 16, 24, 32, packedLight, 255);

        // Tier 3: Upper Stepped Basalt Plinth + Elemental Crown Frame
        drawTexturedBox(vc, pose, -0.305F, 0.395F, -0.305F, 0.305F, 0.450F, 0.305F, 0, 0, 16, 16, 16, 0, 32, 16, packedLight, 255);
        drawTexturedBox(vc, pose, -0.315F, 0.450F, -0.315F, 0.315F, 0.482F, 0.315F, 32, 0, 48, 16, 32, 0, 48, 16, LightTexture.FULL_BRIGHT, glow);

        // Tier 4: Top Carved Display Platform
        drawTexturedBox(vc, pose, -0.255F, 0.482F, -0.255F, 0.255F, 0.530F, 0.255F, 0, 0, 16, 16, 40, 16, 56, 32, packedLight, 255);
    }

    private static void drawTexturedBox(VertexConsumer vc, PoseStack.Pose pose,
                                        float x0, float y0, float z0, float x1, float y1, float z1,
                                        float su0, float sv0, float su1, float sv1,
                                        float tu0, float tv0, float tu1, float tv1,
                                        int light, int tint) {
        final float inv = 1.0F / 64.0F;
        float u0 = su0 * inv, v0 = sv0 * inv, u1 = su1 * inv, v1 = sv1 * inv;
        float fu0 = tu0 * inv, fv0 = tv0 * inv, fu1 = tu1 * inv, fv1 = tv1 * inv;

        // Top (+Y)
        quad(vc, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, fu0, fv0, fu1, fv1, 0, 1, 0, light, tint);
        // Bottom (-Y)
        quad(vc, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, fu0, fv0, fu1, fv1, 0, -1, 0, light, tint);
        // North (-Z)
        quad(vc, pose, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, u0, v0, u1, v1, 0, 0, -1, light, tint);
        // South (+Z)
        quad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, u0, v0, u1, v1, 0, 0, 1, light, tint);
        // East (+X)
        quad(vc, pose, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, u0, v0, u1, v1, 1, 0, 0, light, tint);
        // West (-X)
        quad(vc, pose, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, u0, v0, u1, v1, -1, 0, 0, light, tint);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             float nx, float ny, float nz, int light, int c) {
        vc.vertex(pose.pose(), x0, y0, z0).color(c, c, c, 255).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x1, y1, z1).color(c, c, c, 255).uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x2, y2, z2).color(c, c, c, 255).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x3, y3, z3).color(c, c, c, 255).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
