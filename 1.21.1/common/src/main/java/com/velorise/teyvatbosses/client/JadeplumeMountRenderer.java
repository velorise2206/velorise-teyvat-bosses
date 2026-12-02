package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.client.model.BedrockAnimationLoader;
import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Renderer for {@link JadeplumeMountEntity} sharing {@link JadeplumeTerrorshroomModel}
 * at {@code 0.68x} scale with:
 * <ul>
 *   <li>Smooth 0.24s smoothstep crossfade blending via {@code BedrockAnimationLoader.applyBbmodelWeighted}.</li>
 *   <li>Speed-scaled stride cycle during walking/sprinting and subtle aerodynamic turning roll.</li>
 *   <li>Live rider crosshair neck/head tracking ({@code neck_1}, {@code neck_2}, {@code head}).</li>
 *   <li>Exact live forward-kinematics {@code root -> pelvis -> torso} saddle sync so the rider stays
 *       locked 1:1 to the bird's back on every stride, jump, peck, and charge.</li>
 * </ul>
 */
public class JadeplumeMountRenderer extends EntityRenderer<JadeplumeMountEntity> {
    public static final float MOUNT_SCALE = 0.68F;
    private static final float BLEND_DURATION_SEC = 0.24F;

    private static final class BlendState {
        String prevClip;
        float prevTimeSec;
        String curClip;
        float blendStartSec;
        float lastClientSec;
        float lastAnimSec;
        float strideAnimSec;
    }

    private final Map<JadeplumeMountEntity, BlendState> blendStates = new WeakHashMap<>();
    private final JadeplumeTerrorshroomModel<JadeplumeMountEntity> bodyModel;
    private final JadeplumeTerrorshroomModel<JadeplumeMountEntity> emissiveModel;

