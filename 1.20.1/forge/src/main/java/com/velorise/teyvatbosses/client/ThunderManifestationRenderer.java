package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.DynamicBoneChain;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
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
 * Renderer for Boss #8 {@link ThunderManifestationEntity} with 17 synchronized Blockbench clips,
 * dual-layer Electro crescent slashes, procedural jagged lightning webs, nested Dormant dome,
 * Dive Bomb comet cone/sphere, Lock-On Mark, and death spiral ribbons.
 */
public class ThunderManifestationRenderer extends EntityRenderer<ThunderManifestationEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation_emissive.png");
    private static final ResourceLocation STRIKE_PILLAR_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_strike_pillar.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.thunder_manifestation_theme");

    private static final float DEFAULT_BLEND_SEC = 0.22F;

    private static final DynamicBoneChain.Config TAIL_CHAIN_CFG = new DynamicBoneChain.Config(
            new String[]{"tail_upper", "tail_lower"},
            7.8F, 0.78F, 0.55F, 0.36F, 0.0022F, 0.004F, 0.04F, 2.8F, 0.065F, 0.36F, 0.24F, 0.85F, 0.25F, 0.30F);
    private static final DynamicBoneChain.Config FIN_L_CFG = new DynamicBoneChain.Config(
            new String[]{"side_fin_l"},
            9.2F, 0.85F, 0.42F, 0.28F, 0.0018F, 0.005F, 0.03F, 3.6F, 0.055F, 0.24F, 0.22F, 0.65F, 0.45F, 0.24F);
    private static final DynamicBoneChain.Config FIN_R_CFG = new DynamicBoneChain.Config(
            new String[]{"side_fin_r"},
            9.2F, 0.85F, 0.42F, 0.28F, -0.0018F, -0.005F, 0.03F, 3.6F, 0.055F, 0.24F, 0.22F, 0.65F, 0.45F, 0.24F);
    private static final DynamicBoneChain.Config EAR_L_CFG = new DynamicBoneChain.Config(
            new String[]{"ear_l"},
            10.5F, 0.85F, 0.35F, 0.24F, 0.0014F, 0.003F, 0.02F, 4.1F, 0.040F, 0.20F, 0.16F, 0.50F, 0.30F, 0.20F);
    private static final DynamicBoneChain.Config EAR_R_CFG = new DynamicBoneChain.Config(
            new String[]{"ear_r"},
            10.5F, 0.85F, 0.35F, 0.24F, -0.0014F, -0.003F, 0.02F, 4.1F, 0.040F, 0.20F, 0.16F, 0.50F, 0.30F, 0.20F);

    private static final class BlendState {
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final SmoothPoseBlender.SpringChannel wingLagSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel wingSweepSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel headYawSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel headPitchSpring = new SmoothPoseBlender.SpringChannel();
        final DynamicBoneChain.State tailChain = new DynamicBoneChain.State(2);
        final DynamicBoneChain.State finLChain = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State finRChain = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State earLChain = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State earRChain = new DynamicBoneChain.State(1);
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(3.8F, 7.5F, 1.15F, 2);
        float frozenStateSec = 0.0F;
        boolean wasHitstop = false;
        String curClip;
        float blendStartSec;
        float blendDurationSec = DEFAULT_BLEND_SEC;
        float lastClientSec;
        float lastBodyYaw;
        boolean hasLastYaw;
        float smoothTilt;
        float clipTimeSec;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
    }

    private static float resolveBlendDuration(int fromState, int toState) {
        if (toState == ThunderManifestationEntity.STATE_BLINK
                || toState == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) {
            return 0.10F;
        }
        if (toState == ThunderManifestationEntity.STATE_HOVER_IDLE
                || toState == ThunderManifestationEntity.STATE_DORMANT) {
            return (fromState == ThunderManifestationEntity.STATE_BLINK) ? 0.16F : 0.32F;
        }
        if (toState == ThunderManifestationEntity.STATE_WAKE_UP) {
            return 0.18F;
        }
        return (fromState == ThunderManifestationEntity.STATE_HOVER_IDLE) ? 0.13F : 0.16F;
    }

    private static float resolveHeadLookWeight(int animState) {
        return switch (animState) {
            case ThunderManifestationEntity.STATE_HOVER_IDLE -> 1.0F;
            case ThunderManifestationEntity.STATE_LIGHTNING_PROBES,
                 ThunderManifestationEntity.STATE_PROBE_ACTIVATE,
                 ThunderManifestationEntity.STATE_WALLS_OF_LIGHTNING,
                 ThunderManifestationEntity.STATE_HOMING_CAGE_CAST,
                 ThunderManifestationEntity.STATE_SUNDERING_PLUMES -> 0.55F;
            case ThunderManifestationEntity.STATE_WINGSLASH_LEFT,
                 ThunderManifestationEntity.STATE_WINGSLASH_RIGHT,
                 ThunderManifestationEntity.STATE_GROUND_REPULSE,
                 ThunderManifestationEntity.STATE_LOCK_ON_ROAR -> 0.30F;
            default -> 0.0F;
        };
    }

    private static float resolveSecondaryWeight(int animState) {
        return switch (animState) {
            case ThunderManifestationEntity.STATE_HOVER_IDLE -> 1.0F;
            case ThunderManifestationEntity.STATE_DEATH_COLLAPSE,
                 ThunderManifestationEntity.STATE_DORMANT -> 0.0F;
            case ThunderManifestationEntity.STATE_SLICING_STORM,
                 ThunderManifestationEntity.STATE_DIVE_BOMB,
                 ThunderManifestationEntity.STATE_GROUND_REPULSE -> 0.35F;
            default -> 0.65F;
        };
    }

    private final Map<ThunderManifestationEntity, BlendState> blendStates = new WeakHashMap<>();
    private final ThunderManifestationModel<ThunderManifestationEntity> bodyModel;
    private final ThunderManifestationModel<ThunderManifestationEntity> emissiveModel;

    public ThunderManifestationRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION));
        this.emissiveModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 3.2F;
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
        float stateTicks = entity.getStateTicks() + partialTicks;

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - DEFAULT_BLEND_SEC;
            b.blendDurationSec = DEFAULT_BLEND_SEC;
            b.lastClientSec = clientSec;
            b.lastBodyYaw = bodyYaw;
            b.hasLastYaw = true;
            b.lastAnimState = animState;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        int prevAnimState = bst.lastAnimState;
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }
        boolean isLoopClip = (animState == ThunderManifestationEntity.STATE_HOVER_IDLE
                || animState == ThunderManifestationEntity.STATE_DORMANT);
        float stateSec = isLoopClip ? clientSec : bst.clipTimeSec;
        if (BossCameraShake.isHitstopActive()) {
            if (!bst.wasHitstop) {
                bst.frozenStateSec = stateSec;
                bst.wasHitstop = true;
            }
            stateSec = bst.frozenStateSec;
        } else {
            bst.wasHitstop = false;
        }

        double hSpd = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        double vSpd = entity.getY() - entity.yo;
        float yawDelta = bst.hasLastYaw ? Mth.wrapDegrees(bodyYaw - bst.lastBodyYaw) : 0.0F;
        bst.lastBodyYaw = bodyYaw;
        bst.hasLastYaw = true;
        float yawRate = (bdt > 1e-4F) ? Mth.clamp(yawDelta / bdt, -260.0F, 260.0F) : 0.0F;

        float desiredTilt = (animState == ThunderManifestationEntity.STATE_HOVER_IDLE)
                ? Mth.clamp((float) hSpd * 36.0F, 0.0F, 12.0F)
                : 0.0F;
        bst.smoothTilt = Mth.lerp(Math.min(1.0F, bdt * 8.0F), bst.smoothTilt, desiredTilt);

        triggerCameraShake(entity, bst);

        if (!targetClip.equals(bst.curClip)) {
            bst.poseBlender.captureSnapshot(ThunderManifestationModel.ALL_BONES, bodyModel::getBone);
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
            bst.blendDurationSec = resolveBlendDuration(prevAnimState, animState);
        }

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("thunder_manifestation", bst.curClip);
        if (clip != null) {
            BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        if (bst.poseBlender.hasSnapshot()) {
            float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / Math.max(0.04F, bst.blendDurationSec), 0.0F, 1.0F);
            bst.poseBlender.blendFromSnapshot(ThunderManifestationModel.ALL_BONES, bodyModel::getBone, rawBlend);
        }

        float secWeight = resolveSecondaryWeight(animState);
        float targetWingLag = Mth.clamp((float) (-vSpd * 1.45D) + Mth.sin(clientSec * 2.8F - 0.55F) * 0.055F, -0.34F, 0.34F) * secWeight;
        float targetWingSweep = Mth.clamp(-yawRate * 0.0014F, -0.26F, 0.26F) * secWeight;

        float wingLag = bst.wingLagSpring.update(targetWingLag, 9.5F, bdt);
        float wingSweep = bst.wingSweepSpring.update(targetWingSweep, 8.5F, bdt);

        ModelPart wlMid = bodyModel.getBone("wing_l_mid");
        ModelPart wrMid = bodyModel.getBone("wing_r_mid");
        ModelPart wlOut = bodyModel.getBone("wing_l_outer");
        ModelPart wrOut = bodyModel.getBone("wing_r_outer");
        if (wlMid != null) { wlMid.zRot += wingLag * 0.45F; wlMid.yRot += wingSweep * 0.55F; }
        if (wrMid != null) { wrMid.zRot -= wingLag * 0.45F; wrMid.yRot += wingSweep * 0.55F; }
        if (wlOut != null) { wlOut.zRot += wingLag * 0.85F; wlOut.yRot += wingSweep * 0.95F; }
        if (wrOut != null) { wrOut.zRot -= wingLag * 0.85F; wrOut.yRot += wingSweep * 0.95F; }

        // DynamicBoneChain cascaded spring inertia for tail ribbons, side fins, and ears
        boolean energized = entity.isEnraged() || (animState != ThunderManifestationEntity.STATE_HOVER_IDLE && animState != ThunderManifestationEntity.STATE_DORMANT);
        DynamicBoneChain.apply(bodyModel::getBone, TAIL_CHAIN_CFG, bst.tailChain, bdt, clientSec, bodyYaw, (float) hSpd, (float) vSpd, bst.smoothTilt, secWeight, energized);
        DynamicBoneChain.apply(bodyModel::getBone, FIN_L_CFG, bst.finLChain, bdt, clientSec, bodyYaw, (float) hSpd, (float) vSpd, bst.smoothTilt, secWeight, energized);
        DynamicBoneChain.apply(bodyModel::getBone, FIN_R_CFG, bst.finRChain, bdt, clientSec, bodyYaw, (float) hSpd, (float) vSpd, bst.smoothTilt, secWeight, energized);
        DynamicBoneChain.apply(bodyModel::getBone, EAR_L_CFG, bst.earLChain, bdt, clientSec, bodyYaw, (float) hSpd, (float) vSpd, bst.smoothTilt, secWeight, energized);
        DynamicBoneChain.apply(bodyModel::getBone, EAR_R_CFG, bst.earRChain, bdt, clientSec, bodyYaw, (float) hSpd, (float) vSpd, bst.smoothTilt, secWeight, energized);

        // Orbiting Electro shard & rune ring rotation
        ModelPart orbitRing = bodyModel.getBone("orbit_ring");
        if (orbitRing != null) {
            float orbitSpd = entity.isEnraged() ? 2.45F : 1.35F;
            orbitRing.yRot += clientSec * orbitSpd;
            orbitRing.xRot += Mth.sin(clientSec * 1.1F) * 0.14F;
            orbitRing.zRot += Mth.cos(clientSec * 0.9F) * 0.12F;
        }

        // Intermittent idle variations (v0: regal wing-flare, v1: curious head-tilt + ear-perk)
        float idleVarW = bst.idleVar.step(bdt, animState == ThunderManifestationEntity.STATE_HOVER_IDLE);
        if (idleVarW > 0.005F) {
            if (bst.idleVar.getVariant() == 0) {
                ModelPart wlRoot = bodyModel.getBone("wing_l_root");
                ModelPart wrRoot = bodyModel.getBone("wing_r_root");
                if (wlRoot != null) wlRoot.zRot -= idleVarW * 0.20F;
                if (wrRoot != null) wrRoot.zRot += idleVarW * 0.20F;
                if (wlOut != null) wlOut.yRot -= idleVarW * 0.18F;
                if (wrOut != null) wrOut.yRot += idleVarW * 0.18F;
            } else {
                ModelPart h = bodyModel.getBone("head");
                ModelPart el = bodyModel.getBone("ear_l");
                ModelPart er = bodyModel.getBone("ear_r");
                if (h != null) { h.zRot += idleVarW * 0.18F; h.xRot -= idleVarW * 0.10F; }
                if (el != null) el.xRot -= idleVarW * 0.22F;
                if (er != null) er.xRot -= idleVarW * 0.22F;
            }
        }

        float lookWeight = resolveHeadLookWeight(animState);
        float headYawDeg = Mth.wrapDegrees(Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyYaw);
        float headPitchDeg = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        float smoothHeadYaw = bst.headYawSpring.update(Mth.clamp(headYawDeg, -26.0F, 26.0F) * Mth.DEG_TO_RAD * lookWeight, 11.0F, bdt);
        float smoothHeadPitch = bst.headPitchSpring.update(Mth.clamp(headPitchDeg, -20.0F, 20.0F) * Mth.DEG_TO_RAD * lookWeight, 11.0F, bdt);
        ModelPart headPart = bodyModel.getBone("head");
        if (headPart != null) {
            headPart.yRot += smoothHeadYaw;
            headPart.xRot += smoothHeadPitch;
        }

        bst.poseBlender.recordRenderedPose(ThunderManifestationModel.ALL_BONES, bodyModel::getBone);
        emissiveModel.copyPoseFrom(bodyModel);

        // Hide boss mesh while DORMANT, during WAKE_UP pre-strike (t < 12), or during DIVE_BOMB comet sphere arc (t = 35..43)
        float wakeTicks = (animState == ThunderManifestationEntity.STATE_WAKE_UP) ? stateTicks : 999.0F;
        boolean inDiveCometArc = (animState == ThunderManifestationEntity.STATE_DIVE_BOMB)
                && (stateTicks >= 35.0F && stateTicks <= 43.0F);
        boolean showBossBody = (animState != ThunderManifestationEntity.STATE_DORMANT)
                && (wakeTicks >= 12.0F)
                && !inDiveCometArc;
        float summonScale = (animState == ThunderManifestationEntity.STATE_WAKE_UP)
                ? Mth.clamp((wakeTicks - 12.0F) / 9.0F, 0.22F, 1.0F)
                : 1.0F;

        if (showBossBody) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            if (bst.smoothTilt > 0.1F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(bst.smoothTilt));
            }
            float finalScale = summonScale * 2.0F;
            poseStack.scale(-finalScale, -finalScale, finalScale);
            poseStack.translate(0.0D, -1.501D, 0.0D);

            float deathDissolve = (animState == ThunderManifestationEntity.STATE_DEATH_COLLAPSE)
                    ? BossDeathDissolveHelper.computeProgress(bst.clipTimeSec * 20.0F, 10.0F, 39.0F)
                    : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
            if (deathDissolve > 0.0F) {
                BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0xB86BFF);
            }
            int overlay = (deathDissolve > 0.08F)
                    ? OverlayTexture.NO_OVERLAY
                    : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
            int bodyLight = LightTexture.pack(
                    Math.max(12, LightTexture.block(packedLight)),
                    Math.max(12, LightTexture.sky(packedLight))
            );
            BossDeathDissolveHelper.renderModel(
                    bodyModel, TEXTURE, RenderType.entityCutoutNoCull(TEXTURE),
                    poseStack, buffer, bodyLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F, deathDissolve
            );

            float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
            if (emScale > 0.01F) {
                float pulse = entity.isEnraged()
                        ? 0.88F + 0.12F * Mth.sin(clientSec * 9.0F)
                        : 0.80F + 0.14F * Mth.sin(clientSec * 4.0F);
                int alpha = Mth.clamp((int) (pulse * 255.0F * emScale), 0, 255);
                int rgb = entity.isEnraged() ? 0xF5B5FF : 0xEAD0FF;
                VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
                emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        ((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha / 255.0F);
            }
            poseStack.popPose();
        } else if (animState == ThunderManifestationEntity.STATE_DORMANT || animState == ThunderManifestationEntity.STATE_WAKE_UP) {
            // Double-layer nested Dormant Electro Dome + activation seal (Genshin 00:00)
            renderDormantDome(poseStack, buffer, clientSec,
                    animState == ThunderManifestationEntity.STATE_WAKE_UP ? wakeTicks / 12.0F : 0.0F);
        }

        // Summoning sky-to-ground lightning bolt (Genshin 00:01: wake_up ticks 8..23)
        if (animState == ThunderManifestationEntity.STATE_WAKE_UP && wakeTicks >= 8.0F && wakeTicks <= 23.0F) {
            float fade = 1.0F - Mth.clamp((wakeTicks - 10.0F) / 13.0F, 0.0F, 1.0F);
            int a = Mth.clamp((int) (fade * 255.0F), 0, 255);
            if (a > 8) {
                VertexConsumer pvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(STRIKE_PILLAR_TEXTURE));
                float hw = 3.4F * (0.85F + 0.35F * (1.0F - fade));
                float hh = 16.0F;
                for (int p = 0; p < 2; p++) {
                    poseStack.pushPose();
                    poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + wakeTicks * 12.0F));
                    PoseStack.Pose pose = poseStack.last();
                    Matrix4f mat = pose.pose();
                    pvc.vertex(mat, -hw, 0.0F, 0.003F).color(255, 232, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, hw, 0.0F, 0.003F).color(255, 232, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, hw, hh, 0.003F).color(255, 232, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, -hw, hh, 0.003F).color(255, 232, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    poseStack.popPose();
                }
            }
        }

        // Pass 3: Synchronized 3D Combat VFX across all attack states
        renderCombatVfx(entity, bodyYaw, stateSec, stateTicks, clientSec, poseStack, buffer);

        // Pass 4: Blazing 3D Torrential Descent strike pillars (6 rapid strikes)
        renderStrikePillars(entity, partialTicks, poseStack, buffer);

        // Pass 5: Electro-themed ground telegraphs
        renderTelegraphs(entity, partialTicks, poseStack, buffer);

        // Pass 6: Lock-On Mark behind locked player when Enraged (Genshin 00:46+)
        renderLockOnMark(entity, partialTicks, clientSec, poseStack, buffer);

        boolean isDash = (animState == ThunderManifestationEntity.STATE_SLICING_STORM
                || animState == ThunderManifestationEntity.STATE_DIVE_BOMB
                || animState == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT);
        BossAfterimageHelper.record(entity, bodyYaw, isDash && showBossBody, 2);
        BossAfterimageHelper.renderAfterimages(entity, partialTicks, summonScale * 2.0F, poseStack, buffer, TEXTURE, 0xB85BFF, 0.38F,
                (ps, vc, r, g, b, a) -> bodyModel.renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, a));

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderDormantDome(PoseStack poseStack, MultiBufferSource buffer, float clientSec, float chargeProg) {
        ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                0.0D, 0.04D, 0.0D, 5.5F, 0.25F + 0.75F * chargeProg, clientSec, 200, 92, 255, 0.92F);
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ENERGY_DOME_TEX));
        Matrix4f mat = poseStack.last().pose();

        // Outer translucent hemisphere (r=2.95F) + inner denser plasma core hemisphere (r=1.65F)
        float[] radii = {
                2.95F * (1.0F - 0.30F * chargeProg) + 0.12F * Mth.sin(clientSec * 2.8F),
                1.65F * (1.0F - 0.25F * chargeProg) + 0.08F * Mth.cos(clientSec * 4.2F)
        };
        float[] rotSpd = { 0.32F, -0.68F };
        int[] baseA = { Mth.clamp((int) (96 + 88 * chargeProg), 85, 195), Mth.clamp((int) (125 + 95 * chargeProg), 115, 225) };

        int rings = 6;
        int segs = 18;
        for (int layer = 0; layer < 2; layer++) {
            float r = radii[layer];
            int alpha = baseA[layer];
            int r0 = layer == 0 ? 155 : 205;
            int g0 = layer == 0 ? 55  : 115;
            int r1 = layer == 0 ? 215 : 248;
            int g1 = layer == 0 ? 135 : 205;
            float uScroll = clientSec * rotSpd[layer] * 0.45F;
            float vScroll = -clientSec * (layer == 0 ? 0.18F : 0.34F);
            for (int ri = 0; ri < rings; ri++) {
                float phi0 = (float) (Math.PI * 0.5D * ri / rings);
                float phi1 = (float) (Math.PI * 0.5D * (ri + 1) / rings);
                float y0 = Mth.sin(phi0) * r, rr0 = Mth.cos(phi0) * r;
                float y1 = Mth.sin(phi1) * r, rr1 = Mth.cos(phi1) * r;
                float v0 = (float) ri / rings * 1.5F + vScroll;
                float v1 = (float) (ri + 1) / rings * 1.5F + vScroll;
                for (int si = 0; si < segs; si++) {
                    float th0 = (float) (Math.PI * 2.0D * si / segs);
                    float th1 = (float) (Math.PI * 2.0D * (si + 1) / segs);
                    float u0 = (float) si / segs * 3.0F + uScroll;
                    float u1 = (float) (si + 1) / segs * 3.0F + uScroll;
                    float c0 = Mth.cos(th0), s0 = Mth.sin(th0), c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                    GenshinVfxHelper.vfxVertex(lvc, mat, c0 * rr0, y0, s0 * rr0, u0, v0, r0, g0, 255, alpha);
                    GenshinVfxHelper.vfxVertex(lvc, mat, c1 * rr0, y0, s1 * rr0, u1, v0, r0, g0, 255, alpha);
                    GenshinVfxHelper.vfxVertex(lvc, mat, c1 * rr1, y1, s1 * rr1, u1, v1, r1, g1, 255, alpha);
                    GenshinVfxHelper.vfxVertex(lvc, mat, c0 * rr1, y1, s0 * rr1, u0, v1, r1, g1, 255, alpha);
                }
            }
        }
    }

    private static void renderCombatVfx(ThunderManifestationEntity entity, float bodyYaw, float stateSec,
                                        float stateTicks, float clientSec,
                                        PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        int flickerSeed = entity.tickCount / 2;

        if (st == ThunderManifestationEntity.STATE_LIGHTNING_PROBES) {
            if (stateTicks >= 6.0F && stateTicks < 28.0F) {
                float p = (stateTicks - 6.0F) / 22.0F;
                float ringR = Mth.lerp(p, 4.6F, 1.4F);
                for (int i = 0; i < 4; i++) {
                    float ang = (float) (Math.PI * 0.5D * i + clientSec * 2.8F);
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            Mth.cos(ang) * ringR, 0.8F + p * 1.4F, Mth.sin(ang) * ringR,
                            0.0F, 3.2F, 0.0F,
                            0.12F, 0.34F, 5, flickerSeed * 9 + i, 0.50F + 0.50F * p);
                }
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.2D, 0.0D,
                        1.0F + p * 1.7F, stateTicks * 12.0F, 248, 215, 255, (int) ((0.45F + 0.55F * p) * 235));
            } else if (stateTicks >= 28.0F && stateTicks <= 38.0F) {
                float p = (stateTicks - 28.0F) / 10.0F;
                float fade = 1.0F - p;
                ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.10D, 0.0D, 1.6F + p * 5.6F, 1.40F, p, 1.0F);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.5D, 0.0D, 3.6F * (1.0F - p * 0.45F), stateTicks * 16.0F, 255, 228, 255, (int) (fade * 250));
                for (int i = 0; i < 6; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 6.0D);
                    float r = 1.4F + p * 6.8F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            0.0F, 2.4F, 0.0F, Mth.cos(ang) * r, 0.2F, Mth.sin(ang) * r,
                            0.14F, 0.42F, 6, flickerSeed * 19 + i, fade);
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && stateTicks >= 10.0F && stateTicks <= 49.5F) {
            // Spinning windup lightning arcs before the blazing 720 crescent slashes
            if (stateTicks < 31.0F) {
                float wp = (stateTicks - 10.0F) / 21.0F;
                for (int i = 0; i < 4; i++) {
                    float ang = (float) (Math.PI * 0.5D * i + clientSec * 8.5F);
                    float r = Mth.lerp(wp, 3.4F, 5.2F);
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            Mth.cos(ang) * 1.4F, 2.2F, Mth.sin(ang) * 1.4F,
                            Mth.cos(ang + 0.5F) * r, 1.5F + (i % 2) * 1.3F, Mth.sin(ang + 0.5F) * r,
                            0.11F, 0.34F, 5, flickerSeed * 15 + i, 0.45F + 0.50F * wp);
                }
            }
            // Multi-layer curved 3D Electro crescent slashes spinning through 2 rapid hits (lowered to player FOV height)
            float p1 = Mth.clamp((stateTicks - 31.0F) / 9.5F, 0.0F, 1.0F);
            float p2 = Mth.clamp((stateTicks - 39.5F) / 10.0F, 0.0F, 1.0F);
            if (p1 > 0.0F && p1 < 1.0F) {
                float yaw1 = bodyYaw + p1 * 360.0F;
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p1, yaw1, 2.15D, 7.4F, 2.35F, 250.0F, -20.0F, 6.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p1, yaw1 + 14.0F, 1.45D, 6.5F, 1.65F, 230.0F, -14.0F, 4.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p1, yaw1 + 4.0F, 2.18D, 7.95F, 0.58F, 215.0F, -20.0F, 6.0F);
                for (int i = 0; i < 3; i++) {
                    float ang = (float) Math.toRadians(yaw1 - 75.0F + i * 75.0F);
                    float ex = -Mth.sin(ang) * 7.2F;
                    float ez = Mth.cos(ang) * 7.2F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            ex * 0.25F, 2.1F, ez * 0.25F, ex, 1.25F + i * 0.35F, ez,
                            0.14F, 0.45F, 5, flickerSeed * 17 + i, 1.0F - p1);
                }
            }
            if (stateTicks >= 34.0F && stateTicks <= 39.0F) {
                float fp = (stateTicks - 34.0F) / 5.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.1D, 0.0D, 3.0F * (1.0F - fp * 0.45F), stateTicks * 18.0F, 252, 220, 255, (int) ((1.0F - fp) * 245));
            }
            if (p2 > 0.0F && p2 < 1.0F) {
                float yaw2 = bodyYaw + 180.0F + p2 * 360.0F;
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p2, yaw2, 2.45D, 7.8F, 2.50F, 260.0F, 20.0F, -6.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p2, yaw2 - 14.0F, 1.65D, 6.8F, 1.70F, 235.0F, 14.0F, -4.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p2, yaw2 - 4.0F, 2.48D, 8.35F, 0.62F, 225.0F, 20.0F, -6.0F);
                for (int i = 0; i < 3; i++) {
                    float ang = (float) Math.toRadians(yaw2 - 75.0F + i * 75.0F);
                    float ex = -Mth.sin(ang) * 7.6F;
                    float ez = Mth.cos(ang) * 7.6F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            ex * 0.25F, 2.3F, ez * 0.25F, ex, 1.40F + i * 0.35F, ez,
                            0.14F, 0.48F, 5, flickerSeed * 23 + i, 1.0F - p2);
                }
            }
            if (stateTicks >= 42.0F && stateTicks <= 47.0F) {
                float fp = (stateTicks - 42.0F) / 5.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.3D, 0.0D, 3.3F * (1.0F - fp * 0.45F), -stateTicks * 18.0F, 252, 220, 255, (int) ((1.0F - fp) * 255));
            }
        } else if ((st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT || st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT)
                && stateTicks >= 6.0F && stateTicks <= 30.0F) {
            boolean isLeft = (st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT);
            if (stateTicks < 18.0F) {
                float cp = (stateTicks - 6.0F) / 12.0F;
                float sideRad = (float) Math.toRadians(bodyYaw + (isLeft ? -90.0F : 90.0F));
                double wx = -Mth.sin(sideRad) * 3.8D;
                double wz = Mth.cos(sideRad) * 3.8D;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, wx, 2.5D, wz,
                        0.9F + cp * 1.3F, stateTicks * 14.0F, 248, 218, 255, (int) ((0.45F + 0.55F * cp) * 240));
                for (int i = 0; i < 2; i++) {
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            (float) wx * 0.45F, 2.5F, (float) wz * 0.45F,
                            (float) wx + (i == 0 ? 0.6F : -0.6F), 2.1F + i * 0.9F, (float) wz,
                            0.10F, 0.28F, 4, flickerSeed * 13 + i, 0.55F + 0.45F * cp);
                }
            }
            if (stateTicks >= 18.0F) {
                float p = Mth.clamp((stateTicks - 18.0F) / 12.0F, 0.0F, 1.0F);
                float centerYaw = bodyYaw + (isLeft ? (-60.0F + p * 120.0F) : (60.0F - p * 120.0F));
                float tilt = isLeft ? -18.0F : 18.0F;
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p, centerYaw, 2.20D, 7.8F, 2.45F, 195.0F, tilt, 8.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p, centerYaw, 1.45D, 7.0F, 1.55F, 180.0F, tilt * 0.65F, 6.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p, centerYaw + (isLeft ? 3.0F : -3.0F), 2.24D, 8.40F, 0.60F, 170.0F, tilt, 8.0F);
                for (int i = 0; i < 3; i++) {
                    float ang = (float) Math.toRadians(centerYaw - 52.0F + i * 52.0F);
                    float ex = -Mth.sin(ang) * 7.8F;
                    float ez = Mth.cos(ang) * 7.8F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            ex * 0.20F, 2.1F, ez * 0.20F, ex, 1.25F + i * 0.30F, ez,
                            0.15F, 0.44F, 5, flickerSeed * 29 + i, 1.0F - p);
                }
                if (stateTicks >= 21.0F && stateTicks <= 26.0F) {
                    float fp = (stateTicks - 21.0F) / 5.0F;
                    float fAng = (float) Math.toRadians(bodyYaw);
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc,
                            -Mth.sin(fAng) * 3.0D, 2.1D, Mth.cos(fAng) * 3.0D,
                            3.2F * (1.0F - fp * 0.45F), stateTicks * 16.0F,
                            252, 224, 255, (int) ((1.0F - fp) * 250));
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE) {
            // Inward-gathering bolts during charge (t=6..19), shockwave skirt + burst arcs at t=20..34
            if (stateTicks >= 6.0F && stateTicks < 20.0F) {
                float cp = (stateTicks - 6.0F) / 14.0F;
                float ringR = Mth.lerp(cp, 5.4F, 1.4F);
                for (int i = 0; i < 4; i++) {
                    float ang = (float) (Math.PI * 0.5D * i + clientSec * 3.2F);
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            Mth.cos(ang) * ringR, 0.5F, Mth.sin(ang) * ringR,
                            0.0F, 2.4F, 0.0F,
                            0.12F, 0.32F, 5, flickerSeed * 11 + i, 0.50F + 0.48F * cp);
                }
            } else if (stateTicks >= 20.0F && stateTicks <= 34.0F) {
                float p = Mth.clamp((stateTicks - 20.0F) / 14.0F, 0.0F, 1.0F);
                float r = 1.6F + p * 7.0F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.2D, r, 1.0F - p);
                ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.10D, 0.0D, r, 2.00F, p, 1.0F);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.4D, 0.0D, 3.8F * (1.0F - p * 0.45F), stateTicks * 15.0F, 252, 224, 255, (int) ((1.0F - p) * 245));
                for (int i = 0; i < 6; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 6.0D + clientSec * 0.6F);
                    float ex = Mth.cos(ang) * r;
                    float ez = Mth.sin(ang) * r;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            0.0F, 2.4F, 0.0F, ex, 0.4F, ez,
                            0.14F, 0.42F, 6, flickerSeed * 7 + i, 1.0F - p);
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE) {
            // Inward charge ring (t=2..11), then fast close-range radial floor repulsion bolts + shockwave skirt (t=11..25)
            if (stateTicks >= 2.0F && stateTicks < 11.0F) {
                float cp = (stateTicks - 2.0F) / 9.0F;
                float r = Mth.lerp(cp, 4.8F, 1.2F);
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.4D, r * 0.45F, 0.35F + 0.55F * cp);
            } else if (stateTicks >= 11.0F && stateTicks <= 25.0F) {
                float p = Mth.clamp((stateTicks - 11.0F) / 14.0F, 0.0F, 1.0F);
                float r = 1.2F + p * 5.6F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.4D, r, 1.0F - p);
                ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.08D, 0.0D, r, 1.35F, p, 1.0F);
                for (int i = 0; i < 8; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 8.0D);
                    float ex = Mth.cos(ang) * r;
                    float ez = Mth.sin(ang) * r;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            0.0F, 1.2F, 0.0F, ex, 0.15F, ez,
                            0.13F, 0.35F, 5, flickerSeed * 11 + i, 1.0F - p);
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR) {
            // Vertical plasma columns rising during charge (t=4..19), then sonic ring + shockwave skirt + burst (t=20..34)
            if (stateTicks >= 4.0F && stateTicks < 20.0F) {
                float p = Mth.clamp((stateTicks - 4.0F) / 16.0F, 0.0F, 1.0F);
                float ringR = 3.2F * (1.0F - 0.35F * p);
                for (int i = 0; i < 4; i++) {
                    float ang = (float) (Math.PI * 0.5D * i + clientSec * 2.4F);
                    float bx = Mth.cos(ang) * ringR;
                    float bz = Mth.sin(ang) * ringR;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            bx, 0.1F, bz, bx * 0.55F, 6.8F, bz * 0.55F,
                            0.16F, 0.32F, 7, flickerSeed * 5 + i, 0.55F + 0.45F * p);
                }
            } else if (stateTicks >= 20.0F && stateTicks <= 34.0F) {
                float p = Mth.clamp((stateTicks - 20.0F) / 14.0F, 0.0F, 1.0F);
                float r = 1.8F + p * 7.4F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.5D, r, (1.0F - p) * 0.85F);
                ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.10D, 0.0D, r, 2.20F, p, 1.0F);
                ThunderVfxHelper.drawElectroSonicRing(poseStack, buffer, 0.0D, 2.5D, 0.0D, 1.5F + p * 8.0F, 0.85F + (1.0F - p) * 0.65F, 1.0F - p);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.5D, 0.0D, 4.2F * (1.0F - p * 0.50F), stateTicks * 14.0F, 255, 225, 255, (int) ((1.0F - p) * 250));
            }
        } else if (st == ThunderManifestationEntity.STATE_SUNDERING_PLUMES && stateTicks >= 4.0F && stateTicks <= 24.0F) {
            // 6 ringed Electro vortex portals in a curved wing-arc tethered to boss wings
            Vec3 forward = Vec3.directionFromRotation(0.0F, bodyYaw);
            Vec3 right = Vec3.directionFromRotation(0.0F, bodyYaw + 90.0F);
            // Pass 1: orbs, sonic rings, and shoulder tether bolts
            for (int i = 0; i < 6; i++) {
                float fireTick = 14.0F + i * 2.0F;
                if (stateTicks > fireTick + 1.0F) continue;
                float appear = Mth.clamp((stateTicks - 4.0F) / 6.0F, 0.0F, 1.0F);
                double arcT = (i - 2.5D) / 2.5D;
                double lx = right.x * (arcT * 3.1D) + forward.x * (1.6D - Math.abs(arcT) * 0.55D);
                double ly = 2.6D + (1.0D - arcT * arcT) * 1.15D;
                double lz = right.z * (arcT * 3.1D) + forward.z * (1.6D - Math.abs(arcT) * 0.55D);
                poseStack.pushPose();
                poseStack.translate(lx, ly, lz);
                float orbR = (0.38F + 0.07F * Mth.sin(clientSec * 12.0F + i)) * appear;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 0.0D, orbR, 0.90F * appear);
                ThunderVfxHelper.drawElectroSonicRing(poseStack, buffer, 0.0D, 0.0D, 0.0D, orbR * 1.55F, 0.16F, 0.85F * appear);
                poseStack.popPose();
                float shoulderX = (float) (right.x * (arcT < 0 ? -1.4D : 1.4D));
                float shoulderZ = (float) (right.z * (arcT < 0 ? -1.4D : 1.4D));
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        shoulderX, 2.7F, shoulderZ, (float) lx, (float) ly, (float) lz,
                        0.06F, 0.18F, 4, flickerSeed * 7 + i, 0.72F * appear);
            }
            // Pass 2: batched portal star flares (separate from ThunderVfxHelper buffer switches)
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            for (int i = 0; i < 6; i++) {
                float fireTick = 14.0F + i * 2.0F;
                if (stateTicks > fireTick + 1.0F) continue;
                float appear = Mth.clamp((stateTicks - 4.0F) / 6.0F, 0.0F, 1.0F);
                double arcT = (i - 2.5D) / 2.5D;
                double lx = right.x * (arcT * 3.1D) + forward.x * (1.6D - Math.abs(arcT) * 0.55D);
                double ly = 2.6D + (1.0D - arcT * arcT) * 1.15D;
                double lz = right.z * (arcT * 3.1D) + forward.z * (1.6D - Math.abs(arcT) * 0.55D);
                float orbR = (0.38F + 0.07F * Mth.sin(clientSec * 12.0F + i)) * appear;
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, lx, ly, lz, orbR * 2.1F, clientSec * 180.0F + i * 45.0F, 252, 224, 255, (int) (appear * 235));
            }
        } else if (st == ThunderManifestationEntity.STATE_WALLS_OF_LIGHTNING && stateTicks >= 8.0F && stateTicks <= 36.0F) {
            // Crackling wingtip arcs & plasma flares channeling the twin clamping walls
            float p = (stateTicks - 8.0F) / 28.0F;
            float fade = Mth.sin(p * (float) Math.PI);
            Vec3 right = Vec3.directionFromRotation(0.0F, bodyYaw + 90.0F);
            // Pass 1: batched wingtip starburst flares
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            for (int side : new int[]{-1, 1}) {
                double wx = right.x * (side * 3.8D);
                double wz = right.z * (side * 3.8D);
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, wx, 2.8D, wz,
                        1.75F * (0.65F + 0.35F * fade), stateTicks * 14.0F * side,
                        248, 215, 255, (int) (fade * 235));
            }
            // Pass 2: wingtip lightning arcs
            for (int side : new int[]{-1, 1}) {
                double wx = right.x * (side * 3.8D);
                double wz = right.z * (side * 3.8D);
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        (float) wx, 2.8F, (float) wz,
                        (float) (wx + right.x * side * 3.8D), 1.4F + Mth.sin(clientSec * 8.0F + side) * 1.1F, (float) (wz + right.z * side * 3.8D),
                        0.13F, 0.42F, 6, flickerSeed * 11 + (side < 0 ? 0 : 7), fade);
            }
        } else if (st == ThunderManifestationEntity.STATE_HOMING_CAGE_CAST && stateTicks >= 8.0F && stateTicks <= 28.0F) {
            // Casting starburst flare at chest + 3 downward crackling arcs signaling cage lock
            float p = (stateTicks - 8.0F) / 20.0F;
            float fade = Mth.sin(p * (float) Math.PI);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.4D, 0.0D,
                    2.6F * (0.55F + 0.45F * fade), stateTicks * 15.0F, 252, 224, 255, (int) (fade * 245));
            for (int i = 0; i < 3; i++) {
                float ang = (float) (Math.PI * 2.0D * i / 3.0D + clientSec * 2.2F);
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        0.0F, 2.4F, 0.0F, Mth.cos(ang) * 2.6F, 0.15F, Mth.sin(ang) * 2.6F,
                        0.11F, 0.34F, 5, flickerSeed * 9 + i, fade);
            }
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB) {
            if ((stateTicks >= 14.0F && stateTicks <= 18.0F) || (stateTicks >= 54.0F && stateTicks <= 58.0F)) {
                float lp = ((stateTicks >= 54.0F) ? (stateTicks - 54.0F) : (stateTicks - 14.0F)) / 4.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.4D, 0.0D, 3.6F * (1.0F - lp * 0.45F), stateTicks * 20.0F, 255, 232, 255, (int) ((1.0F - lp) * 255));
            }
            if ((stateTicks >= 15.0F && stateTicks <= 34.0F) || (stateTicks >= 55.0F && stateTicks <= 74.0F)) {
                // Blazing conical plasma aura + 2 trailing crackling lightning bolts during dive passes
                ThunderVfxHelper.drawDiveBombCone(poseStack, buffer, bodyYaw, clientSec, 0.95F);
                Vec3 back = Vec3.directionFromRotation(0.0F, bodyYaw).scale(-1.0D);
                Vec3 right = Vec3.directionFromRotation(0.0F, bodyYaw + 90.0F);
                for (int side : new int[]{-1, 1}) {
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            (float) (right.x * side * 1.4D), 2.5F, (float) (right.z * side * 1.4D),
                            (float) (back.x * 5.6D + right.x * side * 2.2D), 2.8F, (float) (back.z * 5.6D + right.z * side * 2.2D),
                            0.14F, 0.44F, 6, flickerSeed * 17 + (side < 0 ? 1 : 9), 0.92F);
                }
            } else if (stateTicks >= 35.0F && stateTicks <= 43.0F) {
                // Glowing violet-white comet sphere while boss mesh is hidden on the ascent arc
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.8D, 1.45F, 0.92F);
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.8D, 0.78F, 1.0F);
            }
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && stateSec >= 0.40F && stateSec <= 3.55F) {
            // 8-branch crackling procedural lightning web radiating around the ascending boss
            float pulse = 0.65F + 0.35F * Math.abs(Mth.sin((stateSec - 0.40F) * (float) Math.PI / 0.50F));
            for (int i = 0; i < 8; i++) {
                float ang = (float) (Math.PI * 2.0D * i / 8.0D + clientSec * 1.3F);
                float len = 2.8F + 1.2F * Mth.sin(clientSec * 7.0F + i * 1.4F);
                float yEnd = 3.2F + Mth.cos(clientSec * 5.0F + i) * 1.6F;
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        0.0F, 3.6F, 0.0F,
                        Mth.cos(ang) * len, yEnd, Mth.sin(ang) * len,
                        0.12F, 0.36F, 6, flickerSeed * 13 + i, pulse);
            }
        } else if (st == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) {
            // Expanding luminous lavender spiral ribbons + flash burst at collapse
            float prog = Mth.clamp(stateTicks / 40.0F, 0.0F, 1.0F);
            ThunderVfxHelper.drawDeathRibbons(poseStack, buffer, prog, clientSec);
            if (stateTicks >= 18.0F && stateTicks <= 30.0F) {
                float fp = (stateTicks - 18.0F) / 12.0F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.2D, 1.5F + fp * 7.5F, 1.0F - fp);
            }
        }
    }

    private static void renderStrikePillars(ThunderManifestationEntity entity, float partialTicks,
                                            PoseStack poseStack, MultiBufferSource buffer) {
        if (entity.getAnimState() != ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT) return;
        float ticks = entity.getStateTicks() + partialTicks;
        if (ticks < 18.0F || ticks > 75.0F) return;
        float local = (ticks - 18.0F) % 10.0F;
        if (local > 7.0F) return;
        float fade = 1.0F - Mth.clamp(local / 7.0F, 0.0F, 1.0F);
        int alpha = Mth.clamp((int) (fade * 255.0F), 0, 255);
        if (alpha <= 8) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        poseStack.pushPose();
        poseStack.translate(tele.x - ex, tele.y - ey, tele.z - ez);
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(STRIKE_PILLAR_TEXTURE));
        float halfW = 2.6F * (0.85F + 0.35F * (1.0F - fade));
        float h = 14.0F;
        for (int p = 0; p < 2; p++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + ticks * 6.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, halfW, h, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, -halfW, h, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            poseStack.popPose();
        }
        float blastProg = 1.0F - fade;
        int boltSeed = entity.tickCount;
        ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer, 0.0F, 0.1F, 0.0F, 0.25F, h, -0.2F, 0.16F, 0.44F, 8, boltSeed * 5, fade);
        ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer, 0.0F, 0.1F, 0.0F, -0.25F, h, 0.2F, 0.12F, 0.36F, 7, boltSeed * 11 + 3, fade * 0.9F);
        ThunderVfxHelper.drawElectroShockwaveSkirt(poseStack, buffer, 0.0D, 0.06D, 0.0D, 1.0F + blastProg * 3.0F, 1.60F, blastProg, 1.0F);
        VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
        GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 0.75D, 0.0D, 3.0F * (1.0F - blastProg * 0.45F), ticks * 12.0F, 255, 232, 255, alpha);
        poseStack.popPose();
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
        double oy = tele.y - ey + 0.04D;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();

        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && ticks <= 20.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 9.0F, Mth.clamp(ticks / 20.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE && ticks <= 22.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 8.5F, Mth.clamp(ticks / 22.0F, 0.0F, 1.0F), 0.95F);
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE && ticks <= 12.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 6.5F, Mth.clamp(ticks / 12.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && ticks <= 35.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 7.5F, Mth.clamp(ticks / 35.0F, 0.0F, 1.0F), 0.95F);
        } else if ((st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT || st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT) && ticks <= 22.0F) {
            ThunderVfxHelper.drawElectroTelegraphCone(poseStack, buffer, ox, oy, oz, lockedYaw, 8.0F, 80.0F, Mth.clamp(ticks / 22.0F, 0.0F, 1.0F));
        } else if (st == ThunderManifestationEntity.STATE_HOMING_CAGE_CAST && ticks <= 24.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 2.8F, Mth.clamp(ticks / 24.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB
                && (ticks <= 15.0F || (ticks >= 44.0F && ticks <= 55.0F))) {
            float prog = (ticks <= 15.0F)
                    ? Mth.clamp(ticks / 14.0F, 0.0F, 1.0F)
                    : Mth.clamp((ticks - 44.0F) / 10.0F, 0.0F, 1.0F);
            ThunderVfxHelper.drawElectroTelegraphLane(poseStack, buffer, ox, oy, oz, lockedYaw, 3.2F, 20.0F, prog);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && ticks >= 10.0F && ticks <= 69.0F) {
            float local = (ticks - 10.0F) % 10.0F;
            if (local <= 8.2F) {
                ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 3.6F, Mth.clamp(local / 8.0F, 0.0F, 1.0F), 1.0F);
            }
        }
    }

    private static void renderLockOnMark(ThunderManifestationEntity entity, float partialTicks, float clientSec,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        if (!entity.isEnraged() || entity.getAnimState() == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) return;
        int targetId = entity.getLockedTargetId();
        if (targetId < 0) return;
        Entity locked = entity.level().getEntity(targetId);
        if (locked == null || !locked.isAlive()) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        double tx = Mth.lerp(partialTicks, locked.xo, locked.getX());
        double ty = Mth.lerp(partialTicks, locked.yo, locked.getY());
        double tz = Mth.lerp(partialTicks, locked.zo, locked.getZ());
        float tYaw = Mth.rotLerp(partialTicks, locked.yRotO, locked.getYRot());

        ThunderVfxHelper.drawLockOnMark(poseStack, buffer, tx - ex, ty - ey + locked.getBbHeight() * 0.55D, tz - ez, tYaw, clientSec);
    }

    private static void triggerCameraShake(ThunderManifestationEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        Vec3 tele = entity.getSyncedTelegraphPos();
        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && t == 20) {
            BossCameraShake.triggerHitstop(pos, 3, 0.72F, 34.0D);
            BossWorldVfxManager.spawnElectroStrike(pos, 0.92F);
            BossWorldVfxManager.spawnRoarWave(pos, 0xB85BFF, 0xF5D8FF, 1.18F);
            BossAtmosphereManager.pulse(pos, 0x9E42FF, 0.40F, 80, 48.0D);
        } else if (st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT && t == 20) {
            BossCameraShake.triggerHitstop(pos, 2, 0.45F, 24.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 2.20D, entity.yBodyRot, 115.0F, -18.0F, 0xB85BFF, 0xF8E0FF, 7.4F);
        } else if (st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT && t == 20) {
            BossCameraShake.triggerHitstop(pos, 2, 0.45F, 24.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 2.20D, entity.yBodyRot, -115.0F, 18.0F, 0xB85BFF, 0xF8E0FF, 7.4F);
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE && t == 22) {
            BossCameraShake.triggerHitstop(pos, 2, 0.50F, 28.0D);
            BossWorldVfxManager.spawnElectroStrike(pos, 0.90F);
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE && t == 12) {
            BossCameraShake.triggerHitstop(pos, 2, 0.50F, 26.0D);
            BossWorldVfxManager.spawnElectroStrike(pos, 0.90F);
            BossWorldVfxManager.spawnRoarWave(pos, 0xB85BFF, 0xF5D8FF, 1.00F);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && t == 18) {
            BossCameraShake.triggerHitstop(pos, 2, 0.50F, 30.0D);
            BossWorldVfxManager.spawnFlash(pos.add(0.0D, 2.5D, 0.0D), 0xF8E0FF, 4.8F, 8.8F, 6);
            BossWorldVfxManager.spawnElementMotes(pos.add(0.0D, 2.0D, 0.0D), com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_ELECTRO, 14, 1.2F, 0.28F);
            BossAtmosphereManager.pulse(pos, 0x8C38FF, 0.38F, 76, 48.0D);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && t == 68) {
            BossCameraShake.triggerHitstop(tele, 2, 0.62F, 34.0D);
            BossWorldVfxManager.spawnElectroStrike(tele, 1.30F);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && t > 18 && t < 68 && (t - 18) % 10 == 0) {
            BossCameraShake.triggerAt(pos, 0.46F, 28.0D);
            BossWorldVfxManager.spawnElectroStrike(pos, 0.72F);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB && t == 15) {
            BossCameraShake.triggerHitstop(pos, 2, 0.48F, 26.0D);
            BossWorldVfxManager.spawnFlash(pos.add(0.0D, 2.2D, 0.0D), 0xF5D8FF, 4.0F, 7.2F, 5);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB && t == 55) {
            BossCameraShake.triggerHitstop(tele, 2, 0.66F, 34.0D);
            BossWorldVfxManager.spawnElectroStrike(tele, 1.35F);
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && t == 35) {
            BossCameraShake.triggerHitstop(pos, 2, 0.46F, 26.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 2.15D, entity.yBodyRot, 150.0F, -20.0F, 0xB85BFF, 0xF8E0FF, 7.4F);
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && t == 43) {
            BossCameraShake.triggerHitstop(pos, 2, 0.50F, 28.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 2.45D, entity.yBodyRot + 180.0F, 150.0F, 20.0F, 0xB85BFF, 0xF8E0FF, 7.8F);
        } else if (st == ThunderManifestationEntity.STATE_DEATH_COLLAPSE && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.85F, 36.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
    }
}
