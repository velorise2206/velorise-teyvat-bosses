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

/** Solid 3D Native Mojang Model for HydroSpearProjectile (Hydro Tulpa thrown water spear). */
public class HydroSpearModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_spear"), "main");

    public final ModelPart root;
    public final ModelPart vortex_ring;

    public HydroSpearModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.vortex_ring = this.root.getChild("vortex_ring");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-1.100F, -1.100F, -16.000F, 2.200F, 2.200F, 32.000F, new CubeDeformation(0.000F))
                .texOffs(2, 74).addBox(-4.800F, -0.800F, -3.000F, 9.600F, 1.600F, 6.000F, new CubeDeformation(0.000F))
                .texOffs(36, 74).addBox(-0.800F, -4.800F, -3.000F, 1.600F, 9.600F, 6.000F, new CubeDeformation(0.000F))
                , PartPose.offset(0.000F, 0.000F, 0.000F));
        b_root.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 39).addBox(-1.350F, -1.350F, -15.000F, 2.700F, 2.700F, 30.000F, new CubeDeformation(-0.050F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(70, 39).addBox(-3.400F, -3.400F, -2.400F, 6.800F, 6.800F, 4.800F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, -15.500F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(54, 74).addBox(-2.400F, -2.400F, -7.500F, 4.800F, 4.800F, 15.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, -22.500F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(96, 74).addBox(-1.400F, -1.400F, -4.500F, 2.800F, 2.800F, 9.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, -30.500F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 96).addBox(-0.700F, -0.700F, -2.500F, 1.400F, 1.400F, 5.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, -35.500F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(18, 96).addBox(-1.800F, -1.800F, -3.500F, 3.600F, 3.600F, 7.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 17.500F, 0.0000F, 0.0000F, 0.7854F));
        PartDefinition b_vortex_ring = b_root.addOrReplaceChild("vortex_ring", CubeListBuilder.create()
                , PartPose.offset(0.000F, 0.000F, -8.000F));
        b_vortex_ring.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(42, 96).addBox(-4.500F, -0.500F, -1.500F, 9.000F, 1.000F, 3.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.2500F, 0.7854F));
        b_vortex_ring.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(68, 96).addBox(-4.500F, -0.500F, -1.500F, 9.000F, 1.000F, 3.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, -0.2500F, -0.7854F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
