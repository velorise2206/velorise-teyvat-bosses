package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.client.model.HydroSpearModel;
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
 * Renderer for {@link HydroSkyLanceEntity}:
 *   - Ticks 0..54:  Materializes and hovers suspended high in mid-air while Hydro Tulpa holds arms raised,
 *                   charging the 1:1 hitbox-matched 5.4m ground AoE telegraph underneath.
 *   - Ticks 54..62: Plummets straight down in lockstep with Hydro Tulpa's downward double-arm slam.
 *   - Tick 62+:     Impales the ground with conical Hydro splash skirt + star flare, then dissolves.
 */
public class HydroSkyLanceRenderer extends EntityRenderer<HydroSkyLanceEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/hydro_spear.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/hydro_spear_emissive.png");
    private static final float HOVER_BASE_Y = 8.4F;
    private static final float HOVER_RISE_Y = 1.2F;
    private static final float BASE_SCALE = 2.05F;
    private final java.util.Map<HydroSkyLanceEntity, Boolean> impactVfxFired = new java.util.WeakHashMap<>();
    private final HydroSpearModel<HydroSkyLanceEntity> model;

    public HydroSkyLanceRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new HydroSpearModel<>(ctx.bakeLayer(HydroSpearModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(HydroSkyLanceEntity entity) { return TEX; }

    @Override
    public void render(HydroSkyLanceEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.getLanceAge() + partialTicks;
        float plungeStart = (float) HydroSkyLanceEntity.PLUNGE_START_TICK;
        float impactTick = (float) HydroSkyLanceEntity.IMPACT_TICK;

        // 1. Hitbox-matched 1:1 AoE ground telegraph (5.4F) while hovering & plunging
        if (age < impactTick + 4.0F) {
            float prog = Mth.clamp(age / impactTick, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, 0.0D, 0.0D, 0.0D, 5.4F, prog);
        }

        // 2. Synchronized textured conical Hydro slam burst + tall geyser pillar right when the lance impales the ground
        if (age >= impactTick && !Boolean.TRUE.equals(impactVfxFired.get(entity))) {
            impactVfxFired.put(entity, Boolean.TRUE);
            net.minecraft.world.phys.Vec3 lp = entity.position();
            BossWorldVfxManager.spawnHydroSkyLanceImpact(lp, 1.22F);
            BossCameraShake.triggerTremor(lp, 0.56F, 12, 38.0D);
        }
        if (age >= impactTick && age <= impactTick + 18.0F) {
            float p = (age - impactTick) / 18.0F;
            VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 5.4F, 4.8F, p);
        }

        // 3. Impact star flare right at slam hit-frame
        if (age >= impactTick && age <= impactTick + 8.0F) {
            float fp = (age - impactTick) / 8.0F;
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(
                    poseStack, flareVc, 0.0D, 1.4D, 0.0D,
                    3.2F * (1.0F - fp * 0.4F), fp * 90.0F,
                    225, 252, 255, (int) ((1.0F - fp) * 255.0F)
            );
        }

        float holdEnd = impactTick + HydroSkyLanceEntity.HOLD_AFTER_IMPACT_TICKS;
        float fadeEnd = holdEnd + HydroSkyLanceEntity.FADE_OUT_TICKS;
        if (age >= fadeEnd) {
            return;
        }

        float dropY;
        float scale = BASE_SCALE;
        float alpha = 1.0F;
        if (age < plungeStart) {
            // Suspended in mid-air with gentle float + upward anticipation before the boss slams down
            float hoverFrac = Mth.clamp(age / plungeStart, 0.0F, 1.0F);
            float spawnScale = GenshinVfxHelper.easeOutCubic(Mth.clamp(age / 8.0F, 0.0F, 1.0F));
            scale *= Math.max(0.08F, spawnScale);
            float bob = Mth.sin(age * 0.22F) * 0.30F * (1.0F - hoverFrac * 0.5F);
            dropY = HOVER_BASE_Y + HOVER_RISE_Y * GenshinVfxHelper.easeOutCubic(hoverFrac) + bob;
        } else if (age < impactTick) {
            // Fast accelerating plunge synced with Hydro Tulpa's downward arm slam
            float f = Mth.clamp((age - plungeStart) / (impactTick - plungeStart), 0.0F, 1.0F);
            float launchY = HOVER_BASE_Y + HOVER_RISE_Y;
            dropY = launchY * (1.0F - f * f * f);
        } else {
            // Impaled in the arena for 0.5s (10 ticks), then gradually fades and dissolves
            dropY = 0.0F;
            if (age > holdEnd) {
                float fade = Mth.clamp((age - holdEnd) / (float) HydroSkyLanceEntity.FADE_OUT_TICKS, 0.0F, 1.0F);
                alpha = Mth.clamp(1.0F - fade * fade, 0.0F, 1.0F);
                scale *= (1.0F - fade * 0.25F);
            }
        }

        if (alpha <= 0.01F) {
            return;
        }

        model.vortex_ring.zRot = age * (age < plungeStart ? 0.24F : 0.55F);
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        int bodyArgb = (Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24) | 0xFFFFFF;
        int emArgb = (Mth.clamp((int) (alpha * 240.0F), 0, 255) << 24) | 0xA0F6FF;
        poseStack.pushPose();
        float embedCenterY = 2.55F * scale;
        poseStack.translate(0.0D, dropY + embedCenterY, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.scale(-scale, -scale, scale);
        VertexConsumer vc = buffer.getBuffer(alpha < 0.99F ? TeyvatVfxRenderTypes.vfxTranslucentNoDepth(TEX) : RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, ((bodyArgb >> 16) & 0xFF) / 255.0F, ((bodyArgb >> 8) & 0xFF) / 255.0F, (bodyArgb & 0xFF) / 255.0F, ((bodyArgb >>> 24) & 0xFF) / 255.0F);
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emArgb >> 16) & 0xFF) / 255.0F, ((emArgb >> 8) & 0xFF) / 255.0F, (emArgb & 0xFF) / 255.0F, ((emArgb >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