    public JadeplumeMountRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bodyModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION));
        this.emissiveModel = new JadeplumeTerrorshroomModel<>(ctx.bakeLayer(JadeplumeTerrorshroomModel.LAYER_LOCATION_EMISSIVE));
        this.shadowRadius = 1.35F;
    }

    @Override
    public ResourceLocation getTextureLocation(JadeplumeMountEntity entity) {
        return JadeplumeTerrorshroomRenderer.TEXTURE;
    }

    @Override
    public void render(JadeplumeMountEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float clientSec = (entity.tickCount + partialTicks) / 20.0F;
        int act = entity.getActionState();
        float actionSec = (entity.getActionTicks() + partialTicks) / 20.0F;
        boolean usesActionClock = (act == JadeplumeMountEntity.ACTION_PECK
                || act == JadeplumeMountEntity.ACTION_TAIL_WHIP
                || act == JadeplumeMountEntity.ACTION_SPORE_NOVA
                || act == JadeplumeMountEntity.ACTION_BARRAGE);
        float curAnimSec = usesActionClock ? actionSec : clientSec;

        String targetClipName = entity.getActiveAnimationClip();
        BlendState st = blendStates.computeIfAbsent(entity, e -> {
            BlendState b = new BlendState();
            b.curClip = targetClipName;
            b.blendStartSec = clientSec - BLEND_DURATION_SEC;
            b.lastClientSec = clientSec;
            return b;
        });

        float dt = Math.max(0.0F, Math.min(0.15F, clientSec - st.lastClientSec));
        st.lastClientSec = clientSec;

        if ("walk".equals(targetClipName) || "furious_charge".equals(targetClipName)) {
            double hSpeed = Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
            float mult = "walk".equals(targetClipName) ? 4.8F : 4.0F;
            float pace = Mth.clamp((float) (hSpeed * mult), 0.75F, 2.20F);
            st.strideAnimSec += dt * pace;
            curAnimSec = st.strideAnimSec;
        }

        if (!targetClipName.equals(st.curClip)) {
            st.prevClip = st.curClip;
            st.prevTimeSec = st.lastAnimSec;
            st.curClip = targetClipName;
            st.blendStartSec = clientSec;
        } else if (st.prevClip != null) {
            st.prevTimeSec += dt;
        }
        st.lastAnimSec = curAnimSec;

        float rawBlend = Mth.clamp((clientSec - st.blendStartSec) / BLEND_DURATION_SEC, 0.0F, 1.0F);
        float blend = rawBlend * rawBlend * (3.0F - 2.0F * rawBlend);

        bodyModel.resetPose();
        BedrockAnimationLoader.Clip curClip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", st.curClip);
        if (st.prevClip != null && blend < 0.999F) {
            BedrockAnimationLoader.Clip prevClip = BedrockAnimationLoader.getClip("jadeplume_terrorshroom", st.prevClip);
            if (prevClip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, prevClip, st.prevTimeSec, 1.0F - blend, true);
            }
            if (curClip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, curClip, curAnimSec, blend, false);
            }
        } else {
            st.prevClip = null;
            if (curClip != null) {
                BedrockAnimationLoader.applyBbmodelWeighted(bodyModel::getBone, curClip, curAnimSec, 1.0F, false);
            }
        }

        // Feather-glide wing spread when airborne & gliding
        if (!entity.onGround() && entity.isGlidingMount()) {
            float flap = Mth.sin(clientSec * 11.0F) * 0.24F;
            var wl = bodyModel.getBone("wing_l_base");
            var wr = bodyModel.getBone("wing_r_base");
            if (wl != null) wl.zRot -= 0.75F + flap;
            if (wr != null) wr.zRot += 0.75F + flap;
        }

        // Dynamically aim neck & head along rider's live crosshair yaw/pitch
        LivingEntity ctrlRider = entity.getControllingPassenger();
        if (ctrlRider != null && act != JadeplumeMountEntity.ACTION_TAIL_WHIP) {
            float riderYaw = Mth.rotLerp(partialTicks, ctrlRider.yRotO, ctrlRider.getYRot());
            float riderPitch = Mth.clamp(Mth.lerp(partialTicks, ctrlRider.xRotO, ctrlRider.getXRot()), -40.0F, 40.0F);
            float relYaw = Mth.clamp(Mth.wrapDegrees(riderYaw - bodyYaw), -48.0F, 48.0F);
            float pitchRad = riderPitch * Mth.DEG_TO_RAD;
            float yawRad = relYaw * Mth.DEG_TO_RAD;
            String[] neckChain = {"neck_1", "neck_2", "head"};
            float[] pitchWeights = {0.25F, 0.35F, 0.40F};
            float[] yawWeights = {0.25F, 0.35F, 0.40F};
            for (int i = 0; i < neckChain.length; i++) {
                var bone = bodyModel.getBone(neckChain[i]);
                if (bone != null) {
                    bone.xRot += pitchRad * pitchWeights[i];
                    bone.yRot += yawRad * yawWeights[i];
                }
            }
        }

        emissiveModel.copyPoseFrom(bodyModel);
        syncRiderToAnimatedSaddle(entity, bodyModel);

        float smoothBank = Mth.lerp(partialTicks, entity.getPrevBankRoll(), entity.getBankRoll());

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (Math.abs(smoothBank) > 0.05F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(smoothBank));
        }
        poseStack.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0));
        VertexConsumer bodyVc = buffer.getBuffer(RenderType.entityCutout(JadeplumeTerrorshroomRenderer.TEXTURE));
        bodyModel.renderToBuffer(poseStack, bodyVc, packedLight, overlay, 0xFFFFFFFF);

        // Glowing Dendro emerald emissive pass -> shifts to electric purple during Activated Overdrive!
        boolean overdrive = entity.isOverdriveActive();
        float pulse = overdrive
                ? 0.85F + 0.15F * Mth.sin(clientSec * 9.0F)
                : 0.65F + 0.18F * Mth.sin(clientSec * 3.5F);
        int alpha = Mth.clamp((int) (pulse * 255.0F), 140, 255);
        int rgb = overdrive ? 0xD87AFF : 0x7CFF8A;
        VertexConsumer emVc = buffer.getBuffer(RenderType.entityTranslucentEmissive(JadeplumeTerrorshroomRenderer.EMISSIVE_TEXTURE, false));
        emissiveModel.renderToBuffer(poseStack, emVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (alpha << 24) | rgb);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /**
     * Evaluates the exact live forward-kinematics transform of {@code root -> pelvis -> torso}
     * and pushes the animated displacement and tilt to {@link JadeplumeMountEntity} so the rider stays
     * locked 1:1 to the bird's back on every stride, leap, peck, and charge.
     */
    private static void syncRiderToAnimatedSaddle(
            JadeplumeMountEntity entity,
            JadeplumeTerrorshroomModel<JadeplumeMountEntity> model
    ) {
        var root = model.getBone("root");
        var pelvis = model.getBone("pelvis");
        var torso = model.getBone("torso");
        if (root == null || pelvis == null || torso == null) return;

        PoseStack fk = new PoseStack();
        fk.scale(-MOUNT_SCALE, -MOUNT_SCALE, MOUNT_SCALE);
        fk.translate(0.0D, -1.501D, 0.0D);
        root.translateAndRotate(fk);
        pelvis.translateAndRotate(fk);
        torso.translateAndRotate(fk);

        var mat = fk.last().pose();
        // Top-back seat reference on torso (c_3 top is at y=-11.4px, z=-0.5px in torso-local pixels)
        Vector3f seatPos = mat.transformPosition(new Vector3f(0.0F, -11.4F / 16.0F, -0.5F / 16.0F));
        Vector3f seatUp  = mat.transformPosition(new Vector3f(0.0F, -27.4F / 16.0F, -0.5F / 16.0F));
        Vector3f upDir = seatUp.sub(seatPos).normalize();

        // Bind-pose reference at 0.68x scale: Y = 37.4/16 * 0.68 = 1.5895, Z = (1.5 - 0.5)/16 * 0.68 = 0.0425
        float dx = seatPos.x;
        float dy = seatPos.y - 1.5895F;
        float dz = seatPos.z - 0.0425F;
        float pitchDeg = (float) Math.toDegrees(Math.atan2(upDir.z, Math.max(0.05F, upDir.y)));
        float rollDeg  = (float) Math.toDegrees(Math.atan2(-upDir.x, Math.max(0.05F, upDir.y)));

        entity.setClientSaddleSync(
                Mth.clamp(dx, -0.75F, 0.75F),
                Mth.clamp(dy, -0.85F, 0.85F),
                Mth.clamp(dz, -0.85F, 0.85F),
                Mth.clamp(pitchDeg, -34.0F, 34.0F),
                Mth.clamp(rollDeg, -26.0F, 26.0F)
        );
    }
}
