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

/** Solid 3D Native Mojang Model for HydroBubbleProjectile (Half-Tulpa homing hydro bubble). */
public class HydroBubbleModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_bubble"), "main");

    public final ModelPart root;
    public final ModelPart core;
    public final ModelPart ring_a;

    public HydroBubbleModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.core = this.root.getChild("core");
        this.ring_a = this.root.getChild("ring_a");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-5.000F, -5.000F, -5.000F, 10.000F, 10.000F, 10.000F, new CubeDeformation(0.000F))
                .texOffs(40, 24).addBox(1.200F, -5.600F, -4.200F, 2.800F, 1.400F, 2.800F, new CubeDeformation(0.000F))
                , PartPose.offset(0.000F, 0.000F, 0.000F));
        b_root.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(44, 2).addBox(-4.400F, -4.400F, -4.400F, 8.800F, 8.800F, 8.800F, new CubeDeformation(0.400F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(82, 2).addBox(-4.400F, -4.400F, -4.400F, 8.800F, 8.800F, 8.800F, new CubeDeformation(0.350F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.7854F, 0.0000F, 0.0000F));
        b_root.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(2, 24).addBox(-4.400F, -4.400F, -4.400F, 8.800F, 8.800F, 8.800F, new CubeDeformation(0.300F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.7854F));
        PartDefinition b_core = b_root.addOrReplaceChild("core", CubeListBuilder.create()
                , PartPose.offset(0.000F, 0.000F, 0.000F));
        b_core.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(54, 24).addBox(-2.400F, -2.400F, -2.400F, 4.800F, 4.800F, 4.800F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.7854F, 0.7854F, 0.0000F));
        PartDefinition b_ring_a = b_root.addOrReplaceChild("ring_a", CubeListBuilder.create()
                , PartPose.offset(0.000F, 0.000F, 0.000F));
        b_ring_a.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(76, 24).addBox(-7.200F, -0.600F, -0.600F, 14.400F, 1.200F, 1.200F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.4500F, 0.0000F, 0.3500F));
        b_ring_a.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 44).addBox(-0.600F, -0.600F, -7.200F, 1.200F, 1.200F, 14.400F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.4500F, 0.0000F, 0.3500F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
