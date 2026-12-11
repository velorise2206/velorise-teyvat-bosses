package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #9 {@link HydroTulpaEntity} driving all 10 synchronized Blockbench clips,
 * continuous snap-free procedural vortex spin, smooth 1.00x <-> 1.35x Enhanced scaling,
 * Genshin-style ground telegraphs, 3D Hydro slash waves, shockwave rings, siphon beam, and boss theme music.
 */
public class HydroTulpaRenderer extends EntityRenderer<HydroTulpaEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.hydro_tulpa_theme");

    private static final float BLEND_DURATION_SEC = 0.20F;

    private static final class BlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastStateSec;
        float clipTimeSec;
        float vortexAngleRad = 0.0F;
        float smoothEnhancedScale = 1.0F;
        float submergeProgress = 1.0F;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
    }

    private final Map<HydroTulpaEntity, BlendState> blendStates = new WeakHashMap<>();
    private final HydroTulpaModel<HydroTulpaEntity> bodyModel;
    private final HydroTulpaModel<HydroTulpaEntity> emissiveModel;

    public HydroTulpaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION));
        this.emissiveModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(HydroTulpaEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(HydroTulpaEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();
        float stateTicks = entity.getStateTicks() + partialTicks;

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = clientSec;
            b.lastAnimState = animState;
            b.smoothEnhancedScale = entity.isEnhanced() ? 1.35F : 1.0F;
            b.submergeProgress = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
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
        boolean isLoopClip = (animState == HydroTulpaEntity.STATE_IDLE || animState == HydroTulpaEntity.STATE_DORMANT);
        float stateSec = isLoopClip ? clientSec : bst.clipTimeSec;

        triggerCameraShake(entity, bst);

        // Render world-aligned Hydro Telegraphs & 3D Combat VFX first
        renderCombatVfx(entity, animState, stateTicks, bodyYaw, clientSec, partialTicks, poseStack, buffer);

        // Stay hidden underwater when dormant (after rendering dormant surface ripples)
        float targetSubmerge = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
        float submergeSpeed = (animState == HydroTulpaEntity.STATE_INTRO) ? 4.2F : 1.8F;
        bst.submergeProgress = Mth.lerp(Math.min(1.0F, bdt * submergeSpeed), bst.submergeProgress, targetSubmerge);
        if (animState == HydroTulpaEntity.STATE_DORMANT && bst.submergeProgress > 0.96F) {
            this.shadowRadius = 0.0F;
            return;
        }

        // Hide shadow when completely submerged mid-dive
        boolean hiddenInDive = (animState == HydroTulpaEntity.STATE_DIVE_TELEPORT && stateTicks > 12.0F && stateTicks < 24.0F);
        this.shadowRadius = hiddenInDive ? 0.0F : 1.8F * (1.0F - bst.submergeProgress);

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
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("hydro_tulpa", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prev = BedrockAnimationLoader.getClip("hydro_tulpa", bst.prevClip);
            if (prev != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, prev, bst.prevTimeSec, 1.0F - blend, true);
            if (clip != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, stateSec, blend, true);
        } else {
            bst.prevClip = null;
            if (clip != null) BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }

        // Continuous procedural hydro vortex spin (zero crossfade unwind/snap!)
        float spinRate = switch (animState) {
            case HydroTulpaEntity.STATE_HAMMER_WHIRL -> 3.8F;
            case HydroTulpaEntity.STATE_ABSORB_HALF_TULPA -> 4.4F;
            case HydroTulpaEntity.STATE_DIVE_TELEPORT -> 5.2F;
            case HydroTulpaEntity.STATE_DEFEATED -> 1.1F;
            default -> entity.isEnhanced() ? 2.8F : 2.1F;
        };
        bst.vortexAngleRad = (bst.vortexAngleRad + bdt * spinRate) % ((float) Math.PI * 2.0F);
        ModelPart vb = bodyModel.getBone("vortex_base");
        ModelPart vm = bodyModel.getBone("vortex_mid");
        if (vb != null) vb.yRot += bst.vortexAngleRad;
        if (vm != null) vm.yRot -= bst.vortexAngleRad * 1.15F;

        emissiveModel.copyPoseFrom(bodyModel);

        // Smooth 1.00x <-> 1.35x Enhanced scale with zero double-bounce pop
        float targetScale = entity.isEnhanced() ? 1.35F : 1.0F;
        bst.smoothEnhancedScale = Mth.lerp(Math.min(1.0F, bdt * 4.2F), bst.smoothEnhancedScale, targetScale);
        float renderScale = bst.smoothEnhancedScale;

        poseStack.pushPose();
        poseStack.translate(0.0D, -bst.submergeProgress * 3.8D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-renderScale, -renderScale, renderScale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyLight = LightTexture.pack(
                Math.max(11, LightTexture.block(packedLight)),
                Math.max(11, LightTexture.sky(packedLight))
        );
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, bodyLight, overlay, 0xFFFFFFFF);

        float pulse = entity.isEnhanced()
                ? 0.88F + 0.12F * Mth.sin(clientSec * 8.0F)
                : 0.78F + 0.14F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 170, 255);
        int rgb = entity.isEnhanced() ? 0xCCF9FF : 0x7CEBFF;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (alpha << 24) | rgb);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderCombatVfx(HydroTulpaEntity entity, int st, float t, float bodyYaw, float clientSec,
                                 float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        boolean enh = entity.isEnhanced();
        Vec3 entityPos = new Vec3(
                Mth.lerp(partialTicks, entity.xo, entity.getX()),
                Mth.lerp(partialTicks, entity.yo, entity.getY()),
                Mth.lerp(partialTicks, entity.zo, entity.getZ())
        );

        // 1. Dormant water ripples
        if (st == HydroTulpaEntity.STATE_DORMANT) {
            float wave = (clientSec * 0.65F) % 1.0F;
            drawShockwaveRing(poseStack, vc, 0.0D, 0.08D, 0.0D, 0.8F + wave * 2.4F, 0.22F, 95, 225, 255, (int) ((1.0F - wave) * 160));
            return;
        }

        // 2. Intro emergence shockwaves
        if (st == HydroTulpaEntity.STATE_INTRO && t >= 4.0F && t <= 36.0F) {
            float prog = (t - 4.0F) / 32.0F;
            drawShockwaveRing(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + prog * 5.8F, 0.45F, 120, 235, 255, (int) ((1.0F - prog) * 210));
        }

        // 3. Dive & Teleport splash rings (submerge & emerge)
        if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT) {
            if (t >= 2.0F && t <= 16.0F) {
                float p = (t - 2.0F) / 14.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.0F + p * 4.2F, 0.38F, 110, 230, 255, (int) ((1.0F - p) * 200));
            } else if (t >= 24.0F && t <= 39.0F) {
                float p = (t - 24.0F) / 15.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + p * 5.2F, 0.48F, 145, 245, 255, (int) ((1.0F - p) * 220));
            }
        }

        // 4. Fist Strike ground telegraph + impact shockwave
        if (st == HydroTulpaEntity.STATE_FIST_STRIKE) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            if (t >= 4.0F && t <= 27.0F) {
                float prog = Mth.clamp((t - 4.0F) / 22.0F, 0.0F, 1.0F);
                drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, 4.4F, prog);
            }
            if (t >= 26.0F && t <= 38.0F) {
                float p = (t - 26.0F) / 12.0F;
                drawShockwaveRing(poseStack, vc, rel.x, 0.12D, rel.z, 1.0F + p * 4.8F, 0.55F, 160, 245, 255, (int) ((1.0F - p) * 230));
            }
        }

        // 5. Spear Toss ground target telegraph
        if (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 12.0F && t <= 39.0F) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            float prog = Mth.clamp((t - 12.0F) / 26.0F, 0.0F, 1.0F);
            drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, enh ? 4.8F : 3.4F, prog);
        }

        // 6. Hammer Whirl spinning hydro arc + Slam telegraph + impact shockwave
        if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL) {
            if (t >= 26.0F && t <= 48.0F) {
                float p = (t - 26.0F) / 22.0F;
                float r = enh ? 5.6F : 4.6F;
                drawHorizontalSlashArc(poseStack, vc, bodyYaw + p * 360.0F, r, 1.45F, 220.0F, 110, 232, 255, (int) (Math.sin(p * Math.PI) * 210));
            }
            if (t >= 38.0F && t <= 50.0F) {
                float p = (t - 38.0F) / 12.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.11D, 0.0D, 1.8F + p * (enh ? 5.2F : 4.2F), 0.45F, 120, 235, 255, (int) ((1.0F - p) * 190));
            }
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            float slamR = enh ? 6.4F : 5.0F;
            if (t >= 54.0F && t <= 73.0F) {
                float prog = Mth.clamp((t - 54.0F) / 18.0F, 0.0F, 1.0F);
                drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, slamR, prog);
            }
            if (t >= 72.0F && t <= 86.0F) {
                float p = (t - 72.0F) / 14.0F;
                drawShockwaveRing(poseStack, vc, rel.x, 0.14D, rel.z, 1.2F + p * (slamR + 1.0F), 0.72F, 195, 250, 255, (int) ((1.0F - p) * 240));
            }
        }

        // 7. Sword Combo glowing Hydro crescent slash waves!
        if (st == HydroTulpaEntity.STATE_SWORD_COMBO) {
            if (t >= 28.0F && t <= 40.0F) {
                float p = (t - 28.0F) / 12.0F;
                float r = (enh ? 5.2F : 4.3F) + p * 1.4F;
                drawHorizontalSlashArc(poseStack, vc, bodyYaw - 70.0F + p * 130.0F, r, 1.35F, 150.0F, 130, 240, 255, (int) ((1.0F - p) * 235));
            }
            if (t >= 53.0F && t <= 68.0F) {
                float p = (t - 53.0F) / 15.0F;
                float r = (enh ? 6.0F : 4.8F) + p * 2.2F;
                drawHorizontalSlashArc(poseStack, vc, bodyYaw - 95.0F + p * 165.0F, r, 1.85F, 185.0F, 175, 248, 255, (int) ((1.0F - p) * 245));
                drawShockwaveRing(poseStack, vc, 0.0D, 0.12D, 0.0D, 1.5F + p * r, 0.55F, 120, 232, 255, (int) ((1.0F - p) * 190));
            }
        }

        // 8. Triple Lancestrike summon & detonation shockwaves
        if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE) {
            if (t >= 24.0F && t <= 36.0F) {
                float p = (t - 24.0F) / 12.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + p * 4.5F, 0.42F, 100, 228, 255, (int) ((1.0F - p) * 200));
            }
            if (t >= 86.0F && t <= 102.0F) {
                float p = (t - 86.0F) / 16.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.14D, 0.0D, 1.4F + p * 6.8F, 0.78F, 190, 250, 255, (int) ((1.0F - p) * 245));
            }
        }

        // 9. Absorb Half-Tulpa 3D Hydro siphon beam + Enhanced surge ring
        if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA) {
            if (t >= 1.0F && t <= 50.0F) {
                int targetId = entity.getAbsorbTargetEntityId();
                Entity half = (targetId >= 0) ? entity.level().getEntity(targetId) : null;
                if (half != null && half.isAlive()) {
                    Vec3 halfPos = new Vec3(
                            Mth.lerp(partialTicks, half.xo, half.getX()),
                            Mth.lerp(partialTicks, half.yo, half.getY()) + 0.9D,
                            Mth.lerp(partialTicks, half.zo, half.getZ())
                    );
                    Vec3 relTarget = halfPos.subtract(entityPos);
                    drawSiphonBeam(poseStack, vc, new Vec3(0.0D, 2.2D, 0.0D), relTarget, clientSec);
                }
            } else if (t >= 50.0F && t <= 68.0F) {
                float p = (t - 50.0F) / 18.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.14D, 0.0D, 1.2F + p * 6.2F, 0.65F, 200, 250, 255, (int) ((1.0F - p) * 235));
            }
        }
    }

    private static void drawTelegraphCircle(PoseStack poseStack, VertexConsumer vc, double x, double y, double z, float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 36;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.1F, radius - 0.24F);
        int rimAlpha = (int) (175 + 75 * progress);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            // Crisp white-cyan outer rim (Genshin style)
            vc.addVertex(mat, c0 * rIn, 0.01F, s0 * rIn).setColor(165, 244, 255, rimAlpha);
            vc.addVertex(mat, c1 * rIn, 0.01F, s1 * rIn).setColor(165, 244, 255, rimAlpha);
            vc.addVertex(mat, c1 * radius, 0.01F, s1 * radius).setColor(230, 252, 255, rimAlpha);
            vc.addVertex(mat, c0 * radius, 0.01F, s0 * radius).setColor(230, 252, 255, rimAlpha);
            // Expanding inner charge disc
            vc.addVertex(mat, c0 * 0.08F, 0.015F, s0 * 0.08F).setColor(45, 185, 255, 55);
            vc.addVertex(mat, c1 * 0.08F, 0.015F, s1 * 0.08F).setColor(45, 185, 255, 55);
            vc.addVertex(mat, c1 * fillR, 0.015F, s1 * fillR).setColor(115, 236, 255, 110);
            vc.addVertex(mat, c0 * fillR, 0.015F, s0 * fillR).setColor(115, 236, 255, 110);
        }
        poseStack.popPose();
    }

    private static void drawShockwaveRing(PoseStack poseStack, VertexConsumer vc, double x, double y, double z,
                                          float radius, float thickness, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float rIn = Math.max(0.08F, radius - thickness);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.02F, s0 * rIn).setColor(r, g, b, alpha / 3);
            vc.addVertex(mat, c1 * rIn, 0.02F, s1 * rIn).setColor(r, g, b, alpha / 3);
            vc.addVertex(mat, c1 * radius, 0.08F, s1 * radius).setColor(r, g, b, alpha);
            vc.addVertex(mat, c0 * radius, 0.08F, s0 * radius).setColor(r, g, b, alpha);
        }
        poseStack.popPose();
    }

    private static void drawHorizontalSlashArc(PoseStack poseStack, VertexConsumer vc, float centerYawDeg,
                                               float radius, float heightY, float arcDeg, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, heightY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - centerYawDeg));
        Matrix4f mat = poseStack.last().pose();
        int segs = 22;
        float halfRad = (arcDeg * 0.5F) * Mth.DEG_TO_RAD;
        float rIn = Math.max(0.5F, radius - 1.35F);
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = -halfRad + f0 * (halfRad * 2.0F);
            float a1 = -halfRad + f1 * (halfRad * 2.0F);
            float s0 = Mth.sin(a0), c0 = -Mth.cos(a0);
            float s1 = Mth.sin(a1), c1 = -Mth.cos(a1);
            int aOuter0 = (int) (alpha * Mth.sin(f0 * (float) Math.PI));
            int aOuter1 = (int) (alpha * Mth.sin(f1 * (float) Math.PI));
            vc.addVertex(mat, s0 * rIn, -0.18F, c0 * rIn).setColor(r, g, b, aOuter0 / 4);
            vc.addVertex(mat, s1 * rIn, -0.18F, c1 * rIn).setColor(r, g, b, aOuter1 / 4);
            vc.addVertex(mat, s1 * radius, 0.28F, c1 * radius).setColor(235, 252, 255, aOuter1);
            vc.addVertex(mat, s0 * radius, 0.28F, c0 * radius).setColor(235, 252, 255, aOuter0);
        }
        poseStack.popPose();
    }

    private static void drawSiphonBeam(PoseStack poseStack, VertexConsumer vc, Vec3 start, Vec3 end, float timeSec) {
        Vec3 diff = end.subtract(start);
        double len = diff.length();
        if (len < 0.2D) return;
        Vec3 dir = diff.scale(1.0D / len);
        Vec3 up = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = dir.cross(up).normalize();
        Vec3 ortho = right.cross(dir).normalize();
        float w = 0.22F + 0.06F * Mth.sin(timeSec * 18.0F);
        Matrix4f mat = poseStack.last().pose();
        emitBeamQuad(mat, vc, start, end, right.scale(w), 115, 238, 255, 210);
        emitBeamQuad(mat, vc, start, end, ortho.scale(w), 185, 248, 255, 210);
    }

    private static void emitBeamQuad(Matrix4f mat, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 halfWidth, int r, int g, int bl, int alpha) {
        vc.addVertex(mat, (float) (a.x - halfWidth.x), (float) (a.y - halfWidth.y), (float) (a.z - halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (a.x + halfWidth.x), (float) (a.y + halfWidth.y), (float) (a.z + halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (b.x + halfWidth.x), (float) (b.y + halfWidth.y), (float) (b.z + halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (b.x - halfWidth.x), (float) (b.y - halfWidth.y), (float) (b.z - halfWidth.z)).setColor(r, g, bl, alpha);
    }

    private static void triggerCameraShake(HydroTulpaEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT && t == 25) {
            BossCameraShake.triggerAt(pos, 0.36F, 22.0D);
        } else if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t == 26) {
            BossCameraShake.triggerAt(pos, 0.50F, 26.0D);
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && (t == 38 || t == 72)) {
            BossCameraShake.triggerAt(pos, t == 72 ? 0.65F : 0.38F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO && (t == 32 || t == 56)) {
            BossCameraShake.triggerAt(pos, t == 56 ? 0.52F : 0.36F, 24.0D);
        } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && t == 86) {
            BossCameraShake.triggerHitstop(pos, 3, 0.78F, 34.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t == 50) {
            BossCameraShake.triggerAt(pos, 0.55F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_DEFEATED && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.80F, 34.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
    }
}
