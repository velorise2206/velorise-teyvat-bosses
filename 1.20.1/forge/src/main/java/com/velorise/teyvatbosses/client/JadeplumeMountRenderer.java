package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for {@link JadeplumeMountEntity} sharing {@link JadeplumeTerrorshroomModel}
 * synced 1:1 to {@link JadeplumeTerrorshroomRenderer#BOSS_SCALE} with:
 * <ul>
 *   <li>47-bone Pose-Snapshot Shortest-Arc C2-Quintic Crossfade blending with locomotion speed hysteresis.</li>
 *   <li>Monotonic action-clock playback aligned 1:1 with server skill impact frames.</li>
 *   <li>3D glowing Dendro / Overdrive skill VFX rings, arcs, and charge chevrons + subtle impact camera shake.</li>
 *   <li>Live rider crosshair neck/head tracking ({@code neck_1}, {@code neck_2}, {@code head}) and exact FK saddle sync.</li>
 * </ul>
 */
public class JadeplumeMountRenderer extends EntityRenderer<JadeplumeMountEntity> {
    public static final float MOUNT_SCALE = JadeplumeTerrorshroomRenderer.BOSS_SCALE;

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

    private static float wrapRad(float rad) {
        float twoPi = (float) (Math.PI * 2.0D);
        float r = (rad + (float) Math.PI) % twoPi;
        if (r < 0.0F) r += twoPi;
        return r - (float) Math.PI;
    }

    private static float lerpAngleRad(float from, float to, float alpha) {
        return from + wrapRad(to - from) * alpha;
    }

    private static float blendDurationSec(String prevClip, String nextClip, int prevAct, int nextAct, boolean barrageWrapped) {
        if (barrageWrapped) return 0.22F;
        if ("furious_charge".equals(prevClip) && ("idle".equals(nextClip) || "walk".equals(nextClip))) {
            return 0.42F;
        }
        if (prevAct != JadeplumeMountEntity.ACTION_NONE && nextAct == JadeplumeMountEntity.ACTION_NONE) {
            return 0.36F;
        }
        if (nextAct != JadeplumeMountEntity.ACTION_NONE) {
            return 0.18F;
        }
        if ("furious_charge".equals(nextClip)) {
            return 0.28F;
        }
        return 0.30F;
    }

    private static final class BlendState {
        String curClip;
        String locoClip = "idle";
        int lastBlendAct = JadeplumeMountEntity.ACTION_NONE;
        float blendStartSec;
        float blendDurSec = 0.30F;
        float lastClientSec;
        float lastAnimSec;
        float lastBlend = 1.0F;
        float strideAnimSec;
        float smoothHorizSpeed = 0.0F;
        float smoothStrafeYaw = 0.0F;
        float smoothPhysWeight = 1.0F;
        float smoothAimWeight = 1.0F;
        float actionTimeSec;
        int lastAction = -1;
        int lastActionTicks = -1;
        int lastBarrageCycle = 0;
        int lastShakeAction = -1;
        int lastShakeTick = -1;
        int lastEvalTick = -1;
        float lastEvalPartial = -1.0F;
        float lastBodyYaw = 0.0F;
        float lastSmoothBank = 0.0F;
        float lastSmoothClimbPitch = 0.0F;
        float lastClimbFrac = 0.0F;
        boolean hasLastPose = false;
        final Map<String, BonePose> fromPose = new HashMap<>(64);
        final Map<String, BonePose> lastPose = new HashMap<>(64);
        final JadeplumeTailPhysics.State tailPhysics = new JadeplumeTailPhysics.State();
    }

    private final Map<JadeplumeMountEntity, BlendState> blendStates = new WeakHashMap<>();
    private final JadeplumeTerrorshroomModel<JadeplumeMountEntity> bodyModel;
    private final JadeplumeTerrorshroomModel<JadeplumeMountEntity> emissiveModel;
    private JadeplumeMountEntity lastPosedEntity = null;

    public JadeplumeMountRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.emissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.9F * MOUNT_SCALE;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeMountEntity entity) {
        return JadeplumeTerrorshroomRenderer.TEXTURE;
    }

    /**
     * Evaluates the animated pose, tail spring physics, and live FK saddle seat coordinates at most once
     * per {@code (tickCount, partialTicks)} so {@code CameraMixin} and {@code LivingEntityRendererMixin}
     * always read exact same-frame bone transforms regardless of entity render order.
     */
    public void ensurePoseEvaluated(JadeplumeMountEntity entity, float partialTicks) {
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int act = entity.getActionState();
        int serverActTicks = entity.getActionTicks();

        String initClip = entity.getActiveAnimationClip();
        BlendState st = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = initClip;
            b.locoClip = (act == JadeplumeMountEntity.ACTION_NONE) ? initClip : "idle";
            b.lastBlendAct = act;
            b.blendStartSec = clientSec - 1.0F;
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
        float curAnimSec;
        float blend;
        if (!sameFrame) {
            st.lastEvalTick = entity.tickCount;
            st.lastEvalPartial = partialTicks;

            dt = Math.max(0.0F, Math.min(0.15F, clientSec - st.lastClientSec));
            st.lastClientSec = clientSec;

            double rawHSpeed = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
            double rawMotionH = Math.max(rawHSpeed, entity.getDeltaMovement().horizontalDistance());
            st.smoothHorizSpeed = Mth.lerp(1.0F - (float) Math.exp(-Math.max(0.001F, dt) * 10.0F), st.smoothHorizSpeed, (float) rawMotionH);

            String targetClipName;
            if (act == JadeplumeMountEntity.ACTION_NONE) {
                if (entity.isWallClimbing()) {
                    st.locoClip = (entity.isSprintingMount() || entity.isOverdriveActive()) ? "furious_charge" : "walk";
                } else {
                    boolean fastMode = entity.isSprintingMount() || entity.isOverdriveActive();
                    if ("furious_charge".equals(st.locoClip)) {
                        if (st.smoothHorizSpeed < (fastMode ? 0.10F : 0.16F)) {
                            st.locoClip = (st.smoothHorizSpeed > 0.048F) ? "walk" : "idle";
                        }
                    } else if (st.smoothHorizSpeed > 0.23F || (fastMode && st.smoothHorizSpeed > 0.14F)) {
                        st.locoClip = "furious_charge";
                    } else if ("walk".equals(st.locoClip)) {
                        if (st.smoothHorizSpeed < 0.024F) {
                            st.locoClip = "idle";
                        }
                    } else if (st.smoothHorizSpeed > 0.048F) {
                        st.locoClip = "walk";
                    }
                }
                targetClipName = st.locoClip;
            } else {
                targetClipName = entity.getActiveAnimationClip();
            }

            // Smooth monotonic action clock reset whenever a new skill begins
            if (act != st.lastAction || serverActTicks < st.lastActionTicks) {
                st.lastAction = act;
                st.actionTimeSec = 0.0F;
                st.lastBarrageCycle = 0;
            } else {
                st.actionTimeSec += dt;
            }
            st.lastActionTicks = serverActTicks;

            curAnimSec = switch (act) {
                case JadeplumeMountEntity.ACTION_PECK ->
                        JadeplumeMountEntity.PECK_CLIP_START_SEC + st.actionTimeSec * JadeplumeMountEntity.PECK_CLIP_SPEED;
                case JadeplumeMountEntity.ACTION_TAIL_WHIP ->
                        st.actionTimeSec * JadeplumeMountEntity.TAIL_WHIP_CLIP_SPEED;
                case JadeplumeMountEntity.ACTION_SPORE_NOVA ->
                        JadeplumeMountEntity.NOVA_CLIP_START_SEC + st.actionTimeSec * JadeplumeMountEntity.NOVA_CLIP_SPEED;
                case JadeplumeMountEntity.ACTION_BARRAGE -> {
                    float cycleSec = JadeplumeMountEntity.BARRAGE_CYCLE_TICKS / 20.0F;
                    yield JadeplumeMountEntity.BARRAGE_CLIP_START_SEC
                            + (st.actionTimeSec % cycleSec) * JadeplumeMountEntity.BARRAGE_CLIP_SPEED;
                }
                default -> clientSec;
            };

            float targetStrafeYaw = 0.0F;
            if ("walk".equals(targetClipName) || "furious_charge".equals(targetClipName)) {
                double dx = entity.getX() - entity.xo;
                double dz = entity.getZ() - entity.zo;
                double hSpeed = Math.hypot(dx, dz);
                double vSpeed = entity.isWallClimbing() ? Math.abs(entity.getY() - entity.yo) : 0.0D;
                double moveSpeed = Math.max(hSpeed, vSpeed * 1.15D);

                // Project horizontal motion onto mount forward & right vectors for reverse-walk & strafe leg yaw
                float yawRad = bodyYaw * Mth.DEG_TO_RAD;
                double fwdX = -Mth.sin(yawRad);
                double fwdZ = Mth.cos(yawRad);
                double rightX = -fwdZ;
                double rightZ = fwdX;
                double fwdDot = dx * fwdX + dz * fwdZ;
                double strafeDot = dx * rightX + dz * rightZ;

                boolean reversing = "walk".equals(targetClipName) && !entity.isWallClimbing() && fwdDot < -0.015D;
                float mult = "walk".equals(targetClipName) ? 2.4F : 1.75F;
                float pace = Mth.clamp((float) (moveSpeed * mult), 0.60F, 1.25F);
                if (reversing) {
                    st.strideAnimSec -= dt * pace * 0.80F;
                    if (st.strideAnimSec < 0.0F) {
                        st.strideAnimSec = (st.strideAnimSec % 1.24F) + 1.24F;
                    }
                } else {
                    st.strideAnimSec += dt * pace;
                }
                curAnimSec = st.strideAnimSec;

                if (hSpeed > 0.025D && !entity.isWallClimbing()) {
                    float rawAngle = (float) Math.atan2(strafeDot, Math.max(0.04D, Math.abs(fwdDot)));
                    if (reversing) rawAngle = -rawAngle;
                    targetStrafeYaw = Mth.clamp(rawAngle * 0.55F, -0.42F, 0.42F);
                }
            }
            st.smoothStrafeYaw = Mth.lerp(1.0F - (float) Math.exp(-Math.max(0.001F, dt) * 10.0F), st.smoothStrafeYaw, targetStrafeYaw);

            boolean barrageWrapped = false;
            if (act == JadeplumeMountEntity.ACTION_BARRAGE && "barrage".equals(st.curClip)) {
                float cycleSec = JadeplumeMountEntity.BARRAGE_CYCLE_TICKS / 20.0F;
                int cycleIdx = (int) (st.actionTimeSec / cycleSec);
                if (cycleIdx != st.lastBarrageCycle) {
                    st.lastBarrageCycle = cycleIdx;
                    barrageWrapped = true;
                }
            }

            if (!targetClipName.equals(st.curClip) || barrageWrapped) {
                if (st.hasLastPose) {
                    for (Map.Entry<String, BonePose> e : st.lastPose.entrySet()) {
                        st.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                    }
                }
                st.blendDurSec = blendDurationSec(st.curClip, targetClipName, st.lastBlendAct, act, barrageWrapped);
                st.curClip = targetClipName;
                st.lastBlendAct = act;
                st.blendStartSec = clientSec;
            }
            st.lastAnimSec = curAnimSec;

            float rawBlend = Mth.clamp((clientSec - st.blendStartSec) / Math.max(0.01F, st.blendDurSec), 0.0F, 1.0F);
            blend = SmoothPoseBlender.quinticEase(rawBlend);
            st.lastBlend = blend;

            float targetAimW = (entity.getControllingPassenger() != null && act != JadeplumeMountEntity.ACTION_TAIL_WHIP) ? 1.0F : 0.0F;
            st.smoothAimWeight = Mth.lerp(1.0F - (float) Math.exp(-Math.max(0.001F, dt) * 10.0F), st.smoothAimWeight, targetAimW);

            float targetPhysW = switch (act) {
                case JadeplumeMountEntity.ACTION_TAIL_WHIP -> 0.16F;
                case JadeplumeMountEntity.ACTION_PECK,
                     JadeplumeMountEntity.ACTION_BARRAGE,
                     JadeplumeMountEntity.ACTION_SPORE_NOVA -> 0.32F;
                default -> 1.0F;
            };
            st.smoothPhysWeight = Mth.lerp(1.0F - (float) Math.exp(-Math.max(0.001F, dt) * 8.0F), st.smoothPhysWeight, targetPhysW);
        } else {
            // Re-posing shared bodyModel/emissiveModel for this entity after another Jadeplume mount rendered
            dt = 0.0F;
            curAnimSec = st.lastAnimSec;
            blend = st.lastBlend;
        }

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip curClip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", st.curClip);
        if (curClip != null) {
            boolean wrapYaw = (act != JadeplumeMountEntity.ACTION_TAIL_WHIP
                    && act != JadeplumeMountEntity.ACTION_BARRAGE
                    && act != JadeplumeMountEntity.ACTION_PECK);
            BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, curClip, curAnimSec, 1.0F, wrapYaw);
        }

        if (blend < 0.999F && !st.fromPose.isEmpty()) {
            for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
                ModelPart part = bodyModel.getBone(bname);
                BonePose from = st.fromPose.get(bname);
                if (part == null || from == null) continue;
                part.x = Mth.lerp(blend, from.x, part.x);
                part.y = Mth.lerp(blend, from.y, part.y);
                part.z = Mth.lerp(blend, from.z, part.z);
                part.xRot = lerpAngleRad(from.xRot, part.xRot, blend);
                part.yRot = lerpAngleRad(from.yRot, part.yRot, blend);
                part.zRot = lerpAngleRad(from.zRot, part.zRot, blend);
                part.xScale = Mth.lerp(blend, from.xScale, part.xScale);
                part.yScale = Mth.lerp(blend, from.yScale, part.yScale);
                part.zScale = Mth.lerp(blend, from.zScale, part.zScale);
            }
        }

        // Snapshot pure clip-blended pose into lastPose BEFORE procedural overlays so snapshots stay drift-free
        for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
            ModelPart part = bodyModel.getBone(bname);
            if (part != null) {
                st.lastPose.computeIfAbsent(bname, k -> new BonePose()).capture(part);
            }
        }
        st.hasLastPose = true;

        // Dynamically aim neck & head along rider's live crosshair yaw/pitch
        LivingEntity ctrlRider = entity.getControllingPassenger();
        if (ctrlRider != null && st.smoothAimWeight > 0.005F) {
            float riderYaw = Mth.rotLerp(partialTicks, ctrlRider.yRotO, ctrlRider.getYRot());
            float riderPitch = Mth.clamp(Mth.lerp(partialTicks, ctrlRider.xRotO, ctrlRider.getXRot()), -40.0F, 40.0F);
            float relYaw = Mth.clamp(Mth.wrapDegrees(riderYaw - bodyYaw), -48.0F, 48.0F);
            float pitchRad = riderPitch * Mth.DEG_TO_RAD * st.smoothAimWeight;
            float yawRad = relYaw * Mth.DEG_TO_RAD * st.smoothAimWeight;
            String[] neckChain = {"neck_1", "neck_2", "head"};
            float[] pitchWeights = {0.25F, 0.35F, 0.40F};
            float[] yawWeights = {0.25F, 0.35F, 0.40F};
            for (int i = 0; i < neckChain.length; i++) {
                var bone = bodyModel.getBone(neckChain[i]);
                if (bone != null) {
                    bone.xRot += pitchRad * pitchWeights[i];
                    bone.yRot += yawRad * yawWeights[i];
                }
            }
        }

        float smoothBank = Mth.lerp(partialTicks, entity.getPrevBankRoll(), entity.getBankRoll());
        float smoothClimbPitch = Mth.lerp(partialTicks, entity.getPrevClimbPitch(), entity.getClimbPitch());
        float climbFrac = Mth.clamp(smoothClimbPitch / 74.0F, 0.0F, 1.0F);

        // Orient hip/legs smoothly toward strafe movement vector so sideways steps never look like sliding
        if (Math.abs(st.smoothStrafeYaw) > 0.004F && act == JadeplumeMountEntity.ACTION_NONE) {
            var legL = bodyModel.getBone("leg_l_thigh");
            var legR = bodyModel.getBone("leg_r_thigh");
            if (legL != null) legL.yRot += st.smoothStrafeYaw;
            if (legR != null) legR.yRot += st.smoothStrafeYaw;
        }

        // Critically-damped 3-segment spring-chain physics for tail plumes, webs, whiskers & antennae
        float mountHSpeed = (float) Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        float mountVSpeed = (float) (entity.getY() - entity.yo);
        JadeplumeTailPhysics.apply(
                bodyModel, st.tailPhysics, dt, clientSec,
                bodyYaw, mountHSpeed, mountVSpeed,
                smoothBank, climbFrac, st.smoothPhysWeight, entity.isOverdriveActive()
        );

        emissiveModel.copyPoseFrom(bodyModel);
        syncRiderToAnimatedSaddle(entity, bodyModel, bodyYaw, smoothBank, smoothClimbPitch, climbFrac);

        st.lastBodyYaw = bodyYaw;
        st.lastSmoothBank = smoothBank;
        st.lastSmoothClimbPitch = smoothClimbPitch;
        st.lastClimbFrac = climbFrac;
        this.lastPosedEntity = entity;
    }

    @Override
    public void render(JadeplumeMountEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ensurePoseEvaluated(entity, partialTicks);
        BlendState st = blendStates.get(entity);
        float bodyYaw = st.lastBodyYaw;
        float clientSec = st.lastClientSec;
        float smoothBank = st.lastSmoothBank;
        float smoothClimbPitch = st.lastSmoothClimbPitch;
        float climbFrac = st.lastClimbFrac;

        triggerMountCameraShake(entity, st);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (Math.abs(smoothBank) > 0.05F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
        }
        if (smoothClimbPitch > 0.05F) {
            // Pull claws flush against the vertical wall and rear body back so legs walk straight up the wall
            poseStack.translate(0.0D, 0.45D * climbFrac * (MOUNT_SCALE / 1.5F), -0.75D * climbFrac * (MOUNT_SCALE / 1.5F));
            poseStack.mulPose(Axis.XP.rotationDegrees(smoothClimbPitch));
        }
        poseStack.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutout(JadeplumeTerrorshroomRenderer.TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        // Glowing Dendro emerald emissive pass -> shifts to electric purple during Activated Overdrive!
        boolean overdrive = entity.isOverdriveActive();
        float pulse = overdrive
                ? 0.85F + 0.15F * Mth.sin(clientSec * 9.0F)
                : 0.65F + 0.18F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 140, 255);
        int rgb = overdrive ? 0xD87AFF : 0x7CFF8A;
        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(JadeplumeTerrorshroomRenderer.EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((((alpha << 24) | rgb) >> 16) & 0xFF) / 255.0F, ((((alpha << 24) | rgb) >> 8) & 0xFF) / 255.0F, (((alpha << 24) | rgb) & 0xFF) / 255.0F, ((((alpha << 24) | rgb) >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();

        renderSkillVfx(entity, st.actionTimeSec * 20.0F, bodyYaw, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void triggerMountCameraShake(JadeplumeMountEntity entity, BlendState st) {
        int act = entity.getActionState();
        int t = entity.getActionTicks();
        if (act == st.lastShakeAction && t == st.lastShakeTick) return;

        Vec3 pos = entity.position();
        int pRgb = entity.isOverdriveActive() ? 0xB8FF38 : 0x58E848;
        if (act == JadeplumeMountEntity.ACTION_PECK && t == JadeplumeMountEntity.PECK_HIT_TICK) {
            BossCameraShake.triggerAt(pos, 0.24F, 16.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 1.35D, entity.yBodyRot, 95.0F, 12.0F, pRgb, 0xECFFA8, 4.4F);
        } else if (act == JadeplumeMountEntity.ACTION_TAIL_WHIP && t == JadeplumeMountEntity.TAIL_WHIP_HIT_TICK) {
            BossCameraShake.triggerAt(pos, 0.30F, 18.0D);
            BossWorldVfxManager.spawnSlashVfx(pos, 1.25D, entity.yBodyRot, -165.0F, 0.0F, pRgb, 0xECFFA8, 5.2F);
            BossWorldVfxManager.spawnElementMotes(pos.add(0.0D, 1.0D, 0.0D), com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_DENDRO, 10, 1.2F, 0.20F);
        } else if (act == JadeplumeMountEntity.ACTION_SPORE_NOVA
                && (t == JadeplumeMountEntity.NOVA_WAVE_1_TICK
                || t == JadeplumeMountEntity.NOVA_WAVE_2_TICK
                || t == JadeplumeMountEntity.NOVA_WAVE_3_TICK)) {
            BossCameraShake.triggerAt(pos, t == JadeplumeMountEntity.NOVA_WAVE_3_TICK ? 0.48F : 0.32F, 24.0D);
            BossWorldVfxManager.spawnDendroEruption(pos, pRgb, t == JadeplumeMountEntity.NOVA_WAVE_3_TICK ? 1.08F : 0.78F);
        } else {
            return;
        }
        st.lastShakeAction = act;
        st.lastShakeTick = t;
    }

    /**
     * Renders glowing 3D Dendro (or Overdrive violet) ground shockwaves, slash arcs,
     * and charge wind chevrons synchronized with every active mount skill.
     */
    private static void renderSkillVfx(JadeplumeMountEntity entity, float actTicks, float bodyYaw,
                                       PoseStack poseStack, MultiBufferSource buffer) {
        int act = entity.getActionState();
        if (act == JadeplumeMountEntity.ACTION_NONE) return;

        boolean od = entity.isOverdriveActive();
        int rMain = od ? 206 : 64;
        int gMain = od ? 96  : 245;
        int bMain = od ? 255 : 108;
        int rCore = od ? 242 : 185;
        int gCore = od ? 186 : 255;
        int bCore = od ? 255 : 178;

        if (act == JadeplumeMountEntity.ACTION_PECK) {
            float hitStart = JadeplumeMountEntity.PECK_HIT_TICK - 1.0F;
            float age = actTicks - hitStart;
            if (age >= 0.0F && age <= 8.0F) {
                float p = Mth.clamp(age / 8.0F, 0.0F, 1.0F);
                float fade = 1.0F - p;
                VertexConsumer erosionVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(
                        poseStack, erosionVc, p, bodyYaw - 38.0F + p * 76.0F, 1.25D,
                        4.4F, 1.45F, 130.0F, 18.0F, 0.0F,
                        4, 2, p * 0.45F, rMain, gMain, bMain, (int) (220 * fade)
                );
                VertexConsumer ribbonVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_RIBBON_TEX));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(
                        poseStack, ribbonVc, p, bodyYaw - 38.0F + p * 76.0F, 1.28D,
                        4.25F, 0.68F, 120.0F, 18.0F, 0.0F,
                        1, 1, p * 0.65F, rCore, gCore, bCore, (int) (240 * fade)
                );
                VertexConsumer arcVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SLASH_ARC_TEX));
                drawImpactCone(poseStack, arcVc, bodyYaw, 0.14F, Mth.lerp(p, 1.2F, 4.3F), 62.0F,
                        rMain, gMain, bMain, (int) (185 * fade),
                        rCore, gCore, bCore, (int) (225 * fade));
            }
        } else if (act == JadeplumeMountEntity.ACTION_TAIL_WHIP) {
            float hitStart = JadeplumeMountEntity.TAIL_WHIP_HIT_TICK - 2.0F;
            float age = actTicks - hitStart;
            if (age >= 0.0F && age <= 10.0F) {
                float p = Mth.clamp(age / 10.0F, 0.0F, 1.0F);
                float fade = 1.0F - p;
                float rad = Mth.lerp(p, 1.8F, 5.2F);
                VertexConsumer erosionVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(
                        poseStack, erosionVc, p, bodyYaw + p * 270.0F, 1.15D,
                        rad, 1.65F, 220.0F, 4.0F, 0.0F,
                        4, 2, p * 0.5F, rMain, gMain, bMain, (int) (225 * fade)
                );
                VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(
                        poseStack, skirtVc, 0.0D, 0.16D, 0.0D,
                        rad * 0.78F, rad, 1.15F * fade,
                        5.0F, p * 0.5F, rMain, gMain, bMain, (int) (185 * fade), 0
                );
                VertexConsumer swVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
                drawShockwaveRing(poseStack, swVc, 0.16F, rad * 0.94F, 0.48F,
                        rMain, gMain, bMain, (int) (195 * fade),
                        rCore, gCore, bCore, (int) (225 * fade));
            }
        } else if (act == JadeplumeMountEntity.ACTION_CHARGE) {
            if (actTicks >= JadeplumeMountEntity.CHARGE_WINDUP_TICKS) {
                float pulse = 0.75F + 0.25F * Mth.sin(actTicks * 1.4F);
                VertexConsumer trailVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
                drawChargeChevron(poseStack, trailVc, bodyYaw, 0.85F, 2.3F, 2.8F,
                        rMain, gMain, bMain, (int) (195 * pulse),
                        rCore, gCore, bCore, (int) (240 * pulse));
            } else {
                float p = Mth.clamp(actTicks / (float) JadeplumeMountEntity.CHARGE_WINDUP_TICKS, 0.0F, 1.0F);
                VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
                drawShockwaveRing(poseStack, ringVc, 0.14F, Mth.lerp(p, 2.8F, 1.4F), 0.35F,
                        rMain, gMain, bMain, 185, rCore, gCore, bCore, 225);
            }
        } else if (act == JadeplumeMountEntity.ACTION_SPORE_NOVA) {
            if (actTicks < JadeplumeMountEntity.NOVA_WAVE_1_TICK) {
                // Expanding charge-up circle on ground before the 3 synchronized shockwaves
                float prog = Mth.clamp(actTicks / (float) JadeplumeMountEntity.NOVA_WAVE_1_TICK, 0.0F, 1.0F);
                float curR = Mth.lerp(prog, 1.0F, 7.6F);
                VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
                drawShockwaveRing(poseStack, ringVc, 0.14F, curR, 0.45F,
                        rMain, gMain, bMain, (int) (165 + 75 * prog),
                        rCore, gCore, bCore, (int) (190 + 60 * prog));
                drawShockwaveRing(poseStack, ringVc, 0.12F, 7.6F, 0.24F,
                        rMain, gMain, bMain, 130, rCore, gCore, bCore, 155);
            }
            // Render expanding shockwave ring for each of the 3 burst waves
            renderNovaWaveRing(poseStack, buffer, actTicks, JadeplumeMountEntity.NOVA_WAVE_1_TICK, 5.4F, rMain, gMain, bMain, rCore, gCore, bCore);
            renderNovaWaveRing(poseStack, buffer, actTicks, JadeplumeMountEntity.NOVA_WAVE_2_TICK, 6.6F, rMain, gMain, bMain, rCore, gCore, bCore);
            renderNovaWaveRing(poseStack, buffer, actTicks, JadeplumeMountEntity.NOVA_WAVE_3_TICK, 7.8F, rMain, gMain, bMain, rCore, gCore, bCore);
        }
    }

    private static void renderNovaWaveRing(PoseStack poseStack, MultiBufferSource buffer, float actTicks,
                                           int waveTick, float maxRadius,
                                           int rM, int gM, int bM, int rC, int gC, int bC) {
        float age = actTicks - waveTick;
        if (age < 0.0F || age > 12.0F) return;
        float p = Mth.clamp(age / 12.0F, 0.0F, 1.0F);
        float fade = 1.0F - p;
        float rad = Mth.lerp(p, 1.2F, maxRadius);
        VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, 0.0D, 0.16D, 0.0D,
                rad * 0.76F, rad, 1.65F * (0.45F + 0.55F * fade),
                6.0F, p * 0.60F,
                rM, gM, bM, (int) (220 * fade), (int) (80 * fade)
        );
        VertexConsumer swVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
        drawShockwaveRing(poseStack, swVc, 0.22F, rad, 0.82F,
                rM, gM, bM, (int) (225 * fade),
                rC, gC, bC, (int) (245 * fade));
    }

    private static void drawShockwaveRing(PoseStack poseStack, VertexConsumer vc, float y, float radius, float bandWidth,
                                          int rM, int gM, int bM, int aM, int rC, int gC, int bC, int aC) {
        if (aM <= 2 && aC <= 2) return;
        Matrix4f mat = poseStack.last().pose();
        GenshinVfxHelper.drawTexturedFlatRing(vc, mat, y, radius, 0.0F, rM, gM, bM, aM);
        GenshinVfxHelper.drawTexturedFlatRing(vc, mat, y + 0.02F, radius * 0.96F, 0.35F, rC, gC, bC, aC);
    }

    private static void drawImpactCone(PoseStack poseStack, VertexConsumer vc, float bodyYaw, float y,
                                       float radius, float halfAngleDeg,
                                       int rM, int gM, int bM, int aM, int rC, int gC, int bC, int aC) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        int segs = 20;
        float halfRad = (float) Math.toRadians(halfAngleDeg);
        float rIn = Math.max(0.25F, radius - 1.15F);
        for (int i = 0; i < segs; i++) {
            float u0 = i / (float) segs;
            float u1 = (i + 1) / (float) segs;
            float a0 = Mth.lerp(u0, -halfRad, halfRad);
            float a1 = Mth.lerp(u1, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            GenshinVfxHelper.vfxVertex(vc, mat, x0 * rIn, y, z0 * rIn, u0, 1.0F, rM, gM, bM, aM);
            GenshinVfxHelper.vfxVertex(vc, mat, x1 * rIn, y, z1 * rIn, u1, 1.0F, rM, gM, bM, aM);
            GenshinVfxHelper.vfxVertex(vc, mat, x1 * radius, y + 0.03F, z1 * radius, u1, 0.0F, rC, gC, bC, aC);
            GenshinVfxHelper.vfxVertex(vc, mat, x0 * radius, y + 0.03F, z0 * radius, u0, 0.0F, rC, gC, bC, aC);
        }
        poseStack.popPose();
    }

    private static void drawChargeChevron(PoseStack poseStack, VertexConsumer vc, float bodyYaw, float y,
                                          float halfWidth, float length,
                                          int rM, int gM, int bM, int aM, int rC, int gC, int bC, int aC) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        float tipZ = -length;
        float tailZ = 0.6F;
        float band = 0.62F;
        // Left & right UV-mapped wind-blades forming a forward chevron
        GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, y, tipZ, 0.0F, 0.5F, rC, gC, bC, aC);
        GenshinVfxHelper.vfxVertex(vc, mat, -halfWidth, y - 0.15F, tailZ, 1.0F, 0.0F, rM, gM, bM, aM);
        GenshinVfxHelper.vfxVertex(vc, mat, -halfWidth + band, y - 0.15F, tailZ, 1.0F, 1.0F, rM, gM, bM, aM / 2);
        GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, y, tipZ + band, 0.0F, 1.0F, rC, gC, bC, aC / 2);

        GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, y, tipZ, 0.0F, 0.5F, rC, gC, bC, aC);
        GenshinVfxHelper.vfxVertex(vc, mat, 0.0F, y, tipZ + band, 0.0F, 1.0F, rC, gC, bC, aC / 2);
        GenshinVfxHelper.vfxVertex(vc, mat, halfWidth - band, y - 0.15F, tailZ, 1.0F, 1.0F, rM, gM, bM, aM / 2);
        GenshinVfxHelper.vfxVertex(vc, mat, halfWidth, y - 0.15F, tailZ, 1.0F, 0.0F, rM, gM, bM, aM);
        poseStack.popPose();
    }

    private static void addRingQuad(VertexConsumer vc, Matrix4f mat,
                                    float c0, float s0, float c1, float s1,
                                    float rIn, float rOut, float y,
                                    int r, int g, int b, int a) {
        vc.vertex(mat, c0 * rIn,  y, s0 * rIn).color(r, g, b, a).endVertex();
        vc.vertex(mat, c1 * rIn,  y, s1 * rIn).color(r, g, b, a).endVertex();
        vc.vertex(mat, c1 * rOut, y, s1 * rOut).color(r, g, b, a).endVertex();
        vc.vertex(mat, c0 * rOut, y, s0 * rOut).color(r, g, b, a).endVertex();
    }

    /**
     * Evaluates the exact live forward-kinematics transform of {@code root -> pelvis -> torso}
     * and pushes the animated displacement and tilt to {@link JadeplumeMountEntity} so the rider stays
     * locked 1:1 to the bird's back on every stride, leap, peck, and charge.
     */
    private static void syncRiderToAnimatedSaddle(
            JadeplumeMountEntity entity,
            JadeplumeTerrorshroomModel<JadeplumeMountEntity> model,
            float bodyYaw,
            float smoothBank,
            float smoothClimbPitch,
            float climbFrac
    ) {
        var root = model.getBone("root");
        var pelvis = model.getBone("pelvis");
        var torso = model.getBone("torso");
        if (root == null || pelvis == null || torso == null) return;

        // Exact same transform stack as render() inside R_y(180 - bodyYaw)
        PoseStack fk = new PoseStack();
        if (Math.abs(smoothBank) > 0.05F) {
            fk.mulPose(Axis.ZP.rotationDegrees(smoothBank));
        }
        if (smoothClimbPitch > 0.05F) {
            fk.translate(0.0D, 0.45D * climbFrac * (MOUNT_SCALE / 1.5F), -0.75D * climbFrac * (MOUNT_SCALE / 1.5F));
            fk.mulPose(Axis.XP.rotationDegrees(smoothClimbPitch));
        }
        fk.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        fk.translate(0.0D, -1.501D, 0.0D);
        root.translateAndRotate(fk);
        pelvis.translateAndRotate(fk);
        torso.translateAndRotate(fk);

        var mat = fk.last().pose();
        // Exact t_saddle top seat coordinates in torso-local blocks
        Vector3f seatPos   = mat.transformPosition(new Vector3f(0.0F, -7.55F / 16.0F, -0.5F / 16.0F));
        Vector3f coSeatPos = mat.transformPosition(new Vector3f(0.0F, -6.80F / 16.0F, 6.2F / 16.0F));
        Vector3f seatUp    = mat.transformPosition(new Vector3f(0.0F, -23.55F / 16.0F, -0.5F / 16.0F));
        Vector3f seatBack  = mat.transformPosition(new Vector3f(0.0F, -7.55F / 16.0F, 15.5F / 16.0F));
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
                Mth.clamp(pitchDeg, -82.0F, 82.0F),
                Mth.clamp(rollDeg, -55.0F, 55.0F),
                bodyYaw,
                saddleRot
        );
    }
}
