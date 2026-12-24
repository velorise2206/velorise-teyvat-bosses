package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.HydroSpearModel;
import com.velorise.teyvatbosses.entity.HydroSpearProjectileEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Renderer for {@link HydroSpearProjectileEntity} with tip-first flight alignment,
 * spinning water-vortex collar, Enhanced scaling, and textured Genshin-style 3D water burst on impact.
 */
public class HydroSpearRenderer extends EntityRenderer<HydroSpearProjectileEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_spear.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_spear_emissive.png");
    private final HydroSpearModel<HydroSpearProjectileEntity> model;

    public HydroSpearRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HydroSpearModel<>(ctx.bakeLayer(HydroSpearModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(HydroSpearProjectileEntity entity) { return TEX; }

    @Override
    public void render(HydroSpearProjectileEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        boolean enh = entity.isEnhanced();
        // Exact 1:1 scale parity with held spear in HydroTulpaRenderer (renderScale 2.0 * 1.06)
        float s = (enh ? 1.35F : 1.0F) * 2.12F;
        float alpha = 1.0F;
        int stuckTicks = entity.getStuckTicks();

        // Textured Genshin-style conical water burst + impact star flare upon ground impact (1:1 hitbox radius)
        if (stuckTicks > 0) {
            float stuckAge = stuckTicks + partialTicks;
            if (stuckAge <= 16.0F) {
                float burstProg = Mth.clamp(stuckAge / 16.0F, 0.0F, 1.0F);
                float burstRad = enh ? 5.2F : 3.4F;
                float burstH = enh ? 3.8F : 2.6F;

                VertexConsumer skirtVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX, false));
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, burstRad, burstH, burstProg);

                if (burstProg < 0.45F) {
                    float fp = burstProg / 0.45F;
                    VertexConsumer flareVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(GenshinVfxHelper.FLARE_STAR_TEX, false));
                    GenshinVfxHelper.drawBillboardFlare(
                            poseStack, flareVc, 0.0D, 0.65D, 0.0D,
                            (enh ? 2.4F : 1.7F) * (1.0F - fp * 0.45F), fp * 75.0F,
                            225, 252, 255, (int) ((1.0F - fp) * 245.0F)
                    );
                }
            }

            // Persist solidly for 0.5s (10 ticks), then gradually fade & dissolve over STUCK_FADE_TICKS
            if (stuckAge > HydroSpearProjectileEntity.STUCK_HOLD_TICKS) {
                float fade = Mth.clamp((stuckAge - HydroSpearProjectileEntity.STUCK_HOLD_TICKS)
                        / (float) HydroSpearProjectileEntity.STUCK_FADE_TICKS, 0.0F, 1.0F);
                alpha = Mth.clamp(1.0F - fade * fade, 0.0F, 1.0F);
                s *= (1.0F - fade * 0.25F);
            }
        }

        if (alpha <= 0.01F) {
            super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }

        model.vortex_ring.zRot = (stuckTicks > 0) ? 0.0F : (entity.tickCount + partialTicks) * 0.475F;
        int bodyArgb = (Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24) | 0xFFFFFF;
        int emRgb = enh ? 0xCCF9FF : 0x7CEBFF;
        int emArgb = (Mth.clamp((int) (alpha * 232.0F), 0, 255) << 24) | emRgb;

        poseStack.pushPose();
        if (stuckTicks > 0) {
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getStuckYaw()));
            poseStack.mulPose(Axis.XP.rotationDegrees(-entity.getStuckPitch()));
        } else {
            Vec3 v = entity.getDeltaMovement();
            float yDeg;
            float pDeg;
            if (v.lengthSqr() > 1.0E-4D) {
                yDeg = (float) Math.toDegrees(Math.atan2(v.x, v.z));
                pDeg = (float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z)));
            } else {
                yDeg = entity.getYRot();
                pDeg = entity.getXRot();
            }
            poseStack.mulPose(Axis.YP.rotationDegrees(yDeg));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pDeg));
        }
        // Model tip points along -Z; rotate 180 deg around Y so the spearhead flies tip-first along +velocity
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(-s, -s, s);
        poseStack.translate(0.0D, 0.0D, -0.094D);
        VertexConsumer vc = buffer.getBuffer(alpha < 0.99F ? RenderType.entityTranslucent(TEX) : RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, ((bodyArgb >> 16) & 0xFF) / 255.0F, ((bodyArgb >> 8) & 0xFF) / 255.0F, (bodyArgb & 0xFF) / 255.0F, ((bodyArgb >>> 24) & 0xFF) / 255.0F);
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emArgb >> 16) & 0xFF) / 255.0F, ((emArgb >> 8) & 0xFF) / 255.0F, (emArgb & 0xFF) / 255.0F, ((emArgb >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
