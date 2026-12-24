package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import net.minecraft.client.model.geom.ModelPart;
import com.velorise.teyvatbosses.client.model.ThunderManifestationModel;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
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

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for Boss #8 {@link ThunderManifestationEntity} with 15 synchronized Blockbench clips,
 * 3D Electro Crescent Slash VFX ({@code thunder_slash_arc.png}), and Radial Electro Burst VFX
 * ({@code thunder_elec_burst.png}).
 */
public class ThunderManifestationRenderer extends EntityRenderer<ThunderManifestationEntity> {
    public static final ResourceLocation TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation.png");
    public static final ResourceLocation EMISSIVE_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_manifestation_emissive.png");
    private static final ResourceLocation SLASH_ARC_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_slash_arc.png");
    private static final ResourceLocation ELEC_BURST_TEXTURE =
            TeyvatBossesConstants.id("textures/entity/thunder_elec_burst.png");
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
        // Entering combat attack: fast snappy windup from idle, tight flow between combo attacks
        return (fromState == ThunderManifestationEntity.STATE_HOVER_IDLE) ? 0.13F : 0.16F;
    }

    private static float resolveHeadLookWeight(int animState) {
        return switch (animState) {
            case ThunderManifestationEntity.STATE_HOVER_IDLE -> 1.0F;
            case ThunderManifestationEntity.STATE_LIGHTNING_PROBES,
                 ThunderManifestationEntity.STATE_WALLS_OF_LIGHTNING,
                 ThunderManifestationEntity.STATE_HOMING_CAGE_CAST,
                 ThunderManifestationEntity.STATE_SUNDERING_PLUMES -> 0.55F;
            case ThunderManifestationEntity.STATE_WINGSLASH_LEFT,
                 ThunderManifestationEntity.STATE_WINGSLASH_RIGHT,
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
                 ThunderManifestationEntity.STATE_DIVE_BOMB -> 0.35F;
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

        float desiredTilt = (entity.getAnimState() == ThunderManifestationEntity.STATE_HOVER_IDLE)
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

        // Evaluate target clip at full weight, then shortest-arc C2 quintic blend from captured pose snapshot
        bodyModel.resetPose();
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("thunder_manifestation", bst.curClip);
        if (clip != null) {
            BedrockAnimationLoader.applyWeightedWrapped(bodyModel::getBone, clip, stateSec, 1.0F, false);
        }
        if (bst.poseBlender.hasSnapshot()) {
            float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / Math.max(0.04F, bst.blendDurationSec), 0.0F, 1.0F);
            bst.poseBlender.blendFromSnapshot(ThunderManifestationModel.ALL_BONES, bodyModel::getBone, rawBlend);
        }

        // Additive secondary motion (Cataclysm-style spring follow-through on wings/tail + head look-at)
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

        // Snapshot final rendered pose so any mid-blend state switch stays 100% continuous
        bst.poseBlender.recordRenderedPose(ThunderManifestationModel.ALL_BONES, bodyModel::getBone);
        emissiveModel.copyPoseFrom(bodyModel);

        // Genshin Summoning State: hide boss mesh while DORMANT (show Electro dome + activation ring)
        // and during first 12 ticks of WAKE_UP (until sky-to-ground summoning bolt strikes!), then scale in 0.22 -> 1.0!
        float wakeTicks = (animState == ThunderManifestationEntity.STATE_WAKE_UP) ? (entity.getStateTicks() + partialTicks) : 999.0F;
        boolean showBossBody = (animState != ThunderManifestationEntity.STATE_DORMANT) && (wakeTicks >= 12.0F);
        float summonScale = (animState == ThunderManifestationEntity.STATE_WAKE_UP)
                ? Mth.clamp((wakeTicks - 12.0F) / 9.0F, 0.22F, 1.0F)
                : 1.0F;

        if (showBossBody) {
            // Pass 1: Diffuse body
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

            // Pass 2: Controlled Genshin violet-lavender emissive
            float pulse = entity.isEnraged()
                    ? 0.88F + 0.12F * Mth.sin(clientSec * 9.0F)
                    : 0.80F + 0.14F * Mth.sin(clientSec * 4.0F);
            int alpha = Mth.clamp((int) (pulse * 255.0F), 175, 255);
            int rgb = entity.isEnraged() ? 0xF5B5FF : 0xEAD0FF;
            VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE, false));
            emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((((alpha << 24) | rgb) >> 16) & 0xFF) / 255.0F, ((((alpha << 24) | rgb) >> 8) & 0xFF) / 255.0F, (((alpha << 24) | rgb) & 0xFF) / 255.0F, ((((alpha << 24) | rgb) >>> 24) & 0xFF) / 255.0F);
            poseStack.popPose();
        } else {
            // Dormant Electro Dome + glowing activation circle (Genshin 00:00)
            renderDormantDome(poseStack, buffer, clientSec, animState == ThunderManifestationEntity.STATE_WAKE_UP ? wakeTicks / 12.0F : 0.0F);
        }

        // Summoning sky-to-ground lightning bolt (Genshin 00:01: wake_up ticks 8..23!)
        if (animState == ThunderManifestationEntity.STATE_WAKE_UP && wakeTicks >= 8.0F && wakeTicks <= 23.0F) {
            float fade = 1.0F - Mth.clamp((wakeTicks - 10.0F) / 13.0F, 0.0F, 1.0F);
            int a = Mth.clamp((int) (fade * 255.0F), 0, 255);
            if (a > 8) {
                VertexConsumer pvc = buffer.getBuffer(RenderType.entityTranslucentEmissive(STRIKE_PILLAR_TEXTURE, false));
                float hw = 3.4F * (0.85F + 0.35F * (1.0F - fade));
                float hh = 16.0F;
                for (int p = 0; p < 2; p++) {
                    poseStack.pushPose();
                    poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + wakeTicks * 12.0F));
                    PoseStack.Pose pose = poseStack.last();
                    Matrix4f mat = pose.pose();
                    pvc.vertex(mat, -hw, 0.0F,  0.003F).color(255, 232, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat,  hw, 0.0F,  0.003F).color(255, 232, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat,  hw, hh,    0.003F).color(255, 232, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
                    pvc.vertex(mat, -hw, hh,    0.003F).color(255, 232, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();

                    pvc.vertex(mat,  hw, 0.0F, -0.003F).color(255, 232, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    pvc.vertex(mat, -hw, 0.0F, -0.003F).color(255, 232, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    pvc.vertex(mat, -hw, hh,   -0.003F).color(255, 232, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    pvc.vertex(mat,  hw, hh,   -0.003F).color(255, 232, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
                    poseStack.popPose();
                }
            }
        }

        // Pass 3: 3D Electro Slash Arc & Radial Starburst VFX synced to animations
        renderCombatVfx(entity, bodyYaw, stateSec, poseStack, buffer);

        // Pass 4: Blazing 3D Torrential Descent strike pillar at impact
        renderStrikePillars(entity, partialTicks, poseStack, buffer);

        // Pass 5: Ground telegraphs
        renderTelegraphs(entity, partialTicks, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderDormantDome(PoseStack poseStack, MultiBufferSource buffer, float clientSec, float chargeProg) {
        // Pulsing translucent Electro dome + glowing 5.5-block activation ring on the arena floor (Genshin 00:00)
        ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                0.0D, 0.04D, 0.0D, 5.5F, 0.25F + 0.75F * chargeProg, clientSec, 200, 92, 255, 0.92F);
        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());
        Matrix4f mat = poseStack.last().pose();
        float r = 2.4F * (1.0F - 0.35F * chargeProg) + 0.12F * Mth.sin(clientSec * 3.0F);
        int rings = 6;
        int segs = 18;
        int alpha = Mth.clamp((int) (68 + 90 * chargeProg), 60, 180);
        for (int ri = 0; ri < rings; ri++) {
            float phi0 = (float) (Math.PI * 0.5D * ri / rings);
            float phi1 = (float) (Math.PI * 0.5D * (ri + 1) / rings);
            float y0 = Mth.sin(phi0) * r, rr0 = Mth.cos(phi0) * r;
            float y1 = Mth.sin(phi1) * r, rr1 = Mth.cos(phi1) * r;
            for (int si = 0; si < segs; si++) {
                float th0 = (float) (Math.PI * 2.0D * si / segs + clientSec * 0.35F);
                float th1 = (float) (Math.PI * 2.0D * (si + 1) / segs + clientSec * 0.35F);
                float c0 = Mth.cos(th0), s0 = Mth.sin(th0), c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                lvc.vertex(mat, c0 * rr0, y0, s0 * rr0).color(165, 65, 255, alpha).endVertex();
                lvc.vertex(mat, c1 * rr0, y0, s1 * rr0).color(165, 65, 255, alpha).endVertex();
                lvc.vertex(mat, c1 * rr1, y1, s1 * rr1).color(225, 145, 255, alpha).endVertex();
                lvc.vertex(mat, c0 * rr1, y1, s0 * rr1).color(225, 145, 255, alpha).endVertex();
            }
        }
    }

    private static void renderCombatVfx(ThunderManifestationEntity entity, float bodyYaw, float stateSec,
                                        PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        if (st == ThunderManifestationEntity.STATE_SLICING_STORM && stateSec >= 1.58F && stateSec <= 2.48F) {
            float alphaF = Mth.clamp((stateSec - 1.58F) / 0.08F, 0.0F, 1.0F)
                    * Mth.clamp((2.48F - stateSec) / 0.12F, 0.0F, 1.0F);
            int a1 = Mth.clamp((int) (alphaF * 245.0F), 0, 255);
            int a2 = Mth.clamp((int) (alphaF * 205.0F), 0, 255);
            // Boss model uses scale(-s, -s, s), so positive body.yRot (+360 -> +1080) spins CW (-Axis.YP) in entity space
            float spinDeg = -(stateSec - 1.58F) * 1150.0F;
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(SLASH_ARC_TEXTURE, false));
            drawSlashDisc(poseStack, vc, bodyYaw, 0.0F, 3.70F, 0.0F, -26.0F, spinDeg, 7.2F, a1, false);
            drawSlashDisc(poseStack, vc, bodyYaw, 0.0F, 4.10F, 0.0F, -26.0F, spinDeg - 175.0F, 6.2F, a2, false);
        } else if ((st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT || st == ThunderManifestationEntity.STATE_WINGSLASH_RIGHT)
                && stateSec >= 1.02F && stateSec <= 1.50F) {
            float p = Mth.clamp((stateSec - 1.02F) / 0.48F, 0.0F, 1.0F);
            int a = Mth.clamp((int) (Mth.sin(p * (float) Math.PI) * 250.0F), 0, 255);
            boolean isLeft = (st == ThunderManifestationEntity.STATE_WINGSLASH_LEFT);
            // Left slash: CW (Left +190 -> Front +90 -> Right -10); Right slash: CCW (Right -10 -> Front +90 -> Left +190)
            float spinDeg = isLeft ? (190.0F - p * 200.0F) : (-10.0F + p * 200.0F);
            float tiltZ = isLeft ? -16.0F : 16.0F;
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(SLASH_ARC_TEXTURE, false));
            drawSlashDisc(poseStack, vc, bodyYaw, 0.0F, 3.8F, -0.70F, tiltZ, spinDeg, 7.6F, a, !isLeft);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && stateSec >= 0.45F && stateSec <= 3.25F) {
            float pulse = 0.65F + 0.35F * Math.abs(Mth.sin((stateSec - 0.45F) * (float) Math.PI / 0.55F));
            int a = Mth.clamp((int) (pulse * 230.0F), 0, 255);
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(ELEC_BURST_TEXTURE, false));
            poseStack.pushPose();
            poseStack.translate(0.0D, 6.2D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.mulPose(Axis.ZP.rotationDegrees(stateSec * 150.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            float s = 3.2F;
            // Front & back billboarded burst quad (offset +/-0.003F to prevent Z-fighting)
            vc.vertex(mat, -s,  s,  0.003F).color(255, 225, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat,  s,  s,  0.003F).color(255, 225, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat,  s, -s,  0.003F).color(255, 225, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, -s, -s,  0.003F).color(255, 225, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();

            vc.vertex(mat,  s,  s, -0.003F).color(255, 225, 255, a).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat, -s,  s, -0.003F).color(255, 225, 255, a).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat, -s, -s, -0.003F).color(255, 225, 255, a).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat,  s, -s, -0.003F).color(255, 225, 255, a).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            poseStack.popPose();
        }
    }

    private static void drawSlashDisc(PoseStack poseStack, VertexConsumer vc, float bodyYaw,
                                      float ox, float oy, float oz, float tiltZ, float spinY, float r, int alpha, boolean flipV) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltZ));
        poseStack.mulPose(Axis.YP.rotationDegrees(spinY));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        float v0 = flipV ? 1.0F : 0.0F;
        float v1 = flipV ? 0.0F : 1.0F;
        // Top & bottom double-sided slash plane (offset +/-0.003F to prevent Z-fighting)
        vc.vertex(mat, -r,  0.003F, -r).color(255, 220, 255, alpha).uv(0.0F, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r,  0.003F, -r).color(255, 220, 255, alpha).uv(1.0F, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r,  0.003F,  r).color(255, 220, 255, alpha).uv(1.0F, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r,  0.003F,  r).color(255, 220, 255, alpha).uv(0.0F, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();

        vc.vertex(mat,  r, -0.003F, -r).color(255, 220, 255, alpha).uv(1.0F, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r, -0.003F, -r).color(255, 220, 255, alpha).uv(0.0F, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat, -r, -0.003F,  r).color(255, 220, 255, alpha).uv(0.0F, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        vc.vertex(mat,  r, -0.003F,  r).color(255, 220, 255, alpha).uv(1.0F, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, -1.0F, 0.0F).endVertex();
        poseStack.popPose();
    }

    private static void renderStrikePillars(ThunderManifestationEntity entity, float partialTicks,
                                            PoseStack poseStack, MultiBufferSource buffer) {
        if (entity.getAnimState() != ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT) return;
        float ticks = entity.getStateTicks() + partialTicks;
        if (ticks < 18.0F || ticks > 73.0F) return;
        float local = (ticks - 18.0F) % 12.0F;
        if (local > 7.5F) return;
        float fade = 1.0F - Mth.clamp(local / 7.5F, 0.0F, 1.0F);
        int alpha = Mth.clamp((int) (fade * 255.0F), 0, 255);
        if (alpha <= 8) return;

        double ex = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        Vec3 tele = entity.getSyncedTelegraphPos();
        poseStack.pushPose();
        poseStack.translate(tele.x - ex, tele.y - ey, tele.z - ez);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(STRIKE_PILLAR_TEXTURE, false));
        float halfW = 2.6F * (0.85F + 0.35F * (1.0F - fade));
        float h = 14.0F;
        for (int p = 0; p < 2; p++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(p * 90.0F + ticks * 6.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat,  halfW, h,    0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
            vc.vertex(mat, -halfW, h,    0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();

            vc.vertex(mat,  halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat, -halfW, 0.0F, 0.0F).color(255, 230, 255, alpha).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat, -halfW, h,    0.0F).color(255, 230, 255, alpha).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
            vc.vertex(mat,  halfW, h,    0.0F).color(255, 230, 255, alpha).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 0.0F, -1.0F).endVertex();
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
        double oy = tele.y - ey + 0.14D;
        double oz = tele.z - ez;
        float lockedYaw = entity.getSyncedTelegraphYaw();
        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());

        float tSec = (entity.tickCount + partialTicks) * 0.05F;
        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && ticks <= 20.0F) {
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    ox, oy, oz, 9.0F, Mth.clamp(ticks / 20.0F, 0.0F, 1.0F), tSec, 205, 95, 255, 0.95F);
        } else if (st == ThunderManifestationEntity.STATE_HOMING_CAGE_CAST && ticks <= 24.0F) {
            ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                    ox, oy, oz, 2.8F, Mth.clamp(ticks / 24.0F, 0.0F, 1.0F), tSec, 205, 95, 255, 0.95F);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB
                && (ticks <= 15.0F || (ticks >= 38.0F && ticks <= 53.0F))) {
            float prog = (ticks <= 15.0F) ? Mth.clamp(ticks / 14.0F, 0.0F, 1.0F) : Mth.clamp((ticks - 38.0F) / 14.0F, 0.0F, 1.0F);
            drawVioletLane(poseStack, lvc, ox, oy, oz, lockedYaw, 3.2F, 20.0F, prog);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && ticks >= 10.0F && ticks <= 67.0F) {
            float local = (ticks - 10.0F) % 12.0F;
            if (local <= 8.5F) {
                ElementalSigilRenderer.renderTelegraphSigil(poseStack, buffer, ElementalSigilRenderer.SigilStyle.ELECTRO_SEAL,
                        ox, oy, oz, 3.6F, Mth.clamp(local / 8.0F, 0.0F, 1.0F), tSec, 215, 110, 255, 0.95F);
            }
        }
    }

    private static void drawVioletCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz, float radius, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 32;
        float fillR = Math.max(0.25F, radius * progress);
        float rIn = Math.max(0.1F, radius - 0.30F);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.vertex(mat, c0 * rIn, 0.01F, s0 * rIn).color(210, 95, 255, 225).endVertex();
            vc.vertex(mat, c1 * rIn, 0.01F, s1 * rIn).color(210, 95, 255, 225).endVertex();
            vc.vertex(mat, c1 * radius, 0.01F, s1 * radius).color(210, 95, 255, 225).endVertex();
            vc.vertex(mat, c0 * radius, 0.01F, s0 * radius).color(210, 95, 255, 225).endVertex();
            vc.vertex(mat, c0 * 0.1F, 0.015F, s0 * 0.1F).color(180, 70, 255, 85).endVertex();
            vc.vertex(mat, c1 * 0.1F, 0.015F, s1 * 0.1F).color(180, 70, 255, 85).endVertex();
            vc.vertex(mat, c1 * fillR, 0.015F, s1 * fillR).color(225, 130, 255, 115).endVertex();
            vc.vertex(mat, c0 * fillR, 0.015F, s0 * fillR).color(225, 130, 255, 115).endVertex();
        }
        poseStack.popPose();
    }

    private static void drawVioletLane(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                       float yaw, float halfW, float len, float progress) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(0.8F, len * progress);
        vc.vertex(mat, -halfW, 0.01F, 0.0F).color(190, 75, 255, 70).endVertex();
        vc.vertex(mat,  halfW, 0.01F, 0.0F).color(190, 75, 255, 70).endVertex();
        vc.vertex(mat,  halfW, 0.01F, -len).color(190, 75, 255, 70).endVertex();
        vc.vertex(mat, -halfW, 0.01F, -len).color(190, 75, 255, 70).endVertex();
        vc.vertex(mat, -halfW, 0.02F, 0.0F).color(230, 120, 255, 145).endVertex();
        vc.vertex(mat,  halfW, 0.02F, 0.0F).color(230, 120, 255, 145).endVertex();
        vc.vertex(mat,  halfW, 0.02F, -curL).color(230, 120, 255, 170).endVertex();
        vc.vertex(mat, -halfW, 0.02F, -curL).color(230, 120, 255, 170).endVertex();
        poseStack.popPose();
    }

    private static void triggerCameraShake(ThunderManifestationEntity entity, BlendState bst) {
        int st = entity.getAnimState();
        int t = entity.getStateTicks();
        if (st == bst.lastShakeState && t == bst.lastShakeTick) return;
        Vec3 pos = entity.position();
        if (st == ThunderManifestationEntity.STATE_LOCK_ON_ROAR && t == 20) {
            BossCameraShake.triggerHitstop(pos, 3, 0.70F, 30.0D);
        } else if (st == ThunderManifestationEntity.STATE_TORRENTIAL_DESCENT && (t == 18 || t == 30 || t == 42 || t == 54 || t == 66)) {
            BossCameraShake.triggerAt(pos, 0.45F, 28.0D);
        } else if (st == ThunderManifestationEntity.STATE_DIVE_BOMB && (t == 14 || t == 52)) {
            BossCameraShake.triggerAt(pos, 0.42F, 26.0D);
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
