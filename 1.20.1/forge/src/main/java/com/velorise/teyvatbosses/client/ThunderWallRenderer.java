package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.entity.ThunderWallEntity;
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
 * Renders Genshin-authentic Wall of Lightning:
 * - Ticks 0..11: glowing ground warning strip + rising Electro curtains
 * - Ticks 12..44: multi-layered blooming jagged lightning walls converging inward
 * - Ticks 45..53: blazing 3D collision burst pillar at impact.
 */
public class ThunderWallRenderer extends EntityRenderer<ThunderWallEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_emissive.png");
    private static final ResourceLocation BOLT = TeyvatBossesConstants.id("textures/entity/thunder_lightning_bolt.png");
    private static final ResourceLocation PILLAR = TeyvatBossesConstants.id("textures/entity/thunder_strike_pillar.png");
    private final ThunderCagePillarModel<ThunderWallEntity> model;

    public ThunderWallRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderCagePillarModel<>(ctx.bakeLayer(ThunderCagePillarModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderWallEntity e) { return TEX; }

    @Override
    public void render(ThunderWallEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        float halfLen = 2.8F;

        if (age >= ThunderWallEntity.COLLIDE_TICK) {
            // Collision burst pillar!
            float fade = 1.0F - Mth.clamp((age - ThunderWallEntity.COLLIDE_TICK) / 8.0F, 0.0F, 1.0F);
            int alpha = Mth.clamp((int) (fade * 255.0F), 0, 255);
            if (alpha > 8) {
                VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(PILLAR));
                float halfW = 2.9F * (0.85F + 0.35F * (1.0F - fade));
                float h = 13.5F;
                for (int p = 0; p < 2; p++) {
                    poseStack.pushPose();
                    poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + age * 7.0F));
                    PoseStack.Pose pose = poseStack.last();
                    Matrix4f mat = pose.pose();
                    vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    vc.vertex(mat,  halfW, h,    0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    vc.vertex(mat, -halfW, h,    0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();

                    vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    vc.vertex(mat, -halfW, h,    0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    vc.vertex(mat,  halfW, h,    0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    poseStack.popPose();
                }
            }
            super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }

        float rise = Mth.clamp(age / (float) ThunderWallEntity.MOVE_START_TICK, 0.15F, 1.0F);
        float h = 5.4F * rise;
        int bodyLight = LightTexture.pack(Math.max(12, LightTexture.block(packedLight)), Math.max(12, LightTexture.sky(packedLight)));

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));

        // Pass 1: Twin sleek anchor spires (diffuse)
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        for (double zOff : new double[]{-halfLen, halfLen}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 2: Twin sleek anchor spires (fullbright emissive)
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        for (double zOff : new double[]{-halfLen, halfLen}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 3: Multi-layered blooming jagged Electro lightning curtain (double-sided)
        VertexConsumer bvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(BOLT));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        float u0 = ((int) (age * 0.75F) % 4) * 0.25F;
        float u1 = u0 + 1.0F;
        int alpha = Mth.clamp((int) ((0.84F + 0.16F * Mth.sin(age * 1.1F)) * 255.0F), 190, 255);
        for (float xOff : new float[]{-0.12F, 0.12F}) {
            bvc.vertex(mat, xOff, 0.04F, -halfLen).color(255, 228, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, 0.04F,  halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h,      halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h,     -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();

            bvc.vertex(mat, xOff, 0.04F,  halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, 0.04F, -halfLen).color(255, 228, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h,     -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h,      halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
        }

        // Pass 4: Crisp danger crimson ground warning strip during windup, Electro violet while sliding
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
        boolean windup = age < ThunderWallEntity.MOVE_START_TICK;
        float railHalfW = windup ? 0.60F : 0.30F;
        int wr = windup ? 235 : 215, wg = windup ? 35 : 115, wb = windup ? 42 : 255, wa = windup ? 220 : 205;
        int er = windup ? 255 : 248, eg = windup ? 85 : 200, eb = windup ? 78 : 255, ea = windup ? 240 : 225;
        lvc.vertex(mat, -railHalfW, 0.05F, -halfLen).color(wr, wg, wb, wa).endVertex();
        lvc.vertex(mat,  railHalfW, 0.05F, -halfLen).color(wr, wg, wb, wa).endVertex();
        lvc.vertex(mat,  railHalfW, 0.05F,  halfLen).color(er, eg, eb, ea).endVertex();
        lvc.vertex(mat, -railHalfW, 0.05F,  halfLen).color(er, eg, eb, ea).endVertex();

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
