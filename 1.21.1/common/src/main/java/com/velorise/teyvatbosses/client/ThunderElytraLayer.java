package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.item.ThunderElytraHelper;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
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
 * Renders the 3D Electro-infused {@code Thunder Surge Elytra} wings using vanilla's exact
 * {@link RenderType#armorCutoutNoCull} diffuse pass + {@link RenderType#eyes} zero-Z-fight emissive pass.
 */
public class ThunderElytraLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEX =
            TeyvatBossesConstants.id("textures/entity/thunder_elytra.png");
    private static final ResourceLocation EMISSIVE =
            TeyvatBossesConstants.id("textures/entity/thunder_elytra_emissive.png");

    private final ElytraModel<T> elytraModel;

    public ThunderElytraLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
        super(parent);
        this.elytraModel = new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA));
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

        // Pass 1: exact vanilla ElytraLayer render type (armorCutoutNoCull + armor foil)
        VertexConsumer vc = ItemRenderer.getArmorFoilBuffer(buffer, RenderType.armorCutoutNoCull(TEX), chest.hasFoil());
        this.elytraModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);

        // Pass 2: vanilla additive eyes pass (depth-equal glow, zero Z-fighting!)
        VertexConsumer em = buffer.getBuffer(RenderType.eyes(EMISSIVE));
        this.elytraModel.renderToBuffer(poseStack, em, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
