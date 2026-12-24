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

/** Sleek 12-piece ceremonial Hydro Lance model with grip centered cleanly at (0, 0, 0). */
public class HydroSpearModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_spear"), "main");

    public final ModelPart root;
    public final ModelPart vortex_ring;

    public HydroSpearModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.vortex_ring = this.root.getChild("vortex_ring");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        CubeDeformation deform = new CubeDeformation(inflate);

        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.925F, -0.925F, -21.000F, 1.850F, 1.850F, 31.000F, deform)
                .texOffs(0, 34).addBox(-1.250F, -1.250F, -4.500F, 2.500F, 2.500F, 1.600F, deform)
                .texOffs(0, 40).addBox(-1.250F, -1.250F, 3.000F, 2.500F, 2.500F, 1.600F, deform)
                .texOffs(0, 46).addBox(-1.350F, -1.350F, 9.600F, 2.700F, 2.700F, 2.200F, deform)
                .texOffs(70, 0).addBox(-0.850F, -0.950F, -41.000F, 1.700F, 1.900F, 17.500F, deform)
                .texOffs(70, 22).addBox(-2.200F, -0.550F, -35.000F, 4.400F, 1.100F, 11.000F, deform)
                .texOffs(70, 36).addBox(-1.500F, -0.450F, -42.500F, 3.000F, 0.900F, 8.000F, deform),
                PartPose.ZERO);

        b_root.addOrReplaceChild("pommel_tip", CubeListBuilder.create()
                .texOffs(14, 34).addBox(-0.850F, -0.850F, -1.500F, 1.700F, 1.700F, 3.500F, deform),
                PartPose.offsetAndRotation(0.000F, 0.000F, 13.000F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("guard_core", CubeListBuilder.create()
                .texOffs(30, 34).addBox(-1.900F, -1.900F, -2.000F, 3.800F, 3.800F, 4.000F, deform),
                PartPose.offsetAndRotation(0.000F, 0.000F, -22.200F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("guard_prong_l", CubeListBuilder.create()
                .texOffs(50, 34).addBox(-0.650F, -0.700F, -6.500F, 1.300F, 1.400F, 7.500F, deform),
                PartPose.offsetAndRotation(-2.000F, 0.000F, -23.500F, 0.0000F, 0.3400F, 0.0000F));
        b_root.addOrReplaceChild("guard_prong_r", CubeListBuilder.create()
                .texOffs(50, 34).mirror(true).addBox(-0.650F, -0.700F, -6.500F, 1.300F, 1.400F, 7.500F, deform),
                PartPose.offsetAndRotation(2.000F, 0.000F, -23.500F, 0.0000F, -0.3400F, 0.0000F));
        b_root.addOrReplaceChild("blade_tip", CubeListBuilder.create()
                .texOffs(70, 48).addBox(-0.750F, -0.750F, -3.200F, 1.500F, 1.500F, 5.400F, deform),
                PartPose.offsetAndRotation(0.000F, 0.000F, -44.200F, 0.0000F, 0.0000F, 0.7854F));

        PartDefinition b_vortex_ring = b_root.addOrReplaceChild("vortex_ring", CubeListBuilder.create(),
                PartPose.offset(0.000F, 0.000F, -22.000F));
        b_vortex_ring.addOrReplaceChild("fin_0", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-0.450F, -0.350F, -2.400F, 0.900F, 0.700F, 4.800F, deform),
                PartPose.offsetAndRotation(0.000F, 2.750F, 0.000F, 0.1200F, 0.0000F, 0.0000F));
        b_vortex_ring.addOrReplaceChild("fin_1", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-0.450F, -0.350F, -2.400F, 0.900F, 0.700F, 4.800F, deform),
                PartPose.offsetAndRotation(0.000F, -2.750F, 0.000F, -0.1200F, 0.0000F, 0.0000F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
