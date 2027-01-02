package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.DynamicBoneChain;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #6 {@link GoldflameQucusaurEntity}:
 * <ul>
 *   <li>Uses the shared {@link GoldflameQucusaurModel} ({@code main} + {@code emissive} layers) with {@code saddle} hidden.</li>
 *   <li>Drives all 15 Boss clips directly from {@code animations/goldflame_qucusaur.bbmodel} via {@link BedrockAnimationLoader}.</li>
 *   <li>Renders a 4-layer undulating volumetric Goldflame breath torrent + dual helical vortex ribbons
 *       (matching {@link PrimoGeovishapRenderer}) during {@code breath_sweep}.</li>
 * </ul>
 */
public class GoldflameQucusaurRenderer extends EntityRenderer<GoldflameQucusaurEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/goldflame_qucusaur.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/goldflame_qucusaur_emissive.png");
    public static final ResourceLocation GOLDEN_FLAME_SHELL_TEX =
            TeyvatBossesConstants.id("textures/vfx/golden_flame_shell.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.goldflame_qucusaur_theme");
    private static final String[][] FOOT_CHAINS = {
            {"root", "pelvis", "leg_l_thigh", "leg_l_shin", "leg_l_meta", "leg_l_talon"},
            {"root", "pelvis", "leg_r_thigh", "leg_r_shin", "leg_r_meta", "leg_r_talon"}
    };
    private static final float[][][] SOLE_POINTS = {
            {{0.0F, 2.73F, -9.23F}, {0.0F, 2.73F, 4.86F}, {-5.34F, 2.73F, -2.0F}, {5.34F, 2.73F, -2.0F}},
            {{0.0F, 2.73F, -9.23F}, {0.0F, 2.73F, 4.86F}, {-5.34F, 2.73F, -2.0F}, {5.34F, 2.73F, -2.0F}}
    };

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

    private static final class AnimSM {
        String lastClip = null;
        int lastEpoch = -1;
        int lastAnimState = -1;
        float clipStartTick = 0.0F;
        float blendStartTick = -100.0F;
        float blendDurTicks = 5.0F;
        boolean wasHitstop = false;
        float frozenEvalSec = 0.0F;
        int lastShakeState = -1;
        int lastShakeTick = -1;
        float smoothLookYawRad = 0.0F;
        float smoothLookPitchRad = 0.0F;
        float lastLookSec = -1.0F;
        float lastSec = -1.0F;
        float goldenFlameForm = 0.0F;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final DynamicBoneChain.State tailState = new DynamicBoneChain.State(TAIL_CHAIN.bones.length);
        final DynamicBoneChain.State crestState = new DynamicBoneChain.State(CREST_CHAIN.bones.length);
        final SmoothPoseBlender.IntermittentTrigger idleTwitch = new SmoothPoseBlender.IntermittentTrigger(4.5F, 9.5F, 1.35F, 2);
    }

    private final Map<GoldflameQucusaurEntity, AnimSM> animStates = new WeakHashMap<>();
    private final GoldflameQucusaurModel<GoldflameQucusaurEntity> bodyModel;
    private final GoldflameQucusaurModel<GoldflameQucusaurEntity> emissiveModel;

    public GoldflameQucusaurRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION));
        this.emissiveModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 4.08F;
    }

    @Override
    public ResourceLocation getTextureLocation(GoldflameQucusaurEntity entity) {
        return TEXTURE;
    }

    private static float blendDurationFor(int animState) {
        return switch (animState) {
            case GoldflameQucusaurEntity.STATE_FIREBALL_BURST -> 2.5F;
            case GoldflameQucusaurEntity.STATE_WING_SWIPE,
                 GoldflameQucusaurEntity.STATE_CHARGE_DRILL,
                 GoldflameQucusaurEntity.STATE_DIVE_BOMB -> 3.0F;
            case GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM,
                 GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA,
                 GoldflameQucusaurEntity.STATE_BREATH_SWEEP,
                 GoldflameQucusaurEntity.STATE_CRASH_STUN -> 4.0F;
            default -> 6.0F;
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
    public void render(GoldflameQucusaurEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != GoldflameQucusaurEntity.STATE_DORMANT
                && entity.getAnimState() != GoldflameQucusaurEntity.STATE_RETURN_FLIGHT
                && entity.getAnimState() != GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE
                && entity.getAnimState() != GoldflameQucusaurEntity.STATE_SUBDUED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != GoldflameQucusaurEntity.STATE_DORMANT
                        && entity.getAnimState() != GoldflameQucusaurEntity.STATE_RETURN_FLIGHT
                        && entity.getAnimState() != GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE
                        && entity.getAnimState() != GoldflameQucusaurEntity.STATE_SUBDUED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float smoothBank = Mth.lerp(partialTicks, entity.getPrevFlightBank(), entity.getFlightBank());
        float smoothPitch = Mth.lerp(partialTicks, entity.getPrevFlightPitch(), entity.getFlightPitch());
        float liveTick = entity.tickCount + partialTicks;
        float clientSec = liveTick / 20.0F;
        int animState = entity.getAnimState();
        int animEpoch = entity.getAnimEpoch();
        String targetClipName = entity.getActiveAnimationClip();

        AnimSM sm = animStates.computeIfAbsent(entity, e -> {
            AnimSM s = new AnimSM();
            s.lastClip = targetClipName;
            s.lastEpoch = animEpoch;
            s.lastAnimState = animState;
            s.clipStartTick = liveTick;
            s.blendStartTick = liveTick - 20.0F;
            return s;
        });

        // Detect clip or animEpoch transition -> snapshot all 33 bones for shortest-arc crossfade
        if (sm.lastClip != null && (!sm.lastClip.equals(targetClipName) || sm.lastEpoch != animEpoch || sm.lastAnimState != animState)) {
            sm.poseBlender.captureSnapshot(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone);
            sm.blendStartTick = liveTick;
            sm.blendDurTicks = blendDurationFor(animState);
            sm.clipStartTick = liveTick;
            sm.lastClip = targetClipName;
            sm.lastEpoch = animEpoch;
            sm.lastAnimState = animState;
            sm.wasHitstop = false;
        }

        boolean isLoop = (animState == GoldflameQucusaurEntity.STATE_IDLE_GROUND
                || animState == GoldflameQucusaurEntity.STATE_WALK
                || animState == GoldflameQucusaurEntity.STATE_GOLDEN_FLAME_HOVER
                || animState == GoldflameQucusaurEntity.STATE_AERIAL_METEOR_BARRAGE
                || animState == GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH
                || animState == GoldflameQucusaurEntity.STATE_RETURN_FLIGHT
                || animState == GoldflameQucusaurEntity.STATE_DORMANT
                || animState == GoldflameQucusaurEntity.STATE_SUBDUED);

        float rawClipSec = Math.max(0.0F, (liveTick - sm.clipStartTick) / 20.0F);
        float liveEvalSec = isLoop ? clientSec : mapExtendedWindupTime(animState, rawClipSec);

        // Distance-attenuated cinematic hitstop triggers on heavy impacts
        triggerCombatCameraShake(entity, sm);

        // True Ruin-Guard-style Hitstop pose freeze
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

        bodyModel.resetPose(false);
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("goldflame_qucusaur", targetClipName);
        if (clip != null) {
            BedrockAnimationLoader.applyWeighted(bodyModel::getBone, clip, evalSec, 1.0F, false);
        }

        // Shortest-arc 3-axis Pose-Snapshot C2-Quintic crossfade via SmoothPoseBlender
        float rawAlpha = (sm.blendDurTicks > 0.01F)
                ? Mth.clamp((liveTick - sm.blendStartTick) / sm.blendDurTicks, 0.0F, 1.0F)
                : 1.0F;
        if (sm.poseBlender.hasSnapshot()) {
            sm.poseBlender.blendFromSnapshot(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone, rawAlpha);
        }

        // Snapshot pure clip-blended pose BEFORE procedural overlays & springs so transitions stay drift-free
        sm.poseBlender.recordRenderedPose(GoldflameQucusaurModel.ALL_BONES, bodyModel::getBone);

        float frameDt = sm.lastSec < 0.0F ? 0.05F : Mth.clamp(clientSec - sm.lastSec, 0.0F, 0.10F);
        sm.lastSec = clientSec;

        // Additive aerodynamic wing/tail bank flex while curving in flight
        if (entity.isAirborneState() && Math.abs(smoothBank) > 0.5F
                && animState != GoldflameQucusaurEntity.STATE_DIVE_BOMB
                && animState != GoldflameQucusaurEntity.STATE_TAKEOFF_ROAR) {
            float bankWeight = Mth.clamp(Math.abs(smoothBank) / 22.0F, 0.0F, 1.0F) * 0.55F;
            String bankClipName = smoothBank > 0.0F ? "mount_bank_left" : "mount_bank_right";
            BedrockAnimationLoader.Clip bankClip = BedrockAnimationLoader.getClip("goldflame_qucusaur", bankClipName);
            if (bankClip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, bankClip, 0.35F, bankWeight, false);
            }
        }

        // Procedural secondary motion (head/neck player tracking, hurt flinch, glide wing flutter)
        applyProceduralSecondaryMotion(entity, sm, animState, targetClipName, bodyYaw, smoothPitch, partialTicks, clientSec);

        // Intermittent ambient idle head-tilt / crest-flare variation while waiting on ground
        float twitchW = sm.idleTwitch.step(frameDt, animState == GoldflameQucusaurEntity.STATE_IDLE_GROUND && !entity.hurtMarked);
        if (twitchW > 0.005F) {
            ModelPart th = bodyModel.getBone("head");
            ModelPart tc = bodyModel.getBone("crest_mid");
            if (sm.idleTwitch.getVariant() == 0) {
                if (th != null) { th.zRot += twitchW * 0.14F; th.xRot -= twitchW * 0.08F; }
                if (tc != null) tc.xRot -= twitchW * 0.12F;
            } else {
                if (th != null) th.yRot += Mth.sin(clientSec * 5.2F) * twitchW * 0.18F;
                if (tc != null) tc.xRot += twitchW * 0.10F;
            }
        }

        // Reusable critically-damped secondary physics on tail & flexible crest plumes
        float hSpeed = (float) Math.max(Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo), entity.getDeltaMovement().horizontalDistance());
        float vSpeed = (float) (entity.getY() - entity.yo);
        boolean airborneGolden = entity.isGoldenFlameActive() && entity.isAirborneState();
        float physWeight = (animState == GoldflameQucusaurEntity.STATE_DIVE_BOMB || animState == GoldflameQucusaurEntity.STATE_CHARGE_DRILL) ? 0.50F : 1.0F;
        if (animState == GoldflameQucusaurEntity.STATE_DORMANT || animState == GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE) {
            physWeight = 0.0F;
        }
        float crestVSpeed = entity.isAirborneState() ? vSpeed : 0.0F;
        float tailVSpeed = entity.isAirborneState() ? vSpeed : Mth.clamp(vSpeed, -0.18F, 0.18F);
        DynamicBoneChain.apply(bodyModel::getBone, TAIL_CHAIN, sm.tailState, frameDt, clientSec,
                bodyYaw, hSpeed, tailVSpeed, smoothBank, physWeight, airborneGolden);
        DynamicBoneChain.apply(bodyModel::getBone, CREST_CHAIN, sm.crestState, frameDt, clientSec,
                bodyYaw, hSpeed, crestVSpeed, smoothBank, physWeight, airborneGolden);

        float targetForm = airborneGolden ? 1.0F : 0.0F;
        sm.goldenFlameForm = Mth.lerp(1.0F - (float) Math.exp(-frameDt * 5.5F), sm.goldenFlameForm, targetForm);

        emissiveModel.copyPoseFrom(bodyModel);

        final float modelScale = 1.53F; // 0.85x of previous 1.8F boss scale

        // Compute pure entity-local -> world mouth offset using a fresh identity PoseStack
        // (avoids camera-relative translation contamination from the render PoseStack)
        if (entity.isAlive() && animState != GoldflameQucusaurEntity.STATE_DORMANT) {
            PoseStack mouthStack = new PoseStack();
            mouthStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            if (Math.abs(smoothBank) > 0.05F) mouthStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
            if (Math.abs(smoothPitch) > 0.05F) mouthStack.mulPose(Axis.XP.rotationDegrees(-smoothPitch));
            mouthStack.scale(-modelScale, -modelScale, modelScale);
            mouthStack.translate(0.0D, -1.501D, 0.0D);
            for (String bName : new String[]{"root", "pelvis", "torso", "chest", "neck_1", "neck_2", "neck_3", "neck_4", "head"}) {
                ModelPart bp = bodyModel.getBone(bName);
                if (bp != null) bp.translateAndRotate(mouthStack);
            }
            Matrix4f headMat = mouthStack.last().pose();
            Vector4f mPos = new Vector4f(0.0F, 0.16F, -0.78F, 1.0F).mul(headMat);
            Vector4f mTip = new Vector4f(0.0F, 0.16F, -1.78F, 1.0F).mul(headMat);
            entity.updateClientMouthTransform(
                    new Vec3(mPos.x, mPos.y, mPos.z),
                    new Vec3(mTip.x - mPos.x, mTip.y - mPos.y, mTip.z - mPos.z)
            );
        }

        // High-frequency model-space impact shudder on slams and hitstop frames
        float shudder = computeImpactShudder(animState, entity.getStateTicks() + partialTicks, sm.wasHitstop);
        double shudderX = shudder > 0.0F ? Mth.sin(liveTick * 31.0F) * shudder : 0.0D;
        double shudderZ = shudder > 0.0F ? Mth.cos(liveTick * 27.0F) * shudder : 0.0D;

        poseStack.pushPose();
        poseStack.translate(shudderX, 0.0D, shudderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (Math.abs(smoothBank) > 0.05F) poseStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
        if (Math.abs(smoothPitch) > 0.05F) poseStack.mulPose(Axis.XP.rotationDegrees(-smoothPitch));
        poseStack.scale(-modelScale, -modelScale, modelScale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        if (entity.onGround() && !"fly_glide".equals(targetClipName) && !"dive_bomb".equals(targetClipName) && !"feather_barrage".equals(targetClipName)) {
            float footSink = BossFootIK.computeFootSinkBlocks(bodyModel::getBone, FOOT_CHAINS, SOLE_POINTS, 1.501F);
            if (footSink > 0.002F) {
                poseStack.translate(0.0D, -Math.min(footSink, 0.85F), 0.0D);
            }
        }

        float deathDissolve = (animState == GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE)
                ? BossDeathDissolveHelper.computeProgress(liveTick - sm.clipStartTick, 16.0F, 47.0F)
                : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0xFF7B28);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyTint = 0xFFFFFFFF;
        if (sm.goldenFlameForm > 0.02F) {
            float gf = sm.goldenFlameForm;
            int gr = 255;
            int gg = Mth.clamp((int) Mth.lerp(gf, 255.0F, 224.0F), 0, 255);
            int gb = Mth.clamp((int) Mth.lerp(gf, 255.0F, 138.0F), 0, 255);
            bodyTint = 0xFF000000 | (gr << 16) | (gg << 8) | gb;
        }
        BossDeathDissolveHelper.renderModel(
                bodyModel, TEXTURE, RenderType.entityCutout(TEXTURE),
                poseStack, buffer, packedLight, overlay, bodyTint, deathDissolve
        );

        // Pulsing molten-gold emissive layer (brightens during Golden Flame airborne form)
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            float pulse = entity.isDormant()
                    ? 0.28F + 0.10F * Mth.sin(clientSec * 1.6F)
                    : (airborneGolden
                        ? 0.85F + 0.15F * Mth.sin(clientSec * 8.0F)
                        : 0.65F + 0.20F * Mth.sin(clientSec * 3.5F));
            int alpha = Mth.clamp((int) (pulse * 255.0F * emScale), 0, 255);
            int emissiveColor = (alpha << 24) | 0x00FFFFFF;
            VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emissiveColor);

            // Golden Flame aerial transformation shell:
            // Pass A: Alpha-cutout-safe golden rim glow across ALL parts (respects transparent feather/wing/crest cutouts)
            // Pass B: Scrolling energySwirl restricted strictly to solid body/neck/limb/tail cubes (zero rectangular slabs)
            if (sm.goldenFlameForm > 0.02F) {
                float gfAlpha = Mth.clamp(sm.goldenFlameForm * emScale, 0.0F, 1.0F);
                int glowA = Mth.clamp((int) (gfAlpha * 135.0F), 0, 255);
                VertexConsumer glowVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(TEXTURE));
                emissiveModel.renderToBuffer(poseStack, glowVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (glowA << 24) | 0xFFD04C);

                emissiveModel.setCutoutPartsVisible(false);
                int swirlA = Mth.clamp((int) (gfAlpha * 130.0F), 0, 255);
                VertexConsumer swirl1 = buffer.getBuffer(RenderType.energySwirl(GOLDEN_FLAME_SHELL_TEX, clientSec * 0.30F, -clientSec * 0.72F));
                emissiveModel.renderToBuffer(poseStack, swirl1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (swirlA << 24) | 0xFFA024);
                emissiveModel.setCutoutPartsVisible(true);
            }
        }
        poseStack.popPose();

        // Rich 3D Combat VFX (Wing Slash Crescents, Breath Torrent, Molten Drill Vortex, Shockwave Rings, Blazing Dive Cone, Golden Halo)
        renderCombatVfx(entity, bodyYaw, partialTicks, clientSec, poseStack, buffer);

        boolean isDash = (animState == GoldflameQucusaurEntity.STATE_DIVE_BOMB
                || animState == GoldflameQucusaurEntity.STATE_CHARGE_DRILL
                || (entity.isGoldenFlameActive() && entity.isAirborneState()));
        BossAfterimageHelper.record(entity, bodyYaw, isDash, 2);
        BossAfterimageHelper.renderAfterimages(entity, partialTicks, modelScale, poseStack, buffer, TEXTURE, 0xFF9A28, 0.36F,
                (ps, vc, r, g, b, a) -> bodyModel.renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        ((int) (a * 255.0F) << 24) | ((int) (r * 255.0F) << 16) | ((int) (g * 255.0F) << 8) | (int) (b * 255.0F)));

        // Genshin-style Ground Danger Telegraphs (circle / cone / charge lane / dive target)
        renderTelegraphZones(entity, bodyYaw, partialTicks, clientSec, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static float fireballJawPulse(float ticks, float shotTick, float windupTicks, float closeTicks) {
        if (ticks >= shotTick - windupTicks && ticks < shotTick) {
            float u = (ticks - (shotTick - windupTicks)) / windupTicks;
            return u * u * (3.0F - 2.0F * u);
        }
        if (ticks >= shotTick && ticks <= shotTick + closeTicks) {
            float u = 1.0F - (ticks - shotTick) / closeTicks;
            return u * u;
        }
        return 0.0F;
    }

    private void applyProceduralSecondaryMotion(GoldflameQucusaurEntity entity, AnimSM sm, int animState,
                                                String targetClip, float bodyYaw, float smoothPitch, float partialTicks, float clientSec) {
        ModelPart torso = bodyModel.getBone("torso");
        ModelPart neck1 = bodyModel.getBone("neck_1");
        ModelPart neck2 = bodyModel.getBone("neck_2");
        ModelPart neck3 = bodyModel.getBone("neck_3");
        ModelPart neck4 = bodyModel.getBone("neck_4");
        ModelPart head = bodyModel.getBone("head");
        ModelPart jaw = bodyModel.getBone("jaw");

        // 1. Live 5-bone neck + head look-at tracking toward the target both in flight and on the ground
        boolean lookAllowed = head != null
                && animState != GoldflameQucusaurEntity.STATE_DORMANT
                && animState != GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE
                && animState != GoldflameQucusaurEntity.STATE_CRASH_STUN
                && animState != GoldflameQucusaurEntity.STATE_SUBDUED
                && animState != GoldflameQucusaurEntity.STATE_BREATH_SWEEP
                && animState != GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH
                && animState != GoldflameQucusaurEntity.STATE_DIVE_BOMB
                && animState != GoldflameQucusaurEntity.STATE_CHARGE_DRILL;
        float desiredYawRad = 0.0F;
        float desiredPitchRad = 0.0F;
        if (lookAllowed) {
            boolean airborne = entity.isAirborneState();
            double maxRange = airborne ? 64.0D : 48.0D;
            LivingEntity lookTarget = null;
            if (entity.hasCombatTarget()) {
                int tid = entity.getCombatTargetId();
                Entity e = (tid >= 0) ? entity.level().getEntity(tid) : null;
                if (e instanceof LivingEntity le && le.isAlive()
                        && !(le instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                    lookTarget = le;
                }
            } else {
                Player local = Minecraft.getInstance().player;
                if (local != null && !local.isCreative() && !local.isSpectator() && local.isAlive()
                        && local.distanceToSqr(entity) <= maxRange * maxRange) {
                    lookTarget = local;
                } else {
                    Player nearest = entity.level().getNearestPlayer(entity, maxRange);
                    if (nearest != null && !nearest.isCreative() && !nearest.isSpectator() && nearest.isAlive()) {
                        lookTarget = nearest;
                    }
                }
            }
            if (lookTarget != null && lookTarget.isAlive()) {
                double dx = lookTarget.getX() - entity.getX();
                double dy = lookTarget.getEyeY() - (entity.getY() + 4.4D);
                double dz = lookTarget.getZ() - entity.getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float aimYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float rawPitch = (float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG);
                if (airborne) {
                    // Compensate dragon flight pitch so the head cranes accurately down toward the arena target
                    rawPitch -= smoothPitch;
                }
                float maxYaw = airborne ? 55.0F : 48.0F;
                float minPitch = airborne ? -45.0F : -35.0F;
                float maxPitch = airborne ? 58.0F : 38.0F;
                float relYaw = Mth.clamp(Mth.wrapDegrees(aimYaw - bodyYaw), -maxYaw, maxYaw);
                float relPitch = Mth.clamp(rawPitch, minPitch, maxPitch);
                float w;
                if (animState == GoldflameQucusaurEntity.STATE_AERIAL_METEOR_BARRAGE
                        || animState == GoldflameQucusaurEntity.STATE_FEATHER_BARRAGE) {
                    w = 1.00F;
                } else if (animState == GoldflameQucusaurEntity.STATE_FIREBALL_BURST) {
                    w = 0.95F;
                } else if (animState == GoldflameQucusaurEntity.STATE_GOLDEN_FLAME_HOVER) {
                    w = 0.85F;
                } else if (animState == GoldflameQucusaurEntity.STATE_IDLE_GROUND
                        || animState == GoldflameQucusaurEntity.STATE_WALK) {
                    w = 0.78F;
                } else if (animState == GoldflameQucusaurEntity.STATE_TAKEOFF_ROAR
                        || animState == GoldflameQucusaurEntity.STATE_RETURN_FLIGHT) {
                    w = 0.55F;
                } else {
                    // Melee attacks (wing swipe, slam, nova, wake up): subtle gaze lock without fighting keyframes
                    w = 0.45F;
                }
                desiredYawRad = relYaw * Mth.DEG_TO_RAD * w;
                desiredPitchRad = relPitch * Mth.DEG_TO_RAD * w;
            }
        }
        float dt = sm.lastLookSec < 0.0F ? 0.05F : Mth.clamp(clientSec - sm.lastLookSec, 0.0F, 0.10F);
        sm.lastLookSec = clientSec;
        float followAlpha = 1.0F - (float) Math.exp(-dt * (lookAllowed ? 9.5F : 12.0F));
        sm.smoothLookYawRad = Mth.lerp(followAlpha, sm.smoothLookYawRad, desiredYawRad);
        sm.smoothLookPitchRad = Mth.lerp(followAlpha, sm.smoothLookPitchRad, desiredPitchRad);
        if (head != null && (Math.abs(sm.smoothLookYawRad) > 1e-4F || Math.abs(sm.smoothLookPitchRad) > 1e-4F)) {
            if (neck1 != null) {
                neck1.yRot += sm.smoothLookYawRad * 0.12F;
                neck1.xRot += sm.smoothLookPitchRad * 0.12F;
            }
            if (neck2 != null) {
                neck2.yRot += sm.smoothLookYawRad * 0.16F;
                neck2.xRot += sm.smoothLookPitchRad * 0.16F;
            }
            if (neck3 != null) {
                neck3.yRot += sm.smoothLookYawRad * 0.18F;
                neck3.xRot += sm.smoothLookPitchRad * 0.18F;
            }
            if (neck4 != null) {
                neck4.yRot += sm.smoothLookYawRad * 0.22F;
                neck4.xRot += sm.smoothLookPitchRad * 0.22F;
            }
            head.yRot += sm.smoothLookYawRad * 0.32F;
            head.xRot += sm.smoothLookPitchRad * 0.32F;
        }

        // 1a. Procedural beak/jaw opening + head recoil synced to aerial fireball launches
        if (jaw != null && (animState == GoldflameQucusaurEntity.STATE_AERIAL_METEOR_BARRAGE
                || animState == GoldflameQucusaurEntity.STATE_FEATHER_BARRAGE)) {
            float ticks = entity.getStateTicks() + partialTicks;
            float jawOpenRad = 0.0F;
            float recoilRad = 0.0F;
            if (animState == GoldflameQucusaurEntity.STATE_AERIAL_METEOR_BARRAGE) {
                // 5 meteor fireballs fire at server ticks 25, 34, 43, 52, 61
                float pulse = 0.0F;
                for (float shotTick : new float[]{25.0F, 34.0F, 43.0F, 52.0F, 61.0F}) {
                    pulse = Math.max(pulse, fireballJawPulse(ticks, shotTick, 4.5F, 5.0F));
                }
                float ready = (ticks >= 18.0F && ticks <= 67.0F)
                        ? Mth.clamp(Math.min((ticks - 18.0F) / 4.0F, (67.0F - ticks) / 5.0F), 0.0F, 1.0F) : 0.0F;
                jawOpenRad = ready * 0.14F + pulse * 0.62F;
                recoilRad = pulse * 0.16F;
            } else {
                // STATE_FEATHER_BARRAGE fires 3 spread fireballs at server tick 29
                float pulse = fireballJawPulse(ticks, 29.0F, 7.0F, 7.5F);
                jawOpenRad = pulse * 0.68F;
                recoilRad = pulse * 0.18F;
            }
            if (jawOpenRad > 1e-4F) {
                jaw.xRot += jawOpenRad;
                if (head != null) head.xRot -= recoilRad;
                if (neck4 != null) neck4.xRot -= recoilRad * 0.35F;
            }
        }

        // 1b. Procedural beak/neck aim locking 1:1 onto the flame breath direction (compensates body animation pitch/yaw)
        if (head != null && (animState == GoldflameQucusaurEntity.STATE_BREATH_SWEEP
                || animState == GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH)) {
            float ticks = entity.getStateTicks() + partialTicks;
            float breathWeight;
            float targetRelYawDeg;
            if (animState == GoldflameQucusaurEntity.STATE_BREATH_SWEEP) {
                breathWeight = ticks < 18.0F ? 0.0F
                        : (ticks < 32.0F ? (ticks - 18.0F) / 14.0F
                        : (ticks <= 59.0F ? 1.0F : Mth.clamp((66.0F - ticks) / 7.0F, 0.0F, 1.0F)));
                float prog = Mth.clamp((ticks - 32.0F) / 27.0F, 0.0F, 1.0F);
                targetRelYawDeg = Mth.lerp(prog, -16.0F, 16.0F);
            } else {
                breathWeight = ticks < 12.0F ? 0.0F
                        : (ticks < 25.0F ? (ticks - 12.0F) / 13.0F
                        : (ticks <= 62.0F ? 1.0F : Mth.clamp((68.0F - ticks) / 6.0F, 0.0F, 1.0F)));
                targetRelYawDeg = 0.0F;
            }
            if (breathWeight > 0.005F) {
                float smoothW = breathWeight * breathWeight * (3.0F - 2.0F * breathWeight);
                float targetPitchRad = Mth.clamp(entity.getSyncedBreathPitch(), -55.0F, 55.0F) * Mth.DEG_TO_RAD;
                float targetYawRad = targetRelYawDeg * Mth.DEG_TO_RAD;
                float bodyPitchRad = (animState == GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH)
                        ? (smoothPitch * Mth.DEG_TO_RAD) : 0.0F;
                float bodyYawRad = 0.0F;
                for (String bodyBone : new String[]{"root", "pelvis", "torso", "chest"}) {
                    ModelPart bp = bodyModel.getBone(bodyBone);
                    if (bp != null) {
                        bodyPitchRad += bp.xRot;
                        bodyYawRad += bp.yRot;
                    }
                }
                float compPitch = Mth.clamp(targetPitchRad - bodyPitchRad, -82.0F * Mth.DEG_TO_RAD, 82.0F * Mth.DEG_TO_RAD);
                float compYaw   = Mth.clamp(targetYawRad - bodyYawRad, -65.0F * Mth.DEG_TO_RAD, 65.0F * Mth.DEG_TO_RAD);
                String[] neckChain = {"neck_1", "neck_2", "neck_3", "neck_4", "head"};
                float[] pitchWeights = {0.16F, 0.20F, 0.22F, 0.20F, 0.22F};
                float[] yawWeights   = {0.15F, 0.18F, 0.20F, 0.22F, 0.25F};
                for (int i = 0; i < neckChain.length; i++) {
                    ModelPart bone = bodyModel.getBone(neckChain[i]);
                    var init = bodyModel.getInitialPose(neckChain[i]);
                    if (bone != null && init != null) {
                        bone.xRot = Mth.lerp(smoothW, bone.xRot, init.xRot + compPitch * pitchWeights[i]);
                        bone.yRot = Mth.lerp(smoothW, bone.yRot, init.yRot + compYaw * yawWeights[i]);
                        bone.zRot = Mth.lerp(smoothW, bone.zRot, init.zRot);
                    }
                }
                // reuse jaw declared above
                var jawInit = bodyModel.getInitialPose("jaw");
                if (jaw != null && jawInit != null) {
                    jaw.xRot = Mth.lerp(smoothW, jaw.xRot, jawInit.xRot + 46.0F * Mth.DEG_TO_RAD);
                }
            }
        }

        // 2. Hurt flinch micro-recoil when struck
        if (entity.hurtTime > 0 && torso != null && animState != GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE) {
            float hurtFrac = (float) entity.hurtTime / (float) Math.max(1, entity.hurtDuration);
            float kick = Mth.sin(hurtFrac * (float) Math.PI) * 0.085F;
            torso.xRot -= kick;
            if (head != null) head.xRot -= kick * 0.8F;
        }

        // 3. Organic aerodynamic wind-flutter ripple when gliding
        if ("fly_glide".equals(targetClip)) {
            ModelPart wlf = bodyModel.getBone("wing_l_forearm");
            ModelPart wln = bodyModel.getBone("wing_l_fan");
            ModelPart wrf = bodyModel.getBone("wing_r_forearm");
            ModelPart wrn = bodyModel.getBone("wing_r_fan");
            float flL = (Mth.sin(clientSec * 10.5F) * 3.6F + Mth.sin(clientSec * 17.3F + 0.6F) * 1.5F) * Mth.DEG_TO_RAD;
            float flR = (Mth.sin(clientSec * 10.5F + 0.45F) * 3.6F + Mth.sin(clientSec * 17.3F + 1.4F) * 1.5F) * Mth.DEG_TO_RAD;
            if (wlf != null) wlf.zRot += Mth.sin(clientSec * 10.5F - 0.55F) * 1.5F * Mth.DEG_TO_RAD;
            if (wrf != null) wrf.zRot -= Mth.sin(clientSec * 10.5F - 0.10F) * 1.5F * Mth.DEG_TO_RAD;
            if (wln != null) { wln.zRot += flL; wln.xRot += Mth.cos(clientSec * 13.0F) * 2.0F * Mth.DEG_TO_RAD; }
            if (wrn != null) { wrn.zRot -= flR; wrn.xRot += Mth.cos(clientSec * 13.0F + 0.7F) * 2.0F * Mth.DEG_TO_RAD; }
        }
    }

    private static float computeImpactShudder(int animState, float stateTicks, boolean inHitstop) {
        if (inHitstop) return 0.075F;
        if (animState == GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM && stateTicks >= 31.0F && stateTicks <= 36.0F) {
            return 0.085F * (1.0F - (stateTicks - 31.0F) / 5.0F);
        }
        if (animState == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA) {
            for (float peak : new float[]{31.0F, 41.0F, 51.0F}) {
                if (stateTicks >= peak && stateTicks <= peak + 4.5F) {
                    return 0.075F * (1.0F - (stateTicks - peak) / 4.5F);
                }
            }
        }
        if (animState == GoldflameQucusaurEntity.STATE_WING_SWIPE && stateTicks >= 77.0F && stateTicks <= 85.0F) {
            return 0.045F;
        }
        return 0.0F;
    }

    private static void triggerCombatCameraShake(GoldflameQucusaurEntity entity, AnimSM sm) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == sm.lastShakeState && t == sm.lastShakeTick) return;

        Vec3 pos = entity.position();
        Vec3 tele = entity.getSyncedTelegraphPos();
        float teleYaw = entity.getSyncedTelegraphYaw();
        float teleRad = teleYaw * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(teleRad), 0.0D, Mth.cos(teleRad));
        if (st == GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM && t == 31) {
            BossCameraShake.triggerHitstop(tele, 3, 0.72F, 34.0D);
            BossWorldVfxManager.spawnPyroExplosion(tele, 1.12F);
        } else if (st == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA && (t == 31 || t == 41 || t == 51)) {
            int wave = (t - 31) / 10;
            BossCameraShake.triggerHitstop(tele, 2, 0.58F + wave * 0.10F, 34.0D);
            float sc = 1.0F + wave * 0.28F;
            if (wave == 2) {
                BossWorldVfxManager.spawnPyroExplosion(tele, 1.25F);
            } else {
                Vec3 g = BossWorldVfxManager.snapToGround(tele);
                BossWorldVfxManager.spawnShockwaveRing(g.add(0.0D, 0.10D, 0.0D), 0xFF7A22, 1.8F * sc, 12.6F * sc, 18);
                BossWorldVfxManager.spawnThinRing(g.add(0.0D, 0.18D, 0.0D), 0xFFE878, 2.2F * sc, 14.5F * sc, 20);
                BossWorldVfxManager.spawnShards(g, 0xFF721C, 0xFFE878, 10, 0.34F * sc, 0.65F, 18, false);
                BossCameraShake.triggerTremor(tele, 0.45F + wave * 0.12F, 10, 32.0D);
            }
        } else if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE && t == 28) {
            BossCameraShake.triggerHitstop(pos, 1, 0.38F, 24.0D);
            BossWorldVfxManager.spawnPyroSlashVfx(pos, 1.50D, teleYaw, 110.0F, -20.0F, 6.4F);
            BossWorldVfxManager.spawnElementMotes(pos.add(fwd.scale(3.4D)), com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_PYRO, 10, 0.9F, 0.24F);
        } else if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE && t == 51) {
            BossCameraShake.triggerHitstop(pos, 1, 0.42F, 24.0D);
            BossWorldVfxManager.spawnPyroSlashVfx(pos, 1.60D, teleYaw, -110.0F, 20.0F, 6.6F);
            BossWorldVfxManager.spawnElementMotes(pos.add(fwd.scale(3.4D)), com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_PYRO, 10, 0.9F, 0.24F);
        } else if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE && t == 78) {
            BossCameraShake.triggerHitstop(pos, 2, 0.64F, 28.0D);
            BossWorldVfxManager.spawnPyroExplosion(pos, 0.92F);
        } else if (st == GoldflameQucusaurEntity.STATE_CHARGE_DRILL && t == 27) {
            BossCameraShake.triggerHitstop(pos, 1, 0.44F, 26.0D);
            Vec3 front = pos.add(fwd.scale(2.8D)).add(0.0D, 1.8D, 0.0D);
            BossWorldVfxManager.spawnFlash(front, 0xFFE080, 4.8F, 8.6F, 6);
            BossWorldVfxManager.spawnElementMotes(front, com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_PYRO, 12, 1.0F, 0.28F);
            BossCameraShake.triggerTremor(pos, 0.42F, 12, 26.0D);
        } else if (st == GoldflameQucusaurEntity.STATE_TAKEOFF_ROAR && t == 16) {
            BossCameraShake.triggerHitstop(pos, 2, 0.56F, 32.0D);
            BossWorldVfxManager.spawnRoarWave(pos, 0xFF8A28, 0xFFF0B0, 1.12F);
            BossAtmosphereManager.pulse(pos, 0xFF6B18, 0.40F, 82, 48.0D);
            BossCameraShake.triggerTremor(pos, 0.58F, 16, 34.0D);
        } else if (st == GoldflameQucusaurEntity.STATE_DIVE_BOMB && t == 36) {
            Vec3 divePos = entity.getSyncedDiveTarget();
            BossCameraShake.triggerHitstop(divePos, 3, 0.80F, 36.0D);
            BossWorldVfxManager.spawnPyroExplosion(divePos, 1.32F);
            BossAtmosphereManager.pulse(divePos, 0xFF5A14, 0.42F, 72, 48.0D);
        } else {
            return;
        }
        sm.lastShakeState = st;
        sm.lastShakeTick = t;
    }

    /**
     * C1-continuous ease-in windup curve: compresses slowly at the start of anticipation,
     * then accelerates smoothly to 1.0x speed right at the impact splice (no speed-jump kink).
     */
    private static float smoothWindup(float t, float origImpact, float extImpact) {
        if (t >= extImpact) return origImpact + (t - extImpact);
        float u = Mth.clamp(t / extImpact, 0.0F, 1.0F);
        float k = extImpact / origImpact;
        float a = 0.22F;
        float p = (k - a) / (1.0F - a);
        return origImpact * (a * u + (1.0F - a) * (float) Math.pow(u, p));
    }

    /**
     * Smoothly stretches anticipation windups using C1 ease-in curves and drives a 3-pulse
     * wing-slam cadence for STATE_PYRO_RING_NOVA so the boss never freezes between waves.
     */
    private static float mapExtendedWindupTime(int animState, float t) {
        return switch (animState) {
            case GoldflameQucusaurEntity.STATE_WING_SWIPE -> smoothWindup(t, 0.75F, 1.50F);
            case GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM -> smoothWindup(t, 0.80F, 1.55F);
            case GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA -> mapPyroRingNovaTime(t);
            case GoldflameQucusaurEntity.STATE_CHARGE_DRILL -> smoothWindup(t, 0.60F, 1.35F);
            case GoldflameQucusaurEntity.STATE_BREATH_SWEEP -> smoothWindup(t, 0.80F, 1.55F);
            case GoldflameQucusaurEntity.STATE_FEATHER_BARRAGE -> smoothWindup(t, 0.70F, 1.45F);
            case GoldflameQucusaurEntity.STATE_DIVE_BOMB -> smoothWindup(t, 0.55F, 1.30F);
            case GoldflameQucusaurEntity.STATE_FIREBALL_BURST -> {
                // Stretch 0.60s mount_fireball_spit over 1.10s (windup 0..0.55s -> spit at 0.55s)
                yield t < 0.55F ? smoothWindup(t, 0.28F, 0.55F) : 0.28F + (t - 0.55F) * 0.58F;
            }
            default -> t;
        };
    }

    /**
     * Maps 3.10s (62 ticks) of STATE_PYRO_RING_NOVA onto shockwave_slam (1.55s) with 3 rhythmic
     * wing-slam pulses aligned to Wave 1 (1.55s), Wave 2 (2.05s), and Wave 3 (2.55s), then recovery.
     */
    private static float mapPyroRingNovaTime(float t) {
        if (t < 1.85F) {
            // Wave 1 full windup + slam impact at 1.55s -> settles at 1.10s
            return smoothWindup(t, 0.80F, 1.55F);
        } else if (t < 2.35F) {
            // Wave 2 pulse (1.85..2.35s): quick wing lift (0.50s) -> slam peak at 2.05s (0.80s) -> settle (0.98s)
            float u = (t - 1.85F) / 0.50F;
            return u < 0.40F
                    ? Mth.lerp(u / 0.40F, 0.54F, 0.80F)
                    : Mth.lerp((u - 0.40F) / 0.60F, 0.80F, 0.98F);
        } else if (t < 2.80F) {
            // Wave 3 pulse (2.35..2.80s): quick wing lift (0.52s) -> slam peak at 2.55s (0.80s) -> follow-through (1.08s)
            float u = (t - 2.35F) / 0.45F;
            return u < 0.44F
                    ? Mth.lerp(u / 0.44F, 0.52F, 0.80F)
                    : Mth.lerp((u - 0.44F) / 0.56F, 0.80F, 1.08F);
        } else {
            // Final smooth recovery (2.80..3.10s -> clip 1.08..1.55s)
            float u = Mth.clamp((t - 2.80F) / 0.30F, 0.0F, 1.0F);
            return Mth.lerp(u, 1.08F, 1.55F);
        }
    }

    /**
     * Shared 3-layer undulating volumetric Goldflame breath torrent + jagged licking tongues & ember streaks,
     * rendered with crisp UV-scrolling pixel-art textures ({@code beam_flow.png}, {@code vfx_plasma_trail.png}).
     */
    public static void renderGoldflameBreathVfx(PoseStack poseStack, MultiBufferSource buffer, float yawDeg, float pitchDeg,
                                                double mouthHeight, double forwardOffset, float length,
                                                float clientSec, float fade) {
        if (fade <= 0.02F) return;
        poseStack.pushPose();
        float rad = (float) Math.toRadians(yawDeg);
        poseStack.translate(-Math.sin(rad) * forwardOffset, mouthHeight, Math.cos(rad) * forwardOffset);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
        Matrix4f mat = poseStack.last().pose();

        // 3 turbulent UV-scrolling jagged star-faceted flame layers
        VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
        drawTurbulentFlameJet(beamVc, mat, 0.04F, length,        0.26F, 2.05F, 12, 9, clientSec,        0.36F, 235,  52,  18, (int) (135 * fade));
        drawTurbulentFlameJet(beamVc, mat, 0.08F, length * 0.92F, 0.18F, 1.32F, 11, 8, clientSec * 1.22F, 0.30F, 255, 148,  22, (int) (185 * fade));
        drawTurbulentFlameJet(beamVc, mat, 0.12F, length * 0.78F, 0.09F, 0.52F, 10, 7, clientSec * 1.48F, 0.22F, 255, 244, 172, (int) (230 * fade));

        // 8 licking jagged outer flame-tongue blades & 14 streaking diamond ember shards
        VertexConsumer trailVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
        drawFlameTongues(trailVc, mat, 0.12F, length * 0.98F, 0.24F, 2.15F, 14, clientSec, fade);
        drawEmberStreaks(trailVc, mat, 0.20F, length * 1.05F, 0.28F, 2.45F, clientSec, fade);

        poseStack.popPose();
    }

    private static void drawTurbulentFlameJet(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd,
                                              float rStart, float rEnd, int lenSegs, int radSegs,
                                              float timeSec, float jagAmp, int r, int g, int b, int maxAlpha) {
        if (maxAlpha <= 5) return;
        for (int s = 0; s < lenSegs; s++) {
            float u0 = s / (float) lenSegs;
            float u1 = (s + 1) / (float) lenSegs;
            float z0 = -Mth.lerp(u0, zStart, zEnd);
            float z1 = -Mth.lerp(u1, zStart, zEnd);

            // Dynamic S-whip centerline turbulence so the stream never looks like a rigid pipe
            float whip0 = u0 * u0;
            float whip1 = u1 * u1;
            float cx0 = Mth.sin(u0 * 7.5F - timeSec * 17.0F) * 0.34F * whip0;
            float cy0 = Mth.cos(u0 * 6.2F - timeSec * 14.0F) * 0.28F * whip0;
            float cx1 = Mth.sin(u1 * 7.5F - timeSec * 17.0F) * 0.34F * whip1;
            float cy1 = Mth.cos(u1 * 6.2F - timeSec * 14.0F) * 0.28F * whip1;

            float baseR0 = Mth.lerp(u0 * 0.72F + u0 * u0 * 0.28F, rStart, rEnd);
            float baseR1 = Mth.lerp(u1 * 0.72F + u1 * u1 * 0.28F, rStart, rEnd);
            float env0 = (u0 < 0.10F ? (u0 / 0.10F) : 1.0F) * (1.0F - u0 * u0);
            float env1 = (u1 < 0.10F ? (u1 / 0.10F) : 1.0F) * (1.0F - u1 * u1);
            int a0 = Mth.clamp((int) (maxAlpha * env0), 0, 255);
            int a1 = Mth.clamp((int) (maxAlpha * env1), 0, 255);
            float tv0 = u0 * 3.0F - timeSec * 5.0F;
            float tv1 = u1 * 3.0F - timeSec * 5.0F;

            for (int i = 0; i < radSegs; i++) {
                float ang0 = (float) (Math.PI * 2.0D * i / radSegs);
                float ang1 = (float) (Math.PI * 2.0D * (i + 1) / radSegs);
                float tu0 = (float) i / radSegs * 2.0F;
                float tu1 = (float) (i + 1) / radSegs * 2.0F;

                float jag00 = 1.0F + jagAmp * Mth.sin(ang0 * 5.0F + u0 * 9.0F - timeSec * 20.0F)
                        + (jagAmp * 0.6F) * Mth.cos(ang0 * 3.0F - u0 * 12.0F + timeSec * 15.0F);
                float jag01 = 1.0F + jagAmp * Mth.sin(ang1 * 5.0F + u0 * 9.0F - timeSec * 20.0F)
                        + (jagAmp * 0.6F) * Mth.cos(ang1 * 3.0F - u0 * 12.0F + timeSec * 15.0F);
                float jag10 = 1.0F + jagAmp * Mth.sin(ang0 * 5.0F + u1 * 9.0F - timeSec * 20.0F)
                        + (jagAmp * 0.6F) * Mth.cos(ang0 * 3.0F - u1 * 12.0F + timeSec * 15.0F);
                float jag11 = 1.0F + jagAmp * Mth.sin(ang1 * 5.0F + u1 * 9.0F - timeSec * 20.0F)
                        + (jagAmp * 0.6F) * Mth.cos(ang1 * 3.0F - u1 * 12.0F + timeSec * 15.0F);

                float r00 = Math.max(0.03F, baseR0 * jag00);
                float r01 = Math.max(0.03F, baseR0 * jag01);
                float r10 = Math.max(0.03F, baseR1 * jag10);
                float r11 = Math.max(0.03F, baseR1 * jag11);

                float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
                float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);
                GenshinVfxHelper.vfxVertex(vc, mat, cx0 + c0 * r00, cy0 + s0 * r00, z0, tu0, tv0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, cx0 + c1 * r01, cy0 + s1 * r01, z0, tu1, tv0, r, g, b, a0);
                GenshinVfxHelper.vfxVertex(vc, mat, cx1 + c1 * r11, cy1 + s1 * r11, z1, tu1, tv1, r, g, b, a1);
                GenshinVfxHelper.vfxVertex(vc, mat, cx1 + c0 * r10, cy1 + s0 * r10, z1, tu0, tv1, r, g, b, a1);
            }
        }
    }

    /** Jagged roaring flame-tongue blades licking outward around the breath jet. */
    private static void drawFlameTongues(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd,
                                         float rStart, float rEnd, int segs, float timeSec, float fade) {
        int tongues = 8;
        for (int t = 0; t < tongues; t++) {
            float baseAng = t * (Mth.TWO_PI / tongues) + (t % 2 == 0 ? 0.15F : -0.15F);
            boolean golden = (t % 2 == 0);
            int cr = 255;
            int cg = golden ? 192 : 92;
            int cb = golden ? 52 : 20;
            for (int i = 0; i < segs; i++) {
                float u0 = i / (float) segs;
                float u1 = (i + 1) / (float) segs;
                float z0 = -Mth.lerp(u0, zStart, zEnd);
                float z1 = -Mth.lerp(u1, zStart, zEnd);

                float spike0 = 0.55F + 0.65F * Math.abs(Mth.sin(u0 * 14.0F - timeSec * 24.0F + t * 1.7F));
                float spike1 = 0.55F + 0.65F * Math.abs(Mth.sin(u1 * 14.0F - timeSec * 24.0F + t * 1.7F));
                float rIn0 = Mth.lerp(u0, rStart * 0.6F, rEnd * 0.55F);
                float rIn1 = Mth.lerp(u1, rStart * 0.6F, rEnd * 0.55F);
                float rOut0 = rIn0 + (0.22F + u0 * 1.15F) * spike0;
                float rOut1 = rIn1 + (0.22F + u1 * 1.15F) * spike1;

                float ang0 = baseAng + u0 * 3.2F * (golden ? 1.0F : -1.0F) - timeSec * (golden ? 7.5F : -6.2F);
                float ang1 = baseAng + u1 * 3.2F * (golden ? 1.0F : -1.0F) - timeSec * (golden ? 7.5F : -6.2F);

                int aIn0 = Mth.clamp((int) (205 * fade * (1.0F - u0 * 0.85F)), 0, 255);
                int aIn1 = Mth.clamp((int) (205 * fade * (1.0F - u1 * 0.85F)), 0, 255);
                int aOut0 = Mth.clamp((int) (145 * fade * (1.0F - u0)), 0, 255);
                int aOut1 = Mth.clamp((int) (145 * fade * (1.0F - u1)), 0, 255);

                float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
                float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * rIn0, s0 * rIn0, z0, u0, 0.5F, 255, 240, 155, aIn0);
                GenshinVfxHelper.vfxVertex(vc, mat, c0 * rOut0, s0 * rOut0, z0, u0, 0.0F, cr, cg, cb, aOut0);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * rOut1, s1 * rOut1, z1, u1, 0.0F, cr, cg, cb, aOut1);
                GenshinVfxHelper.vfxVertex(vc, mat, c1 * rIn1, s1 * rIn1, z1, u1, 0.5F, 255, 240, 155, aIn1);
            }
        }
    }

    /** Fast-streaking diamond ember shards shooting outward along the breath torrent. */
    private static void drawEmberStreaks(VertexConsumer vc, Matrix4f mat, float zStart, float zEnd,
                                         float rStart, float rEnd, float timeSec, float fade) {
        int count = 14;
        for (int i = 0; i < count; i++) {
            float cycle = ((timeSec * (2.2F + (i % 4) * 0.35F) + i * 0.19F) % 1.0F);
            float uTail = Math.max(0.0F, cycle - 0.14F);
            float uHead = cycle;
            float zTail = -Mth.lerp(uTail, zStart, zEnd);
            float zHead = -Mth.lerp(uHead, zStart, zEnd);
            float ang = i * 2.39996F + cycle * 2.4F;
            float radTail = Mth.lerp(uTail, rStart, rEnd) * (0.85F + (i % 3) * 0.18F);
            float radHead = Mth.lerp(uHead, rStart, rEnd) * (0.95F + (i % 3) * 0.22F);
            float c = Mth.cos(ang), s = Mth.sin(ang);
            float px = -s * 0.12F, py = c * 0.12F;
            int aHead = Mth.clamp((int) (240 * fade * (1.0F - uHead * 0.7F)), 0, 255);
            int aTail = Mth.clamp((int) (110 * fade * (1.0F - uTail)), 0, 255);
            GenshinVfxHelper.vfxVertex(vc, mat, c * radTail - px, s * radTail - py, zTail, 1.0F, 0.0F, 255, 110, 24, aTail);
            GenshinVfxHelper.vfxVertex(vc, mat, c * radTail + px, s * radTail + py, zTail, 1.0F, 1.0F, 255, 110, 24, aTail);
            GenshinVfxHelper.vfxVertex(vc, mat, c * radHead + px * 0.5F, s * radHead + py * 0.5F, zHead, 0.0F, 1.0F, 255, 248, 185, aHead);
            GenshinVfxHelper.vfxVertex(vc, mat, c * radHead - px * 0.5F, s * radHead - py * 0.5F, zHead, 0.0F, 0.0F, 255, 248, 185, aHead);
        }
    }

    private static void renderTelegraphZones(GoldflameQucusaurEntity entity, float bodyYaw, float partialTicks,
                                             float clientSec, PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();

        if (st == GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM && ticks <= 32.0F) {
            float prog = Mth.clamp(ticks / 31.0F, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.02D, oz, 9.0F, prog);
        } else if (st == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA && ticks <= 52.0F) {
            if (ticks <= 32.0F) {
                float p1 = Mth.clamp(ticks / 31.0F, 0.0F, 1.0F);
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.06D, oz, 4.8F, p1);
            }
            if (ticks <= 42.0F) {
                float p2 = Mth.clamp(ticks / 41.0F, 0.0F, 1.0F);
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 9.0F, p2);
            }
            float p3 = Mth.clamp(ticks / 51.0F, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.02D, oz, 13.2F, p3);
        } else if (st == GoldflameQucusaurEntity.STATE_BREATH_SWEEP && ticks <= 31.0F) {
            GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.02D, oz, lockedYaw, 15.5F, 38.0F, Mth.clamp(ticks / 31.0F, 0.0F, 1.0F));
        } else if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE) {
            if (ticks <= 30.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.02D, oz, lockedYaw, 7.6F, 108.0F, Mth.clamp(ticks / 30.0F, 0.0F, 1.0F));
            } else if (ticks >= 37.0F && ticks <= 53.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.02D, oz, lockedYaw, 7.6F, 108.0F, Mth.clamp((ticks - 37.0F) / 16.0F, 0.0F, 1.0F));
            } else if (ticks >= 61.0F && ticks <= 76.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.02D, oz, 6.8F, Mth.clamp((ticks - 61.0F) / 15.0F, 0.0F, 1.0F));
            }
        } else if (st == GoldflameQucusaurEntity.STATE_CHARGE_DRILL && ticks <= 27.0F) {
            GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.02D, oz, lockedYaw, 3.6F, 16.0F, Mth.clamp(ticks / 27.0F, 0.0F, 1.0F));
        } else if (st == GoldflameQucusaurEntity.STATE_DIVE_BOMB && ticks <= 40.0F) {
            Vec3 tgt = entity.getSyncedDiveTarget();
            float rad = entity.isFeatherBrokenThisCycle() ? 5.5F : 8.0F;
            float prog = Mth.clamp(ticks / 26.0F, 0.0F, 1.0F);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, tgt.x - ex, tgt.y - ey + 0.02D, tgt.z - ez, rad, prog);
        }
    }

    private static void renderCombatVfx(GoldflameQucusaurEntity entity, float bodyYaw, float partialTicks,
                                        float clientSec, PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float t = entity.getStateTicks() + partialTicks;

        // 1. Golden Flame Form rotating solar aura halo (strictly during airborne Golden Flame states)
        if (entity.isGoldenFlameActive() && entity.isAirborneState()) {
            float pulse = 0.78F + 0.22F * Mth.sin(clientSec * 7.5F);
            VertexConsumer ringVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
            poseStack.pushPose();
            poseStack.translate(0.0D, 2.0D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(clientSec * 85.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(18.0F));
            GenshinVfxHelper.drawTexturedFlatRing(ringVc, poseStack.last().pose(), 0.0F, 3.6F, clientSec * 1.2F, 255, 185, 42, (int) (185 * pulse));
            poseStack.mulPose(Axis.XP.rotationDegrees(-36.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-clientSec * 140.0F));
            GenshinVfxHelper.drawTexturedFlatRing(ringVc, poseStack.last().pose(), 0.0F, 3.05F, -clientSec * 1.6F, 255, 92, 24, (int) (165 * pulse));
            poseStack.popPose();
        }

        // 2. Wing Swipe 3-hit combo: textured golden-crimson slash crescents + Cyclone Dash ring
        if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE) {
            float lockedYaw = entity.getSyncedTelegraphYaw();
            VertexConsumer slashVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_ARC_TEX));
            if (t >= 27.0F && t <= 36.0F) {
                float p = Mth.clamp((t - 27.0F) / 9.0F, 0.0F, 1.0F);
                float fade = Mth.clamp(1.0F - Math.abs(p - 0.45F) * 1.65F, 0.0F, 1.0F);
                float leadDeg = lockedYaw - 105.0F + p * 215.0F;
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg, 132.0F, -1.0F, 2.4F, 6.8F, 1.35F, fade);
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg - 6.0F, 95.0F, -1.0F, 3.6F, 6.5F, 1.28F, fade * 0.72F);
            } else if (t >= 50.0F && t <= 59.0F) {
                float p = Mth.clamp((t - 50.0F) / 9.0F, 0.0F, 1.0F);
                float fade = Mth.clamp(1.0F - Math.abs(p - 0.45F) * 1.65F, 0.0F, 1.0F);
                float leadDeg = lockedYaw + 105.0F - p * 215.0F;
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg, 132.0F, 1.0F, 2.4F, 6.8F, 1.45F, fade);
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg + 6.0F, 95.0F, 1.0F, 3.6F, 6.5F, 1.38F, fade * 0.72F);
            } else if (t >= 75.0F && t <= 87.0F) {
                float p = Mth.clamp((t - 75.0F) / 12.0F, 0.0F, 1.0F);
                float fade = p < 0.2F ? p / 0.2F : (p > 0.75F ? (1.0F - p) / 0.25F : 1.0F);
                float leadDeg = bodyYaw - p * 540.0F;
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg, 168.0F, 1.0F, 2.0F, 6.3F, 1.20F, fade);
                drawFlameSlashCrescent(poseStack, slashVc, leadDeg + 180.0F, 150.0F, 1.0F, 1.8F, 5.5F, 1.75F, fade * 0.85F);
            }
        }

        // 2b. Breath Sweep volumetric Goldflame torrent aimed toward target with focused +-16 deg sweep (ticks 32..59)
        if (st == GoldflameQucusaurEntity.STATE_BREATH_SWEEP && t >= 32.0F && t <= 59.0F) {
            float prog = Mth.clamp((t - 32.0F) / 27.0F, 0.0F, 1.0F);
            float fade = prog < 0.12F ? prog / 0.12F : (prog > 0.82F ? (1.0F - prog) / 0.18F : 1.0F);
            float sweepYaw = bodyYaw + Mth.lerp(prog, -16.0F, 16.0F);
            float pitch = entity.getSyncedBreathPitch();
            Vec3 mouthOff = entity.getClientMouthOffset();
            if (mouthOff != null) {
                poseStack.pushPose();
                poseStack.translate(mouthOff.x, mouthOff.y, mouthOff.z);
                renderGoldflameBreathVfx(poseStack, buffer, sweepYaw, pitch, 0.0D, 0.0D, 14.5F, clientSec, fade * 0.88F);
                poseStack.popPose();
            } else {
                renderGoldflameBreathVfx(poseStack, buffer, sweepYaw, pitch, 3.9D, 3.6D, 14.5F, clientSec, fade * 0.88F);
            }
        }

        // 2c. Aerial Swoop Breath volumetric downward Goldflame stream (ticks 25..62)
        if (st == GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH && t >= 25.0F && t <= 62.0F) {
            float prog = Mth.clamp((t - 25.0F) / 37.0F, 0.0F, 1.0F);
            float fade = prog < 0.10F ? prog / 0.10F : (prog > 0.85F ? (1.0F - prog) / 0.15F : 1.0F);
            float pitch = entity.getSyncedBreathPitch();
            Vec3 mouthOff = entity.getClientMouthOffset();
            if (mouthOff != null) {
                poseStack.pushPose();
                poseStack.translate(mouthOff.x, mouthOff.y, mouthOff.z);
                renderGoldflameBreathVfx(poseStack, buffer, bodyYaw, pitch, 0.0D, 0.0D, 16.0F, clientSec, fade * 0.90F);
                poseStack.popPose();
            } else {
                renderGoldflameBreathVfx(poseStack, buffer, bodyYaw, pitch, 2.8D, 3.1D, 16.0F, clientSec, fade * 0.90F);
            }
        }

        // 3. Shockwave Slam: expanding textured shockwave ring
        if (st == GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM && t >= 31.0F && t <= 44.0F) {
            float p = Mth.clamp((t - 31.0F) / 13.0F, 0.0F, 1.0F);
            float fade = 1.0F - p * p;
            float rOut = Mth.lerp(p, 2.2F, 9.6F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.22D + p * 0.35D, 0.0D);
            Matrix4f rm = poseStack.last().pose();
            VertexConsumer swVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
            GenshinVfxHelper.drawTexturedFlatRing(swVc, rm, 0.0F, rOut, clientSec * 0.8F, 255, 135, 28, (int) (235 * fade));
            VertexConsumer thinVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
            GenshinVfxHelper.drawTexturedFlatRing(thinVc, rm, 0.04F, rOut * 0.96F, -clientSec * 1.1F, 255, 240, 155, (int) (245 * fade));
            poseStack.popPose();
        }

        // 4. Pyro Ring Nova: 3 expanding concentric textured eruption rings
        if (st == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA && t >= 31.0F && t <= 62.0F) {
            VertexConsumer swVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.SHOCKWAVE_RING_TEX));
            VertexConsumer thinVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
            for (int wave = 0; wave < 3; wave++) {
                float wt = t - (31.0F + wave * 10.0F);
                if (wt >= 0.0F && wt <= 12.0F) {
                    float p = Mth.clamp(wt / 12.0F, 0.0F, 1.0F);
                    float fade = 1.0F - p * p;
                    float baseR = wave == 0 ? 1.8F : (wave == 1 ? 4.4F : 8.4F);
                    float endR = wave == 0 ? 5.2F : (wave == 1 ? 9.4F : 13.6F);
                    float rOut = Mth.lerp(p, baseR, endR);
                    poseStack.pushPose();
                    poseStack.translate(0.0D, 0.24D + p * 0.55D, 0.0D);
                    Matrix4f rm = poseStack.last().pose();
                    GenshinVfxHelper.drawTexturedFlatRing(swVc, rm, 0.0F, rOut, wave + clientSec * 0.7F, 255, 110 + wave * 25, 24, (int) (235 * fade));
                    GenshinVfxHelper.drawTexturedFlatRing(thinVc, rm, 0.04F, rOut * 0.96F, -clientSec * 0.9F, 255, 245, 168, (int) (245 * fade));
                    poseStack.popPose();
                }
            }
        }

        // 5. Charge Drill: 3D conical helical golden-flame drill shroud wrapped around the charging wyvern
        if (st == GoldflameQucusaurEntity.STATE_CHARGE_DRILL && t >= 26.0F && t <= 44.0F) {
            float p = Mth.clamp((t - 26.0F) / 18.0F, 0.0F, 1.0F);
            float fade = p < 0.15F ? p / 0.15F : (p > 0.80F ? (1.0F - p) / 0.20F : 1.0F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 2.0D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            Matrix4f mat = poseStack.last().pose();
            VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
            drawTurbulentFlameJet(beamVc, mat, -3.5F, 5.2F, 2.55F, 0.35F, 10, 10, clientSec * 1.9F, 0.28F, 255, 115, 22, (int) (195 * fade));
            VertexConsumer trailVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
            drawFlameTongues(trailVc, mat, -3.2F, 5.0F, 2.35F, 0.25F, 12, clientSec * 2.2F, fade);
            poseStack.popPose();
        }

        // 6. Dive Bomb: blazing reentry meteor shroud around diving dragon
        if (st == GoldflameQucusaurEntity.STATE_DIVE_BOMB && t >= 25.0F && t <= 45.0F) {
            float p = Mth.clamp((t - 25.0F) / 20.0F, 0.0F, 1.0F);
            float fade = p < 0.15F ? p / 0.15F : (p > 0.85F ? (1.0F - p) / 0.15F : 1.0F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 1.8D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(58.0F));
            Matrix4f mat = poseStack.last().pose();
            VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.BEAM_FLOW_TEX));
            drawTurbulentFlameJet(beamVc, mat, -2.5F, 5.5F, 2.8F, 0.45F, 10, 10, clientSec * 2.1F, 0.32F, 255, 92, 18, (int) (210 * fade));
            VertexConsumer trailVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.PLASMA_TRAIL_TEX));
            drawFlameTongues(trailVc, mat, -2.2F, 5.2F, 2.6F, 0.30F, 12, clientSec * 2.4F, fade);
            poseStack.popPose();
        }
    }

    private static void drawFlameSlashCrescent(PoseStack poseStack, VertexConsumer vc,
                                               float leadDeg, float arcDeg, float trailSign,
                                               float rIn, float rOut, float yH, float alphaMul) {
        if (alphaMul <= 0.02F) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, yH, 0.0D);
        Matrix4f m = poseStack.last().pose();
        int segs = 22;
        float rMid = rIn + (rOut - rIn) * 0.62F;
        for (int i = 0; i < segs; i++) {
            float u0 = i / (float) segs;
            float u1 = (i + 1) / (float) segs;
            float d0 = (leadDeg + trailSign * u0 * arcDeg) * Mth.DEG_TO_RAD;
            float d1 = (leadDeg + trailSign * u1 * arcDeg) * Mth.DEG_TO_RAD;
            float dx0 = -Mth.sin(d0), dz0 = Mth.cos(d0);
            float dx1 = -Mth.sin(d1), dz1 = Mth.cos(d1);

            float taper0 = (u0 < 0.08F ? u0 / 0.08F : 1.0F) * (1.0F - u0 * 0.85F);
            float taper1 = (u1 < 0.08F ? u1 / 0.08F : 1.0F) * (1.0F - u1 * 0.85F);
            float ro0 = Mth.lerp(taper0, rIn + 0.35F, rOut);
            float ro1 = Mth.lerp(taper1, rIn + 0.35F, rOut);
            float rm0 = Mth.lerp(taper0, rIn + 0.25F, rMid);
            float rm1 = Mth.lerp(taper1, rIn + 0.25F, rMid);

            int aCore0 = Mth.clamp((int) (245 * alphaMul * taper0), 0, 255);
            int aCore1 = Mth.clamp((int) (245 * alphaMul * taper1), 0, 255);
            int aGlow0 = Mth.clamp((int) (195 * alphaMul * taper0), 0, 255);
            int aGlow1 = Mth.clamp((int) (195 * alphaMul * taper1), 0, 255);

            // Inner crimson-orange flame body (UV-mapped slash arc)
            GenshinVfxHelper.vfxVertex(vc, m, dx0 * rIn, -0.18F, dz0 * rIn, u0, 1.0F, 235, 58, 18, 0);
            GenshinVfxHelper.vfxVertex(vc, m, dx0 * rm0,  0.00F, dz0 * rm0, u0, 0.35F, 255, 138, 24, aGlow0);
            GenshinVfxHelper.vfxVertex(vc, m, dx1 * rm1,  0.00F, dz1 * rm1, u1, 0.35F, 255, 138, 24, aGlow1);
            GenshinVfxHelper.vfxVertex(vc, m, dx1 * rIn, -0.18F, dz1 * rIn, u1, 1.0F, 235, 58, 18, 0);

            // Outer blazing white-gold razor edge
            GenshinVfxHelper.vfxVertex(vc, m, dx0 * rm0,  0.00F, dz0 * rm0, u0, 0.35F, 255, 170, 32, aGlow0);
            GenshinVfxHelper.vfxVertex(vc, m, dx0 * ro0,  0.14F, dz0 * ro0, u0, 0.0F, 255, 248, 178, aCore0);
            GenshinVfxHelper.vfxVertex(vc, m, dx1 * ro1,  0.14F, dz1 * ro1, u1, 0.0F, 255, 248, 178, aCore1);
            GenshinVfxHelper.vfxVertex(vc, m, dx1 * rm1,  0.00F, dz1 * rm1, u1, 0.35F, 255, 170, 32, aGlow1);
        }
        poseStack.popPose();
    }
}
