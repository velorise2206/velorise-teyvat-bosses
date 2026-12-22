package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.JadeplumeSporeModel;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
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
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        model.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emColor >> 16) & 0xFF) / 255.0F, ((emColor >> 8) & 0xFF) / 255.0F, (emColor & 0xFF) / 255.0F, ((emColor >>> 24) & 0xFF) / 255.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
