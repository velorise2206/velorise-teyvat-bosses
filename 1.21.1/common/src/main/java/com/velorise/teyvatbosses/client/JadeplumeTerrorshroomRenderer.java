package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #7 {@link JadeplumeTerrorshroomEntity}:
 * <ul>
 *   <li>Uses {@link JadeplumeTerrorshroomModel} ({@code main} with {@code entityCutoutNoCull} for crisp
 *       two-sided alpha-cutout lotus feathers + {@code emissive} glowing layer).</li>
 *   <li>Drives all 11 clips directly from {@code animations/jadeplume_terrorshroom.bbmodel}
 *       with smooth 0.28s crossfades via {@link BedrockAnimationLoader}.</li>
 *   <li>Renders Dendro/Activated/Scorched ground danger telegraphs and updates {@link BossMusicManager}.</li>
 * </ul>
 */
public class JadeplumeTerrorshroomRenderer extends EntityRenderer<JadeplumeTerrorshroomEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme");

    private static final float BLEND_DURATION_SEC = 0.28F;

    private static final class BlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastStateSec;
    }

    private final Map<JadeplumeTerrorshroomEntity, BlendState> blendStates = new WeakHashMap<>();
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> bodyModel;
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> emissiveModel;

    public JadeplumeTerrorshroomRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.emissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.9F;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeTerrorshroomEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(JadeplumeTerrorshroomEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float stateSec = (entity.getStateTicks() + partialTicks) / 20.0F;
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = stateSec;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.15F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        if (!targetClip.equals(bst.curClip)) {
            bst.prevClip = bst.curClip;
            bst.prevTimeSec = bst.lastStateSec;
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
        } else if (bst.prevClip != null) {
            bst.prevTimeSec += bdt;
        }
        bst.lastStateSec = stateSec;

        float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / BLEND_DURATION_SEC, 0.0F, 1.0F);
        float blend = rawBlend * rawBlend * (3.0F - 2.0F * rawBlend);

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prevClip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", bst.prevClip);
            if (prevClip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, prevClip, bst.prevTimeSec, 1.0F - blend, false);
            }
            if (clip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, clip, stateSec, blend, false);
            }
        } else {
            bst.prevClip = null;
            if (clip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, clip, stateSec, 1.0F, false);
            }
        }
        emissiveModel.copyPoseFrom(bodyModel);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 0xFFFFFFFF);

        // State-reactive pulsing emissive glow (Normal gold-emerald, Activated neon-lime, Scorched fiery-amber)
        int el = entity.getElementalState();
        float pulse = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED)
                ? 0.85F + 0.15F * Mth.sin(clientSec * 9.0F)
                : 0.65F + 0.22F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 95, 255);
        int rgb = switch (el) {
            case JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED -> 0xD8FF88;
            case JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED  -> 0xFF9844;
            default -> 0xFFFFFF;
        };
        int emissiveColor = (alpha << 24) | rgb;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emissiveColor);
        poseStack.popPose();

        renderTelegraphs(entity, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderTelegraphs(JadeplumeTerrorshroomEntity entity, float partialTicks,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey;
        double oz = tele.z - ez;

        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());
        if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && ticks <= 40.0F) {
            drawCircle(poseStack, lvc, ox, oy + 0.06D, oz, 8.8F, Mth.clamp(ticks / 39.0F, 0.0F, 1.0F), 112, 232, 78);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && ticks >= 40.0F && ticks <= 55.0F) {
            drawCircle(poseStack, lvc, 0.0D, 0.06D, 0.0D, 6.8F, Mth.clamp((ticks - 40.0F) / 15.0F, 0.0F, 1.0F), 146, 240, 88);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && ticks <= 14.0F) {
            drawChargeLane(poseStack, lvc, entity.getSyncedTelegraphYaw(), 2.8F, 16.0F, Mth.clamp(ticks / 13.0F, 0.0F, 1.0F));
        }
    }

    private static void drawCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                   float radius, float progress, int r, int g, int b) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float fillR = Math.max(0.25F, radius * progress);
        int fillA = (int) (70 + 90 * progress);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float rIn = Math.max(0.1F, radius - 0.35F);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, 200);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, 200);
            vc.addVertex(mat, c1 * radius, 0.0F, s1 * radius).setColor(246, 236, 118, 210);
            vc.addVertex(mat, c0 * radius, 0.0F, s0 * radius).setColor(246, 236, 118, 210);
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(r, g, b, fillA / 2);
            vc.addVertex(mat, c0 * fillR, 0.01F, s0 * fillR).setColor(r, g, b, fillA);
            vc.addVertex(mat, c1 * fillR, 0.01F, s1 * fillR).setColor(r, g, b, fillA);
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(r, g, b, fillA / 2);
        }
        poseStack.popPose();
    }

    private static void drawChargeLane(PoseStack poseStack, VertexConsumer vc, float bodyYaw,
                                       float halfWidth, float length, float progress) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.06D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(1.0F, length * progress);
        int fillA = (int) (80 + 100 * progress);
        vc.addVertex(mat, -halfWidth, 0.0F, 0.0F).setColor(172, 255, 78, 120);
        vc.addVertex(mat,  halfWidth, 0.0F, 0.0F).setColor(172, 255, 78, 120);
        vc.addVertex(mat,  halfWidth, 0.0F, -length).setColor(224, 148, 255, 160);
        vc.addVertex(mat, -halfWidth, 0.0F, -length).setColor(224, 148, 255, 160);
        vc.addVertex(mat, -halfWidth * 0.85F, 0.015F, 0.0F).setColor(172, 255, 78, fillA);
        vc.addVertex(mat,  halfWidth * 0.85F, 0.015F, 0.0F).setColor(172, 255, 78, fillA);
        vc.addVertex(mat,  halfWidth * 0.85F, 0.015F, -curL).setColor(255, 248, 152, fillA);
        vc.addVertex(mat, -halfWidth * 0.85F, 0.015F, -curL).setColor(255, 248, 152, fillA);
        poseStack.popPose();
    }
}
