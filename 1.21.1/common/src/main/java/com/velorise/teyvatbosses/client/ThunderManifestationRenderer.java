package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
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

/** Renderer for Boss #8 {@link ThunderManifestationEntity} with 15 Blockbench clips & velocity tilt. */
public class ThunderManifestationRenderer extends EntityRenderer<ThunderManifestationEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.thunder_manifestation_theme");

    private static final float BLEND_DURATION_SEC = 0.25F;

    private static final class BlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastStateSec;
        float smoothTilt;
        float clipTimeSec;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
    }

    private final Map<ThunderManifestationEntity, BlendState> blendStates = new WeakHashMap<>();
    private final ThunderManifestationModel<ThunderManifestationEntity> bodyModel;
    private final ThunderManifestationModel<ThunderManifestationEntity> emissiveModel;

    public ThunderManifestationRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION));
        this.emissiveModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(ThunderManifestationEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(ThunderManifestationEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != ThunderManifestationEntity.STATE_DORMANT
                && entity.getAnimState() != ThunderManifestationEntity.STATE_DEATH_COLLAPSE;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != ThunderManifestationEntity.STATE_DORMANT
                        && entity.getAnimState() != ThunderManifestationEntity.STATE_DEATH_COLLAPSE);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = clientSec;
            b.lastAnimState = animState;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }
        boolean isLoopClip = (animState == ThunderManifestationEntity.STATE_HOVER_IDLE
                || animState == ThunderManifestationEntity.STATE_DORMANT);
        float stateSec = isLoopClip ? clientSec : bst.clipTimeSec;

        // Forward aerodynamic tilt when drifting/gliding in hover_idle so movement feels alive
        double hSpd = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        float desiredTilt = (entity.getAnimState() == ThunderManifestationEntity.STATE_HOVER_IDLE)
                ? Mth.clamp((float) hSpd * 48.0F, 0.0F, 18.0F)
                : 0.0F;
        bst.smoothTilt = Mth.lerp(Math.min(1.0F, bdt * 8.0F), bst.smoothTilt, desiredTilt);

        triggerCameraShake(entity, bst);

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
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("thunder_manifestation", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prev = BedrockAnimationLoader.getClip("thunder_manifestation", bst.prevClip);
            if (prev != null) BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, prev, bst.prevTimeSec, 1.0F - blend, true);
            if (clip != null) BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, clip, stateSec, blend, false);
        } else {
            bst.prevClip = null;
            if (clip != null) BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        emissiveModel.copyPoseFrom(bodyModel);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (bst.smoothTilt > 0.1F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(bst.smoothTilt));
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 0xFFFFFFFF);

        float pulse = entity.isEnraged()
                ? 0.85F + 0.15F * Mth.sin(clientSec * 10.0F)
                : 0.72F + 0.20F * Mth.sin(clientSec * 4.0F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 110, 255);
        int rgb = entity.isEnraged() ? 0xFF77FF : 0xFFFFFF;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (alpha << 24) | rgb);
        poseStack.popPose();

        renderTelegraphs(entity, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderTelegraphs(ThunderManifestationEntity entity, float partialTicks,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey + 0.14D;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();
        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());

        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && ticks <= 20.0F) {
            drawVioletCircle(poseStack, lvc, ox, oy, oz, 9.0F, Mth.clamp(ticks / 20.0F, 0.0F, 1.0F));
        } else if (st == ThunderManifestationEntity.STATE_HOMING_CAGE_CAST && ticks <= 24.0F) {
            drawVioletCircle(poseStack, lvc, ox, oy, oz, 2.8F, Mth.clamp(ticks / 24.0F, 0.0F, 1.0F));
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB
                && (ticks <= 15.0F || (ticks >= 38.0F && ticks <= 53.0F))) {
            float prog = (ticks <= 15.0F) ? Mth.clamp(ticks / 14.0F, 0.0F, 1.0F) : Mth.clamp((ticks - 38.0F) / 14.0F, 0.0F, 1.0F);
            drawVioletLane(poseStack, lvc, ox, oy, oz, lockedYaw, 3.2F, 20.0F, prog);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && ticks >= 10.0F && ticks <= 67.0F) {
            float local = (ticks - 10.0F) % 12.0F;
            if (local <= 8.5F) {
                drawVioletCircle(poseStack, lvc, ox, oy, oz, 3.6F, Mth.clamp(local / 8.0F, 0.0F, 1.0F));
            }
        }
    }

    private static void drawVioletCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz, float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.1F, radius - 0.30F);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.01F, s0 * rIn).setColor(210, 95, 255, 225);
            vc.addVertex(mat, c1 * rIn, 0.01F, s1 * rIn).setColor(210, 95, 255, 225);
            vc.addVertex(mat, c1 * radius, 0.01F, s1 * radius).setColor(210, 95, 255, 225);
            vc.addVertex(mat, c0 * radius, 0.01F, s0 * radius).setColor(210, 95, 255, 225);
            vc.addVertex(mat, c0 * 0.1F, 0.015F, s0 * 0.1F).setColor(180, 70, 255, 85);
            vc.addVertex(mat, c1 * 0.1F, 0.015F, s1 * 0.1F).setColor(180, 70, 255, 85);
            vc.addVertex(mat, c1 * fillR, 0.015F, s1 * fillR).setColor(225, 130, 255, 115);
            vc.addVertex(mat, c0 * fillR, 0.015F, s0 * fillR).setColor(225, 130, 255, 115);
        }
        poseStack.popPose();
    }

    private static void drawVioletLane(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                       float yaw, float halfW, float len, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(0.8F, len * progress);
        vc.addVertex(mat, -halfW, 0.01F, 0.0F).setColor(190, 75, 255, 70);
        vc.addVertex(mat,  halfW, 0.01F, 0.0F).setColor(190, 75, 255, 70);
        vc.addVertex(mat,  halfW, 0.01F, -len).setColor(190, 75, 255, 70);
        vc.addVertex(mat, -halfW, 0.01F, -len).setColor(190, 75, 255, 70);
        vc.addVertex(mat, -halfW, 0.02F, 0.0F).setColor(230, 120, 255, 145);
        vc.addVertex(mat,  halfW, 0.02F, 0.0F).setColor(230, 120, 255, 145);
        vc.addVertex(mat,  halfW, 0.02F, -curL).setColor(230, 120, 255, 170);
        vc.addVertex(mat, -halfW, 0.02F, -curL).setColor(230, 120, 255, 170);
        poseStack.popPose();
    }

    private static void triggerCameraShake(ThunderManifestationEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && t == 22) {
            BossCameraShake.triggerHitstop(pos, 3, 0.70F, 30.0D);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && t == 26) {
            BossCameraShake.triggerHitstop(pos, 3, 0.68F, 28.0D);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB && t == 14) {
            BossCameraShake.triggerAt(pos, 0.40F, 26.0D);
        } else if (st == ThunderManifestationEntity.STATE_DEATH_COLLAPSE && t == 20) {
            BossCameraShake.triggerAt(pos, 0.60F, 32.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
    }
}
