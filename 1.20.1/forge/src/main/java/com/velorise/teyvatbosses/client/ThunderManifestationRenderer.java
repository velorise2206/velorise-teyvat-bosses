package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #8 {@link ThunderManifestationEntity} with 17 synchronized Blockbench clips,
 * dual-layer Electro crescent slashes, procedural jagged lightning webs, nested Dormant dome,
 * Dive Bomb comet cone/sphere, Lock-On Mark, and death spiral ribbons.
 */
public class ThunderManifestationRenderer extends EntityRenderer<ThunderManifestationEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation_emissive.png");
    private static final ResourceLocation STRIKE_PILLAR_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_strike_pillar.png");
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.thunder_manifestation_theme");

    private static final float DEFAULT_BLEND_SEC = 0.22F;

    private static final class BlendState {
        final SmoothPoseBlender poseBlender = new SmoothPoseBlender();
        final SmoothPoseBlender.SpringChannel wingLagSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel wingSweepSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel tailLagSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel headYawSpring = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel headPitchSpring = new SmoothPoseBlender.SpringChannel();
        String curClip;
        float blendStartSec;
        float blendDurationSec = DEFAULT_BLEND_SEC;
        float lastClientSec;
        float lastBodyYaw;
        boolean hasLastYaw;
        float smoothTilt;
        float clipTimeSec;
        int lastAnimState = -1;
        int lastShakeState = -1;
        int lastShakeTick = -1;
    }

    private static float resolveBlendDuration(int fromState, int toState) {
        if (toState == ThunderManifestationEntity.STATE_BLINK
                || toState == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) {
            return 0.10F;
        }
        if (toState == ThunderManifestationEntity.STATE_HOVER_IDLE
                || toState == ThunderManifestationEntity.STATE_DORMANT) {
            return (fromState == ThunderManifestationEntity.STATE_BLINK) ? 0.16F : 0.32F;
        }
        if (toState == ThunderManifestationEntity.STATE_WAKE_UP) {
            return 0.18F;
        }
        return (fromState == ThunderManifestationEntity.STATE_HOVER_IDLE) ? 0.13F : 0.16F;
    }

    private static float resolveHeadLookWeight(int animState) {
        return switch (animState) {
            case ThunderManifestationEntity.STATE_HOVER_IDLE -> 1.0F;
            case ThunderManifestationEntity.STATE_LIGHTNING_PROBES,
                 ThunderManifestationEntity.STATE_PROBE_ACTIVATE,
                 ThunderManifestationEntity.STATE_WALLS_OF_LIGHTNING,
                 ThunderManifestationEntity.STATE_HOMING_CAGE_CAST,
                 ThunderManifestationEntity.STATE_SUNDERING_PLUMES -> 0.55F;
            case ThunderManifestationEntity.STATE_WINGSLASH_LEFT,
                 ThunderManifestationEntity.STATE_WINGSLASH_RIGHT,
                 ThunderManifestationEntity.STATE_GROUND_REPULSE,
                 ThunderManifestationEntity.STATE_LOCK_ON_ROAR -> 0.30F;
            default -> 0.0F;
        };
    }

    private static float resolveSecondaryWeight(int animState) {
        return switch (animState) {
            case ThunderManifestationEntity.STATE_HOVER_IDLE -> 1.0F;
            case ThunderManifestationEntity.STATE_DEATH_COLLAPSE,
                 ThunderManifestationEntity.STATE_DORMANT -> 0.0F;
            case ThunderManifestationEntity.STATE_SLICING_STORM,
                 ThunderManifestationEntity.STATE_DIVE_BOMB,
                 ThunderManifestationEntity.STATE_GROUND_REPULSE -> 0.35F;
            default -> 0.65F;
        };
    }

    private final Map<ThunderManifestationEntity, BlendState> blendStates = new WeakHashMap<>();
    private final ThunderManifestationModel<ThunderManifestationEntity> bodyModel;
    private final ThunderManifestationModel<ThunderManifestationEntity> emissiveModel;

    public ThunderManifestationRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION));
        this.emissiveModel = new ThunderManifestationModel<>(ctx.bakeLayer(ThunderManifestationModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 3.2F;
    }

    @Override
    public ResourceLocation getTextureLocation(ThunderManifestationEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(ThunderManifestationEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean musicActive = entity.isAlive()
                && entity.hasCombatTarget()
                && entity.getAnimState() != ThunderManifestationEntity.STATE_DORMANT
                && entity.getAnimState() != ThunderManifestationEntity.STATE_DEATH_COLLAPSE;
        BossMusicManager.update(entity, BOSS_MUSIC_ID, musicActive,
                () -> entity.isAlive()
                        && entity.hasCombatTarget()
                        && entity.getAnimState() != ThunderManifestationEntity.STATE_DORMANT
                        && entity.getAnimState() != ThunderManifestationEntity.STATE_DEATH_COLLAPSE);

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();
        float stateTicks = entity.getStateTicks() + partialTicks;

        String targetClip = entity.getActiveAnimationClip();
        BlendState bst = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClip;
            b.blendStartSec = clientSec - DEFAULT_BLEND_SEC;
            b.blendDurationSec = DEFAULT_BLEND_SEC;
            b.lastClientSec = clientSec;
            b.lastBodyYaw = bodyYaw;
            b.hasLastYaw = true;
            b.lastAnimState = animState;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        int prevAnimState = bst.lastAnimState;
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }
        boolean isLoopClip = (animState == ThunderManifestationEntity.STATE_HOVER_IDLE
                || animState == ThunderManifestationEntity.STATE_DORMANT);
        float stateSec = isLoopClip ? clientSec : bst.clipTimeSec;

        double hSpd = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        double vSpd = entity.getY() - entity.yo;
        float yawDelta = bst.hasLastYaw ? Mth.wrapDegrees(bodyYaw - bst.lastBodyYaw) : 0.0F;
        bst.lastBodyYaw = bodyYaw;
        bst.hasLastYaw = true;
        float yawRate = (bdt > 1e-4F) ? Mth.clamp(yawDelta / bdt, -260.0F, 260.0F) : 0.0F;

        float desiredTilt = (animState == ThunderManifestationEntity.STATE_HOVER_IDLE)
                ? Mth.clamp((float) hSpd * 36.0F, 0.0F, 12.0F)
                : 0.0F;
        bst.smoothTilt = Mth.lerp(Math.min(1.0F, bdt * 8.0F), bst.smoothTilt, desiredTilt);

        triggerCameraShake(entity, bst);

        if (!targetClip.equals(bst.curClip)) {
            bst.poseBlender.captureSnapshot(ThunderManifestationModel.ALL_BONES, bodyModel::getBone);
            bst.curClip = targetClip;
            bst.blendStartSec = clientSec;
            bst.blendDurationSec = resolveBlendDuration(prevAnimState, animState);
        }

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("thunder_manifestation", bst.curClip);
        if (clip != null) {
            BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        if (bst.poseBlender.hasSnapshot()) {
            float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / Math.max(0.04F, bst.blendDurationSec), 0.0F, 1.0F);
            bst.poseBlender.blendFromSnapshot(ThunderManifestationModel.ALL_BONES, bodyModel::getBone, rawBlend);
        }

        float secWeight = resolveSecondaryWeight(animState);
        float targetWingLag = Mth.clamp((float) (-vSpd * 1.45D) + Mth.sin(clientSec * 2.8F - 0.55F) * 0.055F, -0.34F, 0.34F) * secWeight;
        float targetWingSweep = Mth.clamp(-yawRate * 0.0014F, -0.26F, 0.26F) * secWeight;
        float targetTailLag = Mth.clamp((float) (hSpd * 0.65D - vSpd * 0.95D) + Mth.sin(clientSec * 2.8F - 1.15F) * 0.07F, -0.32F, 0.38F) * secWeight;

        float wingLag = bst.wingLagSpring.update(targetWingLag, 9.5F, bdt);
        float wingSweep = bst.wingSweepSpring.update(targetWingSweep, 8.5F, bdt);
        float tailLag = bst.tailLagSpring.update(targetTailLag, 7.5F, bdt);

        ModelPart wlMid = bodyModel.getBone("wing_l_mid");
        ModelPart wrMid = bodyModel.getBone("wing_r_mid");
        ModelPart wlOut = bodyModel.getBone("wing_l_outer");
        ModelPart wrOut = bodyModel.getBone("wing_r_outer");
        ModelPart tailUp = bodyModel.getBone("tail_upper");
        ModelPart tailLo = bodyModel.getBone("tail_lower");
        if (wlMid != null) { wlMid.zRot += wingLag * 0.45F; wlMid.yRot += wingSweep * 0.55F; }
        if (wrMid != null) { wrMid.zRot -= wingLag * 0.45F; wrMid.yRot += wingSweep * 0.55F; }
        if (wlOut != null) { wlOut.zRot += wingLag * 0.85F; wlOut.yRot += wingSweep * 0.95F; }
        if (wrOut != null) { wrOut.zRot -= wingLag * 0.85F; wrOut.yRot += wingSweep * 0.95F; }
        if (tailUp != null) { tailUp.xRot += tailLag * 0.45F; tailUp.yRot += wingSweep * 0.65F; }
        if (tailLo != null) { tailLo.xRot += tailLag * 0.85F; tailLo.yRot += wingSweep * 1.10F; }

        float lookWeight = resolveHeadLookWeight(animState);
        float headYawDeg = Mth.wrapDegrees(Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyYaw);
        float headPitchDeg = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        float smoothHeadYaw = bst.headYawSpring.update(Mth.clamp(headYawDeg, -26.0F, 26.0F) * Mth.DEG_TO_RAD * lookWeight, 11.0F, bdt);
        float smoothHeadPitch = bst.headPitchSpring.update(Mth.clamp(headPitchDeg, -20.0F, 20.0F) * Mth.DEG_TO_RAD * lookWeight, 11.0F, bdt);
        ModelPart headPart = bodyModel.getBone("head");
        if (headPart != null) {
            headPart.yRot += smoothHeadYaw;
            headPart.xRot += smoothHeadPitch;
        }

        bst.poseBlender.recordRenderedPose(ThunderManifestationModel.ALL_BONES, bodyModel::getBone);
        emissiveModel.copyPoseFrom(bodyModel);

        // Hide boss mesh while DORMANT, during WAKE_UP pre-strike (t < 12), or during DIVE_BOMB comet sphere arc (t = 35..43)
        float wakeTicks = (animState == ThunderManifestationEntity.STATE_WAKE_UP) ? stateTicks : 999.0F;
        boolean inDiveCometArc = (animState == ThunderManifestationEntity.STATE_DIVE_BOMB)
                && (stateTicks >= 35.0F && stateTicks <= 43.0F);
        boolean showBossBody = (animState != ThunderManifestationEntity.STATE_DORMANT)
                && (wakeTicks >= 12.0F)
                && !inDiveCometArc;
        float summonScale = (animState == ThunderManifestationEntity.STATE_WAKE_UP)
                ? Mth.clamp((wakeTicks - 12.0F) / 9.0F, 0.22F, 1.0F)
                : 1.0F;

        if (showBossBody) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            if (bst.smoothTilt > 0.1F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(bst.smoothTilt));
            }
            float finalScale = summonScale * 2.0F;
            poseStack.scale(-finalScale, -finalScale, finalScale);
            poseStack.translate(0.0D, -1.501D, 0.0D);

            int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
            int bodyLight = LightTexture.pack(
                    Math.max(12, LightTexture.block(packedLight)),
                    Math.max(12, LightTexture.sky(packedLight))
            );
            VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            bodyModel.renderToBuffer(poseStack, bodyVc, bodyLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

            float pulse = entity.isEnraged()
                    ? 0.88F + 0.12F * Mth.sin(clientSec * 9.0F)
                    : 0.80F + 0.14F * Mth.sin(clientSec * 4.0F);
            int alpha = Mth.clamp((int) (pulse * 255.0F), 175, 255);
            int rgb = entity.isEnraged() ? 0xF5B5FF : 0xEAD0FF;
            VertexConsumer emVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(EMISSIVE_TEXTURE));
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha / 255.0F);
            poseStack.popPose();
        } else if (animState == ThunderManifestationEntity.STATE_DORMANT || animState == ThunderManifestationEntity.STATE_WAKE_UP) {
            // Double-layer nested Dormant Electro Dome + activation seal (Genshin 00:00)
            renderDormantDome(poseStack, buffer, clientSec,
                    animState == ThunderManifestationEntity.STATE_WAKE_UP ? wakeTicks / 12.0F : 0.0F);
        }

        // Summoning sky-to-ground lightning bolt (Genshin 00:01: wake_up ticks 8..23)
        if (animState == ThunderManifestationEntity.STATE_WAKE_UP && wakeTicks >= 8.0F && wakeTicks <= 23.0F) {
            float fade = 1.0F - Mth.clamp((wakeTicks - 10.0F) / 13.0F, 0.0F, 1.0F);
            int a = Mth.clamp((int) (fade * 255.0F), 0, 255);
            if (a > 8) {
                VertexConsumer pvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(STRIKE_PILLAR_TEXTURE));
                float hw = 3.4F * (0.85F + 0.35F * (1.0F - fade));
                float hh = 16.0F;
                for (int p = 0; p < 2; p++) {
                    poseStack.pushPose();
                    poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + wakeTicks * 12.0F));
                    PoseStack.Pose pose = poseStack.last();
                    Matrix4f mat = pose.pose();
                    pvc.vertex(mat, -hw, 0.0F, 0.003F).color(255, 232, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, hw, 0.0F, 0.003F).color(255, 232, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, hw, hh, 0.003F).color(255, 232, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, -hw, hh, 0.003F).color(255, 232, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    poseStack.popPose();
                }
            }
        }

        // Pass 3: Synchronized 3D Combat VFX across all attack states
        renderCombatVfx(entity, bodyYaw, stateSec, stateTicks, clientSec, poseStack, buffer);

        // Pass 4: Blazing 3D Torrential Descent strike pillars (6 rapid strikes)
        renderStrikePillars(entity, partialTicks, poseStack, buffer);

        // Pass 5: Electro-themed ground telegraphs
        renderTelegraphs(entity, partialTicks, poseStack, buffer);

        // Pass 6: Lock-On Mark behind locked player when Enraged (Genshin 00:46+)
        renderLockOnMark(entity, partialTicks, clientSec, poseStack, buffer);

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderDormantDome(PoseStack poseStack, MultiBufferSource buffer, float clientSec, float chargeProg) {
        ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                0.0D, 0.04D, 0.0D, 5.5F, 0.25F + 0.75F * chargeProg, clientSec, 200, 92, 255, 0.92F);
        VertexConsumer lvc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveColor());
        Matrix4f mat = poseStack.last().pose();

        // Outer translucent hemisphere (r=2.95F) + inner denser plasma core hemisphere (r=1.65F)
        float[] radii = {
                2.95F * (1.0F - 0.30F * chargeProg) + 0.12F * Mth.sin(clientSec * 2.8F),
                1.65F * (1.0F - 0.25F * chargeProg) + 0.08F * Mth.cos(clientSec * 4.2F)
        };
        float[] rotSpd = { 0.32F, -0.68F };
        int[] baseA = { Mth.clamp((int) (46 + 68 * chargeProg), 40, 130), Mth.clamp((int) (85 + 95 * chargeProg), 75, 200) };

        int rings = 6;
        int segs = 18;
        for (int layer = 0; layer < 2; layer++) {
            float r = radii[layer];
            int alpha = baseA[layer];
            int r0 = layer == 0 ? 155 : 205;
            int g0 = layer == 0 ? 55  : 115;
            int r1 = layer == 0 ? 215 : 248;
            int g1 = layer == 0 ? 135 : 205;
            for (int ri = 0; ri < rings; ri++) {
                float phi0 = (float) (Math.PI * 0.5D * ri / rings);
                float phi1 = (float) (Math.PI * 0.5D * (ri + 1) / rings);
                float y0 = Mth.sin(phi0) * r, rr0 = Mth.cos(phi0) * r;
                float y1 = Mth.sin(phi1) * r, rr1 = Mth.cos(phi1) * r;
                for (int si = 0; si < segs; si++) {
                    float th0 = (float) (Math.PI * 2.0D * si / segs + clientSec * rotSpd[layer]);
                    float th1 = (float) (Math.PI * 2.0D * (si + 1) / segs + clientSec * rotSpd[layer]);
                    float c0 = Mth.cos(th0), s0 = Mth.sin(th0), c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                    lvc.vertex(mat, c0 * rr0, y0, s0 * rr0).color(r0, g0, 255, alpha).endVertex();
                    lvc.vertex(mat, c1 * rr0, y0, s1 * rr0).color(r0, g0, 255, alpha).endVertex();
                    lvc.vertex(mat, c1 * rr1, y1, s1 * rr1).color(r1, g1, 255, alpha).endVertex();
                    lvc.vertex(mat, c0 * rr1, y1, s0 * rr1).color(r1, g1, 255, alpha).endVertex();
                }
            }
        }
    }

    private static void renderCombatVfx(ThunderManifestationEntity entity, float bodyYaw, float stateSec,
                                        float stateTicks, float clientSec,
                                        PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        int flickerSeed = entity.tickCount / 2;

        if (st == ThunderManifestationEntity.STATE_SLICING_STORM && stateTicks >= 31.0F && stateTicks <= 49.5F) {
            // Multi-layer curved 3D Electro crescent slashes spinning through 2 rapid hits (lowered to player FOV height)
            float p1 = Mth.clamp((stateTicks - 31.0F) / 9.5F, 0.0F, 1.0F);
            float p2 = Mth.clamp((stateTicks - 39.5F) / 10.0F, 0.0F, 1.0F);
            if (p1 > 0.0F && p1 < 1.0F) {
                float yaw1 = bodyYaw + p1 * 360.0F;
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p1, yaw1, 2.15D, 7.4F, 2.35F, 250.0F, -20.0F, 6.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p1, yaw1 + 14.0F, 1.45D, 6.5F, 1.65F, 230.0F, -14.0F, 4.0F);
                for (int i = 0; i < 3; i++) {
                    float ang = (float) Math.toRadians(yaw1 - 75.0F + i * 75.0F);
                    float ex = -Mth.sin(ang) * 7.2F;
                    float ez = Mth.cos(ang) * 7.2F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            ex * 0.25F, 2.1F, ez * 0.25F, ex, 1.25F + i * 0.35F, ez,
                            0.14F, 0.45F, 5, flickerSeed * 17 + i, 1.0F - p1);
                }
            }
            if (stateTicks >= 34.0F && stateTicks <= 39.0F) {
                float fp = (stateTicks - 34.0F) / 5.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.1D, 0.0D, 3.0F * (1.0F - fp * 0.45F), stateTicks * 18.0F, 252, 220, 255, (int) ((1.0F - fp) * 245));
            }
            if (p2 > 0.0F && p2 < 1.0F) {
                float yaw2 = bodyYaw + 180.0F + p2 * 360.0F;
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p2, yaw2, 2.45D, 7.8F, 2.50F, 260.0F, 20.0F, -6.0F);
                ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                        p2, yaw2 - 14.0F, 1.65D, 6.8F, 1.70F, 235.0F, 14.0F, -4.0F);
                for (int i = 0; i < 3; i++) {
                    float ang = (float) Math.toRadians(yaw2 - 75.0F + i * 75.0F);
                    float ex = -Mth.sin(ang) * 7.6F;
                    float ez = Mth.cos(ang) * 7.6F;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            ex * 0.25F, 2.3F, ez * 0.25F, ex, 1.40F + i * 0.35F, ez,
                            0.14F, 0.48F, 5, flickerSeed * 23 + i, 1.0F - p2);
                }
            }
            if (stateTicks >= 42.0F && stateTicks <= 47.0F) {
                float fp = (stateTicks - 42.0F) / 5.0F;
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc, 0.0D, 2.3D, 0.0D, 3.3F * (1.0F - fp * 0.45F), -stateTicks * 18.0F, 252, 220, 255, (int) ((1.0F - fp) * 255));
            }
        } else if ((st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT || st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT)
                && stateTicks >= 18.0F && stateTicks <= 30.0F) {
            float p = Mth.clamp((stateTicks - 18.0F) / 12.0F, 0.0F, 1.0F);
            boolean isLeft = (st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT);
            float centerYaw = bodyYaw + (isLeft ? (-60.0F + p * 120.0F) : (60.0F - p * 120.0F));
            float tilt = isLeft ? -18.0F : 18.0F;
            ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                    p, centerYaw, 2.20D, 7.8F, 2.45F, 195.0F, tilt, 8.0F);
            ThunderVfxHelper.drawDualLayerElectroSlash(poseStack, buffer,
                    p, centerYaw, 1.45D, 7.0F, 1.55F, 180.0F, tilt * 0.65F, 6.0F);
            for (int i = 0; i < 3; i++) {
                float ang = (float) Math.toRadians(centerYaw - 52.0F + i * 52.0F);
                float ex = -Mth.sin(ang) * 7.8F;
                float ez = Mth.cos(ang) * 7.8F;
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        ex * 0.20F, 2.1F, ez * 0.20F, ex, 1.25F + i * 0.30F, ez,
                        0.15F, 0.44F, 5, flickerSeed * 29 + i, 1.0F - p);
            }
            if (stateTicks >= 21.0F && stateTicks <= 26.0F) {
                float fp = (stateTicks - 21.0F) / 5.0F;
                float fAng = (float) Math.toRadians(bodyYaw);
                VertexConsumer flareVc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(GenshinVfxHelper.FLARE_STAR_TEX));
                GenshinVfxHelper.drawBillboardFlare(poseStack, flareVc,
                        -Mth.sin(fAng) * 3.0D, 2.1D, Mth.cos(fAng) * 3.0D,
                        3.2F * (1.0F - fp * 0.45F), stateTicks * 16.0F,
                        252, 224, 255, (int) ((1.0F - fp) * 250));
            }
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE) {
            // Shockwave burst at t=22 + 6 radial jagged lightning arcs
            if (stateTicks >= 20.0F && stateTicks <= 34.0F) {
                float p = Mth.clamp((stateTicks - 20.0F) / 14.0F, 0.0F, 1.0F);
                float r = 1.4F + p * 7.6F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.2D, r, 1.0F - p);
                for (int i = 0; i < 6; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 6.0D + clientSec * 0.6F);
                    float ex = Mth.cos(ang) * r;
                    float ez = Mth.sin(ang) * r;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            0.0F, 2.4F, 0.0F, ex, 0.4F, ez,
                            0.14F, 0.42F, 6, flickerSeed * 7 + i, 1.0F - p);
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE) {
            // Inward charge ring (t=2..11), then fast close-range radial floor repulsion bolts + shockwave (t=11..23)
            if (stateTicks >= 2.0F && stateTicks < 11.0F) {
                float cp = (stateTicks - 2.0F) / 9.0F;
                float r = Mth.lerp(cp, 4.8F, 1.2F);
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.4D, r * 0.45F, 0.35F + 0.55F * cp);
            } else if (stateTicks >= 11.0F && stateTicks <= 23.0F) {
                float p = Mth.clamp((stateTicks - 11.0F) / 12.0F, 0.0F, 1.0F);
                float r = 1.1F + p * 5.8F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.4D, r, 1.0F - p);
                for (int i = 0; i < 8; i++) {
                    float ang = (float) (Math.PI * 2.0D * i / 8.0D);
                    float ex = Mth.cos(ang) * r;
                    float ez = Mth.sin(ang) * r;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            0.0F, 1.2F, 0.0F, ex, 0.15F, ez,
                            0.13F, 0.35F, 5, flickerSeed * 11 + i, 1.0F - p);
                }
            }
        } else if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR) {
            // Vertical plasma columns rising during charge (t=4..19), then shockwave sphere burst (t=20..32)
            if (stateTicks >= 4.0F && stateTicks < 20.0F) {
                float p = Mth.clamp((stateTicks - 4.0F) / 16.0F, 0.0F, 1.0F);
                float ringR = 3.2F * (1.0F - 0.35F * p);
                for (int i = 0; i < 4; i++) {
                    float ang = (float) (Math.PI * 0.5D * i + clientSec * 2.4F);
                    float bx = Mth.cos(ang) * ringR;
                    float bz = Mth.sin(ang) * ringR;
                    ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                            bx, 0.1F, bz, bx * 0.55F, 6.8F, bz * 0.55F,
                            0.16F, 0.32F, 7, flickerSeed * 5 + i, 0.55F + 0.45F * p);
                }
            } else if (stateTicks >= 20.0F && stateTicks <= 32.0F) {
                float p = Mth.clamp((stateTicks - 20.0F) / 12.0F, 0.0F, 1.0F);
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.5D, 1.6F + p * 8.0F, 1.0F - p);
            }
        } else if (st == ThunderManifestationEntity.STATE_SUNDERING_PLUMES && stateTicks >= 4.0F && stateTicks <= 24.0F) {
            // 6 swirling lavender vortex orbs in a curved wing-arc that vanish one-by-one as darts fire (t=14..24)
            Vec3 forward = Vec3.directionFromRotation(0.0F, bodyYaw);
            Vec3 right = Vec3.directionFromRotation(0.0F, bodyYaw + 90.0F);
            for (int i = 0; i < 6; i++) {
                float fireTick = 14.0F + i * 2.0F;
                if (stateTicks > fireTick + 1.0F) continue;
                float appear = Mth.clamp((stateTicks - 4.0F) / 6.0F, 0.0F, 1.0F);
                double arcT = (i - 2.5D) / 2.5D;
                double lx = right.x * (arcT * 3.1D) + forward.x * (1.6D - Math.abs(arcT) * 0.55D);
                double ly = 2.6D + (1.0D - arcT * arcT) * 1.15D;
                double lz = right.z * (arcT * 3.1D) + forward.z * (1.6D - Math.abs(arcT) * 0.55D);
                poseStack.pushPose();
                poseStack.translate(lx, ly, lz);
                float orbR = (0.38F + 0.07F * Mth.sin(clientSec * 12.0F + i)) * appear;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 0.0D, orbR, 0.90F * appear);
                poseStack.popPose();
            }
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB) {
            if ((stateTicks >= 15.0F && stateTicks <= 34.0F) || (stateTicks >= 55.0F && stateTicks <= 74.0F)) {
                // Blazing conical plasma aura enveloping the boss during high-speed dive passes
                ThunderVfxHelper.drawDiveBombCone(poseStack, buffer, bodyYaw, clientSec, 0.95F);
            } else if (stateTicks >= 35.0F && stateTicks <= 43.0F) {
                // Glowing violet-white comet sphere while boss mesh is hidden on the ascent arc
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.8D, 1.45F, 0.92F);
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 1.8D, 0.78F, 1.0F);
            }
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && stateSec >= 0.40F && stateSec <= 3.55F) {
            // 8-branch crackling procedural lightning web radiating around the ascending boss
            float pulse = 0.65F + 0.35F * Math.abs(Mth.sin((stateSec - 0.40F) * (float) Math.PI / 0.50F));
            for (int i = 0; i < 8; i++) {
                float ang = (float) (Math.PI * 2.0D * i / 8.0D + clientSec * 1.3F);
                float len = 2.8F + 1.2F * Mth.sin(clientSec * 7.0F + i * 1.4F);
                float yEnd = 3.2F + Mth.cos(clientSec * 5.0F + i) * 1.6F;
                ThunderVfxHelper.drawJaggedLightningBolt(poseStack, buffer,
                        0.0F, 3.6F, 0.0F,
                        Mth.cos(ang) * len, yEnd, Mth.sin(ang) * len,
                        0.12F, 0.36F, 6, flickerSeed * 13 + i, pulse);
            }
        } else if (st == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) {
            // Expanding luminous lavender spiral ribbons + flash burst at collapse
            float prog = Mth.clamp(stateTicks / 40.0F, 0.0F, 1.0F);
            ThunderVfxHelper.drawDeathRibbons(poseStack, buffer, prog, clientSec);
            if (stateTicks >= 18.0F && stateTicks <= 30.0F) {
                float fp = (stateTicks - 18.0F) / 12.0F;
                ThunderVfxHelper.drawElectroSphereShockwave(poseStack, buffer, 2.2D, 1.5F + fp * 7.5F, 1.0F - fp);
            }
        }
    }

    private static void renderStrikePillars(ThunderManifestationEntity entity, float partialTicks,
                                            PoseStack poseStack, MultiBufferSource buffer) {
        if (entity.getAnimState() != ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT) return;
        float ticks = entity.getStateTicks() + partialTicks;
        if (ticks < 18.0F || ticks > 75.0F) return;
        float local = (ticks - 18.0F) % 10.0F;
        if (local > 7.0F) return;
        float fade = 1.0F - Mth.clamp(local / 7.0F, 0.0F, 1.0F);
        int alpha = Mth.clamp((int) (fade * 255.0F), 0, 255);
        if (alpha <= 8) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        poseStack.pushPose();
        poseStack.translate(tele.x - ex, tele.y - ey, tele.z - ez);
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxEmissiveNoDepth(STRIKE_PILLAR_TEXTURE));
        float halfW = 2.6F * (0.85F + 0.35F * (1.0F - fade));
        float h = 14.0F;
        for (int p = 0; p < 2; p++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + ticks * 6.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, halfW, h, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, -halfW, h, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderTelegraphs(ThunderManifestationEntity entity, float partialTicks,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float ticks = entity.getStateTicks() + partialTicks;
        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        double ox = tele.x - ex;
        double oy = tele.y - ey + 0.04D;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();

        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && ticks <= 20.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 9.0F, Mth.clamp(ticks / 20.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE && ticks <= 22.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 8.5F, Mth.clamp(ticks / 22.0F, 0.0F, 1.0F), 0.95F);
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE && ticks <= 12.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 6.5F, Mth.clamp(ticks / 12.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && ticks <= 35.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 7.5F, Mth.clamp(ticks / 35.0F, 0.0F, 1.0F), 0.95F);
        } else if ((st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT || st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT) && ticks <= 22.0F) {
            ThunderVfxHelper.drawElectroTelegraphCone(poseStack, buffer, ox, oy, oz, lockedYaw, 8.0F, 80.0F, Mth.clamp(ticks / 22.0F, 0.0F, 1.0F));
        } else if (st == ThunderManifestationEntity.STATE_HOMING_CAGE_CAST && ticks <= 24.0F) {
            ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 2.8F, Mth.clamp(ticks / 24.0F, 0.0F, 1.0F), 1.0F);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB
                && (ticks <= 15.0F || (ticks >= 44.0F && ticks <= 55.0F))) {
            float prog = (ticks <= 15.0F)
                    ? Mth.clamp(ticks / 14.0F, 0.0F, 1.0F)
                    : Mth.clamp((ticks - 44.0F) / 10.0F, 0.0F, 1.0F);
            ThunderVfxHelper.drawElectroTelegraphLane(poseStack, buffer, ox, oy, oz, lockedYaw, 3.2F, 20.0F, prog);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && ticks >= 10.0F && ticks <= 69.0F) {
            float local = (ticks - 10.0F) % 10.0F;
            if (local <= 8.2F) {
                ThunderVfxHelper.drawElectroTelegraphCircle(poseStack, buffer, ox, oy, oz, 3.6F, Mth.clamp(local / 8.0F, 0.0F, 1.0F), 1.0F);
            }
        }
    }

    private static void renderLockOnMark(ThunderManifestationEntity entity, float partialTicks, float clientSec,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        if (!entity.isEnraged() || entity.getAnimState() == ThunderManifestationEntity.STATE_DEATH_COLLAPSE) return;
        int targetId = entity.getLockedTargetId();
        if (targetId < 0) return;
        Entity locked = entity.level().getEntity(targetId);
        if (locked == null || !locked.isAlive()) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        double tx = Mth.lerp(partialTicks, locked.xo, locked.getX());
        double ty = Mth.lerp(partialTicks, locked.yo, locked.getY());
        double tz = Mth.lerp(partialTicks, locked.zo, locked.getZ());
        float tYaw = Mth.rotLerp(partialTicks, locked.yRotO, locked.getYRot());

        ThunderVfxHelper.drawLockOnMark(poseStack, buffer, tx - ex, ty - ey + locked.getBbHeight() * 0.55D, tz - ez, tYaw, clientSec);
    }

    private static void triggerCameraShake(ThunderManifestationEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && t == 20) {
            BossCameraShake.triggerHitstop(pos, 3, 0.70F, 30.0D);
        } else if (st == ThunderManifestationEntity.STATE_PROBE_ACTIVATE && t == 22) {
            BossCameraShake.triggerAt(pos, 0.46F, 26.0D);
        } else if (st == ThunderManifestationEntity.STATE_GROUND_REPULSE && t == 12) {
            BossCameraShake.triggerAt(pos, 0.42F, 22.0D);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && t >= 18 && t <= 68 && (t - 18) % 10 == 0) {
            BossCameraShake.triggerAt(pos, 0.45F, 28.0D);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB && (t == 15 || t == 55)) {
            BossCameraShake.triggerAt(pos, 0.44F, 26.0D);
        } else if (st == ThunderManifestationEntity.STATE_SLICING_STORM && (t == 35 || t == 43)) {
            BossCameraShake.triggerAt(pos, 0.36F, 22.0D);
        } else if (st == ThunderManifestationEntity.STATE_DEATH_COLLAPSE && t == 20) {
            BossCameraShake.triggerHitstop(pos, 4, 0.85F, 36.0D);
        } else {
            return;
        }
        bst.lastShakeState = st;
        bst.lastShakeTick = t;
    }
}
