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
            TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar_0.png");
    public static final ResourceLocation EMISSIVE =
            TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar_emissive_0.png");
    private static final int ANIM_FRAMES = 8;
    private static final ResourceLocation[] TEXTURE_FRAMES = new ResourceLocation[ANIM_FRAMES];
    private static final ResourceLocation[] EMISSIVE_FRAMES = new ResourceLocation[ANIM_FRAMES];
    static {
        for (int i = 0; i < ANIM_FRAMES; i++) {
            TEXTURE_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar_" + i + ".png");
            EMISSIVE_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/flamewind_feather_pillar_emissive_" + i + ".png");
        }
    }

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
        // True 8-frame pixel-art flipbook texture animation (~12 fps, faster when shield is damaged)
        int frame = ((int) ((entity.tickCount + partialTicks) * (0.60F + 0.25F * (1.0F - shield)))) % ANIM_FRAMES;
        ResourceLocation curTex = TEXTURE_FRAMES[frame];
        ResourceLocation curEm = EMISSIVE_FRAMES[frame];

        // 1. Grounded Genshin Curved Golden Flamewind Feather + Base Flame/Ember Wisps (pure flipbook animation, zero wobble slop)
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.04F, 0.0F);
        renderPillarMesh(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(curTex)), packedLight, 255);
        renderPillarMesh(poseStack, buffer.getBuffer(RenderType.eyes(curEm)), LightTexture.FULL_BRIGHT, (int) (255 * pulse));
        poseStack.popPose();

        // 2. Bespoke Pyro Natlan Solar Corona Ground Sigil + 3D Rising Flame Skirt
        ElementalSigilRenderer.renderElementalSigil(
                poseStack, buffer, ElementalSigilRenderer.SigilStyle.PYRO_SOLAR,
                1.18F, 0.04F, t, 255, 136, 32, (0.72F + 0.25F * shield) * pulse, true);

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderPillarMesh(PoseStack ps, VertexConsumer vc, int light, int tint) {
        // Primary sleek curved golden Flamewind Feather (2 crossed planes at 0 & 90 deg, UV left half: u = 0.0 .. 0.5)
        float hw = 0.68F;
        float y0 = 0.02F;
        float y1 = 2.38F;
        for (int k = 0; k < 2; k++) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(k * 90.0F));
            PoseStack.Pose vp = ps.last();
            putQuad(vc, vp.pose(), vp.normal(),
                    -hw, y0, 0.0F, 0.00F, 1.0F,
                     hw, y0, 0.0F, 0.50F, 1.0F,
                     hw, y1, 0.0F, 0.50F, 0.0F,
                    -hw, y1, 0.0F, 0.00F, 0.0F,
                    tint, light, 0.0F, 0.0F, 1.0F);
            ps.popPose();
        }

        // Swirling flame tongues + turquoise & scarlet Natlan ember wisps at 45 & 135 deg (UV right half: u = 0.5 .. 1.0)
        float aw = 0.88F;
        float ay1 = 1.98F;
        for (int k = 0; k < 2; k++) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(45.0F + k * 90.0F));
            PoseStack.Pose vp = ps.last();
            putQuad(vc, vp.pose(), vp.normal(),
                    -aw, 0.0F, 0.0F, 0.50F, 1.0F,
                     aw, 0.0F, 0.0F, 1.00F, 1.0F,
                     aw, ay1,  0.0F, 1.00F, 0.0F,
                    -aw, ay1,  0.0F, 0.50F, 0.0F,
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
