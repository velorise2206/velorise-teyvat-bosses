package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderFeatherPlumeModel;
import com.velorise.teyvatbosses.entity.ThunderFeatherPlumeEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Renders sculpted 3D Electro Feather Plume dart + glowing magenta-lavender trailing energy streak. */
public class ThunderFeatherPlumeRenderer extends EntityRenderer<ThunderFeatherPlumeEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_feather_plume.png");
    private static final ResourceLocation EM = TeyvatBossesConstants.id("textures/entity/thunder_feather_plume_emissive.png");
    private final ThunderFeatherPlumeModel<ThunderFeatherPlumeEntity> model;

    public ThunderFeatherPlumeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderFeatherPlumeModel<>(ctx.bakeLayer(ThunderFeatherPlumeModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderFeatherPlumeEntity e) { return TEX; }

    @Override
    public void render(ThunderFeatherPlumeEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int bodyLight = LightTexture.pack(Math.max(13, LightTexture.block(packedLight)), Math.max(13, LightTexture.sky(packedLight)));
        poseStack.pushPose();
        Vec3 v = entity.getDeltaMovement();
        if (v.lengthSqr() > 1.0E-4D) {
            float yDeg = (float) Math.toDegrees(Math.atan2(v.x, v.z));
            float pDeg = (float) Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z)));
            poseStack.mulPose(Axis.YP.rotationDegrees(yDeg));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pDeg));
        }

        // Pass 1 & 2: Sculpted 3D feather dart (backface-culled diffuse + fullbright emissive)
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.0D, 0.0D);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(TEX));
        model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM));
        model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();

        // Pass 3: Tapered crossed magenta-lavender plasma streak trailing behind the dart (Genshin 00:56)
        VertexConsumer tvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
        Matrix4f mat = poseStack.last().pose();
        float w = 0.24F;
        float zHead = -0.35F;
        float zTail = -2.45F;
        // Horizontal ribbon
        tvc.addVertex(mat, -w, 0.0F, zHead).setColor(252, 210, 255, 225);
        tvc.addVertex(mat, w, 0.0F, zHead).setColor(252, 210, 255, 225);
        tvc.addVertex(mat, 0.03F, 0.0F, zTail).setColor(175, 65, 255, 0);
        tvc.addVertex(mat, -0.03F, 0.0F, zTail).setColor(175, 65, 255, 0);
        // Vertical ribbon
        tvc.addVertex(mat, 0.0F, -w, zHead).setColor(252, 210, 255, 225);
        tvc.addVertex(mat, 0.0F, w, zHead).setColor(252, 210, 255, 225);
        tvc.addVertex(mat, 0.0F, 0.03F, zTail).setColor(175, 65, 255, 0);
        tvc.addVertex(mat, 0.0F, -0.03F, zTail).setColor(175, 65, 255, 0);

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
