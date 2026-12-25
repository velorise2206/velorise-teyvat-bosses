package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Ruin-Guard-grade Renderer for Boss #7 {@link JadeplumeTerrorshroomEntity}:
 * <ul>
 *   <li>27-bone Pose-Snapshot Shortest-Arc Crossfade state machine ({@link AnimSM} + {@link BonePose})
 *       with {@code animEpoch} tracking and per-skill adaptive blend durations.</li>
 *   <li>True Hitstop freeze-frame ({@code frozenEvalSec}) + high-frequency impact body shudder
 *       ({@link #computeImpactShudder}) on heavy slams, spore detonations, and scorched/exhausted states.</li>
 *   <li>Procedural secondary motion layer: live neck/head look-at tracking toward the player,
 *       tail-fan breathing/flare inertia, hurt recoil, and Activated/Scorched energy vibration.</li>
 *   <li>Dendro/Activated/Scorched ground danger telegraphs + 3D dual-layer shockwaves and slash arcs.</li>
 * </ul>
 */
public class JadeplumeTerrorshroomRenderer extends EntityRenderer<JadeplumeTerrorshroomEntity> {
    public static final float BOSS_SCALE = 1.5F;
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/jadeplume_terrorshroom_emissive.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.jadeplume_terrorshroom_theme");
    private static final ResourceLocation DENDRO_ORB_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_spore_orb.png");
    private static final ResourceLocation DENDRO_LEAF_TEX =
            TeyvatBossesConstants.id("textures/vfx/dendro_leaf_petal.png");
    private static final ResourceLocation SIGIL_DENDRO_INNER_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_dendro_inner.png");
    private static final ResourceLocation SIGIL_DENDRO_OUTER_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_dendro_outer.png");
    private static final ResourceLocation SIGIL_ENERGY_SKIRT_TEX =
            TeyvatBossesConstants.id("textures/vfx/sigil_energy_skirt.png");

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
        float smoothHorizSpeed = 0.0F;
        float walkCycleSec = 0.0F;
        boolean hasLastPose = false;
        boolean wasHitstop = false;
        float frozenEvalSec = 0.0F;
        int lastShakeState = -1;
        int lastShakeTick = -1;
        final Map<String, BonePose> fromPose = new HashMap<>(64);
        final Map<String, BonePose> lastPose = new HashMap<>(64);
        final JadeplumeTailPhysics.State tailPhysics = new JadeplumeTailPhysics.State();
    }

    private final Map<JadeplumeTerrorshroomEntity, AnimSM> animStates = new WeakHashMap<>();
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> bodyModel;
    private final JadeplumeTerrorshroomModel<JadeplumeTerrorshroomEntity> emissiveModel;

    public JadeplumeTerrorshroomRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.emissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.9F * BOSS_SCALE;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeTerrorshroomEntity entity) {
        return TEXTURE;
    }

    private static float blendDurationFor(int animState, boolean idleMoving) {
        if (idleMoving) return 3.0F;
        return switch (animState) {
            case JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE,
                 JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS -> 2.0F;
            case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN,
                 JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES -> 2.5F;
            case JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE,
                 JadeplumeTerrorshroomEntity.STATE_BARRAGE,
                 JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD,
                 JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING -> 3.5F;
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
    public void render(JadeplumeTerrorshroomEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_SUBDUED;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                        && entity.getAnimState() != JadeplumeTerrorshroomEntity.STATE_SUBDUED);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float liveTick = entity.tickCount + partialTicks;
        float clientSec = liveTick / 20.0F;
        int animState = entity.getAnimState();
        int animEpoch = entity.getAnimEpoch();

        AnimSM sm = animStates.computeIfAbsent(entity, e -> {
            AnimSM s = new AnimSM();
            s.lastClip = e.getActiveAnimationClip();
            s.lastEpoch = animEpoch;
            s.lastAnimState = animState;
            s.clipStartTick = liveTick;
            s.blendStartTick = liveTick - 20.0F;
            s.lastClientSec = clientSec;
            return s;
        });

        float dt = Math.max(0.0F, Math.min(0.10F, clientSec - sm.lastClientSec));
        sm.lastClientSec = clientSec;

        // Smoothly drive running stride animation when chasing/returning in STATE_IDLE
        double hSpeed = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        sm.smoothHorizSpeed = Mth.lerp(Math.min(1.0F, dt * 10.0F), sm.smoothHorizSpeed, (float) hSpeed);
        boolean idleMoving = animState == JadeplumeTerrorshroomEntity.STATE_IDLE
                && sm.smoothHorizSpeed > 0.035F;
        String targetClip = idleMoving ? "walk" : entity.getActiveAnimationClip();

        // Detect clip or animEpoch transition -> snapshot all 27 bones into fromPose for shortest-arc crossfade
        if (sm.lastClip != null && (!sm.lastClip.equals(targetClip) || sm.lastEpoch != animEpoch)) {
            if (sm.hasLastPose) {
                for (Map.Entry<String, BonePose> e : sm.lastPose.entrySet()) {
                    sm.fromPose.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
            }
            sm.blendStartTick = liveTick;
            sm.blendDurTicks = blendDurationFor(animState, idleMoving);
            if (sm.lastEpoch != animEpoch || sm.lastAnimState != animState) {
                sm.clipStartTick = liveTick;
            }
            sm.lastClip = targetClip;
            sm.lastEpoch = animEpoch;
            sm.lastAnimState = animState;
            sm.wasHitstop = false;
        }

        if (idleMoving && !sm.wasHitstop) {
            float pace = Mth.clamp(sm.smoothHorizSpeed * 4.2F, 0.70F, 1.75F);
            sm.walkCycleSec += dt * pace;
        }

        float rawClipSec = Math.max(0.0F, (liveTick - sm.clipStartTick) / 20.0F);
        float liveEvalSec = idleMoving ? sm.walkCycleSec : switch (animState) {
            case JadeplumeTerrorshroomEntity.STATE_IDLE -> clientSec;
            case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN, JadeplumeTerrorshroomEntity.STATE_SUBDUED ->
                    (rawClipSec < 1.20F) ? rawClipSec : (1.20F + ((rawClipSec - 1.20F) % 2.80F));
            default -> rawClipSec;
        };

        // Distance-attenuated cinematic camera shake & hitstop triggers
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

        // Evaluate target clip into bodyModel
        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", targetClip);
        if (clip != null) {
            BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, clip, evalSec, 1.0F, false);
        }

        // Shortest-arc 3-axis Pose-Snapshot crossfade from fromPose -> current pose
        float rawAlpha = (sm.blendDurTicks > 0.01F)
                ? Mth.clamp((liveTick - sm.blendStartTick) / sm.blendDurTicks, 0.0F, 1.0F)
                : 1.0F;
        if (rawAlpha < 0.999F && !sm.fromPose.isEmpty()) {
            float alpha = rawAlpha * rawAlpha * (3.0F - 2.0F * rawAlpha);
            for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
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

        // Snapshot pure clip-blended pose into lastPose BEFORE procedural overlays so snapshots stay drift-free
        for (String bname : JadeplumeTerrorshroomModel.ALL_BONES) {
            ModelPart part = bodyModel.getBone(bname);
            if (part != null) {
                sm.lastPose.computeIfAbsent(bname, k -> new BonePose()).capture(part);
            }
        }
        sm.hasLastPose = true;

        // Procedural secondary motion (live neck/head look-at, tail fan breathing/flare, hurt recoil, Activated vibration)
        applyProceduralSecondaryMotion(entity, sm, animState, bodyYaw, dt, clientSec, liveTick);

        emissiveModel.copyPoseFrom(bodyModel);

        // High-frequency model-space impact shudder
        float shudder = computeImpactShudder(animState, evalSec, sm.wasHitstop, entity.getElementalState());
        double shudderX = shudder > 0.0F ? Mth.sin(liveTick * 31.0F) * shudder : 0.0D;
        double shudderZ = shudder > 0.0F ? Mth.cos(liveTick * 27.0F) * shudder : 0.0D;

        poseStack.pushPose();
        poseStack.translate(shudderX, 0.0D, shudderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-BOSS_SCALE, -BOSS_SCALE, BOSS_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        // State-reactive pulsing emissive glow (Normal gold-emerald, Activated neon-lime, Scorched fiery-amber)
        int el = entity.getElementalState();
        float pulse = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED)
                ? 0.85F + 0.15F * Mth.sin(clientSec * 9.0F)
                : 0.65F + 0.22F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 95, 255);
        int rgb = switch (el) {
            case JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED -> 0xD8FF88;
            case JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED  -> 0xFF9844;
            default -> 0xFFFFFF;
        };
        int emissiveColor = (alpha << 24) | rgb;
        VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((emissiveColor >> 16) & 0xFF) / 255.0F, ((emissiveColor >> 8) & 0xFF) / 255.0F, (emissiveColor & 0xFF) / 255.0F, ((emissiveColor >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();

        renderTelegraphsAndCombatVfx(entity, bodyYaw, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void applyProceduralSecondaryMotion(JadeplumeTerrorshroomEntity entity, AnimSM sm, int animState,
                                                float bodyYaw, float dt, float clientSec, float liveTick) {
        ModelPart torso = bodyModel.getBone("torso");
        ModelPart neck2 = bodyModel.getBone("neck_2");
        ModelPart head = bodyModel.getBone("head");
        ModelPart tailFan = bodyModel.getBone("tail_fan_root");
        ModelPart crest = bodyModel.getBone("crest_cap");
        int el = entity.getElementalState();

        // 1. Live neck + head look-at tracking toward the player during idle, walk, and ranged windups
        if (head != null && animState != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && animState != JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN
                && animState != JadeplumeTerrorshroomEntity.STATE_SUBDUED) {
            Player localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null && !localPlayer.isCreative() && !localPlayer.isSpectator()
                    && localPlayer.distanceToSqr(entity) < 34.0D * 34.0D) {
                double dx = localPlayer.getX() - entity.getX();
                double dy = localPlayer.getEyeY() - (entity.getY() + 2.4D);
                double dz = localPlayer.getZ() - entity.getZ();
                double horiz = Math.max(0.5D, Math.hypot(dx, dz));
                float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float relYaw = Mth.clamp(Mth.wrapDegrees(desiredYaw - bodyYaw), -34.0F, 34.0F);
                float relPitch = Mth.clamp((float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG), -22.0F, 22.0F);
                float weight = (animState == JadeplumeTerrorshroomEntity.STATE_IDLE
                        || animState == JadeplumeTerrorshroomEntity.STATE_BARRAGE
                        || animState == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING) ? 0.85F : 0.35F;
                if (neck2 != null) {
                    neck2.yRot += relYaw * Mth.DEG_TO_RAD * weight * 0.45F;
                    neck2.xRot += relPitch * Mth.DEG_TO_RAD * weight * 0.35F;
                }
                head.yRot += relYaw * Mth.DEG_TO_RAD * weight * 0.55F;
                head.xRot += relPitch * Mth.DEG_TO_RAD * weight * 0.65F;
            }
        }

        // 2. Critically-damped 3-segment spring-chain physics for tail plumes, webs, whiskers & antennae
        if (tailFan != null) {
            float bossHSpeed = (float) Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
            float bossVSpeed = (float) (entity.getY() - entity.yo);
            float physWeight = switch (animState) {
                case JadeplumeTerrorshroomEntity.STATE_DEFEATED -> 0.0F;
                case JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN,
                     JadeplumeTerrorshroomEntity.STATE_SUBDUED -> 0.45F;
                case JadeplumeTerrorshroomEntity.STATE_IDLE,
                     JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE -> 1.0F;
                default -> 0.35F;
            };
            JadeplumeTailPhysics.apply(
                    bodyModel, sm.tailPhysics, dt, clientSec,
                    bodyYaw, bossHSpeed, bossVSpeed,
                    0.0F, 0.0F, physWeight,
                    el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED
            );
        }

        // 3. Hurt flinch micro-recoil when struck
        if (entity.hurtTime > 0 && torso != null) {
            float hurtFrac = (float) entity.hurtTime / (float) Math.max(1, entity.hurtDuration);
            float kick = Mth.sin(hurtFrac * (float) Math.PI) * 0.11F;
            torso.xRot -= kick;
            if (head != null) head.xRot -= kick * 0.85F;
        }

        // 4. Activated crest pulse (no torso jitter) / Exhausted panting
        if (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED && animState != JadeplumeTerrorshroomEntity.STATE_DEFEATED) {
            if (crest != null) crest.xRot += Mth.sin(clientSec * 4.0F) * 0.045F;
        } else if (animState == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN && torso != null) {
            torso.xRot += Mth.sin(clientSec * 5.2F) * 0.035F;
        }
    }

    private static float computeImpactShudder(int animState, float evalSec, boolean inHitstop, int elState) {
        if (inHitstop) return 0.065F;
        if (animState == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && evalSec >= 4.45F && evalSec <= 4.80F) {
            return 0.075F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && evalSec >= 4.75F && evalSec <= 5.85F) {
            return 0.070F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && evalSec >= 5.20F && evalSec <= 5.55F) {
            return 0.055F;
        }
        if (animState == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES && evalSec < 0.70F) {
            return 0.060F * (1.0F - evalSec / 0.70F);
        }
        if (elState == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED && animState == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE) {
            return 0.025F;
        }
        return 0.0F;
    }

    private static void triggerCombatCameraShake(JadeplumeTerrorshroomEntity entity, AnimSM sm) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == sm.lastShakeState && t == sm.lastShakeTick) return;

        Vec3 pos = entity.position();
        if (st == JadeplumeTerrorshroomEntity.STATE_SPAWN_ROAR && t == 22) {
            BossCameraShake.triggerAt(pos, 0.45F, 28.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_ACTIVATED_ROAR && t == 10) {
            BossCameraShake.triggerAt(pos, 0.50F, 28.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE && t == 90) {
            BossCameraShake.triggerHitstop(pos, 3, 0.68F, 26.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD && (t == 96 || t == 104 || t == 112)) {
            BossCameraShake.triggerHitstop(pos, 2, 0.64F, 28.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE && (t == 25 || t == 91 || t == 157)) {
            BossCameraShake.triggerAt(pos, 0.38F, 24.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS && t == 105) {
            BossCameraShake.triggerHitstop(pos, 2, 0.56F, 24.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES && t == 2) {
            BossCameraShake.triggerHitstop(pos, 2, 0.48F, 24.0D);
        } else if (st == JadeplumeTerrorshroomEntity.STATE_DEFEATED && t == 38) {
            BossCameraShake.triggerHitstop(pos, 4, 0.72F, 30.0D);
        } else {
            return;
        }
        sm.lastShakeState = st;
        sm.lastShakeTick = t;
    }

    private static void renderTelegraphsAndCombatVfx(JadeplumeTerrorshroomEntity entity, float bodyYaw, float partialTicks,
                                                     PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        int el = entity.getElementalState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();

        // State-matched Dendro VFX tint (Normal emerald, Activated neon-lime, Scorched fiery-amber)
        int vr = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 255 : (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED ? 195 : 110);
        int vg = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 150 : 255;
        int vb = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_SCORCHED) ? 55  : (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED ? 95  : 120);
        float liveTicks = entity.tickCount + partialTicks;

        // 0. Continuous Activated Fury ambient aura (rotating Dendro ring + rising energy veil)
        if (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED
                && st != JadeplumeTerrorshroomEntity.STATE_DEFEATED
                && st != JadeplumeTerrorshroomEntity.STATE_SUBDUED
                && st != JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN) {
            float auraPulse = 0.5F + 0.5F * Mth.sin(liveTicks * 0.20F);
            drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.09D, 0.0D,
                    2.65F + auraPulse * 0.15F, liveTicks * 1.6F, 155, 255, 95, (int) (85 + auraPulse * 40));
            drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D,
                    1.65F, 1.95F, 2.50F, liveTicks * 0.045F, 145, 255, 90, (int) (48 + auraPulse * 30), 0);
        }

        // 1. Spawn Roar & Activated Roar expanding textured Dendro/Catalyze shockwaves
        if (st == JadeplumeTerrorshroomEntity.STATE_SPAWN_ROAR && ticks >= 22.0F && ticks <= 38.0F) {
            float p = (ticks - 22.0F) / 16.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.4F + p * 6.6F, 1.35F, p, vr, vg, vb);
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.5D, 0.0D, p, 8, 5.0F, 2.2F, 11.0F, 145, 255, 115, (int) ((1.0F - p) * 220));
        }
        if (st == JadeplumeTerrorshroomEntity.STATE_ACTIVATED_ROAR && ticks >= 10.0F && ticks <= 28.0F) {
            float p = (ticks - 10.0F) / 18.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.16D, 0.0D, 1.6F + p * 7.8F, 1.75F, p, 195, 255, 110);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.5D, 0.0D, 2.4F * (1.0F - p * 0.65F), ticks * 14.0F, 215, 255, 140, (int) ((1.0F - p) * 235));
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.9D, 0.0D, p, 12, 6.2F, 2.8F, 23.0F, 200, 255, 105, (int) ((1.0F - p) * 235));
        }

        // 2. Volatile Spore Cloud unified RED telegraph + spore mist windup + triple sunburst detonations
        if (st == JadeplumeTerrorshroomEntity.STATE_VOLATILE_SPORE_CLOUD) {
            if (ticks <= 114.0F) {
                float prog = (ticks <= 96.0F) ? Mth.clamp(ticks / 96.0F, 0.0F, 1.0F) : 1.0F;
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 8.8F, prog);
            }
            if (ticks >= 16.0F && ticks < 96.0F) {
                float wp = Mth.clamp((ticks - 16.0F) / 80.0F, 0.0F, 1.0F);
                float mistR = 2.5F + wp * 4.7F;
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.11D, oz, mistR, ticks * 1.1F, 205, 255, 95, (int) (38 + wp * 88));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, ox, oy + 0.12D, oz, 2.0F + wp * 3.8F, ticks * 2.2F, 165, 255, 95, (int) (45 + wp * 95));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, ox, oy + 0.13D, oz, 2.6F + wp * 5.0F, -ticks * 1.4F, 125, 255, 105, (int) (35 + wp * 85));
                drawRisingAuraColumn(poseStack, buffer, ox, oy + 0.12D, oz, 1.9F + wp * 1.4F, 2.6F + wp * 2.0F, 1.8F + wp * 1.4F, ticks * 0.06F, 175, 255, 95, (int) (30 + wp * 72), 0);
            }
            for (float blastTick : new float[]{96.0F, 104.0F, 112.0F}) {
                if (ticks >= blastTick && ticks <= blastTick + 14.0F) {
                    float p = (ticks - blastTick) / 14.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.16D, oz, 1.5F + p * 8.4F, 1.85F, p, vr, vg, vb);
                    VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, ox, oy + 1.6D, oz, 2.2F + p * 3.6F, ticks * 6.0F, 225, 255, 95, (int) ((1.0F - p) * 185));
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, ox, oy + 1.8D, oz, 3.8F * (1.0F - p * 0.55F), ticks * 12.0F, 250, 255, 165, (int) ((1.0F - p) * 235));
                    drawLeafPetalBurst(poseStack, buffer, ox, oy + 0.9D, oz, p, 12, 7.6F, 2.9F, blastTick, 195, 255, 95, (int) ((1.0F - p) * 235));
                }
            }
            if (ticks >= 96.0F && ticks <= 140.0F) {
                float fade = (ticks <= 112.0F) ? 1.0F : Mth.clamp(1.0F - (ticks - 112.0F) / 28.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.10D, oz, 8.4F, ticks * 0.5F, 195, 255, 90, (int) (115 * fade));
                drawRisingAuraColumn(poseStack, buffer, ox, oy + 0.12D, oz, 6.8F, 8.2F, 1.40F, ticks * 0.05F, 165, 255, 95, (int) (72 * fade), 0);
            }
        }

        // 3. Majestic Dance unified RED telegraphs + textured Genshin 3D slash ribbons + slam shockwave & petals
        if (st == JadeplumeTerrorshroomEntity.STATE_MAJESTIC_DANCE) {
            if (ticks <= 18.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 6.2F, Mth.clamp(ticks / 18.0F, 0.0F, 1.0F));
            } else if (ticks >= 28.0F && ticks <= 48.0F) {
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 75.0F, Mth.clamp((ticks - 28.0F) / 20.0F, 0.0F, 1.0F));
            } else if (ticks >= 58.0F && ticks <= 90.0F) {
                GenshinVfxHelper.drawTelegraphCircle(poseStack, buffer, ox, oy + 0.04D, oz, 6.8F, Mth.clamp((ticks - 58.0F) / 32.0F, 0.0F, 1.0F));
            }
            if (ticks >= 12.0F && ticks <= 26.0F) {
                float p = (ticks - 12.0F) / 14.0F;
                drawGenshinDendroSlash(poseStack, buffer, p, bodyYaw - p * 260.0F, 1.45D, 5.6F, 1.85F, 210.0F, -4.0F, vr, vg, vb);
                if (ticks >= 14.0F) {
                    float pp = (ticks - 14.0F) / 12.0F;
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.4D, 0.0D, pp, 10, 5.4F, 1.8F, 17.0F, 165, 255, 105, (int) ((1.0F - pp) * 230));
                }
            }
            if (ticks >= 43.0F && ticks <= 56.0F) {
                float p = (ticks - 43.0F) / 13.0F;
                drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw + 55.0F - p * 115.0F, 1.65D, 5.8F, 1.95F, 165.0F, 18.0F, vr, vg, vb);
                if (ticks >= 44.0F && ticks <= 54.0F) {
                    float vp = (ticks - 44.0F) / 10.0F;
                    drawGenshinDendroSlash(poseStack, buffer, vp, lockedYaw, 1.85D, 5.6F, 1.35F, 125.0F, 82.0F, 225, 255, 105);
                }
                if (ticks >= 46.0F) {
                    float pp = (ticks - 46.0F) / 10.0F;
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.5D, 0.0D, pp, 8, 5.2F, 1.9F, 47.0F, 215, 255, 110, (int) ((1.0F - pp) * 225));
                }
            }
            if (ticks >= 72.0F && ticks <= 90.0F) {
                float lp = (ticks - 72.0F) / 18.0F;
                drawRisingAuraColumn(poseStack, buffer, 0.0D, -0.35D, 0.0D, 1.6F, 2.5F, 2.1F, ticks * 0.09F, 155, 255, 100, (int) (135 * (1.0F - lp * 0.35F)), 0);
                VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 0.45D, 0.0D, 2.1F * (1.0F - lp * 0.3F), ticks * 7.0F, 165, 255, 105, (int) (155 * (1.0F - lp * 0.35F)));
            }
            if (ticks >= 90.0F && ticks <= 112.0F) {
                if (ticks <= 106.0F) {
                    float p = (ticks - 90.0F) / 16.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.15D, oz, 1.5F + p * 7.0F, 2.05F, p, vr, vg, vb);
                }
                float sp = (ticks - 90.0F) / 22.0F;
                float sf = 1.0F - sp;
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, ox, oy + 0.13D, oz, 4.4F + sp * 2.4F, ticks * 1.8F, 220, 255, 100, (int) (185 * sf));
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, ox, oy + 0.12D, oz, 6.2F + sp * 1.4F, 0.0F, 200, 255, 95, (int) (145 * sf));
                drawLeafPetalBurst(poseStack, buffer, ox, oy + 0.7D, oz, sp, 12, 6.6F, 2.8F, 91.0F, 205, 255, 100, (int) (235 * sf));
            }
        }

        // 4. Barrage (tail-whip leaf-dart volleys + leap updraft)
        if (st == JadeplumeTerrorshroomEntity.STATE_BARRAGE) {
            float[] volleyStarts = {24.0F, 49.0F, 71.0F, 99.0F};
            float[] volleyDurs   = {10.0F, 10.0F, 10.0F, 11.0F};
            float[] volleyRadii  = {4.0F, 4.2F, 4.4F, 4.8F};
            float[] volleyTilts  = {-18.0F, 18.0F, 0.0F, 12.0F};
            double[] volleyYs    = {2.4D, 2.5D, 2.6D, 3.1D};
            for (int i = 0; i < volleyStarts.length; i++) {
                float vs = volleyStarts[i];
                float vd = volleyDurs[i];
                if (ticks >= vs && ticks <= vs + vd) {
                    float p = (ticks - vs) / vd;
                    float sweepYaw = bodyYaw + ((i % 2 == 0) ? -35.0F + p * 75.0F : 35.0F - p * 75.0F);
                    drawGenshinDendroSlash(poseStack, buffer, p, sweepYaw, volleyYs[i], volleyRadii[i], 1.50F, 140.0F, volleyTilts[i], 210, 255, 100);
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.2D, 0.0D, 2.0F * (1.0F - p * 0.65F), ticks * 14.0F, 240, 255, 150, (int) ((1.0F - p) * 235));
                    VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 3.2D, 0.0D, 1.85F * (1.0F - p * 0.45F), -ticks * 8.0F, 185, 255, 95, (int) ((1.0F - p) * 190));
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 3.0D, 0.0D, p, 8, 4.4F, 1.6F, vs, 200, 255, 105, (int) ((1.0F - p) * 235));
                }
            }
            if (ticks >= 85.0F && ticks <= 98.0F) {
                float p = (ticks - 85.0F) / 13.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.1F + p * 3.1F, 1.15F, p, 145, 255, 105);
                drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, 0.0D, 0.11D, 0.0D, 3.4F * (1.0F - p * 0.3F), 0.0F, 155, 255, 100, (int) ((1.0F - p) * 135));
            }
        }

        // 5. Feather Spreading (cocoon charge -> snap-open roar -> orb storm aura)
        if (st == JadeplumeTerrorshroomEntity.STATE_FEATHER_SPREADING) {
            if (ticks <= 84.0F) {
                float cp = Mth.clamp(ticks / 84.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, 0.0D, 0.11D, 0.0D, 2.2F + cp * 2.2F, ticks * 2.6F, 175, 255, 95, (int) (70 + cp * 135));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.12D, 0.0D, 2.8F + cp * 2.8F, -ticks * 1.8F, 145, 255, 100, (int) (55 + cp * 125));
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D, 1.9F, 2.5F + cp * 0.6F, 2.8F + cp * 1.1F, ticks * 0.08F, 155, 255, 95, (int) (60 + cp * 115), 0);
                VertexConsumer orbVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_ORB_TEX));
                float spherePulse = 1.6F + cp * 1.7F + 0.18F * Mth.sin(ticks * 0.55F);
                GenshinVfxHelper.drawBillboardFlare(poseStack, orbVc, 0.0D, 2.0D, 0.0D, spherePulse, ticks * 5.0F, 195, 255, 100, (int) (65 + cp * 120));
            }
            if (ticks >= 84.0F && ticks <= 102.0F) {
                float p = (ticks - 84.0F) / 18.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.16D, 0.0D, 1.6F + p * 6.6F, 2.10F, p, 210, 255, 95);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.3D, 0.0D, 3.4F * (1.0F - p * 0.55F), ticks * 13.0F, 245, 255, 165, (int) ((1.0F - p) * 245));
                drawLeafPetalBurst(poseStack, buffer, 0.0D, 2.0D, 0.0D, p, 14, 7.2F, 3.0F, 84.0F, 205, 255, 100, (int) ((1.0F - p) * 240));
            }
            if (ticks >= 84.0F && ticks <= 206.0F) {
                float fade = (ticks <= 194.0F) ? 1.0F : Mth.clamp(1.0F - (ticks - 194.0F) / 12.0F, 0.0F, 1.0F);
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_OUTER_TEX, 0.0D, 0.11D, 0.0D, 4.2F, ticks * 2.0F, 195, 255, 95, (int) (145 * fade));
                drawGroundSigil(poseStack, buffer, SIGIL_DENDRO_INNER_TEX, 0.0D, 0.12D, 0.0D, 3.1F, -ticks * 2.8F, 235, 255, 120, (int) (135 * fade));
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.12D, 0.0D, 2.0F, 2.9F, 3.4F, ticks * 0.09F, 150, 255, 90, (int) (110 * fade), 0);
                drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.3F, 2.0F, 2.8F, -ticks * 0.12F, 240, 255, 125, (int) (90 * fade), 0);
            }
            if (ticks >= 96.0F && ticks <= 196.0F) {
                float local = (ticks - 96.0F) % 8.0F;
                float p = local / 8.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.4D, 0.0D, 2.2F * (1.0F - p * 0.55F), ticks * 16.0F, 245, 255, 150, (int) ((1.0F - p) * 225));
                drawLeafPetalBurst(poseStack, buffer, 0.0D, 2.2D, 0.0D, p, 6, 4.6F, 1.8F, (float) Math.floor((ticks - 96.0F) / 8.0F) * 13.0F, 215, 255, 100, (int) ((1.0F - p) * 220));
            }
        }

        // 6. Furious Charge unified RED lane telegraphs + aim flash + sprint wind cutter + skid bursts
        if (st == JadeplumeTerrorshroomEntity.STATE_FURIOUS_CHARGE) {
            boolean isFury = (el == JadeplumeTerrorshroomEntity.ELEMENTAL_ACTIVATED);
            if (ticks <= 24.0F) {
                GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 3.4F, 18.0F, Mth.clamp(ticks / 24.0F, 0.0F, 1.0F));
            } else if (isFury && ticks >= 67.0F && ticks <= 90.0F) {
                GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 3.4F, 18.0F, Mth.clamp((ticks - 67.0F) / 23.0F, 0.0F, 1.0F));
            } else if (isFury && ticks >= 133.0F && ticks <= 156.0F) {
                GenshinVfxHelper.drawTelegraphLane(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 3.4F, 18.0F, Mth.clamp((ticks - 133.0F) / 23.0F, 0.0F, 1.0F));
            }
            float[] readyStarts = isFury ? new float[]{18.0F, 84.0F, 150.0F} : new float[]{18.0F};
            for (float rs : readyStarts) {
                if (ticks >= rs && ticks <= rs + 6.0F) {
                    float rp = (ticks - rs) / 6.0F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.2D, 0.0D, 1.3F + rp * 1.6F, ticks * 18.0F, 240, 255, 130, (int) (Math.sin(rp * Math.PI) * 235));
                }
            }
            if (entity.isActivelyCharging()) {
                drawChargeWindAura(poseStack, buffer, bodyYaw, ticks, vr, vg, vb);
            }
            float[] launchTicks = isFury ? new float[]{25.0F, 91.0F, 157.0F} : new float[]{25.0F};
            for (float launchTick : launchTicks) {
                if (ticks >= launchTick && ticks <= launchTick + 10.0F) {
                    float p = (ticks - launchTick) / 10.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.1F + p * 4.0F, 1.10F, p, vr, vg, vb);
                }
            }
            float[] skidTicks = isFury ? new float[]{58.0F, 124.0F, 190.0F} : new float[]{58.0F};
            for (float skidTick : skidTicks) {
                if (ticks >= skidTick && ticks <= skidTick + 8.0F) {
                    float p = (ticks - skidTick) / 8.0F;
                    drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.2F + p * 3.8F, 0.95F, p, 225, 255, 105);
                    drawLeafPetalBurst(poseStack, buffer, 0.0D, 0.8D, 0.0D, p, 8, 4.2F, 1.6F, skidTick, 210, 255, 105, (int) ((1.0F - p) * 225));
                }
            }
        }

        // 7. Rapid Pecks unified RED cone telegraph + golden-lime diagonal beak-cleave slash ribbons + impact flares
        if (st == JadeplumeTerrorshroomEntity.STATE_RAPID_PECKS) {
            if (ticks <= 106.0F) {
                float prog;
                if (ticks <= 31.0F) {
                    prog = Mth.clamp(ticks / 31.0F, 0.0F, 1.0F);
                } else if (ticks <= 55.0F) {
                    prog = Mth.clamp((ticks - 31.0F) / 24.0F, 0.0F, 1.0F);
                } else if (ticks <= 80.0F) {
                    prog = Mth.clamp((ticks - 55.0F) / 25.0F, 0.0F, 1.0F);
                } else {
                    prog = Mth.clamp((ticks - 80.0F) / 25.0F, 0.0F, 1.0F);
                }
                GenshinVfxHelper.drawTelegraphCone(poseStack, buffer, ox, oy + 0.04D, oz, lockedYaw, 5.8F, 95.0F, prog);
            }
            float[] peckTicks = {26.0F, 50.0F, 75.0F, 100.0F};
            for (int i = 0; i < peckTicks.length; i++) {
                float pt = peckTicks[i];
                if (ticks >= pt && ticks <= pt + 10.0F) {
                    float p = (ticks - pt) / 10.0F;
                    if (i < 3) {
                        float dir = (i % 2 == 0) ? -1.0F : 1.0F;
                        float tilt = -dir * 20.0F;
                        drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw - dir * 48.0F + dir * p * 98.0F, 1.55D, 5.4F, 1.80F, 145.0F, tilt, 205, 255, 85);
                    } else {
                        drawGenshinDendroSlash(poseStack, buffer, p, lockedYaw, 2.00D, 6.2F, 1.80F, 125.0F, 78.0F, 205, 255, 85);
                    }
                }
            }
            float[] impactTicks = {30.0F, 54.0F, 79.0F, 104.0F};
            Vec3 fwd = Vec3.directionFromRotation(0.0F, lockedYaw).scale(3.0D);
            for (int i = 0; i < impactTicks.length; i++) {
                float it = impactTicks[i];
                float dur = (i == 3) ? 10.0F : 8.0F;
                if (ticks >= it && ticks <= it + dur) {
                    float p = (ticks - it) / dur;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, fwd.x, 0.9D, fwd.z, (i == 3 ? 2.4F : 1.75F) * (1.0F - p * 0.55F), ticks * 16.0F, 245, 255, 130, (int) ((1.0F - p) * 235));
                    drawLeafPetalBurst(poseStack, buffer, fwd.x, 0.7D, fwd.z, p, 6, 3.6F, 1.8F, it, 215, 255, 95, (int) ((1.0F - p) * 230));
                }
            }
            if (ticks >= 103.0F && ticks <= 116.0F) {
                float p = (ticks - 103.0F) / 13.0F;
                drawGenshinDendroShockwave(poseStack, buffer, ox, oy + 0.15D, oz, 1.3F + p * 5.2F, 1.55F, p, 205, 255, 85);
            }
        }

        // 8. Proliferating Spores scorched volumetric burst + fiery pod launch flares
        if (st == JadeplumeTerrorshroomEntity.STATE_PROLIFERATING_SPORES) {
            if (ticks >= 1.0F && ticks <= 18.0F) {
                float p = (ticks - 1.0F) / 17.0F;
                drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.14D, 0.0D, 1.2F + p * 5.4F, 1.45F, p, 255, 145, 55);
            }
            for (float ft : new float[]{45.0F, 60.0F, 75.0F}) {
                if (ticks >= ft && ticks <= ft + 8.0F) {
                    float p = (ticks - ft) / 8.0F;
                    VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                    GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 3.1D, 0.0D, 1.9F * (1.0F - p * 0.55F), ticks * 12.0F, 255, 165, 65, (int) ((1.0F - p) * 235));
                    drawRisingAuraColumn(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.6F, 2.2F, 2.6F, ticks * 0.11F, 255, 130, 48, (int) ((1.0F - p) * 125), 0);
                }
            }
        }

        // 9. Exhausted Stun collapse spore puff
        if (st == JadeplumeTerrorshroomEntity.STATE_EXHAUSTED_STUN && ticks <= 22.0F) {
            float p = Mth.clamp(ticks / 22.0F, 0.0F, 1.0F);
            drawGroundSigil(poseStack, buffer, DENDRO_ORB_TEX, 0.0D, 0.10D, 0.0D, 3.2F + p * 2.0F, ticks * 0.6F, 145, 255, 115, (int) ((1.0F - p) * 120));
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.8D, 0.0D, p, 6, 3.6F, -0.7F, 7.0F, 155, 255, 120, (int) ((1.0F - p) * 200));
        }

        // 10. Defeated emerald spore dissipation
        if (st == JadeplumeTerrorshroomEntity.STATE_DEFEATED && ticks >= 38.0F && ticks <= 58.0F) {
            float p = (ticks - 38.0F) / 20.0F;
            drawGenshinDendroShockwave(poseStack, buffer, 0.0D, 0.15D, 0.0D, 1.6F + p * 6.8F, 1.80F, p, 145, 255, 110);
            drawLeafPetalBurst(poseStack, buffer, 0.0D, 1.4D, 0.0D, p, 14, 6.4F, 3.4F, 38.0F, 175, 255, 115, (int) ((1.0F - p) * 235));
        }
    }

    private static void drawGroundSigil(
            PoseStack poseStack, MultiBufferSource buffer, ResourceLocation tex,
            double x, double y, double z, float radius, float rotDeg,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || radius <= 0.05F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(tex));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotDeg));
        Matrix4f mat = poseStack.last().pose();
        GenshinVfxHelper.vfxVertex(vc, mat, -radius, 0.0F, -radius, 0.0F, 0.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat, -radius, 0.0F,  radius, 0.0F, 1.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat,  radius, 0.0F,  radius, 1.0F, 1.0F, r, g, b, alpha);
        GenshinVfxHelper.vfxVertex(vc, mat,  radius, 0.0F, -radius, 1.0F, 0.0F, r, g, b, alpha);
        poseStack.popPose();
    }

    private static void drawLeafPetalBurst(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z, float progress,
            int count, float maxRadius, float maxLift, float seed,
            int r, int g, int b, int alpha
    ) {
        if (alpha <= 4 || progress <= 0.0F || progress >= 1.0F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_LEAF_TEX));
        float spread = GenshinVfxHelper.easeOutCubic(progress);
        for (int i = 0; i < count; i++) {
            float hash = Mth.sin((i + 1.0F) * 12.9898F + seed * 78.233F) * 43758.5453F;
            float frac = hash - Mth.floor(hash);
            float ang = (float) (Math.PI * 2.0D * i / count) + (frac - 0.5F) * 0.45F;
            float dist = maxRadius * (0.35F + 0.65F * frac) * spread;
            float lift = maxLift * Mth.sin(progress * (float) Math.PI * 0.85F) * (0.55F + 0.45F * frac);
            double px = x + Math.cos(ang) * dist;
            double py = y + lift;
            double pz = z + Math.sin(ang) * dist;
            float size = 0.24F + 0.16F * frac;
            float spin = (frac * 360.0F) + progress * (frac > 0.5F ? 220.0F : -220.0F);
            GenshinVfxHelper.drawBillboardFlare(poseStack, vc, px, py, pz, size, spin, r, g, b, alpha);
        }
    }

    private static void drawRisingAuraColumn(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float rBot, float rTop, float height, float vScroll,
            int r, int g, int b, int alphaTop, int alphaBot
    ) {
        if ((alphaTop <= 4 && alphaBot <= 4) || height <= 0.1F) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(SIGIL_ENERGY_SKIRT_TEX));
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float tilesU = 3.0F;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = (float) (Math.PI * 2.0D * f0);
            float a1 = (float) (Math.PI * 2.0D * f1);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float u0 = f0 * tilesU + vScroll * 0.35F;
            float u1 = f1 * tilesU + vScroll * 0.35F;
            float v0 = vScroll;
            float v1 = vScroll + 1.0F;
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * rBot, 0.0F,   s0 * rBot, u0, v1, r, g, b, alphaBot);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * rBot, 0.0F,   s1 * rBot, u1, v1, r, g, b, alphaBot);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * rTop, height, s1 * rTop, u1, v0, r, g, b, alphaTop);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * rTop, height, s0 * rTop, u0, v0, r, g, b, alphaTop);
        }
        poseStack.popPose();
    }

    private static void drawChargeWindAura(
            PoseStack poseStack, MultiBufferSource buffer,
            float bodyYaw, float ticks, int r, int g, int b
    ) {
        // Front curved emerald-lime wind-barrier crescent
        float waveP = (ticks * 0.14F) % 1.0F;
        drawGenshinDendroSlash(poseStack, buffer, 0.25F + 0.50F * waveP, bodyYaw, 1.55D, 2.85F, 1.25F, 145.0F, 12.0F, r, g, b);

        // 4 streaming speed ribbons + rushing leaves trailing behind the boss
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        VertexConsumer beamVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.BEAM_FLOW_TEX));
        double[][] ribbonAnchors = {
                {-1.55D, 1.25D, -0.4D, 4.8D},
                { 1.55D, 1.25D, -0.4D, 4.8D},
                {-1.15D, 2.35D,  0.2D, 4.4D},
                { 1.15D, 2.35D,  0.2D, 4.4D}
        };
        for (int i = 0; i < ribbonAnchors.length; i++) {
            double[] ra = ribbonAnchors[i];
            Vec3 start = new Vec3(ra[0], ra[1], ra[2]);
            Vec3 end = new Vec3(ra[0] * 1.18D, ra[1] - 0.15D, ra[2] + ra[3]);
            GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, start, end, 0.24F, ticks * 0.34F + i * 0.25F, r, g, b, 175);
            GenshinVfxHelper.drawTexturedBeam(poseStack, beamVc, start, end, 0.09F, ticks * 0.42F + i * 0.25F, 240, 255, 200, 210);
        }

        VertexConsumer leafVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(DENDRO_LEAF_TEX));
        for (int i = 0; i < 6; i++) {
            float lp = ((ticks * 0.16F) + i / 6.0F) % 1.0F;
            float side = (i % 2 == 0) ? -1.0F : 1.0F;
            double lx = side * (1.05D + 0.55D * ((i % 3) * 0.5D));
            double ly = 0.75D + (i % 3) * 0.65D + Math.sin(ticks * 0.3F + i) * 0.25D;
            double lz = -0.8D + lp * 5.2D;
            int la = (int) (Math.sin(lp * Math.PI) * 225.0D);
            GenshinVfxHelper.drawBillboardFlare(poseStack, leafVc, lx, ly, lz, 0.26F, ticks * 14.0F + i * 60.0F, 185, 255, 105, la);
        }
        poseStack.popPose();
    }

    private static void drawGenshinDendroSlash(
            PoseStack poseStack, MultiBufferSource buffer,
            float progress, float yawDeg, double yOff,
            float radius, float width, float arcDeg, float tiltDeg,
            int r, int g, int b
    ) {
        if (progress <= 0.01F || progress >= 0.99F) return;
        float fade = 1.0F - progress * progress;
        int outerA = Mth.clamp((int) (225.0F * fade), 0, 255);
        int coreA  = Mth.clamp((int) (245.0F * Math.max(0.0F, 1.0F - progress * 1.15F)), 0, 255);
        VertexConsumer erosionVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, erosionVc, progress, yawDeg, yOff,
                radius, width, arcDeg, tiltDeg, 0.0F,
                4, 2, progress * 0.45F, r, g, b, outerA
        );
        VertexConsumer ribbonVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_RIBBON_TEX));
        GenshinVfxHelper.drawTexturedTiltedSlashArc(
                poseStack, ribbonVc, progress, yawDeg, yOff + 0.04D,
                radius * 0.96F, width * 0.48F, arcDeg * 0.92F, tiltDeg, 0.0F,
                1, 1, progress * 0.65F, 240, 255, 220, coreA
        );
    }

    private static void drawGenshinDendroShockwave(
            PoseStack poseStack, MultiBufferSource buffer,
            double x, double y, double z,
            float radius, float maxHeight, float progress,
            int r, int g, int b
    ) {
        float fade = 1.0F - progress;
        int alpha = Mth.clamp((int) (235.0F * fade), 0, 255);
        if (alpha <= 4) return;
        float h = maxHeight * (0.45F + 0.55F * (1.0F - progress * 0.65F));
        VertexConsumer skirtVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y, z,
                radius * 0.78F, radius, h,
                6.0F, progress * 0.60F,
                r, g, b, alpha, (int) (alpha * 0.35F)
        );
        GenshinVfxHelper.drawTexturedShockwaveSkirt(
                poseStack, skirtVc, x, y + 0.04D, z,
                radius * 0.62F, radius * 0.86F, h * 0.55F,
                4.0F, -progress * 0.45F,
                240, 255, 220, (int) (alpha * 0.75F), 0
        );
        drawDualShockwave(poseStack, buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor()), x, y, z, radius, 0.62F, r, g, b, (int) (alpha * 0.85F));
        if (progress < 0.35F) {
            float fp = 1.0F - (progress / 0.35F);
            VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, x, y + 0.85D, z, 2.0F * fp, progress * 90.0F, 240, 255, 215, (int) (fp * 230));
        }
    }

    private static void drawDualShockwave(PoseStack poseStack, VertexConsumer vc, double x, double y, double z,
                                          float radius, float thickness, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        drawShockwaveRing(poseStack, vc, x, y, z, radius, thickness, r, g, b, alpha);
        drawShockwaveRing(poseStack, vc, x, y + 0.05D, z, radius * 0.78F, thickness * 0.55F, 235, 255, 210, (int) (alpha * 0.72F));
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
            vc.vertex(mat, c0 * rIn, 0.02F, s0 * rIn).color(r, g, b, alpha / 3).endVertex();
            vc.vertex(mat, c1 * rIn, 0.02F, s1 * rIn).color(r, g, b, alpha / 3).endVertex();
            vc.vertex(mat, c1 * radius, 0.08F, s1 * radius).color(r, g, b, alpha).endVertex();
            vc.vertex(mat, c0 * radius, 0.08F, s0 * radius).color(r, g, b, alpha).endVertex();
        }
        poseStack.popPose();
    }

    private static void drawDendroSlashArc(PoseStack poseStack, VertexConsumer vc, float centerYawDeg,
                                           float radius, float heightY, float arcDeg, int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, heightY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - centerYawDeg));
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
            vc.vertex(mat, s0 * rIn, -0.18F, c0 * rIn).color(r, g, b, aOuter0 / 4).endVertex();
            vc.vertex(mat, s1 * rIn, -0.18F, c1 * rIn).color(r, g, b, aOuter1 / 4).endVertex();
            vc.vertex(mat, s1 * radius, 0.28F, c1 * radius).color(235, 255, 200, aOuter1).endVertex();
            vc.vertex(mat, s0 * radius, 0.28F, c0 * radius).color(235, 255, 200, aOuter0).endVertex();
        }
        poseStack.popPose();
    }

    private static void drawWarningCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                          float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 40;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.10F, radius - 0.34F);
        float leadIn = Math.max(0.10F, fillR - 0.26F);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            addRingQuad(vc, mat, c0, s0, c1, s1, rIn, radius, 0.01F, 235, 28, 36, 225);
            addRingQuad(vc, mat, c0, s0, c1, s1, 0.10F, rIn, 0.0F, 200, 18, 24, 42);
            addRingQuad(vc, mat, c0, s0, c1, s1, 0.10F, fillR, 0.015F, 255, 42, 48, 88);
            addRingQuad(vc, mat, c0, s0, c1, s1, leadIn, fillR, 0.025F, 255, 85, 78, 210);
        }
        poseStack.popPose();
    }

    private static void drawWarningCone(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                        float bodyYaw, float radius, float halfAngleDeg, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        int segs = 24;
        float halfRad = (float) Math.toRadians(halfAngleDeg);
        float fillR = Math.max(0.35F, radius * progress);
        float rIn = Math.max(0.10F, radius - 0.34F);
        float leadIn = Math.max(0.10F, fillR - 0.26F);
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.lerp(i / (float) segs, -halfRad, halfRad);
            float a1 = Mth.lerp((i + 1) / (float) segs, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            addRingQuad(vc, mat, x0, z0, x1, z1, rIn, radius, 0.01F, 235, 28, 36, 225);
            addRingQuad(vc, mat, x0, z0, x1, z1, 0.10F, rIn, 0.0F, 200, 18, 24, 42);
            addRingQuad(vc, mat, x0, z0, x1, z1, 0.10F, fillR, 0.015F, 255, 42, 48, 88);
            addRingQuad(vc, mat, x0, z0, x1, z1, leadIn, fillR, 0.025F, 255, 85, 78, 210);
        }
        poseStack.popPose();
    }

    private static void drawWarningLane(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                        float bodyYaw, float halfWidth, float length, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(0.6F, length * progress);
        float b = 0.28F;
        vc.vertex(mat, -halfWidth, 0.0F, 0.0F).color(200, 18, 24, 42).endVertex();
        vc.vertex(mat,  halfWidth, 0.0F, 0.0F).color(200, 18, 24, 42).endVertex();
        vc.vertex(mat,  halfWidth, 0.0F, -length).color(200, 18, 24, 42).endVertex();
        vc.vertex(mat, -halfWidth, 0.0F, -length).color(200, 18, 24, 42).endVertex();

        vc.vertex(mat, -halfWidth, 0.01F, 0.0F).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, -halfWidth + b, 0.01F, 0.0F).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, -halfWidth + b, 0.01F, -length).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, -halfWidth, 0.01F, -length).color(235, 28, 36, 225).endVertex();

        vc.vertex(mat, halfWidth - b, 0.01F, 0.0F).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, halfWidth, 0.01F, 0.0F).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, halfWidth, 0.01F, -length).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, halfWidth - b, 0.01F, -length).color(235, 28, 36, 225).endVertex();

        vc.vertex(mat, -halfWidth, 0.01F, -length + b).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat,  halfWidth, 0.01F, -length + b).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat,  halfWidth, 0.01F, -length).color(235, 28, 36, 225).endVertex();
        vc.vertex(mat, -halfWidth, 0.01F, -length).color(235, 28, 36, 225).endVertex();

        vc.vertex(mat, -halfWidth + b, 0.015F, 0.0F).color(255, 42, 48, 88).endVertex();
        vc.vertex(mat,  halfWidth - b, 0.015F, 0.0F).color(255, 42, 48, 88).endVertex();
        vc.vertex(mat,  halfWidth - b, 0.015F, -curL).color(255, 42, 48, 120).endVertex();
        vc.vertex(mat, -halfWidth + b, 0.015F, -curL).color(255, 42, 48, 120).endVertex();

        float leadZ = Math.max(0.0F, curL - b);
        vc.vertex(mat, -halfWidth + b, 0.025F, -leadZ).color(255, 85, 78, 210).endVertex();
        vc.vertex(mat,  halfWidth - b, 0.025F, -leadZ).color(255, 85, 78, 210).endVertex();
        vc.vertex(mat,  halfWidth - b, 0.025F, -curL).color(255, 85, 78, 210).endVertex();
        vc.vertex(mat, -halfWidth + b, 0.025F, -curL).color(255, 85, 78, 210).endVertex();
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
}
