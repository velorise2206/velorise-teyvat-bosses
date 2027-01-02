package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.AnemoWindOrbEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders floating Anemo Orbs and Revival Wind Crystals using the animated 4-frame
 * pixel sprite ({@code vfx_anemo_orb.png}), pulse starburst flare, and twin textured halo rings.
 */
public class AnemoWindOrbRenderer extends EntityRenderer<AnemoWindOrbEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");

    public AnemoWindOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(AnemoWindOrbEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float t = entity.tickCount + partialTicks;
        boolean revival = entity.isRevivalCrystal();
        float scale = (revival ? 1.18F : 0.88F) * (1.0F + 0.08F * Mth.sin(t * 0.25F));
        int frame = (int) (t * 0.6F) % 4; // ~12 fps animation

        poseStack.pushPose();
        poseStack.translate(0.0D, Mth.sin(t * 0.14F) * 0.18D, 0.0D);

        // Animated 4-frame pixel Anemo crystal orb billboard
        VertexConsumer orbVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_ORB_TEX));
        GenshinVfxHelper.drawTexturedBillboardFrame(poseStack, orbVc, 0.0D, 0.0D, 0.0D,
                0.86F * scale, frame, 4, t * 2.5F, 255, 255, 255, 255);

        // Crisp subtle starburst core glint
        VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.FLARE_STAR_TEX));
        GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.0D, 0.0D,
                (0.95F + 0.15F * Mth.sin(t * 0.45F)) * scale, -t * 3.0F, 220, 255, 246, 175);

        // Twin orbiting textured turquoise energy halo rings
        VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        for (int ring = 0; ring < 2; ring++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(t * (ring == 0 ? 4.2F : -3.4F)));
            poseStack.mulPose(Axis.XP.rotationDegrees(ring == 0 ? 58.0F : -58.0F));
            GenshinVfxHelper.drawTexturedFlatRing(ringVc, poseStack.last().pose(), 0.0F,
                    0.96F * scale, t * (ring == 0 ? 0.08F : -0.10F), 135, 255, 232, 200);
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AnemoWindOrbEntity entity) {
        return TEX;
    }
}
