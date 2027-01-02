package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.RuinNautilusAnimations;
import com.velorise.teyvatbosses.client.model.DepthMineModel;
import com.velorise.teyvatbosses.client.model.RuinNautilusModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import net.minecraft.client.renderer.LightTexture;
import com.velorise.teyvatbosses.entity.RuinNautilusEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * AAA Renderer for {@link RuinNautilusEntity} (scale 2.35x) with 75-bone shortest-arc cross-fading,
 * 512x512 diffuse + pixel-aligned emissive maps, volumetric 3D multi-layer Abyssal Hydro Beam &amp;
 * Phase 2 Dorsal Railgun VFX (with laser telegraph sightline), and Harpoon Tether energy cables.
 */
public class RuinNautilusRenderer extends EntityRenderer<RuinNautilusEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/ruin_nautilus_boss.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/ruin_nautilus_boss_emissive.png");
    private static final ResourceLocation GLASS_TEX = TeyvatBossesConstants.id("textures/entity/ruin_submersible_glass.png");
    private static final ResourceLocation MINE_TEX = TeyvatBossesConstants.id("textures/entity/ruin_depth_mine.png");
    private static final ResourceLocation MINE_EM = TeyvatBossesConstants.id("textures/entity/ruin_depth_mine_emissive.png");
    private static final ResourceLocation DAMAGE_OVERHEAT_TEX = TeyvatBossesConstants.id("textures/vfx/damage_crack_overheat.png");
    private static final float BOSS_SCALE = 2.35F;
    private static final float BLEND_TICKS = 7.0F;

    private static final class SmoothState {
        String lastClip = null;
        int lastEpoch = -1;
        float blendStart = -100.0F;
        float frozenEvalSec = 0.0F;
        float lastLiveSec = 0.0F;
        boolean wasHitstop = false;
        int lastImpactEpoch = -1;
        int lastCombatVfxStep = -1;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(4.0F, 8.0F, 1.4F, 2);
    }

    private final RuinNautilusModel<RuinNautilusEntity> model;
    private final DepthMineModel<RuinNautilusEntity> mineModel;
    private final Map<RuinNautilusEntity, SmoothState> smoothMap = new WeakHashMap<>();

    public RuinNautilusRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 3.2F;
        this.model = new RuinNautilusModel<>(ctx.bakeLayer(RuinNautilusModel.LAYER_LOCATION));
        this.mineModel = new DepthMineModel<>(ctx.bakeLayer(DepthMineModel.LAYER_LOCATION));
    }

    private static float lerpAngle(float from, float to, float a) {
        float d = (to - from) % Mth.TWO_PI;
        if (d > Mth.PI) d -= Mth.TWO_PI;
        if (d < -Mth.PI) d += Mth.TWO_PI;
        return from + d * a;
    }

    @Override
    public void render(RuinNautilusEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        float yaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float liveTick = entity.tickCount + partialTicks;
        float sec = (entity.getAnimTick() + partialTicks) / 20.0F;
        String clip = entity.getCurrentClipName();
        int epoch = entity.getAnimEpoch();

        int st = entity.getBossState();

        SmoothState sm = smoothMap.computeIfAbsent(entity, k -> new SmoothState());
        if (sm.lastClip != null && (!sm.lastClip.equals(clip) || sm.lastEpoch != epoch)) {
            sm.poseBlender.captureSnapshot(RuinNautilusModel.ALL_BONES, model::getBone);
            sm.blendStart = liveTick;
        }
        sm.lastClip = clip;
        sm.lastEpoch = epoch;

        // Unified AAA hitstop & tremor + pixel Hydro/Electro VFX on core stun, Phase 2 overdrive & multi-hit attacks
        int aId = entity.getAnimId();
        int aTick = entity.getAnimTick();
        net.minecraft.world.phys.Vec3 ePos = entity.position();
        float nRad = yaw * Mth.DEG_TO_RAD;
        net.minecraft.world.phys.Vec3 nFwd = new net.minecraft.world.phys.Vec3(-Mth.sin(nRad), 0.0D, Mth.cos(nRad));
        if (sm.lastImpactEpoch != epoch) {
            sm.lastCombatVfxStep = -1;
        }
        if ((st == RuinNautilusEntity.STATE_STUNNED || st == RuinNautilusEntity.STATE_PHASE2_CIN)
                && aTick <= 2 && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerHitstop(ePos, 4, 0.62F, 48.0D);
            if (st == RuinNautilusEntity.STATE_STUNNED) {
                BossWorldVfxManager.spawnRuinPlasmaExplosion(ePos, 1.15F);
                BossWorldVfxManager.spawnHydroSplash(ePos, 1.12F);
            } else {
                BossWorldVfxManager.spawnRuinPlasmaExplosion(ePos, 1.18F);
                BossAtmosphereManager.pulse(ePos, 0x1CC8E8, 0.36F, 72, 46.0D);
            }
        } else if (st == RuinNautilusEntity.STATE_COMBAT) {
            if (aId == RuinNautilusEntity.ANIM_SONAR) {
                int step = (aTick == 18) ? 1 : (aTick == 26 ? 2 : (aTick == 34 ? 3 : -1));
                if (step > sm.lastCombatVfxStep) {
                    sm.lastCombatVfxStep = step;
                    sm.lastImpactEpoch = epoch;
                    BossWorldVfxManager.spawnRoarWave(ePos, 0x34D8E8, 0xE4FAFF, 1.18F);
                    BossWorldVfxManager.spawnThinRing(BossWorldVfxManager.snapToGround(ePos).add(0.0D, 0.2D, 0.0D), 0xE4FAFF, 2.2F, 13.5F, 18);
                    BossCameraShake.triggerTremor(ePos, 0.48F, 10, 36.0D);
                }
            } else if (aId == RuinNautilusEntity.ANIM_FIN_SWEEP) {
                int step = (aTick == 16) ? 1 : (aTick == 24 ? 2 : (aTick == 32 ? 3 : -1));
                if (step > sm.lastCombatVfxStep) {
                    sm.lastCombatVfxStep = step;
                    sm.lastImpactEpoch = epoch;
                    float sw = (step == 1) ? -135.0F : (step == 2 ? 135.0F : -155.0F);
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.5D, yaw, sw, step == 2 ? -12.0F : 12.0F, 0x34D8E8, 0xE4FAFF, 7.4F);
                    BossCameraShake.triggerTremor(ePos, 0.38F, 8, 32.0D);
                }
            } else if (aId == RuinNautilusEntity.ANIM_WHIRLPOOL && aTick == 18 && sm.lastCombatVfxStep < 1) {
                sm.lastCombatVfxStep = 1;
                sm.lastImpactEpoch = epoch;
                BossWorldVfxManager.spawnHydroSplash(ePos, 1.18F);
                BossCameraShake.triggerTremor(ePos, 0.48F, 14, 38.0D);
            } else if (aId == RuinNautilusEntity.ANIM_DEPTH_MINES && aTick == 22 && sm.lastCombatVfxStep < 1) {
                sm.lastCombatVfxStep = 1;
                sm.lastImpactEpoch = epoch;
                BossWorldVfxManager.spawnRuinPlasmaExplosion(ePos, 1.05F);
                BossWorldVfxManager.spawnWaveRing(BossWorldVfxManager.snapToGround(ePos), 0x4CD4FF, 8, 2.0F, 0.26F, 2.0F, 3.8F, 18);
                BossCameraShake.triggerTremor(ePos, 0.50F, 12, 36.0D);
            } else if (aId == RuinNautilusEntity.ANIM_RAILGUN && aTick == 36 && sm.lastCombatVfxStep < 1) {
                sm.lastCombatVfxStep = 1;
                sm.lastImpactEpoch = epoch;
                net.minecraft.world.phys.Vec3 muzzle = ePos.add(nFwd.scale(3.4D)).add(0.0D, 2.0D, 0.0D);
                BossWorldVfxManager.spawnRuinPlasmaExplosion(muzzle, 1.18F);
                BossWorldVfxManager.spawnRoarWave(ePos, 0xFF9A24, 0x5DF4FF, 1.28F);
                BossAtmosphereManager.pulse(muzzle, 0x24C8E8, 0.34F, 64, 44.0D);
                BossCameraShake.triggerTremor(muzzle, 0.68F, 16, 44.0D);
            } else if (aId == RuinNautilusEntity.ANIM_SONAR_BREACH && aTick == 24 && sm.lastCombatVfxStep < 1) {
                sm.lastCombatVfxStep = 1;
                sm.lastImpactEpoch = epoch;
                BossWorldVfxManager.spawnHydroSplash(ePos, 1.32F);
                BossWorldVfxManager.spawnRuinPlasmaExplosion(ePos, 1.08F);
                BossCameraShake.triggerTremor(ePos, 0.56F, 14, 40.0D);
            }
            if (entity.tickCount % 7 == 0) {
                BossWorldVfxManager.spawnElementMotes(ePos.add(0.0D, 1.8D, 0.0D),
                        com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_RUIN, 1, 1.2F, 0.04F);
            }
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        float evalSec = sec;
        if (BossCameraShake.isHitstopActive()) {
            if (!sm.wasHitstop) {
                sm.frozenEvalSec = evalSec;
                sm.wasHitstop = true;
            }
            evalSec = sm.frozenEvalSec;
        } else {
            sm.wasHitstop = false;
        }
        float liveSec = liveTick / 20.0F;
        float dtSec = Mth.clamp(liveSec - sm.lastLiveSec, 0.0F, 0.1F);
        sm.lastLiveSec = liveSec;
        RuinNautilusAnimations.apply(model, clip, evalSec, entity.isPhase2());
        ModelPart hullPitch = model.getBone("hull_pitch");
        if (hullPitch != null) {
            hullPitch.xRot += entity.getHullPitchDeg() * Mth.DEG_TO_RAD;
        }
        // Intermittent idle variations (v0: periscope radar sweep, v1: pectoral fin trim)
        float idleVarW = sm.idleVar.step(dtSec, "idle_hover".equals(clip));
        if (idleVarW > 0.005F) {
            if (sm.idleVar.getVariant() == 0) {
                ModelPart peri = model.getBone("periscope_head");
                if (peri != null) peri.yRot += idleVarW * 0.65F;
            } else {
                ModelPart fl = model.getBone("fin_pectoral_l");
                ModelPart fr = model.getBone("fin_pectoral_r");
                if (fl != null) fl.zRot -= idleVarW * 0.16F;
                if (fr != null) fr.zRot += idleVarW * 0.16F;
            }
        }

        // Smooth C2-quintic shortest-arc cross-fade across all bones via shared SmoothPoseBlender
        float elapsed = liveTick - sm.blendStart;
        if (sm.poseBlender.hasSnapshot() && elapsed >= 0.0F) {
            sm.poseBlender.blendFromSnapshot(RuinNautilusModel.ALL_BONES, model::getBone, Mth.clamp(elapsed / BLEND_TICKS, 0.0F, 1.0F));
        }
        sm.poseBlender.recordRenderedPose(RuinNautilusModel.ALL_BONES, model::getBone);

        // Show steel-framed cockpit + Drowned Captain Pilot on the Boss (glass rendered in translucent pass)
        setVis("sub_cockpit_frame", true);
        setVis("drowned_pilot", true);
        setVis("sub_cockpit_glass", false);
        setVis("bow_dome", true);
        setVis("dorsal_railgun_base", true);
        setVis("harpoon_arm_l", true);
        setVis("harpoon_arm_r", true);

        int firedMask = entity.getTorpedoFiredMask();
        for (int i = 0; i < 6; i++) {
            setVis("torpedo_tip_" + i, (firedMask & (1 << i)) == 0);
        }

        float deathDissolve = (st == RuinNautilusEntity.STATE_DEATH)
                ? BossDeathDissolveHelper.computeProgress(entity.getAnimTick() + partialTicks, 34.0F, 69.0F)
                : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0x62E6D0);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        BossDeathDissolveHelper.renderModel(
                model, TEXTURE, RenderType.entityCutoutNoCull(TEXTURE),
                poseStack, buffers, packedLight, overlay, 0xFFFFFFFF, deathDissolve
        );

        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (st != RuinNautilusEntity.STATE_DORMANT && emScale > 0.01F) {
            poseStack.pushPose();
            poseStack.scale(1.003F, 1.003F, 1.003F);
            VertexConsumer emVc = buffers.getBuffer(RenderType.eyes(EMISSIVE));
            int emColor = BossDeathDissolveHelper.scaleRgb(0xFFFFFFFF, emScale);
            model.renderToBuffer(poseStack, emVc, 0x00F000F0, OverlayTexture.NO_OVERLAY, emColor);
            poseStack.popPose();

            // Reactive DamageCrack / Overheat hull fissure layer (<50% HP, Phase 2, or Stunned)
            float hpRatio = entity.getHealth() / Math.max(1.0F, entity.getMaxHealth());
            boolean overheatActive = (hpRatio < 0.50F || entity.isPhase2() || st == RuinNautilusEntity.STATE_STUNNED);
            if (overheatActive) {
                float pulse = 0.68F + 0.32F * Mth.sin(liveSec * (st == RuinNautilusEntity.STATE_STUNNED ? 9.0F : 4.2F));
                float dmgBoost = Mth.clamp((0.60F - hpRatio) * 1.4F, 0.35F, 1.0F);
                float strength = Mth.clamp(pulse * dmgBoost * emScale, 0.0F, 1.0F);
                int r = (st == RuinNautilusEntity.STATE_STUNNED) ? 255 : (entity.isPhase2() ? 255 : 245);
                int g = (st == RuinNautilusEntity.STATE_STUNNED) ? 145 : (entity.isPhase2() ? 105 : 175);
                int b = (st == RuinNautilusEntity.STATE_STUNNED) ? 65 : (entity.isPhase2() ? 45 : 70);
                int cr = Mth.clamp((int) (r * strength), 0, 255);
                int cg = Mth.clamp((int) (g * strength), 0, 255);
                int cb = Mth.clamp((int) (b * strength), 0, 255);
                poseStack.pushPose();
                poseStack.scale(1.006F, 1.006F, 1.006F);
                VertexConsumer ohVc = buffers.getBuffer(RenderType.energySwirl(DAMAGE_OVERHEAT_TEX, liveSec * 0.14F, liveSec * 0.09F));
                model.renderToBuffer(poseStack, ohVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (0xFF << 24) | (cr << 16) | (cg << 8) | cb);
                poseStack.popPose();
            }
        }

        // Translucent 4-face panoramic cockpit glass so the Drowned Captain & levers are clearly visible inside!
        ModelPart glassBone = model.getBone("sub_cockpit_glass");
        if (glassBone != null && hullPitch != null && deathDissolve < 0.34F) {
            poseStack.pushPose();
            ModelPart rootPart = model.getBone("root");
            if (rootPart != null) rootPart.translateAndRotate(poseStack);
            hullPitch.translateAndRotate(poseStack);
            ModelPart hullMain = model.getBone("hull_main");
            if (hullMain != null) hullMain.translateAndRotate(poseStack);
            glassBone.visible = true;
            VertexConsumer glassVc = buffers.getBuffer(RenderType.entityTranslucent(GLASS_TEX));
            glassBone.render(poseStack, glassVc, packedLight, OverlayTexture.NO_OVERLAY, 0xCCFFFFFF);
            poseStack.popPose();
        }

        // Restore defaults
        setVis("sub_cockpit_frame", true);
        setVis("sub_cockpit_glass", true);
        for (int i = 0; i < 6; i++) setVis("torpedo_tip_" + i, true);
        poseStack.popPose();

        // Volumetric 3D Sweeping Abyssal Eye Beam (t=24..58)
        int animId = entity.getAnimId();
        float t = entity.getAnimTick() + partialTicks;
        if (animId == RuinNautilusEntity.ANIM_BEAM && t >= 24.0F && t <= 58.0F) {
            float prog = Mth.clamp((t - 24.0F) / 34.0F, 0.0F, 1.0F);
            float beamYaw = yaw + Mth.lerp(prog, -42.0F, 42.0F);
            renderVolumetricBeam(poseStack, buffers, beamYaw, entity.getHullPitchDeg(), 1.85D, 3.8F, 22.0F, 0.36F, liveTick, false);
        }

        // Phase 2 Dorsal Railgun: Laser Telegraph Sightline (t=4..35) -> Superbeam Discharge (t=36..62)
        if (animId == RuinNautilusEntity.ANIM_RAILGUN) {
            float rYaw = entity.getRailgunYawDeg();
            float rPitch = entity.getRailgunPitchDeg();
            if (t >= 4.0F && t < 36.0F) {
                renderTelegraphSightline(poseStack, buffers, rYaw, rPitch, 3.85D, 3.2F, 32.0F, t);
            } else if (t >= 36.0F && t <= 62.0F) {
                renderVolumetricBeam(poseStack, buffers, rYaw, rPitch, 3.85D, 3.2F, 32.0F, 0.62F, liveTick, true);
            }
        }

        // Render all active Acoustic Depth Mines as TRUE SOLID 3D Naval Sea Mines!
        renderSolid3DDepthMines(entity, partialTicks, poseStack, buffers, packedLight, liveTick);

        // Ruin-Guard-style Red Expanding AoE Warning Zone (Sonar, Fin Sweep, Whirlpool, Depth Mines, Breach)
        float teleR = entity.getTelegraphRadius();
        if (teleR > 0.5F) {
            float prog = switch (animId) {
                case RuinNautilusEntity.ANIM_SONAR -> Mth.clamp((t - 1.0F) / 17.0F, 0.0F, 1.0F);
                case RuinNautilusEntity.ANIM_FIN_SWEEP -> Mth.clamp((t - 1.0F) / 15.0F, 0.0F, 1.0F);
                case RuinNautilusEntity.ANIM_WHIRLPOOL -> Mth.clamp((t - 1.0F) / 15.0F, 0.0F, 1.0F);
                case RuinNautilusEntity.ANIM_DEPTH_MINES -> Mth.clamp((t - 1.0F) / 21.0F, 0.0F, 1.0F);
                case RuinNautilusEntity.ANIM_SONAR_BREACH -> Mth.clamp((t - 1.0F) / 23.0F, 0.0F, 1.0F);
                default -> 0.5F;
            };
            // Crisp red expanding warning zone (matching all other bosses)
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffers, 0.0D, 0.56D, 0.0D, teleR, prog);
        }

        // Render 3D Expanding Hydro-Cyan Sonar Shockwave Rings during ANIM_SONAR
        if (animId == RuinNautilusEntity.ANIM_SONAR && t >= 16.0F && t <= 42.0F) {
            renderSonarRings3D(poseStack, buffers, t);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffers, packedLight);
    }

    private void setVis(String bone, boolean v) {
        ModelPart p = model.getBone(bone);
        if (p != null) p.visible = v;
    }

    private static void renderTelegraphSightline(PoseStack poseStack, MultiBufferSource buffers,
                                                 float yawDeg, float pitchDeg, double yOff, float zStart, float len, float t) {
        poseStack.pushPose();
        poseStack.translate(0.0D, yOff, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        Matrix4f m = poseStack.last().pose();
        VertexConsumer vc = buffers.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        float pulse = 0.09F + 0.05F * Mth.sin(t * 0.9F);
        int alpha = t > 26.0F ? 235 : 165;
        drawRibbon(vc, m, pulse, zStart, len, 0.0F, 0.0F, 255, 70, 90, alpha);
        poseStack.popPose();
    }

    private static void renderVolumetricBeam(PoseStack poseStack, MultiBufferSource buffers,
                                             float yawDeg, float pitchDeg, double yOff, float zStart, float len,
                                             float outerRadius, float liveTick, boolean railgun) {
        poseStack.pushPose();
        poseStack.translate(0.0D, yOff, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        poseStack.mulPose(Axis.ZP.rotationDegrees(liveTick * 18.0F));
        Matrix4f m = poseStack.last().pose();
        VertexConsumer vc = buffers.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        float v0 = -liveTick * 0.28F;
        float v1 = v0 + len * 0.45F;

        // Inner blazing white-cyan core (4 crossed planes for full 360-deg thickness)
        float coreR = outerRadius * 0.50F;
        drawRibbon(vc, m, coreR, zStart, len, v0, v1, 240, 255, 255, 245);

        // Outer rotating plasma sheath (cyan for Eye Beam, golden-cyan overdrive for Railgun)
        int r = railgun ? 255 : 60;
        int g = railgun ? 215 : 230;
        int b = railgun ? 110 : 255;
        drawRibbon(vc, m, outerRadius, zStart, len, v0, v1, r, g, b, 190);

        // 45-degree rotated secondary sheath for volumetric hexagonal tube appearance
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        Matrix4f m2 = poseStack.last().pose();
        drawRibbon(vc, m2, outerRadius * 0.92F, zStart, len, v0 + 0.35F, v1 + 0.35F, 80, 240, 255, 160);
        poseStack.popPose();
    }

    private static void drawRibbon(VertexConsumer vc, Matrix4f m, float r, float zStart, float len,
                                   float v0, float v1, int red, int grn, int blu, int a) {
        float z0 = -zStart;
        float z1 = -zStart - len;
        int aEnd = Math.max(90, a - 40);
        GenshinVfxHelper.vfxVertex(vc, m, -r, 0, z0, 0.0F, v0, red, grn, blu, a);
        GenshinVfxHelper.vfxVertex(vc, m,  r, 0, z0, 1.0F, v0, red, grn, blu, a);
        GenshinVfxHelper.vfxVertex(vc, m,  r, 0, z1, 1.0F, v1, red, grn, blu, aEnd);
        GenshinVfxHelper.vfxVertex(vc, m, -r, 0, z1, 0.0F, v1, red, grn, blu, aEnd);

        GenshinVfxHelper.vfxVertex(vc, m, 0, -r, z0, 0.0F, v0, red, grn, blu, a);
        GenshinVfxHelper.vfxVertex(vc, m, 0,  r, z0, 1.0F, v0, red, grn, blu, a);
        GenshinVfxHelper.vfxVertex(vc, m, 0,  r, z1, 1.0F, v1, red, grn, blu, aEnd);
        GenshinVfxHelper.vfxVertex(vc, m, 0, -r, z1, 0.0F, v1, red, grn, blu, aEnd);
    }


    private void renderSolid3DDepthMines(RuinNautilusEntity entity, float partialTicks, PoseStack poseStack,
                                         MultiBufferSource buffers, int packedLight, float liveTick) {
        String data = entity.getSyncedMinesData();
        if (data == null || data.isEmpty()) return;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        String[] entries = data.split(";");
        for (int i = 0; i < entries.length; i++) {
            String[] xyz = entries[i].split(",");
            if (xyz.length != 3) continue;
            try {
                double mx = Double.parseDouble(xyz[0]);
                double my = Double.parseDouble(xyz[1]);
                double mz = Double.parseDouble(xyz[2]);
                poseStack.pushPose();
                float bob = Mth.sin(liveTick * 0.12F + i * 1.3F) * 0.18F;
                poseStack.translate(mx - ex, my - ey + bob, mz - ez);
                poseStack.mulPose(Axis.YP.rotationDegrees(liveTick * 2.5F + i * 52.0F));
                poseStack.scale(-1.15F, -1.15F, 1.15F);
                VertexConsumer mvc = buffers.getBuffer(RenderType.entityCutoutNoCull(MINE_TEX));
                mineModel.renderToBuffer(poseStack, mvc, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                // Pulsing red proximity warning beacon
                if (((int) (liveTick + i * 5) / 6) % 2 == 0) {
                    VertexConsumer mevc = buffers.getBuffer(RenderType.eyes(MINE_EM));
                    mineModel.renderToBuffer(poseStack, mevc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                }
                poseStack.popPose();
            } catch (NumberFormatException ignored) {}
        }
    }

    private static void renderSonarRings3D(PoseStack poseStack, MultiBufferSource buffers, float t) {
        int[] starts = {18, 26, 34};
        VertexConsumer vc = buffers.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_ring_thin.png")));
        int ov = OverlayTexture.NO_OVERLAY;
        int lt = LightTexture.FULL_BRIGHT;
        for (int st : starts) {
            if (t < st || t > st + 12.0F) continue;
            float p = (t - st) / 12.0F;
            float r = 2.2F + p * 8.8F;
            int alpha = (int) ((1.0F - p) * 235.0F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 1.8D, 0.0D);
            Matrix4f m = poseStack.last().pose();
            vc.addVertex(m, -r, 0.0F, -r).setColor(80, 245, 255, alpha).setUv(0.0F, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m,  r, 0.0F, -r).setColor(80, 245, 255, alpha).setUv(1.0F, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m,  r, 0.0F,  r).setColor(190, 255, 255, alpha).setUv(1.0F, 1.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m, -r, 0.0F,  r).setColor(190, 255, 255, alpha).setUv(0.0F, 1.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RuinNautilusEntity entity) {
        return TEXTURE;
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rOut, 0.0F, s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rOut, 0.0F, s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, a);
            vc.addVertex(mat, c1 * rOut, 0.0F, s1 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rOut, 0.0F, s0 * rOut).setColor(r, g, b, a);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, a);
        }
    }
}
