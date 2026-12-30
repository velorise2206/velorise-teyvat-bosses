package com.velorise.teyvatbosses.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * Pose-snapshot blender and critically-damped spring helper
 * for multi-bone bosses driven by {@link BedrockAnimationLoader}.
 *
 * <p>Solves three common transition artifacts on flying/multi-joint bosses:
 * <ul>
 *   <li><b>Rapid state-switch pops:</b> snapshots the exact rendered pose on every transition
 *       instead of overwriting a single {@code prevClip}, so mid-blend interrupts stay continuous.</li>
 *   <li><b>360-degree unwind / gimbal flips:</b> interpolates all 3 rotation axes via shortest-arc
 *       wrapped radian deltas ({@code [-PI, +PI]}).</li>
 *   <li><b>Velocity kinks:</b> uses C2 quintic smootherstep ({@code t^3*(t*(6t-15)+10)}) plus
 *       critically-damped springs for organic wing/tail follow-through.</li>
 * </ul>
 */
public final class SmoothPoseBlender {
    private static final float TWO_PI = (float) (Math.PI * 2.0D);

    public static final class BonePose {
        public float x, y, z;
        public float xRot, yRot, zRot;
        public float xScale = 1.0F, yScale = 1.0F, zScale = 1.0F;

        public void copyFrom(ModelPart p) {
            this.x = p.x;
            this.y = p.y;
            this.z = p.z;
            this.xRot = p.xRot;
            this.yRot = p.yRot;
            this.zRot = p.zRot;
            this.xScale = p.xScale;
            this.yScale = p.yScale;
            this.zScale = p.zScale;
        }

        public void copyFrom(BonePose o) {
            this.x = o.x;
            this.y = o.y;
            this.z = o.z;
            this.xRot = o.xRot;
            this.yRot = o.yRot;
            this.zRot = o.zRot;
            this.xScale = o.xScale;
            this.yScale = o.yScale;
            this.zScale = o.zScale;
        }
    }

    /** Semi-implicit critically-damped 1D spring for secondary wing/tail follow-through. */
    public static final class SpringChannel {
        public float value;
        public float velocity;

        public float update(float target, float omega, float dt) {
            float clampedDt = Mth.clamp(dt, 0.0F, 0.05F);
            if (clampedDt <= 1e-5F) return value;
            float f = 1.0F + 2.0F * clampedDt * omega;
            float oo = omega * omega;
            float hoo = clampedDt * oo;
            float hhoo = clampedDt * hoo;
            float detInv = 1.0F / (f + hhoo);
            float detX = f * value + clampedDt * velocity + hhoo * target;
            float detV = velocity + hoo * (target - value);
            value = detX * detInv;
            velocity = detV * detInv;
            return value;
        }
    }

    /** Smoothed dual-threshold hysteresis helper preventing {@code idle <-> walk} flicker. */
    public static final class SpeedHysteresis {
        public float smoothSpeed = 0.0F;
        public boolean moving = false;

        public boolean update(float rawSpeed, float dt, float enterThreshold, float exitThreshold, float smoothRate) {
            float safeDt = Mth.clamp(dt, 0.0F, 0.1F);
            float alpha = 1.0F - (float) Math.exp(-safeDt * Math.max(1.0F, smoothRate));
            smoothSpeed = Mth.lerp(alpha, smoothSpeed, Math.max(0.0F, rawSpeed));
            if (moving) {
                if (smoothSpeed < exitThreshold) moving = false;
            } else {
                if (smoothSpeed > enterThreshold) moving = true;
            }
            return moving;
        }
    }

    /** Lightweight randomized idle-variation / ambient twitch envelope driver. */
    public static final class IntermittentTrigger {
        private final Random rng = new Random();
        private final float minCooldownSec;
        private final float maxCooldownSec;
        private final float durationSec;
        private final int variantCount;
        private float cooldownRemaining;
        private float activeElapsed = -1.0F;
        private int variant = 0;

        public IntermittentTrigger(float minCooldownSec, float maxCooldownSec, float durationSec, int variantCount) {
            this.minCooldownSec = Math.max(0.5F, minCooldownSec);
            this.maxCooldownSec = Math.max(this.minCooldownSec, maxCooldownSec);
            this.durationSec = Math.max(0.15F, durationSec);
            this.variantCount = Math.max(1, variantCount);
            this.cooldownRemaining = nextCooldown();
        }

        private float nextCooldown() {
            return minCooldownSec + rng.nextFloat() * (maxCooldownSec - minCooldownSec);
        }

