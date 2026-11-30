package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.HydroSkyLanceModel;
import com.velorise.teyvatbosses.entity.HydroSkyLanceEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Renderer for {@link HydroSkyLanceEntity} with sky-drop plunge, glowing AoE ring, and spinning hydro collar. */
public class HydroSkyLanceRenderer extends EntityRenderer<HydroSkyLanceEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_sky_lance.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_sky_lance_emissive.png");
    private final HydroSkyLanceModel<HydroSkyLanceEntity> model;

    public HydroSkyLanceRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HydroSkyLanceModel<>(ctx.bakeLayer(HydroSkyLanceModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(HydroSkyLanceEntity entity) { return TEX; }

    @Override
    public void render(HydroSkyLanceEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.getLanceAge() + partialTicks;
        // Draw glowing cyan AoE ground ring before detonation
        if (age < HydroSkyLanceEntity.DETONATE_TICK + 4.0F) {
            float prog = Mth.clamp(age / (float) HydroSkyLanceEntity.DETONATE_TICK, 0.0F, 1.0F);
            drawHydroRing(poseStack, buffer.getBuffer(RenderType.lightning()), 5.2F, prog);
        }
        if (age >= HydroSkyLanceEntity.DETONATE_TICK + 6.0F) {
            return;
        }

        // Plunge from sky during ticks 10..24
        float dropY = 0.0F;
        if (age < 10.0F) {
            dropY = 18.0F;
        } else if (age < HydroSkyLanceEntity.DROP_TICK) {
            float f = (age - 10.0F) / (HydroSkyLanceEntity.DROP_TICK - 10.0F);
            dropY = 18.0F * (1.0F - f * f);
        }

        model.ring_spin.yRot = age * 0.25F;
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        poseStack.pushPose();
        poseStack.translate(0.0D, dropY, 0.0D);
        poseStack.scale(-1.25F, -1.25F, 1.25F);
        poseStack.translate(0.0D, -1.501D, 0.0D);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xF0A0F6FF);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void drawHydroRing(PoseStack poseStack, VertexConsumer vc, float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.08D, 0.0D);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.1F, radius - 0.28F);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.01F, s0 * rIn).setColor(85, 225, 255, 220);
            vc.addVertex(mat, c1 * rIn, 0.01F, s1 * rIn).setColor(85, 225, 255, 220);
            vc.addVertex(mat, c1 * radius, 0.01F, s1 * radius).setColor(85, 225, 255, 220);
            vc.addVertex(mat, c0 * radius, 0.01F, s0 * radius).setColor(85, 225, 255, 220);

            vc.addVertex(mat, c0 * 0.1F, 0.015F, s0 * 0.1F).setColor(45, 185, 255, 70);
            vc.addVertex(mat, c1 * 0.1F, 0.015F, s1 * 0.1F).setColor(45, 185, 255, 70);
            vc.addVertex(mat, c1 * fillR, 0.015F, s1 * fillR).setColor(120, 238, 255, 105);
            vc.addVertex(mat, c0 * fillR, 0.015F, s0 * fillR).setColor(120, 238, 255, 105);
        }
        poseStack.popPose();
    }
}
