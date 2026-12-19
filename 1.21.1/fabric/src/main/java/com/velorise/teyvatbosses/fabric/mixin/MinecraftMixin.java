package com.velorise.teyvatbosses.fabric.mixin;

import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.RuinMechCameraController;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blocks vanilla attack, block-breaking, item use, pick-block, and hand swing while piloting
 * the Ruin Mech, Ruin Submersible, or Geo Driller on Fabric.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    private static boolean isPilotingLockedVehicle() {
        return RuinMechCameraController.getPilotedMech() != null
                || RuinSubClientController.isPilotingSubmersible()
                || GeoDrillerClientController.isPilotingDriller()
                || GoldflameQucusaurClientController.getRiddenMount() != null
                || JadeplumeMountClientController.getRiddenMount() != null;
    }

    @Inject(require = 0, method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void velorise$cancelVehicleAttack(CallbackInfoReturnable<Boolean> cir) {
        if (isPilotingLockedVehicle()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(require = 0, method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void velorise$cancelVehicleContinueAttack(boolean leftClick, CallbackInfo ci) {
        if (isPilotingLockedVehicle()) {
            ci.cancel();
        }
    }

    @Inject(require = 0, method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void velorise$cancelVehicleUseItem(CallbackInfo ci) {
        if (isPilotingLockedVehicle()) {
            ci.cancel();
        }
    }

    @Inject(require = 0, method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void velorise$cancelVehiclePickBlock(CallbackInfo ci) {
        if (RuinMechCameraController.getPilotedMech() != null || RuinSubClientController.isPilotingSubmersible()) {
            ci.cancel();
        }
    }
}