        /** Advances timer and returns smooth {@code [0, 1]} bell-curve blend weight for the active variation. */
        public float step(float dt, boolean allowTrigger) {
            float safeDt = Mth.clamp(dt, 0.0F, 0.1F);
            if (activeElapsed >= 0.0F) {
                activeElapsed += safeDt;
                if (activeElapsed >= durationSec) {
                    activeElapsed = -1.0F;
                    cooldownRemaining = nextCooldown();
                    return 0.0F;
                }
                return Mth.sin(Mth.PI * (activeElapsed / durationSec));
            }
            if (!allowTrigger) {
                return 0.0F;
            }
            cooldownRemaining -= safeDt;
            if (cooldownRemaining <= 0.0F) {
                activeElapsed = 0.0F;
                variant = rng.nextInt(variantCount);
            }
            return 0.0F;
        }

        public int getVariant() {
            return variant;
        }
    }

    private final Map<String, BonePose> lastRendered = new HashMap<>();
    private final Map<String, BonePose> snapshot = new HashMap<>();
    private boolean hasRenderedPose = false;
    private boolean hasSnapshot = false;

    /** C2-continuous quintic smootherstep in {@code [0, 1]}. */
    public static float quinticEase(float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c * c * c * (c * (c * 6.0F - 15.0F) + 10.0F);
    }

    /** Wraps an angle difference in radians into {@code [-PI, +PI]} for shortest-arc rotation blending. */
    public static float wrapRadians(float rad) {
        float r = rad % TWO_PI;
        if (r > Math.PI) r -= TWO_PI;
        if (r < -Math.PI) r += TWO_PI;
        return r;
    }

    /** Captures the last displayed pose into the transition snapshot buffer. */
    public void captureSnapshot(String[] boneNames, Function<String, ModelPart> boneLookup) {
        captureSnapshot(Arrays.asList(boneNames), boneLookup);
    }

    /** Captures the last displayed pose into the transition snapshot buffer. */
    public void captureSnapshot(Iterable<String> boneNames, Function<String, ModelPart> boneLookup) {
        if (hasRenderedPose) {
            for (String name : boneNames) {
                BonePose src = lastRendered.get(name);
                if (src != null) {
                    snapshot.computeIfAbsent(name, k -> new BonePose()).copyFrom(src);
                }
            }
            hasSnapshot = true;
            return;
        }
        for (String name : boneNames) {
            ModelPart part = boneLookup.apply(name);
            if (part != null) {
                snapshot.computeIfAbsent(name, k -> new BonePose()).copyFrom(part);
            }
        }
        hasSnapshot = true;
    }

    public boolean hasSnapshot() {
        return hasSnapshot;
    }

    public void clearSnapshot() {
        hasSnapshot = false;
    }

    /**
     * Blends the model's current target pose (already populated by {@link BedrockAnimationLoader})
     * from the captured snapshot using C2 quintic easing and shortest-arc 3-axis rotation lerp.
     */
    public void blendFromSnapshot(String[] boneNames, Function<String, ModelPart> boneLookup, float rawProgress) {
        blendFromSnapshot(Arrays.asList(boneNames), boneLookup, rawProgress);
    }

    public void blendFromSnapshot(Iterable<String> boneNames, Function<String, ModelPart> boneLookup, float rawProgress) {
        if (!hasSnapshot) return;
        if (rawProgress >= 0.999F) {
            hasSnapshot = false;
            return;
        }
        float w = quinticEase(rawProgress);
        for (String name : boneNames) {
            ModelPart dst = boneLookup.apply(name);
            BonePose snap = snapshot.get(name);
            if (dst == null || snap == null) continue;

            dst.x = Mth.lerp(w, snap.x, dst.x);
            dst.y = Mth.lerp(w, snap.y, dst.y);
            dst.z = Mth.lerp(w, snap.z, dst.z);

            dst.xRot = snap.xRot + wrapRadians(dst.xRot - snap.xRot) * w;
            dst.yRot = snap.yRot + wrapRadians(dst.yRot - snap.yRot) * w;
            dst.zRot = snap.zRot + wrapRadians(dst.zRot - snap.zRot) * w;

            dst.xScale = Mth.lerp(w, snap.xScale, dst.xScale);
            dst.yScale = Mth.lerp(w, snap.yScale, dst.yScale);
            dst.zScale = Mth.lerp(w, snap.zScale, dst.zScale);
        }
    }

    /** Records the final rendered pose (post-blend + post-secondary motion) for future snapshots. */
    public void recordRenderedPose(String[] boneNames, Function<String, ModelPart> boneLookup) {
        recordRenderedPose(Arrays.asList(boneNames), boneLookup);
    }

    /** Records the final rendered pose (post-blend + post-secondary motion) for future snapshots. */
    public void recordRenderedPose(Iterable<String> boneNames, Function<String, ModelPart> boneLookup) {
        for (String name : boneNames) {
            ModelPart part = boneLookup.apply(name);
            if (part != null) {
                lastRendered.computeIfAbsent(name, k -> new BonePose()).copyFrom(part);
            }
        }
        hasRenderedPose = true;
    }
}
