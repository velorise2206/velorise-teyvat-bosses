package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.DynamicBoneChain;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for {@link GoldflameQucusaurMountEntity} sharing the unified {@link GoldflameQucusaurModel}
 * at {@code 0.62x} scale with:
 * <ul>
 *   <li>Smooth 0.24s smoothstep crossfade blending between all locomotion and action clips (zero frame snaps).</li>
 *   <li>Additive {@code mount_bank_left} / {@code mount_bank_right} aerodynamic banking flex.</li>
 *   <li>Additive {@code mount_fireball_spit} neck/jaw overlay so wings keep flapping while firing.</li>
 *   <li>Live rider crosshair neck/head tracking and smooth flight pitch &amp; bank roll.</li>
 * </ul>
 */
public class GoldflameQucusaurMountRenderer extends EntityRenderer<GoldflameQucusaurMountEntity> {
    private static final float MOUNT_SCALE = 1.53F; // Matches GoldflameQucusaurRenderer boss scale (1.53F)
    private static final float BLEND_DURATION_SEC = 0.26F;
    private static final float FLIGHT_BLEND_DURATION_SEC = 0.40F;
    private static final float BREATH_BLEND_DURATION_SEC = 0.45F;

    private static final DynamicBoneChain.Config TAIL_CHAIN = new DynamicBoneChain.Config(
            new String[]{"tail_1", "tail_2", "tail_3", "tail_4", "tail_5"},
            7.5F, 0.80F,
            -0.06F, -0.14F,
            0.045F, 0.14F,
            0.18F,
            3.0F, 0.010F,
            0.24F, 0.22F,
            0.65F, 0.35F,
            0.20F
    );

    private static final DynamicBoneChain.Config CREST_CHAIN = new DynamicBoneChain.Config(
            new String[]{"crest_mid", "crest_tip"},
            11.0F, 0.82F,
            -0.03F, -0.05F,
            0.025F, 0.06F,
            0.06F,
            3.6F, 0.006F,
            0.11F, 0.09F,
            0.45F, 0.35F,
            0.10F
    );

    private static final class BlendState {
        String curClip;
        String groundLocoClip = "idle_ground";
        float blendStartSec;
        float blendDurationSec = BLEND_DURATION_SEC;
        float lastClientSec;
        float lastAnimSec;
        float walkAnimSec;
        float breathAimBlend;
        int lastAction = GoldflameQucusaurMountEntity.ACTION_NONE;
        int lastActionTicks = 0;
        float actionTimeSec = 0.0F;
        float lastActionSec = 0.0F;
        float lastRawBlend = 1.0F;
        int lastEvalTick = -1;
        float lastEvalPartial = -1.0F;
        float lastBodyYaw = 0.0F;
        float lastSmoothBank = 0.0F;
        float lastSmoothPitch = 0.0F;
        float airLocoHoldSec = 0.0F;
        boolean aimInitialized = false;
        float smoothAimYawRad = 0.0F;
        float smoothAimPitchRad = 0.0F;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final SmoothPoseBlender.SpeedHysteresis groundSpeed = new SmoothPoseBlender.SpeedHysteresis();
        final DynamicBoneChain.State tailState = new DynamicBoneChain.State(TAIL_CHAIN.bones.length);
        final DynamicBoneChain.State crestState = new DynamicBoneChain.State(CREST_CHAIN.bones.length);
    }

    private final Map<GoldflameQucusaurMountEntity, BlendState> blendStates = new WeakHashMap<>();
    private final GoldflameQucusaurModel<GoldflameQucusaurMountEntity> bodyModel;
    private final GoldflameQucusaurModel<GoldflameQucusaurMountEntity> emissiveModel;
    private GoldflameQucusaurMountEntity lastPosedEntity = null;

    public GoldflameQucusaurMountRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION));
        this.emissiveModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 4.08F;
    }

    @Override
    public ResourceLocation getTextureLocation(GoldflameQucusaurMountEntity entity) {
        return GoldflameQucusaurRenderer.TEXTURE;
    }

    /**
     * Evaluates the animated dragon pose and live FK saddle seat coordinates at most once per
     * {@code (tickCount, partialTicks)} so {@code CameraMixin} and {@code LivingEntityRendererMixin}
     * always read exact same-frame bone transforms regardless of entity render order.
     */
    public void ensurePoseEvaluated(GoldflameQucusaurMountEntity entity, float partialTicks) {
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int act = entity.getActionState();
        int serverActTicks = entity.getActionTicks();
        boolean usesActionClock = (act == GoldflameQucusaurMountEntity.ACTION_TAKEOFF
                || act == GoldflameQucusaurMountEntity.ACTION_DIVE
                || act == GoldflameQucusaurMountEntity.ACTION_DASH
                || act == GoldflameQucusaurMountEntity.ACTION_COMBO
                || act == GoldflameQucusaurMountEntity.ACTION_BREATH);

        String targetClipName = entity.getActiveAnimationClip();
        BlendState st = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClipName;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastAction = act;
            b.lastActionTicks = serverActTicks;
            return b;
        });

        boolean sameFrame = (st.lastEvalTick == entity.tickCount && Math.abs(st.lastEvalPartial - partialTicks) < 1.0E-5F);
        if (sameFrame && this.lastPosedEntity == entity) {
            return;
        }

        float dt;
        float actionSec;
        float curAnimSec;
        float rawBlend;
        float hSpeed = (float) Math.max(Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo), entity.getDeltaMovement().horizontalDistance());
        float vSpeed = (float) (entity.getY() - entity.yo);
        if (!sameFrame) {
            st.lastEvalTick = entity.tickCount;
            st.lastEvalPartial = partialTicks;

            dt = Math.max(0.0F, Math.min(0.15F, clientSec - st.lastClientSec));
            st.lastClientSec = clientSec;

            // Smooth monotonic client action clock reset whenever a new skill begins
            if (act != st.lastAction || serverActTicks < st.lastActionTicks) {
                st.lastAction = act;
                st.actionTimeSec = 0.0F;
            } else {
                st.actionTimeSec += dt;
            }
            st.lastActionTicks = serverActTicks;
            actionSec = st.actionTimeSec;

            // Apply ground idle <-> walk speed hysteresis to avoid clip flickering
            String resolvedClip = targetClipName;
            if ("idle_ground".equals(targetClipName) || "walk".equals(targetClipName)) {
                boolean moving = st.groundSpeed.update(hSpeed, dt, 0.028F, 0.012F, 8.5F);
                st.groundLocoClip = moving ? "walk" : "idle_ground";
                resolvedClip = st.groundLocoClip;
            } else {
                st.groundSpeed.update(hSpeed, dt, 0.028F, 0.012F, 8.5F);
            }

            // Debounce fly_hover <-> fly_glide transitions while coasting/decelerating
            boolean isAirLocoTarget = "fly_glide".equals(resolvedClip) || "fly_hover".equals(resolvedClip) || "low_altitude_hover".equals(resolvedClip);
            boolean isAirLocoCur = "fly_glide".equals(st.curClip) || "fly_hover".equals(st.curClip) || "low_altitude_hover".equals(st.curClip);
            if (isAirLocoTarget && isAirLocoCur) {
                st.airLocoHoldSec += dt;
                if (!resolvedClip.equals(st.curClip) && st.airLocoHoldSec < 0.32F) {
                    resolvedClip = st.curClip;
                }
            } else {
                st.airLocoHoldSec = 1.0F;
            }

            curAnimSec = usesActionClock ? actionSec : clientSec;
            if ("walk".equals(resolvedClip)) {
                float walkRate = Mth.clamp(st.groundSpeed.smoothSpeed * 5.2F, 0.55F, 1.18F);
                st.walkAnimSec += dt * walkRate;
                curAnimSec = st.walkAnimSec;
            }
            if (!resolvedClip.equals(st.curClip)) {
                st.airLocoHoldSec = 0.0F;
                boolean breathTransition = "breath_sweep".equals(resolvedClip) || "breath_sweep".equals(st.curClip)
                        || "mount_breath_air".equals(resolvedClip) || "mount_breath_air".equals(st.curClip);
                boolean flightLocoTransition = isAirLocoTarget || isAirLocoCur
                        || "mount_boost".equals(resolvedClip) || "mount_boost".equals(st.curClip);
                st.poseBlender.captureSnapshot(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone);
                st.curClip = resolvedClip;
                st.blendStartSec = clientSec;
                st.blendDurationSec = breathTransition ? BREATH_BLEND_DURATION_SEC
                        : (flightLocoTransition ? FLIGHT_BLEND_DURATION_SEC : BLEND_DURATION_SEC);
            }
            st.lastAnimSec = curAnimSec;
            st.lastActionSec = actionSec;

            rawBlend = Mth.clamp((clientSec - st.blendStartSec) / Math.max(0.05F, st.blendDurationSec), 0.0F, 1.0F);
            st.lastRawBlend = rawBlend;
        } else {
            // Re-posing shared bodyModel/emissiveModel for this entity after another dragon rendered
            dt = 0.0F;
            actionSec = st.lastActionSec;
            curAnimSec = st.lastAnimSec;
            rawBlend = st.lastRawBlend;
        }

        bodyModel.resetPose(true);
        BedrockAnimationLoader.Clip curClip = BedrockAnimationLoader.getClip("goldflame_qucusaur", st.curClip);
        if (curClip != null) {
            BedrockAnimationLoader.applyWeighted(bodyModel::getBone, curClip, curAnimSec, 1.0F, false);
        }
        if (st.poseBlender.hasSnapshot()) {
            st.poseBlender.blendFromSnapshot(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone, rawBlend);
        }
        // Record pure clip-blended pose BEFORE procedural overlays/aim/springs so transitions never double-count them
        st.poseBlender.recordRenderedPose(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone);

        float smoothBank = Mth.lerp(partialTicks, entity.getPrevBankRoll(), entity.getBankRoll());
        float smoothPitch = Mth.lerp(partialTicks, entity.getPrevFlightPitch(), entity.getFlightPitch());

        // Organic aerodynamic wind-flutter ripple on wing feathers while gliding
        if (entity.isFlying() && "fly_glide".equals(st.curClip)) {
            var wlf = bodyModel.getBone("wing_l_forearm");
            var wln = bodyModel.getBone("wing_l_fan");
            var wrf = bodyModel.getBone("wing_r_forearm");
            var wrn = bodyModel.getBone("wing_r_fan");
            float flutterL = (Mth.sin(clientSec * 10.5F) * 3.8F + Mth.sin(clientSec * 17.3F + 0.6F) * 1.6F) * Mth.DEG_TO_RAD;
            float flutterR = (Mth.sin(clientSec * 10.5F + 0.45F) * 3.8F + Mth.sin(clientSec * 17.3F + 1.4F) * 1.6F) * Mth.DEG_TO_RAD;
            float midL = Mth.sin(clientSec * 10.5F - 0.55F) * 1.6F * Mth.DEG_TO_RAD;
            float midR = Mth.sin(clientSec * 10.5F - 0.10F) * 1.6F * Mth.DEG_TO_RAD;
            float tipPitchL = Mth.cos(clientSec * 13.0F) * 2.2F * Mth.DEG_TO_RAD;
            float tipPitchR = Mth.cos(clientSec * 13.0F + 0.7F) * 2.2F * Mth.DEG_TO_RAD;
            if (wlf != null) wlf.zRot += midL;
            if (wrf != null) wrf.zRot -= midR;
            if (wln != null) { wln.zRot += flutterL; wln.xRot += tipPitchL; }
            if (wrn != null) { wrn.zRot -= flutterR; wrn.xRot += tipPitchR; }
        }

        // Additive aerodynamic wing/tail bank flex (mount_bank_left / mount_bank_right)
        if (entity.isFlying() && Math.abs(smoothBank) > 0.5F) {
            float bankWeight = Mth.clamp(Math.abs(smoothBank) / 24.0F, 0.0F, 1.0F) * 0.85F;
            String bankClipName = smoothBank > 0.0F ? "mount_bank_left" : "mount_bank_right";
            BedrockAnimationLoader.Clip bankClip = BedrockAnimationLoader.getClip("goldflame_qucusaur", bankClipName);
            if (bankClip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, bankClip, 0.35F, bankWeight, false);
            }
        }

        // Additive fireball spit overlay on neck/head/jaw so wings keep flapping seamlessly
        if (act == GoldflameQucusaurMountEntity.ACTION_SPIT) {
            BedrockAnimationLoader.Clip spitClip = BedrockAnimationLoader.getClip("goldflame_qucusaur", "mount_fireball_spit");
            if (spitClip != null) {
                float spitFade = actionSec < 0.10F ? (actionSec / 0.10F)
                        : (actionSec > 0.45F ? Mth.clamp((0.60F - actionSec) / 0.15F, 0.0F, 1.0F) : 1.0F);
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, spitClip, actionSec, spitFade, false);
            }
        }

        // Dynamically aim dragon neck & head along rider's live crosshair yaw/pitch.
        // During flame breath, compensate accumulated body animation pitch/yaw + flight pitch
        // so the beak aligns 1:1 with the volumetric flame torrent instead of drooping downward.
        LivingEntity ctrlRider = entity.getControllingPassenger();
        if (ctrlRider != null) {
            boolean breathing = entity.isBreathing();
            float riderYaw = Mth.rotLerp(partialTicks, ctrlRider.yRotO, ctrlRider.getYRot());
            float pitchLimit = breathing ? 55.0F : 45.0F;
            float yawLimit = breathing ? 55.0F : 48.0F;
            float riderPitch = Mth.clamp(Mth.lerp(partialTicks, ctrlRider.xRotO, ctrlRider.getXRot()), -pitchLimit, pitchLimit);
            float relYaw = Mth.clamp(Mth.wrapDegrees(riderYaw - bodyYaw), -yawLimit, yawLimit);
            float targetPitchRad = riderPitch * Mth.DEG_TO_RAD;
            float targetYawRad = relYaw * Mth.DEG_TO_RAD;
            if (!st.aimInitialized) {
                st.smoothAimYawRad = targetYawRad;
                st.smoothAimPitchRad = targetPitchRad;
                st.aimInitialized = true;
            } else if (dt > 1.0E-5F) {
                float aimRate = breathing ? 18.0F : 12.0F;
                float aimAlpha = 1.0F - (float) Math.exp(-dt * aimRate);
                st.smoothAimYawRad = Mth.lerp(aimAlpha, st.smoothAimYawRad, targetYawRad);
                st.smoothAimPitchRad = Mth.lerp(aimAlpha, st.smoothAimPitchRad, targetPitchRad);
            }
            float pitchRad = st.smoothAimPitchRad;
            float yawRad = st.smoothAimYawRad;
            float targetBreathAim = breathing ? 1.0F : 0.0F;
            float aimStep = Math.min(1.0F, dt / 0.16F);
            st.breathAimBlend = Mth.lerp(aimStep, st.breathAimBlend, targetBreathAim);
            float smoothBreath = st.breathAimBlend * st.breathAimBlend * (3.0F - 2.0F * st.breathAimBlend);

            float bodyPitchRad = entity.isFlying() ? (smoothPitch * Mth.DEG_TO_RAD) : 0.0F;
            float bodyYawRad = 0.0F;
            for (String bodyBone : new String[]{"root", "pelvis", "torso", "chest"}) {
                var bp = bodyModel.getBone(bodyBone);
                if (bp != null) {
                    bodyPitchRad += bp.xRot;
                    bodyYawRad += bp.yRot;
                }
            }
            float compensatedPitchRad = Mth.clamp(pitchRad - bodyPitchRad, -82.0F * Mth.DEG_TO_RAD, 82.0F * Mth.DEG_TO_RAD);
            float compensatedYawRad   = Mth.clamp(yawRad - bodyYawRad, -65.0F * Mth.DEG_TO_RAD, 65.0F * Mth.DEG_TO_RAD);

            String[] neckChain = {"neck_1", "neck_2", "neck_3", "neck_4", "head"};
            float[] pitchWeights = {0.16F, 0.20F, 0.22F, 0.20F, 0.22F};
            float[] yawWeights   = {0.15F, 0.18F, 0.20F, 0.22F, 0.25F};
            for (int i = 0; i < neckChain.length; i++) {
                var bone = bodyModel.getBone(neckChain[i]);
                var init = bodyModel.getInitialPose(neckChain[i]);
                if (bone != null && init != null) {
                    float addPitch = bone.xRot + pitchRad * pitchWeights[i];
                    float addYaw   = bone.yRot + yawRad * yawWeights[i];
                    float aimPitch = init.xRot + compensatedPitchRad * pitchWeights[i];
                    float aimYaw   = init.yRot + compensatedYawRad * yawWeights[i];
                    bone.xRot = Mth.lerp(smoothBreath, addPitch, aimPitch);
                    bone.yRot = Mth.lerp(smoothBreath, addYaw, aimYaw);
                    bone.zRot = Mth.lerp(smoothBreath, bone.zRot, init.zRot);
                }
            }
            if (smoothBreath > 0.01F) {
                var jaw = bodyModel.getBone("jaw");
                var jawInit = bodyModel.getInitialPose("jaw");
                if (jaw != null && jawInit != null) {
                    jaw.xRot = Mth.lerp(smoothBreath, jaw.xRot, jawInit.xRot + 44.0F * Mth.DEG_TO_RAD);
                }
            }
        } else if (dt > 1.0E-5F) {
            float decayAlpha = 1.0F - (float) Math.exp(-dt * 10.0F);
            st.smoothAimYawRad = Mth.lerp(decayAlpha, st.smoothAimYawRad, 0.0F);
            st.smoothAimPitchRad = Mth.lerp(decayAlpha, st.smoothAimPitchRad, 0.0F);
            st.breathAimBlend = Mth.lerp(Math.min(1.0F, dt / 0.16F), st.breathAimBlend, 0.0F);
        }
        // Reusable critically-damped secondary physics on tail & crest chains
        float physWeight = (act == GoldflameQucusaurMountEntity.ACTION_DIVE || act == GoldflameQucusaurMountEntity.ACTION_DASH) ? 0.55F : 1.0F;
        float crestVSpeed = entity.isFlying() ? vSpeed : 0.0F;
        float tailVSpeed = entity.isFlying() ? vSpeed : Mth.clamp(vSpeed, -0.18F, 0.18F);
        DynamicBoneChain.apply(bodyModel::getBone, TAIL_CHAIN, st.tailState, dt, clientSec,
                bodyYaw, hSpeed, tailVSpeed, smoothBank, physWeight, entity.isFlying() || entity.isBreathing());
        DynamicBoneChain.apply(bodyModel::getBone, CREST_CHAIN, st.crestState, dt, clientSec,
                bodyYaw, hSpeed, crestVSpeed, smoothBank, physWeight, entity.isBreathing());

        emissiveModel.copyPoseFrom(bodyModel);
        syncRiderToAnimatedSaddle(entity, bodyModel, bodyYaw, smoothBank, smoothPitch);

        st.lastBodyYaw = bodyYaw;
        st.lastSmoothBank = smoothBank;
        st.lastSmoothPitch = smoothPitch;
        this.lastPosedEntity = entity;
    }

    @Override
    public void render(GoldflameQucusaurMountEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ensurePoseEvaluated(entity, partialTicks);
        BlendState st = blendStates.get(entity);
        float bodyYaw = st.lastBodyYaw;
        float clientSec = st.lastClientSec;
        float smoothBank = st.lastSmoothBank;
        float smoothPitch = st.lastSmoothPitch;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (entity.isFlying()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
            poseStack.mulPose(Axis.XP.rotationDegrees(-smoothPitch));
        }
        poseStack.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutout(GoldflameQucusaurRenderer.TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GoldflameQucusaurRenderer.EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.8471F);

        poseStack.popPose();

        // Compute exact entity-local mouth offset (identity PoseStack -> avoids double camera translation)
        Vector3f liveMouth = null;
        if (entity.isBreathing()) {
            var root = bodyModel.getBone("root");
            var pelvis = bodyModel.getBone("pelvis");
            var torso = bodyModel.getBone("torso");
            var chest = bodyModel.getBone("chest");
            var n1 = bodyModel.getBone("neck_1");
            var n2 = bodyModel.getBone("neck_2");
            var n3 = bodyModel.getBone("neck_3");
            var n4 = bodyModel.getBone("neck_4");
            var head = bodyModel.getBone("head");
            if (root != null && pelvis != null && torso != null && chest != null && n1 != null && n2 != null && n3 != null && n4 != null && head != null) {
                PoseStack mouthStack = new PoseStack();
                mouthStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
                if (entity.isFlying()) {
                    mouthStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
                    mouthStack.mulPose(Axis.XP.rotationDegrees(-smoothPitch));
                }
                mouthStack.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
                mouthStack.translate(0.0D, -1.501D, 0.0D);
                root.translateAndRotate(mouthStack);
                pelvis.translateAndRotate(mouthStack);
                torso.translateAndRotate(mouthStack);
                chest.translateAndRotate(mouthStack);
                n1.translateAndRotate(mouthStack);
                n2.translateAndRotate(mouthStack);
                n3.translateAndRotate(mouthStack);
                n4.translateAndRotate(mouthStack);
                head.translateAndRotate(mouthStack);
                liveMouth = mouthStack.last().pose().transformPosition(new Vector3f(0.0F, 2.0F / 16.0F, -10.5F / 16.0F));
            }
        }

        // Volumetric Goldflame breath torrent matching GoldflameQucusaurRenderer (aimed along rider crosshair)
        if (entity.isBreathing()) {
            float heatFactor = Mth.clamp((entity.getActionTicks() + partialTicks) / 80.0F, 0.0F, 1.0F);
            float fade = Mth.clamp((entity.getActionTicks() + partialTicks) / 4.0F, 0.0F, 1.0F);
            float length = 17.0F + heatFactor * 4.0F;
            LivingEntity rider = entity.getControllingPassenger();
            float beamYaw = (rider != null) ? Mth.rotLerp(partialTicks, rider.yRotO, rider.getYRot()) : bodyYaw;
            float beamPitch = (rider != null) ? Mth.lerp(partialTicks, rider.xRotO, rider.getXRot()) : smoothPitch;
            VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
            if (liveMouth != null) {
                poseStack.pushPose();
                poseStack.translate(liveMouth.x, liveMouth.y, liveMouth.z);
                GoldflameQucusaurRenderer.renderGoldflameBreathVfx(poseStack, lvc, beamYaw, beamPitch, 0.0D, 0.0D, length, clientSec, fade * 0.92F);
                poseStack.popPose();
            } else {
                GoldflameQucusaurRenderer.renderGoldflameBreathVfx(poseStack, lvc, beamYaw, beamPitch, 4.1D, 3.9D, length, clientSec, fade * 0.92F);
            }
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /**
     * Evaluates the exact live forward-kinematics transform of the {@code root -> pelvis -> torso -> saddle}
     * bone chain and pushes the animated displacement and tilt to the mount entity so the rider stays
     * locked 1:1 to the saddle cushion on every wingbeat, hover bob, dive, and walk stride.
     */
    private static void syncRiderToAnimatedSaddle(
            GoldflameQucusaurMountEntity entity,
            GoldflameQucusaurModel<GoldflameQucusaurMountEntity> model,
            float bodyYaw,
            float smoothBank,
            float smoothPitch
    ) {
        var root = model.getBone("root");
        var pelvis = model.getBone("pelvis");
        var torso = model.getBone("torso");
        var saddle = model.getBone("saddle");
        if (root == null || pelvis == null || torso == null || saddle == null) return;

        // Exact same transform stack as render() inside R_y(180 - bodyYaw)
        PoseStack fk = new PoseStack();
        if (entity.isFlying()) {
            fk.mulPose(Axis.ZP.rotationDegrees(smoothBank));
            fk.mulPose(Axis.XP.rotationDegrees(-smoothPitch));
        }
        fk.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        fk.translate(0.0D, -1.501D, 0.0D);
        root.translateAndRotate(fk);
        pelvis.translateAndRotate(fk);
        torso.translateAndRotate(fk);
        saddle.translateAndRotate(fk);

        var mat = fk.last().pose();
        // Exact saddle cushion & co-passenger spine seat coordinates in saddle-local blocks
        Vector3f seatPos   = mat.transformPosition(new Vector3f(0.0F, -3.8F / 16.0F, 0.3F / 16.0F));
        Vector3f coSeatPos = mat.transformPosition(new Vector3f(0.0F, -2.0F / 16.0F, 22.8F / 16.0F));
        Vector3f seatUp    = mat.transformPosition(new Vector3f(0.0F, -19.8F / 16.0F, 0.3F / 16.0F));
        Vector3f seatBack  = mat.transformPosition(new Vector3f(0.0F, -3.8F / 16.0F, 16.3F / 16.0F));
        Vector3f upDir   = seatUp.sub(seatPos).normalize();
        Vector3f backDir = seatBack.sub(seatPos).normalize();
        Vector3f xDir    = new Vector3f(upDir).cross(backDir);
        if (xDir.lengthSquared() < 1.0E-5F) {
            xDir.set(1.0F, 0.0F, 0.0F);
        } else {
            xDir.normalize();
        }
        backDir = new Vector3f(xDir).cross(upDir).normalize();
        Quaternionf saddleRot = new Matrix3f(xDir, upDir, backDir).getNormalizedRotation(new Quaternionf());

        float pitchDeg = (float) Math.toDegrees(Math.atan2(upDir.z, Math.max(0.02F, upDir.y)));
        float rollDeg  = (float) Math.toDegrees(Math.atan2(-upDir.x, Math.max(0.02F, upDir.y)));

        entity.setClientSaddleState(
                Mth.clamp(seatPos.x, -12.0F, 12.0F),
                Mth.clamp(seatPos.y, -12.0F, 12.0F),
                Mth.clamp(seatPos.z, -12.0F, 12.0F),
                Mth.clamp(coSeatPos.x, -12.0F, 12.0F),
                Mth.clamp(coSeatPos.y, -12.0F, 12.0F),
                Mth.clamp(coSeatPos.z, -12.0F, 12.0F),
                Mth.clamp(pitchDeg, -75.0F, 75.0F),
                Mth.clamp(rollDeg, -55.0F, 55.0F),
                bodyYaw,
                saddleRot
        );
    }
}
