package com.velorise.teyvatbosses.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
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
 * Locks the rider model to live animated saddle/cabin bone transforms on custom mounts &amp; vehicles,
 * and hides the pilot inside the enclosed {@link RuinMechEntity} cockpit.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void velorise$hideEnclosedMechPilot(
            T entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, CallbackInfo ci
    ) {
        if (entity.getVehicle() instanceof RuinMechEntity) {
            ci.cancel();
        }
    }

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void velorise$tiltDragonRider(
            T entity, PoseStack poseStack, float bob, float yBodyRot,
            float partialTick, CallbackInfo ci
    ) {
        if (entity.getVehicle() instanceof RuinSubmersibleEntity sub) {
            float hullPitch = sub.getHullPitchDeg(partialTick);
            float hullRoll = sub.getHullRollDeg(partialTick);
            poseStack.translate(0.0D, 0.50D, 0.0D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(hullRoll));
            poseStack.mulPose(Axis.XP.rotationDegrees(-hullPitch));
            poseStack.translate(0.0D, -0.50D, 0.0D);
            return;
        }
        if (entity.getVehicle() instanceof JadeplumeMountEntity bird) {
            poseStack.translate(bird.getClientSaddleDx(), bird.getClientSaddleDy(), bird.getClientSaddleDz());
            poseStack.translate(0.0D, 0.50D, 0.0D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(bird.getClientSaddleRollDeg() * 0.90F));
            poseStack.mulPose(Axis.XP.rotationDegrees(bird.getClientSaddlePitchDeg() * 0.90F));
            poseStack.translate(0.0D, -0.50D, 0.0D);
            return;
        }
        if (!(entity.getVehicle() instanceof GoldflameQucusaurMountEntity dragon)) {
            return;
        }

        poseStack.translate(
                dragon.getClientSaddleDx(),
                dragon.getClientSaddleDy(),
                dragon.getClientSaddleDz()
        );
        poseStack.translate(0.0D, 0.50D, 0.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(dragon.getClientSaddleRollDeg() * 0.90F));
        poseStack.mulPose(Axis.XP.rotationDegrees(dragon.getClientSaddlePitchDeg() * 0.90F));
        poseStack.translate(0.0D, -0.50D, 0.0D);
    }
}
