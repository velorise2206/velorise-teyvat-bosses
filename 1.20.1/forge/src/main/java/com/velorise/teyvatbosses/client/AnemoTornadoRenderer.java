package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.AnemoTornadoEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders a towering 3D swirling Hurricane Tornado funnel using 2-layer UV-scrolling
 * pixel-art wind meshes ({@code vfx_anemo_funnel.png}) and rotating ground gust rings ({@code vfx_ring_thin.png}).
 */
public class AnemoTornadoRenderer extends EntityRenderer<AnemoTornadoEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");

    public AnemoTornadoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(AnemoTornadoEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float t = entity.tickCount + partialTicks;
        float grow = Mth.clamp(t / 16.0F, 0.0F, 1.0F);
        Matrix4f m = poseStack.last().pose();

        VertexConsumer funnelVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_FUNNEL_TEX));
        // Outer swirling emerald-teal funnel scrolling upward
        drawFunnelLayer(funnelVc, m, 6.2F * grow, 0.58F * grow, 2.55F * grow, 16, 6,
                t * 0.085F, -t * 0.065F, t, 0.20F, 72, 240, 212, (int) (185 * grow));
        // Inner counter-scrolling bright mint-white vortex core
        drawFunnelLayer(funnelVc, m, 6.0F * grow, 0.36F * grow, 1.65F * grow, 14, 5,
                -t * 0.12F, -t * 0.095F, t, 0.14F, 215, 255, 248, (int) (195 * grow));

        // 2 rotating pixel ground dust rings anchoring the funnel base
        VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        GenshinVfxHelper.drawTexturedFlatRing(ringVc, m, 0.10F, 2.15F * grow, t * 0.14F, 115, 252, 224, (int) (185 * grow));
        GenshinVfxHelper.drawTexturedFlatRing(ringVc, m, 0.22F, 1.45F * grow, -t * 0.20F, 220, 255, 248, (int) (170 * grow));

        super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static void drawFunnelLayer(VertexConsumer vc, Matrix4f mat, float maxH, float rBase, float rTop,
                                        int radSegs, int hSegs, float uScroll, float vScroll, float t, float wobbleAmp,
                                        int r, int g, int b, int maxAlpha) {
        if (maxAlpha <= 4 || maxH <= 0.1F) return;
        for (int yi = 0; yi < hSegs; yi++) {
            float f0 = (float) yi / hSegs;
            float f1 = (float) (yi + 1) / hSegs;
            float y0 = f0 * maxH;
            float y1 = f1 * maxH;
            float rad0 = Mth.lerp(f0 * f0, rBase, rTop);
            float rad1 = Mth.lerp(f1 * f1, rBase, rTop);
            float wx0 = Mth.sin(t * 0.24F + f0 * 4.5F) * wobbleAmp * f0;
            float wz0 = Mth.cos(t * 0.21F + f0 * 4.5F) * wobbleAmp * f0;
            float wx1 = Mth.sin(t * 0.24F + f1 * 4.5F) * wobbleAmp * f1;
            float wz1 = Mth.cos(t * 0.21F + f1 * 4.5F) * wobbleAmp * f1;
            int a0 = Mth.clamp((int) (maxAlpha * (1.0F - f0 * 0.42F)), 0, 255);
            int a1 = Mth.clamp((int) (maxAlpha * (1.0F - f1 * 0.42F)), 0, 255);
            float v0 = f0 * 1.5F + vScroll;
            float v1 = f1 * 1.5F + vScroll;
            for (int si = 0; si < radSegs; si++) {
                float u0 = (float) si / radSegs * 2.0F + uScroll;
                float u1 = (float) (si + 1) / radSegs * 2.0F + uScroll;
                float ang0 = (float) (Math.PI * 2.0D * si / radSegs);
                float ang1 = (float) (Math.PI * 2.0D * (si + 1) / radSegs);
                float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
                float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);
                GenshinVfxHelper.vfxVertex(vc, mat, wx0 + c0 * rad0, y0, wz0 + s0 * rad0, u0, v0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, wx0 + c1 * rad0, y0, wz0 + s1 * rad0, u1, v0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, wx1 + c1 * rad1, y1, wz1 + s1 * rad1, u1, v1, r, g, b, a1);
                GenshinVfxHelper.vfxVertex(vc, mat, wx1 + c0 * rad1, y1, wz1 + s0 * rad1, u0, v1, r, g, b, a1);
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AnemoTornadoEntity entity) {
        return TEX;
    }
}
