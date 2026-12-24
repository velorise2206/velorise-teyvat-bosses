package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.client.model.JadeplumeTerrorshroomModel;
import com.velorise.teyvatbosses.client.model.SmoothPoseBlender;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Critically-damped spring-chain secondary physics for the Jadeplume Terrorshroom's
 * 5 three-segment tail plumes ({@code feather_* -> *_mid -> *_tip}), 4 two-segment
 * glowing eye-spot webs ({@code web_* -> *_tip}), glowing whiskers ({@code whisker_* -> *_tip}),
 * and curled crest antennae ({@code antenna_l/r}).
 *
 * <p>Shared by both {@link JadeplumeMountRenderer} and {@link JadeplumeTerrorshroomRenderer}.
 * Modifies only appendage bones (never {@code pelvis}/{@code torso}), preserving FK saddle
 * alignment and drift-free pose snapshots.</p>
 */
public final class JadeplumeTailPhysics {
    private static final String[] FEATHERS = {"feather_c", "feather_l1", "feather_r1", "feather_l2", "feather_r2"};
    private static final float[] FEATHER_SIDE = {0.0F, 1.0F, -1.0F, 1.65F, -1.65F};
    private static final float[] FEATHER_PHASE = {0.0F, 0.45F, 0.52F, 0.92F, 0.98F};

    private static final String[] WEBS = {"web_l1", "web_r1", "web_l2", "web_r2"};
    private static final float[] WEB_SIDE = {0.5F, -0.5F, 1.35F, -1.35F};
    private static final float[] WEB_PHASE = {0.22F, 0.28F, 0.68F, 0.74F};

    private JadeplumeTailPhysics() {}

    /** Per-entity spring-chain state kept inside renderer weak maps. */
    public static final class State {
        boolean initialized = false;
        float prevBodyYaw = 0.0F;
        float prevVerticalVel = 0.0F;
        float smoothHSpeed = 0.0F;
        float smoothWeight = 1.0F;
        float landBounceImpulse = 0.0F;

        // 3-stage cascaded pitch/wind-drag springs (root -> mid -> tip)
        final SmoothPoseBlender.SpringChannel pitchRoot = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel pitchMid  = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel pitchTip  = new SmoothPoseBlender.SpringChannel();

        // 3-stage cascaded centrifugal turn-lag springs (root -> mid -> tip)
        final SmoothPoseBlender.SpringChannel turnRoot  = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel turnMid   = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel turnTip   = new SmoothPoseBlender.SpringChannel();

        // Aerodynamic fan tuck/spread spring
        final SmoothPoseBlender.SpringChannel fanTuck   = new SmoothPoseBlender.SpringChannel();

        // Whisker & crest antenna spring channels
        final SmoothPoseBlender.SpringChannel tendrilPitch = new SmoothPoseBlender.SpringChannel();
        final SmoothPoseBlender.SpringChannel tendrilSway  = new SmoothPoseBlender.SpringChannel();
    }

