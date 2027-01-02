package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Shared Genshin-Impact-style textured 3D VFX utility for Velorise: Teyvat Bosses (Minecraft 1.21.1).
 * Uses pure-white RGB + soft-alpha / flipbook textures under {@link RenderType#entityTranslucentEmissive(ResourceLocation, boolean)}
 * with double-sided UV-mapped meshes, CPU UV scrolling/flipbook erosion, and exponential easing.
 */
public final class GenshinVfxHelper {
    public static final ResourceLocation SLASH_RIBBON_TEX =
            TeyvatBossesConstants.id("textures/vfx/slash_ribbon.png");
    public static final ResourceLocation SLASH_EROSION_TEX =
            TeyvatBossesConstants.id("textures/vfx/slash_erosion_4x2.png");
    public static final ResourceLocation SHOCKWAVE_SKIRT_TEX =
            TeyvatBossesConstants.id("textures/vfx/shockwave_skirt.png");
    public static final ResourceLocation BEAM_FLOW_TEX =
            TeyvatBossesConstants.id("textures/vfx/beam_flow.png");
    public static final ResourceLocation FLARE_STAR_TEX =
            TeyvatBossesConstants.id("textures/vfx/flare_star.png");
    public static final ResourceLocation ANEMO_FUNNEL_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_anemo_funnel.png");
    public static final ResourceLocation ANEMO_ORB_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_anemo_orb.png");
    public static final ResourceLocation ANEMO_STREAM_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_anemo_stream.png");
    public static final ResourceLocation PLASMA_TRAIL_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_plasma_trail.png");
    public static final ResourceLocation FIREBALL_ORB_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_fireball_orb.png");
    public static final ResourceLocation ENERGY_DOME_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_energy_dome.png");
    public static final ResourceLocation RING_THIN_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_ring_thin.png");
    public static final ResourceLocation RUNE_RING_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_rune_ring.png");
    public static final ResourceLocation SHOCKWAVE_RING_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_shockwave_ring.png");
    public static final ResourceLocation SLASH_ARC_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png");
    public static final ResourceLocation LIGHTNING_SHEET_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_lightning_sheet.png");
    public static final ResourceLocation IMPACT_FLASH_TEX =
            TeyvatBossesConstants.id("textures/vfx/vfx_impact_flash.png");

    private GenshinVfxHelper() {}

    public static float easeOutExpo(float x) {
        float c = Mth.clamp(x, 0.0F, 1.0F);
        return c >= 1.0F ? 1.0F : 1.0F - (float) Math.pow(2.0D, -10.0D * c);
    }

    public static float easeOutCubic(float x) {
        float inv = 1.0F - Mth.clamp(x, 0.0F, 1.0F);
        return 1.0F - inv * inv * inv;
    }

    /** Fast snap-in during first 18%, smooth cubic erosion fade through 100%. */
    public static float slashEnvelope(float p) {
        if (p <= 0.0F || p >= 1.0F) return 0.0F;
        if (p < 0.18F) return Mth.clamp(p / 0.18F, 0.0F, 1.0F);
        return 1.0F - easeOutCubic((p - 0.18F) / 0.82F);
    }

    public static void vfxVertex(
            VertexConsumer vc, Matrix4f mat,
            float x, float y, float z,
            float u, float v,
            int r, int g, int b, int a
    ) {
        vc.vertex(mat, x, y, z)
                .color(r, g, b, Mth.clamp(a, 0, 255))
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    /**
     * Pattern A: Double-sided 3D tilted crescent slash arc with 4x2 Alpha Erosion Flipbook
     * (or single ribbon when cols=1, rows=1), tapered ends, and conical 3D lift.
     */
    public static void drawTexturedTiltedSlashArc(
            PoseStack poseStack, VertexConsumer vc,
            float progress, float centerYawDeg, double yOffset,
            float radius, float width, float arcDeg, float tiltDeg, float pitchDeg,
            int cols, int rows, float uScroll,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || progress <= 0.0F || progress >= 1.0F) return;

        int totalFrames = Math.max(1, cols * rows);
        int frame = Math.min(totalFrames - 1, (int) (progress * totalFrames));
        float cellW = 1.0F / cols;
        float cellH = 1.0F / rows;
        float uMin = (frame % cols) * cellW;
        float vMin = (frame / cols) * cellH;
        float vMax = vMin + cellH;

        // Snap arc open fast with easeOutExpo during first 25%, then hold full arc during erosion trail
        float arcOpen = 0.35F + 0.65F * easeOutExpo(Math.min(1.0F, progress * 3.2F));
        float activeArc = arcDeg * arcOpen;

        poseStack.pushPose();
        poseStack.translate(0.0D, yOffset, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - centerYawDeg));
        if (Math.abs(tiltDeg) > 0.1F) poseStack.mulPose(Axis.ZP.rotationDegrees(tiltDeg));
        if (Math.abs(pitchDeg) > 0.1F) poseStack.mulPose(Axis.XP.rotationDegrees(pitchDeg));

        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float halfRad = (activeArc * 0.5F) * Mth.DEG_TO_RAD;

        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = -halfRad + f0 * (halfRad * 2.0F);
            float a1 = -halfRad + f1 * (halfRad * 2.0F);

            float s0 = Mth.sin(a0), c0 = -Mth.cos(a0);
            float s1 = Mth.sin(a1), c1 = -Mth.cos(a1);

            float taper0 = (float) Math.pow(Math.max(0.0F, Mth.sin(f0 * (float) Math.PI)), 0.65D);
            float taper1 = (float) Math.pow(Math.max(0.0F, Mth.sin(f1 * (float) Math.PI)), 0.65D);

            float rIn0 = Math.max(0.25F, radius - width * taper0);
            float rIn1 = Math.max(0.25F, radius - width * taper1);

            float yIn0 = -0.10F * taper0, yOut0 = 0.26F * taper0;
            float yIn1 = -0.10F * taper1, yOut1 = 0.26F * taper1;

            // Clamp scrolled U inside flipbook cell when cols > 1 so neighboring cells never bleed
            float u0 = cols > 1 ? (uMin + Mth.clamp(f0, 0.01F, 0.99F) * cellW) : (f0 + uScroll);
            float u1 = cols > 1 ? (uMin + Mth.clamp(f1, 0.01F, 0.99F) * cellW) : (f1 + uScroll);

            int al0 = (int) (alpha * Math.max(0.15F, taper0));
            int al1 = (int) (alpha * Math.max(0.15F, taper1));

            // Top face
            vfxVertex(vc, mat, s0 * rIn0,   yIn0,  c0 * rIn0,   u0, vMax, r, g, b, al0);
            vfxVertex(vc, mat, s1 * rIn1,   yIn1,  c1 * rIn1,   u1, vMax, r, g, b, al1);
            vfxVertex(vc, mat, s1 * radius, yOut1, c1 * radius, u1, vMin, r, g, b, al1);
            vfxVertex(vc, mat, s0 * radius, yOut0, c0 * radius, u0, vMin, r, g, b, al0);
        }
        poseStack.popPose();
    }

    /**
     * Convenience 2-layer Hydro Slash (Body + Razor Core) batched into a single SLASH_EROSION VertexConsumer.
     */
    public static void drawDualLayerHydroSlash(
            PoseStack poseStack, VertexConsumer slashVc,
            float progress, float centerYawDeg, double yOffset,
            float radius, float bodyWidth, float arcDeg, float tiltDeg, float pitchDeg
    ) {
        float env = slashEnvelope(progress);
        if (env <= 0.02F) return;
        float expandR = radius * (0.86F + 0.14F * easeOutExpo(progress));
        // Layer 1: Wide Hydro Body (70, 215, 255)
        drawTexturedTiltedSlashArc(
                poseStack, slashVc, progress, centerYawDeg, yOffset,
                expandR, bodyWidth, arcDeg, tiltDeg, pitchDeg,
                4, 2, 0.0F, 70, 215, 255, (int) (env * 228.0F)
        );
        // Layer 2: Razor Bright White-Cyan Core (225, 252, 255)
        drawTexturedTiltedSlashArc(
                poseStack, slashVc, progress, centerYawDeg + 4.0F, yOffset + 0.12D,
                expandR * 1.02F, bodyWidth * 0.44F, arcDeg * 0.92F, tiltDeg, pitchDeg,
                4, 2, 0.0F, 225, 252, 255, (int) (env * 255.0F)
        );
    }

    /**
     * Pattern B: Double-sided conical 3D Shockwave / Water Splash Skirt using tileable {@code shockwave_skirt.png}.
     */
    public static void drawTexturedShockwaveSkirt(
            PoseStack poseStack, VertexConsumer vc,
            double x, double y, double z,
            float rBottom, float rTop, float height,
            float tilesU, float uScroll,
            int r, int g, int b, int alphaTop, int alphaBottom
    ) {
        if (alphaTop <= 4 && alphaBottom <= 4) return;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            double a0 = Math.PI * 2.0D * f0;
            double a1 = Math.PI * 2.0D * f1;
            float c0 = Mth.cos((float) a0), s0 = Mth.sin((float) a0);
            float c1 = Mth.cos((float) a1), s1 = Mth.sin((float) a1);

            float u0 = f0 * tilesU + uScroll;
            float u1 = f1 * tilesU + uScroll;

            // Outer face
            vfxVertex(vc, mat, c0 * rBottom, 0.0F,   s0 * rBottom, u0, 1.0F, r, g, b, alphaBottom);
            vfxVertex(vc, mat, c1 * rBottom, 0.0F,   s1 * rBottom, u1, 1.0F, r, g, b, alphaBottom);
            vfxVertex(vc, mat, c1 * rTop,    height, s1 * rTop,    u1, 0.0F, r, g, b, alphaTop);
            vfxVertex(vc, mat, c0 * rTop,    height, s0 * rTop,    u0, 0.0F, r, g, b, alphaTop);
        }
        poseStack.popPose();
    }

    /**
     * Full Genshin Hydro Impact Burst (batched into a single SHOCKWAVE_SKIRT VertexConsumer):
     * combines a tall flaring 3D water wall skirt, an inner glowing foam crown, and a ground impact ring.
     */
    public static void drawHydroImpactBurst(
            PoseStack poseStack, VertexConsumer skirtVc,
            double x, double y, double z,
            float maxRadius, float maxHeight, float progress
    ) {
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float spread = easeOutExpo(p);
        float fade = 1.0F - easeOutCubic(p);
        int aBody = (int) (fade * 235.0F);
        int aCore = (int) (fade * 255.0F);
        if (aBody <= 5) return;

        float rCur = maxRadius * (0.24F + 0.76F * spread);
        float hCur = maxHeight * Mth.sin(Math.min(1.0F, p * 1.15F) * (float) Math.PI * 0.85F);

        // 1. Tall flaring outer Hydro splash wall skirt (70, 215, 255)
        if (hCur > 0.12F) {
            drawTexturedShockwaveSkirt(
                    poseStack, skirtVc, x, y + 0.06D, z,
                    rCur * 0.62F, rCur * 1.08F, hCur,
                    3.0F, p * 0.35F,
                    70, 215, 255, aBody, aBody / 4
            );
            // 2. Inner rising bright white-cyan geyser crown (225, 252, 255)
            drawTexturedShockwaveSkirt(
                    poseStack, skirtVc, x, y + 0.09D, z,
                    rCur * 0.22F, rCur * 0.56F, hCur * 1.25F,
                    2.0F, -p * 0.45F,
                    225, 252, 255, aCore, aCore / 3
            );
        }
        // 3. Low conical ground shockwave ring (anti-Z-fighting y + 0.12D)
        drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y + 0.12D, z,
                Math.max(0.25F, rCur * 0.72F), rCur * 1.05F, 0.18F,
                3.0F, p * 0.25F,
                195, 248, 255, aCore, aBody / 3
        );
    }

    /**
     * Pattern D: Textured billboarded anime 4-point star flare ({@code flare_star.png}).
     */
    public static void drawBillboardFlare(
            PoseStack poseStack, VertexConsumer flareVc,
            double x, double y, double z,
            float size, float spinDeg,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || size <= 0.02F) return;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(spinDeg));
        Matrix4f mat = poseStack.last().pose();
        vfxVertex(flareVc, mat, -size, -size, 0.0F, 0.0F, 1.0F, r, g, b, alpha);
        vfxVertex(flareVc, mat,  size, -size, 0.0F, 1.0F, 1.0F, r, g, b, alpha);
        vfxVertex(flareVc, mat,  size,  size, 0.0F, 1.0F, 0.0F, r, g, b, alpha);
        vfxVertex(flareVc, mat, -size,  size, 0.0F, 0.0F, 0.0F, r, g, b, alpha);
        poseStack.popPose();
    }

    /**
     * Single rotated flat XZ quad mapped 0..1 for crisp pixel rings ({@code vfx_ring_thin}, {@code vfx_shockwave_ring}, {@code vfx_rune_ring}).
     */
    public static void drawTexturedFlatRing(
            VertexConsumer vc, Matrix4f mat,
            float y, float radius, float spinRad,
            int r, int g, int b, int a
    ) {
        if (a <= 4 || radius <= 0.02F) return;
        float c = Mth.cos(spinRad) * radius;
        float s = Mth.sin(spinRad) * radius;
        vfxVertex(vc, mat, -c + s, y, -s - c, 0.0F, 0.0F, r, g, b, a);
        vfxVertex(vc, mat,  c + s, y,  s - c, 1.0F, 0.0F, r, g, b, a);
        vfxVertex(vc, mat,  c - s, y,  s + c, 1.0F, 1.0F, r, g, b, a);
        vfxVertex(vc, mat, -c - s, y, -s + c, 0.0F, 1.0F, r, g, b, a);
    }

    /**
     * Camera-facing billboard quad displaying one frame from a horizontal sprite strip ({@code vfx_anemo_orb}, {@code vfx_fireball_orb}).
     */
    public static void drawTexturedBillboardFrame(
            PoseStack poseStack, VertexConsumer vc,
            double x, double y, double z,
            float radius, int frameIdx, int frameCount, float spinDeg,
            int r, int g, int b, int a
    ) {
        if (a <= 4 || radius <= 0.02F) return;
        int count = Math.max(1, frameCount);
        int idx = ((frameIdx % count) + count) % count;
        float u0 = (float) idx / count;
        float u1 = (float) (idx + 1) / count;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        if (Math.abs(spinDeg) > 0.05F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(spinDeg));
        }
        Matrix4f mat = poseStack.last().pose();
        vfxVertex(vc, mat, -radius, -radius, 0.0F, u0, 1.0F, r, g, b, a);
        vfxVertex(vc, mat,  radius, -radius, 0.0F, u1, 1.0F, r, g, b, a);
        vfxVertex(vc, mat,  radius,  radius, 0.0F, u1, 0.0F, r, g, b, a);
        vfxVertex(vc, mat, -radius,  radius, 0.0F, u0, 0.0F, r, g, b, a);
        poseStack.popPose();
    }

    /**
     * Two orthogonal crossed UV-mapped quads along segment {@code p0 -> p1} ({@code u0..u1} along length, {@code v=0..1} across width).
     */
    public static void drawTexturedCrossedSegment(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float halfW, float u0, float u1,
            int r, int g, int b, int a
    ) {
        if (a <= 4 || halfW <= 0.001F) return;
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4F) return;
        float inv = 1.0F / len;
        dx *= inv; dy *= inv; dz *= inv;
        // Pick stable reference up vector
        float ux = Math.abs(dy) > 0.90F ? 1.0F : 0.0F;
        float uy = Math.abs(dy) > 0.90F ? 0.0F : 1.0F;
        float uz = 0.0F;
        // right = normalize(dir x up)
        float rx = dy * uz - dz * uy;
        float ry = dz * ux - dx * uz;
        float rz = dx * uy - dy * ux;
        float rLen = Mth.sqrt(rx * rx + ry * ry + rz * rz);
        if (rLen < 1.0E-4F) return;
        float rInv = halfW / rLen;
        rx *= rInv; ry *= rInv; rz *= rInv;
        // ortho = normalize(right x dir)
        float ox = (ry * dz - rz * dy);
        float oy = (rz * dx - rx * dz);
        float oz = (rx * dy - ry * dx);

        vfxVertex(vc, mat, x0 - rx, y0 - ry, z0 - rz, u0, 0.0F, r, g, b, a);
        vfxVertex(vc, mat, x0 + rx, y0 + ry, z0 + rz, u0, 1.0F, r, g, b, a);
        vfxVertex(vc, mat, x1 + rx, y1 + ry, z1 + rz, u1, 1.0F, r, g, b, a);
        vfxVertex(vc, mat, x1 - rx, y1 - ry, z1 - rz, u1, 0.0F, r, g, b, a);

        vfxVertex(vc, mat, x0 - ox, y0 - oy, z0 - oz, u0, 0.0F, r, g, b, a);
        vfxVertex(vc, mat, x0 + ox, y0 + oy, z0 + oz, u0, 1.0F, r, g, b, a);
        vfxVertex(vc, mat, x1 + ox, y1 + oy, z1 + oz, u1, 1.0F, r, g, b, a);
        vfxVertex(vc, mat, x1 - ox, y1 - oy, z1 - oz, u1, 0.0F, r, g, b, a);
    }

    /**
     * Vertically scrolling double-crossed textured energy/hydro beam ({@code beam_flow.png}).
     */
    public static void drawTexturedBeam(
            PoseStack poseStack, VertexConsumer beamVc,
            Vec3 start, Vec3 end, float halfWidth, float vScroll,
            int r, int g, int b, int alpha
    ) {
        Vec3 diff = end.subtract(start);
        double len = diff.length();
        if (len < 0.2D || alpha <= 4) return;
        Vec3 dir = diff.scale(1.0D / len);
        Vec3 up = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = dir.cross(up).normalize().scale(halfWidth);
        Vec3 ortho = right.cross(dir).normalize().scale(halfWidth);
        float vTiles = (float) Math.max(1.0D, len * 0.45D);
        Matrix4f mat = poseStack.last().pose();

        emitBeamPlane(mat, beamVc, start, end, right, vScroll, vScroll + vTiles, r, g, b, alpha);
        emitBeamPlane(mat, beamVc, start, end, ortho, vScroll, vScroll + vTiles, r, g, b, alpha);
    }

    private static void emitBeamPlane(
            Matrix4f mat, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 hw,
            float v0, float v1, int r, int g, int bl, int alpha
    ) {
        float ax0 = (float) (a.x - hw.x), ay0 = (float) (a.y - hw.y), az0 = (float) (a.z - hw.z);
        float ax1 = (float) (a.x + hw.x), ay1 = (float) (a.y + hw.y), az1 = (float) (a.z + hw.z);
        float bx0 = (float) (b.x - hw.x), by0 = (float) (b.y - hw.y), bz0 = (float) (b.z - hw.z);
        float bx1 = (float) (b.x + hw.x), by1 = (float) (b.y + hw.y), bz1 = (float) (b.z + hw.z);

        // Front
        vfxVertex(vc, mat, ax0, ay0, az0, 0.0F, v0, r, g, bl, alpha);
        vfxVertex(vc, mat, ax1, ay1, az1, 1.0F, v0, r, g, bl, alpha);
        vfxVertex(vc, mat, bx1, by1, bz1, 1.0F, v1, r, g, bl, alpha);
        vfxVertex(vc, mat, bx0, by0, bz0, 0.0F, v1, r, g, bl, alpha);
    }

    /**
     * Pattern C: Unified Genshin-style expanding RED damage warning circle (1:1 hitbox radius).
     * Outer crimson rim + subtle red danger zone base + evenly expanding inner red fill disc
     * with bright leading edge that flashes crimson-white right before impact.
     */
    public static void drawTelegraphCircle(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float radius, float progress
    ) {
        drawTelegraphCircle(poseStack, buffer, x, y, z, radius, progress, 1.0F);
    }

    public static void drawTelegraphCircle(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float radius, float progress, float alphaScale
    ) {
        float aScale = Mth.clamp(alphaScale, 0.0F, 1.0F);
        if (aScale <= 0.02F || radius <= 0.08F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.09D, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = radius >= 7.0F ? 44 : 36;
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float rimW = Mth.clamp(radius * 0.055F, 0.18F, 0.36F);
        float leadW = Mth.clamp(radius * 0.045F, 0.14F, 0.28F);
        float rIn = Math.max(0.08F, radius - rimW);
        float fillR = Math.max(0.14F, radius * p);
        float leadIn = Math.max(0.08F, fillR - leadW);
        boolean flash = p >= 0.90F;

        int rimR = flash ? 255 : 235, rimG = flash ? 125 : 28, rimB = flash ? 115 : 36;
        int rimA = (int) ((flash ? 250 : 225) * aScale);
        int baseA = (int) (42 * aScale);
        int fillA = (int) ((flash ? 125 : 88) * aScale);
        int leadR = 255, leadG = flash ? 175 : 85, leadB = flash ? 155 : 78;
        int leadA = (int) ((flash ? 245 : 215) * aScale);

        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            emitTelegraphRingQuadDS(vc, mat, c0, s0, c1, s1, rIn, radius, 0.010F, rimR, rimG, rimB, rimA);
            emitTelegraphRingQuadDS(vc, mat, c0, s0, c1, s1, 0.08F, rIn, 0.000F, 200, 18, 24, baseA);
            emitTelegraphRingQuadDS(vc, mat, c0, s0, c1, s1, 0.08F, fillR, 0.018F, 255, 42, 48, fillA);
            emitTelegraphRingQuadDS(vc, mat, c0, s0, c1, s1, leadIn, fillR, 0.026F, leadR, leadG, leadB, leadA);
        }
        poseStack.popPose();
    }

    /**
     * Unified expanding RED warning cone matching {@link #drawTelegraphCircle} palette.
     */
    public static void drawTelegraphCone(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float yawDeg, float radius, float halfAngleDeg, float progress
    ) {
        if (radius <= 0.08F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.09D, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float halfRad = halfAngleDeg * Mth.DEG_TO_RAD;
        float rimW = Mth.clamp(radius * 0.05F, 0.22F, 0.36F);
        float leadW = Mth.clamp(radius * 0.04F, 0.16F, 0.28F);
        float rIn = Math.max(0.08F, radius - rimW);
        float fillR = Math.max(0.25F, radius * p);
        float leadIn = Math.max(0.08F, fillR - leadW);
        boolean flash = p >= 0.90F;
        int rimR = flash ? 255 : 235, rimG = flash ? 125 : 28, rimB = flash ? 115 : 36, rimA = flash ? 250 : 225;
        int fillA = flash ? 125 : 88;
        int leadG = flash ? 175 : 85, leadB = flash ? 155 : 78, leadA = flash ? 245 : 215;

        for (int i = 0; i < segs; i++) {
            float a0 = Mth.lerp(i / (float) segs, -halfRad, halfRad);
            float a1 = Mth.lerp((i + 1) / (float) segs, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            emitTelegraphRingQuadDS(vc, mat, x0, z0, x1, z1, rIn, radius, 0.010F, rimR, rimG, rimB, rimA);
            emitTelegraphRingQuadDS(vc, mat, x0, z0, x1, z1, 0.08F, rIn, 0.000F, 200, 18, 24, 42);
            emitTelegraphRingQuadDS(vc, mat, x0, z0, x1, z1, 0.08F, fillR, 0.018F, 255, 42, 48, fillA);
            emitTelegraphRingQuadDS(vc, mat, x0, z0, x1, z1, leadIn, fillR, 0.026F, 255, leadG, leadB, leadA);
        }
        // Left & right crimson side rails
        for (float sgn : new float[]{-1.0F, 1.0F}) {
            float ang = sgn * halfRad;
            float dx = Mth.sin(ang), dz = -Mth.cos(ang);
            float nx = -dz * 0.14F, nz = dx * 0.14F;
            emitTelegraphQuadDS(vc, mat,
                    -nx, -nz, nx, nz,
                    dx * radius + nx, dz * radius + nz, dx * radius - nx, dz * radius - nz,
                    0.020F, rimR, rimG, rimB, rimA);
        }
        poseStack.popPose();
    }

    /**
     * Unified expanding RED warning lane/rectangle matching {@link #drawTelegraphCircle} palette.
     */
    public static void drawTelegraphLane(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float yawDeg, float halfWidth, float length, float progress
    ) {
        if (halfWidth <= 0.05F || length <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxTelegraphColor());
        poseStack.pushPose();
        poseStack.translate(x, y + 0.09D, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        Matrix4f mat = poseStack.last().pose();
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float curL = Math.max(0.35F, length * p);
        float border = 0.24F;
        boolean flash = p >= 0.90F;
        int rimR = flash ? 255 : 235, rimG = flash ? 125 : 28, rimB = flash ? 115 : 36, rimA = flash ? 250 : 225;
        int fillA = flash ? 125 : 88;
        int leadG = flash ? 175 : 85, leadB = flash ? 155 : 78, leadA = flash ? 245 : 215;

        // Translucent base rectangle
        emitTelegraphQuadDS(vc, mat, -halfWidth, 0.0F, halfWidth, 0.0F, halfWidth, -length, -halfWidth, -length, 0.000F, 200, 18, 24, 42);
        // Advancing inner fill
        emitTelegraphQuadDS(vc, mat, -halfWidth + border, 0.0F, halfWidth - border, 0.0F, halfWidth - border, -curL, -halfWidth + border, -curL, 0.018F, 255, 42, 48, fillA);
        // Leading expansion bar
        float leadBack = Math.max(0.0F, curL - 0.30F);
        emitTelegraphQuadDS(vc, mat, -halfWidth + border, -leadBack, halfWidth - border, -leadBack, halfWidth - border, -curL, -halfWidth + border, -curL, 0.026F, 255, leadG, leadB, leadA);
        // Outer crimson frame rails
        emitTelegraphQuadDS(vc, mat, -halfWidth, 0.0F, -halfWidth + border, 0.0F, -halfWidth + border, -length, -halfWidth, -length, 0.012F, rimR, rimG, rimB, rimA);
        emitTelegraphQuadDS(vc, mat, halfWidth - border, 0.0F, halfWidth, 0.0F, halfWidth, -length, halfWidth - border, -length, 0.012F, rimR, rimG, rimB, rimA);
        emitTelegraphQuadDS(vc, mat, -halfWidth, 0.0F, halfWidth, 0.0F, halfWidth, -border, -halfWidth, -border, 0.012F, rimR, rimG, rimB, rimA);
        emitTelegraphQuadDS(vc, mat, -halfWidth, -length + border, halfWidth, -length + border, halfWidth, -length, -halfWidth, -length, 0.012F, rimR, rimG, rimB, rimA);
        poseStack.popPose();
    }

    private static void emitTelegraphRingQuadDS(VertexConsumer vc, Matrix4f mat, float c0, float s0, float c1, float s1,
                                                float rIn, float rOut, float y, int r, int g, int b, int a) {
        if (a <= 2 || rOut <= rIn + 0.001F) return;
        emitTelegraphQuadDS(vc, mat, c0 * rIn, s0 * rIn, c1 * rIn, s1 * rIn, c1 * rOut, s1 * rOut, c0 * rOut, s0 * rOut, y, r, g, b, a);
    }

    private static void emitTelegraphQuadDS(VertexConsumer vc, Matrix4f mat,
                                            float x0, float z0, float x1, float z1,
                                            float x2, float z2, float x3, float z3,
                                            float y, int r, int g, int b, int a) {
        if (a <= 2) return;
        vc.vertex(mat, x0, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x2, y, z2).color(r, g, b, a).endVertex();
        vc.vertex(mat, x3, y, z3).color(r, g, b, a).endVertex();
    }
}
