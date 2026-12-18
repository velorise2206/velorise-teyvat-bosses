package com.velorise.teyvatbosses.fabric.mixin;

import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents vanilla underwater swimming state, sprint-diving swim triggers, and horizontal
 * swimming pose while sealed inside {@link RuinSubmersibleEntity}'s pressurized cockpit.
 */
@Mixin(Entity.class)
public abstract class PlayerSwimMixin {

    @Inject(require = 0, method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void velorise$preventSubmarineUpdateSwimming(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.getVehicle() instanceof RuinSubmersibleEntity) {
            self.setSwimming(false);
            self.setSprinting(false);
            if (self.getPose() == Pose.SWIMMING) {
                self.setPose(Pose.STANDING);
            }
            ci.cancel();
        }
    }

    @Inject(require = 0, method = "setSwimming", at = @At("HEAD"), cancellable = true)
    private void velorise$blockSubmarineSetSwimming(boolean swimming, CallbackInfo ci) {
        if (swimming && ((Entity) (Object) this).getVehicle() instanceof RuinSubmersibleEntity) {
            ci.cancel();
        }
    }

    @Inject(require = 0, method = "isSwimming", at = @At("HEAD"), cancellable = true)
    private void velorise$blockSubmarineIsSwimming(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).getVehicle() instanceof RuinSubmersibleEntity) {
            cir.setReturnValue(false);
        }
    }

    @Inject(require = 0, method = "isVisuallySwimming", at = @At("HEAD"), cancellable = true)
    private void velorise$blockSubmarineIsVisuallySwimming(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).getVehicle() instanceof RuinSubmersibleEntity) {
            cir.setReturnValue(false);
        }
    }

    @Inject(require = 0, method = "setPose", at = @At("HEAD"), cancellable = true)
    private void velorise$blockSubmarineSwimPose(Pose pose, CallbackInfo ci) {
        if (pose == Pose.SWIMMING && ((Entity) (Object) this).getVehicle() instanceof RuinSubmersibleEntity) {
            ci.cancel();
        }
    }
}
