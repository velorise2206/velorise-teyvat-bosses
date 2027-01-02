package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.CryoIcicleProjectile;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Multi-layered 3D Cryo Crystal Lance renderer with custom crystalline texture,
 * fullbright faceted outer shell, inner white-cyan emissive core, and spinning frost stabilizer fins.
 */
public class CryoIcicleRenderer extends EntityRenderer<CryoIcicleProjectile> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_icicle.png");

    public CryoIcicleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            CryoIcicleProjectile entity,
            float yaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        poseStack.pushPose();
        float yRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        float spin = (entity.tickCount + partialTicks) * 22.0F;

        poseStack.mulPose(Axis.YP.rotationDegrees(yRot - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(xRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(spin));

        // 1. Textured 6-sided crystalline lance body (backface-culled outward CCW eliminates thin-tip Z-fighting)
        VertexConsumer tvc = bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m = pose.pose();

        float front = 0.78F;
        float midX = 0.08F;
        float back = -0.52F;
        float r = 0.18F;
        int sides = 6;

        for (int i = 0; i < sides; i++) {
            double a0 = (Math.PI * 2.0D * i) / sides;
            double a1 = (Math.PI * 2.0D * (i + 1)) / sides;
            float y0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r;
            float y1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
            float u0 = (float) i / sides;
            float u1 = (float) (i + 1) / sides;

            // Front razor tip
            addVert(tvc, pose, m, midX, y0, z0, u0, 0.55F, 0.3F, y0, z0, 0xFFE6FAFF);
            addVert(tvc, pose, m, midX, y1, z1, u1, 0.55F, 0.3F, y1, z1, 0xFFE6FAFF);
            addVert(tvc, pose, m, front, 0.0F, 0.0F, (u0 + u1) * 0.5F, 0.0F, 1.0F, 0.0F, 0.0F, 0xFFFFFFFF);
            addVert(tvc, pose, m, front, 0.0F, 0.0F, (u0 + u1) * 0.5F, 0.0F, 1.0F, 0.0F, 0.0F, 0xFFFFFFFF);

            // Rear tapered tail
            addVert(tvc, pose, m, midX, y1, z1, u1, 0.55F, -0.3F, y1, z1, 0xFFB4E8FF);
            addVert(tvc, pose, m, midX, y0, z0, u0, 0.55F, -0.3F, y0, z0, 0xFFB4E8FF);
            addVert(tvc, pose, m, back, 0.0F, 0.0F, (u0 + u1) * 0.5F, 1.0F, -1.0F, 0.0F, 0.0F, 0xFF70C8FF);
            addVert(tvc, pose, m, back, 0.0F, 0.0F, (u0 + u1) * 0.5F, 1.0F, -1.0F, 0.0F, 0.0F, 0xFF70C8FF);
        }

        // 2. Outer crystalline frost aura shell + 4 separate non-intersecting outer wing fins (UV-mapped pixel plasma)
        VertexConsumer lvc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        float auraFront = front + 0.045F;
        float auraBack = back - 0.045F;
        float auraR = r * 1.18F;
        for (int i = 0; i < 6; i++) {
            double a0 = (Math.PI * 2.0D * i) / 6;
            double a1 = (Math.PI * 2.0D * (i + 1)) / 6;
            float y0 = (float) Math.cos(a0) * auraR, z0 = (float) Math.sin(a0) * auraR;
            float y1 = (float) Math.cos(a1) * auraR, z1 = (float) Math.sin(a1) * auraR;
            // Front aura cone
            GenshinVfxHelper.vfxVertex(lvc, m, midX, y0, z0, 0.5F, 0.0F, 135, 228, 255, 115);
            GenshinVfxHelper.vfxVertex(lvc, m, midX, y1, z1, 0.5F, 1.0F, 135, 228, 255, 115);
            GenshinVfxHelper.vfxVertex(lvc, m, auraFront, 0.0F, 0.0F, 0.0F, 0.5F, 235, 253, 255, 165);
            GenshinVfxHelper.vfxVertex(lvc, m, auraFront, 0.0F, 0.0F, 0.0F, 0.5F, 235, 253, 255, 165);
            // Rear aura cone
            GenshinVfxHelper.vfxVertex(lvc, m, midX, y1, z1, 0.5F, 1.0F, 115, 212, 255, 105);
            GenshinVfxHelper.vfxVertex(lvc, m, midX, y0, z0, 0.5F, 0.0F, 115, 212, 255, 105);
            GenshinVfxHelper.vfxVertex(lvc, m, auraBack, 0.0F, 0.0F, 1.0F, 0.5F, 60, 175, 255, 85);
            GenshinVfxHelper.vfxVertex(lvc, m, auraBack, 0.0F, 0.0F, 1.0F, 0.5F, 60, 175, 255, 85);
        }

        // 4 orthogonal outer frost stabilizer fins (start strictly outside rear cone r_in = 0.145F)
        float finIn = 0.145F;
        float finOut = 0.35F;
        float[] dirY = { 1.0F, -1.0F, 0.0F, 0.0F };
        float[] dirZ = { 0.0F, 0.0F, 1.0F, -1.0F };
        for (int i = 0; i < 4; i++) {
            float dy = dirY[i], dz = dirZ[i];
            GenshinVfxHelper.vfxVertex(lvc, m, -0.14F, dy * finIn, dz * finIn, 0.0F, 0.5F, 200, 244, 255, 215);
            GenshinVfxHelper.vfxVertex(lvc, m, -0.44F, dy * finOut, dz * finOut, 0.55F, 0.0F, 95, 210, 255, 195);
            GenshinVfxHelper.vfxVertex(lvc, m, -0.56F, dy * (finIn + 0.07F), dz * (finIn + 0.07F), 1.0F, 0.5F, 60, 175, 255, 145);
            GenshinVfxHelper.vfxVertex(lvc, m, -0.44F, dy * finIn, dz * finIn, 0.55F, 1.0F, 130, 224, 255, 170);
        }

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static void addVert(VertexConsumer vc, PoseStack.Pose pose, Matrix4f m,
                                float x, float y, float z, float u, float v,
                                float nx, float ny, float nz, int argb) {
        vc.vertex(m, x, y, z)
                .color(argb)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), nx, ny, nz).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(CryoIcicleProjectile entity) {
        return TEXTURE;
    }
}
