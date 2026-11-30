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

/** Solid 3D Native Mojang Model for HydroSkyLanceEntity (Triple Lancestrike giant vertical hydro lance). */
public class HydroSkyLanceModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_sky_lance"), "main");

    public final ModelPart root;
    public final ModelPart ring_spin;

    public HydroSkyLanceModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.ring_spin = this.root.getChild("ring_spin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(84, 2).addBox(-4.400F, -2.200F, -4.400F, 8.800F, 4.400F, 8.800F, new CubeDeformation(0.020F))
                .texOffs(2, 21).addBox(-2.200F, -48.000F, -2.200F, 4.400F, 28.000F, 4.400F, new CubeDeformation(0.000F))
                .texOffs(46, 21).addBox(-5.800F, -6.000F, -0.700F, 11.600F, 12.000F, 1.400F, new CubeDeformation(0.000F))
                .texOffs(76, 21).addBox(-0.700F, -6.000F, -5.800F, 1.400F, 12.000F, 11.600F, new CubeDeformation(0.000F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        b_root.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 2).addBox(-1.200F, -3.500F, -1.200F, 2.400F, 7.000F, 2.400F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, -3.500F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(16, 2).addBox(-2.400F, -5.500F, -2.400F, 4.800F, 11.000F, 4.800F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, -10.500F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(38, 2).addBox(-5.500F, -2.600F, -5.500F, 11.000F, 5.200F, 11.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, -18.000F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(24, 21).addBox(-2.500F, -14.000F, -2.500F, 5.000F, 28.000F, 5.000F, new CubeDeformation(-0.050F)), PartPose.offsetAndRotation(0.000F, -34.000F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 56).addBox(-3.000F, -4.500F, -3.000F, 6.000F, 9.000F, 6.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, -50.500F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_root.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(28, 56).addBox(-1.500F, -3.500F, -1.500F, 3.000F, 7.000F, 3.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, -56.500F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition b_ring_spin = b_root.addOrReplaceChild("ring_spin", CubeListBuilder.create()
                , PartPose.offset(0.000F, -18.000F, 0.000F));
        b_ring_spin.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(42, 56).addBox(-8.500F, -1.000F, -1.000F, 17.000F, 2.000F, 2.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.7854F, 0.0000F));
        b_ring_spin.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(82, 56).addBox(-8.500F, -1.000F, -1.000F, 17.000F, 2.000F, 2.000F, new CubeDeformation(0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, -0.7854F, 0.0000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
