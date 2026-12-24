package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.CryoIceSpikeEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders CryoIceSpikeEntity with:
 * 1) A rotating glowing cyan frost sigil ring on the ground during telegraph phase.
 * 2) A fullbright 3D multi-crystal glacial spire cluster (central tapered hex crystal + 4 angled side crystals)
 *    with inner glowing emissive core on eruption.
 */
public class CryoIceSpikeRenderer extends EntityRenderer<CryoIceSpikeEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_ice_spike.png");
    private static final ResourceLocation FROST_PATCH_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_frost_patch.png");
    private static final ResourceLocation SNOWFLAKE_GLINT_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_snowflake_glint.png");

    public CryoIceSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            CryoIceSpikeEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float age = entity.tickCount + partialTicks;
        int mode = entity.getMode();
        float sc = entity.getSpikeScale() * 0.68F;
        int eruptTick = (mode == CryoIceSpikeEntity.MODE_PILLAR) ? CryoIceSpikeEntity.PILLAR_TELEGRAPH_TICKS : 2;
        int maxTicks = (mode == CryoIceSpikeEntity.MODE_PILLAR) ? CryoIceSpikeEntity.PILLAR_LIFETIME_TICKS : CryoIceSpikeEntity.SLAM_LIFETIME_TICKS;

        poseStack.pushPose();

        // 1. Unified expanding RED damage telegraph circle (matches 1.85D * spikeScale eruption hitbox)
        if (mode == CryoIceSpikeEntity.MODE_PILLAR && age < eruptTick + 6.0F) {
            float progress = Mth.clamp(age / (float) eruptTick, 0.0F, 1.0F);
            float fade = age <= eruptTick ? 1.0F : Math.max(0.0F, 1.0F - (age - eruptTick) / 6.0F);
            float outerR = 1.85F * entity.getSpikeScale();
            GenshinVfxHelper.drawTelegraphCircle(poseStack, bufferSource, 0.0D, 0.02D, 0.0D, outerR, progress, fade);
        }

        // 2. 3D Crystalline Spire Cluster after eruption
        if (age >= eruptTick - 0.5F && age <= maxTicks) {
            float since = Math.max(0.0F, age - (eruptTick - 0.5F));
            float growT = Mth.clamp(since / 3.0F, 0.0F, 1.0F);
            // Springy easeOutBack pop-up
            float pop = 1.0F + 2.1F * (float) Math.pow(growT - 1.0F, 3.0D) + 1.1F * (float) Math.pow(growT - 1.0F, 2.0D);
            float shrink = age > maxTicks - 5.0F ? Math.max(0.0F, (maxTicks - age) / 5.0F) : 1.0F;
            float heightScale = sc * Mth.clamp(pop, 0.05F, 1.12F) * shrink;
            float widthScale = sc * (0.75F + 0.25F * growT) * shrink;

            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getSpinYaw()));

            // Textured translucent fullbright crystalline outer spikes
            VertexConsumer tvc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            float mainH = (mode == CryoIceSpikeEntity.MODE_PILLAR ? 3.55F : 2.35F) * heightScale;
            float mainR = (mode == CryoIceSpikeEntity.MODE_PILLAR ? 0.62F : 0.44F) * widthScale;

            // Central towering 6-sided spire
            renderCrystalSpire(poseStack, tvc, mainR, mainH, 6, 0xFFC2DCF4);

            // 4 surrounding angled smaller crystal shards
            float[] angles = { 18.0F, 108.0F, 202.0F, 294.0F };
            float[] tilts  = { 24.0F, 30.0F, 22.0F, 28.0F };
            float[] hMults = { 0.62F, 0.52F, 0.68F, 0.48F };
            for (int i = 0; i < 4; i++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(angles[i]));
                poseStack.translate(mainR * 0.65F, -0.05F, 0.0F);
                poseStack.mulPose(Axis.ZP.rotationDegrees(-tilts[i]));
                renderCrystalSpire(poseStack, tvc, mainR * 0.56F, mainH * hMults[i], 5, 0xFFA2C4E8);
                poseStack.popPose();
            }

            // Inner glowing emissive cyan-white frost core
            VertexConsumer lvc = bufferSource.getBuffer(RenderType.lightning());
            renderGlowCore(poseStack.last().pose(), lvc, mainR * 0.46F, mainH * 0.88F);
        }

        // 3. Post-explosion Genshin-style cracked-frost-web ground patch + rising glowing snowflakes (MODE_PILLAR)
        if (mode == CryoIceSpikeEntity.MODE_PILLAR && age > maxTicks && age < CryoIceSpikeEntity.PILLAR_PATCH_END_TICKS) {
            float fadeIn = Mth.clamp((age - maxTicks) / 5.0F, 0.0F, 1.0F);
            float fadeOut = Mth.clamp((CryoIceSpikeEntity.PILLAR_PATCH_END_TICKS - age) / 20.0F, 0.0F, 1.0F);
            float pFade = fadeIn * fadeOut;
            float pulse = 0.86F + 0.14F * Mth.sin(age * 0.18F);
            float patchR = 2.45F;

            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getSpinYaw()));
            Matrix4f pm = poseStack.last().pose();
            VertexConsumer baseVc = bufferSource.getBuffer(RenderType.entityTranslucent(FROST_PATCH_TEX));
            emitFrostQuad(baseVc, pm, patchR, 0.040F, 224, 246, 255, Mth.clamp((int) (210 * pFade), 0, 255));
            VertexConsumer emVc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(FROST_PATCH_TEX, false));
            emitFrostQuad(emVc, pm, patchR * 0.96F, 0.055F, 175, 236, 255, Mth.clamp((int) (165 * pFade * pulse), 0, 255));
            poseStack.popPose();

            // 6 drifting glowing snowflake crystal particles above the frozen patch
            VertexConsumer sfVc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(SNOWFLAKE_GLINT_TEX, false));
            var cam = this.entityRenderDispatcher.cameraOrientation();
            for (int i = 0; i < 6; i++) {
                float cycle = ((age * (0.022F + (i % 3) * 0.006F)) + i * 0.27F) % 1.0F;
                float ang = i * 1.0472F + entity.getSpinYaw() * Mth.DEG_TO_RAD + Mth.sin(age * 0.05F + i) * 0.18F;
                float rad = 0.45F + (i % 3) * 0.52F;
                double sy = 0.15D + cycle * 1.00D;
                float env = Mth.sin(cycle * Mth.PI);
                int al = Mth.clamp((int) (220 * env * pFade), 0, 255);
                if (al <= 4) continue;
                float sSz = 0.14F + (i % 3) * 0.05F;
                poseStack.pushPose();
                poseStack.translate(Math.cos(ang) * rad, sy, Math.sin(ang) * rad);
                poseStack.mulPose(cam);
                poseStack.mulPose(Axis.ZP.rotationDegrees(age * 2.5F + i * 55.0F));
                Matrix4f sm = poseStack.last().pose();
                emitFrostVert(sfVc, sm, -sSz, -sSz, 0.0F, 0.0F, 1.0F, 225, 250, 255, al);
                emitFrostVert(sfVc, sm,  sSz, -sSz, 0.0F, 1.0F, 1.0F, 225, 250, 255, al);
                emitFrostVert(sfVc, sm,  sSz,  sSz, 0.0F, 1.0F, 0.0F, 225, 250, 255, al);
                emitFrostVert(sfVc, sm, -sSz,  sSz, 0.0F, 0.0F, 0.0F, 225, 250, 255, al);
                poseStack.popPose();
            }
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static void renderCrystalSpire(PoseStack poseStack, VertexConsumer vc, float radius, float height, int sides, int argb) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m = pose.pose();
        float midY = height * 0.28F;
        float midR = radius * 1.12F;

        for (int i = 0; i < sides; i++) {
            double a0 = (Math.PI * 2.0D * i) / sides;
            double a1 = (Math.PI * 2.0D * (i + 1)) / sides;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float nx = (c0 + c1) * 0.5F;
            float nz = (s0 + s1) * 0.5F;
            float u0 = (float) i / sides;
            float u1 = (float) (i + 1) / sides;

            // Lower flared base facet
            addTexVert(vc, pose, m, c0 * radius, 0.0F, s0 * radius, u0, 1.0F, nx, 0.1F, nz, argb);
            addTexVert(vc, pose, m, c1 * radius, 0.0F, s1 * radius, u1, 1.0F, nx, 0.1F, nz, argb);
            addTexVert(vc, pose, m, c1 * midR, midY, s1 * midR, u1, 0.65F, nx, 0.1F, nz, argb);
            addTexVert(vc, pose, m, c0 * midR, midY, s0 * midR, u0, 0.65F, nx, 0.1F, nz, argb);

            // Upper tapered sharp tip facet (degenerate quad -> clean triangle)
            addTexVert(vc, pose, m, c0 * midR, midY, s0 * midR, u0, 0.65F, nx, 0.35F, nz, argb);
            addTexVert(vc, pose, m, c1 * midR, midY, s1 * midR, u1, 0.65F, nx, 0.35F, nz, argb);
            addTexVert(vc, pose, m, 0.0F, height, 0.0F, (u0 + u1) * 0.5F, 0.0F, nx, 0.5F, nz, argb);
            addTexVert(vc, pose, m, 0.0F, height, 0.0F, (u0 + u1) * 0.5F, 0.0F, nx, 0.5F, nz, argb);
        }
    }

    private static void addTexVert(VertexConsumer vc, PoseStack.Pose pose, Matrix4f m,
                                   float x, float y, float z, float u, float v,
                                   float nx, float ny, float nz, int argb) {
        vc.vertex(m, x, y, z)
                .color(argb)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), nx, ny, nz).endVertex();
    }

    private static void renderGlowCore(Matrix4f m, VertexConsumer vc, float r, float h) {
        float[][] ring = { {0, r}, {r, 0}, {0, -r}, {-r, 0} };
        for (int i = 0; i < 4; i++) {
            float[] a = ring[i];
            float[] b = ring[(i + 1) % 4];
            vc.vertex(m, a[0], 0.1F, a[1]).color(90, 215, 255, 130).endVertex();
            vc.vertex(m, b[0], 0.1F, b[1]).color(90, 215, 255, 130).endVertex();
            vc.vertex(m, 0.0F, h, 0.0F).color(235, 253, 255, 195).endVertex();
            vc.vertex(m, 0.0F, h, 0.0F).color(235, 253, 255, 195).endVertex();
        }
    }

    private static void drawGroundRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vc.vertex(mat, c0 * rIn, 0.07F, s0 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.07F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.07F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.07F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.07F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.07F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.07F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rIn, 0.07F, s0 * rIn).color(r, g, b, a).endVertex();
        }
    }

    private static void emitFrostVert(VertexConsumer vc, Matrix4f m, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        vc.vertex(m, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private static void emitFrostQuad(VertexConsumer vc, Matrix4f m, float r, float y, int red, int g, int b, int a) {
        if (a <= 2) return;
        emitFrostVert(vc, m, -r, y, -r, 0.0F, 0.0F, red, g, b, a);
        emitFrostVert(vc, m, -r, y,  r, 0.0F, 1.0F, red, g, b, a);
        emitFrostVert(vc, m,  r, y,  r, 1.0F, 1.0F, red, g, b, a);
        emitFrostVert(vc, m,  r, y, -r, 1.0F, 0.0F, red, g, b, a);
        emitFrostVert(vc, m,  r, y, -r, 1.0F, 0.0F, red, g, b, a);
        emitFrostVert(vc, m,  r, y,  r, 1.0F, 1.0F, red, g, b, a);
        emitFrostVert(vc, m, -r, y,  r, 0.0F, 1.0F, red, g, b, a);
        emitFrostVert(vc, m, -r, y, -r, 0.0F, 0.0F, red, g, b, a);
    }

    @Override
    public ResourceLocation getTextureLocation(CryoIceSpikeEntity entity) {
        return TEXTURE;
    }
}
