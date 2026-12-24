package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Synchronizes the 1st-person and 3rd-person camera anchor with the live animated saddle
 * displacement and pitch/roll tilt applied to riders in {@code LivingEntityRendererMixin},
 * preventing the camera from clipping into the mount's back during climbs, dives, and wingbeats.
 */
public final class MountCameraSyncHelper {

    private MountCameraSyncHelper() {}

    public static Vec3 computeRiderCameraOffset(Entity rider, float partialTick) {
        if (rider == null) return Vec3.ZERO;
        Entity vehicle = rider.getVehicle();
        if (vehicle instanceof GoldflameQucusaurMountEntity dragon) {
            int seatIdx = dragon.getPassengers().indexOf(rider);
            boolean isCoPassenger = seatIdx > 0;
            float bodyYaw = Mth.rotLerp(partialTick, dragon.yBodyRotO, dragon.yBodyRot);

            float dx;
            float dy;
            float dz;
            float pitchDeg;
            float rollDeg;
            if (!isCoPassenger && dragon.hasFreshClientSaddleSync()) {
                dx = dragon.getClientSaddleDx();
                dy = dragon.getClientSaddleDy();
                dz = dragon.getClientSaddleDz();
                pitchDeg = dragon.getClientSaddlePitchDeg();
                rollDeg = dragon.getClientSaddleRollDeg();
            } else if (dragon.isFlying()) {
                // Analytical flight pitch + bank roll fallback (also covers co-passenger seat & frustum-culled views)
                float smoothBank = Mth.lerp(partialTick, dragon.getPrevBankRoll(), dragon.getBankRoll());
                float smoothPitch = Mth.lerp(partialTick, dragon.getPrevFlightPitch(), dragon.getFlightPitch());
                float baseY = isCoPassenger ? 3.68F : 3.855F;
                float baseZ = isCoPassenger ? 1.92F : -0.306F;
                Matrix4f mat = new Matrix4f()
                        .rotateZ(smoothBank * Mth.DEG_TO_RAD)
                        .rotateX(-smoothPitch * Mth.DEG_TO_RAD);
                Vector3f pos = mat.transformPosition(new Vector3f(0.0F, baseY, baseZ));
                Vector3f up = mat.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
                dx = pos.x;
                dy = pos.y - baseY;
                dz = pos.z - baseZ;
                pitchDeg = (float) Math.toDegrees(Math.atan2(up.z, Math.max(0.02F, up.y)));
                rollDeg = (float) Math.toDegrees(Math.atan2(-up.x, Math.max(0.02F, up.y)));
            } else {
                return Vec3.ZERO;
            }
            return localHipTiltToWorld(dx, dy, dz, pitchDeg * 0.90F, rollDeg * 0.90F, bodyYaw, rider.getEyeHeight());
        }

        if (vehicle instanceof JadeplumeMountEntity bird) {
            if (!bird.hasFreshClientSaddleSync()) return Vec3.ZERO;
            float bodyYaw = Mth.rotLerp(partialTick, bird.yBodyRotO, bird.yBodyRot);
            return localHipTiltToWorld(
                    bird.getClientSaddleDx(),
                    bird.getClientSaddleDy(),
                    bird.getClientSaddleDz(),
                    bird.getClientSaddlePitchDeg() * 0.90F,
                    bird.getClientSaddleRollDeg() * 0.90F,
                    bodyYaw,
                    rider.getEyeHeight()
            );
        }

        return Vec3.ZERO;
    }

    private static Vec3 localHipTiltToWorld(float dx, float dy, float dz, float pitchDeg, float rollDeg,
                                            float bodyYawDeg, float eyeHeight) {
        double eyeAboveHip = Math.max(0.4D, eyeHeight - 0.50D);
        double pRad = Math.toRadians(pitchDeg);
        double rRad = Math.toRadians(rollDeg);
        double y1 = eyeAboveHip * Math.cos(pRad);
        double z1 = eyeAboveHip * Math.sin(pRad);
        double lx = dx - y1 * Math.sin(rRad);
        double ly = dy + (y1 * Math.cos(rRad) - eyeAboveHip);
        double lz = dz + z1;

        double yawRad = Math.toRadians(bodyYawDeg);
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        // R_y(180 - bodyYaw) * (lx, ly, lz) matching positionRider & LivingEntityRendererMixin
        double wx = -lx * cosY + lz * sinY;
        double wz = -lx * sinY - lz * cosY;
        return new Vec3(wx, ly, wz);
    }
}
