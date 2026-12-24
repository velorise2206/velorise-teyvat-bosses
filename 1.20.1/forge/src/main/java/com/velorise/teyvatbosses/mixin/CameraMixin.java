package com.velorise.teyvatbosses.mixin;

import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.MountCameraSyncHelper;
import com.velorise.teyvatbosses.client.RuinMechCameraController;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge 1.20.1 replacement for NeoForge 1.21's {@code CalculateDetachedCameraDistanceEvent}:
 * adjusts 3rd-person camera zoom distance while piloting custom vehicles or riding boss mounts.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private Vec3 position;
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(
            require = 0,
            method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V", shift = At.Shift.AFTER)
    )
    private void velorise$syncMountCamera(BlockGetter level, Entity entity, boolean detached,
                                          boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        Vec3 off = MountCameraSyncHelper.computeRiderCameraOffset(entity, partialTick);
        if (off.lengthSqr() > 1.0E-8D) {
            this.setPosition(this.position.x + off.x, this.position.y + off.y, this.position.z + off.z);
        }
    }

    @ModifyVariable(method = "getMaxZoom(D)D", at = @At("HEAD"), argsOnly = true)
    private double velorise$adjustDetachedCameraDistance(double startingDistance) {
        if (RuinMechCameraController.getPilotedMech() != null) {
            return RuinMechCameraController.THIRD_PERSON_ZOOM;
        }
        if (RuinSubClientController.isPilotingSubmersible()) {
            return RuinSubClientController.THIRD_PERSON_ZOOM;
        }
        if (GeoDrillerClientController.isPilotingDriller()) {
            return GeoDrillerClientController.THIRD_PERSON_ZOOM;
        }
        if (GoldflameQucusaurClientController.getRiddenMount() != null) {
            return GoldflameQucusaurClientController.getThirdPersonZoom();
        }
        if (JadeplumeMountClientController.getRiddenMount() != null) {
            return JadeplumeMountClientController.getThirdPersonZoom();
        }
        return startingDistance;
    }
}
