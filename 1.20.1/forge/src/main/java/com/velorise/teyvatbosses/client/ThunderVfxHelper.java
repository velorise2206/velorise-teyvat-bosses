package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Genshin-authentic Electro VFX primitives for Thunder Manifestation and its 4 summons:
 * lavender-purple telegraphs, dual-layer 3D crescent slashes, procedural jagged lightning bolts,
 * expanding shockwave spheres, Dive Bomb plasma cones, Death Collapse ribbons, and the Lock-On Mark.
 */
public final class ThunderVfxHelper {
    private ThunderVfxHelper() {}

    /** Genshin lavender-purple expanding Electro warning circle (00:20, 01:06, 01:26). */
    public static void drawElectroTelegraphCircle(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float radius, float progress, float alphaScale
    ) {
        float aScale = Mth.clamp(alphaScale, 0.0F, 1.0F);
        if (aScale <= 0.02F || radius <= 0.08F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.08D, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = radius >= 7.0F ? 44 : 36;
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float rimW = Mth.clamp(radius * 0.052F, 0.16F, 0.34F);
        float leadW = Mth.clamp(radius * 0.042F, 0.12F, 0.26F);
        float rIn = Math.max(0.08F, radius - rimW);
        float fillR = Math.max(0.14F, radius * p);
        float leadIn = Math.max(0.08F, fillR - leadW);
        boolean flash = p >= 0.88F;

        int rimR = flash ? 255 : 235, rimG = flash ? 225 : 175, rimB = 255;
        int rimA = (int) ((flash ? 250 : 228) * aScale);
        int baseA = (int) (46 * aScale);
        int fillA = (int) ((flash ? 132 : 90) * aScale);
        int leadR = 255, leadG = flash ? 240 : 205, leadB = 255;
        int leadA = (int) ((flash ? 248 : 220) * aScale);

        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            emitRingQuadDS(vc, mat, c0, s0, c1, s1, rIn, radius, 0.010F, rimR, rimG, rimB, rimA);
            emitRingQuadDS(vc, mat, c0, s0, c1, s1, 0.08F, rIn, 0.000F, 138, 62, 232, baseA);
            emitRingQuadDS(vc, mat, c0, s0, c1, s1, 0.08F, fillR, 0.018F, 188, 102, 255, fillA);
            emitRingQuadDS(vc, mat, c0, s0, c1, s1, leadIn, fillR, 0.026F, leadR, leadG, leadB, leadA);
        }
        poseStack.popPose();
    }

