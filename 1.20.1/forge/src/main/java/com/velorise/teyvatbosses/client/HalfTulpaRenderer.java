package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.HalfTulpaModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.HalfTulpaEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.WeakHashMap;

/** Renderer for {@link HalfTulpaEntity} driving all 4 synchronized clips in {@code animations/half_tulpa.animation.json}. */
public class HalfTulpaRenderer extends EntityRenderer<HalfTulpaEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/half_tulpa.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/half_tulpa_emissive.png");

    private static final float BLEND_DURATION_SEC = 0.20F;

    private static final class BlendState {
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float clipTimeSec;
        int lastAnimState = -1;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
    }

    private final Map<HalfTulpaEntity, BlendState> blendStates = new WeakHashMap<>();
    private final HalfTulpaModel<HalfTulpaEntity> bodyModel;
    private final HalfTulpaModel<HalfTulpaEntity> emissiveModel;

    public HalfTulpaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new HalfTulpaModel<>(ctx.bakeLayer(HalfTulpaModel.LAYER_LOCATION));
        this.emissiveModel = new HalfTulpaModel<>(ctx.bakeLayer(HalfTulpaModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 0.65F;
    }

    @Override
    public ResourceLocation getTextureLocation(HalfTulpaEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(HalfTulpaEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();
        String targetClip = entity.getActiveAnimationClip();

        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastAnimState = animState;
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
        float stateSec = (animState == HalfTulpaEntity.STATE_IDLE) ? clientSec : bst.clipTimeSec;

        if (!targetClip.equals(bst.curClip)) {
            bst.poseBlender.captureSnapshot(HalfTulpaModel.ALL_BONES, bodyModel::getBone);
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
        }

        float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / BLEND_DURATION_SEC, 0.0F, 1.0F);

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("half_tulpa", bst.curClip);
        if (clip != null) {
            BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        if (bst.poseBlender.hasSnapshot()) {
            bst.poseBlender.blendFromSnapshot(HalfTulpaModel.ALL_BONES, bodyModel::getBone, rawBlend);
        }
        bst.poseBlender.recordRenderedPose(HalfTulpaModel.ALL_BONES, bodyModel::getBone);
        emissiveModel.copyPoseFrom(bodyModel);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyLight = LightTexture.pack(Math.max(11, LightTexture.block(packedLight)), Math.max(11, LightTexture.sky(packedLight)));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, bodyLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        VertexConsumer waterVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxScrollingWater(
                HydroTulpaRenderer.HYDRO_WATER_SHELL_TEX, clientSec * 0.18F, -clientSec * 0.48F));
        emissiveModel.renderToBuffer(poseStack, waterVc, bodyLight, OverlayTexture.NO_OVERLAY, 0.784F, 0.957F, 1.0F, 0.627F);
        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.4863F, 0.9216F, 1.0F, 0.8471F);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
