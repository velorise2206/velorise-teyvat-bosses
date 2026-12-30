package com.velorise.teyvatbosses.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.function.Function;

/**
 * Reusable critically-damped cascaded spring chain for secondary appendage physics
 * (tails, crests, whiskers, wing fringes, ribbons, and petals) across multi-joint bosses and mounts.
 */
public final class DynamicBoneChain {
    private static final float TWO_PI = (float) (Math.PI * 2.0D);

    private DynamicBoneChain() {}

    /** Immutable tuning profile describing a single articulated bone chain. */
    public static final class Config {
        public final String[] bones;
        public final float baseOmega;
        public final float cascadeFalloff;
        public final float windDragGain;
        public final float verticalVelGain;
        public final float turnLagGain;
        public final float bankRollGain;
        public final float landingBounceGain;
        public final float flutterFreq;
        public final float flutterAmp;
        public final float maxPitchRad;
        public final float maxSwayRad;
        public final float yawWeight;
        public final float rollWeight;
        public final float floorPitchLimitRad;

        public Config(
                String[] bones,
                float baseOmega,
                float cascadeFalloff,
                float windDragGain,
                float verticalVelGain,
                float turnLagGain,
                float bankRollGain,
                float landingBounceGain,
                float flutterFreq,
                float flutterAmp,
                float maxPitchRad,
                float maxSwayRad,
                float yawWeight,
                float rollWeight,
                float floorPitchLimitRad
        ) {
            this.bones = bones;
            this.baseOmega = baseOmega;
            this.cascadeFalloff = cascadeFalloff;
            this.windDragGain = windDragGain;
            this.verticalVelGain = verticalVelGain;
            this.turnLagGain = turnLagGain;
            this.bankRollGain = bankRollGain;
            this.landingBounceGain = landingBounceGain;
            this.flutterFreq = flutterFreq;
            this.flutterAmp = flutterAmp;
            this.maxPitchRad = maxPitchRad;
            this.maxSwayRad = maxSwayRad;
            this.yawWeight = yawWeight;
            this.rollWeight = rollWeight;
            this.floorPitchLimitRad = floorPitchLimitRad;
        }
    }

    /** Per-entity spring state stored inside renderer {@code WeakHashMap}s. */
    public static final class State {
        boolean initialized = false;
        float prevBodyYaw = 0.0F;
        float prevVSpeed = 0.0F;
        float smoothHSpeed = 0.0F;
        float smoothVSpeed = 0.0F;
        float smoothYawRate = 0.0F;
        float smoothWeight = 1.0F;
        float landBounceImpulse = 0.0F;
        float flutterPhase = 0.0F;
        float swayPhase = 0.0F;
        final SmoothPoseBlender.SpringChannel[] pitchSprings;
        final SmoothPoseBlender.SpringChannel[] swaySprings;

        public State(int chainLength) {
            int n = Math.max(1, chainLength);
            this.pitchSprings = new SmoothPoseBlender.SpringChannel[n];
            this.swaySprings = new SmoothPoseBlender.SpringChannel[n];
            for (int i = 0; i < n; i++) {
                this.pitchSprings[i] = new SmoothPoseBlender.SpringChannel();
                this.swaySprings[i] = new SmoothPoseBlender.SpringChannel();
            }
        }
    }

