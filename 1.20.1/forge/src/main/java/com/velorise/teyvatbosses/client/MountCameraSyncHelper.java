package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Welds both the rider model ({@code LivingEntityRendererMixin}) and the camera anchor ({@code CameraMixin})
 * to the exact same-frame forward-kinematics saddle seat position, pitch, roll, and body yaw of
 * {@link JadeplumeMountEntity} and {@link GoldflameQucusaurMountEntity}.
 */
public final class MountCameraSyncHelper {

    private static final double RIDER_SIT_OFFSET = 0.50D;

    private MountCameraSyncHelper() {}

    /**
     * Evaluates the mount's animated pose on demand for the current frame so rider rendering and
     * camera placement never lag behind the mount model regardless of entity render order.
     */
    public static void ensureMountSaddleSynced(Entity mount, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getEntityRenderDispatcher() == null) return;
        EntityRenderer<?> renderer = mc.getEntityRenderDispatcher().getRenderer(mount);
        if (mount instanceof JadeplumeMountEntity bird && renderer instanceof JadeplumeMountRenderer birdRenderer) {
            birdRenderer.ensurePoseEvaluated(bird, partialTick);
        } else if (mount instanceof GoldflameQucusaurMountEntity dragon && renderer instanceof GoldflameQucusaurMountRenderer dragonRenderer) {
            dragonRenderer.ensurePoseEvaluated(dragon, partialTick);
        }
    }

    /**
     * Translates and tilts the rider model in world space at {@code setupRotations @At("HEAD")}
     * so Steve's hips and torso stay rigidly locked to the animated saddle surface in all directions.
     */
    public static void applyRiderModelTransform(LivingEntity rider, PoseStack poseStack, float partialTick) {
        if (rider == null) return;
        Entity vehicle = rider.getVehicle();
        float sx, sy, sz, pitchDeg, rollDeg, bodyYaw;
        if (vehicle instanceof JadeplumeMountEntity bird) {
            ensureMountSaddleSynced(bird, partialTick);
            boolean isCoPassenger = bird.getPassengers().indexOf(rider) > 0;
            sx = isCoPassenger ? bird.getClientCoSeatX() : bird.getClientSeatX();
            sy = isCoPassenger ? bird.getClientCoSeatY() : bird.getClientSeatY();
            sz = isCoPassenger ? bird.getClientCoSeatZ() : bird.getClientSeatZ();
            pitchDeg = bird.getClientSaddlePitchDeg() * 0.90F;
            rollDeg = bird.getClientSaddleRollDeg() * 0.90F;
            bodyYaw = bird.hasFreshClientSaddleSync()
                    ? bird.getClientSaddleBodyYaw()
                    : Mth.rotLerp(partialTick, bird.yBodyRotO, bird.yBodyRot);
        } else if (vehicle instanceof GoldflameQucusaurMountEntity dragon) {
            ensureMountSaddleSynced(dragon, partialTick);
            boolean isCoPassenger = dragon.getPassengers().indexOf(rider) > 0;
            sx = isCoPassenger ? dragon.getClientCoSeatX() : dragon.getClientSeatX();
            sy = isCoPassenger ? dragon.getClientCoSeatY() : dragon.getClientSeatY();
            sz = isCoPassenger ? dragon.getClientCoSeatZ() : dragon.getClientSeatZ();
            pitchDeg = dragon.getClientSaddlePitchDeg() * 0.90F;
            rollDeg = dragon.getClientSaddleRollDeg() * 0.90F;
            bodyYaw = dragon.hasFreshClientSaddleSync()
                    ? dragon.getClientSaddleBodyYaw()
                    : Mth.rotLerp(partialTick, dragon.yBodyRotO, dragon.yBodyRot);
        } else {
            return;
        }

        double yawRad = Math.toRadians(bodyYaw);
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        double worldSeatX = -sx * cosY + sz * sinY;
        double worldSeatZ = -sx * sinY - sz * cosY;

        double mx = Mth.lerp(partialTick, vehicle.xOld, vehicle.getX());
        double my = Mth.lerp(partialTick, vehicle.yOld, vehicle.getY());
        double mz = Mth.lerp(partialTick, vehicle.zOld, vehicle.getZ());
        double rx = Mth.lerp(partialTick, rider.xOld, rider.getX());
        double ry = Mth.lerp(partialTick, rider.yOld, rider.getY());
        double rz = Mth.lerp(partialTick, rider.zOld, rider.getZ());

        poseStack.translate(
                (mx + worldSeatX) - rx,
                (my + sy - RIDER_SIT_OFFSET) - ry,
                (mz + worldSeatZ) - rz
        );
        poseStack.translate(0.0D, RIDER_SIT_OFFSET, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(rollDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        poseStack.mulPose(Axis.YP.rotationDegrees(-(180.0F - bodyYaw)));
        poseStack.translate(0.0D, -RIDER_SIT_OFFSET, 0.0D);
    }

    /**
     * Returns the exact world-space camera anchor for a rider mounted on a custom boss mount,
     * or {@code null} when not riding one.
     */
    public static @Nullable Vec3 computeRiderCameraWorldPos(Entity rider, float partialTick) {
        if (rider == null) return null;
        Entity vehicle = rider.getVehicle();
        float sx, sy, sz, pitchDeg, rollDeg, bodyYaw;
        if (vehicle instanceof JadeplumeMountEntity bird) {
            ensureMountSaddleSynced(bird, partialTick);
            if (!bird.hasFreshClientSaddleSync()) return null;
            boolean isCoPassenger = bird.getPassengers().indexOf(rider) > 0;
            sx = isCoPassenger ? bird.getClientCoSeatX() : bird.getClientSeatX();
            sy = isCoPassenger ? bird.getClientCoSeatY() : bird.getClientSeatY();
            sz = isCoPassenger ? bird.getClientCoSeatZ() : bird.getClientSeatZ();
            pitchDeg = bird.getClientSaddlePitchDeg() * 0.90F;
            rollDeg = bird.getClientSaddleRollDeg() * 0.90F;
            bodyYaw = bird.getClientSaddleBodyYaw();
        } else if (vehicle instanceof GoldflameQucusaurMountEntity dragon) {
            ensureMountSaddleSynced(dragon, partialTick);
            if (!dragon.hasFreshClientSaddleSync()) return null;
            boolean isCoPassenger = dragon.getPassengers().indexOf(rider) > 0;
            sx = isCoPassenger ? dragon.getClientCoSeatX() : dragon.getClientSeatX();
            sy = isCoPassenger ? dragon.getClientCoSeatY() : dragon.getClientSeatY();
            sz = isCoPassenger ? dragon.getClientCoSeatZ() : dragon.getClientSeatZ();
            pitchDeg = dragon.getClientSaddlePitchDeg() * 0.90F;
            rollDeg = dragon.getClientSaddleRollDeg() * 0.90F;
            bodyYaw = dragon.getClientSaddleBodyYaw();
        } else {
            return null;
        }

        double eyeAboveHip = Math.max(0.4D, rider.getEyeHeight() - RIDER_SIT_OFFSET);
        double pRad = Math.toRadians(pitchDeg);
        double rRad = Math.toRadians(rollDeg);
        double y1 = eyeAboveHip * Math.cos(pRad);
        double z1 = eyeAboveHip * Math.sin(pRad);
        double lx = sx - y1 * Math.sin(rRad);
        double ly = sy + y1 * Math.cos(rRad);
        double lz = sz + z1;

        double yawRad = Math.toRadians(bodyYaw);
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        double wx = -lx * cosY + lz * sinY;
        double wz = -lx * sinY - lz * cosY;

        double mx = Mth.lerp(partialTick, vehicle.xo, vehicle.getX());
        double my = Mth.lerp(partialTick, vehicle.yo, vehicle.getY());
        double mz = Mth.lerp(partialTick, vehicle.zo, vehicle.getZ());
        return new Vec3(mx + wx, my + ly, mz + wz);
    }
}
