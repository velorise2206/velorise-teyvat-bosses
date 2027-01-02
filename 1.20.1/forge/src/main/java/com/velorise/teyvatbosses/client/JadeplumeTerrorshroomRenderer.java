package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * High-precision Renderer for Boss #7 {@link JadeplumeTerrorshroomEntity}:
 * <ul>
 *   <li>47-bone Pose-Snapshot Shortest-Arc C2-Quintic Crossfade state machine ({@link AnimSM} + {@link BonePose})
 *       with {@code animEpoch} tracking, sub-clip reset for {@code charge_prepare}/{@code furious_charge}/{@code charge_brake},
 *       and per-skill adaptive blend durations.</li>
 *   <li>True Hitstop freeze-frame ({@code frozenEvalSec}) + high-frequency impact body shudder
 *       ({@link #computeImpactShudder}) on heavy slams, spore detonations, and scorched/exhausted states.</li>
 *   <li>Procedural secondary motion layer: exponentially-damped neck/head look-at tracking toward the player,
 *       turn-in-place foot stepping, critically-damped tail-fan spring physics, hurt recoil, and Activated crest pulse.</li>
 *   <li>Cohesive Dendro/Activated/Scorched ground danger telegraphs + 3D dual-layer shockwaves, vertical leap pillars, and slash ribbons.</li>
 * </ul>
 */
public class JadeplumeTerrorshroomRenderer extends EntityRenderer<JadeplumeTerrorshroomEntity> {
    public static final float BOSS_SCALE = 1.5F;
    private static final String[][] FOOT_CHAINS = {
            {"root", "pelvis", "leg_l_thigh", "leg_l_shin", "leg_l_foot"},
            {"root", "pelvis", "leg_r_thigh", "leg_r_shin", "leg_r_foot"}
    };
    private static final float[][][] SOLE_POINTS = {
            {{0.0F, 2.36F, -6.58F}, {0.0F, 2.36F, 4.89F}, {-4.44F, 2.36F, -1.0F}, {4.44F, 2.36F, -1.0F}},
            {{0.0F, 2.36F, -6.58F}, {0.0F, 2.36F, 4.89F}, {-4.44F, 2.36F, -1.0F}, {4.44F, 2.36F, -1.0F}}
    };
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme");
    private static final ResourceLocation DENDRO_ORB_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_spore_orb.png");
    private static final ResourceLocation DENDRO_LEAF_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_leaf_petal.png");
    private static final ResourceLocation SIGIL_DENDRO_INNER_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_dendro_inner.png");
    private static final ResourceLocation SIGIL_DENDRO_OUTER_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_dendro_outer.png");
    private static final ResourceLocation SIGIL_ENERGY_SKIRT_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_energy_skirt.png");

    private static final class BonePose {
        float x, y, z;
        float xRot, yRot, zRot;
        float xScale = 1.0F, yScale = 1.0F, zScale = 1.0F;

        void capture(ModelPart p) {
            this.x = p.x;
            this.y = p.y;
            this.z = p.z;
            this.xRot = p.xRot;
            this.yRot = p.yRot;
            this.zRot = p.zRot;
            this.xScale = p.xScale;
            this.yScale = p.yScale;
            this.zScale = p.zScale;
        }

        void copyFrom(BonePose o) {
            this.x = o.x;
            this.y = o.y;
            this.z = o.z;
            this.xRot = o.xRot;
            this.yRot = o.yRot;
            this.zRot = o.zRot;
            this.xScale = o.xScale;
            this.yScale = o.yScale;
            this.zScale = o.zScale;
        }
    }

    private static final class AnimSM {
        String lastClip = null;
        int lastEpoch = -1;
        int lastAnimState = -1;
        float clipStartTick = 0.0F;
        float blendStartTick = -100.0F;
        float blendDurTicks = 4.0F;
        float lastClientSec = 0.0F;
        float smoothHorizSpeed = 0.0F;
        float walkCycleSec = 0.0F;
        float chargeCycleSec = 0.0F;
        float smoothLookYaw = 0.0F;
        float smoothLookPitch = 0.0F;
        float smoothTurnRate = 0.0F;
        float turnStepPhase = 0.0F;
        boolean hasLastPose = false;
        boolean wasHitstop = false;
        boolean wasIdleMoving = false;
        float smoothPhysWeight = 0.35F;
        float frozenEvalSec = 0.0F;
        int lastShakeState = -1;
        int lastShakeTick = -1;
        final Map<String, BonePose> fromPose = new HashMap<>(64);
        final Map<String, BonePose> lastPose = new HashMap<>(64);
        final JadeplumeTailPhysics.State tailPhysics = new JadeplumeTailPhysics.State();
    }

    private final Map<JadeplumeTerrorshroomEntity, AnimSM> animStates = new WeakHashMap<>();
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> bodyModel;
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> emissiveModel;

    public JadeplumeTerrorshroomRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.emissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.9F * BOSS_SCALE;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeTerrorshroomEntity entity) {
        return TEXTURE;
    }

    private static float blendDurationFor(int prevState, int nextState, String prevClip, String nextClip) {
        // Standing up from prone belly-flat stun/subdued -> smooth weighty recovery (0.70s)
        if ((prevState == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN
                || prevState == JadeplumeTerrorshroomEntity.STATE_SUBDUED)
                && nextState != JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN
                && nextState != JadeplumeTerrorshroomEntity.STATE_SUBDUED
                && nextState != JadeplumeTerrorshroomEntity.STATE_DEFEATED) {
            return 14.0F;
        }
        // Returning from any attack back to idle/walk -> smooth 0.425s settle (never snap to 3t on walk)
        if (nextState == JadeplumeTerrorshroomEntity.STATE_IDLE && prevState != JadeplumeTerrorshroomEntity.STATE_IDLE) {
            return 8.5F;
        }
        // Idle <-> Walk locomotion transition
        if (nextState == JadeplumeTerrorshroomEntity.STATE_IDLE) {
            return 7.0F;
        }
        // Sub-clip switches inside Furious Charge (charge_prepare <-> furious_charge <-> charge_brake)
        if (nextState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE
                && prevState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE) {
            return 5.5F;
        }
        return switch (nextState) {
            case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN,
                 JadeplumeTerrorshroomEntity.STATE_SUBDUED,
                 JadeplumeTerrorshroomEntity.STATE_DEFEATED -> 6.5F;
            case JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE,
                 JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS -> 5.5F;
            default -> 6.5F;
        };
    }

    private static float wrapRad(float rad) {
        float twoPi = (float) (Math.PI * 2.0D);
        float r = (rad + (float) Math.PI) % twoPi;
        if (r < 0.0F) r += twoPi;
        return r - (float) Math.PI;
    }

    private static float lerpAngleRad(float from, float to, float alpha) {
        return from + wrapRad(to - from) * alpha;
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
        float liveTick = entity.tickCount + partialTicks;
        float clientSec = liveTick / 20.0F;
        int animState = entity.getAnimState();
        int animEpoch = entity.getAnimEpoch();

        AnimSM sm = animStates.computeIfAbsent(entity, e -> {
            AnimSM s = new AnimSM();
            s.lastClip = e.getActiveAnimationClip();
            s.lastEpoch = animEpoch;
            s.lastAnimState = animState;
            s.clipStartTick = liveTick;
            s.blendStartTick = liveTick - 20.0F;
            s.lastClientSec = clientSec;
            return s;
        });

        float dt = Math.max(0.0F, Math.min(0.10F, clientSec - sm.lastClientSec));
        sm.lastClientSec = clientSec;

        // Smoothly drive running stride animation when chasing/returning in STATE_IDLE
        double hSpeed = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        sm.smoothHorizSpeed = Mth.lerp(Math.min(1.0F, dt * 10.0F), sm.smoothHorizSpeed, (float) hSpeed);
        float instTurnRate = Math.abs(Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO));
        sm.smoothTurnRate = Mth.lerp(Math.min(1.0F, dt * 8.0F), sm.smoothTurnRate, instTurnRate);
        boolean idleMoving = animState == JadeplumeTerrorshroomEntity.STATE_IDLE
                && (sm.wasIdleMoving ? sm.smoothHorizSpeed > 0.022F : sm.smoothHorizSpeed > 0.044F);
        sm.wasIdleMoving = idleMoving;
        String targetClip = idleMoving ? "walk" : entity.getActiveAnimationClip();

        // Detect clip or animEpoch transition -> snapshot all 47 bones into fromPose for shortest-arc crossfade
        if (sm.lastClip != null && (!sm.lastClip.equals(targetClip) || sm.lastEpoch != animEpoch)) {
            if (sm.hasLastPose) {
                for (Map.Entry<String, BonePose> e : sm.lastPose.entrySet()) {
                    sm.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
            }
            sm.blendStartTick = liveTick;
            sm.blendDurTicks = blendDurationFor(sm.lastAnimState, animState, sm.lastClip, targetClip);
            boolean subClipSwitch = animState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE
                    && !targetClip.equals(sm.lastClip);
            if (sm.lastEpoch != animEpoch || sm.lastAnimState != animState || subClipSwitch) {
                boolean alreadyProneCollapse = (animState == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN
                        || animState == JadeplumeTerrorshroomEntity.STATE_SUBDUED)
                        && (sm.lastAnimState == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING
                        || sm.lastAnimState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS);
                // feather_spreading & rapid_pecks already end in the exact prone belly-flat pose (0.85s);
                // jump directly into the panting loop instead of replaying the sprint trip-dive collapse.
                sm.clipStartTick = alreadyProneCollapse ? (liveTick - 17.0F) : liveTick;
                if ("furious_charge".equals(targetClip)) {
                    sm.chargeCycleSec = 0.0F;
                }
            }
            sm.lastClip = targetClip;
            sm.lastEpoch = animEpoch;
            sm.lastAnimState = animState;
            sm.wasHitstop = false;
        }

        if ((idleMoving || (animState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && sm.smoothHorizSpeed > 0.025F))
                && !sm.wasHitstop) {
            float pace = (animState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS)
                    ? Mth.clamp(sm.smoothHorizSpeed * 4.2F, 0.80F, 1.65F)
                    : Mth.clamp(sm.smoothHorizSpeed * 3.0F, 0.60F, 1.25F);
            sm.walkCycleSec += dt * pace;
        }
        if ("furious_charge".equals(targetClip) && !sm.wasHitstop) {
            float chargePace = Mth.clamp(sm.smoothHorizSpeed * 1.55F, 0.80F, 1.25F);
            sm.chargeCycleSec += dt * chargePace;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_IDLE && !idleMoving && sm.smoothTurnRate > 0.75F) {
            sm.turnStepPhase += dt * Mth.clamp(sm.smoothTurnRate * 1.65F, 2.8F, 7.2F);
        }

        float rawClipSec = Math.max(0.0F, (liveTick - sm.clipStartTick) / 20.0F);
        float liveEvalSec = idleMoving ? sm.walkCycleSec : ("furious_charge".equals(targetClip) ? sm.chargeCycleSec : switch (animState) {
            case JadeplumeTerrorshroomEntity.STATE_IDLE -> clientSec;
            case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN, JadeplumeTerrorshroomEntity.STATE_SUBDUED ->
                    (rawClipSec < 0.85F) ? rawClipSec : (0.85F + ((rawClipSec - 0.85F) % 3.15F));
            default -> rawClipSec;
        });

        // Distance-attenuated cinematic camera shake & hitstop triggers
        triggerCombatCameraShake(entity, sm);

        // True Hitstop pose freeze
        float evalSec;
        if (BossCameraShake.isHitstopActive()) {
            if (!sm.wasHitstop) {
                sm.wasHitstop = true;
                sm.frozenEvalSec = liveEvalSec;
            }
            evalSec = sm.frozenEvalSec;
        } else {
            sm.wasHitstop = false;
            evalSec = liveEvalSec;
        }

        // Evaluate target clip into bodyModel (wrap yaw cleanly on spin recovery)
        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", targetClip);
        if (clip != null) {
            boolean wrapYaw = (animState != JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE
                    && animState != JadeplumeTerrorshroomEntity.STATE_BARRAGE
                    && animState != JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS);
            BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, evalSec, 1.0F, wrapYaw);
        }

        // Shortest-arc 3-axis Pose-Snapshot C2 quintic crossfade from fromPose -> current pose
        float rawAlpha = (sm.blendDurTicks > 0.01F)
                ? Mth.clamp((liveTick - sm.blendStartTick) / sm.blendDurTicks, 0.0F, 1.0F)
                : 1.0F;
        if (rawAlpha < 0.999F && !sm.fromPose.isEmpty()) {
            float alpha = SmoothPoseBlender.quinticEase(rawAlpha);
            for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
                ModelPart part = bodyModel.getBone(bname);
                BonePose from = sm.fromPose.get(bname);
                if (part == null || from == null) continue;
                part.x = Mth.lerp(alpha, from.x, part.x);
                part.y = Mth.lerp(alpha, from.y, part.y);
                part.z = Mth.lerp(alpha, from.z, part.z);
                part.xRot = lerpAngleRad(from.xRot, part.xRot, alpha);
                part.yRot = lerpAngleRad(from.yRot, part.yRot, alpha);
                part.zRot = lerpAngleRad(from.zRot, part.zRot, alpha);
                part.xScale = Mth.lerp(alpha, from.xScale, part.xScale);
                part.yScale = Mth.lerp(alpha, from.yScale, part.yScale);
                part.zScale = Mth.lerp(alpha, from.zScale, part.zScale);
            }
        }

        // Snapshot pure clip-blended pose into lastPose BEFORE procedural overlays so snapshots stay drift-free
        for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
            ModelPart part = bodyModel.getBone(bname);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bname, k -> new BonePose()).capture(part);
            }
        }
        sm.hasLastPose = true;

        // Procedural secondary motion (live neck/head look-at, tail fan breathing/flare, hurt recoil, Activated vibration)
        applyProceduralSecondaryMotion(entity, sm, animState, bodyYaw, dt, clientSec, liveTick);

        emissiveModel.copyPoseFrom(bodyModel);

        // High-frequency model-space impact shudder
        float shudder = computeImpactShudder(animState, evalSec, sm.wasHitstop, entity.getElementalState());
        double shudderX = shudder > 0.0F ? Mth.sin(liveTick * 31.0F) * shudder : 0.0D;
        double shudderZ = shudder > 0.0F ? Mth.cos(liveTick * 27.0F) * shudder : 0.0D;

        poseStack.pushPose();
        poseStack.translate(shudderX, 0.0D, shudderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        float footSink = BossFootIK.computeFootSinkBlocks(bodyModel::getBone, FOOT_CHAINS, SOLE_POINTS, 1.501F);
        if (footSink > 0.002F) {
            poseStack.translate(0.0D, -Math.min(footSink, 0.85F), 0.0D);
        }

        float deathDissolve = (animState == JadeplumeTerrorshroomEntity.STATE_DEFEATED)
                ? BossDeathDissolveHelper.computeProgress(liveTick - sm.clipStartTick, 40.0F, 75.0F)
                : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0x78E858);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int el = entity.getElementalState();
        float br = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 0.49F : 1.0F;
        float bg = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 0.43F : 1.0F;
        float bb = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 0.37F : 1.0F;
        BossDeathDissolveHelper.renderModel(
                bodyModel, TEXTURE, RenderType.entityCutout(TEXTURE),
                poseStack, buffer, packedLight, overlay, br, bg, bb, 1.0F, deathDissolve
        );

        // State-reactive pulsing emissive glow (Normal gold-emerald, Activated neon-lime, Scorched fiery-amber)
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            float pulse = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED)
                    ? 0.85F + 0.15F * Mth.sin(clientSec * 9.0F)
                    : 0.65F + 0.22F * Mth.sin(clientSec * 3.5F);
            int alpha = Mth.clamp((int) (pulse * 255.0F * emScale), 0, 255);
            int rgb = switch (el) {
                case JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED -> 0xD8FF88;
                case JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED  -> 0xFF9844;
                default -> 0xFFFFFF;
            };
            int emissiveColor = (alpha << 24) | rgb;
            VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ((emissiveColor >> 16) & 0xFF) / 255.0F, ((emissiveColor >> 8) & 0xFF) / 255.0F,
                    (emissiveColor & 0xFF) / 255.0F, ((emissiveColor >>> 24) & 0xFF) / 255.0F);
        }
        poseStack.popPose();

        boolean isDash = (animState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE
                || animState == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE);
        BossAfterimageHelper.record(entity, bodyYaw, isDash, 2);
        BossAfterimageHelper.renderAfterimages(entity, partialTicks, BOSS_SCALE, poseStack, buffer, TEXTURE,
                entity.getElementalState() == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED ? 0xB8FF38 : 0x48E858,
                0.34F,
                (ps, vc, r, g, b, a) -> bodyModel.renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, a));

        renderTelegraphsAndCombatVfx(entity, bodyYaw, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void applyProceduralSecondaryMotion(JadeplumeTerrorshroomEntity entity, AnimSM sm, int animState,
                                                float bodyYaw, float dt, float clientSec, float liveTick) {
        ModelPart torso = bodyModel.getBone("torso");
        ModelPart neck2 = bodyModel.getBone("neck_2");
        ModelPart head = bodyModel.getBone("head");
        ModelPart tailFan = bodyModel.getBone("tail_fan_root");
        ModelPart crest = bodyModel.getBone("crest_cap");
        int el = entity.getElementalState();

        // 1. Exponentially-damped smooth neck + head look-at tracking toward the player (20% neck_1, 35% neck_2, 45% head)
        ModelPart neck1 = bodyModel.getBone("neck_1");
        float targetLookYaw = 0.0F;
        float targetLookPitch = 0.0F;
        if (head != null && animState != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && animState != JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN
                && animState != JadeplumeTerrorshroomEntity.STATE_SUBDUED) {
            Player localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null && !localPlayer.isCreative() && !localPlayer.isSpectator()
                    && localPlayer.distanceToSqr(entity) < 34.0D * 34.0D) {
                double dx = localPlayer.getX() - entity.getX();
                double dy = localPlayer.getEyeY() - (entity.getY() + 2.4D);
                double dz = localPlayer.getZ() - entity.getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float relYaw = Mth.clamp(Mth.wrapDegrees(desiredYaw - bodyYaw), -36.0F, 36.0F);
                float relPitch = Mth.clamp((float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG), -22.0F, 22.0F);
                float weight = (animState == JadeplumeTerrorshroomEntity.STATE_IDLE
                        || animState == JadeplumeTerrorshroomEntity.STATE_BARRAGE
                        || animState == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING
                        || entity.isPreparingCharge()) ? 0.90F : 0.30F;
                targetLookYaw = relYaw * Mth.DEG_TO_RAD * weight;
                targetLookPitch = relPitch * Mth.DEG_TO_RAD * weight;
            }
        }
        float lookAlpha = 1.0F - (float) Math.exp(-dt * 9.5F);
        sm.smoothLookYaw = Mth.lerp(lookAlpha, sm.smoothLookYaw, targetLookYaw);
        sm.smoothLookPitch = Mth.lerp(lookAlpha, sm.smoothLookPitch, targetLookPitch);
        if (Math.abs(sm.smoothLookYaw) > 1.0E-4F || Math.abs(sm.smoothLookPitch) > 1.0E-4F) {
            if (neck1 != null) {
                neck1.yRot += sm.smoothLookYaw * 0.20F;
                neck1.xRot += sm.smoothLookPitch * 0.20F;
            }
            if (neck2 != null) {
                neck2.yRot += sm.smoothLookYaw * 0.35F;
                neck2.xRot += sm.smoothLookPitch * 0.30F;
            }
            if (head != null) {
                head.yRot += sm.smoothLookYaw * 0.45F;
                head.xRot += sm.smoothLookPitch * 0.50F;
            }
        }

        // 2. Critically-damped 3-segment spring-chain physics for tail plumes, webs, whiskers & antennae
        if (tailFan != null) {
            float bossHSpeed = (float) Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
            float bossVSpeed = (float) (entity.getY() - entity.yo);
            float physWeight = switch (animState) {
                case JadeplumeTerrorshroomEntity.STATE_DEFEATED -> 0.0F;
                case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN,
                     JadeplumeTerrorshroomEntity.STATE_SUBDUED -> 0.15F;
                case JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING -> 0.18F;
                case JadeplumeTerrorshroomEntity.STATE_IDLE,
                     JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE -> 0.35F;
                default -> 0.15F;
            };
            sm.smoothPhysWeight = Mth.lerp(1.0F - (float) Math.exp(-dt * 8.0F), sm.smoothPhysWeight, physWeight);
            JadeplumeTailPhysics.apply(
                    bodyModel, sm.tailPhysics, dt, clientSec,
                    bodyYaw, bossHSpeed, bossVSpeed,
                    0.0F, 0.0F, sm.smoothPhysWeight,
                    el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED
            );
        }

        // 3. Hurt flinch micro-recoil when struck
        if (entity.hurtTime > 0 && torso != null) {
            float hurtFrac = (float) entity.hurtTime / (float) Math.max(1, entity.hurtDuration);
            float kick = Mth.sin(hurtFrac * (float) Math.PI) * 0.11F;
            torso.xRot -= kick;
            if (head != null) head.xRot -= kick * 0.85F;
        }

        // 4. Activated crest pulse (no torso jitter) / Exhausted panting
        if (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED && animState != JadeplumeTerrorshroomEntity.STATE_DEFEATED) {
            if (crest != null) crest.xRot += Mth.sin(clientSec * 4.0F) * 0.045F;
        } else if (animState == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN && torso != null) {
            torso.xRot += Mth.sin(clientSec * 5.2F) * 0.035F;
        }

        // 5. Speed-reactive alternating bird-step overlay during Rapid Pecks so feet march with lunge movement
        if (animState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && sm.smoothHorizSpeed > 0.025F) {
            float strideW = Mth.clamp((sm.smoothHorizSpeed - 0.025F) / 0.14F, 0.0F, 1.0F);
            float phase = sm.walkCycleSec * (float) (Math.PI * 2.0D / 1.24D);
            float sL = -Mth.sin(phase); // negative sin: thigh swings forward (-xRot) while lifted (cos > 0), pushes back (+xRot) while planted
            float sR = -sL;
            float liftL = Math.max(0.0F, Mth.cos(phase));
            float liftR = Math.max(0.0F, -Mth.cos(phase));

            ModelPart pelvis = bodyModel.getBone("pelvis");
            ModelPart lThigh = bodyModel.getBone("leg_l_thigh");
            ModelPart lShin = bodyModel.getBone("leg_l_shin");
            ModelPart lFoot = bodyModel.getBone("leg_l_foot");
            ModelPart rThigh = bodyModel.getBone("leg_r_thigh");
            ModelPart rShin = bodyModel.getBone("leg_r_shin");
            ModelPart rFoot = bodyModel.getBone("leg_r_foot");

            if (lThigh != null) lThigh.xRot += sL * 0.44F * strideW;
            if (lShin != null) lShin.xRot += liftL * 0.48F * strideW;
            if (lFoot != null) lFoot.xRot -= (sL * 0.24F + liftL * 0.28F) * strideW;
            if (rThigh != null) rThigh.xRot += sR * 0.44F * strideW;
            if (rShin != null) rShin.xRot += liftR * 0.48F * strideW;
            if (rFoot != null) rFoot.xRot -= (sR * 0.24F + liftR * 0.28F) * strideW;
            if (pelvis != null) pelvis.zRot += sL * 0.045F * strideW;
        }

        // 6. Subtle turn-in-place foot stepping when pivoting in STATE_IDLE so feet never look glued
        if (animState == JadeplumeTerrorshroomEntity.STATE_IDLE && sm.smoothHorizSpeed <= 0.035F && sm.smoothTurnRate > 0.75F) {
            float turnW = Mth.clamp((sm.smoothTurnRate - 0.75F) / 3.0F, 0.0F, 0.75F);
            float liftL = Math.max(0.0F, Mth.sin(sm.turnStepPhase));
            float liftR = Math.max(0.0F, -Mth.sin(sm.turnStepPhase));
            ModelPart lThigh = bodyModel.getBone("leg_l_thigh");
            ModelPart lShin = bodyModel.getBone("leg_l_shin");
            ModelPart rThigh = bodyModel.getBone("leg_r_thigh");
            ModelPart rShin = bodyModel.getBone("leg_r_shin");
            if (lThigh != null) lThigh.xRot -= liftL * 0.24F * turnW;
            if (lShin != null) lShin.xRot += liftL * 0.30F * turnW;
            if (rThigh != null) rThigh.xRot -= liftR * 0.24F * turnW;
            if (rShin != null) rShin.xRot += liftR * 0.30F * turnW;
        }
    }

    private static float computeImpactShudder(int animState, float evalSec, boolean inHitstop, int elState) {
        if (inHitstop) return 0.065F;
        if (animState == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && evalSec >= 4.45F && evalSec <= 4.80F) {
            return 0.075F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && evalSec >= 4.75F && evalSec <= 5.85F) {
            return 0.070F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && evalSec >= 3.85F && evalSec <= 4.25F) {
            return 0.055F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES && evalSec < 0.70F) {
            return 0.060F * (1.0F - evalSec / 0.70F);
        }
        if (elState == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED && animState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE) {
            return 0.025F;
        }
        return 0.0F;
    }

    private static void triggerCombatCameraShake(JadeplumeTerrorshroomEntity entity, AnimSM sm) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == sm.lastShakeState && t == sm.lastShakeTick) return;

        Vec3 pos = entity.position();
        Vec3 tele = entity.getSyncedTelegraphPos();
        float teleYaw = entity.getSyncedTelegraphYaw();
        float teleRad = teleYaw * Mth.DEG_TO_RAD;
        Vec3 teleFwd = new Vec3(-Mth.sin(teleRad), 0.0D, Mth.cos(teleRad));
        boolean act = (entity.getElementalState() == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED);
        int pRgb = act ? 0xB8FF38 : 0x58E848;
        int cRgb = 0xECFFA8;
        int dRgb = 0x243820;
        if (st == JadeplumeTerrorshroomEntity.STATE_SPAWN_ROAR && t == 22) {
            BossCameraShake.triggerAt(pos, 0.48F, 30.0D);
            BossWorldVfxManager.spawnRoarWave(pos, pRgb, cRgb, 1.15F);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_ACTIVATED_ROAR && t == 10) {
            BossCameraShake.triggerAt(pos, 0.54F, 30.0D);
            BossWorldVfxManager.spawnRoarWave(pos, pRgb, cRgb, 1.18F);
            BossAtmosphereManager.pulse(pos, 0x48E858, 0.36F, 72, 44.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && (t == 18 || t == 48)) {
            BossCameraShake.triggerAt(pos, (t == 18) ? 0.42F : 0.46F, 26.0D);
            if (t == 18) {
                BossWorldVfxManager.spawnSlashVfx(pos, 1.45D, entity.yBodyRot, -155.0F, -4.0F, pRgb, cRgb, 5.6F);
            } else {
                BossWorldVfxManager.spawnSlashVfx(pos, 1.65D, teleYaw, -115.0F, 18.0F, pRgb, cRgb, 5.8F);
            }
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && t == 90) {
            BossCameraShake.triggerHitstop(tele, 3, 0.72F, 32.0D);
            BossWorldVfxManager.spawnDendroEruption(tele, pRgb, 1.24F);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && (t == 96 || t == 104 || t == 112)) {
            float sc = 0.90F + ((t - 96) / 8) * 0.20F;
            BossCameraShake.triggerHitstop(pos, 2, 0.66F, 32.0D);
            BossWorldVfxManager.spawnDendroEruption(pos, pRgb, sc);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING && t == 84) {
            BossCameraShake.triggerHitstop(pos, 2, 0.56F, 30.0D);
            BossWorldVfxManager.spawnDendroEruption(pos, pRgb, 1.15F);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && (t == 17 || t == 79)) {
            BossCameraShake.triggerAt(pos, 0.44F, 26.0D);
            BossWorldVfxManager.spawnFlash(pos.add(0.0D, 1.6D, 0.0D), cRgb, 4.0F, 7.4F, 5);
            BossWorldVfxManager.spawnDustRing(BossWorldVfxManager.snapToGround(pos), dRgb, 10, 1.6F, 0.32F, 1.2F, 2.5F, 22);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && (t == 53 || t == 115)) {
            BossCameraShake.triggerAt(pos, 0.32F, 22.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && (t == 31 || t == 47 || t == 63)) {
            BossCameraShake.triggerAt(pos, 0.38F, 24.0D);
            float dir = (t == 47) ? -1.0F : 1.0F;
            BossWorldVfxManager.spawnSlashVfx(pos, 1.55D, teleYaw, dir * 100.0F, dir * -22.0F, pRgb, cRgb, 5.6F);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && t == 79) {
            Vec3 peckPos = pos.add(teleFwd.scale(3.6D));
            BossCameraShake.triggerHitstop(peckPos, 2, 0.62F, 28.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 2.05D, teleYaw, 0.0F, 78.0F, pRgb, cRgb, 6.4F);
            BossWorldVfxManager.spawnDendroEruption(peckPos, pRgb, 0.98F);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES && t == 2) {
            BossCameraShake.triggerHitstop(pos, 2, 0.50F, 26.0D);
            BossWorldVfxManager.spawnRoarWave(pos, pRgb, cRgb, 1.08F);
            BossAtmosphereManager.pulse(pos, 0x7CF23A, 0.36F, 76, 46.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_DEFEATED && t == 38) {
            BossCameraShake.triggerHitstop(pos, 4, 0.72F, 30.0D);
        } else {
            return;
        }
        sm.lastShakeState = st;
        sm.lastShakeTick = t;
    }

    private static void renderTelegraphsAndCombatVfx(JadeplumeTerrorshroomEntity entity, float bodyYaw, float partialTicks,
                                                     PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        int el = entity.getElementalState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();

        // State-matched Dendro VFX tint (Normal emerald, Activated neon-lime, Scorched fiery-amber)
        int vr = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 255 : (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED ? 195 : 110);
        int vg = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 150 : 255;
        int vb = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 55  : (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED ? 95  : 120);
        float liveTicks = entity.tickCount + partialTicks;

        // 0. Continuous Activated Fury ambient aura (skip during Furious Charge so nothing glues to the sprinting boss)
        if (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED
                && st != JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE
                && st != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && st != JadeplumeTerrorshroomEntity.STATE_SUBDUED
                && st != JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN) {
            float auraPulse = 0.5F + 0.5F * Mth.sin(liveTicks * 0.20F);
            drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.09D, 0.0D,
                    2.65F + auraPulse * 0.15F, liveTicks * 1.6F, 155, 255, 95, (int) (85 + auraPulse * 40));
            drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D,
                    1.65F, 1.95F, 2.50F, liveTicks * 0.045F, 145, 255, 90, (int) (48 + auraPulse * 30), 0);
        }

        // 1. Spawn Roar & Activated Roar expanding textured Dendro/Catalyze shockwaves
        if (st == JadeplumeTerrorshroomEntity.STATE_SPAWN_ROAR && ticks >= 22.0F && ticks <= 38.0F) {
            float p = (ticks - 22.0F) / 16.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.4F + p * 6.6F, 1.35F, p, vr, vg, vb);
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.5D, 0.0D, p, 8, 5.0F, 2.2F, 11.0F, 145, 255, 115, (int) ((1.0F - p) * 220));
        }
        if (st == JadeplumeTerrorshroomEntity.STATE_ACTIVATED_ROAR && ticks >= 10.0F && ticks <= 28.0F) {
            float p = (ticks - 10.0F) / 18.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.16D, 0.0D, 1.6F + p * 7.8F, 1.75F, p, 195, 255, 110);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.5D, 0.0D, 2.4F * (1.0F - p * 0.65F), ticks * 14.0F, 215, 255, 140, (int) ((1.0F - p) * 235));
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.9D, 0.0D, p, 12, 6.2F, 2.8F, 23.0F, 200, 255, 105, (int) ((1.0F - p) * 235));
        }

        // 2. Volatile Spore Cloud unified RED telegraph + spore mist windup + triple sunburst detonations
        if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD) {
            if (ticks <= 114.0F) {
                float prog = (ticks <= 96.0F) ? Mth.clamp(ticks / 96.0F, 0.0F, 1.0F) : 1.0F;
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 8.8F, prog);
            }
            if (ticks >= 16.0F && ticks < 96.0F) {
                float wp = Mth.clamp((ticks - 16.0F) / 80.0F, 0.0F, 1.0F);
                float mistR = 2.5F + wp * 4.7F;
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.11D, oz, mistR, ticks * 1.1F, 205, 255, 95, (int) (38 + wp * 88));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, ox, oy + 0.12D, oz, 2.0F + wp * 3.8F, ticks * 2.2F, 165, 255, 95, (int) (45 + wp * 95));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, ox, oy + 0.13D, oz, 2.6F + wp * 5.0F, -ticks * 1.4F, 125, 255, 105, (int) (35 + wp * 85));
                drawRisingAuraColumn(poseStack, buffer, ox, oy + 0.12D, oz, 1.9F + wp * 1.4F, 2.6F + wp * 2.0F, 1.8F + wp * 1.4F, ticks * 0.06F, 175, 255, 95, (int) (30 + wp * 72), 0);
            }
            if (ticks >= 82.0F && ticks <= 96.0F) {
                float cp = (ticks - 82.0F) / 14.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, ox, oy + 3.6D, oz, 2.2F + cp * 2.4F, ticks * 15.0F, 255, 248, 125, (int) (Math.sin(cp * Math.PI) * 250));
            }
            if (ticks >= 95.0F && ticks <= 108.0F) {
                float dp = (ticks - 95.0F) / 13.0F;
                drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.14D, oz, 1.8F + dp * 6.8F, 3.2F * (1.0F - dp * 0.5F), dp, 215, 255, 110);
            }
            for (float blastTick : new float[]{96.0F, 104.0F, 112.0F}) {
                if (ticks >= blastTick && ticks <= blastTick + 14.0F) {
                    float p = (ticks - blastTick) / 14.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.16D, oz, 1.5F + p * 8.4F, 1.85F, p, vr, vg, vb);
                    VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, ox, oy + 1.6D, oz, 2.2F + p * 3.6F, ticks * 6.0F, 225, 255, 95, (int) ((1.0F - p) * 185));
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, ox, oy + 1.8D, oz, 3.8F * (1.0F - p * 0.55F), ticks * 12.0F, 250, 255, 165, (int) ((1.0F - p) * 235));
                    drawLeafPetalBurst(poseStack, buffer, ox, oy + 0.9D, oz, p, 12, 7.6F, 2.9F, blastTick, 195, 255, 95, (int) ((1.0F - p) * 235));
                }
            }
            if (ticks >= 96.0F && ticks <= 140.0F) {
                float fade = (ticks <= 112.0F) ? 1.0F : Mth.clamp(1.0F - (ticks - 112.0F) / 28.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.10D, oz, 8.4F, ticks * 0.5F, 195, 255, 90, (int) (115 * fade));
                drawRisingAuraColumn(poseStack, buffer, ox, oy + 0.12D, oz, 6.8F, 8.2F, 1.40F, ticks * 0.05F, 165, 255, 95, (int) (72 * fade), 0);
            }
        }

        // 3. Majestic Dance unified RED telegraphs + textured Genshin 3D slash ribbons + slam shockwave & petals
        if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE) {
            if (ticks <= 18.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 6.2F, Mth.clamp(ticks / 18.0F, 0.0F, 1.0F));
            } else if (ticks >= 28.0F && ticks <= 48.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 75.0F, Mth.clamp((ticks - 28.0F) / 20.0F, 0.0F, 1.0F));
            } else if (ticks >= 58.0F && ticks <= 90.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 6.8F, Mth.clamp((ticks - 58.0F) / 32.0F, 0.0F, 1.0F));
            }
            if (ticks >= 12.0F && ticks <= 26.0F) {
                float p = (ticks - 12.0F) / 14.0F;
                drawGenshinDendroSlash(poseStack, buffer, p, bodyYaw - p * 260.0F, 1.45D, 5.6F, 1.85F, 210.0F, -4.0F, vr, vg, vb);
                if (ticks >= 14.0F) {
                    float pp = (ticks - 14.0F) / 12.0F;
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.4D, 0.0D, pp, 10, 5.4F, 1.8F, 17.0F, 165, 255, 105, (int) ((1.0F - pp) * 230));
                }
            }
            if (ticks >= 43.0F && ticks <= 56.0F) {
                float p = (ticks - 43.0F) / 13.0F;
                drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw + 55.0F - p * 115.0F, 1.65D, 5.8F, 1.95F, 165.0F, 18.0F, vr, vg, vb);
                if (ticks >= 44.0F && ticks <= 54.0F) {
                    float vp = (ticks - 44.0F) / 10.0F;
                    drawGenshinDendroSlash(poseStack, buffer, vp, lockedYaw, 1.85D, 5.6F, 1.35F, 125.0F, 82.0F, 225, 255, 105);
                }
                if (ticks >= 46.0F) {
                    float pp = (ticks - 46.0F) / 10.0F;
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.5D, 0.0D, pp, 8, 5.2F, 1.9F, 47.0F, 215, 255, 110, (int) ((1.0F - pp) * 225));
                }
            }
            if (ticks >= 46.0F && ticks <= 72.0F) {
                float fp = (ticks - 46.0F) / 26.0F;
                float fade = 1.0F - fp * fp;
                int fa = Mth.clamp((int) (235.0F * fade), 0, 255);
                VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
                float reach = 5.8F * Math.min(1.0F, fp * 3.8F);
                for (float branchDeg : new float[]{-22.0F, -9.0F, 0.0F, 10.0F, 24.0F}) {
                    Vec3 dir = Vec3.directionFromRotation(0.0F, lockedYaw + branchDeg);
                    float len = reach * (branchDeg == 0.0F ? 1.0F : 0.78F);
                    GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc,
                            new Vec3(ox, oy + 0.16D, oz),
                            new Vec3(ox + dir.x * len, oy + 0.16D, oz + dir.z * len),
                            branchDeg == 0.0F ? 0.34F : 0.22F, -ticks * 0.18F,
                            branchDeg == 0.0F ? 235 : 145, 255, 95, fa);
                }
                if (ticks <= 58.0F) {
                    float sp = (ticks - 46.0F) / 12.0F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, ox, oy + 0.6D, oz, 3.1F * (1.0F - sp * 0.45F), ticks * 10.0F, 255, 248, 120, (int) ((1.0F - sp) * 245));
                }
            }
            if (ticks >= 72.0F && ticks <= 90.0F) {
                float lp = (ticks - 72.0F) / 18.0F;
                if (ticks <= 82.0F) {
                    float tp = (ticks - 72.0F) / 10.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.12D, 0.0D, 1.2F + tp * 3.8F, 1.15F, tp, 175, 255, 100);
                }
                // Rising golden-emerald leap pillar echoing reference aerial tuck
                drawRisingAuraColumn(poseStack, buffer, 0.0D, -0.35D, 0.0D, 1.7F, 2.7F, 2.6F, ticks * 0.11F, 195, 255, 95, (int) (160 * (1.0F - lp * 0.32F)), 0);
                VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 0.45D, 0.0D, 2.3F * (1.0F - lp * 0.3F), ticks * 7.0F, 215, 255, 105, (int) (175 * (1.0F - lp * 0.35F)));
            }
            if (ticks >= 90.0F && ticks <= 112.0F) {
                if (ticks <= 106.0F) {
                    float p = (ticks - 90.0F) / 16.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.15D, oz, 1.5F + p * 7.0F, 2.05F, p, vr, vg, vb);
                }
                float sp = (ticks - 90.0F) / 22.0F;
                float sf = 1.0F - sp;
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, ox, oy + 0.13D, oz, 4.4F + sp * 2.4F, ticks * 1.8F, 220, 255, 100, (int) (185 * sf));
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.12D, oz, 6.2F + sp * 1.4F, 0.0F, 200, 255, 95, (int) (145 * sf));
                drawLeafPetalBurst(poseStack, buffer, ox, oy + 0.7D, oz, sp, 12, 6.6F, 2.8F, 91.0F, 205, 255, 100, (int) (235 * sf));
            }
        }

        // 4. Barrage (tail-whip leaf-dart volleys + leap updraft)
        if (st == JadeplumeTerrorshroomEntity.STATE_BARRAGE) {
            float[] volleyStarts = {24.0F, 49.0F, 71.0F, 99.0F};
            float[] volleyDurs   = {10.0F, 10.0F, 10.0F, 11.0F};
            float[] volleyRadii  = {4.0F, 4.2F, 4.4F, 4.8F};
            float[] volleyTilts  = {-18.0F, 18.0F, 0.0F, 12.0F};
            double[] volleyYs    = {2.4D, 2.5D, 2.6D, 3.1D};
            for (int i = 0; i < volleyStarts.length; i++) {
                float vs = volleyStarts[i];
                float vd = volleyDurs[i];
                if (ticks >= vs && ticks <= vs + vd) {
                    float p = (ticks - vs) / vd;
                    float sweepYaw = bodyYaw + ((i % 2 == 0) ? -35.0F + p * 75.0F : 35.0F - p * 75.0F);
                    drawGenshinDendroSlash(poseStack, buffer, p, sweepYaw, volleyYs[i], volleyRadii[i], 1.50F, 140.0F, volleyTilts[i], 210, 255, 100);
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.2D, 0.0D, 2.0F * (1.0F - p * 0.65F), ticks * 14.0F, 240, 255, 150, (int) ((1.0F - p) * 235));
                    VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 3.2D, 0.0D, 1.85F * (1.0F - p * 0.45F), -ticks * 8.0F, 185, 255, 95, (int) ((1.0F - p) * 190));
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 3.0D, 0.0D, p, 8, 4.4F, 1.6F, vs, 200, 255, 105, (int) ((1.0F - p) * 235));
                }
            }
            if (ticks >= 85.0F && ticks <= 98.0F) {
                float p = (ticks - 85.0F) / 13.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.1F + p * 3.1F, 1.15F, p, 145, 255, 105);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, 0.0D, 0.11D, 0.0D, 3.4F * (1.0F - p * 0.3F), 0.0F, 155, 255, 100, (int) ((1.0F - p) * 135));
            }
            if (ticks >= 99.0F && ticks <= 118.0F) {
                float lp = (ticks - 99.0F) / 19.0F;
                float fade = 1.0F - lp * lp;
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 1.2D, 0.0D, 1.05F, 2.15F, 6.5F, ticks * 0.16F, 240, 255, 105, (int) (195 * fade), (int) (95 * fade));
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 1.2D, 0.0D, 0.55F, 1.10F, 6.8F, -ticks * 0.22F, 255, 250, 185, (int) (220 * fade), (int) (125 * fade));
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.8D, 0.0D, 3.1F * (1.0F - lp * 0.55F), ticks * 14.0F, 255, 248, 125, (int) (245 * fade));
            }
        }

        // 5. Feather Spreading (cocoon charge -> snap-open roar -> orb storm aura)
        if (st == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING) {
            if (ticks <= 84.0F) {
                float cp = Mth.clamp(ticks / 84.0F, 0.0F, 1.0F);
                float hugR = 1.6F + 0.6F * (0.5F + 0.5F * Mth.sin(ticks * 0.28F));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, 0.0D, 0.11D, 0.0D, hugR, ticks * 2.8F, 185, 255, 115, (int) (95 + cp * 125));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.12D, 0.0D, hugR + 0.45F, -ticks * 2.0F, 145, 255, 105, (int) (75 + cp * 120));
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D, hugR * 0.92F, hugR * 1.10F, 2.2F + cp * 0.9F, ticks * 0.09F, 195, 255, 145, (int) (80 + cp * 125), (int) (35 + cp * 55));
                VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                float spherePulse = 1.55F + cp * 1.15F + 0.18F * Mth.sin(ticks * 0.55F);
                GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 1.75D, 0.0D, spherePulse, ticks * 5.0F, 215, 255, 165, (int) (80 + cp * 130));
            }
            if (ticks >= 84.0F && ticks <= 102.0F) {
                float p = (ticks - 84.0F) / 18.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.16D, 0.0D, 1.6F + p * 6.6F, 2.10F, p, 210, 255, 95);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.3D, 0.0D, 3.4F * (1.0F - p * 0.55F), ticks * 13.0F, 245, 255, 165, (int) ((1.0F - p) * 245));
                drawLeafPetalBurst(poseStack, buffer, 0.0D, 2.0D, 0.0D, p, 14, 7.2F, 3.0F, 84.0F, 205, 255, 100, (int) ((1.0F - p) * 240));
            }
            if (ticks >= 84.0F && ticks <= 206.0F) {
                float fade = (ticks <= 194.0F) ? 1.0F : Mth.clamp(1.0F - (ticks - 194.0F) / 12.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.11D, 0.0D, 4.2F, ticks * 2.0F, 195, 255, 95, (int) (145 * fade));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, 0.0D, 0.12D, 0.0D, 3.1F, -ticks * 2.8F, 235, 255, 120, (int) (135 * fade));
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D, 2.0F, 2.9F, 3.4F, ticks * 0.09F, 150, 255, 90, (int) (110 * fade), 0);
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.3F, 2.0F, 2.8F, -ticks * 0.12F, 240, 255, 125, (int) (90 * fade), 0);
            }
            if (ticks >= 96.0F && ticks <= 196.0F) {
                float local = (ticks - 96.0F) % 8.0F;
                float p = local / 8.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.4D, 0.0D, 2.2F * (1.0F - p * 0.55F), ticks * 16.0F, 245, 255, 150, (int) ((1.0F - p) * 225));
                drawLeafPetalBurst(poseStack, buffer, 0.0D, 2.2D, 0.0D, p, 6, 4.6F, 1.8F, (float) Math.floor((ticks - 96.0F) / 8.0F) * 13.0F, 215, 255, 100, (int) ((1.0F - p) * 220));
            }
        }

        // 6. Furious Charge unified RED lane telegraphs + vertical takeoff wind ring + skid bursts (tight 2-pass)
        if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE) {
            boolean isFury = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED);
            if (ticks <= 16.0F) {
                GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 3.4F, 18.0F, Mth.clamp(ticks / 16.0F, 0.0F, 1.0F));
            } else if (isFury && ticks >= 63.0F && ticks <= 78.0F) {
                GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 3.4F, 18.0F, Mth.clamp((ticks - 63.0F) / 15.0F, 0.0F, 1.0F));
            }
            float[] scrapeStarts = isFury ? new float[]{6.0F, 68.0F} : new float[]{6.0F};
            for (int si = 0; si < scrapeStarts.length; si++) {
                float ss = scrapeStarts[si];
                if (ticks >= ss && ticks <= ss + 8.0F) {
                    float sp = (ticks - ss) / 8.0F;
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 0.35D, 0.0D, sp, 5, 2.8F, 0.9F, ss + si, 210, 255, 100, (int) ((1.0F - sp) * 205));
                }
            }
            float[] readyStarts = isFury ? new float[]{12.0F, 74.0F} : new float[]{12.0F};
            for (float rs : readyStarts) {
                if (ticks >= rs && ticks <= rs + 6.0F) {
                    float rp = (ticks - rs) / 6.0F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.2D, 0.0D, 1.3F + rp * 1.6F, ticks * 18.0F, 240, 255, 130, (int) (Math.sin(rp * Math.PI) * 235));
                }
            }
            // Detached vertical circular green-white takeoff wind ring
            float[] ringStarts = isFury ? new float[]{13.0F, 75.0F} : new float[]{13.0F};
            for (float rStart : ringStarts) {
                if (ticks >= rStart && ticks <= rStart + 8.0F) {
                    float rp = (ticks - rStart) / 8.0F;
                    drawVerticalWindRing(poseStack, buffer, ox, oy + 2.0D, oz, lockedYaw, 1.5F + rp * 2.8F, 0.55F, 210, 255, 155, (int) ((1.0F - rp) * 225));
                }
            }
            float[] launchTicks = isFury ? new float[]{17.0F, 79.0F} : new float[]{17.0F};
            for (float launchTick : launchTicks) {
                if (ticks >= launchTick && ticks <= launchTick + 10.0F) {
                    float p = (ticks - launchTick) / 10.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.14D, oz, 1.1F + p * 4.2F, 1.25F, p, vr, vg, vb);
                }
            }
            float[] skidTicks = isFury ? new float[]{52.0F, 114.0F} : new float[]{52.0F};
            for (float skidTick : skidTicks) {
                if (ticks >= skidTick && ticks <= skidTick + 8.0F) {
                    float p = (ticks - skidTick) / 8.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.2F + p * 4.2F, 1.05F, p, 225, 255, 105);
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 0.8D, 0.0D, p, 10, 4.5F, 1.7F, skidTick, 210, 255, 105, (int) ((1.0F - p) * 230));
                }
            }
        }

        // 7. Rapid Pecks unified RED cone telegraph + golden-lime diagonal beak-cleave slash ribbons + impact flares (t=31, 47, 63, 79)
        if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS) {
            if (ticks >= 18.0F && ticks <= 31.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 95.0F, Mth.clamp((ticks - 18.0F) / 13.0F, 0.0F, 1.0F));
            } else if (ticks >= 34.0F && ticks <= 47.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 95.0F, Mth.clamp((ticks - 34.0F) / 13.0F, 0.0F, 1.0F));
            } else if (ticks >= 50.0F && ticks <= 63.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 95.0F, Mth.clamp((ticks - 50.0F) / 13.0F, 0.0F, 1.0F));
            } else if (ticks >= 66.0F && ticks <= 79.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 95.0F, Mth.clamp((ticks - 66.0F) / 13.0F, 0.0F, 1.0F));
            }
            float[] peckTicks = {28.0F, 44.0F, 60.0F, 76.0F};
            for (int i = 0; i < peckTicks.length; i++) {
                float pt = peckTicks[i];
                float dur = (i == 3) ? 12.0F : 10.0F;
                if (ticks >= pt && ticks <= pt + dur) {
                    float p = (ticks - pt) / dur;
                    if (i < 3) {
                        float dir = (i % 2 == 0) ? -1.0F : 1.0F;
                        float tilt = -dir * 22.0F;
                        drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw - dir * 50.0F + dir * p * 102.0F, 1.55D, 5.6F, 1.90F, 150.0F, tilt, 225, 255, 85);
                    } else {
                        drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw, 2.05D, 6.4F, 1.95F, 130.0F, 78.0F, 225, 255, 85);
                    }
                }
            }
            float[] impactTicks = {31.0F, 47.0F, 63.0F, 79.0F};
            Vec3 fwd = Vec3.directionFromRotation(0.0F, lockedYaw).scale(3.0D);
            for (int i = 0; i < impactTicks.length; i++) {
                float it = impactTicks[i];
                float dur = (i == 3) ? 10.0F : 8.0F;
                if (ticks >= it && ticks <= it + dur) {
                    float p = (ticks - it) / dur;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, fwd.x, 0.9D, fwd.z, (i == 3 ? 2.6F : 1.9F) * (1.0F - p * 0.55F), ticks * 16.0F, 255, 248, 120, (int) ((1.0F - p) * 240));
                    drawLeafPetalBurst(poseStack, buffer, fwd.x, 0.7D, fwd.z, p, 6, 3.8F, 1.8F, it, 225, 255, 95, (int) ((1.0F - p) * 230));
                }
            }
            if (ticks >= 78.0F && ticks <= 90.0F) {
                float p = (ticks - 78.0F) / 12.0F;
                drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.15D, oz, 1.3F + p * 5.4F, 1.65F, p, 225, 255, 85);
            }
        }

        // 8. Proliferating Spores scorched volumetric burst + fiery pod launch flares (t=34, 48, 62)
        if (st == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES) {
            if (ticks >= 1.0F && ticks <= 18.0F) {
                float p = (ticks - 1.0F) / 17.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.2F + p * 5.4F, 1.45F, p, 255, 145, 55);
            }
            for (float ft : new float[]{34.0F, 48.0F, 62.0F}) {
                if (ticks >= ft && ticks <= ft + 8.0F) {
                    float p = (ticks - ft) / 8.0F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.1D, 0.0D, 1.9F * (1.0F - p * 0.55F), ticks * 12.0F, 255, 165, 65, (int) ((1.0F - p) * 235));
                    drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.6F, 2.2F, 2.6F, ticks * 0.11F, 255, 130, 48, (int) ((1.0F - p) * 125), 0);
                }
            }
        }

        // 9. Exhausted Stun collapse spore puff + soft breathing emerald pollen shimmer
        if (st == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN) {
            if (ticks <= 22.0F) {
                float p = Mth.clamp(ticks / 22.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, 0.0D, 0.10D, 0.0D, 3.2F + p * 2.0F, ticks * 0.6F, 145, 255, 115, (int) ((1.0F - p) * 120));
                drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.8D, 0.0D, p, 6, 3.6F, -0.7F, 7.0F, 155, 255, 120, (int) ((1.0F - p) * 200));
            } else {
                float breath = 0.5F + 0.5F * Mth.sin(liveTicks * 0.12F);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, 0.0D, 0.08D, 0.0D, 2.6F + breath * 0.35F, liveTicks * 0.4F, 135, 255, 110, (int) (26 + breath * 22));
            }
        }

        // 10. Defeated emerald spore dissipation
        if (st == JadeplumeTerrorshroomEntity.STATE_DEFEATED && ticks >= 38.0F && ticks <= 58.0F) {
            float p = (ticks - 38.0F) / 20.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.6F + p * 6.8F, 1.80F, p, 145, 255, 110);
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.4D, 0.0D, p, 14, 6.4F, 3.4F, 38.0F, 175, 255, 115, (int) ((1.0F - p) * 235));
        }
    }

    private static void drawVerticalWindRing(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float yawDeg,
            float radius, float thickness, int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || radius <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        Matrix4f mat = poseStack.last().pose();
        int segs = 28;
        float rIn = Math.max(0.08F, radius - thickness);
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = (float) (Math.PI * 2.0D * f0);
            float a1 = (float) (Math.PI * 2.0D * f1);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * rIn,    s0 * rIn,    0.0F, f0 * 3.0F, 1.0F, r, g, b, alpha / 3);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * rIn,    s1 * rIn,    0.0F, f1 * 3.0F, 1.0F, r, g, b, alpha / 3);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * radius, s1 * radius, 0.0F, f1 * 3.0F, 0.0F, r, g, b, alpha);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * radius, s0 * radius, 0.0F, f0 * 3.0F, 0.0F, r, g, b, alpha);
        }
        poseStack.popPose();
    }

    private static void drawGroundSigil(
            PoseStack poseStack, MultiBufferSource buffer, ResourceLocation tex,
            double x, double y, double z, float radius, float rotDeg,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || radius <= 0.05F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(tex));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotDeg));
        Matrix4f mat = poseStack.last().pose();
        GenshinVfxHelper.vfxVertex(vc, mat, -radius, 0.0F, -radius, 0.0F, 0.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat, -radius, 0.0F,  radius, 0.0F, 1.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat,  radius, 0.0F,  radius, 1.0F, 1.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat,  radius, 0.0F, -radius, 1.0F, 0.0F, r, g, b, alpha);
        poseStack.popPose();
    }

    private static void drawLeafPetalBurst(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float progress,
            int count, float maxRadius, float maxLift, float seed,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || progress <= 0.0F || progress >= 1.0F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_LEAF_TEX));
        float spread = GenshinVfxHelper.easeOutCubic(progress);
        for (int i = 0; i < count; i++) {
            float hash = Mth.sin((i + 1.0F) * 12.9898F + seed * 78.233F) * 43758.5453F;
            float frac = hash - Mth.floor(hash);
            float ang = (float) (Math.PI * 2.0D * i / count) + (frac - 0.5F) * 0.45F;
            float dist = maxRadius * (0.35F + 0.65F * frac) * spread;
            float lift = maxLift * Mth.sin(progress * (float) Math.PI * 0.85F) * (0.55F + 0.45F * frac);
            double px = x + Math.cos(ang) * dist;
            double py = y + lift;
            double pz = z + Math.sin(ang) * dist;
            float size = 0.24F + 0.16F * frac;
            float spin = (frac * 360.0F) + progress * (frac > 0.5F ? 220.0F : -220.0F);
            GenshinVfxHelper.drawBillboardFlare(poseStack, vc, px, py, pz, size, spin, r, g, b, alpha);
        }
    }

    private static void drawRisingAuraColumn(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float rBot, float rTop, float height, float vScroll,
            int r, int g, int b, int alphaTop, int alphaBot
    ) {
        if ((alphaTop <= 4 && alphaBot <= 4) || height <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(SIGIL_ENERGY_SKIRT_TEX));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float tilesU = 3.0F;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = (float) (Math.PI * 2.0D * f0);
            float a1 = (float) (Math.PI * 2.0D * f1);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float u0 = f0 * tilesU + vScroll * 0.35F;
            float u1 = f1 * tilesU + vScroll * 0.35F;
            float v0 = vScroll;
            float v1 = vScroll + 1.0F;
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * rBot, 0.0F,   s0 * rBot, u0, v1, r, g, b, alphaBot);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * rBot, 0.0F,   s1 * rBot, u1, v1, r, g, b, alphaBot);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * rTop, height, s1 * rTop, u1, v0, r, g, b, alphaTop);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * rTop, height, s0 * rTop, u0, v0, r, g, b, alphaTop);
        }
        poseStack.popPose();
    }

    private static void drawGenshinDendroSlash(
            PoseStack poseStack, MultiBufferSource buffer,
            float progress, float yawDeg, double yOff,
            float radius, float width, float arcDeg, float tiltDeg,
            int r, int g, int b
    ) {
        if (progress <= 0.01F || progress >= 0.99F) return;
        float fade = 1.0F - progress * progress;
        int outerA = Mth.clamp((int) (225.0F * fade), 0, 255);
        int coreA  = Mth.clamp((int) (245.0F * Math.max(0.0F, 1.0F - progress * 1.15F)), 0, 255);
        VertexConsumer erosionVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, erosionVc, progress, yawDeg, yOff,
                radius, width, arcDeg, tiltDeg, 0.0F,
                4, 2, progress * 0.45F, r, g, b, outerA
        );
        VertexConsumer ribbonVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_RIBBON_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, ribbonVc, progress, yawDeg, yOff + 0.04D,
                radius * 0.96F, width * 0.48F, arcDeg * 0.92F, tiltDeg, 0.0F,
                1, 1, progress * 0.65F, 240, 255, 220, coreA
        );
    }

    private static void drawGenshinDendroShockwave(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float radius, float maxHeight, float progress,
            int r, int g, int b
    ) {
        float fade = 1.0F - progress;
        int alpha = Mth.clamp((int) (235.0F * fade), 0, 255);
        if (alpha <= 4) return;
        float h = maxHeight * (0.45F + 0.55F * (1.0F - progress * 0.65F));
        VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y, z,
                radius * 0.78F, radius, h,
                6.0F, progress * 0.60F,
                r, g, b, alpha, (int) (alpha * 0.35F)
        );
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y + 0.04D, z,
                radius * 0.62F, radius * 0.86F, h * 0.55F,
                4.0F, -progress * 0.45F,
                240, 255, 220, (int) (alpha * 0.75F), 0
        );
        VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_shockwave_ring.png")));
        int ra = Mth.clamp((int) (alpha * 0.90F), 0, 255);
        int ov = OverlayTexture.NO_OVERLAY;
        int lt = LightTexture.FULL_BRIGHT;
        Matrix4f rm = poseStack.last().pose();
        float rx = (float) x, ry = (float) (y + 0.08D), rz = (float) z;
        ringVc.vertex(rm, rx - radius, ry, rz - radius).color(r, g, b, ra).uv(0.0F, 0.0F).overlayCoords(ov).uv2(lt).normal(0.0F, 1.0F, 0.0F).endVertex();
        ringVc.vertex(rm, rx + radius, ry, rz - radius).color(r, g, b, ra).uv(1.0F, 0.0F).overlayCoords(ov).uv2(lt).normal(0.0F, 1.0F, 0.0F).endVertex();
        ringVc.vertex(rm, rx + radius, ry, rz + radius).color(r, g, b, ra).uv(1.0F, 1.0F).overlayCoords(ov).uv2(lt).normal(0.0F, 1.0F, 0.0F).endVertex();
        ringVc.vertex(rm, rx - radius, ry, rz + radius).color(r, g, b, ra).uv(0.0F, 1.0F).overlayCoords(ov).uv2(lt).normal(0.0F, 1.0F, 0.0F).endVertex();
        if (progress < 0.35F) {
            float fp = 1.0F - (progress / 0.35F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, x, y + 0.85D, z, 2.0F * fp, progress * 90.0F, 240, 255, 215, (int) (fp * 230));
        }
    }

    private static void drawDualShockwave(PoseStack poseStack, VertexConsumer vc, double x, double y, double z,
                                          float radius, float thickness, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        drawShockwaveRing(poseStack, vc, x, y, z, radius, thickness, r, g, b, alpha);
        drawShockwaveRing(poseStack, vc, x, y + 0.05D, z, radius * 0.78F, thickness * 0.55F, 235, 255, 210, (int) (alpha * 0.72F));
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
            vc.vertex(mat, c0 * rIn, 0.02F, s0 * rIn).color(r, g, b, alpha / 3).endVertex();
            vc.vertex(mat, c1 * rIn, 0.02F, s1 * rIn).color(r, g, b, alpha / 3).endVertex();
            vc.vertex(mat, c1 * radius, 0.08F, s1 * radius).color(r, g, b, alpha).endVertex();
            vc.vertex(mat, c0 * radius, 0.08F, s0 * radius).color(r, g, b, alpha).endVertex();
        }
        poseStack.popPose();
    }
}
