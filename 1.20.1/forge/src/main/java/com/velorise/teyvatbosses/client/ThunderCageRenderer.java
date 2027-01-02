package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderCagePillarModel;
import com.velorise.teyvatbosses.entity.ThunderCageEntity;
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
 * Renders Genshin-authentic 4-sided boxed Homing Thunder Cage:
 * 4 sleek corner anchor spires + 4 towering crackling Electro lightning walls +
 * dynamic procedural jagged lightning bolts across walls + glowing square floor frame.
 */
public class ThunderCageRenderer extends EntityRenderer<ThunderCageEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_0.png");
    private static final int ANIM_FRAMES = 8;
    private static final ResourceLocation[] TEX_FRAMES = new ResourceLocation[ANIM_FRAMES];
    private static final ResourceLocation[] EM_FRAMES = new ResourceLocation[ANIM_FRAMES];
    static {
        for (int i = 0; i < ANIM_FRAMES; i++) {
            TEX_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_" + i + ".png");
            EM_FRAMES[i] = TeyvatBossesConstants.id("textures/entity/thunder_cage_pillar_emissive_" + i + ".png");
        }
    }
    private static final ResourceLocation BOLT = TeyvatBossesConstants.id("textures/entity/thunder_lightning_bolt.png");
    private final ThunderCagePillarModel<ThunderCageEntity> model;

    public ThunderCageRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ThunderCagePillarModel<>(ctx.bakeLayer(ThunderCagePillarModel.LAYER_LOCATION));
    }

    @Override public ResourceLocation getTextureLocation(ThunderCageEntity e) { return TEX; }

    @Override
    public void render(ThunderCageEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTicks;
        float r = 2.15F;
        float[][] corners = {{-r, -r}, {r, -r}, {r, r}, {-r, r}};
        int bodyLight = LightTexture.pack(Math.max(12, LightTexture.block(packedLight)), Math.max(12, LightTexture.sky(packedLight)));

        int frame = ((int) (age * 0.65F)) % ANIM_FRAMES;
        // Pass 1: 4 corner anchor spires (backface-culled 8-frame diffuse)
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(TEX_FRAMES[frame]));
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.translate(corners[i][0], 0.0D, corners[i][1]);
            poseStack.mulPose(Axis.YP.rotationDegrees(i * 90.0F + 45.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, vc, bodyLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 2: 4 corner anchor spires (8-frame emissive)
        VertexConsumer em = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EM_FRAMES[frame]));
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.translate(corners[i][0], 0.0D, corners[i][1]);
            poseStack.mulPose(Axis.YP.rotationDegrees(i * 90.0F + 45.0F));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }

        // Pass 3: 4 towering crackling Electro lightning walls (double-sided)
        VertexConsumer bvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(BOLT));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        float h = 5.8F;
        float uShift = ((int) (age * 0.65F) % 4) * 0.25F;
        int alpha = Mth.clamp((int) ((0.82F + 0.18F * Mth.sin(age * 0.9F)) * 255.0F), 180, 255);
        for (int i = 0; i < 4; i++) {
            float x0 = corners[i][0], z0 = corners[i][1];
            float x1 = corners[(i + 1) % 4][0], z1 = corners[(i + 1) % 4][1];
            float u0 = uShift + i * 0.17F;
            float u1 = u0 + 1.0F;
            bvc.vertex(mat, x0, 0.05F, z0).color(255, 225, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x1, 0.05F, z1).color(255, 225, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x1, h, z1).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x0, h, z0).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();

            bvc.vertex(mat, x1, 0.05F, z1).color(255, 225, 255, alpha).uv(u1, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x0, 0.05F, z0).color(255, 225, 255, alpha).uv(u0, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x0, h, z0).color(245, 200, 255, alpha).uv(u0, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            bvc.vertex(mat, x1, h, z1).color(245, 200, 255, alpha).uv(u1, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        }

        // Pass 3b: Dynamic procedural jagged Electro bolts crackling along all 4 cage walls (Genshin 01:07-01:10)
        int seed = entity.tickCount / 2;
        for (int i = 0; i < 4; i++) {
            float x0 = corners[i][0], z0 = corners[i][1];
            float x1 = corners[(i + 1) % 4][0], z1 = corners[(i + 1) % 4][1];
            float yLow = 1.25F + 0.35F * Mth.sin(age * 0.45F + i);
            float yHigh = 4.25F + 0.45F * Mth.cos(age * 0.52F + i * 1.7F);
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                    x0, yLow, z0, x1, yHigh, z1,
                    0.09F, 0.24F, 5, seed * 7 + i, 0.92F);
            ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                    x0, yHigh, z0, x1, yLow, z1,
                    0.08F, 0.22F, 5, seed * 11 + i + 19, 0.78F);
            // 2 vertical jagged bolts per wall face
            for (float f : new float[]{0.32F, 0.68F}) {
                float mx = Mth.lerp(f, x0, x1);
                float mz = Mth.lerp(f, z0, z1);
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        mx, 0.1F, mz, mx, h, mz,
                        0.10F, 0.28F, 6, seed * 17 + i * 5 + (int) (f * 10), 0.88F);
            }
        }

        // Pass 4: Inazuma Electro Seal on cage floor + corner frame
        ElementalSigilRenderer.renderElementalSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                r * 1.05F, 0.03F, age * 0.05F, 198, 92, 255, 0.72F, false);
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        float rIn = r - 0.34F;
        for (int i = 0; i < 4; i++) {
            float x0 = corners[i][0], z0 = corners[i][1];
            float x1 = corners[(i + 1) % 4][0], z1 = corners[(i + 1) % 4][1];
            float ix0 = x0 * (rIn / r), iz0 = z0 * (rIn / r);
            float ix1 = x1 * (rIn / r), iz1 = z1 * (rIn / r);
            GenshinVfxHelper.vfxVertex(lvc, mat, ix0, 0.06F, iz0, 0.0F, 1.0F, 235, 165, 255, 230);
            GenshinVfxHelper.vfxVertex(lvc, mat, ix1, 0.06F, iz1, 1.0F, 1.0F, 235, 165, 255, 230);
            GenshinVfxHelper.vfxVertex(lvc, mat, x1, 0.06F, z1, 1.0F, 0.0F, 255, 225, 255, 245);
            GenshinVfxHelper.vfxVertex(lvc, mat, x0, 0.06F, z0, 0.0F, 0.0F, 255, 225, 255, 245);
        }

        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }
}
