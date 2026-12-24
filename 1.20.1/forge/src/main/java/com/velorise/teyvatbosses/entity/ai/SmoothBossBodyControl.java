package com.velorise.teyvatbosses.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

/**
 * Smooth body/head rotation control for large stationary or hovering bosses.
 * Maintains a 10-tick X/Z movement history ring so the head can track targets freely
 * up to ±75° while stationary, then smoothly aligns the torso once the gaze settles.
 */
public class SmoothBossBodyControl extends BodyRotationControl {
    private static final float MAX_ROTATE = 75.0F;
    private static final int HISTORY_SIZE = 10;

    private final Mob mob;
    private int rotationTickCounter;
    private float prevRenderYawHead;
    private final double[] histPosX = new double[HISTORY_SIZE];
    private final double[] histPosZ = new double[HISTORY_SIZE];

    public SmoothBossBodyControl(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public void clientTick() {
        for (int i = HISTORY_SIZE - 1; i > 0; i--) {
            histPosX[i] = histPosX[i - 1];
            histPosZ[i] = histPosZ[i - 1];
        }
        histPosX[0] = mob.getX();
        histPosZ[0] = mob.getZ();

        if (hasMoved()) {
            mob.yBodyRot = mob.getYRot();
            clampHeadToBody();
            prevRenderYawHead = mob.yHeadRot;
            rotationTickCounter = 0;
        } else if (mob.getPassengers().isEmpty() || !(mob.getFirstPassenger() instanceof Mob)) {
            if (Math.abs(Mth.wrapDegrees(mob.yHeadRot - prevRenderYawHead)) > 15.0F) {
                rotationTickCounter = 0;
                prevRenderYawHead = mob.yHeadRot;
                clampBodyToHead();
            } else {
                rotationTickCounter++;
                float maxAngle = MAX_ROTATE;
                if (rotationTickCounter > 10) {
                    float factor = Math.max(0.0F, 1.0F - (float) (rotationTickCounter - 10) / 10.0F);
                    maxAngle = MAX_ROTATE * factor;
                }
                mob.yBodyRot = approachAngle(mob.yBodyRot, mob.yHeadRot, maxAngle);
            }
        }
    }

    private void clampBodyToHead() {
        mob.yBodyRot = Mth.rotateIfNecessary(mob.yBodyRot, mob.yHeadRot, (float) mob.getMaxHeadYRot());
    }

    private void clampHeadToBody() {
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, (float) mob.getMaxHeadYRot());
    }

    private boolean hasMoved() {
        double dx = mob.getX() - mob.xo;
        double dz = mob.getZ() - mob.zo;
        if (dx * dx + dz * dz > 2.5E-7D) return true;
        double hdx = histPosX[0] - histPosX[HISTORY_SIZE - 1];
        double hdz = histPosZ[0] - histPosZ[HISTORY_SIZE - 1];
        return hdx * hdx + hdz * hdz > 0.01D;
    }

    public static float approachAngle(float current, float target, float maxStep) {
        float delta = Mth.clamp(Mth.wrapDegrees(target - current), -maxStep, maxStep);
        return current + delta * 0.55F;
    }
}
