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
 * Renders firmly planted vertical Electro lightning-rod needle spire + slam-in burst +
 * crawling miniature lightning arcs + circular ground ripple + 2 blazing sky-to-ground detonations.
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
        float timeSec = age * 0.05F;
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));

        boolean charging = (age >= ThunderStrikeProbeEntity.WAVE1_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE1_DETONATE)
                || (age >= ThunderStrikeProbeEntity.WAVE2_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE2_DETONATE);
        int frame = ((int) (age * (charging ? 1.10F : 0.55F))) % ANIM_FRAMES;
        ResourceLocation curTex = TEX_FRAMES[frame];
        ResourceLocation curEm = EM_FRAMES[frame];

        // Slam-in deployment burst (matching video 0:07.0)
        if (age <= 10.0F) {
            float sp = Mth.clamp(age / 10.0F, 0.0F, 1.0F);
            float fade = 1.0F - sp;
            ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 0.45D, 0.7F + sp * 2.1F, fade * 0.85F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.35D, 0.0D, 2.0F * (1.0F - sp * 0.45F), age * 14.0F, 250, 220, 255, (int) (fade * 245));
            int seed = entity.tickCount;
            for (int i = 0; i < 3; i++) {
                float ang = (float) (Math.PI * 2.0D * i / 3.0D + age * 0.25F);
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        0.0F, 0.2F, 0.0F,
                        Mth.cos(ang) * (1.1F + sp * 1.4F), 0.15F, Mth.sin(ang) * (1.1F + sp * 1.4F),
                        0.09F, 0.24F, 4, seed * 7 + i, fade);
            }
        }

        // Pass 1 & 2: Firmly planted vertical crystal needle spire (diffuse + emissive flipbook)
        if (age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            float emergeY = Mth.clamp(age / 4.0F, 0.15F, 1.0F);
            model.animateProbe(age);

            poseStack.pushPose();
            poseStack.scale(-1.0F, -emergeY, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(curTex)), bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            model.renderToBuffer(poseStack, buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(curEm)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();

            // Luminous white-lavender core flare + 2 crawling vertical Electro arcs along needle
            float pulse = 0.88F + 0.18F * Mth.sin(age * 0.42F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.85D * emergeY, 0.0D,
                    (charging ? 0.90F : 0.65F) * pulse, age * 8.0F, 248, 224, 255, charging ? 240 : 195);
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.12D, 0.0D,
                    (charging ? 1.35F : 1.05F) * pulse, -age * 5.0F, 200, 115, 255, charging ? 175 : 130);

            int seed = entity.tickCount / 2;
            for (int i = 0; i < 2; i++) {
                float ang = (float) (Math.PI * i + age * 0.18F);
                float ox = Mth.cos(ang) * 0.24F;
                float oz = Mth.sin(ang) * 0.24F;
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        ox, 0.15F, oz, -ox * 0.5F, 2.25F * emergeY, -oz * 0.5F,
                        0.055F, 0.18F, 5, seed * 13 + i * 7, charging ? 0.95F : 0.72F);
            }
        }

        // Pass 3: Blazing 3D lightning strike pillar + interior bolts + shockwave skirt on detonation
        float pillarFade = 0.0F;
        float blastProg = 0.0F;
        if (age >= ThunderStrikeProbeEntity.WAVE1_DETONATE && age <= ThunderStrikeProbeEntity.WAVE1_DETONATE + 10.0F) {
            blastProg = (age - ThunderStrikeProbeEntity.WAVE1_DETONATE) / 10.0F;
            pillarFade = 1.0F - blastProg;
        } else if (age >= ThunderStrikeProbeEntity.WAVE2_DETONATE && age <= ThunderStrikeProbeEntity.WAVE2_DETONATE + 11.0F) {
            blastProg = (age - ThunderStrikeProbeEntity.WAVE2_DETONATE) / 11.0F;
            pillarFade = 1.0F - blastProg;
        }
        if (pillarFade > 0.03F) {
            int alpha = Mth.clamp((int) (pillarFade * 255.0F), 0, 255);
            VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(PILLAR));
            float halfW = 2.5F * (0.85F + 0.35F * (1.0F - pillarFade));
            float h = 13.5F;
            for (int p = 0; p < 2; p++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + age * 8.0F));
                PoseStack.Pose pose = poseStack.last();
                Matrix4f mat = pose.pose();
                vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat, halfW, 0.0F, 0.0F).color(255, 232, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat, halfW, h, 0.0F).color(255, 232, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                vc.vertex(mat, -halfW, h, 0.0F).color(255, 232, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                poseStack.popPose();
            }
            int seed = entity.tickCount;
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer, 0.0F, 0.1F, 0.0F, 0.2F, 13.0F, -0.2F, 0.16F, 0.42F, 8, seed * 5, pillarFade);
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer, 0.0F, 0.1F, 0.0F, -0.3F, 12.5F, 0.25F, 0.12F, 0.36F, 7, seed * 9 + 3, pillarFade * 0.9F);
            ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.06D, 0.0D, 1.0F + blastProg * 3.6F, 1.65F, blastProg, 1.0F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.7D, 0.0D, 3.0F * (1.0F - blastProg * 0.45F), age * 14.0F, 255, 232, 255, alpha);
        }

        // Pass 4: Lavender-purple Electro warning circle during charge waves; glowing floor ripple when idle
        if (age >= ThunderStrikeProbeEntity.WAVE1_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE1_DETONATE) {
            float p = (age - ThunderStrikeProbeEntity.WAVE1_CHARGE_START)
                    / (float) (ThunderStrikeProbeEntity.WAVE1_DETONATE - ThunderStrikeProbeEntity.WAVE1_CHARGE_START);
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, 0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, p, 1.0F);
        } else if (age >= ThunderStrikeProbeEntity.WAVE2_CHARGE_START && age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            float p = (age - ThunderStrikeProbeEntity.WAVE2_CHARGE_START)
                    / (float) (ThunderStrikeProbeEntity.WAVE2_DETONATE - ThunderStrikeProbeEntity.WAVE2_CHARGE_START);
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, 0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, p, 1.0F);
        } else if (pillarFade > 0.03F) {
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    0.0D, 0.02D, 0.0D, ThunderStrikeProbeEntity.BLAST_RADIUS, 1.0F, timeSec, 225, 145, 255, pillarFade);
        } else if (age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            ElementalSigilRenderer.renderElementalSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    1.45F, 0.03F, timeSec, 210, 118, 255, 0.85F, true);
        }

        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
