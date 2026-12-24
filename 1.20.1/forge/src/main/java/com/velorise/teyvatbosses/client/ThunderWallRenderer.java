package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderWallAnchorModel;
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
 * - Ticks 0..9: glowing Electro lavender floor strip + rising plasma curtains
 * - Ticks 10..34: multi-layered blooming jagged lightning walls converging inward
 * - Ticks 35..44: rising purple-white plasma spark shatter beams (Genshin 01:02).
 */
public class ThunderWallRenderer extends EntityRenderer<ThunderWallEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_wall_anchor.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_wall_anchor_emissive.png");
    private static final ResourceLocation BOLT = TeyvatBossesConstants.id("textures/entity/thunder_lightning_bolt.png");
    private final ThunderWallAnchorModel<ThunderWallEntity> model;

    public ThunderWallRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderWallAnchorModel<>(ctx.bakeLayer(ThunderWallAnchorModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderWallEntity e) { return TEX; }

    @Override
    public void render(ThunderWallEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        float halfLen = 2.8F;

        if (age >= ThunderWallEntity.COLLIDE_TICK) {
            // Collision shatter burst: rising purple-white plasma spark beams + translucent flash sphere (Genshin 01:02)
            float p = Mth.clamp((age - ThunderWallEntity.COLLIDE_TICK) / 10.0F, 0.0F, 1.0F);
            float fade = 1.0F - p;
            if (fade > 0.03F) {
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.0D, 1.2F + p * 3.8F, fade * 0.85F);
                int seed = entity.tickCount / 2;
                for (int i = 0; i < 6; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 6.0D + p * 0.7F);
                    float bx = Mth.cos(ang) * (0.4F + p * 1.4F);
                    float bz = Mth.sin(ang) * (0.4F + p * 1.4F);
                    float tx = Mth.cos(ang) * (1.2F + p * 2.8F);
                    float tz = Mth.sin(ang) * (1.2F + p * 2.8F);
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            bx, 0.2F, bz, tx, 5.5F + p * 4.5F, tz,
                            0.14F, 0.34F, 6, seed * 9 + i, fade);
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

        // Pass 1: Twin sleek anchor blades (backface-culled diffuse)
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(TEX));
        for (double zOff : new double[]{-halfLen, halfLen}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 2: Twin sleek anchor blades (fullbright emissive)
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
            bvc.vertex(mat, xOff, 0.04F, halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();

            bvc.vertex(mat, xOff, 0.04F, halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, 0.04F, -halfLen).color(255, 228, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
        }

        // Pass 4: Electro lavender-purple ground strip (white-magenta glow during windup, deep violet while sliding)
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
        boolean windup = age < ThunderWallEntity.MOVE_START_TICK;
        float railHalfW = windup ? 0.56F : 0.30F;
        int wr = windup ? 232 : 195, wg = windup ? 145 : 88,  wb = 255, wa = windup ? 215 : 190;
        int er = windup ? 255 : 242, eg = windup ? 218 : 175, eb = 255, ea = windup ? 245 : 220;
        lvc.vertex(mat, -railHalfW, 0.05F, -halfLen).color(wr, wg, wb, wa).endVertex();
        lvc.vertex(mat, railHalfW, 0.05F, -halfLen).color(wr, wg, wb, wa).endVertex();
        lvc.vertex(mat, railHalfW, 0.05F, halfLen).color(er, eg, eb, ea).endVertex();
        lvc.vertex(mat, -railHalfW, 0.05F, halfLen).color(er, eg, eb, ea).endVertex();

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
