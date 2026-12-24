package com.velorise.teyvatbosses.neoforge.mixin;

import com.velorise.teyvatbosses.client.MountCameraSyncHelper;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Syncs the camera anchor with animated saddle displacement and pitch/roll tilt on custom mounts.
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
}
