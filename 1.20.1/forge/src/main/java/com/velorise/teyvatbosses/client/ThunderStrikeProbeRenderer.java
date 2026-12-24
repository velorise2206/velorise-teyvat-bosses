package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderStrikeProbeModel;
import com.velorise.teyvatbosses.entity.ThunderStrikeProbeEntity;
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
 * Renders persistent arena Electro Strike Probe crystal spire + ambient ground ring +
 * 2 expanding 3.8-block Electro warning waves + 2 blazing 3D sky-to-ground detonation pillars.
 */
public class ThunderStrikeProbeRenderer extends EntityRenderer<ThunderStrikeProbeEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_strike_probe_0.png");
    private static final int ANIM_FRAMES = 8;
    private static final ResourceLocation[] TEX_FRAMES = new ResourceLocation[ANIM_FRAMES];
    private static final ResourceLocation[] EM_FRAMES = new ResourceLocation[ANIM_FRAMES];
    static {
        for (int i = 0; i < ANIM_FRAMES; i++) {
            TEX_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/thunder_strike_probe_" + i + ".png");
            EM_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/thunder_strike_probe_emissive_" + i + ".png");
        }
    }
    private static final ResourceLocation PILLAR = TeyvatBossesConstants.id("textures/entity/thunder_strike_pillar.png");
    private final ThunderStrikeProbeModel<ThunderStrikeProbeEntity> model;

    public ThunderStrikeProbeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderStrikeProbeModel<>(ctx.bakeLayer(ThunderStrikeProbeModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderStrikeProbeEntity e) { return TEX; }

    @Override
    public void render(ThunderStrikeProbeEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        float bob = Mth.sin(age * 0.14F) * 0.10F;
        int bodyLight = LightTexture.pack(Math.max(12, LightTexture.block(packedLight)), Math.max(12, LightTexture.sky(packedLight)));

        boolean charging = (age >= ThunderStrikeProbeEntity.WAVE1_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE1_DETONATE)
                || (age >= ThunderStrikeProbeEntity.WAVE2_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE2_DETONATE);
        int frame = ((int) (age * (charging ? 1.10F : 0.55F))) % ANIM_FRAMES;
        ResourceLocation curTex = TEX_FRAMES[frame];
        ResourceLocation curEm = EM_FRAMES[frame];

        // Pass 1 & 2: Grounded crystal spire with true 8-frame crackling Electro texture animation
        if (age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.16D + bob, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.5F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(curTex)), bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucentEmissive(curEm, false)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 3: Blazing 3D lightning strike pillar on Wave 1 (65..75) and Wave 2 (145..156)
        float pillarFade = 0.0F;
        if (age >= ThunderStrikeProbeEntity.WAVE1_DETONATE && age <= ThunderStrikeProbeEntity.WAVE1_DETONATE + 10.0F) {
            pillarFade = 1.0F - (age - ThunderStrikeProbeEntity.WAVE1_DETONATE) / 10.0F;
        } else if (age >= ThunderStrikeProbeEntity.WAVE2_DETONATE && age <= ThunderStrikeProbeEntity.WAVE2_DETONATE + 11.0F) {
            pillarFade = 1.0F - (age - ThunderStrikeProbeEntity.WAVE2_DETONATE) / 11.0F;
        }
        if (pillarFade > 0.03F) {
            int alpha = Mth.clamp((int) (pillarFade * 255.0F), 0, 255);
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(PILLAR, false));
            float halfW = 2.5F * (0.85F + 0.35F * (1.0F - pillarFade));
            float h = 13.5F;
            for (int p = 0; p < 2; p++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + age * 8.0F));
                PoseStack.Pose pose = poseStack.last();
                Matrix4f mat = pose.pose();
                vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat,  halfW, h,    0.0F).color(255, 232, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat, -halfW, h,    0.0F).color(255, 232, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();

                vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                vc.vertex(mat, -halfW, h,    0.0F).color(255, 232, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                vc.vertex(mat,  halfW, h,    0.0F).color(255, 232, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                poseStack.popPose();
            }
        }

        // Pass 4: Bespoke Inazuma Electro Mitsudomoe ground sigil & AoE telegraph
        float timeSec = age * 0.05F;
        if (age >= ThunderStrikeProbeEntity.WAVE1_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE1_DETONATE) {
            float p = (age - ThunderStrikeProbeEntity.WAVE1_CHARGE_START)
                    / (float) (ThunderStrikeProbeEntity.WAVE1_DETONATE - ThunderStrikeProbeEntity.WAVE1_CHARGE_START);
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, p, timeSec, 205, 98, 255, 1.0F);
        } else if (age >= ThunderStrikeProbeEntity.WAVE2_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            float p = (age - ThunderStrikeProbeEntity.WAVE2_CHARGE_START)
                    / (float) (ThunderStrikeProbeEntity.WAVE2_DETONATE - ThunderStrikeProbeEntity.WAVE2_CHARGE_START);
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, p, timeSec, 205, 98, 255, 1.0F);
        } else if (pillarFade > 0.03F) {
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, 1.0F, timeSec, 225, 145, 255, pillarFade);
        } else if (age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            ElementalSigilRenderer.renderElementalSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    1.30F, 0.03F, timeSec, 195, 92, 255, 0.80F, true);
        }

        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void drawWarningCircle(PoseStack poseStack, VertexConsumer vc, float radius, float progress, float alphaScale) {
        Matrix4f mat = poseStack.last().pose();
        int segs = 28;
        float rIn = Math.max(0.15F, radius - 0.24F);
        float fillR = Math.max(0.25F, radius * progress);
        int ringA = Mth.clamp((int) (230.0F * alphaScale), 0, 255);
        int fillA = Mth.clamp((int) ((75.0F + 55.0F * progress) * alphaScale), 0, 255);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn,    0.04F, s0 * rIn).color(225, 130, 255, ringA).endVertex();
            vc.vertex(mat, c1 * rIn,    0.04F, s1 * rIn).color(225, 130, 255, ringA).endVertex();
            vc.vertex(mat, c1 * radius, 0.04F, s1 * radius).color(248, 200, 255, ringA).endVertex();
            vc.vertex(mat, c0 * radius, 0.04F, s0 * radius).color(248, 200, 255, ringA).endVertex();
            vc.vertex(mat, c0 * 0.1F,  0.045F, s0 * 0.1F).color(185, 72, 255, fillA).endVertex();
            vc.vertex(mat, c1 * 0.1F,  0.045F, s1 * 0.1F).color(185, 72, 255, fillA).endVertex();
            vc.vertex(mat, c1 * fillR, 0.045F, s1 * fillR).color(225, 130, 255, fillA).endVertex();
            vc.vertex(mat, c0 * fillR, 0.045F, s0 * fillR).color(225, 130, 255, fillA).endVertex();
        }
    }
}
