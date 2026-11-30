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
import net.minecraft.world.phys.Vec3;

/** Renderer for {@link HydroSpearProjectileEntity} with spinning water-vortex collar and Enhanced scaling. */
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
        float s = entity.isEnhanced() ? 1.35F : 1.0F;
        model.vortex_ring.zRot = (entity.tickCount + partialTicks) * 0.45F;

        poseStack.pushPose();
        Vec3 v = entity.getDeltaMovement();
        if (v.lengthSqr() > 1.0E-4D) {
            float yDeg = (float) Math.toDegrees(Math.atan2(v.x, v.z));
            float pDeg = (float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z)));
            poseStack.mulPose(Axis.YP.rotationDegrees(yDeg));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pDeg));
        }
        poseStack.scale(-s, -s, s);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xE890F4FF);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
