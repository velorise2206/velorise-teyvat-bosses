package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.registry.TeyvatBossesBlocks;
import com.velorise.teyvatbosses.client.model.RuinGuardAnimations;
import com.velorise.teyvatbosses.client.model.RuinGuardModel;
import com.velorise.teyvatbosses.entity.RuinMechEntity;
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
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for the Pilotable Ruin Mech:
 * <ul>
 *   <li>Accurate anatomical 5-part outdoor assembly bone toggling (accounting for Mojang X-mirroring).</li>
 *   <li>Zero-lag walk animation + upper-body turret aim tracking (+-38 deg).</li>
 *   <li>58-tick AAA Rear-Reactor Redstone Block Reload: level service crouch, shoulder pods slide outward,
 *       rear hatch hinges downward/backward, glowing magnetic rail pulls a real 3D textured Redstone Block
 *       horizontally into the illuminated back socket with recoil & power surge.</li>
 *   <li>Unobstructed 1st-person cockpit visibility.</li>
 * </ul>
 */
public class RuinMechRenderer extends EntityRenderer<RuinMechEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/ruin_guard_boss_emissive.png");
    private static final float MECH_SCALE = 1.68F;

    private final RuinGuardModel<RuinMechEntity> model;
    private final Map<RuinMechEntity, SmoothState> smoothStates = new WeakHashMap<>();
    private final PartInstallAnimator installAnimator = new PartInstallAnimator();

    private static final class BonePose {
        float x, y, z, xRot, yRot, zRot, xScale, yScale, zScale;
        void copyFrom(ModelPart p) {
            this.x = p.x; this.y = p.y; this.z = p.z;
            this.xRot = p.xRot; this.yRot = p.yRot; this.zRot = p.zRot;
            this.xScale = p.xScale; this.yScale = p.yScale; this.zScale = p.zScale;
        }
    }

    private static final class SmoothState {
        String lastClip = null;
        float blendStartTick = -100.0F;
        float blendDurationTicks = 5.0F;
        boolean hasLastPose = false;
        float walkAnimSec = 0.0F;
        float lastWalkLiveTick = -1.0F;
        double lastWalkX = 0.0D;
        double lastWalkZ = 0.0D;
        boolean hasWalkPos = false;
        final Map<String, BonePose> fromPose = new HashMap<>();
        final Map<String, BonePose> lastPose = new HashMap<>();
    }

    private static float lerpAngleRad(float alpha, float from, float to) {
        float diff = (to - from) % Mth.TWO_PI;
        if (diff > Mth.PI) diff -= Mth.TWO_PI;
        if (diff < -Mth.PI) diff += Mth.TWO_PI;
        return from + diff * alpha;
    }

    public RuinMechRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.18F;
        this.model = new RuinGuardModel<>(context.bakeLayer(RuinGuardModel.LAYER_LOCATION));
    }

    private static float easeInOutCubic(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 3.0F) * 0.5F;
    }

    private static float easeOutBack(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        float c1 = 1.70158F;
        float c3 = c1 + 1.0F;
        return 1.0F + c3 * (float) Math.pow(t - 1.0F, 3.0F) + c1 * (float) Math.pow(t - 1.0F, 2.0F);
    }

    private static float easeOutExpo(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t >= 1.0F ? 1.0F : 1.0F - (float) Math.pow(2.0F, -10.0F * t);
    }

    @Override
    public void render(RuinMechEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float yaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float animTicksF = entity.getAnimTick() + partialTicks;
        float currSec = animTicksF / 20.0F;
        int animId = entity.getAnimId();

        Minecraft mc = Minecraft.getInstance();
        boolean firstPersonPilot = mc.player != null
                && entity.hasPassenger(mc.player)
                && mc.options.getCameraType().isFirstPerson();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.scale(-MECH_SCALE, -MECH_SCALE, MECH_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        // Zero-lag walk clip fallback while local pilot is steering
        String clipName = entity.getBaseClipName();
        float clipSec = currSec;
        if (animId == RuinMechEntity.ANIM_SUPER_LEAP) {
            // Map 46-tick supercharged flight (coil 0..6, flight 6..31, recover 31..46) cleanly onto 38-tick mobility_leap clip
            if (animTicksF <= 6.0F) clipSec = animTicksF / 20.0F;
            else if (animTicksF <= 31.0F) clipSec = (6.0F + ((animTicksF - 6.0F) / 25.0F) * 17.0F) / 20.0F;
            else clipSec = (23.0F + Math.min(15.0F, animTicksF - 31.0F)) / 20.0F;
        }
        float liveTick = entity.tickCount + partialTicks;
        SmoothState sm = smoothStates.computeIfAbsent(entity, k -> new SmoothState());

        if (animId == RuinMechEntity.ANIM_IDLE && entity.isVehicle()
                && entity.getDeltaMovement().horizontalDistanceSqr() > 0.00035D) {
            clipName = "walk_combat";
        }
        if ("walk_combat".equals(clipName)) {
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
                if (distMoved > 2.0D) distMoved = 0.0D;
                // Geometric stance stride at MECH_SCALE 1.68 = 3.06 blk/step (2.55 blk/clip-sec);
                // 2.42D divisor gives ~5% grip margin so planted feet never slide even at 7.19 blk/s cruise.
                float distAdvance = (float) (distMoved / 2.42D);
                if (!entity.onGround()) {
                    distAdvance *= 0.30F;
                }
                float pivotFloor = dtSec * 0.85F;
                float maxAdvance = dtSec * 3.25F;
                sm.walkAnimSec += Math.min(maxAdvance, Math.max(distAdvance, pivotFloor));
                sm.lastWalkX = ex;
                sm.lastWalkZ = ez;
                sm.lastWalkLiveTick = liveTick;
            }
            clipSec = sm.walkAnimSec;
        } else {
            sm.lastWalkLiveTick = -1.0F;
            sm.hasWalkPos = false;
        }
        RuinGuardAnimations.apply(model, clipName, clipSec);

        // Upper-body turret aim lag: torso tracks pilot camera (+-38 deg) while heavy legs pivot slowly behind
        if (animId == RuinMechEntity.ANIM_IDLE || animId == RuinMechEntity.ANIM_WALK) {
            float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
            float torsoTwist = Mth.clamp(Mth.wrapDegrees(headYaw - yaw), -38.0F, 38.0F);
            ModelPart waist = model.getBone("waist");
            if (waist != null) {
                waist.yRot += torsoTwist * Mth.DEG_TO_RAD;
            }
        }

        // Procedural cockpit entry animation
        if (animId == RuinMechEntity.ANIM_ENTER_COCKPIT) {
            float p = Mth.clamp(animTicksF / 26.0F, 0.0F, 1.0F);
            float dip = Mth.sin(p * Mth.PI);
            ModelPart pelvis = model.getBone("pelvis");
            ModelPart torso = model.getBone("torso");
            if (pelvis != null) pelvis.y += dip * 6.5F;
            if (torso != null) torso.xRot += dip * 0.28F;
        }

        // 58-tick (2.9s) Closed-Core Kinetic Vortex Energy Absorption Choreography:
        // back_reactor stays SEALED; battery glides in gently like a hand feeding it -> accelerates to infinite spin ->
        // dissolves into a blazing circular energy orb surrounded by swirling air-vortex streams -> absorbs straight into core!
        float cellBlockScale = 0.0F;
        float cellPosX = 0.0F;
        float cellPosY = 0.0F;
        float cellPosZ = 18.0F;
        float spinAngleDeg = 0.0F;
        float orbAlpha = 0.0F;
        float orbRadius = 0.0F;
        float vortexAlpha = 0.0F;
        float corePulse = 0.0F;

        if (animId == RuinMechEntity.ANIM_RECHARGE_BACK) {
            // 1. Subtle steady posture brace (back_reactor & missile pods stay CLOSED and rigid)
            float env;
            if (animTicksF < 12.0F) env = easeInOutCubic(animTicksF / 12.0F);
            else if (animTicksF < 44.0F) env = 1.0F;
            else env = 1.0F - easeInOutCubic((animTicksF - 44.0F) / 14.0F);

            // Crisp power-absorption thump at t=41..50 when the energy orb collapses into the sealed core
            float recoil = 0.0F;
            if (animTicksF >= 41.0F && animTicksF < 50.0F) {
                float rp = (animTicksF - 41.0F) / 9.0F;
                recoil = Mth.sin(rp * Mth.PI * 1.5F) * (1.0F - rp) * 0.08F;
            }

            ModelPart pelvis = model.getBone("pelvis");
            ModelPart waist = model.getBone("waist");
            ModelPart torso = model.getBone("torso");

            if (pelvis != null) pelvis.y += recoil * 2.4F;
            if (waist != null) waist.xRot -= env * 0.09F - recoil * 0.35F;
            if (torso != null) torso.xRot -= env * 0.12F - recoil * 0.70F;

            // 2. Hand-in approach (t=3..22) -> hyper-spin dissolve into circular orb + air vortex (t=18..40) -> absorption (t=38..48)
            if (animTicksF >= 3.0F && animTicksF <= 48.0F) {
                // Smooth curved hand-in trajectory from rear-bottom-right into core axis
                if (animTicksF < 22.0F) {
                    float p = easeInOutCubic((animTicksF - 3.0F) / 19.0F);
                    cellPosX = Mth.lerp(p, 3.2F, 0.0F) * (1.0F - p * 0.4F);
                    cellPosY = Mth.lerp(p, 4.4F, 0.0F) - Mth.sin(p * Mth.PI) * 1.1F;
                    cellPosZ = Mth.lerp(p, 21.5F, 8.2F);
                } else if (animTicksF < 38.0F) {
                    // Gently drawn closer toward the sealed core as spin hits infinite velocity
                    float p = easeInOutCubic((animTicksF - 22.0F) / 16.0F);
                    cellPosX = 0.0F;
                    cellPosY = 0.0F;
                    cellPosZ = Mth.lerp(p, 8.2F, 5.2F);
                } else {
                    // Rapid kinetic pull right into the sealed back_reactor center
                    float p = easeOutExpo((animTicksF - 38.0F) / 8.0F);
                    cellPosX = 0.0F;
                    cellPosY = 0.0F;
                    cellPosZ = Mth.lerp(p, 5.2F, 1.35F);
                }

                // Exponentially accelerating spin ("xoay tốc độ tăng nhanh lên vô hạn")
                float spinU = Mth.clamp((animTicksF - 6.0F) / 36.0F, 0.0F, 1.0F);
                float spinU2 = spinU * spinU;
                spinAngleDeg = 60.0F * spinU + 4600.0F * spinU2 * spinU2;

                // 3D Redstone Block visible early, then shrinks & dissolves into the circular energy orb (t=22..34)
                if (animTicksF < 8.0F) {
                    cellBlockScale = Mth.lerp(easeInOutCubic((animTicksF - 3.0F) / 5.0F), 0.16F, 0.46F);
                } else if (animTicksF < 22.0F) {
                    cellBlockScale = 0.46F;
                } else if (animTicksF < 34.0F) {
                    float d = easeInOutCubic((animTicksF - 22.0F) / 12.0F);
                    cellBlockScale = Mth.lerp(d, 0.46F, 0.0F);
                } else {
                    cellBlockScale = 0.0F;
                }

                // Glowing circular energy orb swells as the cube dissolves, then collapses into the core (t=18..46)
                if (animTicksF >= 18.0F && animTicksF < 34.0F) {
                    float o = easeInOutCubic((animTicksF - 18.0F) / 16.0F);
                    orbAlpha = o;
                    orbRadius = Mth.lerp(o, 0.12F, 0.34F);
                } else if (animTicksF >= 34.0F && animTicksF < 39.0F) {
                    orbAlpha = 1.0F;
                    orbRadius = 0.34F + Mth.sin((animTicksF - 34.0F) * 3.8F) * 0.025F;
                } else if (animTicksF >= 39.0F && animTicksF <= 46.0F) {
                    float c = easeOutExpo((animTicksF - 39.0F) / 7.0F);
                    orbAlpha = 1.0F - c;
                    orbRadius = Mth.lerp(c, 0.34F, 0.03F);
                }

                // Swirling air-vortex streams ramp up with spin and collapse into the reactor
                if (animTicksF >= 14.0F && animTicksF < 32.0F) {
                    vortexAlpha = easeInOutCubic((animTicksF - 14.0F) / 18.0F);
                } else if (animTicksF >= 32.0F && animTicksF < 40.0F) {
                    vortexAlpha = 1.0F;
                } else if (animTicksF >= 40.0F && animTicksF <= 47.0F) {
                    vortexAlpha = 1.0F - easeOutExpo((animTicksF - 40.0F) / 7.0F);
                }

                // Sealed reactor surface glow pulse on absorption
                if (animTicksF >= 36.0F && animTicksF <= 50.0F) {
                    float cp = (animTicksF - 36.0F) / 14.0F;
                    corePulse = Mth.sin(cp * Mth.PI);
                }
            }
        }

        // Smooth 28-bone shortest-arc pose-snapshot cross-fade (eliminates snapping when starting/stopping walk or skills!)
        if (sm.lastClip != null && !sm.lastClip.equals(clipName) && sm.hasLastPose) {
            for (Map.Entry<String, BonePose> entry : sm.lastPose.entrySet()) {
                BonePose dst = sm.fromPose.computeIfAbsent(entry.getKey(), k -> new BonePose());
                BonePose srcPose = entry.getValue();
                dst.x = srcPose.x; dst.y = srcPose.y; dst.z = srcPose.z;
                dst.xRot = srcPose.xRot; dst.yRot = srcPose.yRot; dst.zRot = srcPose.zRot;
                dst.xScale = srcPose.xScale; dst.yScale = srcPose.yScale; dst.zScale = srcPose.zScale;
            }
            sm.blendStartTick = liveTick;
            sm.blendDurationTicks = "idle_combat".equals(clipName) ? 6.0F : 4.5F;
        }
        sm.lastClip = clipName;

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
                part.xRot = lerpAngleRad(alpha, prev.xRot, part.xRot);
                part.yRot = lerpAngleRad(alpha, prev.yRot, part.yRot);
                part.zRot = lerpAngleRad(alpha, prev.zRot, part.zRot);
                part.xScale = Mth.lerp(alpha, prev.xScale, part.xScale);
                part.yScale = Mth.lerp(alpha, prev.yScale, part.yScale);
                part.zScale = Mth.lerp(alpha, prev.zScale, part.zScale);
            }
        }
        for (String bName : model.getBoneNames()) {
            ModelPart part = model.getBone(bName);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bName, k -> new BonePose()).copyFrom(part);
            }
        }
        sm.hasLastPose = true;

        // Exact anatomical 5-part bone visibility (in RuinGuardModel, +X = shoulder_r/hip_r = robot's TRUE LEFT,
        // and -X = shoulder_l/hip_l = robot's TRUE RIGHT after Mojang's scale(-1,-1,1) + 180° Y-rot!)
        boolean hasLeftArm = entity.hasPart(RuinMechEntity.PART_LEFT_ARM);
        boolean hasRightArm = entity.hasPart(RuinMechEntity.PART_RIGHT_ARM);
        boolean hasLeftLeg = entity.hasPart(RuinMechEntity.PART_LEFT_LEG);
        boolean hasRightLeg = entity.hasPart(RuinMechEntity.PART_RIGHT_LEG);
        setBoneVisible("shoulder_r", hasLeftArm);
        setBoneVisible("shoulder_l", hasRightArm);
        setBoneVisible("hip_r", hasLeftLeg);
        setBoneVisible("hip_l", hasRightLeg);

        installAnimator.update(entity, entity.getPartsMask(), partialTicks);
        if (hasLeftArm) PartInstallAnimator.applyPush(model.getBone("shoulder_r"), installAnimator.getRemaining(entity, RuinMechEntity.PART_LEFT_ARM, partialTicks), 10.0F, -1.5F, 0.0F);
        if (hasRightArm) PartInstallAnimator.applyPush(model.getBone("shoulder_l"), installAnimator.getRemaining(entity, RuinMechEntity.PART_RIGHT_ARM, partialTicks), -10.0F, -1.5F, 0.0F);
        if (hasLeftLeg) PartInstallAnimator.applyPush(model.getBone("hip_r"), installAnimator.getRemaining(entity, RuinMechEntity.PART_LEFT_LEG, partialTicks), 7.5F, 2.5F, 0.0F);
        if (hasRightLeg) PartInstallAnimator.applyPush(model.getBone("hip_l"), installAnimator.getRemaining(entity, RuinMechEntity.PART_RIGHT_LEG, partialTicks), -7.5F, 2.5F, 0.0F);

        // Dynamic 6-tube shoulder missile warhead sync + pop-out launch animation!
        int ammo = entity.getMissileAmmo();
        for (int i = 0; i < 6; i++) {
            ModelPart tip = model.getBone("missile_tip_" + i);
            if (tip == null) continue;
            if (animId == RuinMechEntity.ANIM_MISSILE_SALVO) {
                float fireTick = 16.0F + i * 3.0F;
                if (animTicksF < fireTick) {
                    tip.visible = true;
                } else if (animTicksF < fireTick + 3.5F) {
                    // Pop upward out of the exact shoulder launch tube as it ignites!
                    tip.visible = true;
                    float pop = (animTicksF - fireTick) / 3.5F;
                    tip.y -= pop * 5.5F;
                } else {
                    tip.visible = i < ammo;
                }
            } else {
                tip.visible = i < ammo;
            }
        }

        // Unobstructed 1st-person cockpit view: skip drawing hull/torso/pods while keeping arms visible in peripheral view
        setBoneVisible("eye_assembly", !firstPersonPilot);
        setBoneVisible("back_reactor", !firstPersonPilot);
        setBoneVisible("missile_pod_l", !firstPersonPilot);
        setBoneVisible("missile_pod_r", !firstPersonPilot);
        setBoneSkipDraw("torso", firstPersonPilot);
        setBoneSkipDraw("waist", firstPersonPilot);
        setBoneSkipDraw("pelvis", firstPersonPilot);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.renderToBuffer(poseStack, vc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        if (entity.isFullyAssembled() && (entity.getEnergy() > 0.1F || (animId == RuinMechEntity.ANIM_RECHARGE_BACK && animTicksF >= 36.0F))) {
            VertexConsumer evc = bufferSource.getBuffer(RenderType.eyes(EMISSIVE));
            model.renderToBuffer(poseStack, evc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        // Render hand-in spinning 3D battery -> circular energy orb + swirling air-vortex streams into SEALED back_reactor!
        if (cellBlockScale > 0.02F || orbAlpha > 0.02F || vortexAlpha > 0.02F || corePulse > 0.02F) {
            poseStack.pushPose();
            transformToBone(poseStack, "root");
            transformToBone(poseStack, "pelvis");
            transformToBone(poseStack, "waist");
            transformToBone(poseStack, "torso");

            // Anchor at exact v15 back_reactor center: (0, -13.2/16, +10.6/16)
            poseStack.translate(0.0D, -13.2D / 16.0D, 10.6D / 16.0D);
            boolean eternal = entity.isRechargingEternal();
            VertexConsumer lvc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());

            // 1. Swirling air/energy vortex ribbons pulling from the spinning orb into the sealed back_reactor
            if (vortexAlpha > 0.02F) {
                drawVortexAirStreams(
                        lvc, poseStack.last().pose(),
                        cellPosX / 16.0F, cellPosY / 16.0F, cellPosZ / 16.0F,
                        spinAngleDeg * Mth.DEG_TO_RAD, vortexAlpha, eternal
                );
            }

            // 2. Absorption flare on the sealed back_reactor surface
            if (corePulse > 0.02F) {
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.0D, 1.55D / 16.0D);
                drawCircularEnergyOrb(lvc, poseStack.last().pose(), 0.30F * corePulse, corePulse, spinAngleDeg * Mth.DEG_TO_RAD, eternal);
                poseStack.popPose();
            }

            // 3. Real 3D Redstone/Battery Block spinning rapidly & shrinking into the orb
            if (cellBlockScale > 0.02F) {
                poseStack.pushPose();
                poseStack.translate(cellPosX / 16.0D, cellPosY / 16.0D, cellPosZ / 16.0D);
                poseStack.mulPose(Axis.ZP.rotationDegrees(spinAngleDeg));
                poseStack.mulPose(Axis.XP.rotationDegrees(spinAngleDeg * 0.42F));
                poseStack.mulPose(Axis.YP.rotationDegrees(spinAngleDeg * 0.28F));
                poseStack.scale(-cellBlockScale, -cellBlockScale, cellBlockScale);
                poseStack.translate(-0.5D, -0.5D, -0.5D);
                mc.getBlockRenderer().renderSingleBlock(
                        resolveRechargeBlockState(entity),
                        poseStack,
                        bufferSource,
                        LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY
                );
                poseStack.popPose();
            }

            // 4. Blazing circular Energy Orb (multi-layered spherical aura + spinning air halo)
            if (orbAlpha > 0.02F && orbRadius > 0.01F) {
                poseStack.pushPose();
                poseStack.translate(cellPosX / 16.0D, cellPosY / 16.0D, cellPosZ / 16.0D);
                drawCircularEnergyOrb(lvc, poseStack.last().pose(), orbRadius, orbAlpha, spinAngleDeg * Mth.DEG_TO_RAD, eternal);
                poseStack.popPose();
            }

            poseStack.popPose();
        }

        // Restore visibility flags
        setBoneVisible("shoulder_l", true);
        setBoneVisible("shoulder_r", true);
        setBoneVisible("hip_l", true);
        setBoneVisible("hip_r", true);
        setBoneVisible("eye_assembly", true);
        setBoneVisible("back_reactor", true);
        setBoneVisible("missile_pod_l", true);
        setBoneVisible("missile_pod_r", true);
        setBoneSkipDraw("torso", false);
        setBoneSkipDraw("waist", false);
        setBoneSkipDraw("pelvis", false);
        for (int i = 0; i < 6; i++) setBoneVisible("missile_tip_" + i, true);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private void transformToBone(PoseStack poseStack, String name) {
        ModelPart part = model.getBone(name);
        if (part != null) {
            part.translateAndRotate(poseStack);
        }
    }

    private void setBoneVisible(String name, boolean vis) {
        ModelPart part = model.getBone(name);
        if (part != null) part.visible = vis;
    }

    private void setBoneSkipDraw(String name, boolean skip) {
        ModelPart part = model.getBone(name);
        if (part != null) part.skipDraw = skip;
    }

    /**
     * Renders the true 3D interior of the carved rear battery bay (spanning x: [-4.4, +4.4]px,
     * y: [-3.9, +4.4]px relative to back_reactor pivot (0, -12, +11), depth z: -5.2px .. +1.0px).
     * Includes dark armored inner walls, brass slide-rails, copper/redstone conduits, and a rear charge core.
     */
    private static void drawRecessedBatteryBay(VertexConsumer vc, Matrix4f m, float openAlpha, float chargeRatio) {
        int a = (int) (Mth.clamp(openAlpha, 0.0F, 1.0F) * 255.0F);
        float x0 = -4.45F / 16.0F;
        float x1 =  4.45F / 16.0F;
        float y0 = -3.95F / 16.0F;
        float y1 =  4.45F / 16.0F;
        float zBack = -5.25F / 16.0F;
        float zFront = 1.05F / 16.0F;

        // 1. Deep rear bulkhead wall inside the carved cavity
        drawBayQuadXY(vc, m, x0, y0, x1, y1, zBack, 14, 16, 22, a);

        // 2. Four recessed 3D side walls (top, bottom, left, right) giving genuine tunnel depth
        // Top inner ceiling (y = y0)
        drawBayQuad3D(vc, m, x0, y0, zBack,  x1, y0, zBack,  x1, y0, zFront,  x0, y0, zFront,  26, 28, 34, a);
        // Bottom inner floor (y = y1)
        drawBayQuad3D(vc, m, x0, y1, zFront, x1, y1, zFront, x1, y1, zBack,   x0, y1, zBack,   22, 24, 30, a);
        // Left inner wall (x = x0)
        drawBayQuad3D(vc, m, x0, y0, zFront, x0, y0, zBack,  x0, y1, zBack,   x0, y1, zFront,  30, 32, 38, a);
        // Right inner wall (x = x1)
        drawBayQuad3D(vc, m, x1, y0, zBack,  x1, y0, zFront, x1, y1, zFront,  x1, y1, zBack,   30, 32, 38, a);

        // 3. Brass cartridge guide rails along left & right inner walls
        float ry0 = -0.055F, ry1 = 0.055F;
        drawBayQuad3D(vc, m, x0 + 0.008F, ry0, zFront, x0 + 0.008F, ry0, zBack, x0 + 0.008F, ry1, zBack, x0 + 0.008F, ry1, zFront, 178, 132, 62, a);
        drawBayQuad3D(vc, m, x1 - 0.008F, ry0, zBack,  x1 - 0.008F, ry0, zFront, x1 - 0.008F, ry1, zFront, x1 - 0.008F, ry1, zBack,  178, 132, 62, a);

        // 4. Internal copper/redstone power conduits on rear bulkhead
        float zPipe = zBack + 0.012F;
        drawBayQuadXY(vc, m, x0 + 0.03F, -0.14F, -0.08F, -0.10F, zPipe, 186, 98, 56, a);
        drawBayQuadXY(vc, m,  0.08F, -0.14F, x1 - 0.03F, -0.10F, zPipe, 186, 98, 56, a);
        drawBayQuadXY(vc, m, x0 + 0.03F,  0.10F, -0.08F,  0.14F, zPipe, 210, 48, 42, a);
        drawBayQuadXY(vc, m,  0.08F,  0.10F, x1 - 0.03F,  0.14F, zPipe, 210, 48, 42, a);

        // 5. Rear core battery cell socket + live charge level bar
        int coreR = chargeRatio > 0.01F ? (int) Mth.lerp(chargeRatio, 180, 255) : 45;
        int coreG = chargeRatio > 0.01F ? (int) Mth.lerp(chargeRatio, 40, 120) : 32;
        int coreB = chargeRatio > 0.01F ? 36 : 36;
        drawBayQuadXY(vc, m, -0.11F, -0.11F, 0.11F, 0.11F, zPipe + 0.008F, coreR, coreG, coreB, a);
        if (chargeRatio > 0.01F) {
            float barTop = Mth.lerp(chargeRatio, y1 - 0.04F, y0 + 0.04F);
            drawBayQuadXY(vc, m, -0.035F, barTop, 0.035F, y1 - 0.04F, zPipe + 0.014F, 255, 78, 52, a);
        }
    }

    private static void drawBayQuadXY(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float z, int r, int g, int b, int a) {
        drawBayQuad3D(vc, m, x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z, r, g, b, a);
    }

    private static void drawBayQuad3D(
            VertexConsumer vc, Matrix4f m,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            int r, int g, int b, int a
    ) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
    }

    private static net.minecraft.world.level.block.state.BlockState resolveRechargeBlockState(RuinMechEntity entity) {
        byte kind = entity.getRechargeKind();
        if (kind == RuinMechEntity.RECHARGE_ETERNAL && TeyvatBossesBlocks.eternalStormBatteryBlock() != null) {
            return TeyvatBossesBlocks.eternalStormBatteryBlock().defaultBlockState();
        }
        if (kind == RuinMechEntity.RECHARGE_CONDENSED && TeyvatBossesBlocks.condensedRedstoneBlock() != null) {
            return TeyvatBossesBlocks.condensedRedstoneBlock().defaultBlockState();
        }
        return Blocks.REDSTONE_BLOCK.defaultBlockState();
    }

    private static void drawSocketGlow(VertexConsumer vc, Matrix4f m, float s, boolean eternal) {
        int r1 = eternal ? 170 : 255, g1 = eternal ? 70 : 80,  b1 = eternal ? 255 : 25;
        int r2 = eternal ? 235 : 255, g2 = eternal ? 185 : 215, b2 = eternal ? 255 : 70;
        vc.vertex(m, -s, -s, 0.0F).color(r1, g1, b1, 210).endVertex();
        vc.vertex(m,  s, -s, 0.0F).color(r1, g1, b1, 210).endVertex();
        vc.vertex(m,  s,  s, 0.0F).color(r2, g2, b2, 230).endVertex();
        vc.vertex(m, -s,  s, 0.0F).color(r2, g2, b2, 230).endVertex();
    }

    private static void drawTractorBeam(VertexConsumer vc, Matrix4f m, float lenZ, float alpha, boolean eternal) {
        int a = (int) (135 * alpha);
        float w = 0.09F;
        int r1 = eternal ? 175 : 255, g1 = eternal ? 75 : 65,  b1 = eternal ? 255 : 45;
        int r2 = eternal ? 230 : 255, g2 = eternal ? 175 : 200, b2 = eternal ? 255 : 90;
        // Horizontal & vertical glowing magnetic guide rail pulling the energy block straight into the core
        vc.vertex(m, -w, 0.0F, 0.0F).color(r1, g1, b1, a).endVertex();
        vc.vertex(m,  w, 0.0F, 0.0F).color(r1, g1, b1, a).endVertex();
        vc.vertex(m,  w, 0.0F, lenZ).color(r2, g2, b2, a / 2).endVertex();
        vc.vertex(m, -w, 0.0F, lenZ).color(r2, g2, b2, a / 2).endVertex();

        vc.vertex(m, 0.0F, -w, 0.0F).color(r1, g1, b1, a).endVertex();
        vc.vertex(m, 0.0F,  w, 0.0F).color(r1, g1, b1, a).endVertex();
        vc.vertex(m, 0.0F,  w, lenZ).color(r2, g2, b2, a / 2).endVertex();
        vc.vertex(m, 0.0F, -w, lenZ).color(r2, g2, b2, a / 2).endVertex();
    }

    /**
     * Renders a luminous circular energy orb (multi-plane glowing discs + crisp outer air/energy ring)
     * formed as the spinning battery block accelerates to infinite speed and dissolves.
     */
    private static void drawCircularEnergyOrb(VertexConsumer vc, Matrix4f m, float radius, float alpha, float spinRad, boolean eternal) {
        int coreR = eternal ? 235 : 255, coreG = eternal ? 195 : 230, coreB = eternal ? 255 : 155;
        int midR  = eternal ? 175 : 255, midG  = eternal ? 85  : 95,  midB  = eternal ? 255 : 35;
        int airR  = eternal ? 215 : 255, airG  = eternal ? 225 : 210, airB  = eternal ? 255 : 175;
        int aCore = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 230.0F);
        int aMid  = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 165.0F);
        int aAir  = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 135.0F);
        int segs = 16;

        // 3 orthogonal glowing circular discs -> reads as a smooth glowing sphere from every camera angle!
        for (int plane = 0; plane < 3; plane++) {
            float rIn = radius * 0.48F;
            float rOut = radius;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs) + spinRad * (plane == 0 ? 1.0F : -0.7F);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs) + spinRad * (plane == 0 ? 1.0F : -0.7F);
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                drawOrbSector(vc, m, plane, c0, s0, c1, s1, 0.0F, rIn, coreR, coreG, coreB, aCore);
                drawOrbSector(vc, m, plane, c0, s0, c1, s1, rIn, rOut, midR, midG, midB, aMid);
            }
        }

        // Swirling outer circular wind-halo ring around the orb
        float haloIn = radius * 1.04F;
        float haloOut = radius * 1.38F;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs) - spinRad * 1.4F;
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs) - spinRad * 1.4F;
            if ((i & 1) == 0) {
                drawOrbSector(vc, m, 0, Mth.cos(a0), Mth.sin(a0), Mth.cos(a1), Mth.sin(a1), haloIn, haloOut, airR, airG, airB, aAir);
            }
        }
    }

    private static void drawOrbSector(
            VertexConsumer vc, Matrix4f m, int plane,
            float c0, float s0, float c1, float s1,
            float r0, float r1, int r, int g, int b, int a
    ) {
        float x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3;
        if (plane == 0) {
            x0 = c0 * r0; y0 = s0 * r0; z0 = 0.0F;
            x1 = c1 * r0; y1 = s1 * r0; z1 = 0.0F;
            x2 = c1 * r1; y2 = s1 * r1; z2 = 0.0F;
            x3 = c0 * r1; y3 = s0 * r1; z3 = 0.0F;
        } else if (plane == 1) {
            x0 = c0 * r0; y0 = 0.0F; z0 = s0 * r0;
            x1 = c1 * r0; y1 = 0.0F; z1 = s1 * r0;
            x2 = c1 * r1; y2 = 0.0F; z2 = s1 * r1;
            x3 = c0 * r1; y3 = 0.0F; z3 = s0 * r1;
        } else {
            x0 = 0.0F; y0 = c0 * r0; z0 = s0 * r0;
            x1 = 0.0F; y1 = c1 * r0; z1 = s1 * r0;
            x2 = 0.0F; y2 = c1 * r1; z2 = s1 * r1;
            x3 = 0.0F; y3 = c0 * r1; z3 = s0 * r1;
        }
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x0, y0, z0).color(r, g, b, a).endVertex();
    }

    /**
     * Draws 6 spiraling air/energy vortex ribbons twisting from the spinning orb straight into the sealed back_reactor.
     */
    private static void drawVortexAirStreams(
            VertexConsumer vc, Matrix4f m,
            float orbX, float orbY, float orbZ,
            float spinRad, float alpha, boolean eternal
    ) {
        int r1 = eternal ? 210 : 255, g1 = eternal ? 230 : 225, b1 = eternal ? 255 : 185;
        int r2 = eternal ? 170 : 255, g2 = eternal ? 75  : 95,  b2 = eternal ? 255 : 35;
        int aBase = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 145.0F);
        int streams = 6;
        int steps = 10;
        float zTarget = 1.4F / 16.0F;

        for (int s = 0; s < streams; s++) {
            float baseAngle = (float) (s * Math.PI * 2.0 / streams) + spinRad * 0.85F;
            float ribbonHalfW = 0.032F;
            for (int k = 0; k < steps; k++) {
                float t0 = (float) k / steps;
                float t1 = (float) (k + 1) / steps;
                float rad0 = Mth.lerp(t0, 0.42F, 0.08F);
                float rad1 = Mth.lerp(t1, 0.42F, 0.08F);
                float ang0 = baseAngle + t0 * 4.2F;
                float ang1 = baseAngle + t1 * 4.2F;

                float cx0 = Mth.lerp(t0, orbX, 0.0F);
                float cy0 = Mth.lerp(t0, orbY, 0.0F);
                float cz0 = Mth.lerp(t0, orbZ + 0.14F, zTarget);
                float cx1 = Mth.lerp(t1, orbX, 0.0F);
                float cy1 = Mth.lerp(t1, orbY, 0.0F);
                float cz1 = Mth.lerp(t1, orbZ + 0.14F, zTarget);

                float p0x = cx0 + Mth.cos(ang0) * rad0;
                float p0y = cy0 + Mth.sin(ang0) * rad0;
                float p1x = cx1 + Mth.cos(ang1) * rad1;
                float p1y = cy1 + Mth.sin(ang1) * rad1;

                float nx0 = -Mth.sin(ang0) * ribbonHalfW;
                float ny0 =  Mth.cos(ang0) * ribbonHalfW;
                float nx1 = -Mth.sin(ang1) * ribbonHalfW * 0.7F;
                float ny1 =  Mth.cos(ang1) * ribbonHalfW * 0.7F;

                int cr = (int) Mth.lerp(t0, r1, r2);
                int cg = (int) Mth.lerp(t0, g1, g2);
                int cb = (int) Mth.lerp(t0, b1, b2);
                int ca = (int) (aBase * Mth.sin(t0 * Mth.PI * 0.85F + 0.15F));

                vc.vertex(m, p0x - nx0, p0y - ny0, cz0).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p0x + nx0, p0y + ny0, cz0).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p1x + nx1, p1y + ny1, cz1).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p1x - nx1, p1y - ny1, cz1).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p1x - nx1, p1y - ny1, cz1).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p1x + nx1, p1y + ny1, cz1).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p0x + nx0, p0y + ny0, cz0).color(cr, cg, cb, ca).endVertex();
                vc.vertex(m, p0x - nx0, p0y - ny0, cz0).color(cr, cg, cb, ca).endVertex();
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RuinMechEntity entity) {
        return TEXTURE;
    }
}
