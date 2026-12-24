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
 * Renders persistent arena Electro Strike Probe crystal spire + ambient ground seal +
 * 2 expanding 3.8-block Electro warning rings + 2 blazing 3D sky-to-ground detonation pillars.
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

        // Pass 1 & 2: Grounded crystal spire (backface-culled diffuse + fullbright emissive flipbook)
        if (age < ThunderStrikeProbeEntity.WAVE2_DETONATE) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.16D + bob, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.5F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(curTex)), bodyLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            model.renderToBuffer(poseStack, buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(curEm)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }

        // Pass 3: Blazing 3D lightning strike pillar on Wave 1 and Wave 2 detonation
        float pillarFade = 0.0F;
        if (age >= ThunderStrikeProbeEntity.WAVE1_DETONATE && age <= ThunderStrikeProbeEntity.WAVE1_DETONATE + 10.0F) {
            pillarFade = 1.0F - (age - ThunderStrikeProbeEntity.WAVE1_DETONATE) / 10.0F;
        } else if (age >= ThunderStrikeProbeEntity.WAVE2_DETONATE && age <= ThunderStrikeProbeEntity.WAVE2_DETONATE + 11.0F) {
            pillarFade = 1.0F - (age - ThunderStrikeProbeEntity.WAVE2_DETONATE) / 11.0F;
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
                vc.addVertex(mat, -halfW, 0.0F, 0.0F).setColor(255, 232, 255, alpha).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
                vc.addVertex(mat, halfW, 0.0F, 0.0F).setColor(255, 232, 255, alpha).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
                vc.addVertex(mat, halfW, h, 0.0F).setColor(255, 232, 255, alpha).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
                vc.addVertex(mat, -halfW, h, 0.0F).setColor(255, 232, 255, alpha).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
                poseStack.popPose();
            }
        }

        // Pass 4: Genshin-authentic Electro violet warning circle during charge waves; Electro seal when idle
        float timeSec = age * 0.05F;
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
                    1.30F, 0.03F, timeSec, 195, 92, 255, 0.80F, true);
        }

        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
