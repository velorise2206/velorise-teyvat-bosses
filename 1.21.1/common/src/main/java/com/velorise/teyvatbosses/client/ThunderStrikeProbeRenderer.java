package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderStrikeProbeModel;
import com.velorise.teyvatbosses.entity.ThunderStrikeProbeEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ThunderStrikeProbeRenderer extends EntityRenderer<ThunderStrikeProbeEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_strike_probe.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_strike_probe_emissive.png");
    private final ThunderStrikeProbeModel<ThunderStrikeProbeEntity> model;

    public ThunderStrikeProbeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderStrikeProbeModel<>(ctx.bakeLayer(ThunderStrikeProbeModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderStrikeProbeEntity e) { return TEX; }

    @Override
    public void render(ThunderStrikeProbeEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.5F));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEX)), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
