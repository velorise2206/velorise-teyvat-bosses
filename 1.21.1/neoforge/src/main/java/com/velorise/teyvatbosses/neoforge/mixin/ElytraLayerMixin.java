package com.velorise.teyvatbosses.neoforge.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppresses vanilla ElytraLayer when ThunderElytraLayer renders the custom Electro wings. */
@Mixin(ElytraLayer.class)
public class ElytraLayerMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void teyvatbosses$skipVanillaWhenThunderElytra(
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (ThunderElytraHelper.hasThunderSurge(entity.getItemBySlot(EquipmentSlot.CHEST))) {
            ci.cancel();
        }
    }
}
