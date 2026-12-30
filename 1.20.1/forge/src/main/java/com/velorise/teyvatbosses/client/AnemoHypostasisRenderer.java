package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisAnimations;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.entity.AnemoHypostasisEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Genshin-accurate renderer for Anemo Hypostasis (Beth) with:
 * - Pose-Snapshot 8-tick cross-fade animation blending (zero 1-frame snaps)
 * - Dual-pass Diffuse + Emissive Rune Glow rendering
 * - 3D Magic Circle Mandala, Ground Eruption Telegraph Ring, Vacuum Vortex & Exposed Core Halo
 * - Automatic looping Anemo Hypostasis combat boss music
 */
public class AnemoHypostasisRenderer extends EntityRenderer<AnemoHypostasisEntity> {
    private static final ResourceLocation TEXTURE = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis.png");
    private static final ResourceLocation EMISSIVE = TeyvatBossesConstants.id("textures/entity/anemo_hypostasis_emissive.png");
    private static final ResourceLocation MUSIC_ID = TeyvatBossesConstants.id("music.anemo_hypostasis_theme");

    private static final float RENDER_SCALE = 1.875F;
    private static final float BLEND_TICKS = 7.0F;

    private static final String[] ALL_BONES = {
            "root", "body_pivot", "core_group", "core_frame", "shell_ring",
            "shell_0", "shell_1", "shell_2", "shell_3", "shell_4", "shell_5", "shell_6", "shell_7",
            "mini_0", "mini_1", "mini_2", "mini_3"
    };

    private static final class AnimSM {
        String lastClip = null;
        int lastEpoch = -1;
        float blendStartTick = -100.0F;
        float frozenEvalSec = 0.0F;
        float lastLiveSec = 0.0F;
        boolean wasHitstop = false;
        int lastImpactEpoch = -1;
        int lastImpactStep = -1;
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final SmoothPoseBlender.IntermittentTrigger idleVar = new SmoothPoseBlender.IntermittentTrigger(3.5F, 7.2F, 1.25F, 2);
    }

    private final AnemoHypostasisModel<AnemoHypostasisEntity> model;
    private final Map<AnemoHypostasisEntity, AnimSM> stateMachines = new WeakHashMap<>();