    /** Genshin lavender-purple expanding rectangular Dive Bomb runway (01:15, 01:19). */
    public static void drawElectroTelegraphLane(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float yawDeg, float halfWidth, float length, float progress
    ) {
        if (halfWidth <= 0.05F || length <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.08D, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        Matrix4f mat = poseStack.last().pose();
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float curL = Math.max(0.35F, length * p);
        float border = 0.24F;
        boolean flash = p >= 0.88F;
        int rimR = flash ? 255 : 235, rimG = flash ? 225 : 175, rimB = 255, rimA = flash ? 250 : 228;
        int fillA = flash ? 132 : 90;
        int leadG = flash ? 240 : 205, leadA = flash ? 248 : 220;

        emitQuadDS(vc, mat, -halfWidth, 0.0F, halfWidth, 0.0F, halfWidth, -length, -halfWidth, -length, 0.000F, 138, 62, 232, 48);
        emitQuadDS(vc, mat, -halfWidth + border, 0.0F, halfWidth - border, 0.0F, halfWidth - border, -curL, -halfWidth + border, -curL, 0.018F, 188, 102, 255, fillA);
        float leadBack = Math.max(0.0F, curL - 0.32F);
        emitQuadDS(vc, mat, -halfWidth + border, -leadBack, halfWidth - border, -leadBack, halfWidth - border, -curL, -halfWidth + border, -curL, 0.026F, 255, leadG, 255, leadA);
        emitQuadDS(vc, mat, -halfWidth, 0.0F, -halfWidth + border, 0.0F, -halfWidth + border, -length, -halfWidth, -length, 0.012F, rimR, rimG, rimB, rimA);
        emitQuadDS(vc, mat, halfWidth - border, 0.0F, halfWidth, 0.0F, halfWidth, -length, halfWidth - border, -length, 0.012F, rimR, rimG, rimB, rimA);
        emitQuadDS(vc, mat, -halfWidth, 0.0F, halfWidth, 0.0F, halfWidth, -border, -halfWidth, -border, 0.012F, rimR, rimG, rimB, rimA);
        emitQuadDS(vc, mat, -halfWidth, -length + border, halfWidth, -length + border, halfWidth, -length, -halfWidth, -length, 0.012F, rimR, rimG, rimB, rimA);
        poseStack.popPose();
    }

    /** Genshin lavender-purple expanding Electro warning cone matching {@link #drawElectroTelegraphCircle}. */
    public static void drawElectroTelegraphCone(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float yawDeg, float radius, float halfAngleDeg, float progress
    ) {
        if (radius <= 0.08F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.08D, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float halfRad = halfAngleDeg * Mth.DEG_TO_RAD;
        float rimW = Mth.clamp(radius * 0.052F, 0.18F, 0.34F);
        float leadW = Mth.clamp(radius * 0.042F, 0.14F, 0.26F);
        float rIn = Math.max(0.08F, radius - rimW);
        float fillR = Math.max(0.25F, radius * p);
        float leadIn = Math.max(0.08F, fillR - leadW);
        boolean flash = p >= 0.88F;
        int rimR = flash ? 255 : 235, rimG = flash ? 225 : 175, rimB = 255, rimA = flash ? 250 : 228;
        int fillA = flash ? 132 : 90;
        int leadG = flash ? 240 : 205, leadA = flash ? 248 : 220;

        for (int i = 0; i < segs; i++) {
            float a0 = Mth.lerp(i / (float) segs, -halfRad, halfRad);
            float a1 = Mth.lerp((i + 1) / (float) segs, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            emitRingQuadDS(vc, mat, x0, z0, x1, z1, rIn, radius, 0.010F, rimR, rimG, rimB, rimA);
            emitRingQuadDS(vc, mat, x0, z0, x1, z1, 0.08F, rIn, 0.000F, 138, 62, 232, 46);
            emitRingQuadDS(vc, mat, x0, z0, x1, z1, 0.08F, fillR, 0.018F, 188, 102, 255, fillA);
            emitRingQuadDS(vc, mat, x0, z0, x1, z1, leadIn, fillR, 0.026F, 255, leadG, 255, leadA);
        }
        for (float sgn : new float[]{-1.0F, 1.0F}) {
            float ang = sgn * halfRad;
            float dx = Mth.sin(ang), dz = -Mth.cos(ang);
            float nx = -dz * 0.14F, nz = dx * 0.14F;
            emitQuadDS(vc, mat,
                    -nx, -nz, nx, nz,
                    dx * radius + nx, dz * radius + nz, dx * radius - nx, dz * radius - nz,
                    0.020F, rimR, rimG, rimB, rimA);
        }
        poseStack.popPose();
    }

    /** Multi-layer 3D curved Electro crescent slash ribbon (dark-violet backing + erosion body + lavender mid + white-magenta razor core). */
    public static void drawDualLayerElectroSlash(
            PoseStack poseStack, MultiBufferSource buffer,
            float progress, float centerYawDeg, double yOffset,
            float radius, float width, float arcDeg, float tiltDeg, float pitchDeg
    ) {
        if (progress <= 0.0F || progress >= 1.0F) return;
        float env = GenshinVfxHelper.slashEnvelope(progress);
        int backA = Mth.clamp((int) (env * 175.0F), 0, 255);
        int bodyA = Mth.clamp((int) (env * 245.0F), 0, 255);
        int midA  = Mth.clamp((int) (env * 235.0F), 0, 255);
        int coreA = Mth.clamp((int) (env * 255.0F), 0, 255);
        VertexConsumer erosionVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, erosionVc, progress, centerYawDeg, yOffset - 0.03D,
                radius * 0.99F, width * 1.14F, arcDeg * 1.03F, tiltDeg, pitchDeg,
                4, 2, progress * 0.50F, 78, 22, 165, backA);
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, erosionVc, progress, centerYawDeg, yOffset,
                radius, width, arcDeg, tiltDeg, pitchDeg,
                4, 2, progress * 0.55F, 155, 68, 255, bodyA);
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, erosionVc, progress, centerYawDeg, yOffset + 0.05D,
                radius * 1.01F, width * 0.68F, arcDeg * 0.96F, tiltDeg, pitchDeg,
                4, 2, progress * 0.65F, 225, 160, 255, midA);
        VertexConsumer ribbonVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_RIBBON_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, ribbonVc, progress, centerYawDeg, yOffset + 0.09D,
                radius * 1.03F, width * 0.40F, arcDeg * 0.90F, tiltDeg, pitchDeg,
                1, 1, progress * 0.70F, 255, 238, 255, coreA);
    }

    /** Flaring dual-layer textured Electro ground shockwave skirt (outer violet wall + inner white-lavender crown). */
    public static void drawElectroShockwaveSkirt(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float radius, float height, float progress, float alphaScale
    ) {
        float fade = (1.0F - Mth.clamp(progress, 0.0F, 1.0F)) * Mth.clamp(alphaScale, 0.0F, 1.0F);
        int aOuter = Mth.clamp((int) (225.0F * fade), 0, 255);
        if (aOuter <= 4) return;
        float h = height * (0.45F + 0.55F * (1.0F - progress * 0.65F));
        VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y, z,
                radius * 0.74F, radius, h,
                6.0F, progress * 0.55F,
                165, 65, 255, aOuter, (int) (aOuter * 0.30F));
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y + 0.04D, z,
                radius * 0.58F, radius * 0.84F, h * 0.58F,
                4.0F, -progress * 0.45F,
                252, 224, 255, Mth.clamp((int) (aOuter * 0.88F), 0, 255), 0);
    }

    /** Camera-aligned expanding circular Electro sonic shockwave ring (matching Lock-On Roar burst). */
    public static void drawElectroSonicRing(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float radius, float thickness, float alphaScale
    ) {
        int a = Mth.clamp((int) (235.0F * Mth.clamp(alphaScale, 0.0F, 1.0F)), 0, 255);
        if (a <= 4 || radius <= 0.1F) return;
        VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        Matrix4f mat = poseStack.last().pose();
        GenshinVfxHelper.vfxVertex(ringVc, mat, -radius, -radius, 0.0F, 0.0F, 1.0F, 185, 86, 255, a);
        GenshinVfxHelper.vfxVertex(ringVc, mat,  radius, -radius, 0.0F, 1.0F, 1.0F, 185, 86, 255, a);
        GenshinVfxHelper.vfxVertex(ringVc, mat,  radius,  radius, 0.0F, 1.0F, 0.0F, 255, 224, 255, a);
        GenshinVfxHelper.vfxVertex(ringVc, mat, -radius,  radius, 0.0F, 0.0F, 0.0F, 255, 224, 255, a);
        VertexConsumer thinVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        float rCore = radius * 0.92F;
        GenshinVfxHelper.vfxVertex(thinVc, mat, -rCore, -rCore, 0.02F, 0.0F, 1.0F, 255, 238, 255, a);
        GenshinVfxHelper.vfxVertex(thinVc, mat,  rCore, -rCore, 0.02F, 1.0F, 1.0F, 255, 238, 255, a);
        GenshinVfxHelper.vfxVertex(thinVc, mat,  rCore,  rCore, 0.02F, 1.0F, 0.0F, 255, 238, 255, a);
        GenshinVfxHelper.vfxVertex(thinVc, mat, -rCore,  rCore, 0.02F, 0.0F, 0.0F, 255, 238, 255, a);
        poseStack.popPose();
    }

    /** Procedural 3D jagged lightning bolt between two local-space points (purple outer glow + blazing white core). */
    public static void drawJaggedLightningBolt(
            PoseStack poseStack, MultiBufferSource buffer,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float coreWidth, float jitter, int segments, int seed, float alphaScale
    ) {
        int segs = Math.max(3, segments);
        float aScale = Mth.clamp(alphaScale, 0.0F, 1.0F);
        if (aScale <= 0.03F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        Matrix4f mat = poseStack.last().pose();

        float[] px = new float[segs + 1];
        float[] py = new float[segs + 1];
        float[] pz = new float[segs + 1];
        for (int i = 0; i <= segs; i++) {
            float t = (float) i / segs;
            float env = Mth.sin(t * (float) Math.PI);
            float h1 = hashFloat(seed * 31 + i * 17);
            float h2 = hashFloat(seed * 47 + i * 29 + 7);
            float h3 = hashFloat(seed * 59 + i * 43 + 13);
            px[i] = Mth.lerp(t, x0, x1) + h1 * jitter * env;
            py[i] = Mth.lerp(t, y0, y1) + h2 * jitter * env;
            pz[i] = Mth.lerp(t, z0, z1) + h3 * jitter * env;
        }
        int outerA = Mth.clamp((int) (185 * aScale), 0, 255);
        int coreA  = Mth.clamp((int) (250 * aScale), 0, 255);
        for (int i = 0; i < segs; i++) {
            emitRibbonSegment(vc, mat, px[i], py[i], pz[i], px[i + 1], py[i + 1], pz[i + 1], coreWidth * 2.5F, 175, 78, 255, outerA);
            emitRibbonSegment(vc, mat, px[i], py[i], pz[i], px[i + 1], py[i + 1], pz[i + 1], coreWidth * 1.2F, 252, 232, 255, coreA);
        }
    }

    /** Expanding translucent Electro shockwave sphere (00:15 Probe Activate, 00:34 Lock-On Roar). */
    public static void drawElectroSphereShockwave(
            PoseStack poseStack, MultiBufferSource buffer,
            double oy, float radius, float alphaScale
    ) {
        int a = Mth.clamp((int) (195 * Mth.clamp(alphaScale, 0.0F, 1.0F)), 0, 255);
        if (a <= 6 || radius <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ENERGY_DOME_TEX));
        poseStack.pushPose();
        poseStack.translate(0.0D, oy, 0.0D);
        Matrix4f mat = poseStack.last().pose();
        int rings = 8, segs = 20;
        for (int ri = 0; ri < rings; ri++) {
            float phi0 = (float) (-Math.PI * 0.5D + Math.PI * ri / rings);
            float phi1 = (float) (-Math.PI * 0.5D + Math.PI * (ri + 1) / rings);
            float y0 = Mth.sin(phi0) * radius, rr0 = Mth.cos(phi0) * radius;
            float y1 = Mth.sin(phi1) * radius, rr1 = Mth.cos(phi1) * radius;
            float v0 = (float) ri / rings * 2.0F;
            float v1 = (float) (ri + 1) / rings * 2.0F;
            for (int si = 0; si < segs; si++) {
                float th0 = (float) (Math.PI * 2.0D * si / segs);
                float th1 = (float) (Math.PI * 2.0D * (si + 1) / segs);
                float u0 = (float) si / segs * 3.0F;
                float u1 = (float) (si + 1) / segs * 3.0F;
                float c0 = Mth.cos(th0), s0 = Mth.sin(th0), c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * rr0, y0, s0 * rr0, u0, v0, 168, 72, 255, a);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * rr0, y0, s1 * rr0, u1, v0, 168, 72, 255, a);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * rr1, y1, s1 * rr1, u1, v1, 238, 178, 255, a);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * rr1, y1, s0 * rr1, u0, v1, 238, 178, 255, a);
            }
        }
        poseStack.popPose();
    }

    /** Rotating plasma drill/cone wrapping the boss during Dive Bomb dash passes (01:16, 01:20). */
    public static void drawDiveBombCone(
            PoseStack poseStack, MultiBufferSource buffer,
            float bodyYaw, float timeSec, float alphaScale
    ) {
        int a = Mth.clamp((int) (215 * Mth.clamp(alphaScale, 0.0F, 1.0F)), 0, 255);
        if (a <= 6) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        poseStack.pushPose();
        poseStack.translate(0.0D, 3.0D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(timeSec * 420.0F));
        Matrix4f mat = poseStack.last().pose();
        int segs = 16;
        float tipZ = -5.4F, backZ = 2.6F, backR = 3.2F;
        float v0 = -timeSec * 3.0F;
        float v1 = v0 + 2.0F;
        for (int i = 0; i < segs; i++) {
            float u0 = (float) i / segs * 2.0F;
            float u1 = (float) (i + 1) / segs * 2.0F;
            float th0 = (float) (Math.PI * 2.0D * i / segs);
            float th1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(th0) * backR, s0 = Mth.sin(th0) * backR;
            float c1 = Mth.cos(th1) * backR, s1 = Mth.sin(th1) * backR;
            GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, 0.0F, tipZ, u0, v0, 255, 232, 255, a);
            GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, 0.0F, tipZ, u1, v0, 255, 232, 255, a);
            GenshinVfxHelper.vfxVertex(vc, mat, c1, s1, backZ, u1, v1, 152, 58, 255, a / 3);
            GenshinVfxHelper.vfxVertex(vc, mat, c0, s0, backZ, u0, v1, 152, 58, 255, a / 3);
        }
        poseStack.popPose();
    }

    /** 3 spiraling dark-violet/magenta implosion ribbons tightening around boss during Death Collapse (01:32-01:35). */
    public static void drawDeathRibbons(
            PoseStack poseStack, MultiBufferSource buffer, float progress, float timeSec
    ) {
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        int a = Mth.clamp((int) (Mth.sin(p * (float) Math.PI) * 245.0F), 0, 255);
        if (a <= 6) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        Matrix4f mat = poseStack.last().pose();
        float radius = Mth.lerp(p, 4.6F, 0.55F);
        int segs = 28;
        for (int band = 0; band < 3; band++) {
            float baseAng = band * 2.094F + timeSec * 5.2F;
            float baseY = 1.6F + band * 1.4F;
            for (int i = 0; i < segs; i++) {
                float f0 = (float) i / segs, f1 = (float) (i + 1) / segs;
                float a0 = baseAng + f0 * 5.2F, a1 = baseAng + f1 * 5.2F;
                float y0 = baseY + (f0 - 0.5F) * 2.4F, y1 = baseY + (f1 - 0.5F) * 2.4F;
                float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
                float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;
                float halfH = 0.34F * Mth.sin(f0 * (float) Math.PI);
                GenshinVfxHelper.vfxVertex(vc, mat, x0, y0 - halfH, z0, f0, 0.0F, 140, 42, 235, a);
                GenshinVfxHelper.vfxVertex(vc, mat, x1, y1 - halfH, z1, f1, 0.0F, 140, 42, 235, a);
                GenshinVfxHelper.vfxVertex(vc, mat, x1, y1 + halfH, z1, f1, 1.0F, 255, 185, 255, a);
                GenshinVfxHelper.vfxVertex(vc, mat, x0, y0 + halfH, z0, f0, 1.0F, 255, 185, 255, a);
            }
        }
    }

    /** Iconic Genshin Electro Lock-On Mark floating behind the locked-on player's back (00:31-01:36). */
    public static void drawLockOnMark(
            PoseStack poseStack, MultiBufferSource buffer,
            double dx, double dy, double dz, float targetYawDeg, float timeSec
    ) {
        poseStack.pushPose();
        poseStack.translate(dx, dy, dz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - targetYawDeg));
        poseStack.translate(0.0D, 0.0D, 0.42D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(timeSec * 42.0F));
        Matrix4f mat = poseStack.last().pose();
        float pulse = 0.85F + 0.15F * Mth.sin(timeSec * 6.0F);
        int rimA = Mth.clamp((int) (235 * pulse), 0, 255);
        float s = 0.92F;
        VertexConsumer runeVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RUNE_RING_TEX));
        GenshinVfxHelper.vfxVertex(runeVc, mat, -s, -s, 0.0F, 0.0F, 1.0F, 210, 118, 255, rimA);
        GenshinVfxHelper.vfxVertex(runeVc, mat,  s, -s, 0.0F, 1.0F, 1.0F, 210, 118, 255, rimA);
        GenshinVfxHelper.vfxVertex(runeVc, mat,  s,  s, 0.0F, 1.0F, 0.0F, 255, 228, 255, rimA);
        GenshinVfxHelper.vfxVertex(runeVc, mat, -s,  s, 0.0F, 0.0F, 0.0F, 255, 228, 255, rimA);
        float sIn = 0.56F;
        VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        GenshinVfxHelper.vfxVertex(ringVc, mat, -sIn, -sIn, 0.015F, 0.0F, 1.0F, 255, 240, 255, rimA);
        GenshinVfxHelper.vfxVertex(ringVc, mat,  sIn, -sIn, 0.015F, 1.0F, 1.0F, 255, 240, 255, rimA);
        GenshinVfxHelper.vfxVertex(ringVc, mat,  sIn,  sIn, 0.015F, 1.0F, 0.0F, 255, 240, 255, rimA);
        GenshinVfxHelper.vfxVertex(ringVc, mat, -sIn,  sIn, 0.015F, 0.0F, 0.0F, 255, 240, 255, rimA);
        poseStack.popPose();
    }

    private static float hashFloat(int n) {
        n = (n << 13) ^ n;
        return 1.0F - ((n * (n * n * 15731 + 789221) + 1376312589) & 0x7fffffff) / 1073741824.0F;
    }

    private static void emitRibbonSegment(VertexConsumer vc, Matrix4f mat,
                                          float x0, float y0, float z0, float x1, float y1, float z1,
                                          float hw, int r, int g, int b, int a) {
        // Crossed orthogonal UV-mapped ribbons so bolt is readable from every camera angle
        GenshinVfxHelper.vfxVertex(vc, mat, x0 - hw, y0, z0, 0.0F, 0.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x0 + hw, y0, z0, 0.0F, 1.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x1 + hw, y1, z1, 1.0F, 1.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x1 - hw, y1, z1, 1.0F, 0.0F, r, g, b, a);

        GenshinVfxHelper.vfxVertex(vc, mat, x0, y0, z0 - hw, 0.0F, 0.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x0, y0, z0 + hw, 0.0F, 1.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x1, y1, z1 + hw, 1.0F, 1.0F, r, g, b, a);
        GenshinVfxHelper.vfxVertex(vc, mat, x1, y1, z1 - hw, 1.0F, 0.0F, r, g, b, a);
    }

    private static void emitRingQuadDS(VertexConsumer vc, Matrix4f mat,
                                       float c0, float s0, float c1, float s1,
                                       float rIn, float rOut, float y, int r, int g, int b, int a) {
        emitQuadDS(vc, mat, c0 * rIn, s0 * rIn, c1 * rIn, s1 * rIn, c1 * rOut, s1 * rOut, c0 * rOut, s0 * rOut, y, r, g, b, a);
    }

    private static void emitQuadDS(VertexConsumer vc, Matrix4f mat,
                                   float x0, float z0, float x1, float z1,
                                   float x2, float z2, float x3, float z3,
                                   float y, int r, int g, int b, int a) {
        vc.vertex(mat, x0, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x2, y, z2).color(r, g, b, a).endVertex();
        vc.vertex(mat, x3, y, z3).color(r, g, b, a).endVertex();

        vc.vertex(mat, x3, y, z3).color(r, g, b, a).endVertex();
        vc.vertex(mat, x2, y, z2).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0, y, z0).color(r, g, b, a).endVertex();
    }
}
