package com.velorise.teyvatbosses.fabric.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.velorise.teyvatbosses.client.BossAtmosphereManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Inject(require = 0, method = "setupColor", at = @At("TAIL"))
    private static void velorise$applyBossAtmosphere(
            Camera activeRenderInfo, float partialTicks, ClientLevel level,
            int renderDistanceChunks, float bossColorModifier, CallbackInfo ci
    ) {
        float[] rgb = new float[]{fogRed, fogGreen, fogBlue};
        if (BossAtmosphereManager.applyFogTint(rgb, activeRenderInfo.getPosition(), partialTicks)) {
            fogRed = rgb[0];
            fogGreen = rgb[1];
            fogBlue = rgb[2];
            RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
        }
    }
}