    /**
     * Steps all spring chains and applies additive secondary motion to the 47-bone model.
     */
    public static void apply(
            JadeplumeTerrorshroomModel<?> model,
            State st,
            float dt,
            float clientSec,
            float bodyYawDeg,
            float hSpeed,
            float vSpeed,
            float bankRollDeg,
            float climbFrac,
            float targetWeight,
            boolean energized
    ) {
        if (!st.initialized) {
            st.prevBodyYaw = bodyYawDeg;
            st.prevVerticalVel = vSpeed;
            st.smoothHSpeed = hSpeed;
            st.smoothWeight = targetWeight;
            st.initialized = true;
        }

        float safeDt = Mth.clamp(dt, 0.001F, 0.05F);

        float speedAlpha = 1.0F - (float) Math.exp(-safeDt * 12.0F);
        st.smoothHSpeed = Mth.lerp(speedAlpha, st.smoothHSpeed, Mth.clamp(hSpeed, 0.0F, 1.2F));
        st.smoothWeight = Mth.lerp(1.0F - (float) Math.exp(-safeDt * 10.0F), st.smoothWeight, Mth.clamp(targetWeight, 0.0F, 1.0F));

        float deltaYawDeg = Mth.wrapDegrees(bodyYawDeg - st.prevBodyYaw);
        st.prevBodyYaw = bodyYawDeg;
        float yawRate = Mth.clamp((deltaYawDeg * Mth.DEG_TO_RAD) / safeDt, -5.5F, 5.5F);

        if (st.prevVerticalVel < -0.18F && vSpeed > -0.04F) {
            st.landBounceImpulse = Mth.clamp(-st.prevVerticalVel * 0.65F, 0.0F, 0.38F);
        } else {
            st.landBounceImpulse *= (float) Math.exp(-safeDt * 14.0F);
        }
        st.prevVerticalVel = vSpeed;

        float runFactor = Mth.clamp(st.smoothHSpeed / 0.36F, 0.0F, 1.15F);

        float windDragTarget = -0.26F * runFactor
                - Mth.clamp(vSpeed * 0.72F, -0.34F, 0.34F)
                + st.landBounceImpulse * 0.55F
                - climbFrac * 0.24F;
        float pRoot = st.pitchRoot.update(windDragTarget, 8.5F, safeDt);
        float pMid  = st.pitchMid.update(pRoot * 1.18F, 6.4F, safeDt);
        float pTip  = st.pitchTip.update(pMid * 1.22F, 4.8F, safeDt);

        float turnTarget = Mth.clamp(-yawRate * 0.11F - bankRollDeg * Mth.DEG_TO_RAD * 0.48F, -0.45F, 0.45F);
        float tRoot = st.turnRoot.update(turnTarget, 9.8F, safeDt);
        float tMid  = st.turnMid.update(tRoot * 1.15F, 7.0F, safeDt);
        float tTip  = st.turnTip.update(tMid * 1.20F, 4.9F, safeDt);

        float tuckTarget = Mth.clamp(runFactor * 0.14F + climbFrac * 0.18F, 0.0F, 0.28F);
        float tuck = st.fanTuck.update(tuckTarget, 8.2F, safeDt);

        float tendrilPitchTarget = -0.34F * runFactor - Mth.clamp(vSpeed * 0.65F, -0.28F, 0.28F) - st.landBounceImpulse * 0.45F;
        float tendrilSwayTarget = Mth.clamp(-yawRate * 0.095F - bankRollDeg * Mth.DEG_TO_RAD * 0.35F, -0.38F, 0.38F);
        float tnPitch = st.tendrilPitch.update(tendrilPitchTarget, 8.4F, safeDt);
        float tnSway  = st.tendrilSway.update(tendrilSwayTarget, 6.6F, safeDt);

        float w = st.smoothWeight;
        if (w <= 0.002F) return;

        float flutterFreq = (energized ? 4.4F : 2.2F) + runFactor * 2.1F;
        float flutterAmp  = (energized ? 0.026F : 0.014F) + runFactor * 0.018F;

        ModelPart tailRoot = model.getBone("tail_fan_root");
        if (tailRoot != null) {
            tailRoot.xRot += (pRoot * 0.45F + Mth.sin(clientSec * flutterFreq) * flutterAmp * 0.45F) * w;
            tailRoot.yRot += (tRoot * 0.55F) * w;
            tailRoot.zRot += (tRoot * 0.38F + Mth.cos(clientSec * flutterFreq * 0.72F) * flutterAmp * 0.35F) * w;
        }

        for (int i = 0; i < FEATHERS.length; i++) {
            String fName = FEATHERS[i];
            float side = FEATHER_SIDE[i];
            float ph = FEATHER_PHASE[i];
            float outerBoost = 1.0F + 0.18F * Math.abs(side);

            ModelPart fBase = model.getBone(fName);
            if (fBase != null) {
                float fl0 = Mth.sin(clientSec * flutterFreq - ph) * flutterAmp * 0.65F;
                fBase.xRot += (pRoot * 0.38F * outerBoost + fl0) * w;
                fBase.yRot += (tRoot * 0.42F) * w;
                fBase.zRot += (tuck * side * 0.85F + tRoot * 0.25F) * w;
            }

            ModelPart fMid = model.getBone(fName + "_mid");
            if (fMid != null) {
                float fl1 = Mth.sin(clientSec * flutterFreq - ph - 0.72F) * flutterAmp * 0.95F;
                fMid.xRot += (pMid * 0.52F * outerBoost + fl1) * w;
                fMid.yRot += (tMid * 0.48F) * w;
                fMid.zRot += (tuck * side * 0.25F + tMid * 0.34F + fl1 * 0.32F * side) * w;
            }

            ModelPart fTip = model.getBone(fName + "_tip");
            if (fTip != null) {
                float fl2 = Mth.sin(clientSec * flutterFreq - ph - 1.48F) * flutterAmp * 1.25F;
                fTip.xRot += (pTip * 0.68F * outerBoost + fl2) * w;
                fTip.yRot += (tTip * 0.55F) * w;
                fTip.zRot += (tTip * 0.44F + fl2 * 0.45F * side) * w;
            }
        }

        for (int i = 0; i < WEBS.length; i++) {
            String wName = WEBS[i];
            float side = WEB_SIDE[i];
            float ph = WEB_PHASE[i];
            float outerBoost = 1.0F + 0.15F * Math.abs(side);

            ModelPart wBase = model.getBone(wName);
            if (wBase != null) {
                float fl0 = Mth.sin(clientSec * flutterFreq - ph) * flutterAmp * 0.60F;
                wBase.xRot += (pRoot * 0.36F * outerBoost + fl0) * w;
                wBase.yRot += (tRoot * 0.38F) * w;
                wBase.zRot += (tuck * side * 0.80F + tRoot * 0.22F) * w;
            }

            ModelPart wTip = model.getBone(wName + "_tip");
            if (wTip != null) {
                float fl1 = Mth.sin(clientSec * flutterFreq - ph - 0.78F) * flutterAmp * 0.90F;
                wTip.xRot += (pMid * 0.50F * outerBoost + fl1) * w;
                wTip.yRot += (tMid * 0.44F) * w;
                wTip.zRot += (tuck * side * 0.22F + tMid * 0.30F) * w;
            }
        }

        float whFl0 = Mth.sin(clientSec * (flutterFreq * 0.90F) - 0.3F) * flutterAmp * 0.75F;
        float whFl1 = Mth.sin(clientSec * (flutterFreq * 0.90F) - 1.1F) * flutterAmp * 1.15F;
        ModelPart whL = model.getBone("whisker_l");
        ModelPart whR = model.getBone("whisker_r");
        ModelPart whLT = model.getBone("whisker_l_tip");
        ModelPart whRT = model.getBone("whisker_r_tip");
        if (whL != null) {
            whL.xRot += (tnPitch * 0.55F + whFl0) * w;
            whL.zRot += (tnSway * 0.50F + Math.abs(runFactor) * 0.08F) * w;
        }
        if (whR != null) {
            whR.xRot += (tnPitch * 0.55F + whFl0) * w;
            whR.zRot += (tnSway * 0.50F - Math.abs(runFactor) * 0.08F) * w;
        }
        if (whLT != null) {
            whLT.xRot += (tnPitch * 0.80F + whFl1) * w;
            whLT.zRot += (tnSway * 0.65F) * w;
        }
        if (whRT != null) {
            whRT.xRot += (tnPitch * 0.80F + whFl1) * w;
            whRT.zRot += (tnSway * 0.65F) * w;
        }

        ModelPart antL = model.getBone("antenna_l");
        ModelPart antR = model.getBone("antenna_r");
        float antFl = Mth.sin(clientSec * (flutterFreq * 1.05F)) * flutterAmp * 1.00F;
        if (antL != null) {
            antL.xRot += (tnPitch * 0.65F + antFl) * w;
            antL.zRot += (tnSway * 0.45F + antFl * 0.4F) * w;
        }
        if (antR != null) {
            antR.xRot += (tnPitch * 0.65F - antFl * 0.85F) * w;
            antR.zRot += (tnSway * 0.45F - antFl * 0.4F) * w;
        }
    }
}
