package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.JadeplumeSporeModel;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import net.minecraft.world.entity.Entity;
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
 * Renders {@link JadeplumeSporeProjectileEntity} using the baked 3D {@link JadeplumeSporeModel}
 * (Dendro Spore Orb with spinning leaf fins &amp; orbiting specks, or mushroom-shaped Scorched Spore Pod
 * with molten glowing gills, cracked cap veins, and spiraling flame embers).
 */
public class JadeplumeSporeProjectileRenderer extends EntityRenderer<JadeplumeSporeProjectileEntity> {
    private static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_spore_3d.png");
    private static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_spore_3d_emissive.png");

    private final JadeplumeSporeModel model;

    public JadeplumeSporeProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new JadeplumeSporeModel(ctx.bakeLayer(JadeplumeSporeModel.LAYER_LOCATION));
        this.shadowRadius = 0.30F;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeSporeProjectileEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(JadeplumeSporeProjectileEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float ageTicks = entity.tickCount + partialTicks;
        boolean scorched = entity.isScorched();

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.32D, 0.0D);

        Vec3 vel = entity.getDeltaMovement();
        if (!scorched && vel.lengthSqr() > 1.0E-4D) {
            float yawDeg = (float) Math.toDegrees(Math.atan2(vel.x, vel.z));
            float pitchDeg = (float) Math.toDegrees(Math.atan2(vel.y, Math.hypot(vel.x, vel.z)));
            poseStack.mulPose(Axis.YP.rotationDegrees(yawDeg));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
        }

        float scale = scorched ? 1.15F : 0.95F;
        poseStack.scale(-scale, -scale, scale);

        model.configurePose(scorched, ageTicks);

        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.renderToBuffer(poseStack, bodyVc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        float pulse = 0.78F + 0.22F * Mth.sin(ageTicks * (scorched ? 0.55F : 0.35F));
        int alpha = Mth.clamp((int) (pulse * 255.0F), 150, 255);
        int emColor = (alpha << 24) | 0xFFFFFF;
        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
        model.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emColor >> 16) & 0xFF) / 255.0F, ((emColor >> 8) & 0xFF) / 255.0F, (emColor & 0xFF) / 255.0F, ((emColor >>> 24) & 0xFF) / 255.0F);

        poseStack.popPose();

        // Genshin-style luminous star-flare core + scrolling comet ribbon trail
        Entity owner = entity.getOwner();
        boolean energized = (owner instanceof JadeplumeTerrorshroomEntity boss
                && boss.getElementalState() == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED)
                || (owner instanceof JadeplumeMountEntity mount && mount.isOverdriveActive());

        int fr = scorched ? 255 : (energized ? 195 : 115);
        int fg = scorched ? 155 : 255;
        int fb = scorched ? 45  : (energized ? 135 : 125);
        float flareSize = (scorched ? 0.68F : 0.56F) * (0.90F + 0.14F * Mth.sin(ageTicks * 0.55F));

        VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
        GenshinVfxHelper.drawBillboardFlare(
                poseStack, flareVc,
                0.0D, 0.32D, 0.0D,
                flareSize, ageTicks * (scorched ? 7.5F : 11.0F),
                fr, fg, fb, 215
        );
        GenshinVfxHelper.drawBillboardFlare(
                poseStack, flareVc,
                0.0D, 0.32D, 0.0D,
                flareSize * 0.52F, -ageTicks * 8.0F,
                250, 255, scorched ? 210 : 230, 235
        );

        double speed = vel.length();
        if (speed > 0.08D) {
            Vec3 backDir = vel.scale(-1.0D / speed);
            double trailLen = Mth.clamp((float) (speed * 2.35D), 0.75F, scorched ? 1.45F : 1.95F);
            Vec3 headPos = new Vec3(0.0D, 0.32D, 0.0D);
            Vec3 tailPos = headPos.add(backDir.scale(trailLen));
            VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
            GenshinVfxHelper.drawTexturedBeam(
                    poseStack, beamVc,
                    headPos, tailPos,
                    scorched ? 0.22F : 0.18F,
                    ageTicks * 0.18F,
                    fr, fg, fb, 185
            );
            GenshinVfxHelper.drawTexturedBeam(
                    poseStack, beamVc,
                    headPos, headPos.add(backDir.scale(trailLen * 0.60D)),
                    scorched ? 0.10F : 0.085F,
                    ageTicks * 0.24F,
                    245, 255, scorched ? 210 : 230, 225
            );
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
