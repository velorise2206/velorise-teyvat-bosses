package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.entity.ThunderCageEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Renders 4 rotating Electro cage pillars using {@link ThunderCagePillarModel}. */
public class ThunderCageRenderer extends EntityRenderer<ThunderCageEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_emissive.png");
    private final ThunderCagePillarModel<ThunderCageEntity> model;

    public ThunderCageRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderCagePillarModel<>(ctx.bakeLayer(ThunderCagePillarModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderCageEntity e) { return TEX; }

    @Override
    public void render(ThunderCageEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        for (int i = 0; i < 4; i++) {
            double ang = Math.toRadians(i * 90.0F + age * 4.0F);
            poseStack.pushPose();
            poseStack.translate(Math.cos(ang) * 2.3D, 0.0D, Math.sin(ang) * 2.3D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-i * 90.0F - age * 4.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
