package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.entity.AnemoMissileProjectile;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders Anemo projectiles:
 * - KIND_ORB_BOLT (0): Glowing cyan Anemo energy sphere with trailing ring
 * - KIND_WIND_BLADE (1): Wide glowing turquoise crescent gust slash from Butterfly Sweep
 * - KIND_PET_CUBE (2): Spinning miniature Anemo Hypostasis shell cube launched by AnemoCompanionEntity
 */
public class AnemoMissileRenderer extends EntityRenderer<AnemoMissileProjectile> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis_emissive.png");

    private final AnemoHypostasisModel<AnemoMissileProjectile> cubeModel;

    public AnemoMissileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.cubeModel = new AnemoHypostasisModel<>(context.bakeLayer(AnemoHypostasisModel.LAYER_LOCATION));
    }

    @Override
    public void render(AnemoMissileProjectile entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float t = entity.tickCount + partialTicks;
        int kind = entity.getKind();

        if (kind == AnemoMissileProjectile.KIND_PET_CUBE) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(t * 22.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(t * 16.0F));
            poseStack.scale(-0.14F, -0.14F, 0.14F);

            ModelPart shell = cubeModel.getBone("shell_0");
            if (shell != null) {
                shell.visible = true;
                shell.setPos(0.0F, 0.0F, 0.0F);
                shell.setRotation(0.0F, 0.0F, 0.0F);
                VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEX));
                shell.render(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                VertexConsumer emVc = bufferSource.getBuffer(RenderType.eyes(EMISSIVE));
                shell.render(poseStack, emVc, 0x00F000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            poseStack.popPose();
            super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));

        if (kind == AnemoMissileProjectile.KIND_WIND_BLADE) {
            VertexConsumer slashVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_ARC_TEX));
            Matrix4f m = poseStack.last().pose();
            int segs = 14;
            for (int i = 0; i < segs; i++) {
                float f0 = (float) i / segs;
                float f1 = (float) (i + 1) / segs;
                float a0 = (f0 - 0.5F) * 2.1F;
                float a1 = (f1 - 0.5F) * 2.1F;
                float rOut = 2.30F;
                float rIn = 1.25F + 0.55F * Math.abs(f0 - 0.5F);
                float rIn1 = 1.25F + 0.55F * Math.abs(f1 - 0.5F);
                float x0 = Mth.sin(a0) * rOut, z0 = Mth.cos(a0) * rOut - rOut;
                float x1 = Mth.sin(a1) * rOut, z1 = Mth.cos(a1) * rOut - rOut;
                float ix0 = Mth.sin(a0) * rIn, iz0 = Mth.cos(a0) * rIn - rOut;
                float ix1 = Mth.sin(a1) * rIn1, iz1 = Mth.cos(a1) * rIn1 - rOut;
                GenshinVfxHelper.vfxVertex(slashVc, m, ix0, 0.0F, iz0, f0, 1.0F, 85, 245, 215, 165);
                GenshinVfxHelper.vfxVertex(slashVc, m, x0, 0.12F, z0, f0, 0.0F, 235, 255, 250, 245);
                GenshinVfxHelper.vfxVertex(slashVc, m, x1, 0.12F, z1, f1, 0.0F, 235, 255, 250, 245);
                GenshinVfxHelper.vfxVertex(slashVc, m, ix1, 0.0F, iz1, f1, 1.0F, 85, 245, 215, 165);
            }
        } else {
            int frame = (int) (t * 0.7F) % 4;
            VertexConsumer orbVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_ORB_TEX));
            GenshinVfxHelper.drawTexturedBillboardFrame(poseStack, orbVc, 0.0D, 0.0D, 0.0D,
                    0.56F, frame, 4, t * 8.0F, 255, 255, 255, 255);
            VertexConsumer trailVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
            GenshinVfxHelper.drawTexturedCrossedSegment(trailVc, poseStack.last().pose(),
                    0.0F, 0.0F, -0.35F, 0.0F, 0.0F, 1.35F, 0.28F, 0.0F, 1.0F, 95, 248, 220, 220);
        }

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AnemoMissileProjectile entity) {
        return TEX;
    }
}
