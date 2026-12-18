package com.velorise.teyvatbosses.fabric.mixin;

import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents vanilla underwater swimming state and horizontal swimming pose from triggering
 * while the player is sealed inside {@link RuinSubmersibleEntity}'s pressurized cockpit.
 */
@Mixin(Player.class)
public abstract class PlayerSwimMixin {

    @Inject(require = 0, method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void velorise$preventSubmarineSwimming(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.getVehicle() instanceof RuinSubmersibleEntity) {
            self.setSwimming(false);
            self.setSprinting(false);
            if (self.getPose() == Pose.SWIMMING) {
                self.setPose(Pose.STANDING);
            }
            ci.cancel();
        }
    }
}
