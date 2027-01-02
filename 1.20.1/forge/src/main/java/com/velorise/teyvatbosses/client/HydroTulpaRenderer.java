package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.DynamicBoneChain;
import com.velorise.teyvatbosses.client.model.HydroSpearModel;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
import com.velorise.teyvatbosses.item.TidebreakerItem;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Ruin-Guard-grade Renderer for Boss #9 {@link HydroTulpaEntity}:
 * <ul>
 *   <li>21-bone Pose-Snapshot Shortest-Arc Crossfade state machine ({@link AnimSM} + {@link BonePose})
 *       with {@code animEpoch} tracking and per-skill adaptive blend durations.</li>
 *   <li>True Hitstop freeze-frame ({@code frozenEvalSec}) + high-frequency impact body shudder
 *       ({@link #computeImpactShudder}) on heavy slams, spear release, and absorb-interrupted stagger.</li>
 *   <li>Procedural secondary motion layer: exact +1.0/-1.0 water vortex counter-spin, live head
 *       pitch/yaw tracking toward the player, hurt recoil impulse, and Enhanced-phase vibration.</li>
 *   <li>3D Eye Glint Star telegraph ({@link #drawEyeGlintStar}), Genshin ground telegraphs,
 *       dual-layer Hydro shockwave rings, 3D Hydro slash arcs, siphon beam, and boss theme music.</li>
 * </ul>
 */
public class HydroTulpaRenderer extends EntityRenderer<HydroTulpaEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_tulpa_emissive.png");
    public static final ResourceLocation SPEAR_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_spear.png");
    public static final ResourceLocation SPEAR_EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/hydro_spear_emissive.png");
    public static final ResourceLocation HYDRO_WATER_SHELL_TEX =
            TeyvatBossesConstants.id("textures/vfx/hydro_water_shell.png");
    private static final String[][] FOOT_CHAINS = {
            {"root", "vortex_base"}
    };
    private static final float[][][] SOLE_POINTS = {
            {{-1.44F, 2.30F, -1.44F}, {1.44F, 2.30F, -1.44F}, {-1.44F, 2.30F, 1.44F}, {1.44F, 2.30F, 1.44F}}
    };
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.hydro_tulpa_theme");
    private static final String[] SWORD_CHAIN = { "root", "vortex_base", "vortex_mid", "torso", "chest", "arm_l_upper", "arm_l_fore", "arm_l_hand", "weapon_sword" };
    private static final String[] SPEAR_CHAIN = { "root", "vortex_base", "vortex_mid", "torso", "chest", "arm_r_upper", "arm_r_fore", "arm_r_hand", "weapon_spear" };
    private static final String[] HAMMER_CHAIN = { "root", "vortex_base", "vortex_mid", "torso", "chest", "arm_r_upper", "arm_r_fore", "arm_r_hand", "weapon_hammer" };

    private static final DynamicBoneChain.Config CREST_CHAIN = new DynamicBoneChain.Config(
            new String[]{"crest"},
            8.0F, 0.85F,
            -0.04F, -0.06F,
            0.03F, 0.05F,
            0.08F,
            2.8F, 0.010F,
            0.14F, 0.12F,
            0.45F, 0.55F,
            0.14F
    );

    private static final DynamicBoneChain.Config HIP_FIN_L_CHAIN = new DynamicBoneChain.Config(
            new String[]{"hip_fin_l"},
            7.2F, 0.85F,
            -0.04F, -0.08F,
            0.04F, 0.06F,
            0.10F,
            2.6F, 0.012F,
            0.16F, 0.14F,
            0.55F, 0.45F,
            0.16F
    );

    private static final DynamicBoneChain.Config HIP_FIN_R_CHAIN = new DynamicBoneChain.Config(
            new String[]{"hip_fin_r"},
            7.2F, 0.85F,
            -0.04F, -0.08F,
            0.04F, 0.06F,
            0.10F,
            2.6F, 0.012F,
            0.16F, 0.14F,
            0.55F, 0.45F,
            0.16F
    );

    private static final class AnimSM {
        String lastClip = null;
        int lastEpoch = -1;
        int lastAnimState = -1;
        float clipStartTick = 0.0F;
        float blendStartTick = -100.0F;
        float blendDurTicks = 4.0F;
        float lastClientSec = 0.0F;
        float vortexAngleRad = 0.0F;
        float smoothBodyYaw = 0.0F;
        boolean yawInitialized = false;
        float smoothEnhancedScale = 1.0F;
        float smoothSpearPitch = 0.0F;
        float smoothSpearYaw = 0.0F;
        float smoothHeadYaw = 0.0F;
        float smoothHeadPitch = 0.0F;
        float smoothLookWeight = 0.0F;
        float submergeProgress = 1.0F;
        boolean wasHitstop = false;
        float frozenEvalSec = 0.0F;
        int lastShakeState = -1;
        int lastShakeTick = -1;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final DynamicBoneChain.State crestState = new DynamicBoneChain.State(CREST_CHAIN.bones.length);
        final DynamicBoneChain.State hipFinLState = new DynamicBoneChain.State(HIP_FIN_L_CHAIN.bones.length);
        final DynamicBoneChain.State hipFinRState = new DynamicBoneChain.State(HIP_FIN_R_CHAIN.bones.length);
        final SmoothPoseBlender.IntermittentTrigger idleRipple = new SmoothPoseBlender.IntermittentTrigger(4.0F, 8.5F, 1.4F, 2);
    }

    private final Map<HydroTulpaEntity, AnimSM> animStates = new WeakHashMap<>();
    private final HydroTulpaModel<HydroTulpaEntity> bodyModel;
    private final HydroTulpaModel<HydroTulpaEntity> emissiveModel;
    private final HydroSpearModel<HydroTulpaEntity> spearModel;
    private ItemStack cachedSwordStack = ItemStack.EMPTY;
    private ItemStack cachedHammerStack = ItemStack.EMPTY;

    public HydroTulpaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION));
        this.emissiveModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE));
        this.spearModel = new HydroSpearModel<>(ctx.bakeLayer(HydroSpearModel.LAYER_LOCATION));
        this.shadowRadius = 3.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(HydroTulpaEntity entity) {
        return TEXTURE;
    }

    private static float blendDurationFor(int animState) {
        return switch (animState) {
            case HydroTulpaEntity.STATE_ABSORB_INTERRUPTED -> 1.5F;
            case HydroTulpaEntity.STATE_DIVE_TELEPORT -> 2.0F;
            case HydroTulpaEntity.STATE_FIST_STRIKE,
                 HydroTulpaEntity.STATE_SPEAR_TOSS,
                 HydroTulpaEntity.STATE_SWORD_COMBO,
                 HydroTulpaEntity.STATE_HAMMER_WHIRL,
                 HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE -> 3.0F;
            case HydroTulpaEntity.STATE_ABSORB_HALF_TULPA -> 4.5F;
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
    public void render(HydroTulpaEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DORMANT
                        && entity.getAnimState() != HydroTulpaEntity.STATE_DEFEATED);

        float liveTick = entity.tickCount + partialTicks;
        float clientSec = liveTick / 20.0F;
        int animState = entity.getAnimState();
        int animEpoch = entity.getAnimEpoch();
        float stateTicks = entity.getStateTicks() + partialTicks;
        String targetClip = entity.getActiveAnimationClip();

        AnimSM sm = animStates.computeIfAbsent(entity, e -> {
            AnimSM s = new AnimSM();
            s.lastClip = targetClip;
            s.lastEpoch = animEpoch;
            s.lastAnimState = animState;
            s.clipStartTick = liveTick;
            s.blendStartTick = liveTick - 20.0F;
            s.lastClientSec = clientSec;
            s.smoothBodyYaw = e.getSyncedBodyYaw();
            s.yawInitialized = true;
            s.smoothEnhancedScale = e.isEnhanced() ? 1.35F : 1.0F;
            s.submergeProgress = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
            return s;
        });

        float dt = Math.max(0.0F, Math.min(0.10F, clientSec - sm.lastClientSec));
        sm.lastClientSec = clientSec;

        // Smooth synced body yaw (instant snap only while completely underwater during dive relocation)
        float targetBodyYaw = entity.getSyncedBodyYaw();
        if (!sm.yawInitialized || (animState == HydroTulpaEntity.STATE_DIVE_TELEPORT && stateTicks >= 15.0F && stateTicks <= 23.0F)) {
            sm.smoothBodyYaw = targetBodyYaw;
            sm.yawInitialized = true;
        } else {
            float yawDiff = Mth.wrapDegrees(targetBodyYaw - sm.smoothBodyYaw);
            sm.smoothBodyYaw += yawDiff * Math.min(1.0F, dt * 14.0F);
        }
        float bodyYaw = sm.smoothBodyYaw;

        triggerCameraShake(entity, sm);

        // Render world-aligned Hydro Telegraphs & 3D Combat VFX first
        renderCombatVfx(entity, animState, stateTicks, bodyYaw, clientSec, partialTicks, poseStack, buffer);

        // Stay hidden underwater when dormant
        float targetSubmerge = (animState == HydroTulpaEntity.STATE_DORMANT) ? 1.0F : 0.0F;
        float submergeSpeed = (animState == HydroTulpaEntity.STATE_INTRO) ? 4.2F : 1.8F;
        sm.submergeProgress = Mth.lerp(Math.min(1.0F, dt * submergeSpeed), sm.submergeProgress, targetSubmerge);
        if (animState == HydroTulpaEntity.STATE_DORMANT && sm.submergeProgress > 0.96F) {
            this.shadowRadius = 0.0F;
            return;
        }

        boolean hiddenInDive = (animState == HydroTulpaEntity.STATE_DIVE_TELEPORT && stateTicks > 12.0F && stateTicks < 24.0F);
        this.shadowRadius = hiddenInDive ? 0.0F : 3.6F * (1.0F - sm.submergeProgress);

        boolean isLoopClip = (animState == HydroTulpaEntity.STATE_IDLE || animState == HydroTulpaEntity.STATE_DORMANT);

        // Detect clip or animEpoch transition -> snapshot all bones for shortest-arc crossfade
        if (sm.lastClip != null && (!sm.lastClip.equals(targetClip) || sm.lastEpoch != animEpoch)) {
            sm.poseBlender.captureSnapshot(HydroTulpaModel.ALL_BONES, bodyModel::getBone);
            sm.blendStartTick = liveTick;
            sm.blendDurTicks = blendDurationFor(animState);
            sm.clipStartTick = isLoopClip ? liveTick : (liveTick - entity.getStateTicks());
            sm.lastClip = targetClip;
            sm.lastEpoch = animEpoch;
            sm.lastAnimState = animState;
            sm.wasHitstop = false;
        }

        float liveEvalSec = isLoopClip ? clientSec : Math.max(0.0F, (liveTick - sm.clipStartTick) / 20.0F);

        // Ruin-Guard-style true Hitstop pose freeze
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

        // Evaluate target clip into bodyModel
        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("hydro_tulpa", targetClip);
        if (clip != null) {
            BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, evalSec, 1.0F, false);
        }

        // Shortest-arc 3-axis Pose-Snapshot C2-Quintic crossfade via SmoothPoseBlender
        float rawAlpha = (sm.blendDurTicks > 0.01F)
                ? Mth.clamp((liveTick - sm.blendStartTick) / sm.blendDurTicks, 0.0F, 1.0F)
                : 1.0F;
        if (sm.poseBlender.hasSnapshot()) {
            sm.poseBlender.blendFromSnapshot(HydroTulpaModel.ALL_BONES, bodyModel::getBone, rawAlpha);
        }

        // Capture pure clip-blended pose BEFORE procedural overlays & springs so snapshots stay drift-free
        sm.poseBlender.recordRenderedPose(HydroTulpaModel.ALL_BONES, bodyModel::getBone);

        // Procedural secondary motion layer (vortex spin, player look-at pitch/yaw, hurt recoil, Enhanced vibration)
        applyProceduralSecondaryMotion(entity, animState, stateTicks, bodyYaw, dt, clientSec, liveTick, sm);

        // Subtle ambient living-water ripple on crest & pauldrons during idle
        float rippleW = sm.idleRipple.step(dt, animState == HydroTulpaEntity.STATE_IDLE && !hiddenInDive);
        if (rippleW > 0.005F) {
            ModelPart pl = bodyModel.getBone("pauldron_l");
            ModelPart pr = bodyModel.getBone("pauldron_r");
            ModelPart cr = bodyModel.getBone("crest");
            if (sm.idleRipple.getVariant() == 0) {
                if (pl != null) pl.zRot += rippleW * 0.08F;
                if (pr != null) pr.zRot -= rippleW * 0.08F;
                if (cr != null) cr.xRot -= rippleW * 0.10F;
            } else {
                if (cr != null) cr.yRot += Mth.sin(clientSec * 4.2F) * rippleW * 0.12F;
            }
        }

        // Gentle critically-damped secondary water sway on crest & hip fins
        float hSpeed = (float) Math.max(Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo), entity.getDeltaMovement().horizontalDistance());
        float vSpeed = (float) (entity.getY() - entity.yo);
        float finWeight = (animState == HydroTulpaEntity.STATE_DORMANT || animState == HydroTulpaEntity.STATE_DEFEATED) ? 0.0F : 1.0F;
        DynamicBoneChain.apply(bodyModel::getBone, CREST_CHAIN, sm.crestState, dt, clientSec, bodyYaw, hSpeed, Mth.clamp(vSpeed, -0.18F, 0.18F), 0.0F, finWeight, entity.isEnhanced());
        DynamicBoneChain.apply(bodyModel::getBone, HIP_FIN_L_CHAIN, sm.hipFinLState, dt, clientSec, bodyYaw, hSpeed, Mth.clamp(vSpeed, -0.18F, 0.18F), 0.0F, finWeight, entity.isEnhanced());
        DynamicBoneChain.apply(bodyModel::getBone, HIP_FIN_R_CHAIN, sm.hipFinRState, dt, clientSec, bodyYaw, hSpeed, Mth.clamp(vSpeed, -0.18F, 0.18F), 0.0F, finWeight, entity.isEnhanced());

        emissiveModel.copyPoseFrom(bodyModel);

        // Hide embedded procedural weapon cubes so only the real HydroSpear / Tidebreaker models render
        setWeaponBoneVisibility(bodyModel, false);
        setWeaponBoneVisibility(emissiveModel, false);

        // Smooth 1.00x <-> 1.35x Enhanced scale
        float targetScale = entity.isEnhanced() ? 1.35F : 1.0F;
        sm.smoothEnhancedScale = Mth.lerp(Math.min(1.0F, dt * 4.2F), sm.smoothEnhancedScale, targetScale);
        float renderScale = sm.smoothEnhancedScale * 2.0F;

        // High-frequency model-space impact shudder (Ruin Guard style)
        float shudder = computeImpactShudder(animState, evalSec, sm.wasHitstop);
        double shudderX = shudder > 0.0F ? Mth.sin(liveTick * 31.0F) * shudder : 0.0D;
        double shudderZ = shudder > 0.0F ? Mth.cos(liveTick * 27.0F) * shudder : 0.0D;

        poseStack.pushPose();
        poseStack.translate(shudderX, -sm.submergeProgress * 7.6D, shudderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-renderScale, -renderScale, renderScale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        if (sm.submergeProgress < 0.02F && !"intro".equals(targetClip) && !"dive_teleport".equals(targetClip) && !"defeated".equals(targetClip)) {
            float footSink = BossFootIK.computeFootSinkBlocks(bodyModel::getBone, FOOT_CHAINS, SOLE_POINTS, 1.501F);
            if (footSink > 0.002F) {
                poseStack.translate(0.0D, -Math.min(footSink, 0.55F), 0.0D);
            }
        }

        float deathDissolve = (animState == HydroTulpaEntity.STATE_DEFEATED)
                ? BossDeathDissolveHelper.computeProgress(liveTick - sm.clipStartTick, 24.0F, 59.0F)
                : (entity.deathTime > 0 ? BossDeathDissolveHelper.computeProgress(entity.deathTime + partialTicks, 2.0F, 19.5F) : 0.0F);
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0x55D6FF);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyLight = LightTexture.pack(
                Math.max(11, LightTexture.block(packedLight)),
                Math.max(11, LightTexture.sky(packedLight))
        );
        BossDeathDissolveHelper.renderModel(
                bodyModel, TEXTURE, RenderType.entityCutoutNoCull(TEXTURE),
                poseStack, buffer, bodyLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F, deathDissolve
        );

        float pulse = entity.isEnhanced()
                ? 0.88F + 0.12F * Mth.sin(clientSec * 8.0F)
                : 0.78F + 0.14F * Mth.sin(clientSec * 3.5F);
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        int alpha = Mth.clamp((int) (pulse * 255.0F * emScale), 0, 255);
        int rgb = entity.isEnhanced() ? 0xCCF9FF : 0x7CEBFF;
        if (emScale > 0.01F) {
            // Layer 2: Scrolling translucent living-water caustic shell over inner Hydro core
            float shellAF = Mth.clamp((entity.isEnhanced() ? 0.725F : 0.608F) * emScale, 0.0F, 1.0F);
            VertexConsumer waterVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxScrollingWater(
                    HYDRO_WATER_SHELL_TEX, clientSec * 0.14F, -clientSec * 0.42F));
            emissiveModel.renderToBuffer(poseStack, waterVc, bodyLight, OverlayTexture.NO_OVERLAY, 0.784F, 0.957F, 1.0F, shellAF);

            VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha / 255.0F);
        }
        if (deathDissolve < 0.34F) {
            renderRealBossWeapons(entity, animState, stateTicks, bodyYaw, sm.smoothSpearPitch, sm.smoothSpearYaw, renderScale, poseStack, buffer, bodyLight, overlay, clientSec, alpha, rgb);
        }
        poseStack.popPose();

        // 3D Eye Glint Star telegraph before major strikes (Ruin Guard style)
        float glint = computeEyeGlintIntensity(animState, stateTicks);
        if (glint > 0.02F && !hiddenInDive) {
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            Vec3 eyeFwd = Vec3.directionFromRotation(0.0F, bodyYaw).scale(1.05D * renderScale);
            GenshinVfxHelper.drawBillboardFlare(
                    poseStack, flareVc, eyeFwd.x, 2.55D * renderScale, eyeFwd.z,
                    (0.65F + 0.50F * glint) * renderScale, clientSec * 65.0F,
                    225, 252, 255, Mth.clamp((int) (glint * 250.0F), 0, 255)
            );
        }

        boolean isDash = (animState == HydroTulpaEntity.STATE_DIVE_TELEPORT
                || animState == HydroTulpaEntity.STATE_HAMMER_WHIRL
                || animState == HydroTulpaEntity.STATE_FIST_STRIKE);
        BossAfterimageHelper.record(entity, bodyYaw, isDash && !hiddenInDive, 2);
        BossAfterimageHelper.renderAfterimages(entity, partialTicks, renderScale, poseStack, buffer, TEXTURE, 0x38C6FF, 0.34F,
                (ps, vc, r, g, b, a) -> bodyModel.renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, a));

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }


    private static void setWeaponBoneVisibility(HydroTulpaModel<?> model, boolean visible) {
        ModelPart sword = model.getBone("weapon_sword");
        ModelPart spear = model.getBone("weapon_spear");
        ModelPart hammer = model.getBone("weapon_hammer");
        if (sword != null) sword.visible = visible;
        if (spear != null) spear.visible = visible;
        if (hammer != null) hammer.visible = visible;
    }

    private ItemStack getRealTidebreakerStack(boolean hammerForm) {
        ItemStack cached = hammerForm ? this.cachedHammerStack : this.cachedSwordStack;
        if (!cached.isEmpty()) return cached;
        Item item = TeyvatBossesItems.tidebreaker();
        if (item == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(item);
        TidebreakerItem.setHammerForm(stack, hammerForm);
        if (hammerForm) {
            this.cachedHammerStack = stack;
        } else {
            this.cachedSwordStack = stack;
        }
        return stack;
    }

    private void applyBoneChain(PoseStack poseStack, String[] chain) {
        for (String name : chain) {
            ModelPart part = bodyModel.getBone(name);
            if (part != null) {
                part.translateAndRotate(poseStack);
            }
        }
    }

    /**
     * Renders the mod's actual weapon models (HydroSpearModel for spear throws/lance strikes,
     * Tidebreaker Sword 3D item model for sword combos, and Tidebreaker Hammer 3D item model
     * for hammer whirl/slams) directly attached to the boss's animated weapon bones.
     */
    private void renderRealBossWeapons(HydroTulpaEntity entity, int animState, float stateTicks,
                                       float bodyYaw, float spearAimPitchDeg, float spearAimYawDeg, float renderScale,
                                       PoseStack poseStack, MultiBufferSource buffer,
                                       int bodyLight, int overlay, float clientSec, int alpha, int rgb) {
        // 1. Real Hydro Spear (HydroSpearModel + hydro_spear.png / hydro_spear_emissive.png)
        ModelPart spearBone = bodyModel.getBone("weapon_spear");
        boolean hideAfterRelease = (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && stateTicks >= 36.0F);
        if (!hideAfterRelease && spearBone != null && spearBone.xScale > 0.05F) {
            poseStack.pushPose();
            applyBoneChain(poseStack, SPEAR_CHAIN);
            poseStack.scale(0.74F, 0.74F, 0.74F);
            spearModel.vortex_ring.zRot = clientSec * 9.5F;
            VertexConsumer spearVc = buffer.getBuffer(RenderType.entityCutoutNoCull(SPEAR_TEXTURE));
            spearModel.renderToBuffer(poseStack, spearVc, bodyLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            VertexConsumer spearEmVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(SPEAR_EMISSIVE_TEXTURE));
            int emArgb = (alpha << 24) | rgb;
            spearModel.renderToBuffer(poseStack, spearEmVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ((emArgb >> 16) & 0xFF) / 255.0F, ((emArgb >> 8) & 0xFF) / 255.0F, (emArgb & 0xFF) / 255.0F, ((emArgb >>> 24) & 0xFF) / 255.0F);
            if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && stateTicks >= 6.0F) {
                float charge = Mth.clamp((stateTicks - 6.0F) / 30.0F, 0.0F, 1.0F);
                VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                poseStack.pushPose();
                poseStack.translate(0.0F, 0.0F, -1.59F);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(
                        poseStack, skirtVc, 0.0D, 0.0D, 0.0D,
                        0.28F + 0.35F * charge, 0.55F + 0.75F * charge, 0.65F + 0.90F * charge,
                        2.0F, clientSec * 1.4F,
                        130, 238, 255, Mth.clamp((int) ((110.0F + 135.0F * charge)), 0, 255), 35
                );
                GenshinVfxHelper.drawTexturedShockwaveSkirt(
                        poseStack, skirtVc, 0.0D, -0.15D, 0.0D,
                        0.18F + 0.22F * charge, 0.34F + 0.42F * charge, 1.20F + 0.85F * charge,
                        2.0F, -clientSec * 2.1F,
                        225, 252, 255, Mth.clamp((int) ((90.0F + 155.0F * charge)), 0, 255), 25
                );
                poseStack.popPose();
            }
            poseStack.popPose();
        }

        // 2. Real Tidebreaker Sword (models/item/tidebreaker_sword.json)
        ModelPart swordBone = bodyModel.getBone("weapon_sword");
        if (swordBone != null && swordBone.xScale > 0.05F) {
            ItemStack swordStack = getRealTidebreakerStack(false);
            if (!swordStack.isEmpty()) {
                poseStack.pushPose();
                applyBoneChain(poseStack, SWORD_CHAIN);
                // Undo entity (-X,-Y,+Z) parity flip and align item +Y (blade) along weapon bone -Z
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                poseStack.scale(1.48F, 1.48F, 1.48F);
                poseStack.translate(0.0D, 0.24D, 0.0D);
                Minecraft.getInstance().getItemRenderer().renderStatic(
                        swordStack, ItemDisplayContext.NONE, bodyLight, OverlayTexture.NO_OVERLAY,
                        poseStack, buffer, entity.level(), entity.getId());
                poseStack.popPose();
            }
        }

        // 3. Real Tidebreaker Hammer (models/item/tidebreaker_hammer.json)
        ModelPart hammerBone = bodyModel.getBone("weapon_hammer");
        if (hammerBone != null && hammerBone.xScale > 0.05F) {
            ItemStack hammerStack = getRealTidebreakerStack(true);
            if (!hammerStack.isEmpty()) {
                poseStack.pushPose();
                applyBoneChain(poseStack, HAMMER_CHAIN);
                // Undo entity (-X,-Y,+Z) parity flip and align item +Y (hammer shaft/head) along weapon bone -Z
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                poseStack.scale(1.68F, 1.68F, 1.68F);
                poseStack.translate(0.0D, 0.125D, 0.0D);
                Minecraft.getInstance().getItemRenderer().renderStatic(
                        hammerStack, ItemDisplayContext.NONE, bodyLight, OverlayTexture.NO_OVERLAY,
                        poseStack, buffer, entity.level(), entity.getId());
                poseStack.popPose();
            }
        }
    }

    private void applyProceduralSecondaryMotion(HydroTulpaEntity entity, int animState, float stateTicks,
                                                float bodyYaw, float dt, float clientSec, float liveTick, AnimSM sm) {
        // 1. Continuous water vortex spin with exact +1.0 / -1.0 counter-rotation (zero torso drift!)
        float spinRate = switch (animState) {
            case HydroTulpaEntity.STATE_HAMMER_WHIRL -> 3.8F;
            case HydroTulpaEntity.STATE_ABSORB_HALF_TULPA -> 4.4F;
            case HydroTulpaEntity.STATE_DIVE_TELEPORT -> 5.2F;
            case HydroTulpaEntity.STATE_ABSORB_INTERRUPTED -> 6.0F;
            case HydroTulpaEntity.STATE_DEFEATED -> 1.1F;
            default -> entity.isEnhanced() ? 2.8F : 2.1F;
        };
        if (!sm.wasHitstop) {
            sm.vortexAngleRad += dt * spinRate;
            if (sm.vortexAngleRad > (float) (Math.PI * 200.0D)) {
                sm.vortexAngleRad -= (float) (Math.PI * 200.0D);
            }
        }
        ModelPart vb = bodyModel.getBone("vortex_base");
        ModelPart vm = bodyModel.getBone("vortex_mid");
        if (vb != null) vb.yRot += sm.vortexAngleRad;
        if (vm != null) vm.yRot -= sm.vortexAngleRad;

        // 2. Smooth multi-bone neck/head tracking (server gaze + close idle player tracking)
        ModelPart neck = bodyModel.getBone("neck");
        ModelPart head = bodyModel.getBone("head");
        ModelPart torso = bodyModel.getBone("torso");
        ModelPart crest = bodyModel.getBone("crest");
        float desiredWeight = switch (animState) {
            case HydroTulpaEntity.STATE_IDLE, HydroTulpaEntity.STATE_INTRO -> 1.0F;
            case HydroTulpaEntity.STATE_SPEAR_TOSS -> 0.85F;
            case HydroTulpaEntity.STATE_FIST_STRIKE,
                 HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE,
                 HydroTulpaEntity.STATE_ABSORB_HALF_TULPA -> 0.30F;
            default -> 0.0F;
        };
        float targetHeadYawDeg = entity.getSyncedHeadYaw();
        float targetHeadPitchDeg = entity.getSyncedHeadPitch();
        if (!entity.hasCombatTarget() && animState == HydroTulpaEntity.STATE_IDLE) {
            Player localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null && localPlayer.distanceToSqr(entity) < 24.0D * 24.0D) {
                double dx = localPlayer.getX() - entity.getX();
                double dy = localPlayer.getEyeY() - (entity.getY() + 5.1D);
                double dz = localPlayer.getZ() - entity.getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float relYaw = Mth.clamp(Mth.wrapDegrees(desiredYaw - bodyYaw), -42.0F, 42.0F);
                float relPitch = Mth.clamp((float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG), -26.0F, 22.0F);
                targetHeadYawDeg = Mth.lerp(0.65F, targetHeadYawDeg, relYaw);
                targetHeadPitchDeg = Mth.lerp(0.65F, targetHeadPitchDeg, relPitch);
            }
        }
        float lookK = Math.min(1.0F, dt * 7.5F);
        sm.smoothHeadYaw += Mth.wrapDegrees(targetHeadYawDeg - sm.smoothHeadYaw) * lookK;
        sm.smoothHeadPitch = Mth.lerp(lookK, sm.smoothHeadPitch, targetHeadPitchDeg);
        sm.smoothLookWeight = Mth.lerp(Math.min(1.0F, dt * 6.0F), sm.smoothLookWeight, desiredWeight);
        if (sm.smoothLookWeight > 0.005F) {
            float yawRad = sm.smoothHeadYaw * Mth.DEG_TO_RAD * sm.smoothLookWeight;
            float pitchRad = sm.smoothHeadPitch * Mth.DEG_TO_RAD * sm.smoothLookWeight;
            if (neck != null) {
                neck.yRot += yawRad * 0.35F;
                neck.xRot += pitchRad * 0.30F;
            }
            if (head != null) {
                head.yRot += yawRad * 0.65F;
                head.xRot += pitchRad * 0.70F;
            }
        }

        // 3. Hurt flinch micro-recoil when struck by player
        if (entity.hurtTime > 0 && torso != null) {
            float hurtFrac = (float) entity.hurtTime / (float) Math.max(1, entity.hurtDuration);
            float kick = Mth.sin(hurtFrac * (float) Math.PI) * 0.10F;
            torso.xRot -= kick;
            if (head != null) head.xRot -= kick * 0.8F;
        }

        // 4. Enhanced-phase calm crest breathing (no torso jitter!)
        if (entity.isEnhanced() && animState != HydroTulpaEntity.STATE_DEFEATED && crest != null) {
            crest.xRot += Mth.sin(clientSec * 3.2F) * 0.04F;
        }

        // 4b. Dynamic up/down spear aim pitch (X + Z shoulder elevation) & yaw synced from server ballistic solver
        float targetSpearPitch = (animState == HydroTulpaEntity.STATE_SPEAR_TOSS) ? entity.getSyncedSpearAimPitch() : 0.0F;
        float targetSpearYaw = (animState == HydroTulpaEntity.STATE_SPEAR_TOSS) ? entity.getSyncedSpearAimYaw() : 0.0F;
        float aimLerp = Math.min(1.0F, dt * 14.0F);
        sm.smoothSpearPitch = Mth.lerp(aimLerp, sm.smoothSpearPitch, targetSpearPitch);
        sm.smoothSpearYaw = Mth.lerp(aimLerp, sm.smoothSpearYaw, targetSpearYaw);
        if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS) {
            float aimW;
            if (stateTicks < 6.0F) {
                aimW = 0.0F;
            } else if (stateTicks < 18.0F) {
                aimW = (stateTicks - 6.0F) / 12.0F;
            } else if (stateTicks <= 38.0F) {
                aimW = 1.0F;
            } else if (stateTicks < 54.0F) {
                aimW = 1.0F - (stateTicks - 38.0F) / 16.0F;
            } else {
                aimW = 0.0F;
            }
            if (aimW > 0.001F) {
                float pitchDeltaRad = sm.smoothSpearPitch * Mth.DEG_TO_RAD * aimW;
                float yawDeltaRad = sm.smoothSpearYaw * Mth.DEG_TO_RAD * aimW;
                ModelPart chestBone = bodyModel.getBone("chest");
                ModelPart armRUpper = bodyModel.getBone("arm_r_upper");
                ModelPart armRFore = bodyModel.getBone("arm_r_fore");
                if (torso != null) torso.xRot -= pitchDeltaRad * 0.16F;
                if (chestBone != null) {
                    chestBone.xRot -= pitchDeltaRad * 0.16F;
                    chestBone.yRot -= yawDeltaRad * 0.35F;
                }
                if (armRUpper != null) {
                    armRUpper.xRot -= pitchDeltaRad * 0.38F;
                    armRUpper.yRot -= yawDeltaRad * 0.65F;
                }
                if (armRFore != null) {
                    armRFore.xRot -= pitchDeltaRad * 0.30F;
                }
            }
        }

        // 5. Combat & idle finger articulation across all 20 finger/thumb bones
        applyCombatFingerAnimation(entity, animState, stateTicks, clientSec);
    }

    private void applyCombatFingerAnimation(HydroTulpaEntity entity, int animState, float t, float clientSec) {
        // Default: Ruin-Guard-style crisp closed armored FIST (zero continuous idle finger wiggle)
        float lCurl = 0.92F;
        float rCurl = 0.92F;
        float lSplay = -0.02F;
        float rSplay = -0.02F;
        float lWave = 0.0F;
        float rWave = 0.0F;
        float waveSpeed = 0.0F;

        switch (animState) {
            case HydroTulpaEntity.STATE_SWORD_COMBO -> {
                // Left hand locks tight around Tidebreaker sword hilt; right off-hand opens cleanly on windups & clenches on strike
                lCurl = 0.98F;
                lSplay = -0.04F;
                boolean windup = (t < 26.0F) || (t >= 38.0F && t < 54.0F);
                rCurl = windup ? 0.14F : 0.86F;
                rSplay = windup ? 0.18F : 0.00F;
            }
            case HydroTulpaEntity.STATE_HAMMER_WHIRL -> {
                // Right hand grips thicker Tidebreaker hammer shaft cleanly; left balance hand spreads then braces into a fist on slam
                rCurl = 0.90F;
                rSplay = -0.04F;
                boolean slam = (t >= 76.0F && t <= 104.0F);
                lCurl = slam ? 0.90F : 0.16F;
                lSplay = slam ? 0.00F : 0.20F;
            }
            case HydroTulpaEntity.STATE_SPEAR_TOSS -> {
                // Right hand grips Hydro Spear tightly on windup, then snaps wide open on throw release (t >= 35.5)
                if (t < 35.5F) {
                    rCurl = 0.98F;
                    rSplay = -0.03F;
                } else if (t <= 53.0F) {
                    float rel = Mth.clamp((t - 35.5F) / 5.0F, 0.0F, 1.0F);
                    rCurl = Mth.lerp(rel, 0.98F, -0.10F);
                    rSplay = Mth.lerp(rel, -0.03F, 0.24F);
                } else {
                    float rec = Mth.clamp((t - 53.0F) / 14.0F, 0.0F, 1.0F);
                    rCurl = Mth.lerp(rec, -0.10F, 0.45F);
                    rSplay = Mth.lerp(rec, 0.24F, 0.04F);
                }
                // Left hand aims open cleanly
                lCurl = 0.10F;
                lSplay = 0.18F;
            }
            case HydroTulpaEntity.STATE_FIST_STRIKE -> {
                // Right hand opens during windup, then snaps into a crushed iron fist for impact
                if (t < 19.0F) {
                    rCurl = 0.08F;
                    rSplay = 0.22F;
                } else if (t <= 44.0F) {
                    float clench = Mth.clamp((t - 19.0F) / 4.5F, 0.0F, 1.0F);
                    rCurl = Mth.lerp(clench, 0.08F, 1.05F);
                    rSplay = Mth.lerp(clench, 0.22F, -0.04F);
                } else {
                    float relax = Mth.clamp((t - 44.0F) / 12.0F, 0.0F, 1.0F);
                    rCurl = Mth.lerp(relax, 1.05F, 0.55F);
                    rSplay = Mth.lerp(relax, -0.04F, 0.02F);
                }
                lCurl = 0.80F;
                lSplay = 0.00F;
            }
            case HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE -> {
                // Right hand holds Hydro Spear; both hands hold steady firm poses (no sloppy waving)
                rCurl = 0.94F;
                rSplay = -0.03F;
                lCurl = 0.24F;
                lSplay = 0.18F;
            }
            case HydroTulpaEntity.STATE_ABSORB_HALF_TULPA -> {
                // Both hands open wide with subtle channeling ripple while absorbing Half-Tulpa
                lCurl = 0.18F;
                rCurl = 0.18F;
                lSplay = 0.24F;
                rSplay = 0.24F;
                lWave = 0.08F;
                rWave = 0.08F;
                waveSpeed = 5.2F;
            }
            case HydroTulpaEntity.STATE_DEFEATED, HydroTulpaEntity.STATE_ABSORB_INTERRUPTED -> {
                lCurl = 0.18F;
                rCurl = 0.18F;
                lSplay = 0.08F;
                rSplay = 0.08F;
            }
            default -> {
                if (entity.isEnhanced()) {
                    lCurl = 0.98F;
                    rCurl = 0.98F;
                    lSplay = -0.04F;
                    rSplay = -0.04F;
                }
            }
        }

        applyHandFingers("l", 1.0F, lCurl, lSplay, lWave, clientSec * waveSpeed);
        applyHandFingers("r", -1.0F, rCurl, rSplay, rWave, clientSec * waveSpeed + 1.15F);
    }

    private void applyHandFingers(String side, float sideSign, float curl, float splay, float waveAmp, float phase) {
        // sideSign = +1.0 for Left Hand (palm +X inward, curl via -zRot), -1.0 for Right Hand (palm -X inward, curl via +zRot)
        final float[] splayWeights = { -1.15F, -0.35F, 0.45F, 1.25F };
        final float[] staggerCurl = { 0.00F, 0.03F, 0.06F, 0.10F };
        for (int i = 0; i < 4; i++) {
            int idx = i + 1;
            ModelPart prox = bodyModel.getBone("finger_" + side + "_" + idx);
            ModelPart dist = bodyModel.getBone("finger_" + side + "_" + idx + "_tip");
            float wave = waveAmp > 0.0F ? Mth.sin(phase - i * 0.58F) * waveAmp : 0.0F;
            float fCurl = Mth.clamp(curl + staggerCurl[i] + wave, -0.25F, 1.12F);
            if (prox != null) {
                prox.zRot = -sideSign * (0.08F + fCurl * 0.95F);
                prox.xRot = splayWeights[i] * (0.04F + splay * 0.42F);
            }
            if (dist != null) {
                dist.zRot = -sideSign * (0.12F + fCurl * 1.12F);
                dist.xRot = 0.0F;
            }
        }

        ModelPart thumb = bodyModel.getBone("thumb_" + side);
        ModelPart thumbTip = bodyModel.getBone("thumb_" + side + "_tip");
        float tWave = waveAmp > 0.0F ? Mth.sin(phase + 0.45F) * waveAmp * 0.6F : 0.0F;
        float tCurl = Mth.clamp(curl + tWave, -0.20F, 1.10F);
        if (thumb != null) {
            thumb.xRot = 0.16F + tCurl * 0.24F - splay * 0.18F;
            thumb.yRot = sideSign * (0.12F + tCurl * 0.16F);
            thumb.zRot = -sideSign * (0.50F - tCurl * 0.16F);
        }
        if (thumbTip != null) {
            thumbTip.xRot = 0.12F + tCurl * 0.50F;
            thumbTip.zRot = sideSign * (0.04F + tCurl * 0.34F);
        }
    }

    private static float computeImpactShudder(int animState, float evalSec, boolean inHitstop) {
        if (inHitstop) return 0.065F;
        if (animState == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && evalSec < 0.45F) {
            return 0.085F * (1.0F - evalSec / 0.45F);
        }
        if (animState == HydroTulpaEntity.STATE_FIST_STRIKE && evalSec >= 1.25F && evalSec <= 1.50F) {
            return 0.055F;
        }
        if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && evalSec >= 1.75F && evalSec <= 1.95F) {
            return 0.045F;
        }
        if (animState == HydroTulpaEntity.STATE_HAMMER_WHIRL) {
            if (evalSec >= 4.28F && evalSec <= 4.62F) return 0.085F;
            if (evalSec >= 3.02F && evalSec <= 3.22F) return 0.045F;
            if (evalSec >= 1.92F && evalSec <= 2.10F) return 0.035F;
        }
        if (animState == HydroTulpaEntity.STATE_SWORD_COMBO) {
            if (evalSec >= 2.82F && evalSec <= 3.10F) return 0.065F;
            if (evalSec >= 1.48F && evalSec <= 1.64F) return 0.035F;
        }
        if (animState == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && evalSec >= 4.25F && evalSec <= 4.60F) {
            return 0.080F;
        }
        return 0.0F;
    }

    private static float computeEyeGlintIntensity(int animState, float t) {
        if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 20.0F && t <= 35.0F) {
            return Mth.sin(((t - 20.0F) / 15.0F) * (float) Math.PI);
        }
        if (animState == HydroTulpaEntity.STATE_FIST_STRIKE && t >= 10.0F && t <= 24.0F) {
            return Mth.sin(((t - 10.0F) / 14.0F) * (float) Math.PI);
        }
        if (animState == HydroTulpaEntity.STATE_SWORD_COMBO && ((t >= 16.0F && t <= 27.0F) || (t >= 44.0F && t <= 55.0F))) {
            return t <= 27.0F
                    ? Mth.sin(((t - 16.0F) / 11.0F) * (float) Math.PI)
                    : Mth.sin(((t - 44.0F) / 11.0F) * (float) Math.PI);
        }
        if (animState == HydroTulpaEntity.STATE_HAMMER_WHIRL && t >= 68.0F && t <= 84.0F) {
            return Mth.sin(((t - 68.0F) / 16.0F) * (float) Math.PI);
        }
        if (animState == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && t >= 66.0F && t <= 84.0F) {
            return Mth.sin(((t - 66.0F) / 18.0F) * (float) Math.PI);
        }
        return 0.0F;
    }

    /**
     * Renders all Hydro Tulpa combat VFX using textured 3D meshes under
     * {@link RenderType#entityTranslucentEmissive} with strict per-texture buffer batching
     * and 1:1 entity hitbox parity (following MINECRAFT_GENSHIN_VFX_GUIDE.md).
     */
    private void renderCombatVfx(HydroTulpaEntity entity, int st, float t, float bodyYaw, float clientSec,
                                 float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        boolean enh = entity.isEnhanced();
        Vec3 entityPos = new Vec3(
                Mth.lerp(partialTicks, entity.xo, entity.getX()),
                Mth.lerp(partialTicks, entity.yo, entity.getY()),
                Mth.lerp(partialTicks, entity.zo, entity.getZ())
        );

        // =====================================================================
        // PASS 1: Ground Telegraphs (Pattern C — 1:1 hitbox radii)
        // =====================================================================
        if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t >= 4.0F && t <= 27.0F) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, rel.x, 0.0D, rel.z, 4.4F, Mth.clamp((t - 4.0F) / 22.0F, 0.0F, 1.0F));
        } else if (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 10.0F && t <= 38.0F) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, rel.x, 0.0D, rel.z, enh ? 5.2F : 3.4F, Mth.clamp((t - 10.0F) / 26.0F, 0.0F, 1.0F));
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && t >= 68.0F && t <= 87.0F) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, rel.x, 0.0D, rel.z, enh ? 8.0F : 6.4F, Mth.clamp((t - 68.0F) / 18.0F, 0.0F, 1.0F));
        } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE) {
            if (t >= 6.0F && t <= 24.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, 0.0D, 0.0D, 0.0D, enh ? 5.2F : 4.2F, Mth.clamp((t - 6.0F) / 18.0F, 0.0F, 1.0F));
            } else if (t >= 66.0F && t <= 86.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, 0.0D, 0.0D, 0.0D, enh ? 7.2F : 6.0F, Mth.clamp((t - 66.0F) / 20.0F, 0.0F, 1.0F));
            }
        }

        // =====================================================================
        // PASS 2: Textured 4x2 Alpha-Erosion Hydro Slashes (Pattern A — batched)
        // =====================================================================
        if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t >= 22.0F && t <= 33.0F) {
            VertexConsumer slashVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
            float p = (t - 22.0F) / 11.0F;
            float rad = enh ? 6.2F : 4.8F;
            GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, bodyYaw + 20.0F - GenshinVfxHelper.easeOutExpo(p) * 50.0F,
                    2.60D, rad, 2.25F, 150.0F, -18.0F, 8.0F);
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL) {
            boolean sw1 = (t >= 34.0F && t <= 50.0F);
            boolean sw2 = (t >= 56.0F && t <= 72.0F);
            if (sw1 || sw2) {
                VertexConsumer slashVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
                if (sw1) {
                    float p = (t - 34.0F) / 16.0F;
                    float sweep = 0.55F * p + 0.45F * GenshinVfxHelper.easeOutExpo(p);
                    float rad = enh ? 7.6F : 6.2F;
                    float yaw1 = bodyYaw - 24.0F + sweep * 205.0F;
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, yaw1,
                            2.75D, rad, 3.05F, 235.0F, -20.0F, 6.0F);
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, yaw1 + 12.0F,
                            3.55D, rad * 0.92F, 1.95F, 210.0F, -28.0F, 8.0F);
                }
                if (sw2) {
                    float p = (t - 56.0F) / 16.0F;
                    float sweep = 0.55F * p + 0.45F * GenshinVfxHelper.easeOutExpo(p);
                    float rad = enh ? 8.2F : 6.8F;
                    float yaw2 = bodyYaw + 64.0F + sweep * 210.0F;
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, yaw2,
                            2.90D, rad, 3.35F, 250.0F, 22.0F, 7.0F);
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, yaw2 - 12.0F,
                            3.70D, rad * 0.94F, 2.15F, 225.0F, 30.0F, 9.0F);
                }
            }
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO) {
            boolean s1 = (t >= 26.5F && t <= 40.5F);
            boolean s2 = (t >= 54.5F && t <= 70.5F);
            if (s1 || s2) {
                VertexConsumer slashVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
                if (s1) {
                    float p = (t - 26.5F) / 14.0F;
                    float rad = enh ? 9.0F : 7.4F;
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, bodyYaw + 125.0F - GenshinVfxHelper.easeOutExpo(p) * 172.0F,
                            3.00D, rad, 2.65F, 175.0F, 6.0F, 3.0F);
                }
                if (s2) {
                    float p = (t - 54.5F) / 16.0F;
                    float rad = enh ? 10.2F : 8.5F;
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, bodyYaw + 2.0F - GenshinVfxHelper.easeOutExpo(p) * 28.0F,
                            3.40D, rad, 3.05F, 190.0F, 78.0F, 8.0F);
                    GenshinVfxHelper.drawDualLayerHydroSlash(poseStack, slashVc, p, bodyYaw - 14.0F + GenshinVfxHelper.easeOutExpo(p) * 26.0F,
                            4.20D, rad * 0.88F, 2.10F, 165.0F, 52.0F, -6.0F);
                }
            }
        }

        // =====================================================================
        // PASS 3: Textured Conical Shockwave & Splash Skirts (Pattern B — batched)
        // =====================================================================
        boolean needsSkirt =
                (st == HydroTulpaEntity.STATE_DORMANT)
                || (st == HydroTulpaEntity.STATE_INTRO && t >= 4.0F && t <= 36.0F)
                || (st == HydroTulpaEntity.STATE_DIVE_TELEPORT && ((t >= 0.0F && t <= 16.0F) || (t >= 22.0F && t <= 40.0F)))
                || (st == HydroTulpaEntity.STATE_FIST_STRIKE && t >= 26.0F && t <= 42.0F)
                || (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 36.0F && t <= 47.0F)
                || (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && ((t >= 39.0F && t <= 51.0F) || (t >= 61.0F && t <= 73.0F) || (t >= 86.0F && t <= 108.0F)))
                || (st == HydroTulpaEntity.STATE_SWORD_COMBO && t >= 55.0F && t <= 72.0F)
                || (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && ((t >= 24.0F && t <= 38.0F) || (t >= 86.0F && t <= 106.0F)))
                || (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t >= 4.0F && t <= 68.0F)
                || (st == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && t >= 0.0F && t <= 16.0F);

        if (needsSkirt) {
            VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            if (st == HydroTulpaEntity.STATE_DORMANT) {
                float wave = (clientSec * 0.65F) % 1.0F;
                float r = 0.9F + wave * 2.5F;
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.08D, 0.0D,
                        r * 0.72F, r, 0.16F, 2.0F, clientSec * 0.2F, 70, 215, 255, (int) ((1.0F - wave) * 165.0F), 20);
            } else if (st == HydroTulpaEntity.STATE_INTRO) {
                float prog = (t - 4.0F) / 32.0F;
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 5.4F, 2.4F, prog);
            } else if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT) {
                if (t <= 16.0F) {
                    float dp = Mth.clamp(t / 16.0F, 0.0F, 1.0F);
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 4.2F, 1.9F, dp);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                            3.8F * (1.0F - dp * 0.55F), 5.6F * (1.0F - dp * 0.45F), 0.25F,
                            4.0F, -clientSec * 2.2F, 85, 224, 255, (int) ((1.0F - dp) * 215.0F), 28);
                } else {
                    float ep = Mth.clamp((t - 22.0F) / 18.0F, 0.0F, 1.0F);
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 5.0F, 2.5F, ep);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                            2.2F + ep * 3.6F, 3.2F + ep * 4.4F, 0.30F,
                            4.0F, clientSec * 2.5F, 130, 238, 255, (int) ((1.0F - ep) * 225.0F), 28);
                }
            } else if (st == HydroTulpaEntity.STATE_FIST_STRIKE) {
                Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
                float fp = (t - 26.0F) / 16.0F;
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, rel.x, 0.0D, rel.z, 4.4F, 2.2F, fp);
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, rel.x, 0.12D, rel.z,
                        2.8F + fp * 3.0F, 3.8F + fp * 3.6F, 0.45F * (1.0F - fp),
                        3.0F, fp * 0.45F, 155, 240, 255, (int) ((1.0F - fp) * 200.0F), 28);
            } else if (st == HydroTulpaEntity.STATE_SPEAR_TOSS) {
                float p = Mth.clamp((t - 36.0F) / 11.0F, 0.0F, 1.0F);
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.10D, 0.0D,
                        1.0F + p * 2.6F, 1.5F + p * 3.8F, 0.50F * (1.0F - p), 3.0F, p * 0.3F,
                        165, 244, 255, (int) ((1.0F - p) * 215.0F), 30);
                // Elevated Hydro sonic launch ring anchored at the exact shoulder spear release point
                float enhScale = enh ? 1.35F : 1.0F;
                float spearPitch = entity.getSyncedSpearAimPitch();
                float spearYaw = entity.getSyncedSpearAimYaw();
                Vec3 spearRel = entity.computeSpearReleaseOrigin(enhScale, spearPitch, bodyYaw).subtract(entity.position());
                poseStack.pushPose();
                poseStack.translate(spearRel.x, spearRel.y, spearRel.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw + spearYaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F - spearPitch));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.0D, 0.0D,
                        (0.45F + p * 1.9F) * enhScale, (0.95F + p * 2.8F) * enhScale, 0.90F * (1.0F - p) * enhScale,
                        3.0F, p * 0.55F,
                        210, 250, 255, (int) ((1.0F - p) * 245.0F), 40);
                poseStack.popPose();
            } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL) {
                if (t >= 39.0F && t <= 51.0F) {
                    float p = (t - 39.0F) / 12.0F;
                    float rad = enh ? 7.6F : 6.2F;
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.10D, 0.0D,
                            rad * (0.45F + 0.38F * p), rad * (0.68F + 0.38F * p), 1.05F * (1.0F - p), 3.0F, p * 0.4F,
                            70, 215, 255, (int) ((1.0F - p) * 220.0F), 30);
                }
                if (t >= 61.0F && t <= 73.0F) {
                    float p = (t - 61.0F) / 12.0F;
                    float rad = enh ? 8.2F : 6.8F;
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.10D, 0.0D,
                            rad * (0.45F + 0.38F * p), rad * (0.68F + 0.38F * p), 1.25F * (1.0F - p), 3.0F, -p * 0.4F,
                            110, 232, 255, (int) ((1.0F - p) * 235.0F), 35);
                }
                if (t >= 86.0F && t <= 108.0F) {
                    Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
                    float p = (t - 86.0F) / 22.0F;
                    float slamR = enh ? 8.0F : 6.4F;
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, rel.x, 0.0D, rel.z, slamR, enh ? 4.2F : 3.4F, p);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, rel.x, 0.12D, rel.z,
                            slamR * (0.35F + 0.55F * p), slamR * (0.55F + 0.60F * p), (enh ? 2.4F : 1.9F) * (1.0F - p),
                            4.0F, p * 0.35F, 155, 240, 255, (int) ((1.0F - p) * 225.0F), 25);
                }
            } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO) {
                float p = (t - 55.0F) / 17.0F;
                Vec3 fwd = Vec3.directionFromRotation(0.0F, bodyYaw).scale(4.0D);
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, fwd.x, 0.0D, fwd.z, enh ? 5.2F : 4.2F, enh ? 2.2F : 1.8F, p);
            } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE) {
                if (t <= 38.0F) {
                    float p = Mth.clamp((t - 24.0F) / 14.0F, 0.0F, 1.0F);
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 4.4F, 3.0F, p);
                    // Vertical Hydro geyser eruption column
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.15D, 0.0D,
                            0.95F + p * 1.15F, 1.75F + p * 1.85F, (5.5F * (1.0F - p * 0.45F)),
                            2.5F, -clientSec * 2.4F, 125, 238, 255, (int) ((1.0F - p) * 225.0F), 28);
                } else {
                    float p = Mth.clamp((t - 86.0F) / 20.0F, 0.0F, 1.0F);
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 6.4F, 4.2F, p);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.15D, 0.0D,
                            1.25F + p * 1.55F, 2.25F + p * 2.40F, (7.5F * (1.0F - p * 0.35F)),
                            3.0F, clientSec * 2.8F, 195, 248, 255, (int) ((1.0F - p) * 245.0F), 28);
                }
            } else if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA) {
                if (t < 50.0F) {
                    float sp = Mth.clamp((t - 4.0F) / 46.0F, 0.0F, 1.0F);
                    float pulseR = 1.6F + 0.35F * Mth.sin(clientSec * 11.0F);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 3.85D, 0.0D,
                            pulseR * 0.72F, pulseR * 1.25F, 0.90F,
                            3.0F, -clientSec * 3.2F, 95, 232, 255, (int) ((105.0F + 115.0F * sp)), 24);
                } else {
                    float ep = Mth.clamp((t - 50.0F) / 18.0F, 0.0F, 1.0F);
                    GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 6.0F, 2.6F, ep);
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.25D, 0.0D,
                            2.5F + ep * 6.5F, 3.5F + ep * 7.8F, 1.85F * (1.0F - ep),
                            4.0F, ep * 0.6F, 195, 250, 255, (int) ((1.0F - ep) * 240.0F), 28);
                }
            } else if (st == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED) {
                GenshinVfxHelper.drawHydroImpactBurst(poseStack, skirtVc, 0.0D, 0.0D, 0.0D, 4.6F, 2.1F, t / 16.0F);
            }
        }

        // =====================================================================
        // PASS 4: Textured Flowing Siphon Beam (beam_flow.png)
        // =====================================================================
        if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t >= 1.0F && t <= 50.0F) {
            int targetId = entity.getAbsorbTargetEntityId();
            Entity half = (targetId >= 0) ? entity.level().getEntity(targetId) : null;
            if (half != null && half.isAlive()) {
                Vec3 halfPos = new Vec3(
                        Mth.lerp(partialTicks, half.xo, half.getX()),
                        Mth.lerp(partialTicks, half.yo, half.getY()) + 0.9D,
                        Mth.lerp(partialTicks, half.zo, half.getZ())
                );
                Vec3 relTarget = halfPos.subtract(entityPos);
                VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
                float w = 0.34F + 0.07F * Mth.sin(clientSec * 18.0F);
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, new Vec3(0.0D, 4.4D, 0.0D), relTarget, w, -clientSec * 2.2F, 70, 215, 255, 225);
                GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, new Vec3(0.0D, 4.4D, 0.0D), relTarget, w * 0.45F, -clientSec * 3.4F, 225, 252, 255, 250);
            }
        }

        // =====================================================================
        // PASS 5: Impact Hit-Frame Star Flares (Pattern D — flare_star.png)
        // =====================================================================
        if ((st == HydroTulpaEntity.STATE_FIST_STRIKE && t >= 26.0F && t <= 33.0F)
                || (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && t >= 86.0F && t <= 94.0F)) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            float fp = (st == HydroTulpaEntity.STATE_FIST_STRIKE) ? (t - 26.0F) / 7.0F : (t - 86.0F) / 8.0F;
            float sz = (st == HydroTulpaEntity.STATE_FIST_STRIKE) ? 2.4F : (enh ? 3.8F : 3.0F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(
                    poseStack, flareVc, rel.x, 0.85D, rel.z,
                    sz * (1.0F - fp * 0.4F), fp * 85.0F,
                    225, 252, 255, (int) ((1.0F - fp) * 255.0F)
            );
        } else if (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 36.0F && t <= 42.0F) {
            float fp = (t - 36.0F) / 6.0F;
            float enhScale = enh ? 1.35F : 1.0F;
            Vec3 spearRel = entity.computeSpearReleaseOrigin(enhScale, entity.getSyncedSpearAimPitch(), bodyYaw).subtract(entity.position());
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(
                    poseStack, flareVc, spearRel.x, spearRel.y, spearRel.z,
                    (2.3F * enhScale) * (1.0F - fp * 0.45F), fp * 95.0F,
                    225, 252, 255, (int) ((1.0F - fp) * 255.0F)
            );
        }
    }

    private static void triggerCameraShake(HydroTulpaEntity entity, AnimSM sm) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == sm.lastShakeState && t == sm.lastShakeTick) return;
        Vec3 pos = entity.position();
        Vec3 tele = entity.getSyncedTelegraphPos();
        float yawRad = entity.getSyncedBodyYaw() * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
        if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT && t == 25) {
            BossCameraShake.triggerAt(pos, 0.42F, 26.0D);
            BossWorldVfxManager.spawnHydroSplash(pos, 0.95F);
        } else if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t == 26) {
            BossCameraShake.triggerHitstop(tele, 2, 0.56F, 28.0D);
            BossWorldVfxManager.spawnHydroSplash(tele, 0.98F);
        } else if (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t == 36) {
            BossCameraShake.triggerTremor(pos, 0.42F, 8, 30.0D);
            double enhScale = entity.isEnhanced() ? 1.35D : 1.0D;
            Vec3 muzzle = entity.computeSpearReleaseOrigin(enhScale, entity.getSyncedSpearAimPitch(), entity.getSyncedBodyYaw());
            BossWorldVfxManager.spawnFlash(muzzle, 0xE8FCFF, 4.4F, 8.2F, 6);
            BossWorldVfxManager.spawnWaveRing(muzzle.add(0.0D, -0.5D, 0.0D), 0x4CD4FF, 6, 1.0F, 0.28F, 1.6F, 3.2F, 14);
            BossWorldVfxManager.spawnElementMotes(muzzle, com.velorise.teyvatbosses.entity.BossClientBridge.ELEM_HYDRO, 16, 1.1F, 0.30F);
            BossWorldVfxManager.spawnThinRing(BossWorldVfxManager.snapToGround(pos).add(0.0D, 0.14D, 0.0D), 0x38C6FF, 1.8F, 9.2F, 16);
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && (t == 39 || t == 61 || t == 86)) {
            if (t == 86) {
                BossCameraShake.triggerHitstop(tele, 3, 0.80F, 36.0D);
                BossWorldVfxManager.spawnHydroSplash(tele, 1.30F);
                BossWorldVfxManager.spawnTerrainDebris(BossWorldVfxManager.snapToGround(tele), 8, 2.8F, 0.38F);
            } else if (t == 61) {
                BossCameraShake.triggerAt(pos, 0.48F, 30.0D);
                BossWorldVfxManager.spawnSlashVfx(pos, 2.90D, entity.yBodyRot, 125.0F, 22.0F, 0x38C6FF, 0xE0FAFF, 7.0F);
            } else {
                BossCameraShake.triggerAt(pos, 0.38F, 28.0D);
                BossWorldVfxManager.spawnSlashVfx(pos, 2.75D, entity.yBodyRot, 125.0F, -20.0F, 0x38C6FF, 0xE0FAFF, 6.4F);
            }
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && (t == 89 || t == 92 || t == 95 || t == 98 || t == 101)) {
            int step = (t - 89) / 3;
            Vec3 wavePos = BossWorldVfxManager.snapToGround(pos.add(fwd.scale(7.2D + step * 2.9D)));
            float sc = (entity.isEnhanced() ? 1.05F : 0.90F) + step * 0.08F;
            BossWorldVfxManager.spawnHydroSplash(wavePos, sc);
            BossWorldVfxManager.spawnTerrainDebris(wavePos, 4, 2.2F, 0.30F);
            BossCameraShake.triggerTremor(wavePos, 0.42F + step * 0.04F, 7, 34.0D);
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO && (t == 30 || t == 57)) {
            if (t == 57) {
                BossCameraShake.triggerHitstop(tele, 2, 0.65F, 30.0D);
                BossWorldVfxManager.spawnSlashVfx(pos, 3.40D, entity.yBodyRot, 0.0F, 78.0F, 0x42D2FF, 0xE4FBFF, 8.2F);
                BossWorldVfxManager.spawnHydroSplash(pos.add(fwd.scale(4.6D)), 1.05F);
            } else {
                BossCameraShake.triggerAt(pos, 0.40F, 26.0D);
                BossWorldVfxManager.spawnSlashVfx(pos, 3.00D, entity.yBodyRot, -115.0F, 6.0F, 0x42D2FF, 0xE4FBFF, 7.4F);
            }
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO && (t == 60 || t == 63 || t == 66 || t == 69 || t == 72)) {
            int step = (t - 60) / 3;
            Vec3 wavePos = BossWorldVfxManager.snapToGround(pos.add(fwd.scale(6.2D + step * 2.6D)));
            float sc = 0.78F + step * 0.07F;
            BossWorldVfxManager.spawnHydroSplash(wavePos, sc);
            BossCameraShake.triggerTremor(wavePos, 0.34F + step * 0.04F, 6, 30.0D);
        } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && t == 86) {
            BossCameraShake.triggerHitstop(pos, 4, 0.84F, 38.0D);
            BossWorldVfxManager.spawnHydroSkyLanceImpact(pos, 1.35F);
            BossAtmosphereManager.pulse(pos, 0x24A8F0, 0.38F, 74, 46.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t == 50) {
            BossCameraShake.triggerAt(pos, 0.58F, 32.0D);
            BossWorldVfxManager.spawnRoarWave(pos, 0x38C6FF, 0xE0FAFF, 1.18F);
            BossAtmosphereManager.pulse(pos, 0x1E8CE8, 0.36F, 72, 46.0D);
            BossCameraShake.triggerTremor(pos, 0.55F, 14, 34.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && t == 1) {
            BossCameraShake.triggerHitstop(pos, 3, 0.64F, 30.0D);
            BossWorldVfxManager.spawnHydroSplash(pos, 1.00F);
        } else if (st == HydroTulpaEntity.STATE_DEFEATED && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.80F, 34.0D);
        } else {
            return;
        }
        sm.lastShakeState = st;
        sm.lastShakeTick = t;
    }
}
