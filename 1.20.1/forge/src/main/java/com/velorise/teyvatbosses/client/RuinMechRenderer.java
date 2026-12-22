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
    private final Map<Integer, SmoothState> smoothStates = new HashMap<>();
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
        SmoothState sm = smoothStates.computeIfAbsent(entity.getId(), k -> new SmoothState());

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

        // 58-tick (2.9s) AAA Mechanical Rear-Reactor Redstone Block Reload Choreography
        float hatchOpen = 0.0F;
        float shroudOpen = 0.0F;
        float cellVisible = 0.0F;
        float cellSlideZ = 18.0F;
        float cellScale = 0.56F;
        float socketGlow = 0.0F;
        float beamAlpha = 0.0F;

        if (animId == RuinMechEntity.ANIM_RECHARGE_BACK) {
            // 1. Smooth service posture envelope: straighten torso slightly from deep dormant kneel so rear bay faces HORIZONTALLY!
            float env;
            if (animTicksF < 12.0F) env = easeInOutCubic(animTicksF / 12.0F);
            else if (animTicksF < 44.0F) env = 1.0F;
            else env = 1.0F - easeInOutCubic((animTicksF - 44.0F) / 14.0F);

            // 2. Shoulder missile shrouds slide outward on mechanical rails (8..20 open, 42..52 lock shut)
            if (animTicksF >= 8.0F && animTicksF < 20.0F) {
                shroudOpen = easeOutBack((animTicksF - 8.0F) / 12.0F);
            } else if (animTicksF >= 20.0F && animTicksF < 42.0F) {
                shroudOpen = 1.0F;
            } else if (animTicksF >= 42.0F && animTicksF < 52.0F) {
                shroudOpen = 1.0F - easeInOutCubic((animTicksF - 42.0F) / 10.0F);
            }

            // 3. Rear reactor hatch hinges WIDE UPWARD out of the battery path BEFORE the Redstone Block approaches (8..18 open, 40..49 slam shut)
            if (animTicksF >= 8.0F && animTicksF < 18.0F) {
                hatchOpen = easeOutBack((animTicksF - 8.0F) / 10.0F);
            } else if (animTicksF >= 18.0F && animTicksF < 40.0F) {
                hatchOpen = 1.0F;
            } else if (animTicksF >= 40.0F && animTicksF < 49.0F) {
                hatchOpen = 1.0F - easeOutExpo((animTicksF - 40.0F) / 9.0F);
            }

            // 4. Crisp mechanical recoil jolts at cartridge lock-in (t=36) and hatch seal (t=47)
            float recoil = 0.0F;
            if (animTicksF >= 35.0F && animTicksF < 43.0F) {
                float rp = (animTicksF - 35.0F) / 8.0F;
                recoil += Mth.sin(rp * Mth.PI * 2.0F) * (1.0F - rp) * 0.12F;
            }
            if (animTicksF >= 46.0F && animTicksF < 53.0F) {
                float sp = (animTicksF - 46.0F) / 7.0F;
                recoil += Mth.sin(sp * Mth.PI) * (1.0F - sp) * 0.06F;
            }

            ModelPart pelvis = model.getBone("pelvis");
            ModelPart waist = model.getBone("waist");
            ModelPart torso = model.getBone("torso");
            ModelPart reactor = model.getBone("back_reactor");
            ModelPart podL = model.getBone("missile_pod_l");
            ModelPart podR = model.getBone("missile_pod_r");
            ModelPart shL = model.getBone("shoulder_l");
            ModelPart shR = model.getBone("shoulder_r");

            // Level the kneeling torso slightly (-xRot) so the rear reactor bay faces straight back at eye level
            if (pelvis != null) pelvis.y += recoil * 3.5F;
            if (waist != null) waist.xRot -= env * 0.14F - recoil * 0.45F;
            if (torso != null) torso.xRot -= env * 0.20F - recoil;
            if (shL != null) shL.zRot -= env * 0.12F;
            if (shR != null) shR.zRot += env * 0.12F;

            // Slide + angle shoulder shrouds cleanly outward away from the back bay
            if (podL != null) {
                podL.x -= shroudOpen * 4.2F;
                podL.zRot -= shroudOpen * 0.48F;
                podL.yRot += shroudOpen * 0.25F;
            }
            if (podR != null) {
                podR.x += shroudOpen * 4.2F;
                podR.zRot += shroudOpen * 0.48F;
                podR.yRot -= shroudOpen * 0.25F;
            }
            // Swing hatch UPWARD (+112 deg) and tuck above the rear bay so it NEVER collides with the incoming Redstone Block!
            if (reactor != null) {
                reactor.xRot += hatchOpen * 1.95F;
                reactor.y -= hatchOpen * 4.8F;
                reactor.z += hatchOpen * 1.4F;
            }

            // 5. Large textured 3D Redstone Core Cartridge sliding horizontally into the hollowed wired chamber (t=20..38)
            socketGlow = Mth.clamp(hatchOpen, 0.0F, 1.0F);
            if (animTicksF >= 20.0F && animTicksF <= 38.0F) {
                cellVisible = 1.0F;
                if (animTicksF < 27.0F) {
                    float p = easeInOutCubic((animTicksF - 20.0F) / 7.0F);
                    cellSlideZ = Mth.lerp(p, 20.0F, 8.5F);
                    cellScale = Mth.lerp(p, 0.25F, 0.56F);
                    beamAlpha = p;
                } else if (animTicksF < 30.0F) {
                    // Magnetic lock hover right in front of open bay
                    float vib = Mth.sin((animTicksF - 26.0F) * 5.2F) * 0.30F;
                    cellSlideZ = 8.5F + vib;
                    cellScale = 0.56F;
                    beamAlpha = 1.0F;
                } else if (animTicksF < 36.0F) {
                    // Hydraulic slam deep inside the carved rear battery chamber
                    float p = easeOutExpo((animTicksF - 30.0F) / 6.0F);
                    cellSlideZ = Mth.lerp(p, 8.5F, -2.6F);
                    cellScale = Mth.lerp(p, 0.56F, 0.44F);
                    beamAlpha = 1.0F - p;
                } else {
                    cellSlideZ = -2.6F;
                    cellScale = 0.44F;
                    beamAlpha = 0.0F;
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

        // Render glowing back socket + magnetic tractor beam + REAL textured 3D Redstone Block in torso local space!
        if (socketGlow > 0.05F || cellVisible > 0.05F) {
            poseStack.pushPose();
            transformToBone(poseStack, "root");
            transformToBone(poseStack, "pelvis");
            transformToBone(poseStack, "waist");
            transformToBone(poseStack, "torso");

            // Anchor at exact back_reactor coordinates inside torso: (0, -12/16, +11/16) -> TRUE BACK!
            poseStack.translate(0.0D, -12.0D / 16.0D, 11.0D / 16.0D);

            if (socketGlow > 0.05F) {
                poseStack.pushPose();
                float chargeRatio = Mth.clamp(entity.getEnergy() / Math.max(1.0F, entity.getMaxEnergy()), 0.0F, 1.0F);
                // True 3D recessed interior chamber walls + internal power rails + live charge core inside carved torso bay
                drawRecessedBatteryBay(bufferSource.getBuffer(RenderType.debugQuads()), poseStack.last().pose(), socketGlow, chargeRatio);
                poseStack.translate(0.0D, 0.0D, -0.28D);
                drawSocketGlow(bufferSource.getBuffer(RenderType.lightning()), poseStack.last().pose(), 0.24F * socketGlow, entity.isRechargingEternal());
                poseStack.popPose();
            }

            if (beamAlpha > 0.05F) {
                drawTractorBeam(bufferSource.getBuffer(RenderType.lightning()), poseStack.last().pose(), cellSlideZ / 16.0F, beamAlpha, entity.isRechargingEternal());
            }

            if (cellVisible > 0.05F) {
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.0D, cellSlideZ / 16.0D);
                // Cancel outer Mojang scale(-MECH_SCALE, -MECH_SCALE, MECH_SCALE) with (-s, -s, +s) so determinant is +1
                // -> prevents inverted backface culling & distortion on all 6 faces of the real 3D Redstone Block!
                float spinDeg = (animTicksF < 30.0F) ? (animTicksF - 17.0F) * 6.92F : 90.0F;
                poseStack.mulPose(Axis.ZP.rotationDegrees(spinDeg));
                float uniformScale = 0.48F;
                poseStack.scale(-uniformScale, -uniformScale, uniformScale);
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

    @Override
    public ResourceLocation getTextureLocation(RuinMechEntity entity) {
        return TEXTURE;
    }
}
