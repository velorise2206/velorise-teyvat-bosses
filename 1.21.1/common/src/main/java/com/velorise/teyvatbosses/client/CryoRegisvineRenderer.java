package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.CryoRegisvineAnimations;
import com.velorise.teyvatbosses.client.model.CryoRegisvineModel;
import com.velorise.teyvatbosses.client.model.DynamicBoneChain;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.CryoRegisvineEntity;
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
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Overhauled Genshin-accurate renderer for CryoRegisvineEntity with:
 * <ul>
 *   <li><b>Fixed Grounded Roots:</b> {@code root_base} & {@code root_core} remain permanently anchored at spawn
 *       {@link CryoRegisvineEntity#getRootYaw()} - ONLY the upper stem joint ({@code stem_1.yRot}) rotates smoothly
 *       to track the player!</li>
 *   <li><b>True Pose-Snapshot Animation State Machine:</b> Captures every bone's live pose before any state/clip
 *       switch and cross-fades over 8 ticks (0.40s) using shortest-angle radian interpolation ({@code lerpAngleRad}),
 *       completely eliminating 1-frame reset snaps and 360 deg backwards unwind spins after {@code flail_360}/{@code rotary_spray_beam}.</li>
 *   <li><b>Matrix-Verified Slash & Laser Alignment:</b> All 3D slash crescents ({@code flail_360}, {@code spin_frost_ring},
 *       {@code half_flail_combo}) sweep in the exact world-space direction of {@code stem_1.yRot}.</li>
 * </ul>
 */
public class CryoRegisvineRenderer extends EntityRenderer<CryoRegisvineEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_regisvine_boss.png");
    public static final ResourceLocation EMISSIVE_TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_regisvine_boss_emissive.png");
    private static final ResourceLocation BEAM_TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_frost_beam.png");
    private static final ResourceLocation FLARE_TEXTURE = TeyvatBossesConstants.id("textures/entity/cryo_beam_flare.png");
    private static final ResourceLocation FROST_PATCH_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_frost_patch.png");
    private static final ResourceLocation FROST_RING_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_frost_ring_tile.png");
    private static final ResourceLocation SNOWFLAKE_GLINT_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_snowflake_glint.png");
    private static final ResourceLocation CORE_BAR_TEX = TeyvatBossesConstants.id("textures/vfx/cryo_core_bar.png");
    private static final ResourceLocation MUSIC_ID = TeyvatBossesConstants.id("music.cryo_regisvine_theme");
    private static final float BOSS_RENDER_SCALE = 2.4F;
    private static final float BLEND_DURATION_TICKS = 10.0F;

    private static final String[] ALL_BONES = {
            "root", "root_base", "root_core",
            "stem_1", "stem_2", "stem_3", "neck", "corolla_head", "corolla_core",
            "petal_ur", "petal_ul", "petal_lr", "petal_ll", "back_sepal_r", "back_sepal_l",
            "lash_r_base", "lash_r_mid", "lash_r_tip",
            "lash_l_base", "lash_l_mid", "lash_l_tip",
            "frost_ring"
    };

    private static final String[] CHAIN_ROOT_CORE = {
            "root", "root_base", "root_core"
    };
    private static final String[] CHAIN_COROLLA_CORE = {
            "root", "root_base", "stem_1", "stem_2", "stem_3", "neck", "corolla_head", "corolla_core"
    };
    private static final String[] CHAIN_ROTARY = {
            "root", "root_base", "stem_1", "stem_2", "stem_3", "neck", "corolla_head", "rotary_beam"
    };
    private static final String[] CHAIN_LASH_R = {
            "root", "root_base", "stem_1", "stem_2", "stem_3", "neck", "corolla_head",
            "lash_r_base", "lash_r_mid", "lash_r_tip", "lash_beam_r"
    };
    private static final String[] CHAIN_LASH_L = {
            "root", "root_base", "stem_1", "stem_2", "stem_3", "neck", "corolla_head",
            "lash_l_base", "lash_l_mid", "lash_l_tip", "lash_beam_l"
    };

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

    private static final DynamicBoneChain.Config PETAL_UR_CFG = new DynamicBoneChain.Config(
            new String[]{"petal_ur"}, 10.0F, 0.85F, 0.12F, 0.10F, 0.0014F, 0.0F, 0.03F, 2.9F, 0.032F, 0.14F, 0.10F, 0.45F, 0.30F, 0.12F);
    private static final DynamicBoneChain.Config PETAL_UL_CFG = new DynamicBoneChain.Config(
            new String[]{"petal_ul"}, 10.0F, 0.85F, 0.12F, 0.10F, -0.0014F, 0.0F, 0.03F, 3.0F, 0.032F, 0.14F, 0.10F, 0.45F, 0.30F, 0.12F);
    private static final DynamicBoneChain.Config PETAL_LR_CFG = new DynamicBoneChain.Config(
            new String[]{"petal_lr"}, 9.6F, 0.85F, 0.14F, 0.12F, 0.0015F, 0.0F, 0.03F, 2.7F, 0.035F, 0.15F, 0.10F, 0.45F, 0.30F, 0.12F);
    private static final DynamicBoneChain.Config PETAL_LL_CFG = new DynamicBoneChain.Config(
            new String[]{"petal_ll"}, 9.6F, 0.85F, 0.14F, 0.12F, -0.0015F, 0.0F, 0.03F, 2.8F, 0.035F, 0.15F, 0.10F, 0.45F, 0.30F, 0.12F);
    private static final DynamicBoneChain.Config SEPAL_R_CFG = new DynamicBoneChain.Config(
            new String[]{"back_sepal_r"}, 9.0F, 0.85F, 0.15F, 0.12F, 0.0016F, 0.0F, 0.03F, 2.5F, 0.038F, 0.16F, 0.12F, 0.40F, 0.25F, 0.14F);
    private static final DynamicBoneChain.Config SEPAL_L_CFG = new DynamicBoneChain.Config(
            new String[]{"back_sepal_l"}, 9.0F, 0.85F, 0.15F, 0.12F, -0.0016F, 0.0F, 0.03F, 2.6F, 0.038F, 0.16F, 0.12F, 0.40F, 0.25F, 0.14F);
    private static final DynamicBoneChain.Config LASH_R_CFG = new DynamicBoneChain.Config(
            new String[]{"lash_r_base", "lash_r_mid", "lash_r_tip"}, 8.2F, 0.78F, 0.24F, 0.18F, 0.0020F, 0.0F, 0.04F, 2.4F, 0.048F, 0.22F, 0.16F, 0.55F, 0.30F, 0.18F);
    private static final DynamicBoneChain.Config LASH_L_CFG = new DynamicBoneChain.Config(
            new String[]{"lash_l_base", "lash_l_mid", "lash_l_tip"}, 8.2F, 0.78F, 0.24F, 0.18F, -0.0020F, 0.0F, 0.04F, 2.5F, 0.048F, 0.22F, 0.16F, 0.55F, 0.30F, 0.18F);

    private static final class AnimStateMachine {
        String lastClip = null;
        int lastEpoch = -1;
        float blendStartLiveTick = -100.0F;
        float frozenEvalSec = 0.0F;
        float lastLiveSec = 0.0F;
        boolean wasHitstop = false;
        boolean hasLastPose = false;
        int lastImpactEpoch = -1;
        float smoothShieldTrail = 1.0F;
        float lastShieldTime = -1.0F;
        int rotarySweepEpoch = -1;
        float rotaryStartRad = 0.0F;
        float rotaryLastBeamRad = 0.0F;
        float rotaryAccumArc = 0.0F;
        boolean rotaryTracked = false;
        final Map<String, BonePose> fromPose = new HashMap<>();
        final Map<String, BonePose> lastPose = new HashMap<>();
        final DynamicBoneChain.State petalUR = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State petalUL = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State petalLR = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State petalLL = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State sepalR = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State sepalL = new DynamicBoneChain.State(1);
        final DynamicBoneChain.State lashR = new DynamicBoneChain.State(3);
        final DynamicBoneChain.State lashL = new DynamicBoneChain.State(3);
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(4.0F, 7.8F, 1.4F, 2);
    }

    private final CryoRegisvineModel<CryoRegisvineEntity> model;
    private final CryoRegisvineModel<CryoRegisvineEntity> emissiveModel;
    private final Map<CryoRegisvineEntity, AnimStateMachine> stateMachines = new WeakHashMap<>();

    public CryoRegisvineRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 3.9F;
        this.model = new CryoRegisvineModel<>(context.bakeLayer(CryoRegisvineModel.LAYER_LOCATION));
        this.emissiveModel = new CryoRegisvineModel<>(context.bakeLayer(CryoRegisvineModel.LAYER_LOCATION_EMISSIVE));
    }

    private static void hideBone(CryoRegisvineModel<?> model, String name) {
        ModelPart part = model.getBone(name);
        if (part != null) {
            part.visible = false;
            part.xScale = 0.0F;
            part.yScale = 0.0F;
            part.zScale = 0.0F;
        }
    }

    private static float wrapRad(float rad) {
        float twoPi = (float) (Math.PI * 2.0D);
        float r = rad % twoPi;
        if (r > Math.PI) r -= twoPi;
        if (r < -Math.PI) r += twoPi;
        return r;
    }

    private static float lerpAngleRad(float from, float to, float alpha) {
        float diff = wrapRad(to - from);
        return from + diff * alpha;
    }

    @Override
    public void render(
            CryoRegisvineEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float liveTick = entity.tickCount + partialTicks;
        float rootYaw = entity.getRootYaw();
        float stemWorldYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float stemDeltaYawRad = Mth.wrapDegrees(stemWorldYaw - rootYaw) * Mth.DEG_TO_RAD;

        float animTicksF = entity.getAnimTick() + partialTicks;
        float currSec = animTicksF / 20.0F;
        String currClip = entity.getCurrentAnimName();
        int currEpoch = entity.getAnimEpoch();

        boolean musicActive = entity.isAlive() && entity.hasActiveCombatTarget() && (entity.getBossState() == CryoRegisvineEntity.STATE_COMBAT || entity.getBossState() == CryoRegisvineEntity.STATE_STUNNED);
        BossMusicManager.update(entity, MUSIC_ID, musicActive, () -> entity.hasActiveCombatTarget() && (entity.getBossState() == CryoRegisvineEntity.STATE_COMBAT || entity.getBossState() == CryoRegisvineEntity.STATE_STUNNED));
        AnimStateMachine sm = stateMachines.computeIfAbsent(entity, k -> new AnimStateMachine());
        if (sm.lastClip != null && (!sm.lastClip.equals(currClip) || sm.lastEpoch != currEpoch)) {
            // Snapshot exact rendered pose of previous frame as blend origin!
            if (sm.hasLastPose) {
                for (Map.Entry<String, BonePose> e : sm.lastPose.entrySet()) {
                    sm.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
                sm.blendStartLiveTick = liveTick;
            }
        }
        sm.lastClip = currClip;
        sm.lastEpoch = currEpoch;

        // Unified AAA hitstop, tremor, atmosphere & bespoke pixel cryo VFX across all major Cryo Regisvine attacks
        Vec3 ePos = entity.position();
        if (entity.getBossState() == CryoRegisvineEntity.STATE_STUNNED && entity.getAnimTick() <= 2 && sm.lastImpactEpoch != currEpoch) {
            sm.lastImpactEpoch = currEpoch;
            BossCameraShake.triggerHitstop(ePos.add(0.0D, 2.0D, 0.0D), 4, 0.62F, 46.0D);
            BossWorldVfxManager.spawnCryoShatter(ePos, 1.38F);
            BossAtmosphereManager.pulse(ePos, 0x62E2FF, 0.32F, 52, 42.0D);
        } else if (entity.getBossState() == CryoRegisvineEntity.STATE_COMBAT) {
            int cAnim = entity.getAnimId();
            int cTick = entity.getAnimTick();
            if ((cAnim == CryoRegisvineEntity.ANIM_FLAIL_360 || cAnim == CryoRegisvineEntity.ANIM_SPIN_FROST_RING)
                    && cTick >= 13 && cTick <= 16 && sm.lastImpactEpoch != currEpoch) {
                sm.lastImpactEpoch = currEpoch;
                BossCameraShake.triggerTremor(ePos, 0.54F, 14, 38.0D);
                BossWorldVfxManager.spawnSlashVfx(ePos, 1.05D, stemWorldYaw, -150.0F, 0.0F, 0x4CD8FF, 0xE8FCFF, 9.0F);
                BossWorldVfxManager.spawnCryoShatter(ePos, 1.18F);
                BossAtmosphereManager.pulse(ePos, 0x5AD8FF, 0.34F, 64, 44.0D);
            } else if (cAnim == CryoRegisvineEntity.ANIM_HALF_FLAIL_COMBO) {
                if (cTick >= 14 && cTick <= 16 && sm.lastImpactEpoch != currEpoch) {
                    sm.lastImpactEpoch = currEpoch;
                    BossCameraShake.triggerTremor(ePos, 0.44F, 10, 36.0D);
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.0D, stemWorldYaw, -125.0F, 8.0F, 0x4CD8FF, 0xE8FCFF, 8.6F);
                } else if (cTick >= 30 && cTick <= 32 && sm.lastImpactEpoch != currEpoch + 1000) {
                    sm.lastImpactEpoch = currEpoch + 1000;
                    BossCameraShake.triggerTremor(ePos, 0.48F, 12, 36.0D);
                    BossWorldVfxManager.spawnSlashVfx(ePos, 1.0D, stemWorldYaw, 125.0F, -8.0F, 0x4CD8FF, 0xE8FCFF, 8.8F);
                    BossWorldVfxManager.spawnCryoShatter(ePos, 1.05F);
                } else if (cTick >= 58 && cTick <= 60 && sm.lastImpactEpoch != currEpoch + 2000) {
                    sm.lastImpactEpoch = currEpoch + 2000;
                    float rad = stemWorldYaw * Mth.DEG_TO_RAD;
                    Vec3 slamPos = ePos.add(-Mth.sin(rad) * 4.9D, 0.0D, Mth.cos(rad) * 4.9D);
                    BossCameraShake.triggerHitstop(slamPos, 3, 0.60F, 42.0D);
                    BossWorldVfxManager.spawnCryoShatter(slamPos, 1.32F);
                }
            } else if (cAnim == CryoRegisvineEntity.ANIM_FACEPLANT_SINGLE
                    && cTick >= 20 && cTick <= 22 && sm.lastImpactEpoch != currEpoch) {
                sm.lastImpactEpoch = currEpoch;
                float rad = stemWorldYaw * Mth.DEG_TO_RAD;
                Vec3 slamPos = ePos.add(-Mth.sin(rad) * 4.8D, 0.0D, Mth.cos(rad) * 4.8D);
                BossCameraShake.triggerHitstop(slamPos, 3, 0.58F, 40.0D);
                BossWorldVfxManager.spawnCryoShatter(slamPos, 1.30F);
            } else if (cAnim == CryoRegisvineEntity.ANIM_FACEPLANT_TRIPLE) {
                if (cTick >= 16 && cTick <= 18 && sm.lastImpactEpoch != currEpoch) {
                    sm.lastImpactEpoch = currEpoch;
                    float rad = stemWorldYaw * Mth.DEG_TO_RAD;
                    Vec3 slamPos = ePos.add(-Mth.sin(rad) * 4.6D, 0.0D, Mth.cos(rad) * 4.6D);
                    BossCameraShake.triggerHitstop(slamPos, 2, 0.48F, 38.0D);
                    BossWorldVfxManager.spawnCryoShatter(slamPos, 1.12F);
                } else if (cTick >= 36 && cTick <= 38 && sm.lastImpactEpoch != currEpoch + 1000) {
                    sm.lastImpactEpoch = currEpoch + 1000;
                    float rad = stemWorldYaw * Mth.DEG_TO_RAD;
                    Vec3 slamPos = ePos.add(-Mth.sin(rad) * 4.9D, 0.0D, Mth.cos(rad) * 4.9D);
                    BossCameraShake.triggerHitstop(slamPos, 2, 0.52F, 38.0D);
                    BossWorldVfxManager.spawnCryoShatter(slamPos, 1.20F);
                } else if (cTick >= 56 && cTick <= 58 && sm.lastImpactEpoch != currEpoch + 2000) {
                    sm.lastImpactEpoch = currEpoch + 2000;
                    float rad = stemWorldYaw * Mth.DEG_TO_RAD;
                    Vec3 slamPos = ePos.add(-Mth.sin(rad) * 5.3D, 0.0D, Mth.cos(rad) * 5.3D);
                    BossCameraShake.triggerHitstop(slamPos, 3, 0.62F, 42.0D);
                    BossWorldVfxManager.spawnCryoShatter(slamPos, 1.38F);
                }
            } else if ((currClip.contains("beam") || currClip.contains("blizzard") || currClip.contains("ice_rain") || currClip.contains("roar"))
                    && cTick >= 16 && cTick <= 20 && sm.lastImpactEpoch != currEpoch) {
                sm.lastImpactEpoch = currEpoch;
                BossWorldVfxManager.spawnRoarWave(ePos, 0x4CD8FF, 0xECFCFF, 1.25F);
                BossAtmosphereManager.pulse(ePos, 0x5AD8FF, 0.38F, 80, 48.0D);
                BossCameraShake.triggerTremor(ePos, 0.52F, 14, 40.0D);
            }
            if (entity.tickCount % 6 == 0) {
                BossWorldVfxManager.spawnElementMotes(ePos.add(0.0D, 2.2D, 0.0D),
                        com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_CRYO, 2, 1.8F, 0.04F);
            }
        }

        poseStack.pushPose();
        // ROOT BASE IS ALWAYS FIXED AT SPAWN rootYaw - NEVER SPINS ON THE FLOOR!
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - rootYaw));
        poseStack.scale(-BOSS_RENDER_SCALE, -BOSS_RENDER_SCALE, BOSS_RENDER_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        // 1. Evaluate target clip at live 60/144 FPS time
        float evalSec = currSec;
        if (BossCameraShake.isHitstopActive()) {
            if (!sm.wasHitstop) {
                sm.frozenEvalSec = evalSec;
                sm.wasHitstop = true;
            }
            evalSec = sm.frozenEvalSec;
        } else {
            sm.wasHitstop = false;
        }
        CryoRegisvineAnimations.apply(model, currClip, evalSec);

        // 2. Apply player-tracking yaw ONLY to the stem_1 joint above the fixed roots!
        ModelPart stem1 = model.getBone("stem_1");
        if (stem1 != null) {
            stem1.yRot += stemDeltaYawRad;
        }

        // 2b. Gentle DynamicBoneChain petal/sepal/lash inertia + ambient idle bloom pulse
        float liveSec = liveTick / 20.0F;
        float dtSec = Mth.clamp(liveSec - sm.lastLiveSec, 0.0F, 0.1F);
        sm.lastLiveSec = liveSec;
        boolean energized = currClip.contains("slam") || currClip.contains("faceplant") || currClip.contains("spin")
                || currClip.contains("flail") || currClip.contains("beam") || currClip.contains("rotary");
        float chainWeight = (entity.getBossState() == CryoRegisvineEntity.STATE_DEATH) ? 0.0F : (energized ? 0.70F : 0.90F);
        DynamicBoneChain.apply(model::getBone, PETAL_UR_CFG, sm.petalUR, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        DynamicBoneChain.apply(model::getBone, PETAL_UL_CFG, sm.petalUL, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        DynamicBoneChain.apply(model::getBone, PETAL_LR_CFG, sm.petalLR, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        DynamicBoneChain.apply(model::getBone, PETAL_LL_CFG, sm.petalLL, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        DynamicBoneChain.apply(model::getBone, SEPAL_R_CFG, sm.sepalR, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        DynamicBoneChain.apply(model::getBone, SEPAL_L_CFG, sm.sepalL, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, chainWeight, energized);
        if (!energized) {
            DynamicBoneChain.apply(model::getBone, LASH_R_CFG, sm.lashR, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, 0.65F, false);
            DynamicBoneChain.apply(model::getBone, LASH_L_CFG, sm.lashL, dtSec, liveSec, stemWorldYaw, 0.0F, 0.0F, 0.0F, 0.65F, false);
        }
        float idleVarW = sm.idleVar.step(dtSec, "idle".equals(currClip));
        if (idleVarW > 0.005F) {
            String[] petals = {"petal_ur", "petal_ul", "petal_lr", "petal_ll"};
            for (int pi = 0; pi < petals.length; pi++) {
                ModelPart pet = model.getBone(petals[pi]);
                if (pet != null) {
                    pet.xRot += (sm.idleVar.getVariant() == 0 ? 0.14F : -0.10F) * idleVarW * (pi < 2 ? 1.0F : -1.0F);
                }
            }
        }

        // 3. Smooth shortest-arc Pose-Snapshot State Machine cross-fade (8 ticks = 0.40s)
        float blendElapsed = liveTick - sm.blendStartLiveTick;
        if (sm.hasLastPose && blendElapsed >= 0.0F && blendElapsed < BLEND_DURATION_TICKS) {
            float rawA = Mth.clamp(blendElapsed / BLEND_DURATION_TICKS, 0.0F, 1.0F);
            float alpha = rawA * rawA * (3.0F - 2.0F * rawA);
            for (String bName : ALL_BONES) {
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

        // 4. Record final rendered pose for seamless future transitions
        for (String bName : ALL_BONES) {
            ModelPart part = model.getBone(bName);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bName, k -> new BonePose()).capture(part);
            }
        }
        sm.hasLastPose = true;

        hideBone(model, "rotary_beam");
        hideBone(model, "lash_beam_r");
        hideBone(model, "lash_beam_l");
        hideBone(model, "frost_ring");

        // Show only the boss's native flush core bone for the active Cryo shield phase
        boolean shieldUp = (entity.getBossState() == CryoRegisvineEntity.STATE_COMBAT
                && entity.getShieldProgress() > 0.001F);
        int phase = entity.getCorollaPhase();
        ModelPart nativeRootCore = model.getBone("root_core");
        ModelPart nativeCorollaCore = model.getBone("corolla_core");
        if (shieldUp && phase == 0) {
            if (nativeRootCore != null) {
                nativeRootCore.visible = true;
                float p = 1.0F + 0.04F * Mth.sin(liveTick * 0.20F);
                nativeRootCore.xScale = p;
                nativeRootCore.yScale = p;
                nativeRootCore.zScale = p;
            }
            hideBone(model, "corolla_core");
        } else if (shieldUp && phase != 0) {
            hideBone(model, "root_core");
            if (nativeCorollaCore != null) {
                nativeCorollaCore.visible = true;
                float p = 1.0F + 0.04F * Mth.sin(liveTick * 0.20F);
                nativeCorollaCore.xScale = p;
                nativeCorollaCore.yScale = p;
                nativeCorollaCore.zScale = p;
            }
        } else {
            hideBone(model, "root_core");
            hideBone(model, "corolla_core");
        }

        float deathElapsed = Math.max(entity.deathTime, entity.getAnimTick()) + partialTicks;
        float deathDissolve = (entity.getBossState() == CryoRegisvineEntity.STATE_DEATH || entity.deathTime > 0)
                ? BossDeathDissolveHelper.computeProgress(deathElapsed, 14.0F, 50.0F)
                : 0.0F;
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0x8BE8FF);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        BossDeathDissolveHelper.renderModel(
                model, TEXTURE, RenderType.entityCutout(TEXTURE),
                poseStack, bufferSource, packedLight, overlay, 0xFFFFFFFF, deathDissolve
        );
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            emissiveModel.copyPoseFrom(model);
            VertexConsumer emVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
            int emColor = BossDeathDissolveHelper.scaleAlpha(0xFFFFFFFF, emScale);
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emColor);
        }

        poseStack.popPose();

        // Ground-sweeping Bone-Anchored Frost Lasers in pure entity-origin space (matches server FK 1:1)
        renderBoneAnchoredLasers(entity, model, rootYaw, animTicksF, poseStack, bufferSource);

        // Track exact live ground-impact azimuth of the rotary laser in entity-local world axes
        if (entity.getAnimId() == CryoRegisvineEntity.ANIM_ROTARY_SPRAY && animTicksF >= 16.0F && animTicksF <= 86.0F) {
            PoseStack fkLaser = new PoseStack();
            fkLaser.mulPose(Axis.YP.rotationDegrees(180.0F - rootYaw));
            fkLaser.scale(-BOSS_RENDER_SCALE, -BOSS_RENDER_SCALE, BOSS_RENDER_SCALE);
            fkLaser.translate(0.0D, -1.501D, 0.0D);
            Vec3[] localRay = sampleBoneRay(model, fkLaser, CHAIN_ROTARY);
            double hLen = Math.hypot(localRay[1].x, localRay[1].z);
            double hx = (hLen < 1e-4D) ? 0.0D : (localRay[1].x / hLen);
            double hz = (hLen < 1e-4D) ? 1.0D : (localRay[1].z / hLen);
            Vec3 beamEnd = new Vec3(localRay[0].x + hx * 17.5D, 0.18D, localRay[0].z + hz * 17.5D);
            float beamAzimuth = (float) Math.atan2(-beamEnd.x, beamEnd.z);
            if (sm.rotarySweepEpoch != currEpoch) {
                sm.rotarySweepEpoch = currEpoch;
                sm.rotaryStartRad = beamAzimuth;
                sm.rotaryLastBeamRad = beamAzimuth;
                sm.rotaryAccumArc = 0.0F;
                sm.rotaryTracked = true;
            } else {
                float stepRad = wrapRad(beamAzimuth - sm.rotaryLastBeamRad);
                if (Math.abs(stepRad) < 1.2F) {
                    sm.rotaryAccumArc = Mth.clamp(sm.rotaryAccumArc + stepRad, -Mth.TWO_PI, Mth.TWO_PI);
                }
                sm.rotaryLastBeamRad = beamAzimuth;
            }
        } else if (entity.getOuterRingTicks() <= 0) {
            sm.rotaryTracked = false;
        }

        // World-aligned ground VFX (Frost rings synced 1:1 to live laser, Blizzard field, red telegraphs & slash crescents)
        renderGroundAndSlashVFX(entity, sm, stemWorldYaw, animTicksF, partialTicks, poseStack, bufferSource);

        // Sleek floating Genshin-style Cryo shield bar above active weakpoint core
        renderFloatingCoreShieldBar(entity, model, sm, rootYaw, liveTick, poseStack, bufferSource);

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private void renderFloatingCoreShieldBar(
            CryoRegisvineEntity entity,
            CryoRegisvineModel<?> model,
            AnimStateMachine sm,
            float rootYaw,
            float liveTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        if (entity.getBossState() != CryoRegisvineEntity.STATE_COMBAT) {
            sm.smoothShieldTrail = 0.0F;
            sm.lastShieldTime = liveTick;
            return;
        }
        float shield = Mth.clamp(entity.getShieldProgress(), 0.0F, 1.0F);
        if (shield <= 0.001F) {
            sm.smoothShieldTrail = 0.0F;
            sm.lastShieldTime = liveTick;
            return;
        }

        if (sm.lastShieldTime < 0.0F || shield > sm.smoothShieldTrail) {
            sm.smoothShieldTrail = shield;
        } else {
            float dtSec = Mth.clamp((liveTick - sm.lastShieldTime) / 20.0F, 0.0F, 0.2F);
            sm.smoothShieldTrail = Math.max(shield, sm.smoothShieldTrail - dtSec * 0.65F);
        }
        sm.lastShieldTime = liveTick;

        int phase = entity.getCorollaPhase();
        String[] chain = (phase == 0) ? CHAIN_ROOT_CORE : CHAIN_COROLLA_CORE;
        PoseStack fk = new PoseStack();
        fk.mulPose(Axis.YP.rotationDegrees(180.0F - rootYaw));
        fk.scale(-BOSS_RENDER_SCALE, -BOSS_RENDER_SCALE, BOSS_RENDER_SCALE);
        fk.translate(0.0D, -1.501D, 0.0D);
        for (String name : chain) {
            ModelPart part = model.getBone(name);
            if (part != null) part.translateAndRotate(fk);
        }
        Vector4f corePos = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(fk.last().pose());
        double barY = corePos.y + (phase == 0 ? 1.28D : 1.38D);

        poseStack.pushPose();
        poseStack.translate(corePos.x, barY, corePos.z);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(CORE_BAR_TEX));

        float halfW = 0.72F;
        float halfH = 0.058F;
        float padX = 0.035F;
        float padY = 0.025F;
        float visShield = shield > 0.001F ? Math.max(shield, 0.025F) : 0.0F;
        float visTrail = Math.max(visShield, sm.smoothShieldTrail);
        float fillX = -halfW + (2.0F * halfW) * visShield;
        float trailX = -halfW + (2.0F * halfW) * visTrail;
        float tipL = Math.max(-halfW, fillX - 0.045F);
        // 1. 4 non-overlapping outer border frame strips (prevents translucent centroid-sorting occlusion)
        barQuad(vc, mat, -halfW - padX, halfH, halfW + padX, halfH + padY, 0.000F, 0.0F, 0.45F, 14, 24, 36, 215);
        barQuad(vc, mat, -halfW - padX, -halfH - padY, halfW + padX, -halfH, 0.000F, 0.0F, 0.45F, 14, 24, 36, 215);
        barQuad(vc, mat, -halfW - padX, -halfH, -halfW, halfH, 0.000F, 0.0F, 0.45F, 14, 24, 36, 215);
        barQuad(vc, mat, halfW, -halfH, halfW + padX, halfH, 0.000F, 0.0F, 0.45F, 14, 24, 36, 215);
        // 2. Non-overlapping interior segments: [fill | bright tip | drain trail | empty track]
        if (tipL > -halfW + 0.001F) {
            barQuad(vc, mat, -halfW, -halfH, tipL, halfH, 0.002F, 0.50F, 1.00F, 122, 238, 255, 248);
        }
        if (fillX > tipL + 0.001F) {
            barQuad(vc, mat, tipL, -halfH, fillX, halfH, 0.002F, 0.50F, 1.00F, 232, 253, 255, 248);
        }
        if (trailX > fillX + 0.004F) {
            barQuad(vc, mat, fillX, -halfH, trailX, halfH, 0.002F, 0.0F, 0.45F, 220, 248, 255, 185);
        }
        if (halfW > trailX + 0.004F) {
            barQuad(vc, mat, trailX, -halfH, halfW, halfH, 0.002F, 0.0F, 0.45F, 26, 42, 58, 200);
        }
        poseStack.popPose();
    }

    private static void barQuad(VertexConsumer vc, Matrix4f mat, float x0, float y0, float x1, float y1, float z,
                                float v0, float v1, int r, int g, int b, int a) {
        if (x1 <= x0 + 0.001F || a <= 2) return;
        tv(vc, mat, x0, y0, z, 0.0F, v1, r, g, b, a);
        tv(vc, mat, x1, y0, z, 1.0F, v1, r, g, b, a);
        tv(vc, mat, x1, y1, z, 1.0F, v0, r, g, b, a);
        tv(vc, mat, x0, y1, z, 0.0F, v0, r, g, b, a);
    }

    /**
     * Renders world-aligned ground VFX & Matrix-Verified 3D Sweeping Frost-Slash Crescents.
     * Verified against 3D matrix: stem_1.yRot DECREASING -> world MC yaw DECREASING!
     */
    private void renderGroundAndSlashVFX(
            CryoRegisvineEntity entity,
            AnimStateMachine sm,
            float yaw,
            float t,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        int anim = entity.getAnimId();
        if (entity.getBossState() != CryoRegisvineEntity.STATE_COMBAT) return;
        float liveTime = entity.tickCount + partialTicks;

        // 0a. Cryo-Infused Hollow Arena Ring from Spin (textured cracked-frost-web band r=4.8..9.6 + rising snowflakes)
        int inTicks = entity.getInnerRingTicks();
        if (inTicks > 0) {
            float fade = inTicks < 25 ? (inTicks / 25.0F) : 1.0F;
            float pulse = 0.86F + 0.14F * Mth.sin(liveTime * 0.20F);
            renderTexturedFrostRingArc(poseStack, bufferSource, 4.8F, 9.6F, 0.0F, Mth.TWO_PI, 8.0F, 44, 0.085D, fade, pulse);
            renderFloatingRingSnowflakes(poseStack, bufferSource, 4.8F, 9.6F, 0.0F, Mth.TWO_PI, 12, liveTime, fade, 11);
        }

        // 0. Cryo-Infused Outer Arena Ring from Rotary Spray (locked 1:1 to live laser ground impact azimuth)
        int ringTicks = entity.getOuterRingTicks();
        if (ringTicks > 0) {
            float fade = ringTicks < 25 ? (ringTicks / 25.0F) : 1.0F;
            float pulse = 0.86F + 0.14F * Mth.sin(liveTime * 0.18F);
            float startRad;
            float totalArc;
            boolean activeLaser = (anim == CryoRegisvineEntity.ANIM_ROTARY_SPRAY && t >= 16.0F && t <= 86.0F);
            if (sm.rotaryTracked && activeLaser) {
                startRad = sm.rotaryStartRad;
                totalArc = sm.rotaryAccumArc;
            } else if (sm.rotaryTracked && Math.abs(sm.rotaryAccumArc) > 0.15F) {
                startRad = sm.rotaryStartRad;
                // After full sweep finishes, seal cleanly into a full 360 ring; if interrupted early, preserve swept arc
                totalArc = (Math.abs(sm.rotaryAccumArc) > Mth.TWO_PI * 0.90F)
                        ? (sm.rotaryAccumArc < 0.0F ? -Mth.TWO_PI : Mth.TWO_PI)
                        : sm.rotaryAccumArc;
            } else {
                float sweepFrac = Mth.clamp(entity.getOuterRingSweep(), 0.0F, 1.0F);
                startRad = entity.getAttackStartYaw() * Mth.DEG_TO_RAD;
                totalArc = -Mth.TWO_PI * sweepFrac;
            }
            float absFrac = Mth.clamp(Math.abs(totalArc) / Mth.TWO_PI, 0.0F, 1.0F);
            if (absFrac > 0.004F) {
                int segs = Math.max(8, (int) (60 * absFrac));
                renderTexturedFrostRingArc(poseStack, bufferSource, 7.5F, 17.5F, startRad, totalArc, 12.0F * absFrac, segs, 0.095D, fade, pulse);
                renderFloatingRingSnowflakes(poseStack, bufferSource, 7.5F, 17.5F, startRad, totalArc, Math.max(3, (int) (20 * absFrac)), liveTime, fade, 37);
            }
        }

        // 1. Frost Field Aura on arena floor during Blizzard Channel (textured frost patch + ring + snowflakes)
        if (anim == CryoRegisvineEntity.ANIM_BLIZZARD_CHANNEL && t >= 6.0F && t <= 92.0F) {
            float fade = t < 16.0F ? (t - 6.0F) / 10.0F : (t > 82.0F ? Math.max(0.0F, (92.0F - t) / 10.0F) : 1.0F);
            float outerR = 13.5F * (0.78F + 0.22F * Math.min(1.0F, fade));
            float pulse = 0.85F + 0.15F * Mth.sin(liveTime * 0.16F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.075D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(liveTime * 0.45F));
            Matrix4f pm = poseStack.last().pose();
            int aBase = Mth.clamp((int) (145 * fade), 0, 255);
            int aEm = Mth.clamp((int) (115 * fade * pulse), 0, 255);
            VertexConsumer baseVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxTranslucentNoDepth(FROST_PATCH_TEX));
            emitFrostGroundQuad(baseVc, pm, outerR, 0.0F, 225, 246, 255, aBase);
            VertexConsumer emVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FROST_PATCH_TEX));
            emitFrostGroundQuad(emVc, pm, outerR * 0.96F, 0.015F, 175, 236, 255, aEm);
            poseStack.popPose();
            renderFloatingRingSnowflakes(poseStack, bufferSource, 3.0F, outerR * 0.92F, 0.0F, Mth.TWO_PI, 16, liveTime, fade, 73);
        }

        // 1b. Unified World-Locked Red Expanding Warning Zone (Slams & 360 Spins)
        float teleR = entity.getTelegraphRadius();
        if (teleR > 0.5F) {
            Vec3 telePos = entity.getTelegraphPos();
            double lerpX = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double lerpY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double lerpZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            float prog = switch (anim) {
                case CryoRegisvineEntity.ANIM_FACEPLANT_SINGLE -> Mth.clamp((t - 4.0F) / 17.0F, 0.0F, 1.0F);
                case CryoRegisvineEntity.ANIM_FACEPLANT_TRIPLE -> (t < 20.0F)
                        ? Mth.clamp((t - 4.0F) / 13.0F, 0.0F, 1.0F)
                        : (t < 40.0F ? Mth.clamp((t - 24.0F) / 13.0F, 0.0F, 1.0F)
                        : Mth.clamp((t - 44.0F) / 13.0F, 0.0F, 1.0F));
                case CryoRegisvineEntity.ANIM_HALF_FLAIL_COMBO -> Mth.clamp((t - 44.0F) / 15.0F, 0.0F, 1.0F);
                case CryoRegisvineEntity.ANIM_FLAIL_360 -> Mth.clamp((t - 1.0F) / 12.0F, 0.0F, 1.0F);
                case CryoRegisvineEntity.ANIM_SPIN_FROST_RING -> Mth.clamp((t - 1.0F) / 15.0F, 0.0F, 1.0F);
                default -> 0.5F;
            };
            GenshinVfxHelper.drawTelegraphCircle(poseStack, bufferSource,
                    telePos.x - lerpX, telePos.y - lerpY + 0.05D, telePos.z - lerpZ, teleR, prog);
        }

        // 2. Matrix-Verified 3D Sweeping Frost-Slash Crescent:
        // flail_360 & spin_frost_ring: stem_1.yRot sweeps 3 full revolutions (DECREASING yaw!)
        if (anim == CryoRegisvineEntity.ANIM_FLAIL_360 && t >= 13.0F && t <= 41.0F) {
            float prog = Mth.clamp((t - 13.0F) / 28.0F, 0.0F, 1.0F);
            float fade = prog < 0.12F ? prog / 0.12F : (prog > 0.82F ? (1.0F - prog) / 0.18F : 1.0F);
            float leadDeg = yaw + 68.0F - prog * 1080.0F;
            drawSweepingCrescent(poseStack, bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png"))),
                    leadDeg, 150.0F, 1.0F, 5.2F, 9.2F, 0.85F, fade);
        } else if (anim == CryoRegisvineEntity.ANIM_SPIN_FROST_RING && t >= 12.0F && t <= 39.0F) {
            float prog = Mth.clamp((t - 12.0F) / 27.0F, 0.0F, 1.0F);
            float fade = prog < 0.12F ? prog / 0.12F : (prog > 0.82F ? (1.0F - prog) / 0.18F : 1.0F);
            float leadDeg = yaw + 56.0F - prog * 1080.0F;
            drawSweepingCrescent(poseStack, bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png"))),
                    leadDeg, 155.0F, 1.0F, 5.4F, 9.8F, 1.05F, fade);
        } else if (anim == CryoRegisvineEntity.ANIM_HALF_FLAIL_COMBO) {
            if (t >= 13.0F && t <= 22.0F) {
                float prog = Mth.clamp((t - 13.0F) / 9.0F, 0.0F, 1.0F);
                float fade = 1.0F - Math.abs(prog - 0.5F) * 1.6F;
                float leadDeg = yaw + 95.0F - prog * 195.0F;
                drawSweepingCrescent(poseStack, bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png"))),
                        leadDeg, 105.0F, 1.0F, 5.0F, 8.8F, 0.90F, Mth.clamp(fade, 0.0F, 1.0F));
            }
            if (t >= 29.0F && t <= 38.0F) {
                float prog = Mth.clamp((t - 29.0F) / 9.0F, 0.0F, 1.0F);
                float fade = 1.0F - Math.abs(prog - 0.5F) * 1.6F;
                float leadDeg = yaw - 95.0F + prog * 195.0F;
                drawSweepingCrescent(poseStack, bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png"))),
                        leadDeg, 105.0F, -1.0F, 5.0F, 8.8F, 0.90F, Mth.clamp(fade, 0.0F, 1.0F));
            }
        }
    }

    private static void drawSweepingCrescent(PoseStack poseStack, VertexConsumer vc,
                                             float leadDeg, float arcDeg, float trailSign,
                                             float rIn, float rOut, float yH, float alphaMul) {
        if (alphaMul <= 0.02F) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, yH, 0.0D);
        Matrix4f m = poseStack.last().pose();
        int segs = 22;
        int ov = OverlayTexture.NO_OVERLAY;
        int lt = LightTexture.FULL_BRIGHT;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = (leadDeg + trailSign * f0 * arcDeg) * Mth.DEG_TO_RAD;
            float a1 = (leadDeg + trailSign * f1 * arcDeg) * Mth.DEG_TO_RAD;
            float dx0 = -Mth.sin(a0), dz0 = Mth.cos(a0);
            float dx1 = -Mth.sin(a1), dz1 = Mth.cos(a1);
            int al0 = (int) (225 * alphaMul * (1.0F - f0));
            int al1 = (int) (225 * alphaMul * (1.0F - f1));
            float w0 = rIn + (rOut - rIn) * (1.0F - f0 * 0.42F);
            float w1 = rIn + (rOut - rIn) * (1.0F - f1 * 0.42F);
            float u0 = f0 * 0.5F;
            float u1 = f1 * 0.5F;
            vc.addVertex(m, dx0 * rIn, 0.0F, dz0 * rIn).setColor(88, 214, 255, al0).setUv(u0, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m, dx0 * w0, 0.08F, dz0 * w0).setColor(235, 252, 255, al0).setUv(u0, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m, dx1 * w1, 0.08F, dz1 * w1).setColor(235, 252, 255, al1).setUv(u1, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m, dx1 * rIn, 0.0F, dz1 * rIn).setColor(88, 214, 255, al1).setUv(u1, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(m, dx1 * rIn, 0.0F, dz1 * rIn).setColor(88, 214, 255, al1).setUv(u1, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, -1.0F, 0.0F);
            vc.addVertex(m, dx1 * w1, 0.08F, dz1 * w1).setColor(235, 252, 255, al1).setUv(u1, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, -1.0F, 0.0F);
            vc.addVertex(m, dx0 * w0, 0.08F, dz0 * w0).setColor(235, 252, 255, al0).setUv(u0, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, -1.0F, 0.0F);
            vc.addVertex(m, dx0 * rIn, 0.0F, dz0 * rIn).setColor(88, 214, 255, al0).setUv(u0, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, -1.0F, 0.0F);
        }
        poseStack.popPose();
    }

    private static Vec3[] sampleBoneRay(CryoRegisvineModel<?> model, PoseStack baseStack, String[] chain) {
        baseStack.pushPose();
        ModelPart terminal = model.getBone(chain[chain.length - 1]);
        float sx = 1.0F, sy = 1.0F, sz = 1.0F;
        if (terminal != null) {
            sx = terminal.xScale; sy = terminal.yScale; sz = terminal.zScale;
            terminal.xScale = 1.0F; terminal.yScale = 1.0F; terminal.zScale = 1.0F;
        }
        for (String name : chain) {
            ModelPart part = model.getBone(name);
            if (part != null) part.translateAndRotate(baseStack);
        }
        Matrix4f m = new Matrix4f(baseStack.last().pose());
        if (terminal != null) {
            terminal.xScale = sx; terminal.yScale = sy; terminal.zScale = sz;
        }
        baseStack.popPose();

        Vector4f o = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(m);
        Vector4f f = new Vector4f(0.0F, 0.0F, -1.0F, 1.0F).mul(m);
        Vec3 origin = new Vec3(o.x(), o.y(), o.z());
        Vec3 dir = new Vec3(f.x() - o.x(), f.y() - o.y(), f.z() - o.z());
        dir = dir.lengthSqr() < 1e-6D ? new Vec3(0.0D, 0.0D, -1.0D) : dir.normalize();
        return new Vec3[]{ origin, dir };
    }

    private static void renderBoneAnchoredLasers(
            CryoRegisvineEntity entity,
            CryoRegisvineModel<?> model,
            float rootYaw,
            float t,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        int anim = entity.getAnimId();
        if (anim != CryoRegisvineEntity.ANIM_ICE_BEAMS_CROSS && anim != CryoRegisvineEntity.ANIM_ROTARY_SPRAY) return;

        PoseStack fk = new PoseStack();
        fk.mulPose(Axis.YP.rotationDegrees(180.0F - rootYaw));
        fk.scale(-BOSS_RENDER_SCALE, -BOSS_RENDER_SCALE, BOSS_RENDER_SCALE);
        fk.translate(0.0D, -1.501D, 0.0D);
        Matrix4f mat = poseStack.last().pose();

        if (anim == CryoRegisvineEntity.ANIM_ICE_BEAMS_CROSS) {
            Vec3[] rayR = sampleBoneRay(model, fk, CHAIN_LASH_R);
            Vec3[] rayL = sampleBoneRay(model, fk, CHAIN_LASH_L);

            if (t >= 6.0F && t < 16.0F) {
                float charge = (t - 6.0F) / 10.0F;
                VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FLARE_TEXTURE));
                drawTexturedFlare(flareVc, mat, rayR[0], 0.35F + 0.85F * charge, t * 0.25F, 240);
                drawTexturedFlare(flareVc, mat, rayL[0], 0.35F + 0.85F * charge, -t * 0.25F, 240);
            } else if (t >= 16.0F && t <= 33.0F) {
                float fade = (t < 18.0F) ? (t - 16.0F) / 2.0F : (t > 30.0F ? Math.max(0.0F, (33.0F - t) / 3.0F) : 1.0F);
                drawTexturedGroundedBeam(bufferSource, mat, rayR[0], rayR[1], 16.5D, 0.22F * fade, 0.56F * fade, t);
                drawTexturedGroundedBeam(bufferSource, mat, rayL[0], rayL[1], 16.5D, 0.22F * fade, 0.56F * fade, -t);
            } else if (t > 33.0F && t < 38.0F) {
                float charge = (t - 33.0F) / 5.0F;
                VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FLARE_TEXTURE));
                drawTexturedFlare(flareVc, mat, rayR[0], 0.45F + 0.65F * charge, t * 0.32F, 245);
                drawTexturedFlare(flareVc, mat, rayL[0], 0.45F + 0.65F * charge, -t * 0.32F, 245);
            } else if (t >= 38.0F && t <= 55.0F) {
                float fade = (t < 40.0F) ? (t - 38.0F) / 2.0F : (t > 52.0F ? Math.max(0.0F, (55.0F - t) / 3.0F) : 1.0F);
                drawTexturedGroundedBeam(bufferSource, mat, rayR[0], rayR[1], 16.5D, 0.24F * fade, 0.60F * fade, t * 1.15F);
                drawTexturedGroundedBeam(bufferSource, mat, rayL[0], rayL[1], 16.5D, 0.24F * fade, 0.60F * fade, -t * 1.15F);
            }
        } else {
            Vec3[] ray = sampleBoneRay(model, fk, CHAIN_ROTARY);
            if (t >= 6.0F && t < 16.0F) {
                float charge = (t - 6.0F) / 10.0F;
                VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FLARE_TEXTURE));
                drawTexturedFlare(flareVc, mat, ray[0], 0.55F + 1.25F * charge, t * 0.28F, 250);
            } else if (t >= 16.0F && t <= 86.0F) {
                float fade = (t < 19.0F) ? (t - 16.0F) / 3.0F : (t > 81.0F ? Math.max(0.0F, (86.0F - t) / 5.0F) : 1.0F);
                drawTexturedGroundedBeam(bufferSource, mat, ray[0], ray[1], 17.5D, 0.34F * fade, 0.88F * fade, t * 1.25F);
            }
        }
    }

    private static void drawTexturedGroundedBeam(
            MultiBufferSource bufferSource, Matrix4f mat,
            Vec3 origin, Vec3 rawDir, double len, float coreR, float sheathR, float time
    ) {
        double hLen = Math.hypot(rawDir.x, rawDir.z);
        double hx = (hLen < 1e-4D) ? 0.0D : (rawDir.x / hLen);
        double hz = (hLen < 1e-4D) ? 1.0D : (rawDir.z / hLen);
        Vec3 end = new Vec3(origin.x + hx * len, 0.18D, origin.z + hz * len);
        Vec3 delta = end.subtract(origin);
        double actualLen = delta.length();
        if (actualLen < 0.2D || coreR < 0.01F) return;

        Vec3 dir = delta.scale(1.0D / actualLen);
        Vec3 upRef = Math.abs(dir.y) > 0.9D ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = dir.cross(upRef).normalize();
        Vec3 up = right.cross(dir).normalize();

        float vTiles = (float) (actualLen * 0.32D);
        float pulse = 1.0F + 0.10F * Mth.sin(time * 0.85F);

        // Acquire BEAM buffer ONLY, finish all beam layers before switching RenderType!
        VertexConsumer beamVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(BEAM_TEXTURE));
        drawTexturedBeamTube(beamVc, mat, origin, end, right, up, coreR * pulse, 6, time * 0.16F, -time * 0.22F, vTiles, 245, 253, 255, 255);
        drawTexturedBeamTube(beamVc, mat, origin, end, right, up, sheathR * (0.94F + 0.08F * Mth.cos(time * 0.65F)), 8, -time * 0.11F, -time * 0.14F, vTiles * 0.75F, 125, 228, 255, 195);
        drawTexturedBeamCross(beamVc, mat, origin, end, right, up, sheathR * 1.48F, time * 0.09F, -time * 0.18F, vTiles * 0.9F, 175, 244, 255, 175);

        // Now safely switch to FLARE buffer for muzzle & ground impact starbursts!
        VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FLARE_TEXTURE));
        drawTexturedFlare(flareVc, mat, origin, sheathR * 1.9F, time * 0.24F, 240);
        drawTexturedFlare(flareVc, mat, end, sheathR * 2.5F, -time * 0.30F, 255);
    }

    private static void tv(VertexConsumer vc, Matrix4f mat, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        vc.addVertex(mat, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    private static void drawTexturedBeamTube(
            VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, Vec3 right, Vec3 up,
            float radius, int segs, float spin, float vScroll, float vTiles,
            int r, int g, int bl, int al
    ) {
        for (int i = 0; i < segs; i++) {
            double ang0 = spin + (Math.PI * 2.0D * i) / segs;
            double ang1 = spin + (Math.PI * 2.0D * (i + 1)) / segs;
            float u0 = (float) i / segs;
            float u1 = (float) (i + 1) / segs;
            Vec3 off0 = right.scale(Math.cos(ang0) * radius).add(up.scale(Math.sin(ang0) * radius));
            Vec3 off1 = right.scale(Math.cos(ang1) * radius).add(up.scale(Math.sin(ang1) * radius));
            Vec3 p0 = a.add(off0), p1 = a.add(off1), p2 = b.add(off1), p3 = b.add(off0);
            tv(vc, mat, (float) p0.x, (float) p0.y, (float) p0.z, u0, vScroll, r, g, bl, al);
            tv(vc, mat, (float) p1.x, (float) p1.y, (float) p1.z, u1, vScroll, r, g, bl, al);
            tv(vc, mat, (float) p2.x, (float) p2.y, (float) p2.z, u1, vScroll + vTiles, r, g, bl, al);
            tv(vc, mat, (float) p3.x, (float) p3.y, (float) p3.z, u0, vScroll + vTiles, r, g, bl, al);
        }
    }

    private static void drawTexturedBeamCross(
            VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, Vec3 right, Vec3 up,
            float halfWidth, float spin, float vScroll, float vTiles,
            int r, int g, int bl, int al
    ) {
        for (int p = 0; p < 2; p++) {
            double ang = spin + p * (Math.PI * 0.5D);
            Vec3 axis = right.scale(Math.cos(ang)).add(up.scale(Math.sin(ang))).scale(halfWidth);
            Vec3 a0 = a.subtract(axis), a1 = a.add(axis);
            Vec3 b1 = b.add(axis), b0 = b.subtract(axis);
            // Front & back faces so ribbon never disappears from any angle
            tv(vc, mat, (float) a0.x, (float) a0.y, (float) a0.z, 0.0F, vScroll, r, g, bl, al);
            tv(vc, mat, (float) a1.x, (float) a1.y, (float) a1.z, 1.0F, vScroll, r, g, bl, al);
            tv(vc, mat, (float) b1.x, (float) b1.y, (float) b1.z, 1.0F, vScroll + vTiles, r, g, bl, al);
            tv(vc, mat, (float) b0.x, (float) b0.y, (float) b0.z, 0.0F, vScroll + vTiles, r, g, bl, al);

            tv(vc, mat, (float) b0.x, (float) b0.y, (float) b0.z, 0.0F, vScroll + vTiles, r, g, bl, al);
            tv(vc, mat, (float) b1.x, (float) b1.y, (float) b1.z, 1.0F, vScroll + vTiles, r, g, bl, al);
            tv(vc, mat, (float) a1.x, (float) a1.y, (float) a1.z, 1.0F, vScroll, r, g, bl, al);
            tv(vc, mat, (float) a0.x, (float) a0.y, (float) a0.z, 0.0F, vScroll, r, g, bl, al);
        }
    }

    private static void drawTexturedFlare(VertexConsumer vc, Matrix4f mat, Vec3 center, float radius, float spin, int alpha) {
        // 3 mutually orthogonal spinning textured starburst quads for true 3D volumetric muzzle/impact burst
        Vec3[][] planes = {
                { new Vec3(Math.cos(spin), 0, Math.sin(spin)), new Vec3(-Math.sin(spin), 0, Math.cos(spin)) },
                { new Vec3(Math.cos(spin), Math.sin(spin), 0), new Vec3(-Math.sin(spin), Math.cos(spin), 0) },
                { new Vec3(0, Math.cos(spin), Math.sin(spin)), new Vec3(0, -Math.sin(spin), Math.cos(spin)) }
        };
        for (Vec3[] axes : planes) {
            Vec3 u = axes[0].scale(radius);
            Vec3 w = axes[1].scale(radius);
            Vec3 p0 = center.subtract(u).subtract(w);
            Vec3 p1 = center.add(u).subtract(w);
            Vec3 p2 = center.add(u).add(w);
            Vec3 p3 = center.subtract(u).add(w);
            tv(vc, mat, (float) p0.x, (float) p0.y, (float) p0.z, 0.0F, 0.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p1.x, (float) p1.y, (float) p1.z, 1.0F, 0.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p2.x, (float) p2.y, (float) p2.z, 1.0F, 1.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p3.x, (float) p3.y, (float) p3.z, 0.0F, 1.0F, 225, 250, 255, alpha);

            tv(vc, mat, (float) p3.x, (float) p3.y, (float) p3.z, 0.0F, 1.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p2.x, (float) p2.y, (float) p2.z, 1.0F, 1.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p1.x, (float) p1.y, (float) p1.z, 1.0F, 0.0F, 225, 250, 255, alpha);
            tv(vc, mat, (float) p0.x, (float) p0.y, (float) p0.z, 0.0F, 0.0F, 225, 250, 255, alpha);
        }
    }

    private static void v(VertexConsumer vc, Matrix4f mat, float x, float y, float z, int r, int g, int b, int a) {
        vc.addVertex(mat, x, y, z).setColor(r, g, b, a);
    }

    private static void drawRing(VertexConsumer vc, Matrix4f mat, Vec3 center, Vec3 uAxis, Vec3 vAxis, float rIn, float rOut, int segs, int r, int g, int bl, int al) {
        for (int i = 0; i < segs; i++) {
            double ang0 = (Math.PI * 2.0D * i) / segs;
            double ang1 = (Math.PI * 2.0D * (i + 1)) / segs;
            Vec3 d0 = uAxis.scale(Math.cos(ang0)).add(vAxis.scale(Math.sin(ang0)));
            Vec3 d1 = uAxis.scale(Math.cos(ang1)).add(vAxis.scale(Math.sin(ang1)));
            Vec3 i0 = center.add(d0.scale(rIn)), o0 = center.add(d0.scale(rOut));
            Vec3 o1 = center.add(d1.scale(rOut)), i1 = center.add(d1.scale(rIn));
            v(vc, mat, (float) i0.x, (float) i0.y, (float) i0.z, r, g, bl, al);
            v(vc, mat, (float) o0.x, (float) o0.y, (float) o0.z, r, g, bl, al);
            v(vc, mat, (float) o1.x, (float) o1.y, (float) o1.z, r, g, bl, al);
            v(vc, mat, (float) i1.x, (float) i1.y, (float) i1.z, r, g, bl, al);
        }
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int bl, int al) {
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            v(vc, mat, c0 * rIn, 0.0F, s0 * rIn, r, g, bl, al);
            v(vc, mat, c0 * rOut, 0.0F, s0 * rOut, r, g, bl, al);
            v(vc, mat, c1 * rOut, 0.0F, s1 * rOut, r, g, bl, al);
            v(vc, mat, c1 * rIn, 0.0F, s1 * rIn, r, g, bl, al);
        }
    }

    private static void emitFrostGroundQuad(VertexConsumer vc, Matrix4f mat, float r, float y, int cr, int cg, int cb, int alpha) {
        if (alpha <= 2) return;
        tv(vc, mat, -r, y, -r, 0.0F, 0.0F, cr, cg, cb, alpha);
        tv(vc, mat, -r, y,  r, 0.0F, 1.0F, cr, cg, cb, alpha);
        tv(vc, mat,  r, y,  r, 1.0F, 1.0F, cr, cg, cb, alpha);
        tv(vc, mat,  r, y, -r, 1.0F, 0.0F, cr, cg, cb, alpha);
    }

    private static void renderTexturedFrostRingArc(PoseStack poseStack, MultiBufferSource bufferSource,
                                                  float rIn, float rOut, float startRad, float arcRad,
                                                  float uTiles, int segs, double yOff, float fade, float pulse) {
        poseStack.pushPose();
        poseStack.translate(0.0D, yOff, 0.0D);
        Matrix4f mat = poseStack.last().pose();
        int aBase = Mth.clamp((int) (210 * fade), 0, 255);
        int aEm = Mth.clamp((int) (155 * fade * pulse), 0, 255);
        // Pass 1: Translucent frozen cracked-ice glaze
        VertexConsumer baseVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxTranslucentNoDepth(FROST_RING_TEX));
        emitFrostRingStrip(baseVc, mat, rIn, rOut, startRad, arcRad, uTiles, segs, 0.0F, 222, 246, 255, aBase);
        // Pass 2: Luminous shimmering frost-web veins slightly lifted above base
        VertexConsumer emVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(FROST_RING_TEX));
        emitFrostRingStrip(emVc, mat, rIn, rOut, startRad, arcRad, uTiles, segs, 0.016F, 168, 234, 255, aEm);
        poseStack.popPose();
    }

    private static void emitFrostRingStrip(VertexConsumer vc, Matrix4f mat, float rIn, float rOut,
                                           float startRad, float arcRad, float uTiles, int segs,
                                           float y, int cr, int cg, int cb, int alpha) {
        if (alpha <= 2) return;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            double a0 = startRad + arcRad * f0;
            double a1 = startRad + arcRad * f1;
            float dx0 = (float) -Math.sin(a0), dz0 = (float) Math.cos(a0);
            float dx1 = (float) -Math.sin(a1), dz1 = (float) Math.cos(a1);
            float u0 = f0 * uTiles;
            float u1 = f1 * uTiles;
            tv(vc, mat, dx0 * rIn,  y, dz0 * rIn,  u0, 0.0F, cr, cg, cb, alpha);
            tv(vc, mat, dx0 * rOut, y, dz0 * rOut, u0, 1.0F, cr, cg, cb, alpha);
            tv(vc, mat, dx1 * rOut, y, dz1 * rOut, u1, 1.0F, cr, cg, cb, alpha);
            tv(vc, mat, dx1 * rIn,  y, dz1 * rIn,  u1, 0.0F, cr, cg, cb, alpha);
        }
    }

    private void renderFloatingRingSnowflakes(PoseStack poseStack, MultiBufferSource bufferSource,
                                              float rIn, float rOut, float startRad, float arcRad,
                                              int count, float liveTime, float fade, int seed) {
        if (fade <= 0.04F || count <= 0) return;
        VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(SNOWFLAKE_GLINT_TEX));
        var cam = this.entityRenderDispatcher.cameraOrientation();
        for (int i = 0; i < count; i++) {
            float h = ((i * 73 + seed * 19) % 97) / 97.0F;
            float frac = (i + 0.5F) / count;
            float ang = startRad + arcRad * frac + Mth.sin(liveTime * 0.04F + i) * 0.05F;
            float rad = Mth.lerp(0.14F + 0.72F * h, rIn, rOut);
            float cycle = ((liveTime * (0.018F + 0.010F * h)) + i * 0.31F) % 1.0F;
            double sx = -Math.sin(ang) * rad;
            double sz = Math.cos(ang) * rad;
            double sy = 0.22D + cycle * 1.15D;
            float env = Mth.sin(cycle * Mth.PI);
            int al = Mth.clamp((int) (215 * env * fade), 0, 255);
            if (al <= 4) continue;
            float szF = 0.16F + 0.11F * h;
            poseStack.pushPose();
            poseStack.translate(sx, sy, sz);
            poseStack.mulPose(cam);
            poseStack.mulPose(Axis.ZP.rotationDegrees(liveTime * (2.2F + h * 1.5F) + i * 47.0F));
            Matrix4f mat = poseStack.last().pose();
            tv(vc, mat, -szF, -szF, 0.0F, 0.0F, 1.0F, 225, 250, 255, al);
            tv(vc, mat,  szF, -szF, 0.0F, 1.0F, 1.0F, 225, 250, 255, al);
            tv(vc, mat,  szF,  szF, 0.0F, 1.0F, 0.0F, 225, 250, 255, al);
            tv(vc, mat, -szF,  szF, 0.0F, 0.0F, 0.0F, 225, 250, 255, al);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CryoRegisvineEntity entity) {
        return TEXTURE;
    }
}
