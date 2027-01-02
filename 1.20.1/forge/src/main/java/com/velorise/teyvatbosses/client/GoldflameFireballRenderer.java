package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.entity.GoldflameFireballEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Renders {@link GoldflameFireballEntity} as an animated 4-frame pixel fireball sprite
 * ({@code vfx_fireball_orb.png}) with a crisp starburst glint and trailing plasma tail.
 */
public class GoldflameFireballRenderer extends EntityRenderer<GoldflameFireballEntity> {
    public GoldflameFireballRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.25F;
    }

    @Override
    public ResourceLocation getTextureLocation(GoldflameFireballEntity entity) {
        return GoldflameQucusaurRenderer.TEXTURE;
    }

    @Override
    public void render(GoldflameFireballEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float t = entity.tickCount + partialTicks;
        int frame = (int) (t * 0.85F) % 4;

        poseStack.pushPose();
        // Trailing plasma flame tail along negative velocity
        Vec3 vel = entity.getDeltaMovement();
        if (vel.lengthSqr() > 1.0E-4D) {
            Vec3 back = vel.normalize().scale(-1.35D);
            VertexConsumer trailVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
            GenshinVfxHelper.drawTexturedCrossedSegment(trailVc, poseStack.last().pose(),
                    0.0F, 0.0F, 0.0F,
                    (float) back.x, (float) back.y, (float) back.z,
                    0.34F, 0.0F, 1.0F, 255, 148, 36, 225);
        }

        // Animated 4-frame pixel fireball billboard
        VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.FIREBALL_ORB_TEX));
        GenshinVfxHelper.drawTexturedBillboardFrame(poseStack, orbVc, 0.0D, 0.0D, 0.0D,
                0.68F, frame, 4, t * 6.0F, 255, 255, 255, 255);

        // Crisp golden starburst core glint
        VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.FLARE_STAR_TEX));
        float pulse = 0.72F + 0.14F * Mth.sin(t * 0.8F);
        GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.0D, 0.0D,
                pulse, -t * 10.0F, 255, 236, 145, 215);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
