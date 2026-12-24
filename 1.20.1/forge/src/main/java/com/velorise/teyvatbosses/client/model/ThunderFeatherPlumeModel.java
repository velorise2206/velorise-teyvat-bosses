package com.velorise.teyvatbosses.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

/** Sculpted 3D Genshin-authentic swept-back Electro Feather Plume dart with razor vanes and luminous quill. */
public class ThunderFeatherPlumeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "emissive");

    private final ModelPart root;

    public ThunderFeatherPlumeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("tip_needle", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-0.50F, -0.50F, -6.00F, 1.00F, 1.00F, 6.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.00F, -8.50F, 0.0000F, 0.0000F, -0.7854F));
        root.addOrReplaceChild("tip_bevel", CubeListBuilder.create()
                .texOffs(18, 2).addBox(-0.88F, -0.88F, -4.00F, 1.75F, 1.75F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.00F, -5.00F, 0.0000F, 0.0000F, -0.7854F));
        root.addOrReplaceChild("quill_mid", CubeListBuilder.create()
                .texOffs(30, 2).addBox(-1.05F, -1.05F, -5.00F, 2.10F, 2.10F, 10.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.00F, 0.00F, 0.0000F, 0.0000F, -0.7854F));
        root.addOrReplaceChild("quill_tail", CubeListBuilder.create()
                .texOffs(56, 2).addBox(-0.50F, -0.50F, 0.00F, 1.00F, 1.00F, 7.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.00F, 4.80F, 0.0000F, 0.0000F, -0.7854F));
        root.addOrReplaceChild("clasp_ring", CubeListBuilder.create()
                .texOffs(74, 2).addBox(-1.50F, -1.50F, -1.00F, 3.00F, 3.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.00F, 3.00F, 0.0000F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("vane_in_l", CubeListBuilder.create()
                .texOffs(86, 2).addBox(-1.50F, -0.50F, 0.00F, 2.00F, 1.00F, 10.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-0.70F, -8.00F, -5.20F, 0.0000F, -0.3142F, -0.1047F));
        root.addOrReplaceChild("vane_in_r", CubeListBuilder.create()
                .texOffs(2, 16).addBox(-0.50F, -0.50F, 0.00F, 2.00F, 1.00F, 10.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.70F, -8.00F, -5.20F, 0.0000F, 0.3142F, 0.1047F));
        root.addOrReplaceChild("vane_out_l", CubeListBuilder.create()
                .texOffs(28, 16).addBox(-1.50F, -0.50F, 0.00F, 2.00F, 1.00F, 9.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-2.16F, -7.85F, -2.31F, 0.0000F, -0.4189F, -0.1745F));
        root.addOrReplaceChild("vane_out_r", CubeListBuilder.create()
                .texOffs(52, 16).addBox(-0.50F, -0.50F, 0.00F, 2.00F, 1.00F, 9.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(2.16F, -7.85F, -2.31F, 0.0000F, 0.4189F, 0.1745F));
        root.addOrReplaceChild("barb_tip_l", CubeListBuilder.create()
                .texOffs(76, 16).addBox(-0.50F, -0.50F, 0.00F, 1.00F, 1.00F, 5.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-5.96F, -7.18F, 5.38F, 0.0000F, -0.2443F, -0.1047F));
        root.addOrReplaceChild("barb_tip_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-0.50F, -0.50F, 0.00F, 1.00F, 1.00F, 5.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(5.96F, -7.18F, 5.38F, 0.0000F, 0.2443F, 0.1047F));
        root.addOrReplaceChild("fin_top", CubeListBuilder.create()
                .texOffs(104, 16).addBox(-0.50F, -2.00F, 0.00F, 1.00F, 2.00F, 9.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -8.80F, -3.50F, -0.2443F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("fin_bot", CubeListBuilder.create()
                .texOffs(2, 29).addBox(-0.50F, -0.00F, 0.00F, 1.00F, 2.00F, 9.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -7.20F, -3.50F, 0.2443F, 0.0000F, 0.0000F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
