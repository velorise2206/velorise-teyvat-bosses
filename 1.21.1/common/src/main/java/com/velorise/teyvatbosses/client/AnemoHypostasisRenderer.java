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
        int animTick = entity.getAnimTick();
        if (sm.lastEpoch != epoch) {
            sm.lastImpactStep = 0;
        }
        sm.lastClip = clip;
        sm.lastEpoch = epoch;

        // Unified AAA hitstop & shake + pixel Anemo VFX synced to exact server hit ticks & positions
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float aRad = bodyYaw * Mth.DEG_TO_RAD;
        net.minecraft.world.phys.Vec3 aFwd = new net.minecraft.world.phys.Vec3(-Mth.sin(aRad), 0.0D, Mth.cos(aRad));
        net.minecraft.world.phys.Vec3 ePos = entity.position();
        boolean p2 = entity.isPhase2();
        if (entity.getBossState() == AnemoHypostasisEntity.STATE_DEATH && animTick <= 2 && sm.lastImpactEpoch != epoch) {
            sm.lastImpactEpoch = epoch;
            BossCameraShake.triggerHitstop(ePos, 3, 0.54F, 44.0D);
        } else if ("awaken".equals(clip) && animTick >= 18 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            BossCameraShake.triggerAt(ePos, 0.45F, 42.0D);
            BossWorldVfxManager.spawnAnemoBurst(ePos.add(0.0D, 0.4D, 0.0D), 1.38F);
            BossWorldVfxManager.spawnFlash(ePos.add(0.0D, 1.8D, 0.0D), 0xA6FFF0, 4.2F, 8.8F, 7);
        } else if ("clap_slam".equals(clip) && animTick >= 37 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            net.minecraft.world.phys.Vec3 hitPos = ePos.add(0.0D, 0.35D, 0.0D);
            BossCameraShake.triggerHitstop(hitPos, 3, 0.58F, 44.0D);
            BossWorldVfxManager.spawnAnemoBurst(hitPos, 1.25F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.2D, bodyYaw + 90.0F, 125.0F, 82.0F, 0x42F0C8, 0xE6FFFA, 5.2F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.2D, bodyYaw - 90.0F, 125.0F, -82.0F, 0x42F0C8, 0xE6FFFA, 5.2F);
        } else if ("vacuum_implosion".equals(clip)) {
            if (animTick >= 69 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
                sm.lastImpactEpoch = epoch;
                sm.lastImpactStep = 1;
                BossCameraShake.triggerHitstop(ePos, 4, 0.68F, 48.0D);
                BossWorldVfxManager.spawnAnemoBurst(ePos, 1.48F);
                BossAtmosphereManager.pulse(ePos, 0x38E8C2, 0.36F, 68, 46.0D);
            } else if (animTick >= 87 && sm.lastImpactStep < 2) {
                sm.lastImpactStep = 2;
                BossCameraShake.triggerHitstop(ePos, 3, 0.62F, 48.0D);
                BossWorldVfxManager.spawnAnemoBurst(ePos, 1.65F);
            } else if (animTick >= 105 && sm.lastImpactStep < 3) {
                sm.lastImpactStep = 3;
                BossCameraShake.triggerHitstop(ePos, 3, 0.66F, 50.0D);
                BossWorldVfxManager.spawnAnemoBurst(ePos, 1.85F);
            }
        } else if ("pillar_eruption".equals(clip)) {
            int step = p2
                    ? (animTick >= 99 ? 4 : (animTick >= 75 ? 3 : (animTick >= 51 ? 2 : (animTick >= 27 ? 1 : 0))))
                    : (animTick >= 89 ? 3 : (animTick >= 59 ? 2 : (animTick >= 29 ? 1 : 0)));
            if (step > 0 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < step)) {
                sm.lastImpactEpoch = epoch;
                sm.lastImpactStep = step;
                net.minecraft.world.phys.Vec3 tp = entity.getTelegraphPos();
                BossCameraShake.triggerAt(tp, 0.48F, 42.0D);
                BossWorldVfxManager.spawnAnemoBurst(tp.add(0.0D, 0.25D, 0.0D), p2 ? 1.38F : 1.24F);
                BossWorldVfxManager.spawnFlash(tp.add(0.0D, 0.5D, 0.0D), 0x98FFEE, 3.2F, 7.6F, 7);
                BossWorldVfxManager.spawnShards(tp.add(0.0D, 0.6D, 0.0D), 0x72FFE0, 0xE6FFF8, 12, 0.34F, 0.68F, 18, false);
            }
        } else if ("butterfly_sweep".equals(clip)) {
            int step = animTick >= 65 ? 3 : (animTick >= 45 ? 2 : (animTick >= 25 ? 1 : 0));
            if (step > 0 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < step)) {
                sm.lastImpactEpoch = epoch;
                sm.lastImpactStep = step;
                net.minecraft.world.phys.Vec3 origin = ePos.add(aFwd.scale(-0.375D)).add(0.0D, 6.09D, 0.0D);
                BossCameraShake.triggerAt(origin, 0.34F, 36.0D);
                BossWorldVfxManager.spawnSlashVfx(ePos, 5.8D, bodyYaw, 130.0F, 22.0F, 0x52F2C8, 0xE6FFFA, 6.8F);
                BossWorldVfxManager.spawnSlashVfx(ePos, 5.8D, bodyYaw, 130.0F, -22.0F, 0x52F2C8, 0xE6FFFA, 6.8F);
                BossWorldVfxManager.spawnFlash(origin, 0x96FFEA, 2.8F, 6.4F, 6);
                BossWorldVfxManager.spawnShards(origin, 0x52F2C8, 0xD8FFF5, 10, 0.28F, 0.56F, 16, false);
            }
        } else if ("missile_circle".equals(clip) && animTick >= 36 && animTick <= 116) {
            int interval = p2 ? 11 : 16;
            int shotIdx = (animTick - 36) / interval + 1;
            if (sm.lastImpactEpoch != epoch || shotIdx > sm.lastImpactStep) {
                sm.lastImpactEpoch = epoch;
                sm.lastImpactStep = shotIdx;
                net.minecraft.world.phys.Vec3 muzzle = ePos.add(0.0D, 4.3D, 0.0D);
                BossWorldVfxManager.spawnFlash(muzzle, 0x8CFFE6, 1.9F, 4.0F, 5);
            }
        } else if ("palm_slam".equals(clip) && animTick >= 35 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            net.minecraft.world.phys.Vec3 hitPos = ePos.add(0.0D, 0.25D, 0.0D);
            BossCameraShake.triggerHitstop(hitPos, 3, 0.62F, 46.0D);
            BossWorldVfxManager.spawnAnemoBurst(hitPos, p2 ? 1.32F : 1.18F);
        } else if ("palm_slam".equals(clip) && p2 && animTick >= 49 && sm.lastImpactStep < 2) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 2;
            net.minecraft.world.phys.Vec3 hitPos = ePos.add(0.0D, 0.30D, 0.0D);
            BossCameraShake.triggerAt(hitPos, 0.50F, 44.0D);
            BossWorldVfxManager.spawnAnemoBurst(hitPos, 1.55F);
        } else if ("scissor_snap".equals(clip) && animTick >= 33 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            net.minecraft.world.phys.Vec3 strikePos = ePos.add(aFwd.scale(4.5D)).add(0.0D, 0.6D, 0.0D);
            BossCameraShake.triggerHitstop(strikePos, 3, 0.52F, 42.0D);
            BossWorldVfxManager.spawnAnemoBurst(strikePos, 1.05F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.45D, bodyYaw, 115.0F, -26.0F, 0x42F0C8, 0xE6FFFA, 6.8F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.45D, bodyYaw, -115.0F, 26.0F, 0x42F0C8, 0xE6FFFA, 6.8F);
            BossWorldVfxManager.spawnFlash(strikePos.add(0.0D, 1.85D, 0.0D), 0xE6FFFA, 4.4F, 8.0F, 5);
            BossWorldVfxManager.spawnShards(strikePos.add(0.0D, 1.85D, 0.0D), 0x42F0C8, 0xE6FFFA, 10, 0.30F, 0.56F, 14, false);
        } else if ("scissor_snap".equals(clip) && animTick >= 59 && sm.lastImpactStep < 2) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 2;
            net.minecraft.world.phys.Vec3 strikePos = ePos.add(aFwd.scale(4.5D)).add(0.0D, 0.6D, 0.0D);
            BossCameraShake.triggerHitstop(strikePos, 3, 0.56F, 44.0D);
            BossWorldVfxManager.spawnAnemoBurst(strikePos, 1.15F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.45D, bodyYaw, 115.0F, -26.0F, 0x42F0C8, 0xE6FFFA, 6.8F);
            BossWorldVfxManager.spawnSlashVfx(ePos, 2.45D, bodyYaw, -115.0F, 26.0F, 0x42F0C8, 0xE6FFFA, 6.8F);
            BossWorldVfxManager.spawnFlash(strikePos.add(0.0D, 1.85D, 0.0D), 0xE6FFFA, 4.8F, 8.6F, 5);
            BossWorldVfxManager.spawnShards(strikePos.add(0.0D, 1.85D, 0.0D), 0x42F0C8, 0xE6FFFA, 10, 0.32F, 0.58F, 14, false);
        } else if ("cyclone_drill".equals(clip) && animTick >= 43 && (sm.lastImpactEpoch != epoch || sm.lastImpactStep < 1)) {
            sm.lastImpactEpoch = epoch;
            sm.lastImpactStep = 1;
            BossCameraShake.triggerHitstop(ePos, 3, 0.52F, 44.0D);
            BossWorldVfxManager.spawnAnemoBurst(ePos, 1.15F);
        }

        // World-space VFX (Ground Telegraph Ring, Vacuum Vortex, Magic Circle, Butterfly Wing Glow)
        renderCombatVFX(entity, animTicksF, liveTick, partialTicks, poseStack, bufferSource);

        poseStack.pushPose();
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
                poseStack, bufferSource, packedLight, overlay, 0xFFFFFFFF, deathDissolve
        );

        // Pass 2: Full-bright glowing Anemo runes & luminous crystal core!
        float emScale = BossDeathDissolveHelper.emissiveScale(deathDissolve);
        if (emScale > 0.01F) {
            VertexConsumer emisVc = bufferSource.getBuffer(RenderType.eyes(EMISSIVE));
            int emColor = BossDeathDissolveHelper.scaleRgb(0xFFFFFFFF, emScale);
            model.renderToBuffer(poseStack, emisVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emColor);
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
            VertexConsumer runeVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RUNE_RING_TEX));
            float ms = 2.45F * radScale;
            GenshinVfxHelper.vfxVertex(runeVc, m, -ms, -ms, 0.0F, 0.0F, 1.0F, 120, 252, 224, (int) (205 * fade));
            GenshinVfxHelper.vfxVertex(runeVc, m,  ms, -ms, 0.0F, 1.0F, 1.0F, 120, 252, 224, (int) (205 * fade));
            GenshinVfxHelper.vfxVertex(runeVc, m,  ms,  ms, 0.0F, 1.0F, 0.0F, 210, 255, 246, (int) (220 * fade));
            GenshinVfxHelper.vfxVertex(runeVc, m, -ms,  ms, 0.0F, 0.0F, 0.0F, 210, 255, 246, (int) (220 * fade));
            boolean p2 = entity.isPhase2();
            int interval = p2 ? 11 : 16;
            if (animTick >= 36.0F && animTick <= 122.0F) {
                float sinceShot = (animTick - 36.0F) % interval;
                if (sinceShot >= 0.0F && sinceShot <= 6.0F) {
                    float fp = sinceShot / 6.0F;
                    float rs = (0.75F + fp * 1.45F) * radScale;
                    VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
                    GenshinVfxHelper.vfxVertex(ringVc, m, -rs, -rs, -0.05F, 0.0F, 1.0F, 185, 255, 242, (int) ((1.0F - fp) * 235.0F));
                    GenshinVfxHelper.vfxVertex(ringVc, m,  rs, -rs, -0.05F, 1.0F, 1.0F, 185, 255, 242, (int) ((1.0F - fp) * 235.0F));
                    GenshinVfxHelper.vfxVertex(ringVc, m,  rs,  rs, -0.05F, 1.0F, 0.0F, 185, 255, 242, (int) ((1.0F - fp) * 235.0F));
                    GenshinVfxHelper.vfxVertex(ringVc, m, -rs,  rs, -0.05F, 0.0F, 0.0F, 185, 255, 242, (int) ((1.0F - fp) * 235.0F));
                }
            }
            poseStack.popPose();
        }

        // 1b. Butterfly Sweep Wing-Halo Pulse Rings
        if (anim == AnemoHypostasisEntity.ANIM_BUTTERFLY_SWEEP && animTick >= 10.0F && animTick <= 74.0F) {
            float fade = animTick < 18.0F ? (animTick - 10.0F) / 8.0F
                    : (animTick > 66.0F ? Math.max(0.0F, (74.0F - animTick) / 8.0F) : 1.0F);
            float pulse = 0.88F + 0.16F * Mth.sin(liveTick * 0.45F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 5.8D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.translate(0.0D, 0.0D, 0.55D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(liveTick * 4.5F));
            Matrix4f bm = poseStack.last().pose();
            VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
            float hr = 2.6F * pulse;
            GenshinVfxHelper.vfxVertex(ringVc, bm, -hr, -hr, 0.0F, 0.0F, 1.0F, 110, 255, 224, (int) (180 * fade));
            GenshinVfxHelper.vfxVertex(ringVc, bm,  hr, -hr, 0.0F, 1.0F, 1.0F, 110, 255, 224, (int) (180 * fade));
            GenshinVfxHelper.vfxVertex(ringVc, bm,  hr,  hr, 0.0F, 1.0F, 0.0F, 215, 255, 246, (int) (195 * fade));
            GenshinVfxHelper.vfxVertex(ringVc, bm, -hr,  hr, 0.0F, 0.0F, 0.0F, 215, 255, 246, (int) (195 * fade));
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
            boolean p2 = entity.isPhase2();
            float[] beats = p2 ? new float[]{28.0F, 52.0F, 76.0F, 100.0F} : new float[]{30.0F, 60.0F, 90.0F};
            for (float b : beats) {
                float age = animTick - b;
                if (age >= 0.0F && age <= 12.0F) {
                    float pr = age / 12.0F;
                    float env = 1.0F - pr;
                    Vec3 tp = entity.getTelegraphPos();
                    double px = tp.x - Mth.lerp(partialTicks, entity.xo, entity.getX());
                    double py = tp.y - Mth.lerp(partialTicks, entity.yo, entity.getY());
                    double pz = tp.z - Mth.lerp(partialTicks, entity.zo, entity.getZ());
                    float rBase = p2 ? 3.5F : 3.0F;
                    VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, px, py + 0.14D, pz,
                            rBase * (0.45F + 0.65F * pr), rBase * (0.65F + 0.65F * pr), 1.65F * (1.0F - pr * 0.55F),
                            3.0F, pr * 0.45F, 120, 255, 228, (int) (env * 230.0F), 24);
                    // Rising UV-scrolling Anemo wind pillar at exact telegraph target
                    VertexConsumer streamVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_STREAM_TEX));
                    drawTexturedCylinder(poseStack, streamVc, px, py + 0.08D, pz, rBase * 0.42F, 5.2F * (1.0F - pr * 0.30F),
                            12, -liveTick * 0.14F, 115, 255, 228, (int) (env * 215.0F));
                    drawTexturedCylinder(poseStack, streamVc, px, py + 0.08D, pz, rBase * 0.22F, 5.8F * (1.0F - pr * 0.22F),
                            10, -liveTick * 0.22F, 225, 255, 248, (int) (env * 230.0F));
                    break;
                }
            }
        }

        // 2f. Tornado Storm Ascending Emerald Wind Vortex Ribbons & Gust Rings
        if (anim == AnemoHypostasisEntity.ANIM_TORNADO_STORM && animTick >= 18.0F && animTick <= 265.0F) {
            if (entity.tickCount % 30 == 0) {
                BossAtmosphereManager.pulse(entity.position(), 0x38E8C2, 0.34F, 60, 46.0D);
            }
            float fade = animTick < 34.0F ? (animTick - 18.0F) / 16.0F
                    : (animTick > 245.0F ? Math.max(0.0F, (265.0F - animTick) / 20.0F) : 1.0F);
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TeyvatBossesConstants.id("textures/vfx/vfx_ring_thin.png")));
            for (int ri = 0; ri < 4; ri++) {
                float baseAng = liveTick * 0.24F + ri * (Mth.PI * 0.5F);
                drawSpiralWindRibbon(vc, poseStack.last().pose(), baseAng, 2.4F, 4.8F, 0.8F, 7.6F, 18, 120, 255, 228, (int) (185 * fade));
            }
            for (int g = 0; g < 3; g++) {
                float frac = ((liveTick * 0.045F) + g / 3.0F) % 1.0F;
                float ry = 0.6F + frac * 6.8F;
                float rad = 2.6F + frac * 3.0F;
                poseStack.pushPose();
                poseStack.translate(0.0D, ry, 0.0D);
                drawHorizontalRing(vc, poseStack.last().pose(), rad - 0.28F, rad + 0.12F, 24, 145, 255, 236, (int) (175 * fade * (1.0F - Math.abs(frac - 0.5F) * 1.6F)));
                poseStack.popPose();
            }
        }

        // 2d. Cyclone Drill UV-Scrolling Conical Wind Sheath & Brake Nova Skirt
        if (anim == AnemoHypostasisEntity.ANIM_CYCLONE_DRILL) {
            if (animTick >= 22.0F && animTick <= 45.0F) {
                float fade = animTick < 26.0F ? (animTick - 22.0F) / 4.0F
                        : (animTick > 41.0F ? (45.0F - animTick) / 4.0F : 1.0F);
                VertexConsumer funVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_FUNNEL_TEX));
                poseStack.pushPose();
                poseStack.translate(0.0D, 2.15D, 0.0D);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                drawTexturedCone(poseStack.last().pose(), funVc, -2.6F, 2.8F, 0.35F, 2.65F, 16, liveTick * 0.18F,
                        110, 255, 228, (int) (200 * fade));
                drawTexturedCone(poseStack.last().pose(), funVc, -2.2F, 2.5F, 0.22F, 1.75F, 14, -liveTick * 0.26F,
                        220, 255, 248, (int) (185 * fade));
                poseStack.popPose();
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

        // 3. Vacuum Pull Vortex Rings + UV-Scrolling Suction Streams + Multi-Wave Explosive Skirts
        if (anim == AnemoHypostasisEntity.ANIM_VACUUM_IMPLOSION && animTick >= 8.0F && animTick <= 122.0F) {
            if (animTick <= 68.0F) {
                VertexConsumer ringVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RING_THIN_TEX));
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.14D, 0.0D);
                Matrix4f m = poseStack.last().pose();
                for (int rIdx = 0; rIdx < 3; rIdx++) {
                    float frac = 1.0F - (((liveTick * 0.055F) + rIdx / 3.0F) % 1.0F);
                    float rad = 1.8F + frac * 10.2F;
                    int ra = (int) (155 * (1.0F - Math.abs(frac - 0.5F) * 1.6F));
                    GenshinVfxHelper.drawTexturedFlatRing(ringVc, m, 0.02F * rIdx, rad, -liveTick * 0.12F + rIdx, 115, 248, 222, ra);
                }
                VertexConsumer streamVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_STREAM_TEX));
                for (int ri = 0; ri < 6; ri++) {
                    float ang = -liveTick * 0.16F + ri * (Mth.TWO_PI / 6.0F);
                    drawSpiralWindRibbon(streamVc, m, ang, 10.6F, 1.4F, 0.25F, 2.35F, 14, liveTick * 0.10F, 130, 255, 232, 185);
                }
                poseStack.popPose();
            }
            float[] waves = {68.0F, 86.0F, 104.0F};
            float[] rScales = {9.5F, 10.8F, 12.2F};
            for (int w = 0; w < waves.length; w++) {
                float age = animTick - waves[w];
                if (age >= 0.0F && age <= 16.0F) {
                    float pr = age / 16.0F;
                    VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
                    GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                            2.0F + pr * rScales[w], 3.0F + pr * (rScales[w] + 0.8F), 2.4F * (1.0F - pr * 0.65F),
                            4.0F, pr * 0.60F, 118, 255, 230, (int) ((1.0F - pr) * 240.0F), 32);
                }
            }
        }

        // 3b. Awaken Shockwave Skirt & Revival Sigil + Rising Wind Stream Column
        if (anim == AnemoHypostasisEntity.ANIM_AWAKEN && animTick >= 18.0F && animTick <= 36.0F) {
            float pr = (animTick - 18.0F) / 18.0F;
            VertexConsumer skirtVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.SHOCKWAVE_SKIRT_TEX));
            GenshinVfxHelper.drawTexturedShockwaveSkirt(poseStack, skirtVc, 0.0D, 0.14D, 0.0D,
                    1.6F + pr * 6.4F, 2.5F + pr * 7.0F, 1.9F * (1.0F - pr * 0.65F),
                    3.0F, pr * 0.50F, 120, 255, 230, (int) ((1.0F - pr) * 230.0F), 28);
        } else if (anim == AnemoHypostasisEntity.ANIM_REVIVAL) {
            VertexConsumer runeVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RUNE_RING_TEX));
            GenshinVfxHelper.drawTexturedFlatRing(runeVc, poseStack.last().pose(), 0.10F, 4.4F, liveTick * 0.05F, 115, 255, 224, 190);
            VertexConsumer streamVc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.ANEMO_STREAM_TEX));
            drawTexturedCylinder(poseStack, streamVc, 0.0D, 0.12D, 0.0D, 2.1F, 5.2F, 14, -liveTick * 0.08F, 115, 255, 228, 165);
        }

        // 4. Exposed Core DPS Halo on floor
        if (entity.isCoreExposed()) {
            VertexConsumer vc = bufferSource.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(GenshinVfxHelper.RUNE_RING_TEX));
            float p = 0.9F + 0.1F * Mth.sin(liveTick * 0.35F);
            GenshinVfxHelper.drawTexturedFlatRing(vc, poseStack.last().pose(), 0.12F, 1.85F * p, liveTick * 0.04F, 175, 255, 240, 175);
        }
    }

    private static void drawSpiralWindRibbon(VertexConsumer vc, Matrix4f mat, float baseAng, float rStart, float rEnd,
                                             float yStart, float yEnd, int segs, float uScroll, int r, int g, int b, int a) {
        if (a <= 4) return;
        float halfW = 0.28F;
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
            GenshinVfxHelper.vfxVertex(vc, mat, x0, y0 - halfW, z0, 0.0F, f0 + uScroll, r, g, b, al0 / 2);
            GenshinVfxHelper.vfxVertex(vc, mat, x0, y0 + halfW, z0, 1.0F, f0 + uScroll, r, g, b, al0);
            GenshinVfxHelper.vfxVertex(vc, mat, x1, y1 + halfW, z1, 1.0F, f1 + uScroll, r, g, b, al1);
            GenshinVfxHelper.vfxVertex(vc, mat, x1, y1 - halfW, z1, 0.0F, f1 + uScroll, r, g, b, al1 / 2);
        }
    }

    private static void drawTexturedCylinder(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                             float radius, float height, int segs, float vScroll, int r, int g, int b, int a) {
        if (a <= 4) return;
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segs; i++) {
            float u0 = (float) i / segs * 2.0F;
            float u1 = (float) (i + 1) / segs * 2.0F;
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;
            GenshinVfxHelper.vfxVertex(vc, mat, x0, 0.0F, z0, u0, 1.0F + vScroll, r, g, b, a);
            GenshinVfxHelper.vfxVertex(vc, mat, x1, 0.0F, z1, u1, 1.0F + vScroll, r, g, b, a);
            GenshinVfxHelper.vfxVertex(vc, mat, x1, height, z1, u1, vScroll, r, g, b, a / 3);
            GenshinVfxHelper.vfxVertex(vc, mat, x0, height, z0, u0, vScroll, r, g, b, a / 3);
        }
        poseStack.popPose();
    }

    private static void drawTexturedCone(Matrix4f mat, VertexConsumer vc, float y0, float y1, float r0, float r1,
                                         int segs, float vScroll, int r, int g, int b, int a) {
        if (a <= 4) return;
        for (int i = 0; i < segs; i++) {
            float u0 = (float) i / segs * 2.0F;
            float u1 = (float) (i + 1) / segs * 2.0F;
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * r0, y0, s0 * r0, u0, vScroll, r, g, b, a);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * r0, y0, s1 * r0, u1, vScroll, r, g, b, a);
            GenshinVfxHelper.vfxVertex(vc, mat, c1 * r1, y1, s1 * r1, u1, 1.0F + vScroll, r, g, b, a / 3);
            GenshinVfxHelper.vfxVertex(vc, mat, c0 * r1, y1, s0 * r1, u0, 1.0F + vScroll, r, g, b, a / 3);
        }
    }

    private static void drawSpiralWindRibbon(VertexConsumer vc, Matrix4f mat, float baseAng, float rStart, float rEnd,
                                             float yStart, float yEnd, int segs, int r, int g, int b, int a) {
        drawSpiralWindRibbon(vc, mat, baseAng, rStart, rEnd, yStart, yEnd, segs, 0.0F, r, g, b, a);
    }

    private static void drawHorizontalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        GenshinVfxHelper.drawTexturedFlatRing(vc, mat, 0.0F, rOut, 0.0F, r, g, b, a);
    }

    private static void drawVerticalRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, int r, int g, int b, int a) {
        if (a <= 2) return;
        int ov = OverlayTexture.NO_OVERLAY;
        int lt = LightTexture.FULL_BRIGHT;
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            double a0 = (Math.PI * 2.0D * i) / segs;
            double a1 = (Math.PI * 2.0D * (i + 1)) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vc.addVertex(mat, c0 * rIn, s0 * rIn, 0.0F).setColor(r, g, b, a).setUv(f0, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, 0.0F, 1.0F);
            vc.addVertex(mat, c0 * rOut, s0 * rOut, 0.0F).setColor(r, g, b, a).setUv(f0, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 0.0F, 1.0F);
            vc.addVertex(mat, c1 * rOut, s1 * rOut, 0.0F).setColor(r, g, b, a).setUv(f1, 0.0F).setOverlay(ov).setLight(lt).setNormal(0.0F, 0.0F, 1.0F);
            vc.addVertex(mat, c1 * rIn, s1 * rIn, 0.0F).setColor(r, g, b, a).setUv(f1, 0.5F).setOverlay(ov).setLight(lt).setNormal(0.0F, 0.0F, 1.0F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AnemoHypostasisEntity entity) {
        return TEXTURE;
    }
}
