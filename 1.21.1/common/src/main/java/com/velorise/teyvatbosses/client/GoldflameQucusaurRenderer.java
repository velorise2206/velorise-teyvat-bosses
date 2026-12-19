package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.GoldflameQucusaurModel;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector4f;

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
    private static final ResourceLocation BOSS_MUSIC_ID =
            TeyvatBossesConstants.id("music.goldflame_qucusaur_theme");

    private static final float BOSS_BLEND_DURATION_SEC = 0.35F;

    private static final class BossBlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastStateSec;
        float clipTimeSec;
        int lastAnimState = -1;
    }

    private final Map<GoldflameQucusaurEntity, BossBlendState> bossBlendStates = new WeakHashMap<>();
    private final GoldflameQucusaurModel<GoldflameQucusaurEntity> bodyModel;
    private final GoldflameQucusaurModel<GoldflameQucusaurEntity> emissiveModel;

    public GoldflameQucusaurRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION));
        this.emissiveModel = new GoldflameQucusaurModel<>(ctx.bakeLayer(GoldflameQucusaurModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 4.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(GoldflameQucusaurEntity entity) {
        return TEXTURE;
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
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int animState = entity.getAnimState();

        String targetClipName = entity.getActiveAnimationClip();
        BossBlendState bst = bossBlendStates.computeIfAbsent(entity, e -> {
            BossBlendState b = new BossBlendState();
            b.curClip = targetClipName;
            b.blendStartSec = clientSec - BOSS_BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            b.lastStateSec = clientSec;
            b.lastAnimState = animState;
            return b;
        });
        float bdt = Math.max(0.0F, Math.min(0.10F, clientSec - bst.lastClientSec));
        bst.lastClientSec = clientSec;
        if (animState != bst.lastAnimState) {
            bst.lastAnimState = animState;
            bst.clipTimeSec = 0.0F;
        } else {
            bst.clipTimeSec += bdt;
        }
        boolean isLoop = (animState == GoldflameQucusaurEntity.STATE_IDLE_GROUND
                || animState == GoldflameQucusaurEntity.STATE_WALK
                || animState == GoldflameQucusaurEntity.STATE_GOLDEN_FLAME_HOVER
                || animState == GoldflameQucusaurEntity.STATE_AERIAL_METEOR_BARRAGE
                || animState == GoldflameQucusaurEntity.STATE_AERIAL_SWOOP_BREATH
                || animState == GoldflameQucusaurEntity.STATE_RETURN_FLIGHT
                || animState == GoldflameQucusaurEntity.STATE_DORMANT
                || animState == GoldflameQucusaurEntity.STATE_SUBDUED);
        float stateSec = isLoop ? clientSec : mapExtendedWindupTime(animState, bst.clipTimeSec);
        if (!targetClipName.equals(bst.curClip)) {
            bst.prevClip = bst.curClip;
            bst.prevTimeSec = bst.lastStateSec;
            bst.curClip = targetClipName;
            bst.blendStartSec = clientSec;
        } else if (bst.prevClip != null) {
            bst.prevTimeSec += bdt;
        }
        bst.lastStateSec = stateSec;

        float rawBlend = Mth.clamp((clientSec - bst.blendStartSec) / BOSS_BLEND_DURATION_SEC, 0.0F, 1.0F);
        float blend = rawBlend * rawBlend * (3.0F - 2.0F * rawBlend);

        bodyModel.resetPose(false);
        BedrockAnimationLoader.Clip clip = BedrockAnimationLoader.getClip("goldflame_qucusaur", bst.curClip);
        if (bst.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prevClip = BedrockAnimationLoader.getClip("goldflame_qucusaur", bst.prevClip);
            if (prevClip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, prevClip, bst.prevTimeSec, 1.0F - blend, false);
            }
            if (clip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, clip, stateSec, blend, false);
            }
        } else {
            bst.prevClip = null;
            if (clip != null) {
                BedrockAnimationLoader.applyWeighted(bodyModel::getBone, clip, stateSec, 1.0F, false);
            }
        }
        // Organic aerodynamic wind-flutter ripple when gliding
        if ("fly_glide".equals(bst.curClip)) {
            var wlf = bodyModel.getBone("wing_l_forearm");
            var wln = bodyModel.getBone("wing_l_fan");
            var wrf = bodyModel.getBone("wing_r_forearm");
            var wrn = bodyModel.getBone("wing_r_fan");
            {
                float flL = (Mth.sin(clientSec * 10.5F) * 3.6F + Mth.sin(clientSec * 17.3F + 0.6F) * 1.5F) * Mth.DEG_TO_RAD;
                float flR = (Mth.sin(clientSec * 10.5F + 0.45F) * 3.6F + Mth.sin(clientSec * 17.3F + 1.4F) * 1.5F) * Mth.DEG_TO_RAD;
                if (wlf != null) wlf.zRot += Mth.sin(clientSec * 10.5F - 0.55F) * 1.5F * Mth.DEG_TO_RAD;
                if (wrf != null) wrf.zRot -= Mth.sin(clientSec * 10.5F - 0.10F) * 1.5F * Mth.DEG_TO_RAD;
                if (wln != null) { wln.zRot += flL; wln.xRot += Mth.cos(clientSec * 13.0F) * 2.0F * Mth.DEG_TO_RAD; }
                if (wrn != null) { wrn.zRot -= flR; wrn.xRot += Mth.cos(clientSec * 13.0F + 0.7F) * 2.0F * Mth.DEG_TO_RAD; }
            }
        }
        emissiveModel.copyPoseFrom(bodyModel);

        final float modelScale = 1.8F; // 0.9x of original 2.0F boss scale

        // Compute pure entity-local -> world mouth offset using a fresh identity PoseStack
        // (avoids camera-relative translation contamination from the render PoseStack)
        if (entity.isAlive() && animState != GoldflameQucusaurEntity.STATE_DORMANT) {
            PoseStack mouthStack = new PoseStack();
            mouthStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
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

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(-modelScale, -modelScale, modelScale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 0xFFFFFFFF);

        // Pulsing molten-gold emissive layer (brightens during Golden Flame form)
        float pulse = entity.isDormant()
                ? 0.28F + 0.10F * Mth.sin(clientSec * 1.6F)
                : (entity.isGoldenFlameActive()
                    ? 0.85F + 0.15F * Mth.sin(clientSec * 8.0F)
                    : 0.65F + 0.20F * Mth.sin(clientSec * 3.5F));
        int alpha = Mth.clamp((int) (pulse * 255.0F), 90, 255);
        int emissiveColor = (alpha << 24) | 0x00FFFFFF;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, emissiveColor);
        poseStack.popPose();


        // Rich 3D Combat VFX (Wing Slash Crescents, Molten Drill Vortex, Shockwave Rings, Blazing Dive Cone, Golden Halo)
        renderCombatVfx(entity, bodyYaw, partialTicks, clientSec, poseStack, buffer);

        // Genshin-style Ground Danger Telegraphs (circle / cone / charge lane / dive target)
        renderTelegraphZones(entity, bodyYaw, partialTicks, clientSec, poseStack, buffer);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /**
     * Smoothly stretches the anticipation windup of melee/breath/dive clips by +0.75s so the
     * visual strike frame lands 1:1 on the extended server impact tick.
     */
    private static float mapExtendedWindupTime(int animState, float t) {
        return switch (animState) {
            case GoldflameQucusaurEntity.STATE_WING_SWIPE ->
                    t < 1.50F ? (t / 1.50F) * 0.75F : 0.75F + (t - 1.50F);
            case GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM, GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA ->
                    t < 1.55F ? (t / 1.55F) * 0.80F : 0.80F + (t - 1.55F);
            case GoldflameQucusaurEntity.STATE_CHARGE_DRILL ->
                    t < 1.35F ? (t / 1.35F) * 0.60F : 0.60F + (t - 1.35F);
            case GoldflameQucusaurEntity.STATE_BREATH_SWEEP ->
                    t < 1.55F ? (t / 1.55F) * 0.80F : 0.80F + (t - 1.55F);
            case GoldflameQucusaurEntity.STATE_FEATHER_BARRAGE ->
                    t < 1.45F ? (t / 1.45F) * 0.70F : 0.70F + (t - 1.45F);
            case GoldflameQucusaurEntity.STATE_DIVE_BOMB ->
                    t < 1.30F ? (t / 1.30F) * 0.55F : 0.55F + (t - 1.30F);
            default -> t;
        };
    }

    /**
     * Shared 4-layer undulating volumetric Goldflame breath torrent + dual helical vortex ribbons
     * (reusing PrimoGeovishapRenderer's volumetric shaderless VertexConsumer architecture).
     */
    public static void renderGoldflameBreathVfx(PoseStack poseStack, VertexConsumer lvc, float yawDeg, float pitchDeg,
                                                double mouthHeight, double forwardOffset, float length,
                                                float clientSec, float fade) {
        if (fade <= 0.02F) return;
        poseStack.pushPose();
        float rad = (float) Math.toRadians(yawDeg);
        poseStack.translate(-Math.sin(rad) * forwardOffset, mouthHeight, Math.cos(rad) * forwardOffset);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitchDeg));
        Matrix4f mat = poseStack.last().pose();

        // 3 turbulent jagged star-faceted flame layers (replaces smooth round cones with roaring asymmetric fire!)
        drawTurbulentFlameJet(lvc, mat, 0.04F, length,        0.26F, 2.05F, 12, 9, clientSec,        0.36F, 235,  52,  18, (int) (95 * fade));
        drawTurbulentFlameJet(lvc, mat, 0.08F, length * 0.92F, 0.18F, 1.32F, 11, 8, clientSec * 1.22F, 0.30F, 255, 148,  22, (int) (155 * fade));
        drawTurbulentFlameJet(lvc, mat, 0.12F, length * 0.78F, 0.09F, 0.52F, 10, 7, clientSec * 1.48F, 0.22F, 255, 244, 172, (int) (215 * fade));

        // 8 licking jagged outer flame-tongue blades racing outward along the torrent
        drawFlameTongues(lvc, mat, 0.12F, length * 0.98F, 0.24F, 2.15F, 14, clientSec, fade);

        // 14 high-speed streaking diamond ember shards flaring off the jet
        drawEmberStreaks(lvc, mat, 0.20F, length * 1.05F, 0.28F, 2.45F, clientSec, fade);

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

            for (int i = 0; i < radSegs; i++) {
                float ang0 = (float) (Math.PI * 2.0D * i / radSegs);
                float ang1 = (float) (Math.PI * 2.0D * (i + 1) / radSegs);

                // Multi-lobe jagged star-flame profile (breaks circular cross-section!)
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
                vc.addVertex(mat, cx0 + c0 * r00, cy0 + s0 * r00, z0).setColor(r, g, b, a0);
                vc.addVertex(mat, cx0 + c1 * r01, cy0 + s1 * r01, z0).setColor(r, g, b, a0);
                vc.addVertex(mat, cx1 + c1 * r11, cy1 + s1 * r11, z1).setColor(r, g, b, a1);
                vc.addVertex(mat, cx1 + c0 * r10, cy1 + s0 * r10, z1).setColor(r, g, b, a1);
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

                // Jagged sawtooth flame-lick flare along each blade
                float spike0 = 0.55F + 0.65F * Math.abs(Mth.sin(u0 * 14.0F - timeSec * 24.0F + t * 1.7F));
                float spike1 = 0.55F + 0.65F * Math.abs(Mth.sin(u1 * 14.0F - timeSec * 24.0F + t * 1.7F));
                float rIn0 = Mth.lerp(u0, rStart * 0.6F, rEnd * 0.55F);
                float rIn1 = Mth.lerp(u1, rStart * 0.6F, rEnd * 0.55F);
                float rOut0 = rIn0 + (0.22F + u0 * 1.15F) * spike0;
                float rOut1 = rIn1 + (0.22F + u1 * 1.15F) * spike1;

                float ang0 = baseAng + u0 * 3.2F * (golden ? 1.0F : -1.0F) - timeSec * (golden ? 7.5F : -6.2F);
                float ang1 = baseAng + u1 * 3.2F * (golden ? 1.0F : -1.0F) - timeSec * (golden ? 7.5F : -6.2F);

                int aIn0 = Mth.clamp((int) (185 * fade * (1.0F - u0 * 0.85F)), 0, 255);
                int aIn1 = Mth.clamp((int) (185 * fade * (1.0F - u1 * 0.85F)), 0, 255);
                int aOut0 = Mth.clamp((int) (120 * fade * (1.0F - u0)), 0, 255);
                int aOut1 = Mth.clamp((int) (120 * fade * (1.0F - u1)), 0, 255);

                float c0 = Mth.cos(ang0), s0 = Mth.sin(ang0);
                float c1 = Mth.cos(ang1), s1 = Mth.sin(ang1);
                vc.addVertex(mat, c0 * rIn0, s0 * rIn0, z0).setColor(255, 240, 155, aIn0);
                vc.addVertex(mat, c0 * rOut0, s0 * rOut0, z0).setColor(cr, cg, cb, aOut0);
                vc.addVertex(mat, c1 * rOut1, s1 * rOut1, z1).setColor(cr, cg, cb, aOut1);
                vc.addVertex(mat, c1 * rIn1, s1 * rIn1, z1).setColor(255, 240, 155, aIn1);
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
            float px = -s * 0.08F, py = c * 0.08F;
            int aHead = Mth.clamp((int) (235 * fade * (1.0F - uHead * 0.7F)), 0, 255);
            int aTail = Mth.clamp((int) (80 * fade * (1.0F - uTail)), 0, 255);
            vc.addVertex(mat, c * radTail - px, s * radTail - py, zTail).setColor(255, 110, 24, aTail);
            vc.addVertex(mat, c * radTail + px, s * radTail + py, zTail).setColor(255, 110, 24, aTail);
            vc.addVertex(mat, c * radHead + px * 0.3F, s * radHead + py * 0.3F, zHead).setColor(255, 248, 185, aHead);
            vc.addVertex(mat, c * radHead - px * 0.3F, s * radHead - py * 0.3F, zHead).setColor(255, 248, 185, aHead);
        }
    }

    private static void renderTelegraphZones(GoldflameQucusaurEntity entity, float bodyYaw, float partialTicks,
                                             float clientSec, PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float ticks = entity.getStateTicks() + partialTicks;
        VertexConsumer lvc = buffer.getBuffer(RenderType.lightning());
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
            drawTelegraphCircle(poseStack, lvc, ox, oy + 0.06D, oz, 9.0F, prog, 255, 78, 28);
        } else if (st == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA && ticks <= 32.0F) {
            float prog = Mth.clamp(ticks / 31.0F, 0.0F, 1.0F);
            drawTelegraphCircle(poseStack, lvc, ox, oy + 0.06D, oz, 13.0F, prog, 255, 118, 24);
            drawTelegraphCircle(poseStack, lvc, ox, oy + 0.08D, oz, 8.8F, prog, 255, 74, 22);
            drawTelegraphCircle(poseStack, lvc, ox, oy + 0.10D, oz, 4.6F, prog, 255, 210, 82);
        } else if (st == GoldflameQucusaurEntity.STATE_BREATH_SWEEP && ticks <= 31.0F) {
            poseStack.pushPose();
            poseStack.translate(ox, oy, oz);
            drawTelegraphCone(poseStack, lvc, lockedYaw, 15.5F, 38.0F, Mth.clamp(ticks / 31.0F, 0.0F, 1.0F));
            poseStack.popPose();
        } else if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE) {
            if (ticks <= 30.0F) {
                poseStack.pushPose();
                poseStack.translate(ox, oy, oz);
                drawTelegraphCone(poseStack, lvc, lockedYaw, 7.6F, 108.0F, Mth.clamp(ticks / 30.0F, 0.0F, 1.0F));
                poseStack.popPose();
            } else if (ticks >= 37.0F && ticks <= 53.0F) {
                poseStack.pushPose();
                poseStack.translate(ox, oy, oz);
                drawTelegraphCone(poseStack, lvc, lockedYaw, 7.6F, 108.0F, Mth.clamp((ticks - 37.0F) / 16.0F, 0.0F, 1.0F));
                poseStack.popPose();
            } else if (ticks >= 61.0F && ticks <= 75.0F) {
                drawTelegraphCircle(poseStack, lvc, ox, oy + 0.06D, oz, 6.8F, Mth.clamp((ticks - 61.0F) / 14.0F, 0.0F, 1.0F), 255, 130, 24);
            }
        } else if (st == GoldflameQucusaurEntity.STATE_CHARGE_DRILL && ticks <= 27.0F) {
            poseStack.pushPose();
            poseStack.translate(ox, oy, oz);
            drawTelegraphLane(poseStack, lvc, lockedYaw, 3.6F, 16.0F, Mth.clamp(ticks / 27.0F, 0.0F, 1.0F));
            poseStack.popPose();
        } else if (st == GoldflameQucusaurEntity.STATE_DIVE_BOMB && ticks <= 40.0F) {
            Vec3 tgt = entity.getSyncedDiveTarget();
            float rad = entity.isFeatherBrokenThisCycle() ? 5.5F : 8.0F;
            float prog = Mth.clamp(ticks / 26.0F, 0.0F, 1.0F);
            drawTelegraphCircle(poseStack, lvc, tgt.x - ex, tgt.y - ey + 0.08D, tgt.z - ez,
                    rad, prog, 255, 56, 22);
        }
    }

    private static void renderCombatVfx(GoldflameQucusaurEntity entity, float bodyYaw, float partialTicks,
                                        float clientSec, PoseStack poseStack, MultiBufferSource buffer) {
        int st = entity.getAnimState();
        float t = entity.getStateTicks() + partialTicks;
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());

        // 1. Golden Flame Form rotating solar aura halo around the boss
        if (entity.isGoldenFlameActive() && st != GoldflameQucusaurEntity.STATE_DORMANT && st != GoldflameQucusaurEntity.STATE_DEATH_COLLAPSE) {
            float pulse = 0.78F + 0.22F * Mth.sin(clientSec * 7.5F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 2.3D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(clientSec * 85.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(18.0F));
            drawGlowingRing(vc, poseStack.last().pose(), 3.6F, 4.15F, 32, 255, 185, 42, (int) (135 * pulse));
            poseStack.mulPose(Axis.XP.rotationDegrees(-36.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-clientSec * 140.0F));
            drawGlowingRing(vc, poseStack.last().pose(), 3.1F, 3.45F, 28, 255, 92, 24, (int) (115 * pulse));
            poseStack.popPose();
        }

        // 2. Wing Swipe 3-hit combo: 3D sweeping golden-crimson flame slash crescents + Cyclone Dash ring
        if (st == GoldflameQucusaurEntity.STATE_WING_SWIPE) {
            float lockedYaw = entity.getSyncedTelegraphYaw();
            if (t >= 27.0F && t <= 36.0F) {
                float p = Mth.clamp((t - 27.0F) / 9.0F, 0.0F, 1.0F);
                float fade = 1.0F - Math.abs(p - 0.45F) * 1.65F;
                float leadDeg = lockedYaw + 105.0F - p * 215.0F;
                drawFlameSlashCrescent(poseStack, vc, leadDeg, 130.0F, 1.0F, 3.0F, 7.9F, 1.75F, Mth.clamp(fade, 0.0F, 1.0F));
            } else if (t >= 50.0F && t <= 59.0F) {
                float p = Mth.clamp((t - 50.0F) / 9.0F, 0.0F, 1.0F);
                float fade = 1.0F - Math.abs(p - 0.45F) * 1.65F;
                float leadDeg = lockedYaw - 105.0F + p * 215.0F;
                drawFlameSlashCrescent(poseStack, vc, leadDeg, 130.0F, -1.0F, 3.0F, 7.9F, 1.85F, Mth.clamp(fade, 0.0F, 1.0F));
            } else if (t >= 73.0F && t <= 86.0F) {
                float p = Mth.clamp((t - 73.0F) / 13.0F, 0.0F, 1.0F);
                float fade = p < 0.2F ? p / 0.2F : (p > 0.75F ? (1.0F - p) / 0.25F : 1.0F);
                float leadDeg = bodyYaw - p * 540.0F;
                drawFlameSlashCrescent(poseStack, vc, leadDeg, 165.0F, 1.0F, 2.6F, 7.2F, 1.55F, fade);
                drawFlameSlashCrescent(poseStack, vc, leadDeg + 180.0F, 145.0F, 1.0F, 2.2F, 6.2F, 2.35F, fade * 0.85F);
            }
        }

        // 3. Shockwave Slam: expanding molten shockwave ring + upward flame crown on impact
        if (st == GoldflameQucusaurEntity.STATE_SHOCKWAVE_SLAM && t >= 31.0F && t <= 44.0F) {
            float p = Mth.clamp((t - 31.0F) / 13.0F, 0.0F, 1.0F);
            float fade = 1.0F - p * p;
            float rOut = Mth.lerp(p, 2.2F, 9.6F);
            float rIn = Math.max(0.5F, rOut - 1.65F);
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.22D + p * 0.35D, 0.0D);
            drawGlowingRing(vc, poseStack.last().pose(), rIn, rOut, 40, 255, 135, 28, (int) (215 * fade));
            drawGlowingRing(vc, poseStack.last().pose(), Math.max(0.4F, rOut - 0.55F), rOut, 40, 255, 240, 155, (int) (240 * fade));
            poseStack.popPose();
        }

        // 4. Pyro Ring Nova: 3 expanding concentric golden-crimson eruption rings
        if (st == GoldflameQucusaurEntity.STATE_PYRO_RING_NOVA && t >= 31.0F && t <= 62.0F) {
            for (int wave = 0; wave < 3; wave++) {
                float wt = t - (31.0F + wave * 10.0F);
                if (wt >= 0.0F && wt <= 12.0F) {
                    float p = Mth.clamp(wt / 12.0F, 0.0F, 1.0F);
                    float fade = 1.0F - p * p;
                    float baseR = wave == 0 ? 1.8F : (wave == 1 ? 4.4F : 8.4F);
                    float endR = wave == 0 ? 5.2F : (wave == 1 ? 9.4F : 13.6F);
                    float rOut = Mth.lerp(p, baseR, endR);
                    float rIn = Math.max(0.4F, rOut - 1.45F);
                    poseStack.pushPose();
                    poseStack.translate(0.0D, 0.24D + p * 0.55D, 0.0D);
                    drawGlowingRing(vc, poseStack.last().pose(), rIn, rOut, 44, 255, 110 + wave * 25, 24, (int) (220 * fade));
                    drawGlowingRing(vc, poseStack.last().pose(), Math.max(0.4F, rOut - 0.50F), rOut, 44, 255, 245, 168, (int) (245 * fade));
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
            drawTurbulentFlameJet(vc, mat, -3.5F, 5.2F, 2.55F, 0.35F, 10, 10, clientSec * 1.9F, 0.28F, 255, 115, 22, (int) (145 * fade));
            drawFlameTongues(vc, mat, -3.2F, 5.0F, 2.35F, 0.25F, 12, clientSec * 2.2F, fade);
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
            drawTurbulentFlameJet(vc, mat, -2.5F, 5.5F, 2.8F, 0.45F, 10, 10, clientSec * 2.1F, 0.32F, 255, 92, 18, (int) (165 * fade));
            drawFlameTongues(vc, mat, -2.2F, 5.2F, 2.6F, 0.30F, 12, clientSec * 2.4F, fade);
            poseStack.popPose();
        }
    }

    private static void drawGlowingRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs,
                                        int r, int g, int b, int alpha) {
        if (alpha <= 4) return;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, alpha / 3);
            vc.addVertex(mat, c0 * rOut, 0.0F, s0 * rOut).setColor(r, g, b, alpha);
            vc.addVertex(mat, c1 * rOut, 0.0F, s1 * rOut).setColor(r, g, b, alpha);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, alpha / 3);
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
            int aGlow0 = Mth.clamp((int) (185 * alphaMul * taper0), 0, 255);
            int aGlow1 = Mth.clamp((int) (185 * alphaMul * taper1), 0, 255);

            // Inner crimson-orange flame body
            vc.addVertex(m, dx0 * rIn, -0.18F, dz0 * rIn).setColor(235, 58, 18, 0);
            vc.addVertex(m, dx0 * rm0,  0.00F, dz0 * rm0).setColor(255, 138, 24, aGlow0);
            vc.addVertex(m, dx1 * rm1,  0.00F, dz1 * rm1).setColor(255, 138, 24, aGlow1);
            vc.addVertex(m, dx1 * rIn, -0.18F, dz1 * rIn).setColor(235, 58, 18, 0);

            // Outer blazing white-gold razor edge
            vc.addVertex(m, dx0 * rm0,  0.00F, dz0 * rm0).setColor(255, 170, 32, aGlow0);
            vc.addVertex(m, dx0 * ro0,  0.14F, dz0 * ro0).setColor(255, 248, 178, aCore0);
            vc.addVertex(m, dx1 * ro1,  0.14F, dz1 * ro1).setColor(255, 248, 178, aCore1);
            vc.addVertex(m, dx1 * rm1,  0.00F, dz1 * rm1).setColor(255, 170, 32, aGlow1);
        }
        poseStack.popPose();
    }

    private static void drawTelegraphCircle(PoseStack poseStack, VertexConsumer vc, double ox, double oy, double oz,
                                            float radius, float progress, int r, int g, int b) {
        poseStack.pushPose();
        poseStack.translate(ox, oy, oz);
        Matrix4f mat = poseStack.last().pose();
        int segs = 36;
        float fillR = Math.max(0.25F, radius * progress);
        int ringA = 205;
        int fillA = (int) (75 + 85 * progress);
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            // Outer border ring
            float rIn = Math.max(0.1F, radius - 0.35F);
            vc.addVertex(mat, c0 * rIn, 0.0F, s0 * rIn).setColor(r, g, b, ringA);
            vc.addVertex(mat, c1 * rIn, 0.0F, s1 * rIn).setColor(r, g, b, ringA);
            vc.addVertex(mat, c1 * radius, 0.0F, s1 * radius).setColor(255, 226, 118, ringA);
            vc.addVertex(mat, c0 * radius, 0.0F, s0 * radius).setColor(255, 226, 118, ringA);
            // Expanding inner warning fill
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(r, g, b, fillA / 2);
            vc.addVertex(mat, c0 * fillR, 0.01F, s0 * fillR).setColor(r, g, b, fillA);
            vc.addVertex(mat, c1 * fillR, 0.01F, s1 * fillR).setColor(r, g, b, fillA);
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(r, g, b, fillA / 2);
        }
        poseStack.popPose();
    }

    private static void drawTelegraphCone(PoseStack poseStack, VertexConsumer vc, float bodyYaw,
                                          float radius, float halfAngleDeg, float progress) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.06D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        int segs = 18;
        float halfRad = (float) Math.toRadians(halfAngleDeg);
        float fillR = Math.max(0.5F, radius * progress);
        int fillA = (int) (75 + 95 * progress);
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.lerp(i / (float) segs, -halfRad, halfRad);
            float a1 = Mth.lerp((i + 1) / (float) segs, -halfRad, halfRad);
            float x0 = Mth.sin(a0), z0 = -Mth.cos(a0);
            float x1 = Mth.sin(a1), z1 = -Mth.cos(a1);
            // Outer arc
            float rIn = radius - 0.35F;
            vc.addVertex(mat, x0 * rIn, 0.0F, z0 * rIn).setColor(255, 92, 24, 210);
            vc.addVertex(mat, x1 * rIn, 0.0F, z1 * rIn).setColor(255, 92, 24, 210);
            vc.addVertex(mat, x1 * radius, 0.0F, z1 * radius).setColor(255, 224, 112, 215);
            vc.addVertex(mat, x0 * radius, 0.0F, z0 * radius).setColor(255, 224, 112, 215);
            // Inner progress wedge
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(255, 72, 20, fillA / 2);
            vc.addVertex(mat, x0 * fillR, 0.01F, z0 * fillR).setColor(255, 112, 28, fillA);
            vc.addVertex(mat, x1 * fillR, 0.01F, z1 * fillR).setColor(255, 112, 28, fillA);
            vc.addVertex(mat, 0.0F, 0.01F, 0.0F).setColor(255, 72, 20, fillA / 2);
        }
        poseStack.popPose();
    }

    private static void drawTelegraphLane(PoseStack poseStack, VertexConsumer vc, float bodyYaw,
                                          float halfWidth, float length, float progress) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.06D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        Matrix4f mat = poseStack.last().pose();
        float curL = Math.max(1.0F, length * progress);
        int fillA = (int) (80 + 100 * progress);
        // Outer outline rectangle
        vc.addVertex(mat, -halfWidth, 0.0F, 0.0F).setColor(255, 80, 22, 110);
        vc.addVertex(mat,  halfWidth, 0.0F, 0.0F).setColor(255, 80, 22, 110);
        vc.addVertex(mat,  halfWidth, 0.0F, -length).setColor(255, 218, 96, 150);
        vc.addVertex(mat, -halfWidth, 0.0F, -length).setColor(255, 218, 96, 150);
        // Advancing charge progress fill
        vc.addVertex(mat, -halfWidth * 0.85F, 0.015F, 0.0F).setColor(255, 110, 28, fillA);
        vc.addVertex(mat,  halfWidth * 0.85F, 0.015F, 0.0F).setColor(255, 110, 28, fillA);
        vc.addVertex(mat,  halfWidth * 0.85F, 0.015F, -curL).setColor(255, 240, 140, fillA);
        vc.addVertex(mat, -halfWidth * 0.85F, 0.015F, -curL).setColor(255, 240, 140, fillA);
        poseStack.popPose();
    }
}
