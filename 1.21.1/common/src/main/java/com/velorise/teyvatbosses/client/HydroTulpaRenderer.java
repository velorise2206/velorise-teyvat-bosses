package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.HydroTulpaModel;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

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
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.hydro_tulpa_theme");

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
        float submergeProgress = 1.0F;
        boolean hasLastPose = false;
        boolean wasHitstop = false;
        float frozenEvalSec = 0.0F;
        int lastShakeState = -1;
        int lastShakeTick = -1;
        final Map<String, BonePose> fromPose = new HashMap<>(32);
        final Map<String, BonePose> lastPose = new HashMap<>(32);
    }

    private final Map<HydroTulpaEntity, AnimSM> animStates = new WeakHashMap<>();
    private final HydroTulpaModel<HydroTulpaEntity> bodyModel;
    private final HydroTulpaModel<HydroTulpaEntity> emissiveModel;

    public HydroTulpaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION));
        this.emissiveModel = new HydroTulpaModel<>(ctx.bakeLayer(HydroTulpaModel.LAYER_LOCATION_EMISSIVE));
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

        // Detect clip or animEpoch transition -> snapshot all 21 bones into fromPose for shortest-arc crossfade
        if (sm.lastClip != null && (!sm.lastClip.equals(targetClip) || sm.lastEpoch != animEpoch)) {
            if (sm.hasLastPose) {
                for (Map.Entry<String, BonePose> e : sm.lastPose.entrySet()) {
                    sm.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
            }
            sm.blendStartTick = liveTick;
            sm.blendDurTicks = blendDurationFor(animState);
            sm.clipStartTick = liveTick;
            sm.lastClip = targetClip;
            sm.lastEpoch = animEpoch;
            sm.lastAnimState = animState;
            sm.wasHitstop = false;
        }

        boolean isLoopClip = (animState == HydroTulpaEntity.STATE_IDLE || animState == HydroTulpaEntity.STATE_DORMANT);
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

        // Shortest-arc 3-axis Pose-Snapshot crossfade from fromPose -> current pose
        float rawAlpha = (sm.blendDurTicks > 0.01F)
                ? Mth.clamp((liveTick - sm.blendStartTick) / sm.blendDurTicks, 0.0F, 1.0F)
                : 1.0F;
        if (rawAlpha < 0.999F && !sm.fromPose.isEmpty()) {
            float alpha = rawAlpha * rawAlpha * (3.0F - 2.0F * rawAlpha);
            for (String bname : HydroTulpaModel.ALL_BONES) {
                ModelPart part = bodyModel.getBone(bname);
                BonePose from = sm.fromPose.get(bname);
                if (part == null || from == null) continue;
                part.x = Mth.lerp(alpha, from.x, part.x);
                part.y = Mth.lerp(alpha, from.y, part.y);
                part.z = Mth.lerp(alpha, from.z, part.z);
                part.xRot = lerpAngleRad(from.xRot, part.xRot, alpha);
                part.yRot = lerpAngleRad(from.yRot, part.yRot, alpha);
                part.zRot = lerpAngleRad(from.zRot, part.zRot, alpha);
                part.xScale = Mth.lerp(alpha, from.xScale, part.xScale);
                part.yScale = Mth.lerp(alpha, from.yScale, part.yScale);
                part.zScale = Mth.lerp(alpha, from.zScale, part.zScale);
            }
        }

        // Capture pure clip-blended pose into lastPose BEFORE procedural overlays so snapshots stay drift-free
        for (String bname : HydroTulpaModel.ALL_BONES) {
            ModelPart part = bodyModel.getBone(bname);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bname, k -> new BonePose()).capture(part);
            }
        }
        sm.hasLastPose = true;

        // Procedural secondary motion layer (vortex spin, player look-at pitch/yaw, hurt recoil, Enhanced vibration)
        applyProceduralSecondaryMotion(entity, animState, stateTicks, bodyYaw, dt, clientSec, liveTick, sm);

        emissiveModel.copyPoseFrom(bodyModel);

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

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        int bodyLight = LightTexture.pack(
                Math.max(11, LightTexture.block(packedLight)),
                Math.max(11, LightTexture.sky(packedLight))
        );
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, bodyLight, overlay, 0xFFFFFFFF);

        float pulse = entity.isEnhanced()
                ? 0.88F + 0.12F * Mth.sin(clientSec * 8.0F)
                : 0.78F + 0.14F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 170, 255);
        int rgb = entity.isEnhanced() ? 0xCCF9FF : 0x7CEBFF;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (alpha << 24) | rgb);
        poseStack.popPose();

        // 3D Eye Glint Star telegraph before major strikes (Ruin Guard style)
        float glint = computeEyeGlintIntensity(animState, stateTicks);
        if (glint > 0.02F && !hiddenInDive) {
            drawEyeGlintStar(poseStack, buffer.getBuffer(RenderType.lightning()), bodyYaw, renderScale, glint, clientSec);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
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

        // 2. Live head look-at tracking toward the nearest player (pitch + subtle yaw) during idle/aiming
        ModelPart head = bodyModel.getBone("head");
        ModelPart torso = bodyModel.getBone("torso");
        ModelPart crest = bodyModel.getBone("crest");
        if (head != null && animState != HydroTulpaEntity.STATE_DEFEATED
                && animState != HydroTulpaEntity.STATE_DIVE_TELEPORT
                && animState != HydroTulpaEntity.STATE_ABSORB_INTERRUPTED) {
            Player localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null && localPlayer.distanceToSqr(entity) < 36.0D * 36.0D) {
                double dx = localPlayer.getX() - entity.getX();
                double dy = localPlayer.getEyeY() - (entity.getY() + 2.6D);
                double dz = localPlayer.getZ() - entity.getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float relYaw = Mth.clamp(Mth.wrapDegrees(desiredYaw - bodyYaw), -28.0F, 28.0F);
                float relPitch = Mth.clamp((float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG), -22.0F, 20.0F);
                float trackWeight = (animState == HydroTulpaEntity.STATE_IDLE || animState == HydroTulpaEntity.STATE_SPEAR_TOSS) ? 0.85F : 0.40F;
                head.yRot += relYaw * Mth.DEG_TO_RAD * trackWeight;
                head.xRot += relPitch * Mth.DEG_TO_RAD * trackWeight;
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
    }

    private static float computeImpactShudder(int animState, float evalSec, boolean inHitstop) {
        if (inHitstop) return 0.065F;
        if (animState == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && evalSec < 0.45F) {
            return 0.085F * (1.0F - evalSec / 0.45F);
        }
        if (animState == HydroTulpaEntity.STATE_FIST_STRIKE && evalSec >= 1.25F && evalSec <= 1.50F) {
            return 0.055F;
        }
        if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && evalSec >= 1.80F && evalSec <= 2.00F) {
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
        if (animState == HydroTulpaEntity.STATE_SPEAR_TOSS && t >= 22.0F && t <= 36.0F) {
            return Mth.sin(((t - 22.0F) / 14.0F) * (float) Math.PI);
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

    private static void drawEyeGlintStar(PoseStack poseStack, VertexConsumer vc, float bodyYaw,
                                         float scale, float intensity, float clientSec) {
        poseStack.pushPose();
        Vec3 forward = Vec3.directionFromRotation(0.0F, bodyYaw).scale(1.05D * scale);
        poseStack.translate(forward.x, 2.55D * scale, forward.z);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(clientSec * 45.0F));
        Matrix4f mat = poseStack.last().pose();

        float len = (0.55F + 0.45F * intensity) * scale;
        float thick = 0.09F * scale;
        int alpha = Mth.clamp((int) (intensity * 245.0F), 0, 255);

        // Horizontal + Vertical + Diagonal 4-point Hydro glint star
        emitStarRay(mat, vc, len, thick, 235, 252, 255, alpha);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        emitStarRay(poseStack.last().pose(), vc, len * 0.85F, thick, 180, 245, 255, alpha);
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        emitStarRay(poseStack.last().pose(), vc, len * 0.48F, thick * 0.7F, 120, 232, 255, (int) (alpha * 0.75F));
        poseStack.popPose();
    }

    private static void emitStarRay(Matrix4f mat, VertexConsumer vc, float halfLen, float halfThick,
                                    int r, int g, int b, int alpha) {
        vc.addVertex(mat, -halfLen, 0.0F, 0.0F).setColor(r, g, b, 0);
        vc.addVertex(mat, 0.0F, -halfThick, 0.0F).setColor(r, g, b, alpha);
        vc.addVertex(mat, halfLen, 0.0F, 0.0F).setColor(r, g, b, 0);
        vc.addVertex(mat, 0.0F, halfThick, 0.0F).setColor(r, g, b, alpha);
    }

    private void renderCombatVfx(HydroTulpaEntity entity, int st, float t, float bodyYaw, float clientSec,
                                 float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        boolean enh = entity.isEnhanced();
        Vec3 entityPos = new Vec3(
                Mth.lerp(partialTicks, entity.xo, entity.getX()),
                Mth.lerp(partialTicks, entity.yo, entity.getY()),
                Mth.lerp(partialTicks, entity.zo, entity.getZ())
        );

        // 1. Dormant water ripples
        if (st == HydroTulpaEntity.STATE_DORMANT) {
            float wave = (clientSec * 0.65F) % 1.0F;
            drawShockwaveRing(poseStack, vc, 0.0D, 0.08D, 0.0D, 0.8F + wave * 2.4F, 0.22F, 95, 225, 255, (int) ((1.0F - wave) * 160));
            return;
        }

        // 2. Intro emergence shockwaves
        if (st == HydroTulpaEntity.STATE_INTRO && t >= 4.0F && t <= 36.0F) {
            float prog = (t - 4.0F) / 32.0F;
            drawDualShockwave(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + prog * 5.8F, 0.45F, 120, 235, 255, (int) ((1.0F - prog) * 210));
        }

        // 3. Dive & Teleport splash rings (submerge & emerge)
        if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT) {
            if (t >= 2.0F && t <= 16.0F) {
                float p = (t - 2.0F) / 14.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.0F + p * 4.2F, 0.38F, 110, 230, 255, (int) ((1.0F - p) * 200));
            } else if (t >= 24.0F && t <= 39.0F) {
                float p = (t - 24.0F) / 15.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + p * 5.2F, 0.48F, 145, 245, 255, (int) ((1.0F - p) * 220));
            }
        }

        // 4. Fist Strike ground telegraph + dual impact shockwave
        if (st == HydroTulpaEntity.STATE_FIST_STRIKE) {
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            if (t >= 4.0F && t <= 27.0F) {
                float prog = Mth.clamp((t - 4.0F) / 22.0F, 0.0F, 1.0F);
                drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, 4.4F, prog);
            }
            if (t >= 26.0F && t <= 38.0F) {
                float p = (t - 26.0F) / 12.0F;
                drawDualShockwave(poseStack, vc, rel.x, 0.12D, rel.z, 1.0F + p * 4.8F, 0.55F, 160, 245, 255, (int) ((1.0F - p) * 230));
            }
        }

        // 5. Spear Toss ground target telegraph + release burst ring
        if (st == HydroTulpaEntity.STATE_SPEAR_TOSS) {
            if (t >= 12.0F && t <= 39.0F) {
                Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
                float prog = Mth.clamp((t - 12.0F) / 26.0F, 0.0F, 1.0F);
                drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, enh ? 4.8F : 3.4F, prog);
            }
            if (t >= 37.0F && t <= 47.0F) {
                float p = (t - 37.0F) / 10.0F;
                drawShockwaveRing(poseStack, vc, 0.0D, 0.12D, 0.0D, 1.2F + p * 3.4F, 0.35F, 165, 246, 255, (int) ((1.0F - p) * 200));
            }
        }

        // 6. Hammer Whirl tilted 3D diagonal hydro arcs (2 sweeps) + Slam telegraph + dual impact shockwave
        if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL) {
            if (t >= 33.0F && t <= 46.0F) {
                float p = (t - 33.0F) / 13.0F;
                float r = enh ? 5.6F : 4.6F;
                int a = (int) (Math.sin(p * Math.PI) * 225);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 40.0F + p * 290.0F, r * 1.5F, 2.30F, 210.0F, 24.0F, 110, 232, 255, a);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 20.0F + p * 290.0F, r * 1.26F, 2.90F, 170.0F, 28.0F, 195, 250, 255, (int) (a * 0.72F));
            }
            if (t >= 39.0F && t <= 50.0F) {
                float p = (t - 39.0F) / 11.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.11D, 0.0D, 1.6F + p * (enh ? 5.0F : 4.0F), 0.45F, 120, 235, 255, (int) ((1.0F - p) * 185));
            }
            if (t >= 55.0F && t <= 68.0F) {
                float p = (t - 55.0F) / 13.0F;
                float r = enh ? 6.1F : 5.1F;
                int a = (int) (Math.sin(p * Math.PI) * 240);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 50.0F + p * 310.0F, r * 1.5F, 2.50F, 225.0F, 30.0F, 130, 238, 255, a);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 30.0F + p * 310.0F, r * 1.26F, 3.20F, 185.0F, 34.0F, 215, 252, 255, (int) (a * 0.78F));
            }
            if (t >= 61.0F && t <= 72.0F) {
                float p = (t - 61.0F) / 11.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.12D, 0.0D, 1.8F + p * (enh ? 5.6F : 4.5F), 0.52F, 145, 242, 255, (int) ((1.0F - p) * 210));
            }
            Vec3 rel = entity.getSyncedTelegraphPos().subtract(entityPos);
            float slamR = enh ? 6.6F : 5.2F;
            if (t >= 68.0F && t <= 87.0F) {
                float prog = Mth.clamp((t - 68.0F) / 18.0F, 0.0F, 1.0F);
                drawTelegraphCircle(poseStack, vc, rel.x, 0.09D, rel.z, slamR, prog);
            }
            if (t >= 86.0F && t <= 102.0F) {
                float p = (t - 86.0F) / 16.0F;
                drawDualShockwave(poseStack, vc, rel.x, 0.14D, rel.z, 1.2F + p * (slamR + 1.2F), 0.76F, 195, 250, 255, (int) ((1.0F - p) * 245));
            }
        }

        // 7. Sword Combo glowing dual-layer tilted diagonal Hydro crescent slash waves
        if (st == HydroTulpaEntity.STATE_SWORD_COMBO) {
            if (t >= 26.0F && t <= 37.0F) {
                float p = (t - 26.0F) / 11.0F;
                float r = (enh ? 5.2F : 4.3F) + p * 1.5F;
                int a = (int) ((1.0F - p) * 238);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 75.0F + p * 145.0F, r * 1.5F, 2.90F, 155.0F, -22.0F, 130, 240, 255, a);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 66.0F + p * 145.0F, r * 1.26F, 3.30F, 135.0F, -22.0F, 225, 252, 255, (int) (a * 0.75F));
            }
            if (t >= 54.0F && t <= 68.0F) {
                float p = (t - 54.0F) / 14.0F;
                float r = (enh ? 6.2F : 5.0F) + p * 2.2F;
                int a = (int) ((1.0F - p) * 248);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 90.0F + p * 170.0F, r * 1.5F, 3.50F, 185.0F, 34.0F, 175, 248, 255, a);
                drawTiltedSlashArc(poseStack, vc, bodyYaw - 80.0F + p * 170.0F, r * 1.23F, 4.00F, 160.0F, 34.0F, 235, 254, 255, (int) (a * 0.78F));
                drawDualShockwave(poseStack, vc, 0.0D, 0.12D, 0.0D, 1.5F + p * r, 0.58F, 120, 232, 255, (int) ((1.0F - p) * 200));
            }
        }

        // 8. Triple Lancestrike summon & detonation dual shockwaves
        if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE) {
            if (t >= 24.0F && t <= 36.0F) {
                float p = (t - 24.0F) / 12.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.10D, 0.0D, 1.2F + p * 4.5F, 0.42F, 100, 228, 255, (int) ((1.0F - p) * 200));
            }
            if (t >= 86.0F && t <= 102.0F) {
                float p = (t - 86.0F) / 16.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.14D, 0.0D, 1.4F + p * 6.8F, 0.78F, 190, 250, 255, (int) ((1.0F - p) * 245));
            }
        }

        // 9. Absorb Half-Tulpa 3D Hydro siphon beam + Enhanced surge ring
        if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA) {
            if (t >= 1.0F && t <= 50.0F) {
                int targetId = entity.getAbsorbTargetEntityId();
                Entity half = (targetId >= 0) ? entity.level().getEntity(targetId) : null;
                if (half != null && half.isAlive()) {
                    Vec3 halfPos = new Vec3(
                            Mth.lerp(partialTicks, half.xo, half.getX()),
                            Mth.lerp(partialTicks, half.yo, half.getY()) + 0.9D,
                            Mth.lerp(partialTicks, half.zo, half.getZ())
                    );
                    Vec3 relTarget = halfPos.subtract(entityPos);
                    drawSiphonBeam(poseStack, vc, new Vec3(0.0D, 4.4D, 0.0D), relTarget, clientSec);
                }
            } else if (t >= 50.0F && t <= 68.0F) {
                float p = (t - 50.0F) / 18.0F;
                drawDualShockwave(poseStack, vc, 0.0D, 0.14D, 0.0D, 1.2F + p * 6.2F, 0.65F, 200, 250, 255, (int) ((1.0F - p) * 235));
            }
        }

        // 10. Absorb Interrupted shatter burst ring
        if (st == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && t >= 0.0F && t <= 16.0F) {
            float p = t / 16.0F;
            drawDualShockwave(poseStack, vc, 0.0D, 0.14D, 0.0D, 0.9F + p * 4.6F, 0.50F, 210, 250, 255, (int) ((1.0F - p) * 230));
        }
    }

    private static void drawDualShockwave(PoseStack poseStack, VertexConsumer vc, double x, double y, double z,
                                          float radius, float thickness, int r, int g, int b, int alpha) {
        drawShockwaveRing(poseStack, vc, x, y, z, radius, thickness, r, g, b, alpha);
        drawShockwaveRing(poseStack, vc, x, y + 0.05D, z, radius * 0.78F, thickness * 0.55F, 235, 253, 255, (int) (alpha * 0.72F));
    }

    private static void drawTelegraphCircle(PoseStack poseStack, VertexConsumer vc, double x, double y, double z, float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 36;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.1F, radius - 0.24F);
        int rimAlpha = (int) (175 + 75 * progress);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.01F, s0 * rIn).setColor(165, 244, 255, rimAlpha);
            vc.addVertex(mat, c1 * rIn, 0.01F, s1 * rIn).setColor(165, 244, 255, rimAlpha);
            vc.addVertex(mat, c1 * radius, 0.01F, s1 * radius).setColor(230, 252, 255, rimAlpha);
            vc.addVertex(mat, c0 * radius, 0.01F, s0 * radius).setColor(230, 252, 255, rimAlpha);
            vc.addVertex(mat, c0 * 0.08F, 0.015F, s0 * 0.08F).setColor(45, 185, 255, 55);
            vc.addVertex(mat, c1 * 0.08F, 0.015F, s1 * 0.08F).setColor(45, 185, 255, 55);
            vc.addVertex(mat, c1 * fillR, 0.015F, s1 * fillR).setColor(115, 236, 255, 110);
            vc.addVertex(mat, c0 * fillR, 0.015F, s0 * fillR).setColor(115, 236, 255, 110);
        }
        poseStack.popPose();
    }

    private static void drawShockwaveRing(PoseStack poseStack, VertexConsumer vc, double x, double y, double z,
                                          float radius, float thickness, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float rIn = Math.max(0.08F, radius - thickness);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.02F, s0 * rIn).setColor(r, g, b, alpha / 3);
            vc.addVertex(mat, c1 * rIn, 0.02F, s1 * rIn).setColor(r, g, b, alpha / 3);
            vc.addVertex(mat, c1 * radius, 0.08F, s1 * radius).setColor(r, g, b, alpha);
            vc.addVertex(mat, c0 * radius, 0.08F, s0 * radius).setColor(r, g, b, alpha);
        }
        poseStack.popPose();
    }

    private static void drawHorizontalSlashArc(PoseStack poseStack, VertexConsumer vc, float centerYawDeg,
                                               float radius, float heightY, float arcDeg, int r, int g, int b, int alpha) {
        drawTiltedSlashArc(poseStack, vc, centerYawDeg, radius, heightY, arcDeg, 0.0F, r, g, b, alpha);
    }

    private static void drawTiltedSlashArc(PoseStack poseStack, VertexConsumer vc, float centerYawDeg,
                                           float radius, float heightY, float arcDeg, float tiltDeg,
                                           int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, heightY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - centerYawDeg));
        if (Math.abs(tiltDeg) > 0.1F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(tiltDeg));
        }
        Matrix4f mat = poseStack.last().pose();
        int segs = 22;
        float halfRad = (arcDeg * 0.5F) * Mth.DEG_TO_RAD;
        float rIn = Math.max(0.5F, radius - 1.35F);
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = -halfRad + f0 * (halfRad * 2.0F);
            float a1 = -halfRad + f1 * (halfRad * 2.0F);
            float s0 = Mth.sin(a0), c0 = -Mth.cos(a0);
            float s1 = Mth.sin(a1), c1 = -Mth.cos(a1);
            int aOuter0 = (int) (alpha * Mth.sin(f0 * (float) Math.PI));
            int aOuter1 = (int) (alpha * Mth.sin(f1 * (float) Math.PI));
            vc.addVertex(mat, s0 * rIn, -0.18F, c0 * rIn).setColor(r, g, b, aOuter0 / 4);
            vc.addVertex(mat, s1 * rIn, -0.18F, c1 * rIn).setColor(r, g, b, aOuter1 / 4);
            vc.addVertex(mat, s1 * radius, 0.28F, c1 * radius).setColor(235, 252, 255, aOuter1);
            vc.addVertex(mat, s0 * radius, 0.28F, c0 * radius).setColor(235, 252, 255, aOuter0);
        }
        poseStack.popPose();
    }

    private static void drawSiphonBeam(PoseStack poseStack, VertexConsumer vc, Vec3 start, Vec3 end, float timeSec) {
        Vec3 diff = end.subtract(start);
        double len = diff.length();
        if (len < 0.2D) return;
        Vec3 dir = diff.scale(1.0D / len);
        Vec3 up = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = dir.cross(up).normalize();
        Vec3 ortho = right.cross(dir).normalize();
        float w = 0.22F + 0.06F * Mth.sin(timeSec * 18.0F);
        Matrix4f mat = poseStack.last().pose();
        emitBeamQuad(mat, vc, start, end, right.scale(w), 115, 238, 255, 210);
        emitBeamQuad(mat, vc, start, end, ortho.scale(w), 185, 248, 255, 210);
    }

    private static void emitBeamQuad(Matrix4f mat, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 halfWidth, int r, int g, int bl, int alpha) {
        vc.addVertex(mat, (float) (a.x - halfWidth.x), (float) (a.y - halfWidth.y), (float) (a.z - halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (a.x + halfWidth.x), (float) (a.y + halfWidth.y), (float) (a.z + halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (b.x + halfWidth.x), (float) (b.y + halfWidth.y), (float) (b.z + halfWidth.z)).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) (b.x - halfWidth.x), (float) (b.y - halfWidth.y), (float) (b.z - halfWidth.z)).setColor(r, g, bl, alpha);
    }

    private static void triggerCameraShake(HydroTulpaEntity entity, AnimSM sm) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == sm.lastShakeState && t == sm.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == HydroTulpaEntity.STATE_DIVE_TELEPORT && t == 25) {
            BossCameraShake.triggerAt(pos, 0.36F, 22.0D);
        } else if (st == HydroTulpaEntity.STATE_FIST_STRIKE && t == 26) {
            BossCameraShake.triggerHitstop(pos, 2, 0.54F, 26.0D);
        } else if (st == HydroTulpaEntity.STATE_SPEAR_TOSS && t == 38) {
            BossCameraShake.triggerAt(pos, 0.34F, 24.0D);
        } else if (st == HydroTulpaEntity.STATE_HAMMER_WHIRL && (t == 39 || t == 61 || t == 86)) {
            if (t == 86) {
                BossCameraShake.triggerHitstop(pos, 3, 0.78F, 32.0D);
            } else if (t == 61) {
                BossCameraShake.triggerAt(pos, 0.46F, 28.0D);
            } else {
                BossCameraShake.triggerAt(pos, 0.36F, 26.0D);
            }
        } else if (st == HydroTulpaEntity.STATE_SWORD_COMBO && (t == 30 || t == 57)) {
            if (t == 57) {
                BossCameraShake.triggerHitstop(pos, 2, 0.62F, 28.0D);
            } else {
                BossCameraShake.triggerAt(pos, 0.38F, 24.0D);
            }
        } else if (st == HydroTulpaEntity.STATE_TRIPLE_LANCESTRIKE && t == 86) {
            BossCameraShake.triggerHitstop(pos, 4, 0.80F, 34.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_HALF_TULPA && t == 50) {
            BossCameraShake.triggerAt(pos, 0.55F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_ABSORB_INTERRUPTED && t == 1) {
            BossCameraShake.triggerHitstop(pos, 3, 0.62F, 28.0D);
        } else if (st == HydroTulpaEntity.STATE_DEFEATED && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.80F, 34.0D);
        } else {
            return;
        }
        sm.lastShakeState = st;
        sm.lastShakeTick = t;
    }
}
