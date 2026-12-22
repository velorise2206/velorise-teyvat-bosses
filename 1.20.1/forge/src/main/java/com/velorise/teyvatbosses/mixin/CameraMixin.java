package com.velorise.teyvatbosses.mixin;

import com.velorise.teyvatbosses.client.GeoDrillerClientController;
import com.velorise.teyvatbosses.client.GoldflameQucusaurClientController;
import com.velorise.teyvatbosses.client.JadeplumeMountClientController;
import com.velorise.teyvatbosses.client.RuinMechCameraController;
import com.velorise.teyvatbosses.client.RuinSubClientController;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Forge 1.20.1 replacement for NeoForge 1.21's {@code CalculateDetachedCameraDistanceEvent}:
 * adjusts 3rd-person camera zoom distance while piloting custom vehicles or riding boss mounts.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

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