    public AnemoHypostasisRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.025F;
        this.model = new AnemoHypostasisModel<>(context.bakeLayer(AnemoHypostasisModel.LAYER_LOCATION));
    }

    @Override
    public void render(
            AnemoHypostasisEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float liveTick = entity.tickCount + partialTicks;
        float animTicksF = entity.getAnimTick() + partialTicks;
        float sec = animTicksF / 20.0F;
        float liveSec = liveTick / 20.0F;
        String clip = entity.getCurrentAnimName();
        int epoch = entity.getAnimEpoch();

        AnimSM sm = stateMachines.computeIfAbsent(entity, k -> new AnimSM());
        updateBossMusic(entity, sm);

        if (sm.lastClip != null && (!sm.lastClip.equals(clip) || sm.lastEpoch != epoch)) {
            sm.poseBlender.captureSnapshot(ALL_BONES, model::getBone);
            sm.blendStartTick = liveTick;
        }
        float dtSec = Mth.clamp(liveSec - sm.lastLiveSec, 0.0F, 0.1F);
        sm.lastLiveSec = liveSec;
        if (sm.lastEpoch != epoch) {
            sm.lastImpactStep = -1;
        }
        sm.lastClip = clip;
        sm.lastEpoch = epoch;

        // Unified AAA hitstop & shake synced to exact crushing impact frames of Beth's clap, vacuum detonation, & pillar slams
        if (entity.getBossState() == AnemoHypostasisEntity.STATE_DEATH && entity.getAnimTick() <= 2 && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.48F, 42.0D);
        } else if ("clap_slam".equals(clip) && sec >= 1.84F && sec <= 1.98F && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.54F, 44.0D);
        } else if ("vacuum_implosion".equals(clip) && sec >= 3.42F && sec <= 3.58F && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerHitstop(entity.position(), 4, 0.62F, 48.0D);
        } else if ("pillar_eruption".equals(clip) && sec >= 0.96F && sec <= 1.12F && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerAt(entity.position(), 0.36F, 38.0D);
        } else if ("palm_slam".equals(clip) && sec >= 1.76F && sec <= 1.90F && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.58F, 46.0D);
        } else if ("palm_slam".equals(clip) && entity.isPhase2() && sec >= 2.46F && sec <= 2.60F && sm.lastImpactStep < 2) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 2;
            BossCameraShake.triggerAt(entity.position(), 0.42F, 42.0D);
        } else if ("scissor_snap".equals(clip) && sec >= 1.66F && sec <= 1.78F && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.48F, 42.0D);
        } else if ("scissor_snap".equals(clip) && sec >= 2.96F && sec <= 3.08F && sm.lastImpactStep < 2) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 2;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.52F, 44.0D);
        } else if ("cyclone_drill".equals(clip) && sec >= 2.16F && sec <= 2.30F && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            BossCameraShake.triggerHitstop(entity.position(), 3, 0.46F, 44.0D);
        }

        // World-space VFX (Ground Telegraph Ring, Vacuum Vortex, Magic Circle, Butterfly Wing Glow)
        renderCombatVFX(entity, animTicksF, liveTick, partialTicks, poseStack, bufferSource);

        poseStack.pushPose();
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-RENDER_SCALE, -RENDER_SCALE, RENDER_SCALE);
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
        AnemoHypostasisAnimations.apply(model, clip, evalSec, liveSec);

        // Intermittent ambient idle variation (v0: radial shell breath expansion, v1: harmonic ring tilt)
        float idleVarW = sm.idleVar.step(dtSec, "idle".equals(clip));
        if (idleVarW > 0.005F) {
            if (sm.idleVar.getVariant() == 0) {
                for (int i = 0; i < 8; i++) {
                    ModelPart sh = model.getBone("shell_" + i);
                    if (sh != null) {
                        sh.x *= 1.0F + 0.14F * idleVarW;
                        sh.z *= 1.0F + 0.14F * idleVarW;
                    }
                }
            } else {
                ModelPart sr = model.getBone("shell_ring");
                if (sr != null) {
                    sr.xRot += idleVarW * 0.22F;
                    sr.zRot += idleVarW * 0.18F;
                }
            }
        }

        // Smooth C2-quintic shortest-arc cross-fade via shared SmoothPoseBlender
        float elapsed = liveTick - sm.blendStartTick;
        if (sm.poseBlender.hasSnapshot() && elapsed >= 0.0F) {
            sm.poseBlender.blendFromSnapshot(ALL_BONES, model::getBone, Mth.clamp(elapsed / BLEND_TICKS, 0.0F, 1.0F));
        }
        sm.poseBlender.recordRenderedPose(ALL_BONES, model::getBone);

        float deathElapsed = Math.max(entity.deathTime, entity.getAnimTick()) + partialTicks;
        float deathDissolve = (entity.getBossState() == AnemoHypostasisEntity.STATE_DEATH || entity.deathTime > 0)
                ? BossDeathDissolveHelper.computeProgress(deathElapsed, 10.0F, 42.0F)
                : 0.0F;
        if (deathDissolve > 0.0F) {
            BossDeathDissolveHelper.tickClientParticles(entity, deathDissolve, 0x68F2C8);
        }
        int overlay = (deathDissolve > 0.08F)
                ? OverlayTexture.NO_OVERLAY
                : OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
        // Pass 1: Solid dark-slate carved stone cubes + core
        BossDeathDissolveHelper.renderModel(
                model, TEXTURE, RenderType.entityCutoutNoCull(TEXTURE),
                poseStack, bufferSource, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F, deathDissolve
        );

        // Pass 2: Full-bright glowing Anemo runes & luminous crystal core!
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            float sc = Mth.clamp(emScale, 0.0F, 1.0F);
            VertexConsumer emisVc = bufferSource.getBuffer(RenderType.eyes(EMISSIVE));
            model.renderToBuffer(poseStack, emisVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, sc, sc, sc, 1.0F);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static void updateBossMusic(AnemoHypostasisEntity entity, AnimSM sm) {
        int st = entity.getBossState();
        boolean active = entity.isAlive() && entity.hasActiveCombatTarget() && st != AnemoHypostasisEntity.STATE_DORMANT && st != AnemoHypostasisEntity.STATE_AWAKEN && st != AnemoHypostasisEntity.STATE_DEATH;
        BossMusicManager.update(entity, MUSIC_ID, active, () -> entity.hasActiveCombatTarget() && entity.getBossState() != AnemoHypostasisEntity.STATE_DORMANT && entity.getBossState() != AnemoHypostasisEntity.STATE_AWAKEN && entity.getBossState() != AnemoHypostasisEntity.STATE_DEATH);
    }

    private static void renderCombatVFX(
            AnemoHypostasisEntity entity,
            float animTick,
            float liveTick,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        int anim = entity.getAnimId();
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);

        // 1. Magic Circle Mandala inside the 8-cube ring during Missile Volley!
        if (anim == AnemoHypostasisEntity.ANIM_MISSILE_CIRCLE && animTick >= 10.0F && animTick <= 132.0F) {
            float fade = animTick < 22.0F ? (animTick - 10.0F) / 12.0F
                    : (animTick > 120.0F ? Math.max(0.0F, (132.0F - animTick) / 12.0F) : 1.0F);
            float sec = animTick / 20.0F;
            float enterRaw = Mth.clamp(sec / 0.9F, 0.0F, 1.0F);
            float enter = enterRaw * enterRaw * (3.0F - 2.0F * enterRaw);
            double bodyYModel = Mth.lerp(enter, -28.0F, -48.0F) + Mth.sin(sec * 2.5F) * 1.5F;
            double mandalaY = (-bodyYModel) * (RENDER_SCALE / 16.0D);
            float radScale = Mth.lerp(enter, 0.60F, 1.0F);
            poseStack.pushPose();
            poseStack.translate(0.0D, mandalaY, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.translate(0.0D, 0.0D, -10.0D * (RENDER_SCALE / 16.0D));
            poseStack.mulPose(Axis.ZP.rotationDegrees(liveTick * 3.0F));
            Matrix4f m = poseStack.last().pose();
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
            drawVerticalRing(vc, m, 1.85F * radScale, 2.08F * radScale, 28, 120, 252, 224, (int) (185 * fade));
            drawVerticalRing(vc, m, 1.15F * radScale, 1.30F * radScale, 24, 210, 255, 246, (int) (165 * fade));
            poseStack.popPose();
        }

        // 2. Unified Red Ground Telegraphs (Pillar Eruption, Palm Slam, Scissor Snap, Cyclone Drill)
        if (entity.isTelegraphActive()) {
            Vec3 tp = entity.getTelegraphPos();
            double rx = tp.x - Mth.lerp(partialTicks, entity.xo, entity.getX());
            double ry = tp.y - Mth.lerp(partialTicks, entity.yo, entity.getY()) + 0.04D;
            double rz = tp.z - Mth.lerp(partialTicks, entity.zo, entity.getZ());
            float tF = entity.getAnimTick() + partialTicks;
            boolean p2 = entity.isPhase2();
            float outerR = 3.25F;
            float prog = 0.0F;
            if (anim == AnemoHypostasisEntity.ANIM_PILLAR_ERUPTION) {
                outerR = p2 ? 3.7F : 3.2F;
                if (p2) {
                    prog = tF < 32.0F ? Mth.clamp((tF - 12.0F) / 16.0F, 0.0F, 1.0F)
                            : (tF < 56.0F ? Mth.clamp((tF - 36.0F) / 16.0F, 0.0F, 1.0F)
                            : (tF < 80.0F ? Mth.clamp((tF - 60.0F) / 16.0F, 0.0F, 1.0F)
                            : Mth.clamp((tF - 84.0F) / 16.0F, 0.0F, 1.0F)));
                } else {
                    prog = (tF < 36.0F) ? Mth.clamp((tF - 12.0F) / 18.0F, 0.0F, 1.0F)
                            : (tF < 66.0F ? Mth.clamp((tF - 42.0F) / 18.0F, 0.0F, 1.0F)
                            : Mth.clamp((tF - 72.0F) / 18.0F, 0.0F, 1.0F));
                }
            } else if (anim == AnemoHypostasisEntity.ANIM_PALM_SLAM) {
                outerR = p2 ? 6.0F : 5.2F;
                prog = Mth.clamp((tF - 18.0F) / 18.0F, 0.0F, 1.0F);
            } else if (anim == AnemoHypostasisEntity.ANIM_SCISSOR_SNAP) {
                outerR = p2 ? 5.2F : 4.6F;
                prog = (tF < 42.0F) ? Mth.clamp((tF - 20.0F) / 14.0F, 0.0F, 1.0F)
                        : Mth.clamp((tF - 48.0F) / 12.0F, 0.0F, 1.0F);
            } else if (anim == AnemoHypostasisEntity.ANIM_CYCLONE_DRILL) {
                outerR = p2 ? 6.2F : 4.5F;
                prog = Mth.clamp((tF - 10.0F) / 16.0F, 0.0F, 1.0F);
            }
            GenshinVfxHelper.drawTelegraphCircle(poseStack, bufferSource, rx, ry, rz, outerR, prog);
        }

        // 2b. Palm Slam Impact Shockwave Skirts
        if (anim == AnemoHypostasisEntity.ANIM_PALM_SLAM) {
            boolean p2 = entity.isPhase2();
            if (animTick >= 36.0F && animTick <= 56.0F) {
                float pr = (animTick - 36.0F) / 20.0F;
                float rMax = p2 ? 6.6F : 5.6F;
                VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.12D, 0.0D,
                        rMax * (0.28F + 0.72F * pr), rMax * (0.42F + 0.68F * pr), 1.65F * (1.0F - pr * 0.75F),
                        3.0F, pr * 0.45F, 110, 252, 224, (int) ((1.0F - pr) * 230.0F), 30);
            }
            if (p2 && animTick >= 50.0F && animTick <= 70.0F) {
                float pr = (animTick - 50.0F) / 20.0F;
                float rCur = 4.2F + 5.0F * pr;
                VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.15D, 0.0D,
                        rCur, rCur + 1.0F, 1.35F * (1.0F - pr * 0.70F),
                        4.0F, -pr * 0.55F, 175, 255, 240, (int) ((1.0F - pr) * 215.0F), 25);
            }
        }

        // 2c. Scissor Snap Twin Crossing Turquoise Wind X-Slashes
        if (anim == AnemoHypostasisEntity.ANIM_SCISSOR_SNAP) {
            boolean snip1 = animTick >= 32.0F && animTick <= 44.0F;
            boolean snip2 = animTick >= 58.0F && animTick <= 70.0F;
            if (snip1 || snip2) {
                float pr = snip1 ? (animTick - 32.0F) / 12.0F : (animTick - 58.0F) / 12.0F;
                float env = GenshinVfxHelper.slashEnvelope(pr);
                float rad = entity.isPhase2() ? 7.6F : 6.8F;
                VertexConsumer slashVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SLASH_EROSION_TEX));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(poseStack, slashVc, pr, bodyYaw, 2.46D, rad, 1.85F, 145.0F, 2.5F, 0.0F,
                        4, 2, pr * 0.35F, 110, 255, 226, (int) (225 * env));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(poseStack, slashVc, pr, bodyYaw, 2.46D, rad, 1.85F, 145.0F, -2.5F, 0.0F,
                        4, 2, pr * 0.35F, 110, 255, 226, (int) (225 * env));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(poseStack, slashVc, pr, bodyYaw, 2.46D, rad * 0.96F, 0.92F, 130.0F, 0.0F, 0.0F,
                        4, 2, pr * 0.45F, 215, 255, 248, (int) (240 * env));
                GenshinVfxHelper.drawTexturedTiltedSlashArc(poseStack, slashVc, pr, bodyYaw, 2.46D, rad * 0.96F, 0.92F, 130.0F, 0.0F, 0.0F,
                        4, 2, pr * 0.45F, 215, 255, 248, (int) (240 * env));
                // Center impact starburst flare at exact scissor crossing
                VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.46D, 0.0D,
                        2.6F * (0.65F + 0.55F * env), liveTick * 12.0F, 215, 255, 245, (int) (235 * env));
            }
        }

        // 2e. Clap Slam & Pillar Eruption Textured Shockwave Skirts & Impact Flares
        if (anim == AnemoHypostasisEntity.ANIM_CLAP_SLAM && animTick >= 37.0F && animTick <= 54.0F) {
            float pr = (animTick - 37.0F) / 17.0F;
            float env = 1.0F - pr;
            VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                    1.8F + pr * 5.8F, 2.6F + pr * 6.4F, 2.2F * (1.0F - pr * 0.65F),
                    3.0F, pr * 0.55F, 128, 255, 232, (int) (env * 235.0F), 28);
            VertexConsumer flareVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
            GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.2D, 0.0D,
                    3.6F * (1.0F - pr * 0.45F), liveTick * 16.0F, 224, 255, 248, (int) (env * 245.0F));
        } else if (anim == AnemoHypostasisEntity.ANIM_PILLAR_ERUPTION) {
            float beatPhase = (animTick / 20.0F) % 1.35F;
            if (beatPhase >= 0.96F && beatPhase <= 1.28F) {
                float pr = (beatPhase - 0.96F) / 0.32F;
                VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                        1.4F + pr * 4.4F, 2.1F + pr * 4.9F, 1.4F * (1.0F - pr * 0.70F),
                        3.0F, pr * 0.45F, 120, 255, 228, (int) ((1.0F - pr) * 220.0F), 24);
            }
        }

        // 2f. Tornado Storm Ascending Emerald Wind Vortex Ribbons & Gust Rings
        if (anim == AnemoHypostasisEntity.ANIM_TORNADO_STORM && animTick >= 18.0F && animTick <= 265.0F) {
            float fade = animTick < 34.0F ? (animTick - 18.0F) / 16.0F
                    : (animTick > 245.0F ? Math.max(0.0F, (265.0F - animTick) / 20.0F) : 1.0F);
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
            for (int ri = 0; ri < 4; ri++) {
                float baseAng = liveTick * 0.24F + ri * (Mth.PI * 0.5F);
                drawSpiralWindRibbon(vc, poseStack.last().pose(), baseAng, 2.4F, 4.8F, 0.8F, 7.6F, 18, 120, 255, 228, (int) (175 * fade));
            }
            for (int g = 0; g < 3; g++) {
                float frac = ((liveTick * 0.045F) + g / 3.0F) % 1.0F;
                float ry = 0.6F + frac * 6.8F;
                float rad = 2.6F + frac * 3.0F;
                poseStack.pushPose();
                poseStack.translate(0.0D, ry, 0.0D);
                drawHorizontalRing(vc, poseStack.last().pose(), rad - 0.22F, rad, 24, 145, 255, 236, (int) (155 * fade * (1.0F - Math.abs(frac - 0.5F) * 1.6F)));
                poseStack.popPose();
            }
        }

        // 2d. Cyclone Drill Wind-Tunnel Rings & Brake Nova Skirt
        if (anim == AnemoHypostasisEntity.ANIM_CYCLONE_DRILL) {
            if (animTick >= 24.0F && animTick <= 46.0F) {
                VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
                for (int rIdx = 0; rIdx < 3; rIdx++) {
                    float stream = ((liveTick * 0.16F) + rIdx / 3.0F) % 1.0F;
                    float zOff = 2.8F - stream * 5.8F;
                    float rad = 1.65F + stream * 2.15F;
                    poseStack.pushPose();
                    poseStack.translate(0.0D, 2.15D, 0.0D);
                    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
                    poseStack.translate(0.0D, 0.0D, zOff);
                    Matrix4f m = poseStack.last().pose();
                    drawVerticalRing(vc, m, rad - 0.24F, rad, 28, 135, 255, 232, (int) ((1.0F - Math.abs(stream - 0.5F) * 1.8F) * 185.0F));
                    poseStack.popPose();
                }
            }
            if (animTick >= 44.0F && animTick <= 64.0F) {
                float pr = (animTick - 44.0F) / 20.0F;
                float rMax = entity.isPhase2() ? 6.6F : 4.8F;
                VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                        rMax * (0.30F + 0.70F * pr), rMax * (0.48F + 0.65F * pr), 1.85F * (1.0F - pr * 0.72F),
                        3.0F, pr * 0.55F, 120, 255, 228, (int) ((1.0F - pr) * 230.0F), 28);
            }
        }

        // 3. Vacuum Pull Vortex Rings + 6 Spiraling Inward Wind Ribbons + Explosive Emerald Skirt
        if (anim == AnemoHypostasisEntity.ANIM_VACUUM_IMPLOSION && animTick >= 8.0F && animTick <= 84.0F) {
            if (animTick <= 68.0F) {
                VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.14D, 0.0D);
                Matrix4f m = poseStack.last().pose();
                for (int rIdx = 0; rIdx < 3; rIdx++) {
                    float frac = 1.0F - (((liveTick * 0.055F) + rIdx / 3.0F) % 1.0F);
                    float rad = 1.8F + frac * 10.5F;
                    drawHorizontalRing(vc, m, rad - 0.25F, rad, 32, 115, 248, 222, (int) (145 * (1.0F - Math.abs(frac - 0.5F) * 1.6F)));
                }
                for (int ri = 0; ri < 6; ri++) {
                    float ang = -liveTick * 0.22F + ri * (Mth.TWO_PI / 6.0F);
                    drawSpiralWindRibbon(vc, m, ang, 10.6F, 1.4F, 0.18F, 2.35F, 16, 130, 255, 232, 165);
                }
                poseStack.popPose();
            } else {
                float pr = (animTick - 68.0F) / 16.0F;
                VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                        2.0F + pr * 9.5F, 3.0F + pr * 10.2F, 2.4F * (1.0F - pr * 0.65F),
                        4.0F, pr * 0.60F, 118, 255, 230, (int) ((1.0F - pr) * 240.0F), 32);
            }
        }

        // 4. Exposed Core DPS Halo on floor
        if (entity.isCoreExposed()) {
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.12D, 0.0D);
            Matrix4f m = poseStack.last().pose();
            float p = 0.9F + 0.1F * Mth.sin(liveTick * 0.35F);
            drawHorizontalRing(vc, m, 1.35F * p, 1.65F * p, 24, 175, 255, 240, 150);
            poseStack.popPose();
        }
    }

    private static void drawSpiralWindRibbon(VertexConsumer vc, Matrix4f mat, float baseAng, float rStart, float rEnd,
                                             float yStart, float yEnd, int segs, int r, int g, int b, int a) {
        if (a <= 4) return;
        float halfW = 0.22F;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float ang0 = baseAng + f0 * 2.2F;
            float ang1 = baseAng + f1 * 2.2F;
            float rad0 = Mth.lerp(f0, rStart, rEnd);
            float rad1 = Mth.lerp(f1, rStart, rEnd);
            float y0 = Mth.lerp(f0, yStart, yEnd);
            float y1 = Mth.lerp(f1, yStart, yEnd);
            float x0 = Mth.cos(ang0) * rad0, z0 = Mth.sin(ang0) * rad0;
            float x1 = Mth.cos(ang1) * rad1, z1 = Mth.sin(ang1) * rad1;
            int al0 = (int) (a * Mth.sin(f0 * Mth.PI));
            int al1 = (int) (a * Mth.sin(f1 * Mth.PI));
            vc.vertex(mat, x0, y0 - halfW, z0).color(r, g, b, al0 / 3).endVertex();
            vc.vertex(mat, x0, y0 + halfW, z0).color(r, g, b, al0).endVertex();
            vc.vertex(mat, x1, y1 + halfW, z1).color(r, g, b, al1).endVertex();
            vc.vertex(mat, x1, y1 - halfW, z1).color(r, g, b, al1 / 3).endVertex();
        }
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vc.vertex(mat, c0 * rIn, 0.0F, s0 * rIn).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, 0.0F, s0 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, 0.0F, s1 * rOut).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, 0.0F, s1 * rIn).color(r, g, b, a).endVertex();
        }
    }

    private static void drawVerticalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        if (a <= 2) return;
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vc.vertex(mat, c0 * rIn, s0 * rIn, 0.0F).color(r, g, b, a).endVertex();
            vc.vertex(mat, c0 * rOut, s0 * rOut, 0.0F).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rOut, s1 * rOut, 0.0F).color(r, g, b, a).endVertex();
            vc.vertex(mat, c1 * rIn, s1 * rIn, 0.0F).color(r, g, b, a).endVertex();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AnemoHypostasisEntity entity) {
        return TEXTURE;
    }
}
