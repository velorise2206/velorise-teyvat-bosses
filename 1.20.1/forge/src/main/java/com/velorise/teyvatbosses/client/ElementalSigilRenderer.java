package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesMod;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Shared elemental ground sigil and AoE telegraph renderer with boss- and element-specific
 * silhouettes (Pyro solar corona, Electro Mitsudomoe seal, Cryo snowflake, Dendro lotus, Arcane compass).
 */
public final class ElementalSigilRenderer {
    public enum SigilStyle {
        PYRO_SOLAR("textures/vfx/sigil_pyro_outer.png", "textures/vfx/sigil_pyro_inner.png"),
        ELECTRO_SEAL("textures/vfx/sigil_electro_outer.png", "textures/vfx/sigil_electro_inner.png"),
        CRYO_FROST("textures/vfx/sigil_cryo_outer.png", "textures/vfx/sigil_cryo_inner.png"),
        DENDRO_LOTUS("textures/vfx/sigil_dendro_outer.png", "textures/vfx/sigil_dendro_inner.png"),
        ARCANE_LEYLINE("textures/vfx/sigil_arcane_outer.png", "textures/vfx/sigil_arcane_inner.png");

        public final ResourceLocation outerTex;
        public final ResourceLocation innerTex;

        SigilStyle(String outerPath, String innerPath) {
            this.outerTex = new ResourceLocation(TeyvatBossesMod.MOD_ID, outerPath);
            this.innerTex = new ResourceLocation(TeyvatBossesMod.MOD_ID, innerPath);
        }
    }

    public static final ResourceLocation TEX_TELEGRAPH_FILL = new ResourceLocation(
            TeyvatBossesMod.MOD_ID, "textures/vfx/sigil_telegraph_fill.png");
    public static final ResourceLocation TEX_ENERGY_SKIRT = new ResourceLocation(
            TeyvatBossesMod.MOD_ID, "textures/vfx/sigil_energy_skirt.png");

    private ElementalSigilRenderer() {}

