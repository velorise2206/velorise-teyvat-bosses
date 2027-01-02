package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapAnimations;
import com.velorise.teyvatbosses.client.model.PrimoGeovishapModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.PrimoGeovishapEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Phase-3 AAA Genshin-grade 3D VFX renderer for {@link PrimoGeovishapEntity}:
 * <ul>
 *   <li>Dedicated normal-inflated emissive model layer ({@code LAYER_LOCATION_EMISSIVE}) for 100% zero Z-fighting.</li>
 *   <li>Canonical 1:1 scale ({@code 1.35F}) with smooth cross-faded Hermite animations.</li>
 *   <li>3D Golden Geo Crescent Slash Arcs for Left/Right Claw, Combo Slash, and 360° Whirlwind.</li>
 *   <li>3D Elemental-Infused Stone Spires + rotating 6-pointed star ground runes + elemental detonation bursts.</li>
 *   <li>Primordial Shower mouth charge orb, 18-block floor wave, and Shield-Reflect Counter Beam.</li>
 *   <li>Mouth-anchored volumetric Elemental Breath cone with pulsing plasma rings + golden Geo slam shockwaves.</li>
 * </ul>
 */
public class PrimoGeovishapRenderer extends EntityRenderer<PrimoGeovishapEntity> {
    public static final float BOSS_SCALE = 2.16F;
    private static final String[][] FOOT_CHAINS = {
            {"root", "body", "pelvis", "leg_right", "shin_right", "foot_right"},
            {"root", "body", "pelvis", "leg_left", "shin_left", "foot_left"},
            {"root", "body", "pelvis", "waist", "chest", "arm_right", "forearm_right", "paw_right"},
            {"root", "body", "pelvis", "waist", "chest", "arm_left", "forearm_left", "paw_left"}
    };
    private static final float[][][] SOLE_POINTS = {
            {{0.0F, 3.22F, -9.47F}, {0.0F, 3.22F, -2.01F}, {-5.12F, 3.22F, -5.7F}, {5.12F, 3.22F, -5.7F}},
            {{0.0F, 3.22F, -9.47F}, {0.0F, 3.22F, -2.01F}, {-5.12F, 3.22F, -5.7F}, {5.12F, 3.22F, -5.7F}},
            {{0.0F, 9.13F, -9.68F}, {0.0F, 9.13F, -4.11F}, {-6.0F, 9.13F, -6.9F}, {5.6F, 9.13F, -6.9F}},
            {{0.0F, 9.13F, -9.68F}, {0.0F, 9.13F, -4.11F}, {-5.6F, 9.13F, -6.9F}, {6.0F, 9.13F, -6.9F}}
    };

    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/primo_geovishap_boss.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/primo_geovishap_boss_emissive.png");
    private static final ResourceLocation DAMAGE_OVERHEAT_TEX = TeyvatBossesConstants.id("textures/vfx/damage_crack_overheat.png");
    private static final ResourceLocation BOSS_MUSIC_ID = TeyvatBossesConstants.id("music.primo_geovishap_theme");

    private final PrimoGeovishapModel<PrimoGeovishapEntity> model;
    private final PrimoGeovishapModel<PrimoGeovishapEntity> emissiveModel;
    private final Map<PrimoGeovishapEntity, PrimoGeovishapAnimations.BlendState> blendStates = new WeakHashMap<>();
    private final Map<PrimoGeovishapEntity, WalkStrideState> walkStates = new WeakHashMap<>();

    private static final class WalkStrideState {
        float walkPhase = 0.0F;
        float walkAmount = 0.0F;
        float lastClientSec = -1.0F;
        double lastX = 0.0D;
        double lastZ = 0.0D;
        float lastBodyYaw = 0.0F;
        boolean hasPos = false;
        float ikFL = 0.0F, ikFR = 0.0F, ikBL = 0.0F, ikBR = 0.0F;
        float ikBodyDrop = 0.0F;
        float ikPitch = 0.0F;
        float ikRoll = 0.0F;
        float lastGroundSec = -1.0F;
        int lastStaggerStartTick = -1;
        int lastHeavyHitstopKey = -1;
        int lastSlashVfxKey = -1;
        int lastStepQuarter = -1;
        final float[] tailLag = new float[4];
        float frozenClipSec = 0.0F;
        boolean wasHitstop = false;
        float smoothBreathYaw = 0.0F;
        float smoothBreathPitch = 10.0F;
        float lastBreathClientSec = -1.0F;
        float lastIdleSec = -1.0F;
        boolean hasBreathAim = false;
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(4.5F, 9.0F, 1.35F, 2);
    }

