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
        float smoothHorizSpeed;
        float walkCycleSec;
        float clipTimeSec;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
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
                && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_SUBDUED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                        && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_SUBDUED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();

        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = entity.getActiveAnimationClip();
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = clientSec;
            b.lastAnimState = animState;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;

        // Monotonic client-side timer eliminates 100% of server-sync DATA_STATE_TICKS jitter!
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }

        // Smoothly drive running stride animation when chasing/returning in STATE_IDLE instead of sliding
        double hSpeed = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        bst.smoothHorizSpeed = Mth.lerp(Math.min(1.0F, bdt * 10.0F), bst.smoothHorizSpeed, (float) hSpeed);
        boolean idleMoving = animState == JadeplumeTerrorshroomEntity.STATE_IDLE
                && bst.smoothHorizSpeed > 0.035F;
        String targetClip = idleMoving ? "walk" : entity.getActiveAnimationClip();
        if (idleMoving) {
            float pace = Mth.clamp(bst.smoothHorizSpeed * 4.2F, 0.70F, 1.75F);
            bst.walkCycleSec += bdt * pace;
        }
        float curClipTime = idleMoving ? bst.walkCycleSec : switch (animState) {
            case JadeplumeTerrorshroomEntity.STATE_IDLE -> clientSec;
            case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN, JadeplumeTerrorshroomEntity.STATE_SUBDUED ->
                    (bst.clipTimeSec < 1.20F) ? bst.clipTimeSec : (1.20F + ((bst.clipTimeSec - 1.20F) % 2.80F));
            default -> bst.clipTimeSec;
        };

        // Distance-attenuated cinematic camera shake on heavy boss impacts
        triggerCombatCameraShake(entity, bst);

        if (!targetClip.equals(bst.curClip)) {
            bst.prevClip = bst.curClip;
            bst.prevTimeSec = bst.lastStateSec;
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
        } else if (bst.prevClip != null) {
            bst.prevTimeSec += bdt;
        }
        bst.lastStateSec = curClipTime;

        float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / BLEND_DURATION_SEC, 0.0F, 1.0F);
        float blend = rawBlend * rawBlend * (3.0F - 2.0F * rawBlend);

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prevClip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", bst.prevClip);
            if (prevClip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, prevClip, bst.prevTimeSec, 1.0F - blend, true);
            }
            if (clip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, curClipTime, blend, false);
            }
        } else {
            bst.prevClip = null;
            if (clip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, curClipTime, 1.0F, false);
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
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emissiveColor);
        poseStack.popPose();

        renderTelegraphs(entity, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void triggerCombatCameraShake(JadeplumeTerrorshroomEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;

        Vec3 pos = entity.position();
        if (st == JadeplumeTerrorshroomEntity.STATE_SPAWN_ROAR && t == 22) {
            BossCameraShake.triggerAt(pos, 0.45F, 28.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && t == 90) {
            BossCameraShake.triggerHitstop(pos, 3, 0.65F, 24.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && (t == 96 || t == 104 || t == 112)) {
            BossCameraShake.triggerHitstop(pos, 2, 0.62F, 28.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && (t == 24 || t == 90)) {
            BossCameraShake.triggerAt(pos, 0.35F, 24.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_DEFEATED && t == 38) {
            BossCameraShake.triggerAt(pos, 0.55F, 28.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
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
        float lockedYaw = entity.getSyncedTelegraphYaw();

        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());
        if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && ticks <= 114.0F) {
            float prog = (ticks <= 96.0F) ? Mth.clamp(ticks / 96.0F, 0.0F, 1.0F) : 1.0F;
            drawWarningCircle(poseStack, lvc, ox, oy + 0.12D, oz, 8.8F, prog);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE) {
            if (ticks <= 18.0F) {
                drawWarningCircle(poseStack, lvc, ox, oy + 0.12D, oz, 6.2F, Mth.clamp(ticks / 18.0F, 0.0F, 1.0F));
            } else if (ticks >= 28.0F && ticks <= 48.0F) {
                drawWarningCone(poseStack, lvc, ox, oy + 0.12D, oz, lockedYaw, 5.8F, 75.0F, Mth.clamp((ticks - 28.0F) / 20.0F, 0.0F, 1.0F));
            } else if (ticks >= 58.0F && ticks <= 90.0F) {
                drawWarningCircle(poseStack, lvc, 0.0D, 0.12D, 0.0D, 6.8F, Mth.clamp((ticks - 58.0F) / 32.0F, 0.0F, 1.0F));
            }
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && (ticks <= 24.0F || (ticks >= 67.0F && ticks <= 90.0F))) {
            float prog = (ticks <= 24.0F) ? Mth.clamp(ticks / 24.0F, 0.0F, 1.0F) : Mth.clamp((ticks - 67.0F) / 23.0F, 0.0F, 1.0F);
            drawWarningLane(poseStack, lvc, ox, oy + 0.12D, oz, lockedYaw, 3.4F, 18.0F, prog);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && ticks <= 106.0F) {
            float prog;
            if (ticks <= 31.0F) {
                prog = Mth.clamp(ticks / 31.0F, 0.0F, 1.0F);
            } else if (ticks <= 55.0F) {
                prog = Mth.clamp((ticks - 31.0F) / 24.0F, 0.0F, 1.0F);
            } else if (ticks <= 80.0F) {
                prog = Mth.clamp((ticks - 55.0F) / 25.0F, 0.0F, 1.0F);
            } else {
                prog = Mth.clamp((ticks - 80.0F) / 25.0F, 0.0F, 1.0F);
            }
            drawWarningCone(poseStack, lvc, ox, oy + 0.12D, oz, lockedYaw, 5.8F, 95.0F, prog);
        }
    }

    private static void drawWarningCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                          float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 40;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.10F, radius - 0.34F);
        float leadIn = Math.max(0.10F, fillR - 0.26F);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            // Outer crisp red border ring
            addRingQuad(vc, mat, c0, s0, c1, s1, rIn, radius, 0.01F, 235, 28, 36, 225);
            // Faint full-area danger background
            addRingQuad(vc, mat, c0, s0, c1, s1, 0.10F, rIn, 0.0F, 200, 18, 24, 42);
            // Expanding inner warning fill
            addRingQuad(vc, mat, c0, s0, c1, s1, 0.10F, fillR, 0.015F, 255, 42, 48, 88);
            // Bright leading edge ring
            addRingQuad(vc, mat, c0, s0, c1, s1, leadIn, fillR, 0.025F, 255, 85, 78, 210);
        }
        poseStack.popPose();
    }

    private static void drawWarningCone(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                        float bodyYaw, float radius, float halfAngleDeg, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float halfRad = (float) Math.toRadians(halfAngleDeg);
        float fillR = Math.max(0.35F, radius * progress);
        float rIn = Math.max(0.10F, radius - 0.34F);
        float leadIn = Math.max(0.10F, fillR - 0.26F);
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.lerp(i / (float) segs, -halfRad, halfRad);
            float a1 = Mth.lerp((i + 1) / (float) segs, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            // Outer crisp red arc
            addRingQuad(vc, mat, x0, z0, x1, z1, rIn, radius, 0.01F, 235, 28, 36, 225);
            // Faint full-area danger sector
            addRingQuad(vc, mat, x0, z0, x1, z1, 0.10F, rIn, 0.0F, 200, 18, 24, 42);
            // Expanding inner warning wedge
            addRingQuad(vc, mat, x0, z0, x1, z1, 0.10F, fillR, 0.015F, 255, 42, 48, 88);
            // Bright leading edge arc
            addRingQuad(vc, mat, x0, z0, x1, z1, leadIn, fillR, 0.025F, 255, 85, 78, 210);
        }
        poseStack.popPose();
    }

    private static void drawWarningLane(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                        float bodyYaw, float halfWidth, float length, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(0.6F, length * progress);
        float b = 0.28F;
        // Faint full lane background
        vc.addVertex(mat, -halfWidth, 0.0F, 0.0F).setColor(200, 18, 24, 42);
        vc.addVertex(mat,  halfWidth, 0.0F, 0.0F).setColor(200, 18, 24, 42);
        vc.addVertex(mat,  halfWidth, 0.0F, -length).setColor(200, 18, 24, 42);
        vc.addVertex(mat, -halfWidth, 0.0F, -length).setColor(200, 18, 24, 42);
        // Left & right crisp red border strips
        vc.addVertex(mat, -halfWidth, 0.01F, 0.0F).setColor(235, 28, 36, 225);
        vc.addVertex(mat, -halfWidth + b, 0.01F, 0.0F).setColor(235, 28, 36, 225);
        vc.addVertex(mat, -halfWidth + b, 0.01F, -length).setColor(235, 28, 36, 225);
        vc.addVertex(mat, -halfWidth, 0.01F, -length).setColor(235, 28, 36, 225);

        vc.addVertex(mat, halfWidth - b, 0.01F, 0.0F).setColor(235, 28, 36, 225);
        vc.addVertex(mat, halfWidth, 0.01F, 0.0F).setColor(235, 28, 36, 225);
        vc.addVertex(mat, halfWidth, 0.01F, -length).setColor(235, 28, 36, 225);
        vc.addVertex(mat, halfWidth - b, 0.01F, -length).setColor(235, 28, 36, 225);
        // Far end crisp red border
        vc.addVertex(mat, -halfWidth, 0.01F, -length + b).setColor(235, 28, 36, 225);
        vc.addVertex(mat,  halfWidth, 0.01F, -length + b).setColor(235, 28, 36, 225);
        vc.addVertex(mat,  halfWidth, 0.01F, -length).setColor(235, 28, 36, 225);
        vc.addVertex(mat, -halfWidth, 0.01F, -length).setColor(235, 28, 36, 225);
        // Advancing charge progress fill
        vc.addVertex(mat, -halfWidth + b, 0.015F, 0.0F).setColor(255, 42, 48, 88);
        vc.addVertex(mat,  halfWidth - b, 0.015F, 0.0F).setColor(255, 42, 48, 88);
        vc.addVertex(mat,  halfWidth - b, 0.015F, -curL).setColor(255, 42, 48, 120);
        vc.addVertex(mat, -halfWidth + b, 0.015F, -curL).setColor(255, 42, 48, 120);
        // Bright leading edge bar
        float leadZ = Math.max(0.0F, curL - b);
        vc.addVertex(mat, -halfWidth + b, 0.025F, -leadZ).setColor(255, 85, 78, 210);
        vc.addVertex(mat,  halfWidth - b, 0.025F, -leadZ).setColor(255, 85, 78, 210);
        vc.addVertex(mat,  halfWidth - b, 0.025F, -curL).setColor(255, 85, 78, 210);
        vc.addVertex(mat, -halfWidth + b, 0.025F, -curL).setColor(255, 85, 78, 210);
        poseStack.popPose();
    }

    private static void addRingQuad(VertexConsumer vc, Matrix4f mat,
                                    float c0, float s0, float c1, float s1,
                                    float rIn, float rOut, float y,
                                    int r, int g, int b, int a) {
        vc.addVertex(mat, c0 * rIn,  y, s0 * rIn).setColor(r, g, b, a);
        vc.addVertex(mat, c1 * rIn,  y, s1 * rIn).setColor(r, g, b, a);
        vc.addVertex(mat, c1 * rOut, y, s1 * rOut).setColor(r, g, b, a);
        vc.addVertex(mat, c0 * rOut, y, s0 * rOut).setColor(r, g, b, a);
    }
}
