package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.FlamewindFeatherEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Renders {@link FlamewindFeatherEntity} as a Genshin-styled volcanic obsidian & Phlogiston Pyro
 * Feather Pillar with 3 radiating crimson-gold feather vanes, selective emissive glow, and
 * counter-rotating solar rune rings that react to remaining shield strength.
 */
public class FlamewindFeatherRenderer extends EntityRenderer<FlamewindFeatherEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar.png");
    public static final ResourceLocation EMISSIVE =
            TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar_emissive.png");

    public FlamewindFeatherRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.65F;
    }

    @Override
    public ResourceLocation getTextureLocation(FlamewindFeatherEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(FlamewindFeatherEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float t = (entity.tickCount + partialTicks) / 20.0F;
        float shield = entity.getShieldProgress();
        float pulse = 0.88F + 0.12F * Mth.sin(t * 7.5F);
        float bob = Mth.sin(t * 3.8F) * 0.08F;

        // 1. Textured 3D Obsidian-Phlogiston Obelisk + 3 Sweeping Pyro Feather Vanes
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.10F + bob, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 48.0F));
        renderPillarMesh(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, 255);
        renderPillarMesh(poseStack, buffer.getBuffer(RenderType.eyes(EMISSIVE)), LightTexture.FULL_BRIGHT, (int) (255 * pulse));
        poseStack.popPose();

        // 2. Ground Heat-Sigil Rune Ring + Counter-Rotating Floating Phlogiston Solar Halo
        VertexConsumer fx = buffer.getBuffer(RenderType.lightning());
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.06F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-t * 62.0F));
        drawRing(fx, poseStack.last().pose(), 0.78F, 1.04F, 255, 118, 28, (int) ((145 + 65 * shield) * pulse));
        drawRing(fx, poseStack.last().pose(), 0.42F, 0.56F, 255, 224, 96, (int) ((160 + 70 * shield) * pulse));
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.28F + bob * 1.4F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 115.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(14.0F * Mth.sin(t * 2.6F)));
        float haloR = 0.58F + 0.20F * shield;
        drawRing(fx, poseStack.last().pose(), haloR - 0.10F, haloR, 255, 188, 52, (int) (210 * pulse));
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderPillarMesh(PoseStack ps, VertexConsumer vc, int light, int tint) {
        PoseStack.Pose last = ps.last();
        Matrix4f mat = last.pose();
        Matrix3f nMat = last.normal();

        // 4-sided tapered obelisk shaft (UV left half: u = 0.0 .. 0.5)
        float rb = 0.34F;
        float rt = 0.14F;
        float y0 = 0.0F;
        float y1 = 2.45F;
        float[][] corners = {
                {-1.0F, -1.0F}, {1.0F, -1.0F}, {1.0F, 1.0F}, {-1.0F, 1.0F}
        };
        for (int i = 0; i < 4; i++) {
            float[] c0 = corners[i];
            float[] c1 = corners[(i + 1) & 3];
            float nx = (c0[0] + c1[0]) * 0.5F;
            float nz = (c0[1] + c1[1]) * 0.5F;
            putQuad(vc, mat, nMat,
                    c0[0] * rb, y0, c0[1] * rb, 0.0F, 1.0F,
                    c1[0] * rb, y0, c1[1] * rb, 0.5F, 1.0F,
                    c1[0] * rt, y1, c1[1] * rt, 0.5F, 0.0F,
                    c0[0] * rt, y1, c0[1] * rt, 0.0F, 0.0F,
                    tint, light, nx, 0.15F, nz);
        }

        // 3 sweeping Pyro feather vanes radiating at 120-degree intervals (UV right half: u = 0.5 .. 1.0)
        for (int k = 0; k < 3; k++) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(k * 120.0F));
            PoseStack.Pose vp = ps.last();
            Matrix4f vm = vp.pose();
            Matrix3f vn = vp.normal();
            putQuad(vc, vm, vn,
                    0.18F, 0.22F, 0.0F, 0.50F, 1.0F,
                    0.96F, 0.38F, 0.0F, 1.00F, 1.0F,
                    0.82F, 2.55F, 0.0F, 1.00F, 0.0F,
                    0.12F, 2.38F, 0.0F, 0.50F, 0.0F,
                    tint, light, 0.0F, 0.0F, 1.0F);
            ps.popPose();
        }
    }

    private static void putQuad(VertexConsumer vc, Matrix4f mat, Matrix3f nMat,
                                float x0, float y0, float z0, float u0, float v0,
                                float x1, float y1, float z1, float u1, float v1,
                                float x2, float y2, float z2, float u2, float v2,
                                float x3, float y3, float z3, float u3, float v3,
                                int tint, int light, float nx, float ny, float nz) {
        vc.vertex(mat, x0, y0, z0).color(tint, tint, tint, 255).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nMat, nx, ny, nz).endVertex();
        vc.vertex(mat, x1, y1, z1).color(tint, tint, tint, 255).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nMat, nx, ny, nz).endVertex();
        vc.vertex(mat, x2, y2, z2).color(tint, tint, tint, 255).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nMat, nx, ny, nz).endVertex();
        vc.vertex(mat, x3, y3, z3).color(tint, tint, tint, 255).uv(u3, v3).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nMat, nx, ny, nz).endVertex();
    }

    private static void drawRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut,
                                 int r, int g, int b, int a) {
        int segs = 20;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn, 0.0F, s0 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.0F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.0F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rIn, 0.0F, s0 * rIn).color(r, g, b, a).endVertex();
        }
    }
}
