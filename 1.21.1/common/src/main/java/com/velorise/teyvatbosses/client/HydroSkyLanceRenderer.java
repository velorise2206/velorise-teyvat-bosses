package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.HydroSkyLanceModel;
import com.velorise.teyvatbosses.entity.HydroSkyLanceEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renderer for {@link HydroSkyLanceEntity} with sky-drop plunge, hitbox-matched 5.4m Genshin
 * AoE telegraph, textured conical landing splash skirt, and massive 100% ATK Hydro detonation burst.
 */
public class HydroSkyLanceRenderer extends EntityRenderer<HydroSkyLanceEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_sky_lance.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_sky_lance_emissive.png");
    private final HydroSkyLanceModel<HydroSkyLanceEntity> model;

    public HydroSkyLanceRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HydroSkyLanceModel<>(ctx.bakeLayer(HydroSkyLanceModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(HydroSkyLanceEntity entity) { return TEX; }

    @Override
    public void render(HydroSkyLanceEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.getLanceAge() + partialTicks;

        // 1. Hitbox-matched 1:1 AoE ground telegraph (5.4F) before detonation
        if (age < HydroSkyLanceEntity.DETONATE_TICK + 4.0F) {
            float prog = Mth.clamp(age / (float) HydroSkyLanceEntity.DETONATE_TICK, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, 0.0D, 0.0D, 0.0D, 5.4F, prog);
        }

        // 2. Textured conical water bursts (batched on SHOCKWAVE_SKIRT_TEX)
        boolean plungeBurst = age >= HydroSkyLanceEntity.DROP_TICK && age <= HydroSkyLanceEntity.DROP_TICK + 14.0F;
        boolean detonateBurst = age >= HydroSkyLanceEntity.DETONATE_TICK && age <= HydroSkyLanceEntity.DETONATE_TICK + 18.0F;
        if (plungeBurst || detonateBurst) {
            VertexConsumer skirtVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX, false));
            if (plungeBurst) {
                float p = (age - HydroSkyLanceEntity.DROP_TICK) / 14.0F;
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 2.4F, 2.4F, p);
            }
            if (detonateBurst) {
                float p = (age - HydroSkyLanceEntity.DETONATE_TICK) / 18.0F;
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 5.4F, 4.8F, p);
            }
        }

        // 3. Impact star flare right at detonation hit-frame
        if (age >= HydroSkyLanceEntity.DETONATE_TICK && age <= HydroSkyLanceEntity.DETONATE_TICK + 8.0F) {
            float fp = (age - HydroSkyLanceEntity.DETONATE_TICK) / 8.0F;
            VertexConsumer flareVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(GenshinVfxHelper.FLARE_STAR_TEX, false));
            GenshinVfxHelper.drawBillboardFlare(
                    poseStack, flareVc, 0.0D, 1.4D, 0.0D,
                    3.2F * (1.0F - fp * 0.4F), fp * 90.0F,
                    225, 252, 255, (int) ((1.0F - fp) * 255.0F)
            );
        }

        if (age >= HydroSkyLanceEntity.DETONATE_TICK + 6.0F) {
            return;
        }

        // Plunge from sky during ticks 8..24
        float dropY = 0.0F;
        if (age < 8.0F) {
            dropY = 18.0F;
        } else if (age < HydroSkyLanceEntity.DROP_TICK) {
            float f = (age - 8.0F) / (HydroSkyLanceEntity.DROP_TICK - 8.0F);
            dropY = 18.0F * (1.0F - f * f);
        }

        model.ring_spin.yRot = age * 0.25F;
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        poseStack.pushPose();
        poseStack.translate(0.0D, dropY, 0.0D);
        poseStack.scale(-1.25F, -1.25F, 1.25F);
        poseStack.translate(0.0D, -1.501D, 0.0D);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xF0A0F6FF);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
