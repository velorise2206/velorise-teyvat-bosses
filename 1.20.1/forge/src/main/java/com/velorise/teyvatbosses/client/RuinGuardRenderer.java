package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.RuinGuardAnimations;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.RuinGuardEntity;
import net.minecraft.client.model.geom.ModelPart;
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

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * High-impact renderer for Ruin Guard (GN/Hu-24601) featuring:
 * <ul>
 *   <li><b>Adaptive Shortest-Arc Pose-Snapshot State Machine:</b> Snapshots all 28 bones on every clip/epoch
 *       transition and cross-fades via wrapped shortest-arc angle interpolation (prevents 1080-deg Cyclone waist unwind).</li>
 *   <li><b>Procedural Secondary Motion Layer:</b> Stunned electrical micro-shudder, Phase 2 overdrive core pulse,
 *       and speed-scaled walk inertia.</li>
 *   <li><b>World-Locked Telegraphs & Finisher VFX:</b> Ground-locked rings, crescent slashes, expanding shockwaves,
 *       and Phase 2 Seismic Overdrive Finisher dual-ring eruption.</li>
 * </ul>
 */
public class RuinGuardRenderer extends EntityRenderer<RuinGuardEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss_emissive.png");
    private static final ResourceLocation DAMAGE_OVERHEAT_TEX = TeyvatBossesConstants.id("textures/vfx/damage_crack_overheat.png");
    private static final ResourceLocation MUSIC_ID = TeyvatBossesConstants.id("music.ruin_guard_theme");
    public static final float BOSS_SCALE = 2.025F;

    private static final class BonePose {
        float x, y, z, xRot, yRot, zRot, xScale, yScale, zScale;

        void capture(ModelPart p) {
            x = p.x; y = p.y; z = p.z;
            xRot = p.xRot; yRot = p.yRot; zRot = p.zRot;
            xScale = p.xScale; yScale = p.yScale; zScale = p.zScale;
        }

        void copyFrom(BonePose o) {
            x = o.x; y = o.y; z = o.z;
            xRot = o.xRot; yRot = o.yRot; zRot = o.zRot;
            xScale = o.xScale; yScale = o.yScale; zScale = o.zScale;
        }
    }

    private static final class AnimSM {
        String currClip = null;
        int lastEpoch = -1;
        float blendStartTick = -100.0F;
        float blendDurationTicks = 7.0F;
        boolean hasLastPose = false;
        final Map<String, BonePose> fromPose = new HashMap<>();
        final Map<String, BonePose> lastPose = new HashMap<>();
        float walkAnimSec = 0.0F;
        float lastWalkLiveTick = -1.0F;
        double lastWalkX = 0.0D;
        double lastWalkZ = 0.0D;
        boolean hasWalkPos = false;
        float ikDyR = 0.0F;
        float ikDyL = 0.0F;
        float ikPelvisDrop = 0.0F;
        int lastHitstopEpoch = -1;
        int lastSlamHitstopEpoch = -1;
        int lastStepHalf = -1;
        float frozenEvalSec = 0.0F;
        float lastLiveSec = 0.0F;
        boolean wasHitstop = false;
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(4.2F, 8.5F, 1.3F, 2);

        void reset() {
            currClip = null;
            lastEpoch = -1;
            blendStartTick = -100.0F;
            hasLastPose = false;
            fromPose.clear();
            lastPose.clear();
        }
    }

    private final RuinGuardModel<RuinGuardEntity> model;
    private final Map<RuinGuardEntity, AnimSM> stateMachines = new WeakHashMap<>();

    public RuinGuardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.55F * BOSS_SCALE;
        this.model = new RuinGuardModel<>(context.bakeLayer(RuinGuardModel.LAYER_LOCATION));
    }

    private static float wrapRad(float rad) {
        float twoPi = (float) (Math.PI * 2.0D);
        float r = rad % twoPi;
        if (r > Math.PI) r -= twoPi;
        if (r < -Math.PI) r += twoPi;
        return r;
    }

    private static float lerpAngleRad(float from, float to, float alpha) {
        return from + wrapRad(to - from) * alpha;
    }

    private static float blendDurationFor(int animId) {
        return switch (animId) {
            case RuinGuardEntity.ANIM_STUNNED,
                 RuinGuardEntity.ANIM_DEATH,
                 RuinGuardEntity.ANIM_OVERDRIVE_FINISHER,
                 RuinGuardEntity.ANIM_MELEE_3HIT,
                 RuinGuardEntity.ANIM_DOUBLE_CLAP,
                 RuinGuardEntity.ANIM_STOMP_SHOCKWAVE,
                 RuinGuardEntity.ANIM_LEAP_SLAM -> 3.5F;
            case RuinGuardEntity.ANIM_WALK -> 3.0F;
            case RuinGuardEntity.ANIM_DORMANT -> 16.0F;
            case RuinGuardEntity.ANIM_WEAKPOINT_FLINCH,
                 RuinGuardEntity.ANIM_CYCLONE_ACTIVE,
                 RuinGuardEntity.ANIM_CYCLONE_RECOVER -> 1.5F;
            default -> 6.5F;
        };
    }

    @Override
    public void render(
            RuinGuardEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float liveTick = entity.tickCount + partialTicks;
        float currSec = (entity.getAnimTick() + partialTicks) / 20.0F;
        String clip = entity.getCurrentAnimName();
        int animId = entity.getAnimId();
        int epoch = entity.getAnimEpoch();

        AnimSM sm = stateMachines.computeIfAbsent(entity, k -> new AnimSM());
        updateBossMusic(entity);

        if (sm.currClip != null && (!sm.currClip.equals(clip) || sm.lastEpoch != epoch)) {
            if (sm.hasLastPose) {
                for (Map.Entry<String, BonePose> e : sm.lastPose.entrySet()) {
                    sm.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
                sm.blendStartTick = liveTick;
                sm.blendDurationTicks = blendDurationFor(animId);
            }
        }
        sm.currClip = clip;
        sm.lastEpoch = epoch;

        // Trigger tactile client-side hitstop + camera punch on weakpoint breaks & heavy slams
        int animTick = entity.getAnimTick();
        if ((animId == RuinGuardEntity.ANIM_WEAKPOINT_FLINCH || animId == RuinGuardEntity.ANIM_STUNNED)
                && animTick <= 2 && sm.lastHitstopEpoch != epoch) {
            sm.lastHitstopEpoch = epoch;
            boolean paralyze = (animId == RuinGuardEntity.ANIM_STUNNED);
            BossCameraShake.triggerHitstop(
                    entity.position().add(0.0D, 2.8D, 0.0D),
                    paralyze ? 4 : 3,
                    paralyze ? 0.52F : 0.34F,
                    44.0D
            );
        } else if (((animId == RuinGuardEntity.ANIM_LEAP_SLAM && currSec >= 1.78F && currSec <= 1.88F)
                || (animId == RuinGuardEntity.ANIM_MELEE_3HIT && currSec >= 5.38F && currSec <= 5.48F)
                || (animId == RuinGuardEntity.ANIM_OVERDRIVE_FINISHER && currSec >= 1.23F && currSec <= 1.33F))
                && sm.lastSlamHitstopEpoch != epoch) {
            sm.lastSlamHitstopEpoch = epoch;
            BossCameraShake.triggerHitstop(entity.position(), 2, 0.44F, 40.0D);
        }

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);

        renderCombatVFX(entity, bodyYaw, partialTicks, liveTick, currSec, poseStack, bufferSource);

        poseStack.pushPose();
        float shudder = computeImpactShudder(animId, currSec);
        if (BossCameraShake.isHitstopActive()) {
            shudder = Math.max(shudder, 0.085F * BossCameraShake.getHitstopIntensity());
        }
        if (shudder > 0.001F) {
            float sx = Mth.sin(liveTick * 31.0F) * shudder;
            float sz = Mth.cos(liveTick * 27.0F) * shudder;
            poseStack.translate(sx, 0.0D, sz);
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        // 1. Evaluate target keyframe pose (velocity-synced walk playback so feet stay planted with zero sliding!)
        float evalSec = currSec;
        if (animId == RuinGuardEntity.ANIM_WALK) {
            double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            if (!sm.hasWalkPos || sm.lastWalkLiveTick < 0.0F || liveTick < sm.lastWalkLiveTick || (liveTick - sm.lastWalkLiveTick) > 6.0F) {
                sm.lastWalkX = ex;
                sm.lastWalkZ = ez;
                sm.lastWalkLiveTick = liveTick;
                sm.hasWalkPos = true;
            } else {
                float dtSec = (liveTick - sm.lastWalkLiveTick) / 20.0F;
                double distMoved = Math.hypot(ex - sm.lastWalkX, ez - sm.lastWalkZ);
                // Exact geometric stride of new high-knee walk_combat (1.58 blk/step = 3.16 blk / 2.40s = 1.318 blk/clip-sec)
                // Using 1.26D keeps planted foot gripping ground tightly with ZERO forward foot-sliding!
                float distAdvance = (float) (distMoved / 1.26D);
                float pivotAdvance = (distMoved < 0.015D) ? (dtSec * 0.45F) : 0.0F;
                sm.walkAnimSec += Math.max(distAdvance, pivotAdvance);
                int stepHalf = (int) Math.floor((sm.walkAnimSec + 0.65F) / 1.20F);
                if (stepHalf != sm.lastStepHalf && entity.onGround() && distMoved > 0.008D) {
                    sm.lastStepHalf = stepHalf;
                    BossCameraShake.triggerAt(entity.position(), 0.13F, 15.0D);
                }
                sm.lastWalkX = ex;
                sm.lastWalkZ = ez;
                sm.lastWalkLiveTick = liveTick;
            }
            evalSec = sm.walkAnimSec;
        } else {
            sm.hasWalkPos = false;
        }
        if (BossCameraShake.isHitstopActive()) {
            if (!sm.wasHitstop) {
                sm.frozenEvalSec = evalSec;
                sm.wasHitstop = true;
            }
            evalSec = sm.frozenEvalSec;
        } else {
            sm.wasHitstop = false;
        }
        RuinGuardAnimations.apply(model, clip, evalSec);

        // 2. Procedural secondary motion layer + intermittent idle variation + 2-Bone Analytical Foot IK
        float liveSec = liveTick / 20.0F;
        float dtSec = Mth.clamp(liveSec - sm.lastLiveSec, 0.0F, 0.1F);
        sm.lastLiveSec = liveSec;
        applyProceduralSecondaryMotion(entity, animId, liveTick, currSec);
        float idleVarW = sm.idleVar.step(dtSec, animId == RuinGuardEntity.ANIM_IDLE);
        if (idleVarW > 0.005F) {
            ModelPart torso = model.getBone("torso");
            if (torso != null) {
                if (sm.idleVar.getVariant() == 0) {
                    torso.yRot += idleVarW * 0.24F;
                } else {
                    torso.xRot += idleVarW * 0.06F;
                    torso.zRot += Mth.sin(liveSec * 14.0F) * 0.035F * idleVarW;
                }
            }
        }
        applyFootIK(entity, sm, animId, bodyYaw, partialTicks, evalSec, currSec);

        // 3. Shortest-arc pose-snapshot cross-fade across all 28 bones
        float blendElapsed = liveTick - sm.blendStartTick;
        if (sm.hasLastPose && blendElapsed >= 0.0F && blendElapsed < sm.blendDurationTicks) {
            float rawA = Mth.clamp(blendElapsed / sm.blendDurationTicks, 0.0F, 1.0F);
            float alpha = rawA * rawA * (3.0F - 2.0F * rawA);
            for (String bName : model.getBoneNames()) {
                ModelPart part = model.getBone(bName);
                BonePose prev = sm.fromPose.get(bName);
                if (part == null || prev == null) continue;
                part.x = Mth.lerp(alpha, prev.x, part.x);
                part.y = Mth.lerp(alpha, prev.y, part.y);
                part.z = Mth.lerp(alpha, prev.z, part.z);
                part.xRot = lerpAngleRad(prev.xRot, part.xRot, alpha);
                part.yRot = lerpAngleRad(prev.yRot, part.yRot, alpha);
                part.zRot = lerpAngleRad(prev.zRot, part.zRot, alpha);
                part.xScale = Mth.lerp(alpha, prev.xScale, part.xScale);
                part.yScale = Mth.lerp(alpha, prev.yScale, part.yScale);
                part.zScale = Mth.lerp(alpha, prev.zScale, part.zScale);
            }
        }

        // 4. Snapshot final rendered pose for seamless future transitions
        for (String bName : model.getBoneNames()) {
            ModelPart part = model.getBone(bName);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bName, k -> new BonePose()).capture(part);
            }
        }
        sm.hasLastPose = true;

        float deathDissolve = (entity.getBossState() == RuinGuardEntity.STATE_DEATH || entity.deathTime > 0)
                ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 24.0F, 57.0F)
                : 0.0F;
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0xFFB648);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        BossDeathDissolveHelper.renderModel(
                model, TEXTURE, RenderType.entityCutoutNoCull(TEXTURE),
                poseStack, bufferSource, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F, deathDissolve
        );

        // Strict Weakpoint Light Telegraph: eye & back-core glow ONLY when isWeakpointHittable() is true!
        // Phase 1 = warm golden-amber; Phase 2 = fierce deep crimson-red.
        int wpState = entity.getWeakpointState();
        boolean phase2 = entity.isPhase2();
        float emissiveAlpha = 0.0F;
        float tintR = 1.0F, tintG = 0.94F, tintB = 0.78F;
        if (entity.isWeakpointHittable()) {
            if (wpState == RuinGuardEntity.WP_CRACKED) {
                // Cracked weakpoint (1/2 or 1-2/3): unstable high-contrast flicker signaling more shots will paralyze!
                if (animId == RuinGuardEntity.ANIM_WEAKPOINT_FLINCH && currSec < 0.35F) {
                    emissiveAlpha = (currSec < 0.14F) ? 0.30F : Mth.lerp((currSec - 0.14F) / 0.21F, 0.30F, 1.0F);
                } else {
                    float flick = 0.62F + 0.38F * Mth.sin(liveTick * 1.65F) * Mth.cos(liveTick * 0.85F);
                    emissiveAlpha = Mth.clamp(flick, 0.45F, 1.0F);
                }
                if (phase2) {
                    tintR = 1.0F; tintG = 0.24F; tintB = 0.14F;
                } else {
                    tintR = 1.0F; tintG = 0.96F; tintB = 0.84F;
                }
            } else {
                // WP_EXPOSED: unmistakable live weakpoint glow (Phase 2 = intense crimson-red!)
                if (phase2) {
                    emissiveAlpha = 0.93F + 0.07F * Mth.sin(liveTick * 0.38F);
                    tintR = 1.0F; tintG = 0.15F; tintB = 0.09F;
                } else {
                    emissiveAlpha = 0.92F + 0.08F * Mth.sin(liveTick * 0.22F);
                    tintR = 1.0F; tintG = 0.94F; tintB = 0.78F;
                }
            }
        }
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emissiveAlpha > 0.02F && emScale > 0.01F) {
            float scaledEm = emissiveAlpha * emScale;
            int er = Mth.clamp((int) (255.0F * scaledEm * tintR), 0, 255);
            int eg = Mth.clamp((int) (255.0F * scaledEm * tintG), 0, 255);
            int eb = Mth.clamp((int) (255.0F * scaledEm * tintB), 0, 255);
            int emColor = (0xFF << 24) | (er << 16) | (eg << 8) | eb;
            VertexConsumer evc = bufferSource.getBuffer(RenderType.eyes(EMISSIVE));
            model.renderToBuffer(poseStack, evc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ((emColor >> 16) & 0xFF) / 255.0F, ((emColor >> 8) & 0xFF) / 255.0F, (emColor & 0xFF) / 255.0F, ((emColor >>> 24) & 0xFF) / 255.0F);
        }

        // Reactive DamageCrack / Overheat layer (<50% HP, Phase 2, or Stunned)
        float hpRatio = entity.getHealth() / Math.max(1.0F, entity.getMaxHealth());
        int rgState = entity.getBossState();
        if (emScale > 0.01F && rgState != RuinGuardEntity.STATE_DORMANT
                && (hpRatio < 0.50F || phase2 || rgState == RuinGuardEntity.STATE_STUNNED)) {
            float pulse = 0.65F + 0.35F * Mth.sin(liveSec * (rgState == RuinGuardEntity.STATE_STUNNED ? 10.0F : 4.5F));
            float dmgBoost = Mth.clamp((0.60F - hpRatio) * 1.4F, 0.38F, 1.0F);
            float strength = Mth.clamp(pulse * dmgBoost * emScale, 0.0F, 1.0F);
            float rr = 1.0F * strength;
            float gg = ((rgState == RuinGuardEntity.STATE_STUNNED) ? 0.63F : (phase2 ? 0.33F : 0.72F)) * strength;
            float bb = ((rgState == RuinGuardEntity.STATE_STUNNED) ? 0.45F : (phase2 ? 0.16F : 0.25F)) * strength;
            poseStack.pushPose();
            poseStack.scale(1.006F, 1.006F, 1.006F);
            VertexConsumer ohVc = bufferSource.getBuffer(RenderType.energySwirl(DAMAGE_OVERHEAT_TEX, liveSec * 0.16F, liveSec * 0.11F));
            model.renderToBuffer(poseStack, ohVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, rr, gg, bb, 1.0F);
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    /**
     * 2-Bone Analytical Bipedal Foot IK: adapts pelvis height and hip/knee/foot angles to uneven
     * 1-block grass steps, stairs, slabs, and shallow craters without clipping or floating.
     */
    private void applyFootIK(RuinGuardEntity entity, AnimSM sm, int animId, float bodyYaw, float partialTicks, float evalSec, float currSec) {
        boolean leapAirborne = (animId == RuinGuardEntity.ANIM_LEAP_SLAM && currSec < 1.78F)
                || (animId == RuinGuardEntity.ANIM_MELEE_3HIT && currSec >= 4.25F && currSec < 5.40F);
        boolean allowIK = entity.onGround()
                && !leapAirborne
                && animId != RuinGuardEntity.ANIM_DORMANT
                && animId != RuinGuardEntity.ANIM_STUNNED
                && animId != RuinGuardEntity.ANIM_DEATH;
        float targetDyR = 0.0F;
        float targetDyL = 0.0F;
        if (allowIK) {
            double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            double fwdR = 0.0D;
            double fwdL = 0.0D;
            if (animId == RuinGuardEntity.ANIM_WALK) {
                float phase = (((evalSec % 2.40F) + 2.40F) % 2.40F) / 2.40F * Mth.TWO_PI;
                fwdR = Mth.sin(phase) * 0.42D;
                fwdL = -fwdR;
            }
            // 5-point boot footprint + full 1.10-block up/down range for true 1-block split-foot stance!
            targetDyR = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw,  0.625D, fwdR, 0.36D, 1.12F, 1.08F);
            targetDyL = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw, -0.625D, fwdL, 0.36D, 1.12F, 1.08F);
        }
        sm.ikDyR = Mth.lerp(0.32F, sm.ikDyR, targetDyR);
        sm.ikDyL = Mth.lerp(0.32F, sm.ikDyL, targetDyL);
        float targetDrop = Mth.clamp(Math.min(0.0F, Math.min(sm.ikDyR, sm.ikDyL)), -1.02F, 0.0F);
        sm.ikPelvisDrop = Mth.lerp(0.32F, sm.ikPelvisDrop, targetDrop);

        if (Math.abs(sm.ikDyR) < 0.01F && Math.abs(sm.ikDyL) < 0.01F && Math.abs(sm.ikPelvisDrop) < 0.01F) {
            return;
        }

        float wR = 1.0F;
        float wL = 1.0F;
        if (animId == RuinGuardEntity.ANIM_WALK) {
            float cyc = ((evalSec % 2.40F) + 2.40F) % 2.40F;
            wR = (cyc < 0.55F) ? 0.45F : 1.0F;
            wL = (cyc >= 1.20F && cyc < 1.75F) ? 0.45F : 1.0F;
        }

        ModelPart pelvis = model.getBone("pelvis");
        if (pelvis != null) {
            pelvis.y += (-sm.ikPelvisDrop) * 16.0F;
        }

        float[] solve = new float[2];
        float liftR = Math.max(0.0F, sm.ikDyR - sm.ikPelvisDrop) * wR;
        if (liftR > 0.015F) {
            BossFootIK.solveTwoBoneLift(liftR, 0.6875F, 0.6250F, solve);
            ModelPart hipR = model.getBone("hip_r");
            ModelPart kneeR = model.getBone("knee_r");
            ModelPart footR = model.getBone("foot_r");
            if (hipR != null) hipR.xRot -= solve[0];
            if (kneeR != null) kneeR.xRot += solve[1];
            if (footR != null) footR.xRot -= (solve[1] - solve[0]) * 0.80F;
        }

        float liftL = Math.max(0.0F, sm.ikDyL - sm.ikPelvisDrop) * wL;
        if (liftL > 0.015F) {
            BossFootIK.solveTwoBoneLift(liftL, 0.6875F, 0.6250F, solve);
            ModelPart hipL = model.getBone("hip_l");
            ModelPart kneeL = model.getBone("knee_l");
            ModelPart footL = model.getBone("foot_l");
            if (hipL != null) hipL.xRot -= solve[0];
            if (kneeL != null) kneeL.xRot += solve[1];
            if (footL != null) footL.xRot -= (solve[1] - solve[0]) * 0.80F;
        }
    }

    private void applyProceduralSecondaryMotion(RuinGuardEntity entity, int animId, float liveTick, float currSec) {
        // Stunned electrical short-circuit twitching after initial collapse
        if (animId == RuinGuardEntity.ANIM_STUNNED && currSec > 1.25F) {
            float twitchGate = Math.max(0.0F, Mth.sin(liveTick * 0.42F) - 0.72F) * 3.5F;
            if (twitchGate > 0.01F) {
                ModelPart torso = model.getBone("torso");
                ModelPart eye = model.getBone("eye_core");
                if (torso != null) {
                    torso.zRot += Mth.sin(liveTick * 2.9F) * 0.055F * twitchGate;
                    torso.xRot += Mth.cos(liveTick * 2.3F) * 0.035F * twitchGate;
                }
                if (eye != null) {
                    float flick = 0.18F + 0.55F * twitchGate;
                    eye.xScale = flick;
                    eye.yScale = flick;
                }
            }
        }

        // Phase 2 Overdrive: pulsing eye_core & back_reactor
        if (entity.isPhase2() && entity.getBossState() == RuinGuardEntity.STATE_COMBAT) {
            float pulse = 1.08F + 0.10F * Mth.sin(liveTick * 0.48F);
            ModelPart eye = model.getBone("eye_core");
            ModelPart reactor = model.getBone("back_reactor");
            if (eye != null) {
                eye.xScale *= pulse;
                eye.yScale *= pulse;
            }
            if (reactor != null) {
                reactor.xScale *= pulse;
                reactor.yScale *= pulse;
            }
        }
    }

    private static float computeImpactShudder(int animId, float sec) {
        if (animId == RuinGuardEntity.ANIM_MELEE_3HIT && sec >= 5.38F && sec <= 5.72F) {
            return 0.12F * (1.0F - (sec - 5.38F) / 0.34F);
        }
        if (animId == RuinGuardEntity.ANIM_LEAP_SLAM && sec >= 1.78F && sec <= 2.12F) {
            return 0.14F * (1.0F - (sec - 1.78F) / 0.34F);
        }
        if (animId == RuinGuardEntity.ANIM_OVERDRIVE_FINISHER && sec >= 1.23F && sec <= 1.55F) {
            return 0.15F * (1.0F - (sec - 1.23F) / 0.32F);
        }
        if (animId == RuinGuardEntity.ANIM_STOMP_SHOCKWAVE && sec >= 0.98F && sec <= 1.22F) {
            return 0.09F * (1.0F - (sec - 0.98F) / 0.24F);
        }
        if (animId == RuinGuardEntity.ANIM_DOUBLE_CLAP && sec >= 1.13F && sec <= 1.34F) {
            return 0.08F * (1.0F - (sec - 1.13F) / 0.21F);
        }
        if (animId == RuinGuardEntity.ANIM_WEAKPOINT_FLINCH && sec <= 0.28F) {
            return 0.11F * (1.0F - sec / 0.28F);
        }
        if (animId == RuinGuardEntity.ANIM_STUNNED && sec <= 0.35F) {
            return 0.13F * (1.0F - sec / 0.35F);
        }
        return 0.0F;
    }

    private static void updateBossMusic(RuinGuardEntity entity) {
        int st = entity.getBossState();
        boolean active = entity.isAlive() && entity.hasActiveCombatTarget() && (st == RuinGuardEntity.STATE_COMBAT || st == RuinGuardEntity.STATE_STUNNED);
        BossMusicManager.update(entity, MUSIC_ID, active, () -> entity.hasActiveCombatTarget() && (entity.getBossState() == RuinGuardEntity.STATE_COMBAT || entity.getBossState() == RuinGuardEntity.STATE_STUNNED));
    }

    private static void renderCombatVFX(
            RuinGuardEntity entity,
            float bodyYaw,
            float partialTicks,
            float liveTick,
            float currSec,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
        float teleR = entity.getTelegraphRadius();
        if (teleR > 0.5F) {
            Vec3 telePos = entity.getTelegraphPos();
            double lerpX = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double lerpY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double lerpZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());

            poseStack.pushPose();
            poseStack.translate(telePos.x - lerpX, telePos.y - lerpY + 0.12D, telePos.z - lerpZ);
            Matrix4f m = poseStack.last().pose();
            float tF = entity.getAnimTick() + partialTicks;
            float prog = switch (entity.getAnimId()) {
                case RuinGuardEntity.ANIM_MELEE_3HIT -> Mth.clamp((tF - 74.0F) / 34.0F, 0.0F, 1.0F);
                case RuinGuardEntity.ANIM_STOMP_SHOCKWAVE -> Mth.clamp((tF - 13.0F) / 7.0F, 0.0F, 1.0F);
                case RuinGuardEntity.ANIM_LEAP_SLAM -> Mth.clamp(tF / 36.0F, 0.0F, 1.0F);
                case RuinGuardEntity.ANIM_PHASE2_OVERDRIVE -> Mth.clamp((tF - 1.0F) / 22.0F, 0.0F, 1.0F);
                case RuinGuardEntity.ANIM_OVERDRIVE_FINISHER -> Mth.clamp(tF / 25.0F, 0.0F, 1.0F);
                default -> 0.5F;
            };
            float fillR = Math.max(0.15F, teleR * prog);
            drawHorizontalRing(vc, m, teleR - 0.32F, teleR, 36, 235, 28, 36, 225);
            drawHorizontalRing(vc, m, 0.08F, Math.max(0.10F, teleR - 0.32F), 32, 200, 18, 24, 42);
            drawHorizontalRing(vc, m, 0.08F, fillR, 32, 255, 42, 48, 86);
            drawHorizontalRing(vc, m, Math.max(0.08F, fillR - 0.22F), fillR, 36, 255, 85, 78, 210);
            poseStack.popPose();
        }

        int anim = entity.getAnimId();

        if (anim == RuinGuardEntity.ANIM_CYCLONE_ACTIVE) {
            float spinYaw = liveTick * 54.0F;
            // Sweeping wind arcs aligned to outstretched spinning fists at BOSS_SCALE 2.025 (R ~6.45, Y ~2.9)
            drawSpinWindArc(vc, poseStack, spinYaw, 2.85D, 4.60F, 6.55F, 165, 255, 238, 195);
            drawSpinWindArc(vc, poseStack, spinYaw + 180.0F, 2.85D, 4.60F, 6.55F, 165, 255, 238, 195);
            drawSpinWindArc(vc, poseStack, spinYaw + 90.0F, 2.55D, 5.00F, 6.70F, 100, 255, 190, 95);
        } else if (anim == RuinGuardEntity.ANIM_CYCLONE_RECOVER && currSec < 1.15F) {
            float p = currSec / 1.15F;
            float decay = 1.0F - p;
            float easeDecay = decay * decay;
            float coastYaw = (currSec * 1080.0F) * (1.0F - 0.48F * p);
            int mainA = (int) (155 * easeDecay);
            int subA = (int) (90 * easeDecay);
            drawSpinWindArc(vc, poseStack, coastYaw, 2.80D - p * 0.55D, 4.50F, 6.45F - p * 0.85F, mainA, 255, 235, 185);
            drawSpinWindArc(vc, poseStack, coastYaw + 180.0F, 2.80D - p * 0.55D, 4.50F, 6.45F - p * 0.85F, subA, 255, 210, 130);
        }

        if (anim == RuinGuardEntity.ANIM_MELEE_3HIT) {
            // Exact fist-plane heights, outer radii, and +Z diagonal tilt (high +X -> low -X) at BOSS_SCALE 2.025
            if (currSec >= 1.98F && currSec <= 2.32F) {
                drawMeleeCrescentSlash(vc, poseStack, bodyYaw, 4.15D, 5.95F, 20.0F, (currSec - 1.98F) / 0.34F);
            } else if (currSec >= 3.02F && currSec <= 3.36F) {
                drawMeleeCrescentSlash(vc, poseStack, bodyYaw, 4.35D, 6.15F, 28.0F, (currSec - 3.02F) / 0.34F);
            } else if (currSec >= 5.38F && currSec <= 6.02F) {
                drawExpandingShockwave(vc, poseStack, 6.0F, (currSec - 5.38F) / 0.64F);
            }
        }

        if (anim == RuinGuardEntity.ANIM_DOUBLE_CLAP && currSec >= 1.12F && currSec <= 1.50F) {
            float p = (currSec - 1.12F) / 0.38F;
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.translate(0.0D, 1.85D, -2.2D - p * 1.4D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            Matrix4f m = poseStack.last().pose();
            float rOut = 0.8F + p * 2.6F;
            float rIn = Math.max(0.1F, rOut - 0.65F * (1.0F - p * 0.6F));
            int alpha = (int) (220 * (1.0F - p));
            drawHorizontalRing(vc, m, rIn, rOut, 24, 255, 230, 165, alpha);
            poseStack.popPose();
        }

        // Weakpoint Hit-1 & Hit-2 crisp blue-white head flash burst (matches Genshin Wiki Paralyzed preview)
        if ((anim == RuinGuardEntity.ANIM_WEAKPOINT_FLINCH || anim == RuinGuardEntity.ANIM_STUNNED) && currSec <= 0.36F) {
            float p = Mth.clamp(currSec / 0.36F, 0.0F, 1.0F);
            boolean hit2 = (anim == RuinGuardEntity.ANIM_STUNNED);
            poseStack.pushPose();
            poseStack.translate(0.0D, 3.05D * BOSS_SCALE, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float rOut = (hit2 ? 0.60F : 0.42F) + p * (hit2 ? 2.45F : 1.75F);
            float rIn = Math.max(0.08F, rOut - (hit2 ? 0.45F : 0.32F) * (1.0F - p * 0.65F));
            int alpha = (int) ((hit2 ? 245 : 225) * (1.0F - p));
            drawHorizontalRing(vc, poseStack.last().pose(), rIn, rOut, 24, 175, 238, 255, alpha);
            drawHorizontalRing(vc, poseStack.last().pose(), Math.max(0.06F, rOut - 0.14F), rOut, 24, 245, 252, 255, alpha);
            poseStack.popPose();
        }

        // Paralyzed state: crackling blue-white electric arcs around shoulders & core (matches Genshin wiki)
        if (entity.getBossState() == RuinGuardEntity.STATE_STUNNED && anim == RuinGuardEntity.ANIM_STUNNED) {
            int arcSeed = (int) (liveTick * 0.55F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 2.25D, 0.0D);
            Matrix4f arcMat = poseStack.last().pose();
            for (int b = 0; b < 3; b++) {
                float baseAng = (arcSeed * 1.7F + b * 2.1F);
                float ox = Mth.cos(baseAng) * 0.95F;
                float oz = Mth.sin(baseAng) * 0.95F;
                float oy = 0.25F + 0.35F * Mth.sin(liveTick * 0.9F + b * 1.9F);
                float ex = ox + Mth.cos(baseAng + 1.1F) * 0.65F;
                float ez = oz + Mth.sin(baseAng + 1.1F) * 0.65F;
                float ey = oy + 0.45F * Mth.cos(liveTick * 1.3F + b);
                float mx = (ox + ex) * 0.5F + 0.22F * Mth.sin(liveTick * 4.5F + b * 2.3F);
                float my = (oy + ey) * 0.5F + 0.20F * Mth.cos(liveTick * 3.8F + b);
                float mz = (oz + ez) * 0.5F + 0.22F * Mth.cos(liveTick * 4.1F + b * 1.7F);
                float w = 0.045F;
                vc.vertex(arcMat, ox - w, oy, oz).color(160, 225, 255, 220).endVertex();
                vc.vertex(arcMat, ox + w, oy, oz).color(230, 248, 255, 220).endVertex();
                vc.vertex(arcMat, mx + w, my, mz).color(230, 248, 255, 240).endVertex();
                vc.vertex(arcMat, mx - w, my, mz).color(160, 225, 255, 240).endVertex();
                vc.vertex(arcMat, mx - w, my, mz).color(160, 225, 255, 240).endVertex();
                vc.vertex(arcMat, mx + w, my, mz).color(230, 248, 255, 240).endVertex();
                vc.vertex(arcMat, ex + w, ey, ez).color(230, 248, 255, 180).endVertex();
                vc.vertex(arcMat, ex - w, ey, ez).color(160, 225, 255, 180).endVertex();
            }
            poseStack.popPose();
        }

        // Pre-attack eye glint telegraph ONLY when weakpoint is live/hittable (redder in Phase 2)
        if (entity.isWeakpointHittable()) {
            if (anim == RuinGuardEntity.ANIM_LEAP_SLAM && currSec >= 0.52F && currSec <= 0.88F) {
                int gr = 255, gg = entity.isPhase2() ? 42 : 190, gb = entity.isPhase2() ? 32 : 75;
                drawEyeGlintStar(vc, poseStack, bodyYaw, 3.05D * BOSS_SCALE, 1.05D * BOSS_SCALE, (currSec - 0.52F) / 0.36F, gr, gg, gb);
            } else if (anim == RuinGuardEntity.ANIM_OVERDRIVE_FINISHER && currSec >= 0.58F && currSec <= 0.96F) {
                drawEyeGlintStar(vc, poseStack, bodyYaw, 3.05D * BOSS_SCALE, 1.05D * BOSS_SCALE, (currSec - 0.58F) / 0.38F, 255, 38, 28);
            }
        }

        if (anim == RuinGuardEntity.ANIM_STOMP_SHOCKWAVE && currSec >= 0.98F && currSec <= 1.46F) {
            drawExpandingShockwave(vc, poseStack, 5.2F, (currSec - 0.98F) / 0.48F);
        } else if (anim == RuinGuardEntity.ANIM_LEAP_SLAM && currSec >= 1.78F && currSec <= 2.42F) {
            drawExpandingShockwave(vc, poseStack, 7.0F, (currSec - 1.78F) / 0.64F);
        } else if (anim == RuinGuardEntity.ANIM_OVERDRIVE_FINISHER && currSec >= 1.23F && currSec <= 1.95F) {
            float p = (currSec - 1.23F) / 0.72F;
            drawExpandingShockwave(vc, poseStack, 8.2F, p);
            if (p < 0.75F) {
                float p2 = p / 0.75F;
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.35D + p2 * 0.8D, 0.0D);
                float rOut = 1.4F + p2 * 6.4F;
                drawHorizontalRing(vc, poseStack.last().pose(), Math.max(0.2F, rOut - 0.9F), rOut, 36, 255, 85, 35, (int) (215 * (1.0F - p2)));
                poseStack.popPose();
            }
        }
    }

    private static void drawSpinWindArc(
            VertexConsumer vc, PoseStack poseStack, float yawDeg, double heightY,
            float rInBase, float rOut, int maxAlpha, int cr, int cg, int cb
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0D, heightY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yawDeg));
        Matrix4f mat = poseStack.last().pose();
        int segs = 16;
        float arcRad = (float) (Math.PI * 0.72D);
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = f0 * arcRad;
            float a1 = f1 * arcRad;
            float w0 = (rOut - rInBase) * Mth.sin(f0 * (float) Math.PI);
            float w1 = (rOut - rInBase) * Mth.sin(f1 * (float) Math.PI);
            float rIn0 = rOut - Math.max(0.08F, w0);
            float rIn1 = rOut - Math.max(0.08F, w1);
            int al0 = (int) (maxAlpha * f0);
            int al1 = (int) (maxAlpha * f1);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn0, 0.0F, s0 * rIn0).color(cr, cg, cb, al0 / 4).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(cr, cg, cb, al0).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(cr, cg, cb, al1).endVertex();
            vc.vertex(mat, c1 * rIn1, 0.0F, s1 * rIn1).color(cr, cg, cb, al1 / 4).endVertex();

            vc.vertex(mat, c1 * rIn1, 0.0F, s1 * rIn1).color(cr, cg, cb, al1 / 4).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(cr, cg, cb, al1).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(cr, cg, cb, al0).endVertex();
            vc.vertex(mat, c0 * rIn0, 0.0F, s0 * rIn0).color(cr, cg, cb, al0 / 4).endVertex();
        }
        poseStack.popPose();
    }

    private static void drawMeleeCrescentSlash(
            VertexConsumer vc,
            PoseStack poseStack,
            float bodyYaw,
            double heightY,
            float rOut,
            float tiltZDeg,
            float progress
    ) {
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        poseStack.pushPose();
        poseStack.translate(0.0D, heightY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        // Positive Z tilt raises the +X start side and lowers the -X end side, matching the high-to-low fist cleave
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltZDeg));
        Matrix4f mat = poseStack.last().pose();

        float alphaEnv = Mth.sin(p * (float) Math.PI);
        float maxAlpha = 235.0F * alphaEnv;
        // Fist sweeps in decreasing angle from +X side (~-22 deg) across front (-90 deg) to -X side (~-148 deg)
        float headAng = Mth.lerp(p, (float) Math.toRadians(-22.0D), (float) Math.toRadians(-148.0D));
        float arcSpan = (float) Math.toRadians(112.0D);
        float tailAng = headAng + arcSpan;
        int segs = 24;

        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;       // 0 = bright leading fist edge, 1 = fading trailing tail
            float f1 = (float) (i + 1) / segs;
            float a0 = Mth.lerp(f0, headAng, tailAng);
            float a1 = Mth.lerp(f1, headAng, tailAng);
            float w0 = Mth.sin((float) Math.pow(f0, 0.65D) * (float) Math.PI) * (rOut * 0.34F);
            float w1 = Mth.sin((float) Math.pow(f1, 0.65D) * (float) Math.PI) * (rOut * 0.34F);
            float rIn0 = rOut - Math.max(0.06F, w0);
            float rIn1 = rOut - Math.max(0.06F, w1);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            int al0 = (int) (maxAlpha * (1.0F - f0 * 0.85F));
            int al1 = (int) (maxAlpha * (1.0F - f1 * 0.85F));
            int aIn0 = (int) (al0 * 0.22F);
            int aIn1 = (int) (al1 * 0.22F);
            vc.vertex(mat, c0 * rIn0, 0.0F, s0 * rIn0).color(255, 200, 105, aIn0).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(255, 248, 215, al0).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(255, 248, 215, al1).endVertex();
            vc.vertex(mat, c1 * rIn1, 0.0F, s1 * rIn1).color(255, 200, 105, aIn1).endVertex();

            vc.vertex(mat, c1 * rIn1, 0.0F, s1 * rIn1).color(255, 200, 105, aIn1).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(255, 248, 215, al1).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(255, 248, 215, al0).endVertex();
            vc.vertex(mat, c0 * rIn0, 0.0F, s0 * rIn0).color(255, 200, 105, aIn0).endVertex();
        }
        poseStack.popPose();
    }

    private static void drawExpandingShockwave(VertexConsumer vc, PoseStack poseStack, float maxRadius, float progress) {
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float ease = 1.0F - (1.0F - p) * (1.0F - p);
        float rOut = 0.9F + ease * maxRadius;
        float rIn = Math.max(0.2F, rOut - (1.15F * (1.0F - p * 0.55F)));
        int alpha = (int) (235 * (1.0F - p));
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.16D, 0.0D);
        Matrix4f m = poseStack.last().pose();
        drawHorizontalRing(vc, m, rIn, rOut, 36, 255, 200, 105, alpha);
        drawHorizontalRing(vc, m, Math.max(0.1F, rOut - 0.25F), rOut, 36, 255, 245, 210, alpha);
        poseStack.popPose();
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn, 0.0F, s0 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.0F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.0F, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rIn, 0.0F, s0 * rIn).color(r, g, b, a).endVertex();
        }
    }

    private static void drawEyeGlintStar(
            VertexConsumer vc, PoseStack poseStack, float bodyYaw, double heightY, double fwdDist,
            float progress, int r, int g, int b
    ) {
        float p = Mth.clamp(progress, 0.0F, 1.0F);
        float env = Mth.sin(p * Mth.PI);
        if (env <= 0.02F) return;
        float rad = bodyYaw * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(rad) * fwdDist;
        double fz = Mth.cos(rad) * fwdDist;
        poseStack.pushPose();
        poseStack.translate(fx, heightY, fz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f m = poseStack.last().pose();
        float armH = (0.35F + 1.35F * env);
        float armV = (0.25F + 0.85F * env);
        float thick = 0.09F * env;
        int aCore = (int) (245 * env);
        int aTip = (int) (40 * env);
        // Horizontal flare blade
        vc.vertex(m, -armH, 0.0F, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, 0.0F, thick, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, armH, 0.0F, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, 0.0F, -thick, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, 0.0F, -thick, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, armH, 0.0F, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, 0.0F, thick, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, -armH, 0.0F, 0.0F).color(r, g, b, aTip).endVertex();
        // Vertical flare blade
        vc.vertex(m, 0.0F, -armV, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, thick, 0.0F, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, 0.0F, armV, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, -thick, 0.0F, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, -thick, 0.0F, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, 0.0F, armV, 0.0F).color(r, g, b, aTip).endVertex();
        vc.vertex(m, thick, 0.0F, 0.0F).color(255, 252, 235, aCore).endVertex();
        vc.vertex(m, 0.0F, -armV, 0.0F).color(r, g, b, aTip).endVertex();
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(RuinGuardEntity entity) {
        return TEXTURE;
    }
}
