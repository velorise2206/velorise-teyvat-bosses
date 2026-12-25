package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.JadeplumeSporeModel;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Renders {@link JadeplumeSporeProjectileEntity} using the tri-form {@link JadeplumeSporeModel}
 * paired with smooth circular Dendro orb halos, orbiting leaf petals, and comet trails.
 */
public class JadeplumeSporeProjectileRenderer extends EntityRenderer<JadeplumeSporeProjectileEntity> {
    private static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_spore_3d.png");
    private static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_spore_3d_emissive.png");
    private static final ResourceLocation DENDRO_ORB_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_spore_orb.png");
    private static final ResourceLocation DENDRO_LEAF_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_leaf_petal.png");

    private final JadeplumeSporeModel model;

    public JadeplumeSporeProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new JadeplumeSporeModel(ctx.bakeLayer(JadeplumeSporeModel.LAYER_LOCATION));
        this.shadowRadius = 0.22F;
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
        boolean planted = entity.isPlanted();
        boolean leafDart = !scorched && (entity.isLeafDart() || entity.isOrbital());

        Vec3 vel = entity.getDeltaMovement();
        poseStack.pushPose();
        if (planted) {
            float prog = Mth.clamp((float) entity.getPlantedTicks() / (float) JadeplumeSporeProjectileEntity.MAX_PLANTED_TICKS, 0.0F, 1.0F);
            float beat = 1.0F + 0.14F * Mth.sin(ageTicks * (0.28F + prog * 0.45F));
            poseStack.translate(0.0D, 0.36D * beat, 0.0D);
            float podScale = 0.48F * beat;
            poseStack.scale(-podScale, -podScale, podScale);
            model.configurePose(true, false, ageTicks * 0.35F);
        } else {
            poseStack.translate(0.0D, 0.28D, 0.0D);
            if (!scorched && vel.lengthSqr() > 1.0E-4D) {
                float yawDeg = (float) Math.toDegrees(Math.atan2(vel.x, vel.z));
                float pitchDeg = (float) Math.toDegrees(Math.atan2(vel.y, Math.hypot(vel.x, vel.z)));
                poseStack.mulPose(Axis.YP.rotationDegrees(yawDeg));
                poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
            }
            // Model coordinates are authored at 2x resolution for crisp alpha-cutout leaf detail.
            float scale = scorched ? 0.41F : (leafDart ? 0.46F : 0.33F);
            poseStack.scale(-scale, -scale, scale);
            model.configurePose(scorched, leafDart, ageTicks);
        }

        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.renderToBuffer(poseStack, bodyVc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        float pulse = 0.80F + 0.20F * Mth.sin(ageTicks * (scorched ? 0.55F : 0.36F));
        int emAlpha = Mth.clamp((int) (pulse * 255.0F), 155, 255);
        float ea = emAlpha / 255.0F;
        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
        model.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, ea);

        poseStack.popPose();

        Entity owner = entity.getOwner();
        boolean energized = (owner instanceof JadeplumeTerrorshroomEntity boss
                && boss.getElementalState() == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED)
                || (owner instanceof JadeplumeMountEntity mount && mount.isOverdriveActive());

        double cy = 0.28D;
        double speed = vel.length();

        if (planted) {
            float prog = Mth.clamp((float) entity.getPlantedTicks() / (float) JadeplumeSporeProjectileEntity.MAX_PLANTED_TICKS, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, 0.0D, 0.05D, 0.0D, 3.8F, prog);
            int gr = (int) Mth.lerp(prog, 145.0F, 255.0F);
            int gg = (int) Mth.lerp(prog, 255.0F, 175.0F);
            int gb = (int) Mth.lerp(prog, 95.0F, 55.0F);
            VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 0.36D, 0.0D,
                    0.56F + 0.22F * prog + 0.10F * Mth.sin(ageTicks * (0.28F + prog * 0.45F)),
                    ageTicks * 3.5F, gr, gg, gb, 185);
            if (prog >= 0.55F) {
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.45D, 0.0D,
                        0.42F + 0.24F * (prog - 0.55F), -ageTicks * 12.0F, 255, 230, 120, 225);
            }
        } else if (scorched) {
            VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, cy, 0.0D,
                    0.48F * (0.92F + 0.12F * Mth.sin(ageTicks * 0.55F)), ageTicks * 5.0F,
                    255, 150, 48, 195);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, cy, 0.0D,
                    0.32F, -ageTicks * 7.5F,
                    255, 220, 130, 215);
            if (speed > 0.08D) {
                Vec3 backDir = vel.scale(-1.0D / speed);
                double trailLen = Mth.clamp((float) (speed * 2.0D), 0.55F, 1.25F);
                Vec3 headPos = new Vec3(0.0D, cy, 0.0D);
                VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen)),
                        0.16F, ageTicks * 0.20F, 255, 145, 45, 175);
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen * 0.55D)),
                        0.07F, ageTicks * 0.26F, 255, 232, 165, 220);
            }
        } else if (leafDart) {
            int dr = energized ? 245 : 230;
            int dg = 255;
            int db = energized ? 105 : 95;
            VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, cy, 0.0D,
                    0.30F, ageTicks * 9.0F, dr, dg, db, 185);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, cy, 0.0D,
                    0.42F, ageTicks * 12.0F, 255, 245, 115, 238);
            if (speed > 0.08D) {
                Vec3 backDir = vel.scale(-1.0D / speed);
                double trailLen = Mth.clamp((float) (speed * 3.2D), 1.15F, 2.80F);
                Vec3 headPos = new Vec3(0.0D, cy, 0.0D);
                VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen)),
                        0.17F, ageTicks * 0.26F, dr, dg, db, 200);
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen * 0.68D)),
                        0.08F, ageTicks * 0.34F, 255, 245, 115, 245);
            }
        } else {
            // Smooth circular glowing golden-yellow Dendro Spore Orb + 2 orbiting billboard leaf petals
            int or = energized ? 210 : 185;
            int og = 255;
            int ob = energized ? 85 : 85;
            float orbPulse = 0.92F + 0.12F * Mth.sin(ageTicks * 0.48F);

            VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, cy, 0.0D,
                    0.56F * orbPulse, ageTicks * 4.5F, or, og, ob, 165);
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, cy, 0.0D,
                    0.38F * orbPulse, -ageTicks * 6.5F, 255, 238, 85, 235);
            GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, cy, 0.0D,
                    0.22F, ageTicks * 8.0F, 255, 252, 195, 250);

            VertexConsumer leafVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_LEAF_TEX));
            for (int i = 0; i < 2; i++) {
                float ang = ageTicks * 0.24F + i * (float) Math.PI;
                double lx = Math.cos(ang) * 0.34D;
                double ly = cy + Math.sin(ang * 1.5F) * 0.10D;
                double lz = Math.sin(ang) * 0.34D;
                GenshinVfxHelper.drawBillboardFlare(poseStack, leafVc, lx, ly, lz,
                        0.13F, ang * Mth.RAD_TO_DEG + 45.0F, 175, 255, 125, 220);
            }

            if (speed > 0.08D) {
                Vec3 backDir = vel.scale(-1.0D / speed);
                double trailLen = Mth.clamp((float) (speed * 2.1D), 0.65F, 1.55F);
                Vec3 headPos = new Vec3(0.0D, cy, 0.0D);
                VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen)),
                        0.13F, ageTicks * 0.18F, or, og, ob, 165);
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, headPos, headPos.add(backDir.scale(trailLen * 0.58D)),
                        0.055F, ageTicks * 0.24F, 252, 255, 218, 215);
            }
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
