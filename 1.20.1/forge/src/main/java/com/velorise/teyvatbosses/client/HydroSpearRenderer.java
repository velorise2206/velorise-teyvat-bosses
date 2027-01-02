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
 * sleek orbiting crystal fins, rigid block impale with damped impact twang,
 * and surface-anchored 3D water burst VFX.
 */
public class HydroSpearRenderer extends EntityRenderer<HydroSpearProjectileEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_spear.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_spear_emissive.png");
    private final java.util.Map<HydroSpearProjectileEntity, Boolean> impactVfxFired = new java.util.WeakHashMap<>();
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
        // Exact 1:1 scale parity with held spear in HydroTulpaRenderer (renderScale 2.0 * 0.74)
        float s = (enh ? 1.35F : 1.0F) * 1.48F;
        float alpha = 1.0F;
        int stuckTicks = entity.getStuckTicks();

        // Conical water burst + glowing ground ring + ripples + star flare anchored at surface impact
        if (stuckTicks > 0) {
            Vec3 imp = entity.getImpactPos();
            if (!Boolean.TRUE.equals(impactVfxFired.get(entity))) {
                impactVfxFired.put(entity, Boolean.TRUE);
                BossWorldVfxManager.spawnHydroSplash(imp, enh ? 1.22F : 0.90F);
                if (enh && entity.hasStuckBlock()) {
                    BossWorldVfxManager.spawnTerrainDebris(imp, 7, 2.8F, 0.34F);
                }
                BossCameraShake.triggerHitstop(imp, 2, enh ? 0.62F : 0.44F, 34.0D);
            }
            float stuckAge = stuckTicks + partialTicks;
            int holdTicks = entity.hasStuckBlock() ? HydroSpearProjectileEntity.STUCK_HOLD_TICKS : 2;
            Vec3 lerpedEntityPos = new Vec3(
                    Mth.lerp(partialTicks, entity.xo, entity.getX()),
                    Mth.lerp(partialTicks, entity.yo, entity.getY()),
                    Mth.lerp(partialTicks, entity.zo, entity.getZ())
            );
            Vec3 rel = imp.subtract(lerpedEntityPos);

            if (stuckAge <= 16.0F) {
                float burstProg = Mth.clamp(stuckAge / 16.0F, 0.0F, 1.0F);
                float easeOut = GenshinVfxHelper.easeOutExpo(burstProg);
                float burstRad = enh ? 5.2F : 3.6F;
                float burstH = enh ? 4.4F : 3.2F;

                VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, rel.x, rel.y, rel.z, burstRad, burstH, burstProg);
                // Layer 2: bright expanding circular Hydro ground shockwave ring
                GenshinVfxHelper.drawTexturedShockwaveSkirt(
                        poseStack, skirtVc, rel.x, rel.y + 0.14D, rel.z,
                        burstRad * (0.35F + 0.55F * easeOut),
                        burstRad * (0.52F + 0.60F * easeOut),
                        0.38F * (1.0F - burstProg),
                        3.0F, burstProg * 0.45F,
                        204, 249, 255, Mth.clamp((int) ((1.0F - burstProg) * 245.0F), 0, 255), 30
                );

                if (burstProg < 0.45F) {
                    float fp = burstProg / 0.45F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(
                            poseStack, flareVc, rel.x, rel.y + 0.65D, rel.z,
                            (enh ? 2.6F : 1.85F) * (1.0F - fp * 0.45F), fp * 75.0F,
                            225, 252, 255, (int) ((1.0F - fp) * 245.0F)
                    );
                }
            }

            // Layer 4: gentle looping ground water ripple while embedded
            if (entity.hasStuckBlock() && stuckAge > 6.0F && stuckAge <= holdTicks) {
                float wave = ((stuckAge - 6.0F) * 0.085F) % 1.0F;
                float maxRippleR = enh ? 4.4F : 3.0F;
                float rIn = 0.65F + wave * maxRippleR;
                VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(
                        poseStack, skirtVc, rel.x, rel.y + 0.11D, rel.z,
                        rIn, rIn + 0.55F, 0.14F,
                        3.0F, wave * 0.25F,
                        130, 232, 255, Mth.clamp((int) ((1.0F - wave) * 185.0F), 0, 255), 18
                );
            }

            if (stuckAge > holdTicks) {
                float fadeDiv = entity.hasStuckBlock() ? (float) HydroSpearProjectileEntity.STUCK_FADE_TICKS : 8.0F;
                float fade = Mth.clamp((stuckAge - holdTicks) / fadeDiv, 0.0F, 1.0F);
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
            float shake = Math.max(0.0F, entity.getShakeTicks() - partialTicks);
            if (shake > 0.01F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(shake * 2.8F) * shake * 0.85F));
            }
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
            if (entity.tickCount % 2 == 0) {
                BossWorldVfxManager.spawnElementMotes(entity.position(),
                        com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_HYDRO, 2, 0.35F, 0.08F);
            }
            // In-flight conical Hydro wake trailing behind the spearhead guard along -velocity
            float ageSec = (entity.tickCount + partialTicks) * 0.05F;
            float wakePulse = 0.92F + 0.08F * Mth.sin(ageSec * 28.0F);
            VertexConsumer wakeVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 1.55F * s);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            GenshinVfxHelper.drawTexturedShockwaveSkirt(
                    poseStack, wakeVc, 0.0D, 0.0D, 0.0D,
                    0.34F * s * wakePulse, 1.05F * s * wakePulse, 3.6F * s,
                    3.0F, ageSec * 4.5F,
                    155, 240, 255, 25, 205
            );
            poseStack.popPose();
        }
        // Model tip points along -Z; rotate 180 deg around Y so the spearhead flies tip-first along +velocity
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(-s, -s, s);
        VertexConsumer vc = buffer.getBuffer(alpha < 0.99F ? TeyvatVfxRenderTypes.vfxTranslucentNoDepth(TEX) : RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, ((bodyArgb >> 16) & 0xFF) / 255.0F, ((bodyArgb >> 8) & 0xFF) / 255.0F, (bodyArgb & 0xFF) / 255.0F, ((bodyArgb >>> 24) & 0xFF) / 255.0F);
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emArgb >> 16) & 0xFF) / 255.0F, ((emArgb >> 8) & 0xFF) / 255.0F, (emArgb & 0xFF) / 255.0F, ((emArgb >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
