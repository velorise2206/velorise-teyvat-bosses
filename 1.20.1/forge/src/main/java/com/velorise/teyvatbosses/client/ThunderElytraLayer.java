package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.client.model.ThunderElytraModel;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the HD 256x256 zero-Z-fighting Electro-infused {@code Thunder Surge Elytra} wings
 * using {@link ThunderElytraModel} ({@link RenderType#entityCutout} + 0.11F inflated emissive pass).
 */
public class ThunderElytraLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEX =
            TeyvatBossesConstants.id("textures/entity/thunder_elytra.png");
    private static final ResourceLocation EMISSIVE =
            TeyvatBossesConstants.id("textures/entity/thunder_elytra_emissive.png");

    private final ThunderElytraModel<T> elytraModel;
    private final ThunderElytraModel<T> emissiveModel;

    public ThunderElytraLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
        super(parent);
        this.elytraModel = new ThunderElytraModel<>(modelSet.bakeLayer(ThunderElytraModel.LAYER_LOCATION));
        this.emissiveModel = new ThunderElytraModel<>(modelSet.bakeLayer(ThunderElytraModel.LAYER_LOCATION_EMISSIVE));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!ThunderElytraHelper.hasThunderSurge(chest)) return;

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        this.getParentModel().copyPropertiesTo(this.elytraModel);
        this.elytraModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // Pass 1: Backface-culled cutout on physically separated thin 3D wing blades -> zero Z-fighting!
        VertexConsumer vc = ItemRenderer.getArmorFoilBuffer(buffer, RenderType.entityCutout(TEX), false, chest.hasFoil());
        this.elytraModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        // Pass 2: 0.11F inflated translucent emissive glow pass
        this.getParentModel().copyPropertiesTo(this.emissiveModel);
        this.emissiveModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer em = buffer.getBuffer(RenderType.entityTranslucentEmissive(EMISSIVE, false));
        this.emissiveModel.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
