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
 * Renders full-length (16.8-block) Wall of Lightning with 3x-tiled crackling plasma curtain,
 * procedural jagged lattice bolts, scaled twin anchor blades, and full-seam collision bursts.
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
        float halfLen = ThunderWallEntity.WALL_HALF_LENGTH;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));

        if (age >= ThunderWallEntity.COLLIDE_TICK) {
            // Full-length collision shatter burst across 4 seam stations
            float p = Mth.clamp((age - ThunderWallEntity.COLLIDE_TICK) / 10.0F, 0.0F, 1.0F);
            float fade = 1.0F - p;
            if (fade > 0.03F) {
                int seed = entity.tickCount / 2;
                float[] stations = {-6.0F, -2.0F, 2.0F, 6.0F};
                for (int s = 0; s < stations.length; s++) {
                    float sz = stations[s];
                    poseStack.pushPose();
                    poseStack.translate(0.0D, 0.0D, sz);
                    ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.2D, 1.1F + p * 3.2F, fade * 0.65F);
                    for (int i = 0; i < 3; i++) {
                        float ang = (float) (Math.PI * 2.0D * i / 3.0D + p * 0.7F + s * 0.8F);
                        float bx = Mth.cos(ang) * (0.35F + p * 1.1F);
                        float bz = Mth.sin(ang) * (0.35F + p * 1.1F);
                        float tx = Mth.cos(ang) * (1.1F + p * 2.2F);
                        float tz = Mth.sin(ang) * (1.1F + p * 2.2F);
                        ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                                bx, 0.2F, bz, tx, 6.2F + p * 4.5F, tz,
                                0.14F, 0.34F, 6, seed * 13 + s * 7 + i, fade);
                    }
                    poseStack.popPose();
                }
            }
            poseStack.popPose();
            super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }

        float rise = Mth.clamp(age / (float) ThunderWallEntity.MOVE_START_TICK, 0.15F, 1.0F);
        float h = ThunderWallEntity.WALL_HEIGHT * rise;
        int bodyLight = LightTexture.pack(Math.max(12, LightTexture.block(packedLight)), Math.max(12, LightTexture.sky(packedLight)));

        // Pass 1: Twin scaled anchor blades (backface-culled diffuse)
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(TEX));
        for (double zOff : new double[]{-halfLen, halfLen}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.05F, -1.15F, 1.05F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 2: Twin scaled anchor blades (fullbright emissive)
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        for (double zOff : new double[]{-halfLen, halfLen}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.05F, -1.15F, 1.05F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 3: 3x-tiled blooming jagged Electro lightning curtain (double-sided)
        VertexConsumer bvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(BOLT));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        float u0 = ((int) (age * 0.75F) % 4) * 0.25F;
        float u1 = u0 + 3.0F;
        int alpha = Mth.clamp((int) ((0.84F + 0.16F * Mth.sin(age * 1.1F)) * 255.0F), 190, 255);
        for (float xOff : new float[]{-0.14F, 0.14F}) {
            bvc.vertex(mat, xOff, 0.04F, -halfLen).color(255, 228, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, 0.04F, halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 1.0F, 0.0F, 0.0F).endVertex();

            bvc.vertex(mat, xOff, 0.04F, halfLen).color(255, 228, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, 0.04F, -halfLen).color(255, 228, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, -halfLen).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
            bvc.vertex(mat, xOff, h, halfLen).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), -1.0F, 0.0F, 0.0F).endVertex();
        }

        // Pass 3b: Full-length procedural jagged lightning lattice (5 vertical + 2 horizontal plasma arcs)
        int seed = entity.tickCount / 2;
        float[] zPosts = {-6.8F, -3.4F, 0.0F, 3.4F, 6.8F};
        for (int i = 0; i < zPosts.length; i++) {
            float z0 = zPosts[i];
            float z1 = z0 + Mth.sin(age * 0.45F + i * 1.9F) * 1.2F;
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                    0.0F, 0.1F, z0, 0.0F, h, z1,
                    0.12F, 0.34F, 6, seed * 11 + i * 5, 0.90F);
        }
        if (rise > 0.45F) {
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                    0.0F, 2.0F * rise, -halfLen + 0.3F, 0.0F, 2.0F * rise, halfLen - 0.3F,
                    0.10F, 0.48F, 10, seed * 17 + 3, 0.85F);
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                    0.0F, 4.6F * rise, -halfLen + 0.3F, 0.0F, 4.6F * rise, halfLen - 0.3F,
                    0.11F, 0.52F, 10, seed * 23 + 9, 0.88F);
        }

        // Pass 4: UV-scrolling Electro lavender-purple ground strip spanning full 16.8 blocks
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        boolean windup = age < ThunderWallEntity.MOVE_START_TICK;
        float railHalfW = windup ? 0.68F : 0.42F;
        int wr = windup ? 232 : 195, wg = windup ? 145 : 88,  wb = 255, wa = windup ? 225 : 200;
        int er = windup ? 255 : 242, eg = windup ? 218 : 175, eb = 255, ea = windup ? 245 : 230;
        float vScroll = age * 0.14F;
        GenshinVfxHelper.vfxVertex(lvc, mat, -railHalfW, 0.05F, -halfLen, 0.0F, vScroll, wr, wg, wb, wa);
        GenshinVfxHelper.vfxVertex(lvc, mat, railHalfW, 0.05F, -halfLen, 1.0F, vScroll, wr, wg, wb, wa);
        GenshinVfxHelper.vfxVertex(lvc, mat, railHalfW, 0.05F, halfLen, 1.0F, vScroll + 4.0F, er, eg, eb, ea);
        GenshinVfxHelper.vfxVertex(lvc, mat, -railHalfW, 0.05F, halfLen, 0.0F, vScroll + 4.0F, er, eg, eb, ea);

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
