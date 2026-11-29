package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.entity.ThunderWallEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Renders Wall of Lightning using twin {@link ThunderCagePillarModel} posts + glowing Electro curtain. */
public class ThunderWallRenderer extends EntityRenderer<ThunderWallEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_emissive.png");
    private final ThunderCagePillarModel<ThunderWallEntity> model;

    public ThunderWallRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderCagePillarModel<>(ctx.bakeLayer(ThunderCagePillarModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderWallEntity e) { return TEX; }

    @Override
    public void render(ThunderWallEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EM, false));
        for (double zOff : new double[]{-2.2D, 2.2D}) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.0D, zOff);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }

        // Translucent Electro barrier curtain between the two posts
        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());
        Matrix4f mat = poseStack.last().pose();
        lvc.addVertex(mat, 0.0F, 0.2F, -2.2F).setColor(175, 72, 255, 165);
        lvc.addVertex(mat, 0.0F, 0.2F,  2.2F).setColor(175, 72, 255, 165);
        lvc.addVertex(mat, 0.0F, 3.8F,  2.2F).setColor(235, 160, 255, 165);
        lvc.addVertex(mat, 0.0F, 3.8F, -2.2F).setColor(235, 160, 255, 165);

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