    public static void renderElementalSigil(
            PoseStack ps, MultiBufferSource buf, SigilStyle style,
            float radius, float y, float timeSec,
            int r, int g, int b, float alpha, boolean withEnergySkirt
    ) {
        int aOuter = Mth.clamp((int) (235.0F * alpha), 0, 255);
        int aInner = Mth.clamp((int) (215.0F * alpha), 0, 255);
        if (aOuter <= 2) return;

        int br = Math.min(255, r + 52);
        int bg = Math.min(255, g + 52);
        int bb = Math.min(255, b + 52);

        ps.pushPose();
        ps.translate(0.0F, y, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(timeSec * 22.0F));
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(style.outerTex)),
                ps.last(), radius, r, g, b, aOuter);
        ps.popPose();

        ps.pushPose();
        ps.translate(0.0F, y + 0.008F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(-timeSec * 36.0F));
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(style.innerTex)),
                ps.last(), radius * 0.78F, br, bg, bb, aInner);
        ps.popPose();

        if (withEnergySkirt && alpha > 0.08F) {
            float skirtH = Mth.clamp(radius * 0.30F, 0.24F, 0.52F);
            int aSkirt = Mth.clamp((int) (135.0F * alpha), 0, 255);
            drawEnergySkirt(ps, buf.getBuffer(RenderType.entityTranslucentEmissive(TEX_ENERGY_SKIRT)),
                    radius * 0.86F, radius * 0.98F, y, skirtH, 16, timeSec, r, g, b, aSkirt);
        }
    }

    public static void renderTelegraphSigil(
            PoseStack ps, MultiBufferSource buf, SigilStyle style,
            double ox, double oy, double oz,
            float radius, float progress, float timeSec,
            int r, int g, int b, float alphaScale
    ) {
        float prog = Mth.clamp(progress, 0.0F, 1.0F);
        float aScale = Mth.clamp(alphaScale, 0.0F, 1.0F);
        if (aScale <= 0.02F || radius <= 0.05F) return;

        float flash = prog > 0.86F ? (prog - 0.86F) / 0.14F : 0.0F;
        int cr = Mth.clamp((int) Mth.lerp(flash * 0.65F, r, 255), 0, 255);
        int cg = Mth.clamp((int) Mth.lerp(flash * 0.65F, g, 255), 0, 255);
        int cb = Mth.clamp((int) Mth.lerp(flash * 0.65F, b, 255), 0, 255);

        ps.pushPose();
        ps.translate(ox, oy, oz);

        ps.pushPose();
        ps.translate(0.0F, 0.015F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(timeSec * 16.0F));
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(style.outerTex)),
                ps.last(), radius, cr, cg, cb, Mth.clamp((int) ((195.0F + 50.0F * prog) * aScale), 0, 255));
        ps.popPose();

        ps.pushPose();
        ps.translate(0.0F, 0.022F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(-timeSec * 24.0F));
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(style.innerTex)),
                ps.last(), radius * 0.80F, r, g, b, Mth.clamp((int) ((80.0F + 52.0F * prog) * aScale), 0, 255));
        ps.popPose();

        float fillR = Math.max(0.18F, radius * Mth.lerp(prog, 0.10F, 1.00F));
        ps.pushPose();
        ps.translate(0.0F, 0.032F, 0.0F);
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(TEX_TELEGRAPH_FILL)),
                ps.last(), fillR, cr, cg, cb, Mth.clamp((int) ((115.0F + 125.0F * prog) * aScale), 0, 255));
        ps.popPose();

        if (prog > 0.30F) {
            float skirtFade = Mth.clamp((prog - 0.30F) / 0.70F, 0.0F, 1.0F) * aScale;
            float skirtH = Mth.clamp(radius * 0.10F, 0.22F, 0.48F);
            int segs = radius > 5.0F ? 24 : 16;
            drawEnergySkirt(ps, buf.getBuffer(RenderType.entityTranslucentEmissive(TEX_ENERGY_SKIRT)),
                    radius * 0.95F, radius * 1.03F, 0.015F, skirtH, segs, timeSec * 1.4F,
                    cr, cg, cb, Mth.clamp((int) (125.0F * skirtFade), 0, 255));
        }

        ps.popPose();
    }

    /**
     * Draws a tilted glowing elemental orbit ring (used by animated Electro probes and pillars).
     */
    public static void renderOrbitRing(
            PoseStack ps, MultiBufferSource buf, SigilStyle style,
            float yCenter, float radius, float tiltXDeg, float spinDeg,
            int r, int g, int b, float alpha
    ) {
        int a = Mth.clamp((int) (220.0F * alpha), 0, 255);
        if (a <= 2) return;
        ps.pushPose();
        ps.translate(0.0F, yCenter, 0.0F);
        ps.mulPose(Axis.XP.rotationDegrees(tiltXDeg));
        ps.mulPose(Axis.YP.rotationDegrees(spinDeg));
        drawGroundQuad(buf.getBuffer(RenderType.entityTranslucentEmissive(style.outerTex)),
                ps.last(), radius, r, g, b, a);
        ps.popPose();
    }

    private static void drawGroundQuad(VertexConsumer vc, PoseStack.Pose pose, float r, int red, int green, int blue, int alpha) {
        Matrix4f mat = pose.pose();
        vc.vertex(mat, -r, 0.0F, -r).color(red, green, blue, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r, 0.0F,  r).color(red, green, blue, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r, 0.0F,  r).color(red, green, blue, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r, 0.0F, -r).color(red, green, blue, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r, 0.0F, -r).color(red, green, blue, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r, 0.0F,  r).color(red, green, blue, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r, 0.0F,  r).color(red, green, blue, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r, 0.0F, -r).color(red, green, blue, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
    }

    private static void drawEnergySkirt(
            PoseStack ps, VertexConsumer vc,
            float rBot, float rTop, float y0, float h, int segs,
            float timeSec, int red, int green, int blue, int alpha
    ) {
        if (alpha <= 2) return;
        PoseStack.Pose pose = ps.last();
        Matrix4f mat = pose.pose();
        float uScroll = (timeSec * 0.25F) % 1.0F;
        float y1 = y0 + h;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float u0 = (float) i / segs * 3.0F + uScroll;
            float u1 = (float) (i + 1) / segs * 3.0F + uScroll;

            vc.vertex(mat, c0 * rBot, y0, s0 * rBot).color(red, green, blue, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), c0, 0.2F, s0).endVertex();
            vc.vertex(mat, c1 * rBot, y0, s1 * rBot).color(red, green, blue, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), c1, 0.2F, s1).endVertex();
            vc.vertex(mat, c1 * rTop, y1, s1 * rTop).color(red, green, blue, 0).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), c1, 0.2F, s1).endVertex();
            vc.vertex(mat, c0 * rTop, y1, s0 * rTop).color(red, green, blue, 0).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), c0, 0.2F, s0).endVertex();

            vc.vertex(mat, c0 * rTop, y1, s0 * rTop).color(red, green, blue, 0).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -c0, 0.2F, -s0).endVertex();
            vc.vertex(mat, c1 * rTop, y1, s1 * rTop).color(red, green, blue, 0).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -c1, 0.2F, -s1).endVertex();
            vc.vertex(mat, c1 * rBot, y0, s1 * rBot).color(red, green, blue, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -c1, 0.2F, -s1).endVertex();
            vc.vertex(mat, c0 * rBot, y0, s0 * rBot).color(red, green, blue, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -c0, 0.2F, -s0).endVertex();
        }
    }
}
