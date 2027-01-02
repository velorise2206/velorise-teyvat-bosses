package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.WindCurrentEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders Genshin-style Updraft Wind Currents using a UV-scrolling cylindrical
 * pixel wind column ({@code vfx_anemo_stream.png}) and ascending textured gust rings ({@code vfx_ring_thin.png}).
 */
public class WindCurrentRenderer extends EntityRenderer<WindCurrentEntity> {
    private static final ResourceLocation TEX = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");

    public WindCurrentRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(WindCurrentEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float t = entity.tickCount + partialTicks;
        float r = entity.getRadius();
        float h = entity.getColumnHeight();
        int maxLife = entity.getMaxLife();
        float fade = t < 15.0F ? t / 15.0F : (t > maxLife - 20.0F ? Math.max(0.0F, (maxLife - t) / 20.0F) : 1.0F);
        Matrix4f m = poseStack.last().pose();

        // 1. UV-scrolling cylindrical rising wind stream column
        VertexConsumer streamVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_STREAM_TEX));
        int segs = 14;
        float vScroll = t * 0.085F; // scrolls upward visually (top UV -> bottom UV)
        float rad = r * 0.78F;
        for (int i = 0; i < segs; i++) {
            float u0 = (float) i / segs * 2.0F;
            float u1 = (float) (i + 1) / segs * 2.0F;
            float a0 = (float) (Math.PI * 2.0D * i / segs + t * 0.03F);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs + t * 0.03F);
            float x0 = Mth.cos(a0) * rad, z0 = Mth.sin(a0) * rad;
            float x1 = Mth.cos(a1) * rad, z1 = Mth.sin(a1) * rad;
            GenshinVfxHelper.vfxVertex(streamVc, m, x0, 0.05F, z0, u0, 2.0F + vScroll, 130, 255, 232, (int) (185 * fade));
            GenshinVfxHelper.vfxVertex(streamVc, m, x1, 0.05F, z1, u1, 2.0F + vScroll, 130, 255, 232, (int) (185 * fade));
            GenshinVfxHelper.vfxVertex(streamVc, m, x1, h, z1, u1, vScroll, 225, 255, 248, (int) (85 * fade));
            GenshinVfxHelper.vfxVertex(streamVc, m, x0, h, z0, u0, vScroll, 225, 255, 248, (int) (85 * fade));
        }

        // 2. Ground base ring + 3 ascending textured wind rings
        VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        GenshinVfxHelper.drawTexturedFlatRing(ringVc, m, 0.08F, r * 0.96F, t * 0.06F, 125, 250, 224, (int) (175 * fade));
        for (int i = 0; i < 3; i++) {
            float frac = ((t * 0.045F) + i / 3.0F) % 1.0F;
            float y = frac * h;
            float rr = r * (0.72F + 0.22F * Mth.sin(frac * Mth.PI));
            int al = (int) (195 * fade * Mth.sin(frac * Mth.PI));
            GenshinVfxHelper.drawTexturedFlatRing(ringVc, m, y, rr, -t * 0.10F + i, 185, 255, 242, al);
        }

        super.render(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WindCurrentEntity entity) {
        return TEX;
    }
}
