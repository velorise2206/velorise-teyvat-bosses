package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisAnimations;
import com.velorise.teyvatbosses.client.model.AnemoHypostasisModel;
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

import java.util.HashMap;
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

    private static final class AnimSM {
        String lastClip = null;
        int lastEpoch = -1;
        float blendStartTick = -100.0F;
        float frozenEvalSec = 0.0F;
        boolean wasHitstop = false;
        boolean hasLast = false;
        int lastImpactEpoch = -1;
        int lastImpactStep = -1;
        final Map<String, BonePose> from = new HashMap<>();
        final Map<String, BonePose> last = new HashMap<>();
    }

    private final AnemoHypostasisModel<AnemoHypostasisEntity> model;
    private final Map<AnemoHypostasisEntity, AnimSM> stateMachines = new WeakHashMap<>();

    public AnemoHypostasisRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.025F;
        this.model = new AnemoHypostasisModel<>(context.bakeLayer(AnemoHypostasisModel.LAYER_LOCATION));
    }

    private static float wrapRad(float rad) {
        float twoPi = (float) (Math.PI * 2.0D);
        float r = rad % twoPi;
        if (r > Math.PI) r -= twoPi;
        if (r < -Math.PI) r += twoPi;
        return r;
    }

    private static float lerpAngle(float from, float to, float a) {
        return from + wrapRad(to - from) * a;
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
            if (sm.hasLast) {
                for (Map.Entry<String, BonePose> e : sm.last.entrySet()) {
                    sm.from.computeIfAbsent(e.getKey(), k -> new BonePose()).copyFrom(e.getValue());
                }
                sm.blendStartTick = liveTick;
            }
        }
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

        // Smooth shortest-arc Pose-Snapshot cross-fade
        float elapsed = liveTick - sm.blendStartTick;
        if (sm.hasLast && elapsed >= 0.0F && elapsed < BLEND_TICKS) {
            float rawA = Mth.clamp(elapsed / BLEND_TICKS, 0.0F, 1.0F);
            float alpha = rawA * rawA * (3.0F - 2.0F * rawA);
            for (String b : ALL_BONES) {
                ModelPart p = model.getBone(b);
                BonePose prev = sm.from.get(b);
                if (p == null || prev == null) continue;
                p.x = Mth.lerp(alpha, prev.x, p.x);
                p.y = Mth.lerp(alpha, prev.y, p.y);
                p.z = Mth.lerp(alpha, prev.z, p.z);
                p.xRot = lerpAngle(prev.xRot, p.xRot, alpha);
                p.yRot = lerpAngle(prev.yRot, p.yRot, alpha);
                p.zRot = lerpAngle(prev.zRot, p.zRot, alpha);
                p.xScale = Mth.lerp(alpha, prev.xScale, p.xScale);
                p.yScale = Mth.lerp(alpha, prev.yScale, p.yScale);
                p.zScale = Mth.lerp(alpha, prev.zScale, p.zScale);
            }
        }

        for (String b : ALL_BONES) {
            ModelPart p = model.getBone(b);
            if (p != null) {
                sm.last.computeIfAbsent(b, k -> new BonePose()).capture(p);
            }
        }
        sm.hasLast = true;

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

        // 3. Vacuum Pull Vortex Rings on arena floor
        if (anim == AnemoHypostasisEntity.ANIM_VACUUM_IMPLOSION && animTick >= 8.0F && animTick <= 76.0F) {
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.14D, 0.0D);
            Matrix4f m = poseStack.last().pose();
            for (int rIdx = 0; rIdx < 3; rIdx++) {
                float frac = 1.0F - (((liveTick * 0.055F) + rIdx / 3.0F) % 1.0F);
                float rad = 1.8F + frac * 10.5F;
                drawHorizontalRing(vc, m, rad - 0.25F, rad, 32, 115, 248, 222, (int) (145 * (1.0F - Math.abs(frac - 0.5F) * 1.6F)));
            }
            poseStack.popPose();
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
