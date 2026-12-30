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
    private static final float TWO_PI = (float) (Math.PI * 2.0D);
    private static final String[] FEATHERS = {"feather_c", "feather_l1", "feather_r1", "feather_l2", "feather_r2"};
    private static final float[] FEATHER_SIDE = {0.0F, 0.52F, -0.52F, 1.14F, -1.14F};
    private static final float[] FEATHER_PHASE = {0.0F, 0.45F, 0.52F, 0.92F, 0.98F};

    private static final String[] WEBS = {"web_l1", "web_r1", "web_l2", "web_r2"};
    private static final float[] WEB_SIDE = {0.26F, -0.26F, 0.83F, -0.83F};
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
        float flutterPhase = 0.0F;
        float swayPhase = 0.0F;
        float whiskerPhase = 0.0F;
        float antennaPhase = 0.0F;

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
     *
     * @param model        Active {@link JadeplumeTerrorshroomModel} after keyframe evaluation.
     * @param st           Per-entity spring state.
     * @param dt           Frame delta time in seconds.
     * @param clientSec    Monotonic client time in seconds.
     * @param bodyYawDeg   Current interpolated entity body yaw in degrees.
     * @param hSpeed       Horizontal movement speed in blocks/tick.
     * @param vSpeed       Vertical movement velocity in blocks/tick (+up, -down).
     * @param bankRollDeg  Mount bank roll in degrees (0 for boss).
     * @param climbFrac    Mount wall-climb fraction in [0, 1] (0 for boss).
     * @param targetWeight Desired physics influence weight in [0, 1] (blends smoothly during skills).
     * @param energized    True during Activated / Overdrive for heightened flutter energy.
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

        boolean advance = dt > 1.0E-5F;
        float pRoot, pMid, pTip;
        float tRoot, tMid, tTip;
        float tuck;
        float tnPitch, tnSway;
        float runFactor;
        float flutterFreq;
        float flutterAmp;

        if (advance) {
            float safeDt = Mth.clamp(dt, 0.001F, 0.05F);

            // Smooth speed & blend weight so entering/exiting skills never pops
            float speedAlpha = 1.0F - (float) Math.exp(-safeDt * 12.0F);
            st.smoothHSpeed = Mth.lerp(speedAlpha, st.smoothHSpeed, Mth.clamp(hSpeed, 0.0F, 1.2F));
            st.smoothWeight = Mth.lerp(1.0F - (float) Math.exp(-safeDt * 10.0F), st.smoothWeight, Mth.clamp(targetWeight, 0.0F, 1.0F));

            // Angular turn rate (rad/s) for centrifugal feather sweep
            float deltaYawDeg = Mth.wrapDegrees(bodyYawDeg - st.prevBodyYaw);
            st.prevBodyYaw = bodyYawDeg;
            float yawRate = Mth.clamp((deltaYawDeg * Mth.DEG_TO_RAD) / safeDt, -5.5F, 5.5F);

            // Detect landing impulse when falling velocity abruptly arrests
            if (st.prevVerticalVel < -0.18F && vSpeed > -0.04F) {
                st.landBounceImpulse = Mth.clamp(-st.prevVerticalVel * 0.65F, 0.0F, 0.38F);
            } else {
                st.landBounceImpulse *= (float) Math.exp(-safeDt * 14.0F);
            }
            st.prevVerticalVel = vSpeed;

            // Normalized locomotion intensity [0..1]
            runFactor = Mth.clamp(st.smoothHSpeed / 0.36F, 0.0F, 1.15F);

            // 1. Target pitch/wind-drag (Mojang xRot: negative pitches plumes backward/downward into wind)
            //    - Running streams tail backward gracefully
            //    - Rising pulls plumes down behind; falling buoys plumes up slightly; landing bounces down
            //    - Wall climbing tilts tail back away from the vertical wall for block clearance
            float windDragTarget = -0.16F * runFactor
                    - Mth.clamp(vSpeed * 0.72F, -0.34F, 0.34F)
                    + st.landBounceImpulse * 0.55F
                    - climbFrac * 0.24F;
            pRoot = st.pitchRoot.update(windDragTarget, 8.5F, safeDt);
            pMid  = st.pitchMid.update(pRoot * 1.18F, 6.4F, safeDt);
            pTip  = st.pitchTip.update(pMid * 1.22F, 4.8F, safeDt);

            // 2. Target centrifugal turn-lag (opposite to yawRate + bankRoll)
            float turnTarget = Mth.clamp(-yawRate * 0.11F - bankRollDeg * Mth.DEG_TO_RAD * 0.48F, -0.45F, 0.45F);
            tRoot = st.turnRoot.update(turnTarget, 9.8F, safeDt);
            tMid  = st.turnMid.update(tRoot * 1.15F, 7.0F, safeDt);
            tTip  = st.turnTip.update(tMid * 1.20F, 4.9F, safeDt);

            // 3. Aerodynamic fan tuck when sprinting fast or climbing
            float tuckTarget = Mth.clamp(runFactor * 0.14F + climbFrac * 0.18F, 0.0F, 0.28F);
            tuck = st.fanTuck.update(tuckTarget, 8.2F, safeDt);

            // 4. Tendril (whisker + crest antenna) spring targets
            float tendrilPitchTarget = -0.34F * runFactor - Mth.clamp(vSpeed * 0.65F, -0.28F, 0.28F) - st.landBounceImpulse * 0.45F;
            float tendrilSwayTarget = Mth.clamp(-yawRate * 0.095F - bankRollDeg * Mth.DEG_TO_RAD * 0.35F, -0.38F, 0.38F);
            tnPitch = st.tendrilPitch.update(tendrilPitchTarget, 8.4F, safeDt);
            tnSway  = st.tendrilSway.update(tendrilSwayTarget, 6.6F, safeDt);

            flutterFreq = (energized ? 4.4F : 2.2F) + runFactor * 2.1F;
            flutterAmp  = (energized ? 0.026F : 0.014F) + runFactor * 0.018F;
            st.flutterPhase = (st.flutterPhase + safeDt * flutterFreq) % TWO_PI;
            st.swayPhase    = (st.swayPhase + safeDt * (flutterFreq * 0.72F)) % TWO_PI;
            st.whiskerPhase = (st.whiskerPhase + safeDt * (flutterFreq * 0.90F)) % TWO_PI;
            st.antennaPhase = (st.antennaPhase + safeDt * (flutterFreq * 1.05F)) % TWO_PI;
        } else {
            runFactor = Mth.clamp(st.smoothHSpeed / 0.36F, 0.0F, 1.15F);
            pRoot = st.pitchRoot.value;
            pMid  = st.pitchMid.value;
            pTip  = st.pitchTip.value;
            tRoot = st.turnRoot.value;
            tMid  = st.turnMid.value;
            tTip  = st.turnTip.value;
            tuck  = st.fanTuck.value;
            tnPitch = st.tendrilPitch.value;
            tnSway  = st.tendrilSway.value;
            flutterAmp = (energized ? 0.026F : 0.014F) + runFactor * 0.018F;
        }

        float w = st.smoothWeight;
        if (w <= 0.002F) return;

        // Apply unified root hub follow-through (all yaw/roll sway stays cleanly on root!)
        ModelPart tailRoot = model.getBone("tail_fan_root");
        if (tailRoot != null) {
            tailRoot.xRot += (pRoot * 0.45F + Mth.sin(st.flutterPhase) * flutterAmp * 0.45F) * w;
            tailRoot.yRot += (tRoot * 0.65F) * w;
            tailRoot.zRot += (tRoot * 0.42F + Mth.cos(st.swayPhase) * flutterAmp * 0.35F) * w;
        }

        // Apply 3-segment progressive pitch cascade to all 5 tail plumes (zero sideways mid/tip twisting!)
        for (int i = 0; i < FEATHERS.length; i++) {
            String fName = FEATHERS[i];
            float side = FEATHER_SIDE[i];
            float ph = FEATHER_PHASE[i];
            float outerBoost = 1.0F + 0.08F * Math.abs(side);

            // Base segment: proportional tuck using exact bind Z ratio keeps webs locked at midpoints
            ModelPart fBase = model.getBone(fName);
            if (fBase != null) {
                float fl0 = Mth.sin(st.flutterPhase - ph) * flutterAmp * 0.55F;
                fBase.xRot += (pRoot * 0.36F * outerBoost + fl0) * w;
                fBase.zRot += (tuck * side * 0.35F) * w;
            }

            // Mid segment (silky pitch-only follow-through, -0.72 rad phase lag)
            ModelPart fMid = model.getBone(fName + "_mid");
            if (fMid != null) {
                float fl1 = Mth.sin(st.flutterPhase - ph - 0.72F) * flutterAmp * 0.85F;
                fMid.xRot += (pMid * 0.48F * outerBoost + fl1) * w;
            }

            // Tip segment (softest pitch-only follow-through, -1.48 rad phase lag)
            ModelPart fTip = model.getBone(fName + "_tip");
            if (fTip != null) {
                float fl2 = Mth.sin(st.flutterPhase - ph - 1.48F) * flutterAmp * 1.15F;
                fTip.xRot += (pTip * 0.62F * outerBoost + fl2) * w;
            }
        }

        // Apply identical midpoint cascade to all 4 glowing eye-spot webs so they stay welded between plumes
        for (int i = 0; i < WEBS.length; i++) {
            String wName = WEBS[i];
            float side = WEB_SIDE[i];
            float ph = WEB_PHASE[i];
            float outerBoost = 1.0F + 0.08F * Math.abs(side);

            ModelPart wBase = model.getBone(wName);
            if (wBase != null) {
                float fl0 = Mth.sin(st.flutterPhase - ph) * flutterAmp * 0.55F;
                wBase.xRot += (pRoot * 0.36F * outerBoost + fl0) * w;
                wBase.zRot += (tuck * side * 0.35F) * w;
            }

            ModelPart wTip = model.getBone(wName + "_tip");
            if (wTip != null) {
                float fl1 = Mth.sin(st.flutterPhase - ph - 0.72F) * flutterAmp * 0.85F;
                wTip.xRot += (pMid * 0.48F * outerBoost + fl1) * w;
            }
        }

        // Apply lively spring-chain sway to articulated glowing whiskers & crest antennae
        float whFl0 = Mth.sin(st.whiskerPhase - 0.3F) * flutterAmp * 0.75F;
        float whFl1 = Mth.sin(st.whiskerPhase - 1.1F) * flutterAmp * 1.15F;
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
        float antFl = Mth.sin(st.antennaPhase) * flutterAmp * 1.00F;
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