    /**
     * Steps the cascaded spring channels and applies additive secondary follow-through
     * to every bone in {@code cfg.bones} (leaving root/pelvis/torso untouched).
     */
    public static void apply(
            Function<String, ModelPart> boneLookup,
            Config cfg,
            State st,
            float dt,
            float clientSec,
            float bodyYawDeg,
            float hSpeed,
            float vSpeed,
            float bankRollDeg,
            float targetWeight,
            boolean energized
    ) {
        int n = Math.min(cfg.bones.length, st.pitchSprings.length);
        if (n <= 0) return;

        if (!st.initialized) {
            st.prevBodyYaw = bodyYawDeg;
            st.prevVSpeed = Mth.clamp(vSpeed, -0.65F, 0.65F);
            st.smoothHSpeed = hSpeed;
            st.smoothVSpeed = Mth.clamp(vSpeed, -0.65F, 0.65F);
            st.smoothYawRate = 0.0F;
            st.smoothWeight = Mth.clamp(targetWeight, 0.0F, 1.0F);
            st.initialized = true;
        }

        boolean advance = dt > 1.0E-5F;
        float safeDt = 0.0F;
        float prevPitch = 0.0F;
        float prevSway = 0.0F;
        if (advance) {
            safeDt = Mth.clamp(dt, 0.001F, 0.05F);
            float speedAlpha = 1.0F - (float) Math.exp(-safeDt * 12.0F);
            st.smoothHSpeed = Mth.lerp(speedAlpha, st.smoothHSpeed, Mth.clamp(hSpeed, 0.0F, 2.0F));
            st.smoothWeight = Mth.lerp(1.0F - (float) Math.exp(-safeDt * 10.0F), st.smoothWeight, Mth.clamp(targetWeight, 0.0F, 1.0F));

            float deltaYawDeg = Mth.wrapDegrees(bodyYawDeg - st.prevBodyYaw);
            st.prevBodyYaw = bodyYawDeg;
            float rawYawRate = Mth.clamp((deltaYawDeg * Mth.DEG_TO_RAD) / safeDt, -4.5F, 4.5F);
            st.smoothYawRate = Mth.lerp(1.0F - (float) Math.exp(-safeDt * 14.0F), st.smoothYawRate, rawYawRate);

            float clampedV = Mth.clamp(vSpeed, -0.65F, 0.65F);
            float prevSmoothedV = st.smoothVSpeed;
            st.smoothVSpeed = Mth.lerp(1.0F - (float) Math.exp(-safeDt * 12.0F), st.smoothVSpeed, clampedV);

            if (prevSmoothedV < -0.22F && clampedV > -0.04F) {
                st.landBounceImpulse = Mth.clamp(-prevSmoothedV * cfg.landingBounceGain, 0.0F, 0.30F);
            } else {
                st.landBounceImpulse *= (float) Math.exp(-safeDt * 14.0F);
            }
            st.prevVSpeed = clampedV;

            float runFactor = Mth.clamp(st.smoothHSpeed / 0.36F, 0.0F, 1.35F);
            prevPitch = Mth.clamp(
                    cfg.windDragGain * runFactor
                            + Mth.clamp(st.smoothVSpeed * cfg.verticalVelGain, -0.32F, 0.32F)
                            + st.landBounceImpulse,
                    -cfg.maxPitchRad,
                    cfg.maxPitchRad
            );
            prevSway = Mth.clamp(
                    -st.smoothYawRate * cfg.turnLagGain - bankRollDeg * Mth.DEG_TO_RAD * cfg.bankRollGain,
                    -cfg.maxSwayRad,
                    cfg.maxSwayRad
            );
        }

        float runFactor = Mth.clamp(st.smoothHSpeed / 0.36F, 0.0F, 1.35F);
        float w = st.smoothWeight;
        float freq = cfg.flutterFreq * (energized ? 1.65F : 1.0F) + runFactor * 1.8F;
        float amp = cfg.flutterAmp * (energized ? 1.45F : 1.0F) * (0.45F + 0.55F * Math.min(1.0F, runFactor));
        if (advance) {
            st.flutterPhase = (st.flutterPhase + safeDt * freq) % TWO_PI;
            st.swayPhase = (st.swayPhase + safeDt * (freq * 0.78F)) % TWO_PI;
        }

        for (int i = 0; i < n; i++) {
            float p;
            float s;
            if (advance) {
                float omega = Math.max(2.5F, cfg.baseOmega * (float) Math.pow(cfg.cascadeFalloff, i));
                p = st.pitchSprings[i].update(prevPitch, omega, safeDt);
                s = st.swaySprings[i].update(prevSway, omega * 1.05F, safeDt);
                prevPitch = p;
                prevSway = s;
            } else {
                p = st.pitchSprings[i].value;
                s = st.swaySprings[i].value;
            }

            if (w <= 0.002F) continue;
            ModelPart part = boneLookup.apply(cfg.bones[i]);
            if (part == null) continue;

            float phase = i * 0.72F;
            float segScale = 0.55F + 0.35F * i;
            float flPitch = Mth.sin(st.flutterPhase - phase) * amp * segScale;
            float flSway = Mth.cos(st.swayPhase - phase) * amp * segScale * 0.75F;

            float addX = (p * segScale + flPitch) * w;
            if (cfg.floorPitchLimitRad > 0.0F) {
                addX = Mth.clamp(addX, -cfg.floorPitchLimitRad, cfg.floorPitchLimitRad);
            }
            part.xRot += addX;
            part.yRot += (s * segScale * cfg.yawWeight + flSway * cfg.yawWeight) * w;
            part.zRot += (s * segScale * cfg.rollWeight + flSway * cfg.rollWeight) * w;
        }
    }
}
