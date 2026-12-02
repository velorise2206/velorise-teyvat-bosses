package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #9 {@link HydroTulpaEntity} driving all 9 synchronized Blockbench clips,
 * smooth 1.00x <-> 1.35x Enhanced scaling, glowing Hydro emissive pass, and boss theme music.
 */
public class HydroTulpaRenderer extends EntityRenderer<HydroTulpaEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.hydro_tulpa_theme");

    private static final float BLEND_DURATION_SEC = 0.22F;

    private static final class BlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastStateSec;
        float clipTimeSec;
        float smoothEnhancedScale = 1.0F;
        float submergeProgress = 1.0F;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
    }

    private final Map<HydroTulpaEntity, BlendState> blendStates = new WeakHashMap<>();
    private final HydroTulpaModel<HydroTulpaEntity> bodyModel;
    private final HydroTulpaModel<HydroTulpaEntity> emissiveModel;

    public HydroTulpaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION));
        this.emissiveModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(HydroTulpaEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(HydroTulpaEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = clientSec;
            b.lastAnimState = animState;
            b.smoothEnhancedScale = entity.isEnhanced() ? 1.35F : 1.0F;
            b.submergeProgress = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
            return b;
        });

        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }
        boolean isLoopClip = (animState == HydroTulpaEntity.STATE_IDLE || animState == HydroTulpaEntity.STATE_DORMANT);
        float stateSec = isLoopClip ? clientSec : bst.clipTimeSec;

        triggerCameraShake(entity, bst);

        if (!targetClip.equals(bst.curClip)) {
            bst.prevClip = bst.curClip;
            bst.prevTimeSec = bst.lastStateSec;
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
        } else if (bst.prevClip != null) {
            bst.prevTimeSec += bdt;
        }
        bst.lastStateSec = stateSec;

        float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / BLEND_DURATION_SEC, 0.0F, 1.0F);
        float blend = rawBlend * rawBlend * (3.0F - 2.0F * rawBlend);

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("hydro_tulpa", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prev = BedrockAnimationLoader.getClip("hydro_tulpa", bst.prevClip);
            if (prev != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, prev, bst.prevTimeSec, 1.0F - blend, true);
            if (clip != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, stateSec, blend, false);
        } else {
            bst.prevClip = null;
            if (clip != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        emissiveModel.copyPoseFrom(bodyModel);

        // Smooth 1.00x <-> 1.35x Enhanced scale (absorb_half_tulpa drives its own 1.0 -> 1.35 growth curve!)
        float targetScale;
        if (animState == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA) {
            targetScale = 1.0F;
            bst.smoothEnhancedScale = 1.0F;
        } else {
            targetScale = entity.isEnhanced() ? 1.35F : 1.0F;
            bst.smoothEnhancedScale = Mth.lerp(Math.min(1.0F, bdt * 4.5F), bst.smoothEnhancedScale, targetScale);
        }
        float renderScale = bst.smoothEnhancedScale;

        // Stay hidden underwater when dormant; surge smoothly out of water during intro!
        float targetSubmerge = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
        float submergeSpeed = (animState == HydroTulpaEntity.STATE_INTRO) ? 2.4F : 1.6F;
        bst.submergeProgress = Mth.lerp(Math.min(1.0F, bdt * submergeSpeed), bst.submergeProgress, targetSubmerge);
        if (animState == HydroTulpaEntity.STATE_DORMANT && bst.submergeProgress > 0.96F) {
            this.shadowRadius = 0.0F;
            return;
        }
        this.shadowRadius = 1.8F * (1.0F - bst.submergeProgress);

        poseStack.pushPose();
        poseStack.translate(0.0D, -bst.submergeProgress * 4.5D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-renderScale, -renderScale, renderScale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyLight = LightTexture.pack(
                Math.max(11, LightTexture.block(packedLight)),
                Math.max(11, LightTexture.sky(packedLight))
        );
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, bodyLight, overlay, 0xFFFFFFFF);

        float pulse = entity.isEnhanced()
                ? 0.88F + 0.12F * Mth.sin(clientSec * 8.0F)
                : 0.78F + 0.14F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 170, 255);
        int rgb = entity.isEnhanced() ? 0xCCF9FF : 0x7CEBFF;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (alpha << 24) | rgb);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void triggerCameraShake(HydroTulpaEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t == 37) {
            BossCameraShake.triggerAt(pos, 0.50F, 26.0D);
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && (t == 43 || t == 65 || t == 97)) {
            BossCameraShake.triggerAt(pos, t == 97 ? 0.65F : 0.38F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO && (t == 35 || t == 61)) {
            BossCameraShake.triggerAt(pos, 0.45F, 24.0D);
        } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && t == 113) {
            BossCameraShake.triggerHitstop(pos, 3, 0.78F, 34.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t == 54) {
            BossCameraShake.triggerAt(pos, 0.55F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_DEFEATED && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.80F, 34.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
    }
}
