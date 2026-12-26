package com.velorise.teyvatbosses.fabric.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.client.MountCameraSyncHelper;
import com.velorise.teyvatbosses.entity.RuinMechEntity;
import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Locks the entire rider model (head, torso, limbs, armor, and held items) 1:1 to
 * custom boss mounts' live animated saddle bone position, pitch, roll, and body yaw,
 * and hides the pilot inside the enclosed {@link RuinMechEntity} cockpit.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(require = 0, method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void velorise$hideEnclosedMechPilot(
            T entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, CallbackInfo ci
    ) {
        if (entity.getVehicle() instanceof RuinMechEntity) {
            ci.cancel();
        }
    }

    @Inject(require = 0, method = "setupRotations", at = @At("HEAD"))
    private void velorise$anchorMountRider(
            T entity, PoseStack poseStack, float bob, float yBodyRot,
            float partialTick, float scale, CallbackInfo ci
    ) {
        MountCameraSyncHelper.applyRiderModelTransform(entity, poseStack, yBodyRot, partialTick);
    }

    @Inject(require = 0, method = "setupRotations", at = @At("TAIL"))
    private void velorise$tiltSubRider(
            T entity, PoseStack poseStack, float bob, float yBodyRot,
            float partialTick, float scale, CallbackInfo ci
    ) {
        if (entity.getVehicle() instanceof RuinSubmersibleEntity sub) {
            // Keep pilot seated cleanly inside the enclosed cockpit cabin, tilted 1:1 with hull pitch & roll
            float hullPitch = sub.getHullPitchDeg(partialTick);
            float hullRoll = sub.getHullRollDeg(partialTick);
            poseStack.translate(0.0D, 0.50D, 0.0D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(hullRoll));
            poseStack.mulPose(Axis.XP.rotationDegrees(-hullPitch));
            poseStack.translate(0.0D, -0.50D, 0.0D);
        }
    }
}
