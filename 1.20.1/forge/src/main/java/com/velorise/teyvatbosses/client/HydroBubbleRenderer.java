package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.HydroBubbleModel;
import com.velorise.teyvatbosses.entity.HydroBubbleProjectileEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Renderer for {@link HydroBubbleProjectileEntity} with pulsing core and orbiting water rings. */
public class HydroBubbleRenderer extends EntityRenderer<HydroBubbleProjectileEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_bubble.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_bubble_emissive.png");
    private final HydroBubbleModel<HydroBubbleProjectileEntity> model;

    public HydroBubbleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HydroBubbleModel<>(ctx.bakeLayer(HydroBubbleModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(HydroBubbleProjectileEntity entity) { return TEX; }

    @Override
    public void render(HydroBubbleProjectileEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float t = entity.tickCount + partialTicks;
        float wobble = 0.25F * (1.0F + 0.08F * Mth.sin(t * 0.45F));
        model.core.yRot = t * 0.22F;
        model.core.xRot = t * 0.16F;
        model.ring_a.yRot = -t * 0.28F;
        model.ring_a.zRot = t * 0.14F;

        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.18D, 0.0D);
        poseStack.scale(-wobble, -wobble, wobble);
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTranslucentNoDepth(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.8627F);
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.5961F, 0.9569F, 1.0F, 0.8471F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