    public PrimoGeovishapRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new PrimoGeovishapModel<>(ctx.bakeLayer(PrimoGeovishapModel.LAYER_LOCATION));
        this.emissiveModel = new PrimoGeovishapModel<>(ctx.bakeLayer(PrimoGeovishapModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 4.96F;
    }

    @Override
    public void render(PrimoGeovishapEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buf, int packedLight) {
        int bossState = entity.getBossState();
        boolean primoMusic = entity.hasActiveCombatTarget()
                && (bossState == PrimoGeovishapEntity.STATE_AWAKEN
                        || bossState == PrimoGeovishapEntity.STATE_COMBAT
                        || bossState == PrimoGeovishapEntity.STATE_STAGGER);
        BossMusicManager.update(entity, BOSS_MUSIC_ID, primoMusic, () -> entity.hasActiveCombatTarget()
                && (entity.getBossState() == PrimoGeovishapEntity.STATE_AWAKEN
                        || entity.getBossState() == PrimoGeovishapEntity.STATE_COMBAT
                        || entity.getBossState() == PrimoGeovishapEntity.STATE_STAGGER));
        int animId = entity.getAnimId();
        int animTick = entity.getAnimTick();
        float clipSec = (animTick + partialTicks) / 20.0F;
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        String clip = PrimoGeovishapEntity.clipNameForAnim(animId);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        float headLookYaw = Mth.wrapDegrees(headYaw - bodyYaw);
        float headLookPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());

        float evalClipSec = clipSec;
        WalkStrideState ws = walkStates.computeIfAbsent(entity, k -> new WalkStrideState());
        // Trigger impact hitstop + pixel elemental VFX at exact server damage points
        int[] vfxRgb = entity.getInfusionRgb();
        int infHex = ((vfxRgb[0] & 0xFF) << 16) | ((vfxRgb[1] & 0xFF) << 8) | (vfxRgb[2] & 0xFF);
        net.minecraft.world.phys.Vec3 ePos = entity.position();
        float bodyRad = bodyYaw * Mth.DEG_TO_RAD;
        double fwdX = -Mth.sin(bodyRad);
        double fwdZ = Mth.cos(bodyRad);
        if (bossState == PrimoGeovishapEntity.STATE_STAGGER && animTick >= 1 && animTick <= 3) {
            int startTick = entity.tickCount - animTick;
            if (ws.lastStaggerStartTick != startTick) {
                ws.lastStaggerStartTick = startTick;
                BossCameraShake.triggerHitstop(ePos.add(0.0D, 2.5D, 0.0D), 4, 0.72F, 48.0D);
                BossWorldVfxManager.spawnRoarWave(ePos, infHex, 0xFFF2C0, 1.20F);
                BossAtmosphereManager.pulse(ePos, infHex, 0.34F, 64, 46.0D);
                BossWorldVfxManager.spawnShards(ePos.add(0.0D, 2.0D, 0.0D), infHex, 0xFFF5CC, 12, 0.34F, 0.68F, 18, true);
                BossCameraShake.triggerTremor(ePos, 0.72F, 16, 46.0D);
            }
        } else if (bossState == PrimoGeovishapEntity.STATE_COMBAT) {
            int hitstopTicks = 0;
            float hitstopPower = 0.0F;
            if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH && animTick == 48) { hitstopTicks = 3; hitstopPower = 0.66F; }
            else if (animId == PrimoGeovishapEntity.ANIM_VERTICAL_TAIL_CLEAVE && animTick == 27) { hitstopTicks = 3; hitstopPower = 0.70F; }
            else if (animId == PrimoGeovishapEntity.ANIM_REAR_TAIL_SLAM && animTick == 12) { hitstopTicks = 2; hitstopPower = 0.56F; }
            else if (animId == PrimoGeovishapEntity.ANIM_PRIMORDIAL_SHOWER && animTick == 47) { hitstopTicks = 4; hitstopPower = 0.85F; }
            else if (animId == PrimoGeovishapEntity.ANIM_PRIMEVAL_SPRING && animTick == 24) { hitstopTicks = 3; hitstopPower = 0.70F; }
            else if (animId == PrimoGeovishapEntity.ANIM_BURROW && animTick == 64) { hitstopTicks = 3; hitstopPower = 0.72F; }
            if (hitstopTicks > 0) {
                int hKey = (animId << 12) | (entity.tickCount - animTick);
                if (ws.lastHeavyHitstopKey != hKey) {
                    ws.lastHeavyHitstopKey = hKey;
                    if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH) {
                        net.minecraft.world.phys.Vec3 slamPos = ePos.add(fwdX * 2.4D, 0.0D, fwdZ * 2.4D);
                        BossCameraShake.triggerHitstop(slamPos, hitstopTicks, hitstopPower, 38.0D);
                        BossWorldVfxManager.spawnGeoQuake(slamPos, 0xF2A628, 0xFFF0B0, 1.18F);
                    } else if (animId == PrimoGeovishapEntity.ANIM_VERTICAL_TAIL_CLEAVE) {
                        net.minecraft.world.phys.Vec3 cleavePos = new net.minecraft.world.phys.Vec3(entity.getCleaveTargetX(), entity.getCleaveTargetY(), entity.getCleaveTargetZ());
                        BossCameraShake.triggerHitstop(cleavePos, hitstopTicks, hitstopPower, 40.0D);
                        BossWorldVfxManager.spawnGeoQuake(cleavePos, 0xF2A628, 0xFFF0B0, 1.25F);
                    } else if (animId == PrimoGeovishapEntity.ANIM_REAR_TAIL_SLAM) {
                        net.minecraft.world.phys.Vec3 rearPos = ePos.add(fwdX * -5.2D, 0.0D, fwdZ * -5.2D);
                        BossCameraShake.triggerHitstop(rearPos, hitstopTicks, hitstopPower, 36.0D);
                        BossWorldVfxManager.spawnGeoQuake(rearPos, 0xE89A22, 0xFFEAA0, 1.05F);
                    } else if (animId == PrimoGeovishapEntity.ANIM_PRIMORDIAL_SHOWER) {
                        BossCameraShake.triggerHitstop(ePos, hitstopTicks, hitstopPower, 46.0D);
                        BossWorldVfxManager.spawnGeoQuake(ePos, infHex, 0xFFF5CC, 1.45F);
                        BossWorldVfxManager.spawnRoarWave(ePos, infHex, 0xFFF5CC, 1.35F);
                        BossAtmosphereManager.pulse(ePos, infHex, 0.42F, 82, 50.0D);
                        String infName = entity.getInfusionElementName();
                        if ("PYRO".equalsIgnoreCase(infName)) BossWorldVfxManager.spawnPyroExplosion(ePos, 0.95F);
                        else if ("ELECTRO".equalsIgnoreCase(infName)) BossWorldVfxManager.spawnElectroStrike(ePos, 0.95F);
                        else if ("HYDRO".equalsIgnoreCase(infName)) BossWorldVfxManager.spawnHydroSplash(ePos, 0.95F);
                        else if ("CRYO".equalsIgnoreCase(infName)) BossWorldVfxManager.spawnCryoShatter(ePos, 0.95F);
                        BossCameraShake.triggerTremor(ePos, 0.85F, 22, 46.0D);
                    } else if (animId == PrimoGeovishapEntity.ANIM_PRIMEVAL_SPRING) {
                        BossCameraShake.triggerHitstop(ePos, hitstopTicks, hitstopPower, 40.0D);
                        BossWorldVfxManager.spawnGeoQuake(ePos, infHex, 0xFFF2B8, 1.25F);
                    } else if (animId == PrimoGeovishapEntity.ANIM_BURROW) {
                        BossCameraShake.triggerHitstop(ePos, hitstopTicks, hitstopPower, 42.0D);
                        BossWorldVfxManager.spawnGeoQuake(ePos, 0xE59624, 0xFFE9A0, 1.28F);
                    }
                }
            }
            // Aligned directional world-space claw slashes + forward golden shards
            int sKey = (animId << 16) | (animTick << 8) | ((entity.tickCount - animTick) & 0xFF);
            if (ws.lastSlashVfxKey != sKey) {
                net.minecraft.world.phys.Vec3 clawPos = ePos.add(fwdX * 3.6D, 1.8D, fwdZ * 3.6D);
                if (animId == PrimoGeovishapEntity.ANIM_RIGHT_CLAW && animTick == 11) {
                    ws.lastSlashVfxKey = sKey;
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.95D, bodyYaw, -110.0F, 24.0F, 0xF2A628, 0xFFF2C0, 6.6F);
                    BossWorldVfxManager.spawnShards(clawPos, 0xF2A628, 0xFFF2C0, 8, 0.28F, 0.62F, 16, true);
                } else if (animId == PrimoGeovishapEntity.ANIM_LEFT_CLAW && animTick == 11) {
                    ws.lastSlashVfxKey = sKey;
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.95D, bodyYaw, 110.0F, -24.0F, 0xF2A628, 0xFFF2C0, 6.6F);
                    BossWorldVfxManager.spawnShards(clawPos, 0xF2A628, 0xFFF2C0, 8, 0.28F, 0.62F, 16, true);
                } else if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH && animTick == 11) {
                    ws.lastSlashVfxKey = sKey;
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.95D, bodyYaw, 115.0F, -22.0F, 0xF2A628, 0xFFF2C0, 6.9F);
                    BossWorldVfxManager.spawnShards(clawPos, 0xF2A628, 0xFFF2C0, 8, 0.28F, 0.62F, 16, true);
                } else if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH && animTick == 25) {
                    ws.lastSlashVfxKey = sKey;
                    BossWorldVfxManager.spawnSlashVfx(ePos, 2.05D, bodyYaw, -115.0F, 22.0F, 0xF2A628, 0xFFF2C0, 7.1F);
                    BossWorldVfxManager.spawnShards(clawPos, 0xF2A628, 0xFFF2C0, 8, 0.28F, 0.62F, 16, true);
                }
            }
        }
        boolean isLocomotion = (animId == PrimoGeovishapEntity.ANIM_IDLE || animId == PrimoGeovishapEntity.ANIM_WALK);
        if (isLocomotion) {
            double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            if (!ws.hasPos || ws.lastClientSec < 0.0F || clientSec < ws.lastClientSec || (clientSec - ws.lastClientSec) > 0.35F) {
                ws.lastX = ex;
                ws.lastZ = ez;
                ws.lastBodyYaw = bodyYaw;
                ws.lastClientSec = clientSec;
                ws.hasPos = true;
            } else {
                float dtSec = Math.max(1.0E-4F, clientSec - ws.lastClientSec);
                double distMoved = Math.hypot(ex - ws.lastX, ez - ws.lastZ);
                float yawDelta = Math.abs(Mth.wrapDegrees(bodyYaw - ws.lastBodyYaw));
                float speedBlocksPerSec = (float) (distMoved / dtSec);
                float turnStepDrive = Mth.clamp((yawDelta / dtSec) / 70.0F, 0.0F, 0.65F);
                float targetWalkAmt = Mth.clamp(Math.max(speedBlocksPerSec / 3.2F, turnStepDrive), 0.0F, 1.0F);
                if (animId == PrimoGeovishapEntity.ANIM_WALK) {
                    targetWalkAmt = Math.max(targetWalkAmt, 0.35F);
                }
                float damp = 1.0F - (float) Math.exp(-dtSec * 7.5D);
                ws.walkAmount = Mth.lerp(damp, ws.walkAmount, targetWalkAmt);
                // Heavy 6.2-block full dragon stride synced 1:1 to the 2.0s 26-bone "walk" keyframe clip
                float walkSecStep = (float) (distMoved / 6.2D * 2.0D) + (turnStepDrive * dtSec * 0.85F);
                ws.walkPhase += walkSecStep;
                // Trigger weighty footstep camera thud on each of the 4 paw plants (0.0, 0.5, 1.0, 1.5s)
                int stepQuarter = (int) Math.floor(ws.walkPhase / 0.50F);
                if (stepQuarter != ws.lastStepQuarter && entity.onGround() && ws.walkAmount > 0.18F) {
                    ws.lastStepQuarter = stepQuarter;
                    BossCameraShake.triggerAt(entity.position(), 0.16F * ws.walkAmount, 22.0D);
                }
                ws.lastX = ex;
                ws.lastZ = ez;
                ws.lastBodyYaw = bodyYaw;
                ws.lastClientSec = clientSec;
            }
            // Drive the real 26-bone FK/IK-locked "walk" clip when moving/pivoting, cross-fading to "idle" when stopped
            if (ws.walkAmount > 0.14F) {
                clip = "walk";
                evalClipSec = ws.walkPhase;
            } else {
                clip = "idle";
                evalClipSec = clientSec;
            }
        } else {
            ws.hasPos = false;
            ws.walkAmount = Mth.lerp(0.25F, ws.walkAmount, 0.0F);
        }

        if (BossCameraShake.isHitstopActive()) {
            if (!ws.wasHitstop) {
                ws.frozenClipSec = evalClipSec;
                ws.wasHitstop = true;
            }
            evalClipSec = ws.frozenClipSec;
        } else {
            ws.wasHitstop = false;
        }
        float effectiveLookYaw = headLookYaw;
        float effectiveLookPitch = headLookPitch;
        if (animId == PrimoGeovishapEntity.ANIM_ELEMENTAL_BREATH) {
            float targetBreathYaw = entity.getBreathAimYaw();
            float targetBreathPitch = entity.getBreathAimPitch();
            if (!ws.hasBreathAim || ws.lastBreathClientSec < 0.0F || clientSec < ws.lastBreathClientSec || (clientSec - ws.lastBreathClientSec) > 0.35F) {
                ws.smoothBreathYaw = targetBreathYaw;
                ws.smoothBreathPitch = targetBreathPitch;
                ws.hasBreathAim = true;
            } else {
                float dtB = Math.max(1.0E-4F, clientSec - ws.lastBreathClientSec);
                float dampB = 1.0F - (float) Math.exp(-dtB * 18.0D);
                ws.smoothBreathYaw = Mth.rotLerp(dampB, ws.smoothBreathYaw, targetBreathYaw);
                ws.smoothBreathPitch = Mth.lerp(dampB, ws.smoothBreathPitch, targetBreathPitch);
            }
            ws.lastBreathClientSec = clientSec;
            effectiveLookYaw = Mth.clamp(Mth.wrapDegrees(ws.smoothBreathYaw - bodyYaw), -68.0F, 68.0F);
            effectiveLookPitch = Mth.clamp(ws.smoothBreathPitch, -24.0F, 42.0F);
        } else {
            ws.hasBreathAim = false;
        }
        PrimoGeovishapAnimations.BlendState blend = blendStates.computeIfAbsent(
                entity, k -> new PrimoGeovishapAnimations.BlendState());
        PrimoGeovishapAnimations.applyBlended(
                model, blend, clip, evalClipSec, clientSec, effectiveLookYaw, effectiveLookPitch,
                ws.walkPhase, isLocomotion ? ws.walkAmount : 0.0F);
        applyQuadrupedFootIK(entity, ws, animId, bodyYaw, partialTicks, clientSec);
        applyTailYawLag(entity, ws, animId);
        float dtIdle = (ws.lastIdleSec < 0.0F) ? 0.016F : Mth.clamp(clientSec - ws.lastIdleSec, 0.0F, 0.1F);
        ws.lastIdleSec = clientSec;
        float idleVarW = ws.idleVar.step(dtIdle, "idle".equals(clip) && bossState != PrimoGeovishapEntity.STATE_DORMANT);
        if (idleVarW > 0.005F) {
            if (ws.idleVar.getVariant() == 0) {
                net.minecraft.client.model.geom.ModelPart neck = model.getBone("neck");
                if (neck != null) neck.xRot += idleVarW * 0.16F;
            } else {
                net.minecraft.client.model.geom.ModelPart t1 = model.getBone("tail_1");
                if (t1 != null) t1.yRot += Mth.sin(clientSec * 8.0F) * 0.18F * idleVarW;
            }
        }
        emissiveModel.copyPoseFrom(model);

        int[] rgb = entity.getInfusionRgb();

        poseStack.pushPose();
        if (BossCameraShake.isHitstopActive()) {
            float sh = 0.095F * BossCameraShake.getHitstopIntensity();
            poseStack.translate(Mth.sin((entity.tickCount + partialTicks) * 33.0F) * sh, 0.0D, Mth.cos((entity.tickCount + partialTicks) * 29.0F) * sh);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        if (animId != PrimoGeovishapEntity.ANIM_BURROW) {
            float footSink = BossFootIK.computeFootSinkBlocks(model::getBone, FOOT_CHAINS, SOLE_POINTS, 1.501F + (-ws.ikBodyDrop));
            if (footSink > 0.002F) {
                poseStack.translate(0.0D, -Math.min(footSink, 0.90F), 0.0D);
            }
        }

        float deathDissolve = (bossState == PrimoGeovishapEntity.STATE_DEATH)
                ? BossDeathDissolveHelper.computeProgress(animTick + partialTicks, 34.0F, 71.0F)
                : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0xF2B838);
        }
        int overlay = (deathDissolve <= 0.08F && entity.hurtTime > 0)
                ? OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(true))
                : OverlayTexture.NO_OVERLAY;
        BossDeathDissolveHelper.renderModel(
                model, TEXTURE, RenderType.entityCutout(TEXTURE),
                poseStack, buf, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F, deathDissolve
        );
        boolean sleeping = (bossState == PrimoGeovishapEntity.STATE_DORMANT);

        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            boolean chargingUltimate = (animId == PrimoGeovishapEntity.ANIM_PRIMORDIAL_SHOWER
                    || animId == PrimoGeovishapEntity.ANIM_ELEMENTAL_BREATH
                    || animId == PrimoGeovishapEntity.ANIM_PRIMEVAL_SPRING
                    || animId == PrimoGeovishapEntity.ANIM_SCATTERED_ROCKS);
            float glowPulse = sleeping
                    ? (0.22F + 0.05F * Mth.sin(clientSec * 1.4F))
                    : (chargingUltimate
                        ? (0.76F + 0.14F * Mth.sin(clientSec * 14.0F))
                        : (0.48F + 0.12F * Mth.sin(clientSec * 2.6F)));
            glowPulse *= emScale;
            int er = Mth.clamp((int) (rgb[0] * glowPulse), 0, 255);
            int eg = Mth.clamp((int) (rgb[1] * glowPulse), 0, 255);
            int eb = Mth.clamp((int) (rgb[2] * glowPulse), 0, 255);
            int emColor = 0xFF000000 | (er << 16) | (eg << 8) | eb;
            emissiveModel.renderToBuffer(poseStack, buf.getBuffer(RenderType.eyes(EMISSIVE)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ((emColor >> 16) & 0xFF) / 255.0F, ((emColor >> 8) & 0xFF) / 255.0F, (emColor & 0xFF) / 255.0F, ((emColor >>> 24) & 0xFF) / 255.0F);

            // Reactive DamageCrack / Elemental Overheat fissure layer (<50% HP or Staggered)
            float hpRatio = entity.getHealth() / Math.max(1.0F, entity.getMaxHealth());
            if (!sleeping && (hpRatio < 0.50F || bossState == PrimoGeovishapEntity.STATE_STAGGER)) {
                float pulse = 0.65F + 0.35F * Mth.sin(clientSec * (bossState == PrimoGeovishapEntity.STATE_STAGGER ? 10.0F : 4.2F));
                float dmgBoost = Mth.clamp((0.60F - hpRatio) * 1.4F, 0.40F, 1.0F);
                float strength = Mth.clamp(pulse * dmgBoost * emScale, 0.0F, 1.0F);
                float rr = ((rgb[0] + 255) * 0.5F / 255.0F) * strength;
                float gg = ((rgb[1] + 178) * 0.5F / 255.0F) * strength;
                float bb = ((rgb[2] + 62) * 0.5F / 255.0F) * strength;
                poseStack.pushPose();
                poseStack.scale(1.005F, 1.005F, 1.005F);
                VertexConsumer ohVc = buf.getBuffer(RenderType.energySwirl(DAMAGE_OVERHEAT_TEX, clientSec * 0.13F, clientSec * 0.08F));
                emissiveModel.renderToBuffer(poseStack, ohVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, rr, gg, bb, 1.0F);
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        // =====================================================================
        // AAA 3D GENSHIN-FAITHFUL COMBAT VFX PASS (ALL PIXEL-ART TEXTURED)
        // =====================================================================
        boolean isDash = (bossState == PrimoGeovishapEntity.STATE_COMBAT
                && (animId == PrimoGeovishapEntity.ANIM_PRIMEVAL_SPRING || animId == PrimoGeovishapEntity.ANIM_BURROW));
        BossAfterimageHelper.record(entity, bodyYaw, isDash, 2);
        BossAfterimageHelper.renderAfterimages(entity, partialTicks, BOSS_SCALE, poseStack, buf, TEXTURE, infHex, 0.32F,
                (ps, vc, r, g, b, a) -> model.renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, a));

        // 2. Crisp red expanding warning zone during Primordial Shower / Burrow emergence
        float teleRadius = entity.getTelegraphRadius();
        if (teleRadius > 0.5F) {
            float tF = animTick + partialTicks;
            float prog = switch (animId) {
                case PrimoGeovishapEntity.ANIM_PRIMORDIAL_SHOWER -> Mth.clamp(tF / 47.0F, 0.0F, 1.0F);
                case PrimoGeovishapEntity.ANIM_BURROW -> Mth.clamp((tF - 46.0F) / 18.0F, 0.0F, 1.0F);
                default -> Mth.clamp(tF / 24.0F, 0.0F, 1.0F);
            };
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buf, 0.0D, 0.02D, 0.0D, teleRadius, prog);
        }

        // 2b. Crisp red expanding ground warning zones for Rear Tail Slam & Vertical Tail Cleave
        if (animId == PrimoGeovishapEntity.ANIM_REAR_TAIL_SLAM && animTick < 12) {
            float prog = Mth.clamp((animTick + partialTicks) / 12.0F, 0.0F, 1.0F);
            float yawRad = bodyYaw * Mth.DEG_TO_RAD;
            double bx = Math.sin(yawRad) * 5.2D;
            double bz = -Math.cos(yawRad) * 5.2D;
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buf, bx, 0.02D, bz, 5.6F, prog);
        } else if (animId == PrimoGeovishapEntity.ANIM_VERTICAL_TAIL_CLEAVE && animTick < 27) {
            float prog = Mth.clamp((animTick + partialTicks) / 27.0F, 0.0F, 1.0F);
            double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buf,
                    entity.getCleaveTargetX() - ex, entity.getCleaveTargetY() - ey + 0.02D, entity.getCleaveTargetZ() - ez,
                    5.2F, prog);
        }

        // 3. Primordial Shower: Pre-Roar Eye Glint + Textured Tsunami Wave Skirt
        if (animId == PrimoGeovishapEntity.ANIM_PRIMORDIAL_SHOWER) {
            if (animTick >= 7 && animTick <= 16) {
                float gp = Mth.clamp((animTick - 7 + partialTicks) / 9.0F, 0.0F, 1.0F);
                renderPrimoEyeGlint(poseStack, buf, bodyYaw, gp, rgb);
            }
            renderPrimordialShowerVfx(poseStack, buf, animTick, partialTicks, clientSec, bodyYaw, rgb);
        }

        // 4. Shield-Reflect Counter Beam (textured flowing beam + starburst impact flare)
        if (bossState == PrimoGeovishapEntity.STATE_STAGGER && animTick >= 1 && animTick <= 16) {
            renderShieldCounterBeam(entity, poseStack, buf, animTick, partialTicks, rgb);
        }

        // 5. Elemental Breath: Exact FK mouth-anchored UV-scrolling volumetric beam
        if (animId == PrimoGeovishapEntity.ANIM_ELEMENTAL_BREATH && animTick >= 22 && animTick <= 63) {
            Vector4f mouthOffset = computeMouthWorldOffset(model, bodyYaw);
            renderElementalBreathVfx(poseStack, buf, animTick, partialTicks, clientSec,
                    mouthOffset, ws.smoothBreathYaw, ws.smoothBreathPitch, rgb);
        }

        // 6. Textured Ground Shockwave Rings on heavy slams
        renderImpactShockwave(poseStack, buf, animId, animTick, partialTicks, bodyYaw, rgb);

        // 7. Infused Stones are now real independent 3D PrimoInfusedStoneEntity instances

        super.render(entity, entityYaw, partialTicks, poseStack, buf, packedLight);
    }

    /**
     * Heavy 4-leg ground-contact solver:
     * rate-limited per-paw height tracking (faster rise onto ledges, heavier settle down slopes)
     * plus damped torso pitch/roll, residual socket lock, counter-leveled neck, and uphill tail lift.
     */
    private void applyQuadrupedFootIK(PrimoGeovishapEntity entity, WalkStrideState ws, int animId, float bodyYaw, float partialTicks, float clientSec) {
        boolean allowIK = entity.onGround()
                && animId != PrimoGeovishapEntity.ANIM_BURROW
                && animId != PrimoGeovishapEntity.ANIM_SCATTERED_ROCKS
                && animId != PrimoGeovishapEntity.ANIM_VERTICAL_TAIL_CLEAVE
                && animId != PrimoGeovishapEntity.ANIM_DORMANT
                && animId != PrimoGeovishapEntity.ANIM_DEATH;
        float dt = (ws.lastGroundSec < 0.0F || clientSec < ws.lastGroundSec || (clientSec - ws.lastGroundSec) > 0.25F)
                ? 0.05F
                : Math.max(1.0E-4F, clientSec - ws.lastGroundSec);
        ws.lastGroundSec = clientSec;

        float tFL = 0.0F, tFR = 0.0F, tBL = 0.0F, tBR = 0.0F;
        if (allowIK) {
            double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            tFL = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw, -2.70D,  1.55D, 0.52D, 1.35F, 1.25F);
            tFR = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw,  2.70D,  1.55D, 0.52D, 1.35F, 1.25F);
            tBL = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw, -1.82D, -1.25D, 0.52D, 1.35F, 1.25F);
            tBR = BossFootIK.sampleFootFootprint(entity.level(), ex, ey, ez, bodyYaw,  1.82D, -1.25D, 0.52D, 1.35F, 1.25F);
        }
        ws.ikFL = stepPawHeight(ws.ikFL, tFL, dt);
        ws.ikFR = stepPawHeight(ws.ikFR, tFR, dt);
        ws.ikBL = stepPawHeight(ws.ikBL, tBL, dt);
        ws.ikBR = stepPawHeight(ws.ikBR, tBR, dt);

        float frontAvg = 0.5F * (ws.ikFL + ws.ikFR);
        float backAvg  = 0.5F * (ws.ikBL + ws.ikBR);
        float leftAvg  = 0.5F * (ws.ikFL + ws.ikBL);
        float rightAvg = 0.5F * (ws.ikFR + ws.ikBR);
        float avgFoot  = 0.25F * (ws.ikFL + ws.ikFR + ws.ikBL + ws.ikBR);
        float minFoot  = Math.min(Math.min(ws.ikFL, ws.ikFR), Math.min(ws.ikBL, ws.ikBR));

        // Model space: -Z = forward, +X = right, +Y = down -> negative xRot lifts front UP; negative zRot lifts right UP
        float targetPitch = allowIK ? Mth.clamp((float) Math.atan2(backAvg - frontAvg, 2.80D), -0.34F, 0.34F) : 0.0F;
        float targetRoll  = allowIK ? Mth.clamp((float) Math.atan2(leftAvg - rightAvg, 4.00D), -0.24F, 0.24F) : 0.0F;
        // Anchor body near lowest supported paw so grounded paws never hover on drops
        float targetDrop  = allowIK ? Mth.clamp(minFoot * 0.65F + avgFoot * 0.35F, -0.85F, 0.60F) : 0.0F;

        float bodyAlpha = 1.0F - (float) Math.exp(-dt * 9.0F);
        ws.ikPitch = Mth.lerp(bodyAlpha, ws.ikPitch, targetPitch);
        ws.ikRoll  = Mth.lerp(bodyAlpha, ws.ikRoll, targetRoll);
        ws.ikBodyDrop = Mth.lerp(bodyAlpha, ws.ikBodyDrop, targetDrop);

        if (Math.abs(ws.ikFL) < 0.01F && Math.abs(ws.ikFR) < 0.01F
                && Math.abs(ws.ikBL) < 0.01F && Math.abs(ws.ikBR) < 0.01F
                && Math.abs(ws.ikPitch) < 0.005F && Math.abs(ws.ikRoll) < 0.005F) {
            return;
        }

        float pxPerBlock = 16.0F / BOSS_SCALE;
        net.minecraft.client.model.geom.ModelPart body = model.getBone("body");
        if (body != null) {
            body.y += (-ws.ikBodyDrop) * pxPerBlock;
            body.xRot += ws.ikPitch;
            body.zRot += ws.ikRoll;
        }
        // Counter-level neck so head maintains natural gaze on hills
        net.minecraft.client.model.geom.ModelPart neck = model.getBone("neck");
        if (neck != null) {
            neck.xRot -= ws.ikPitch * 0.42F;
        }
        // Elevate tail base uphill so heavy lotus tail clears slopes cleanly
        net.minecraft.client.model.geom.ModelPart tail1 = model.getBone("tail_1");
        if (tail1 != null && ws.ikPitch > 0.01F) {
            tail1.xRot -= ws.ikPitch * 0.48F;
        }

        float sinP = Mth.sin(ws.ikPitch);
        float sinR = Mth.sin(ws.ikRoll);
        float planeFL = ws.ikBodyDrop + (-1.45F * sinP) + ( 2.28F * sinR);
        float planeFR = ws.ikBodyDrop + (-1.45F * sinP) + (-2.28F * sinR);
        float planeBL = ws.ikBodyDrop + ( 1.35F * sinP) + ( 1.75F * sinR);
        float planeBR = ws.ikBodyDrop + ( 1.35F * sinP) + (-1.75F * sinR);

        float[] solve = new float[2];
        applyGroundedLimbResidual("arm_left",  "forearm_left",  "paw_left",   ws.ikFL - planeFL, 1.55F, 1.52F, solve);
        applyGroundedLimbResidual("arm_right", "forearm_right", "paw_right",  ws.ikFR - planeFR, 1.55F, 1.52F, solve);
        applyGroundedLimbResidual("leg_left",  "shin_left",     "foot_left",  ws.ikBL - planeBL, 1.15F, 1.32F, solve);
        applyGroundedLimbResidual("leg_right", "shin_right",    "foot_right", ws.ikBR - planeBR, 1.15F, 1.32F, solve);
    }

    private static float stepPawHeight(float current, float target, float dt) {
        float rate = target > current ? 4.0F : 2.8F;
        float maxStep = rate * dt;
        float delta = target - current;
        if (Math.abs(delta) <= maxStep) return target;
        return current + Math.signum(delta) * maxStep;
    }

    /** Pure rotational 2-bone IK + wrist/ankle counter-leveling (never detaches shoulder/hip sockets). */
    private void applyGroundedLimbResidual(String upperName, String lowerName, String pawName, float residualBlocks, float upperLen, float lowerLen, float[] solve) {
        if (Math.abs(residualBlocks) <= 0.02F) return;
        float clamped = Mth.clamp(residualBlocks, -0.45F, 0.80F);
        net.minecraft.client.model.geom.ModelPart upper = model.getBone(upperName);
        net.minecraft.client.model.geom.ModelPart lower = model.getBone(lowerName);
        net.minecraft.client.model.geom.ModelPart paw = model.getBone(pawName);
        if (clamped > 0.02F) {
            BossFootIK.solveTwoBoneLift(clamped * 0.72F, upperLen, lowerLen, solve);
            if (upper != null) upper.xRot -= solve[0];
            if (lower != null) lower.xRot += solve[1];
            if (paw != null) paw.xRot += (solve[0] - solve[1]);
        } else if (clamped < -0.02F) {
            float ext = Mth.clamp(-clamped * 0.28F, 0.0F, 0.22F);
            if (upper != null) upper.xRot += ext * 0.55F;
            if (lower != null) lower.xRot -= ext * 0.75F;
            if (paw != null) paw.xRot += ext * 0.20F;
        }
    }

    /**
     * Cascading multi-segment inertial yaw chain:
     * each tail segment follows the previous segment with progressive damping so turning sends a
     * fluid traveling S-wave down tail_1 -> tail_2 -> tail_3 -> tail_4.
     */
    private void applyTailYawLag(PrimoGeovishapEntity entity, WalkStrideState ws, int animId) {
        boolean active = animId != PrimoGeovishapEntity.ANIM_DORMANT && animId != PrimoGeovishapEntity.ANIM_DEATH;
        float yawDeltaDeg = active ? Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO) : 0.0F;
        float baseTarget = Mth.clamp(-yawDeltaDeg * 0.036F, -0.38F, 0.38F);
        ws.tailLag[0] = Mth.lerp(0.24F, ws.tailLag[0], baseTarget);
        ws.tailLag[1] = Mth.lerp(0.19F, ws.tailLag[1], ws.tailLag[0] * 1.15F);
        ws.tailLag[2] = Mth.lerp(0.15F, ws.tailLag[2], ws.tailLag[1] * 1.12F);
        ws.tailLag[3] = Mth.lerp(0.12F, ws.tailLag[3], ws.tailLag[2] * 1.10F);

        String[] tails = {"tail_1", "tail_2", "tail_3", "tail_4"};
        float[] weights = {0.42F, 0.56F, 0.68F, 0.80F};
        for (int i = 0; i < tails.length; i++) {
            if (Math.abs(ws.tailLag[i]) < 0.002F) continue;
            net.minecraft.client.model.geom.ModelPart t = model.getBone(tails[i]);
            if (t != null) t.yRot += ws.tailLag[i] * weights[i];
        }
        // Subtle counter-leading neck anticipation when turning
        if (active && Math.abs(ws.tailLag[0]) > 0.003F) {
            net.minecraft.client.model.geom.ModelPart neck = model.getBone("neck");
            if (neck != null) neck.yRot -= ws.tailLag[0] * 0.28F;
        }
    }

    private static void renderPrimoEyeGlint(PoseStack poseStack, MultiBufferSource buf, float bodyYaw, float progress, int[] rgb) {
        float env = Mth.sin(progress * Mth.PI);
        if (env <= 0.02F) return;
        float rad = bodyYaw * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(rad) * 2.45D;
        double fz = Mth.cos(rad) * 2.45D;
        VertexConsumer flareVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.FLARE_STAR_TEX));
        GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, fx * 2.0D, 2.75D * 2.0D, fz * 2.0D,
                0.75F + 2.0F * env, progress * 90.0F, rgb[0], rgb[1], rgb[2], (int) (245 * env));
    }

    private static void renderGoldenSlashVfx(PoseStack poseStack, VertexConsumer lvc, int animId, int animTick, float partialTicks, float bodyYaw) {
        if (animId == PrimoGeovishapEntity.ANIM_RIGHT_CLAW && animTick >= 10 && animTick <= 17) {
            float raw = Mth.clamp((animTick - 10 + partialTicks) / 7.0F, 0.0F, 1.0F);
            float p = 1.0F - (1.0F - raw) * (1.0F - raw);
            drawSlashArc(poseStack, lvc, bodyYaw, 1.95F, 6.6F, 92.0F, -72.0F, p, 24.0F);
        } else if (animId == PrimoGeovishapEntity.ANIM_LEFT_CLAW) {
            if (animTick >= 10 && animTick <= 17) {
                float raw = Mth.clamp((animTick - 10 + partialTicks) / 7.0F, 0.0F, 1.0F);
                float p = 1.0F - (1.0F - raw) * (1.0F - raw);
                drawSlashArc(poseStack, lvc, bodyYaw, 1.95F, 6.6F, -92.0F, 72.0F, p, -24.0F);
            } else if (animTick >= 24 && animTick <= 31) {
                // Hit 2: upward-diagonal rip-up slash synced to 1.42s (tick 28) ground rupture!
                float raw = Mth.clamp((animTick - 24 + partialTicks) / 7.0F, 0.0F, 1.0F);
                float p = 1.0F - (1.0F - raw) * (1.0F - raw);
                drawSlashArc(poseStack, lvc, bodyYaw, 1.55F, 6.2F, -64.0F, 82.0F, p, -42.0F);
            }
        } else if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH) {
            if (animTick >= 10 && animTick <= 17) {
                float raw = Mth.clamp((animTick - 10 + partialTicks) / 7.0F, 0.0F, 1.0F);
                float p = 1.0F - (1.0F - raw) * (1.0F - raw);
                drawSlashArc(poseStack, lvc, bodyYaw, 1.95F, 6.9F, -96.0F, 76.0F, p, -22.0F);
            } else if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH && animTick >= 24 && animTick <= 31) {
                float raw = Mth.clamp((animTick - 24 + partialTicks) / 7.0F, 0.0F, 1.0F);
                float p = 1.0F - (1.0F - raw) * (1.0F - raw);
                drawSlashArc(poseStack, lvc, bodyYaw, 2.05F, 7.1F, 96.0F, -76.0F, p, 22.0F);
            }
        } else if (animId == PrimoGeovishapEntity.ANIM_WHIRLWIND && animTick >= 11 && animTick <= 24) {
            // Synced 1:1 with body.yRot 360-deg spin (0.52s..1.16s = tick 11..24)
            float p = Mth.clamp((animTick - 11 + partialTicks) / 13.0F, 0.0F, 1.0F);
            float fade = (p < 0.15F) ? (p / 0.15F) : (1.0F - (p - 0.15F) / 0.85F * 0.78F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 1.35D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw + p * 410.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(10.0F));
            Matrix4f mat = poseStack.last().pose();
            drawArcRibbon(lvc, mat, 3.4F, 7.8F, 0.0F, 265.0F, 34, 255, 175, 45, (int) (195 * fade));
            drawArcRibbon(lvc, mat, 6.2F, 8.0F, 12.0F, 265.0F, 34, 255, 245, 195, (int) (235 * fade));
            drawVerticalArcBevel(lvc, mat, 7.4F, 0.55F, 12.0F, 265.0F, 28, 255, 220, 120, (int) (170 * fade));
            poseStack.popPose();
        }
    }

    /**
     * 3D Tilted, Double-Sided, Multi-Layer Golden Geo Crescent Slash (matches Genshin's bold golden-amber arcs
     * and stays clearly visible at player eye level instead of collapsing to a flat 1px horizontal line).
     */
    private static void drawSlashArc(PoseStack poseStack, VertexConsumer lvc, float bodyYaw, float yHeight, float radius,
                                     float startDeg, float endDeg, float progress, float tiltDeg) {
        float fade = (progress < 0.22F) ? (progress / 0.22F) : (1.0F - (progress - 0.22F) / 0.78F);
        int alpha = Mth.clamp((int) (230 * fade), 0, 255);
        if (alpha <= 10) return;
        float curEnd = Mth.lerp(progress, startDeg, endDeg);
        float curStart = Mth.lerp(Math.max(0.0F, progress - 0.52F), startDeg, endDeg);
        poseStack.pushPose();
        poseStack.translate(0.0D, yHeight, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        // Pitch forward 20 deg + diagonal roll so the crescent face is always boldly visible from player eye-level!
        poseStack.mulPose(Axis.XP.rotationDegrees(20.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltDeg));
        Matrix4f mat = poseStack.last().pose();
        // Layer 1: Wide deep-amber Geo aura trail
        drawArcRibbon(lvc, mat, radius * 0.42F, radius * 1.02F, curStart, curEnd, 24, 255, 155, 25, (int) (alpha * 0.85F));
        // Layer 2: Mid vivid golden Geo crescent body
        drawArcRibbon(lvc, mat, radius * 0.64F, radius * 1.05F, curStart, curEnd, 24, 255, 210, 70, alpha);
        // Layer 3: Blazing cream-white leading razor edge
        drawArcRibbon(lvc, mat, radius * 0.88F, radius * 1.08F, curStart, curEnd, 24, 255, 252, 220, Math.min(255, alpha + 25));
        // Layer 4: Vertical 3D bevel wall along outer edge for true volumetric slash thickness
        drawVerticalArcBevel(lvc, mat, radius * 0.98F, 0.52F, curStart, curEnd, 20, 255, 225, 115, (int) (alpha * 0.75F));
        poseStack.popPose();
    }

    private static void drawArcRibbon(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, float deg0, float deg1,
                                      int segs, int r, int g, int b, int a) {
        for (int i = 0; i < segs; i++) {
            float f0 = i / (float) segs;
            float f1 = (i + 1) / (float) segs;
            float a0 = Mth.lerp(f0, deg0, deg1) * Mth.DEG_TO_RAD;
            float a1 = Mth.lerp(f1, deg0, deg1) * Mth.DEG_TO_RAD;
            int al0 = (int) (a * Mth.sin(f0 * Mth.PI));
            int al1 = (int) (a * Mth.sin(f1 * Mth.PI));
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            // Front face
            vc.vertex(mat, x0 * rIn, 0.0F, z0 * rIn).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x0 * rOut, 0.0F, z0 * rOut).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x1 * rOut, 0.0F, z1 * rOut).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x1 * rIn, 0.0F, z1 * rIn).color(r, g, b, 0).endVertex();
            // Back face (double-sided so slash never vanishes from below/above!)
            vc.vertex(mat, x1 * rIn, 0.0F, z1 * rIn).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x1 * rOut, 0.0F, z1 * rOut).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x0 * rOut, 0.0F, z0 * rOut).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x0 * rIn, 0.0F, z0 * rIn).color(r, g, b, 0).endVertex();
        }
    }

    private static void drawVerticalArcBevel(VertexConsumer vc, Matrix4f mat, float radius, float halfHeight,
                                             float deg0, float deg1, int segs, int r, int g, int b, int a) {
        if (a <= 5) return;
        for (int i = 0; i < segs; i++) {
            float f0 = i / (float) segs;
            float f1 = (i + 1) / (float) segs;
            float a0 = Mth.lerp(f0, deg0, deg1) * Mth.DEG_TO_RAD;
            float a1 = Mth.lerp(f1, deg0, deg1) * Mth.DEG_TO_RAD;
            int al0 = (int) (a * Mth.sin(f0 * Mth.PI));
            int al1 = (int) (a * Mth.sin(f1 * Mth.PI));
            float x0 = Mth.sin(a0) * radius, z0 = -Mth.cos(a0) * radius;
            float x1 = Mth.sin(a1) * radius, z1 = -Mth.cos(a1) * radius;
            // Outer face
            vc.vertex(mat, x0, -halfHeight, z0).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x0, 0.0F, z0).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x1, 0.0F, z1).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x1, -halfHeight, z1).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x0, 0.0F, z0).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x0, halfHeight, z0).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x1, halfHeight, z1).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x1, 0.0F, z1).color(r, g, b, al1).endVertex();
            // Inner face (double-sided)
            vc.vertex(mat, x1, -halfHeight, z1).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x1, 0.0F, z1).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x0, 0.0F, z0).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x0, -halfHeight, z0).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x1, 0.0F, z1).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x1, halfHeight, z1).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x0, halfHeight, z0).color(r, g, b, 0).endVertex();
            vc.vertex(mat, x0, 0.0F, z0).color(r, g, b, al0).endVertex();
        }
    }

    /**
     * Genshin-faithful Primordial Shower VFX (1.mp4 00:35–00:38 &amp; 2.mp4 00:20–00:23):
     * <ul>
     *   <li>Charge (tick 6..46): 3 contracting elemental suction rings pulling energy INWARD along the floor
     *       + soft glowing ground aura (ZERO giant blocky octahedron or sky beacon pillar!).</li>
     *   <li>Release (tick 47..68): Massive multi-layer flat elemental tsunami floor wave + 12 radial ground
     *       surge blades tearing outward across the 18m arena floor!</li>
     * </ul>
     */
    private static void renderPrimordialShowerVfx(PoseStack poseStack, MultiBufferSource buf, int animTick,
                                                  float partialTicks, float clientSec, float bodyYaw, int[] rgb) {
        int lr = Math.min(255, rgb[0] + 65);
        int lg = Math.min(255, rgb[1] + 65);
        int lb = Math.min(255, rgb[2] + 65);
        if (animTick >= 47 && animTick <= 68) {
            float p = Mth.clamp((animTick - 47 + partialTicks) / 21.0F, 0.0F, 1.0F);
            float ease = 1.0F - (1.0F - p) * (1.0F - p);
            float waveR = 2.2F + ease * 16.5F;
            int alpha = (int) (240 * (1.0F - p));
            Matrix4f mat = poseStack.last().pose();
            VertexConsumer swVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
            GenshinVfxHelper.drawTexturedFlatRing(swVc, mat, 0.14F, waveR, clientSec * 0.6F, rgb[0], rgb[1], rgb[2], alpha);
            GenshinVfxHelper.drawTexturedFlatRing(swVc, mat, 0.22F, waveR * 0.88F, -clientSec * 0.8F, lr, lg, lb, alpha);
            VertexConsumer skirtVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.12D, 0.0D,
                    waveR * 0.82F, waveR * 0.98F, 1.95F * (1.0F - p * 0.50F),
                    5.0F, p * 0.55F, lr, lg, lb, (int) (220 * (1.0F - p)), 36);
        }
    }

    private static void renderShieldCounterBeam(PrimoGeovishapEntity entity, PoseStack poseStack, MultiBufferSource buf,
                                                int animTick, float partialTicks, int[] rgb) {
        CompoundTag cTag = entity.getCounterBeamTag();
        if (!cTag.contains("dx")) return;
        float dx = cTag.getFloat("dx");
        float dy = cTag.getFloat("dy");
        float dz = cTag.getFloat("dz");
        float p = Mth.clamp((animTick - 1 + partialTicks) / 15.0F, 0.0F, 1.0F);
        int alpha = (int) (240 * (1.0F - p));
        if (alpha <= 10) return;

        float w = 0.65F * (1.0F - p * 0.45F);
        VertexConsumer beamVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc,
                new Vec3(dx, dy + 1.0D, dz), new Vec3(0.0D, 2.2D, 0.0D), w, -p * 3.5F,
                rgb[0], rgb[1], rgb[2], alpha);
        GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc,
                new Vec3(dx, dy + 1.0D, dz), new Vec3(0.0D, 2.2D, 0.0D), w * 0.48F, -p * 5.0F,
                255, 255, 255, Math.min(255, alpha + 15));
        VertexConsumer flareVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.FLARE_STAR_TEX));
        GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.2D, 0.0D,
                1.6F + p * 2.4F, p * 120.0F, 255, 240, 180, (int) (220 * (1.0F - p)));
    }

    /**
     * Genshin-faithful Elemental Breath torrent (1.mp4 00:40-00:46 &amp; 2.mp4 00:00-00:02):
     * <ul>
     *   <li>8-segment undulating volumetric elemental stream (3 layered depth shells with traveling fluid ripples).</li>
     *   <li>3 twisting helical vortex energy ribbons spiraling rapidly from open jaws to ground-impact mist.</li>
     *   <li>Soft radial mouth-throat swirl + billowing ground-contact splash flare (zero blocky octahedron!).</li>
     * </ul>
     */
    private static void mulModelPart(Matrix4f mat, net.minecraft.client.model.geom.ModelPart part) {
        if (part == null) return;
        mat.translate(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
        if (part.zRot != 0.0F) mat.rotateZ(part.zRot);
        if (part.yRot != 0.0F) mat.rotateY(part.yRot);
        if (part.xRot != 0.0F) mat.rotateX(part.xRot);
    }

    /** Exact Forward-Kinematics world offset of the open mouth throat/snout center from the live posed model. */
    private static Vector4f computeMouthWorldOffset(PrimoGeovishapModel<?> model, float bodyYaw) {
        Matrix4f m = new Matrix4f();
        m.rotateY((180.0F - bodyYaw) * Mth.DEG_TO_RAD);
        m.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        m.translate(0.0F, -1.501F, 0.0F);
        mulModelPart(m, model.getBone("root"));
        mulModelPart(m, model.getBone("body"));
        mulModelPart(m, model.getBone("pelvis"));
        mulModelPart(m, model.getBone("waist"));
        mulModelPart(m, model.getBone("chest"));
        mulModelPart(m, model.getBone("neck"));
        mulModelPart(m, model.getBone("neck_upper"));
        mulModelPart(m, model.getBone("head"));
        // Dead-center between upper snout and open lower jaw on v6.1 model
        return new Vector4f(0.0F, 2.2F / 16.0F, -10.2F / 16.0F, 1.0F).mul(m);
    }

    private static void renderElementalBreathVfx(PoseStack poseStack, MultiBufferSource buf, int animTick,
                                                 float partialTicks, float clientSec,
                                                 Vector4f mouthOffset, float breathYaw, float breathPitch, int[] rgb) {
        float progress = Mth.clamp((animTick - 22 + partialTicks) / 40.0F, 0.0F, 1.0F);
        float fade = (progress < 0.08F) ? (progress / 0.08F) : (progress > 0.90F ? (1.0F - progress) / 0.10F : 1.0F);
        poseStack.pushPose();
        poseStack.translate(mouthOffset.x, mouthOffset.y, mouthOffset.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - breathYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-breathPitch));
        Matrix4f mat = poseStack.last().pose();

        int lr = Math.min(255, rgb[0] + 65);
        int lg = Math.min(255, rgb[1] + 65);
        int lb = Math.min(255, rgb[2] + 65);

        VertexConsumer beamVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        drawUndulatingBreathStream(beamVc, mat, 0.05F, 15.2F, 0.42F, 2.95F, 10, 18, clientSec, 0.15F, rgb[0], rgb[1], rgb[2], (int) (125 * fade));
        drawUndulatingBreathStream(beamVc, mat, 0.08F, 14.6F, 0.28F, 1.90F, 10, 16, clientSec * 1.15F, 0.12F, lr, lg, lb, (int) (185 * fade));
        drawUndulatingBreathStream(beamVc, mat, 0.12F, 13.8F, 0.18F, 1.02F, 10, 14, clientSec * 1.32F, 0.09F, 230, 248, 255, (int) (215 * fade));
        drawUndulatingBreathStream(beamVc, mat, 0.16F, 12.6F, 0.10F, 0.46F, 8, 12, clientSec * 1.50F, 0.07F, 255, 255, 255, (int) (240 * fade));

        VertexConsumer trailVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        drawHelicalBreathRibbons(trailVc, mat, 0.10F, 14.5F, 0.34F, 2.35F, 20, clientSec, rgb[0], rgb[1], rgb[2], (int) (195 * fade));
        drawHelicalBreathRibbons(trailVc, mat, 0.15F, 13.8F, 0.20F, 1.48F, 18, -clientSec * 0.85F, lr, lg, lb, (int) (175 * fade));
        poseStack.popPose();
    }

    private static void drawUndulatingBreathStream(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd,
                                                   float rStart, float rEnd, int lenSegs, int radSegs,
                                                   float timeSec, float rippleAmp, int r, int g, int b, int maxAlpha) {
        if (maxAlpha <= 5) return;
        for (int s = 0; s < lenSegs; s++) {
            float u0 = s / (float) lenSegs;
            float u1 = (s + 1) / (float) lenSegs;
            float z0 = -Mth.lerp(u0, zStart, zEnd);
            float z1 = -Mth.lerp(u1, zStart, zEnd);
            float wave0 = 1.0F + rippleAmp * Mth.sin(u0 * 11.0F - timeSec * 22.0F);
            float wave1 = 1.0F + rippleAmp * Mth.sin(u1 * 11.0F - timeSec * 22.0F);
            float r0 = Mth.lerp(u0 * u0 * 0.35F + u0 * 0.65F, rStart, rEnd) * wave0;
            float r1 = Mth.lerp(u1 * u1 * 0.35F + u1 * 0.65F, rStart, rEnd) * wave1;
            float env0 = (u0 < 0.12F ? (u0 / 0.12F) : 1.0F) * (1.0F - u0 * u0);
            float env1 = (u1 < 0.12F ? (u1 / 0.12F) : 1.0F) * (1.0F - u1 * u1);
            int a0 = Mth.clamp((int) (maxAlpha * env0), 0, 255);
            int a1 = Mth.clamp((int) (maxAlpha * env1), 0, 255);
            float tv0 = u0 * 3.0F - timeSec * 4.0F;
            float tv1 = u1 * 3.0F - timeSec * 4.0F;
            for (int i = 0; i < radSegs; i++) {
                float ang0 = (float) (Math.PI * 2.0D * i / radSegs);
                float ang1 = (float) (Math.PI * 2.0D * (i + 1) / radSegs);
                float tu0 = (float) i / radSegs * 2.0F;
                float tu1 = (float) (i + 1) / radSegs * 2.0F;
                float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
                float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * r0, s0 * r0, z0, tu0, tv0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * r0, s1 * r0, z0, tu1, tv0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * r1, s1 * r1, z1, tu1, tv1, r, g, b, a1);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * r1, s0 * r1, z1, tu0, tv1, r, g, b, a1);
            }
        }
    }

    private static void drawHelicalBreathRibbons(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd,
                                                 float rStart, float rEnd, int segs, float timeSec,
                                                 int r, int g, int b, int maxAlpha) {
        if (maxAlpha <= 5) return;
        for (int strand = 0; strand < 3; strand++) {
            float phase = strand * (Mth.TWO_PI / 3.0F);
            for (int i = 0; i < segs; i++) {
                float u0 = i / (float) segs;
                float u1 = (i + 1) / (float) segs;
                float z0 = -Mth.lerp(u0, zStart, zEnd);
                float z1 = -Mth.lerp(u1, zStart, zEnd);
                float rad0 = Mth.lerp(u0, rStart, rEnd);
                float rad1 = Mth.lerp(u1, rStart, rEnd);
                float ang0 = phase + u0 * 9.5F - timeSec * 16.0F;
                float ang1 = phase + u1 * 9.5F - timeSec * 16.0F;
                float w0 = 0.24F + u0 * 0.45F;
                float w1 = 0.24F + u1 * 0.45F;
                int a0 = Mth.clamp((int) (maxAlpha * Mth.sin(u0 * Mth.PI)), 0, 255);
                int a1 = Mth.clamp((int) (maxAlpha * Mth.sin(u1 * Mth.PI)), 0, 255);

                float x0a = Mth.cos(ang0) * rad0, y0a = Mth.sin(ang0) * rad0;
                float x0b = Mth.cos(ang0 + w0) * rad0, y0b = Mth.sin(ang0 + w0) * rad0;
                float x1a = Mth.cos(ang1) * rad1, y1a = Mth.sin(ang1) * rad1;
                float x1b = Mth.cos(ang1 + w1) * rad1, y1b = Mth.sin(ang1 + w1) * rad1;

                GenshinVfxHelper.vfxVertex(vc, mat, x0a, y0a, z0, u0, 0.0F, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, x0b, y0b, z0, u0, 1.0F, 255, 255, 255, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, x1b, y1b, z1, u1, 1.0F, 255, 255, 255, a1);
                GenshinVfxHelper.vfxVertex(vc, mat, x1a, y1a, z1, u1, 0.0F, r, g, b, a1);
            }
        }
    }

    private static void renderImpactShockwave(PoseStack poseStack, MultiBufferSource buf, int animId, int animTick, float partialTicks, float bodyYaw, int[] rgb) {
        int start = -1;
        float maxR = 9.0F;
        boolean goldenGeo = true;
        double fwdOffset = 0.0D;
        if (animId == PrimoGeovishapEntity.ANIM_COMBO_SLASH && animTick >= 47 && animTick <= 62) {
            start = 47; maxR = 9.8F;
        } else if (animId == PrimoGeovishapEntity.ANIM_BURROW && animTick >= 64 && animTick <= 79) {
            start = 64; maxR = 10.2F;
        } else if (animId == PrimoGeovishapEntity.ANIM_PRIMEVAL_SPRING && animTick >= 24 && animTick <= 39) {
            start = 24; maxR = 10.5F; goldenGeo = false;
        } else if (animId == PrimoGeovishapEntity.ANIM_REAR_TAIL_SLAM && animTick >= 12 && animTick <= 26) {
            start = 18; maxR = 6.2F; fwdOffset = -5.2D;
        } else if (animId == PrimoGeovishapEntity.ANIM_VERTICAL_TAIL_CLEAVE && animTick >= 27 && animTick <= 42) {
            start = 25; maxR = 7.4F; fwdOffset = 5.6D;
        }
        if (start < 0) return;
        float p = Mth.clamp((animTick - start + partialTicks) / 15.0F, 0.0F, 1.0F);
        float ease = 1.0F - (1.0F - p) * (1.0F - p);
        float r = 1.4F + ease * (maxR - 1.4F);
        int a = (int) (235 * (1.0F - p));
        if (a <= 10) return;
        int cr = goldenGeo ? 255 : rgb[0];
        int cg = goldenGeo ? 205 : rgb[1];
        int cb = goldenGeo ? 75  : rgb[2];
        poseStack.pushPose();
        if (Math.abs(fwdOffset) > 0.01D) {
            double rad = Math.toRadians(bodyYaw);
            poseStack.translate(-Math.sin(rad) * fwdOffset, 0.0D, Math.cos(rad) * fwdOffset);
        }
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer swVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
        GenshinVfxHelper.drawTexturedFlatRing(swVc, mat, 0.14F, r, p * 0.6F, cr, cg, cb, a);
        VertexConsumer thinVc = buf.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
        GenshinVfxHelper.drawTexturedFlatRing(thinVc, mat, 0.20F, r * 0.96F, -p * 0.9F, 255, 250, 220, Math.min(255, a + 15));
        poseStack.popPose();
    }

    /**
     * Renders every synced Elemental-Infused Stone as a real 3D crystalline monolith obelisk
     * with a rotating 6-pointed star ground rune (1.mp4 01:11, 2.mp4 00:28-00:30, 01:11-01:14)!
     */
    private static void renderSyncedInfusedStones(PrimoGeovishapEntity entity, PoseStack poseStack, VertexConsumer lvc,
                                                  float partialTicks, float clientSec, int[] rgb) {
        CompoundTag tag = entity.getStonesTag();
        if (!tag.contains("stones", Tag.TAG_LIST)) return;
        ListTag list = tag.getList("stones", Tag.TAG_COMPOUND);
        if (list.isEmpty()) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());

        for (int i = 0; i < list.size(); i++) {
            CompoundTag st = list.getCompound(i);
            float sx = (float) (st.getDouble("x") - ex);
            float sy = (float) (st.getDouble("y") - ey);
            float sz = (float) (st.getDouble("z") - ez);
            int fuse = st.getInt("f");
            float urgency = Mth.clamp(1.0F - (fuse / 48.0F), 0.0F, 1.0F);
            float pulse = 0.85F + 0.15F * Mth.sin(clientSec * (8.0F + urgency * 24.0F));

            poseStack.pushPose();
            poseStack.translate(sx, sy, sz);
            Matrix4f mat = poseStack.last().pose();

            // 1. Rotating 6-pointed star rune circle flat on the ground
            drawStarRune(lvc, mat, 1.45F + urgency * 0.35F, clientSec * (1.2F + urgency * 2.5F),
                    rgb[0], rgb[1], rgb[2], (int) (185 * pulse));
            drawRing(lvc, mat, 1.35F, 1.50F, 24, 0.06F, 255, 255, 255, (int) (145 * pulse));

            // 2. 3D Crystalline Monolith Obelisk spire (dark outer sheath + glowing inner crystal core)
            float h = 1.95F + urgency * 0.30F;
            drawCrystalSpire(lvc, mat, 0.42F, h, 45, 50, 62, 235);
            drawCrystalSpire(lvc, mat, 0.28F, h * 1.06F, rgb[0], rgb[1], rgb[2], (int) (220 * pulse));
            drawCrystalSpire(lvc, mat, 0.14F, h * 0.92F, 255, 255, 255, (int) (240 * pulse));

            poseStack.popPose();
        }
    }

    private static void drawCrystalSpire(VertexConsumer vc, Matrix4f mat, float r, float h, int cr, int cg, int cb, int a) {
        // 4-sided tapered crystal obelisk
        float[][] pts = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            vc.vertex(mat, pts[i][0], 0.02F, pts[i][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, pts[j][0], 0.02F, pts[j][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, pts[j][0] * 0.22F, h, pts[j][1] * 0.22F).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, pts[i][0] * 0.22F, h, pts[i][1] * 0.22F).color(cr, cg, cb, a).endVertex();
        }
    }

    private static void drawStarRune(VertexConsumer vc, Matrix4f mat, float radius, float rotRad, int r, int g, int b, int a) {
        // Two overlapping equilateral triangles forming a 6-pointed elemental hexagram rune on the floor
        for (int tri = 0; tri < 2; tri++) {
            float baseAng = rotRad + tri * (Mth.PI / 3.0F);
            for (int edge = 0; edge < 3; edge++) {
                float a0 = baseAng + edge * (Mth.TWO_PI / 3.0F);
                float a1 = baseAng + (edge + 1) * (Mth.TWO_PI / 3.0F);
                float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
                float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;
                float dx = x1 - x0, dz = z1 - z0;
                float len = Mth.sqrt(dx * dx + dz * dz);
                if (len < 1.0E-4F) continue;
                float nx = -dz / len * 0.075F, nz = dx / len * 0.075F;
                vc.vertex(mat, x0 - nx, 0.07F, z0 - nz).color(r, g, b, a).endVertex();
                vc.vertex(mat, x0 + nx, 0.07F, z0 + nz).color(r, g, b, a).endVertex();
                vc.vertex(mat, x1 + nx, 0.07F, z1 + nz).color(r, g, b, a).endVertex();
                vc.vertex(mat, x1 - nx, 0.07F, z1 - nz).color(r, g, b, a).endVertex();
            }
        }
    }

    private static void drawGlowingOctahedron(VertexConsumer vc, Matrix4f mat, float cx, float cy, float cz, float r,
                                              int cr, int cg, int cb, int a) {
        if (a <= 5) return;
        float[][] eq = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            // Upper pyramid
            vc.vertex(mat, cx + eq[i][0], cy, cz + eq[i][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx + eq[j][0], cy, cz + eq[j][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx, cy + r, cz).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx, cy + r, cz).color(cr, cg, cb, a).endVertex();
            // Lower pyramid
            vc.vertex(mat, cx + eq[j][0], cy, cz + eq[j][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx + eq[i][0], cy, cz + eq[i][1]).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx, cy - r, cz).color(cr, cg, cb, a).endVertex();
            vc.vertex(mat, cx, cy - r, cz).color(cr, cg, cb, a).endVertex();
        }
    }

    private static void drawRibbonSegment(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0,
                                          float x1, float y1, float z1, float halfW, int r, int g, int b, int a) {
        vc.vertex(mat, x0, y0 - halfW, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0, y0 + halfW, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y1 + halfW, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y1 - halfW, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0 - halfW, y0, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0 + halfW, y0, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1 + halfW, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1 - halfW, y1, z1).color(r, g, b, a).endVertex();
    }

    private static void drawGroundQuad(VertexConsumer vc, Matrix4f mat, float x0, float x1, float z0, float z1, float y, int r, int g, int b, int a) {
        vc.vertex(mat, x0, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z0).color(r, g, b, a).endVertex();
        vc.vertex(mat, x1, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0, y, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x0, y, z0).color(r, g, b, a).endVertex();
    }

    private static void drawRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, float y, int r, int g, int b, int a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            // Double-sided so ground rings & waves render cleanly from every camera angle
            vc.vertex(mat, c0 * rIn, y, s0 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, y, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, y, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, y, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, y, s1 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, y, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, y, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rIn, y, s0 * rIn).color(r, g, b, a).endVertex();
        }
    }

    private static void drawBeamRing(VertexConsumer vc, Matrix4f mat, float zDist, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        if (a <= 5) return;
        float z = -zDist;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn, s0 * rIn, z).color(r, g, b, 0).endVertex();
            vc.vertex(mat, c0 * rOut, s0 * rOut, z).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, s1 * rOut, z).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, s1 * rIn, z).color(r, g, b, 0).endVertex();
            vc.vertex(mat, c1 * rIn, s1 * rIn, z).color(r, g, b, 0).endVertex();
            vc.vertex(mat, c1 * rOut, s1 * rOut, z).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, s0 * rOut, z).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rIn, s0 * rIn, z).color(r, g, b, 0).endVertex();
        }
    }

    private static void drawEnergyColumn(VertexConsumer vc, Matrix4f mat, float radius, float y0, float y1, int segs, int r, int g, int b, int a) {
        if (a <= 5) return;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0) * radius, s0 = Mth.sin(a0) * radius;
            float c1 = Mth.cos(a1) * radius, s1 = Mth.sin(a1) * radius;
            vc.vertex(mat, c0, y0, s0).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1, y0, s1).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * 1.35F, y1, s1 * 1.35F).color(r, g, b, 0).endVertex();
            vc.vertex(mat, c0 * 1.35F, y1, s0 * 1.35F).color(r, g, b, 0).endVertex();
        }
    }

    private static void drawBeamCone(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd, float rStart, float rEnd, int segs, int r, int g, int b, int a) {
        if (a <= 5) return;
        float z0 = -zStart;
        float z1 = -zEnd;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rStart, s0 * rStart, z0).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rStart, s1 * rStart, z0).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rEnd, s1 * rEnd, z1).color(r, g, b, 0).endVertex();
            vc.vertex(mat, c0 * rEnd, s0 * rEnd, z1).color(r, g, b, 0).endVertex();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(PrimoGeovishapEntity entity) {
        return TEXTURE;
    }
}
